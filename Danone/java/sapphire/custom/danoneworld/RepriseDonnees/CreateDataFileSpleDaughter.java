package sapphire.custom.danoneworld.RepriseDonnees;

import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class CreateDataFileSpleDaughter extends BaseAction {

	private QueryProcessor query;
	private ActionProcessor action;
	
	private String labelStorageSampleMere= "/Dan Res/Zone cong RO/B16";
	
	public void processAction(PropertyList props) throws SapphireException{
		try{
			Logger.logInfo("CreateDataFileSpleDaughter", "=================== Start CreateDataFileSpleDaughter - CreateDFSpleDaughter");
			query = this.getQueryProcessor();
			action = this.getActionProcessor();
			
			//Variable d entree de l action
			String sStrainID = props.get("strainid").toString();
			String storageA = props.get("storage_a").toString();
			String storageLabelA = props.get("storagelabel_a").toString();
			String sNotes = props.get("notes").toString();
			/*String storageB =props.get("storage_b").toString();
			String storageLabelB = props.get("storagelabel_b").toString();*/
			
			Logger.logInfo("CreateDataFileSpleDaughter","========= CUST_SPLIMS: sStrainID : " + sStrainID + " === sNotes: " + sNotes);
			Logger.logInfo("CreateDataFileSpleDaughter","========= CUST_SPLIMS: storageA : " + storageA + "========= CUST_SPLIMS: storageLabelA : "+storageLabelA);
			//Logger.logInfo("CreateDataFileSpleDaughter","========= CUST_SPLIMS: storageB : "+ storageB +"========= CUST_SPLIMS: storageLabelB : "+storageLabelB);

			//if (!sStrainID.equals("")){				
			StringBuilder sqlStrain = new StringBuilder(" SELECT u_strainid FROM u_strain ");
			sqlStrain.append(" WHERE u_strainid = '").append(sStrainID).append("' ");

			DataSet dsStrain = query.getSqlDataSet(sqlStrain.toString());                        
			
			if (dsStrain.getRowCount()>0){
				Logger.logInfo("CreateDataFileSpleDaughter", "===================dsStrain.getRowCount() = " + dsStrain.getRowCount() + " =======L action peut continuer : le strainid existe.");
                                    
				StringBuilder sqlOrigin = new StringBuilder(" SELECT s_sampleid FROM s_sample, trackitem, storageunit ");
				sqlOrigin.append(" WHERE u_strainid = '").append(sStrainID).append("' and ");
				sqlOrigin.append(" s_sample.s_sampleid=trackitem.linkkeyid1 and trackitem.linksdcid='Sample' and ");
				sqlOrigin.append(" trackitem.currentstorageunitid=storageunit.storageunitid and ");
				sqlOrigin.append(" storageunit.labelpath like '").append(labelStorageSampleMere).append("%' ");
				DataSet dsOrigin = query.getSqlDataSet(sqlOrigin.toString());      
				
				if (dsOrigin.getRowCount()==1){
					int nbreSample=0;
					
					Logger.logInfo("CreateDataFileSpleDaughter","========= CUST_SPLIMS: AddSDI Sample START");
					ActionBlock addSample = new ActionBlock();
					String actionName = "AddSample";
					String keySampleStrain ="";
					if (!storageA.equals("") || !storageLabelA.equals("") ){
						nbreSample++;
						addSample = new ActionBlock();
						actionName = "addSample"+nbreSample;
						addSample.setAction(actionName, "AddSDI", "1");
						addSample.setActionProperty(actionName, "sdcid", "Sample");
						addSample.setActionProperty(actionName, "u_strainid", sStrainID);
						addSample.setActionProperty(actionName, "u_status", "Available");
						addSample.setActionProperty(actionName, "u_source", "S");
						
						addSample.setActionProperty(actionName, "u_origin", dsOrigin.getValue(0, "s_sampleid"));
						addSample.setActionProperty(actionName, "notes", sNotes);
						
						action.processActionBlock(addSample);
						
						keySampleStrain += ";" + addSample.getActionProperty(actionName, "newkeyid1");
					}
					/*if (!storageB.equals("") || !storageLabelB.equals("") ){
						nbreSample++;
						addSample = new ActionBlock();
						actionName = "addSample"+nbreSample;
						addSample.setAction(actionName, "AddSDI", "1");
						addSample.setActionProperty(actionName, "sdcid", "Sample");
						addSample.setActionProperty(actionName, "u_strainid", sStrainID);
						addSample.setActionProperty(actionName, "u_status", "Available");
						addSample.setActionProperty(actionName, "u_source", "S");
						
						addSample.setActionProperty(actionName, "u_batch_number", batchnumber);
						
						action.processActionBlock(addSample);
						
						keySampleStrain += ";" +addSample.getActionProperty(actionName, "newkeyid1");
					}*/
										
					Logger.logInfo("CreateDataFileSpleDaughter","========= CUST_SPLIMS: AddSDI Sample END : keySampleStrain ="+keySampleStrain); //keyid1 retournee separee par des ;
					
					if (nbreSample>0){
						StringBuilder sqlTrackitem = new StringBuilder(" SELECT linkkeyid1, trackitemid FROM trackitem ");
						sqlTrackitem.append(" WHERE linksdcid = 'Sample' ");
						sqlTrackitem.append(" AND linkkeyid1 in ('").append(keySampleStrain.substring(1).replace(";", "','")).append("') ");
			
						DataSet dsTrackitem = query.getSqlDataSet(sqlTrackitem.toString());
						Logger.logInfo("CreateDataFileSpleDaughter", "===================nbreSample : " + nbreSample + " ======= sTrackitem.showData() = ");
						dsTrackitem.showData();
			
						if(dsTrackitem.getRowCount()==nbreSample){
							//Recuperation du labelpath en parsant les valeurs storageLabelA et storageLabelB
							String labelpathA =storageLabelA;
							//String labelpathB =storageLabelB;
							if (!storageA.equals("")){
								int lengthsplit=storageA.split("\\.").length;
								labelpathA += "/" + storageA.split("\\.")[lengthsplit-1]; // storageA.split("\\.") et non  storageA.split("."), car le . est un caractere special pour les regex
			
							}
							/*if(!storageB.equals("")){
								int lengthsplit=storageB.split("\\.").length;
								labelpathB += "/" + storageB.split("\\.")[lengthsplit-1];
								
							}
							
							Logger.logInfo("CreateDataFileSpleDaughter","========= CUST_SPLIMS: labelpathA : "+ labelpathA + " ================ labelpathB : " +labelpathB); */
							Logger.logInfo("CreateDataFileSpleDaughter","========= CUST_SPLIMS: labelpathA : "+ labelpathA);
							
							sqlTrackitem = new StringBuilder(" SELECT storageunitid, labelpath FROM storageunit ");
							sqlTrackitem.append(" WHERE labelpath in ('").append(labelpathA); //.append("','").append(labelpathB)
							sqlTrackitem.append("') ");
				
							DataSet dsStorage = query.getSqlDataSet(sqlTrackitem.toString());
							Logger.logInfo("CreateDataFileSpleDaughter", "===================dsStorage.showData() = ");
							dsStorage.showData();
						
							
							if(dsStorage.getRowCount()==nbreSample) {
								//String trackitemids = dsTrackitem.getColumnValues("trackitemid", ";");
								//Logger.logInfo("CreateDataFileSpleDaughter","--------Un Tracktiem existe pour l echantillon : "+ keySampleStrain +"------------------");
								Logger.logInfo("CreateDataFileSpleDaughter", "===================dsStorage.getColumnValues(storageunitid) = " + dsStorage.getColumnValues("storageunitid", ";"));
								HashMap hmLabel = new HashMap();
								
								if (!labelpathA.equals("")){
									hmLabel = new HashMap();
									hmLabel.put("labelpath",labelpathA);
									
									Logger.logInfo("CreateDataFileSpleDaughter", " ******CUSTOM INFO:  EditTrackItem Label Path A START ****************** ");
									String ActionName="editTracktiem";
							        ActionBlock editTracktiem=new ActionBlock();
							        editTracktiem.setAction(ActionName, "EditTrackItem", "1");
							        //if (nbreSample==2 ){
							        editTracktiem.setActionProperty(ActionName, "trackitemid",dsTrackitem.getValue(0, "trackitemid", "")); //.getValue(0, "trackitemid", ""));
							        //}
							        
							        editTracktiem.setActionProperty(ActionName, "custodialuserid", connectionInfo.getSysuserId());
							        editTracktiem.setActionProperty(ActionName, "custodytakendt", "n");
							        editTracktiem.setActionProperty(ActionName, "currentstorageunitid",dsStorage.getFilteredDataSet(hmLabel).getValue(0,"storageunitid","")); //equivalent a .getColumnValues('storageunitid", ";")); puisque normalement un storage sera associe a un trackitem //.getValue(0,"storageunitid",""));
							        editTracktiem.setActionProperty(ActionName, "reservelocation", "N");
							        action.processActionBlock(editTracktiem);
							        Logger.logInfo("CreateDataFileSpleDaughter", " ******CUSTOM INFO:  EditTrackItem Label Path A END ****************** ");
								}
								/*if (!labelpathB.equals("")){
									hmLabel = new HashMap();
									hmLabel.put("labelpath",labelpathB);
									
									Logger.logInfo("CreateDataFileSpleDaughter", " ******CUSTOM INFO:  EditTrackItem Label Path B START ****************** ");
									String ActionName="editTracktiem";
							        ActionBlock editTracktiem=new ActionBlock();
							        editTracktiem.setAction(ActionName, "EditTrackItem", "1");
							        if (nbreSample==2 ){
							        editTracktiem.setActionProperty(ActionName, "trackitemid",dsTrackitem.getValue(1, "trackitemid", ""));
							        }
							        else if (nbreSample==1){
						        	editTracktiem.setActionProperty(ActionName, "trackitemid",dsTrackitem.getValue(0, "trackitemid", "")); //.getValue(0, "trackitemid", ""));
							        }
							        editTracktiem.setActionProperty(ActionName, "custodialuserid", connectionInfo.getSysuserId());
							        editTracktiem.setActionProperty(ActionName, "custodytakendt", "n");
							        editTracktiem.setActionProperty(ActionName, "currentstorageunitid",dsStorage.getFilteredDataSet(hmLabel).getValue(0,"storageunitid",""));
							        editTracktiem.setActionProperty(ActionName, "reservelocation", "N");
							        action.processActionBlock(editTracktiem);
							        
							        Logger.logInfo("CreateDataFileSpleDaughter", " ******CUSTOM INFO:  EditTrackItem Label Path B END ****************** ");
								}*/
								
							}
							else{
								Logger.logInfo("CreateDataFileSpleDaughter","-------Aucun ou Plusieurs storages ont le meme label path : " + dsStorage.getColumnValues("storageunitid",";") + " ou aucun trackitem trouve pour l echantillon cree.");
					        	//setError("CreateDataFileSpleDaughter", TYPE_FAILURE, "Any or more than one storage have labelpath :" + labelpathA + ", or " + labelpathB + ". So edit trackitem could not be aborted.");
								setError("CreateDataFileSpleDaughter", TYPE_FAILURE, "Any or more than one storage have labelpath :" + labelpathA + ". So edit trackitem could not be aborted.");
							}
						}
						else{
							Logger.logInfo("CreateDataFileSpleDaughter","-------No trackitem found for samples created: " + keySampleStrain);
				        	setError("CreateDataFileSpleDaughter", TYPE_FAILURE, "No trackitem found for samples created : " + keySampleStrain);
						}
					}
					else{
						Logger.logInfo("CreateDataFileSpleDaughter","-------Aucun echantillon cree car aucune colonne C ou D n est renseignee pour la ligne courante.");
					}
				}
				else{
					Logger.logInfo("CreateDataFileSpleDaughter","-------"+ dsOrigin.getRowCount() +" echantillon(s) mere a ete trouve dans le lieu de stockage : "+labelStorageSampleMere +" pour la souche : "+ sStrainID+".");
		        	setError("CreateDataFileSpleDaughter", TYPE_FAILURE, "Any or More than one sample are storage at labelpath : "+labelStorageSampleMere +" with link to the strain : "+ sStrainID+".");
				}
			}
			else{
				Logger.logInfo("CreateDataFileSpleDaughter","-------Pas de valeur dans la colonne A ou aucun strainid existe dans l application.");
	        	setError("CreateDataFileSpleDaughter", TYPE_FAILURE, "No strainid found for line executed.");
			}
			Logger.logInfo("CreateDataFileSpleDaughter", "=================== End CreateDataFileSpleDaughter");
		}
		catch(Exception e) {
			Logger.logError((new StringBuilder("Exception - ").append(e.getMessage())).toString());
			setError("ACTION Erreur","Erreur CreateDataFileSpleDaughter.");
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
	}
}

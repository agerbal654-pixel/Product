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

/*
 * Action link to part 3.5	Recuperation des lieux de stockages -80C pour la creation des echantillons GMO of FDS Reprise de donnees
 */
public class CreateDFileSampleGMO extends BaseAction {

	private QueryProcessor query;
	private ActionProcessor action;
	
	public void processAction(PropertyList props) throws SapphireException{
		try{
			Logger.logInfo("CreateDFileSampleGMO", "=================== Start CreateDFileSampleGMO");
			query = this.getQueryProcessor();
			action = this.getActionProcessor();
			
			//Variable d entree de l action
			String sGMOID = props.get("gmoid").toString();
			String storageA = props.get("storage_a").toString();
			String storageLabelA = props.get("storagelabel_a").toString();
			String storageB =props.get("storage_b").toString();
			String storageLabelB = props.get("storagelabel_b").toString();
			
			String batchnumber = props.get("batchnumber").toString();
			
			Logger.logInfo("CreateDFileSampleGMO","========= CUST_SPLIMS: sGMOID : " + sGMOID);
			Logger.logInfo("CreateDFileSampleGMO","========= CUST_SPLIMS: storageA : " + storageA + "========= CUST_SPLIMS: storageLabelA : "+storageLabelA);
			Logger.logInfo("CreateDFileSampleGMO","========= CUST_SPLIMS: storageB : "+ storageB +"========= CUST_SPLIMS: storageLabelB : "+storageLabelB);
			
			StringBuilder sqlGMO = new StringBuilder(" SELECT u_gmoid FROM u_gmo ");
			sqlGMO.append(" WHERE u_gmoid = '").append(sGMOID).append("' ");

			DataSet dsGMO = query.getSqlDataSet(sqlGMO.toString());                        
			
			if (dsGMO.getRowCount()>0){
				Logger.logInfo("CreateDFileSampleGMO", "===================dsGMO.getRowCount() = " + dsGMO.getRowCount() + " =======L action peut continuer : le gmoid existe.");
                                                                                                                                                           
				int nbreSample=0;
				
				Logger.logInfo("CreateDFileSampleGMO","========= CUST_SPLIMS: AddSDI Sample START");
				ActionBlock addSample = new ActionBlock();
				String actionName = "AddSample";
				String keySampleGMO ="";
				if (!storageA.equals("") || !storageLabelA.equals("") ){
					nbreSample++;
					addSample = new ActionBlock();
					actionName = "addSample"+nbreSample;
					addSample.setAction(actionName, "AddSDI", "1");
					addSample.setActionProperty(actionName, "sdcid", "Sample");
					addSample.setActionProperty(actionName, "u_gmoid", sGMOID); //A METTRE A JOUR ET VERIFIER LE CHAMP
					addSample.setActionProperty(actionName, "u_status", "Available");
					addSample.setActionProperty(actionName, "u_source", "G");
					
					addSample.setActionProperty(actionName, "u_batch_number", batchnumber);
					
					action.processActionBlock(addSample);
					
					keySampleGMO += ";" + addSample.getActionProperty(actionName, "newkeyid1");
				}
				if (!storageB.equals("") || !storageLabelB.equals("") ){
					nbreSample++;
					addSample = new ActionBlock();
					actionName = "addSample"+nbreSample;
					addSample.setAction(actionName, "AddSDI", "1");
					addSample.setActionProperty(actionName, "sdcid", "Sample");
					addSample.setActionProperty(actionName, "u_gmoid", sGMOID);
					addSample.setActionProperty(actionName, "u_status", "Available");
					addSample.setActionProperty(actionName, "u_source", "G");
					
					addSample.setActionProperty(actionName, "u_batch_number", batchnumber);
					
					action.processActionBlock(addSample);
					
					keySampleGMO += ";" +addSample.getActionProperty(actionName, "newkeyid1");
				}
									
				Logger.logInfo("CreateDFileSampleGMO","========= CUST_SPLIMS: AddSDI Sample END : keySampleGMO ="+keySampleGMO);
				
				if (nbreSample>0){
					StringBuilder sqlTrackitem = new StringBuilder(" SELECT linkkeyid1, trackitemid FROM trackitem ");
					sqlTrackitem.append(" WHERE linksdcid = 'Sample' ");
					sqlTrackitem.append(" AND linkkeyid1 in ('").append(keySampleGMO.substring(1).replace(";", "','")).append("') ");
		
					DataSet dsTrackitem = query.getSqlDataSet(sqlTrackitem.toString());
					Logger.logInfo("CreateDFileSampleGMO", "===================nbreSample : " + nbreSample + " ======= sTrackitem.showData() = ");
					dsTrackitem.showData();
		
					if(dsTrackitem.getRowCount()==nbreSample){
						//Recuperation du labelpath en parsant les valeurs storageLabelA et storageLabelB
						String labelpathA =storageLabelA;
						String labelpathB =storageLabelB;
						if (!storageA.equals("")){
							int lengthsplit=storageA.split("\\.").length;
							labelpathA += "/" + storageA.split("\\.")[lengthsplit-1]; // storageA.split("\\.") et non  storageA.split("."), car le . est un caractere special pour les regex
		
						}
						if(!storageB.equals("")){
							int lengthsplit=storageB.split("\\.").length;
							labelpathB += "/" + storageB.split("\\.")[lengthsplit-1];
							
						}
						
						Logger.logInfo("CreateDFileSampleGMO","========= CUST_SPLIMS: labelpathA : "+ labelpathA + " ================ labelpathB : " +labelpathB);
						
						sqlTrackitem = new StringBuilder(" SELECT storageunitid, labelpath FROM storageunit ");
						sqlTrackitem.append(" WHERE labelpath in ('").append(labelpathA).append("','").append(labelpathB).append("') ");
			
						DataSet dsStorage = query.getSqlDataSet(sqlTrackitem.toString());
						Logger.logInfo("CreateDFileSampleGMO", "===================dsStorage.showData() = ");
						dsStorage.showData();
					
						
						if(dsStorage.getRowCount()==nbreSample) {
							Logger.logInfo("CreateDFileSampleGMO", "===================dsStorage.getColumnValues(storageunitid) = " + dsStorage.getColumnValues("storageunitid", ";"));
							HashMap hmLabel = new HashMap();
							
							if (!labelpathA.equals("")){
								hmLabel = new HashMap();
								hmLabel.put("labelpath",labelpathA);
								
								Logger.logInfo("CreateDFileSampleGMO", " ******CUSTOM INFO:  EditTrackItem Label Path A START ****************** ");
								String ActionName="editTracktiem";
						        ActionBlock editTracktiem=new ActionBlock();
						        editTracktiem.setAction(ActionName, "EditTrackItem", "1");
						        editTracktiem.setActionProperty(ActionName, "trackitemid",dsTrackitem.getValue(0, "trackitemid", ""));
						        
						        editTracktiem.setActionProperty(ActionName, "custodialuserid", connectionInfo.getSysuserId());
						        editTracktiem.setActionProperty(ActionName, "custodytakendt", "n");
						        editTracktiem.setActionProperty(ActionName, "currentstorageunitid",dsStorage.getFilteredDataSet(hmLabel).getValue(0,"storageunitid",""));
						        editTracktiem.setActionProperty(ActionName, "reservelocation", "N");
						        action.processActionBlock(editTracktiem);
						        Logger.logInfo("CreateDFileSampleGMO", " ******CUSTOM INFO:  EditTrackItem Label Path A END ****************** ");
							}
							if (!labelpathB.equals("")){
								hmLabel = new HashMap();
								hmLabel.put("labelpath",labelpathB);
								
								Logger.logInfo("CreateDFileSampleGMO", " ******CUSTOM INFO:  EditTrackItem Label Path B START ****************** ");
								String ActionName="editTracktiem";
						        ActionBlock editTracktiem=new ActionBlock();
						        editTracktiem.setAction(ActionName, "EditTrackItem", "1");
						        if (nbreSample==2 ){
						        editTracktiem.setActionProperty(ActionName, "trackitemid",dsTrackitem.getValue(1, "trackitemid", ""));
						        }
						        else if (nbreSample==1){
					        	editTracktiem.setActionProperty(ActionName, "trackitemid",dsTrackitem.getValue(0, "trackitemid", ""));
						        }
						        editTracktiem.setActionProperty(ActionName, "custodialuserid", connectionInfo.getSysuserId());
						        editTracktiem.setActionProperty(ActionName, "custodytakendt", "n");
						        editTracktiem.setActionProperty(ActionName, "currentstorageunitid",dsStorage.getFilteredDataSet(hmLabel).getValue(0,"storageunitid",""));
						        editTracktiem.setActionProperty(ActionName, "reservelocation", "N");
						        action.processActionBlock(editTracktiem);
						        
						        Logger.logInfo("CreateDFileSampleGMO", " ******CUSTOM INFO:  EditTrackItem Label Path B END ****************** ");
							}
							
						}
						else{
							Logger.logInfo("CreateDFileSampleGMO","-------Aucun ou Plusieurs storages ont le meme label path : " + dsStorage.getColumnValues("storageunitid",";") + " ou aucun trackitem trouve pour l echantillon cree.");
				        	setError("CreateDFileSampleGMO", TYPE_FAILURE, "Any or more than one storage have labelpath :" + labelpathA + ", or " + labelpathB + ". So edit trackitem could not be aborted.");
						}
					}
					else{
						Logger.logInfo("CreateDFileSampleGMO","-------No trackitem found for samples created: " + keySampleGMO);
			        	setError("CreateDFileSampleGMO", TYPE_FAILURE, "No trackitem found for samples created : " + keySampleGMO);
					}
				}
				else{
					Logger.logInfo("CreateDFileSampleGMO","-------Aucun echantillon cree car aucune colonne C, D, E ou F n est renseignee pour la ligne courante.");
				}
			}
			else{
				Logger.logInfo("CreateDFileSampleGMO","-------Pas de valeur dans la colonne A ou aucun gmoid existe dans l application.");
	        	setError("CreateDFileSampleGMO", TYPE_FAILURE, "No gmoid found for line executed.");
			}
			Logger.logInfo("CreateDFileSampleGMO", "=================== End CreateDFileSampleGMO");
		}
		catch(Exception e) {
			Logger.logError((new StringBuilder("Exception - ").append(e.getMessage())).toString());
			setError("ACTION Erreur","Erreur CreateDFileSampleGMO.");
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
	}
}

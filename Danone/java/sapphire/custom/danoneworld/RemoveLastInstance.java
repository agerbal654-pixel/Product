package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class RemoveLastInstance extends BaseAction {

	/**
	 * <p>Title:  RemoveLastInstance</p>
	 * <p>Description: This action give the possibility to delete, for selected sample(s), the last instance of a designated DataSet</p>
	 * <p>Webpage: SampleManageList</p>
	 * <p>Mantis 19848</p>
	 *
	 * @version <BR>Company: SPLIMS
	 * 			<BR>$Author: dsoares $
	 *          <BR>$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/RemoveLastInstance.java,v $
	 *          <BR>$version: 1.0 $
	 *          <BR>$Date: 2021/07/30 07:14:19 $
	 */
	public void processAction(PropertyList props) throws SapphireException{
		Logger.logInfo("RemoveLastInstance"," ACTION RemoveLastInstance Start...");
		
		QueryProcessor qp;
		
		try{
			boolean isTotallySuccessful = true;
			
			String sSelectedSamples = props.getProperty("selectedSamples", "");
			String sSelectedParamlistIds = props.getProperty("selectedParamlistIds", "");
			String sSelectedParamlistVersions = props.getProperty("selectedParamlistVersions", "");
			String sSelectedParamlistVariants = props.getProperty("selectedParamlistVariants", "");
			
			String [] tabSelectedSamples = sSelectedSamples.split(";");
			String [] tabSelectedParamlistIds = sSelectedParamlistIds.split(";");
			String [] tabSelectedParamlistVersions = sSelectedParamlistVersions.split(";");
			String [] tabSelectedParamlistVariant = sSelectedParamlistVariants.split(";");
			
			qp = this.getQueryProcessor();
			
			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT sdi1.keyid1, sdi1.paramlistid, sdi1.paramlistversionid, sdi1.variantid, sdi1.dataset, sdi1.s_datasetstatus ");
			sbSQL.append("FROM sdidata sdi1 JOIN ");
			sbSQL.append("(SELECT keyid1, paramlistid, paramlistversionid, variantid,  MAX(dataset) as dataset ");
			sbSQL.append("FROM sdidata ");
			sbSQL.append("WHERE sdcid = 'Sample' ");
			sbSQL.append("AND keyid1 IN ('").append(sSelectedSamples.replaceAll(";", "','")).append("') ");;
			sbSQL.append("GROUP BY keyid1, paramlistid, paramlistversionid, variantid ");
			sbSQL.append(") sdi2 ");
			sbSQL.append("ON  sdi1.keyid1=sdi2.keyid1 ");
			sbSQL.append("AND sdi1.paramlistid=sdi2.paramlistid AND sdi1.paramlistversionid=sdi2.paramlistversionid ");
			sbSQL.append("AND sdi1.variantid=sdi2.variantid AND sdi1.dataset=sdi2.dataset AND sdi1.sdcid='Sample' ");
			sbSQL.append("ORDER BY sdi1.keyid1 ");
			DataSet dsDatasetsInfo = qp.getSqlDataSet(sbSQL.toString());
			
			dsDatasetsInfo.showData();
			
			if(dsDatasetsInfo.getRowCount()<=0){
				Logger.logInfo("RemoveLastInstance", "No analysis has been removed.");
				throw new SapphireException("No analysis has been removed.");
			}
			
			DataSet dsDatasetsToRemove = new DataSet();

			String sCurrentParamlistIds;
			String sCurrentParamlistVersions;
			String sCurrentParamlistVariant;
			HashMap<String,String> hmFilter;

			StringBuffer sbMessage;
			StringBuffer sbSampleSuccess;
			StringBuffer sbSampleFail;
			String sSampleSuccess;
			String sSampleFail;
			sbMessage = new StringBuffer("<ul>");
			
			for(int i=0; i<tabSelectedParamlistIds.length; i++){
				sbSampleSuccess = new StringBuffer();
				sbSampleFail = new StringBuffer();
				sSampleSuccess = "";
				sSampleFail ="";
				sbMessage.append("<li>");
				
				sCurrentParamlistIds = tabSelectedParamlistIds[i];
				sCurrentParamlistVersions = tabSelectedParamlistVersions[i];
				sCurrentParamlistVariant = tabSelectedParamlistVariant[i];				

				sbMessage.append("Analysis : ");
				sbMessage.append(sCurrentParamlistIds).append(" | ");
				sbMessage.append(sCurrentParamlistVersions).append(" | ");
				sbMessage.append(sCurrentParamlistVariant).append("<br/>");
				
				hmFilter=new HashMap<String,String>();
				hmFilter.put("paramlistid",sCurrentParamlistIds);
				hmFilter.put("paramlistversionid",sCurrentParamlistVersions);
				hmFilter.put("variantid",sCurrentParamlistVariant);
//				hmFilter.put("s_datasetstatus","Initial");
				
				DataSet dsDatasetsInfoFiltered = dsDatasetsInfo.getFilteredDataSet(hmFilter);
//				dsDatasetsInfoFiltered.showData();
				
				if(dsDatasetsInfoFiltered.getRowCount()<=0){
					isTotallySuccessful=false;
					sbMessage.append("Unsuccessful Samples: ");
					sbMessage.append(sSelectedSamples.replaceAll(";", ", "));
					sbMessage.append("<br/> ");
				}
				
				//Get info to for removal by Dataset 
				if(dsDatasetsInfoFiltered.getRowCount()>0){
					for(int j=0; j<dsDatasetsInfoFiltered.getRowCount(); j++){
						dsDatasetsToRemove.copyRow(dsDatasetsInfoFiltered, j, 1);
						sbSampleSuccess.append(dsDatasetsInfoFiltered.getValue(j, "keyid1", ""));
						sbSampleSuccess.append(";");
					}
					
					if(sbSampleSuccess.length()>0){
						sSampleSuccess = sbSampleSuccess.substring(0, (sbSampleSuccess.lastIndexOf(";")));
						sbMessage.append("Successful Samples: ");
						sbMessage.append(sSampleSuccess.replaceAll(";", ", "));
						sbMessage.append("<br/>");
					}
					
					// get sampleid when removal fails
					String tabSampleSuccess [] = sSampleSuccess.split(";");
					boolean isSuccess=false;
					for(int  j=0; j<tabSelectedSamples.length; j++){
						isSuccess=false;
						for(int  k=0; k<tabSampleSuccess.length; k++){
							
							if(tabSelectedSamples[j].equals(tabSampleSuccess[k])){
								isSuccess = true;
								break;
							}
							
						}
						if(!isSuccess){
							sbSampleFail.append(tabSelectedSamples[j]);
							sbSampleFail.append(";");
						}
					}
					
					if(sbSampleFail.length()>0){
						
					}
					if(sbSampleFail.length()>0){
						if(isTotallySuccessful) { isTotallySuccessful = false;}
						sSampleFail = sbSampleFail.substring(0, (sbSampleFail.lastIndexOf(";")));
						sbMessage.append("Unsuccessful Samples: ");
						sbMessage.append(sSampleFail.replaceAll(";", ", "));
						sbMessage.append("<br/>");
					}
				}
				sbMessage.append("</li>");
			}
			

			sbMessage.append("</ul>");

//			dsDatasetsToRemove.showData();
			
			if(dsDatasetsToRemove.getRowCount()>0){
				ArrayList<DataSet> alDsToRemoveBySmpl = dsDatasetsToRemove.getGroupedDataSets("keyid1");
				
				for(DataSet dsDsToRemoveBySmpl : alDsToRemoveBySmpl){
					PropertyList pl=new PropertyList();
					pl.setProperty("sdcid","Sample");
					pl.setProperty("keyid1",dsDsToRemoveBySmpl.getColumnValues("keyid1",";"));
					pl.setProperty("paramlistid",dsDsToRemoveBySmpl.getColumnValues("paramlistid",";"));
					pl.setProperty("paramlistversionid",dsDsToRemoveBySmpl.getColumnValues("paramlistversionid",";"));
					pl.setProperty("variantid",dsDsToRemoveBySmpl.getColumnValues("variantid",";"));
					pl.setProperty("dataset",dsDsToRemoveBySmpl.getColumnValues("dataset",";"));
					pl.setProperty("forcedelete","Y");
					pl.setProperty("propsmatch","Y");
					this.getActionProcessor().processAction("DeleteDataSet", "1", pl);
				}
				
				String sSampleids = OpalUtil.getUniqueValues(dsDatasetsToRemove.getColumnValues("keyid1", ";"),";");
				
				PropertyList plUpdateDatasetStatus=new PropertyList();
				plUpdateDatasetStatus.setProperty("sdcid","Sample");
				plUpdateDatasetStatus.setProperty("keyid1",sSampleids);
				this.getActionProcessor().processAction("UpdateDatasetStatus", "1", plUpdateDatasetStatus);
				
				PropertyList plSyncSDIDataSetStatus=new PropertyList();
				plSyncSDIDataSetStatus.setProperty("sdcid","Sample");
				plSyncSDIDataSetStatus.setProperty("keyid1",sSampleids);
				this.getActionProcessor().processAction("SyncSDIDataSetStatus", "1", plSyncSDIDataSetStatus);

			}else{
				Logger.logInfo("RemoveLastInstance", "No analysis has been removed.");
				throw new SapphireException("No analysis has been removed.");
			}
			
			if(isTotallySuccessful){
				props.setProperty("sMessage", "Operation Successful");
			}else{
				props.setProperty("sMessage", sbMessage.toString());
			}
		
			
		}catch(Exception e){
			Logger.logError("RemoveLastInstance",new StringBuilder("Exception -> ").append(e.getMessage()).toString());
			throw new SapphireException("RemoveLastInstance",e.getMessage());
		}

		Logger.logInfo("RemoveLastInstance"," ACTION RemoveLastInstance End.");
	}
	
}

package sapphire.custom.danoneworld;

import java.util.HashMap;
import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class DeleteSelDatasetsRS extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	@SuppressWarnings("unchecked")
	public void processAction(PropertyList properties) throws SapphireException{

		Logger.logInfo("DeleteSelDatasetsRS","START DeleteSelDatasetsRS");

		try{

			//GET INPUT PROPERTIES
			//String keyid1 = properties.getProperty("keyid1").replaceAll("&#039", "");
			String keyid1 = properties.getProperty("keyid1");
			String dataset = properties.getProperty("dataset");
			String paramlistid = properties.getProperty("paramlistid");
			String paramlistversionid = properties.getProperty("paramlistversionid");
			String variantid = properties.getProperty("variantid");

			//OPEN CONNECTIONS
			qp = this.getQueryProcessor();
			ap=this.getActionProcessor();
			
			String[] alKeyid1 = keyid1.split(";");
			String[] sParamlistIds = paramlistid.split(";");
			String[] alParamlistVersionIds = paramlistversionid.split(";");
			String[] alVariantIds = variantid.split(";");
			String[] alDataset = dataset.split(";");

			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT keyid1, paramlistid, CAST(paramlistversionid AS NVARCHAR) AS paramlistversionid, variantid, CAST(dataset AS NVARCHAR) AS dataset, s_datasetstatus ");
			sbSQL.append("FROM sdidata ");
			sbSQL.append("WHERE keyid1 IN ('").append(keyid1.replaceAll(";", "','")).append("') ");
			//sbSQL.append("AND dataset IN ('").append(dataset.replaceAll(";", "','")).append("') ");
			DataSet dsAllAnalyses = qp.getSqlDataSet(sbSQL.toString());
			if( Logger.isDebugEnabled() ){
				Logger.logDebug("DeleteSelDatasetsRS", "dsAllAnalyses:");
				dsAllAnalyses.showData();
			}

			DataSet dsAnalysisToDelete = new DataSet();

			for(int i=0; i<sParamlistIds.length; i++){

				HashMap<String, String> hmFilter = new HashMap<String, String>();
				hmFilter.put("keyid1", alKeyid1[i]);
				hmFilter.put("paramlistid", sParamlistIds[i]);
				hmFilter.put("paramlistversionid", alParamlistVersionIds[i]);
				hmFilter.put("variantid", alVariantIds[i]);
				hmFilter.put("dataset", alDataset[i]);
				DataSet dsOneAnalysis = dsAllAnalyses.getFilteredDataSet(hmFilter);
				if( Logger.isDebugEnabled() ){
					Logger.logDebug("DeleteSelDatasetsRS", "dsOneAnalysis:");
					dsOneAnalysis.showData();
				}

				for(int j=0; j<dsOneAnalysis.getRowCount(); j++){
					//Check if one instance of the analysis is at status different than Initial or Cancelled
					if( !dsOneAnalysis.getString(j, "s_datasetstatus", "").equals("Initial") && !dsOneAnalysis.getString(j, "s_datasetstatus", "").equals("Cancelled") ){
						StringBuffer sbMSG = new StringBuffer();
						sbMSG.append("The analysis ").append(sParamlistIds[i]).append(" (").append(alVariantIds[i]).append(")");
						sbMSG.append(" can not be deleted because the status is different than Initial or Cancelled");
						throw new SapphireException(sbMSG.toString());
					}
					else{
						int iNewRow = dsAnalysisToDelete.addRow();
						dsAnalysisToDelete.setString(iNewRow, "keyid1", alKeyid1[i]);
						dsAnalysisToDelete.setString(iNewRow, "paramlistid", sParamlistIds[i]);
						dsAnalysisToDelete.setString(iNewRow, "paramlistversionid", alParamlistVersionIds[i]);
						dsAnalysisToDelete.setString(iNewRow, "variantid", alVariantIds[i]);
						dsAnalysisToDelete.setString(iNewRow, "dataset", alDataset[i]);
					}
				}

			}

			if( Logger.isDebugEnabled() ){
				Logger.logDebug("DeleteSelDatasetsRS", "dsAnalysisToDelete:");
				dsAnalysisToDelete.showData();
			}

			if( dsAnalysisToDelete.getRowCount() != 0){
				for(int i=0; i<dsAnalysisToDelete.getRowCount(); i++){
				ActionBlock ab = new ActionBlock();
				String ActionName = "DeleteSelDatasetsRS";
				ab.setAction(ActionName, "DeleteDataSet", "1");
				ab.setActionProperty(ActionName, "sdcid", "Sample");
				ab.setActionProperty(ActionName, "keyid1", dsAnalysisToDelete.getValue(i, "keyid1"));
				ab.setActionProperty(ActionName, "paramlistid", dsAnalysisToDelete.getValue(i, "paramlistid"));
				ab.setActionProperty(ActionName, "paramlistversionid", dsAnalysisToDelete.getValue(i, "paramlistversionid"));
				ab.setActionProperty(ActionName, "variantid", dsAnalysisToDelete.getValue(i, "variantid"));
				ab.setActionProperty(ActionName, "dataset", dsAnalysisToDelete.getValue(i, "dataset"));
				ab.setActionProperty(ActionName, "forcedelete","N");
				ap.processActionBlock(ab);
				}
			}

		}

		catch(SapphireException e){
			Logger.logError("DELETESELDATASETSRS", e.getMessage());
			throw new SapphireException("DELETESELDATASETSRS", e.getMessage());
		}
		catch(Exception e){
			Logger.logError("DELETESELDATASETSRS", e.getMessage());
			throw new SapphireException("DELETESELDATASETSRS", e.getMessage());
		}

		Logger.logInfo("DeleteSelDatasetsRS", "Action DeleteSelDatasetsRS End.");

	}

}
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

public class DeleteSelSDIWorkItemRS extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	@SuppressWarnings("unchecked")
	public void processAction(PropertyList properties) throws SapphireException{

		Logger.logInfo("DeleteSelSDIWorkItemRS","START DeleteSelSDIWorkItemRS");

		try{

			//GET INPUT PROPERTIES
			String keyid1 = properties.getProperty("keyid1");
			String workiteminstance = properties.getProperty("workiteminstance");
			String workitemid = properties.getProperty("workitemid");
			String workitemversionid = properties.getProperty("workitemversionid");
			

			//OPEN CONNECTIONS
			qp = this.getQueryProcessor();
			ap=this.getActionProcessor();
			
			String[] alKeyid1 = keyid1.split(";");
			String[] sWorkItemid = workitemid.split(";");
			String[] alWorkItemVersionId = workitemversionid.split(";");
			String[] alWorkItemInstance = workiteminstance.split(";");

			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT keyid1, workitemid, CAST(workitemversionid AS NVARCHAR) AS workitemversionid, CAST(workiteminstance AS NVARCHAR) AS workiteminstance, workitemstatus ");
			sbSQL.append("FROM sdiworkitem ");
			sbSQL.append("WHERE keyid1 IN ('").append(keyid1.replaceAll(";", "','")).append("') ");
			DataSet dsAllAnalysesGroup = qp.getSqlDataSet(sbSQL.toString());
			if( Logger.isDebugEnabled() ){
				Logger.logDebug("DeleteSelSDIWorkItemRS", "dsAllAnalysesGroup:");
				dsAllAnalysesGroup.showData();
			}

			DataSet dsAnalysisGroupToDelete = new DataSet();

			for(int i=0; i<sWorkItemid.length; i++){

				HashMap<String, String> hmFilter = new HashMap<String, String>();
				hmFilter.put("keyid1", alKeyid1[i]);
				hmFilter.put("workitemid", sWorkItemid[i]);
				hmFilter.put("workitemversionid", alWorkItemVersionId[i]);
				hmFilter.put("workiteminstance", alWorkItemInstance[i]);
				DataSet dsOneAnalysisG = dsAllAnalysesGroup.getFilteredDataSet(hmFilter);
				if( Logger.isDebugEnabled() ){
					Logger.logDebug("DeleteSelSDIWorkItemRS", "dsOneAnalysisG:");
					dsOneAnalysisG.showData();
				}

				for(int j=0; j<dsOneAnalysisG.getRowCount(); j++){
					//Check if one instance of the analysis group is at status different than Initial or Cancelled
					if( !dsOneAnalysisG.getString(j, "workitemstatus", "").equals("Initial") && !dsOneAnalysisG.getString(j, "workitemstatus", "").equals("Cancelled") ){
						StringBuffer sbMSG = new StringBuffer();
						sbMSG.append("The analysis ").append(sWorkItemid[i]);
						sbMSG.append(" can not be deleted because the status is different than Initial or Cancelled");
						throw new SapphireException(sbMSG.toString());
					}
					else{
						int iNewRow = dsAnalysisGroupToDelete.addRow();
						dsAnalysisGroupToDelete.setString(iNewRow, "keyid1", alKeyid1[i]);
						dsAnalysisGroupToDelete.setString(iNewRow, "workitemid", sWorkItemid[i]);
						dsAnalysisGroupToDelete.setString(iNewRow, "workitemversionid", alWorkItemVersionId[i]);
						dsAnalysisGroupToDelete.setString(iNewRow, "workiteminstance", alWorkItemInstance[i]);
					}
				}

			}

			if( Logger.isDebugEnabled() ){
				Logger.logDebug("DeleteSelSDIWorkItemRS", "dsAnalysisToDelete:");
				dsAnalysisGroupToDelete.showData();
			}

			if( dsAnalysisGroupToDelete.getRowCount() != 0){
				for(int i=0; i<dsAnalysisGroupToDelete.getRowCount(); i++){
				ActionBlock ab = new ActionBlock();
				String ActionName = "DeleteSelSDIWorkItemRS";
				ab.setAction(ActionName, "DeleteSDIWorkItem", "1");
				ab.setActionProperty(ActionName, "sdcid", "Sample");
				ab.setActionProperty(ActionName, "keyid1", dsAnalysisGroupToDelete.getValue(i, "keyid1"));
				ab.setActionProperty(ActionName, "workitemid", dsAnalysisGroupToDelete.getValue(i, "workitemid"));
				ab.setActionProperty(ActionName, "workitemversionid", dsAnalysisGroupToDelete.getValue(i, "workitemversionid"));
				ab.setActionProperty(ActionName, "workiteminstance", dsAnalysisGroupToDelete.getValue(i, "workiteminstance"));
				ab.setActionProperty(ActionName, "forcedelete","Y");
				ab.setActionProperty(ActionName, "cascadedeletes","Y");
				ap.processActionBlock(ab);
				}
			}

		}

		catch(SapphireException e){
			Logger.logError("DeleteSelSDIWorkItemRS", e.getMessage());
			throw new SapphireException("DeleteSelSDIWorkItemRS", e.getMessage());
		}
		catch(Exception e){
			Logger.logError("DeleteSelSDIWorkItemRS", e.getMessage());
			throw new SapphireException("DeleteSelSDIWorkItemRS", e.getMessage());
		}

		Logger.logInfo("DeleteSelSDIWorkItemRS", "Action DeleteSelSDIWorkItemRS End.");

	}

}
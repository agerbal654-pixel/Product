package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class RevertRequestsStatusesToInProgress extends BaseAction{


/**
 * 
 * <p>This action is used for button 'Revert To In Progress' on Manage all requests tramestop</p>
 * <p>Web Page: RequestSearchList (U)</p>
 *
 * @version <BR>$Author: dsoares $
 * 			<BR>$version: 1.0 $
 * 			<BR>$Data: 30/09/2019 $
 *
 */
	public void processAction(PropertyList props) throws SapphireException {
		try{
			Logger.logInfo("RevertRequestsStatusesToInProgress","----------------- ACTION RevertRequestsStatusesToInProgress START ----------------");

			HashMap<String,String> hmFilter =null;
			String sRequestIDs = props.getProperty("s_requestid","");

			if(sRequestIDs.equals("")){
				Logger.logError("RevertRequestsStatusesToInProgress","No value selected. Action aborted.");
				throw new SapphireException("No value selected. Action aborted.");
			}

			StringBuffer sbSQL=new StringBuffer("");
			sbSQL.append("SELECT s_requestid, requeststatus ");
			sbSQL.append("FROM s_request ");
			sbSQL.append("WHERE s_request.s_requestid IN ('").append(sRequestIDs.replaceAll(";","','")).append("') ").toString();
			DataSet dsRequest=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

			if(dsRequest.getRowCount()>0){
				hmFilter=new HashMap<String,String>();
				hmFilter.put("requeststatus", "Closed");
				DataSet dsRequestClosed=dsRequest.getFilteredDataSet(hmFilter);

				if(dsRequest.getRowCount()==dsRequestClosed.getRowCount()){
					dsRequest.addColumn("u_closed_by",DataSet.STRING);
					dsRequest.addColumn("u_closed_date",DataSet.STRING);

					for(int i=0;i<dsRequest.getRowCount();i++){
						dsRequest.setString(i, "u_closed_by",sapphire.action.BaseAction.NULL);
						dsRequest.setString(i, "u_closed_date",sapphire.action.BaseAction.NULL);
						dsRequest.setString(i, "requeststatus","InProgress");
					}

					PropertyList pl = new PropertyList();
					pl.setProperty("sdcid", "Request");
					pl.setProperty("keyid1",dsRequest.getColumnValues("s_requestid", ";"));
					pl.setProperty("requeststatus", dsRequest.getColumnValues("requeststatus", ";"));
					pl.setProperty("u_closed_by", dsRequest.getColumnValues("u_closed_by", ";"));
					pl.setProperty("u_closed_date", dsRequest.getColumnValues("u_closed_date", ";"));
					pl.setProperty("propsmatch","Y");
					getActionProcessor().processAction("EditSDI", "1", pl);

				}else{
					Logger.logError("RevertRequestsStatusesToInProgress","The status of at least one of the selected requests is not Closed. The action will be reverted.");
					throw new SapphireException("Action Error","The status of at least one of the selected requests is not Closed. The action will be reverted.");
				}

			}
		}
		catch(SapphireException se){
			Logger.logError("RevertRequestsStatusesToInProgress", new StringBuffer("Error : ").append(se.getMessage()));
			throw new SapphireException(se);
		}
		catch(Exception e){
			Logger.logError("RevertRequestsStatusesToInProgress", new StringBuffer("Error ").append(e.getMessage()));
			throw new SapphireException(e);
		}

		Logger.logInfo("RevertRequestsStatusesToInProgress","----------------- ACTION RevertRequestsStatusesToInProgress END ----------------");

	}
}
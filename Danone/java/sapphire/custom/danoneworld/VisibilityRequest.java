package sapphire.custom.danoneworld;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;



public class VisibilityRequest extends sapphire.action.BaseAction {

	private QueryProcessor query= null;
	private ActionProcessor action = null;

	public int processAction(String actionid, String actionversionid, java.util.HashMap properties){


		info("**************** Action visibility request start*******");
		query = this.getQueryProcessor();
		action = this.getActionProcessor();

		StringBuilder msg = new StringBuilder(200);
		int valid= SUCCESS;
		String status =(String)properties.get("status");
		info("status= ",status);
		String requestlist = (String)properties.get("keyid1");
		info("keyid1= ",requestlist);
		String[] request=StringUtil.split(requestlist, ";");
		for (int i=0; i<request.length; i++){
			info("request[index]", request[i]);
			String sql = new StringBuilder(" select u_requester_site, u_recipient_site ")
					.append("from s_request ")
					.append("where s_requestid = '").append(request[i]).append("'").toString();
			DataSet dsSite = query.getSqlDataSet (sql);
			dsSite.showData();

			String site="";
			String requester_site = dsSite.getString(0,"u_requester_site","");

			//when status change to Initial
			if (status.equals("Initial") ){
				if (!requester_site.equals(""))
					site=requester_site;
			}

			//when status change to Confirmed
			if (status.equals("Confirmed")){
				String recipient_site = dsSite.getString(0,"u_recipient_site","");

				if (!requester_site.equals("") && !recipient_site.equals("")){
					//Search virtual department
					String sql1 = new StringBuilder("select departmentid from department ")
					.append("where u_requestersite='").append(requester_site).append("' and u_recipientsite ='").append(recipient_site).append("' ").toString();
					DataSet dsDepartment = query.getSqlDataSet(sql1);
					dsDepartment.showData();

					site=dsDepartment.getString(0, "departmentid", "");

					if (site.equals("")){
						msg.append("The virtual department between ").append(requester_site).append(" and ").append(recipient_site).append(" doesn't exist. ")
						.append("Impossible to update visibility for request ").append(request[i]).append(".<br>");
						Logger.logInfo(new StringBuilder("***** CUST_INFO : Virtual department between ").append(requester_site).append(" and ").append(recipient_site).append(" doesn't exist.").toString());
						valid=FAILURE;
						continue;
					}
				}
				else {
					msg.append("The fields Requester Site and/or Recipient Site are empty for request ").append(request[i]).append(". ")
							.append("Impossible to update visibility for request ").append(request[i]).append(".<br>");
					Logger.logInfo(new StringBuilder("***** CUST_INFO : Fields Requester Site and/or Recipient Site are empty for request ").append(request[i]).toString());
					valid=FAILURE;
					continue;
				}
			}

			if (!site.equals("")){
				//Update securitydepartment for request visibility
				try{
					ActionBlock ab = new ActionBlock();
					ab.setAction("EditSecurityRequest", "EditSDI", "1");
					ab.setActionProperty("EditSecurityRequest","sdcid","Request");
					ab.setActionProperty("EditSecurityRequest","keyid1",request[i]);
					ab.setActionProperty("EditSecurityRequest","securitydepartment",site);
					action.processActionBlock(ab);

				}
				catch (ActionException e){
					Logger.logInfo(new StringBuilder("***** CUST_INFO : ERROR securitydepartment modification for request ").append(request[i]).toString());
					msg.append("Impossible to update visibility for request ").append(request[i]).append(".<br>");

					setError("ERROR", new StringBuilder("ACTION VisibilityRequest ERROR : ").append(msg).toString());

					return FAILURE ;

				}

				//Search samples linked to the request
				String sql2 = new StringBuilder("select s_sampleid from s_sample where requestid='").append(request[i]).append("'").toString();
				DataSet dsSample = query.getSqlDataSet(sql2);
				dsSample.showData();

				if (dsSample.getRowCount()!=0){
					StringBuilder sampleids = new StringBuilder();
					StringBuilder sites = new StringBuilder();
					for (int j=0; j<dsSample.getRowCount(); j++){
						sampleids.append(";").append(dsSample.getString(j, "s_sampleid", "")).toString();
						sites.append(";").append(site);
					}
					sampleids=sampleids.deleteCharAt(1);
					sites=sites.deleteCharAt(1);

					//Update securitydepartment for sample visibility
					try{
						ActionBlock ab = new ActionBlock();
						ab.setAction("EditSecurityRequest", "EditSDI", "1");
						ab.setActionProperty("EditSecurityRequest","sdcid","Sample");
						ab.setActionProperty("EditSecurityRequest","keyid1",sampleids.toString());
						ab.setActionProperty("EditSecurityRequest","securitydepartment",sites.toString());
						action.processActionBlock(ab);

					}
					catch (ActionException e){
						info("ERROR securitydepartment modification for samples of request ", request[i]);
						msg.append("Impossible to update visibility for samples of the request ").append(request[i]).append(".<br>");

						setError("ERROR", new StringBuilder("ACTION VisibilityRequest ERROR : ").append(msg).toString());

						return FAILURE;
					}
				}

			}

		}

		return valid;
	}

	private final void info(String msg){
		logger.info(new StringBuilder("******* CUST-INFO : ").append(msg).toString());
	}

	private final void info(String title, String msg){
		logger.info(new StringBuilder("******* CUST-INFO : ").append(title).append(" = ").append(msg).toString());
	}
}

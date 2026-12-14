package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

public class AddCapTest extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList properties) throws SapphireException{

		info("----------------- ACTION AddCapTest START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		String capTest = (String) properties.get("keyid1");
		String capTrial = properties.getProperty("captrialid");

		if(capTrial.length() == 0){
			error("Unable to get CapTrial ID.");
		}
		
		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append(" SELECT U_CAPTESTID, CAPTESTDESC, QUANTITY, PROTOCOLNUMBER ");
		sbSQL.append(" FROM U_CAPTEST ");
		sbSQL.append(" WHERE U_CAPTESTID IN ('").append(capTest.replaceAll(";", "','")).append("') ");
		sbSQL.append(" AND U_CAPTESTID NOT IN (select u_captrial_test.u_captestid from u_captrial_test where u_captrial_test.u_captrialid ='").append(capTrial).append("')");
		
		DataSet dsCapTest = qp.getSqlDataSet(sbSQL.toString());
		

		info("********CUST INFO: dsCapTest ");
		dsCapTest.showData();

		if (dsCapTest.getRowCount() > 0) {

			ActionBlock ab = new ActionBlock();
			
			for (int i = 0; i < dsCapTest.getRowCount(); i++) {
				
				try{
					String ActionName = "AddCapTest"+i;
					ab.setAction(ActionName, "AddSDIDetail", "1");
					ab.setActionProperty(ActionName,"sdcid", "CapTrial");
					ab.setActionProperty(ActionName,"keyid1",capTrial);
					ab.setActionProperty(ActionName,"linkid","u_captrial_test_link");
					ab.setActionProperty(ActionName,"u_captestid", dsCapTest.getValue(i, "U_CAPTESTID"));
					ab.setActionProperty(ActionName,"quantity", dsCapTest.getValue(i, "QUANTITY"));

				} catch(ActionException ae){
					exception(ae);
				}
			}
			
			if(ab.getActionCount() > 0)
				ap.processActionBlock(ab);

		}
		
		info("----------------- ACTION AddCapTest END ----------------");
	}
	
	private void error(String msg) {
		info(msg);
		setError(msg);
	}

	private void exception(Exception e) {
		info(e.getMessage());
		e.printStackTrace();
		setError(e.getMessage());
	}

	private void info(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

}

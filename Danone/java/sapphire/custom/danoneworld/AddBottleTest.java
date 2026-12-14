package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

public class AddBottleTest extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList properties) throws SapphireException{

		info("----------------- ACTION AddBottleTest START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		String bottleTest = (String)properties.get("keyid1");
		String bottleTrial = properties.getProperty("bottletrialid");
		
		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append(" SELECT U_BOTTLETESTID, BOTTLETESTDESC, QUANTITY, PROTOCOLNUMBER ");
		sbSQL.append(" FROM U_BOTTLETEST ");
		sbSQL.append(" WHERE U_BOTTLETESTID IN ('").append(bottleTest.replaceAll(";", "','")).append("') ");
		sbSQL.append(" AND U_BOTTLETESTID NOT IN (select u_bottletrial_test.U_BOTTLETESTID from u_bottletrial_test where u_bottletrial_test.u_bottletrialid ='").append(bottleTrial).append("')");
		
		DataSet dsBottleTest = qp.getSqlDataSet(sbSQL.toString());

		info("********CUST INFO: dsBottleTest ");
		dsBottleTest.showData();
		
		ActionBlock ab = new ActionBlock();
		
		for (int i = 0; i < dsBottleTest.getRowCount() ; i++) {
			
			try{
				String ActionName = "AddBottleTest"+i;
				ab.setAction(ActionName, "AddSDIDetail", "1");
				ab.setActionProperty(ActionName,"sdcid", "BottleTrial");
				ab.setActionProperty(ActionName,"keyid1",bottleTrial);
				ab.setActionProperty(ActionName,"linkid","u_bottletrial_test_link");
				ab.setActionProperty(ActionName,"u_bottletestid", dsBottleTest.getValue(i, "U_BOTTLETESTID"));
				ab.setActionProperty(ActionName,"quantity", dsBottleTest.getValue(i, "QUANTITY"));

			} catch(ActionException ae){
				exception(ae);
			}
		}
		
		if(ab.getActionCount() > 0)
			ap.processActionBlock(ab);


		info("----------------- ACTION AddBottleTest END ----------------");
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

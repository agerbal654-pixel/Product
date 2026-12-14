package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.action.BaseSDCRules;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;


public class SupplierSite extends BaseSDCRules {


	public boolean requiresBeforeEditImage(){
		return true;
	}


	public void preDelete(String rsetid, PropertyList actionProps) throws SapphireException {
		info("Method preDelete START");

		String sSupplierSiteIds =actionProps.getProperty("keyid1");
		StringBuffer sbSQL=new StringBuffer("SELECT distinct u_erpcodeid FROM u_erpcode ")
		.append("WHERE u_erpcode.u_keyid1 in ('").append(sSupplierSiteIds.replaceAll(";","','")).append("') ")
		.append(" AND u_sdcid = 'SupplierSite'");
		DataSet dsERPCode = getQueryProcessor().getSqlDataSet(sbSQL.toString());

		dsERPCode.showData();

		if(dsERPCode.getRowCount()>0){
			ActionBlock ab = new ActionBlock();
			String ActionName = "DeleteERPCode";

			ab.setAction(ActionName,"DeleteSDI","1");
			ab.setActionProperty(ActionName,"sdcid","ERPCode");
			ab.setActionProperty(ActionName,"keyid1",dsERPCode.getColumnValues("u_erpcodeid",";"));
			getActionProcessor().processActionBlock(ab);
		}

		info("Method preDelete END");
	}


	final void info(String title, String msg) {
		info(new StringBuilder(title).append(" = ").append(msg).toString());
	}

	private void info(Object... o) {
		CustomLogUtil.info("SupplierSite", o);
	}


}

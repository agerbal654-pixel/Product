package sapphire.custom.danoneworld.rules;


import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;



public class InvoicContact extends BaseSDCRules{

	private QueryProcessor qp;

	public void preAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		Logger.logInfo("***** CUST_INFO : Business Rule InvoicContact preAdd...");
		qp = getQueryProcessor();

		DataSet dsCreate = sdidata.getDataset("primary");
		Logger.logInfo("***** CUST_INFO : dsContact");
		dsCreate.showData();

		for(int i=0;i<dsCreate.getRowCount();i++){
			String request = dsCreate.getValue(i,"request", "");
			String user = dsCreate.getValue(i,"userid", "");
			String query = new StringBuilder("select u_invoiccontactid, userid from u_invoiccontact ")
					.append("where request='").append(request).append("' and userid='").append(user).append("'").toString();
			DataSet dscontact = qp.getSqlDataSet(query);
			Logger.logInfo("***** CUST_INFO : dscontact");
			dscontact.showData();

			if (dscontact.getRowCount()>0){
				for(int j=0;j<dscontact.getRowCount();j++){
					setError("Invoice Recipient",TYPE_VALIDATION, new StringBuilder("User ").append(dscontact.getValue(j,"userid", "")).append(" is already an invoice recipient. ").toString());
				}
			}
		}

	}
}

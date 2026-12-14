package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.Logger;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

public class AddSampleToPallet extends BaseAction {
	QueryProcessor qp = null;
	ActionProcessor ap = null;

	public void processAction(PropertyList props) throws SapphireException{
		Logger.logInfo("AddSampleToPalet", "Action AddSampleToPalet Start...");

		String sPalletids = props.getProperty("u_palletid");
		//String [] tabBatchids = props.getProperty("batchid").split(";");
		String sSampletemplateid = props.getProperty("sampletemplateid");
		StringBuffer sbSucessMessage = new StringBuffer();

		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();

		//Mantis 21854
		String sqlProduct="select productid from s_sample where s_sampleid='"
			+sSampletemplateid+"' and productid is not null";
		DataSet dsProduct=qp.getSqlDataSet(sqlProduct);
		
		//Global query
		String sqlGlobalQuery="select u_palletid, s_batchid, u_production_line, productid, productversionid from u_pallet left join s_batch on s_batchid=batchid where u_palletid in ('"+
				sPalletids.replaceAll(";", "','")+"') ";
		DataSet dsPallet=qp.getSqlDataSet(sqlGlobalQuery);
		

		for(int i=0; i<dsPallet.getRowCount(); i++){
			
			String sSamplePoint=dsPallet.getString(i, "u_production_line","");
			

			PropertyList plProps = new PropertyList();

			plProps.setProperty("sdcid", "Sample");
			plProps.setProperty("u_palletid", dsPallet.getString(i,"u_palletid",""));
			plProps.setProperty("batchid", dsPallet.getString(i,"s_batchid",""));
			plProps.setProperty("samplepointid",sSamplePoint);
			plProps.setProperty("collectiondt","N");
			plProps.setProperty("templateid", sSampletemplateid);			
			if (dsProduct.getRowCount()==0){
				String sProductBatch=dsPallet.getString(i, "productid","NULLVALUE");
				if (!sProductBatch.equals("NULLVALUE")){
					plProps.setProperty("productid",dsPallet.getString(i,"productid",""));
					plProps.setProperty("productversionid",dsPallet.getString(i,"productversionid",""));
				}
			}


			this.getActionProcessor().processAction("AddSDI", "1", plProps);

			String sNewSampleid = plProps.getProperty("newkeyid1");

			sbSucessMessage.append("<br />");
			sbSucessMessage.append("New Sample: ").append(sNewSampleid);
			sbSucessMessage.append(" added to the pallet: ").append(dsPallet.getString(i,"u_palletid",""));

		}

		props.setProperty("message", sbSucessMessage.toString());

		Logger.logInfo("AddSampleToPalet", "Action AddSampleToPalet End.");
	}
}

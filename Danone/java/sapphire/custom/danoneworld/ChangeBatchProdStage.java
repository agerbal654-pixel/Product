package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class ChangeBatchProdStage extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public int processAction(String actionid, String actionversionid, HashMap properties){

		message("----------------- ACTION ChangeBatchProdStage START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		String batchid = properties.get("keyid1")==null?"":(String)properties.get("keyid1");
		String prodStage = properties.get("u_productionstage")==null?"":(String)properties.get("u_productionstage");
		String fromincidentbutton = properties.get("fromincidentbutton")==null?"":(String)properties.get("fromincidentbutton");
		
		if(!fromincidentbutton.equals("Y")){
			fromincidentbutton = "N";
		}

		if(batchid.length()==0){
			error("BatchId can't be retrieved.");
			return FAILURE;
		}

		//Get information about selected well
		DataSet dsBatch=qp.getSqlDataSet(
				new StringBuilder("SELECT productid FROM s_batch b, s_product p ")
				.append("WHERE b.s_batchid IN ('").append(batchid.replaceAll(";", "','")).append("') ")
				.append("AND b.productid = p.s_productid ")
				.append("AND p.u_producttype NOT IN ('Semi Finished','Finished','Intermediate') ").toString());
		message("********CUST INFO: dsBatch ");
		dsBatch.showData();

		int nbRow = dsBatch.getRowCount();
		if(nbRow > 0){
			error("Edition of production stage for batch of other type than 'Semi Finished', 'Finished' or 'Intermediate' is not allowed.");
			properties.put("message", "Operation Unsuccessful");
			return FAILURE;
		}
		else{
			logger.info(new StringBuilder("batchid = ").append(batchid).toString());
			logger.info(new StringBuilder("prodStage = ").append(prodStage).toString());

			String [] tabBatchId = batchid.split(";");
			String [] tabProdStage = prodStage.split(";");
			try{

				DataSet dsStageChange = new DataSet();
				for(int i=0;i<tabBatchId.length;i++){
					DataSet dsBatchValues = qp.getSqlDataSet(new StringBuilder("SELECT batchstatus, u_productionstage FROM s_batch WHERE s_batchid='").append(tabBatchId[i]).append("' ").toString());
					String sBatchStatus = dsBatchValues.getValue(0, "batchstatus", "");
					String sBatchProdStage = dsBatchValues.getValue(0, "u_productionstage", "");

					logger.info("sBatchStatus",sBatchStatus);
					logger.info("sBatchProdStage",sBatchProdStage);
					logger.info("tabProdStage[i]",tabProdStage[i]);

					if(!tabProdStage[i].equals(sBatchProdStage)
							&& tabProdStage[i].length()!=0
							&& !sBatchStatus.equals("P")
							&& !sBatchStatus.equals("A")
							&& !sBatchStatus.equals("R")
							&& !sBatchStatus.equals("AWD")
							&& !sBatchStatus.equals("AWC")){
						int newRow = dsStageChange.addRow();
						dsStageChange.setString(newRow, "s_batchid", tabBatchId[i]);
					}
				}


				String ActionName="EditBatchProdStage";
				ActionBlock ab=new ActionBlock();
				ab.setAction(ActionName,"EditSDI","1");
				ab.setActionProperty(ActionName,"sdcid","Batch");
				ab.setActionProperty(ActionName,"keyid1",batchid);
				ab.setActionProperty(ActionName,"u_productionstage",prodStage);
				ap.processActionBlock(ab);

				logger.info("dsStageChange : ");
				dsStageChange.showData();
				
				StringBuffer sMsgAfterControlPlan = new StringBuffer();
				if(dsStageChange.getRowCount()!=0){

					ab = new ActionBlock();
					ab.setAction("executeControlPlan", "ExecuteControlPlan", "1");
					ab.setActionProperty("executeControlPlan", "keyid1", dsStageChange.getColumnValues("s_batchid", ";"));
					ab.setActionProperty("executeControlPlan", "fromincidentbutton", fromincidentbutton);
					ap.processActionBlock(ab);

					String newKeyId1 = ab.getActionProperty("executeControlPlan", "newkeyid1")==null?"":ab.getActionProperty("executeControlPlan", "newkeyid1");
					if(newKeyId1.length()==0){
						sMsgAfterControlPlan.append("No sample were created.");
					}else{
						sMsgAfterControlPlan.append("Sample(s) ").append(newKeyId1).append(" were created.");
					}
					
					String sNewincident = ab.getActionProperty("executeControlPlan", "newincidentid")==null?"":ab.getActionProperty("executeControlPlan", "newincidentid");
					if(sNewincident.length()>0){
						if(!sMsgAfterControlPlan.toString().equals("")) {
							sMsgAfterControlPlan.append("\n");
						}
						sMsgAfterControlPlan.append("Incident(s) ").append(sNewincident).append(" were created.");
						sMsgAfterControlPlan.append("<script> window.open('rc?command=page&page=LV_IncdtActiveMaint&keyid1=").append(sNewincident).append("&sdcid=LV_Incdt','_blank');</script>");
					}
					

					ab = new ActionBlock();
					ab.setAction("SyncSDIBatchStatus", "SyncSDIBatchStatus", "1");
					ab.setActionProperty("SyncSDIBatchStatus", "keyid1", dsStageChange.getColumnValues("s_batchid", ";"));
					ap.processActionBlock(ab);
				}
				else{
					sMsgAfterControlPlan.append("No sample were created");
				}
				properties.put("message", sMsgAfterControlPlan.toString());
				properties.put("newincidentids", sMsgAfterControlPlan.toString());

			}
			catch(ActionException ae){
				exception(ae);
				return FAILURE;
			}
		}

		message("----------------- ACTION ChangeBatchProdStage END ----------------");
		return SUCCESS;
	}

	private void error(String msg) {
		message(msg);
		setError(msg);
	}

	private void exception(Exception e) {
		message(e.getMessage());
		e.printStackTrace();
		setError(e.getMessage());
	}

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * et dans le journal si la création de celui-ci à été réussie.
	 * @param String msg le message
	 */
	final void message(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

	final void message(String title, String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(title).append(" : ").append(msg).toString());
	}

}

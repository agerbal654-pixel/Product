package sapphire.custom.danoneworld;


import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;




/**
 * <B>Description:</B> This action is used to change the status of sample where samplestatus is 'Ready for lab'
 * and preparation status is 'Yes' at started
 *
 * @author: TAMISIER Pauline
 * @creation: 2009/10/21
 */


public class QCBatchPostSave extends sapphire.action.BaseAction {

	public int processAction(String actionid, String actionversionid, java.util.HashMap properties) {

		logger.info("***** CUST_INFO : Business rule QCBatch postadd start");
		ActionProcessor ap=getActionProcessor();
		QueryProcessor qp=getQueryProcessor();

		String keyid1=(String)properties.get("keyid1");
		String QCBatchID = keyid1.replaceAll(";", "','");

		DataSet dsSample = qp.getSqlDataSet(
				new StringBuilder("select distinct s_sample.s_sampleid ")
				.append("from s_sample, sdidata ")
				.append("where s_sample.s_sampleid=sdidata.keyid1 ")
				.append("and sdidata.s_qcbatchid=s_qcbatchid ")
				.append("and s_sample.u_prep_required_flag='Y' ")
				.append("AND s_sample.u_start_testing_dt IS NULL ")
				.append("and s_qcbatchid IN ('").append(QCBatchID).append("' )").toString());

		logger.info("******** CUST_INFO : dsSample");
		dsSample.showData();

		String utilisateur = connectionInfo.getSysuserId();

		logger.info(new StringBuilder("****** : SamplegetRowcount ").append(dsSample.getRowCount()).toString());

		if (dsSample.getRowCount()!=0){
			for (int i=0; i<dsSample.getRowCount(); i++){

				String sampleid	= dsSample.getString(i, "s_sampleid","");
				try {
					ActionBlock editStatus = new ActionBlock();
					editStatus.setAction("editStatus","EditSDI","1");
					editStatus.setActionProperty("editStatus","sdcid","Sample");
					editStatus.setActionProperty("editStatus","keyid1",sampleid);
					editStatus.setActionProperty("editStatus","u_preparation_status","Started");
					editStatus.setActionProperty("editStatus","u_start_testing_dt","N");
					editStatus.setActionProperty("editStatus","u_start_testing_by",utilisateur);

					ap.processActionBlock(editStatus);
				}

				catch (ActionException e) {
					logger.info("***** CUST_INFO : ERROR in SampleStarted");
					setError(new StringBuilder("Impossible to change the preparation status.").append(e.getMessage()).toString());
					return FAILURE;
				}
			}
		}

		return SUCCESS;
	}
}












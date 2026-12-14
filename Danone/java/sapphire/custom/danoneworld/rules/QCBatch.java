package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;


public class QCBatch extends BaseSDCRules {

	QueryProcessor qp;

	public void preAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		info("Business rule QCBatch preAdd START");

		qp = getQueryProcessor();
		DataSet dsQCBatch = sdiData.getDataset("primary");
		for(int i=0;i<dsQCBatch.getRowCount();i++){
			DataSet dsQCMethod = qp.getSqlDataSet(
					new StringBuilder("SELECT u_auto_review_flag FROM s_qcmethod WHERE s_qcmethodid='")
					.append(dsQCBatch.getValue(i, "qcmethodid", "")).append("' ").toString());
			dsQCBatch.setString(i, "u_auto_review_flag", dsQCMethod.getValue(0, "u_auto_review_flag", ""));
		}

		info("Business rule QCBatch preAdd END");
	}

	public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {

		info("Business rule QCBatch postadd START");
		ActionProcessor ap=getActionProcessor();
		QueryProcessor qp=getQueryProcessor();
		DataSet dsQCBatch = sdiData.getDataset("primary");
		dsQCBatch.showData();

		String QCBatchID = dsQCBatch.getString(0, "s_qcbatchid", "");

		DataSet dsSample = qp.getSqlDataSet(
				new StringBuilder("select distinct s_sample.s_sampleid ")
				.append("from s_sample, sdidata ")
				.append("where s_sample.s_sampleid=sdidata.keyid1 ")
				.append("and sdidata.s_qcbatchid=s_qcbatchid ")
				.append("and s_sample.u_prep_required_flag='Y' ")
				.append("and s_sample.u_preparation_status='Ready for lab'")
				.append("and s_qcbatchid IN ('").append(QCBatchID).append("') ").toString());

		info("dsSample");
		dsSample.showData();

		String utilisateur = connectionInfo.getSysuserId();

		info(new StringBuilder("SamplegetRowcount ").append(dsSample.getRowCount()).toString());

		if (dsSample.getRowCount()!=0){
			for (int i=0; i<dsSample.getRowCount(); i++){

				String sampleid	= dsSample.getString(0, "s_sampleid","");
				logger.info("****** CUST_INFO : sampleid");

				ActionBlock editStatus = new ActionBlock();
				editStatus.setAction("editStatus","EditSDI","1");
				editStatus.setActionProperty("editStatus","sdcid","Sample");
				editStatus.setActionProperty("editStatus","keyid1",sampleid);
				editStatus.setActionProperty("editStatus","u_preparation_status","Started");
				editStatus.setActionProperty("editStatus","u_start_testing_dt","N");
				editStatus.setActionProperty("editStatus","u_start_testing_by",utilisateur);

				ap.processActionBlock(editStatus);
			}
		}
		info("Business rule QCBatch postadd END");
	}

	public void preEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		info("Business rule QCBatch postEdit START");

		qp = getQueryProcessor();

		DataSet dsQCBatch = sdiData.getDataset("primary");
		dsQCBatch.showData();

		for(int i=0;i<dsQCBatch.getRowCount();i++){
			String qcbatchStatus = dsQCBatch.getValue(i,"qcbatchstatus","");
			if(qcbatchStatus.equals("Completed")){
				DataSet dsQCBatchDB = qp.getSqlDataSet(
						new StringBuilder("SELECT u_auto_review_flag FROM s_qcbatch WHERE s_qcbatchid='")
						.append(dsQCBatch.getValue(i, "s_qcbatchid","")).append("' ").toString());
				if(dsQCBatchDB.getValue(0, "u_auto_review_flag", "").equals("Y")){
					dsQCBatch.setString(i, "qcbatchstatus", "Reviewed");
				}
			}
		}


		info("Business rule QCBatch postEdit END");
	}

	final void info(String msg){
		logger.info(new StringBuilder("******** CUST-INFO : ").append(msg).toString());
	}

}












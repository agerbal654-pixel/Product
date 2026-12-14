package sapphire.custom.danoneworld;

import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.TimeZone;

import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.accessor.SequenceProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class AddRequestFromTmpl extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public int processAction(String actionid, String actionversionid, HashMap properties){

		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();

		info("----------------- ACTION AddRequestFromTmpl START ----------------");

		String requestId = properties.get("requestid")==null?"":(String)properties.get("requestid");

		if(requestId.length()==0){
			error("No request id has been retrieved.");
			return FAILURE;
		}

		TimeZone tz = TimeZone.getTimeZone(connectionInfo.getTimeZone());
		Date now = new Date();
		SequenceProcessor sp = this.getSequenceProcessor();

		//Get information about selected well
		DataSet dsSamples=qp.getSqlDataSet(
				new StringBuilder("SELECT s_sampleid, numcopies FROM u_requestsample WHERE s_requestid = '").append(requestId).append("' ").toString());
		info("********CUST INFO: dsSamples ");
		dsSamples.showData();

		try{
			//Request key generation rule : RQ-yymm-000000
			DateFormat dfRequest = new SimpleDateFormat ("yyMM" );
			dfRequest.setTimeZone(tz);
			StringBuilder requestCurrentTime = new StringBuilder(dfRequest.format(now));
			StringBuilder sRequestNewKeyid1 = new StringBuilder("RQ-");
			int numSeq = 1;
			sRequestNewKeyid1.append(requestCurrentTime).append("-");
			numSeq = sp.getSequence("request", requestCurrentTime.toString(), 1, 1);

			DecimalFormat df2 = new DecimalFormat("000000");
			sRequestNewKeyid1.append(df2.format(numSeq));

			String ActionName = new StringBuilder("AddRequest").toString();
			ActionBlock ab=new ActionBlock();
			ab.setAction(ActionName,"AddSDI","1");
			ab.setActionProperty(ActionName,"sdcid","Request");
			ab.setActionProperty(ActionName,"templateid",requestId);
			ab.setActionProperty(ActionName,"keyid1",sRequestNewKeyid1.toString());
			ab.setActionProperty(ActionName,"overrideautokey","Y");
			ap.processActionBlock(ab);
			String newRequestId = ab.getActionProperty(ActionName, "newkeyid1");

			//Sample key generation rule : S-yymmdd-00000
			DateFormat dfSample = new SimpleDateFormat ("yyMMdd" );
			dfSample.setTimeZone(tz);
			StringBuilder currentTime =new StringBuilder(dfSample.format(now));

			ab = new ActionBlock();

			for(int i=0;i<dsSamples.getRowCount();i++){

				int numcopies = dsSamples.getInt(i, "numcopies", 1);

				for(int j=0;j<numcopies;j++){

					StringBuilder sNewKeyid1 = new StringBuilder("S-");
					numSeq = 1;
					sNewKeyid1.append(currentTime).append("-");
					numSeq = sp.getSequence("sample", new StringBuilder(currentTime).append("-").toString(), 1, 1);

					DecimalFormat df = new DecimalFormat("00000");
					sNewKeyid1.append(df.format(numSeq));

					ActionName = new StringBuilder("AddSample").append(i).append(j).toString();
					ab.setAction(ActionName,"AddSDI","1");
					ab.setActionProperty(ActionName,"sdcid","Sample");
					ab.setActionProperty(ActionName,"keyid1", sNewKeyid1.toString());
					ab.setActionProperty(ActionName,"overrideautokey", "Y");
					ab.setActionProperty(ActionName,"templateid",dsSamples.getValue(i, "s_sampleid", ""));
					ab.setActionProperty(ActionName,"requestid", newRequestId);

					info(new StringBuilder("ActionBlock ").append(ActionName).append(", keyid1 = ").append(sNewKeyid1).toString());

				}

			}
			ap.processActionBlock(ab);
			properties.put("keyid1",newRequestId);
		}
		catch(Exception ae){
			exception(ae);
			return FAILURE;
		}

		info("----------------- ACTION AddRequestFromTmpl END ----------------");
		return SUCCESS;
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

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * @param String msg le message
	 */
	private void info(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

}

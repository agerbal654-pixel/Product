package sapphire.custom.danoneworld;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

/**
 * met u_start_testing_dt à la date courante
 * @author Jaona
 *
 */
public class SampleStarted extends sapphire.action.BaseAction {

	private QueryProcessor qp = null;

	private ActionProcessor ap = null;

	public int processAction(String actionid, String actionversionid, java.util.HashMap properties) {
		logger.info("***** CUST_INFO : entrer dans SampleStarted");

		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();

		String sdcid=(String) properties.get("sdcid");
		String keyid1=(String)properties.get("keyid1");
		String sql = new StringBuilder("select s_sampleid ")
			.append("from s_sample ")
			.append("where s_sampleid in ('").append(keyid1.replaceAll(";", "','")).append("') ")
			.append("and (u_preparation_status <> 'Ready for lab' ")
			.append("or u_preparation_status is null)").toString();
		DataSet dsPrepStatus = qp.getSqlDataSet(sql);
		if(dsPrepStatus.getRowCount()!=0){
			setError("Edit", TYPE_VALIDATION, new StringBuilder("Sample(s) ").append(dsPrepStatus.getColumnValues("s_sampleid", ";")).append(" haven't the preparation status set to <cite>Ready for lab</cite>.")
			.append("<br>All selected sample must have the preparation status set to <cite>Ready for lab</cite>.").toString());
			return FAILURE;
		}
		else{
			try {
				ActionBlock ab = new ActionBlock();
				ab.setAction("EditSecurityRequest", "EditSDI", "1");
				ab.setActionProperty("EditSecurityRequest", "sdcid", sdcid);
				ab.setActionProperty("EditSecurityRequest", "keyid1", keyid1);
				ab.setActionProperty("EditSecurityRequest", "u_preparation_status", "Started");
				ab.setActionProperty("EditSecurityRequest", "u_start_testing_by", connectionInfo.getSysuserId());
				ab.setActionProperty("EditSecurityRequest", "u_start_testing_dt", "N");
				ap.processActionBlock(ab);

			} catch (ActionException e) {
				logger.info("***** CUST_INFO : ERROR in SampleStarted");
				setError(new StringBuilder("Impossible to change the preparation status.").append(e.getMessage()).toString());
				return FAILURE;
			}
		}

		logger.info("***** CUST_INFO : entrer dans SampleStarted");
		return SUCCESS;
	}
}

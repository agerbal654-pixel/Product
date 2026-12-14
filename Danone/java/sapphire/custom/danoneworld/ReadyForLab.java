package sapphire.custom.danoneworld;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

/**
 * Ready for lab if batchid is not null => Started
 *
 * @author Jaona
 *
 */
public class ReadyForLab extends BaseAction {

	private QueryProcessor qp = null;

	private ActionProcessor ap = null;

	public int processAction(String actionid, String actionversionid, java.util.HashMap properties) {

		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();

		String sdcid=(String) properties.get("sdcid");
		String keyid1=(String)properties.get("keyid1");

		String sql = new StringBuilder("select s_sampleid ")
			.append("from s_sample ")
			.append("where s_sampleid in ('").append(keyid1.replaceAll(";", "','")).append("') ")
			.append("and (u_preparation_status <> 'In preparation' ")
			.append("or u_preparation_status is null)").toString();
		DataSet dsPrepStatus = qp.getSqlDataSet(sql);
		if(dsPrepStatus.getRowCount()!=0){
			setError("Edit", TYPE_VALIDATION, new StringBuilder("Sample(s) ").append(dsPrepStatus.getColumnValues("s_sampleid", ";")).append(" haven't the preparation status set to <cite>In preparation</cite>." )
			.append("<br>All selected sample must have the preparation status set to <cite>In preparation</cite>.").toString());
			return FAILURE;
		}
		else{
			try {
				ActionBlock ab = new ActionBlock();
				ab.setAction("EditSecurityRequest", "EditSDI", "1");
				ab.setActionProperty("EditSecurityRequest", "sdcid", sdcid);
				ab.setActionProperty("EditSecurityRequest", "keyid1", keyid1);
				ab.setActionProperty("EditSecurityRequest", "u_preparation_status", "Ready for lab");
				ap.processActionBlock(ab);

			} catch (ActionException e) {
				logger.info(new StringBuilder("***** CUST_INFO : ERROR in ReadyForLab ").append(keyid1).toString());
				setError(new StringBuilder("Impossible to set at <cite>ReadyForLab</cite> the sample ").append(keyid1).append(" Error : ").append(e.getMessage()).toString());
				e.printStackTrace();
				return FAILURE;
			}
		}
		logger.info("***** CUST_INFO : Fin dans ReadyForLab ");
		return SUCCESS;
	}
}

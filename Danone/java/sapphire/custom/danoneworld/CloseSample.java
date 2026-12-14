package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class CloseSample extends BaseAction{
	QueryProcessor qp;
	ActionProcessor ap;

	public int processAction(String actionid, String actionversionid, HashMap properties){

		//Init variables
		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();
		String keyid1 = (String)properties.get("keyid1");

		DataSet dsSampleInfo = qp.getSqlDataSet(
				new StringBuilder("SELECT   s_sampleid  ")
				.append(" FROM   s_sample  ")
				.append(" WHERE   s_sampleid IN ('").append(keyid1.replaceAll(";", "','")).append("')  ")
				.append(" AND ( (reviewrequiredflag = 'Y' AND samplestatus <> 'Reviewed')  ")
				.append(" OR ((reviewrequiredflag = 'N' OR reviewrequiredflag IS NULL) AND samplestatus <> 'Completed')) ").toString());

		if(dsSampleInfo.getRowCount()!=0){
			setError("CloseSample", TYPE_VALIDATION, new StringBuilder("Sample(s) ").append(dsSampleInfo.getColumnValues("s_sampleid", ", ")).append(" don't have a <cite>Reviewed</cite> or <cite>Completed</cite> status.").toString());
			return FAILURE;
		}
		else{
			ActionBlock ab = new ActionBlock();
			String an = "CloseSample";
			try {
				ab.setAction(an, "EditSDI", "1");
				ab.setActionProperty(an, "sdcid", "Sample" );
				ab.setActionProperty(an, "keyid1", keyid1 );
				ab.setActionProperty(an, "samplestatus", "Closed" );
				ab.setActionProperty(an, "u_closed_date", "N" );
				ab.setActionProperty(an, "u_closed_by", connectionInfo.getSysuserId() );
				ap.processActionBlock(ab);
			}
			catch (ActionException e) {
				e.printStackTrace();
				setError("CloseSample", TYPE_FAILURE, e.getMessage());
				return FAILURE;
			}
		}
		return SUCCESS;
	}

}

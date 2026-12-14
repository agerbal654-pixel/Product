package sapphire.custom.danoneworld;

import java.text.SimpleDateFormat;
import java.util.Calendar;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.util.Logger;

/**
 * close and review the sample
 * @author Jaona
 *
 */
public class ReviewAndClose extends sapphire.action.BaseAction {

	private QueryProcessor query = null;

	private ActionProcessor action = null;

	public int processAction(String actionid, String actionversionid,
			java.util.HashMap properties) {
		Logger.logInfo("***** CUST_INFO : entrer dans ReviewAndClose ");

		query = this.getQueryProcessor();
		action = this.getActionProcessor();

		SimpleDateFormat sdf=new SimpleDateFormat("dd/MM/yy HH:mm:ss");
		Calendar cal = Calendar.getInstance() ;

		String msg = "";

		String sdcid=(String) properties.get("sdcid");
		String keyid1=(String)properties.get("keyid1");

		try {
			ActionBlock ab = new ActionBlock();
			ab.setAction("EditSecurityRequest", "EditSDI", "1");
			ab.setActionProperty("EditSecurityRequest", "sdcid", sdcid);
			ab.setActionProperty("EditSecurityRequest", "keyid1", keyid1);
			ab.setActionProperty("EditSecurityRequest", "samplestatus", "Closed");
			ab.setActionProperty("EditSecurityRequest", "u_closed_date", sdf.format(cal.getTime()));
			ab.setActionProperty("EditSecurityRequest", "u_closed_by", connectionInfo.getSysuserId());

			ab.setActionProperty("EditSecurityRequest", "revieweddt", sdf.format(cal.getTime()));
			ab.setActionProperty("EditSecurityRequest", "reviewedby", connectionInfo.getSysuserId());



			action.processActionBlock(ab);

			msg="";

		} catch (ActionException e) {
			Logger.logInfo(new StringBuilder("***** CUST_INFO : ERROR in ReviewAndClose ").append(keyid1).toString());
			setError(new StringBuilder("Impossible to ReviewAndClose the sample ").append(keyid1).toString());
			return FAILURE;
		}

		properties.put("msg", msg);
		Logger.logInfo("***** CUST_INFO : Fin dans ReviewAndClose ");
		return SUCCESS;
	}
}

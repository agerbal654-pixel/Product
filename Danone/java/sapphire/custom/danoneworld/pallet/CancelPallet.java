package sapphire.custom.danoneworld.pallet;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.xml.PropertyList;

/**
 * Cancel pallets
 * An older version on SVN handled the cancellation of the associated samples (which explains the creation of a custom action for a simple EditSDI). Remove because not asked by the customer, but available if needed.
 * @author rmignot
 *
 */
public class CancelPallet extends BaseAction {


	public void processAction(PropertyList properties) throws SapphireException {
		info("Method CancelPallet START");

		String palletsid = properties.getProperty("u_palletid", "");
		String sAuditreason = properties.getProperty("auditreason", "");

		cancelPallets(palletsid, sAuditreason);

		info("Method CancelPallet END");
	}

	private void cancelPallets(String palletsid, String sAuditreason) throws ActionException {

		if(palletsid.length() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "Pallet");
			pl.setProperty("keyid1", palletsid);
			pl.setProperty("analyticalstatus", "CA");
			if(!sAuditreason.equals("")){
				pl.setProperty("auditreason", sAuditreason);
			}
			getActionProcessor().processAction("EditSDI", "1", pl);
		}
	}

	private void info(Object... o) {
		CustomLogUtil.info(this.getClass().getSimpleName(), o);
	}

	private void debug(Object... o) {
		CustomLogUtil.debug(this.getClass().getSimpleName(), o);
	}

}

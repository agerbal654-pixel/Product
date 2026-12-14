package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * @author: Laurent Tiphine
 * @creation: 2009/09/28
 */

public class CopyRequest extends BaseAction {

	public void processAction(PropertyList properties) throws SapphireException{

		ActionProcessor ap = getActionProcessor ();

		Logger.logInfo("*******CUST-INFO: Action CopyRequest start********");

		//Get Input properties

		String [] RequestIds= properties.getProperty("keyid1").split(";");
		Logger.logInfo(new StringBuilder("******CUST-INFO: RequestsIds = ").append(RequestIds[0]).toString());
		String copyrequestID = "";
		StringBuilder copyrequestIDs = new StringBuilder(25);

		try {

			String utilisateur = connectionInfo.getSysuserId();
			for (int i=0; i<RequestIds.length; i++) {
				logger.info("Début Action Block");
				ActionBlock ab =new ActionBlock ();
				ab.setAction("CopyRequest", "AddSDI","1" );
				ab.setActionProperty("CopyRequest","sdcid","Request");
				ab.setActionProperty("CopyRequest","templateid",RequestIds[i]);
				ab.setActionProperty("CopyRequest","copies","1");
				ab.setActionProperty("CopyRequest","requeststatus","Initial");
				ab.setActionProperty("CopyRequest","u_confirmed_date",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_confirmed_by",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_cancelled_date",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_cancelled_by",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_cancelled_remarks",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_initial_date","N");
				ab.setActionProperty("CopyRequest","u_initial_by",utilisateur);
				ab.setActionProperty("CopyRequest","u_inprogress_date",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_inprogress_by",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_rejected_date",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_rejected_by",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_rejected_remarks",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_closed_date",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_closed_by",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest","u_closed_remarks",sapphire.action.BaseAction.NULL);
				ab.setActionProperty("CopyRequest", "u_localtime", Utils.getLocalDate(connectionInfo));
				ap.processActionBlock(ab);

				logger.info("Fin Action Block");

				copyrequestID=ab.getActionProperty("CopyRequest", "newkeyid1");
				copyrequestIDs.append(";").append(copyrequestID);

			}

			copyrequestIDs = copyrequestIDs.deleteCharAt(0);
			logger.info(new StringBuilder("copyrequestIDs = ").append(copyrequestIDs ).toString());
		}

		catch (Exception ae) {
			setError("ERROR","Error occured during the copy of the selected Request");
			new SapphireException("Error occured during the copy of the selected Request!");
		}

		if (RequestIds.length >= 1){
			properties.setProperty("message", new StringBuilder("The request(s) ").append(copyrequestIDs).append(" have been succcesfully created").toString());
		}

	}

}

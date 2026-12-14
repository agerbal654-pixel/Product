package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

import static sapphire.custom.danoneworld.util.StringUtil.concat;

import com.labvantage.opal.util.OpalUtil;

public class CancelPilotRequest extends BaseAction {

	private static final String CANCELLED = "Cancelled";

	String pilotRequestId;
	String sqlPilotRequestId;
	ActionBlock ab = new ActionBlock();

	private DataSet dsTemp;

	@Override
	public void processAction(PropertyList properties) throws SapphireException {
		info("Method processAction START");

		pilotRequestId = properties.getProperty("u_pilotrequestid", "");
		sqlPilotRequestId = pilotRequestId.replace(";", "','");
		dsTemp = new DataSet();

		cancelBlowing();

		cancelBottle();

		cancelCap();

		cancelExpe();

		cancelInjection();

		cancelPallet();

		cancelRequest();

		cancelPilotRequest();

		cancelPrinting3D ();

		getActionProcessor().processActionBlock(ab);

		info("Method processAction END");
	}




	private void cancelRequest() throws ActionException {
		info("Method cancelRequest START");

		dsTemp = getQueryProcessor().getSqlDataSet(concat("select s_requestid, u_pilotrequestid from s_request where u_pilotrequestid in ('",sqlPilotRequestId,"')"));

		if(dsTemp.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "Request");
			pl.setProperty("keyid1", dsTemp.getColumnValues("s_requestid", ";"));
			pl.setProperty("requeststatus", CANCELLED);
			ab.setAction("RequestCancel", "EditSDI", "1", pl);
		}

		dsTemp = getQueryProcessor().getSqlDataSet(concat("select s_sampleid from s_request join s_sample on requestid = s_requestid where u_pilotrequestid in ('",sqlPilotRequestId,"')"));

		if(dsTemp.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "Sample");
			pl.setProperty("keyid1", dsTemp.getColumnValues("s_sampleid", ";"));
			pl.setProperty("samplestatus", CANCELLED);
			ab.setAction("SampleCancel", "EditSDI", "1", pl);
		}

		info("Method cancelRequest END");
	}




	private void cancelPallet() throws ActionException {
		info("Method cancelPallet START");

		dsTemp = getQueryProcessor().getSqlDataSet(concat("select u_pallettrialid, pilotrequestid from u_pallettrial where  pilotrequestid in ('",sqlPilotRequestId,"')"));
		if(dsTemp.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "PalletTrial");
			pl.setProperty("keyid1", dsTemp.getColumnValues("u_pallettrialid", ";"));
			pl.setProperty("status", CANCELLED);
			ab.setAction("PalletCancel", "EditSDI", "1", pl);
		}

		info("Method cancelPallet END");
	}




	private void cancelInjection() throws ActionException {
		info("Method cancelInjection START");

		dsTemp = getQueryProcessor().getSqlDataSet(concat("select u_injctiontrialid, pilotrequestid from u_injctiontrial where  pilotrequestid in ('",sqlPilotRequestId,"')"));
		if(dsTemp.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "InjctionTrial");
			pl.setProperty("keyid1", dsTemp.getColumnValues("u_injctiontrialid", ";"));
			pl.setProperty("status", CANCELLED);
			ab.setAction("InjectionCancel", "EditSDI", "1", pl);
		}

		info("Method cancelInjection END");
	}




	private void cancelExpe() throws ActionException {
		info("Method cancelExpe START");

		dsTemp = getQueryProcessor().getSqlDataSet(concat("select u_expetrialid, pilotrequestid from u_expetrial where pilotrequestid in ('",sqlPilotRequestId,"')"));
		if(dsTemp.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "ExpeTrial");
			pl.setProperty("keyid1", dsTemp.getColumnValues("u_expetrialid", ";"));
			pl.setProperty("status", CANCELLED);
			ab.setAction("ExpeCancel", "EditSDI", "1", pl);
		}

		info("Method cancelExpe END");
	}




	private void cancelCap() throws ActionException {
		info("Method cancelCap START");

		dsTemp = getQueryProcessor().getSqlDataSet(concat("select u_captrialid, pilotrequestid from u_captrial where pilotrequestid in ('",sqlPilotRequestId,"')"));
		if(dsTemp.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "CapTrial");
			pl.setProperty("keyid1", dsTemp.getColumnValues("u_captrialid", ";"));
			pl.setProperty("status", CANCELLED);
			ab.setAction("CapCancel", "EditSDI", "1", pl);
		}

		info("Method cancelCap END");
	}




	private void cancelBlowing() throws ActionException {
		info("Method cancelBlowing START");

		dsTemp = getQueryProcessor().getSqlDataSet(concat("select u_blowingtrialid, pilotrequestid from u_blowingtrial where pilotrequestid in ('",sqlPilotRequestId,"')"));
		if(dsTemp.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "BlowingTrial");
			pl.setProperty("keyid1", dsTemp.getColumnValues("u_blowingtrialid", ";"));
			pl.setProperty("status", CANCELLED);
			ab.setAction("BlowingCancel", "EditSDI", "1", pl);
		}

		info("Method cancelBlowing END");
	}




	private void cancelPilotRequest() throws ActionException {
		info("Method cancelPilotRequest START");

		if(pilotRequestId.length() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "PilotRequest");
			pl.setProperty("keyid1", pilotRequestId);
			pl.setProperty("status", CANCELLED);
			pl.setProperty("skipnextsync", "Y");//Otherwise the postEdit method on PilotRequest rule trigger the SyncPilotRQSTStatus action
			ab.setAction("PilotRequestCancel", "EditSDI", "1", pl);
		}

		info("Method cancelPilotRequest END");
	}




	private void cancelBottle() throws ActionException {
		info("Method cancellBottle START");

		dsTemp = getQueryProcessor().getSqlDataSet(concat("select u_bottletrialid, pilotrequestid from u_bottletrial where pilotrequestid in ('",sqlPilotRequestId,"')"));
		if(dsTemp.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "BottleTrial");
			pl.setProperty("keyid1", dsTemp.getColumnValues("u_bottletrialid", ";"));
			pl.setProperty("status", CANCELLED);
			ab.setAction("BottleCancel", "EditSDI", "1", pl);
		}

		info("Method cancellBottle END");
	}




	private void cancelPrinting3D() throws ActionException {
		info("Method cancelPrinting3D START");

		dsTemp = getQueryProcessor().getSqlDataSet(concat("select u_printing3did, pilotrequestid from u_printing3d where pilotrequestid in ('",sqlPilotRequestId,"')"));
		if(dsTemp.getRowCount() > 0){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "Printing3D");
			pl.setProperty("keyid1", dsTemp.getColumnValues("u_printing3did", ";"));
			pl.setProperty("status", CANCELLED);
			ab.setAction("Printing3DCancel", "EditSDI", "1", pl);
		}

		info("Method cancellBottle END");
	}






	protected void info(Object... o) {
		CustomLogUtil.info(this.getClass().getSimpleName(), o);
	}

	protected void debug(Object... o) {
		CustomLogUtil.debug(this.getClass().getSimpleName(), o);
	}


}

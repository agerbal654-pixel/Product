package sapphire.custom.danoneworld.rules;

import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.action.BaseSDCRules;
import sapphire.custom.danoneworld.pallet.InternalFrequencies;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.custom.danoneworld.util.StringUtil;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;


/**
 * WARNING : if a sort is made on rule's input dataset, existing method must be modify accordingly.
 */
public class Pallet extends BaseSDCRules {

	//Model
	public static final String UD_COLUMN = "status";
	public static final String ANALYTICAL_STATUS_COLUMN = "analyticalstatus";
	public static final String CONFORMITY_COLUMN = "conformity";

	//PalletStatus reftype
	private final HashMap<String, String> hmPalletStatus = new HashMap<String, String>();
	public static final String STATUS_UNRESTRICTED = "Unrestricted";
	public static final String STATUS_QUALITY = "Quality";
	public static final String STATUS_BLOCK = "Block";
	public static final String STATUS_APPROVED = "0";
	public static final String STATUS_REWORKED = "1";
	public static final String STATUS_REJECTED = "2";

	//PalletAnalStatus reftype
	public static final String AWAITING_DECISION = "AD";
	public static final String CANCELLED = "CA";
	public static final String CLOSED = "CL";
	public static final String INITIAL = "I";
	public static final String IN_PROGRESS = "IP";
	public static final String AWAITING_QCSHIPMENT = "AQS";


	@Override
	public void preAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		info("Business rule Pallet preAdd START");

		setPalletOrder(sdiData); // Method setPalletOrder add by R. AHMED - Mantis 0020012

		info("Business rule Pallet preAdd END");
	}

	@Override
	public void preEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		debug("Primary dataset inputting rule : ", sdiData.getDataset("primary"));

		//editPalletStatus(sdiData);Removed asked by giulio

		debug("Primary dataset outputting rule : ", sdiData.getDataset("primary"));
	}

	@Override
	public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {

		applyInternalControlPlan(sdiData);

	}

	private void applyInternalControlPlan(SDIData sdiData) throws SapphireException {
		info("Method applyInternalControlPlan START");

		DataSet dsPrimary = sdiData.getDataset("primary");

		InternalFrequencies InternFreq = new InternalFrequencies(getActionProcessor(), getQueryProcessor());
		InternFreq.setConnectionInfo(connectionInfo);
		InternFreq.handlePalletFrequenciesOnPalletCreation(dsPrimary);

		info("Method applyInternalControlPlan END");
	}

	private void editPalletStatus(SDIData sdiData) {
		info("Method editPalletConformity START");

		DataSet primary = sdiData.getDataset("primary");
		DataSet primaryBefore = getBeforeEditImage().getDataset("primary");

		if(primary.isValidColumn(ANALYTICAL_STATUS_COLUMN)){

			HashMap<String, String> conformityMap = getMapOfConformityForPallets(primary);

			for (int i = 0; i < primary.getRowCount(); i++) {

				if(isGoingToAwaitingDecision(primary, primaryBefore, i) ){

					String conformity = conformityMap.get(primary.getValue(i, "u_palletid"));

					if(conformity.length() == 0)
						primary.setString(i, UD_COLUMN, "");

					else if(conformity.equals("Conform"))
						primary.setString(i, UD_COLUMN, STATUS_APPROVED);

					else if(conformity.equals("Not conform"))
						primary.setString(i, UD_COLUMN, STATUS_REWORKED);

					else
						primary.setString(i, UD_COLUMN, primaryBefore.getValue(i, UD_COLUMN, ""));

				}
			}
		}
		else{
			debug("Analytical status not edited.");
		}

		info("Method editPalletConformity END");
	}

	private boolean isGoingToAwaitingDecision(DataSet primary, DataSet primaryBefore, int i) {
		return AWAITING_DECISION.equals(primary.getValue(i, ANALYTICAL_STATUS_COLUMN)) && !AWAITING_DECISION.equals(primaryBefore.getValue(i, ANALYTICAL_STATUS_COLUMN));
	}

	private HashMap<String, String> getMapOfConformityForPallets(DataSet primary) {

		DataSet conformity = getQueryProcessor().getSqlDataSet(StringUtil.concat("select u_palletid, conformity from u_pallet where u_palletid in ('",primary.getColumnValues("u_palletid", "','"),"') "));
		HashMap<String, String> palletConformity = new HashMap<String, String>();

		for (int i = 0; i < conformity.getRowCount(); i++) {
			palletConformity.put(conformity.getValue(i, "u_palletid"), conformity.getValue(i, "conformity", ""));
		}

		return palletConformity;
	}

	/**
	 * Update the u_palletorder field of the SDC Pallet
	 * u_palletorder = number (position : 1st, 2nd...) of the pallet for a batch.
	 * This method is related to Mantis 0020012 (FRS_005 Order of Pallet in Batch, document 170404_FDS_BAMBOO_Mantis0020012_V2).
	 * @param sdiData
	 * @throws SapphireException
	 */
	private void setPalletOrder(SDIData sdiData) throws SapphireException{
		info("Method setPalletOrder START");

		DataSet dsPrimary = sdiData.getDataset("primary");
		dsPrimary.showData();

		if(dsPrimary.isValidColumn("batchid")){

			String sBatches = dsPrimary.getColumnValues("batchid", ";");
			info(new StringBuffer("Batches Id : ").append(sBatches).toString());

			if(!dsPrimary.isValidColumn("u_palletorder")){
				dsPrimary.addColumn("u_palletorder", DataSet.STRING);
			}

			//Mantis 0022351 : Added 'TO_NUMBER' because otherwise stop at 9
			StringBuffer sbSQLBatchMaxPallet = new StringBuffer();
			sbSQLBatchMaxPallet.append(" SELECT batchid, MAX(CONVERT(int, u_palletorder)) AS maxOrder ");
			sbSQLBatchMaxPallet.append(" FROM u_pallet ");
			sbSQLBatchMaxPallet.append(" WHERE batchid IN ('").append(sBatches.replaceAll(";","','")).append("')");
			sbSQLBatchMaxPallet.append(" GROUP BY batchid");

			info("RA_LOG : "+sbSQLBatchMaxPallet.toString());
			DataSet dsMaxPallet = getQueryProcessor().getSqlDataSet(sbSQLBatchMaxPallet.toString());

			HashMap <String, Integer> alBatchOrder = new HashMap<String, Integer>();

			for(int i=0; i<dsMaxPallet.getRowCount(); i++){
				String sBatchIdCurrent = dsMaxPallet.getValue(i, "batchid", "");
				int maxOrder = Integer.parseInt(dsMaxPallet.getValue(i, "maxOrder", "0"));
				alBatchOrder.put(sBatchIdCurrent, new Integer(maxOrder));
			}

			for(int i=0; i<dsPrimary.getRowCount(); i++){
				String sBatchIdCurrent = dsPrimary.getValue(i, "batchid", "");

				if(!sBatchIdCurrent.equals("")){
					int maxOrder = 0 ;
					if(alBatchOrder.containsKey(sBatchIdCurrent)){
						maxOrder = alBatchOrder.get(sBatchIdCurrent);
					}
					maxOrder++;
					alBatchOrder.put(sBatchIdCurrent, maxOrder);
					dsPrimary.setValue(i, "u_palletorder", Integer.toString(maxOrder));
				}
			}

		}

		info("Method setPalletOrder END");
	}


	@Override
	/**
	 * DO NOT DELETE. NEED BY OTHER OBJECTS
	 */
	public boolean requiresBeforeEditImage() {
		return true;
	}

	private void info(Object... o) {
		CustomLogUtil.info(this.getClass().getSimpleName(), o);
	}

	private void debug(Object... o) {
		CustomLogUtil.debug(this.getClass().getSimpleName(), o);
	}


}

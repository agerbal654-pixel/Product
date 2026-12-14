package sapphire.custom.danoneworld.pallet;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;

import com.labvantage.sapphire.services.ConnectionInfo;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.custom.danoneworld.ControlPlanRecorder;
import sapphire.custom.danoneworld.ExecuteControlPlan;
import sapphire.custom.danoneworld.Utils;
import sapphire.util.DataSet;
import sapphire.util.M18NUtil;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class InternalFrequencies extends CustomBaseAction{

	private final DataSet dsSampleToCreate = new DataSet();
	private final DataSet dsAnalysisToCreate = new DataSet();
	private final DataSet dsSpecToCreate = new DataSet();
	private int uniqueSampleIncrement = 0;
	private String sUserInputDate;

	private final static int PALLET = 1;
	private final static int MINUTES = 2;

	public InternalFrequencies(){
		super();
	}


	public InternalFrequencies(ActionProcessor ap, QueryProcessor qp){
		super(ap, qp);
	}

	public void setConnectionInfo(ConnectionInfo ci){
		this.connectionInfo = ci;
	}

	@Override
	public void processAction() throws SapphireException {
		info("Method processAction End");

		String sFrequencyType = props.getProperty("frequencytype", "");

		if(sFrequencyType.equals("minutes")){
			handleMinutesFrequencies();
		}

		info("Method processAction End");
	}

	private void handleMinutesFrequencies() throws SapphireException {
		info("Method handleMinutesFrequencies Start");

		String sBatchId = props.getProperty("batchid", "");
		sUserInputDate = props.getProperty("input_date", "");

		DataSet dsBatchInfo = initBatchInformation(sBatchId.replaceAll(";", "','"));

		DataSet dsFrequencies = getMinutesFrequencies(dsBatchInfo.getColumnValues("s_batchid", "','"));

		overwriteSamplingLocation(dsFrequencies, dsBatchInfo);

		ArrayList<DataSet> alGroupedByBatch = dsBatchInfo.getGroupedDataSets("s_batchid");

		String sSamplesCreated = "";
		for (DataSet dsCurrentBatch : alGroupedByBatch) {

			HashMap<String, String> hmFilter = new HashMap<String, String>();
			hmFilter.put("s_batchid", dsCurrentBatch.getValue(0, "s_batchid"));

			DataSet dsPalletFrequenciesForCurrentBatch = dsFrequencies.getFilteredDataSet(hmFilter);

			DataSet dsAnalysisFiltered = getAnalysisFilteredByFrequencyType(dsPalletFrequenciesForCurrentBatch, MINUTES,  dsCurrentBatch);

			DataSet dsProductSpecifications = ExecuteControlPlan.getProductSpec(dsCurrentBatch, qp);

			buildSamples(dsCurrentBatch, dsAnalysisFiltered, dsProductSpecifications);

			info("Sample ready to be recorded : ", dsSampleToCreate);


			if(dsSampleToCreate.getRowCount()>0){
				ControlPlanRecorder cpr = new ControlPlanRecorder(getActionProcessor());
				sSamplesCreated = cpr.persistData(dsSampleToCreate, dsAnalysisToCreate, dsSpecToCreate, false);
			}

			updatePIInternalFrequencies(dsPalletFrequenciesForCurrentBatch);
		}

		formatOutputMessage(sSamplesCreated);
		info("Method handleMinutesFrequencies End");
	}

	private void formatOutputMessage(String sSamplesCreated) {
		info("Method setOutputMessage Start");

		String msg = "";
		if(sSamplesCreated.length() > 0){
			if (sSamplesCreated.indexOf(';') > 0) {
				msg = concat("Samples ",StringUtil.replaceAll(sSamplesCreated, ";", ", ")," were created.");
			}
			else
				msg = concat("Sample ", sSamplesCreated," was created.");
		}
		else
			msg = "No samples were created";

		props.setProperty("msg", msg);

		info("Method formatOutputMessage End");
	}

	private DataSet getMinutesFrequencies(String sSQLFormattedBatchId) {

		return qp.getSqlDataSet(concat("select pii.u_piinternalid, pii.u_sdcid, pii.u_keyid1 as s_batchid, pii.planid, pii.paramlistid, pii.paramlistversionid, pii.variantid, pii.laboratoryid, ",
				"pii.frequenceid, pii.relevant, pii.relevant_conformity, pii.many_samples_flag as manysamples, pii.last_execution, pii.batch_cmpt, freq.numberfrequency, freq.numberexecution as numberofanalysis, pl.u_category,  ",
				"plan.sampling_location, plan.process_phase, pii.u_qcshipmentflag, dpt.u_preprequiredflag, 'Received' as samplestatus ",
				"from u_piinternal pii ",
				//qcshipment flag from piinternal
				"join u_frequency freq on pii.frequenceid = freq.u_frequencyid ",
				"join paramlist pl on pl.paramlistid = pii.paramlistid and pl.paramlistversionid = pii.paramlistversionid and pl.variantid = pii.variantid ",
				"join u_plan plan on plan.u_planid = pii.planid ",
				"join s_batch ba on ba.s_batchid = pii.u_keyid1 and (ba.u_productionstage is null and plan.productionstage is null or (ba.u_productionstage is not null and (plan.productionstage = 'For all' or plan.productionstage = ba.u_productionstage ))) ",
				"join department dpt on dpt.departmentid = pii.laboratoryid ",
				"where u_sdcid = 'Batch' and u_keyid1 in ('", sSQLFormattedBatchId,"') and freq.frequencytype = 'Minutes' ",
				"order by s_batchid "));

	}

	private DataSet initBatchInformation(String sBatchIdSQLFormatted) {

		return qp.getSqlDataSet(new StringBuilder(800)
				.append("with oldest_pallet as (select min(pal2.u_palletid) u_palletid, batchid from u_pallet pal2 where pal2.batchid in ('").append(sBatchIdSQLFormatted).append("') and pal2.analyticalstatus != 'CL' group by batchid)  ")
				.append("select ba.s_batchid, pal.u_palletid, ba.securitydepartment as plantid, ba.productid, ba.productversionid, ba.u_productionstage, ba.u_workorderid, ba.u_supplierid, ba.u_erp_code, ba.securityuser, ba.u_samplepointid  ")
				.append("from s_batch ba left join oldest_pallet on oldest_pallet.batchid = ba.s_batchid left join u_pallet pal on pal.u_palletid = oldest_pallet.u_palletid ")
				.append("where ba.s_batchid in ('").append(sBatchIdSQLFormatted).append("') order by s_batchid ").toString());

	}

	public void handlePalletFrequenciesOnPalletCreation(DataSet dsPalletPrimary) throws SapphireException{
		info("Method handlePalletFrequenciesOnPalletCreation Start");

		String sPalletsIdSQLFormatted = dsPalletPrimary.getColumnValues("u_palletid", "','");

		DataSet dsBatchInfo = initBatchInformationFromPalletIds(sPalletsIdSQLFormatted);

		DataSet dsFrequencies = getPalletFrequencies(dsBatchInfo.getColumnValues("s_batchid", "','"));

		overwriteSamplingLocation(dsFrequencies, dsBatchInfo);

		ArrayList<DataSet> alGroupedByBatch = dsBatchInfo.getGroupedDataSets("s_batchid");

		for (DataSet dsCurrentBatch : alGroupedByBatch) {

			HashMap<String, String> hmFilter = new HashMap<String, String>();
			hmFilter.put("s_batchid", dsCurrentBatch.getValue(0, "s_batchid"));

			DataSet dsPalletFrequenciesForCurrentBatch = dsFrequencies.getFilteredDataSet(hmFilter);

			DataSet dsAnalysisFiltered = getAnalysisFilteredByFrequencyType(dsPalletFrequenciesForCurrentBatch, PALLET, dsCurrentBatch);

			DataSet dsProductSpecifications = ExecuteControlPlan.getProductSpec(dsCurrentBatch, qp);

			buildSamples(dsCurrentBatch, dsAnalysisFiltered, dsProductSpecifications);

			info("Sample ready to be recorded : ", dsSampleToCreate);

			if(dsSampleToCreate.getRowCount()>0){
				ControlPlanRecorder cpr = new ControlPlanRecorder(getActionProcessor());
				cpr.persistData(dsSampleToCreate, dsAnalysisToCreate, dsSpecToCreate, false);
			}

			updatePIInternalFrequencies(dsPalletFrequenciesForCurrentBatch);
		}

		info("Method handlePalletFrequenciesOnPalletCreation End");

	}



	private void updatePIInternalFrequencies(DataSet dsPalletFrequencies) throws ActionException {
		info("Method updatePIInternalFrequencies START");

		HashMap<String, String> hmFilter = new HashMap<String, String>();
		hmFilter.put("updatedflag", "Y");
		DataSet dsFrequenciesToUpdate = dsPalletFrequencies.getFilteredDataSet(hmFilter);

		PropertyList pl = new PropertyList();

		pl.setProperty("sdcid", "PIInternal");
		pl.setProperty("keyid1", dsFrequenciesToUpdate.getColumnValues("u_piinternalid", ";"));
		pl.setProperty("batch_cmpt", dsFrequenciesToUpdate.getColumnValues("batch_cmpt", ";"));
		pl.setProperty("planitemdesc", dsFrequenciesToUpdate.getColumnValues("batch_cmpt", ";"));
		pl.setProperty("last_execution", "N");
		getActionProcessor().processAction("EditSDI", "1", pl, true);

		info("Method updatePIInternalFrequencies End");
	}

	private void buildSamples(DataSet dsBatchInfo, DataSet dsSelectedAnalysis, DataSet dsProductSpec) throws SapphireException{
		info("Method buildSamples Start");

		String sBatchId = dsBatchInfo.getString(0, "s_batchid", "");
		String sERPCode = dsBatchInfo.getString(0, "u_erp_code", "");
		String sSupplierId = dsBatchInfo.getString(0, "u_supplierid", "");
		String sSecurityDepartment = dsBatchInfo.getString(0, "plantid", "");
		String sProductId = dsBatchInfo.getString(0, "productid", "");
		String sWorkOrderId = dsBatchInfo.getString(0, "u_workorderid", "");
		String sProductionStage = dsBatchInfo.getString(0, "u_productionstage", "");
		String sBatchSecurityUser = dsBatchInfo.getString(0, "securityuser", "");
		String sSamplestatus = dsBatchInfo.getString(0, "samplestatus", "");

		dsSelectedAnalysis.sort("u_palletid,laboratoryid,process_phase,sampling_location,category");

		ArrayList<DataSet> alByPalletid = dsSelectedAnalysis.getGroupedDataSets("u_palletid");
		for (DataSet currentPallet : alByPalletid) {

			String sPalletId = currentPallet.getValue(0, "u_palletid");

			@SuppressWarnings("unchecked")
			ArrayList<DataSet> alSampleAnalysis = currentPallet.getGroupedDataSets("laboratoryid,process_phase,sampling_location,category");

			if(alSampleAnalysis.size()>0){

				for (DataSet dsSampleAnalysis : alSampleAnalysis) {

					String sProcessPhase = dsSampleAnalysis.getString(0, "process_phase", "");
					String sSamplePointId = dsSampleAnalysis.getString(0, "sampling_location", "");
					String sPreparationRequiredFlag = dsSampleAnalysis.getString(0, "u_preprequiredflag", "");

					if(dsSampleAnalysis.getRowCount()==0){
						return;
					}

					dsSampleAnalysis.sort("paramlistid,paramlistversionid,variantid");

					ExecuteControlPlan.updateCounterAndDatasetColumns(dsSampleAnalysis); //Mantis 0021708
					debug("DataSet with counter updated : ", dsSampleAnalysis);

					//Analysis assignment
					dsSampleAnalysis.sort("counter A");

					@SuppressWarnings("unchecked")
					ArrayList<DataSet> alGroupByCounter = dsSampleAnalysis.getGroupedDataSets("counter");

					for(DataSet dsOneSample : alGroupByCounter){

						int lastrow = dsSampleToCreate.addRow();
						dsSampleToCreate.setString(lastrow, "sampledesc", concat("Auto ", sBatchId, " (", sERPCode, ")"));
						dsSampleToCreate.setString(lastrow, "batchid", sBatchId);
						dsSampleToCreate.setString(lastrow, "u_palletid", sPalletId);
						dsSampleToCreate.setString(lastrow, "reviewrequiredflag", "N");
						dsSampleToCreate.setString(lastrow, "u_sampling_dt", "N");
						dsSampleToCreate.setString(lastrow, "collectiondt", "N");
						dsSampleToCreate.setString(lastrow, "productid", sProductId);
						dsSampleToCreate.setString(lastrow, "u_productionstage", sProductionStage);
						dsSampleToCreate.setString(lastrow, "u_supplierid", sSupplierId);
						dsSampleToCreate.setString(lastrow, "samplestatus", sSamplestatus);
						dsSampleToCreate.setString(lastrow, "samplepointid", sSamplePointId);
						dsSampleToCreate.setString(lastrow, "u_process_phase", sProcessPhase);
						dsSampleToCreate.setString(lastrow, "u_supplier", sSupplierId);
						dsSampleToCreate.setString(lastrow, "sampletypeid", "Production Sample");
						dsSampleToCreate.setString(lastrow, "u_prep_required_flag", sPreparationRequiredFlag);
						dsSampleToCreate.setString(lastrow, "u_localtime", Utils.getLocalDate(connectionInfo.getConnectionId()));
						dsSampleToCreate.setString(lastrow, "securityuser", sBatchSecurityUser);
						dsSampleToCreate.setString(lastrow, "securitydepartment", sSecurityDepartment);

						if( !sWorkOrderId.equals(""))
							dsSampleToCreate.setString(lastrow, "u_production_dt", "N");

						if(sERPCode.length()>0)
							dsSampleToCreate.setString(lastrow, "u_erp_number", sERPCode);

						int thisSampleIncrement = uniqueSampleIncrement++;

						dsSampleToCreate.setNumber(lastrow, "sampleincrement", thisSampleIncrement);


						dsOneSample.sort("Planid,usersequence");
						dsOneSample.setNumber(-1, "sampleincrement", thisSampleIncrement);
						for (int i = 0; i < dsOneSample.getRowCount(); i++) {
							dsAnalysisToCreate.copyRow(dsOneSample, i, 1);
						}

						//Add product specifications
						for (int i = 0; i < dsProductSpec.getRowCount(); i++) {
							int currow = dsSpecToCreate.addRow();
							dsSpecToCreate.setString(currow, "specid", dsProductSpec.getValue(i, "specid", ""));
							dsSpecToCreate.setString(currow, "specversionid", dsProductSpec.getValue(i, "specversionid", ""));
							dsSpecToCreate.setNumber(currow, "sampleincrement", thisSampleIncrement);
						}
					}
				}
			}
		}

		info("Method buildSamples End");
	}


	private DataSet getAnalysisFilteredByFrequencyType(DataSet dsFrequenciesRetrieved, int type, DataSet dsCurrentBatch) {
		info("Method getAnalysisFilteredByFrequencyType Start");

		DataSet dsFilteredAnalysis = new DataSet();

		for (int i = 0; i < dsFrequenciesRetrieved.getRowCount(); i++) {

			if(dsFrequenciesRetrieved.getValue(i, "paramlistversionid", "").length() == 0){
				info("Analysis empty.");
				continue;
			}
			else if(type == PALLET){

				for (int j = 0; j < dsCurrentBatch.getRowCount(); j++) {//Many pallets can be created at same time

					int iNumberOfFrequency = dsFrequenciesRetrieved.getInt(i, "numberfrequency", 0);// 10 in the sentence "2 per 10 pallet"
					info("Number of pallet to trigger analysis creation : ", iNumberOfFrequency);
					int iNumberOfPalletCreated = dsFrequenciesRetrieved.getInt(i, "batch_cmpt");
					info("Number of pallet created : ", iNumberOfPalletCreated);
					int numberOfAnalysisToCreate = dsFrequenciesRetrieved.getInt(i ,"numberofanalysis");// 2 in the sentence "2 per 10 pallet"
					info("Number of analysis to create : ", numberOfAnalysisToCreate);

					if( iNumberOfPalletCreated == 0 ){//The trigger is the 0 because analysis must also be created for the 1 time (mantis 0014739)

						if(iNumberOfFrequency != 1)//If the frequency is different of "per 1 pallet", increment the number of pallet created, otherwise, left it to 0
							iNumberOfPalletCreated++;

						dsFrequenciesRetrieved.setNumber(i, "batch_cmpt", iNumberOfPalletCreated);
						dsFilteredAnalysis.copyRow(dsFrequenciesRetrieved, i, numberOfAnalysisToCreate);
						dsFilteredAnalysis.setString(dsFilteredAnalysis.getRowCount()-1, "u_palletid", dsCurrentBatch.getValue(j, "u_palletid"));
					}
					else if (iNumberOfPalletCreated + 1 >= iNumberOfFrequency ){//Init the counter to 0. Like that, next time analysis will be created
						dsFrequenciesRetrieved.setNumber(i, "batch_cmpt", 0);
					}
					else{

						iNumberOfPalletCreated++;

						dsFrequenciesRetrieved.setNumber(i, "batch_cmpt", iNumberOfPalletCreated);
					}

					//Flag batch for update
					dsFrequenciesRetrieved.setString(i, "updatedflag", "Y");

				}
			}
			else if(type == MINUTES){

				int iMinutesFrequency = dsFrequenciesRetrieved.getInt(i, "numberfrequency", 0);// 10 in the sentence "2 per 10 minutes"
				int numberOfAnalysisToCreate = dsFrequenciesRetrieved.getInt(i ,"numberofanalysis");// 2 in the sentence "2 per 10 minutes"

				Calendar cLastExecution = dsFrequenciesRetrieved.getCalendar(i ,"last_execution", null);

				if( cLastExecution == null){
					dsFilteredAnalysis.copyRow(dsFrequenciesRetrieved, i, numberOfAnalysisToCreate);
					dsFilteredAnalysis.setString(dsFilteredAnalysis.getRowCount()+1, "u_palletid", dsCurrentBatch.getValue(0, "u_palletid"));
					dsFrequenciesRetrieved.setString(i, "updatedflag", "Y");
				}
				else{

					Calendar cTriggerThreshold = getTriggerThresholdCalendar(iMinutesFrequency, cLastExecution);

					Calendar cNow = GregorianCalendar.getInstance();

					if(cTriggerThreshold.before(cNow)){
						dsFilteredAnalysis.copyRow(dsFrequenciesRetrieved, i, numberOfAnalysisToCreate);
						dsFilteredAnalysis.setString(dsFilteredAnalysis.getRowCount()+1, "u_palletid", dsCurrentBatch.getValue(0, "u_palletid"));
						dsFrequenciesRetrieved.setString(i, "updatedflag", "Y");
					}
				}

			}

		}

		info("Method getAnalysisFilteredByFrequencyType End");
		return dsFilteredAnalysis;

	}

	private Calendar getTriggerThresholdCalendar(int iMinutesFrequency, Calendar cLastExecution) {
		info("Method getTriggerThresholdCalendar Start");

		Calendar cTreshold;

		if(this.sUserInputDate.length() > 0){
			M18NUtil mn = new M18NUtil(this.connectionInfo);
			cTreshold = mn.parseCalendar(sUserInputDate);
		}
		else
			cTreshold = (Calendar)cLastExecution.clone();

		cTreshold.add(Calendar.MINUTE, iMinutesFrequency);

		info("Method getTriggerThresholdCalendar End");
		return cTreshold;
	}

	private DataSet initBatchInformationFromPalletIds(String sqlFormattedPalletsId) {

		return qp.getSqlDataSet(concat("select ba.s_batchid, pal.u_palletid, ba.securitydepartment as plantid, ba.productid, ba.productversionid, ba.u_productionstage, ",
				"ba.u_workorderid, ba.u_supplierid, ba.u_erp_code, ba.securityuser, ba.u_samplepointid ",
				"from u_pallet pal join s_batch ba on ba.s_batchid = pal.batchid ",
				"where pal.u_palletid in ('",sqlFormattedPalletsId,"') order by s_batchid, pal.u_palletid "));

	}

	private DataSet getPalletFrequencies(String sSQLFormattedBatchId) {

		return qp.getSqlDataSet(concat("select pii.u_piinternalid, pii.u_sdcid, pii.u_keyid1 as s_batchid, pii.planid, pii.paramlistid, pii.paramlistversionid, pii.variantid, pii.laboratoryid, ",
				"pii.frequenceid, pii.relevant, pii.relevant_conformity, pii.many_samples_flag as manysamples, pii.last_execution, pii.batch_cmpt, freq.numberfrequency, freq.numberexecution as numberofanalysis, pl.u_category,  ",
				"Alpha.sampling_location, Alpha.process_phase, dpt.u_preprequiredflag, 'Initial' as samplestatus, ",
				"pii.u_qcshipmentflag ",
				"from u_piinternal pii ",
				"join u_frequency freq on pii.frequenceid = freq.u_frequencyid ",
				"join paramlist pl on pl.paramlistid = pii.paramlistid and pl.paramlistversionid = pii.paramlistversionid and pl.variantid = pii.variantid ",
				"join u_plan Alpha on Alpha.u_planid = pii.planid ",
				"join department dpt on dpt.departmentid = pii.laboratoryid ",
				"where u_sdcid = 'Batch' and u_keyid1 in ('", sSQLFormattedBatchId,"') and freq.frequencytype = 'pallet' ",
				"order by s_batchid "));

	}

	/**
	 * All analyses assigned to a same sample must come from control plans with the same "Sampling Location "
	 *  If the information "Control Point " is not defined at Batch Level and if "Sampling Location" defined at Control Plan level is not empty then this value is copied at Sample level in "Control Point ID" information (S_SAMPLE � SAMPLEPOINTID)
	 */
	private void overwriteSamplingLocation(DataSet dsPIInternal, DataSet dsBatchInfo){
		info("Method overwriteSamplingLocation Start");

		HashMap<String, String> hmFilter = new HashMap<String, String>();
		ArrayList<DataSet> alGroupedByBatch = new ArrayList<DataSet>();

		for (DataSet dsCurrentBatch : alGroupedByBatch) {

			String sCurrentBatchId = dsCurrentBatch.getValue(0, "s_batchid");
			hmFilter.put("s_batchid", sCurrentBatchId);

			String sBatchControlPointId = dsCurrentBatch.getValue(0, "u_samplepointid", "");
			if(sBatchControlPointId.length() > 0){
				DataSet dsPIInternalForCurrentBatch = dsPIInternal.getFilteredDataSet(hmFilter);
				for (int i = 0; i < dsPIInternalForCurrentBatch.getRowCount(); i++) {
					String sFrequencyControlPoint = dsPIInternalForCurrentBatch.getValue(i, "sampling_location", "");
					if(sFrequencyControlPoint.length() == 0)
						dsPIInternalForCurrentBatch.setString(i, "sampling_location", sBatchControlPointId);
				}
			}
		}
		info("Method overwriteSamplingLocation End");

	}

}

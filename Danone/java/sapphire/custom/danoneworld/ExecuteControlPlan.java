package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.Iterator;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.accessor.SequenceProcessor;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ExecuteControlPlan extends BaseAction {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;
	private SequenceProcessor sp = null;
	private String sBatchSecurityUser = "";
	private String fromincidentbutton = "";


	// Following dataset are used to hold items to create in batch for performance optimization
	private final DataSet dsSampleToCreate = new DataSet();
	private final DataSet dsAnalysisToCreate = new DataSet();
	private final DataSet dsSpecToCreate = new DataSet();
	private DataSet dsIncidents = new DataSet();
	private int uniqueSampleIncrement = 0;
	private final DataSet dsAnalysisFlaggedAsInternal = new DataSet();

	@Override
	public void processAction(PropertyList props) throws SapphireException {

		Logger.logInfo("***** CUST_SPLIMS: Action ExecuteControlPlan start...");

		// INPUT PROPERTIES
		String[] alBatchId = props.getProperty("keyid1", "").split(";");
		sBatchSecurityUser = props.getProperty("batchsecurityuser", "");

		fromincidentbutton = props.get("fromincidentbutton")==null?"":(String)props.get("fromincidentbutton");

		if(!fromincidentbutton.equals("Y")){
			fromincidentbutton = "N";
		}

		if (alBatchId.length == 0)
			return;

		// OPEN CONNECTION
		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();
		sp = this.getSequenceProcessor();

		for (int i = 0; i < alBatchId.length; i++) {

			String sBatchId = alBatchId[i];
			Logger.logInfo(new StringBuilder("***** CUST_SPLIMS: Batch Id = ").append(sBatchId).toString());

			// Get Batch Info
			DataSet dsBatchInfo = getBatchInfo(sBatchId);

			// Get Product Claims
			DataSet dsProductClaims = getProductClaims(dsBatchInfo.getString(0, "productid", ""));

			// Get Product Ingredients
			DataSet dsProductIngrs = getProductIngrs(dsBatchInfo.getString(0, "productid", ""));

			// Get Control Plans
			DataSet dsControlPlans = getControlPlans(dsBatchInfo, dsProductClaims, dsProductIngrs);

			// Create incident for each Control Plans if fromincidentbutton == 'Y'
			if(fromincidentbutton.equals("Y")){
				DataSet dsIncidents = generateIncident(dsControlPlans, sBatchId);
			}

			// Get Control Plans analysis
			DataSet dsPlanAnalysis = getPlanAnalysis(dsControlPlans);

			// Link Analysis to Incident
			if(fromincidentbutton.equals("Y")){
				linkNewIncidentToDsPlanAnalysis(dsPlanAnalysis, dsIncidents);
			}

			// Selection of analysis based on frequencies
			DataSet dsSelectedAnalysis = selectAnalysis(dsBatchInfo, dsPlanAnalysis);

			// Get Product Specification
			DataSet dsProductSpec = getProductSpec(dsBatchInfo, qp);

			createSamples(dsBatchInfo, dsSelectedAnalysis, dsProductSpec);

			updateFrequencies(dsPlanAnalysis);

			recordInternalFrequenciesAnalysis(sBatchId);

		}

		String sampleId = "";
		if (dsSampleToCreate.getRowCount() > 0) {
			ControlPlanRecorder cpr = new ControlPlanRecorder(getActionProcessor(), getQueryProcessor(), getSequenceProcessor());
			sampleId = cpr.persistData(dsSampleToCreate, dsAnalysisToCreate, dsSpecToCreate, false);
		}

		props.setProperty("newkeyid1", sampleId);

		if(fromincidentbutton.equals("Y") && dsIncidents.getRowCount()>0){
			String sNewincidentid = dsIncidents.getColumnValues("newincidentid", ";");
			props.setProperty("newincidentid", sNewincidentid);
		}


		Logger.logInfo("***** CUST_SPLIMS: Action ExecuteControlPlan end.");
	}

	private void recordInternalFrequenciesAnalysis(String sBatchId) throws ActionException {
		info("Method recordInternalFrequenciesAnalysis START");

		if (dsAnalysisFlaggedAsInternal.getRowCount() > 0) {
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "PIInternal");
			pl.setProperty("planid", dsAnalysisFlaggedAsInternal.getColumnValues("planid", ";"));
			pl.setProperty("u_sdcid", "Batch");
			pl.setProperty("u_keyid1", sBatchId);
			pl.setProperty("paramlistid", dsAnalysisFlaggedAsInternal.getColumnValues("paramlistid", ";"));
			pl.setProperty("paramlistversionid", dsAnalysisFlaggedAsInternal.getColumnValues("paramlistversionid", ";"));
			pl.setProperty("variantid", dsAnalysisFlaggedAsInternal.getColumnValues("variantid", ";"));
			pl.setProperty("laboratoryid", dsAnalysisFlaggedAsInternal.getColumnValues("laboratoryid", ";"));
			pl.setProperty("frequenceid", dsAnalysisFlaggedAsInternal.getColumnValues("frequenceid", ";"));
			pl.setProperty("relevant", dsAnalysisFlaggedAsInternal.getColumnValues("relevant", ";"));
			pl.setProperty("relevant_conformity", dsAnalysisFlaggedAsInternal.getColumnValues("relevant_conformity", ";"));
			pl.setProperty("many_samples_flag", dsAnalysisFlaggedAsInternal.getColumnValues("manysamples", ";"));
			pl.setProperty("u_qcshipmentflag", dsAnalysisFlaggedAsInternal.getColumnValues("u_qcshipmentflag", ";"));
			//qcshipment flag
			pl.setProperty("batch_cmpt", Integer.toString(0));
			pl.setProperty("copies", Integer.toString(dsAnalysisFlaggedAsInternal.getRowCount()));
			getActionProcessor().processAction("AddSDI", "1", pl);
		}

		info("Method recordInternalFrequenciesAnalysis END");
	}

	private DataSet getBatchInfo(String sBatchId) throws SapphireException {

		Logger.logInfo("***** CUST_SPLIMS: Function getBatchInfo start...");
		/* Edited By IA 04/01/2016 */
		// extra column u_production_line
		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("SELECT b.s_batchid      AS batchid, ");
		sbSQL.append("  b.productid           AS productid, ");
		sbSQL.append("  b.u_samplepointid     AS samplepointid, ");
		sbSQL.append("  b.u_production_line   AS productionlineid, ");
		sbSQL.append("  b.u_workorderid       AS workorderid, ");
		sbSQL.append("  b.securitydepartment  AS plantid, ");
		sbSQL.append("  b.u_productionstage   AS productionstage, ");
		sbSQL.append("  b.u_quantity          AS batchquantity, ");
		sbSQL.append("  b.u_supplierid        AS supplierid, ");
		sbSQL.append("  b.u_suppliersiteid    AS suppliersiteid, ");
		sbSQL.append("  b.u_destination       AS destinationid, ");
		sbSQL.append("  b.u_quantity_units    AS units, ");
		sbSQL.append("  b.u_erp_code          AS erpcode, ");
		sbSQL.append("  p.u_family1           AS pfamily1id, ");
		sbSQL.append("  p.u_family2           AS pfamily2id, ");
		sbSQL.append("  p.u_family3           AS pfamily3id, ");
		sbSQL.append("  p.u_family4           AS pfamily4id, ");
		sbSQL.append("  p.u_family5           AS pfamily5id, ");
		sbSQL.append("  p.u_family6           AS pfamily6id, ");
		sbSQL.append("  p.u_family7           AS pfamily7id, ");
		sbSQL.append("  p.u_family8           AS pfamily8id, ");
		sbSQL.append("  p.u_brand1            AS brand1, ");
		sbSQL.append("  p.u_brand2            AS brand2, ");
		sbSQL.append("  p.u_producttype       AS producttype, ");
		sbSQL.append("  p.productstage        AS productstatus, ");
		sbSQL.append("  d.u_parent_department AS cbuid ");
		sbSQL.append("FROM s_batch b, ");
		sbSQL.append("  s_product p, ");
		sbSQL.append("  department d ");
		sbSQL.append("WHERE b.s_batchid        = '");
		sbSQL.append(sBatchId);
		sbSQL.append("' ");
		sbSQL.append("AND b.productid          = p.s_productid ");
		sbSQL.append("AND b.batchstatus NOT   IN ('P','A','R','AWC','AWD') ");
		sbSQL.append("AND b.securitydepartment = d.departmentid");
		DataSet dsBatchInfo = qp.getSqlDataSet(sbSQL.toString());

		if (Logger.isDebugEnabled()) {
			Logger.logDebug("ExecuteControlPlan", "dsBatchInfo");
			dsBatchInfo.showData();
		}


		// Logger.logInfo("ExecuteControlPlan", "dsBatchInfo");
		// dsBatchInfo.showData();

		if (dsBatchInfo.getRowCount() > 0)
			getProductERPCode(dsBatchInfo);

		return dsBatchInfo;

	}

	/**
	 * To get the Product ERP Code from the product linked to the batch
	 *
	 * @param dsBatchInfo
	 */
	private void getProductERPCode(DataSet dsBatchInfo) {
		Logger.logInfo("ExecuteControlPlan", "Method getProductERPCode Start�");
		if (!dsBatchInfo.isValidColumn("producterpcode"))
			dsBatchInfo.addColumn("producterpcode", DataSet.STRING);

		String sSecurityDepartment = dsBatchInfo.getValue(0, "plantid", "");
		String sProductId = dsBatchInfo.getValue(0, "productid", "");

		StringBuilder sqlERPcode = new StringBuilder(" SELECT max(u_erpcode.u_erpnumber) erpnumber FROM u_erpcode ");
		sqlERPcode.append(" JOIN s_product ON u_erpcode.u_keyid1 = s_product.s_productid ");
		sqlERPcode.append(" WHERE u_erpcode.u_sdcid = 'Product' ");
		sqlERPcode.append(" AND u_erpcode.u_status = 'Active' ");
		sqlERPcode.append(" AND s_product.s_productid = '").append(sProductId).append("' ");
		sqlERPcode.append(" AND u_erpcode.u_departmentid = '").append(sSecurityDepartment).append("' ");

		DataSet dsERPcode = qp.getSqlDataSet(sqlERPcode.toString());
		if (Logger.isDebugEnabled()) {
			Logger.logDebug("ExecuteControlPlan", "dsERPcode");
			dsERPcode.showData();
		}
		// Logger.logInfo("ExecuteControlPlan", "dsERPcode");
		// dsERPcode.showData();

		dsBatchInfo.setValue(0, "producterpcode", dsERPcode.getValue(0, "erpnumber", ""));

		Logger.logInfo("ExecuteControlPlan", "Method getProductERPCode End�");
	}

	private DataSet getProductClaims(String sProductId) throws SapphireException {

		Logger.logInfo("***** CUST_SPLIMS: Function getProductClaims start...");

		DataSet dsProductClaims =
				qp.getSqlDataSet(new StringBuilder("SELECT u_claimid AS claimid ").append("FROM s_productu_claim ").append("WHERE s_productid = '").append(
						sProductId).append("' ").toString());
		// Logger.logInfo("ExecuteControlPlan", "dsProductClaims");
		dsProductClaims.showData();

		return dsProductClaims;
	}

	private DataSet getProductIngrs(String sProductId) throws SapphireException {

		Logger.logInfo("***** CUST_SPLIMS: Function getProductClaims start...");

		DataSet dsProductIngrs =
				qp.getSqlDataSet(new StringBuilder("SELECT u_ingredientid AS ingredientid ").append("FROM s_productu_ingredient ").append(
						"WHERE s_productid = '").append(sProductId).append("' ").toString());
		// Logger.logInfo("ExecuteControlPlan", "dsProductIngrs");
		dsProductIngrs.showData();

		return dsProductIngrs;
	}

	private DataSet getControlPlans(DataSet dsBatchInfo, DataSet dsProductClaims, DataSet dsProductIngrs) throws SapphireException {

		Logger.logInfo("***** CUST_SPLIMS: Function getControlPlans start...");

		String sProductId = dsBatchInfo.getString(0, "productid", "");
		String sPlantId = dsBatchInfo.getString(0, "plantid", "");
		String sProductionStage = dsBatchInfo.getString(0, "productionstage", "");
		String sSupplierId = dsBatchInfo.getString(0, "supplierid", "");
		String sSupplierSiteId = dsBatchInfo.getString(0, "suppliersiteid", "");
		String sDestination = dsBatchInfo.getString(0, "destinationid", "");
		String sPFamily1Id = dsBatchInfo.getString(0, "pfamily1id", "");
		String sPFamily2Id = dsBatchInfo.getString(0, "pfamily2id", "");
		String sPFamily3Id = dsBatchInfo.getString(0, "pfamily3id", "");
		String sPFamily4Id = dsBatchInfo.getString(0, "pfamily4id", "");
		String sPFamily5Id = dsBatchInfo.getString(0, "pfamily5id", "");
		String sPFamily6Id = dsBatchInfo.getString(0, "pfamily6id", "");
		String sPFamily7Id = dsBatchInfo.getString(0, "pfamily7id", "");
		String sPFamily8Id = dsBatchInfo.getString(0, "pfamily8id", "");
		String sPBrand1 = dsBatchInfo.getString(0, "brand1", "");
		String sPBrand2 = dsBatchInfo.getString(0, "brand2", "");
		String sProductType = dsBatchInfo.getString(0, "producttype", "");
		String sProdStatus = dsBatchInfo.getString(0, "productstatus", "");
		String sControlPointId = dsBatchInfo.getString(0, "samplepointid", "");
		/**/
		String sProductionLineID = dsBatchInfo.getString(0, "productionlineid", "");
		/**/
		String sCBUId = dsBatchInfo.getString(0, "cbuid", "");

		StringBuilder sWhereClause = new StringBuilder(512);

		// Condition on Product Id and type
		sWhereClause.append(" ( productid IS NULL OR productid = '").append(sProductId).append("' ) ").append(
				"AND ( producttype IS NULL OR producttype = '").append(sProductType).append("' ) ");

		// Condition on Plan Status
		sWhereClause.append(" AND ( planstatus = 'Approved' ) ");

		// Condition on Product Families
		if (!sPFamily1Id.equals(""))
			sWhereClause.append("AND ( prod_family1 IS NULL OR prod_family1 = '").append(sPFamily1Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family1 IS NULL ) ");
		if (!sPFamily2Id.equals(""))
			sWhereClause.append("AND ( prod_family2 IS NULL OR prod_family2 = '").append(sPFamily2Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family2 IS NULL ) ");
		if (!sPFamily3Id.equals(""))
			sWhereClause.append("AND ( prod_family3 IS NULL OR prod_family3 = '").append(sPFamily3Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family3 IS NULL ) ");
		if (!sPFamily4Id.equals(""))
			sWhereClause.append("AND ( prod_family4 IS NULL OR prod_family4 = '").append(sPFamily4Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family4 IS NULL ) ");
		if (!sPFamily5Id.equals(""))
			sWhereClause.append("AND ( prod_family5 IS NULL OR prod_family5 = '").append(sPFamily5Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family5 IS NULL ) ");
		if (!sPFamily6Id.equals(""))
			sWhereClause.append("AND ( prod_family6 IS NULL OR prod_family6 = '").append(sPFamily6Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family6 IS NULL ) ");
		if (!sPFamily7Id.equals(""))
			sWhereClause.append("AND ( prod_family7 IS NULL OR prod_family7 = '").append(sPFamily7Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family7 IS NULL ) ");
		if (!sPFamily8Id.equals(""))
			sWhereClause.append("AND ( prod_family8 IS NULL OR prod_family8 = '").append(sPFamily8Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family8 IS NULL ) ");


		// Condition on Brands
		if (!sPBrand1.equals(""))
			sWhereClause.append("AND ( brand1 IS NULL OR brand1 = '").append(sPBrand1).append("' ) ");
		else
			sWhereClause.append("AND ( brand1 IS NULL ) ");

		if (!sPBrand2.equals(""))
			sWhereClause.append("AND ( brand2 IS NULL OR brand2 = '").append(sPBrand2).append("' ) ");
		else
			sWhereClause.append("AND ( brand2 IS NULL ) ");


		// Condition on Plant
		sWhereClause.append("AND ( organization IS NULL ").append("OR organization = '").append(sPlantId).append("' ").append("OR organization = '").append(
				sCBUId).append("' ) ");

		// Condition on Supplier
		if (!sSupplierId.equals(""))
			sWhereClause.append("AND ( supplierid IS NULL OR supplierid = '").append(sSupplierId).append("' ) ");
		else
			sWhereClause.append("AND ( supplierid IS NULL ) ");

		// Condition on Supplier Site
		if (!sSupplierSiteId.equals(""))
			sWhereClause.append("AND ( suppliersiteid IS NULL OR suppliersiteid = '").append(sSupplierSiteId).append("' ) ");
		else
			sWhereClause.append("AND ( suppliersiteid IS NULL ) ");

		// Condition on Production stage
		if (!sProductionStage.equals("")) {
			sWhereClause.append("AND ( productionstage = 'For all' OR productionstage = '").append(sProductionStage).append("' ) ");
		} else {
			sWhereClause.append("AND ( productionstage IS NULL ) ");
		}

		// Condition on Destination
		if (!sDestination.equals(""))
			sWhereClause.append("AND ( destinationid IS NULL OR destinationid = '").append(sDestination).append("' ) ");
		else
			sWhereClause.append("AND ( destinationid IS NULL ) ");


		lg(" sControlPointId == " + sControlPointId);
		lg(" sProductionLineID == " + sProductionLineID);
		dsBatchInfo.showData();


		if (sProductionLineID.equals("")) {
			// batch has no productionline id
			// condition is on control point
			// OLD filter

			lg(" OLD search rule in effect !!");
			if (!sControlPointId.equals("")) {
				sWhereClause.append(" AND ( ").append("(samplepointid IS NULL AND point_group IS NULL) ").append("OR (samplepointid = '").append(
						sControlPointId).append("' AND point_group IS NULL)").append(
								"OR (samplepointid IS NULL AND point_group IN (SELECT grsp.u_groupid FROM u_groups_samplepoint grsp WHERE grsp.s_samplepointid = '").append(
										sControlPointId).append("') ) )");
			} else
				sWhereClause.append("AND ( samplepointid IS NULL AND point_group IS NULL ) ");



		} else {
			/*
			 * batch has a productionlineid take controlplans with the same productionlineid OR (
			 * controlplans with an empty productionlineid AND OLD Filter )
			 */
			lg(" NEW search rule in effect !! ");

			sWhereClause.append(" and ( productionlineid='" + sProductionLineID + "' OR ( ( productionlineid is null or productionlineid='' ) AND  ");

			// OLD Filter
			if (!sControlPointId.equals("")) {
				sWhereClause.append(" ( ");


				sWhereClause.append("  (samplepointid IS NULL AND point_group IS NULL) ");
				sWhereClause.append(" OR ");
				sWhereClause.append(" ( samplepointid =  '");
				sWhereClause.append(sControlPointId);
				sWhereClause.append("' AND point_group IS NULL ) ");
				sWhereClause.append(" OR ");
				sWhereClause.append(" (samplepointid IS NULL AND point_group IN (SELECT grsp.u_groupid FROM u_groups_samplepoint grsp WHERE grsp.s_samplepointid = '");
				sWhereClause.append(sControlPointId);
				sWhereClause.append("' ) ");
				sWhereClause.append(" ) ");
				sWhereClause.append(" ) ");
			} else {

				sWhereClause.append(" ( samplepointid IS NULL AND point_group IS NULL ) ");
			}


			sWhereClause.append(" ) ) ");

			lg(" sWhereClause at control plan ==  " + sWhereClause);

		}



		// Condition on Product Status
		if (!sProdStatus.equals(""))
			sWhereClause.append("AND ( productstatus IS NULL OR productstatus = '").append(sProdStatus).append("' ) ");
		else
			sWhereClause.append("AND ( productstatus IS NULL ) ");

		// Condition on Claims
		sWhereClause.append("AND ( claimid IS NULL OR claimid IN ('").append(dsProductClaims.getColumnValues("claimid", "','")).append("') ) ");

		// Condition on Ingredients
		sWhereClause.append("AND ( ingredientid IS NULL OR ingredientid IN ('").append(dsProductIngrs.getColumnValues("ingredientid", "','")).append(
				"') ) ");

		DataSet dsControlPlans =
				qp.getSqlDataSet(new StringBuilder("SELECT u_planid as planid ").append("FROM u_plan ").append("WHERE ").append(sWhereClause).append(" ").toString());
		if (Logger.isDebugEnabled()) {
			Logger.logDebug("EXECUTECONTROLPLAN", "dsControlPlans:");
			dsControlPlans.showData();
		}

		Logger.logInfo("EXECUTECONTROLPLAN", "dsControlPlans:");
		dsControlPlans.showData();

		return dsControlPlans;

	}

	private DataSet getPlanAnalysis(DataSet dsControlPlans) throws SapphireException {

		Logger.logInfo("ExecuteControlPlan", "Method getPlanAnalysis Start...");

		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT Pi.U_Planitemid As Planitemid, Pi.Paramlistid As Paramlistid, Pi.Variantid As Variantid, Maxprl.Paramlistversionid AS paramlistversionid, ");
		sbSQL.append("Pi.Planid As Planid, Pi.Many_Samples_Flag As Manysamples, f.frequencytype as frequencytype, f.numberfrequency as numberoffrequency, ");
		sbSQL.append("f.numberexecution as numberofanalysis, Pi.Batch_Cmpt As Batchcounter, Pi.Last_Execution As Lastexecutiondt, Pi.Laboratoryid As Laboratoryid, ");
		sbSQL.append("Pi.Relevant As Relevant, Pi.Relevant_Conformity As Relevant_Conformity, Pi.u_qcshipmentflag As u_qcshipmentflag, ");
		//qcshipment flag from control plan
		sbSQL.append("Pln.Process_Phase As process_phase, Pln.sampling_location As sampling_location, Prl.u_category AS category, ");
		sbSQL.append("Pi.usersequence AS usersequence, pi.internalfrequency, pi.frequenceid, ");
		sbSQL.append("department.u_preprequiredflag AS preprequiredflag ");
		sbSQL.append("FROM U_Plan Pln ");
		sbSQL.append("JOIN U_Planitem Pi ON pln.U_Planid = Pi.Planid ");
		sbSQL.append("JOIN U_Frequency F On  Pi.Frequenceid = F.U_Frequencyid ");
		sbSQL.append("JOIN (Select pl.Paramlistid As Paramlistid, pl.Variantid As Variantid, CAST(Max(Paramlistversionid) AS NVARCHAR) As Paramlistversionid, securitydepartment ");
		sbSQL.append("From Paramlist Pl ");
		sbSQL.append("Where Versionstatus = 'A' ");
		sbSQL.append("Group By Pl.Paramlistid, Pl.Variantid, securitydepartment ) Maxprl ");
		sbSQL.append("ON Maxprl.Paramlistid = Pi.Paramlistid ");
		sbSQL.append("And Maxprl.Variantid = Pi.Variantid ");
		sbSQL.append("And Maxprl.Securitydepartment = Pi.Organization ");
		sbSQL.append("Join Paramlist Prl On Prl.Paramlistid = Maxprl.Paramlistid ");
		sbSQL.append("And Prl.Variantid = Maxprl.Variantid ");
		sbSQL.append("And Prl.Paramlistversionid = Maxprl.Paramlistversionid ");
		sbSQL.append("JOIN department ON  Pi.Laboratoryid = department.departmentid ");
		sbSQL.append("Where Pln.U_Planid IN ('").append(dsControlPlans.getColumnValues("planid", "','")).append("') ");
		DataSet dsPlansAnalysis = qp.getSqlDataSet(sbSQL.toString());

		debug("Plan items retrieved for given control plan : ", dsPlansAnalysis);

		DataSet dsPlanAnalysisMinusInternalAnalysis = substractAnalysisWithInternalFrequencies(dsPlansAnalysis);

		return dsPlanAnalysisMinusInternalAnalysis;

	}

	private DataSet substractAnalysisWithInternalFrequencies(DataSet dsPlansAnalysis) {

		DataSet dsPlanAnalysisMinusInternalAnalysis = new DataSet();

		for (int i = 0; i < dsPlansAnalysis.getRowCount(); i++) {
			if (dsPlansAnalysis.getValue(i, "internalfrequency", "N").equals("Y"))
				dsAnalysisFlaggedAsInternal.copyRow(dsPlansAnalysis, i, 1);
			else
				dsPlanAnalysisMinusInternalAnalysis.copyRow(dsPlansAnalysis, i, 1);
		}

		return dsPlanAnalysisMinusInternalAnalysis;
	}

	/**
	 * Check witch Analysis must be applied based on Frequencies
	 *
	 * @param dsBatchInfo DataSet with Batch Info
	 * @param dsPlanAnalysis DataSet with Control Plan Analysis
	 * @return DataSet of Analysis to apply
	 * @throws Exception
	 */
	private DataSet selectAnalysis(DataSet dsBatchInfo, DataSet dsPlanAnalysis) throws SapphireException {

		Logger.logInfo("ExecuteControlPlan", "Method selectAnalysis1 Start...");

		// New DataSet Construction
		DataSet dsSelectedAnalysis = new DataSet();
		DataSet dsBatchPalletInfo = new DataSet();

		String sBatchQuantityUnits = dsBatchInfo.getValue(0, "units", "");
		double dBatchQuantity = dsBatchInfo.getDouble(0, "batchquantity", 0);
		String sBatchId = dsBatchInfo.getValue(0, "batchid", "");

		if (dsPlanAnalysis.findRow("frequencytype", "th Pallet")>=0){
			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append(" SELECT u_palletid, CAST(u_palletorder AS NVARCHAR) palletorder ");
			sbSQL.append(" FROM u_pallet ");
			sbSQL.append(" WHERE batchid = '").append(dsBatchInfo.getValue(0, "batchid", "")).append("'");
			sbSQL.append(" ORDER BY u_palletorder");
			dsBatchPalletInfo = qp.getSqlDataSet(sbSQL.toString());
			dsBatchPalletInfo.showData();
		}		

		for (int i = 0; i < dsPlanAnalysis.getRowCount(); i++) {

			if (dsPlanAnalysis.getValue(i, "paramlistversionid", "").equals("")) {
				Logger.logInfo(new StringBuilder("***** CUST_INFO : No active version found for analysis ").append(
						dsPlanAnalysis.getValue(i, "paramlistid", "")).append("(").append(dsPlanAnalysis.getValue(0, "variantid", "")).append(")").toString());
				continue;
			}

			String sFrequencyType = dsPlanAnalysis.getString(i, "frequencytype", "");
			int iNumberOfFrequency = dsPlanAnalysis.getInt(i, "numberoffrequency", 0);
			int iBatchCounter = dsPlanAnalysis.getInt(i, "batchcounter", iNumberOfFrequency) + 1;


			if (sFrequencyType.equalsIgnoreCase("Batches")) {

				if (iBatchCounter >= iNumberOfFrequency) {
					Logger.logInfo(this.getClass().getSimpleName(),"***** CUST_INFO : Enterring the if condition ");
					dsPlanAnalysis.setNumber(i, "batchcounter", 0);
					dsPlanAnalysis.setString(i, "updatedflag", "Y");
					dsSelectedAnalysis.copyRow(dsPlanAnalysis, i, dsPlanAnalysis.getInt(i, "numberofanalysis"));
				} else {
					Logger.logInfo(this.getClass().getSimpleName(),"***** CUST_INFO : Enterring in the else condition ");
					dsPlanAnalysis.setNumber(i, "batchcounter", iBatchCounter);
					dsPlanAnalysis.setString(i, "updatedflag", "Y");
				}

			}
			// 170404_FDS_BAMBOO_Mantis0020012_V2 Start
			else if (sFrequencyType.equalsIgnoreCase("th Pallet")){

				HashMap<String, String> hmFilter = new HashMap<String, String>();
				hmFilter.put("palletorder", Integer.toString(iNumberOfFrequency));
				DataSet dsPalletTHInfo =dsBatchPalletInfo.getFilteredDataSet(hmFilter);

				for(int j=0; j<dsPalletTHInfo.getRowCount(); j++){
					dsPlanAnalysis.setString(i, "ThPalletid", dsPalletTHInfo.getValue(j, "u_palletid", ""));
					dsSelectedAnalysis.copyRow(dsPlanAnalysis, i, dsPlanAnalysis.getInt(i, "numberofanalysis"));
				}

			} // 170404_FDS_BAMBOO_Mantis0020012_V2 End

			else if (sFrequencyType.equalsIgnoreCase("Days")) {

				if (dsPlanAnalysis.isNull(i, "lastexecutiondt")) {
					Logger.logInfo("lastexecutiondt IS NULL...");
					dsSelectedAnalysis.copyRow(dsPlanAnalysis, i, dsPlanAnalysis.getInt(i, "numberofanalysis"));
					dsPlanAnalysis.setString(i, "updatedflag", "Y");
				} else {
					// MODIFIER PAR MAADALLAH MOHAMED LE 03/07/2012 SFD : 120529_FRS_Bamboo_Bledina_V.7.0
					// DRAFT.doc ( 7 )
					// PAS DE PRISE EN CHARGE DU TEMPS
					Calendar cLastExecutionDt = dsPlanAnalysis.getCalendar(i, "lastexecutiondt");
					cLastExecutionDt.set(Calendar.HOUR, 00);
					cLastExecutionDt.set(Calendar.MINUTE, 00);
					cLastExecutionDt.set(Calendar.SECOND, 00);
					cLastExecutionDt.set(Calendar.MILLISECOND, 00);
					Logger.logDebug("cLastExecutionDt >> " + cLastExecutionDt);
					Calendar cToday = new GregorianCalendar();
					cToday.set(Calendar.HOUR, 00);
					cToday.set(Calendar.MINUTE, 00);
					cToday.set(Calendar.SECOND, 00);
					cLastExecutionDt.set(Calendar.MILLISECOND, 00);
					Logger.logDebug("cToday >> " + cLastExecutionDt);
					double dNbDays = (cToday.getTimeInMillis() - cLastExecutionDt.getTimeInMillis()) / (1000 * 60 * 60 * 24);

					if (dNbDays >= iNumberOfFrequency) {
						dsSelectedAnalysis.copyRow(dsPlanAnalysis, i, dsPlanAnalysis.getInt(i, "numberofanalysis"));
						dsPlanAnalysis.setString(i, "updatedflag", "Y");
					} else {
						dsPlanAnalysis.setString(i, "updatedflag", "N");
					}

				}

			}

			else if (!sFrequencyType.equalsIgnoreCase("Time")) {

				logger.info(new StringBuilder("Quantity before conversion : ").append(dBatchQuantity).toString());

				// Units Convertion
				ActionBlock actionBlock = new ActionBlock();
				actionBlock.setAction("convertUnits", "ConvertUnits", "1");
				actionBlock.setActionProperty("convertUnits", "fromunit", sBatchQuantityUnits);
				actionBlock.setActionProperty("convertUnits", "tounit", sFrequencyType);
				actionBlock.setActionProperty("convertUnits", "oldvalue", Double.toString(dBatchQuantity));
				ap.processActionBlock(actionBlock, false);
				String newQuantite = actionBlock.getActionProperty("convertUnits", "newvalue");
				Double dConvertedQuantity = new Double(newQuantite);

				logger.info(new StringBuilder("Quantity after conversion : ").append(dConvertedQuantity).toString());

				int iNumberOfAnalysis = (int) Math.ceil(dConvertedQuantity.doubleValue() / iNumberOfFrequency);
				dsSelectedAnalysis.copyRow(dsPlanAnalysis, i, iNumberOfAnalysis * dsPlanAnalysis.getInt(i, "numberofanalysis"));
				dsPlanAnalysis.setString(i, "updatedflag", "Y");

			}


		}

		info("Selected analysis filtered by frequencies : ", dsSelectedAnalysis);

		return dsSelectedAnalysis;

	}

	public static DataSet getProductSpec(DataSet dsBatchInfo, QueryProcessor qp) throws SapphireException {

		Logger.logInfo("ExecuteControlPlan", "Method getProductSpec Start...");

		DataSet dsProductSpec =
				qp.getSqlDataSet(new StringBuilder("SELECT sdis.keyid1 AS productid, s.specid AS specid, s.specversionid, ").append(
						"s.securitydepartment AS securitydepartment ").append("FROM sdispec sdis, spec s ").append("WHERE sdis.sdcid = 'Product' ").append(
								"AND sdis.keyid1 = '").append(dsBatchInfo.getColumnValues("productid", "")).append("' ").append("AND s.specid = sdis.specid ").append(
										"AND s.specversionid =( SELECT MAX(s2.specversionid) ").append("  FROM spec s2 ").append("  WHERE s2.specid = s.specid ").append(
												"  AND s2.securitydepartment = s.securitydepartment ").append("  AND s2.versionstatus = 'A' ) ").append("AND s.securitydepartment = '").append(
														dsBatchInfo.getColumnValues("plantid", "")).append("' ").toString());
		debug("Specifications linked to products ", dsProductSpec);

		return dsProductSpec;

	}


	/**
	 * Creation of Samples based on DataSet dsSelectedAnalysis.
	 *
	 * @param dsBatchInfo DataSet with BatchInfo
	 * @param dsSelectedAnalysis DataSet with Control Plans Analysis
	 * @param dsProductSpec DataSet with Product Specifications
	 * @return New Sample IDS separated by ";"
	 * @throws Exception
	 */
	private void createSamples(DataSet dsBatchInfo, DataSet dsSelectedAnalysis, DataSet dsProductSpec) throws SapphireException {

		Logger.logInfo("ExecuteControlPlan", "Method createSamples Start...");

		String sBatchId = dsBatchInfo.getString(0, "batchid", "");
		String sERPCode = dsBatchInfo.getString(0, "erpcode", "");
		String sSupplierId = dsBatchInfo.getString(0, "supplierid", "");
		String sSecurityDepartment = dsBatchInfo.getString(0, "plantid", "");
		String sProductId = dsBatchInfo.getString(0, "productid", "");
		String sSamplePointId = dsBatchInfo.getString(0, "samplepointid", "");
		String sWorkOrderId = dsBatchInfo.getString(0, "workorderid", "");
		String sProductionStage = dsBatchInfo.getString(0, "productionstage", "");
		String sProductERPCode = dsBatchInfo.getValue(0, "producterpcode", "");

		// FRS Bamboo Lot 2 & 3 (FRS_15) Start
		String sProductionLine = dsBatchInfo.getString(0, "productionline", "");
		String sSampleType = "";
		if(sProductionLine.equals("") && sProductionStage.equals("")){
			sSampleType = "Reception Sample";
		}else if(sProductionLine.equals("") || sProductionStage.equals("")){
			sSampleType = "Production Sample";
		}
		// FRS Bamboo Lot 2 & 3 (FRS_15) End


		dsSelectedAnalysis.sort("laboratoryid,process_phase,sampling_location,category,ThPalletid");

		@SuppressWarnings("unchecked")
		ArrayList<DataSet> alSampleAnalysis = dsSelectedAnalysis.getGroupedDataSets("laboratoryid,process_phase,sampling_location,category,ThPalletid");

		if (alSampleAnalysis.size() == 0) {
			return;
		}

		for (DataSet dsSampleAnalysis : alSampleAnalysis) {

			String sSamplingLocation = dsSampleAnalysis.getString(0, "sampling_location", "");
			String sProcessPhase = dsSampleAnalysis.getString(0, "process_phase", "");

			if (Logger.isDebugEnabled()) {
				Logger.logDebug("ExecuteControlPlan", "dsSampleAnalysis after order by:");
				dsSampleAnalysis.showData();
			}
			Logger.logInfo("ExecuteControlPlan", "dsSampleAnalysis after order by:");
			dsSampleAnalysis.showData();

			if (dsSampleAnalysis.getRowCount() == 0) {
				return;
			}

			dsSampleAnalysis.sort("paramlistid,paramlistversionid,variantid");

			updateCounterAndDatasetColumns(dsSampleAnalysis);//Mantis 0021708

			// Analysis assignment
			dsSampleAnalysis.sort("counter A");

			if (Logger.isDebugEnabled()) {
				Logger.logDebug("ExecuteControlPlan", "dsSampleAnalysis after update counter and dataset:");
				dsSampleAnalysis.showData();
			}
			Logger.logInfo("ExecuteControlPlan", "dsSampleAnalysis after update counter and dataset:");
			dsSampleAnalysis.showData();
			@SuppressWarnings("unchecked")
			ArrayList<DataSet> alGroupByCounter = dsSampleAnalysis.getGroupedDataSets("counter");

			for (Iterator<DataSet> it2 = alGroupByCounter.iterator(); it2.hasNext();) {

				Logger.logInfo("***** SPLIMS : Debut de creation d'un Sample...");

				DataSet dsOneSample = it2.next();

				if (Logger.isDebugEnabled()) {
					Logger.logDebug("ExecuteControlPlan", "dsOneSample:");
					dsOneSample.showData();
				}
				Logger.logInfo("ExecuteControlPlan", "dsOneSample:");
				dsOneSample.showData();

				String sPrepRequiredFlag = dsOneSample.getString(0, "preprequiredflag", "");
				String sPalletId = dsOneSample.getString(0, "ThPalletid", ""); // 170404_FDS_BAMBOO_Mantis0020012_V2

				int lastrow = dsSampleToCreate.addRow();
				dsSampleToCreate.setString(lastrow, "sampledesc",
						new StringBuilder("Auto ").append(sBatchId).append(" (").append(sERPCode).append(" / ").append(sProductERPCode).append(")").toString());
				dsSampleToCreate.setString(lastrow, "samplestatus", "Initial");
				dsSampleToCreate.setString(lastrow, "batchid", sBatchId);
				dsSampleToCreate.setString(lastrow, "reviewrequiredflag", "N");
				dsSampleToCreate.setString(lastrow, "u_sampling_dt", "N");
				dsSampleToCreate.setString(lastrow, "collectiondt", "N");
				dsSampleToCreate.setString(lastrow, "productid", sProductId);
				dsSampleToCreate.setString(lastrow, "securitydepartment", sSecurityDepartment);
				dsSampleToCreate.setString(lastrow, "u_supplierid", sSupplierId);
				if (!sSamplePointId.equals(""))
					dsSampleToCreate.setString(lastrow, "samplepointid", sSamplePointId);
				else if (!sSamplingLocation.equals(""))
					dsSampleToCreate.setString(lastrow, "samplepointid", sSamplingLocation);
				if (!sProcessPhase.equals(""))
					dsSampleToCreate.setString(lastrow, "u_process_phase", sProcessPhase);
				dsSampleToCreate.setString(lastrow, "u_supplier", sSupplierId);
				dsSampleToCreate.setString(lastrow, "u_productionstage", sProductionStage);
				dsSampleToCreate.setString(lastrow, "sampletypeid", sSampleType); 	// FRS Bamboo Lot 2 & 3 (FRS_15)
				if (!sPalletId.equals(""))										// 170404_FDS_BAMBOO_Mantis0020012_V2
					dsSampleToCreate.setString(lastrow, "u_palletid", sPalletId);	// 170404_FDS_BAMBOO_Mantis0020012_V2
				if (!sWorkOrderId.equals(""))
					dsSampleToCreate.setString(lastrow, "u_production_dt", "N");
				dsSampleToCreate.setString(lastrow, "u_prep_required_flag", sPrepRequiredFlag);
				dsSampleToCreate.setString(lastrow, "u_localtime", Utils.getLocalDate(connectionInfo.getConnectionId()));
				if (sBatchSecurityUser != null && !sBatchSecurityUser.equals(""))
					dsSampleToCreate.setString(lastrow, "securityuser", sBatchSecurityUser);
				if (sERPCode.length() > 0)
					dsSampleToCreate.setString(lastrow, "u_erp_number", sERPCode);

				int thisSampleIncrement = uniqueSampleIncrement++;

				dsSampleToCreate.setNumber(lastrow, "sampleincrement", thisSampleIncrement);


				dsOneSample.sort("Planid,usersequence");
				dsOneSample.setNumber(-1, "sampleincrement", thisSampleIncrement);
				for (int i = 0; i < dsOneSample.getRowCount(); i++) {
					dsAnalysisToCreate.copyRow(dsOneSample, i, 1);

				}
				Logger.logDebug("dsAnalysisToCreate: "+dsAnalysisToCreate);
				//dsAnalysisToCreate
				// Add product specifications
				for (int i = 0; i < dsProductSpec.getRowCount(); i++) {
					int currow = dsSpecToCreate.addRow();
					dsSpecToCreate.setString(currow, "specid", dsProductSpec.getValue(i, "specid", ""));
					dsSpecToCreate.setString(currow, "specversionid", dsProductSpec.getValue(i, "specversionid", ""));
					dsSpecToCreate.setNumber(currow, "sampleincrement", thisSampleIncrement);
				}


			}
		}

	}

	public static void updateCounterAndDatasetColumns(DataSet dsSampleAnalysis) {
		String sCurrentAnalysis = "";
		String sPreviousAnalysis = "";
		String sCurrentPallet = "";
		String sPreviousPallet = "";

		int counter = 0;
		int dataset = 0;

		for (int j = 0; j < dsSampleAnalysis.getRowCount(); j++) {

			boolean bOneSampleByAnalysis = dsSampleAnalysis.getValue(j, "manysamples", "").equalsIgnoreCase("Y");// flag
			// :
			// One
			// Analysis
			// By
			// Sample
			// ?
			sCurrentAnalysis = new StringBuilder(dsSampleAnalysis.getValue(j, "paramlistid", ""))// primary
			// key of
			// analysis
			.append(dsSampleAnalysis.getValue(j, "paramlistversionid", "")).append(dsSampleAnalysis.getValue(j, "variantid", "")).toString();

					if (sCurrentAnalysis.equals(sPreviousAnalysis) && bOneSampleByAnalysis) {
						++counter;
						dataset = 1;
					} else if (sCurrentAnalysis.equals(sPreviousAnalysis) && !bOneSampleByAnalysis) {
						counter = 1;
						++dataset;
					} else if (!sCurrentAnalysis.equals(sPreviousAnalysis)) {
						counter = 1;
						dataset = 1;
					} else {
						counter = 1;
						++dataset;
					}

			dsSampleAnalysis.setString(j, "counter", String.valueOf(counter));
			dsSampleAnalysis.setString(j, "dataset", Integer.toString(dataset));

			sPreviousAnalysis = sCurrentAnalysis;

		}
	}


	private void updateFrequencies(DataSet dsPlanAnalysis) throws SapphireException {

		Logger.logInfo("***** SPLIMS : Function updateFrequencies start...");

		HashMap<String, String> hmFilter = new HashMap<String, String>();
		hmFilter.put("updatedflag", "Y");
		DataSet dsFrequenciesToUpdate = dsPlanAnalysis.getFilteredDataSet(hmFilter);

		Logger.logInfo("***** SPLIMS : dsFrequenciesToUpdate");
		dsFrequenciesToUpdate.showData();

		ActionBlock ab = new ActionBlock();
		for (int i = 0; i < dsFrequenciesToUpdate.getRowCount(); i++) {
			String sUpdateFrequency = new StringBuilder("updateFrequency").append(i).toString();
			ab.setAction(sUpdateFrequency, "EditSDI", "1");
			ab.setActionProperty(sUpdateFrequency, "sdcid", "PlanItem");
			ab.setActionProperty(sUpdateFrequency, "keyid1", dsFrequenciesToUpdate.getString(i, "planitemid", ""));
			ab.setActionProperty(sUpdateFrequency, "batch_cmpt", dsFrequenciesToUpdate.getValue(i, "batchcounter", "0"));
			ab.setActionProperty(sUpdateFrequency, "planitemdesc", dsFrequenciesToUpdate.getValue(i, "batchcounter", "0"));
			ab.setActionProperty(sUpdateFrequency, "last_execution", "N");
		}
		ap.processActionBlock(ab, false);

	}


	/**
	 * This method is used to create an incident, when "ExecuteControlPlan" is executed from "Incident" button in the "ProduceBatchList" page
	 * FRS_BAMBOO_Lot2&3_Final updated_v19062017.docx - FRS_21
	 * @throws SapphireException
	 */
	private DataSet generateIncident(DataSet dsControlPlans, String sBatchId) throws SapphireException {
		Logger.logInfo("***** SPLIMS : Function generateIncident start ...");

		dsIncidents = new DataSet();
		int incidentRow = 0;

		StringBuilder sbIncdtTempFromCtrlPlan = new StringBuilder();
		sbIncdtTempFromCtrlPlan.append(" SELECT u_planid, incidenttemplate ");
		sbIncdtTempFromCtrlPlan.append(" FROM u_plan ");
		sbIncdtTempFromCtrlPlan.append(" WHERE u_planid IN ('").append(dsControlPlans.getColumnValues("planid", "','")).append("') ");
		sbIncdtTempFromCtrlPlan.append(" AND incidenttemplate is not null ");
		DataSet dsIncdtTempFromCtrlPlan = qp.getSqlDataSet(sbIncdtTempFromCtrlPlan.toString());
		Logger.logInfo("dsIncdtTempFromCtrlPlan.showData(): ");
		dsIncdtTempFromCtrlPlan.showData();

		for(int i = 0; i < dsIncdtTempFromCtrlPlan.getRowCount(); i++){
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "LV_Incdt");
			pl.setProperty("templatekeyid1", dsIncdtTempFromCtrlPlan.getValue(i, "incidenttemplate", ""));
			pl.setProperty("u_incidenttemplate", dsIncdtTempFromCtrlPlan.getValue(i, "incidenttemplate", ""));
			pl.setProperty("u_linksdcid", "Batch");
			pl.setProperty("u_linkkeyid1", sBatchId);
			getActionProcessor().processAction("AddSDI", "1", pl);

			incidentRow = dsIncidents.addRow();
			dsIncidents.setString(incidentRow, "newincidentid", pl.getProperty("newkeyid1"));
			dsIncidents.setString(incidentRow, "planid", dsIncdtTempFromCtrlPlan.getValue(i, "u_planid"));
		}
		Logger.logInfo("dsIncidents: ");
		dsIncidents.showData();

		Logger.logInfo("***** SPLIMS : Function generateIncident end.");

		return dsIncidents;
	}

	private void linkNewIncidentToDsPlanAnalysis(DataSet dsPlanAnalysis, DataSet dsIncidents){
		Logger.logInfo("***** SPLIMS : Function linkNewIncidentToDsPlanAnalysis start...");
		for(int i=0 ; i< dsPlanAnalysis.getRowCount(); i++){
			String sCurrentPlanId = dsPlanAnalysis.getValue(i, "planid", "");

			HashMap<String,String> hmFilter=new HashMap<String,String>();
			hmFilter.put("planid", sCurrentPlanId);
			DataSet dsCurrentIncident = dsIncidents.getFilteredDataSet(hmFilter);

			String sCurrentIncidentId = dsCurrentIncident.getValue(0, "newincidentid", "");

			dsPlanAnalysis.setString(i, "incidentid", sCurrentIncidentId);
		}
		Logger.logInfo("dsPlanAnalysis: ");
		dsPlanAnalysis.showData();

		Logger.logInfo("***** SPLIMS : Function linkNewIncidentToDsPlanAnalysis end.");
	}


	private static void debug(Object... o) {
		CustomLogUtil.debug("ExecuteControlPlan", o);
	}


	private void info(Object... o) {
		CustomLogUtil.info("ExecuteControlPlan", o);
	}

	public void lg(String msg) {
		Logger.logInfo(" ExecuteControlPlan.java ", msg);
	}


}

package sapphire.custom.danoneworld;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;


/**
 * The action is used to add control sample to the current batch of a workorder.
 * <BR>Author: dsoares
 * <BR>Creation Date: 01/09/2009
 * <BR>Last Revision: 07/29/2010 by dsoares
 */
public class AddControlSample extends BaseAction{

	QueryProcessor qp;
	ActionProcessor ap;

	/**
	 * Hold a key/value mapping between substitution samples code that are not still created and newkeyid1
	 */
	private final HashMap<Integer, String> hmSubstitutionCode = new HashMap<Integer, String>();

	//Following dataset are used to hold items to create in batch for performance optimization
	private final DataSet dsSampleToCreate = new DataSet();
	private final DataSet dsDataSetToCreate = new DataSet();
	private final DataSet dsSpecToCreate = new DataSet();
	private int uniqueSampleIncrement = 0;


	public int processAction(String actionid, String actionversionid, HashMap properties){

		info("----------------- ACTION AddControlSample START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		String keyid1 = properties.get("batchid")==null?"":(String)properties.get("batchid");

		if(keyid1.length()==0){
			setError("AddControlSample", TYPE_FAILURE, "BatchId can't be retrieved.");
			info("BatchId can't be retrieved.");
			return FAILURE;
		}
		info(new StringBuilder("Batch Id : ").append(keyid1).toString());

		DataSet dsCurrentActiveBatch = qp.getSqlDataSet(
				new StringBuilder("SELECT b2.s_batchid, b2.u_workorderid ")
				.append("FROM s_batch b1, s_batch b2, s_product p ")
				.append("WHERE b1.s_batchid='").append(keyid1).append("' ")
				.append("AND b1.u_workorderid=b2.u_workorderid ")
				.append("AND b2.U_PRODUCTIONSTAGE NOT IN ('End of batch','End of production') ")
				.append("AND b1.productid = p.s_productid ")
				.append("AND p.u_producttype IN ('Semi Finished','Finished','Intermediate') ")
				.append("ORDER BY b2.createdt DESC ").toString());

		keyid1 = dsCurrentActiveBatch.getValue(0, "s_batchid", "");

		if(dsCurrentActiveBatch.getRowCount()==0){
			setError("AddControlSample", TYPE_FAILURE, new StringBuilder("No batch at status different of <cite>'End of batch','End of production'</cite> was found for the production order of the selected batch ").append(keyid1).append(" or batch product type is not '<cite>Semi Finished</cite>', '<cite>Finished</cite>' or '<cite>Intermediate</cite>'").toString());
			return FAILURE;
		}
		else if(dsCurrentActiveBatch.getRowCount()>1){
			setInfoError(new StringBuilder("More than one batch at status different of <cite>'End of batch','End of production'</cite> were found for the production order '").append(dsCurrentActiveBatch.getValue(0, "u_workorderid", "")).append("'. Batch ").append(keyid1).append(" will be used for following operations.").toString());
		}
		try{

			//Get Batch Info
			DataSet dsBatchInfo = getBatchInfo(keyid1);

			//Get Product Claims
			DataSet dsProductClaims = getProductClaims(dsBatchInfo.getString(0, "productid", ""));

			//Get Product Ingredients
			DataSet dsProductIngrs = getProductIngrs(dsBatchInfo.getString(0, "productid", ""));

			//Get Control Plans
			DataSet dsControlPlans = getControlPlans(dsBatchInfo, dsProductClaims, dsProductIngrs);

			//Get Control Plans analysis
			DataSet dsPlanAnalysis = getPlanAnalysis(dsControlPlans);

			//Selection of analysis based on frequencies
			DataSet dsSelectedAnalysis = selectAnalysis(dsBatchInfo, dsPlanAnalysis);

			//Get Product Specification
			DataSet dsProductSpec = getProductSpec(dsBatchInfo);

			//Samples creation
			String createdSamples = createSamples(dsBatchInfo, dsSelectedAnalysis, dsProductSpec);
			createdSamples = createdSamples==null?"":createdSamples;

			//Update Frequencies
			updateFrequencies(dsPlanAnalysis);


			String sampleId = persistData();

			if(sampleId.length()>0)
				properties.put("newkeyid1", new StringBuilder("<a href=\"#\" onclick=\"window.open('rc?command=page&page=ReportListByQueryV2&query=ReportByCategory&param1=SampleLabel&reportitemsdcid=Sample&reportitemkeyid1=").append(sampleId).append("&reportitemkeyid2=").append(this.connectionInfo.getConnectionId()).append("&reportitemkeyid3=").append(this.connectionInfo.getSysuserId()).append("');return false;\">Print Sample Label for the new control sample(s)</a>").toString());
			else
				properties.put("newkeyid1", "Operation Successful");

			/*info(new StringBuilder("createdSamples : ").append(createdSamples).toString());
			info(new StringBuilder("getConnectionId : ").append(this.connectionInfo.getConnectionId()).toString());
			info(new StringBuilder("getSysuserId : ").append(this.connectionInfo.getSysuserId()).toString());

			if(createdSamples.length()>0)
				properties.put("newkeyid1", new StringBuilder("<a href=\"#\" onclick=\"window.open('rc?command=page&page=ReportListByQueryV2&query=ReportByCategory&param1=SampleLabel&reportitemsdcid=Sample&reportitemkeyid1=").append(createdSamples).append("&reportitemkeyid2=").append(this.connectionInfo.getConnectionId()).append("&reportitemkeyid3=").append(this.connectionInfo.getSysuserId()).append("');return false;\">Print Sample Label for the new control sample(s)</a>").toString());
			else
				properties.put("newkeyid1", "Operation Successful");*/
		}
		catch(Exception e){
			setError("AddControlSample", TYPE_FAILURE, e.getMessage());
			info(e.getMessage());
			e.printStackTrace();
			return FAILURE;
		}

		info("----------------- ACTION AddControlSample END ----------------");
		return SUCCESS;
	}

	/**
	 * Returns DataSet of batch information (only 1 line)
	 * @param sBatchId Batch Id (String)
	 * @return DataSet of batch information
	 * @throws Exception
	 */
	private DataSet getBatchInfo(String sBatchId) throws Exception{

		Logger.logInfo("***** CUST_SPLIMS: Function getBatchInfo start...");

		DataSet dsBatchInfo = qp.getSqlDataSet(
				new StringBuilder("SELECT b.s_batchid as batchid, b.productid as productid, b.u_workorderid as workorderid, b.u_samplepointid as samplepointid, ")
				.append("b.securitydepartment as plantid, b.u_productionstage as productionstage, ")
				.append("b.u_quantity as batchquantity, b.u_supplierid as supplierid, ")
				.append("b.u_suppliersiteid as suppliersiteid, b.u_destination as destinationid, b.u_erp_code as erpcode, ")
				.append("b.u_first_carton_bag, b.u_container_inteval, b.u_ctrl_sample_nb_trig, b.u_ctrl_sample_nb_trig AS batchcounter , ")
				.append("p.u_family1 as pfamily1id, p.u_family2 as pfamily2id, ")
				.append("p.u_family3 as pfamily3id, p.u_family4 as pfamily4id, p.u_family5 as pfamily5id, ")
				.append("p.u_family6 as pfamily6id, p.u_family7 as pfamily7id, p.u_family8 as pfamily8id, ")
				.append("p.u_brand1 AS brand1, p.u_brand2 AS brand2, ")
				.append("p.u_producttype as producttype, p.productstage as productstatus, ")
				.append("d.u_parent_department as cbuid ")
				//.append("FROM s_batch b, s_product p, department d, u_groups_samplepoint grsp ")
				.append("FROM s_batch b JOIN s_product p ON b.productid = p.s_productid ")
				.append("LEFT OUTER JOIN department d ON b.securitydepartment = d.departmentid ")
				.append("WHERE b.s_batchid = '").append(sBatchId).append("' ")
				//.append("AND b.productid = p.s_productid ")
				.append("AND b.batchstatus NOT IN ('P','A','R','AWC','AWD') ").toString());
				//.append("AND b.securitydepartment = d.departmentid (+) ").toString());
		Logger.logInfo("***** CUST_SPLIMS : dsBatchInfo");
		dsBatchInfo.showData();

		return dsBatchInfo;
	}

	/**
	 * Returns a DataSet of Claims for a specific product
	 * @param sProductId Product Id (String)
	 * @return DataSet of Claims
	 * @throws Exception
	 */
	private DataSet getProductClaims(String sProductId) throws Exception{

		Logger.logInfo("***** CUST_SPLIMS: Function getProductClaims start...");

		DataSet dsProductClaims = qp.getSqlDataSet(
				new StringBuilder("SELECT u_claimid AS claimid FROM s_productu_claim WHERE s_productid = '").append(sProductId).append("' ").toString());
		dsProductClaims.showData();

		return dsProductClaims;
	}

	/**
	 * Returns DataSet of product's ingredients
	 * @param sProductId Product Id (String)
	 * @return DataSet of product's ingredients
	 * @throws Exception
	 */
	private DataSet getProductIngrs(String sProductId) throws Exception{

		Logger.logInfo("***** CUST_SPLIMS: Function getProductClaims start...");

		DataSet dsProductIngrs = qp.getSqlDataSet(
				new StringBuilder("SELECT u_ingredientid AS ingredientid FROM s_productu_ingredient WHERE s_productid = '").append(sProductId).append("' ").toString());
		dsProductIngrs.showData();

		return dsProductIngrs;
	}


	/**
	 * Returns DataSet of control plans corresponding to batch information
	 * @param dsBatchInfo DataSet of batch information
	 * @param dsProductClaims DataSet of product's claims (DataSet)
	 * @param dsProductIngrs DataSet of product's ingredients (DataSet)
	 * @return DataSet of control plans
	 * @throws Exception
	 */
	private DataSet getControlPlans(DataSet dsBatchInfo, DataSet dsProductClaims, DataSet dsProductIngrs) throws Exception{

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
		String sCBUId = dsBatchInfo.getString(0, "cbuid", "");

		StringBuilder sWhereClause = new StringBuilder(512);

		//Condition on Product Id and type
		sWhereClause.append(" ( productid IS NULL OR productid = '").append(sProductId).append("' ) ")
		.append("AND ( producttype IS NULL OR producttype = '").append(sProductType).append("' ) ");

		//Condition on Plan Status
		sWhereClause.append(" AND ( planstatus = 'Approved' ) ");

		//Condition on Product Families
		if( !sPFamily1Id.equals("") )
			sWhereClause.append("AND ( prod_family1 IS NULL OR prod_family1 = '").append(sPFamily1Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family1 IS NULL ) ");
		if( !sPFamily2Id.equals("") )
			sWhereClause.append("AND ( prod_family2 IS NULL OR prod_family2 = '").append(sPFamily2Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family2 IS NULL ) ");
		if( !sPFamily3Id.equals("") )
			sWhereClause.append("AND ( prod_family3 IS NULL OR prod_family3 = '").append(sPFamily3Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family3 IS NULL ) ");
		if( !sPFamily4Id.equals("") )
			sWhereClause.append("AND ( prod_family4 IS NULL OR prod_family4 = '").append(sPFamily4Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family4 IS NULL ) ");
		if( !sPFamily5Id.equals("") )
			sWhereClause.append("AND ( prod_family5 IS NULL OR prod_family5 = '").append(sPFamily5Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family5 IS NULL ) ");
		if( !sPFamily6Id.equals("") )
			sWhereClause.append("AND ( prod_family6 IS NULL OR prod_family6 = '").append(sPFamily6Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family6 IS NULL ) ");
		if( !sPFamily7Id.equals("") )
			sWhereClause.append("AND ( prod_family7 IS NULL OR prod_family7 = '").append(sPFamily7Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family7 IS NULL ) ");
		if( !sPFamily8Id.equals("") )
			sWhereClause.append("AND ( prod_family8 IS NULL OR prod_family8 = '").append(sPFamily8Id).append("' ) ");
		else
			sWhereClause.append("AND ( prod_family8 IS NULL ) ");

		//Condition on Brands

		if( !sPBrand1.equals("") )
			sWhereClause.append("AND ( brand1 IS NULL OR brand1 = '").append(sPBrand1).append("' ) ");
		else
			sWhereClause.append("AND ( brand1 IS NULL ) ");

		if( !sPBrand2.equals("") )
			sWhereClause.append("AND ( brand2 IS NULL OR brand2 = '").append(sPBrand2).append("' ) ");
		else
			sWhereClause.append("AND ( brand2 IS NULL ) ");


		//Condition on Site (Plant)
		sWhereClause.append("AND ( organization IS NULL ");
		sWhereClause.append("OR organization = '").append(sPlantId).append("' ");
		sWhereClause.append("OR organization = '").append(sCBUId).append("' ) ");

		//Condition on Supplier
		if( !sSupplierId.equals("") )
			sWhereClause.append("AND ( supplierid IS NULL OR supplierid = '").append(sSupplierId).append("' ) ");
		else
			sWhereClause.append("AND ( supplierid IS NULL ) ");

		//Condition on Supplier Site
		if( !sSupplierSiteId.equals("") )
			sWhereClause.append("AND ( suppliersiteid IS NULL OR suppliersiteid = '").append(sSupplierSiteId).append("' ) ");
		else
			sWhereClause.append("AND ( suppliersiteid IS NULL ) ");

		//Condition on Production stage
		if( !sProductionStage.equals("") ){
			sWhereClause.append("AND ( productionstage = 'For all' OR productionstage = '").append(sProductionStage).append("' ) ");
		}
		else{
			sWhereClause.append("AND ( productionstage IS NULL ) ");
		}

		//Condition on Destination
		if( !sDestination.equals("") )
			sWhereClause.append("AND ( destinationid IS NULL OR destinationid = '").append(sDestination).append("' ) ");
		else
			sWhereClause.append("AND ( destinationid IS NULL ) ");

		//Condition on Control Point
		if( !sControlPointId.equals("") ){
			sWhereClause.append("AND( ")
					.append("(samplepointid IS NULL AND point_group IS NULL) ")
					.append("OR (samplepointid = '").append(sControlPointId).append("' AND point_group IS NULL)")
					.append("OR (samplepointid IS NULL AND point_group IN (SELECT grsp.u_groupid FROM u_groups_samplepoint grsp WHERE grsp.s_samplepointid = '").append(sControlPointId).append("') ) )");
		}
		else
			sWhereClause.append("AND ( samplepointid IS NULL AND point_group IS NULL ) ");


		//Condition on Product Status
		if( !sProdStatus.equals("") )
			sWhereClause.append("AND ( productstatus IS NULL OR productstatus = '").append(sProdStatus).append("' ) ");
		else
			sWhereClause.append("AND ( productstatus IS NULL ) ");

		//Condition on Claims
		sWhereClause.append("AND ( claimid IS NULL OR claimid IN ('").append(dsProductClaims.getColumnValues("claimid", "','")).append("') ) ");

		//Condition on Ingredients
		sWhereClause.append("AND ( ingredientid IS NULL OR ingredientid IN ('").append(dsProductIngrs.getColumnValues("ingredientid", "','")).append("') ) ");

		DataSet dsControlPlans = qp.getSqlDataSet(
				new StringBuilder("SELECT u_planid as planid ")
				.append("FROM u_plan ")
				.append("WHERE ")
				.append(sWhereClause)
				.append(" ").toString());
		Logger.logInfo("***** CUST_SPLIMS: dsControlPlans");
		dsControlPlans.showData();

		return dsControlPlans;

	}

	/**
	 * Returns DataSet of plan items i.e. analysis
	 * @param dsControlPlans DataSet of control plans (DataSet)
	 * @return DataSet of plan items i.e. analysis (DataSet)
	 * @throws Exception
	 */
	private DataSet getPlanAnalysis(DataSet dsControlPlans) throws Exception{

		Logger.logInfo("***** CUST_SPLIMS: Function getAnalysis start...");

		DataSet dsPlansAnalysis = qp.getSqlDataSet(
				new StringBuilder("SELECT pi.u_planitemid as planitemid, pi.paramlistid as paramlistid, pi.variantid as variantid, pi.planid AS planid, pi.many_samples_flag AS manysamples, ")
				.append("( SELECT CAST(MAX(paramlistversionid) AS NVARCHAR) ")
				.append("  FROM paramlist pl ")
				.append("  WHERE pl.paramlistid = pi.paramlistid ")
				.append("  AND pl.variantid = pi.variantid ")
				.append("  AND pl.securitydepartment = pi.organization ")
				.append("  AND pl.versionstatus = 'A' ) AS paramlistversionid, ")
				.append("f.frequencytype as frequencytype, f.numberfrequency as numberoffrequency, f.numberexecution as numberofanalysis, ")
				//.append("pi.batch_cmpt as batchcounter, pi.last_execution as lastexecutiondt, pi.laboratoryid as laboratoryid, pi.relevant as relevant ") Removed by Marc Couture 23/01/2012
				.append("pi.batch_cmpt as batchcounter, pi.last_execution as lastexecutiondt, pi.laboratoryid as laboratoryid, pi.relevant as relevant, pi.relevant_conformity as relevant_conformity, ") //Add by Marc Couture 23/01/2012
				.append("pi.u_qcshipmentflag ").append("FROM u_planitem pi, u_frequency f ")
				.append("WHERE pi.planid IN ('").append(dsControlPlans.getColumnValues("planid", "','")).append("') " )
				.append("AND pi.frequenceid = f.u_frequencyid ").toString());
		Logger.logInfo("***** CUST_SPLIMS : dsPlansAnalysis");
		dsPlansAnalysis.showData();

		return dsPlansAnalysis;

	}

	/**
	 * Returns DataSet of analysis that need to be done based on frequencies
	 * @param dsBatchInfo DataSet of batch information (DataSet)
	 * @param dsPlanAnalysis DataSet of plan items i.e. analysis (DataSet)
	 * @return DataSet of analysis
	 * @throws Exception
	 */
	private DataSet selectAnalysis(DataSet dsBatchInfo, DataSet dsPlanAnalysis) throws Exception{

		Logger.logInfo("***** CUST_SPLIMS: Function selectAnalysis start...");

		//New DataSet Construction
		DataSet dsSelectedAnalysis = new DataSet();

		for(int i=0; i<dsPlanAnalysis.getRowCount(); i++){

			if( dsPlanAnalysis.getValue(i, "paramlistversionid", "").equals("") ){
				Logger.logInfo(new StringBuilder("***** CUST_INFO : No active version found for analysis ").append(dsPlanAnalysis.getValue(i, "paramlistid", ""))
						.append("(").append(dsPlanAnalysis.getValue(0, "variantid", "")).append(")").toString());
				continue;
			}

			String sFrequencyType = dsPlanAnalysis.getString(i, "frequencytype", "");
			int iNumberOfFrequency = dsPlanAnalysis.getInt(i, "numberoffrequency", 0);
			int iBatchCounter = dsBatchInfo.getInt(0, "batchcounter", 0)+1;

			if( sFrequencyType.equalsIgnoreCase("Time") ){

				if( ( iBatchCounter % iNumberOfFrequency ) == 0 ){
					//dsPlanAnalysis.setNumber(i, "batchcounter", 0);
					dsPlanAnalysis.setString(i, "updatedflag", "Y");
					dsSelectedAnalysis.copyRow(dsPlanAnalysis, i, dsPlanAnalysis.getInt(i , "numberofanalysis"));
				}

			}

			Logger.logInfo("***** CUST_INFO: dsPlanAnalysis");
			dsPlanAnalysis.showData();

			Logger.logInfo("***** CUST_INFO: dsSelectedAnalysis");
			dsSelectedAnalysis.showData();
		}
		return dsSelectedAnalysis;

	}

	/**
	 * Returns DataSet of product specifications
	 * @param dsBatchInfo DataEet of batch information (DataSet)
	 * @return DataSet of specifications
	 * @throws Exception
	 */
	private DataSet getProductSpec(DataSet dsBatchInfo) throws Exception{

		Logger.logInfo("***** CUST_INFO: Function getProductSpec Strat...");

		DataSet dsProductSpec = qp.getSqlDataSet(
				new StringBuilder("SELECT sdis.keyid1 AS productid, s.specid AS specid, s.specversionid, ")
				.append("s.securitydepartment AS securitydepartment ")
				.append("FROM sdispec sdis, spec s ")
				.append("WHERE sdis.sdcid = 'Product' ")
				.append("AND sdis.keyid1 = '").append(dsBatchInfo.getColumnValues("productid", "")).append("' ")
				.append("AND s.specid = sdis.specid ")
				.append("AND s.specversionid =( SELECT MAX(s2.specversionid) ")
				.append("  FROM spec s2 ")
				.append("  WHERE s2.specid = s.specid ")
				.append("  AND s2.securitydepartment = s.securitydepartment ")
				.append("  AND s2.versionstatus = 'A' ) ")
				.append("AND s.securitydepartment = '").append(dsBatchInfo.getColumnValues("plantid", "")).append("' ").toString());
		Logger.logInfo("***** dsProductSpec");
		dsProductSpec.showData();

		return dsProductSpec;

	}

	/**
	 * Creates new control samples based on a dataset of selected analysis
	 * @param dsBatchInfo DataSet of batch information (DataSet)
	 * @param dsSelectedAnalysis DataSet of plan items i.e. analysis (DataSet)
	 * @param dsProductSpec DataSet of specifications (DataSet)
	 * @return List of new sample ids separated by ";" (String)
	 * @throws Exception
	 */
	private String createSamples(DataSet dsBatchInfo, DataSet dsSelectedAnalysis, DataSet dsProductSpec) throws Exception{

		Logger.logInfo("***** CUST_INFO: Function createSamples Strat...");

		StringBuilder sSampleIds = new StringBuilder(50);
		String sBatchId = dsBatchInfo.getString(0, "batchid", "");
		String sERPCode = dsBatchInfo.getString(0, "erpcode", "");
		String sSupplierId = dsBatchInfo.getString(0, "supplierid", "");
		String sSecurityDepartment = dsBatchInfo.getString(0, "plantid", "");
		String sProductId = dsBatchInfo.getString(0, "productid", "");
		String sSamplePointId = dsBatchInfo.getString(0, "samplepointid", "");
		String sWorkOrderId = dsBatchInfo.getString(0, "workorderid", "");
		String sProductionStage = dsBatchInfo.getString(0, "productionstage", "");

		dsSelectedAnalysis.sort("laboratoryid");
		ArrayList alSampleAnalysis = dsSelectedAnalysis.getGroupedDataSets("laboratoryid");

		info("dsSelectedAnalysis filter by laboratoryid : ");
		dsSelectedAnalysis.showData();

		int iCartonPalletBagNumber = getSampleCartonPalletBagNumber(dsBatchInfo);

		if(alSampleAnalysis.size()==0){
			setInfoError("ExecuteControlPlan", "No samples were created during execution of control plans");
			return "";
		}

		Iterator it = alSampleAnalysis.iterator();

		while( it.hasNext() ){

			DataSet dsSampleAnalysis = (DataSet) it.next();
			Logger.logInfo("***** dsSampleAnalysis");
			dsSampleAnalysis.showData();

			if(dsSampleAnalysis.getRowCount()==0){
				setInfoError("ExecuteControlPlan", "No samples were created during execution of control plans");
				return "";
			}

			dsSampleAnalysis.sort("paramlistid,paramlistversionid,variantid");

			dsSampleAnalysis.addColumn("counter", DataSet.STRING);
			dsSampleAnalysis.addColumn("dataset", DataSet.NUMBER);

			int counter = 0;
			int dataset = 0;

			StringBuilder sPreviousAnalysis = new StringBuilder(45);

			for(int j=0;j<dsSampleAnalysis.getRowCount();j++){

				boolean bOneSampleByAnalysis = dsSampleAnalysis.getValue(j, "manysamples", "").equalsIgnoreCase("Y");//flag : One Analysis By Sample ?
				StringBuilder sCurrentAnalysis = new StringBuilder(45);
				sCurrentAnalysis.append(dsSampleAnalysis.getValue(j, "paramlistid", ""))//primary key of analysis
				.append(dsSampleAnalysis.getValue(j, "paramlistversionid", ""))
				.append(dsSampleAnalysis.getValue(j, "variantid", ""));

				Logger.logDebug("AddControlSample", new StringBuilder("sCurrentAnalysis : ").append(sCurrentAnalysis).toString());
				Logger.logDebug("AddControlSample", new StringBuilder("sPreviousAnalysis : ").append(sPreviousAnalysis).toString());
				Logger.logDebug("AddControlSample", new StringBuilder("bOneSampleByAnalysis : ").append(bOneSampleByAnalysis).toString());

				if(sCurrentAnalysis.toString().equals(sPreviousAnalysis.toString()) && bOneSampleByAnalysis){
					++counter;
					dataset = 1;
					Logger.logDebug("AddControlPlan", "Condition n�1");
				}
				else if(sCurrentAnalysis.toString().equals(sPreviousAnalysis.toString()) && !bOneSampleByAnalysis){
					counter = 1;
					++dataset;
					Logger.logDebug("AddControlPlan", "Condition n�2");
				}
				else if(!sCurrentAnalysis.toString().equals(sPreviousAnalysis.toString())){
					counter = 1;
					dataset = 1;
					Logger.logDebug("AddControlPlan", "Condition n�3");
				}
				else{
					counter = 1;
					++dataset;
					Logger.logDebug("AddControlPlan", "Condition n�4");
				}
				dsSampleAnalysis.setString(j, "counter", String.valueOf(counter));
				dsSampleAnalysis.setNumber(j, "dataset", dataset);

				sPreviousAnalysis = sCurrentAnalysis;

			}

			//Analysis assignment
			dsSampleAnalysis.sort("counter A");

			logger.info("DataSet apr�s manipulation :");
			dsSampleAnalysis.showData();

			ArrayList alGroupByCounter = dsSampleAnalysis.getGroupedDataSets("counter");

			for(Iterator it2 = alGroupByCounter.iterator();it2.hasNext();){

				DataSet dsOneSample = (DataSet)it2.next();
				logger.info("dsOneSample : ");
				dsOneSample.showData();

				//Sample Creation
				int lastrow = dsSampleToCreate.addRow();
				dsSampleToCreate.setString(lastrow, "sampledesc", new StringBuilder("Auto ").append(sBatchId).append(" (").append(sERPCode).append(")").toString());
				dsSampleToCreate.setString(lastrow, "samplestatus", "Received");
				dsSampleToCreate.setString(lastrow, "batchid", sBatchId);
				dsSampleToCreate.setString(lastrow, "reviewrequiredflag", "N");
				dsSampleToCreate.setString(lastrow, "u_sampling_dt", "N");
				dsSampleToCreate.setString(lastrow, "collectiondt", "N");
				dsSampleToCreate.setString(lastrow, "productid", sProductId);
				dsSampleToCreate.setString(lastrow, "securitydepartment", sSecurityDepartment);
				dsSampleToCreate.setString(lastrow, "u_supplierid", sSupplierId);
				dsSampleToCreate.setString(lastrow, "samplepointid", sSamplePointId);
				dsSampleToCreate.setString(lastrow, "u_productionstage", sProductionStage);
				dsSampleToCreate.setString(lastrow, "u_supplier", sSupplierId);
				if (iCartonPalletBagNumber > -1) dsSampleToCreate.setString(lastrow, "u_first_carton", Integer.toString(iCartonPalletBagNumber));
				if( !sWorkOrderId.equals(""))
					dsSampleToCreate.setString(lastrow, "u_production_dt", "N");

				/*ActionBlock ab = new ActionBlock();
				ab.setAction("addSample", "AddSDI", "1");
				ab.setActionProperty("addSample", "sdcid", "Sample");
				ab.setActionProperty("addSample", "sampledesc", new StringBuilder("Auto ").append(sBatchId).append(" (").append(sERPCode).append(")").toString());
				ab.setActionProperty("addSample", "samplestatus", "Received");
				ab.setActionProperty("addSample", "batchid", sBatchId);
				ab.setActionProperty("addSample", "reviewrequiredflag", "N");
				ab.setActionProperty("addSample", "u_sampling_dt", "N");
				ab.setActionProperty("addSample", "productid", sProductId);
				ab.setActionProperty("addSample", "securitydepartment", sSecurityDepartment);
				ab.setActionProperty("addSample", "u_supplierid", sSupplierId);
				ab.setActionProperty("addSample", "samplepointid", sSamplePointId);
				ab.setActionProperty("addSample", "u_supplier", sSupplierId);
				ab.setActionProperty("addSample", "u_productionstage", sProductionStage);
				if (iCartonPalletBagNumber > -1) ab.setActionProperty("addSample", "u_first_carton", Integer.toString(iCartonPalletBagNumber));
				if( !sWorkOrderId.equals("") )
					ab.setActionProperty("addSample", "u_production_dt", "N");
				ap.processActionBlock(ab);*/
				int thisSampleIncrement = uniqueSampleIncrement++;

				dsSampleToCreate.setNumber(lastrow, "sampleincrement", thisSampleIncrement);

				/*StringBuilder sNewSampleId = new StringBuilder(ab.getActionProperty("addSample", "newkeyid1"));
				Logger.logInfo(new StringBuilder("***** CUST_INFO: Created Sample : ").append(sNewSampleId).toString());
				sSampleIds.append(";").append(sNewSampleId);*/

				//Add Paramlist
				dsOneSample.sort("Planid,usersequence");
				dsOneSample.setNumber(-1, "sampleincrement", thisSampleIncrement);
				for (int i = 0; i < dsOneSample.getRowCount(); i++) {
					dsDataSetToCreate.copyRow(dsOneSample, i, 1);
				}

				/*ab = new ActionBlock();
				for(int k=0;k<dsOneSample.getRowCount();k++){


					String sAddAnalysis = new StringBuilder("addAnalysis").append(k).toString();
					ab.setAction(sAddAnalysis, "AddDataSet", "1");
					ab.setActionProperty(sAddAnalysis, "sdcid", "Sample");
					ab.setActionProperty(sAddAnalysis, "keyid1", sNewSampleId.toString());
					ab.setActionProperty(sAddAnalysis, "paramlistid", dsOneSample.getString(k, "paramlistid", ""));
					ab.setActionProperty(sAddAnalysis, "paramlistversionid", dsOneSample.getValue(k, "paramlistversionid", ""));
					ab.setActionProperty(sAddAnalysis, "variantid", dsOneSample.getString(k, "variantid", ""));
					ab.setActionProperty(sAddAnalysis, "dataset", dsOneSample.getValue(k, "dataset", "1"));
					ab.setActionProperty(sAddAnalysis, "u_departmentid", dsOneSample.getString(k, "laboratoryid", ""));
					ab.setActionProperty(sAddAnalysis, "u_relevant", dsOneSample.getString(k, "relevant", "N"));
					ab.setActionProperty(sAddAnalysis, "u_relevant_conformity", dsOneSample.getString(k, "relevant_conformity", "N")); //Add by Marc Couture 23/01/2012
					ab.setActionProperty(sAddAnalysis, "u_control_plan", dsOneSample.getString(k, "planid", ""));
					ab.setActionProperty(sAddAnalysis, "propsmatch", "Y");

				}*/


				//Add product specifications
				for (int i = 0; i < dsProductSpec.getRowCount(); i++) {
					int currow = dsSpecToCreate.addRow();
					dsSpecToCreate.setString(currow, "specid", dsProductSpec.getValue(i, "specid", ""));
					dsSpecToCreate.setString(currow, "specversionid", dsProductSpec.getValue(i, "specversionid", ""));
					dsSpecToCreate.setNumber(currow, "sampleincrement", thisSampleIncrement);
				}

				/*if( dsProductSpec.getRowCount() > 0 ){
					ab.setAction("addProductSpec", "AddSDISpec", "1");
					ab.setActionProperty("addProductSpec", "sdcid", "Sample");
					ab.setActionProperty("addProductSpec", "keyid1", sNewSampleId.toString());
					ab.setActionProperty("addProductSpec", "specid", dsProductSpec.getColumnValues("specid", ";"));
					ab.setActionProperty("addProductSpec", "specversionid", dsProductSpec.getColumnValues("specversionid", ";"));
				}

				//Update Laboratory
				ab.setAction("updateDatasetStatus", "UpdateDatasetStatus", "1");
				ab.setActionProperty("updateDatasetStatus", "sdcid", "Sample");
				ab.setActionProperty("updateDatasetStatus", "keyid1", sNewSampleId.toString());

				ap.processActionBlock(ab, true);*/

			}

		}
		if( sSampleIds.length() > 0)
			sSampleIds = sSampleIds.deleteCharAt(0);
		return sSampleIds.toString();

	}

	/**
	 * Updates plan items frequencies
	 * @param dsPlanAnalysis DataSet of plan items i.e. analysis
	 * @throws Exception
	 */
	private void updateFrequencies(DataSet dsPlanAnalysis) throws Exception{

		Logger.logInfo("***** SPLIMS : Function updateFrequencies start...");

		HashMap<String, String> hmFilter = new HashMap<String, String>();
		hmFilter.put("updatedflag", "Y");
		DataSet dsFrequenciesToUpdate = dsPlanAnalysis.getFilteredDataSet(hmFilter);

		Logger.logInfo("***** SPLIMS : dsFrequenciesToUpdate");
		dsFrequenciesToUpdate.showData();

		ActionBlock ab = new ActionBlock();
		for(int i=0; i<dsFrequenciesToUpdate.getRowCount(); i++){
			String sUpdateFrequency = new StringBuilder("updateFrequency").append(i).toString();
			ab.setAction(sUpdateFrequency, "EditSDI", "1");
			ab.setActionProperty(sUpdateFrequency, "sdcid", "PlanItem");
			ab.setActionProperty(sUpdateFrequency, "keyid1", dsFrequenciesToUpdate.getString(i, "planitemid", ""));
			//ab.setActionProperty(sUpdateFrequency, "batch_cmpt", dsFrequenciesToUpdate.getValue(i, "batchcounter", "0"));
			ab.setActionProperty(sUpdateFrequency, "planitemdesc", dsFrequenciesToUpdate.getValue(i, "batchcounter", "0"));
			ab.setActionProperty(sUpdateFrequency, "last_execution", "N");
		}
		ap.processActionBlock(ab, false);

	}

	/**
	 * Updates counter at batch level
	 * @param dsBatchInfo DataSet of batch information (DataSet)
	 * @return SUCCESS or FAILURE
	 */
	final int getSampleCartonPalletBagNumber(DataSet dsBatchInfo){
		try{
			int iContainerInterval = Integer.parseInt(dsBatchInfo.getValue(0, "u_container_inteval", "-1"));
			int iCtrlSampleNbTrig = Integer.parseInt(dsBatchInfo.getValue(0, "u_ctrl_sample_nb_trig", "0"));
			int iBatchCartonPalletBagNumber = Integer.parseInt(dsBatchInfo.getValue(0, "u_first_carton_bag", "-1"));
			iCtrlSampleNbTrig++;

			ActionBlock ab = new ActionBlock();
			ab.setAction("EditBatch", "EditSDI", "1");
			ab.setActionProperty("EditBatch", "sdcid", "Batch");
			ab.setActionProperty("EditBatch", "keyid1", dsBatchInfo.getValue(0, "batchid"));
			ab.setActionProperty("EditBatch", "u_ctrl_sample_nb_trig", Integer.toString(iCtrlSampleNbTrig));
			ap.processActionBlock(ab);

			if(iContainerInterval<0 || iBatchCartonPalletBagNumber<0) return -1;
			else return iBatchCartonPalletBagNumber + (iCtrlSampleNbTrig * iContainerInterval);
		}
		catch(Exception e){
			return -1;
		}
	}

	private String persistData() throws ActionException{

		if(dsSampleToCreate.getRowCount() > 0){

			debug("Samples to create : ", dsSampleToCreate);

			//Record Samples
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "Sample");
			pl.setProperty("copies", Integer.toString(dsSampleToCreate.getRowCount()));
			pl.setProperty("sampledesc", dsSampleToCreate.getColumnValues("sampledesc", ";"));
			pl.setProperty("samplestatus", dsSampleToCreate.getColumnValues("samplestatus", ";"));
			pl.setProperty("batchid", dsSampleToCreate.getColumnValues("batchid", ";"));
			pl.setProperty("reviewrequiredflag", dsSampleToCreate.getColumnValues("reviewrequiredflag", ";"));
			pl.setProperty("u_sampling_dt", dsSampleToCreate.getColumnValues("u_sampling_dt", ";"));
			pl.setProperty("collectiondt", dsSampleToCreate.getColumnValues("collectiondt", ";"));
			pl.setProperty("productid", dsSampleToCreate.getColumnValues("productid", ";"));
			pl.setProperty("securitydepartment", dsSampleToCreate.getColumnValues("securitydepartment", ";"));
			pl.setProperty("u_supplierid", dsSampleToCreate.getColumnValues("u_supplierid", ";"));
			pl.setProperty("samplepointid", dsSampleToCreate.getColumnValues("samplepointid", ";"));
			pl.setProperty("u_supplier", dsSampleToCreate.getColumnValues("u_supplier", ";"));
			pl.setProperty("u_productionstage", dsSampleToCreate.getColumnValues("u_productionstage", ";"));
			pl.setProperty("u_production_dt", dsSampleToCreate.getColumnValues("u_production_dt", ";"));
			pl.setProperty("u_first_carton", dsSampleToCreate.getColumnValues("u_first_carton", ";"));

			pl.setProperty("propsmatch", "Y");
			getActionProcessor().processAction("AddSDI", "1", pl, false);


			//get correspondance between increment and newkeyid1
			String sNewKeyid1List = pl.getProperty("newkeyid1");
			String []sNewKeyId1Tab = sNewKeyid1List.split(";");
			for (int i = 0; i < dsSampleToCreate.getRowCount(); i++) {
				hmSubstitutionCode.put(dsSampleToCreate.getInt(i, "sampleincrement"), sNewKeyId1Tab[i]);
			}

			//Add dataset to samples
			for (int i = 0; i < dsDataSetToCreate.getRowCount(); i++) {
				dsDataSetToCreate.setString(i, "keyid1", hmSubstitutionCode.get(new Integer(dsDataSetToCreate.getValue(i, "sampleincrement"))));
			}

			debug("dataset to create : ", dsDataSetToCreate);

			ArrayList<DataSet> alDSByKeyId1 = dsDataSetToCreate.getGroupedDataSets("keyid1");
			ActionBlock ab = new ActionBlock();
			int index=0;
			for (DataSet dataSet : alDSByKeyId1) {
				pl = new PropertyList();
				pl.setProperty("sdcid", "Sample");
				pl.setProperty("keyid1", dataSet.getValue(0, "keyid1", ";"));
				pl.setProperty("paramlistid", dataSet.getColumnValues("paramlistid", ";"));
				pl.setProperty("paramlistversionid", dataSet.getColumnValues("paramlistversionid", ";"));
				pl.setProperty("variantid", dataSet.getColumnValues("variantid", ";"));
				pl.setProperty("dataset", dataSet.getColumnValues("dataset", ";"));
				pl.setProperty("u_departmentid", dataSet.getColumnValues("laboratoryid", ";"));
				pl.setProperty("u_relevant", dataSet.getColumnValues("relevant", ";"));
				pl.setProperty("u_control_plan", dataSet.getColumnValues("planid", ";"));
				pl.setProperty("u_relevant_conformity", dataSet.getColumnValues("relevant_conformity", ";"));
				pl.setProperty("u_qcshipmentflag",dataSet.getColumnValues("u_qcshipmentflag", ";"));
				pl.setProperty("propsmatch", "N");
				pl.setProperty("skippostadddatasetrule", "Y");
				ab.setAction("adddataset".concat(Integer.toString(index++)), "AddDataSet", "1", pl);
			}
			getActionProcessor().processActionBlock(ab, false);

			//Add spec to samples
			debug("spec to create : ", dsSpecToCreate);
			for (int i = 0; i < dsSpecToCreate.getRowCount(); i++) {
				dsSpecToCreate.setString(i, "keyid1", hmSubstitutionCode.get(new Integer(dsSpecToCreate.getValue(i, "sampleincrement"))));
			}
			ArrayList<DataSet> alSpecByKeyId1 = dsSpecToCreate.getGroupedDataSets("keyid1");
			ActionBlock ab2 = new ActionBlock();
			index=0;
			for (DataSet spec : alSpecByKeyId1) {
				pl = new PropertyList();
				pl.setProperty("sdcid", "Sample");
				pl.setProperty("keyid1", spec.getValue(0, "keyid1"));
				pl.setProperty("specid", spec.getColumnValues("specid", ";"));
				pl.setProperty("specversionid", spec.getColumnValues("specversionid", ";"));
				pl.setProperty("propsmatch", "Y");
				pl.setProperty("skipaddspecsfromproductsrule", "Y");
				ab2.setAction("addspec".concat(Integer.toString(index++)), "AddSDISpec", "1", pl);
			}
			getActionProcessor().processActionBlock(ab2, false);


			//update dataset status
			pl = new PropertyList();
			pl.setProperty("sdcid", "Sample");
			pl.setProperty("keyid1", sNewKeyid1List);
			getActionProcessor().processAction("UpdateDatasetStatus", "1", pl, false);

			return sNewKeyid1List;
		}

		return "";
	}

	/**
	 * Write a message on sapphire log
	 * @param message Message to write (String)
	 */
	private void info(String message){
		logger.info(new StringBuilder("***** CUST_INFO : ").append(message).toString());
	}

	private void debug(Object ... o){
		CustomLogUtil.debug("AddControlSample", o);
	}

}

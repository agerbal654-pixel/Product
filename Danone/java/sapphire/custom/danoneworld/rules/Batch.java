package sapphire.custom.danoneworld.rules;


import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.action.BaseSDCRules;
import sapphire.action.EditSDI;							   
import sapphire.custom.danoneworld.pallet.PalletObject;
import sapphire.util.*;
import sapphire.xml.PropertyList;

public class Batch extends BaseSDCRules {


	private String sPrefixERPCode = "";

	public final static String APPROVED = "A";

	DataSet dsPrimary = null;

	@Override
	public void preAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException {

		Logger.logInfo("BATCH BUSINESS RULE", "Method preAdd on Batch Start...");

		dsPrimary = sdidata.getDataset("primary");


		for (int i = 0; i < dsPrimary.getRowCount(); i++) {
			dsPrimary = sdidata.getDataset("primary");
			dsPrimary.setString(i, "batchstatus", "P");
		}

		// if( Logger.isDebugEnabled() ){
		Logger.logDebug("BUSINESS RULE", "dsPrimary:");
		dsPrimary.showData();
		// }

		updateOrientedProductId(dsPrimary);

		// Calcul de la date BBD/UBD � partir de la Shelf Life, Shelf Life Units et Adjustment Shelf
		// Life du produit
		if (dsPrimary.isValidColumn("productid")) {

			String productid = dsPrimary.getColumnValues("productid", "','");

			StringBuilder sbSQL = new StringBuilder();
			sbSQL.append("SELECT S_PRODUCTID, S_PRODUCTVERSIONID, U_SHELF_LIFE, U_SHELF_LIFE_UNITS, U_ADJUSTMENT_SHELF_LIFE ");
			sbSQL.append("FROM S_PRODUCT ");
			sbSQL.append("WHERE S_PRODUCTID IN ('" + productid + "') AND S_PRODUCTVERSIONID = '1' ");
			DataSet dsSQLProdcut = getQueryProcessor().getSqlDataSet(sbSQL.toString());
			Logger.logInfo(this.getClass().getSimpleName(),"dsSQLProdcut :"+dsSQLProdcut.getRowCount());
			Logger.logDebug(this.getClass().getSimpleName(),dsSQLProdcut);


			for (int i = 0; i < dsPrimary.getRowCount(); i++) {
				HashMap<String, String> hmFilter = new HashMap<String, String>();
				hmFilter.put("s_productid", dsPrimary.getValue(i, "productid", ""));
				DataSet dsProductFilter = dsSQLProdcut.getFilteredDataSet(hmFilter);


				GregorianCalendar calCalculatedBBD = new GregorianCalendar();

				if (dsProductFilter.getRowCount() > 0) {

					int iShelfLife = dsProductFilter.getInt(0, "u_shelf_life", 0);
					String sShelfLifeUnits = dsProductFilter.getValue(0, "u_shelf_life_units", "");
					int iAdjustementShelfLife = dsProductFilter.getInt(0, "u_adjustment_shelf_life", 0);

					if (iShelfLife != 0) {
						GregorianCalendar calModdt = (GregorianCalendar) dsPrimary.getCalendar(i, "moddt");
						calCalculatedBBD = (GregorianCalendar) calModdt.clone();

						if (sShelfLifeUnits.equals("Days")) {
							calCalculatedBBD.add(GregorianCalendar.DATE, iShelfLife);
							calCalculatedBBD.add(GregorianCalendar.DATE, iAdjustementShelfLife);
						} else if (sShelfLifeUnits.equals("Months")) {
							calCalculatedBBD.add(GregorianCalendar.MONTH, iShelfLife);
							calCalculatedBBD.add(GregorianCalendar.DATE, iAdjustementShelfLife);
						} else if (sShelfLifeUnits.equals("Years")) {
							calCalculatedBBD.add(GregorianCalendar.YEAR, iShelfLife);
							calCalculatedBBD.add(GregorianCalendar.DATE, iAdjustementShelfLife);
						}

						if (!dsPrimary.isValidColumn("u_bbd_ubd")) {
							dsPrimary.addColumn("u_bbd_ubd", DataSet.DATE);
						}
						if (sShelfLifeUnits != "" && dsPrimary.getValue(i, "u_bbd_ubd", "") == "") {
							dsPrimary.setDate(i, "u_bbd_ubd", calCalculatedBBD);
						}
					}
				}

			}

			Logger.logDebug(this.getClass().getSimpleName(),dsPrimary);


			Logger.logInfo("dsprimary after preadd sdi rules");
			dsPrimary.showData();
		}
	}

	@Override
	public void preEdit(SDIData sdidata, PropertyList propertylist) throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(), "Batch RULES preEdit START...");

		dsPrimary = sdidata.getDataset("primary");
		Logger.logDebug(this.getClass().getSimpleName(),"dsPrimary :"+dsPrimary.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(),dsPrimary);

		updateOrientedProductId(dsPrimary);

		Logger.logDebug(this.getClass().getSimpleName(),"dsPrimary :"+dsPrimary.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(),dsPrimary);

		Logger.logInfo(this.getClass().getSimpleName(), "Batch RULES preEdit END");
	}


	@Override
	public void postEdit(SDIData sdidata, PropertyList propertylist) throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(),"Batch RULES postEdit START...");


		processSAPInterface(sdidata, propertylist);

		checkForPalletsToClose(sdidata);

		Logger.logInfo(this.getClass().getSimpleName(),"Batch RULES postEdit END");
	}

	private void checkForPalletsToClose(SDIData sdidata) throws ActionException {
		Logger.logInfo(this.getClass().getSimpleName(),"Method checkForPalletsToClose START...");

		DataSet primary = sdidata.getDataset("primary");

		PalletObject pallet = new PalletObject(getActionProcessor(), getQueryProcessor());
		pallet.checkForPalletsToClose(primary, this);


		Logger.logInfo(this.getClass().getSimpleName(),"Method checkForPalletsToClose END");
	}

	private void processSAPInterface(SDIData sdidata, PropertyList propertylist) throws SapphireException {

		Logger.logInfo("BATCH RULE", "Method processSAPInterface Strat updated...");

		String sIsBatchtosapwithoutusgdec = propertylist.getProperty("skipbatchtosapwithoutusgdec");

		ArrayList<String> batchWcvs = new ArrayList<String>();

		try {

			DataSet dsPrimary = sdidata.getDataset("primary");
			String keyid1List = "";
			String batchStatus = "";
			dsPrimary.sort("s_batchid");
			Logger.logDebug(this.getClass().getSimpleName(),dsPrimary);

			// RECUPERER LA VALEUR DU CHAMP STATUS OF WORKORDER ACTUEL
			DataSet dsBeforeEditImage = (getBeforeEditImage()).getDataset("primary");
			dsBeforeEditImage.sort("s_batchid");
			Logger.logDebug(this.getClass().getSimpleName(),dsBeforeEditImage);


			HashMap<String, String> hmFilter = null;
			
			if (!dsPrimary.isValidColumn("batchstatus") && !sIsBatchtosapwithoutusgdec.equals("Y"))
				return;
			
			StringBuffer sbkeyid1List = new StringBuffer();
			StringBuffer sbbatchStatus = new StringBuffer();
			for (int x = 0; x < dsPrimary.getRowCount(); x++) {
				if (!dsPrimary.getValue(x, "batchstatus", "").equals(dsBeforeEditImage.getValue(x, "batchstatus", ""))
						|| sIsBatchtosapwithoutusgdec.equals("Y")) {
					if (sbkeyid1List.length() != 0) {
						sbkeyid1List.append(";");
						sbbatchStatus.append(";");
					}
					sbkeyid1List.append(dsPrimary.getValue(x, "s_batchid", ""));
					sbbatchStatus.append(dsPrimary.getValue(x, "batchstatus", ""));

				}
			}
			keyid1List = sbkeyid1List.toString();
			batchStatus = sbbatchStatus.toString();

			Logger.logDebug("BUSINESS RULE BATCH", "ListOfStatus:");
			Logger.logDebug("BUSINESS RULE BATCH", batchStatus);

			StringBuilder sbSQL = new StringBuilder();
			sbSQL.append("SELECT value AS directoryid ");
			sbSQL.append("FROM u_variables ");
			sbSQL.append("WHERE u_variablesid = 'SAPInterfaceOut' ");
			DataSet dsDirectoryId = getQueryProcessor().getSqlDataSet(sbSQL.toString());
			if (dsDirectoryId.getRowCount() == 0) {
				Logger.logError("BUSINESS RULE BATCH", "Variable SAPInterfaceOut not found!");
				return;
			}


			String sDirectory = dsDirectoryId.getString(0, "directoryid", "");
			File fDirectory = new File(sDirectory);
			if (!fDirectory.isDirectory()) {
				Logger.logError("BUSINESS RULE BATCH", new StringBuffer(sDirectory).append(" is not a directory!"));
			}

			sbSQL = new StringBuilder();
			sbSQL.append("SELECT s_batch.s_batchid, s_batch.securitydepartment,s_batch.batchstatus, s_batch.productid, s_product.u_producttype, ");
			sbSQL.append("s_product.productstage, s_batch.U_PURCHASE_ORDER, s_batch.U_SUPPLIERCOANUMBER, s_batch.U_WORKORDERID, s_batch.u_cvsfilegenerated ");
			sbSQL.append("FROM s_batch,s_product ");
			sbSQL.append("WHERE s_batch.productid=s_product.s_productid ");
			sbSQL.append("AND s_batchid in ('").append(keyid1List.replace(";", "','")).append("') ");
			sbSQL.append("AND u_erp_code is not null ");
			sbSQL.append("AND (u_origin_info is null or u_origin_info !='EXCEL') ");
			DataSet dsForPrefileProcessVal = getQueryProcessor().getSqlDataSet(sbSQL.toString());
			Logger.logInfo(this.getClass().getSimpleName(),"dsForPrefileProcessVal :"+dsForPrefileProcessVal.getRowCount());
			Logger.logDebug(this.getClass().getSimpleName(),dsForPrefileProcessVal);


			if (dsForPrefileProcessVal.getRowCount() > 0) {
				SafeSQL safeSQL = new SafeSQL();
				sbSQL = new StringBuilder();
				sbSQL.append("SELECT u_intout.flow, u_intout.outputinterface, s_batch.U_PURCHASE_ORDER, s_batch.U_SUPPLIERCOANUMBER, s_batch.batchstatus, ");
				sbSQL.append("s_batch.U_CONFORMRK, s_batch.U_STATUSRK, s_batch.U_COARK, s_batch.U_WORKORDERID, s_batch.U_SUPPLIERLOTNUMBER, ");
				sbSQL.append("s_batch.U_MARKET_NUMBER, s_batch.U_QUANTITY, ");
				sbSQL.append("s_batch.U_QUANTITY_UNITS,s_batch.U_ORIGIN_INFO ");
				sbSQL.append(",s_batch.u_erp_code , department.u_timezone, s_batch.createdt as datecreate, s_batch.u_bbd_ubd as date_bbd_ubd , ");
				sbSQL.append("s_batch.s_batchid , s_batch.u_vendor_batch, s_batch.u_erp_class, s_batch.u_decisionremarks, s_batch.u_gradingid, ");
				sbSQL.append("s_batch.u_reasoncode , s_batch.U_MILKTRACEABILITYTYPE, s_batch.U_SUPPLYMODE ");//19193
				sbSQL.append("FROM s_batch, department,u_intout ");
				sbSQL.append("WHERE s_batch.securitydepartment = department.departmentid ");
				sbSQL.append("AND department.departmentid = u_intout.departmentid ");
				sbSQL.append("AND s_batch.s_batchid in (").append(safeSQL.addIn(keyid1List, BaseAction.DEFAULT_SEPARATOR)).append(") ");
				DataSet dsForActiveFlowALL = getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(),safeSQL.getValues());
				Logger.logInfo(this.getClass().getSimpleName(),"dsForActiveFlowALL :"+dsForActiveFlowALL.getRowCount());
				Logger.logDebug(this.getClass().getSimpleName(),dsForActiveFlowALL);

				if (dsForActiveFlowALL.getRowCount() > 0) {

					sbSQL = new StringBuilder();
					sbSQL.append("SELECT s_batch.s_batchid, U_ERPCODE.* ");
					sbSQL.append("FROM U_ERPCODE, s_product, s_batch ");
					sbSQL.append("WHERE s_batch.productid = s_product.s_productid ");
					sbSQL.append("AND s_batch.securitydepartment = u_erpcode.u_departmentid ");
					sbSQL.append("AND s_product.s_productid = u_erpcode.u_keyid1 ");
					sbSQL.append("AND u_erpcode.u_status = 'Active' ");
					sbSQL.append("AND U_ERPCODE.u_sdcid = 'Product' ");
					sbSQL.append("AND s_batch.s_batchid in ('").append(keyid1List.replace(";", "','")).append("') ");
					DataSet dsForERPCODE_ALL = getQueryProcessor().getSqlDataSet(sbSQL.toString());
					Logger.logInfo(this.getClass().getSimpleName(),"dsForERPCODE_ALL :"+dsForERPCODE_ALL.getRowCount());
					Logger.logDebug(this.getClass().getSimpleName(),dsForERPCODE_ALL);

					sbSQL = new StringBuilder();
					sbSQL.append("SELECT s_batch.s_batchid, U_ERPCODE.u_erpcodeid, U_ERPCODE.u_erpnumber ");
					sbSQL.append("FROM U_ERPCODE, s_product, s_batch ");
					sbSQL.append("WHERE s_batch.productid = s_product.s_productid ");
					sbSQL.append("AND s_batch.securitydepartment = u_erpcode.u_departmentid ");
					sbSQL.append("AND u_erpcode.u_keyid1 = s_batch.U_ORI_PROD_ID ");
					sbSQL.append("AND u_erpcode.u_status = 'Active' ");
					sbSQL.append("AND U_ERPCODE.u_sdcid = 'Product' ");
					sbSQL.append("AND s_batch.s_batchid in ('").append(keyid1List.replace(";", "','")).append("') ");
					DataSet dsForOriProdERP_ALL = getQueryProcessor().getSqlDataSet(sbSQL.toString());
					Logger.logInfo(this.getClass().getSimpleName(),"dsForOriProdERP_ALL :"+dsForOriProdERP_ALL.getRowCount());
					Logger.logDebug(this.getClass().getSimpleName(),dsForOriProdERP_ALL);


					sbSQL = new StringBuilder();
					sbSQL.append("SELECT s_batch.s_batchid, U_ERPCODE.u_erpcodeid, U_ERPCODE.erpcodedesc,U_ERPCODE.u_erpnumber ");
					sbSQL.append("FROM U_ERPCODE, s_product, s_batch ");
					sbSQL.append("WHERE s_batch.productid = s_product.s_productid ");
					sbSQL.append("AND s_batch.securitydepartment = u_erpcode.u_departmentid ");
					sbSQL.append("AND u_erpcode.u_keyid1 = s_batch.U_SUPPLIERID ");
					sbSQL.append("AND u_erpcode.u_status = 'Active' ");
					sbSQL.append("AND U_ERPCODE.u_sdcid = 'Supplier' ");
					sbSQL.append("AND s_batch.s_batchid in ('").append(keyid1List.replace(";", "','")).append("') ");
					DataSet dsForSuppcode_ALL = getQueryProcessor().getSqlDataSet(sbSQL.toString());
					Logger.logInfo(this.getClass().getSimpleName(),"dsForSuppcode_ALL :"+dsForSuppcode_ALL.getRowCount());
					Logger.logDebug(this.getClass().getSimpleName(),dsForSuppcode_ALL);

					sbSQL = new StringBuilder();
					sbSQL.append("SELECT s_batch.s_batchid, U_ERPCODE.u_erpcodeid,U_ERPCODE.u_erpnumber ");
					sbSQL.append("FROM U_ERPCODE,s_product,s_batch ");
					sbSQL.append("WHERE s_batch.productid = s_product.s_productid ");
					sbSQL.append("AND s_batch.securitydepartment = u_erpcode.u_departmentid ");
					sbSQL.append("AND u_erpcode.u_keyid1 = s_batch.U_SUPPLIERSITEID ");
					sbSQL.append("AND u_erpcode.u_status = 'Active' ");
					sbSQL.append("AND U_ERPCODE.u_sdcid='SupplierSite' ");
					sbSQL.append("AND s_batch.s_batchid in ('").append(keyid1List.replace(";", "','")).append("') ");
					DataSet dsForSuppSitecode_ALL = getQueryProcessor().getSqlDataSet(sbSQL.toString());
					Logger.logInfo(this.getClass().getSimpleName(),"dsForSuppSitecode_ALL :"+dsForSuppSitecode_ALL.getRowCount());
					Logger.logDebug(this.getClass().getSimpleName(),dsForSuppSitecode_ALL);


					sbSQL = new StringBuilder();
					sbSQL.append("SELECT s_batch.s_batchid, s_samplepoint.s_samplepointid, s_samplepoint.U_ERP_CODE  ");
					sbSQL.append("FROM S_SAMPLEPOINT,s_batch ");
					sbSQL.append("WHERE s_samplepoint.s_samplepointid = s_batch.U_PRODUCTION_LINE ");
					sbSQL.append("AND s_batch.s_batchid in ('").append(keyid1List.replace(";", "','")).append("') ");
					DataSet dsForFacilityPoint_ALL = getQueryProcessor().getSqlDataSet(sbSQL.toString());
					Logger.logInfo(this.getClass().getSimpleName(),"dsForFacilityPoint_ALL :"+dsForFacilityPoint_ALL.getRowCount());
					Logger.logDebug(this.getClass().getSimpleName(),dsForFacilityPoint_ALL);

					//FRS-Interfaces: Interface from BAMBOO to Reflex or SAP or GUARDIAN,
					// ----<<4.2. For historical Batch>>, send CSV second time?
					safeSQL = new SafeSQL();
					sbSQL = new StringBuilder();
					sbSQL.append("SELECT departmentid, departmentdesc, u_sendnoudtosap, u_udpartialapproval ");
					sbSQL.append("FROM department ");
					sbSQL.append("WHERE departmentid IN (").append(safeSQL.addIn(
							dsForPrefileProcessVal.getColumnValues( "securitydepartment", ";" ),
							BaseAction.DEFAULT_SEPARATOR)).append(") ");
					DataSet dsSDIOrganisations = this.getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(), safeSQL.getValues());
					Logger.logDebug(this.getClass().getSimpleName(), dsSDIOrganisations);

					File foldername = new File(sDirectory);
					String sDateForFileName = new SimpleDateFormat("yyyyMMddHHmmss").format(new Date());
					for (int i = 0; i < dsForPrefileProcessVal.getRowCount(); i++) {

						String sSite = dsForPrefileProcessVal.getValue(i, "securitydepartment", "");
						String sCurrentBatchID = dsForPrefileProcessVal.getValue(i, "s_batchid", "");
						String sCurrentStatusBatch = dsForPrefileProcessVal.getValue(i, "batchstatus", "");
						Logger.logDebug(this.getClass().getSimpleName()," securitydepartment s_batchid batchstatus = "+sSite+" "+sCurrentBatchID+" "+sCurrentStatusBatch);

						int iRowNumber = dsSDIOrganisations.findRow( "departmentid", sSite );
						String stUDForPartialApproval = "";
						if(iRowNumber != -1){
							stUDForPartialApproval = dsSDIOrganisations.getValue( iRowNumber, "u_udpartialapproval" );
						}

						if (sCurrentStatusBatch.equalsIgnoreCase("A") || sCurrentStatusBatch.equalsIgnoreCase("AWC")
								|| sCurrentStatusBatch.equalsIgnoreCase("AWD") || sCurrentStatusBatch.equalsIgnoreCase("Rejected")
								|| sCurrentStatusBatch.equalsIgnoreCase("R") || sCurrentStatusBatch.equalsIgnoreCase("S") || sIsBatchtosapwithoutusgdec.equals("Y")
								|| (sCurrentStatusBatch.equalsIgnoreCase("PA") && stUDForPartialApproval.equalsIgnoreCase( "Y" ))
						) {

							// filter all detail dataset on current department
							hmFilter = new HashMap<String, String>();
							hmFilter.put( "departmentid", sSite );
							DataSet dsSite = dsSDIOrganisations.getFilteredDataSet( hmFilter );
							String sendnoudtosap = dsSite.getValue( 0, "u_sendnoudtosap", "N" );

							hmFilter = new HashMap<String, String>();
							hmFilter.put( "s_batchid", sCurrentBatchID );
							DataSet dsbatchdetail = dsForPrefileProcessVal.getFilteredDataSet( hmFilter );
							String cvsflag = dsbatchdetail.getValue( 0, "u_cvsfilegenerated", "N" );

							if ( !sendnoudtosap.equals( cvsflag ) || cvsflag.equals( "N" ) && sendnoudtosap.equals( "N" ) ) {

								Logger.logDebug( this.getClass().getSimpleName(), "Write File" );

								// filter all detail dataset on current batchid
								hmFilter = new HashMap<String, String>();
								hmFilter.put( "s_batchid", sCurrentBatchID );
								DataSet dsForERPCODE = dsForERPCODE_ALL.getFilteredDataSet( hmFilter );
								DataSet dsForOriProdERP = dsForOriProdERP_ALL.getFilteredDataSet( hmFilter );
								DataSet dsForSuppcode = dsForSuppcode_ALL.getFilteredDataSet( hmFilter );
								DataSet dsForSuppSitecode = dsForSuppSitecode_ALL.getFilteredDataSet( hmFilter );
								DataSet dsForFacilityPoint = dsForFacilityPoint_ALL.getFilteredDataSet( hmFilter );

								// Add a new row to the existing file

								/***********************************************************************/
								// FIELD 1 and FIELD2
								ArrayList<String> alSystemFlow = new ArrayList<String>();


								hmFilter = new HashMap<String, String>();
								hmFilter.put( "s_batchid", sCurrentBatchID );
								DataSet dsForActiveFlowOneBatch = dsForActiveFlowALL.getFilteredDataSet( hmFilter );

								dsForActiveFlowOneBatch.sort( "outputinterface,flow" );
								ArrayList alOutputInterface = dsForActiveFlowOneBatch.getGroupedDataSets( "outputinterface,flow" );
								String sField1 = "";
								String sField2 = "";
								String sOutputInterface = "";
								String sFlow = "";
								String sProductType = "";
								String sIsGuardianManaged = "";
								String sProductStatus = "";
								String sPurchaseOrder = "";
								String sWorkOrderid = "";
								String sIsEagleGlag = "";


								for ( int k = 0; k < alOutputInterface.size(); k++ ) {
									DataSet dsForOneActiveFlow = (DataSet)alOutputInterface.get( k );

									if ( dsForOneActiveFlow.getRowCount() > 0 ) {
										sField1 = "";
										sField2 = "";
										sOutputInterface = dsForOneActiveFlow.getValue( 0, "outputinterface", "" );
										sFlow = dsForOneActiveFlow.getValue( 0, "flow", "" );
										sProductType = dsForPrefileProcessVal.getValue( i, "u_producttype" );
										sIsGuardianManaged = dsForERPCODE.getValue( 0, "is_guardian_managed", "" );
										sIsEagleGlag = dsForERPCODE.getValue( 0, "u_eagleflag", "" );
										sProductStatus = dsForPrefileProcessVal.getValue( i, "productstage" );
										sPurchaseOrder = dsForOneActiveFlow.getValue( 0, "u_purchase_order" );
										sWorkOrderid = dsForOneActiveFlow.getValue( 0, "u_workorderid" );
										Logger.logInfo( "sOutputInterface = " + sOutputInterface );
										Logger.logInfo( "sFlow = " + sFlow );
										Logger.logInfo( "sProductType = " + sProductType );
										Logger.logInfo( "sIsGuardianManaged = " + sIsGuardianManaged );
										Logger.logInfo( "sProductStatus = " + sProductStatus );
										Logger.logInfo( "sPurchaseOrder = " + sPurchaseOrder );
										Logger.logInfo( "sWorkOrderid = " + sWorkOrderid );

										// FIELD 1
										if ( sOutputInterface.equals( "BAMBOO to SAP" ) ) {
											if ( sProductType.equals( "Raw Material" ) || sProductType.equals( "Packs" ) || sProductType.equals( "Semi Finished" ) ) {

												sField1 = "SAP";

											}
										}
										else if ( sOutputInterface.equals( "BAMBOO to SAP (Pre-Approval)" ) ) {
											if ( ( sProductType.equals( "Raw Material" ) || sProductType.equals( "Packs" ) ) && sProductStatus.equals( "Pre-Approval" ) ) {

												sField1 = "SAP";

											}
										}
										else if ( sOutputInterface.equals( "BAMBOO to REFLEX" ) ) {
											if ( sFlow.equals( "Reception" ) && ( sProductType.equals( "Raw Material" ) || sProductType.equals( "Packs" ) ) ) {

												sField1 = "REFLEX";

											}
											else if ( sFlow.equals( "Production FG" ) && sProductType.equals( "Finished" ) && sIsGuardianManaged.equals( "N" ) ) {

												sField1 = "REFLEX";

											}
											else if ( sFlow.equals( "Production SF" ) && ( sProductType.equals( "Semi Finished" ) || sProductType.equals( "Intermediate" ) )
													&& sIsGuardianManaged.equals( "N" ) ) {

												sField1 = "REFLEX";

											}

										}
										else if ( sOutputInterface.equals( "BAMBOO to GUARDIAN" ) ) {
											if ( sFlow.equals( "Production SF" ) && ( sProductType.equals( "Semi Finished" ) || sProductType.equals( "Intermediate" ) )
													&& sIsGuardianManaged.equals( "Y" ) ) {

												sField1 = "GUARDIAN";

											}
											else if ( sFlow.equals( "Production FG" ) && sProductType.equals( "Finished" ) && sIsGuardianManaged.equals( "Y" ) ) {

												sField1 = "GUARDIAN";

											}
											else if ( sFlow.equals( "Reception" ) && ( sProductType.equals( "Raw Material" ) || sProductType.equals( "Packs" ) || sProductType.equals( "Semi Finished" ) ) && sIsGuardianManaged.equals( "Y" ) ) {

												sField1 = "GUARDIAN";

											}
										}

										// FIELD 2
										if ( sOutputInterface.equals( "BAMBOO to SAP (Pre-Approval)" )
												&& ( sProductType.equals( "Raw Material" ) || sProductType.equals( "Packs" ) ) && sProductStatus.equals( "Pre-Approval" ) ) {

											sField2 = "Pre-approval";

										}
										else if ( sOutputInterface.equals( "BAMBOO to REFLEX" ) && sFlow.equals( "Reception" )
												&& ( sProductType.equals( "Raw Material" ) || sProductType.equals( "Packs" ) ) && !sProductStatus.equals( "Pre-Approval" ) ) {

											sField2 = "Reception";

										}
										else if ( sOutputInterface.equals( "BAMBOO to SAP" ) && sFlow.equals( "Reception" )
												&& ( sProductType.equals( "Raw Material" ) || sProductType.equals( "Packs" ) || sProductType.equals( "Semi Finished" ) ) && !sProductStatus.equals( "Pre-Approval" ) ) {

											sField2 = "Reception";

										}
										else if ( sOutputInterface.equals( "BAMBOO to GUARDIAN" ) && sFlow.equals( "Reception" )
												&& ( sProductType.equals( "Raw Material" ) || sProductType.equals( "Packs" ) || ( sProductType.equals( "Semi Finished" ) && sPurchaseOrder.length() > 0 ) ) && !sProductStatus.equals( "Pre-Approval" ) ) {

											sField2 = "Reception";

										}
										else if ( sOutputInterface.equals( "BAMBOO to REFLEX" ) && sFlow.equals( "Production SF" )
												&& ( sProductType.equals( "Semi Finished" ) || sProductType.equals( "Intermediate" ) ) ) {

											sField2 = "Production";

										}
										else if ( sOutputInterface.equals( "BAMBOO to GUARDIAN" ) && sFlow.equals( "Production SF" )
												&& ( ( sProductType.equals( "Semi Finished" ) && sWorkOrderid.length() > 0 ) || sProductType.equals( "Intermediate" ) ) ) {

											sField2 = "Production";

										}
										else if ( sOutputInterface.equals( "BAMBOO to REFLEX" ) && sFlow.equals( "Production FG" ) && sProductType.equals( "Finished" ) ) {

											sField2 = "Production";

										}
										else if ( sOutputInterface.equals( "BAMBOO to GUARDIAN" ) && sFlow.equals( "Production FG" ) && sProductType.equals( "Finished" ) ) {

											sField2 = "Production";

										}

										Logger.logInfo( "sField1 = " + sField1 );
										Logger.logInfo( "sField2 = " + sField2 );

										String sbTMP = new StringBuffer( sField1 ).append( ";" ).append( sField2 ).toString();
										if ( !sField1.equals( "" ) && !sField2.equals( "" ) ) {
											if ( !alSystemFlow.contains( sbTMP ) ) {
												alSystemFlow.add( sbTMP );
												Logger.logInfo( "Add  alSystemFlow = " + sbTMP );
											}
										}

									}
								}

								if ( alOutputInterface.size() > 0 ) {
									HashMap<String, String> hmParameterValue = new HashMap<String, String>();
									hmParameterValue.put( "Fat", "" );
									hmParameterValue.put( "Protein", "" );
									hmParameterValue.put( "Total Solids", "" );
									hmParameterValue.put( "Sucrose", "" );
									getParameterValue( hmParameterValue, sCurrentBatchID );
									Logger.logInfo( "****alSystemFlow: ", alSystemFlow.toString() );//19193

									for ( int k = 0; k < alSystemFlow.size(); k++ ) {

										String[] sField12Tab = StringUtil.split( alSystemFlow.get( k ), ";" );

										StringBuffer sbFileName = new StringBuffer();
										sbFileName.append( "BAMBOO_STATUS_" );
										sbFileName.append( sSite.substring( sSite.lastIndexOf( "-" ) + 1 ) ).append( "_" );
										sbFileName.append( sField12Tab[0] ).append( "_" ).append( sField12Tab[1] );
										sbFileName.append( "_" ).append( sDateForFileName );
										sbFileName.append( ".csv" );
										File filename = new File( sbFileName.toString() );

										Logger.logDebug( "BUSINESS RULE BATCH", new StringBuffer( "File Name = " ).append( filename ) );

										StringBuffer sbFinalString = new StringBuffer();


										// Write field 1 and 2
										sbFinalString.append( alSystemFlow.get( k ) );

										// for field 3
										String[] field2 = sbFinalString.toString().split( ";", 2 );
										if ( field2[1].equalsIgnoreCase( "Reception" ) ) {
											sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "U_PURCHASE_ORDER", "" ) );
										}
										else if ( field2[1].equalsIgnoreCase( "Pre-Approval" ) ) {
											sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "U_SUPPLIERCOANUMBER", "" ) );
										}
										else
											sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "U_WORKORDERID", "" ) );

										// field 4
										if ( dsForERPCODE.getRowCount() > 0 ) {
											sbFinalString.append( ";" ).append( dsForERPCODE.getValue( 0, "u_erpnumber", "" ) );
											// field 5
											sbFinalString.append( ";" ).append( dsForERPCODE.getValue( 0, "erpcodedesc", "" ) );
										}
										else {
											sbFinalString.append( ";" ).append( ";" );
										}

										// for field 6
										if ( dsForOriProdERP.getRowCount() > 0 ) {
											sbFinalString.append( ";" ).append( dsForOriProdERP.getValue( 0, "u_erpnumber", "" ) );
										}
										else {
											sbFinalString.append( ";" );
										}

										// for field 7
										if ( dsForSuppcode.getRowCount() > 0 ) {
											sbFinalString.append( ";" ).append( dsForSuppcode.getValue( 0, "u_erpnumber", "" ) );
											// for field 8
											sbFinalString.append( ";" ).append( dsForSuppcode.getValue( 0, "erpcodedesc", "" ) );
										}
										else
											sbFinalString.append( ";" ).append( ";" );

										// for field 9
										if ( dsForSuppSitecode.getRowCount() > 0 ) {
											sbFinalString.append( ";" ).append( dsForSuppSitecode.getValue( 0, "u_erpnumber", "" ) );
										}
										else {
											sbFinalString.append( ";" );
										}

										// for field 10
										String SAPBatchSiteCode = sSite;
										SAPBatchSiteCode = SAPBatchSiteCode.substring( SAPBatchSiteCode.lastIndexOf( "-" ) + 1 );
										sbFinalString.append( ";" ).append( SAPBatchSiteCode );

										// for field 11
										sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "u_erp_code", "" ) );

										// for field 12
										if ( field2[1].equalsIgnoreCase( "Reception" ) || field2[1].equalsIgnoreCase( "Pre-Approval" ) ) {
											sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "U_SUPPLIERLOTNUMBER", "" ) );
										}
										else {
											sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "u_vendor_batch", "" ) );
										}

										// Format date with timezone defined on department
										if ( !dsForActiveFlowOneBatch.getValue( 0, "datecreate", "" ).equals( "" ) ) {
											Calendar CalendarCreate = dsForActiveFlowOneBatch.getCalendar( 0, "datecreate" );
											if ( !dsForActiveFlowOneBatch.getValue( 0, "u_timezone", "" ).equals( "" ) ) {
												int offsetDepart =
														TimeZone.getTimeZone( dsForActiveFlowOneBatch.getValue( 0, "u_timezone", "" ) ).getOffset( CalendarCreate.getTimeInMillis() );
												CalendarCreate.add( Calendar.MILLISECOND, offsetDepart );
											}


											DecimalFormat df2 = new DecimalFormat( "00" );
											StringBuffer sbDateYYYYMMDD = new StringBuffer( 8 );
											int iYears = CalendarCreate.get( Calendar.YEAR );
											int iMonths = CalendarCreate.get( Calendar.MONTH ) + 1;
											int iDAYs = CalendarCreate.get( Calendar.DAY_OF_MONTH );
											sbDateYYYYMMDD.append( iYears );
											sbDateYYYYMMDD.append( df2.format( iMonths ) );
											sbDateYYYYMMDD.append( df2.format( iDAYs ) );

											StringBuffer sbDateHHMMSS = new StringBuffer( 8 );
											int iHH = CalendarCreate.get( Calendar.HOUR_OF_DAY );
											int iMIN = CalendarCreate.get( Calendar.MINUTE );
											int iSS = CalendarCreate.get( Calendar.SECOND );
											sbDateHHMMSS.append( df2.format( iHH ) );
											sbDateHHMMSS.append( df2.format( iMIN ) );
											sbDateHHMMSS.append( df2.format( iSS ) );

											// for field13
											sbFinalString.append( ";" ).append( sbDateYYYYMMDD.toString() );

											// for field 14
											sbFinalString.append( ";" ).append( sbDateHHMMSS.toString() );
										}
										else {
											sbFinalString.append( ";" ).append( ";" );
										}

										// for field 15
										if ( dsForFacilityPoint.getRowCount() > 0 ) {
											sbFinalString.append( ";" ).append( dsForFacilityPoint.getValue( 0, "U_ERP_CODE", "" ) );
										}
										else {
											sbFinalString.append( ";" );
										}


										// for field 16
										// format date
										if ( !dsForActiveFlowOneBatch.getValue( 0, "date_bbd_ubd", "" ).equals( "" ) ) {
											Calendar CalendarBBD_UDB = dsForActiveFlowOneBatch.getCalendar( 0, "date_bbd_ubd" );
											if ( !dsForActiveFlowOneBatch.getValue( i, "u_timezone", "" ).equals( "" ) ) {
												int offsetDepart =
														TimeZone.getTimeZone( dsForActiveFlowOneBatch.getValue( 0, "u_timezone", "" ) ).getOffset( CalendarBBD_UDB.getTimeInMillis() );
												CalendarBBD_UDB.add( Calendar.MILLISECOND, offsetDepart );
											}
											DecimalFormat df2 = new DecimalFormat( "00" );
											StringBuffer sbDateYYYYMMDD = new StringBuffer( 8 );
											int iYears = CalendarBBD_UDB.get( Calendar.YEAR );
											int iMonths = CalendarBBD_UDB.get( Calendar.MONTH ) + 1;
											int iDAYs = CalendarBBD_UDB.get( Calendar.DAY_OF_MONTH );
											sbDateYYYYMMDD.append( iYears );
											sbDateYYYYMMDD.append( df2.format( iMonths ) );
											sbDateYYYYMMDD.append( df2.format( iDAYs ) );
											sbFinalString.append( ";" ).append( sbDateYYYYMMDD.toString() );

										}
										else {
											sbFinalString.append( ";" );
										}

										// for field 17
										String sBatchStatus = dsForActiveFlowOneBatch.getValue( 0, "batchstatus", "" );
										if ( ( sBatchStatus ).length() > 0 ) {
											sbFinalString.append( ";" ).append( sBatchStatus );
										}
										else {
											sbFinalString.append( ";" );
										}

										// for field 18
										String sCONFORMRK = dsForActiveFlowOneBatch.getValue( 0, "U_CONFORMRK", "" ).replaceAll( "\r", " " ).replaceAll( "\n", " " );
										String sSTATUSRK = dsForActiveFlowOneBatch.getValue( 0, "U_STATUSRK", "" ).replaceAll( "\r", " " ).replaceAll( "\n", " " );
										String sCOARK = dsForActiveFlowOneBatch.getValue( 0, "U_COARK" ).replaceAll( "\r", " " ).replaceAll( "\n", " " );
										StringBuffer sbBatchRemark = new StringBuffer();
										sbBatchRemark.append( sCONFORMRK );
										if ( sbBatchRemark.length() != 0 && sSTATUSRK.length() != 0 ) {
											sbBatchRemark.append( " " );
										}
										sbBatchRemark.append( sSTATUSRK );
										if ( sbBatchRemark.length() != 0 && sCOARK.length() != 0 ) {
											sbBatchRemark.append( " " );
										}
										sbBatchRemark.append( sCOARK );

										String sBatchremark = sbBatchRemark.toString();

										if ( sBatchremark.length() > 0 ) {
											sbFinalString.append( ";" ).append( sBatchremark );
										}
										else {
											sbFinalString.append( ";" );
										}

										// for field 19
										sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "U_MARKET_NUMBER", "" ) );


										// for field 20
										sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "U_QUANTITY", "" ) );


										// for field 21
										sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "U_QUANTITY_UNITS", "" ) );

										// for field 22
										sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "U_ORIGIN_INFO", "" ) );

										// for field 23
										DateFormat dateFormat = new SimpleDateFormat( "yyyyMMddHHmmss" );
										Date date = new Date();
										sbFinalString.append( ";" ).append( dateFormat.format( date ) );

										// for field 24
										sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "u_erp_class", "" ) );
										// for field 25
										sbFinalString.append( ";" ).append( hmParameterValue.get( "Fat" ) );
										// for field 26
										sbFinalString.append( ";" ).append( hmParameterValue.get( "Protein" ) );
										// for field 27
										sbFinalString.append( ";" ).append( hmParameterValue.get( "Total Solids" ) );
										// for field 28
										sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "u_decisionremarks", "" ) );

										// for field 29
										boolean bIsApprovedX = ( sBatchStatus.equals( "A" ) || sBatchStatus.equals( "AWD" ) || sBatchStatus.equals( "AWC" ) );
										if ( sField12Tab[0].equals( "GUARDIAN" ) && sField12Tab[1].equals( "Production" ) && bIsApprovedX && sIsEagleGlag.equals( "Y" ) ) {
											sbFinalString.append( ";" ).append( "A" );
										}
										else {
											sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "u_gradingid", "" ) );
										}

										// for field 30
										sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "u_reasoncode", "" ) );

										// for field 31 and 32
										if ( sIsBatchtosapwithoutusgdec.equals( BaseAction.YES ) ) {
											sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "u_supplymode", "" ) );
											sbFinalString.append( ";" ).append( dsForActiveFlowOneBatch.getValue( 0, "u_milktraceabilitytype", "" ) );
										}
										else {
											sbFinalString.append( ";" );
											sbFinalString.append( ";" );
										}

										// for field 33
										//Remove during MS SQL Server Migration as External application is not ready for this new field
										sbFinalString.append( ";" ).append( hmParameterValue.get( "Sucrose" ) );

										Logger.logInfo( "***sbFinalString: ", sbFinalString );
										File absFileName = new File( foldername.getAbsolutePath() + File.separator + filename.getName() );

										if ( absFileName.exists() ) {

											Logger.logDebug( "BUSINESS RULE BATCH", "File Exist" );

											try {

												FileWriter fw =
														new FileWriter( new StringBuffer( foldername.getAbsolutePath() ).append( File.separator ).append( filename.getName() ).toString(),
																true );
												PrintWriter pw = new PrintWriter( fw );
												pw.print( "\n" );
												pw.print( sbFinalString );
												pw.flush();
												pw.close();
												fw.close();
												//batchWcvs.add( sCurrentBatchID + "_Y" );
											}
											catch ( IOException e ) {
												throw new SapphireException( e.getMessage() );
											}
										}
										else {

											Logger.logDebug( "BUSINESS RULE BATCH", "File Not Exist" );

											try {
												absFileName.createNewFile();
												FileWriter fw = new FileWriter( absFileName );
												PrintWriter pw = new PrintWriter( fw );
												pw.print( sbFinalString );
												pw.flush();
												pw.close();
												fw.close();
												batchWcvs.add( sCurrentBatchID + "_Y" );
											}
											catch ( IOException e ) {
												e.printStackTrace();
												throw new SapphireException( e.getMessage() );
											}

										}

									}

								}
							}
							if(batchWcvs.size()!=0 && !cvsflag.equals('Y'))
								batchEditSDI( batchWcvs );
						}
					}

				}

			}
		} catch (Exception e) {
			propertylist.setProperty("msg", e.getMessage());
			throw new SapphireException(e);
		}
		
		Logger.logInfo(this.getClass().getSimpleName(), "Method processSAPInterface END");
	}

	private void batchEditSDI(ArrayList<String> batchIDandCVSflag) throws SapphireException{
		Logger.logInfo("BATCH BUSINESS RULE", "Method batchEditSDI Start...");
		String batchid ="";
		String cvsfilegenerated ="";
		for(int i=0;i<batchIDandCVSflag.size();i++){
			String[] ArraybatchIDandCVSflag = batchIDandCVSflag.get( i ).split( "_" );
			if( i==0 ) {
				batchid = ArraybatchIDandCVSflag[0];
				cvsfilegenerated = ArraybatchIDandCVSflag[1];
			}
			else {
				batchid = batchid+";"+ArraybatchIDandCVSflag[0];
				cvsfilegenerated = cvsfilegenerated+";"+ArraybatchIDandCVSflag[1];
			}
		}
		PropertyList editPl = new PropertyList();

		try {
			editPl.setProperty( EditSDI.PROPERTY_SDCID, "Batch" );
			editPl.setProperty( EditSDI.PROPERTY_KEYID1, batchid );
			editPl.setProperty( "u_cvsfilegenerated", cvsfilegenerated );

			getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, editPl);
		}catch ( SapphireException e ){
			Logger.logInfo("Failed Editing Batch column 'u_cvsfilegenerated' :Reason " + e.getMessage());
			throw new SapphireException("Error Editing Batch column 'u_cvsfilegenerated'!!");
		}

	}

	private void getParameterValue(HashMap<String, String> hmParameterValue, String sBatchid) throws SapphireException {
		Logger.logInfo("BATCH BUSINESS RULE", "Method getParameterValue Start...");
		HashMap<String, String> hmFilter = null;

		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("SELECT sdii.sdcid , sdii.keyid1, sdii.paramlistid, sdii.paramlistversionid, sdii.variantid, sdii.dataset, ");
		sbSQL.append("sdii.paramid, sdii.paramtype, sdii.replicateid, sdii.enteredtext, sdii.displayvalue, sdii.moddt ");
		sbSQL.append("FROM s_sample ");
		sbSQL.append("JOIN sdidataitem sdii ON sdii.sdcid='Sample' AND s_sample.s_sampleid=sdii.keyid1 AND sdii.paramid in ('Fat','Protein','Total Solids','Sucrose') ");
		sbSQL.append("WHERE s_sample.batchid ='").append(sBatchid).append("' ");
		DataSet dsParam = getQueryProcessor().getSqlDataSet(sbSQL.toString());
		Logger.logDebug(this.getClass().getSimpleName(),"dsParam :"+dsParam.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(),dsParam);

		if (dsParam.getRowCount() > 0) {
			hmFilter = new HashMap<String, String>();
			hmFilter.put("paramid", "Fat");
			DataSet dsTmp = dsParam.getFilteredDataSet(hmFilter);
			if (dsTmp.getRowCount() > 0) {
				dsTmp.sort("moddt D");
				hmParameterValue.put("Fat", dsTmp.getValue(0, "displayvalue", ""));
			}

			hmFilter.put("paramid", "Protein");
			dsTmp = dsParam.getFilteredDataSet(hmFilter);
			if (dsTmp.getRowCount() > 0) {
				dsTmp.sort("moddt D");
				hmParameterValue.put("Protein", dsTmp.getValue(0, "displayvalue", ""));
			}

			hmFilter.put("paramid", "Total Solids");
			dsTmp = dsParam.getFilteredDataSet(hmFilter);
			if (dsTmp.getRowCount() > 0) {
				dsTmp.sort("moddt D");
				hmParameterValue.put("Total Solids", dsTmp.getValue(0, "displayvalue", ""));
			}

			hmFilter.put("paramid", "Sucrose");
			dsTmp = dsParam.getFilteredDataSet(hmFilter);
			if (dsTmp.getRowCount() > 0) {
				dsTmp.sort("moddt D");
				hmParameterValue.put("Sucrose", dsTmp.getValue(0, "displayvalue", ""));
			}
		}

		Logger.logInfo("BATCH BUSINESS RULE", "Method getParameterValue End...");
	}


	private String getOrientedProductId(String sDepartmentId, String sProductId) {

		Logger.logInfo("PRODUCT BUSINESS RULE", "Method getOrientedProductId Start...");



		// Get ERP Code Prefix
		if (sPrefixERPCode.equals("")) {
			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT u_variables.value AS value FROM u_variables WHERE u_variables.U_VARIABLESID = 'ERP'");
			DataSet dsERPCodePrefix = getQueryProcessor().getSqlDataSet(sbSQL.toString());
			if (dsERPCodePrefix.getRowCount() != 1)
				return "";
			else
				sPrefixERPCode = dsERPCodePrefix.getString(0, "value", "");
		}

		// Get Product Id ERP Code
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT u_erpcode.u_erpnumber ");
		sbSQL.append("FROM u_erpcode ");
		sbSQL.append("WHERE u_erpcode.U_SDCID = 'Product' ");
		sbSQL.append("AND u_erpcode.U_KEYID1 = '").append(sProductId).append("' ");
		sbSQL.append("AND u_erpcode.U_STATUS = 'Active' ");
		sbSQL.append("AND u_erpcode.U_DEPARTMENTID = '").append(sDepartmentId).append("' ");
		DataSet dsProductIdERPCode = getQueryProcessor().getSqlDataSet(sbSQL.toString());
		Logger.logDebug(this.getClass().getSimpleName(),"dsProductIdERPCode :"+dsProductIdERPCode.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(),dsProductIdERPCode);
		String sProductIdERPCode = dsProductIdERPCode.getString(0, "u_erpnumber", "");

		StringBuffer sbPattern = new StringBuffer();
		sbPattern.append("(").append(sPrefixERPCode).append(")");
		sbPattern.append("(.*)");
		Logger.logDebug(this.getClass().getSimpleName(),"sbPattern :"+sbPattern);

		String sPattern = sbPattern.toString();
		Pattern pPattern = Pattern.compile(sPattern);
		Matcher mMatcher = pPattern.matcher(sProductIdERPCode);

		if (!mMatcher.matches())
			return "";

		// Search Oriented Product Id based on ERP Code found
		String sOrientedProductERPCode = mMatcher.group(2);
		sbSQL = new StringBuffer();
		sbSQL.append("SELECT u_erpcode.u_keyid1 ");
		sbSQL.append("FROM u_erpcode ");
		sbSQL.append("WHERE u_erpcode.U_SDCID = 'Product' ");
		sbSQL.append("AND u_erpcode.u_erpnumber = '").append(sOrientedProductERPCode).append("' ");
		sbSQL.append("AND u_erpcode.U_STATUS = 'Active' ");
		sbSQL.append("AND u_erpcode.U_DEPARTMENTID = '").append(sDepartmentId).append("' ");
		DataSet dsOrientedProductIdERPCode = getQueryProcessor().getSqlDataSet(sbSQL.toString());
		Logger.logDebug(this.getClass().getSimpleName(),"dsOrientedProductIdERPCode :"+dsOrientedProductIdERPCode.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(),dsOrientedProductIdERPCode);

		if (dsOrientedProductIdERPCode.getRowCount() == 1)
			return dsOrientedProductIdERPCode.getString(0, "u_keyid1", "");
		else
			return "";

	}

	private void updateOrientedProductId(DataSet dsPrimary) {

		Logger.logInfo("PRODUCT BUSINESS RULE", "Method updateOrientedProductId Start...");

		if (dsPrimary.isValidColumn("productid")) {

			// Some Product Id has been updated

			for (int i = 0; i < dsPrimary.getRowCount(); i++) {

				if (!hasPrimaryValueChanged(dsPrimary, i, "productid")) {

					// Current Product Id has not been updated

					if (!dsPrimary.isValidColumn("u_ori_prod_id"))
						dsPrimary.setString(i, "u_ori_prod_id", getOldPrimaryValue(dsPrimary, i, "u_ori_prod_id"));

				} else {

					// Current Product Id has been updated

					if (!dsPrimary.isValidColumn("u_ori_prod_id")) {
						dsPrimary.setString(i, "u_ori_prod_id",
								getOrientedProductId(dsPrimary.getString(i, "securitydepartment", ""), dsPrimary.getString(i, "productid", "")));
					} else {
						if (!hasPrimaryValueChanged(dsPrimary, i, "u_ori_prod_id")) {
							// Oriented Produc has not been updated by the user -> Update it
							dsPrimary.setString(i, "u_ori_prod_id",
									getOrientedProductId(dsPrimary.getString(i, "securitydepartment", ""), dsPrimary.getString(i, "productid", "")));
						}
					}

				}

			}

		}

	}

	@Override
	public boolean requiresBeforeEditImage() {
		return true;
	}


}

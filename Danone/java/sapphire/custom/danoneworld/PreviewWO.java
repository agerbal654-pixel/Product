/*Copié le 22/12/2016 par agaude depuis ExportExternalLab.java
 * Le but étant de reprendre le coeur de la fonction (création de fichier XLS pour les Workorders),
 * mais sans le reste (création du XML et envoie de mail).
 * */

package sapphire.custom.danoneworld;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.TimeZone;
import java.util.TreeSet;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;

import com.labvantage.opal.util.OpalUtil;
import com.labvantage.sapphire.actions.sdi.DeleteSDI;
import com.labvantage.sapphire.modules.documents.Document;
import com.labvantage.sapphire.services.Attachment;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.ConnectionInfo;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class PreviewWO extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;

	private boolean belongToSWW5002;
	private PropertyList inputpl;

	private String sOutputDir;
	private String sGlobalFromMail;
	private DateFormat dfFileNameDate;
	private DateFormat dfCellDate;
	private DecimalFormat dec;

	private final static int aqualabOffsetOnDetail = 3;

	// Excel style variable
	private HSSFCellStyle titleStyle;
	private HSSFCellStyle valueStyle;
	private HSSFCellStyle dateStyle;
	private HSSFCellStyle danoneStyle;
	private HSSFCellStyle arrayCellStyle;
	private HSSFCellStyle numberCellStyle;
	private HSSFCellStyle resultCellStyle;
	private HSSFCellStyle hashedBackgroundStyle;
	private final short NUMBER_FORMAT = 1;

	private final String sXLMainSheetName = "External Work Order Main";
	private HSSFSheet maintSheet;

	private final String sXLDetailSheetName = "External Work Order Detail";
	private HSSFSheet detailSheet;

	private TreeSet<String> hsSampleList;
	private HashMap<String, Integer> hmSampleColumn;
	private HashMap<String, Float> hmPriceBySample;

	public void processAction(PropertyList properties) throws SapphireException {
		info("Action PreviewWO START");

		try {

			inputpl = properties;

			String sWOId = properties.getProperty("u_workorderid", "");
			
			initVariables();

			processWO(sWOId, properties);

		} catch (Exception e) {
			Logger.logError("PreviewWO",
					new StringBuffer("ERROR! ").append(e.getMessage()));
			e.printStackTrace();
			throw new SapphireException(e);
		}

		info("Action PreviewWO END");
	}

	/**
	 * Main actions processing (create files, add attachments, send mails ans
	 * update workorders status)
	 * 
	 * @param sWOId
	 *            Semi colon separated values.
	 * @throws Exception
	 */
	private void processWO(String sWOId, PropertyList properties) throws Exception {
		info("Procedure PreviewWO.processWO START");

		DataSet dsWOInfo = getWOInfo(sWOId);

		DataSet dsDataItemInfo = getDataItemInfo(sWOId);

		// DataSet dsWOItemInfo = getWOItemInfo(sWOId);

		String[] sTabWOId = sWOId.split(";");

		ActionBlock ab = new ActionBlock();

		for (String sCurrentWO : sTabWOId) {

			// Get DataSet filtered on workorder id
			HashMap<String, String> hmFilterByWO = new HashMap<String, String>();
			hmFilterByWO.put("workorderid", sCurrentWO);
			DataSet dsCurrentWOInfo = dsWOInfo.getFilteredDataSet(hmFilterByWO);

			setPurchaseOrder(dsCurrentWOInfo);

			DataSet dsCurrentDataItem = dsDataItemInfo
					.getFilteredDataSet(hmFilterByWO);

			validateData(dsCurrentWOInfo);

			info("DataSet items filtered on workorder ", sCurrentWO, " : ",
					dsCurrentDataItem);

			hsSampleList = extractUniqueListOfValue(dsCurrentDataItem,
					"sampleid");

			info("Data processing for work order ", sCurrentWO);

			// Build file name
			StringBuilder sbFileName = new StringBuilder(45);
			sbFileName.append(dfFileNameDate.format(new Date()));
			sbFileName.append("_ELW-");
			sbFileName.append(sCurrentWO);

			String sExcelFileFullPath = createExcelWorkBook(sCurrentWO,
					sbFileName, dsCurrentWOInfo, dsCurrentDataItem);

			// Attach File to WO
			info("Procedure PreviewWO.addAttachment START");
			info("Preparing attachment for work order ", sWOId, " file ", sExcelFileFullPath);
			String sAN = new StringBuilder("AddAttachment_").append(sWOId)
					.append("xls").toString();
			ab.setAction(sAN, "AddSDIAttachment", "1");
			ab.setActionProperty(sAN, "sdcid", "WorkOrder");
			ab.setActionProperty(sAN, "keyid1", sWOId);
			ab.setActionProperty(sAN, "filename", sExcelFileFullPath);
			ab.setActionProperty(sAN, "type", "R");
			ab.setActionProperty(sAN, "description", sExcelFileFullPath.substring(sExcelFileFullPath
					.lastIndexOf(File.separatorChar) + 1));
			info("Procedure PreviewWO.addAttachment END");
			if (ab.getActionCount() > 0) {
				info("Processing Sapphire actions : ");
				ap.processActionBlock(ab);
			}
			
			DataSet dsAttachmentnum = qp
					.getSqlDataSet(new StringBuilder(250)
							.append("SELECT max(attachmentnum) maxAN ")
							.append("FROM sdiattachment ")
							.append("WHERE sdcid = 'WorkOrder' ")
							.append("AND keyid1 = '")
							.append(sWOId)
							.append("' ")
							.toString());
			String sFileAttachmentNum = dsAttachmentnum.getValue(0, "maxAN","1");
						
			//StringBuilder sbFile = getFilePath(sExcelFileFullPath);

			properties.setProperty("attachmentnum", sFileAttachmentNum);
			
			Logger.logInfo("Property.attachmentnum = "+sFileAttachmentNum);
			

			/*
			// Delete all attachment 
			String ActionName = "DeleteXLSAttachment";
			ab.setAction(ActionName, "DeleteSDIAttachment", "1");
			ab.setActionProperty(ActionName, "sdcid", "WorkOrder");
			ab.setActionProperty(ActionName, "keyid1", sWOId);
			if (ab.getActionCount() > 0) {
				info("Processing Sapphire actions : ");
				ap.processActionBlock(ab);
			}
			*/
			
		}

		info("Procedure PreviewWO.processWO END");
	}

	/**
	 * Get the purchase order number in following order : 0/ Request 1/
	 * Laboratoire 2/ Site 3/ CBU
	 * 
	 * @param dsCurrentWOInfo
	 */
	private void setPurchaseOrder(DataSet dsCurrentWOInfo) {
		info("Method setPurchaseOrder START");

		info(dsCurrentWOInfo);

		String sRequestPurchaseNumber = dsCurrentWOInfo.getValue(0,
				"purchase_order", "");

		if (sRequestPurchaseNumber.length() == 0) {
			DataSet dsPO = qp
					.getSqlDataSet(new StringBuilder(250)
							.append("SELECT departmentid, u_parent_department, u_level, u_purchase_order ")
							.append("FROM department ")
							.append("WHERE u_level IN ('Laboratory', 'Site', 'CBU')  ")
							.append("START WITH departmentid = '")
							.append(dsCurrentWOInfo.getValue(0, "laboid", ""))
							.append("' ")
							.append("CONNECT BY PRIOR u_parent_department = departmentid ")
							.toString());
			Logger.logDebug("Purchase order defined at department level : \n");
			Logger.logDebug(dsPO.toString());

			for (int i = 0; i < dsPO.getRowCount()
					&& sRequestPurchaseNumber.length() == 0; i++) {
				sRequestPurchaseNumber = dsPO.getValue(i, "u_purchase_order",
						"");
			}

			if (sRequestPurchaseNumber.length() > 0) {
				dsCurrentWOInfo.setString(-1, "purchase_order",
						sRequestPurchaseNumber);
				info("Setting purchase order to " + sRequestPurchaseNumber);
			}
		}

		info("Method setPurchaseOrder END");
	}

	/**
	 * Make business validation.
	 * 
	 * @param dsCurrentWOInfo
	 * @throws SapphireException
	 */
	private void validateData(DataSet dsCurrentWOInfo) throws SapphireException {
		info("Procedure PreviewWO.validateData START");

		String sRequestStatus = dsCurrentWOInfo
				.getValue(0, "requeststatus", "");
		if (sRequestStatus.equals("Closed"))
			throw new SapphireException(
					"WorkOrder linked to closed request cannot be no more sent.");

		info("Procedure PreviewWO.validateData END");
	}


	/**
	 * Return a collection that contains no duplicate elements for values in
	 * column sColId.
	 * 
	 * @param dsCurrentDataItem
	 *            DataSet with sColId to search for distinct values.
	 * @return HashSet<String> Containing list of unique elements.
	 */
	private TreeSet<String> extractUniqueListOfValue(DataSet dsCurrentDataItem,
			String sColId) {
		info("Procedure PreviewWO.extractUniqueListOfSample START");

		TreeSet<String> hsSampleList = new TreeSet<String>();
		for (int i = 0; i < dsCurrentDataItem.getRowCount(); i++) {
			hsSampleList.add(dsCurrentDataItem.getValue(i, sColId, ""));
		}

		info("List of value without duplicated value for column ", sColId,
				" : ", hsSampleList.toString());

		info("Procedure PreviewWO.extractUniqueListOfSample END");
		return hsSampleList;
	}

	/**
	 * Get Information for Request Data Items : workitem code, analysis, cost,
	 * sample header info, ...
	 * 
	 * @param sWOId
	 *            WorkOrders code.
	 * @return A dataset containing informations relatvies to dataitems.
	 */
	private DataSet getDataItemInfo(String sWOId) {
		info("Procedure PreviewWO.getDataItemInfo START");

		DataSet dsTemp = qp
				.getSqlDataSet(new StringBuilder(
						"SELECT wo.u_workorderid AS workorderid, wo.notes AS wo_notes, ")
						.append("sa.s_sampleid AS sampleid, sa.sampledesc AS sampledesc, sa.sampletypeid AS sampletypeid, sa.batchid AS batchid, sa.revieweddt AS revieweddt, ")
						.append("sa.receiveddt AS receiveddt, ")
						.append("sa.u_number_client AS number_client, sa.u_expected_startdt AS expected_start_dt, sa.u_start_testing_dt AS start_testing_dt, sa.u_extlab_receivedt, ")
						// Reception Date in External Lab
						.append("pr.s_productid AS productid, pr.productdesc AS productdesc, erp.u_erpnumber AS u_erpnumber, pr.u_producttype AS product_type, ")
						.append("cons_group.familydesc AS consumer_group, fam_group.familydesc AS family_group, mat_group.familydesc AS material_group, ")
						.append("subfam_group.familydesc AS sub_family_group, ")
						.append("pr2.s_productid AS productid2, pr2.productdesc AS productdesc2, erp2.u_erpnumber AS u_erpnumber2, pr2.u_producttype AS product_type2, ")
						.append("cons_group2.familydesc AS consumer_group2, fam_group2.familydesc AS family_group2, mat_group2.familydesc AS material_group2, ")
						.append("subfam_group2.familydesc AS sub_family_group2, ")
						.append("rq.s_requestid AS requestid, rq.duedt AS requester_duedt, ")
						.append("sdiwii.workitemid AS workitemid, CAST(sdiwii.workiteminstance AS NVARCHAR) AS workiteminstance, ")
						.append("sdii.paramlistid AS paramlistid, CAST(sdii.paramlistversionid AS NVARCHAR) AS paramlistversionid, sdii.variantid AS variantid, CAST(sdii.dataset AS NVARCHAR) AS dataset, ")
						.append("sdii.paramid AS paramid, sdii.paramtype AS paramtype, sdii.replicateid AS replicate, sdii.displayunits AS displayunits, sdii.u_cofrac, sdii.u_start_testing_dt, ")
						// cofrac and start testing date
						.append("p.u_cas_nr AS cas_nr, adpt.price AS price,  adptwi.price AS price_workitem, (sdiil.limittypeid || ' ' || sdiil.operator || ' ' || sdiil.value1 || ' ' || sdiil.value2 || ' ' || sdiil.unitsid) as loq ")
						// loq
						.append("FROM u_workorder wo ")
						.append("JOIN u_workorderitem woi ON wo.u_workorderid = woi.workorderid ")
						.append("JOIN s_sample sa ON sa.s_sampleid = woi.sampleid ")
						.append("JOIN s_request rq ON rq.s_requestid = sa.requestid ")
						.append("JOIN sdidataitem sdii ON sdii.sdcid = 'Sample' AND sdii.keyid1 = woi.sampleid AND sdii.paramlistid = woi.paramlisid AND sdii.paramlistversionid = woi.paramlistversionid AND sdii.variantid = woi.variantid AND sdii.dataset = woi.instanceid ")
						.append("JOIN param p ON p.paramid = sdii.paramid ")
						.append("LEFT JOIN s_product pr ON pr.s_productid = sa.productid ")
						.append("LEFT JOIN u_erpcode erp on erp.u_keyid1=pr.s_productid AND erp.U_STATUS = 'Active' ")
						// and erp.u_keyid2=pr.s_productversionid null for
						// moment
						.append("LEFT JOIN u_family cons_group ON pr.u_family1 = cons_group.u_familyid ")
						.append("LEFT JOIN u_family fam_group ON pr.u_family3 = fam_group.u_familyid ")
						.append("LEFT JOIN u_family mat_group ON pr.u_family5 = mat_group.u_familyid ")
						.append("LEFT JOIN u_family subfam_group ON pr.u_family4 = subfam_group.u_familyid ")
						.append("LEFT JOIN s_batch ba ON sa.batchid = ba.s_batchid ")
						.append("LEFT JOIN s_product pr2 ON pr2.s_productid = ba.productid ")
						.append("LEFT JOIN u_erpcode erp2 on erp2.u_keyid1=pr2.s_productid AND erp2.U_STATUS = 'Active' ")
						// and erp.u_keyid2=pr.s_productversionid null for
						// moment
						.append("LEFT JOIN u_family cons_group2 ON pr2.u_family1 = cons_group2.u_familyid ")
						.append("LEFT JOIN u_family fam_group2 ON pr2.u_family3 = fam_group2.u_familyid ")
						.append("LEFT JOIN u_family mat_group2 ON pr2.u_family5 = mat_group2.u_familyid ")
						.append("LEFT JOIN u_family subfam_group2 ON pr.u_family4 = subfam_group2.u_familyid ")
						// TODO question pour julien: si un paramï¿½tre ï¿½
						// plusieurs limittype associï¿½ alors comment
						// prï¿½senter l'info ? est-ce que plusieurs lignes sont
						// ï¿½ mettre ou est-ce que l'on concatï¿½ne tout dans
						// la mï¿½me cellule ? ou ...
						.append("LEFT JOIN sdiworkitemitem sdiwii ON sdiwii.sdcid = 'Sample' AND sdiwii.keyid1 = sdii.keyid1 AND sdiwii.itemsdcid = 'ParamList' AND sdiwii.itemkeyid1 = sdii.paramlistid AND sdiwii.itemkeyid2 = sdii.paramlistversionid AND sdiwii.itemkeyid3 = sdii.variantid AND sdiwii.iteminstance = sdii.dataset ")
						.append("LEFT JOIN u_analyticdept adpt ON adpt.u_sdcid = 'ParamList' AND adpt.u_keyid1 = sdii.paramlistid AND adpt.u_keyid2 = sdii.paramlistversionid AND adpt.u_keyid3 = sdii.variantid AND adpt.departmentid = wo.laboratoryid ")
						.append("LEFT JOIN u_analyticdept adptwi ON adptwi.u_sdcid = 'WorkItem' AND adptwi.u_keyid1 = sdiwii.workitemid AND adptwi.departmentid = wo.laboratoryid ")
						.append("LEFT JOIN sdidataitemlimits sdiil on sdiil.sdcid=sdii.sdcid and sdiil.keyid1=sdii.keyid1 and sdiil.paramlistid=sdii.paramlistid and sdiil.paramlistversionid=sdii.paramlistversionid and sdiil.variantid=sdii.variantid and sdiil.dataset=sdii.dataset and sdiil.paramid=sdii.paramid and sdiil.paramtype=sdii.paramtype and sdiil.replicateid=sdii.replicateid ")
						.append("WHERE wo.u_workorderid IN ('")
						.append(sWOId.replaceAll(";", "','"))
						.append("') ")
						.append("ORDER BY wo.u_workorderid, sa.s_sampleid, sdiwii.workitemid, sdiwii.workiteminstance, sdii.paramlistid, sdii.paramlistversionid, ")
						.append("sdii.variantid, sdii.dataset, sdii.paramid, sdii.paramtype, sdii.replicateid ")
						.toString());

		Logger.logDebug("PreviewWO",
				"Information relative to sdidata items : ");
		Logger.logDebug("PreviewWO", dsTemp);

		info("Procedure PreviewWO.getDataItemInfo END");
		return dsTemp;
	}

	/**
	 * Get value for static positionned filed into workbook : Addresses,
	 * contacts ...
	 * 
	 * @param sWOId
	 *            Semi colon separated values of workitem id.
	 * @return A DataSet containing all informations requested.
	 */
	private DataSet getWOInfo(String sWOId) {
		info("Procedure PreviewWO.getWOInfo START");

		DataSet dsTemp = qp
				.getSqlDataSet(new StringBuilder(
						"SELECT wo.u_workorderid AS workorderid, wo.laboratoryid AS laboid, wo.subject AS mail_subject, wo.message AS mail_body, wo.cc_email AS mail_copy, ")
						.append("rq.createdt AS rq_createdt, rq.s_requestid AS requestid, rq.requeststatus AS requeststatus, ")
						.append("rqcreator.sysuserdesc AS request_creator, rqcreator.email AS request_creator_email,  ")
						.append("rqcontact.sysuserdesc AS requester_contact,  ")
						.append("billinguser.sysuserdesc AS billing_user, billinguser.u_billingcode AS billing_code,  ")
						.append("billinguserdpt.departmentdesc AS billing_dpt_desc, billinguserdpt.u_vat_number AS vat_number, rq.u_po_number AS purchase_order,  ")
						.append("rqster_address.fax AS requester_fax, rqster_address.email AS requester_email,  ")
						.append("rqster_user.sysuserdesc AS rqster_cbu_contact, rqster_cbu_addr.phone AS rqster_cbu_phone, rqster_cbu_addr.fax AS rqster_cbu_fax, rqster_cbu_addr.email AS rqster_cbu_mail,  ")
						.append("labo.departmentdesc AS labo_desc, labo.u_email AS email_labo, ")
						.append("labo_addr.address1 AS labo_address1, labo_addr.address2 AS labo_address2, labo_addr.postalcode AS labo_postal_code, labo_addr.city AS labo_city, labo_cntry.refdisplayvalue AS labo_country,  ")
						.append("billinguserdpt.departmentdesc AS billing_dpt_desc2, billdpt_addr.address1 AS billing_address1, billdpt_addr.address2 AS billing_address2, billdpt_addr.postalcode AS billing_postal_code, billdpt_addr.city AS billing_city, billdpt_cntry.refdisplayvalue AS billing_country, ")
						.append("rqster_address.address1 AS report_contact_address1, rqster_address.address2 AS report_contact_address2, rqster_address.postalcode AS report_contact_postal_code, rqster_address.city AS report_contact_city, report_contact_cntry.refdisplayvalue AS report_contact_country ")
						.append("FROM u_workorder wo  ")
						.append("JOIN s_request rq ON wo.requestid = rq.s_requestid  ")
						.append("JOIN sysuser rqcreator ON rqcreator.sysuserid = rq.createby  ")
						.append("JOIN sysuser rqcontact ON rqcontact.sysuserid = rq.u_requester_contact  ")
						.append("LEFT JOIN sysuser billinguser ON billinguser.sysuserid = rq.u_billing_user  ")
						.append("LEFT JOIN department billinguserdpt ON billinguserdpt.departmentid = billinguser.u_site  ")
						.append("LEFT JOIN sdiaddress rqster_contact JOIN address rqster_address ON rqster_address.addressid = rqster_contact.addressid AND rqster_address.addresstype = rqster_contact.addresstype AND rqster_address.addresstype <> 'Support' ON rqster_contact.keyid1 = rq.u_requester_contact AND rqster_contact.sdcid = 'User' ")
						.append("LEFT JOIN department rqster_cbu ON rqster_cbu.departmentid = rq.u_requester_cbu  ")
						.append("LEFT JOIN sysuser rqster_user ON rqster_user.sysuserid = rqster_cbu.u_contact  ")
						.append("LEFT JOIN sdiaddress rqster_cbu_sdiaddr JOIN address rqster_cbu_addr ON rqster_cbu_addr.addressid = rqster_cbu_sdiaddr.addressid AND rqster_cbu_addr.addresstype = rqster_cbu_sdiaddr.addresstype AND rqster_cbu_addr.addresstype <> 'Support' ON rqster_cbu_sdiaddr.sdcid = 'Department' AND rqster_cbu_sdiaddr.keyid1 = rq.u_requester_cbu   ")
						.append("LEFT JOIN department labo ON labo.departmentid = wo.laboratoryid  ")
						.append("LEFT JOIN sdiaddress labo_sdiaddr JOIN address labo_addr ON labo_addr.addressid = labo_sdiaddr.addressid AND labo_addr.addresstype = labo_sdiaddr.addresstype and labo_addr.addresstype <> 'Support' ON labo_sdiaddr.sdcid = 'Department' AND labo_sdiaddr.keyid1 = labo.departmentid ")
						.append("LEFT JOIN refvalue labo_cntry ON labo_cntry.reftypeid = 'Country' AND labo_cntry.refvalueid = labo_addr.country ")
						.append("LEFT JOIN sdiaddress billdpt_sdiaddr JOIN address billdpt_addr ON billdpt_addr.addressid = billdpt_sdiaddr.addressid AND billdpt_addr.addresstype = billdpt_sdiaddr.addresstype and billdpt_addr.addresstype <> 'Support' ON billdpt_sdiaddr.sdcid = 'Department' AND billdpt_sdiaddr.keyid1 = billinguserdpt.departmentid  ")
						.append("LEFT JOIN refvalue billdpt_cntry ON billdpt_cntry.reftypeid = 'Country' AND billdpt_cntry.refvalueid = billdpt_addr.country ")
						.append("LEFT JOIN refvalue report_contact_cntry ON report_contact_cntry.reftypeid = 'Country' AND report_contact_cntry.refvalueid = rqster_address.country ")
						.append("WHERE wo.u_workorderid IN ('")
						.append(sWOId.replaceAll(";", "','")).append("') ")
						.append("ORDER BY wo.u_workorderid ").toString());

		Logger.logDebug("PreviewWO",
				"Information relative to work order : ");
		Logger.logDebug("PreviewWO", dsTemp);

		info("Procedure PreviewWO.getWOInfo END");
		return dsTemp;

	}

	/**
	 * Build excel workbook for a given work order id.
	 * 
	 * @param sWOId
	 *            The workorder code to build file for.
	 * @param sbFileName
	 *            The output file name.
	 * @param dsWOInfo
	 *            WorkOrder level informations.
	 * @param dsCurrentDataItem
	 *            Informations about Dataq
	 * @throws Exception
	 *             When exception occured.
	 */
	private String createExcelWorkBook(String sWOId, StringBuilder sbFileName,
			DataSet dsWOInfo, DataSet dsCurrentDataItem) throws Exception {
		info("Procedure PreviewWO.createExcelFile START");

		HSSFWorkbook wb = new HSSFWorkbook();

		initWorkBookVariables(wb);

		maintSheet = wb.createSheet(sXLMainSheetName);
		detailSheet = wb.createSheet(sXLDetailSheetName);

		// Static positionned value treatment in main sheet
		setSheetsCommonValue(maintSheet, dsWOInfo);
		setStaticValuesInMainSheet(dsWOInfo);

		// Static positionned value treatment in detail sheet
		setSheetsCommonValue(detailSheet, dsWOInfo);
		setStaticValuesInDetailSheet(detailSheet, dsWOInfo);

		// Dynamic positionned field treatment
		setSampleLevelInformation(dsCurrentDataItem);
		setAnalysisLevelInformation(dsCurrentDataItem);

		formatSheets(maintSheet);
		formatSheets(detailSheet);

		// create XLS
		OutputStream outputXLS = null;
		StringBuilder xlsFilePath = new StringBuilder(sOutputDir)
				.append(File.separator).append(sbFileName).append(".xls");
		try {
			outputXLS = new FileOutputStream(xlsFilePath.toString());

			wb.write(outputXLS);
			info("File ", xlsFilePath, " created.");
		} finally {
			if (outputXLS != null)
				outputXLS.close();
		}
		info("Procedure PreviewWO.createExcelFile END");
		return xlsFilePath.toString();
	}

	/**
	 * Format a sheet.
	 * 
	 * @param sheet
	 *            The sheet to format.
	 */
	private void formatSheets(HSSFSheet sheet) {
		info("Procedure PreviewWO.formatSheets START");

		for (int i = 0; i < sheet.getRow(18).getLastCellNum() + 1; i++)
			sheet.autoSizeColumn((short) i);

		sheet.setZoom(7, 10);

		info("Procedure PreviewWO.formatSheets END");
	}

	/**
	 * Order and write workitem and analysis lines to the sheets.
	 * 
	 * @param dsCurrentDataItem
	 *            DataSet containing dataitem informations.
	 * @throws SapphireException
	 */
	@SuppressWarnings("unchecked")
	private void setAnalysisLevelInformation(DataSet dsCurrentDataItem)
			throws SapphireException {
		info("Procedure PreviewWO.setAnalysisLevelInformation START");

		dsCurrentDataItem
				.sort("workitemid A, workiteminstance A, paramlistid A, paramlistversionid A, variantid A, dataset A, paramid A, paramtype A, replicate A");

		ArrayList<DataSet> dsGroupedByWI = dsCurrentDataItem
				.getGroupedDataSets("workitemid,workiteminstance");// ,workiteminstance,paramlistid,paramlistversionid,variantid,dataset

		DataSet dsEmptyWorkItem = null;

		int[] iTabNumRows;
		if (this.belongToSWW5002)
			iTabNumRows = new int[] { 32, 23 };
		else
			iTabNumRows = new int[] { 32, 35 };

		hmPriceBySample = new HashMap<String, Float>();
		Set<String> key = hmSampleColumn.keySet();
		hmPriceBySample.put("WorkOrder", 0f);
		for (String sampleid : key) {
			hmPriceBySample.put(sampleid, 0f);
		}

		for (DataSet dsCurrentWI : dsGroupedByWI) {
			if (dsCurrentWI.getValue(0, "workitemid", "").length() == 0) {
				dsEmptyWorkItem = dsCurrentWI;
				continue;
			} else {
				treatWorkItem(dsCurrentWI, iTabNumRows);
			}
		}

		if (dsEmptyWorkItem != null)
			treatWorkItem(dsEmptyWorkItem, iTabNumRows);// Analysis without
														// workitem must appear
														// in last.

		// Hash map containing total prices for each sample is completely filled
		// here! ===>> hmPriceBySample

		setTotalPrice(iTabNumRows[0]);

		setNotesValue(dsCurrentDataItem, iTabNumRows);

		info("Procedure PreviewWO.setAnalysisLevelInformation END");
	}

	/**
	 * Treat lines dealing with prices (workorder and sample level)
	 * 
	 * @param iLastAnalysisRow
	 *            Last row where write.
	 * @throws SapphireException
	 */
	private void setTotalPrice(int iLastAnalysisRow) throws SapphireException {
		info("Procedure PreviewWO.setTotalPrice START");

		Set<String> sKeySet = hmSampleColumn.keySet();
		// For each sample of the sheet, verify if the current analysis,
		// parameter, ... is linked to this sample. Set value 'X' in the cell if
		// it's the case.
		for (String sSampleId : sKeySet) {
			float fCurrentSampleCost = hmPriceBySample.get(sSampleId);
			hmPriceBySample.put("WorkOrder", hmPriceBySample.get("WorkOrder")
					+ fCurrentSampleCost);
			/*
			 * if(belongToSWW5002 && sheet == this.detailSheet)
			 * setCellValue(maintSheet, hmSampleColumn.get(sSampleId),
			 * iLastAnalysisRow, dec.format(hmPriceBySample.get(sSampleId)),
			 * resultCellStyle); else
			 */
			setCellValue(maintSheet, hmSampleColumn.get(sSampleId),
					iLastAnalysisRow,
					dec.format(hmPriceBySample.get(sSampleId)), resultCellStyle);

		}

		setCellValue(maintSheet, 'K', iLastAnalysisRow, "Cost (EUR)",
				titleStyle);

		setCellValue(maintSheet, 'L', iLastAnalysisRow,
				dec.format(hmPriceBySample.get("WorkOrder")), titleStyle);

		info("Procedure PreviewWO.setTotalPrice END");
	}

	/**
	 * Write workorder.notes values.
	 * 
	 * @param dsCurrentDataItem
	 *            DataSet containing workorder.notes fields.
	 * @param iTabNumRows
	 *            Array containing last rows containign analysis results.
	 * @throws SapphireException
	 */
	private void setNotesValue(DataSet dsCurrentDataItem, int[] iTabNumRows)
			throws SapphireException {
		info("Procedure PreviewWO.setNotesValue START");

		// Notes in main sheet
		int iLineNotesMainSheet = iTabNumRows[0] + 2;
		setCellValue(maintSheet, 'B', iLineNotesMainSheet, "Notes", titleStyle);
		setCellValue(maintSheet, 'C', iLineNotesMainSheet,
				dsCurrentDataItem.getValue(0, "wo_notes"), null);

		// Notes in detail sheet
		iLineNotesMainSheet = iTabNumRows[1] + 1;
		setCellValue(detailSheet, 'B', iLineNotesMainSheet,
				"Work Order Lab comments", titleStyle);
		setCellValue(detailSheet, 'C', iLineNotesMainSheet,
				dsCurrentDataItem.getValue(0, "wo_notes"), null);

		info("Procedure PreviewWO.setNotesValue END");
	}

	/**
	 * Writes dataitems data into the 2 sheets. Anaysis with empty workitems
	 * must be write in last. Prices must appear only on the first line of
	 * workitem (or analysis if no workitem).
	 * 
	 * @param dsCurrentWI
	 *            DataSet containing dataitem informations.
	 * @param iTabNumRow
	 * @throws SapphireException
	 */
	@SuppressWarnings("unchecked")
	private void treatWorkItem(DataSet dsCurrentWI, int[] iTabNumRow)
			throws SapphireException {
		info("Procedure PreviewWO.treatWorkItem START");

		String sWIId = dsCurrentWI.getValue(0, "workitemid", "");
		String sWIInstance = dsCurrentWI.getValue(0, "workiteminstance", "");

		dsCurrentWI
				.sort("paramlistid A, paramlistversionid A, variantid A, dataset A, paramid A, paramtype A, replicate A");

		info("Definition of workitem ", sWIId, ", instance ", sWIInstance,
				" : ", dsCurrentWI);

		boolean bSetWIPrice = false, bSetPLPRice = false;
		boolean bWIAlreadySet = false;
		ArrayList<DataSet> alGroupedByAnalysis = dsCurrentWI
				.getGroupedDataSets("paramlistid,paramlistversionid,variantid,dataset");

		String sPrice = "";

		if (sWIId.length() > 0) {
			sPrice = dsCurrentWI.getValue(0, "price_workitem", "0");
			bSetWIPrice = true;
		}

		for (DataSet dsCurrentAnalysis : alGroupedByAnalysis) {

			String sPLId = dsCurrentAnalysis.getValue(0, "paramlistid", "");
			String sPLVersion = dsCurrentAnalysis.getValue(0,
					"paramlistversionid", "");
			String sVariant = dsCurrentAnalysis.getValue(0, "variantid", "");
			String sInstance = dsCurrentAnalysis.getValue(0, "dataset", "");

			dsCurrentAnalysis.sort("paramid A, paramtype A, replicate A");

			info("Definition of analysis : ", sPLId, " v", sPLVersion, '|',
					sVariant, '|', sInstance, " : ", dsCurrentAnalysis);

			ArrayList<DataSet> alGroupedByParamter = dsCurrentAnalysis
					.getGroupedDataSets("paramid,paramtype,replicate");

			boolean bAnalysisAlreadySet = false;

			if (sWIId.length() == 0) {
				sPrice = dsCurrentAnalysis.getValue(0, "price", "0");
				bSetPLPRice = true;
			}

			for (DataSet dsCurrentDS : alGroupedByParamter) {

				// Main sheet
				char cStartCol = 'B';

				String sParam = dsCurrentDS.getValue(0, "paramid", "");
				String sParamType = dsCurrentDS.getValue(0, "paramtype", "");
				String sReplicate = dsCurrentDS.getValue(0, "replicate", "");
				String sCasNR = dsCurrentDS.getValue(0, "cas_nr", "");
				String sUnit = dsCurrentDS.getValue(0, "displayunits", "");
				String sLoopPrice = "";
				String loq = dsCurrentDS.getValue(0, "loq", "");

				// Write price only on the first line where workitem or analysis
				// (if workitem is empty) appears
				if (bSetPLPRice || bSetWIPrice) {
					sLoopPrice = sPrice;
					bSetPLPRice = false;
					bSetWIPrice = false;

					sPrice = sPrice.replaceAll(",", ".");
					info("Price : ", sPrice, " price parsed : ",
							Float.parseFloat(sPrice),
							", price in big decimal : ",
							new BigDecimal(Float.parseFloat(sPrice)));
					float fCurrentPrice = Float.parseFloat(sPrice);
					setCrossForSample(maintSheet, dsCurrentDS, iTabNumRow[0],
							true, fCurrentPrice);
				} else
					setCrossForSample(maintSheet, dsCurrentDS, iTabNumRow[0],
							false, 0);

				// Don't repeat same workitemid/instance on multiple lines.
				// Write analysis id instead of workitem id if there is no
				// workitem (only on 1st row)
				if (!bWIAlreadySet || sWIId.length() == 0
						&& !bAnalysisAlreadySet) {
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], sWIId.length() != 0 ? sWIId : sPLId,
							arrayCellStyle);
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], sWIId.length() != 0 ? sWIInstance
									: "", arrayCellStyle);
				} else {
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], "", arrayCellStyle);
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], "", arrayCellStyle);
				}
				// Don't repeat same paramlistid, version, variant, dataset on
				// multiple lines
				if (!bAnalysisAlreadySet) {
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], sPLId, arrayCellStyle);
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], sPLVersion, numberCellStyle);
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], sInstance, numberCellStyle);
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], sVariant, arrayCellStyle);
				} else {
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], "", arrayCellStyle);
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], "", numberCellStyle);
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], "", numberCellStyle);
					setCellValue(maintSheet, (char) (cStartCol++),
							iTabNumRow[0], "", arrayCellStyle);
				}
				setCellValue(maintSheet, (char) (cStartCol++), iTabNumRow[0],
						sParam, arrayCellStyle);
				setCellValue(maintSheet, (char) (cStartCol++), iTabNumRow[0],
						sParamType, arrayCellStyle);
				setCellValue(maintSheet, (char) (cStartCol++), iTabNumRow[0],
						sReplicate, numberCellStyle);
				setCellValue(maintSheet, (char) (cStartCol++), iTabNumRow[0],
						sCasNR, arrayCellStyle);
				setCellValue(maintSheet, (char) (cStartCol++), iTabNumRow[0],
						sLoopPrice, arrayCellStyle);

				// Detail sheet
				cStartCol = 'B';

				if (this.belongToSWW5002) {

					if (!bAnalysisAlreadySet) {
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1] - aqualabOffsetOnDetail, sPLId,
								arrayCellStyle);
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1] - aqualabOffsetOnDetail,
								sVariant, arrayCellStyle);
					} else {
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1] - aqualabOffsetOnDetail, "",
								arrayCellStyle);
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1] - aqualabOffsetOnDetail, "",
								arrayCellStyle);
					}
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1] - aqualabOffsetOnDetail, sParam,
							arrayCellStyle);
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1] - aqualabOffsetOnDetail, sCasNR,
							arrayCellStyle);
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1] - aqualabOffsetOnDetail, loq,
							arrayCellStyle);
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1] - aqualabOffsetOnDetail, "",
							arrayCellStyle);// cofrac
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1] - aqualabOffsetOnDetail, "",
							arrayCellStyle);// start testing date
					// setCellValue(detailSheet, (char)(cStartCol++),
					// iTabNumRow[1] - aqualabOffsetOnDetail, sUnit,
					// arrayCellStyle);
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1] - aqualabOffsetOnDetail, "",
							arrayCellStyle);// Mantis : 15681
					setCellStyleForSampleResult(detailSheet, dsCurrentDS,
							iTabNumRow[1] - aqualabOffsetOnDetail);

				} else {

					if (!bWIAlreadySet || sWIId.length() == 0
							&& !bAnalysisAlreadySet) {
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], sWIId.length() != 0 ? sWIId
										: sPLId, arrayCellStyle);
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1],
								sWIId.length() != 0 ? sWIInstance : "",
								arrayCellStyle);
					} else {
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], "", arrayCellStyle);
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], "", arrayCellStyle);
					}

					if (!bAnalysisAlreadySet) {
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], sPLId, arrayCellStyle);
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], sPLVersion, numberCellStyle);
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], sInstance, numberCellStyle);
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], sVariant, arrayCellStyle);
					} else {
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], "", arrayCellStyle);
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], "", numberCellStyle);
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], "", numberCellStyle);
						setCellValue(detailSheet, (char) (cStartCol++),
								iTabNumRow[1], "", arrayCellStyle);
					}
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1], sParam, arrayCellStyle);
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1], sParamType, arrayCellStyle);
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1], sReplicate, numberCellStyle);
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1], sCasNR, arrayCellStyle);
					// setCellValue(detailSheet, (char)(cStartCol++),
					// iTabNumRow[1], sUnit, arrayCellStyle);
					setCellValue(detailSheet, (char) (cStartCol++),
							iTabNumRow[1], "", arrayCellStyle);// Mantis : 15681

					setCellStyleForSampleResult(detailSheet, dsCurrentDS,
							iTabNumRow[1]);
				}

				bWIAlreadySet = true;
				bAnalysisAlreadySet = true;

				iTabNumRow[0]++;
				iTabNumRow[1]++;
			}

		}

		info("Procedure PreviewWO.treatWorkItem END");
	}

	/**
	 * Check which sample is assigned to analysis (parameter level) in
	 * dsCurrentDS. If the sample is found in the dataset, an 'X' charater is
	 * print in the sheet. For each Sample a instance hashmap is populated with
	 * the total price if it must be considered (first row of an analysis or
	 * workitem).
	 * 
	 * @param sheet
	 *            The sheet to write to.
	 * @param dsCurrentDS
	 *            DataSet containing dataitems information.
	 * @param iRowToWrite
	 *            Row number to write.
	 * @param bConsiderPrice
	 *            If price must be considered.
	 * @param fPrice
	 *            Price to consider (Analysis or WorkItem)
	 * @throws SapphireException
	 */
	private void setCrossForSample(HSSFSheet sheet, DataSet dsCurrentDS,
			Integer iRowToWrite, boolean bConsiderPrice, float fPrice)
			throws SapphireException {
		info("Procedure PreviewWO.setCrossForSample START");

		Set<String> sKeySet = hmSampleColumn.keySet();
		// For each sample of the sheet, verify if the current analysis,
		// parameter, ... is linked to this sample. Set value 'X' in the cell if
		// it's the case.
		for (String sSampleId : sKeySet) {

			String sValue = "";
			if (dsCurrentDS.findRow(new StringBuilder("sampleid=").append(
					sSampleId).toString()) > -1) {
				info("Sample ", sSampleId, " found in dataset ", dsCurrentDS);
				// if(bConsiderPrice) { Mantis: 15682
				sValue = "X";
				hmPriceBySample.put(sSampleId, hmPriceBySample.get(sSampleId)
						+ fPrice);
				// }
			}
			if (belongToSWW5002 && sheet == this.detailSheet)
				setCellValue(sheet, hmSampleColumn.get(sSampleId)
						- aqualabOffsetOnDetail, iRowToWrite, sValue,
						resultCellStyle);
			else
				setCellValue(sheet, hmSampleColumn.get(sSampleId), iRowToWrite,
						sValue, resultCellStyle);
		}

		info("Procedure PreviewWO.setCrossForSample END");
	}

	/**
	 * Set cell style and empty value for each sample on a given row.
	 * 
	 * @param sheet
	 *            The sheet to write to.
	 * @param dsCurrentDS
	 *            DataSet containing dataitems information.
	 * @param iRowToWrite
	 *            Row number to write.
	 * @throws SapphireException
	 */
	private void setCellStyleForSampleResult(HSSFSheet sheet,
			DataSet dsCurrentDS, Integer iRowToWrite) throws SapphireException {
		info("Procedure PreviewWO.setCellStyleForSampleResult START");

		Set<String> sKeySet = hmSampleColumn.keySet();
		for (String sSampleId : sKeySet) {
			if (sheet == detailSheet && belongToSWW5002)
				setCellValue(sheet, hmSampleColumn.get(sSampleId)
						- aqualabOffsetOnDetail, iRowToWrite, "",
						resultCellStyle);
			else
				setCellValue(sheet, hmSampleColumn.get(sSampleId), iRowToWrite,
						"", resultCellStyle);
		}

		info("Procedure PreviewWO.setCellStyleForSampleResult END");
	}

	/**
	 * Set Sample level information in main sheet.
	 * 
	 * @param maintSheet
	 *            Sheet containing work order main informations.
	 * @param dsCurrentDataItem
	 *            DataSet containing main informations about analysis.
	 * @throws SapphireException
	 */
	private void setSampleLevelInformation(DataSet dsCurrentDataItem)
			throws SapphireException {
		info("Procedure PreviewWO.setSampleLevelInformation START");

		int iStartColumn;

		// char cStartColumn = 'M';
		iStartColumn = 12;

		hmSampleColumn = new HashMap<String, Integer>();

		for (String sCurrentSample : hsSampleList) {

			int iRowNum = dsCurrentDataItem.findRow(new StringBuilder(
					"sampleid=").append(sCurrentSample).toString());

			String sLabReference = dsCurrentDataItem.getValue(iRowNum,
					"number_client", "");
			String sSampleDesc = dsCurrentDataItem.getValue(iRowNum,
					"sampledesc", "");
			String sSampleType = dsCurrentDataItem.getValue(iRowNum,
					"sampletypeid", ""); // Added by IK 28/09/2012 Ticket FR2925
			String sBatchId = dsCurrentDataItem
					.getValue(iRowNum, "batchid", "");

			String sProdDesc = "";
			if (!dsCurrentDataItem.getString(iRowNum, "productid", "").equals(
					""))
				sProdDesc = dsCurrentDataItem.getString(iRowNum, "productdesc",
						"");
			else
				sProdDesc = dsCurrentDataItem.getString(iRowNum,
						"productdesc2", "");

			String sERPCode = "";
			if (!dsCurrentDataItem.getString(iRowNum, "productid", "").equals(
					""))
				sERPCode = dsCurrentDataItem.getValue(iRowNum, "u_erpnumber",
						"");
			else
				sERPCode = dsCurrentDataItem.getValue(iRowNum, "u_erpnumber2",
						"");

			String sProdType = "";
			if (!dsCurrentDataItem.getString(iRowNum, "productid", "").equals(
					""))
				sProdType = dsCurrentDataItem.getValue(iRowNum, "product_type",
						"");
			else
				sProdType = dsCurrentDataItem.getValue(iRowNum,
						"product_type2", "");

			String sConsumerGroup = "";
			if (!dsCurrentDataItem.getString(iRowNum, "productid", "").equals(
					""))
				sConsumerGroup = dsCurrentDataItem.getValue(iRowNum,
						"consumer_group", "");
			else
				sConsumerGroup = dsCurrentDataItem.getValue(iRowNum,
						"consumer_group2", "");

			String sFamilyGroup = "";
			if (!dsCurrentDataItem.getString(iRowNum, "productid", "").equals(
					""))
				sFamilyGroup = dsCurrentDataItem.getValue(iRowNum,
						"family_group", "");
			else
				sFamilyGroup = dsCurrentDataItem.getValue(iRowNum,
						"family_group2", "");

			String sMaterialGroup = "";
			if (!dsCurrentDataItem.getString(iRowNum, "productid", "").equals(
					""))
				sMaterialGroup = dsCurrentDataItem.getValue(iRowNum,
						"material_group", "");
			else
				sMaterialGroup = dsCurrentDataItem.getValue(iRowNum,
						"material_group2", "");

			String sSubFamily = "";
			if (!dsCurrentDataItem.getString(iRowNum, "productid", "").equals(
					""))
				sSubFamily = dsCurrentDataItem.getValue(iRowNum,
						"sub_family_group", "");
			else
				sSubFamily = dsCurrentDataItem.getValue(iRowNum,
						"sub_family_group2", "");

			Calendar cRequestDueDate = dsCurrentDataItem.getCalendar(iRowNum,
					"requester_duedt");
			String sRequestDueDate = "";
			if (cRequestDueDate != null)
				sRequestDueDate = dfCellDate.format(cRequestDueDate.getTime());

			Calendar cRequestDate = dsCurrentDataItem.getCalendar(iRowNum,
					"expected_start_dt");
			String sRequestedDate = "";
			if (cRequestDate != null)
				sRequestedDate = dfCellDate.format(cRequestDate.getTime());

			Calendar cReceptionDate = dsCurrentDataItem.getCalendar(iRowNum,
					"receiveddt");
			String sReceptionDate = "";
			if (cReceptionDate != null)
				sReceptionDate = dfCellDate.format(cReceptionDate.getTime());

			Calendar cReveiwedDate = dsCurrentDataItem.getCalendar(iRowNum,
					"revieweddt");
			String sReveiwedDate = "";
			if (cReveiwedDate != null)
				sReveiwedDate = dfCellDate.format(cReveiwedDate.getTime());

			Calendar cAnalysisStartingDate = dsCurrentDataItem.getCalendar(
					iRowNum, "start_testing_dt");
			String sAnalysisStartingDate = "";
			if (cAnalysisStartingDate != null)
				sAnalysisStartingDate = dfCellDate.format(cAnalysisStartingDate
						.getTime());

			Calendar cExtLabReceivedDt = dsCurrentDataItem.getCalendar(iRowNum,
					"u_extlab_receivedt");
			String sExtLabReceivedDt = "";
			if (cExtLabReceivedDt != null)
				sExtLabReceivedDt = dfCellDate.format(cExtLabReceivedDt
						.getTime());

			int cCurrentColumn = iStartColumn++;

			hmSampleColumn.put(sCurrentSample, cCurrentColumn);

			// Main sheet
			int iStartRow = 18;

			setCellValue(maintSheet, cCurrentColumn, iStartRow++,
					sCurrentSample, arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sSampleDesc,
					arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sSampleType,
					arrayCellStyle); // Added by IK 28/09/2012 Ticket FR2925
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, "",
					arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sBatchId,
					arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sProdDesc,
					arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sERPCode,
					arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sProdType,
					arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++,
					sConsumerGroup, arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sFamilyGroup,
					arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++,
					sMaterialGroup, arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sSubFamily,
					arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++,
					sRequestDueDate, arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++,
					sRequestedDate, arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, "",
					hashedBackgroundStyle);

			// Detail sheet
			iStartRow = 18;

			if (belongToSWW5002) {
				cCurrentColumn -= aqualabOffsetOnDetail;
				setCellValue(detailSheet, cCurrentColumn, iStartRow++
						- aqualabOffsetOnDetail, sExtLabReceivedDt,
						arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++
						- aqualabOffsetOnDetail, sLabReference, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++
						- aqualabOffsetOnDetail, sCurrentSample, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++
						- aqualabOffsetOnDetail, sReceptionDate, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++
						- aqualabOffsetOnDetail, "", hashedBackgroundStyle);
			} else {
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sLabReference, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sCurrentSample, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sSampleDesc, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, "",
						arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sBatchId, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sProdDesc, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sERPCode, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sProdType, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sConsumerGroup, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sFamilyGroup, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sMaterialGroup, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sSubFamily, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sRequestedDate, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sReceptionDate, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++,
						sReveiwedDate, arrayCellStyle);
				// setCellValue(detailSheet, cCurrentColumn, iStartRow++,
				// sAnalysisStartingDate, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, "",
						arrayCellStyle);// Mantis : 15681
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, "",
						hashedBackgroundStyle);
			}

		}

		info("Mapping sample/column, for main sheet or detail sheet and aqualab template : ",
				hmSampleColumn);
		info("Procedure PreviewWO.setSampleLevelInformation END");
	}

	/**
	 * Set value in cells of sheet titled 'External Work Order Detail'
	 * 
	 * @param sheet1
	 *            The sheet titled 'External Work Order Detail'
	 * @param dsCurrentDataItem
	 *            DataSet containing detail level information (analysis results,
	 *            parameter details, ...)
	 * @throws SapphireException
	 *             If exceptions occurs.
	 */
	private void setStaticValuesInDetailSheet(HSSFSheet sheet1,
			DataSet dsCurrentDataItem) throws SapphireException {
		info("Procedure PreviewWO.setStaticValuesInDetailSheet START");

		char cCurrentCol;
		int iCurrentRow;

		if (this.belongToSWW5002) {
			cCurrentCol = 'I';
			iCurrentRow = 18 - aqualabOffsetOnDetail;
		} else {
			cCurrentCol = 'L';
			iCurrentRow = 18;
		}

		if (this.belongToSWW5002)
			setCellValue(sheet1, cCurrentCol, iCurrentRow++,
					"Reception Date in External Lab", titleStyle);

		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Lab Ref.", titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sample Id",
				titleStyle);

		if (!this.belongToSWW5002) {
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sample Desc.",
					titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Master Sample",
					titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Batch num.",
					titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product Desc.",
					titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++,
					"Product ERP Code", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product Type",
					titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Consumer Group",
					titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Family Group",
					titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Material Group",
					titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++,
					"Sub-Family Group", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++,
					"Expected starting date (yyyy-mm-dd)", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++,
					"Received date (yyyy-mm-dd)", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++,
					"Reviewed date (yyyy-mm-dd)", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++,
					"Start testing Date (yyyy-mm-dd)", titleStyle);
		} else {
			setCellValue(sheet1, cCurrentCol, iCurrentRow++,
					"Reception date (yyyy-mm-dd)", titleStyle);
		}

		cCurrentCol = 'B';
		// iCurrentRow = 34;

		if (!this.belongToSWW5002) {
			setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow,
					"Analysis group / Analysis", titleStyle);
			setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow,
					"Instance", titleStyle);
		}

		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Analysis",
				titleStyle);

		if (!this.belongToSWW5002) {
			setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow,
					"Version", titleStyle);
			setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow,
					"Dataset", titleStyle);
		}
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Method",
				titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Parameter",
				titleStyle);

		if (!this.belongToSWW5002) {
			setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow,
					"Parameter type", titleStyle);
			setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow,
					"Replicate", titleStyle);
		}
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Cas N°",
				titleStyle);

		if (this.belongToSWW5002) {
			setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "LOQ",
					titleStyle);
			setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow,
					"17025 Accreditation", titleStyle);
			setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow,
					"Start Testing Date", titleStyle);
		}

		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Units",
				titleStyle);

		info("Procedure PreviewWO.setStaticValuesInDetailSheet END");
	}

	/**
	 * Set value in cells of sheet titled 'External Work Order Main'
	 * 
	 * @param dsWOInfo
	 *            DataSet containing work order level information (address,
	 *            contacts, notes, ...)
	 * @throws SapphireException
	 *             If exceptions occurs.
	 */
	private void setStaticValuesInMainSheet(DataSet dsWOInfo)
			throws SapphireException {
		info("Procedure PreviewWO.setStaticValuesInMainSheet START");

		char cCurrentCol = 'B';
		int iCurrentRow = 19;

		HSSFSheet sheet1 = maintSheet;

		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Person To Contact",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "rqster_cbu_contact", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, new StringBuilder(
				"Phone: ").append(dsWOInfo.getValue(0, "rqster_cbu_phone", ""))
				.toString(), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, new StringBuilder(
				"Fax: ").append(dsWOInfo.getValue(0, "rqster_cbu_fax", ""))
				.toString(), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "rqster_cbu_mail", ""), null);

		// Report Address
		cCurrentCol = 'D';
		iCurrentRow = 0;

		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Report Address",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "requester_contact", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "report_contact_address1", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "report_contact_address2", ""), null);
		setCellValue(
				sheet1,
				cCurrentCol,
				iCurrentRow++,
				new StringBuilder(dsWOInfo.getValue(0,
						"report_contact_postal_code", ""))
						.append(", ")
						.append(dsWOInfo.getValue(0, "report_contact_city", ""))
						.toString(), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "report_contact_country", ""), null);

		// Billing Address
		cCurrentCol = 'F';
		iCurrentRow = 0;

		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Billing Address",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "billing_dpt_desc2", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "billing_address1", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "billing_address2", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, new StringBuilder(
				dsWOInfo.getValue(0, "billing_postal_code", "")).append(", ")
				.append(dsWOInfo.getValue(0, "billing_city", "")).toString(),
				null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "billing_country", ""), null);

		cCurrentCol = 'L';
		iCurrentRow = 18;

		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sample Id",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sample Desc.",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sample Type",
				titleStyle); // Added by IK 28/09/2012 Ticket FR2925
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Master Sample",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Batch num.",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product Desc.",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product ERP Code",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product Type",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Consumer Group",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Family Group",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Material Group",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sub-Family Group",
				titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				"Requester due date (yyyy-mm-dd)", titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++,
				"Expected starting date (yyyy-mm-dd)", titleStyle);

		cCurrentCol = 'B';
		iCurrentRow = 31;

		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow,
				"Analysis group / Analysis", titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Instance",
				titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Analysis",
				titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Version",
				titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Dataset",
				titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Method",
				titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Parameter",
				titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow,
				"Parameter type", titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Replicate",
				titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Cas N°",
				titleStyle);
		setCellValue(sheet1, (char) (cCurrentCol++), iCurrentRow, "Cost (EUR)",
				titleStyle);

		info("Procedure PreviewWO.setStaticValuesInMainSheet END");
	}

	/**
	 * Set value for cells common to sheets titled 'External Work Order Main'
	 * and 'External Work Order Detail'.
	 * 
	 * @param sheet
	 *            The sheet where values must be set.
	 * @param dsWOInfo
	 *            DataSet containing values to set.
	 * @throws SapphireException
	 *             If exceptions occur.
	 */
	private void setSheetsCommonValue(HSSFSheet sheet, DataSet dsWOInfo)
			throws SapphireException {
		info("Procedure PreviewWO.setSheetsCommonValue START");

		char cCurrentCol = 'B';
		int iCurrentRow = 6;

		boolean aqualabSpecificDetailSheet = sheet == detailSheet
				&& belongToSWW5002;
		boolean notAqualabSpecific = !aqualabSpecificDetailSheet;

		setCellValue(sheet, cCurrentCol, 1, "DANONE", danoneStyle);

		if (aqualabSpecificDetailSheet) {
			iCurrentRow = 5;
		} else {
			setCellValue(sheet, cCurrentCol, iCurrentRow, "Date (yyyy-mm-dd)",
					titleStyle);
			setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
					dfCellDate.format(dsWOInfo.getCalendar(0, "rq_createdt")
							.getTime()), null);
		}

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Work order number",
				titleStyle);
		setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
				dsWOInfo.getValue(0, "workorderid", ""), null);

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Request number",
				titleStyle);
		setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
				dsWOInfo.getValue(0, "requestid", ""), null);

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Created by",
				titleStyle);
		setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
				dsWOInfo.getValue(0, "request_creator", ""), null);

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Requester contact",
				titleStyle);
		setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
				dsWOInfo.getValue(0, "requester_contact", ""), null);

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Billing User",
				titleStyle);
		setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
				dsWOInfo.getValue(0, "billing_user", ""), null);

		if (notAqualabSpecific) {
			setCellValue(sheet, cCurrentCol, ++iCurrentRow,
					"Billing User Site", titleStyle);
			setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
					dsWOInfo.getValue(0, "billing_dpt_desc", ""), null);

			setCellValue(sheet, cCurrentCol, ++iCurrentRow, "VAT Number",
					titleStyle);
			setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
					dsWOInfo.getValue(0, "vat_number", ""), null);

			setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Billing Code",
					titleStyle);
			setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
					dsWOInfo.getValue(0, "billing_code", ""), null);

			setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Purchase Order",
					titleStyle);
			setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
					dsWOInfo.getValue(0, "purchase_order", ""), null);
		}

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Fax Number",
				titleStyle);
		setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
				dsWOInfo.getValue(0, "requester_fax", ""), null);

		if (notAqualabSpecific) {
			setCellValue(sheet, cCurrentCol, ++iCurrentRow, "E-mail",
					titleStyle);
			setCellValue(sheet, (char) (cCurrentCol + 1), iCurrentRow,
					dsWOInfo.getValue(0, "requester_email", ""), null);
		}

		cCurrentCol = 'E';
		iCurrentRow = 0;
		setCellValue(sheet, cCurrentCol, iCurrentRow++, "Lab Address",
				titleStyle);
		setCellValue(sheet, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "labo_desc", ""), null);
		setCellValue(sheet, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "labo_address1", ""), null);
		setCellValue(sheet, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "labo_address2", ""), null);
		setCellValue(sheet, cCurrentCol, iCurrentRow++, new StringBuilder(
				dsWOInfo.getValue(0, "labo_postal_code", "")).append(", ")
				.append(dsWOInfo.getValue(0, "labo_city", "")).toString(), null);
		setCellValue(sheet, cCurrentCol, iCurrentRow++,
				dsWOInfo.getValue(0, "labo_country", ""), null);

		info("Procedure PreviewWO.setSheetsCommonValue END");
	}

	/**
	 * Set a value in an excel cell. If given row or cell don't exist, they are
	 * created.
	 * 
	 * @param sheet1
	 *            Sheet where set the value.
	 * @param iRowNum
	 *            Row where set the value (0 based).
	 * @param iColNum
	 *            Column where set the value (0 based).
	 * @param value
	 *            Value to set.
	 * @param cellStyle
	 *            Style to apply to cell.
	 * @return The cell for which value has been set.
	 * @throws SapphireException
	 */
	private HSSFCell setCellValue(HSSFSheet sheet1, int iColNum, int iRowNum,
			Object value, HSSFCellStyle cellStyle) throws SapphireException {

		String columnName = "";

		if (iRowNum > Integer.MAX_VALUE)
			error("Attempting to set value out of range in the excel sheet. Value for row ",
					iRowNum);
		if (iColNum > Short.MAX_VALUE)
			error("Attempting to set value out of range in the excel sheet. Value for column ",
					iColNum);

		int rowNum = iRowNum;
		short colNum = (short) (iColNum);

		int dividend = colNum + 1;
		int modulo;
		while (dividend > 0) {
			modulo = (dividend - 1) % 26;
			columnName = (char) (65 + modulo) + columnName;
			dividend = (int) ((dividend - modulo) / 26);
		}
		info("Setting value '", value, "' in ", columnName, (rowNum + 1));

		HSSFRow row = sheet1.getRow(rowNum);
		if (row == null)
			row = sheet1.createRow(rowNum);

		HSSFCell cell = row.getCell((short) (colNum));
		if (cell == null)
			cell = row.createCell(colNum);

		HSSFRichTextString rts = new HSSFRichTextString(value.toString());
		cell.setCellValue(rts);

		if (cellStyle != null)
			cell.setCellStyle(cellStyle);

		return cell;
	}

	/**
	 * Set a value in an excel cell. If given row or cell don't exist, they are
	 * created.
	 * 
	 * @param sheet1
	 *            Sheet where set the value.
	 * @param iRowNum
	 *            Row where set the value (0 based).
	 * @param cColName
	 *            Column where set the value. Must be between A and Z, in
	 *            capital letter.
	 * @param value
	 *            Value to set.
	 * @param cellStyle
	 *            Style to apply to cell.
	 * @return The cell for which value has been set.
	 * @throws SapphireException
	 */
	private HSSFCell setCellValue(HSSFSheet sheet1, char cColName, int iRowNum,
			Object value, HSSFCellStyle cellStyle) throws SapphireException {

		if (cColName < 'A' || cColName > 'Z')
			error("Value out of bound for character ", cColName);

		return setCellValue(sheet1, cColName - 65, iRowNum, value, cellStyle);

	}

	/**
	 * Init variables common to all workorders. Retrieve informations from
	 * database.
	 * 
	 * @throws SapphireException
	 */
	private void initVariables() throws SapphireException {

		Logger.logInfo("PreviewWO", "Method initVariables Start...");

		qp = getQueryProcessor();
		ap = getActionProcessor();

		dfFileNameDate = new SimpleDateFormat("yyyyMMddHHmm");
		dfCellDate = new SimpleDateFormat("yyyy-MM-dd");
		dec = new DecimalFormat(".##");

		if (connectionInfo != null) {
			dfCellDate.setTimeZone(TimeZone.getTimeZone(connectionInfo
					.getTimeZone()));
		}

		if (connectionInfo == null)
			connectionInfo = new ConnectionInfo(this.getConnectionProcessor()
					.getSapphireConnection());

		String site = connectionInfo.getDepartmentList();
		List<String> listOfSite = OpalUtil.toList(site, ";");

		if (listOfSite.contains("S-WW-5002")) {
			belongToSWW5002 = true;
		} else {
			belongToSWW5002 = false;
		}

		DataSet dsVariables = qp
				.getSqlDataSet(new StringBuilder("SELECT u_variablesid, value ")
						.append("FROM u_variables ")
						.append("WHERE u_variablesid IN ('ExportExternalLab', 'ExtLabWOFromMail') ")
						.toString());

		dsVariables.showData();

		sOutputDir = dsVariables.getValue(
				dsVariables.findRow("u_variablesid=ExportExternalLab"),
				"value", "");
		sGlobalFromMail = dsVariables.getValue(
				dsVariables.findRow("u_variablesid=ExtLabWOFromMail"), "value",
				"");

		if (sOutputDir.length() == 0) {
			throw new SapphireException(
					"Please, set variable 'ExportExternalLab'.");
		}
		if (sGlobalFromMail.length() == 0) {
			throw new SapphireException(
					"Please, set variable 'ExtLabWOFromMail'.");
		}

		info("Procedure PreviewWO.initVariables END");

	}

	/**
	 * Write messages into sapphire.log
	 * 
	 * @param Message
	 *            to write
	 */
	private void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString())
					.toString();

		Logger.logInfo("PreviewWO", msg);
	}

	/**
	 * Wrapper for throwing sapphire exception.
	 * 
	 * @param objects
	 *            Array of object. toString method is called to get message.
	 * @throws SapphireException
	 */
	private void error(Object... objects) throws SapphireException {
		StringBuilder sb = new StringBuilder(200);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				sb.append("NULL");
			else
				sb.append(objects[i].toString());
		}
		throw new SapphireException(sb.toString());
	}

	/**
	 * Write messages into sapphire.log
	 * 
	 * @param Message
	 *            to write
	 */
	private void info(Object... objects) {
		StringBuilder sb = new StringBuilder(100);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				info(objects[i]);
			else if (objects[i] instanceof DataSet)
				if (((DataSet) objects[i]).getRowCount() == 0)
					sb.append("No row returned from the DataSet.");
				else
					sb.append('\n').append(objects[i].toString());
			else
				sb.append(objects[i].toString());
		}
		info(sb.toString());
	}

	/**
	 * Init variables for an excel workbook.
	 */
	private void initWorkBookVariables(HSSFWorkbook workBook) {

		// Title cell style
		HSSFFont fontHead = workBook.createFont();
		fontHead.setColor(HSSFFont.COLOR_NORMAL);
		fontHead.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
		fontHead.setFontName("Arial");
		fontHead.setFontHeightInPoints((short) 10);
		titleStyle = workBook.createCellStyle();
		titleStyle.setFont(fontHead);
		titleStyle.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
		titleStyle.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
		titleStyle.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
		titleStyle.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
		titleStyle.setTopBorderColor(HSSFColor.BLUE.index);
		titleStyle.setLeftBorderColor(HSSFColor.BLUE.index);
		titleStyle.setRightBorderColor(HSSFColor.BLUE.index);
		titleStyle.setBottomBorderColor(HSSFColor.BLUE.index);

		// Hashed Background cell style
		hashedBackgroundStyle = workBook.createCellStyle();
		hashedBackgroundStyle.setBorderBottom(HSSFCellStyle.BORDER_MEDIUM);
		hashedBackgroundStyle.setBorderLeft(HSSFCellStyle.BORDER_MEDIUM);
		hashedBackgroundStyle.setBorderRight(HSSFCellStyle.BORDER_MEDIUM);
		hashedBackgroundStyle.setBorderTop(HSSFCellStyle.BORDER_MEDIUM);
		hashedBackgroundStyle.setTopBorderColor(HSSFColor.BLUE.index);
		hashedBackgroundStyle.setLeftBorderColor(HSSFColor.BLUE.index);
		hashedBackgroundStyle.setRightBorderColor(HSSFColor.BLUE.index);
		hashedBackgroundStyle.setBottomBorderColor(HSSFColor.BLUE.index);
		hashedBackgroundStyle.setFillPattern(HSSFCellStyle.THIN_FORWARD_DIAG);

		// Value cell style
		HSSFFont fontValue = workBook.createFont();
		fontValue.setColor(HSSFFont.COLOR_NORMAL);
		fontValue.setFontName("Arial");
		fontValue.setFontHeightInPoints((short) 10);
		valueStyle = workBook.createCellStyle();
		valueStyle.setFont(fontValue);

		// Array cell style
		arrayCellStyle = workBook.createCellStyle();
		arrayCellStyle.setFont(fontValue);
		arrayCellStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);
		arrayCellStyle.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		arrayCellStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);
		arrayCellStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
		arrayCellStyle.setTopBorderColor(HSSFColor.BLUE.index);
		arrayCellStyle.setLeftBorderColor(HSSFColor.BLUE.index);
		arrayCellStyle.setRightBorderColor(HSSFColor.BLUE.index);
		arrayCellStyle.setBottomBorderColor(HSSFColor.BLUE.index);

		// Array cell style
		numberCellStyle = workBook.createCellStyle();
		numberCellStyle.setFont(fontValue);
		numberCellStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);
		numberCellStyle.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		numberCellStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);
		numberCellStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
		numberCellStyle.setTopBorderColor(HSSFColor.BLUE.index);
		numberCellStyle.setLeftBorderColor(HSSFColor.BLUE.index);
		numberCellStyle.setRightBorderColor(HSSFColor.BLUE.index);
		numberCellStyle.setBottomBorderColor(HSSFColor.BLUE.index);
		numberCellStyle.setDataFormat(NUMBER_FORMAT);

		// Result cell style
		resultCellStyle = workBook.createCellStyle();
		resultCellStyle.setFont(fontValue);
		resultCellStyle.setBorderBottom(HSSFCellStyle.BORDER_THIN);
		resultCellStyle.setBorderLeft(HSSFCellStyle.BORDER_THIN);
		resultCellStyle.setBorderRight(HSSFCellStyle.BORDER_THIN);
		resultCellStyle.setBorderTop(HSSFCellStyle.BORDER_THIN);
		resultCellStyle.setTopBorderColor(HSSFColor.BLUE.index);
		resultCellStyle.setLeftBorderColor(HSSFColor.BLUE.index);
		resultCellStyle.setRightBorderColor(HSSFColor.BLUE.index);
		resultCellStyle.setBottomBorderColor(HSSFColor.BLUE.index);
		resultCellStyle.setAlignment(HSSFCellStyle.ALIGN_CENTER);

		// DANONE value style
		HSSFFont fontDANONE = workBook.createFont();
		fontDANONE.setColor(HSSFColor.BLUE.index);
		fontDANONE.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
		fontDANONE.setFontName("Arial");
		fontDANONE.setFontHeight((short) 12);
		fontDANONE.setFontHeightInPoints((short) 12);
		danoneStyle = workBook.createCellStyle();
		danoneStyle.setFont(fontDANONE);

		// Setting StyleDate style
		dateStyle = workBook.createCellStyle();
		HSSFDataFormat format = workBook.createDataFormat();
		dateStyle.setDataFormat(format.getFormat("yyyy-mm-dd"));

	}

}

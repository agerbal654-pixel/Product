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
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFDataFormat;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.w3c.dom.CDATASection;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.ConnectionInfo;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

import com.labvantage.opal.util.OpalUtil;

public class ExportExternalLab extends BaseAction {

	private ActionProcessor ap;

	private boolean belongToSWW5002;
	private boolean belongToSFR0070;
	private PropertyList inputpl;

	private String sOutputDir;
	private String sGlobalFromMail;
	private String totalPrice;////Mantis 23624
	private DateFormat dfFileNameDate;
	private DateFormat dfCellDate;
	private DecimalFormat dec;

	private final static int aqualabOffsetOnDetail = 3;

	//Excel style variable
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

	private LinkedHashSet<String> hsSampleList;
	private HashMap<String, Integer> hmSampleColumn;
	private HashMap<String, Float> hmPriceBySample;

	public void processAction(PropertyList properties) throws SapphireException {
		info("Action ExportExternalLab START");

		try{

			inputpl = properties;

			String sWOId = properties.getProperty("u_workorderid", "");

			String preview=properties.getProperty("preview","");

			//initVariables();

			if (preview.equals("N")){
				initVariables();
				processWO(sWOId);
			}
			else{
				initVariablesPreview();
				processWOPreview(sWOId,properties);
			}

		}
		catch(Exception e){
			Logger.logError("ExportExternalLab", new StringBuffer("ERROR! ").append(e.getMessage()));
			e.printStackTrace();
			throw new SapphireException(e);
		}

		info("Action ExportExternalLab END");
	}


	/**
	 * Main actions processing (create files, add attachments, send mails ans update workorders status)
	 * @param sWOId Semi colon separated values.
	 * @throws Exception
	 */
	private void processWO(String sWOId) throws Exception {
		info("Procedure ExportExternalLab.processWO START");

		DataSet dsWOInfo = getWOInfo(sWOId);

		DataSet dsDataItemInfo = getDataItemInfo(sWOId);
		DataSet dsSpecInfo = getSpecInfo(dsDataItemInfo); //Mantis 27667

		String [] sTabWOId = sWOId.split(";");

		ActionBlock ab = new ActionBlock();

		for(String sCurrentWO : sTabWOId){

			//Get DataSet filtered on workorder id
			HashMap<String, String> hmFilterByWO = new HashMap<String, String>();
			hmFilterByWO.put("workorderid", sCurrentWO);
			DataSet dsCurrentWOInfo = dsWOInfo.getFilteredDataSet(hmFilterByWO);

			setPurchaseOrder(dsCurrentWOInfo);

			DataSet dsCurrentDataItem = dsDataItemInfo.getFilteredDataSet(hmFilterByWO);

			Logger.logInfo("dsCurrentDataItem: ");dsCurrentDataItem.showData();

			validateData(dsCurrentWOInfo);

			info("DataSet items filtered on workorder ", sCurrentWO, " : ", dsCurrentDataItem);

			hsSampleList = extractUniqueListOfValue(dsCurrentDataItem, "sampleid");

			info("Data processing for work order ", sCurrentWO);

			//Build file name
			StringBuilder sbFileName = new StringBuilder(45);
			sbFileName.append(dfFileNameDate.format(new Date()));
			sbFileName.append("_ELW-");
			sbFileName.append(sCurrentWO);

			String sExcelFileFullPath = createExcelWorkBook(sCurrentWO, sbFileName, dsCurrentWOInfo, dsCurrentDataItem);


			String sXMLFileFullPath = createXMLFile(sbFileName, dsCurrentWOInfo, dsCurrentDataItem, dsSpecInfo);

			addAttachment(sCurrentWO, sExcelFileFullPath, ab, "xls");
			addAttachment(sCurrentWO, sXMLFileFullPath, ab, "XML");

			StringBuilder sbFile = getFilePath(sExcelFileFullPath, sXMLFileFullPath);

			Logger.logInfo("ExportExternalLab", "SendMailToLab");

			sendMailToLab(dsCurrentWOInfo, sbFile.toString(), ab);

			updateWorkOrder(sCurrentWO, ab);
		}

		if(ab.getActionCount() > 0){
			info("Processing Sapphire actions : ");
			ap.processActionBlock(ab);
		}

		info("Procedure ExportExternalLab.processWO END");
	}


	private StringBuilder getFilePath(String sExcelFileFullPath, String sXMLFileFullPath) {
		info("Method getFilePath START");

		StringBuilder sbFile =  new StringBuilder(300);

		if(belongToSWW5002){
			sbFile.append(sExcelFileFullPath);
		}
		else{
			sbFile.append(sExcelFileFullPath).append(";").append(sXMLFileFullPath);
		}


		info("Method getFilePath END");

		return sbFile;
	}

	private void processWOPreview(String sWOId, PropertyList properties) throws Exception {
		info("Procedure PreviewWO.processWO START");

		DataSet dsWOInfo = getWOInfo(sWOId);

		DataSet dsDataItemInfo = getDataItemInfo(sWOId);
		DataSet dsSpecInfo = getSpecInfo(dsDataItemInfo); // Mantis 27667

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

			SafeSQL safeSQL = new SafeSQL();
			StringBuilder sqlAttachmentnum = new StringBuilder()
					.append("SELECT max(attachmentnum) maxAN ")
					.append("FROM sdiattachment ")
					.append("WHERE sdcid = 'WorkOrder' ")
					.append("AND keyid1 = ").append(safeSQL.addVar( sWOId ));

			DataSet dsAttachmentnum = getQueryProcessor().getPreparedSqlDataSet( sqlAttachmentnum.toString(), safeSQL.getValues() );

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
	 * Get the purchase order number in following order :
	 * 0/ Request
	 * 1/ Laboratoire
	 * 2/ Site
	 * 3/ CBU
	 * @param dsCurrentWOInfo
	 */
	private void setPurchaseOrder(DataSet dsCurrentWOInfo) {
		info("Method setPurchaseOrder START");

		info(dsCurrentWOInfo);

		String sRequestPurchaseNumber = dsCurrentWOInfo.getValue(0, "purchase_order", "");

		if(sRequestPurchaseNumber.length() == 0){

			SafeSQL safeSQL = new SafeSQL();
			StringBuilder sqlPO = new StringBuilder();
			sqlPO.append(" WITH DepartmentCTE AS ");
			sqlPO.append(" ( ");
			sqlPO.append("  SELECT departmentid ");
			sqlPO.append("    , u_parent_department ");
			sqlPO.append("    , u_purchase_order ");
			sqlPO.append("    , u_level ");
			sqlPO.append("  FROM department ");
			sqlPO.append("  WHERE departmentid = ").append(safeSQL.addVar(dsCurrentWOInfo.getValue(0, "laboid", ""))).append(" ");
			sqlPO.append(" UNION ALL ");
			sqlPO.append(" SELECT d.departmentid ");
			sqlPO.append(" 	  , d.u_parent_department ");
			sqlPO.append("    , d.u_purchase_order ");
			sqlPO.append("    , d.u_level ");
			sqlPO.append(" FROM department d ");
			sqlPO.append(" INNER JOIN DepartmentCTE dcte ");
			sqlPO.append("   ON d.departmentid = dcte.u_parent_department ");
			sqlPO.append(" ) ");
			sqlPO.append("SELECT departmentid, u_parent_department, u_purchase_order ");
			sqlPO.append("FROM DepartmentCTE ");
			sqlPO.append("WHERE u_level IN ('Laboratory', 'Site', 'CBU') ");

			DataSet dsPO = getQueryProcessor().getPreparedSqlDataSet( sqlPO.toString(), safeSQL.getValues() );
			Logger.logDebug("Purchase order defined at department level : \n");
			Logger.logDebug(dsPO.toString());

			for(int i=0 ; i<dsPO.getRowCount() && sRequestPurchaseNumber.length() == 0 ; i++){
				sRequestPurchaseNumber = dsPO.getValue(i, "u_purchase_order", "");
			}

			if(sRequestPurchaseNumber.length() > 0){
				dsCurrentWOInfo.setString(-1, "purchase_order", sRequestPurchaseNumber);
				info("Setting purchase order to " + sRequestPurchaseNumber);
			}
		}

		info("Method setPurchaseOrder END");
	}


	/**
	 * Make business validation.
	 * @param dsCurrentWOInfo
	 * @throws SapphireException
	 */
	private void validateData(DataSet dsCurrentWOInfo) throws SapphireException {
		info("Procedure ExportExternalLab.validateData START");

		String sRequestStatus = dsCurrentWOInfo.getValue(0, "requeststatus", "");
		if(sRequestStatus.equals("Closed"))
			throw new SapphireException("WorkOrder linked to closed request cannot be no more sent.");

		info("Procedure ExportExternalLab.validateData END");
	}


	/**
	 * Set work order status to 'Sent to lab'.
	 * @param sCurrentWO WorkOrder Id.
	 * @param ab ActionBlock for adding action.
	 * @throws ActionException
	 */
	private void updateWorkOrder(String sCurrentWO, ActionBlock ab) throws ActionException {
		info("Procedure ExportExternalLab.updateWorkOrder START");

		info("Preparing WorkOrder ", sCurrentWO, " edition to status 'Sent to lab'");

		String sAN = new StringBuilder("EditWorkOrderStatus_").append(sCurrentWO).toString();
		ab.setAction(sAN, "EditSDI", "1");
		ab.setActionProperty(sAN, "sdcid", "WorkOrder");
		ab.setActionProperty(sAN, "keyid1", sCurrentWO);
		ab.setActionProperty(sAN, "status", "Sent to lab");
		ab.setActionProperty(sAN, "sentdt", "N"); //Revision 8092 removed after so added By SM ticket MANTIS 4798
		ab.setActionProperty(sAN,"u_amounttobill",totalPrice);//Mantis 23624
		ab.setActionProperty(sAN,"u_currency","\u20ac");////Mantis 23624

		info("Procedure ExportExternalLab.updateWorkOrder END");
	}


	/**
	 * Send mail to the laboratory (email adresse defined at Laboratory level) with subject, message and email addresses copy defined at workorder level.
	 * @param dsCurrentWOInfo DataSet with workorder informations.
	 * @param sXLSAndXMLFilesPath Full file path.
	 * @param ab ActionBlock
	 * @throws SapphireException
	 */
	private void sendMailToLab(DataSet dsCurrentWOInfo, String sXLSAndXMLFilesPath, ActionBlock ab) throws SapphireException {

		info("Procedure ExportExternalLab.sendMail START");

		if("Y".equals(inputpl.getProperty("skipmail")))
			return;

		String sWOId = dsCurrentWOInfo.getValue(0, "workorderid");

		info("Preparing mail for workorder ", sWOId);

		String sSubject = dsCurrentWOInfo.getValue(0, "mail_subject", "");
		if(sSubject.length() == 0) error("Subject of the mail can't be empty.");

		String sLaboMail = dsCurrentWOInfo.getValue(0, "email_labo", "");
		if(sLaboMail.length() == 0) error("Laboratory mail can't be empty.");

		String sMailBody = dsCurrentWOInfo.getValue(0, "mail_body", "");
		if(sMailBody.length() == 0) error("Mail body can't be empty.");

		StringBuilder sCopyAddress = new StringBuilder(80).append(dsCurrentWOInfo.getValue(0, "mail_copy", ""));

		String sRequesterAddress = dsCurrentWOInfo.getValue(0, "request_creator_email", "");
		if(sRequesterAddress.length() != 0){
			if(sCopyAddress.length() > 0)
				sCopyAddress.append(';').append(sRequesterAddress);
			else
				sCopyAddress.append(sRequesterAddress);
		}

		String sAN = new StringBuilder("SendMail_").append(sWOId).toString();
		ab.setAction(sAN, "SendMail", "1");
		ab.setActionProperty(sAN, "address", sLaboMail);
		ab.setActionProperty(sAN, "from", sGlobalFromMail);
		ab.setActionProperty(sAN, "message", sMailBody);
		ab.setActionProperty(sAN, "subject", sSubject);
		ab.setActionProperty(sAN, "filename", sXLSAndXMLFilesPath);
		ab.setActionProperty(sAN, "cc", sCopyAddress.toString());

		info("Procedure ExportExternalLab.sendMail END");
	}


	/**
	 * These 2 files (xml and xls) are attached to the corresponding workorder.
	 * @param sWOId WorkOrder id
	 * @param sFilePath Full file path.
	 * @param ab ActionBlock
	 * @throws ActionException
	 */
	private void addAttachment(String sWOId, String sFilePath, ActionBlock ab, String type) throws ActionException {
		info("Procedure ExportExternalLab.addAttachment START");

		info("Preparing attachment for work order ", sWOId, " file ", sFilePath);

		String sAN = new StringBuilder("AddAttachment_").append(sWOId).append(type).toString();
		ab.setAction(sAN, "AddSDIAttachment", "1");
		ab.setActionProperty(sAN, "sdcid", "WorkOrder");
		ab.setActionProperty(sAN, "keyid1", sWOId);
		ab.setActionProperty(sAN, "filename", sFilePath);
		ab.setActionProperty(sAN, "type", "R");
		ab.setActionProperty(sAN, "description", sFilePath.substring(sFilePath.lastIndexOf(File.separatorChar)+1));

		info("Procedure ExportExternalLab.addAttachment END");
	}


	/**
	 * Return a collection that contains no duplicate elements for values in column sColId.
	 * @param dsCurrentDataItem DataSet with sColId to search for distinct values.
	 * @return HashSet<String> Containing list of unique elements.
	 */
	private LinkedHashSet<String> extractUniqueListOfValue(DataSet dsCurrentDataItem, String sColId) {
		info("Procedure ExportExternalLab.extractUniqueListOfSample START");

		LinkedHashSet<String> hsSampleList = new LinkedHashSet<String>();
		dsCurrentDataItem.sort("sampleuserseq A");
		for(int i=0 ; i<dsCurrentDataItem.getRowCount() ; i++){
			hsSampleList.add(dsCurrentDataItem.getValue(i, sColId, ""));
		}

		info("List of value without duplicated value for column ", sColId, " : ", hsSampleList.toString());

		info("Procedure ExportExternalLab.extractUniqueListOfSample END");
		return hsSampleList;
	}

	/**
	 * Get Information for Request Data Items : workitem code, analysis, cost, sample header info, ...
	 * @param sWOId WorkOrders code.
	 * @return A dataset containing informations relatvies to dataitems.
	 */
	private DataSet getDataItemInfo(String sWOId) {
		info("Procedure ExportExternalLab.getDataItemInfo START...");

		info("belongToSFR0070 = " + belongToSFR0070);
		info("belongToSWW5002 = " + belongToSWW5002);

		SafeSQL safeSQL = new SafeSQL();
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT distinct wo.u_workorderid AS workorderid, wo.notes AS wo_notes, ");
		sql.append("sa.s_sampleid AS sampleid, sa.usersequence AS sampleuserseq, sa.sampledesc AS sampledesc, sa.sampletypeid AS sampletypeid, sa.batchid AS batchid, ba.u_erp_code ba_u_erp_code, sa.revieweddt AS revieweddt, ");
		sql.append("sa.receiveddt AS receiveddt, ");
		sql.append("sa.u_number_client AS number_client, sa.u_expected_startdt AS expected_start_dt, sa.u_start_testing_dt AS start_testing_dt, sa.u_extlab_receivedt, ");//Reception Date in External Lab
		sql.append("pr.s_productid AS productid, " );
		sql.append("pr.productdesc AS productdesc, ");
		sql.append("erp.u_erpnumber AS u_erpnumber, pr.u_producttype AS product_type, ");
		sql.append("cons_group.familydesc AS consumer_group, fam_group.familydesc AS family_group, mat_group.familydesc AS material_group, ");
		sql.append("subfam_group.familydesc AS sub_family_group, ");
		sql.append("pr2.s_productid AS productid2, pr2.productdesc AS productdesc2, erp2.u_erpnumber AS u_erpnumber2, pr2.u_producttype AS product_type2, ");
		sql.append("cons_group2.familydesc AS consumer_group2, fam_group2.familydesc AS family_group2, mat_group2.familydesc AS material_group2, ");
		sql.append("subfam_group2.familydesc AS sub_family_group2, ");
		sql.append("rq.s_requestid AS requestid, rq.duedt AS requester_duedt, ");
		sql.append("sdiwii.workitemid AS workitemid, ISNULL (sdiwii.workitemid,'(EMPTYNULL)') AS workitemidfilter, CAST(sdiwii.workiteminstance AS NVARCHAR) AS workiteminstance, ");
		if(belongToSFR0070)  sql.append("sdiwii.WORKITEMVERSIONID AS workitemversionid, ");
		sql.append("sdii.paramlistid AS paramlistid, CAST(sdii.paramlistversionid AS NVARCHAR) AS paramlistversionid, sdii.variantid AS variantid, CAST(sdii.dataset AS NVARCHAR) AS dataset, ");
		sql.append("sdii.paramid AS paramid, sdii.paramtype AS paramtype, CAST(sdii.replicateid AS NVARCHAR) AS replicate, sdii.displayunits AS displayunits, sdii.u_cofrac, sdii.u_start_testing_dt, ");//cofrac and start testing date
		sql.append("sdi.usersequence AS sdidataseq, sdii.usersequence AS  sdidataitemseq, ");
		sql.append("p.u_cas_nr AS cas_nr, adpt.price AS price,  adptwi.price AS price_workitem, (sdiil.limittypeid + ' ' + sdiil.operator + ' ' + sdiil.value1 + ' ' + sdiil.value2 + ' ' + sdiil.unitsid) as loq ");//loq


		//START SPECIFIC CELL for SMILE_Ext_Lab_Template (XLS and XML) FRS_027a
		if(belongToSFR0070){
			sql.append(", ");
			sql.append("master.u_brand AS masterbrand, "); // Cell Brand M20
			sql.append("master.u_confidential AS confidential, "); // Cell Brand M20
			sql.append("CASE WHEN (master.u_confidential = 'Y') THEN 'Confidential'+'/'+master.u_mastersampleid ELSE master.mastersampledesc+'/'+master.u_mastersampleid END AS mastersample, " ); //Cell Master Sample M21
			sql.append("master.u_batchid AS masterbatch, " ); //Cell Batch num. M22
			sql.append("master.u_productsubtype AS masterprodsubtype, " ); //Cell Product Sub-Type  M23
			sql.append("master.u_producttype AS masterprodtype, " ); //Cell Product Type  M25
			sql.append("master.u_productiondate AS productiondate, " );
			sql.append("master.u_dlc AS dlc " );
		}
		//END SPECIFIC CELL for SMILE_Ext_Lab_Template (XLS and XML) FRS_027a

		// Columns for Non SmileExtLab and Non AquaLab
		if( !belongToSWW5002 && !belongToSFR0070 ) {
			sql.append(", pl.u_extlab_analysisref AS extlab_analysisref ");
			sql.append(", pli.u_extlab_paramref AS extlab_paramref ");
		}


		sql.append("FROM u_workorder wo ");
		sql.append("JOIN u_workorderitem woi ON wo.u_workorderid = woi.workorderid ");
		sql.append("JOIN s_sample sa ON sa.s_sampleid = woi.sampleid ");
		sql.append("JOIN s_request rq ON rq.s_requestid = sa.requestid ");
		sql.append("JOIN sdidata sdi ON sdi.sdcid = 'Sample' AND sdi.keyid1 = woi.sampleid AND sdi.paramlistid  = woi.paramlisid AND sdi.paramlistversionid = woi.paramlistversionid AND sdi.variantid = woi.variantid AND sdi.dataset = woi.instanceid ");
		sql.append("JOIN sdidataitem sdii ON sdii.sdcid = 'Sample' AND sdii.keyid1 = sdi.keyid1 AND sdii.paramlistid = sdi.paramlistid AND sdii.paramlistversionid = sdi.paramlistversionid AND sdii.variantid = sdi.variantid AND sdii.dataset = sdi.dataset ");
		sql.append("JOIN param p ON p.paramid = sdii.paramid ");
		sql.append("LEFT JOIN s_product pr ON pr.s_productid = sa.productid ");
		sql.append("LEFT JOIN u_erpcode erp on erp.u_keyid1=pr.s_productid AND erp.U_STATUS = 'Active' ");//and erp.u_keyid2=pr.s_productversionid null for moment
		sql.append("LEFT JOIN u_family cons_group ON pr.u_family1 = cons_group.u_familyid ");
		sql.append("LEFT JOIN u_family fam_group ON pr.u_family3 = fam_group.u_familyid ");
		sql.append("LEFT JOIN u_family mat_group ON pr.u_family5 = mat_group.u_familyid ");
		sql.append("LEFT JOIN u_family subfam_group ON pr.u_family4 = subfam_group.u_familyid ");
		sql.append("LEFT JOIN s_batch ba ON sa.batchid = ba.s_batchid ");
		sql.append("LEFT JOIN s_product pr2 ON pr2.s_productid = ba.productid ");
		sql.append("LEFT JOIN u_erpcode erp2 on erp2.u_keyid1=pr2.s_productid AND erp2.U_STATUS = 'Active' ");//and erp.u_keyid2=pr.s_productversionid null for moment
		sql.append("LEFT JOIN u_family cons_group2 ON pr2.u_family1 = cons_group2.u_familyid ");
		sql.append("LEFT JOIN u_family fam_group2 ON pr2.u_family3 = fam_group2.u_familyid ");
		sql.append("LEFT JOIN u_family mat_group2 ON pr2.u_family5 = mat_group2.u_familyid ");
		sql.append("LEFT JOIN u_family subfam_group2 ON pr.u_family4 = subfam_group2.u_familyid ");
		sql.append("LEFT JOIN u_analyticdept adpt ON adpt.u_sdcid = 'ParamList' AND adpt.u_keyid1 = sdii.paramlistid AND adpt.u_keyid2 = sdii.paramlistversionid AND adpt.u_keyid3 = sdii.variantid AND adpt.departmentid = wo.laboratoryid ");
		sql.append("LEFT JOIN sdidataitemlimits sdiil on sdiil.sdcid=sdii.sdcid and sdiil.keyid1=sdii.keyid1 and sdiil.paramlistid=sdii.paramlistid and sdiil.paramlistversionid=sdii.paramlistversionid and sdiil.variantid=sdii.variantid and sdiil.dataset=sdii.dataset and sdiil.paramid=sdii.paramid and sdiil.paramtype=sdii.paramtype and sdiil.replicateid=sdii.replicateid ");

		// SPECIFIC for SMILE_Ext_Lab_Template (XLS and XML) FRS_027a
		if(belongToSFR0070){
			sql.append("LEFT JOIN u_mastersample master on master.u_mastersampleid = sa.u_mastersampleid ");
			//SMILE users had confirmed that they add only on instance of workitem (package) by sample so it is not necessary to add the table sdiworkitemitem to do the join to handle the cases of force new to no
			sql.append("LEFT JOIN sdiworkitem sdiwii ON sdiwii.sdcid = 'Sample' AND sdiwii.keyid1 = sdii.keyid1 AND sdiwii.workitemid = sdi.SOURCEWORKITEMID AND sdiwii.WORKITEMINSTANCE = sdi.SOURCEWORKITEMINSTANCE ");
			sql.append("LEFT JOIN u_analyticdept adptwi ON adptwi.u_sdcid = 'WorkItem' AND adptwi.u_keyid1 = sdiwii.workitemid AND adptwi.u_keyid2 = sdiwii.WORKITEMVERSIONID AND adptwi.departmentid = wo.laboratoryid ");

		}
		else {
			sql.append("LEFT JOIN sdiworkitemitem sdiwii ON sdiwii.sdcid = 'Sample' AND sdiwii.keyid1 = sdii.keyid1 AND sdiwii.itemsdcid = 'ParamList' AND sdiwii.itemkeyid1 = sdii.paramlistid AND sdiwii.itemkeyid2 = sdii.paramlistversionid AND sdiwii.itemkeyid3 = sdii.variantid AND sdiwii.iteminstance = sdii.dataset ");
			sql.append("LEFT JOIN u_analyticdept adptwi ON adptwi.u_sdcid = 'WorkItem' AND adptwi.u_keyid1 = sdiwii.workitemid AND adptwi.departmentid = wo.laboratoryid ");
		}

		// Columns for Non SmileExtLab and Non AquaLab
		if( !belongToSWW5002 && !belongToSFR0070 ) {
			sql.append("INNER JOIN paramlist pl ON pl.paramlistid = sdi.paramlistid AND pl.paramlistversionid = sdi.paramlistversionid AND pl.variantid = sdi.variantid ");
			sql.append("INNER JOIN paramlistitem pli ON pli.paramlistid = sdii.paramlistid AND pli.paramlistversionid = sdii.paramlistversionid AND pli.variantid = sdii.variantid AND pli.paramtype = sdii.paramtype AND pli.paramid=sdii.paramid ");
		}

		sql.append("WHERE wo.u_workorderid IN (").append(safeSQL.addIn( sWOId, ";")).append(") ");

		DataSet dsTemp = getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );

		Logger.logDebug("ExportExternalLab", "dsTemp :"+ dsTemp.getRowCount());
		Logger.logDebug("ExportExternalLab", dsTemp);

		info("Procedure ExportExternalLab.getDataItemInfo END");

		dsTemp.sort("wo.u_workorderid, sa.usersequence, sa.s_sampleid, sdiwii.workitemid, sdiwii.workiteminstance, sdi.usersequence A, sdii.usersequence A, sdii.paramlistid, sdii.paramlistversionid,sdii.variantid, sdii.dataset, sdii.paramid, sdii.paramtype, sdii.replicateid");

		return dsTemp;
	}

	/**
	 * This method update the DataSet dsDataItemInfo in order to add specification information linked to each dataitem
	 * (See Mantis Evolution : 0027667: Specification sharing from Bamboo with Workorder)
	 * @param dsDataItemInfo
	 */
	public DataSet getSpecInfo(DataSet dsDataItemInfo) {
		info("Procedure ExportExternalLab.addingSpecInfoToDataitem START");

		Logger.logDebug("dsDataItemInfo.showData() : "+dsDataItemInfo.getRowCount());

		String sSamples = OpalUtil.getUniqueValues(dsDataItemInfo.getColumnValues("sampleid", ";"), ";") ;

		SafeSQL safeSQL = new SafeSQL();
		StringBuilder sql = new StringBuilder();
		sql.append("SELECT sdi.keyid1 AS sampleid, sdi.paramlistid, CAST(sdi.paramlistversionid AS NVARCHAR) AS paramlistversionid, ");
		sql.append("sdi.variantid, CAST(sdi.dataset AS NVARCHAR) AS dataset, sdi.paramid, sdi.paramtype, sdi.replicateid, ");
		sql.append("sdispec.sdcid, sdispec.keyid1, sdispec.specid, sdispec.specversionid, ");
		sql.append("speclimittype.limittypesequence, speclimittype.limittypeid, ");
		sql.append("operator1, operator2, value1, value2, specparamitems.unitsid as unitid ");
		sql.append("FROM sdidataitem sdi ");
		sql.append("JOIN sdispec on sdi.sdcid = sdispec.sdcid and sdi.keyid1 = sdispec.keyid1 ");
		sql.append("JOIN specparamlimits on sdispec.specid = specparamlimits.specid and sdispec.specversionid = specparamlimits.specversionid ");
		sql.append("and sdispec.specversionid = specparamlimits.specversionid and sdi.paramlistid = specparamlimits.paramlistid ");
		sql.append("and sdi.paramlistversionid = specparamlimits.paramlistversionid and sdi.variantid = specparamlimits.variantid ");
		sql.append("and sdi.paramid = specparamlimits.paramid and sdi.paramtype = specparamlimits.paramtype ");
		sql.append("JOIN speclimittype on specparamlimits.specid = speclimittype.specid ");
		sql.append("and specparamlimits.specversionid = speclimittype.specversionid and specparamlimits.limittypesequence = speclimittype.limittypesequence ");
		// start
		sql.append("JOIN specparamitems ");
		sql.append("on specparamlimits.specid = specparamitems.specid and specparamlimits.specversionid = specparamitems.specversionid ");
		sql.append("and specparamlimits.paramlistid = specparamitems.paramlistid and specparamlimits.paramlistversionid = specparamitems.paramlistversionid ");
		sql.append("and specparamlimits.variantid = specparamitems.variantid and specparamlimits.paramid = specparamitems.paramid ");
		// end
		sql.append("WHERE sdi.sdcid='Sample' and sdi.keyid1 in (").append(safeSQL.addIn(sSamples, ";")).append(") ");

		DataSet dsSpecInfo = getQueryProcessor().getPreparedSqlDataSet( sql.toString(), safeSQL.getValues() );

		Logger.logDebug(this.getClass().getSimpleName(),"dsSpecInfo :"+dsSpecInfo.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(),dsSpecInfo);

		info("Procedure ExportExternalLab.addingSpecInfoToDataitem END");
		return dsSpecInfo;
	}


	/**
	 * Get value for static positionned filed into workbook : Addresses, contacts ...
	 * @param sWOId Semi colon separated values of workitem id.
	 * @return A DataSet containing all informations requested.
	 */
	private DataSet getWOInfo(String sWOId) {
		info("Procedure ExportExternalLab.getWOInfo START");

		SafeSQL safeSQL = new SafeSQL();
		StringBuilder sqlTemp = new StringBuilder();
		sqlTemp.append("SELECT wo.u_workorderid AS workorderid, wo.laboratoryid AS laboid, wo.subject AS mail_subject, wo.message AS mail_body, wo.cc_email AS mail_copy, ");
		sqlTemp.append("rq.createdt AS rq_createdt, rq.s_requestid AS requestid, rq.requeststatus AS requeststatus, ");
		sqlTemp.append("rqcreator.sysuserdesc AS request_creator, rqcreator.email AS request_creator_email,  ");
		sqlTemp.append("rqcontact.sysuserdesc AS requester_contact,  ");
		sqlTemp.append("billinguser.sysuserdesc AS billing_user, billinguser.u_billingcode AS billing_code,  ");
		sqlTemp.append("billinguserdpt.departmentdesc AS billing_dpt_desc, billinguserdpt.u_vat_number AS vat_number, rq.u_po_number AS purchase_order,  ");
		sqlTemp.append("rqster_address.fax AS requester_fax, rqster_address.email AS requester_email,  ");
		sqlTemp.append("rqster_user.sysuserdesc AS rqster_cbu_contact, rqster_cbu_addr.phone AS rqster_cbu_phone, rqster_cbu_addr.fax AS rqster_cbu_fax, rqster_cbu_addr.email AS rqster_cbu_mail,  ");
		sqlTemp.append("labo.departmentdesc AS labo_desc, labo.u_email AS email_labo, ");
		sqlTemp.append("labo_addr.address1 AS labo_address1, labo_addr.address2 AS labo_address2, labo_addr.postalcode AS labo_postal_code, labo_addr.city AS labo_city, labo_cntry.refdisplayvalue AS labo_country,  ");
		sqlTemp.append("billinguserdpt.departmentdesc AS billing_dpt_desc2, billdpt_addr.address1 AS billing_address1, billdpt_addr.address2 AS billing_address2, billdpt_addr.postalcode AS billing_postal_code, billdpt_addr.city AS billing_city, billdpt_cntry.refdisplayvalue AS billing_country, ");
		sqlTemp.append("rqster_address.address1 AS report_contact_address1, rqster_address.address2 AS report_contact_address2, rqster_address.postalcode AS report_contact_postal_code, rqster_address.city AS report_contact_city, report_contact_cntry.refdisplayvalue AS report_contact_country, backup_contact.email AS backup_contact_mail ");
		sqlTemp.append("FROM u_workorder wo  ");
		sqlTemp.append("JOIN s_request rq ON wo.requestid = rq.s_requestid  ");
		sqlTemp.append("JOIN sysuser rqcreator ON rqcreator.sysuserid = rq.createby  ");
		sqlTemp.append("JOIN sysuser rqcontact ON rqcontact.sysuserid = rq.u_requester_contact  ");
		sqlTemp.append("LEFT JOIN sysuser billinguser ON billinguser.sysuserid = rq.u_billing_user  ");
		sqlTemp.append("LEFT JOIN department billinguserdpt ON billinguserdpt.departmentid = billinguser.u_site  ");
		sqlTemp.append("LEFT JOIN sdiaddress rqster_contact JOIN address rqster_address ON rqster_address.addressid = rqster_contact.addressid AND rqster_address.addresstype = rqster_contact.addresstype AND rqster_address.addresstype <> 'Support' ON rqster_contact.keyid1 = rq.u_requester_contact AND rqster_contact.sdcid = 'User' ");
		sqlTemp.append("left join sysuser backup_contact on backup_contact.sysuserid = rq.u_backupcontact ");
		sqlTemp.append("LEFT JOIN department rqster_cbu ON rqster_cbu.departmentid = rq.u_requester_cbu  ");
		sqlTemp.append("LEFT JOIN sysuser rqster_user ON rqster_user.sysuserid = rqster_cbu.u_contact  ");
		sqlTemp.append("LEFT JOIN sdiaddress rqster_cbu_sdiaddr JOIN address rqster_cbu_addr ON rqster_cbu_addr.addressid = rqster_cbu_sdiaddr.addressid AND rqster_cbu_addr.addresstype = rqster_cbu_sdiaddr.addresstype AND rqster_cbu_addr.addresstype <> 'Support' ON rqster_cbu_sdiaddr.sdcid = 'Department' AND rqster_cbu_sdiaddr.keyid1 = rq.u_requester_cbu   ");
		sqlTemp.append("LEFT JOIN department labo ON labo.departmentid = wo.laboratoryid  ");
		sqlTemp.append("LEFT JOIN sdiaddress labo_sdiaddr JOIN address labo_addr ON labo_addr.addressid = labo_sdiaddr.addressid AND labo_addr.addresstype = labo_sdiaddr.addresstype and labo_addr.addresstype <> 'Support' ON labo_sdiaddr.sdcid = 'Department' AND labo_sdiaddr.keyid1 = labo.departmentid ");
		sqlTemp.append("LEFT JOIN refvalue labo_cntry ON labo_cntry.reftypeid = 'Country' AND labo_cntry.refvalueid = labo_addr.country ");
		sqlTemp.append("LEFT JOIN sdiaddress billdpt_sdiaddr JOIN address billdpt_addr ON billdpt_addr.addressid = billdpt_sdiaddr.addressid AND billdpt_addr.addresstype = billdpt_sdiaddr.addresstype and billdpt_addr.addresstype <> 'Support' ON billdpt_sdiaddr.sdcid = 'Department' AND billdpt_sdiaddr.keyid1 = billinguserdpt.departmentid  ");
		sqlTemp.append("LEFT JOIN refvalue billdpt_cntry ON billdpt_cntry.reftypeid = 'Country' AND billdpt_cntry.refvalueid = billdpt_addr.country ");
		sqlTemp.append("LEFT JOIN refvalue report_contact_cntry ON report_contact_cntry.reftypeid = 'Country' AND report_contact_cntry.refvalueid = rqster_address.country ");
		sqlTemp.append("WHERE wo.u_workorderid IN (").append(safeSQL.addIn(sWOId, ";")).append(") ");
		sqlTemp.append("ORDER BY wo.u_workorderid ");

		DataSet dsTemp = getQueryProcessor().getPreparedSqlDataSet( sqlTemp.toString(), safeSQL.getValues() );

		Logger.logDebug("ExportExternalLab", "Information relative to work order : ");
		Logger.logDebug("ExportExternalLab", dsTemp);

		info("Procedure ExportExternalLab.getWOInfo END");
		return dsTemp;

	}

	/**
	 * Build excel workbook for a given work order id.
	 * @param sWOId The workorder code to build file for.
	 * @param sbFileName The output file name.
	 * @param dsWOInfo WorkOrder level informations.
	 * @param dsCurrentDataItem Informations about Dataq
	 * @throws Exception When exception occured.
	 */
	private String createExcelWorkBook(String sWOId, StringBuilder sbFileName, DataSet dsWOInfo, DataSet dsCurrentDataItem) throws Exception {
		info("Procedure ExportExternalLab.createExcelFile START");

		HSSFWorkbook wb = new HSSFWorkbook();

		initWorkBookVariables(wb);

		maintSheet = wb.createSheet(sXLMainSheetName);
		detailSheet = wb.createSheet(sXLDetailSheetName);

		//Static positionned value treatment in main sheet
		setSheetsCommonValue(maintSheet, dsWOInfo);
		setStaticValuesInMainSheet(dsWOInfo);

		//Static positionned value treatment in detail sheet
		setSheetsCommonValue(detailSheet, dsWOInfo);
		setStaticValuesInDetailSheet(detailSheet, dsWOInfo);

		//Dynamic positionned field treatment
		setSampleLevelInformation(dsCurrentDataItem);
		setAnalysisLevelInformation(dsCurrentDataItem);

		formatSheets(maintSheet);
		formatSheets(detailSheet);


		// create XLS
		OutputStream outputXLS = null;
		StringBuilder xlsFilePath = new StringBuilder(sOutputDir).append(File.separator).append(sbFileName).append(".xls");
		try{
			outputXLS = new FileOutputStream(xlsFilePath.toString());

			wb.write(outputXLS);
			info("File ", xlsFilePath, " created.");
		}
		finally{
			if(outputXLS != null) outputXLS.close();
		}
		info("Procedure ExportExternalLab.createExcelFile END");
		return xlsFilePath.toString();
	}

	/**
	 * Format a sheet.
	 * @param sheet The sheet to format.
	 */
	private void formatSheets(HSSFSheet sheet) {
		info("Procedure ExportExternalLab.formatSheets START");

		for(int i=0 ; i<sheet.getRow(18).getLastCellNum()+1 ; i++)
			sheet.autoSizeColumn((short)i);

		sheet.setZoom(7, 10);

		info("Procedure ExportExternalLab.formatSheets END");
	}

	/**
	 * Order and write workitem and analysis lines to the sheets.
	 * @param dsCurrentDataItem DataSet containing dataitem informations.
	 * @throws SapphireException
	 */
	@SuppressWarnings("unchecked")
	private void setAnalysisLevelInformation2(DataSet dsCurrentDataItem) throws SapphireException {
		info("Procedure ExportExternalLab.setAnalysisLevelInformation START");

		dsCurrentDataItem.sort("sampleuserseq A, sdidataseq A, paramlistid A, paramlistversionid A, variantid A, dataset A, sdidataitemseq A, paramid A, paramtype A, replicate A");

		DataSet dsWIorAnaToSet=new DataSet();
		dsWIorAnaToSet.addColumn("workitemid",DataSet.STRING);
		dsWIorAnaToSet.addColumn("workiteminstance",DataSet.STRING);
		dsWIorAnaToSet.addColumn("paramlistid",DataSet.STRING);
		dsWIorAnaToSet.addColumn("paramlistversionid",DataSet.STRING);
		dsWIorAnaToSet.addColumn("variantid",DataSet.STRING);
		//dsWIorAnaToSet.addColumn("dataset",DataSet.STRING);

		Logger.logInfo("dsCurrentDataItem: ");dsCurrentDataItem.showData();

		for(int i=0;i<dsCurrentDataItem.getRowCount();i++){

			String sWorkitemidFilter = dsCurrentDataItem.getValue(i, "workitemidfilter", "");
			String sWorkitemidInstance = dsCurrentDataItem.getValue(i, "workiteminstance", "1");
			String sPLId = dsCurrentDataItem.getValue(i, "paramlistid", "");
			String sPLVersion = dsCurrentDataItem.getValue(i, "paramlistversionid", "");
			String sVariant = dsCurrentDataItem.getValue(i, "variantid", "");
			//String sInstance = dsCurrentDataItem.getValue(i, "dataset", "");

			if (!sWorkitemidFilter.equals("(EMPTYNULL)")){
				HashMap<String,String> hmFilter=new HashMap<String,String>();
				hmFilter.put("workitemidfilter", sWorkitemidFilter);
				//hmFilter.put("workiteminstance", sWorkitemidInstance);
				int iRowFound= dsWIorAnaToSet.findRow(hmFilter);
				if (iRowFound ==-1){
					int j=dsWIorAnaToSet.addRow();
					dsWIorAnaToSet.setString(j, "workitemidfilter", sWorkitemidFilter);
					//dsWIorAnaToSet.setString(j, "workiteminstance", sWorkitemidInstance);
				}
			}
			else {
				HashMap<String,String> hmFilter=new HashMap<String,String>();
				hmFilter.put("workitemidfilter", sWorkitemidFilter);
				hmFilter.put("workiteminstance", sWorkitemidInstance);
				hmFilter.put("paramlistid", sPLId);
				hmFilter.put("paramlistversionid", sPLVersion);
				hmFilter.put("variantid", sVariant);
				//hmFilter.put("dataset", sInstance);
				int iRowFound= dsWIorAnaToSet.findRow(hmFilter);
				if (iRowFound ==-1){
					int j=dsWIorAnaToSet.addRow();
					dsWIorAnaToSet.setString(j, "workitemidfilter", sWorkitemidFilter);
					dsWIorAnaToSet.setString(j, "workiteminstance", sWorkitemidInstance);
					dsWIorAnaToSet.setString(j, "paramlistid", sPLId);
					dsWIorAnaToSet.setString(j, "paramlistversionid",sPLVersion);
					dsWIorAnaToSet.setString(j, "variantid",sVariant);
					//dsWIorAnaToSet.setString(j, "dataset",sInstance);
				}
			}
		}

		Logger.logInfo("dsWIorAnaToSet: ");dsWIorAnaToSet.showData();

		int [] iTabNumRows;

		if(belongToSWW5002)
			iTabNumRows = new int []{32, 23}; // Changed by R. AHMED, Mantis 0020363
		else
			iTabNumRows = new int []{32, 35}; // Changed by R. AHMED, Mantis 0020363

		hmPriceBySample = new HashMap<String, Float>();
		Set<String> key = hmSampleColumn.keySet();
		hmPriceBySample.put("WorkOrder", 0f);
		for (String sampleid : key) {
			hmPriceBySample.put(sampleid, 0f);
		}


		for (int i=0;i<dsWIorAnaToSet.getRowCount();i++){

			String sWorkitemid = dsWIorAnaToSet.getValue(i, "workitemidfilter", "");
			String sWorkitemidInstance = dsCurrentDataItem.getValue(i, "workiteminstance", "1");
			String sPLId = dsWIorAnaToSet.getValue(i, "paramlistid", "");
			String sPLVersion = dsWIorAnaToSet.getValue(i, "paramlistversionid", "");
			String sVariant = dsWIorAnaToSet.getValue(i, "variantid", "");
			String sInstance = dsWIorAnaToSet.getValue(i, "dataset", "");

			if (!sWorkitemid.equals("(EMPTYNULL)")){

				HashMap<String,String> hmFilter=new HashMap<String,String>();
				hmFilter.put("workitemidfilter", sWorkitemid);
				//hmFilter.put("workiteminstance", sWorkitemidInstance);
				DataSet dsCurrentTreated = dsCurrentDataItem.getFilteredDataSet(hmFilter);


				dsCurrentTreated.sort("workiteminstance A");
				ArrayList<DataSet> alGroupedByAnalysis = dsCurrentTreated.getGroupedDataSets("workitemid,workiteminstance");
				for(DataSet dsCurrent : alGroupedByAnalysis){
					treatOneWorkItemOrOneAna(dsCurrent, iTabNumRows);
				}
			}
			else {
				HashMap<String,String> hmFilter=new HashMap<String,String>();
				hmFilter.put("workitemidfilter", sWorkitemid);
				hmFilter.put("workiteminstance", sWorkitemidInstance);
				hmFilter.put("paramlistid", sPLId);
				hmFilter.put("paramlistversionid", sPLVersion);
				hmFilter.put("variantid", sVariant);
				//hmFilter.put("dataset", sInstance);

				DataSet dsCurrentTreated = dsCurrentDataItem.getFilteredDataSet(hmFilter);

				Logger.logInfo("dsCurrentTreated: ");dsCurrentTreated.showData();

				treatOneWorkItemOrOneAna(dsCurrentTreated, iTabNumRows);
			}
		}

		setTotalPrice(iTabNumRows[0]);

		setNotesValue(dsCurrentDataItem, iTabNumRows);

		info("Procedure ExportExternalLab.setAnalysisLevelInformation END");
	}


	/**
	 * Treat lines dealing with prices (workorder and sample level)
	 * @param iLastAnalysisRow Last row where write.
	 * @throws SapphireException
	 */
	private void setTotalPrice(int iLastAnalysisRow) throws SapphireException {
		info("Procedure ExportExternalLab.setTotalPrice START");

		Set<String> sKeySet = hmSampleColumn.keySet();
		//For each sample of the sheet, verify if the current analysis, parameter, ... is linked to this sample. Set value 'X' in the cell if it's the case.
		for(String sSampleId : sKeySet){
			float fCurrentSampleCost = hmPriceBySample.get(sSampleId);
			hmPriceBySample.put("WorkOrder", hmPriceBySample.get("WorkOrder") + fCurrentSampleCost);
			setCellValue(maintSheet, hmSampleColumn.get(sSampleId), iLastAnalysisRow, dec.format(hmPriceBySample.get(sSampleId)), resultCellStyle);

		}

		if ( !belongToSWW5002 && !belongToSFR0070 )
			setCellValue(maintSheet, 'M', iLastAnalysisRow, "Cost (EUR)", titleStyle);
		else
			setCellValue(maintSheet, 'K', iLastAnalysisRow, "Cost (EUR)", titleStyle);

		if ( !belongToSWW5002 && !belongToSFR0070 )
			setCellValue(maintSheet, 'N', iLastAnalysisRow, dec.format(hmPriceBySample.get("WorkOrder")), titleStyle);
		else
			setCellValue(maintSheet, 'L', iLastAnalysisRow, dec.format(hmPriceBySample.get("WorkOrder")), titleStyle);

		totalPrice=dec.format(hmPriceBySample.get("WorkOrder"));////Mantis 23624


		info("Procedure ExportExternalLab.setTotalPrice END");
	}


	/**
	 * Write workorder.notes values.
	 * @param dsCurrentDataItem DataSet containing workorder.notes fields.
	 * @param iTabNumRows Array containing last rows containign analysis results.
	 * @throws SapphireException
	 */
	private void setNotesValue(DataSet dsCurrentDataItem, int[] iTabNumRows) throws SapphireException {
		info("Procedure ExportExternalLab.setNotesValue START");

		//Notes in main sheet
		int iLineNotesMainSheet = iTabNumRows[0] + 2;
		setCellValue(maintSheet, 'B', iLineNotesMainSheet, "Notes", titleStyle);
		setCellValue(maintSheet, 'C', iLineNotesMainSheet, dsCurrentDataItem.getValue(0, "wo_notes"), null);

		//Notes in detail sheet
		iLineNotesMainSheet = iTabNumRows[1] + 1;
		setCellValue(detailSheet, 'B', iLineNotesMainSheet, "Work Order Lab comments", titleStyle);
		setCellValue(detailSheet, 'C', iLineNotesMainSheet, dsCurrentDataItem.getValue(0, "wo_notes"), null);

		info("Procedure ExportExternalLab.setNotesValue END");
	}

	/**
	 * Writes dataitems data into the 2 sheets. Anaysis with empty workitems must be write in last.
	 * Before use this function you must check if in the dataset you have just the workitem for one sample
	 * Prices must appear only on the first line of workitem (or analysis if no workitem).
	 * @param dsCurrentWI DataSet containing dataitem informations.
	 * @param iTabNumRow
	 * @throws SapphireException
	 */
	@SuppressWarnings("unchecked")
	private void treatOneWorkItemOrOneAna(DataSet dsCurrentWI, int [] iTabNumRow) throws SapphireException {
		info("Procedure ExportExternalLab.treatOneWorkItemOrAna START");

		String sWIId =  dsCurrentWI.getValue(0, "workitemid", "");
		String sWIInstance =  dsCurrentWI.getValue(0, "workiteminstance", "");

		dsCurrentWI.sort("sampleuserseq A, sdidataseq A, paramlistid A, paramlistversionid A, variantid A, dataset A, sdidataitemseq A, paramid A, paramtype A, replicate A");


		info("Definition of workitem ", sWIId, ", instance ", sWIInstance, " : ", dsCurrentWI);
		DataSet dsAnalysesToSet=new DataSet();
		dsAnalysesToSet.addColumn("paramlistid",DataSet.STRING);
		dsAnalysesToSet.addColumn("paramlistversionid",DataSet.STRING);
		dsAnalysesToSet.addColumn("variantid",DataSet.STRING);
		dsAnalysesToSet.addColumn("dataset",DataSet.STRING);

		for(int i=0;i<dsCurrentWI.getRowCount();i++){

			String sPLId = dsCurrentWI.getValue(i, "paramlistid", "");
			String sPLVersion = dsCurrentWI.getValue(i, "paramlistversionid", "");
			String sVariant = dsCurrentWI.getValue(i, "variantid", "");
			String sInstance = dsCurrentWI.getValue(i, "dataset", "");

			HashMap<String,String> hmFilter=new HashMap<String,String>();
			hmFilter.put("paramlistid", sPLId);
			hmFilter.put("paramlistversionid", sPLVersion);
			hmFilter.put("variantid", sVariant);
			hmFilter.put("dataset", sInstance);
			int iRowFound= dsAnalysesToSet.findRow(hmFilter);
			if (iRowFound ==-1){
				int j=dsAnalysesToSet.addRow();
				dsAnalysesToSet.setString(j, "paramlistid", sPLId);
				dsAnalysesToSet.setString(j, "paramlistversionid",sPLVersion);
				dsAnalysesToSet.setString(j, "variantid",sVariant);
				dsAnalysesToSet.setString(j, "dataset",sInstance);
			}
		}


		boolean bSetWIPrice = false, bSetPLPRice = false;
		boolean bWIAlreadySet = false;
		String sPrice = "";

		if(sWIId.length() > 0){
			sPrice = dsCurrentWI.getValue(0, "price_workitem", "0");
			bSetWIPrice = true;
		}

		for(int i=0;i<dsAnalysesToSet.getRowCount();i++){

			String sPLId = dsAnalysesToSet.getValue(i, "paramlistid", "");
			String sPLVersion = dsAnalysesToSet.getValue(i, "paramlistversionid", "");
			String sVariant = dsAnalysesToSet.getValue(i, "variantid", "");
			String sInstance = dsAnalysesToSet.getValue(i, "dataset", "");

			HashMap filter = new HashMap<String, String>();
			filter.put("paramlistid", sPLId);
			filter.put("paramlistversionid", sPLVersion);
			filter.put("variantid", sVariant);
			filter.put("dataset", sInstance);
			DataSet dsCurrentAnalysis = dsCurrentWI.getFilteredDataSet(filter);

			dsCurrentAnalysis.sort("sdidataitemseq A, paramid A, paramtype A, replicate A");

			info("Definition of analysis : ", sPLId, " v", sPLVersion, '|', sVariant, '|', sInstance, " : ", dsCurrentAnalysis);

			//ArrayList<DataSet> alGroupedByParamter = dsCurrentAnalysis.getGroupedDataSets("paramid,paramtype,replicate");

			boolean bAnalysisAlreadySet = false;

			if(sWIId.length() == 0){
				sPrice = dsCurrentAnalysis.getValue(0, "price", "0");
				bSetPLPRice = true;
			}

			DataSet dsParamToSet=new DataSet();
			dsParamToSet.addColumn("paramid",DataSet.STRING);
			dsParamToSet.addColumn("paramtype",DataSet.STRING);
			dsParamToSet.addColumn("replicate",DataSet.STRING);

			for(int j=0;j<dsCurrentAnalysis.getRowCount();j++){

				String sParam = dsCurrentAnalysis.getValue(j, "paramid", "");
				String sParamType = dsCurrentAnalysis.getValue(j, "paramtype", "");
				String sReplicate = dsCurrentAnalysis.getValue(j, "replicate", "");

				HashMap<String,String> hmFilter=new HashMap<String,String>();
				hmFilter.put("paramid", sParam);
				hmFilter.put("paramtype", sParamType);
				hmFilter.put("replicate", sReplicate);
				int iRowFound= dsParamToSet.findRow(hmFilter);
				if (iRowFound ==-1){
					int k=dsParamToSet.addRow();
					dsParamToSet.setString(k, "paramid", sParam);
					dsParamToSet.setString(k, "paramtype",sParamType);
					dsParamToSet.setString(k, "replicate",sReplicate);
				}
			}

			Logger.logInfo("dsParamToSet: ");dsParamToSet.showData();

			for(int j=0;j<dsParamToSet.getRowCount();j++){


				String sParam = dsParamToSet.getValue(j, "paramid", "");
				String sParamType = dsParamToSet.getValue(j, "paramtype", "");
				String sReplicate = dsParamToSet.getValue(j, "replicate", "");

				HashMap filterParam = new HashMap<String, String>();
				filterParam.put("paramid", sParam);
				filterParam.put("paramtype", sParamType);
				filterParam.put("replicate", sReplicate);

				DataSet dsCurrentDS = dsCurrentAnalysis.getFilteredDataSet(filterParam);
				dsCurrentDS.sort("sampleuserseq A");
				info("Definition of param : ", sParam, " type", sParamType, '|', sReplicate, "line ", j, " : ", dsCurrentDS);

				//Main sheet
				char cStartCol = 'B';

				String sExtLabAnalysisRef = dsCurrentDS.getValue(0, "extlab_analysisref", "");
				String sExtLabParamRef = dsCurrentDS.getValue(0, "extlab_paramref", "");
				String sCasNR = dsCurrentDS.getValue(0, "cas_nr", "");
				String sUnit = dsCurrentDS.getValue(0, "displayunits", "");
				String sLoopPrice = "";
				String loq = dsCurrentDS.getValue(0, "loq", "");

				//Write price only on the first line where workitem or analysis (if workitem is empty) appears
				if(bSetPLPRice || bSetWIPrice){
					sLoopPrice = sPrice;
					bSetPLPRice = false;
					bSetWIPrice = false;

					sPrice = sPrice.replaceAll(",", ".");
					info("Price : ", sPrice, " price parsed : ", Float.parseFloat(sPrice), ", price in big decimal : ", new BigDecimal(Float.parseFloat(sPrice)));
					float fCurrentPrice = Float.parseFloat(sPrice);
					setCrossForSample(maintSheet, dsCurrentDS, iTabNumRow[0], true, fCurrentPrice);
				}
				else
					setCrossForSample(maintSheet, dsCurrentDS, iTabNumRow[0], false, 0);

				//Don't repeat same workitemid/instance on multiple lines.
				//Write analysis id instead of workitem id if there is no workitem (only on 1st row)
				if(!bWIAlreadySet || (sWIId.length() == 0 && !bAnalysisAlreadySet)){
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sWIId.length() != 0 ? sWIId : sPLId, arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sWIId.length() != 0 ? sWIInstance : "", arrayCellStyle);
				}
				else {
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
				}
				//Don't repeat same paramlistid, version, variant, dataset on multiple lines
				if(!bAnalysisAlreadySet){
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sPLId, arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sPLVersion, numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sInstance, numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sVariant, arrayCellStyle);
				}
				else {
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
				}

				if ( !belongToSWW5002 && !belongToSFR0070 )
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sExtLabAnalysisRef, arrayCellStyle);

				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sParam, arrayCellStyle);
				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sParamType, arrayCellStyle);
				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sReplicate, numberCellStyle);

				if ( !belongToSWW5002 && !belongToSFR0070 )
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sExtLabParamRef, arrayCellStyle);

				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sCasNR, arrayCellStyle);
				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sLoopPrice, arrayCellStyle);

				//Detail sheet
				cStartCol = 'B';

				if(belongToSWW5002){

					if(!bAnalysisAlreadySet){
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sPLId, arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sVariant, arrayCellStyle);
					}
					else {
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);
					}
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sParam, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sCasNR, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, loq, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);//cofrac
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);//start testing date
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sUnit, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);//Mantis : 15681
					setCellStyleForSampleResult(detailSheet, dsCurrentDS, iTabNumRow[1] - aqualabOffsetOnDetail);

				}
				else{

					if(!bWIAlreadySet || sWIId.length() == 0 && !bAnalysisAlreadySet){
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sWIId.length() != 0 ? sWIId : sPLId, arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sWIId.length() != 0 ? sWIInstance : "", arrayCellStyle);
					}
					else {
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
					}

					if(!bAnalysisAlreadySet){
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sPLId, arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sPLVersion, numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sInstance, numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sVariant, arrayCellStyle);
					}
					else {
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
					}

					if ( !belongToSWW5002 && !belongToSFR0070 )
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sExtLabAnalysisRef, arrayCellStyle);

					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sParam, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sParamType, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sReplicate, numberCellStyle);

					if ( !belongToSWW5002 && !belongToSFR0070 )
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sExtLabParamRef, arrayCellStyle);

					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sCasNR, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sUnit, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);//Mantis : 15681

					setCellStyleForSampleResult(detailSheet, dsCurrentDS, iTabNumRow[1]);
				}
				bWIAlreadySet = true;
				bAnalysisAlreadySet = true;

				iTabNumRow[0]++;
				iTabNumRow[1]++;
			}

		}

		info("Procedure ExportExternalLab.treatOneWorkItemOrAna END");
	}

	/**
	 * Writes dataitems data into the 2 sheets. Anaysis with empty workitems must be write in last.
	 * Before use this function you must check if in the dataset you have just the workitem for one sample
	 * Prices must appear only on the first line of workitem (or analysis if no workitem).
	 * @param dsCurrentWIForOneSample DataSet containing dataitem informations.
	 * @param iTabNumRow
	 * @throws SapphireException
	 */
	@SuppressWarnings("unchecked")
	private void treatWorkItemForOneSample(DataSet dsCurrentWIForOneSample, int [] iTabNumRow) throws SapphireException {
		info("Procedure ExportExternalLab.treatWorkItemForOneSample START");

		String sWIId =  dsCurrentWIForOneSample.getValue(0, "workitemid", "");
		String sWIInstance =  dsCurrentWIForOneSample.getValue(0, "workiteminstance", "");

		dsCurrentWIForOneSample.sort("sampleuserseq A, sdidataseq A, paramlistid A, paramlistversionid A, variantid A, dataset A, sdidataitemseq A, paramid A, paramtype A, replicate A");

		info("Definition of workitem ", sWIId, ", instance ", sWIInstance, " : ", dsCurrentWIForOneSample);

		boolean bSetWIPrice = false, bSetPLPRice = false;
		boolean bWIAlreadySet = false;

		ArrayList<DataSet> alGroupedByAnalysis = dsCurrentWIForOneSample.getGroupedDataSets("paramlistid,paramlistversionid,variantid,dataset");

		String sPrice = "";

		if(sWIId.length() > 0){
			sPrice = dsCurrentWIForOneSample.getValue(0, "price_workitem", "0");
			bSetWIPrice = true;
		}

		for(DataSet dsCurrentAnalysis : alGroupedByAnalysis){

			String sPLId = dsCurrentAnalysis.getValue(0, "paramlistid", "");
			String sPLVersion = dsCurrentAnalysis.getValue(0, "paramlistversionid", "");
			String sVariant = dsCurrentAnalysis.getValue(0, "variantid", "");
			String sInstance = dsCurrentAnalysis.getValue(0, "dataset", "");

			dsCurrentAnalysis.sort("sdidataseq A, sdidataitemseq A, paramid A, paramtype A, replicate A");

			info("Definition of analysis : ", sPLId, " v", sPLVersion, '|', sVariant, '|', sInstance, " : ", dsCurrentAnalysis);

			ArrayList<DataSet> alGroupedByParamter = dsCurrentAnalysis.getGroupedDataSets("paramid,paramtype,replicate");

			boolean bAnalysisAlreadySet = false;

			if(sWIId.length() == 0){
				sPrice = dsCurrentAnalysis.getValue(0, "price", "0");
				bSetPLPRice = true;
			}

			for(DataSet dsCurrentDS : alGroupedByParamter){
				dsCurrentDS.sort("sdidataitemseq A");
				Logger.logInfo("dsCurrentDS: ");dsCurrentDS.showData();
				//Main sheet
				char cStartCol = 'B';

				String sParam = dsCurrentDS.getValue(0, "paramid", "");
				String sParamType = dsCurrentDS.getValue(0, "paramtype", "");
				String sReplicate = dsCurrentDS.getValue(0, "replicate", "");
				String sExtLabAnalysisRef = dsCurrentDS.getValue(0, "extlab_analysisref", "");
				String sExtLabParamRef = dsCurrentDS.getValue(0, "extlab_paramref", "");
				String sCasNR = dsCurrentDS.getValue(0, "cas_nr", "");
				String sUnit = dsCurrentDS.getValue(0, "displayunits", "");
				String sLoopPrice = "";
				String loq = dsCurrentDS.getValue(0, "loq", "");

				//Write price only on the first line where workitem or analysis (if workitem is empty) appears
				if(bSetPLPRice || bSetWIPrice){
					sLoopPrice = sPrice;
					bSetPLPRice = false;
					bSetWIPrice = false;

					sPrice = sPrice.replaceAll(",", ".");
					info("Price : ", sPrice, " price parsed : ", Float.parseFloat(sPrice), ", price in big decimal : ", new BigDecimal(Float.parseFloat(sPrice)));
					float fCurrentPrice = Float.parseFloat(sPrice);
					setCrossForSample(maintSheet, dsCurrentDS, iTabNumRow[0], true, fCurrentPrice);
				}
				else
					setCrossForSample(maintSheet, dsCurrentDS, iTabNumRow[0], false, 0);

				//Don't repeat same workitemid/instance on multiple lines.
				//Write analysis id instead of workitem id if there is no workitem (only on 1st row)
				if(!bWIAlreadySet || (sWIId.length() == 0 && !bAnalysisAlreadySet)){
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sWIId.length() != 0 ? sWIId : sPLId, arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sWIId.length() != 0 ? sWIInstance : "", arrayCellStyle);
				}
				else {
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
				}
				//Don't repeat same paramlistid, version, variant, dataset on multiple lines
				if(!bAnalysisAlreadySet){
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sPLId, arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sPLVersion, numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sInstance, numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sVariant, arrayCellStyle);
				}
				else {
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
				}

				if ( !belongToSWW5002 && !belongToSFR0070 )
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sExtLabAnalysisRef, arrayCellStyle);

				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sParam, arrayCellStyle);
				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sParamType, arrayCellStyle);
				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sReplicate, numberCellStyle);

				if ( !belongToSWW5002 && !belongToSFR0070 )
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sExtLabParamRef, arrayCellStyle);

				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sCasNR, arrayCellStyle);
				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sLoopPrice, arrayCellStyle);

				//Detail sheet
				cStartCol = 'B';

				if(belongToSWW5002){

					if(!bAnalysisAlreadySet){
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sPLId, arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sVariant, arrayCellStyle);
					}
					else {
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);
					}
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sParam, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sCasNR, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, loq, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);//cofrac
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);//start testing date
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sUnit, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);//Mantis : 15681
					setCellStyleForSampleResult(detailSheet, dsCurrentDS, iTabNumRow[1] - aqualabOffsetOnDetail);

				}
				else{

					if(!bWIAlreadySet || sWIId.length() == 0 && !bAnalysisAlreadySet){
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sWIId.length() != 0 ? sWIId : sPLId, arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sWIId.length() != 0 ? sWIInstance : "", arrayCellStyle);
					}
					else {
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
					}

					if(!bAnalysisAlreadySet){
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sPLId, arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sPLVersion, numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sInstance, numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sVariant, arrayCellStyle);
					}
					else {
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
					}

					if ( !belongToSWW5002 && !belongToSFR0070 )
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sExtLabAnalysisRef, arrayCellStyle);

					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sParam, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sParamType, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sReplicate, numberCellStyle);

					if ( !belongToSWW5002 && !belongToSFR0070 )
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sExtLabParamRef, arrayCellStyle);

					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sCasNR, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sUnit, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);//Mantis : 15681

					setCellStyleForSampleResult(detailSheet, dsCurrentDS, iTabNumRow[1]);
				}
				bWIAlreadySet = true;
				bAnalysisAlreadySet = true;

				iTabNumRow[0]++;
				iTabNumRow[1]++;
			}

		}

		info("Procedure ExportExternalLab.treatWorkItemForOneSample END");
	}

	/**
	 * Writes dataitems data into the 2 sheets. Anaysis with empty workitems must be write in last.
	 * Prices must appear only on the first line of workitem (or analysis if no workitem).
	 * @param dsCurrentWI DataSet containing dataitem informations.
	 * @param iTabNumRow
	 * @throws SapphireException
	 */
	@SuppressWarnings("unchecked")
	private void treatWorkItem(DataSet dsCurrentWI, int [] iTabNumRow) throws SapphireException {
		info("Procedure ExportExternalLab.treatWorkItem START");

		String sWIId =  dsCurrentWI.getValue(0, "workitemid", "");
		String sWIInstance =  dsCurrentWI.getValue(0, "workiteminstance", "");

		dsCurrentWI.sort("sdidataseq A, paramlistid A, paramlistversionid A, variantid A, dataset A, sdidataitemseq A, paramid A, paramtype A, replicate A");

		info("Definition of workitem ", sWIId, ", instance ", sWIInstance, " : ", dsCurrentWI);

		boolean bSetWIPrice = false, bSetPLPRice = false;
		boolean bWIAlreadySet = false;
		ArrayList<DataSet> alGroupedByAnalysis = dsCurrentWI.getGroupedDataSets("paramlistid,paramlistversionid,variantid,dataset");

		String sPrice = "";

		if(sWIId.length() > 0){
			sPrice = dsCurrentWI.getValue(0, "price_workitem", "0");
			bSetWIPrice = true;
		}

		for(DataSet dsCurrentAnalysis : alGroupedByAnalysis){

			String sPLId = dsCurrentAnalysis.getValue(0, "paramlistid", "");
			String sPLVersion = dsCurrentAnalysis.getValue(0, "paramlistversionid", "");
			String sVariant = dsCurrentAnalysis.getValue(0, "variantid", "");
			String sInstance = dsCurrentAnalysis.getValue(0, "dataset", "");

			dsCurrentAnalysis.sort("sdidataseq A, sdidataitemseq A, paramid A, paramtype A, replicate A");

			info("Definition of analysis : ", sPLId, " v", sPLVersion, '|', sVariant, '|', sInstance, " : ", dsCurrentAnalysis);

			ArrayList<DataSet> alGroupedByParamter = dsCurrentAnalysis.getGroupedDataSets("paramid,paramtype,replicate");

			boolean bAnalysisAlreadySet = false;

			if(sWIId.length() == 0){
				sPrice = dsCurrentAnalysis.getValue(0, "price", "0");
				bSetPLPRice = true;
			}

			for(DataSet dsCurrentDS : alGroupedByParamter){
				dsCurrentDS.sort("sdidataitemseq A");
				Logger.logInfo("dsCurrentDS: ");dsCurrentDS.showData();
				//Main sheet
				char cStartCol = 'B';
				info("Definition iTabNumRow[0] : ", iTabNumRow[0], " iTabNumRow[1]", iTabNumRow[0]);
				String sParam = dsCurrentDS.getValue(0, "paramid", "");
				String sParamType = dsCurrentDS.getValue(0, "paramtype", "");
				String sReplicate = dsCurrentDS.getValue(0, "replicate", "");
				String sExtLabAnalysisRef = dsCurrentDS.getValue(0, "extlab_analysisref", "");
				String sExtLabParamRef = dsCurrentDS.getValue(0, "extlab_paramref", "");
				String sCasNR = dsCurrentDS.getValue(0, "cas_nr", "");
				String sUnit = dsCurrentDS.getValue(0, "displayunits", "");
				String sLoopPrice = "";
				String loq = dsCurrentDS.getValue(0, "loq", "");

				//Write price only on the first line where workitem or analysis (if workitem is empty) appears
				if(bSetPLPRice || bSetWIPrice){
					sLoopPrice = sPrice;
					bSetPLPRice = false;
					bSetWIPrice = false;

					sPrice = sPrice.replaceAll(",", ".");
					info("Price : ", sPrice, " price parsed : ", Float.parseFloat(sPrice), ", price in big decimal : ", new BigDecimal(Float.parseFloat(sPrice)));
					float fCurrentPrice = Float.parseFloat(sPrice);
					setCrossForSample(maintSheet, dsCurrentDS, iTabNumRow[0], true, fCurrentPrice);
				}
				else
					setCrossForSample(maintSheet, dsCurrentDS, iTabNumRow[0], false, 0);

				//Don't repeat same workitemid/instance on multiple lines.
				//Write analysis id instead of workitem id if there is no workitem (only on 1st row)
				if(!bWIAlreadySet || sWIId.length() == 0 && !bAnalysisAlreadySet){
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sWIId.length() != 0 ? sWIId : sPLId, arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sWIId.length() != 0 ? sWIInstance : "", arrayCellStyle);
				}
				else {
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
				}
				//Don't repeat same paramlistid, version, variant, dataset on multiple lines
				if(!bAnalysisAlreadySet){
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sPLId, arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sPLVersion, numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sInstance, numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sVariant, arrayCellStyle);
				}
				else {
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", numberCellStyle);
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], "", arrayCellStyle);
				}

				if ( !belongToSWW5002 && !belongToSFR0070 )
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sExtLabAnalysisRef, arrayCellStyle);

				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sParam, arrayCellStyle);
				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sParamType, arrayCellStyle);
				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sReplicate, numberCellStyle);

				if ( !belongToSWW5002 && !belongToSFR0070 )
					setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sExtLabParamRef, arrayCellStyle);

				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sCasNR, arrayCellStyle);
				setCellValue(maintSheet, cStartCol++, iTabNumRow[0], sLoopPrice, arrayCellStyle);

				//Detail sheet
				cStartCol = 'B';

				if(belongToSWW5002){

					if(!bAnalysisAlreadySet){
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sPLId, arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sVariant, arrayCellStyle);
					}
					else {
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);
					}
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sParam, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sCasNR, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, loq, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);//cofrac
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);//start testing date
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, sUnit, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1] - aqualabOffsetOnDetail, "", arrayCellStyle);//Mantis : 15681
					setCellStyleForSampleResult(detailSheet, dsCurrentDS, iTabNumRow[1] - aqualabOffsetOnDetail);

				}
				else{

					if(!bWIAlreadySet || sWIId.length() == 0 && !bAnalysisAlreadySet){
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sWIId.length() != 0 ? sWIId : sPLId, arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sWIId.length() != 0 ? sWIInstance : "", arrayCellStyle);
					}
					else {
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
					}

					if(!bAnalysisAlreadySet){
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sPLId, arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sPLVersion, numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sInstance, numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sVariant, arrayCellStyle);
					}
					else {
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", numberCellStyle);
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);
					}

					if ( !belongToSWW5002 && !belongToSFR0070 )
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sExtLabAnalysisRef, arrayCellStyle);

					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sParam, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sParamType, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sReplicate, numberCellStyle);

					if ( !belongToSWW5002 && !belongToSFR0070 )
						setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sExtLabParamRef, arrayCellStyle);

					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sCasNR, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], sUnit, arrayCellStyle);
					setCellValue(detailSheet, cStartCol++, iTabNumRow[1], "", arrayCellStyle);//Mantis : 15681

					setCellStyleForSampleResult(detailSheet, dsCurrentDS, iTabNumRow[1]);
				}

				bWIAlreadySet = true;
				bAnalysisAlreadySet = true;


				iTabNumRow[0]++;
				iTabNumRow[1]++;
			}

		}

		info("Procedure ExportExternalLab.treatWorkItem END");
	}


	/**
	 * Check which sample is assigned to analysis (parameter level) in dsCurrentDS. If the sample is found in the dataset, an 'X' charater is print in the sheet.
	 * For each Sample a instance hashmap is populated with the total price if it must be considered (first row of an analysis or workitem).
	 * @param sheet The sheet to write to.
	 * @param dsCurrentDS DataSet containing dataitems information.
	 * @param iRowToWrite Row number to write.
	 * @param bConsiderPrice If price must be considered.
	 * @param fPrice Price to consider (Analysis or WorkItem)
	 * @throws SapphireException
	 */
	private void setCrossForSample(HSSFSheet sheet, DataSet dsCurrentDS, Integer iRowToWrite, boolean bConsiderPrice, float fPrice) throws SapphireException {
		info("Procedure ExportExternalLab.setCrossForSample START");

		Set<String> sKeySet = hmSampleColumn.keySet();
		//For each sample of the sheet, verify if the current analysis, parameter, ... is linked to this sample. Set value 'X' in the cell if it's the case.
		for(String sSampleId : sKeySet){

			String sValue = "";
			if(dsCurrentDS.findRow(new StringBuilder("sampleid=").append(sSampleId).toString()) > -1){
				info("Sample ", sSampleId, " found in dataset ",dsCurrentDS );
				//if(bConsiderPrice) { Mantis: 15682
				sValue = "X";
				hmPriceBySample.put(sSampleId, hmPriceBySample.get(sSampleId) + fPrice);
				//}
			}
			if(belongToSWW5002 && sheet == detailSheet)
				setCellValue(sheet, hmSampleColumn.get(sSampleId) - aqualabOffsetOnDetail, iRowToWrite, sValue, resultCellStyle);
			else
				setCellValue(sheet, hmSampleColumn.get(sSampleId), iRowToWrite, sValue, resultCellStyle);
		}


		info("Procedure ExportExternalLab.setCrossForSample END");
	}


	/**
	 * Set cell style and empty value for each sample on a given row.
	 * @param sheet The sheet to write to.
	 * @param dsCurrentDS DataSet containing dataitems information.
	 * @param iRowToWrite Row number to write.
	 * @throws SapphireException
	 */
	private void setCellStyleForSampleResult(HSSFSheet sheet, DataSet dsCurrentDS, Integer iRowToWrite) throws SapphireException {
		info("Procedure ExportExternalLab.setCellStyleForSampleResult START");

		Set<String> sKeySet = hmSampleColumn.keySet();
		for(String sSampleId : sKeySet){
			if(sheet == detailSheet && belongToSWW5002)
				setCellValue(sheet, hmSampleColumn.get(sSampleId) - aqualabOffsetOnDetail, iRowToWrite, "", resultCellStyle);
			else
				setCellValue(sheet, hmSampleColumn.get(sSampleId), iRowToWrite, "", resultCellStyle);
		}

		info("Procedure ExportExternalLab.setCellStyleForSampleResult END");
	}


	/**
	 * Set Sample level information in main sheet.
	 * @param dsCurrentDataItem DataSet containing main informations about analysis.
	 * @throws SapphireException
	 */
	private void setSampleLevelInformation(DataSet dsCurrentDataItem) throws SapphireException {
		info("Procedure ExportExternalLab.setSampleLevelInformation START");

		int iStartColumn;

		//char cStartColumn = 'M';
		if ( !belongToSWW5002 && !belongToSFR0070 )
			iStartColumn = 14;
		else
			iStartColumn = 12;
		hmSampleColumn = new HashMap<String, Integer>();

		for(String sCurrentSample : hsSampleList){

			int iRowNum = dsCurrentDataItem.findRow(new StringBuilder("sampleid=").append(sCurrentSample).toString());

			String sLabReference = dsCurrentDataItem.getValue(iRowNum, "number_client", "");
			String sSampleDesc = dsCurrentDataItem.getValue(iRowNum, "sampledesc", "");
			String sSampleType = dsCurrentDataItem.getValue(iRowNum, "sampletypeid", "");
			String sBatchId = dsCurrentDataItem.getValue(iRowNum, "batchid", "");
			String sProdDesc = "";
			if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
				sProdDesc = dsCurrentDataItem.getString(iRowNum, "productdesc","");
			else
				sProdDesc = dsCurrentDataItem.getString(iRowNum, "productdesc2", "");

			String sERPCode = "";
			if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
				sERPCode = dsCurrentDataItem.getValue(iRowNum, "u_erpnumber", "");
			else
				sERPCode = dsCurrentDataItem.getValue(iRowNum, "u_erpnumber2", "");

			String sProdType = "";
			if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
				sProdType = dsCurrentDataItem.getValue(iRowNum, "product_type", "");
			else
				sProdType = dsCurrentDataItem.getValue(iRowNum, "product_type2", "");

			String sConsumerGroup = "";
			if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
				sConsumerGroup = dsCurrentDataItem.getValue(iRowNum, "consumer_group", "");
			else
				sConsumerGroup = dsCurrentDataItem.getValue(iRowNum, "consumer_group2", "");

			String sFamilyGroup = "";
			if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
				sFamilyGroup = dsCurrentDataItem.getValue(iRowNum, "family_group", "");
			else
				sFamilyGroup = dsCurrentDataItem.getValue(iRowNum, "family_group2", "");

			String sMaterialGroup = "";
			if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
				sMaterialGroup = dsCurrentDataItem.getValue(iRowNum, "material_group", "");
			else
				sMaterialGroup = dsCurrentDataItem.getValue(iRowNum, "material_group2", "");

			String sSubFamily = "";
			if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
				sSubFamily = dsCurrentDataItem.getValue(iRowNum, "sub_family_group", "");
			else
				sSubFamily = dsCurrentDataItem.getValue(iRowNum, "sub_family_group2", "");

			Calendar cRequestDueDate = dsCurrentDataItem.getCalendar(iRowNum, "requester_duedt");
			String sRequestDueDate = "";
			if(cRequestDueDate != null)
				sRequestDueDate = dfCellDate.format(cRequestDueDate.getTime());

			Calendar cRequestDate = dsCurrentDataItem.getCalendar(iRowNum, "expected_start_dt");
			String sRequestedDate = "";
			if(cRequestDate != null)
				sRequestedDate = dfCellDate.format(cRequestDate.getTime());

			Calendar cReceptionDate = dsCurrentDataItem.getCalendar(iRowNum, "receiveddt");
			String sReceptionDate = "";
			if(cReceptionDate != null)
				sReceptionDate = dfCellDate.format(cReceptionDate.getTime());

			Calendar cReveiwedDate = dsCurrentDataItem.getCalendar(iRowNum, "revieweddt");
			String  sReveiwedDate= "";
			if(cReveiwedDate != null)
				sReveiwedDate = dfCellDate.format(cReveiwedDate.getTime());

			Calendar cAnalysisStartingDate = dsCurrentDataItem.getCalendar(iRowNum, "start_testing_dt");
			String sAnalysisStartingDate = "";
			if(cAnalysisStartingDate != null)
				sAnalysisStartingDate = dfCellDate.format(cAnalysisStartingDate.getTime());

			Calendar cExtLabReceivedDt = dsCurrentDataItem.getCalendar(iRowNum, "u_extlab_receivedt");
			String sExtLabReceivedDt = "";
			if(cExtLabReceivedDt != null)
				sExtLabReceivedDt = dfCellDate.format(cExtLabReceivedDt.getTime());
			// SPECIFIC for SMILE_Ext_Lab_Template (XLS and XML) FRS_027a

			String sBrand = dsCurrentDataItem.getValue(iRowNum, "masterbrand", "");
			String sMasterSample = dsCurrentDataItem.getValue( iRowNum, "mastersample", "" );
			String sConfidential = dsCurrentDataItem.getValue( iRowNum, "confidential", "N" );
			String sMasterBatch = dsCurrentDataItem.getValue( iRowNum, "masterbatch","" );
			String sMasterProdSubType = dsCurrentDataItem.getValue( iRowNum, "masterprodsubtype", "" );
			String sMasterProdType = dsCurrentDataItem.getValue( iRowNum, "masterprodtype", "" );

			Calendar cProductionDate = dsCurrentDataItem.getCalendar(iRowNum, "productiondate");
			String sProductionDate = "";
			if(cProductionDate != null) {
				sProductionDate = dfCellDate.format( cProductionDate.getTime() );
			}

			Calendar cDlc = dsCurrentDataItem.getCalendar(iRowNum, "dlc");
			String sDlc = "";
			if(cDlc != null) {
				sDlc = dfCellDate.format( cDlc.getTime() );
			}

			int cCurrentColumn = iStartColumn++;

			hmSampleColumn.put(sCurrentSample, cCurrentColumn);

			//Main sheet
			int iStartRow = 18;

			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sCurrentSample, arrayCellStyle);
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sSampleDesc, arrayCellStyle);
			if(belongToSFR0070){ //FRS_027a
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sBrand, arrayCellStyle);
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sMasterSample, arrayCellStyle);
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sMasterBatch, arrayCellStyle);
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sMasterProdSubType, arrayCellStyle);
			}else{
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sSampleType, arrayCellStyle);
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, "", arrayCellStyle);
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sBatchId, arrayCellStyle);
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sProdDesc, arrayCellStyle);
			}

			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sERPCode, arrayCellStyle);
			if(belongToSFR0070){ //FRS_027a
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sMasterProdType, arrayCellStyle);
			}else{
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sProdType, arrayCellStyle);
			}
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sConsumerGroup, arrayCellStyle);
			if(belongToSFR0070){
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sProductionDate, arrayCellStyle);
			}else{
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sFamilyGroup, arrayCellStyle);
			}
			if(belongToSFR0070){
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sDlc, arrayCellStyle);
			}else{
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sMaterialGroup, arrayCellStyle);
			}
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, sSubFamily, arrayCellStyle);
			if(belongToSFR0070){ //FRS_027a
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sRequestedDate, arrayCellStyle);
			}else{
				setCellValue(maintSheet, cCurrentColumn, iStartRow++, sRequestDueDate, arrayCellStyle);
			}
			setCellValue(maintSheet, cCurrentColumn, iStartRow++, "", hashedBackgroundStyle);

			//Detail sheet
			iStartRow = 18;

			if(belongToSWW5002){
				cCurrentColumn -= aqualabOffsetOnDetail;
				setCellValue(detailSheet, cCurrentColumn, iStartRow++ - aqualabOffsetOnDetail, sExtLabReceivedDt, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++ - aqualabOffsetOnDetail, sLabReference, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++ - aqualabOffsetOnDetail, sCurrentSample, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++ - aqualabOffsetOnDetail, sReceptionDate, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++ - aqualabOffsetOnDetail, "", hashedBackgroundStyle);
			}
			else{
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, sLabReference, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, sCurrentSample, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, sSampleDesc, arrayCellStyle);
				if(belongToSFR0070){ //FRS 027_a
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sMasterSample, arrayCellStyle);
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sMasterBatch, arrayCellStyle);
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sMasterProdSubType, arrayCellStyle);
				}else{
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, "", arrayCellStyle);
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sBatchId, arrayCellStyle);
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sProdDesc, arrayCellStyle);
				}
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, sERPCode, arrayCellStyle);
				if(belongToSFR0070){ //FRS 027_a
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sMasterProdType, arrayCellStyle);
				}else{
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sProdType, arrayCellStyle);
				}
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, sConsumerGroup, arrayCellStyle);
				if(belongToSFR0070){
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sProductionDate, arrayCellStyle);
				}else{
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sFamilyGroup, arrayCellStyle);
				}
				if(belongToSFR0070){
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sDlc, arrayCellStyle);
				}else{
					setCellValue(detailSheet, cCurrentColumn, iStartRow++, sMaterialGroup, arrayCellStyle);
				}
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, sSubFamily, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, sRequestedDate, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, sReceptionDate, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, sReveiwedDate, arrayCellStyle);
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, "", arrayCellStyle);//Mantis : 15681
				setCellValue(detailSheet, cCurrentColumn, iStartRow++, "", hashedBackgroundStyle);
			}

		}

		info("Mapping sample/column, for main sheet or detail sheet and aqualab template : ", hmSampleColumn);
		info("Procedure ExportExternalLab.setSampleLevelInformation END");
	}


	/**
	 * Set value in cells of sheet titled 'External Work Order Detail'
	 * @param sheet1 The sheet titled 'External Work Order Detail'
	 * @param dsCurrentDataItem DataSet containing detail level information (analysis results, parameter details, ...)
	 * @throws SapphireException If exceptions occurs.
	 */
	private void setStaticValuesInDetailSheet(HSSFSheet sheet1, DataSet dsCurrentDataItem) throws SapphireException {
		info("Procedure ExportExternalLab.setStaticValuesInDetailSheet START");
		Logger.logDebug(this.getClass().getSimpleName(),"belongToSWW5002 :"+belongToSWW5002);
		Logger.logDebug(this.getClass().getSimpleName(),"belongToSFR0070 :"+belongToSFR0070);
		char cCurrentCol;
		int iCurrentRow;

		if(belongToSWW5002){
			cCurrentCol = 'I';
			iCurrentRow = 18 - aqualabOffsetOnDetail;
		}
		else{
			if ( !belongToSWW5002 && !belongToSFR0070 )
				cCurrentCol = 'N';
			else
				cCurrentCol = 'L';
			iCurrentRow = 18;
		}

		if(belongToSWW5002){
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Reception Date in External Lab", titleStyle);
		}

		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Lab Ref.", titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sample Id", titleStyle);

		if(!belongToSWW5002){
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sample Desc.", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Master Sample", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Batch num.", titleStyle);
			if(belongToSFR0070){ //FRS 027_a
				setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product Sub-type", titleStyle);
			}
			else{
				setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product Desc.", titleStyle);
			}
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product ERP Code", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product Type", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Consumer Group", titleStyle);

			if(belongToSFR0070){
				setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Production date", titleStyle);
			}else{
				setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Family Group", titleStyle);
			}
			if(belongToSFR0070){
				setCellValue(sheet1, cCurrentCol, iCurrentRow++, "DLC (Best before date)", titleStyle);
			}else{
				setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Material Group", titleStyle);
			}

			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sub-Family Group", titleStyle);
			if(belongToSFR0070){ //FRS 027_a
				setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Analysis requested date (yyyy-mm-dd)", titleStyle);
			}
			else{
				setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Expected starting date (yyyy-mm-dd)", titleStyle);
			}
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Received date (yyyy-mm-dd)", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Reviewed date (yyyy-mm-dd)", titleStyle);
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Start testing Date (yyyy-mm-dd)", titleStyle);
		}
		else{
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Reception date (yyyy-mm-dd)", titleStyle);
		}

		cCurrentCol = 'B';
		//iCurrentRow = 34;

		if( !belongToSWW5002){
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Analysis group / Analysis", titleStyle);
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Instance", titleStyle);
		}

		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Analysis", titleStyle);

		if( !belongToSWW5002){
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Version", titleStyle);
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Dataset", titleStyle);
		}
		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Method", titleStyle);

		if ( !belongToSWW5002 && !belongToSFR0070 )
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "External Lab Analysis Ref", titleStyle);

		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Parameter", titleStyle);

		if( !belongToSWW5002){
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Parameter type", titleStyle);
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Replicate", titleStyle);
		}

		if ( !belongToSWW5002 && !belongToSFR0070 )
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "External Lab Parameter Ref", titleStyle);

		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Cas N°", titleStyle);

		if(belongToSWW5002){
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "LOQ", titleStyle);
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "17025 Accreditation", titleStyle);
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Start Testing Date", titleStyle);
		}

		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Units", titleStyle);

		info("Procedure ExportExternalLab.setStaticValuesInDetailSheet END");
	}


	/**
	 * Set value in cells of sheet titled 'External Work Order Main'
	 * @param dsWOInfo DataSet containing work order level information (address, contacts, notes, ...)
	 * @throws SapphireException If exceptions occurs.
	 */
	private void setStaticValuesInMainSheet(DataSet dsWOInfo) throws SapphireException {
		info("Procedure ExportExternalLab.setStaticValuesInMainSheet START");

		char cCurrentCol = 'B';
		int iCurrentRow = 19;

		HSSFSheet sheet1 = maintSheet;

		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Person To Contact", titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "rqster_cbu_contact", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, new StringBuilder("Phone: ").append(dsWOInfo.getValue(0, "rqster_cbu_phone", "")).toString(), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, new StringBuilder("Fax: ").append(dsWOInfo.getValue(0, "rqster_cbu_fax", "")).toString(), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "rqster_cbu_mail", ""), null);

		//Report Address
		cCurrentCol = 'D';
		iCurrentRow = 0;

		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Report Address", titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "requester_contact", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "report_contact_address1", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "report_contact_address2", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, new StringBuilder(dsWOInfo.getValue(0, "report_contact_postal_code", "")).append(", ").append(dsWOInfo.getValue(0, "report_contact_city", "")).toString(), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "report_contact_country", ""), null);

		//Billing Address
		cCurrentCol = 'F';
		iCurrentRow = 0;

		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Billing Address", titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "billing_dpt_desc2", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "billing_address1", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "billing_address2", ""), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, new StringBuilder(dsWOInfo.getValue(0, "billing_postal_code", "")).append(", ").append(dsWOInfo.getValue(0, "billing_city", "")).toString(), null);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "billing_country", ""), null);

		if ( !belongToSWW5002 && !belongToSFR0070 )
			cCurrentCol = 'N';
		else
			cCurrentCol = 'L';
		iCurrentRow = 18;

		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sample Id", titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sample Desc.", titleStyle);
		if(belongToSFR0070){
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Brand", titleStyle);
		}else{
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sample Type", titleStyle);
		}
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Master Sample", titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Batch num.", titleStyle);
		if(belongToSFR0070){
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product Sub-type", titleStyle);
		}else{
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product Desc.", titleStyle);
		}
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product ERP Code", titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Product Type", titleStyle);
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Consumer Group", titleStyle);
		if(belongToSFR0070){
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Production date", titleStyle);
		} else {
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Family Group", titleStyle);
		}
		if(belongToSFR0070){
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "DLC (Best before date)", titleStyle);
		} else {
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Material Group", titleStyle);
		}
		setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Sub-Family Group", titleStyle);
		if(belongToSFR0070){
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Analysis requested date (yyyy-mm-dd)", titleStyle);
		}else{
			setCellValue(sheet1, cCurrentCol, iCurrentRow++, "Requester due date (yyyy-mm-dd)", titleStyle);
		}

		cCurrentCol = 'B';
		iCurrentRow = 31;  // Changed by R. AHMED, Mantis 0020363

		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Analysis group / Analysis", titleStyle);
		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Instance", titleStyle);
		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Analysis", titleStyle);
		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Version", titleStyle);
		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Dataset", titleStyle);
		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Method", titleStyle);

		if ( !belongToSWW5002 && !belongToSFR0070 )
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "External Lab Analysis Ref", titleStyle);

		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Parameter", titleStyle);
		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Parameter type", titleStyle);
		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Replicate", titleStyle);

		if ( !belongToSWW5002 && !belongToSFR0070 )
			setCellValue(sheet1, cCurrentCol++, iCurrentRow, "External Lab Parameter Ref", titleStyle);

		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Cas N°", titleStyle);
		setCellValue(sheet1, cCurrentCol++, iCurrentRow, "Cost (EUR)", titleStyle);


		info("Procedure ExportExternalLab.setStaticValuesInMainSheet END");
	}


	/**
	 * Set value for cells common to sheets titled 'External Work Order Main' and 'External Work Order Detail'.
	 * @param sheet The sheet where values must be set.
	 * @param dsWOInfo DataSet containing values to set.
	 * @throws SapphireException If exceptions occur.
	 */
	private void setSheetsCommonValue(HSSFSheet sheet, DataSet dsWOInfo) throws SapphireException {
		info("Procedure ExportExternalLab.setSheetsCommonValue START...");
		Logger.logDebug(this.getClass().getSimpleName(),"sheet :"+sheet.getSheetName());
		Logger.logDebug(this.getClass().getSimpleName(),"belongToSWW5002 :"+belongToSWW5002);
		char cCurrentCol = 'B';
		int iCurrentRow = 6;

		boolean aqualabSpecificDetailSheet = sheet == detailSheet && belongToSWW5002;
		boolean notAqualabSpecific = ! aqualabSpecificDetailSheet;

		setCellValue(sheet, cCurrentCol, 1, "DANONE", danoneStyle);

		if(aqualabSpecificDetailSheet){
			iCurrentRow = 5;
		}
		else{
			setCellValue(sheet, cCurrentCol, iCurrentRow, "Date (yyyy-mm-dd)", titleStyle);
			setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dfCellDate.format(dsWOInfo.getCalendar(0, "rq_createdt").getTime()), null);
		}

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Work order number", titleStyle);
		setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "workorderid", ""), null);

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Request number", titleStyle);
		setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "requestid", ""), null);

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Created by", titleStyle);
		setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "request_creator", ""), null);

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Requester contact", titleStyle);
		setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "requester_contact", ""), null);

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Billing User", titleStyle);
		setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "billing_user", ""), null);

		if(notAqualabSpecific){
			setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Billing User Site", titleStyle);
			setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "billing_dpt_desc", ""), null);

			setCellValue(sheet, cCurrentCol, ++iCurrentRow, "VAT Number", titleStyle);
			setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "vat_number", ""), null);

			setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Billing Code", titleStyle);
			setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "billing_code", ""), null);

			setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Purchase Order", titleStyle);
			setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "purchase_order", ""), null);
		}

		setCellValue(sheet, cCurrentCol, ++iCurrentRow, "Fax Number", titleStyle);
		setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "requester_fax", ""), null);

		if(notAqualabSpecific){
			setCellValue(sheet, cCurrentCol, ++iCurrentRow, "E-mail", titleStyle);
			setCellValue(sheet, (char)(cCurrentCol+1), iCurrentRow, dsWOInfo.getValue(0, "requester_email", "")
					+ "; " + dsWOInfo.getValue(0, "backup_contact_mail", ""), null);
		}

		cCurrentCol = 'E';
		iCurrentRow = 0;
		setCellValue(sheet, cCurrentCol, iCurrentRow++, "Lab Address", titleStyle);
		setCellValue(sheet, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "labo_desc", ""), null);
		setCellValue(sheet, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "labo_address1", ""), null);
		setCellValue(sheet, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "labo_address2", ""), null);
		setCellValue(sheet, cCurrentCol, iCurrentRow++, new StringBuilder(dsWOInfo.getValue(0, "labo_postal_code", "")).append(", ").append(dsWOInfo.getValue(0, "labo_city", "")).toString(), null);
		setCellValue(sheet, cCurrentCol, iCurrentRow++, dsWOInfo.getValue(0, "labo_country", ""), null);

		info("Procedure ExportExternalLab.setSheetsCommonValue END");
	}




	/**
	 * Set a value in an excel cell. If given row or cell don't exist, they are created.
	 * @param sheet1 Sheet where set the value.
	 * @param iRowNum Row where set the value (0 based).
	 * @param iColNum Column where set the value (0 based).
	 * @param value Value to set.
	 * @param cellStyle Style to apply to cell.
	 * @return The cell for which value has been set.
	 * @throws SapphireException
	 */
	private HSSFCell setCellValue(HSSFSheet sheet1, int iColNum, int iRowNum, Object value, HSSFCellStyle cellStyle) throws SapphireException {

		String columnName = "";

		if(iRowNum > Integer.MAX_VALUE)error("Attempting to set value out of range in the excel sheet. Value for row ", iRowNum);
		if(iColNum > Short.MAX_VALUE)error("Attempting to set value out of range in the excel sheet. Value for column ", iColNum);

		int rowNum = iRowNum;
		short colNum = (short)(iColNum);

		int dividend = colNum + 1;
		int modulo;
		while (dividend > 0){
			modulo = (dividend - 1) % 26;
			columnName = (char)(65 + modulo) + columnName;
			dividend = (dividend - modulo) / 26;
		}
		info("Setting value '", value, "' in ", columnName, (rowNum+1));

		HSSFRow row = sheet1.getRow(rowNum);
		if(row == null)row = sheet1.createRow(rowNum);

		HSSFCell cell = row.getCell( colNum );
		if(cell == null)cell = row.createCell(colNum);

		HSSFRichTextString rts = new HSSFRichTextString(value.toString());
		cell.setCellValue(rts);

		if(cellStyle != null)cell.setCellStyle(cellStyle);

		return cell;
	}

	/**
	 * Set a value in an excel cell. If given row or cell don't exist, they are created.
	 * @param sheet1 Sheet where set the value.
	 * @param iRowNum Row where set the value (0 based).
	 * @param cColName Column where set the value. Must be between A and Z, in capital letter.
	 * @param value Value to set.
	 * @param cellStyle Style to apply to cell.
	 * @return The cell for which value has been set.
	 * @throws SapphireException
	 */
	private HSSFCell setCellValue(HSSFSheet sheet1, char cColName, int iRowNum, Object value, HSSFCellStyle cellStyle) throws SapphireException {

		if(cColName < 'A' || cColName > 'Z')error("Value out of bound for character ", cColName);

		return setCellValue(sheet1, cColName - 65, iRowNum, value, cellStyle);

	}


	/**
	 * Init variables common to all workorders. Retrieve informations from database.
	 * @throws SapphireException
	 */
	private void initVariables() throws SapphireException {

		Logger.logInfo("EXPORTEXTERNALLAB", "Method initVariables Start...");
		ap = getActionProcessor();
		dfFileNameDate = new SimpleDateFormat("yyyyMMddHHmm");
		dfCellDate = new SimpleDateFormat("yyyy-MM-dd");
		dec = new DecimalFormat(".##");

		if(connectionInfo != null){
			dfCellDate.setTimeZone(TimeZone.getTimeZone(connectionInfo.getTimeZone()));
		}

		if(connectionInfo == null)
			connectionInfo = new ConnectionInfo(this.getConnectionProcessor().getSapphireConnection());

		String site = connectionInfo.getDepartmentList();
		List<String> listOfSite = OpalUtil.toList(site, ";");

		Logger.logInfo("site = " + site);
		belongToSWW5002=listOfSite.contains("S-WW-5002");
		Logger.logDebug( this.getClass().getSimpleName(), "belongToSWW5002 = "+belongToSWW5002 );
		belongToSFR0070=listOfSite.contains("S-FR-0070");
		Logger.logDebug( this.getClass().getSimpleName(), "belongToSFR0070 = "+belongToSFR0070 );

		SafeSQL safeSQL = new SafeSQL();
		StringBuilder sqlVariables = new StringBuilder()
				.append("SELECT u_variablesid, value ")
				.append("FROM u_variables ")
				.append("WHERE u_variablesid IN ('ExportExternalLab', 'ExtLabWOFromMail') ");

		DataSet dsVariables = getQueryProcessor().getPreparedSqlDataSet( sqlVariables.toString(), safeSQL.getValues());
		Logger.logDebug( this.getClass().getSimpleName(), "dsVariables :" );
		Logger.logDebug( this.getClass().getSimpleName(), dsVariables );

		sOutputDir = dsVariables.getValue(dsVariables.findRow("u_variablesid=ExportExternalLab"), "value", "");
		sGlobalFromMail = dsVariables.getValue(dsVariables.findRow("u_variablesid=ExtLabWOFromMail"), "value", "");

		if(sOutputDir.length() == 0){
			throw new SapphireException("Please, set variable 'ExportExternalLab'.");
		}
		if(sGlobalFromMail.length() == 0){
			throw new SapphireException("Please, set variable 'ExtLabWOFromMail'.");
		}

		info("Procedure ExportExternalLab.initVariables END");

	}

	private void initVariablesPreview() throws SapphireException {

		Logger.logInfo("PreviewWO", "Method initVariables Start...");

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

		Logger.logInfo("site = " + site);
		belongToSWW5002=listOfSite.contains("S-WW-5002");
		Logger.logDebug( this.getClass().getSimpleName(), "belongToSWW5002 = "+belongToSWW5002 );
		belongToSFR0070=listOfSite.contains("S-FR-0070");
		Logger.logDebug( this.getClass().getSimpleName(), "belongToSFR0070 = "+belongToSFR0070 );

		SafeSQL safeSQL = new SafeSQL();
		StringBuilder sqlVariables = new StringBuilder()
				.append("SELECT u_variablesid, value ")
				.append("FROM u_variables ")
				.append("WHERE u_variablesid IN ('ExportExternalLab', 'ExtLabWOFromMail') " );
		DataSet dsVariables = getQueryProcessor().getPreparedSqlDataSet( sqlVariables.toString(), safeSQL.getValues() );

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
	 * @param o Message to write
	 */
	private void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString()).toString();

		Logger.logInfo("ExportExternalLab", msg);
	}




	/**
	 * Wrapper for throwing sapphire exception.
	 * @param objects Array of object. toString method is called to get message.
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
	 * @param objects Message to write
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

		//Title cell style
		HSSFFont fontHead = workBook.createFont();
		fontHead.setColor(HSSFFont.COLOR_NORMAL);
		fontHead.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
		fontHead.setFontName("Arial");
		fontHead.setFontHeightInPoints( (short) 10);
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

		//Hashed Background cell style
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

		//Value cell style
		HSSFFont fontValue = workBook.createFont();
		fontValue.setColor(HSSFFont.COLOR_NORMAL);
		fontValue.setFontName("Arial");
		fontValue.setFontHeightInPoints( (short) 10);
		valueStyle = workBook.createCellStyle();
		valueStyle.setFont(fontValue);

		//Array cell style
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

		//Array cell style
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

		//Result cell style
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


		//DANONE value style
		HSSFFont fontDANONE = workBook.createFont();
		fontDANONE.setColor(HSSFColor.BLUE.index);
		fontDANONE.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);
		fontDANONE.setFontName("Arial");
		fontDANONE.setFontHeight( (short) 12);
		fontDANONE.setFontHeightInPoints( (short) 12);
		danoneStyle = workBook.createCellStyle();
		danoneStyle.setFont(fontDANONE);

		// Setting StyleDate style
		dateStyle = workBook.createCellStyle();
		HSSFDataFormat format = workBook.createDataFormat();
		dateStyle.setDataFormat(format.getFormat("yyyy-mm-dd"));

	}


	// =======================  Add by Zliu, 12/28/2011

	/**
	 * Build xml workbook for a given work order id.
	 * @param sbFileName The output file name.
	 * @param dsWOInfo WorkOrder level informations.
	 * @param dsCurrentDataItem Informations about Dataq
	 * @throws Exception When exception occured.
	 */
	@SuppressWarnings("unchecked")
	private String createXMLFile( StringBuilder sbFileName, DataSet dsWOInfo, DataSet dsCurrentDataItem, DataSet dsSpecInfo) throws Exception {
		info("Procedure ExportExternalLab.createXMLFile START");

		StringBuilder xmlFilePath = new StringBuilder(sOutputDir).append(File.separator).append(sbFileName).append(".XML");

		CDATASection cdata = null;

		DocumentBuilder docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
		Document document = docBuilder.newDocument();

		//Create a node ORDER
		Element root = document.createElement("ORDER");
		root.setAttribute("xmlns:xsi","http://www.w3.org/2001/XMLSchema-instance");
		root.setAttribute("xmlns","http://www.aladin.com/2006");
		root.setAttribute("xsi:schemaLocation","http://www.aladin.com/2006 ELWDanone_v7.xsd");

		// === 1). Create a node LABORATORY
		createNodeLABORATORY(document, cdata, root, dsWOInfo);

		// === 2). Create a node BILLING
		createNodeBILLING(document, cdata, root, dsWOInfo);

		// === 3). Create a node node WORKODER
		createNodeWORKODER(document, cdata, root, dsWOInfo);

		// === 4). Create a node node DANONE_CONTACT
		createNodeDANONE_CONTACT(document, cdata, root, dsWOInfo);

		// === 5). Create a node WO_COMMENT
		Element wo_notes = document.createElement("WO_COMMENT");
		cdata = document.createCDATASection(dsCurrentDataItem.getValue(0, "wo_notes", ""));
		wo_notes.appendChild(cdata);
		root.appendChild(wo_notes);

		// === 6). Create a node WO_COST
		Element wo_cost = document.createElement("WO_COST");
		cdata = document.createCDATASection( dec.format(hmPriceBySample.get("WorkOrder")) );
		wo_cost.appendChild(cdata);
		root.appendChild(wo_cost);

		// === 7). Create nodes SAMPLE for one WORKODER
		for(String sCurrentSample : hsSampleList){

			Element sample = document.createElement("SAMPLE");
			root.appendChild(sample);

			int iRowNum = dsCurrentDataItem.findRow(new StringBuilder("sampleid=").append(sCurrentSample).toString());

			createNodeSample(document, cdata, sample, dsCurrentDataItem, iRowNum);

			// === 8). Create nodes Result for one SAMPLE
			HashMap<String, String> hmFilterBySample = new HashMap<String, String>();
			hmFilterBySample.put("sampleid", sCurrentSample);
			DataSet dsCurrentSampleInfo = dsCurrentDataItem.getFilteredDataSet(hmFilterBySample);

			dsCurrentSampleInfo.sort("workitemid A, workiteminstance A, sdidataseq A, sdidataitemseq A, paramlistid A, paramlistversionid A, variantid A, dataset A, paramid A, paramtype A, replicate A");
			Logger.logInfo("dsCurrentDataItem test: ");dsCurrentDataItem.showData();
			ArrayList<DataSet> alGroupedByWorkItem = dsCurrentSampleInfo.getGroupedDataSets("workitemid,workiteminstance");

			info("createXMLFile.dsCurrentSampleInfo ", dsCurrentSampleInfo);

			// Price of the worlitem if the analysis has been assigned through a workitem (cost display only  on the first line of the workitem),
			// price of the analysis in other case (cost display only on the first line of the analysis)
			for(DataSet dsCurrentWorkItem : alGroupedByWorkItem){

				boolean firstAnalsisOfWI = true;

				String sWIId =  dsCurrentWorkItem.getValue(0, "workitemid", "");
				info("createXMLFile.DataSet for workitem ", sWIId, ' ', dsCurrentWorkItem);

				boolean bSetWIPrice = false;
				// if workitemid is null for the analysis (analysis without workitem)
				boolean bWorkItemIdIsNull = true;
				String sPrice = "";

				if(sWIId.length() > 0){
					sPrice = dsCurrentWorkItem.getValue(0, "price_workitem", "0");
					bSetWIPrice = true;
					bWorkItemIdIsNull = false;
				}

				ArrayList<DataSet> alGroupedByAnalysis = dsCurrentWorkItem.getGroupedDataSets("paramlistid,paramlistversionid,variantid,dataset");

				for(DataSet dsCurrentAnalysis : alGroupedByAnalysis){

					info("createXMLFile.dsCurrentAnalysis ", dsCurrentAnalysis);
					// check the first parameter of one analysis(working for the analysis without workitem)
					boolean firstParameterOfOneAnalysis = true;

					ArrayList<DataSet> alGroupedByParamter = dsCurrentAnalysis.getGroupedDataSets("paramid,paramtype,replicate");


					for(DataSet dsCurrentDS : alGroupedByParamter){
						Logger.logDebug(this.getClass().getSimpleName(),"dsCurrentDS :"+dsCurrentDS.getRowCount());
						Logger.logDebug(this.getClass().getSimpleName(),dsCurrentDS);

						info("createXMLFile.DataSet filtered by paramlistid,paramlistversionid,dataset,variantid,paramid,paramtype,replicate : ", dsCurrentDS);

						createNodeResult(document, cdata, sample, dsCurrentDS, dsSpecInfo, firstAnalsisOfWI, sPrice, bSetWIPrice, bWorkItemIdIsNull, firstParameterOfOneAnalysis);

						firstAnalsisOfWI = false;
						firstParameterOfOneAnalysis = false;
					}
				}
			}
		}

		// Creation du fichier XML
		document.appendChild(root);
		FileOutputStream xml_out = new FileOutputStream(xmlFilePath.toString());

		TransformerFactory transformerFactory = TransformerFactory.newInstance();
		Transformer transformer = transformerFactory.newTransformer();
		DOMSource source = new DOMSource(document);
		StreamResult result = new StreamResult(xml_out);

		transformer.transform(source, result);


		info("Procedure ExportExternalLab.createXMLFile END");
		return xmlFilePath.toString();
	}


	/**
	 * Build xml for the part of LABORATORY
	 * @param document The document of the file.
	 * @param cdata CDATASection for the document .
	 * @param root Element for the file
	 * @param dsWOInfo WorkOrder level informations
	 * @throws Exception When exception occured.
	 */
	private void createNodeLABORATORY(Document document, CDATASection cdata, Element root, DataSet dsWOInfo) throws Exception{

		Element laboratory = document.createElement("LABORATORY");
		root.appendChild(laboratory);

		//Create a node LAB_DESC
		Element lab_desc = document.createElement("LAB_DESC");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "labo_desc", ""));
		lab_desc.appendChild(cdata);
		laboratory.appendChild(lab_desc);

		//Create a node LAB_DESC
		Element lab_address1 = document.createElement("LAB_ADDRESS1");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "labo_address1", ""));
		lab_address1.appendChild(cdata);
		laboratory.appendChild(lab_address1);


		//Create a node LAB_ADDRESS2
		Element labo_address2 = document.createElement("LAB_ADDRESS2");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "labo_address2", ""));
		labo_address2.appendChild(cdata);
		laboratory.appendChild(labo_address2);


		//Create a node LAB_POSTALCODE
		Element labo_postal_code = document.createElement("LAB_POSTALCODE");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "labo_postal_code", ""));
		labo_postal_code.appendChild(cdata);
		laboratory.appendChild(labo_postal_code);


		//Create a node LAB_CITY
		Element labo_city = document.createElement("LAB_CITY");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "labo_city", ""));
		labo_city.appendChild(cdata);
		laboratory.appendChild(labo_city);


		//Create a node LAB_COUNTRY
		Element labo_country = document.createElement("LAB_COUNTRY");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "labo_country", ""));
		labo_country.appendChild(cdata);
		laboratory.appendChild(labo_country);
	}


	/**
	 * Build xml for the part of LABORATORY
	 * @param document The document of the file.
	 * @param cdata CDATASection for the document .
	 * @param root Element for the file
	 * @param dsWOInfo WorkOrder level informations
	 * @throws Exception When exception occured.
	 */
	private void createNodeBILLING(Document document, CDATASection cdata, Element root, DataSet dsWOInfo) throws Exception{

		Element billing = document.createElement("BILLING");
		root.appendChild(billing);

		//Create a node BILLING_DESC
		Element billing_dpt_desc2 = document.createElement("BILLING_DESC");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "billing_dpt_desc2", ""));
		billing_dpt_desc2.appendChild(cdata);
		billing.appendChild(billing_dpt_desc2);


		//Create a node BILLING_ADDRESS1
		Element billing_address1 = document.createElement("BILLING_ADDRESS1");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "billing_address1", ""));
		billing_address1.appendChild(cdata);
		billing.appendChild(billing_address1);


		//Create a node BILLING_ADDRESS2
		Element billing_address2 = document.createElement("BILLING_ADDRESS2");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "billing_address2", ""));
		billing_address2.appendChild(cdata);
		billing.appendChild(billing_address2);


		//Create a node BILLING_POSTALCODE
		Element billing_postal_code = document.createElement("BILLING_POSTALCODE");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "billing_postal_code", ""));
		billing_postal_code.appendChild(cdata);
		billing.appendChild(billing_postal_code);


		//Create a node BILLING_CITY
		Element billing_city = document.createElement("BILLING_CITY");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "billing_city", ""));
		billing_city.appendChild(cdata);
		billing.appendChild(billing_city);


		//Create a node BILLING_COUNTRY
		Element billing_country = document.createElement("BILLING_COUNTRY");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "billing_country", ""));
		billing_country.appendChild(cdata);
		billing.appendChild(billing_country);
	}


	/**
	 * Build xml for the part of LABORATORY
	 * @param document The document of the file.
	 * @param cdata CDATASection for the document .
	 * @param root Element for the file
	 * @param dsWOInfo WorkOrder level informations
	 * @throws Exception When exception occured.
	 */
	private void createNodeWORKODER(Document document, CDATASection cdata, Element root, DataSet dsWOInfo) throws Exception{

		Element workoder = document.createElement("WORKODER");
		root.appendChild(workoder);

		//Create a node WO_DATE
		Element rq_createdt = document.createElement("WO_DATE");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "rq_createdt", ""));
		rq_createdt.appendChild(cdata);
		workoder.appendChild(rq_createdt);


		//Create a node WO_NUMBER
		Element workorderid = document.createElement("WO_NUMBER");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "workorderid", ""));
		workorderid.appendChild(cdata);
		workoder.appendChild(workorderid);


		//Create a node REQUEST_NUMBER
		Element requestid = document.createElement("REQUEST_NUMBER");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "requestid", ""));
		requestid.appendChild(cdata);
		workoder.appendChild(requestid);


		//Create a node REQUEST_CREATEBY
		Element request_creator = document.createElement("REQUEST_CREATEBY");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "request_creator", ""));
		request_creator.appendChild(cdata);
		workoder.appendChild(request_creator);


		//Create a node REQUESTER_CONTACT
		Element requester_contact = document.createElement("REQUESTER_CONTACT");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "requester_contact", ""));
		requester_contact.appendChild(cdata);
		workoder.appendChild(requester_contact);


		//Create a node BILLING_USER
		Element billing_user = document.createElement("BILLING_USER");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "billing_user", ""));
		billing_user.appendChild(cdata);
		workoder.appendChild(billing_user);


		//Create a node BILLING_SITE
		Element billing_dpt_desc = document.createElement("BILLING_SITE");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "billing_dpt_desc", ""));
		billing_dpt_desc.appendChild(cdata);
		workoder.appendChild(billing_dpt_desc);


		//Create a node VAT_NUMBER
		Element vat_number = document.createElement("VAT_NUMBER");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "vat_number", ""));
		vat_number.appendChild(cdata);
		workoder.appendChild(vat_number);


		//Create a node BILLING_CODE
		Element billing_code = document.createElement("BILLING_CODE");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "billing_code", ""));
		billing_code.appendChild(cdata);
		workoder.appendChild(billing_code);


		//Create a node PURCHASE_ORDER
		Element purchase_order = document.createElement("PURCHASE_ORDER");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "purchase_order", ""));
		purchase_order.appendChild(cdata);
		workoder.appendChild(purchase_order);


		//Create a node FAX_NUMBER
		Element requester_fax = document.createElement("FAX_NUMBER");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "requester_fax", ""));
		requester_fax.appendChild(cdata);
		workoder.appendChild(requester_fax);


		//Create a node EMAIL
		Element requester_email = document.createElement("EMAIL");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "requester_email", "") + "; " + dsWOInfo.getValue(0, "backup_contact_mail", ""));
		requester_email.appendChild(cdata);
		workoder.appendChild(requester_email);
	}



	/**
	 * Build xml for the part of LABORATORY
	 * @param document The document of the file.
	 * @param cdata CDATASection for the document .
	 * @param root Element for the file
	 * @param dsWOInfo WorkOrder level informations
	 * @throws Exception When exception occured.
	 */
	private void createNodeDANONE_CONTACT(Document document, CDATASection cdata, Element root, DataSet dsWOInfo) throws Exception{

		Element danone_contact = document.createElement("DANONE_CONTACT");
		root.appendChild(danone_contact);


		//Create a node CONTACT_DESC
		Element rqster_cbu_contact = document.createElement("CONTACT_DESC");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "rqster_cbu_contact", ""));
		rqster_cbu_contact.appendChild(cdata);
		danone_contact.appendChild(rqster_cbu_contact);


		//Create a node CONTACT_PHONE
		Element rqster_cbu_phone = document.createElement("CONTACT_PHONE");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "rqster_cbu_phone", ""));
		rqster_cbu_phone.appendChild(cdata);
		danone_contact.appendChild(rqster_cbu_phone);


		//Create a node CONTACT_FAX
		Element rqster_cbu_fax = document.createElement("CONTACT_FAX");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "rqster_cbu_fax", ""));
		rqster_cbu_fax.appendChild(cdata);
		danone_contact.appendChild(rqster_cbu_fax);


		//Create a node CONTACT_EMAIL
		Element rqster_cbu_mail = document.createElement("CONTACT_EMAIL");
		cdata = document.createCDATASection(dsWOInfo.getValue(0, "rqster_cbu_mail", ""));
		rqster_cbu_mail.appendChild(cdata);
		danone_contact.appendChild(rqster_cbu_mail);
	}



	/**
	 * Build xml for the part of LABORATORY
	 * @param document The document of the file.
	 * @param cdata CDATASection for the document .
	 * @param sample Element Sample for the file
	 * @param dsCurrentDataItem Informations about Dataq
	 * @param iRowNum the first rowid of the sample in the DataSet
	 * @throws Exception When exception occured.
	 */
	private void createNodeSample(Document document, CDATASection cdata, Element sample, DataSet dsCurrentDataItem, int iRowNum) throws Exception{

		//Create a node LAB_REF
		Element number_client = document.createElement("LAB_REF");
		cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "number_client", ""));
		number_client.appendChild(cdata);
		sample.appendChild(number_client);


		//Create a node SAMPLE_ID
		Element sampleid = document.createElement("SAMPLE_ID");
		cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "sampleid", ""));
		sampleid.appendChild(cdata);
		sample.appendChild(sampleid);


		//Create a node SAMPLE_DESC
		Element sampledesc = document.createElement("SAMPLE_DESC");
		cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "sampledesc", ""));
		sampledesc.appendChild(cdata);
		sample.appendChild(sampledesc);

		/**
		 * Added by IK 28/09/2012 Ticket FR2925
		 */
		//Create a node SAMPLE_DESC
		Element sampletype = document.createElement("SAMPLE_TYPE");
		if(belongToSFR0070){
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "masterbrand", ""));
		}else{
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "sampletypeid", ""));
		}
		sampletype.appendChild(cdata);
		sample.appendChild(sampletype);
		/**
		 * End Add by IK 28/09/2012 Ticket FR2925
		 */

		//Create a node BATCH_ID
		Element batchid = document.createElement("BATCH_ID");
		if(belongToSFR0070){//FRS_027a
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "masterbatch", ""));
		}else{
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "batchid", ""));
		}
		batchid.appendChild(cdata);
		sample.appendChild(batchid);

		if(!belongToSFR0070)
		{
			//Create a node ERP_CODE
			Element localerpno = document.createElement("LOCAL_ERP_NO");
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "ba_u_erp_code", ""));
			localerpno.appendChild(cdata);
			sample.appendChild(localerpno);
		}

		//Create a node PRODUCT_DESC
		Element productdesc = document.createElement("PRODUCT_DESC");
		if(belongToSFR0070){//FRS_027a
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "masterprodsubtype", ""));
		}else if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "productdesc", ""));
		else
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "productdesc2", ""));
		productdesc.appendChild(cdata);
		sample.appendChild(productdesc);

		if(belongToSFR0070){
			//Create a node MASTER_SAMPLE
			Element master_sample = document.createElement("MASTER_SAMPLE");
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "mastersample", ""));
			master_sample.appendChild(cdata);
			sample.appendChild(master_sample);
		}else{
			//Create a node U_ERPCODE
			Element u_erpnumber = document.createElement("U_ERPCODE");
			if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
				cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "u_erpnumber", ""));
			else
				cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "u_erpnumber2", ""));
			u_erpnumber.appendChild(cdata);
			sample.appendChild(u_erpnumber);
		}

		//Create a node PRODUCT_TYPE
		Element product_type = document.createElement("PRODUCT_TYPE");
		if(belongToSFR0070){//FRS_027a
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "masterprodtype", ""));
		}else if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "product_type", ""));
		else
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "product_type2", ""));
		product_type.appendChild(cdata);
		sample.appendChild(product_type);


		//Create a node CUSTOMER_GROUP
		Element consumer_group = document.createElement("CUSTOMER_GROUP");
		if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "consumer_group", ""));
		else
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "consumer_group2", ""));
		consumer_group.appendChild(cdata);
		sample.appendChild(consumer_group);

		if(belongToSFR0070) {
			//Create a node PRODUCTION_DATE
			Element production_dt = document.createElement("PRODUCTION_DATE");
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "productiondate", ""));
			production_dt.appendChild(cdata);
			sample.appendChild(production_dt);
		} else {
			//Create a node FAMILY_GROUP
			Element family_group = document.createElement("FAMILY_GROUP");
			if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
				cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "family_group", ""));
			else
				cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "family_group2", ""));
			family_group.appendChild(cdata);
			sample.appendChild(family_group);

		}

		if(belongToSFR0070) {
			//Create a node DLC
			Element dlc = document.createElement("DLC");
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "dlc", ""));
			dlc.appendChild(cdata);
			sample.appendChild(dlc);
		} else {
			//Create a node MATERIEL_GROUP
			Element material_group = document.createElement("MATERIEL_GROUP");
			if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
				cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "material_group", ""));
			else
				cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "material_group2", ""));
			material_group.appendChild(cdata);
			sample.appendChild(material_group);
		}

		//Create a node SUBFAMILY_GROUP
		Element sub_family_group = document.createElement("SUBFAMILY_GROUP");
		if( !dsCurrentDataItem.getString(iRowNum, "productid", "").equals("") )
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "sub_family_group", ""));
		else
			cdata = document.createCDATASection(dsCurrentDataItem.getValue(iRowNum, "sub_family_group2", ""));
		sub_family_group.appendChild(cdata);
		sample.appendChild(sub_family_group);


		//Create a node REQUESTEDDT
		Element expected_start_dt = document.createElement("REQUESTEDDT");
		Calendar cRequestDate = dsCurrentDataItem.getCalendar(iRowNum, "expected_start_dt");
		String sRequestDueDate = "";
		if(cRequestDate != null)
			sRequestDueDate = dfCellDate.format(cRequestDate.getTime());
		cdata = document.createCDATASection(sRequestDueDate);
		expected_start_dt.appendChild(cdata);
		sample.appendChild(expected_start_dt);


		//Create a node RECEIVEDT
		Element receiveddt = document.createElement("RECEIVEDT");
		Calendar cReceptionDate = dsCurrentDataItem.getCalendar(iRowNum, "receiveddt");
		String sReceptionDate = "";
		if(cReceptionDate != null)
			sReceptionDate = dfCellDate.format(cReceptionDate.getTime());
		cdata = document.createCDATASection(sReceptionDate);
		receiveddt.appendChild(cdata);
		sample.appendChild(receiveddt);


		//Create a node REVIEWEDDT
		Element revieweddt = document.createElement("REVIEWEDDT");
		Calendar cReveiwedDate = dsCurrentDataItem.getCalendar(iRowNum, "revieweddt");
		String  sReveiwedDate= "";
		if(cReveiwedDate != null)
			sReveiwedDate = dfCellDate.format(cReveiwedDate.getTime());
		cdata = document.createCDATASection(sReveiwedDate);
		revieweddt.appendChild(cdata);
		sample.appendChild(revieweddt);


		//Create a node START_TESTINGDT
		Element start_testing_dt = document.createElement("START_TESTINGDT");
		Calendar cAnalysisStartingDate = dsCurrentDataItem.getCalendar(iRowNum, "start_testing_dt");
		String sAnalysisStartingDate = "";
		if(cAnalysisStartingDate != null)
			sAnalysisStartingDate = dfCellDate.format(cAnalysisStartingDate.getTime());
		cdata = document.createCDATASection(sAnalysisStartingDate);
		start_testing_dt.appendChild(cdata);
		sample.appendChild(start_testing_dt);


		//Create a node SAMPLE_COST
		Element sample_cost = document.createElement("SAMPLE_COST");
		cdata = document.createCDATASection( dec.format(hmPriceBySample.get(dsCurrentDataItem.getValue(iRowNum, "sampleid", ""))) );
		sample_cost.appendChild(cdata);
		sample.appendChild(sample_cost);

	}

	/**
	 * Build xml for the part of LABORATORY
	 * @param document The document of the file.
	 * @param cdata CDATASection for the document .
	 * @param sample Element Sample for the file
	 * @param dsCurrentDS Informations about Data
	 * @param firstAnalsisOfWI the first analysis of one workitem
	 * @param sPrice the the price of workitem
	 * @param bSetWIPrice check the workitemid has the price
	 * @param bWorkItemIdIsNull check analysis without workitem
	 * @param firstParameterOfOneAnalysis the first parameter of one analysis
	 * @throws Exception When exception occured.
	 */
	private void createNodeResult(Document document, CDATASection cdata, Element sample, DataSet dsCurrentDS, DataSet dsSpecInfo, boolean firstAnalsisOfWI, String sPrice, boolean bSetWIPrice, boolean bWorkItemIdIsNull, boolean firstParameterOfOneAnalysis) throws Exception{

		Element resultat = document.createElement("RESULT");
		sample.appendChild(resultat);

		if(!belongToSFR0070)
		{
			createNodeSpecification(document, cdata, sample, resultat, dsCurrentDS, dsSpecInfo);
		}

		//Create a node WORKITEM
		Element workitemid = document.createElement("WORKITEM");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "workitemid", ""));
		workitemid.appendChild(cdata);
		resultat.appendChild(workitemid);


		//Create a node INSTANCE
		Element workiteminstance = document.createElement("INSTANCE");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "workiteminstance", ""));
		workiteminstance.appendChild(cdata);
		resultat.appendChild(workiteminstance);


		//Create a node LIST
		Element paramlistid = document.createElement("LIST");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "paramlistid", ""));
		paramlistid.appendChild(cdata);
		resultat.appendChild(paramlistid);


		//Create a node VERSION
		Element paramlistversionid = document.createElement("VERSION");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "paramlistversionid", ""));
		paramlistversionid.appendChild(cdata);
		resultat.appendChild(paramlistversionid);


		//Create a node DATASET
		Element dataset = document.createElement("DATASET");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "dataset", ""));
		dataset.appendChild(cdata);
		resultat.appendChild(dataset);


		//Create a node REF_METHOD
		Element variantid = document.createElement("REF_METHOD");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "variantid", ""));
		variantid.appendChild(cdata);
		resultat.appendChild(variantid);


		//Create a node PARAMETER
		Element paramid = document.createElement("PARAMETER");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "paramid", ""));
		paramid.appendChild(cdata);
		resultat.appendChild(paramid);


		//Create a node PARAMTYPE
		Element paramtype = document.createElement("PARAMTYPE");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "paramtype", ""));
		paramtype.appendChild(cdata);
		resultat.appendChild(paramtype);


		//Create a node REPLICATE
		Element replicate = document.createElement("REPLICATE");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "replicate", ""));
		replicate.appendChild(cdata);
		resultat.appendChild(replicate);

		if(!(belongToSFR0070 || belongToSWW5002)) {
			Logger.logDebug(this.getClass().getSimpleName(),"Create ExtLab Nodes START...");
			//Create a node EXTLAB_ANALYSISREF
			Element extlab_analysisref = document.createElement("EXTLAB_ANALYSISREF");
			cdata = document.createCDATASection(dsCurrentDS.getValue(0, "extlab_analysisref", ""));
			extlab_analysisref.appendChild(cdata);
			resultat.appendChild(extlab_analysisref);

			//Create a node EXTLAB_PARAMREF
			Element extlab_paramref = document.createElement("EXTLAB_PARAMREF");
			cdata = document.createCDATASection(dsCurrentDS.getValue(0, "extlab_paramref", ""));
			extlab_paramref.appendChild(cdata);
			resultat.appendChild(extlab_paramref);
			Logger.logDebug(this.getClass().getSimpleName(),"Create ExtLab Nodes END");
		}

		//Create a node NUM_CAS
		Element cas_nr = document.createElement("NUM_CAS");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "cas_nr", ""));
		cas_nr.appendChild(cdata);
		resultat.appendChild(cas_nr);


		//Create a node UNITS
		Element displayunits = document.createElement("UNITS");
		cdata = document.createCDATASection(dsCurrentDS.getValue(0, "displayunits", ""));
		displayunits.appendChild(cdata);
		resultat.appendChild(displayunits);


		//Create a node PRICE
		Element price = document.createElement("PRICE");
		String sPriceShow = "";

		if(bWorkItemIdIsNull){
			if(firstParameterOfOneAnalysis){
				sPriceShow = dsCurrentDS.getValue(0, "price", "");
			}
		}
		else{
			if(bSetWIPrice){
				if(firstAnalsisOfWI)
					sPriceShow =sPrice;
			}
			else{
				if(firstAnalsisOfWI)
					sPriceShow = dsCurrentDS.getValue(0, "price", "");
			}
		}


		info("createNodeResult : bSetWIPrice ", bSetWIPrice, " sPrice: ", sPrice, " firstAnalsisOfWI: ", firstAnalsisOfWI , " sPriceShow: ", sPriceShow);

		cdata = document.createCDATASection(sPriceShow);
		price.appendChild(cdata);
		resultat.appendChild(price);


		//Create a node Value
		Element value = document.createElement("VALUE");
		cdata = document.createCDATASection("");
		value.appendChild(cdata);
		resultat.appendChild(value);

	}

	private void createNodeSpecification(Document document, CDATASection cdata, Element sample, Element resultat, DataSet dsCurrentDS, DataSet dsSpecInfo) throws Exception{
		info("Procedure ExportExternalLab.createNodeSpecification START");

		String sSampleid = dsCurrentDS.getValue(0, "sampleid", "");
		String sParamListId = dsCurrentDS.getValue(0, "paramlistid", "");
		String sParamListVersionId = dsCurrentDS.getValue(0, "paramlistversionid", "");
		String sVariantId = dsCurrentDS.getValue(0, "variantid", "");
		String sDataSet = dsCurrentDS.getValue(0, "dataset", "");
		String sParamId = dsCurrentDS.getValue(0, "paramid", "");
		String sParamType = dsCurrentDS.getValue(0, "paramtype", "");

		String sSpecId = "";
		String sSpecVersionId = "";
		String sTarget = "";
		String sTmSpecLower = "";
		String sTmSpecUpper = "";
		String sWarningLower = "";
		String sWarningUpper = "";

		HashMap<String, String> hmFilter = new HashMap<>();
		hmFilter.put( "sampleid", sSampleid );
		hmFilter.put( "paramlistid", sParamListId );
		hmFilter.put( "paramlistversionid", sParamListVersionId );
		hmFilter.put( "variantid", sVariantId );
		hmFilter.put( "paramid", sParamId );
		hmFilter.put( "paramtype", sParamType );

		DataSet dsSpecInfoFiltered = dsSpecInfo.getFilteredDataSet( hmFilter );

		if(dsSpecInfoFiltered.getRowCount()>0) {
			sSpecId = dsSpecInfoFiltered.getValue(0, "specid", "");
			sSpecVersionId = dsSpecInfoFiltered.getValue(0, "specversionid", "");
		}

		hmFilter.put( "limittypeid", "TARGET SPEC" );

		dsSpecInfoFiltered = dsSpecInfo.getFilteredDataSet( hmFilter );

		if(dsSpecInfoFiltered.getRowCount()>0) {
			//sTarget = dsSpecInfoFiltered.getValue(0, "value1", "");
			if(dsSpecInfoFiltered.getValue(0, "unitid", "").length()>0){
				sTarget = new StringBuilder (dsSpecInfoFiltered.getValue(0, "operator1", ""))
						.append(dsSpecInfoFiltered.getValue(0, "value1", ""))
						.append(" "+dsSpecInfoFiltered.getValue(0, "unitid", "")).toString();
			}
			else{
				sTarget = new StringBuilder (dsSpecInfoFiltered.getValue(0, "operator1", ""))
						.append(dsSpecInfoFiltered.getValue(0, "value1", "")).toString();

			}

		}

		hmFilter.put( "limittypeid", "TM SPEC" );
		dsSpecInfoFiltered = dsSpecInfo.getFilteredDataSet( hmFilter );

		if(dsSpecInfoFiltered.getRowCount()>0) {
			if(dsSpecInfoFiltered.getValue(0, "unitid", "").length()>0){
				sTmSpecLower = new StringBuilder (dsSpecInfoFiltered.getValue(0, "operator1", ""))
						.append(dsSpecInfoFiltered.getValue(0, "value1", ""))
						.append(" "+dsSpecInfoFiltered.getValue(0, "unitid", "")).toString();
				sTmSpecUpper = new StringBuilder (dsSpecInfoFiltered.getValue(0, "operator2", ""))
						.append(dsSpecInfoFiltered.getValue(0, "value2", ""))
						.append(" "+dsSpecInfoFiltered.getValue(0, "unitid", "")).toString();
			}
			else{
				sTmSpecLower = new StringBuilder (dsSpecInfoFiltered.getValue(0, "operator1", ""))
						.append(dsSpecInfoFiltered.getValue(0, "value1", "")).toString();
				sTmSpecUpper = new StringBuilder (dsSpecInfoFiltered.getValue(0, "operator2", ""))
						.append(dsSpecInfoFiltered.getValue(0, "value2", "")).toString();
			}

		}

		hmFilter.put( "limittypeid", "WARNING SPEC" );
		dsSpecInfoFiltered = dsSpecInfo.getFilteredDataSet( hmFilter );

		if(dsSpecInfoFiltered.getRowCount()>0) {

			if(dsSpecInfoFiltered.getValue(0, "unitid", "").length()>0){
				sWarningLower = new StringBuilder (dsSpecInfoFiltered.getValue(0, "operator1", ""))
						.append(dsSpecInfoFiltered.getValue(0, "value1", ""))
						.append(" "+dsSpecInfoFiltered.getValue(0, "unitid", "")).toString();
				sWarningUpper = new StringBuilder (dsSpecInfoFiltered.getValue(0, "operator2", ""))
						.append(dsSpecInfoFiltered.getValue(0, "value2", ""))
						.append(" "+dsSpecInfoFiltered.getValue(0, "unitid", "")).toString();
			}
			else{
				sWarningLower = new StringBuilder (dsSpecInfoFiltered.getValue(0, "operator1", ""))
						.append(dsSpecInfoFiltered.getValue(0, "value1", "")).toString();
				sWarningUpper = new StringBuilder (dsSpecInfoFiltered.getValue(0, "operator2", ""))
						.append(dsSpecInfoFiltered.getValue(0, "value2", "")).toString();
			}

		}

		//Create a node SPECIFICATION
		Element specification = document.createElement("SPECIFICATION");
		specification.appendChild(cdata);
		resultat.appendChild(specification);

		//Create a node SPECIFICATIONID
		Element specificationid = document.createElement("SPECIFICATIONID");
		cdata = document.createCDATASection(sSpecId);
		specificationid.appendChild(cdata);
		specification.appendChild(specificationid);

		//Create a node SPECIFICATIONVERSIONID
		Element specificationversionid = document.createElement("SPECIFICATIONVERSIONID");
		cdata = document.createCDATASection(sSpecVersionId);
		specificationversionid.appendChild(cdata);
		specification.appendChild(specificationversionid);

		//Create a node TARGET
		Element target = document.createElement("TARGET");
		cdata = document.createCDATASection(sTarget);
		target.appendChild(cdata);
		specification.appendChild(target);

		//Create a node TMSPECLOWER
		Element tmspeclower = document.createElement("TMSPECLOWER");
		cdata = document.createCDATASection(sTmSpecLower);
		tmspeclower.appendChild(cdata);
		specification.appendChild(tmspeclower);

		//Create a node TMSPECUPPER
		Element tmspecupper = document.createElement("TMSPECUPPER");
		cdata = document.createCDATASection(sTmSpecUpper);
		tmspecupper.appendChild(cdata);
		specification.appendChild(tmspecupper);

		//Create a node WARNINGSPECLOWER
		Element warningspeclower = document.createElement("WARNINGSPECLOWER");
		cdata = document.createCDATASection(sWarningLower);
		warningspeclower.appendChild(cdata);
		specification.appendChild(warningspeclower);

		//Create a node WARNINGSPECUPPER
		Element warningspecupper = document.createElement("WARNINGSPECUPPER");
		cdata = document.createCDATASection(sWarningUpper);
		warningspecupper.appendChild(cdata);
		specification.appendChild(warningspecupper);

		info("Procedure ExportExternalLab.createNodeSpecification END");
	}

	private void setAnalysisLevelInformation(DataSet dsCurrentDataItem) throws SapphireException {
		info("Procedure ExportExternalLab.setAnalysisLevelInformation START");

		dsCurrentDataItem.sort("workitemid A, workiteminstance A, paramlistid A, paramlistversionid A, variantid A, dataset A, sdidataitemseq A, paramid A, paramtype A, replicate A");
		ArrayList<DataSet> GroupedByWI = dsCurrentDataItem.getGroupedDataSets("workitemid,workiteminstance");

		int [] iTabNumRows;

		if(belongToSWW5002)
			iTabNumRows = new int []{32, 23}; // Changed by R. AHMED, Mantis 0020363
		else
			iTabNumRows = new int []{32, 35}; // Changed by R. AHMED, Mantis 0020363

		hmPriceBySample = new HashMap<String, Float>();
		Set<String> key = hmSampleColumn.keySet();
		hmPriceBySample.put("WorkOrder", 0f);
		for (String sampleid : key) {
			hmPriceBySample.put(sampleid, 0f);
		}

		DataSet dsEmptyWorkItem = new DataSet();

		for(DataSet dsCurrentWI : GroupedByWI){

			Logger.logInfo("dsCurrentWI test: ");dsCurrentWI.showData();
			if(dsCurrentWI.getValue(0, "workitemid", "").length() == 0){
				dsEmptyWorkItem.copyRow(dsCurrentWI, -1, 1);
			}
			else {
				treatOneWorkItemOrOneAna(dsCurrentWI, iTabNumRows);
			}
		}
		if(dsEmptyWorkItem.getRowCount()>0)treatOneWorkItemOrOneAna(dsEmptyWorkItem, iTabNumRows);//Analysis without workitem must appear in last.*/

		setTotalPrice(iTabNumRows[0]);

		setNotesValue(dsCurrentDataItem, iTabNumRows);

		info("Procedure ExportExternalLab.setAnalysisLevelInformation END");
	}



}
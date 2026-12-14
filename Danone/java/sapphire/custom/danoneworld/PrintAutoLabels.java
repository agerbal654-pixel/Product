package sapphire.custom.danoneworld;

import java.io.File;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class PrintAutoLabels extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList properties) throws SapphireException {

		Logger.logInfo("PRINTAUTOLABELS", "Method PrintAutoLabels Starts...");

		try{

			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();

			String sDepartmentId = properties.getProperty("departmentid");
			String sSampleId = properties.getProperty("newsampleids");
			String sBatchId = properties.getProperty("batchid");

			if( sDepartmentId.equals("") ){
				StringBuffer sbSQL = new StringBuffer();
				sbSQL.append("SELECT s_batchid, securitydepartment ");
				sbSQL.append("FROM s_batch ");
				sbSQL.append("WHERE s_batchid = '").append(sBatchId).append("' ");
				DataSet dsDepartment = qp.getSqlDataSet(sbSQL.toString());
				if( Logger.isDebugEnabled() ){
					Logger.logDebug("PRINTAUTOLABELS", "dsDepartment:");
					dsDepartment.showData();
				}

				if( dsDepartment.getRowCount() == 0){
					Logger.logError("PRINTAUTOLABELS", "No department found for the batch!");
					return;
				}
				sDepartmentId = dsDepartment.getString(0, "securitydepartment", "");
			}

			String sReportId = checkFlagAndReport(sDepartmentId);
			if ( !sReportId.equals("") )
				checkProductAndGenerateReport(sBatchId, sReportId, sDepartmentId, sSampleId);
			else
				Logger.logDebug("PRINTAUTOLABELS", "reportID equals to null or sample label automatically are not checked");

		}
		catch(ActionException e){
			Logger.logError("PRINTAUTOLABELS", e.getMessage());
		}

	}

	//Added By SM 120529_FRS_Bamboo_Bledina_V.8.0.docx	paragraphe 3.7
	/*
	 * Check if “Samples Label Automatically” flag is checked and if a “Report ID” is defined for the batch site (S_BATCH – SECURITYDEPARTMENT) then continue.
	 */
	private String checkFlagAndReport(String sDepartmentId){

		Logger.logInfo("PRINTAUTOLABELS", "Method checkFlagAndReport Start...");

		StringBuilder reportIDversion = new StringBuilder();

		//Get Samples Label Flag and Report Id defined
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT u_printlabel, u_reportid, u_reportversionid ");
		sbSQL.append("FROM department ");
		sbSQL.append("WHERE departmentid = '").append(sDepartmentId).append("' ");
		DataSet dsDepartmentBatch = qp.getSqlDataSet(sbSQL.toString());
		if( Logger.isDebugEnabled() ){
			Logger.logDebug("PRINTAUTOLABELS", "dsDepartmentBatch:");
			dsDepartmentBatch.showData();
		}
		String sFlag = dsDepartmentBatch.getString(0, "u_printlabel", "");
		String sReportID = dsDepartmentBatch.getString(0, "u_reportid", "");
		String sReportVersion = dsDepartmentBatch.getString(0, "u_reportversionid", "");

		if(sFlag.equals("Y") ){
			if (!sReportID.equals("") && !sReportVersion.equals("")){
				reportIDversion.append(sReportID).append(";").append(sReportVersion);
			}
		}
		Logger.logInfo("PRINTAUTOLABELS", "Method checkFlagAndReport End... reportIDversion= "+ reportIDversion);
		return reportIDversion.toString();
	}

	/*
	 * Step 2: If the type of the product linked to the batch = “Raw Material” or “Packs” and
	 * if the status of this product equals “Active” or “New Product Launch” or “Trial” then continue
	 *
	 * If continue:
	 * Step 3: Generate report defined at Organization level for all samples linked to the batch. The report is automatically generated as file posted on a dedicated directory.
	 */
	private void checkProductAndGenerateReport(String sBatchId, String sReportId, String sDepartmentId, String sSampleId) throws SapphireException{

		Logger.logInfo("PRINTAUTOLABELS", "Method checkProductAndGenerateReport Start...");

		//Get product
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT productstage as status, u_producttype ");
		sbSQL.append("FROM s_product ");
		sbSQL.append("WHERE s_productid in (select productid from s_batch where s_batchid = '").append(sBatchId).append("') ");
		DataSet dsProductBatch = qp.getSqlDataSet(sbSQL.toString());
		if( Logger.isDebugEnabled() ){
			Logger.logDebug("PRINTAUTOLABELS", "dsProductBatch:");
			dsProductBatch.showData();
		}
		String sProductType = dsProductBatch.getString(0, "u_producttype", "");
		String sStatus = dsProductBatch.getString(0, "status", "");

		if ((sProductType.equals("Raw Material") || sProductType.equals("Packs")) &&
				(sStatus.equals("Active") || sStatus.equals("New product launch") || sStatus.equals("Trial"))){

			if( !sSampleId.equalsIgnoreCase("") ){
				String directory = getVariables();
				StringBuilder sFileNameDir = new StringBuilder(directory).append(File.separatorChar);
				generatereport(sFileNameDir, "PDF" , sReportId, sSampleId, sDepartmentId);
			}
			else{
				Logger.logDebug("PRINTAUTOLABELS", "No samples linked to the batch!");
			}
		}

		Logger.logInfo("PRINTAUTOLABELS", "Method checkProductAndGenerateReport End...");

	}

	private void generatereport(StringBuilder sFileNameDir, String sFiletype, String sReportId, String sample, String siteBatch) throws SapphireException{

		Logger.logInfo("OpenBatch", "Method generatereport Start...");

		ap = this.getActionProcessor();

		Date now = new Date();
		DateFormat df = new SimpleDateFormat ("yyyyMMddHHmmss" );
		String currentTime = df.format(now);
		Logger.logInfo("PRINTAUTOLABELS", "-----------------currentTime : " + currentTime);

		String sapPlantCode=siteBatch.substring(siteBatch.length()-4, siteBatch.length());
		Logger.logInfo("PRINTAUTOLABELS", "-----------------sapPlantCode : " + sapPlantCode);

		ActionBlock generateReportInvoice = new ActionBlock();
		String actionName="";

		String[] report= sReportId.split(";");
		String sFileName = new StringBuilder(sFileNameDir).append(sapPlantCode).append("_").append(currentTime).append(".pdf").toString();

		Logger.logInfo("PRINTAUTOLABELS", "-----------------sFileName : " + sFileName);

		actionName="GenerateReport";
		generateReportInvoice.setAction(actionName,"GenerateReport","1");
		generateReportInvoice.setActionProperty(actionName,"destination","file");
		generateReportInvoice.setActionProperty(actionName,"filename", sFileName);
		generateReportInvoice.setActionProperty(actionName,"filetype", sFiletype);
		generateReportInvoice.setActionProperty(actionName,"reportid", report[0]);
		generateReportInvoice.setActionProperty(actionName,"reportversionid", report[1]);
		generateReportInvoice.setActionProperty(actionName,"param1", sample);
		ap.processActionBlock(generateReportInvoice);

		Logger.logInfo("PRINTAUTOLABELS", "Method generatereport End...");

	}

	private String getVariables() throws SapphireException{

		Logger.logInfo("PRINTAUTOLABELS", "Method getVariables Start...");

		//Search Variable where report generated will be stocked
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT u_variablesid as variableid, value AS variablevalue ");
		sbSQL.append("FROM u_variables ");
		sbSQL.append("WHERE u_variablesid IN ('PrintLabelDirectory') ");
		DataSet dsDirectoryId = qp.getSqlDataSet(sbSQL.toString());

		if( dsDirectoryId.getRowCount() != 1 )
			throw new SapphireException("Variables PrintLabelDirectory not found");

		String variableValues= dsDirectoryId.getString(0, "variablevalue", "");
		File fDirectory = new File(variableValues);
		if( !fDirectory.isDirectory() ){
			throw new SapphireException(new StringBuffer(variableValues).append(" is not a directory! Changed the variable PrintLabelDirectory.").toString());
		}

		Logger.logInfo("PRINTAUTOLABELS", "Method getVariables End... variableValues = "+ variableValues);
		return variableValues;
	}
	//END Added By SM 120529_FRS_Bamboo_Bledina_V.8.0.docx	paragraphe 3.7

}

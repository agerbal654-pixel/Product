package sapphire.custom.danoneworld.importxls;


import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;

import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFRow;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;


/**
 * <p>Title:  Import Specification</p>
 * <p>Description: Permit to import specification defined in the uploaded file (.xlsx) (cf. FRS BAmboo with the value "G-10931") </p>
 *
 * @version <BR>Company: SPLIMS
 * 			<BR>$Author: dsoares $
 *          <BR>$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/importxls/ImportSpecification.java,v $
 *          <BR>$version: 1.0 $
 *          <BR>$Date: 2021/07/30 07:14:19 $
 */
public class ImportSpecification extends BaseAction{
	
	private DataSet dsSpec;
	private DataSet dsSpecLimitType;
	private DataSet dsSpecParamItems;
	private DataSet dsSpecParamLimits;
	private DataSet dsErrorParamItem;
	private static String __Analyse_NOTEXIST="Following parameters defined in SpecParamItems tab don't exist in database :";
	private static String __ParamLimit_NOTEXIST="Following parameters defined in SpecParamLimits tab are not defined in SpecParamItems tab :";
	private StringBuffer sSpecSkipped=new StringBuffer("");
	private String sClassName = this.getClass().getSimpleName();



	
	public void processAction(PropertyList props) throws SapphireException {

		try{

			Logger.logInfo(sClassName, "Action ImportSpecification Start...");
		

			String sUploadedfiles = props.getProperty("uploadedfiles","");
			
			if(sUploadedfiles.equals("")){
				throw new SapphireException("Uploaded file not found.");
			}if(StringUtil.split(sUploadedfiles,";").length>1){
				throw new SapphireException("More than one file have been uploaded.");
			}
			
			//check file extension
			String sExtension = sUploadedfiles.substring(sUploadedfiles.lastIndexOf("."));
		    if (!sExtension.equalsIgnoreCase(".XLSX")) {
		    	throw new SapphireException("Uploaded file must be an \"XLSX\" file.");
		    }
		    
		    initDataSet();
		    readFile(sUploadedfiles);
		    checkParamList();
			if(dsErrorParamItem.getRowCount()>0){
				String sErrorMsg=setErrorMsg();
				throw new SapphireException(sErrorMsg);
			}else{
				updateDataBase();
				StringBuffer sbSuccessMessage=new StringBuffer("Operation Successful");
				if(sSpecSkipped.length()>0){
					sbSuccessMessage.append("<BR>").append(sSpecSkipped);
				}
				props.setProperty("msg", sbSuccessMessage.toString());
			}
			Logger.logInfo(sClassName,"=================== END ImportSpecification ");

		}catch (SapphireException sapph_e){
            Logger.logError("UpdRequestDueDate",(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
            throw new SapphireException(sClassName,(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
        }
		catch(IOException io){
			Logger.logError("UpdRequestDueDate",(new StringBuffer("IOException - ").append(io.getMessage())).toString());
            throw new SapphireException(sClassName,(new StringBuffer("IOException - ").append(io.getMessage())).toString());
		}
		catch (Exception e) {
            Logger.logError("UpdRequestDueDate",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
            throw new SapphireException(sClassName,(new StringBuffer("Exception - ").append(e.getMessage())).toString());
        }

	}

	/**
	 * Initialisation if different DataSet used during the import
	 * @throws SapphireException
	 */
	private void initDataSet() throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method initDataSet Start...");
		
		dsSpec=new DataSet();
		dsSpec.addColumn("specid",DataSet.STRING);
		dsSpec.addColumn("specversionid",DataSet.STRING);
		dsSpec.addColumn("specdesc",DataSet.STRING);
		dsSpec.addColumn("specdesc",DataSet.STRING);
		dsSpec.addColumn("specoptions",DataSet.STRING);
		dsSpec.addColumn("notes",DataSet.STRING);
		dsSpec.addColumn("templateflag",DataSet.STRING);
		dsSpec.addColumn("versionstatus",DataSet.STRING);
		dsSpec.addColumn("ruletypeflag",DataSet.STRING);
		dsSpec.addColumn("spectypeflag",DataSet.STRING);
		dsSpec.addColumn("u_global_local",DataSet.STRING);
		dsSpec.addColumn("u_num_version",DataSet.STRING);
		dsSpec.addColumn("u_local_status",DataSet.STRING);
		dsSpec.addColumn("u_noregulatory",DataSet.STRING);
		dsSpec.addColumn("securityuser",DataSet.STRING);
		dsSpec.addColumn("securitydepartment",DataSet.STRING);
		dsSpec.addColumn("u_regulatorylevel",DataSet.STRING);
		dsSpec.addColumn("u_type",DataSet.STRING);
		dsSpec.addColumn("u_origin",DataSet.STRING);
		dsSpec.addColumn("activeflag",DataSet.STRING);
		dsSpec.addColumn("defaultcondition",DataSet.STRING);
		dsSpec.addColumn("embeddedflag",DataSet.STRING);
		dsSpec.addColumn("alreadyexist",DataSet.STRING);
		
		dsSpecLimitType=new DataSet();
		dsSpecLimitType.addColumn("specid",DataSet.STRING);
		dsSpecLimitType.addColumn("specversionid",DataSet.STRING);
		dsSpecLimitType.addColumn("limittypesequence",DataSet.STRING);
		dsSpecLimitType.addColumn("limittypeid",DataSet.STRING);
		dsSpecLimitType.addColumn("condition",DataSet.STRING);
		dsSpecLimitType.addColumn("operator1default",DataSet.STRING);
		dsSpecLimitType.addColumn("operator2default",DataSet.STRING);
		dsSpecLimitType.addColumn("operator1display",DataSet.STRING);
		dsSpecLimitType.addColumn("operator2display",DataSet.STRING);
		dsSpecLimitType.addColumn("value1display",DataSet.STRING);
		dsSpecLimitType.addColumn("value2display",DataSet.STRING);
		dsSpecLimitType.addColumn("separatordisplay",DataSet.STRING);
		
		
		dsSpecParamItems=new DataSet();
		dsSpecParamItems.addColumn("specid",DataSet.STRING);
		dsSpecParamItems.addColumn("specversionid",DataSet.STRING);
		dsSpecParamItems.addColumn("paramlistid",DataSet.STRING);
		dsSpecParamItems.addColumn("paramlistversionid",DataSet.STRING);
		dsSpecParamItems.addColumn("variantid",DataSet.STRING);
		dsSpecParamItems.addColumn("paramid",DataSet.STRING);
		dsSpecParamItems.addColumn("paramtype",DataSet.STRING);
		dsSpecParamItems.addColumn("unitsid",DataSet.STRING);
		dsSpecParamItems.addColumn("allowanyparamlistflag",DataSet.STRING);
		dsSpecParamItems.addColumn("datatypes",DataSet.STRING);
		dsSpecParamItems.addColumn("entrysdcid",DataSet.STRING);
		dsSpecParamItems.addColumn("entryreftypeid",DataSet.STRING);
		dsSpecParamItems.addColumn("usersequence",DataSet.STRING);
		dsSpecParamItems.addColumn("displayformat",DataSet.STRING);
		dsSpecParamItems.addColumn("reportflag",DataSet.STRING);
		dsSpecParamItems.addColumn("transformrule",DataSet.STRING);
		dsSpecParamItems.addColumn("limitlabel",DataSet.STRING);
		dsSpecParamItems.addColumn("limittyperule",DataSet.STRING);
		dsSpecParamItems.addColumn("roudingprecision",DataSet.STRING);
		dsSpecParamItems.addColumn("roudingfunction",DataSet.STRING);
		
		dsSpecParamLimits=new DataSet();
		dsSpecParamLimits.addColumn("specid",DataSet.STRING);
		dsSpecParamLimits.addColumn("specversionid",DataSet.STRING);
		dsSpecParamLimits.addColumn("paramlistid",DataSet.STRING);
		dsSpecParamLimits.addColumn("paramlistversionid",DataSet.STRING);
		dsSpecParamLimits.addColumn("variantid",DataSet.STRING);
		dsSpecParamLimits.addColumn("paramid",DataSet.STRING);
		dsSpecParamLimits.addColumn("paramtype",DataSet.STRING);
		dsSpecParamLimits.addColumn("limittypesequence",DataSet.STRING);
		dsSpecParamLimits.addColumn("operator1",DataSet.STRING);
		dsSpecParamLimits.addColumn("operator2",DataSet.STRING);
		dsSpecParamLimits.addColumn("value1",DataSet.STRING);
		dsSpecParamLimits.addColumn("value2",DataSet.STRING);
		dsSpecParamLimits.addColumn("unitsid",DataSet.STRING);
		dsSpecParamLimits.addColumn("datatypes",DataSet.STRING);
		dsSpecParamLimits.addColumn("notes",DataSet.STRING);
		dsSpecParamLimits.addColumn("value1num",DataSet.STRING);
		dsSpecParamLimits.addColumn("value2num",DataSet.STRING);
		
		dsErrorParamItem=new DataSet();
		dsErrorParamItem.addColumn("paramlistid",DataSet.STRING);
		dsErrorParamItem.addColumn("paramlistversionid",DataSet.STRING);
		dsErrorParamItem.addColumn("variantid",DataSet.STRING);
		dsErrorParamItem.addColumn("paramid",DataSet.STRING);
		dsErrorParamItem.addColumn("paramtype",DataSet.STRING);
		dsErrorParamItem.addColumn("errortype",DataSet.STRING);
		
		Logger.logInfo(sClassName, "Action ImportSpecification method initDataSet End...");
	}
	
	
	private void readFile(String sUploadedfiles) throws SapphireException, IOException{
		
	
		Logger.logInfo(sClassName, "Action ImportSpecification method readFile Start...");
		InputStream in=null;
		try{
			in = new FileInputStream(sUploadedfiles);
		}catch(FileNotFoundException fnf){
			throw new SapphireException("Uploaded File not found");
		}
		XSSFWorkbook wb = new XSSFWorkbook(in);
		
		readSheetSpec(wb);
		checkSpecDuplicateLine();
		checkSpecAlreadyExist();
		checkSpecMandatoryValue();
		readSheetSpecLimitType(wb);
		readSheetSpecParamItems(wb);
		readSheetSpecParamLimits(wb);
		
		Logger.logInfo(sClassName, "Action ImportSpecification method readFile End...");
	
	}
	
	
	/**
	 * Read all info in Sheet Name "SPEC" (non case sensitive) and put the value in DataSet dsSPec 
	 * @param wb
	 * @throws SapphireException
	 */
	private void readSheetSpec(XSSFWorkbook wb) throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method readSheetSpec Start...");
		
		int iIndexSpec=wb.getSheetIndex("SPEC");
		if(wb.getSheetIndex("SPEC")<0){
			throw new SapphireException("Sheet \"SPEC\" not found in the uploaded file.");
		}
		
		XSSFSheet sheet = wb.getSheetAt(iIndexSpec);
		
		for(int i = 1 ; i < sheet.getLastRowNum()+1 ; i++){

			XSSFRow XLSXRow = sheet.getRow(i);
			Logger.logInfo(sClassName, "XLSXRow.getLastCellNum() "+XLSXRow.getLastCellNum());
			/*if(!(XLSXRow.getLastCellNum()>=31)){
				throw new SapphireException("Sheet \"SPEC\" not have enough valid column in line "+i+".");
			}*/
			int iRow=dsSpec.addRow();
			dsSpec.setString(iRow,"specid",XLSXRow.getCell(0) == null ? "" : getXSSFCellString(XLSXRow.getCell(0)));
			dsSpec.setString(iRow,"specversionid",XLSXRow.getCell(1) == null ? "" : getXSSFCellString(XLSXRow.getCell(1)));
			dsSpec.setString(iRow,"specdesc",XLSXRow.getCell(2) == null ? "" : getXSSFCellString(XLSXRow.getCell(2)));
			dsSpec.setString(iRow,"specoptions",XLSXRow.getCell(3) == null ? "" : getXSSFCellString(XLSXRow.getCell(3)));
			dsSpec.setString(iRow,"notes",XLSXRow.getCell(5) == null ? "" : getXSSFCellString(XLSXRow.getCell(5)));
			dsSpec.setString(iRow,"templateflag","N");
			dsSpec.setString(iRow,"versionstatus","P");
			dsSpec.setString(iRow,"ruletypeflag",XLSXRow.getCell(17) == null ? "" : getXSSFCellString(XLSXRow.getCell(17)));
			dsSpec.setString(iRow,"spectypeflag",XLSXRow.getCell(18) == null ? "" : getXSSFCellString(XLSXRow.getCell(18)));
			dsSpec.setString(iRow,"u_global_local",XLSXRow.getCell(19) == null ? "" : getXSSFCellString(XLSXRow.getCell(19)));
			dsSpec.setString(iRow,"u_num_version",XLSXRow.getCell(20) == null ? "" : getXSSFCellString(XLSXRow.getCell(20)));
			dsSpec.setString(iRow,"u_local_status",XLSXRow.getCell(21) == null ? "" : getXSSFCellString(XLSXRow.getCell(21)));
			dsSpec.setString(iRow,"u_noregulatory",XLSXRow.getCell(22) == null ? "" : getXSSFCellString(XLSXRow.getCell(22)));
			dsSpec.setString(iRow,"securityuser",XLSXRow.getCell(23) == null ? "" : getXSSFCellString(XLSXRow.getCell(23)));
			dsSpec.setString(iRow,"securitydepartment",XLSXRow.getCell(24) == null ? "" : getXSSFCellString(XLSXRow.getCell(24)));
			dsSpec.setString(iRow,"u_regulatorylevel",XLSXRow.getCell(25) == null ? "" : getXSSFCellString(XLSXRow.getCell(25)));
			dsSpec.setString(iRow,"u_type",XLSXRow.getCell(26) == null ? "" : getXSSFCellString(XLSXRow.getCell(26)));
			dsSpec.setString(iRow,"u_origin",XLSXRow.getCell(27) == null ? "" : getXSSFCellString(XLSXRow.getCell(27)));
			dsSpec.setString(iRow,"activeflag","Y");
			dsSpec.setString(iRow,"defaultcondition",XLSXRow.getCell(30) == null ? "" : getXSSFCellString(XLSXRow.getCell(30)));
			dsSpec.setString(iRow,"embeddedflag",XLSXRow.getCell(31) == null ? "" : getXSSFCellString(XLSXRow.getCell(31)));
			
		}
			
		Logger.logDebug(sClassName,new StringBuffer("********CUSTOM INFO: DataSet dsSpec : \n").append(dsSpec).toString());
					
		Logger.logInfo(sClassName, "Action ImportSpecification method readSheetSpec End...");
		
	}
	
	
	/**
	 * Read all info in Sheet Name "SPECLIMITTYPE" (non case sensitive) and put the value in DataSet dsSpecLimitType if specid/version is not already exist in database
	 * @param wb
	 * @throws SapphireException
	 */
	private void readSheetSpecLimitType(XSSFWorkbook wb) throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method readSheetSpecLimitType Start...");
		HashMap<String,String> hmFilter;
		
		int iIndexSpec=wb.getSheetIndex("SPECLIMITTYPE");
		
		if(wb.getSheetIndex("SPEC")<0){
			throw new SapphireException("Sheet \"SPECLIMITTYPE\" not found in the uploaded file.");
		}
		
		XSSFSheet sheet = wb.getSheetAt(iIndexSpec);
		
		hmFilter=new HashMap<String,String>();
		for(int i = 1 ; i < sheet.getLastRowNum()+1 ; i++){
			
			XSSFRow XLSXRow = sheet.getRow(i);
			Logger.logDebug(sClassName, new StringBuffer("***CUSTOM INFO XLSXRow.getLastCellNum() ").append(XLSXRow.getLastCellNum()).toString());
			
			//check if line is not on a spec already existing in database , if yes, skip the line
			hmFilter.put("specid",XLSXRow.getCell(0) == null ? "" : getXSSFCellString(XLSXRow.getCell(0)));
			hmFilter.put("specversionid",XLSXRow.getCell(1) == null ? "" : getXSSFCellString(XLSXRow.getCell(1)));
			hmFilter.put("alreadyexist","N");
			
			int iRowFound=dsSpec.findRow(hmFilter);
			Logger.logDebug(sClassName, new StringBuffer("***CUSTOM INFO  line ").append(i).append(": spec (").append(hmFilter.get("specid")).append(", vers : ").append(hmFilter.get("specversionid")).append(") already exist (-1=no, else oui)? " ).append(iRowFound).toString());
			
			if(iRowFound>-1){
				int iRow=dsSpecLimitType.addRow();
				dsSpecLimitType.setString(iRow,"specid",XLSXRow.getCell(0) == null ? "" : getXSSFCellString(XLSXRow.getCell(0)));
				dsSpecLimitType.setString(iRow,"specversionid",XLSXRow.getCell(1) == null ? "" : getXSSFCellString(XLSXRow.getCell(1)));
				dsSpecLimitType.setString(iRow,"limittypesequence",XLSXRow.getCell(2) == null ? "" : getXSSFCellString(XLSXRow.getCell(2)));
				dsSpecLimitType.setString(iRow,"limittypeid",XLSXRow.getCell(3) == null ? "" : getXSSFCellString(XLSXRow.getCell(3)));

				if(dsSpecLimitType.getValue(iRow,"specid","").equals("")||dsSpecLimitType.getValue(iRow,"specversionid","").equals("")
						||dsSpecLimitType.getValue(iRow,"limittypesequence","").equals("")||dsSpecLimitType.getValue(iRow,"limittypeid","").equals("")){
					throw new SapphireException("In Sheet \"SPECLIMITTYPE\" line "+i+", some mandatory columns are empty.");
				}
			}	
		}
		
		String sLimitTypeids=OpalUtil.getUniqueValues(dsSpecLimitType.getColumnValues("limittypeid", ";"), ";");
		StringBuffer sbSQL=new StringBuffer("");
		sbSQL.append("SELECT limittypeid,condition, operator1default,operator2default,operator1display,operator2display,value1display, value2display, separatordisplay ");
		sbSQL.append("FROM limittype ");
		sbSQL.append("WHERE limittype.limittypeid IN ('").append(sLimitTypeids.replaceAll(";","','")).append("') ");
		DataSet dsLimittype=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		hmFilter=new HashMap<String,String>();
		for(int i=0;i<dsSpecLimitType.getRowCount();i++){
			hmFilter.put("limittypeid",dsSpecLimitType.getString(i,"limittypeid",""));
			DataSet dsOneLimittype=dsLimittype.getFilteredDataSet(hmFilter);
			
			if(dsOneLimittype.getRowCount()>0){
				dsSpecLimitType.setString(i,"condition",dsOneLimittype.getValue(0,"condition",sapphire.action.BaseAction.NULL));
				dsSpecLimitType.setString(i,"operator1default",dsOneLimittype.getValue(0,"operator1default",sapphire.action.BaseAction.NULL));
				dsSpecLimitType.setString(i,"operator2default",dsOneLimittype.getValue(0,"operator2default",sapphire.action.BaseAction.NULL));
				dsSpecLimitType.setString(i,"operator1display",dsOneLimittype.getValue(0,"operator1display",sapphire.action.BaseAction.NULL));
				dsSpecLimitType.setString(i,"operator2display",dsOneLimittype.getValue(0,"operator2display",sapphire.action.BaseAction.NULL));
				dsSpecLimitType.setString(i,"value1display",dsOneLimittype.getValue(0,"value1display",sapphire.action.BaseAction.NULL));
				dsSpecLimitType.setString(i,"value2display",dsOneLimittype.getValue(0,"value2display",sapphire.action.BaseAction.NULL));
				dsSpecLimitType.setString(i,"separatordisplay",dsOneLimittype.getValue(0,"separatordisplay",sapphire.action.BaseAction.NULL));
			}else{
				throw new SapphireException(new StringBuffer("In Sheet \"SPECLIMITTYPE\", Limit Type \"").append(dsSpecLimitType.getString(i,"limitypeid","")).append("\" doesn't exist in database.").toString());
			}
		}
		
		
		Logger.logDebug(sClassName,new StringBuffer("********CUSTOM INFO: DataSet dsSpecLimitType : \n").append(dsSpecLimitType).toString());
					
		Logger.logInfo(sClassName, "Action ImportSpecification method readSheetSpecLimitType End...");
		
	}
	
	
	/**
	 * Read all info in Sheet Name "SPECPARAMITEMS" (non case sensitive) and put the value in DataSet dsSpecParamItems if specid/version is not already exist in database
	 * @param wb
	 * @throws SapphireException
	 */
	private void readSheetSpecParamItems(XSSFWorkbook wb) throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method readSheetSpecParamItems Start...");
		HashMap<String,String> hmFilter;
		int iIndexSpec=wb.getSheetIndex("SPECPARAMITEMS");
		if(wb.getSheetIndex("SPEC")<0){
			throw new SapphireException("Sheet \"SPECPARAMITEMS\" not found in the uploaded file.");
		}
		
		XSSFSheet sheet = wb.getSheetAt(iIndexSpec);
		hmFilter=new HashMap<String,String>();
		for(int i = 1 ; i < sheet.getLastRowNum()+1 ; i++){

			XSSFRow XLSXRow = sheet.getRow(i);
			Logger.logDebug(sClassName, new StringBuffer("***CUSTOM INFO XLSXRow.getLastCellNum() ").append(XLSXRow.getLastCellNum()).toString());
			
			//check if line is not on a spec already existing in database , if yes, skip the line
			hmFilter.put("specid",XLSXRow.getCell(0) == null ? "" : getXSSFCellString(XLSXRow.getCell(0)));
			hmFilter.put("specversionid",XLSXRow.getCell(1) == null ? "" : getXSSFCellString(XLSXRow.getCell(1)));
			hmFilter.put("alreadyexist","N");
			
			int iRowFound=dsSpec.findRow(hmFilter);
			Logger.logDebug(sClassName, new StringBuffer("***CUSTOM INFO  line ").append(i).append(": spec (").append(hmFilter.get("specid")).append(", vers : ").append(hmFilter.get("specversionid")).append(") already exist (-1=no, else oui)? " ).append(iRowFound).toString());
			
			if(iRowFound>-1){

				int iRow=dsSpecParamItems.addRow();

				dsSpecParamItems.setString(iRow,"specid",XLSXRow.getCell(0) == null ? "" : getXSSFCellString(XLSXRow.getCell(0)));
				dsSpecParamItems.setString(iRow,"specversionid",XLSXRow.getCell(1) == null ? "" : getXSSFCellString(XLSXRow.getCell(1)));
				dsSpecParamItems.setString(iRow,"paramlistid",XLSXRow.getCell(2) == null ? "" : getXSSFCellString(XLSXRow.getCell(2)));
				dsSpecParamItems.setString(iRow,"paramlistversionid",XLSXRow.getCell(3) == null ? "" : getXSSFCellString(XLSXRow.getCell(3)));
				dsSpecParamItems.setString(iRow,"variantid",XLSXRow.getCell(4) == null ? "" : getXSSFCellString(XLSXRow.getCell(4)));
				dsSpecParamItems.setString(iRow,"paramid",XLSXRow.getCell(5) == null ? "" : getXSSFCellString(XLSXRow.getCell(5)));
				dsSpecParamItems.setString(iRow,"paramtype",XLSXRow.getCell(6) == null ? "" : getXSSFCellString(XLSXRow.getCell(6)));
				dsSpecParamItems.setString(iRow,"unitsid",XLSXRow.getCell(7) == null ? "" : getXSSFCellString(XLSXRow.getCell(7)));
				dsSpecParamItems.setString(iRow,"allowanyparamlistflag",XLSXRow.getCell(8) == null ? "" : getXSSFCellString(XLSXRow.getCell(8)));
				dsSpecParamItems.setString(iRow,"datatypes",XLSXRow.getCell(9) == null ? "" : getXSSFCellString(XLSXRow.getCell(9)));
				dsSpecParamItems.setString(iRow,"entrysdcid",XLSXRow.getCell(10) == null ? "" : getXSSFCellString(XLSXRow.getCell(10)));
				dsSpecParamItems.setString(iRow,"entryreftypeid",XLSXRow.getCell(11) == null ? "" : getXSSFCellString(XLSXRow.getCell(11)));
				dsSpecParamItems.setString(iRow,"usersequence",XLSXRow.getCell(12) == null ? "" : getXSSFCellString(XLSXRow.getCell(12)));
				dsSpecParamItems.setString(iRow,"displayformat",XLSXRow.getCell(16) == null ? "" : getXSSFCellString(XLSXRow.getCell(16)));
				dsSpecParamItems.setString(iRow,"reportflag",XLSXRow.getCell(17) == null ? "" : getXSSFCellString(XLSXRow.getCell(17)));
				dsSpecParamItems.setString(iRow,"transformrule",XLSXRow.getCell(24) == null ? "" : getXSSFCellString(XLSXRow.getCell(24)));
				dsSpecParamItems.setString(iRow,"limitlabel",XLSXRow.getCell(25) == null ? "" : getXSSFCellString(XLSXRow.getCell(25)));
				dsSpecParamItems.setString(iRow,"limittyperule",XLSXRow.getCell(26) == null ? "" : getXSSFCellString(XLSXRow.getCell(26)));
				dsSpecParamItems.setString(iRow,"roudingprecision",XLSXRow.getCell(27) == null ? "" : getXSSFCellString(XLSXRow.getCell(27)));
				dsSpecParamItems.setString(iRow,"roudingfunction",XLSXRow.getCell(28) == null ? "" : getXSSFCellString(XLSXRow.getCell(28)));


				if(dsSpecParamItems.getValue(iRow,"specid","").equals("")||dsSpecParamItems.getValue(iRow,"specversionid","").equals("")
						||dsSpecParamItems.getValue(iRow,"paramlistid","").equals("")||dsSpecParamItems.getValue(iRow,"paramlistversionid","").equals("")||dsSpecParamItems.getValue(iRow,"variantid","").equals("")
						||dsSpecParamItems.getValue(iRow,"paramid","").equals("")||dsSpecParamItems.getValue(iRow,"paramtype","").equals("")||dsSpecParamItems.getValue(iRow,"datatypes","").equals("")){
					throw new SapphireException("In Sheet \"SPECPARAMITEMS\" line "+i+", some mandatory columns are empty.");
				}
			}
			
			
		}
		
		Logger.logDebug(sClassName,new StringBuffer("********CUSTOM INFO: DataSet dsSpecParamItems : \n").append(dsSpecParamItems).toString());
					
		Logger.logInfo(sClassName, "Action ImportSpecification method readSheetSpecParamItems End...");
		
	}
	
	
	/**
	 * Read all info in Sheet Name "SPECPARAMITEMS" (non case sensitive) and put the value in DataSet dsSpecParamLimits if specid/version is not already exist in database
	 * @param wb
	 * @throws SapphireException
	 */
	private void readSheetSpecParamLimits(XSSFWorkbook wb) throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method readSheetSpecParamLimits Start...");
		HashMap<String,String> hmFilter;
		
		int iIndexSpec=wb.getSheetIndex("SPECPARAMLIMITS");
		if(wb.getSheetIndex("SPEC")<0){
			throw new SapphireException("Sheet \"SPECPARAMLIMITS\" not found in the uploaded file.");
		}
		
		XSSFSheet sheet = wb.getSheetAt(iIndexSpec);
		hmFilter=new HashMap<String,String>();
		for(int i = 1 ; i < sheet.getLastRowNum()+1 ; i++){

			XSSFRow XLSXRow = sheet.getRow(i);
			Logger.logDebug(sClassName, new StringBuffer("***CUSTOM INFO XLSXRow.getLastCellNum() ").append(XLSXRow.getLastCellNum()).toString());
			
			//check if line is not on a spec already existing in database , if yes, skip the line
			hmFilter.put("specid",XLSXRow.getCell(0) == null ? "" : getXSSFCellString(XLSXRow.getCell(0)));
			hmFilter.put("specversionid",XLSXRow.getCell(1) == null ? "" : getXSSFCellString(XLSXRow.getCell(1)));
			hmFilter.put("alreadyexist","N");
			
			int iRowFound=dsSpec.findRow(hmFilter);
			Logger.logDebug(sClassName, new StringBuffer("***CUSTOM INFO  line ").append(i).append(": spec (").append(hmFilter.get("specid")).append(", vers : ").append(hmFilter.get("specversionid")).append(") already exist (-1=no, else oui)? " ).append(iRowFound).toString());
			
			if(iRowFound>-1){
				int iRow=dsSpecParamLimits.addRow();

				dsSpecParamLimits.setString(iRow,"specid",XLSXRow.getCell(0) == null ? "" : getXSSFCellString(XLSXRow.getCell(0)));
				dsSpecParamLimits.setString(iRow,"specversionid",XLSXRow.getCell(1) == null ? "" : getXSSFCellString(XLSXRow.getCell(1)));
				dsSpecParamLimits.setString(iRow,"paramlistid",XLSXRow.getCell(2) == null ? "" : getXSSFCellString(XLSXRow.getCell(2)));
				dsSpecParamLimits.setString(iRow,"paramlistversionid",XLSXRow.getCell(3) == null ? "" : getXSSFCellString(XLSXRow.getCell(3)));
				dsSpecParamLimits.setString(iRow,"variantid",XLSXRow.getCell(4) == null ? "" : getXSSFCellString(XLSXRow.getCell(4)));
				dsSpecParamLimits.setString(iRow,"paramid",XLSXRow.getCell(5) == null ? "" : getXSSFCellString(XLSXRow.getCell(5)));
				dsSpecParamLimits.setString(iRow,"paramtype",XLSXRow.getCell(6) == null ? "" : getXSSFCellString(XLSXRow.getCell(6)));
				dsSpecParamLimits.setString(iRow,"limittypesequence",XLSXRow.getCell(7) == null ? "" : getXSSFCellString(XLSXRow.getCell(7)));
				dsSpecParamLimits.setString(iRow,"operator1",XLSXRow.getCell(8) == null ? "" : getXSSFCellString(XLSXRow.getCell(8)));
				dsSpecParamLimits.setString(iRow,"operator2",XLSXRow.getCell(9) == null ? "" : getXSSFCellString(XLSXRow.getCell(9)));
				dsSpecParamLimits.setString(iRow,"value1",XLSXRow.getCell(10) == null ? "" : getXSSFCellString(XLSXRow.getCell(10)));
				dsSpecParamLimits.setString(iRow,"value2",XLSXRow.getCell(11) == null ? "" : getXSSFCellString(XLSXRow.getCell(11)));
				dsSpecParamLimits.setString(iRow,"unitsid",XLSXRow.getCell(12) == null ? "" : getXSSFCellString(XLSXRow.getCell(12)));
				dsSpecParamLimits.setString(iRow,"datatypes",XLSXRow.getCell(13) == null ? "" : getXSSFCellString(XLSXRow.getCell(13)));
				dsSpecParamLimits.setString(iRow,"notes",XLSXRow.getCell(15) == null ? "" : getXSSFCellString(XLSXRow.getCell(15)));
				dsSpecParamLimits.setString(iRow,"value1num",XLSXRow.getCell(25) == null ? "" : getXSSFCellString(XLSXRow.getCell(25)));
				dsSpecParamLimits.setString(iRow,"value2num",XLSXRow.getCell(26) == null ? "" : getXSSFCellString(XLSXRow.getCell(26)));



				if(dsSpecParamLimits.getValue(iRow,"specid","").equals("")||dsSpecParamLimits.getValue(iRow,"specversionid","").equals("")
						||dsSpecParamLimits.getValue(iRow,"paramlistid","").equals("")||dsSpecParamLimits.getValue(iRow,"paramlistversionid","").equals("")||dsSpecParamLimits.getValue(iRow,"variantid","").equals("")
						||dsSpecParamLimits.getValue(iRow,"paramid","").equals("")||dsSpecParamLimits.getValue(iRow,"paramtype","").equals("")
						||dsSpecParamLimits.getValue(iRow,"limittypesequence","").equals("")){
					throw new SapphireException("In Sheet \"SPECPARAMLIMITS\" line "+i+", some mandatory columns are empty.");
				}
			}
			
		}
		
		Logger.logDebug(sClassName,new StringBuffer("********CUSTOM INFO: DataSet dsSpecParamLimits : \n").append(dsSpecParamLimits).toString());
					
		Logger.logInfo(sClassName, "Action ImportSpecification method readSheetSpecParamLimits End...");
		
	}
	
	/**
	 * Method to read a Cell and return a String Value
	 * @param exlCell
	 * @return
	 */
	private String getXSSFCellString(XSSFCell exlCell){
		Logger.logDebug(sClassName, "Action ImportSpecification method getXSSFCellString Start...");
		SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		SimpleDateFormat sdf2 = new SimpleDateFormat("dd/MM/yyyy hh:mm");
		DecimalFormat df = new DecimalFormat("00");
		String sCellStringValue = "";

		if( exlCell == null )
			sCellStringValue = "";

		else if( exlCell.getCellType() == XSSFCell.CELL_TYPE_NUMERIC ){
			XSSFCellStyle exlStyle = exlCell.getCellStyle();

			if(    exlStyle.getDataFormatString().equalsIgnoreCase("d-mmm-yy")
					|| exlStyle.getDataFormatString().equalsIgnoreCase("m/d/yy") 
					|| exlStyle.getDataFormatString().equalsIgnoreCase("dd/mm/yy")
					|| exlStyle.getDataFormatString().equalsIgnoreCase("dd/mm/yyyy")){

				sCellStringValue = sdf.format(exlCell.getDateCellValue());

			}

			else if( exlStyle.getDataFormatString().equalsIgnoreCase("m/d/yy h:mm") )
				sCellStringValue = sdf2.format(exlCell.getDateCellValue());
			else if( exlStyle.getDataFormatString().equalsIgnoreCase("h:mm") ){
				double dCellDouble = exlCell.getNumericCellValue();
				int iHour = (int) ( dCellDouble * 24 );
				double dMinutes = Math.round( ( dCellDouble * 24 - iHour ) * 60 );
				sCellStringValue = (new StringBuffer(df.format(iHour)).append(":").append(df.format(dMinutes))).toString();
			}
			else{
				String value = String.valueOf(exlCell.getNumericCellValue());
				sCellStringValue = value.endsWith(".0") ? value.substring(0, value.length()-2) : value;
			}

		}

		else if( exlCell.getCellType() == XSSFCell.CELL_TYPE_STRING )
			sCellStringValue = ( exlCell.getRichStringCellValue() ).toString();

		else if( exlCell.getCellType() == XSSFCell.CELL_TYPE_FORMULA ){
			if( exlCell.getCachedFormulaResultType() == XSSFCell.CELL_TYPE_NUMERIC ){
				XSSFCellStyle exlStyle = exlCell.getCellStyle();

				if(    exlStyle.getDataFormatString().equalsIgnoreCase("d-mmm-yy")
						|| exlStyle.getDataFormatString().equalsIgnoreCase("m/d/yy")
						|| exlStyle.getDataFormatString().equalsIgnoreCase("dd/mm/yy")
						|| exlStyle.getDataFormatString().equalsIgnoreCase("dd/mm/yyyy")
						|| exlStyle.getDataFormatString().equalsIgnoreCase("m/d/yy h:mm") ){
					sCellStringValue = sdf.format(exlCell.getDateCellValue());
				}
				else if( exlStyle.getDataFormatString().equalsIgnoreCase("h:mm") ){
					double dCellDouble = exlCell.getNumericCellValue();
					int iHour = (int) ( dCellDouble * 24 );
					double dMinutes = Math.round( ( dCellDouble * 24 - iHour ) * 60 );
					sCellStringValue = (new StringBuffer(df.format(iHour)).append(":").append(df.format(dMinutes))).toString();
				}
				else{
					String value = String.valueOf(exlCell.getNumericCellValue());
					sCellStringValue = value.endsWith(".0") ? value.substring(0, value.length()-2) : value;
				}
			}
			else if( exlCell.getCachedFormulaResultType() == XSSFCell.CELL_TYPE_STRING )
				sCellStringValue = "" + exlCell.getRichStringCellValue();
		}
		Logger.logDebug(sClassName, new StringBuffer("****CUSTOM INFO: sCellStringValue.trim() = ").append(sCellStringValue.trim()).toString());
		Logger.logDebug(sClassName, "Action ImportSpecification method getXSSFCellString End ...");
		return sCellStringValue.trim();
	}
	
	
	/**
	 * Check if a spec is not duplicate in Tab Spec
	 * @throws SapphireException
	 */
	@SuppressWarnings("rawtypes")
	private void checkSpecDuplicateLine() throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method checkSpecDuplicateLine Start ...");
		dsSpec.sort("specid,specversionid");
		ArrayList alSpec=dsSpec.getGroupedDataSets("specid,specversionid");
		for(int i=0;i<alSpec.size();i++){
			DataSet dsOneSpec=(DataSet)alSpec.get(i);
			if(dsOneSpec.getRowCount()>1){
				throw new SapphireException(new StringBuffer("In tab \"SPEC\", this specification is duplicate : specid = ").append(dsOneSpec.getValue(0, "specid","")).append(", version = ").append(dsOneSpec.getValue(0, "specversionid","")).toString());
			}
		}
		
		Logger.logInfo(sClassName, "Action ImportSpecification method checkSpecDuplicateLine End ...");
	}
	
	
	/**
	 * Check in database if Specid not already exist in database
	 * @throws SapphireException
	 */
	private void checkSpecAlreadyExist() throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method checkSpecAlreadyExist Start ...");
		HashMap <String,String> hmFilter = new HashMap<String,String>();
		boolean isSpecExist=false;
		String sDistinctSpec=OpalUtil.getUniqueValues(dsSpec.getColumnValues("specid", ";"), ";");
		StringBuffer sbSQL=new StringBuffer("");
		sbSQL.append("SELECT specid, specversionid ");
		sbSQL.append("FROM spec ");
		sbSQL.append("WHERE specid IN ('").append(sDistinctSpec.replaceAll(";","','")).append("') ");
		DataSet dsSpecDataBase=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		for(int i=0;i<dsSpec.getRowCount();i++){
			hmFilter.put("specid",dsSpec.getValue(i,"specid",""));
			hmFilter.put("specversionid",dsSpec.getValue(i,"specversionid",""));
			int iRowFound=dsSpecDataBase.findRow(hmFilter);
			if(iRowFound<0){
				dsSpec.setString(i,"alreadyexist","N");
			}else{
				dsSpec.setString(i,"alreadyexist","Y");
				if(!isSpecExist){
					sSpecSkipped.append("Following specifications are been skipped because already exist in database : <BR>");
				}
				sSpecSkipped.append(" - specid/version : ").append(dsSpec.getValue(i,"specid","")).append("/").append(dsSpec.getValue(i,"specversionid","")).append(".<BR>");
				isSpecExist=true;
			}
		}
		
		
		Logger.logInfo(sClassName, "Action ImportSpecification method checkSpecAlreadyExist End ...");
	}
	
	/**
	 * Check Mandatory Value in dsSpec
	 * @throws SapphireException
	 */
	private void checkSpecMandatoryValue() throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method checkSpecAlreadyExist End ...");
		StringBuffer sbSQL;
		HashMap <String,String> hmFilterDepartment = new HashMap<String,String>();
		HashMap <String,String> hmFilterUser = new HashMap<String,String>();
		int iRowFound;
		String sDistinctSecurityDepartment=OpalUtil.getUniqueValues(dsSpec.getColumnValues("securitydepartment", ";"), ";");
		String sDistinctSecurityUser=OpalUtil.getUniqueValues(dsSpec.getColumnValues("securityuser", ";"), ";");
		
		sbSQL=new StringBuffer("");
		sbSQL.append("SELECT departmentid from department where departmentid IN ('").append(sDistinctSecurityDepartment.replaceAll(";","','")).append("') ");
		DataSet dsDepartment=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		sbSQL=new StringBuffer("");
		sbSQL.append("SELECT sysuserid from sysuser where sysuserid IN ('").append(sDistinctSecurityUser.replaceAll(";","','")).append("') ");
		DataSet dsUser=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		for(int i=0;i<dsSpec.getRowCount();i++){
			if(dsSpec.getValue(i,"alreadyexist","").equals("N")){
				
				if(dsSpec.getValue(i,"specid","").equals("")||dsSpec.getValue(i,"specversionid","").equals("")
						||dsSpec.getValue(i,"securitydepartment","").equals("")||dsSpec.getValue(i,"securityuser","").equals("")
						||dsSpec.getValue(i,"u_regulatorylevel","").equals("")||dsSpec.getValue(i,"u_type","").equals("")
						||dsSpec.getValue(i,"u_global_local","").equals("")||dsSpec.getValue(i,"u_num_version","").equals("")
						||dsSpec.getValue(i,"ruletypeflag","").equals("")){
					throw new SapphireException("In Sheet \"SPEC\" line "+i+", some mandatory columns are empty.");
				}else{
					hmFilterDepartment.put("departmentid",dsSpec.getValue(i,"securitydepartment",""));
					iRowFound=dsDepartment.findRow(hmFilterDepartment);
					if(iRowFound<0){
						throw new SapphireException(new StringBuffer("In Sheet \"SPEC\" line ").append(i).append(", Department \"").append(dsSpec.getValue(i,"securitydepartment","")).append("\" doesn't exist in database.").toString());
					}else{

						hmFilterUser.put("sysuserid",dsSpec.getValue(i,"securityuser",""));
						iRowFound=dsUser.findRow(hmFilterUser);
						if(iRowFound<0){
							throw new SapphireException(new StringBuffer("In Sheet \"SPEC\" line ").append(i).append(", user \"").append(dsSpec.getValue(i,"securityuser","")).append("\" doesn't exist in database.").toString());
						}
					}
				}
			}
		}

		Logger.logInfo(sClassName, "Action ImportSpecification method checkSpecAlreadyExist End ...");
	}
	/**
	 * Check if paramlist and param in SpecParamItems exist (paramlistid, paramlistversionid, variantid, paramid, datatypes)
	 * Check if all paramlist and param defined in SpecParamLimits exist in SpecParamItems (paramlistid, paramlistversionid, variantid, paramid, datatypes)
	 * @throws SapphireException
	 */
	private void checkParamList() throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method checkParamList Start ...");
		HashMap <String,String> hmFilter = new HashMap<String,String>();
		int iRow;
		//Check if paramlist and param in SpecParamItems exist (paramlistid, paramlistversionid, variantid, paramid, datatypes)
		String sDistinctParamItem=OpalUtil.getUniqueValues(dsSpecParamItems.getColumnValues("paramlistid", ";"), ";");
		StringBuffer sbSQL=new StringBuffer("");
		sbSQL.append("SELECT paramlistid, paramlistversionid, variantid, paramid, paramtype ");
		sbSQL.append("FROM paramlistitem ");
		sbSQL.append("WHERE paramlistid IN ('").append(sDistinctParamItem.replaceAll(";","','")).append("') ");
		DataSet dsParamItem=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		for(int i=0;i<dsSpecParamItems.getRowCount();i++){
			hmFilter.put("paramlistid",dsSpecParamItems.getValue(i,"paramlistid",""));
			hmFilter.put("paramlistversionid",dsSpecParamItems.getValue(i,"paramlistversionid",""));
			hmFilter.put("variantid",dsSpecParamItems.getValue(i,"variantid",""));
			hmFilter.put("paramid",dsSpecParamItems.getValue(i,"paramid",""));
			hmFilter.put("paramtype",dsSpecParamItems.getValue(i,"paramtype",""));
			DataSet dsOneParamItem=dsParamItem.getFilteredDataSet(hmFilter);
			if(dsOneParamItem.getRowCount()==0){
				iRow=dsErrorParamItem.addRow();
				dsErrorParamItem.setString(iRow,"paramlistid",dsSpecParamItems.getValue(i,"paramlistid",""));
				dsErrorParamItem.setString(iRow,"paramlistversionid",dsSpecParamItems.getValue(i,"paramlistversionid",""));
				dsErrorParamItem.setString(iRow,"variantid",dsSpecParamItems.getValue(i,"variantid",""));
				dsErrorParamItem.setString(iRow,"paramid",dsSpecParamItems.getValue(i,"paramid",""));
				dsErrorParamItem.setString(iRow,"paramtype",dsSpecParamItems.getValue(i,"paramtype",""));
				dsErrorParamItem.setString(iRow,"errortype",__Analyse_NOTEXIST);
			}
		}
		
		//Check if all paramlist and param defined in SpecParamLimits exist in SpecParamItems (paramlistid, paramlistversionid, variantid, paramid, datatypes)
		for(int i=0;i<dsSpecParamLimits.getRowCount();i++){
			hmFilter.put("paramlistid",dsSpecParamLimits.getValue(i,"paramlistid",""));
			hmFilter.put("paramlistversionid",dsSpecParamLimits.getValue(i,"paramlistversionid",""));
			hmFilter.put("variantid",dsSpecParamLimits.getValue(i,"variantid",""));
			hmFilter.put("paramid",dsSpecParamLimits.getValue(i,"paramid",""));
			hmFilter.put("paramtype",dsSpecParamLimits.getValue(i,"paramtype",""));
			int iRowFound=dsSpecParamItems.findRow(hmFilter);
			if(iRowFound<0){
				iRow=dsErrorParamItem.addRow();
				dsErrorParamItem.setString(iRow,"paramlistid",dsSpecParamLimits.getValue(i,"paramlistid",""));
				dsErrorParamItem.setString(iRow,"paramlistversionid",dsSpecParamLimits.getValue(i,"paramlistversionid",""));
				dsErrorParamItem.setString(iRow,"variantid",dsSpecParamLimits.getValue(i,"variantid",""));
				dsErrorParamItem.setString(iRow,"paramid",dsSpecParamLimits.getValue(i,"paramid",""));
				dsErrorParamItem.setString(iRow,"paramtype",dsSpecParamLimits.getValue(i,"paramtype",""));
				dsErrorParamItem.setString(iRow,"errortype",__ParamLimit_NOTEXIST);
			}
		}
		
		Logger.logInfo(sClassName, "Action ImportSpecification method checkParamList End ...");
	}
	
	/**
	 * Launch Action (AddSDI and AddSDIDetail) on SDC Spec with data in file
	 * @throws SapphireException
	 */
	private void updateDataBase() throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method updateDataBase Start ...");
		PropertyList plProps=null;
		HashMap<String,String> hmFilter=new HashMap<String,String>();
		
		hmFilter.put("alreadyexist", "N");
		DataSet dsSpecToAdd=dsSpec.getFilteredDataSet(hmFilter);

		for(int i=0;i<dsSpecToAdd.getRowCount();i++){
			plProps=new PropertyList();
			plProps.setProperty("sdcid", "SpecSDC");
			plProps.setProperty("overrideautokey", "Y");
			plProps.setProperty("keyid1", dsSpecToAdd.getColumnValues("specid",";"));
			plProps.setProperty("keyid2", dsSpecToAdd.getColumnValues("specversionid",";"));
			plProps.setProperty("specdesc", dsSpecToAdd.getColumnValues("specdesc",";"));
			plProps.setProperty("specoptions", dsSpecToAdd.getColumnValues("specoptions",";"));
			plProps.setProperty("notes", dsSpecToAdd.getColumnValues("notes",";"));
			plProps.setProperty("templateflag", dsSpecToAdd.getColumnValues("templateflag",";"));
			plProps.setProperty("versionstatus", dsSpecToAdd.getColumnValues("versionstatus",";"));
			plProps.setProperty("ruletypeflag", dsSpecToAdd.getColumnValues("ruletypeflag",";"));
			plProps.setProperty("spectypeflag", dsSpecToAdd.getColumnValues("spectypeflag",";"));
			plProps.setProperty("u_global_local", dsSpecToAdd.getColumnValues("u_global_local",";"));
			plProps.setProperty("u_num_version", dsSpecToAdd.getColumnValues("u_num_version",";"));
			plProps.setProperty("u_local_status", dsSpecToAdd.getColumnValues("u_local_status",";"));
			plProps.setProperty("u_noregulatory", dsSpecToAdd.getColumnValues("u_noregulatory",";"));
			plProps.setProperty("securityuser", dsSpecToAdd.getColumnValues("securityuser",";"));
			plProps.setProperty("securitydepartment", dsSpecToAdd.getColumnValues("securitydepartment",";"));
			
			
			plProps.setProperty("u_regulatorylevel", dsSpecToAdd.getColumnValues("u_regulatorylevel",";"));
			plProps.setProperty("u_type", dsSpecToAdd.getColumnValues("u_type",";"));
			plProps.setProperty("u_origin", dsSpecToAdd.getColumnValues("u_origin",";"));
			plProps.setProperty("activeflag", dsSpecToAdd.getColumnValues("activeflag",";"));
			plProps.setProperty("defaultcondition",dsSpecToAdd.getColumnValues("defaultcondition",";"));
			plProps.setProperty("embeddedflag", dsSpecToAdd.getColumnValues("embeddedflag",";"));
			plProps.setProperty("copies", String.valueOf(dsSpecToAdd.getRowCount()));
			plProps.setProperty("propsmatch", "Y");
			this.getActionProcessor().processAction("AddSDI","1",plProps);

		}
	
		
		if(dsSpecLimitType.getRowCount()>0){
			plProps=new PropertyList();
			plProps.setProperty("sdcid", "SpecSDC");
			plProps.setProperty("linkid", "Limit Types");
			plProps.setProperty("specid", dsSpecLimitType.getColumnValues("specid", ";"));
			plProps.setProperty("specversionid", dsSpecLimitType.getColumnValues("specversionid", ";"));
			plProps.setProperty("limittypeid", dsSpecLimitType.getColumnValues("limittypeid", ";"));
			plProps.setProperty("usersequence", dsSpecLimitType.getColumnValues("limittypesequence", ";"));
			plProps.setProperty("limittypesequence", dsSpecLimitType.getColumnValues("limittypesequence", ";"));
			plProps.setProperty("condition", dsSpecLimitType.getColumnValues("condition", ";"));
			plProps.setProperty("operator1default", dsSpecLimitType.getColumnValues("operator1default", ";"));
			plProps.setProperty("operator1display", dsSpecLimitType.getColumnValues("operator1display", ";"));
			plProps.setProperty("operator2default", dsSpecLimitType.getColumnValues("operator2default", ";"));
			plProps.setProperty("operator2display", dsSpecLimitType.getColumnValues("operator2display", ";"));
			plProps.setProperty("value1display", dsSpecLimitType.getColumnValues("value1display", ";"));
			plProps.setProperty("value2display", dsSpecLimitType.getColumnValues("value2display", ";"));
			plProps.setProperty("separatordisplay", dsSpecLimitType.getColumnValues("separatordisplay", ";"));
			plProps.setProperty("propsmatch", "Y");
			this.getActionProcessor().processAction("AddSDIDetail","1",plProps);
		}
		


		if(dsSpecParamItems.getRowCount()>0){
			plProps=new PropertyList();
			plProps.setProperty("sdcid", "SpecSDC");
			plProps.setProperty("linkid", "Param Items");
			plProps.setProperty("specid", dsSpecParamItems.getColumnValues("specid", ";"));
			plProps.setProperty("specversionid", dsSpecParamItems.getColumnValues("specversionid", ";"));
			plProps.setProperty("paramlistid", dsSpecParamItems.getColumnValues("paramlistid", ";"));
			plProps.setProperty("paramlistversionid", dsSpecParamItems.getColumnValues("paramlistversionid", ";"));
			plProps.setProperty("variantid", dsSpecParamItems.getColumnValues("variantid", ";"));
			plProps.setProperty("paramtype", dsSpecParamItems.getColumnValues("paramtype", ";"));
			plProps.setProperty("paramid", dsSpecParamItems.getColumnValues("paramid", ";"));
			plProps.setProperty("displayformat", dsSpecParamItems.getColumnValues("displayformat", ";"));
			plProps.setProperty("unitsid", dsSpecParamItems.getColumnValues("unitsid", ";"));
			plProps.setProperty("datatypes", dsSpecParamItems.getColumnValues("datatypes", ";"));
			plProps.setProperty("entryreftypeid", dsSpecParamItems.getColumnValues("entryreftypeid", ";"));
			plProps.setProperty("usersequence", dsSpecParamItems.getColumnValues("usersequence", ";"));
			plProps.setProperty("entrysdcid", dsSpecParamItems.getColumnValues("entrysdcid", ";"));
			plProps.setProperty("reportflag", dsSpecParamItems.getColumnValues("reportflag", ";"));
			plProps.setProperty("transformrule", dsSpecParamItems.getColumnValues("transformrule", ";"));
			plProps.setProperty("limitlabel", dsSpecParamItems.getColumnValues("limitlabel", ";"));
			plProps.setProperty("limittyperule", dsSpecParamItems.getColumnValues("limittyperule", ";"));
			plProps.setProperty("roudingprecision", dsSpecParamItems.getColumnValues("roudingprecision", ";"));
			plProps.setProperty("roudingfunction", dsSpecParamItems.getColumnValues("roudingfunction", ";"));
			plProps.setProperty("allowanyparamlistflag", dsSpecParamItems.getColumnValues("allowanyparamlistflag", ";"));
			plProps.setProperty("propsmatch", "Y");
			this.getActionProcessor().processAction("AddSDIDetail","1",plProps);
		}
	
		
		
		if(dsSpecParamLimits.getRowCount()>0){

			plProps=new PropertyList();
			plProps.setProperty("sdcid", "SpecSDC");
			plProps.setProperty("linkid", "Param Limits");
			plProps.setProperty("specid", dsSpecParamLimits.getColumnValues("specid", ";"));
			plProps.setProperty("specversionid", dsSpecParamLimits.getColumnValues("specversionid", ";"));
			plProps.setProperty("paramlistid", dsSpecParamLimits.getColumnValues("paramlistid", ";"));
			plProps.setProperty("paramlistversionid", dsSpecParamLimits.getColumnValues("paramlistversionid", ";"));
			plProps.setProperty("variantid", dsSpecParamLimits.getColumnValues("variantid", ";"));
			plProps.setProperty("paramtype", dsSpecParamLimits.getColumnValues("paramtype", ";"));
			plProps.setProperty("paramid", dsSpecParamLimits.getColumnValues("paramid", ";"));
			plProps.setProperty("limittypesequence", dsSpecParamLimits.getColumnValues("limittypesequence", ";"));
			plProps.setProperty("operator1", dsSpecParamLimits.getColumnValues("operator1", ";"));
			plProps.setProperty("operator2", dsSpecParamLimits.getColumnValues("operator2", ";"));
			plProps.setProperty("value1", dsSpecParamLimits.getColumnValues("value1", ";"));
			plProps.setProperty("value2", dsSpecParamLimits.getColumnValues("value2", ";"));
			plProps.setProperty("unitsid", dsSpecParamLimits.getColumnValues("unitsid", ";"));
			plProps.setProperty("datatypes", dsSpecParamLimits.getColumnValues("datatypes", ";"));
			plProps.setProperty("notes", dsSpecParamLimits.getColumnValues("notes", ";"));
			plProps.setProperty("value1num", dsSpecParamLimits.getColumnValues("value1num", ";"));
			plProps.setProperty("value2num", dsSpecParamLimits.getColumnValues("value2num", ";"));
			plProps.setProperty("propsmatch", "Y");
			this.getActionProcessor().processAction("AddSDIDetail","1",plProps);

		}
	
		Logger.logInfo(sClassName, "Action ImportSpecification method updateDataBase End ...");
	}
	
	/**
	 * Set error message
	 * @return
	 * @throws SapphireException
	 */
	@SuppressWarnings("rawtypes")
	private String setErrorMsg() throws SapphireException{
		Logger.logInfo(sClassName, "Action ImportSpecification method setErrorMsg Start ...");
		
		HashMap<String,String> hmFilter=new HashMap<String,String>();
		StringBuffer sbMsgError=new StringBuffer("Error occured during import specification.<BR><BR>");
		
		hmFilter.put("errortype",__Analyse_NOTEXIST);
		DataSet dsErrorParamItemOnetype1=dsErrorParamItem.getFilteredDataSet(hmFilter);
		if(dsErrorParamItemOnetype1.getRowCount()>0){
			sbMsgError.append(__Analyse_NOTEXIST).append("<BR>");
			sbMsgError.append("paramlistid/version/variant/paramid/paramtype :<BR>");
			dsErrorParamItemOnetype1.sort("paramlistid,paramlistversionid,variantid,paramid,paramtype");
			ArrayList alDistinctParam=dsErrorParamItemOnetype1.getGroupedDataSets("paramlistid,paramlistversionid,variantid,paramid,paramtype");
			for(int i=0;i<alDistinctParam.size();i++){
				DataSet dsOneParam=(DataSet)alDistinctParam.get(i);
				sbMsgError.append(" - ");
				sbMsgError.append(dsOneParam.getValue(0,"paramlistid","")).append("/");
				sbMsgError.append(dsOneParam.getValue(0,"paramlistversionid","")).append("/");
				sbMsgError.append(dsOneParam.getValue(0,"variantid","")).append("/");
				sbMsgError.append(dsOneParam.getValue(0,"paramid","")).append("/");
				sbMsgError.append(dsOneParam.getValue(0,"paramtype","")).append(".<BR>");
			}
			sbMsgError.append("<BR>");
		}
		
		hmFilter.put("errortype",__ParamLimit_NOTEXIST);
		DataSet dsErrorParamItemOnetype2=dsErrorParamItem.getFilteredDataSet(hmFilter);
		if(dsErrorParamItemOnetype2.getRowCount()>0){
			sbMsgError.append(__Analyse_NOTEXIST).append("<BR>");
			sbMsgError.append("paramlistid/version/variant/paramid/paramtype :<BR>");
			dsErrorParamItemOnetype2.sort("paramlistid,paramlistversionid,variantid,paramid,paramtype");
			ArrayList alDistinctParam=dsErrorParamItemOnetype2.getGroupedDataSets("paramlistid,paramlistversionid,variantid,paramid,paramtype");
			for(int i=0;i<alDistinctParam.size();i++){
				DataSet dsOneParam=(DataSet)alDistinctParam.get(i);
				sbMsgError.append(" - ");
				sbMsgError.append(dsOneParam.getValue(0,"paramlistid","")).append("/");
				sbMsgError.append(dsOneParam.getValue(0,"paramlistversionid","")).append("/");
				sbMsgError.append(dsOneParam.getValue(0,"variantid","")).append("/");
				sbMsgError.append(dsOneParam.getValue(0,"paramid","")).append("/");
				sbMsgError.append(dsOneParam.getValue(0,"paramtype","")).append(".<BR>");
			}
			sbMsgError.append("<BR><BR>");
		}
		
		Logger.logInfo(sClassName,new StringBuffer("****CUSTOM INFO error msg ").append(sbMsgError).toString());
		Logger.logInfo(sClassName, "Action ImportSpecification method setErrorMsg End ...");
		return sbMsgError.toString();
	}
	
	
}

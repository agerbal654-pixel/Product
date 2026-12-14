package sapphire.custom.danoneworld;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

import com.labvantage.opal.util.OpalUtil;
import com.vividsolutions.jts.geom.Coordinate;
import com.vividsolutions.jts.simplify.DouglasPeuckerLineSimplifier;

/**
 * Create HTML code for right iFrame and Import Data into Event's Sample Analyses
 * @author fraber
 * @version  2012/03/01
 */
public class TeleSurveillance_v2 extends BaseAction{

	public QueryProcessor qp = null;
	public ActionProcessor ap = null;
	protected DataSet dsAnalysesInfos = null;
	protected DataSet dsSampleDate_toUpdate = null;
	protected BufferedReader buffer = null;
	protected StringBuilder sHTML = null;
	protected String file_separator = ";";
	protected ArrayList<String> line = null;
	protected ArrayList<String> aIndexLineOK = null;
	protected BigDecimal altitude = null;
	protected BigDecimal height = null;
	private String sHYDREToDoListId = "";

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("TELESURVEILLANCE_V2", "Action TeleSurveillance_v2 Start...");

		DataSet dsNewFileInfoCopy = null;

		try {

			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();

			//get input parameter
			String keyid1 = props.getProperty("post_keyid1","").replaceAll("@@",";");
			String paramlistid = props.getProperty("post_paramlistid","").replaceAll("@@",";");
			String paramlistversionid = props.getProperty("post_paramlistversionid","").replaceAll("@@",";");
			String variantid = props.getProperty("post_variantid","").replaceAll("@@",";");
			String dataset = props.getProperty("post_dataset","").replaceAll("@@",";");
			String paramid = props.getProperty("post_paramid","").replaceAll("@@",";");
			String paramtype = props.getProperty("post_paramtype","").replaceAll("@@",";");
			String paraminfile = props.getProperty("post_paraminfile","").replaceAll("@@",";");

			String sColpositioninfile= props.getProperty("post_colpositioninfile","").replaceAll("@@",";");

			String uploadfile = props.getProperty("post_uploadfile");
			String date_format = props.getProperty("post_date_format");
			String hour_format = props.getProperty("post_hour_format");
			String csvfile_separator = props.getProperty("post_csvfile_separator");
	        double epsilon = Double.parseDouble(props.getProperty("post_epsilon").toString().replaceAll(",","\\."));



			sHYDREToDoListId = props.getProperty("hydretodolistid");

			if( csvfile_separator.equals("comma") || csvfile_separator.equals(",")){
				file_separator=",";
			}
			else if( csvfile_separator.equals("semicolon") || csvfile_separator.equals(";") ){
				file_separator=";";
			}

			int lineselect = Integer.parseInt((String)props.getProperty("post_lineselect"));
			String flagimport = props.getProperty("post_import");
			String samplepointid = props.getProperty("post_samplepointid");
			String eventid = props.getProperty("post_eventid");
			String sPathOrganization=props.getProperty("post_pathorganization","");
			String sOriginFileName = "";
			sOriginFileName = getFileName(uploadfile);

			createDataSet(keyid1, paramlistid, paramlistversionid, variantid, dataset, paramid, paramtype, paraminfile, sColpositioninfile);
			if(!flagimport.equalsIgnoreCase("N")){
				DataSet dsNewFileInfo = moveFile(uploadfile, eventid, sOriginFileName, sPathOrganization);
				dsNewFileInfoCopy = dsNewFileInfo;
				uploadfile = dsNewFileInfo.getValue(0, "uploadfile", "");
				sOriginFileName = dsNewFileInfo.getValue(0, "newfilename", "");
			}
			getFileInfo(uploadfile);
			if(sColpositioninfile.equals(""))
				addIndexParamInFile();

			executeDouglasPeucker(lineselect, epsilon, date_format);

			StringBuilder sHTML_out=new StringBuilder();

			if(flagimport.equalsIgnoreCase("N")){
				sHTML_out = createHTMLPage(lineselect);
			}

			else{
				dsSampleDate_toUpdate = new DataSet();
				dsSampleDate_toUpdate.addColumn("sampleid", DataSet.STRING);
				dsSampleDate_toUpdate.addColumn("newdate", DataSet.DATE);
				dsSampleDate_toUpdate.addColumn("date", DataSet.DATE);
				dsSampleDate_toUpdate.addColumn("hour", DataSet.STRING);
				getInfoToCalculateWaterLevel(samplepointid);
				sHTML_out = importData2(lineselect, date_format, hour_format);
				addAttachmentEvent(uploadfile, eventid, sOriginFileName);
				sendBulletin(props, dsNewFileInfoCopy, null, null);
			}

			props.setProperty("out_html", sHTML_out.toString());

			Logger.logInfo("TELESURVEILLANCE_V2", "Action TeleSurveillance_v2 End.");

		}

		catch (NumberFormatException nf_e) {
			Logger.logError("TELESURVEILLANCE_V2", (new StringBuilder("NumberFormatException - ").append(nf_e.getMessage())).toString());
			sendBulletin(props, dsNewFileInfoCopy, "NumberFormatException - ", nf_e);
			throw new SapphireException((new StringBuffer("NumberFormatException - ").append(nf_e.getMessage())).toString());
		}
		catch (IOException io_e) {
			Logger.logError("TELESURVEILLANCE_V2", (new StringBuilder("IOException - ").append(io_e.getMessage())).toString());
			sendBulletin(props, dsNewFileInfoCopy, "IOException - ", io_e);
			throw new SapphireException((new StringBuffer("IOException - ").append(io_e.getMessage())).toString());
		}
		catch (SapphireException sapph_e){
			Logger.logError("TELESURVEILLANCE_V2", (new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
			sendBulletin(props, dsNewFileInfoCopy, "SapphireException - ", sapph_e);
			throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
		}catch (Exception e){
			Logger.logError("TELESURVEILLANCE_V2", (new StringBuffer("Exception - ").append(e.getMessage())).toString());
			sendBulletin(props, dsNewFileInfoCopy, "Exception - ", e);
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		finally{
			if (buffer!=null){
				try{
					buffer.close();
				}catch(IOException ioefinally){
					Logger.logError("TELESURVEILLANCE_V2", (new StringBuilder("IOException - ").append(ioefinally.getMessage())).toString());
					sendBulletin(props, dsNewFileInfoCopy, "IOException - ", ioefinally);
					throw new SapphireException((new StringBuffer("IOException - ").append(ioefinally.getMessage())).toString());
				}
			}

		}
	}

	protected String getFileName(String sUploadfilepath) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Procedure getFileName Start...");

		String []sTabTmp=StringUtil.split(sUploadfilepath, File.separator);
		String sFileName=sTabTmp[sTabTmp.length-1];
		Logger.logInfo("TELESURVEILLANCE_V2", "Procedure getFileName End.");
		return sFileName;

	}

	/**
	 * moveFile: check if path oragnization is ok and move the file in this directory.
	 * @param uploadfile : file path : ex //sapphire2/Interface/Danone/Telesurveillance/admin_1270216227703_test.csv
	 * @param eventid : current Event Id
	 * @param sOriginFileName : only File Name (without path)
	 * @param sPathOrganization : Data integration path (defined on Event Oragnization)
	 * @return DataSet with new file title and new filepath
	 * @throws Exception
	 */
	protected DataSet moveFile(String uploadfile, String eventid, String sOriginFileName, String sPathOrganization)throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Procedure moveFile Start...");

		//Check Organization Path
		if(sPathOrganization.length()==0){
			setError("No All Data directory defined.");
			Logger.logError("TELESURVEILLANCE_V2", (new StringBuffer("All Data directory is not defined.")).toString());
			throw new SapphireException((new StringBuffer("All Data directory is not defined.")).toString());
		}
		if(sPathOrganization.substring(sPathOrganization.length()-1,sPathOrganization.length()).equals(File.separator)||
				sPathOrganization.substring(sPathOrganization.length()-1,sPathOrganization.length()).equals("/")){
			Logger.logDebug("TELESURVEILLANCE_V2", "Error path file separtor at the End.");
			sPathOrganization = sPathOrganization.substring(0, sPathOrganization.length()-1);
		}

		//Get new file name
		StringBuffer newFileTitle = new StringBuffer("");
		newFileTitle.append(sOriginFileName.substring(0, sOriginFileName.lastIndexOf("."))).append("_").append(eventid).append(".csv");

		DataSet dsNewFileInfo = new DataSet();
		dsNewFileInfo.addColumn("uploadfile", DataSet.STRING);
		dsNewFileInfo.addColumn("newfilename", DataSet.STRING);
		int newRow = dsNewFileInfo.addRow();
		dsNewFileInfo.setString(newRow, "newfilename", newFileTitle.toString());
		dsNewFileInfo.setString(newRow, "uploadfile", (new StringBuffer(sPathOrganization).append(File.separator).append(newFileTitle)).toString());
		Logger.logInfo("TELESURVEILLANCE_V2", "dsNewFileInfo:");
		dsNewFileInfo.showData();

		//CreatNewFile in new Folder
		BufferedWriter bwUploadFile = null;
		FileReader file = null;
		BufferedReader buffer1 = null;
		try{
			bwUploadFile = new BufferedWriter(new FileWriter((new StringBuffer(sPathOrganization).append(File.separator).append(newFileTitle)).toString()));
			file = new FileReader(uploadfile);
			buffer1 = new BufferedReader(file);
			String sLine="";
			int iLinecounter=0;
			while( (sLine = buffer1.readLine()) != null){
				if(iLinecounter!=0)bwUploadFile.newLine();
				bwUploadFile.write(sLine);
				iLinecounter++;
			}
			if (buffer1 != null)
				buffer1.close();

			if( bwUploadFile != null )
				bwUploadFile.close();

			//Delete uploaded file
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("Delete file ").append(uploadfile)));
			( new File(uploadfile) ).delete();

			Logger.logInfo("TELESURVEILLANCE_V2", "Procedure moveFile End.");
			return dsNewFileInfo;

		}
		finally{
			try{
				if (buffer1 != null)
					buffer1.close();

				if( bwUploadFile != null )
					bwUploadFile.close();

			}
			catch(IOException e){
				Logger.logError("TELESURVEILLANCE_V2", (new StringBuffer("IOException (3) - ").append(e.getMessage())).toString());
				throw new SapphireException((new StringBuffer("IOException (3) - ").append(e.getMessage())).toString());
			}
		}


	}

	protected void createDataSet(String keyid1, String paramlistid, String paramlistversionid, String variantid, String dataset,
			String paramid, String paramtype, String paraminfile, String sColpositioninfile) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method createDataSet Start...");

		String []tkeyid1=StringUtil.split((String)keyid1,";");
		String []tparamlistid=StringUtil.split((String)paramlistid,";");
		String []tparamlistversionid=StringUtil.split((String)paramlistversionid,";");
		String []tvariantid=StringUtil.split((String)variantid,";");
		String []tdataset=StringUtil.split((String)dataset,";");
		String []tparamid=StringUtil.split((String)paramid,";");
		String []tparamtype=StringUtil.split((String)paramtype,";");
		String []tparaminfile=StringUtil.split((String)paraminfile,";");
		String []tColpositioninfile=null;
		if(!sColpositioninfile.equals(""))
			tColpositioninfile=StringUtil.split((String)sColpositioninfile,";");
		dsAnalysesInfos=new DataSet();
		dsAnalysesInfos.addColumn("keyid1", DataSet.STRING);
		dsAnalysesInfos.addColumn("paramlistid", DataSet.STRING);
		dsAnalysesInfos.addColumn("paramlistversionid", DataSet.STRING);
		dsAnalysesInfos.addColumn("variantid", DataSet.STRING);
		dsAnalysesInfos.addColumn("dataset", DataSet.STRING);
		dsAnalysesInfos.addColumn("paramid", DataSet.STRING);
		dsAnalysesInfos.addColumn("paramtype", DataSet.STRING);
		dsAnalysesInfos.addColumn("paraminfile", DataSet.STRING);
		dsAnalysesInfos.addColumn("indexinfile",DataSet.NUMBER);

		for(int i=0; i<tkeyid1.length; i++){
			dsAnalysesInfos.addRow();
			if(tkeyid1[i].trim().equals("")){
				tkeyid1[i]=null;
			}
			dsAnalysesInfos.setString(i, "keyid1", tkeyid1[i]);
			if(tparamlistid[i].trim().equals("")){
				tparamlistid[i]=null;
			}
			dsAnalysesInfos.setString(i,"paramlistid", tparamlistid[i]);
			if(tparamlistversionid[i].trim().equals("")){
				tparamlistversionid[i]=null;
			}
			dsAnalysesInfos.setString(i,"paramlistversionid", tparamlistversionid[i]);
			if(tvariantid[i].trim().equals("")){
				tvariantid[i]=null;
			}
			dsAnalysesInfos.setString(i,"variantid", tvariantid[i]);
			if(tdataset[i].trim().equals("")){
				tdataset[i]=null;
			}
			dsAnalysesInfos.setString(i,"dataset",tdataset[i]);
			if(tparamid[i].trim().equals("")){
				tparamid[i]=null;
			}
			dsAnalysesInfos.setString(i,"paramid", tparamid[i]);
			if(tparamtype[i].trim().equals("")){
				tparamtype[i]=null;
			}
			dsAnalysesInfos.setString(i,"paramtype", tparamtype[i]);
			if(tparaminfile[i].trim().equals("")){
				tparaminfile[i] = null;
			}
			dsAnalysesInfos.setString(i, "paraminfile", tparaminfile[i]);

			if(!sColpositioninfile.equals("")){
				if(tColpositioninfile[i].trim().equals("")){
					tColpositioninfile[i] = null;
					dsAnalysesInfos.setValue(i, "indexinfile", null);
				}
				else{
					dsAnalysesInfos.setNumber(i, "indexinfile", Integer.parseInt(tColpositioninfile[i]));
				}
			}
		}

		Logger.logInfo("TELESURVEILLANCE_V2", "dsAnalysesInfos:");
		dsAnalysesInfos.showData();
		Logger.logInfo("TELESURVEILLANCE_V2", "Method createDataSet End.");

	}

	protected void getFileInfo(String uploadfile) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method getFileInfo Start...");

		FileReader file = new FileReader(uploadfile);
		buffer = new BufferedReader(file);
		line = new ArrayList<String>();
		String sLine="";
		while ((sLine = buffer.readLine()) != null) {
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("sLine = ")).append(sLine));
			line.add(sLine);
		}
		buffer.close();

		Logger.logInfo("TELESURVEILLANCE_V2", "Method getFileInfo End.");

	}

	protected void addIndexParamInFile()throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method addIndexParamInFile Start...");

		String sTab0[]=StringUtil.split((String)line.get(0), file_separator);

		for(int i=0;i<sTab0.length;i++){
			for(int j=0;j<dsAnalysesInfos.getRowCount();j++){
				if(dsAnalysesInfos.getValue(j, "paraminfile", "").equals(sTab0[i].trim())){

					dsAnalysesInfos.setNumber(j, "indexinfile", i);
				}
			}
		}

		Logger.logInfo("TELESURVEILLANCE_V2", "Method addIndexParamInFile End.");

	}

	protected Coordinate[] executeDouglasPeucker(int lineselect, double epsilon, String sDateFormat)throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method executeDougmasPeuckler Start...");

		int indexselected = dsAnalysesInfos.getInt(lineselect,"indexinfile",0);
		Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("indexselected ")).append(indexselected).append(" lineselect ").append(lineselect));
		//get size of Coordinate to pass to function DouglasPeuckerLineSimplifier
		int CoordTabSize=0;
		for(int i=1;i<line.size();i++){
			String sTabTmp[]=StringUtil.split((String)line.get(i),file_separator);
			if(!sTabTmp[indexselected].trim().equalsIgnoreCase("")){
				CoordTabSize++;
			}

		}

		Logger.logDebug("TELESURVEILLANCE_V2", "START CREATE TAB COORDINATE");
		Coordinate [] coord=new Coordinate[CoordTabSize];
		int num=0;
		for(int i=1;i<line.size();i++){
			String sTabTmp[]=StringUtil.split((String)line.get(i),file_separator);
			if(!sTabTmp[indexselected].trim().equalsIgnoreCase("")){
				double y =Double.parseDouble(sTabTmp[indexselected].trim().toString().replaceAll(",","\\."));
				double x= Double.parseDouble(String.valueOf( i ) );
				coord[num]=new Coordinate(x,y);
				Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("COORDINATE coord[")).append(num).append("] ").append(coord[num]));
				num++;
			}
		}
		Logger.logDebug("TELESURVEILLANCE_V2", "END CREATE TAB COORDINATE");
		Logger.logDebug("TELESURVEILLANCE_V2", "START DouglasPeuckerLineSimplifier");

		DouglasPeuckerLineSimplifier dpls=new DouglasPeuckerLineSimplifier(coord);
		@SuppressWarnings("static-access")

		Coordinate [] coordDPLS=dpls.simplify(coord,epsilon);
		Logger.logInfo("TELESURVEILLANCE_V2", "COORDINATE AFTER");
		ArrayList<String> aldouglasValue=new ArrayList<String>();
		for(int i=0;i<coordDPLS.length;i++){
			Logger.logInfo(coordDPLS[i].toString());
			int indexok=(int)coordDPLS[i].x;
			aldouglasValue.add(""+indexok);
		}

		atLeastOneResultPerDay(indexselected, aldouglasValue, sDateFormat);

		Logger.logInfo("TELESURVEILLANCE_V2", (new StringBuffer("DouglasPeuckerLineSimplifier Before (line OK : ")).append(aldouglasValue.toString()));
		Logger.logInfo("TELESURVEILLANCE_V2", (new StringBuffer("DouglasPeuckerLineSimplifier (line OK : ")).append(aIndexLineOK.toString()));

		Logger.logInfo("TELESURVEILLANCE_V2", "Method executeDougmasPeuckler End.");

		return coord;

	}

	protected void atLeastOneResultPerDay(int indexselected, ArrayList<String> alDouglasParam, String sDateFormat)throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method atLeastOneResultPerDay Start...");

		aIndexLineOK = new ArrayList<String>();
		StringBuilder sFormatDate = new StringBuilder();
		sFormatDate.append(sDateFormat);
		GregorianCalendar calendar = new GregorianCalendar();
		String sCurrentline="";
		//StringBuffer sCurrentDate=new StringBuffer("");
		int iYears = -1;
		int iMonth = -1;
		int iDay = -1;
		int iLastYear = -1;
		int iLastMonth = -1;
		int iLastDay = -1;
		int firstIndexByDate = -1;
		boolean bAlreadyResult = false;
		boolean bFlag = false;

		for(int i=1; i<line.size(); i++){
			sCurrentline=(String)line.get(i);
			//Get Date in File
			String sTabTmp[] = StringUtil.split(sCurrentline, file_separator);
			calendar.setTime(new SimpleDateFormat(sFormatDate.toString()).parse(sTabTmp[0].trim()));
			iYears=calendar.get(GregorianCalendar.YEAR);
			iMonth=calendar.get(GregorianCalendar.MONTH);
			iDay=calendar.get(GregorianCalendar.DAY_OF_MONTH);

			if(!sTabTmp[indexselected].trim().equalsIgnoreCase("")){

				if(iYears!=iLastYear||iLastMonth!=iMonth||iLastDay!=iDay){

					if(bFlag&&!alDouglasParam.contains(""+firstIndexByDate)&&!bAlreadyResult){
						aIndexLineOK.add(""+firstIndexByDate);
					}
					bAlreadyResult=false;
					firstIndexByDate=i;
				}
				if(alDouglasParam.contains(""+i)){
					bAlreadyResult=true;
					aIndexLineOK.add(""+i);
				}
				iLastYear=iYears;
				iLastMonth=iMonth;
				iLastDay=iDay;
				bFlag=true;
			}

		}
		if(!bAlreadyResult){
			aIndexLineOK.add(""+firstIndexByDate);
		}

		Logger.logInfo("TELESURVEILLANCE_V2", (new StringBuffer("DouglasPeuckerLineSimplifier (line OK : ")).append(aIndexLineOK.toString()));

		Logger.logInfo("TELESURVEILLANCE_V2", "Method atLeastOneResultPerDay End.");

	}

	protected StringBuilder createHTMLPage(int lineselect) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method CreateHTMLPage Start...");

		StringBuilder sHTML=new StringBuilder();
		int indexselected=dsAnalysesInfos.getInt(lineselect,"indexinfile",0);
		DataSet dsParamToShow=new DataSet();
		for(int i=0;i<dsAnalysesInfos.getRowCount();i++){
			if(!dsAnalysesInfos.getValue(i,"paraminfile","").equalsIgnoreCase("")){
				dsParamToShow.copyRow(dsAnalysesInfos,i,1);
			}
		}
		Logger.logInfo("TELESURVEILLANCE_V2", "dsParamToShow:");
		dsParamToShow.showData();

		Logger.logDebug("TELESURVEILLANCE_V2", "START PAGE TITLE");
		sHTML=new StringBuilder();
		sHTML.append("<table width=\"100%\">");
		sHTML.append("<tr><td><center><font size=4 color=green><b>Douglas-Peucker Algorithm</font></b></center></td></tr>");
		//sHTML.append("<tr><td><center>&nbsp;</center></td></tr>");
		sHTML.append("</table>");
		Logger.logDebug("TELESURVEILLANCE_V2", "END PAGE TITTE");
		Logger.logDebug("TELESURVEILLANCE_V2", "START TABLE DATA");
		sHTML.append("<hr><center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" >");
		sHTML.append("<TR>");

		Logger.logDebug("TELESURVEILLANCE_V2", "START TABLE TITLE COLUMN");
		sHTML.append("<TH>");
		sHTML.append("Date");
		sHTML.append("</TH>");

		sHTML.append("<TH>");
		sHTML.append("Hour");
		sHTML.append("</TH>");

		Logger.logInfo("CUSTOM INFO : Param Selected Title");
		sHTML.append("<TH>");
		sHTML.append("File Value");//aParamidInFile.get(indexselected));
		sHTML.append("</TH>");

		Logger.logInfo("CUSTOM INFO : Param Code Title");

		@SuppressWarnings("unchecked")
		ArrayList<DataSet> aTittleColumnParamToShow = dsParamToShow.getGroupedDataSets("paraminfile");
		DataSet dsTemp;

		for(int i=0;i<aTittleColumnParamToShow.size();i++){
			dsTemp=(DataSet) aTittleColumnParamToShow.get(i);
			sHTML.append("<TH>");
			for(int j=0; j<dsTemp.getRowCount();j++){
				if(j>0){
					sHTML.append("<BR>");
				}
				StringBuilder tmp=new StringBuilder();
				tmp.append(" - Sample Code: ").append(dsTemp.getValue(j,"keyid1","")).append(" \n");
				tmp.append(" - Analysis: ").append(dsTemp.getValue(j,"paramlistid","")).append(" \n");
				tmp.append(" - Method: ").append(dsTemp.getValue(j,"variantid","")).append(" \n");
				tmp.append(" - Parameter Code: ").append(dsTemp.getValue(j,"paramid","")).append(" \n");
				tmp.append(" - Unit: ").append(dsTemp.getValue(j,"displayunits","")).append(" \n");
				sHTML.append("<img alt=\"").append(tmp.toString()).append("\" src=\"WEB-OPAL/images/viewdata.gif\">");
				sHTML.append(dsTemp.getValue(j,"paramid",""));
			}
			sHTML.append("</TH>");
		}
		sHTML.append("</TR>");
		Logger.logDebug("TELESURVEILLANCE_V2", "END TABLE TITLE COLUMN");
		Logger.logDebug("TELESURVEILLANCE_V2", "START TABLE VALUE COLUMN");
		for(int i=1;i<line.size();i++){
			//Logger.logInfo("CUSTOM INFO : line "+i);
			String []sTabTmp=StringUtil.split((String)line.get(i),file_separator);
			sHTML.append("<TR>");
			//Date
			sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
			sHTML.append(sTabTmp[0]);
			sHTML.append("</B></TD>");
			//Time
			sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
			sHTML.append(sTabTmp[1]);
			sHTML.append("</B></TD>");

			//File Value
			sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
			sHTML.append(sTabTmp[indexselected]);
			sHTML.append("</B></TD>");

			if(aIndexLineOK.contains(""+i)){
				Logger.logInfo("CUSTOM INFO : aIndexLineOK OK "+i);
				for(int j=0;j<aTittleColumnParamToShow.size();j++){
					dsTemp=(DataSet) aTittleColumnParamToShow.get(j);
					sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");

					if(dsTemp.getInt(0,"indexinfile",2)>=sTabTmp.length){
						Logger.logError("TELESURVEILLANCE_V2", (new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
						throw new SapphireException((new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
					}

					sHTML.append(sTabTmp[dsTemp.getInt(0,"indexinfile",2)]);
					//sHTML.append(sTabTmp[aParamidInFile.indexOf(aPrintParam.get(a))]);
					sHTML.append("</B></TD>");
				}
			}
			else{
				Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("aIndexLineOK ELSE ")).append(i));
				for(int j=0; j<aTittleColumnParamToShow.size(); j++){
					sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
					sHTML.append("&nbsp");
					sHTML.append("</B></TD>");
				}

			}
			sHTML.append("</TR>");

		}
		sHTML.append("</table></center>");

		Logger.logDebug("TELESURVEILLANCE_V2", "END TABLE DATA");

		Logger.logInfo("TELESURVEILLANCE_V2", "Method CreateHTMLPage End.");

		return sHTML;
	}

	protected void getInfoToCalculateWaterLevel(String samplepointid) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method getInfoToCalculateWaterLevel Start...");

		DataSet dsSamplePointInfo=new DataSet();
		StringBuilder sql=new StringBuilder ();
		sql.append("select ISNULL(u_refelevation.altitude,0) as ref_altitude, ISNULL(u_pointmark.mark_height,0) as point_mark_height ");
		sql.append("from u_refelevation, u_pointmark ");
		sql.append("where u_refelevation.samplepointid='").append(samplepointid).append("' ");
		sql.append("and u_refelevation.enddate is null  ");
		sql.append("and u_pointmark.samplepointid='").append(samplepointid).append("' ");
		sql.append("and u_pointmark.enddate is null");
		dsSamplePointInfo=qp.getSqlDataSet(sql.toString());
		altitude=dsSamplePointInfo.getBigDecimal(0,"ref_altitude",new BigDecimal("0.0"));
		height=dsSamplePointInfo.getBigDecimal(0,"point_mark_height",new BigDecimal("0.0"));

		Logger.logInfo("TELESURVEILLANCE_V2", "Method getInfoToCalculateWaterLevel End.");

	}

	protected StringBuilder importData2(int lineselect, String Date_Format, String Hour_Format) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method importData2 Start...");

		StringBuilder sHTML = new StringBuilder();
		StringBuilder sFormatDate = new StringBuilder();
		HashMap <String, String>hmKey = null;
		StringBuilder sbListOfKeyid1 = null;
		sFormatDate.append(Date_Format).append(" ").append(Hour_Format);
		DataSet dsParamToImport = new DataSet();

		for(int i=0;i<dsAnalysesInfos.getRowCount();i++){
			if(!dsAnalysesInfos.getValue(i, "paraminfile","").equalsIgnoreCase("")){
				dsParamToImport.copyRow(dsAnalysesInfos,i,1);
			}
		}
		Logger.logInfo("TELESURVEILLANCE_V2", "dsParamToShow:");
		dsParamToImport.showData();

		dsParamToImport.sort("keyid1,paramlistid,paramlistversionid,variantid,dataset,paraminfile");
		@SuppressWarnings("unchecked")
		ArrayList<DataSet> aDistinctSample = dsParamToImport.getGroupedDataSets("keyid1");

		for(int i=0;i<aDistinctSample.size();i++){

			hmKey=new HashMap<String, String>();
			sbListOfKeyid1=new StringBuilder();

			DataSet dsOneKey = (DataSet)aDistinctSample.get(i);

			createNewSample(dsOneKey, hmKey, sFormatDate, sbListOfKeyid1, Date_Format);

			dsOneKey.sort("keyid1,paramlistid,paramlistversionid,variantid,dataset,paraminfile");
			@SuppressWarnings("unchecked")
			ArrayList<DataSet> aAnalyseToImport = dsOneKey.getGroupedDataSets("keyid1,paramlistid,paramlistversionid,variantid,dataset");

			for(int j=0;j<aAnalyseToImport.size();j++){
				DataSet dsOneAnalyse=(DataSet)aAnalyseToImport.get(j);
				enterDataInAnalyse(hmKey,dsOneAnalyse);
			}

			updateStatus(sbListOfKeyid1);

		}

		editDateSample();

		sHTML.append("<center><tr><td><font color=green size=5><b>IMPORT : Operation Successful.</B></font></td></tr><center>");

		Logger.logInfo("TELESURVEILLANCE_V2", "Method importData2 End.");

		return sHTML;

	}

	/**
	 * updateStatus : run UpdateDatasetStatus and SyncSDIDataSetStatus on all sample IDs
	 * @param sbListOfKeyid1 : list sample id separator : ";"
	 * @throws Exception
	 */
	protected void updateStatus(StringBuilder sbListOfKeyid1) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method updateStatus Start...");

		// put all sample id in a dataSet
		String[] tabkey=StringUtil.split(sbListOfKeyid1.toString(),";");
		DataSet dsKey=new DataSet();
		dsKey.addColumn("sampleid", DataSet.STRING);
		int iRow=0;
		for(int j=0; j<tabkey.length; j++){
			iRow=dsKey.addRow();
			dsKey.setString(iRow, "sampleid", tabkey[j]);
		}

		int MaxParameterInAction=130;
		int tmp=dsKey.getRowCount()/MaxParameterInAction;
		int start=0;
		int end=MaxParameterInAction;


		// Update DataSet Status
		for(int i=0; i<tmp; i++){
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("UpdateDatasetStatus , start row = ")).append(start).append(" and end row = ").append(end));
			HashMap<String, String>  hmpUpdateDatasetStatus = new HashMap<String, String>();
			hmpUpdateDatasetStatus.put("sdcid", "Sample");
			hmpUpdateDatasetStatus.put("keyid1", dsKey.getColumnValues("sampleid", start, end, ";"));
			hmpUpdateDatasetStatus.put("eventnotify", "Y");
			ActionBlock abUpdateDatasetStatus = new ActionBlock();
			abUpdateDatasetStatus.setAction((new StringBuffer("UpdateDatasetStatus")).append(i).toString(), "UpdateDatasetStatus", "1", hmpUpdateDatasetStatus);
			ap.processActionBlock(abUpdateDatasetStatus);
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("END UpdateDatasetStatus , start row = ")).append(start).append(" and end row = ").append(end));
			start=start+MaxParameterInAction;
			end=end+MaxParameterInAction;
		}
		if( MaxParameterInAction*tmp < dsKey.getRowCount() ){
			start = MaxParameterInAction*tmp;
			end = dsKey.getRowCount();
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("START UpdateDatasetStatus , start row = ")).append(start).append(" and end row = ").append(end));
			HashMap<String, String>  hmpUpdateDatasetStatus = new HashMap<String, String>();
			hmpUpdateDatasetStatus.put("sdcid", "Sample");
			hmpUpdateDatasetStatus.put("keyid1", dsKey.getColumnValues("sampleid", start, end, ";"));
			hmpUpdateDatasetStatus.put("eventnotify", "Y");
			ActionBlock abUpdateDatasetStatus = new ActionBlock();
			abUpdateDatasetStatus.setAction("UpdateDatasetStatusLAST", "UpdateDatasetStatus", "1", hmpUpdateDatasetStatus);
			ap.processActionBlock(abUpdateDatasetStatus);
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("END UpdateDatasetStatus , start row = ")).append(start).append(" and end row = ").append(end));
		}

		start = 0;
		end = MaxParameterInAction;

		// SyncSDIDataSetStatus
		for(int i=0;i<tmp;i++){
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("START SyncSDIDataSetStatus , start row = ")).append(start).append(" and end row = ").append(end));
			HashMap<String, String>  hmpSyncSDIDataSetStatus = new HashMap<String, String>();
			hmpSyncSDIDataSetStatus.put("sdcid", "Sample");
			hmpSyncSDIDataSetStatus.put("keyid1", dsKey.getColumnValues("sampleid", start, end, ";"));

			ActionBlock abSyncSDIDataSetStatus = new ActionBlock();
			abSyncSDIDataSetStatus.setAction((new StringBuffer("SyncSDIDataSetStatus")).append(i).toString(), "SyncSDIDataSetStatus", "1", hmpSyncSDIDataSetStatus);
			ap.processActionBlock(abSyncSDIDataSetStatus);
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("END SyncSDIDataSetStatus , start row = ")).append(start).append(" and end row = ").append(end));
			start=start+MaxParameterInAction;
			end=end+MaxParameterInAction;
		}
		if(MaxParameterInAction*tmp<dsKey.getRowCount()){
			start=MaxParameterInAction*tmp;
			end=dsKey.getRowCount();
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("START SyncSDIDataSetStatus , start row = ")).append(start).append(" and end row = ").append(end));
			HashMap<String, String>  hmpSyncSDIDataSetStatus = new HashMap<String, String>();
			hmpSyncSDIDataSetStatus.put("sdcid", "Sample");
			hmpSyncSDIDataSetStatus.put("keyid1", dsKey.getColumnValues("sampleid", start, end, ";"));

			ActionBlock abUpdateDatasetStatus = new ActionBlock();
			abUpdateDatasetStatus.setAction("SyncSDIDataSetStatusLAST", "SyncSDIDataSetStatus", "1", hmpSyncSDIDataSetStatus);
			ap.processActionBlock(abUpdateDatasetStatus);
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("END SyncSDIDataSetStatus , start row = ")).append(start).append(" and end row = ").append(end));
		}


		Logger.logInfo("TELESURVEILLANCE_V2", "Method updateStatus End.");

	}

	/**
	 * editDateSample : Edit Sample Collection Date and inProgress Date
	 * @param sCurrentUser : User who run the action, it's used for timezone format
	 * @throws Exception
	 */
	protected void editDateSample() throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method editDateSample Start...");

		// put all sample id in a dataSet

		int MaxParameterInAction=130;
		int tmp=dsSampleDate_toUpdate.getRowCount()/MaxParameterInAction;
		int start=0;
		int end=MaxParameterInAction;

		// Edit Sample Date
		for(int i=0;i<tmp;i++){
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("START EDITSDI Sample , start row = ")).append(start).append(" and end row = ").append(end));
			StringBuffer sbListDate=new StringBuffer();
			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
			StringBuffer sbListDateOnly=new StringBuffer();
			StringBuffer sbListHour=new StringBuffer();
			/*---------------- End of Add --------------------------------------------*/
			for(int z=start;z<end;z++){
				if(z>start)sbListDate.append(";");
				sbListDate.append(dsSampleDate_toUpdate.getTimestamp(z, "newdate"));
				/*---------------- Add by Marc Couture 06/20/2011 and Edit by TP 07/21/2011------------------------*/
				if(z>start)sbListDateOnly.append(";");
				sbListDateOnly.append(dsSampleDate_toUpdate.getTimestamp(z, "date"));
				if(z>start)sbListHour.append(";");
				sbListHour.append(dsSampleDate_toUpdate.getValue(z, "hour", ""));
				/*---------------- End of Add an Edit--------------------------------------------*/
			}
			/*---------------- End of Add --------------------------------------------*/
			HashMap<String, String>  hmpUpdateSampleDate = new HashMap<String, String>();
			hmpUpdateSampleDate.put("sdcid", "Sample");
			hmpUpdateSampleDate.put("keyid1", dsSampleDate_toUpdate.getColumnValues("sampleid", start, end, ";"));
			hmpUpdateSampleDate.put("collectiondt", sbListDate.toString());
			hmpUpdateSampleDate.put("u_inprogress_date", sbListDate.toString());
			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
			hmpUpdateSampleDate.put("u_sampling_dt", sbListDateOnly.toString());
			hmpUpdateSampleDate.put("u_samplingtime", sbListHour.toString());
			/*---------------- End of Add --------------------------------------------*/
			ActionBlock abUpdateSampleDate = new ActionBlock();
			abUpdateSampleDate.setAction((new StringBuffer("hmpUpdateSampleDate")).append(i).toString(), "EditSDI", "1", hmpUpdateSampleDate);
			ap.processActionBlock(abUpdateSampleDate);
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("END EDITSDI Sample , start row = ")).append(start).append(" and end row = ").append(end));
			start=start+MaxParameterInAction;
			end=end+MaxParameterInAction;
		}
		if(MaxParameterInAction*tmp<dsSampleDate_toUpdate.getRowCount()){
			start = MaxParameterInAction*tmp;
			end = dsSampleDate_toUpdate.getRowCount();
			StringBuffer sbListDate = new StringBuffer();
			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
			StringBuffer sbListDateOnly=new StringBuffer();
			StringBuffer sbListHour=new StringBuffer();
			/*---------------- End of Add --------------------------------------------*/
			for(int z=start;z<end;z++){
				if(z>start)sbListDate.append(";");
				sbListDate.append(dsSampleDate_toUpdate.getTimestamp(z, "newdate"));
				/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
				if(z>start)sbListDateOnly.append(";");
				sbListDateOnly.append(dsSampleDate_toUpdate.getTimestamp(z, "date"));
				if(z>start)sbListHour.append(";");
				sbListHour.append(dsSampleDate_toUpdate.getValue(z, "hour", ""));
				/*---------------- End of Add --------------------------------------------*/
			}
			HashMap<String, String>  hmpUpdateSampleDate = new HashMap<String, String>();
			hmpUpdateSampleDate.put("sdcid", "Sample");
			hmpUpdateSampleDate.put("keyid1", dsSampleDate_toUpdate.getColumnValues("sampleid", start, end, ";"));
			hmpUpdateSampleDate.put("collectiondt", sbListDate.toString());
			hmpUpdateSampleDate.put("u_inprogress_date", sbListDate.toString());
			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
			hmpUpdateSampleDate.put("u_sampling_dt", sbListDateOnly.toString());
			hmpUpdateSampleDate.put("u_samplingtime", sbListHour.toString());
			/*---------------- End of Add --------------------------------------------*/
			ActionBlock abUpdateSampleDate = new ActionBlock();
			abUpdateSampleDate.setAction("hmpUpdateSampleDateLAST", "EditSDI", "1", hmpUpdateSampleDate);
			ap.processActionBlock(abUpdateSampleDate);
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("END EDITSDI Sample , start row = ")).append(start).append(" and end row = ").append(end));
		}



		Logger.logInfo("TELESURVEILLANCE_V2", "Method editDateSample End.");

	}


	/**
	 * createNewSample : create new Sample for each line
	 * @param dsOneKey
	 * @param hmKey
	 * @param sFormatDate
	 * @param sbListOfKeyid1
	 * @throws Exception
	 */
	protected void createNewSample(DataSet dsOneKey, HashMap<String, String> hmKey, StringBuilder sFormatDate, StringBuilder sbListOfKeyid1, String Date_Format) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method createNewSample Start...");

		DataSet dsDate = new DataSet();

		Logger.logInfo("TELESURVEILLANCE_V2", "dsOneKey:");
		dsOneKey.showData();

		String keyid1=dsOneKey.getValue(0,"keyid1","");

		dsDate.addColumn("analysedate", DataSet.DATE);
		dsDate.addColumn("dateonly", DataSet.DATE); // Add by Marc Couture 06/20/2011
		dsDate.addRow();

		//Get SDI link to sample
		StringBuffer sbSQLReportContact=new StringBuffer("");
		sbSQLReportContact.append("SELECT u_reportcontactid ");
		sbSQLReportContact.append("FROM u_reportcontact ");
		sbSQLReportContact.append("WHERE u_sdcid = 'Sample' ");
		sbSQLReportContact.append("AND u_keyid1 = '").append(keyid1).append("'");
		DataSet dsReportContact=qp.getSqlDataSet(sbSQLReportContact.toString());
		Logger.logInfo("TELESURVEILLANCE_V2", "dsReportContact:");
		dsReportContact.showData();

		for(int j=0; j<aIndexLineOK.size(); j++){

			//Get Date
			String sTabTmp[] = StringUtil.split((String)line.get(Integer.parseInt((String)aIndexLineOK.get(j))), file_separator);
			StringBuilder sDate = new StringBuilder();
			sDate.append(sTabTmp[0].trim()).append(" ").append(sTabTmp[1].trim());
			Date dtDateTmp = new SimpleDateFormat(sFormatDate.toString()).parse(sDate.toString());
			Calendar cal=Calendar.getInstance();
			cal.setTime(dtDateTmp);
			dsDate.setDate(0,"analysedate",cal);
			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
			SimpleDateFormat sdf = new SimpleDateFormat(Date_Format);
			Date dtDateTmp2 = new Date();
			dtDateTmp2 = sdf.parse(sTabTmp[0].trim());
			Calendar calDateOnly=Calendar.getInstance();
			calDateOnly = transformDate(dtDateTmp2);
			dsDate.setDate(0,"dateonly",calDateOnly);
			/*---------------- End of Add --------------------------------------------*/

			if(j==0){
				ActionBlock editSample=new ActionBlock();
				editSample.setAction("EditSample", "EditSDI", "1");
				editSample.setActionProperty("EditSample", "sdcid", "Sample");
				editSample.setActionProperty("EditSample", "keyid1", keyid1);
				editSample.setActionProperty("EditSample", "collectiondt", (new StringBuffer("")).append(dsDate.getTimestamp(0, "analysedate")).toString());
				editSample.setActionProperty("EditSample", "u_inprogress_date", (new StringBuffer("")).append(dsDate.getTimestamp(0, "analysedate")).toString());
				editSample.setActionProperty("EditSample", "u_inprogress_by", connectionInfo.getSysuserId());
				/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
				editSample.setActionProperty("EditSample", "u_sampling_dt", (new StringBuffer("")).append(dsDate.getTimestamp(0,"dateonly")).toString());
				if(sTabTmp[1].trim().length() > 5){
					editSample.setActionProperty("EditSample", "u_samplingtime", sTabTmp[1].trim().substring(0, 5));
				}
				else{
					if(sTabTmp[1].equals("")){
						editSample.setActionProperty("EditSample", "u_samplingtime", "00:00");
					}
					else{
						editSample.setActionProperty("EditSample", "u_samplingtime", sTabTmp[1].trim());
					}
				}
				/*---------------- End of Add --------------------------------------------*/
				ap.processActionBlock(editSample);
				hmKey.put(aIndexLineOK.get(j), keyid1);
				sbListOfKeyid1.append(keyid1);
				int iRow=dsSampleDate_toUpdate.addRow();
				dsSampleDate_toUpdate.setString(iRow, "sampleid", keyid1);
				dsSampleDate_toUpdate.setDate(iRow, "newdate", dsDate.getTimestamp(0, "analysedate"));
				/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
				dsSampleDate_toUpdate.setDate(iRow, "date", (new StringBuffer("")).append(dsDate.getTimestamp(0,"dateonly")).toString());
				if(sTabTmp[1].trim().length() > 5){
					dsSampleDate_toUpdate.setString(iRow, "hour", sTabTmp[1].trim().substring(0, 5));
				}
				else{
					if(sTabTmp[1].equals("")){
						dsSampleDate_toUpdate.setString(iRow, "hour", "00:00");
					}
					else{
						dsSampleDate_toUpdate.setString(iRow, "hour", sTabTmp[1].trim());
					}
				}
			}

			else{
				String newkeyid1 = "";
				HashMap<String, String>  hmAddSample = new HashMap<String, String>();
				hmAddSample.put("sdcid", "Sample");
				hmAddSample.put("templateid", keyid1);
				hmAddSample.put("copies", "1");
				hmAddSample.put("collectiondt", (new StringBuffer("")).append(dsDate.getTimestamp(0, "analysedate")).toString());
				hmAddSample.put("u_inprogress_date", (new StringBuffer("")).append(dsDate.getTimestamp(0, "analysedate")).toString());
				hmAddSample.put("u_inprogress_by", connectionInfo.getSysuserId());
				hmAddSample.put("u_sampling_dt", (new StringBuffer("")).append(dsDate.getTimestamp(0,"dateonly")).toString());
				if(sTabTmp[1].trim().length() > 5){
					hmAddSample.put("u_samplingtime", sTabTmp[1].trim().substring(0, 5));
				}
				else{
					if(sTabTmp[1].equals("")){
						hmAddSample.put("u_samplingtime", "00:00");
					}
					else{
						hmAddSample.put("u_samplingtime", sTabTmp[1].trim());
					}
				}

				ActionBlock ab = new ActionBlock();
				ab.setAction("AddSample", "AddSDI", "1", hmAddSample);
				ap.processActionBlock(ab);
				newkeyid1=ab.getActionProperty("AddSample", "newkeyid1");
				hmKey.put(aIndexLineOK.get(j), newkeyid1);
				sbListOfKeyid1.append(";").append(newkeyid1);
				int iRow = dsSampleDate_toUpdate.addRow();
				dsSampleDate_toUpdate.setString(iRow, "sampleid", newkeyid1);
				dsSampleDate_toUpdate.setDate(iRow, "newdate", dsDate.getTimestamp(0, "analysedate"));
				/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
				dsSampleDate_toUpdate.setDate(iRow, "date", dsDate.getTimestamp(0, "dateonly"));
				if(sTabTmp[1].trim().length() > 5){
					dsSampleDate_toUpdate.setString(iRow, "hour", sTabTmp[1].trim().substring(0, 5));
				}
				else{
					if(sTabTmp[1].equals("")){
						dsSampleDate_toUpdate.setString(iRow, "hour", "00:00");
					}
					else{
						dsSampleDate_toUpdate.setString(iRow, "hour", sTabTmp[1].trim());
					}
				}
				/*---------------- End of Add --------------------------------------------*/

				for(int i=0;i<dsReportContact.getRowCount();i++){
					HashMap<String, String>  hmAddReportContact = new HashMap<String, String>();
					hmAddReportContact.put("sdcid", "ReportContact");
					hmAddReportContact.put("templateid", dsReportContact.getValue(i, "u_reportcontactid",""));
					hmAddReportContact.put("copies", "1");
					hmAddReportContact.put("u_keyid1", newkeyid1);
					ActionBlock ab2 = new ActionBlock();
					ab2.setAction((new StringBuffer("AddReportContact")).append(i).toString(), "AddSDI", "1", hmAddReportContact);
					ap.processActionBlock(ab2);
				}
			}

		}

		Logger.logInfo("TELESURVEILLANCE_V2", "Method createNewSample End.");

	}

	protected void addAnalyseOnNewSample(HashMap<String, String> hmKey,DataSet dsOneAnalyse)throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method addAnalyseOnNewSample Start...");

		Logger.logInfo("TELESURVEILLANCE_V2", "dsOneAnalyse:");
		dsOneAnalyse.showData();

		String keyid1s;
		String paramlistids;
		String paramlistversionids;
		String variantids;
		String ActionName;
		//j=1 because first sample have already analyse linked.
		ActionBlock addDataSet = new ActionBlock();

		for(int i=1;i<aIndexLineOK.size();i++){

			keyid1s=hmKey.get(aIndexLineOK.get(i));
			paramlistids=dsOneAnalyse.getValue(0, "paramlistid", "");
			paramlistversionids=dsOneAnalyse.getValue(0, "paramlistversionid", "");
			variantids=dsOneAnalyse.getValue(0, "variantid", "");

			//Add Analyse
			ActionName = (new StringBuffer("AddAnalyse")).append(i).toString();
			HashMap<String, String>  hmAddDataSet = new HashMap<String, String>();
			hmAddDataSet.put("sdcid", "Sample");
			hmAddDataSet.put("keyid1", keyid1s);
			hmAddDataSet.put("paramlistid", paramlistids);
			hmAddDataSet.put("paramlistversionid", paramlistversionids);
			hmAddDataSet.put("variantid", variantids);
			hmAddDataSet.put("propsmatch", "Y");
			addDataSet.setAction(ActionName, "AddDataSet", "1", hmAddDataSet);

		}
		if(addDataSet.getActionCount()>0){
			Logger.logDebug("TELESURVEILLANCE_V2", "START process All AddDataSet");
			ap.processActionBlock(addDataSet);
		}
		Logger.logInfo("TELESURVEILLANCE_V2", "Method addAnalyseOnNewSample End.");
	}

	protected void enterDataInAnalyse(HashMap<String, String> hmKey,DataSet dsOneAnalyse)throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method enterDataInAnalyse Start...");

		ActionBlock ab = new ActionBlock();

		boolean bWaterLevelInAnalyseOk=false;
		int iDataSet=1;
		String keyid1s;
		String paramlistids;
		String paramlistversionids;
		String variantids;

		String datasets;
		String paramids;
		String paramtypes;
		String replicateids;
		String entervalues;

		//StringBuffer sbDataForRequest = new StringBuffer();
		DataSet dsAnalyseForRequest=new DataSet();
		dsAnalyseForRequest.addColumn("keyid1", DataSet.STRING);
		dsAnalyseForRequest.addColumn("paramlistid", DataSet.STRING);
		dsAnalyseForRequest.addColumn("paramlistversionid", DataSet.STRING);
		dsAnalyseForRequest.addColumn("variantid", DataSet.STRING);
		dsAnalyseForRequest.addColumn("dataset", DataSet.STRING);

		DataSet dsListOfParam=getParamInAnalyse(dsOneAnalyse);
		//check if param WaterLevel is a param of Analyse
		HashMap<String, String> hmFilter=new HashMap<String, String>();
		hmFilter.put("paramid", "Water level");
		DataSet dsCheckWaterLevel=dsListOfParam.getFilteredDataSet(hmFilter);
		if(dsCheckWaterLevel.getRowCount()>0){
			bWaterLevelInAnalyseOk=true;
		}

		DataSet dsEnteredAnalyse=new DataSet();
		dsEnteredAnalyse.addColumn("keyid1", DataSet.STRING);
		dsEnteredAnalyse.addColumn("paramlistid", DataSet.STRING);
		dsEnteredAnalyse.addColumn("paramlistversionid", DataSet.STRING);
		dsEnteredAnalyse.addColumn("variantid", DataSet.STRING);
		dsEnteredAnalyse.addColumn("dataset", DataSet.STRING);
		dsEnteredAnalyse.addColumn("paramid", DataSet.STRING);
		dsEnteredAnalyse.addColumn("paramtype", DataSet.STRING);
		dsEnteredAnalyse.addColumn("replicateid", DataSet.STRING);
		dsEnteredAnalyse.addColumn("result", DataSet.STRING);

		//Update EnterDataItem
		for(int i=0;i<aIndexLineOK.size();i++){

			String sTab[] = StringUtil.split((String)line.get(Integer.parseInt((String)aIndexLineOK.get(i))), file_separator);

			dsAnalyseForRequest.addRow();
			dsAnalyseForRequest.setString(i,"keyid1", hmKey.get(aIndexLineOK.get(i)));
			dsAnalyseForRequest.setString(i,"paramlistid", dsOneAnalyse.getValue(0, "paramlistid",""));
			dsAnalyseForRequest.setString(i,"paramlistversionid", dsOneAnalyse.getValue(0, "paramlistversionid",""));
			dsAnalyseForRequest.setString(i,"variantid", dsOneAnalyse.getValue(0, "variantid", ""));
			dsAnalyseForRequest.setString(i,"dataset", "1");

			for(int j=0;j<dsOneAnalyse.getRowCount();j++){
				if(dsOneAnalyse.getInt(j, "indexinfile",0)>=sTab.length){
					Logger.logError("TELESURVEILLANCE_V2", (new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
					throw new SapphireException((new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
				}

				if(!sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim().equalsIgnoreCase("")){

					keyid1s=hmKey.get(aIndexLineOK.get(i));
					paramlistids=dsOneAnalyse.getValue(j,"paramlistid","");
					paramlistversionids=dsOneAnalyse.getValue(j,"paramlistversionid","");
					variantids=dsOneAnalyse.getValue(j,"variantid","");
					datasets=(new StringBuffer("")).append(iDataSet).toString();
					paramids=dsOneAnalyse.getValue(j,"paramid","");
					paramtypes=dsOneAnalyse.getValue(j,"paramtype","");
					replicateids="1";
					//entervalues=sapphire.util.FormatUtil.getInstance( connectionInfo ).format( new BigDecimal( String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim() ).replaceAll(",","\\.") ));
					entervalues=String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim() ).replaceAll(",","\\.");

					//EnterDataItem
					int intRow=dsEnteredAnalyse.addRow();
					dsEnteredAnalyse.setString(intRow, "keyid1", keyid1s);
					dsEnteredAnalyse.setString(intRow, "paramlistid", paramlistids);
					dsEnteredAnalyse.setString(intRow, "paramlistversionid", paramlistversionids);
					dsEnteredAnalyse.setString(intRow, "variantid", variantids);
					dsEnteredAnalyse.setString(intRow, "dataset", datasets);
					dsEnteredAnalyse.setString(intRow, "paramid", paramids);
					dsEnteredAnalyse.setString(intRow, "paramtype", paramtypes);
					dsEnteredAnalyse.setString(intRow, "replicateid", replicateids);
					dsEnteredAnalyse.setString(intRow, "result", entervalues);

					if(dsOneAnalyse.getValue(j, "paramid", "").equalsIgnoreCase("Water Depth") && bWaterLevelInAnalyseOk){
						Logger.logDebug("TELESURVEILLANCE_V2", "START Calcul value of param Water level");
						BigDecimal bdValueWaterLevel=altitude.add(height).add(new BigDecimal( String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim() ).replaceAll(",","\\.")).negate());
						Logger.logDebug("TELESURVEILLANCE_V2", "********CUSTOM INFO : altitude = "+altitude+"; height = "+height +"; depth = "+String.valueOf(sTab[dsOneAnalyse.getInt(j,"indexinfile",0)] ).replaceAll(",","\\.")+"; Water Level value = "+bdValueWaterLevel);

						paramids = "Water level";
						paramtypes = dsCheckWaterLevel.getValue(0, "paramtype", "");
						replicateids = "1";
						entervalues = sapphire.util.FormatUtil.getInstance( connectionInfo ).format( bdValueWaterLevel );

						//EnterDataItem
						intRow=dsEnteredAnalyse.addRow();
						dsEnteredAnalyse.setString(intRow, "keyid1", keyid1s);
						dsEnteredAnalyse.setString(intRow, "paramlistid", paramlistids);
						dsEnteredAnalyse.setString(intRow, "paramlistversionid", paramlistversionids);
						dsEnteredAnalyse.setString(intRow, "variantid", variantids);
						dsEnteredAnalyse.setString(intRow, "dataset", datasets);
						dsEnteredAnalyse.setString(intRow, "paramid", paramids);
						dsEnteredAnalyse.setString(intRow, "paramtype", paramtypes);
						dsEnteredAnalyse.setString(intRow, "replicateid", replicateids);
						dsEnteredAnalyse.setString(intRow, "result", entervalues);

					}
				}
			}
		}
		if(ab.getActionCount()>0){
			Logger.logDebug("TELESURVEILLANCE_V2", "START process All EnterDataItem ");
			ap.processActionBlock(ab);
		}

		enteredDataSetBlock(dsEnteredAnalyse, "Y");
		executeSQLResults(dsAnalyseForRequest);
		deleteEmptyParam(dsAnalyseForRequest);
		Logger.logInfo("TELESURVEILLANCE_V2", "Method enterDataInAnalyse End.");
	}

	protected DataSet getParamInAnalyse(DataSet dsAnalyse) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method getParamInAnalyse Start...");

		StringBuilder sql=new StringBuilder();
		sql.append("select distinct paramid, paramtype from sdidataitem ");
		sql.append("where sdidataitem.sdcid='Sample' ");
		sql.append("and sdidataitem.keyid1='").append(dsAnalyse.getValue(0,"keyid1","")).append("' ");
		sql.append("and sdidataitem.paramlistid='").append(dsAnalyse.getValue(0,"paramlistid","")).append("' ");
		sql.append("and sdidataitem.paramlistversionid='").append(dsAnalyse.getValue(0,"paramlistversionid","")).append("' ");
		sql.append("and sdidataitem.variantid='").append(dsAnalyse.getValue(0,"variantid","")).append("' ");
		sql.append("and sdidataitem.dataset='").append(dsAnalyse.getValue(0,"dataset","")).append("' ");

		DataSet dsListParamInfo=qp.getSqlDataSet(sql.toString());

		Logger.logInfo("TELESURVEILLANCE_V2", "Method getParamInAnalyse End.");
		return dsListParamInfo;

	}

	protected void deleteEmptyParam(DataSet dsAnalyseForRequest) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method deleteEmptyParam Start...");

		Logger.logInfo("TELESURVEILLANCE_V2", "dsAnalyseForRequest:");
		dsAnalyseForRequest.showData();

		if(dsAnalyseForRequest.getRowCount()>0){
			//String
			DataSet dsEmptyParam=new DataSet();
			StringBuffer sbSelectClause=new StringBuffer();
			StringBuffer sbFromClause=new StringBuffer();
			StringBuffer sbWhereClause=new StringBuffer();

			sbSelectClause.append(" sdidataitem.keyid1, sdidataitem.paramlistid, sdidataitem.paramlistversionid, sdidataitem.variantid, sdidataitem.dataset, ");
			sbSelectClause.append(" sdidataitem.paramid, sdidataitem.paramtype, sdidataitem.replicateid ");

			sbFromClause.append(" sdidataitem ");

			sbWhereClause.append(" sdidataitem.displayvalue is null ");

			dsEmptyParam=getDataSetQuery(dsAnalyseForRequest,sbSelectClause,sbFromClause,sbWhereClause);

			ActionBlock DeleteParam = new ActionBlock();
			for(int i=0;i<dsEmptyParam.getRowCount();i++){
				Logger.logDebug("TELESURVEILLANCE_V2", "START DeleteDataItem");
				HashMap<String, String>  hmDeleteParam = new HashMap<String, String>();
				hmDeleteParam.put("sdcid", "Sample");
				hmDeleteParam.put("keyid1", dsEmptyParam.getValue(i, "keyid1", ""));
				hmDeleteParam.put("paramlistid", dsEmptyParam.getValue(i, "paramlistid", ""));
				hmDeleteParam.put("paramlistversionid", dsEmptyParam.getValue(i, "paramlistversionid", ""));
				hmDeleteParam.put("variantid", dsEmptyParam.getValue(i, "variantid", ""));
				hmDeleteParam.put("dataset", dsEmptyParam.getValue(i, "dataset", ""));
				hmDeleteParam.put("paramid", dsEmptyParam.getValue(i, "paramid", ""));
				hmDeleteParam.put("paramtype", dsEmptyParam.getValue(i, "paramtype", ""));
				hmDeleteParam.put("replicateid", dsEmptyParam.getValue(i, "replicateid", ""));

				DeleteParam.setAction((new StringBuffer("DeleteParameter")).append(i).toString(), "DeleteDataItem", "1", hmDeleteParam);

				Logger.logDebug("TELESURVEILLANCE_V2", "END DeleteDataItem");

			}
			if(DeleteParam.getActionCount()>0){
				ap.processActionBlock(DeleteParam);
			}

		}

		Logger.logInfo("TELESURVEILLANCE_V2", "Method deleteEmptyParam End.");

	}

	public void enteredDataSetBlock(DataSet dsDataSet, String sPropsmatch) throws Exception{
		try{

			Logger.logInfo("DataIntegration_v2","method enteredDataSetBlock starts...");
			int MaxParameterInAction=200;
			int tmp=dsDataSet.getRowCount()/MaxParameterInAction;
			int start=0;
			int end=MaxParameterInAction;
			for(int i=0;i<tmp;i++){
				Logger.logInfo("DataIntegration_v2","Start enteredDataSetBlock  , start row="+start+" and end row="+end);
				HashMap<String, String>  hmEnterDataItem = new HashMap<String, String>();
				hmEnterDataItem.put("sdcid","Sample");
				hmEnterDataItem.put("keyid1", dsDataSet.getColumnValues("keyid1",start,end,";"));
				hmEnterDataItem.put("paramlistid", dsDataSet.getColumnValues("paramlistid",start,end,";"));
				hmEnterDataItem.put("paramlistversionid", dsDataSet.getColumnValues("paramlistversionid",start,end,";"));
				hmEnterDataItem.put("variantid",dsDataSet.getColumnValues("variantid",start,end,";"));
				hmEnterDataItem.put("dataset",dsDataSet.getColumnValues("dataset",start,end,";"));
				hmEnterDataItem.put("paramid", dsDataSet.getColumnValues("paramid", start,end,";"));
				hmEnterDataItem.put("paramtype", dsDataSet.getColumnValues("paramtype", start,end,";"));
				hmEnterDataItem.put("replicateid", dsDataSet.getColumnValues("replicateid", start,end,";"));
				hmEnterDataItem.put("enteredtext", dsDataSet.getColumnValues("result", start,end,";"));
				hmEnterDataItem.put("flagcalcullaunched","true");
				hmEnterDataItem.put("propsmatch",sPropsmatch);

				ActionBlock abEnteredDataSet = new ActionBlock();
				abEnteredDataSet.setAction("DataIntegration_v2","EnterDataItem","1",hmEnterDataItem);
				ap.processActionBlock(abEnteredDataSet);

				Logger.logInfo("SQLResults","enteredDataSetBlock  , start row="+start+" and end row="+end);
				start=start+MaxParameterInAction;
				end=end+MaxParameterInAction;
			}
			if(MaxParameterInAction*tmp<dsDataSet.getRowCount()){
				start=MaxParameterInAction*tmp;
				end=dsDataSet.getRowCount();
				Logger.logInfo("DataIntegration_v2","Start enteredDataSetBlock  , start row="+start+" and end row="+end);
				HashMap<String, String>  hmEnterDataItem = new HashMap<String, String>();
				hmEnterDataItem.put("sdcid","Sample");
				hmEnterDataItem.put("keyid1", dsDataSet.getColumnValues("keyid1",start,end,";"));
				hmEnterDataItem.put("paramlistid", dsDataSet.getColumnValues("paramlistid",start,end,";"));
				hmEnterDataItem.put("paramlistversionid", dsDataSet.getColumnValues("paramlistversionid",start,end,";"));
				hmEnterDataItem.put("variantid",dsDataSet.getColumnValues("variantid",start,end,";"));
				hmEnterDataItem.put("dataset",dsDataSet.getColumnValues("dataset",start,end,";"));
				hmEnterDataItem.put("paramid", dsDataSet.getColumnValues("paramid", start,end,";"));
				hmEnterDataItem.put("paramtype", dsDataSet.getColumnValues("paramtype", start,end,";"));
				hmEnterDataItem.put("replicateid", dsDataSet.getColumnValues("replicateid", start,end,";"));
				hmEnterDataItem.put("enteredtext", dsDataSet.getColumnValues("result", start,end,";"));
				hmEnterDataItem.put("flagcalcullaunched","true");
				hmEnterDataItem.put("propsmatch",sPropsmatch);


				ActionBlock abEnteredDataSet = new ActionBlock();
				abEnteredDataSet.setAction("DataIntegration_v2","EnterDataItem","1",hmEnterDataItem);
				ap.processActionBlock(abEnteredDataSet);

				Logger.logInfo("DataIntegration_v2","End enteredDataSetBlock  , start row="+start+" and end row="+end);
			}
		}catch(SapphireException e){
			Logger.logError((new StringBuilder("Exception - ")).append(e.getMessage()).toString());
			setError("ACTION Error","Error add dataset SQLResults.");
			throw new SapphireException("Exception - " + e.getMessage());
		}
	}



	private DataSet getDataSetQuery(DataSet dsParameter,StringBuffer sbSelectClause,StringBuffer sbFromClause,StringBuffer sbWhereClause ){

		Logger.logInfo("TELESURVEILLANCE_V2", "Method getDataSetQuery Start...");

		DataSet dsReturn = new DataSet();
		DataSet dsReturnTmp = new DataSet();
		StringBuffer sbSQL=new StringBuffer("");
		StringBuffer sbSdidataInfo=new StringBuffer("");
		int MaxParameterInRequest=50;

		if(dsParameter.getRowCount()>0){

			int nbCombination=dsParameter.getRowCount();
			int tmp=dsParameter.getRowCount()/MaxParameterInRequest;

			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("getDataSetQuery nbCombination = ")).append(nbCombination).append(" and tmp = ").append(tmp));

			for(int i=1;i<(tmp+1);i++){
				dsReturnTmp = new DataSet();
				int cmpt_start=(i*MaxParameterInRequest)-MaxParameterInRequest;
				sbSdidataInfo.delete(0,sbSdidataInfo.length());
				Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("getDataSetQuery loop = ")).append(i).append(" and cmpt_start = ").append(cmpt_start).append(" and end_loop = ").append((i*MaxParameterInRequest)));
				for(int j=cmpt_start;j<(i*MaxParameterInRequest);j++){
					if(j==cmpt_start){
						sbSdidataInfo.append("(");
					}
					sbSdidataInfo.append( "( ");

					sbSdidataInfo.append( " sdcid='").append("Sample").append("' AND ");
					sbSdidataInfo.append( " keyid1='").append(dsParameter.getValue(j, "keyid1", "")).append("' AND ");
					sbSdidataInfo.append( " paramlistid='").append(dsParameter.getValue(j, "paramlistid", "")).append("' AND ");
					sbSdidataInfo.append( " paramlistversionid='").append(dsParameter.getValue(j, "paramlistversionid", "")).append("' AND ");
					sbSdidataInfo.append( " variantid='").append(dsParameter.getValue(j, "variantid", "")).append("' AND ");
					sbSdidataInfo.append( " dataset='").append(dsParameter.getValue(j, "dataset", "")).append("'");

					sbSdidataInfo.append(") ");
					if(j!=(i*MaxParameterInRequest)-1){
						sbSdidataInfo.append(" OR ");
					}
					if(j==(i*MaxParameterInRequest)-1){
						sbSdidataInfo.append(")");
					}
				}
				sbSQL.delete(0,sbSQL.length());
				sbSQL.append(" SELECT ");
				sbSQL.append(sbSelectClause.toString());
				sbSQL.append(" FROM ");
				sbSQL.append(sbFromClause.toString());
				sbSQL.append(" WHERE ");
				if(sbWhereClause.length()!=0){
					sbSQL.append(sbWhereClause.toString());
					sbSQL.append(" AND ");
				}
				sbSQL.append(sbSdidataInfo.toString());
				dsReturnTmp=super.getQueryProcessor().getSqlDataSet(sbSQL.toString());
				Logger.logDebug("TELESURVEILLANCE_V2", "dsReturnTmp:");
				dsReturnTmp.showData();
				for(int k=0;k<dsReturnTmp.getRowCount();k++){
					dsReturn.copyRow(dsReturnTmp,k,1);
				}
			}
			if(nbCombination>(tmp*MaxParameterInRequest)){
				dsReturnTmp=new DataSet();
				int cmpt_start=tmp*MaxParameterInRequest;
				sbSdidataInfo.delete(0,sbSdidataInfo.length());
				for(int j=cmpt_start;j<nbCombination;j++){
					if(j==cmpt_start){
						sbSdidataInfo.append("(");
					}
					sbSdidataInfo.append( "( ");
					sbSdidataInfo.append( " sdcid='").append("Sample").append("' AND ");
					sbSdidataInfo.append( " keyid1='").append(dsParameter.getValue(j, "keyid1","")).append("' AND ");
					sbSdidataInfo.append( " paramlistid='").append(dsParameter.getValue(j, "paramlistid","")).append("' AND ");
					sbSdidataInfo.append( " paramlistversionid='").append(dsParameter.getValue(j,"paramlistversionid","")).append("' AND ");
					sbSdidataInfo.append( " variantid='").append(dsParameter.getValue(j, "variantid","")).append("' AND ");
					sbSdidataInfo.append( " dataset='").append(dsParameter.getValue(j, "dataset","")).append("'");
					sbSdidataInfo.append(") ");
					if(j!=nbCombination-1){
						sbSdidataInfo.append(" OR ");
					}
					if(j==nbCombination-1){
						sbSdidataInfo.append(")");
					}
				}
				sbSQL.delete(0,sbSQL.length());
				sbSQL.append(" SELECT ");
				sbSQL.append(sbSelectClause.toString());
				sbSQL.append(" FROM ");
				sbSQL.append(sbFromClause.toString());
				sbSQL.append(" WHERE ");
				if(sbWhereClause.length()!=0){
					sbSQL.append(sbWhereClause.toString());
					sbSQL.append(" AND ");
				}
				sbSQL.append(sbSdidataInfo.toString());
				dsReturnTmp=super.getQueryProcessor().getSqlDataSet(sbSQL.toString());
				Logger.logInfo("TELESURVEILLANCE_V2", "dsReturnTmp:");
				dsReturnTmp.showData();
				for(int k=0;k<dsReturnTmp.getRowCount();k++){
					dsReturn.copyRow(dsReturnTmp,k,1);
				}
			}
			Logger.logInfo("TELESURVEILLANCE_V2", "dsReturn:");
			dsReturn.showData();
		}

		Logger.logInfo("TELESURVEILLANCE_V2", "Method getDataSetQuery End.");
		return dsReturn;

	}

	protected void addAttachmentEvent(String sUploadFile,String sEventid,String sOriginFileName) throws Exception{

		Logger.logInfo("TELESURVAILLANCE_V2", "Method addAttachmentEvent Start...");

		ActionBlock ab = new ActionBlock();
		String an = "AddAttachment";
		ab.setAction(an, "AddSDIAttachment", "1");
		ab.setActionProperty(an, "sdcid", "Event");
		ab.setActionProperty(an, "keyid1", sEventid);
		ab.setActionProperty(an, "filename", sUploadFile);
		ab.setActionProperty(an, "type", "R");
		ab.setActionProperty(an, "description", "Interface Data Filtered");
		ap.processActionBlock(ab);

		Logger.logInfo("TELESURVAILLANCE_V2", "Method addAttachmentEvent End.");

	}

	/**
	 * updateStatus : run SQLResults on distinct sample in DataSet dsAnalyse
	 * @param sbListOfKeyid1 : list sample id separator : ";"
	 * @throws Exception
	 */
	protected void executeSQLResults(DataSet dsAnalyse) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method executeSQLResults Start...");

		@SuppressWarnings("unchecked")

     	String uniquekey = OpalUtil.getUniqueValues(dsAnalyse.getColumnValues("keyid1", ";"), ";");
     	DataSet dsKey=new DataSet();
     	dsKey.addColumnValues("sampleid",DataSet.STRING, uniquekey, ";" );

		int MaxParameterInAction=130;
		int tmp=dsKey.getRowCount()/MaxParameterInAction;
		int start=0;
		int end=MaxParameterInAction;

		//Execute SQLResults (ADD GAD KILLING V3)
		for(int i=0;i<tmp;i++){
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("START SQLResults , start row = ")).append(start).append(" and end row = ").append(end));
			HashMap<String, String>  hmpSQLResults = new HashMap<String, String>();
			hmpSQLResults.put("sdcid", "Sample");
			hmpSQLResults.put("keyid1", dsKey.getColumnValues("sampleid", start, end, ";"));
			ActionBlock abSQLResults = new ActionBlock();
			abSQLResults.setAction((new StringBuffer("SQLResults")).append(i).toString(), "SQLResults", "1", hmpSQLResults);
			ap.processActionBlock(abSQLResults);
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("END SQLResults , start row = ")).append(start).append(" and end row = ").append(end));
			start=start+MaxParameterInAction;
			end=end+MaxParameterInAction;
		}
		if(MaxParameterInAction*tmp<dsKey.getRowCount()){
			start=MaxParameterInAction*tmp;
			end=dsKey.getRowCount();
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("START SQLResults , start row = ")).append(start).append(" and end row = ").append(end));
			HashMap<String, String>  hmpSQLResults = new HashMap<String, String>();
			hmpSQLResults.put("sdcid", "Sample");
			hmpSQLResults.put("keyid1", dsKey.getColumnValues("sampleid", start, end, ";"));
			ActionBlock abSQLResults = new ActionBlock();
			abSQLResults.setAction("SQLResultsLAST", "SQLResults", "1", hmpSQLResults);
			ap.processActionBlock(abSQLResults);
			Logger.logDebug("TELESURVEILLANCE_V2", (new StringBuffer("END SQLResults , start row = ")).append(start).append(" and end row = ").append(end));
		}



		Logger.logInfo("TELESURVEILLANCE_V2", "Method executeSQLResults End.");

	}

	/*------------------ Add by Marc Couture 06/20/2011 ---------------------*/
	private Calendar transformDate(Date d) throws Exception{

		Logger.logInfo("TELESURVEILLANCE_V2", "Method TransformDate Start...");

		DataSet dsDate = new DataSet(connectionInfo);
		dsDate.addColumn("dt_to_update", DataSet.DATE);
		dsDate.addRow();

		dsDate.setDate(0, "dt_to_update", new Timestamp(d.getTime()) );

		Logger.logInfo("TELESURVEILLANCE_V2", "Method TransformDate End.");

		return dsDate.getCalendar(0, "dt_to_update");

	}

	/**
	 * Used in background to warn for success or error during DataFiltered (TeleSurveillance)
	 * @param dsNewFileInfoCopy
	 * @param props
	 * @param e
	 * @throws Exception
	 */
	private void sendBulletin(PropertyList props, DataSet dsNewFileInfoCopy, String sExceptionType, Exception excpt) throws SapphireException{

		try{

			Logger.logInfo("TELESURVEILLANCE_v2", "Method sendBulletin Start...");

			String sEventid = props.getProperty("post_eventid", "");
			String sUploadFile = "";
			if (dsNewFileInfoCopy!=null)
				sUploadFile = dsNewFileInfoCopy.getValue(0, "newfilename");
			String sCurrentuser = props.getProperty("post_userdataimport");

			if(sCurrentuser.length() == 0)
				return;

			boolean bSuccess = true;

			if( sExceptionType != null )
				bSuccess = false;

			ActionBlock ab = new ActionBlock();

			//Action for send bulletin
			ab.setAction("SendBulletin", "SendBulletin", "1");
			ab.setActionProperty("SendBulletin", "source", sCurrentuser);
			ab.setActionProperty("SendBulletin", "user", sCurrentuser);

			//Action for edit task status
			ab.setAction("EditTaskStatus", "EditSDI", "1");
			ab.setActionProperty("EditTaskStatus", "sdcid", "HYDREToDoList");
			ab.setActionProperty("EditTaskStatus", "keyid1", sHYDREToDoListId);

			if(bSuccess){

				//Success

				//SendBulletin Action
				ab.setActionProperty("SendBulletin", "description", (new StringBuffer("Success: import on the event \"").append(sEventid).append("\".")).toString());
				ab.setActionProperty("SendBulletin", "body", (new StringBuffer("<font color=green>The file \"").append(sUploadFile).append("\" has been sucessfully imported on the event \"").append(sEventid).append("\".")).toString());
				ab.setActionProperty("SendBulletin", "priority", "N");

				//Edit HYDREDoToList status task
				ab.setActionProperty("EditTaskStatus", "hydretodoliststatus", "D");


			}else{

				//Fail
				String sExceptionMsg = new StringBuilder(sExceptionType).append(excpt.getMessage()).toString();
				String errmsg=(new StringBuffer("<font color=red>The file \"").append(sUploadFile).append("\" has not been sucessfully imported on the event \"").append(sEventid).append("\". ").append(sExceptionMsg)).toString();

				//SendBulletin Action
				ab.setActionProperty("SendBulletin", "description", (new StringBuffer("Error: import on the event \"").append(sEventid).append("\".")).toString());
				ab.setActionProperty("SendBulletin", "body", errmsg);
				ab.setActionProperty("SendBulletin", "priority", "Y");

				//Edit HYDREDoToList status task
				ab.setActionProperty("EditTaskStatus", "hydretodoliststatus", "E");

			}

			//Launch Next Task
			ab.setAction("LaunchNextTask", "RunHYDREToDoList", "1");

			ap.processActionBlock(ab, true);

			Logger.logInfo("TeleSurveillance_v2", "Procedure sendBulletin End.");

		}
		catch(Exception e){
			throw new SapphireException(new StringBuilder("Exception bulletin - ").append(e.getMessage()).toString());
		}

	}

}
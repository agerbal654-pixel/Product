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
import java.util.TimeZone;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

/**
 * <B>Description:</B> Create HTML code for right iFrame and Import Data into Event's Sample Analyses
 * @author fraber
 * <BR>SPLIMS LabVantage
 * @version  DataIntegration_V2.java
 * <BR> Creation: 2010/03/25
 * <BR> Modification:
 */
public class DataIntegration_v2 extends BaseAction{

	public QueryProcessor qp = null;
	public ActionProcessor ap = null;
	protected DataSet dsAnalysesInfos=null;
	protected DataSet dsSampleDate_toUpdate = null;
	protected BufferedReader buffer = null;
	protected StringBuilder sHTML= null;
	protected String file_separator=";";
	protected ArrayList<String> line = null;
	protected ArrayList<String> aIndexLineOK = null;
	protected BigDecimal altitude = null;
	protected BigDecimal height = null;
	protected String sCurrentuser = "";
	protected String sUserDataImport = "";
	private int task_offset = -1;
	private String sHYDREToDoListId = "";
	private String sUsertimeZone = "";

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("DATAINTEGRATION_V2", "Action DataIntegration_v2 Start...");

		String eventid = "";
		String sOriginFileName = "";
		String sPathOrganization = "";
		String sSplitDateFile = "";

		try {

			//OPEN CONNECTIONS
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();

			//GET INPUT PROPERTIES
			String keyid1 = props.getProperty("post_keyid1","").replaceAll("@@",";");
			String paramlistid = props.getProperty("post_paramlistid","").replaceAll("@@",";");
			String paramlistversionid = props.getProperty("post_paramlistversionid","").replaceAll("@@",";");
			String variantid = props.getProperty("post_variantid","").replaceAll("@@",";");
			String dataset = props.getProperty("post_dataset","").replaceAll("@@",";");
			String paramid = props.getProperty("post_paramid","").replaceAll("@@",";");
			String paramtype = props.getProperty("post_paramtype","").replaceAll("@@",";");
			String datatypes = props.getProperty("post_datatypes","").replaceAll("@@",";");
			String paraminfile = props.getProperty("post_paraminfile","").replaceAll("@@",";");

			String sColpositioninfile= props.getProperty("post_colpositioninfile","").replaceAll("@@",";");

			String uploadfile = props.getProperty("post_uploadfile");
			String date_format = props.getProperty("post_date_format");
			String hour_format = props.getProperty("post_hour_format");
			String csvfile_separator=props.getProperty("post_csvfile_separator");
			sHYDREToDoListId = props.getProperty("hydretodolistid");
			sUsertimeZone = props.getProperty("post_usertimezone");

			if( csvfile_separator.equals("comma") || csvfile_separator.equals(",") ){
				file_separator=",";
			}
			else if(csvfile_separator.equals("semicolon") || csvfile_separator.equals(";") ){
				file_separator=";";
			}
			//String decimal_separator=props.getProperty("post_decimal_separator");
			String flagimport = props.getProperty("post_import");
			String samplepointid = props.getProperty("post_samplepointid");
			String importmethod = props.getProperty("post_importmethod","");

			String sTaskOffset = props.getProperty("post_offset");
			if(sTaskOffset != null && sTaskOffset.length() > 0)
				task_offset = Integer.parseInt(sTaskOffset);

			sCurrentuser = props.getProperty("post_currentuser","");
			sUserDataImport = props.getProperty("post_userdataimport","");
			eventid = props.getProperty("post_eventid");
			sPathOrganization = props.getProperty("post_pathorganization","");
			sSplitDateFile = props.getProperty("post_splitdatefile","");
			sOriginFileName = getFileName(uploadfile);

			//For big file, need to split file
			if( !importmethod.equalsIgnoreCase("Interactive Integration") && !flagimport.equalsIgnoreCase("N") ){

				getFileInfo(uploadfile);
				String sSampleIds = getEventInfo(eventid);
				int tmp = uploadfile.lastIndexOf(File.separator);
				String sPathName = uploadfile.substring(0, tmp);

				//Split File By Month or Year
				DataSet dsNewFileEventInfo = splitFile(importmethod, date_format, sOriginFileName, sPathName, eventid, sSampleIds, sPathOrganization);

				//Delete file
				Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("Delete file ").append(uploadfile)));
				(new File(uploadfile) ).delete();

				addAttachmentEvent(dsNewFileEventInfo);

				//Add To Do List Entry for each new File
				addToDoList(dsNewFileEventInfo, date_format, hour_format, flagimport, samplepointid, paraminfile, sPathOrganization);
				StringBuilder sHTML_out=screateHTMLOut(dsNewFileEventInfo,sPathOrganization);

				props.setProperty("out_html", sHTML_out.toString());
				String sOutput = buildHTMLOutput(dsNewFileEventInfo).toString();
				Logger.logInfo("Setting HTML output : ", sOutput);
				props.setProperty("data_import_out_html", sOutput);

				//Launch Next Task
				ActionBlock ab=new ActionBlock();
				ab.setAction("LaunchNextTask", "RunHYDREToDoList", "1");
				ap.processActionBlock(ab);

			}

			else{

				// AttachFile and Move File (currentuser is Not Empty on BackGruond Process)
				if( sCurrentuser.equals("") && !flagimport.equalsIgnoreCase("N") ){

					long start = System.currentTimeMillis();
					DataSet dsNewFileInfo = moveFile(uploadfile, eventid, sOriginFileName, sPathOrganization);

					//Delete file
					Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("Delete file ").append(uploadfile)));
					(new File(uploadfile) ).delete();

					uploadfile = dsNewFileInfo.getValue(0, "uploadfile", "");
					sOriginFileName = dsNewFileInfo.getValue(0, "newfilename", "");
					Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("TIME: ")).append( System.currentTimeMillis() - start ).append("ms").toString() );
					addAttachmentEvent(uploadfile, eventid, sOriginFileName);

				}

				createDataSet(keyid1, paramlistid, paramlistversionid, variantid, dataset, paramid, paramtype, datatypes, paraminfile,sColpositioninfile);

				getFileInfo(uploadfile);
				if(sColpositioninfile.equals(""))
					addIndexParamInFile();

				aIndexLineOK=new ArrayList<String>();
				for(int i=1; i<line.size(); i++){
					aIndexLineOK.add(""+i);
				}

				StringBuilder sHTML_out=new StringBuilder();
				if( flagimport.equalsIgnoreCase("N") ){
					sHTML_out = createHTMLPage();
				}

				else{

					dsSampleDate_toUpdate = new DataSet();
					dsSampleDate_toUpdate.addColumn("sampleid", DataSet.STRING);
					dsSampleDate_toUpdate.addColumn("newdate", DataSet.DATE);
					dsSampleDate_toUpdate.addColumn("date",DataSet.DATE);
					dsSampleDate_toUpdate.addColumn("hour",DataSet.STRING);

					sHTML_out = importData2(date_format, hour_format, sCurrentuser);

					sendBulletin(eventid, sOriginFileName, sCurrentuser, true, "", sSplitDateFile);

				}

				props.setProperty("out_html", sHTML_out.toString());

			}

			Logger.logInfo("DATAINTEGRATION_V2", "Action DataIntegration end.");

		}

		catch (NumberFormatException nf_e) {
			Logger.logError("DATAINTEGRATION_V2", (new StringBuilder("NumberFormatException - ").append(nf_e.getMessage())).toString());
			try{
				sendBulletin(eventid,sOriginFileName,sCurrentuser,false,(new StringBuffer("NumberFormatException - ").append(nf_e.getMessage())).toString(),sSplitDateFile);
				props.setProperty("exception_msg", (new StringBuffer("NumberFormatException - ").append(nf_e.getMessage())).toString());
			}catch(Exception ebulletin){
				props.setProperty("exception_msg", new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage()).toString());
				throw new SapphireException((new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage())).toString());
			}
			throw new SapphireException((new StringBuffer("NumberFormatException - ").append(nf_e.getMessage())).toString());

		}catch (IOException io_e) {
			Logger.logError("DATAINTEGRATION_V2", (new StringBuilder("IOException - ").append(io_e.getMessage())).toString());
			try{
				props.setProperty("exception_msg", (new StringBuffer("NumberFormatException - ").append(io_e.getMessage())).toString());
				sendBulletin(eventid, sOriginFileName, sCurrentuser, false, (new StringBuffer("IOException - ").append(io_e.getMessage())).toString(), sSplitDateFile);
			}catch(Exception ebulletin){
				props.setProperty("exception_msg", new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage()).toString());
				throw new SapphireException((new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage())).toString());
			}
			throw new SapphireException((new StringBuffer("IOException - ").append(io_e.getMessage())).toString());

		}catch (SapphireException sapph_e){

			Logger.logError("DATAINTEGRATION_V2", (new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
			try{
				props.setProperty("exception_msg", (new StringBuffer("NumberFormatException - ").append(sapph_e.getMessage())).toString());
				sendBulletin(eventid,sOriginFileName,sCurrentuser,false,(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString(),sSplitDateFile);
			}catch(Exception ebulletin){
				props.setProperty("exception_msg", new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage()).toString());
				throw new SapphireException((new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage())).toString());
			}
			throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());

		}catch (Exception e) {

			Logger.logError("DATAINTEGRATION_V2", (new StringBuffer("Exception - ").append(e.getMessage())).toString());
			try{
				props.setProperty("exception_msg", (new StringBuffer("NumberFormatException - ").append(e.getMessage())).toString());
				sendBulletin(eventid,sOriginFileName,sCurrentuser,false,(new StringBuffer("Exception - ").append(e.getMessage())).toString(),sSplitDateFile);
			}catch(Exception ebulletin){
				props.setProperty("exception_msg", new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage()).toString());
				throw new SapphireException((new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage())).toString());
			}
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		finally{
			if (buffer!=null){
				try{
					buffer.close();
				}
				catch(IOException ioefinally){
					Logger.logError("DATAINTEGRATION_V2", (new StringBuilder("IOException - ").append(ioefinally.getMessage())).toString());
					try{
						props.setProperty("exception_msg", (new StringBuffer("NumberFormatException - ").append(ioefinally.getMessage())).toString());
						sendBulletin(eventid,sOriginFileName,sCurrentuser,false,(new StringBuffer("IOException - ").append(ioefinally.getMessage())).toString(),sSplitDateFile);
					}catch(Exception ebulletin){
						props.setProperty("exception_msg", new StringBuffer("Exception bulletin - ").append(ebulletin.getMessage()).toString());
						throw new SapphireException((new StringBuffer("Exception bulletin - ").append(ebulletin.getMessage())).toString());
					}
					throw new SapphireException((new StringBuffer("IOException - ").append(ioefinally.getMessage())).toString());
				}
			}
		}
	}

	/**
	 * getEventInfo : get samples from current Event
	 * @param sEventid
	 * @return Sample list separtor ";"
	 * @throws Exception
	 */
	protected String getEventInfo(String sEventid) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method getEventInfo Start...");

		StringBuffer sSQL=new StringBuffer("");
		sSQL.append("SELECT s_sampleid ");
		sSQL.append("FROM s_sample ");
		sSQL.append("WHERE u_eventid = '").append(sEventid).append("'");
		DataSet dsSampleEvent=qp.getSqlDataSet(sSQL.toString());

		Logger.logInfo("DATAINTEGRATION_V2", "Method getEventInfo end.");

		return dsSampleEvent.getColumnValues("s_sampleid", ";");

	}

	/**
	 * getFileName : Return title of file selected without directory path (FORMAT [sysuserid]_CURRENT_TIMESTAMP_FILENAME, ex: "admin_1270216227703_test.csv")
	 * @param sUploadfilepath : file path : ex //sapphire2/Interface/Danone/DataIntegration/admin_1270216227703_test.csv
	 * @return
	 * @throws Exception
	 */
	protected String getFileName(String sUploadfilepath) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method getFileName start...");

		String []sTabTmp=StringUtil.split(sUploadfilepath,File.separator);
		String sFileName=sTabTmp[sTabTmp.length-1];

		Logger.logInfo("DATAINTEGRATION_V2", "Method getFileName end.");

		return sFileName;

	}

	/**
	 * moveFile: check if path oragnization is ok and move the file in this directory.
	 * @param uploadfile : file path : ex //sapphire2/Interface/Danone/DataIntegration/admin_1270216227703_test.csv
	 * @param eventid : current Event Id
	 * @param sOriginFileName : only File Name (without path)
	 * @param sPathOrganization : Data integration path (defined on Event Oragnization)
	 * @return DataSet with new file title and new filepath
	 * @throws Exception
	 */
	protected DataSet moveFile(String uploadfile, String eventid, String sOriginFileName, String sPathOrganization)throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method moveFile Start...");

		//Check Organization Path
		if(sPathOrganization.length()==0){
			Logger.logError("DATAINTEGRATION_V2", (new StringBuffer("All Data directory is not defined.")).toString());
			throw new SapphireException((new StringBuffer("All Data directory is not defined.")).toString());
		}
		if(sPathOrganization.substring(sPathOrganization.length()-1,sPathOrganization.length()).equals(File.separator)||
				sPathOrganization.substring(sPathOrganization.length()-1,sPathOrganization.length()).equals("/")){
			Logger.logInfo("DATAINTEGRATION_V2", "Error path file separtor at the end");
			sPathOrganization=sPathOrganization.substring(0,sPathOrganization.length()-1);
		}

		//Get new file name
		StringBuffer newFileTitle = new StringBuffer("");
		newFileTitle.append(sOriginFileName.substring(0, sOriginFileName.lastIndexOf("."))).append("_").append(eventid).append(".csv");

		DataSet dsNewFileInfo=new DataSet();
		dsNewFileInfo.addColumn("uploadfile", DataSet.STRING);
		dsNewFileInfo.addColumn("newfilename", DataSet.STRING);
		int newRow=dsNewFileInfo.addRow();
		dsNewFileInfo.setString(newRow, "newfilename", newFileTitle.toString());
		dsNewFileInfo.setString(newRow, "uploadfile", (new StringBuffer(sPathOrganization).append(File.separator).append(newFileTitle)).toString());
		Logger.logInfo("********CUSTOM INFO : dsNewFileInfo");
		dsNewFileInfo.showData();

		//CreatNewFile in new Folder
		BufferedWriter bwUploadFile = null;
		FileReader file = null;
		BufferedReader buffer1 = null;

		try{

			bwUploadFile= new BufferedWriter(new FileWriter((new StringBuffer(sPathOrganization).append(File.separator).append(newFileTitle)).toString()));
			file = new FileReader(uploadfile);
			buffer1 = new BufferedReader(file);
			String sLine="";
			int iLinecounter=0;
			while ((sLine = buffer1.readLine()) != null) {
				if(iLinecounter!=0)bwUploadFile.newLine();
				bwUploadFile.write(sLine);
				iLinecounter++;
			}
			if (buffer1!=null)
				buffer1.close();

			if( bwUploadFile != null )
				bwUploadFile.close();

			Logger.logInfo("DATAINTEGRATION_V2", "Method moveFile end.");

			return dsNewFileInfo;

		}
		finally{
			try{
				if (buffer1!=null)
					buffer1.close();
				if( bwUploadFile != null )
					bwUploadFile.close();
			}
			catch(IOException e){
				Logger.logError((new StringBuffer("IOException (3) - ").append(e.getMessage())).toString());
				throw new SapphireException((new StringBuffer("IOException (3) - ").append(e.getMessage())).toString());
			}
		}

	}

	/**
	 * splitFile: split file (1 by month or by Year and for each create a new Event and all samples linked (Selected Event is the template).
	 * @param importmethod : "Batch - By month" or "Batch - By year"
	 * @param Date_Format :  date format in file First Column in file)
	 * @param sOriginFileName : only File Name (without path)
	 * @param sPathName : File path
	 * @param sOriginEventid : selected Event Id
	 * @param sSampleIds : list of samples links to event "template"
	 * @param sPathOrganization : Data integration path (defined on Event Oragnization)
	 * @return DataSet with new Event Id created and new Filepath
	 * @throws Exception
	 */
	protected DataSet splitFile(String importmethod, String Date_Format, String sOriginFileName,
			String sPathName, String sOriginEventid, String sSampleIds, String sPathOrganization) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method splitFile Start...");

		//Check Organization Path
		if(sPathOrganization.length()==0){
			Logger.logError((new StringBuffer("All Data directory is not defined.")).toString());
			throw new SapphireException((new StringBuffer("All Data directory is not defined.")).toString());
		}

		if(sPathOrganization.substring(sPathOrganization.length()-1, sPathOrganization.length()).equals(File.separator)||
				sPathOrganization.substring(sPathOrganization.length()-1, sPathOrganization.length()).equals("/")){
			Logger.logInfo("********CUSTOM INFO : error path file separtor at the end");
			sPathOrganization = sPathOrganization.substring(0, sPathOrganization.length()-1);
		}

		BufferedWriter bwUploadFile = null;

		try{

			StringBuilder sFormatDate = new StringBuilder();
			sFormatDate.append(Date_Format);
			GregorianCalendar calendar = new GregorianCalendar();

			int iCurrentYear = -1;
			int iLastYear = -1;
			int iCurrentMonth = -1;
			int iLastMonth = -1;
			int iIndexFile = 0;

			String sNewEventid = "";
			String sCurrentline = "";
			String sHeaderLine = line.get(0);

			DataSet dsNewFileInfo = new DataSet();
			dsNewFileInfo.addColumn("filename", DataSet.STRING);
			dsNewFileInfo.addColumn("eventid", DataSet.STRING);
			dsNewFileInfo.addColumn("filetitle", DataSet.STRING);
			dsNewFileInfo.addColumn("filedate", DataSet.STRING);

			for(int i=1; i<line.size(); i++){

				//Get Line in the Origine Big FILE
				sCurrentline=line.get(i);

				//Get Date in File
				String sTabTmp[] = StringUtil.split(sCurrentline, file_separator);
				calendar.setTime(new SimpleDateFormat(sFormatDate.toString()).parse(sTabTmp[0].trim()));

				iCurrentYear = calendar.get(GregorianCalendar.YEAR);
				iCurrentMonth = (calendar.get(GregorianCalendar.MONTH) + 1);
				Logger.logInfo("DATAINTEGRATION", (new StringBuffer("Current Years/Month: ").append(iCurrentYear).append("/").append(iCurrentMonth)).toString());
				Logger.logInfo("DATAINTEGRATION", (new StringBuffer("Last Years/Month: ").append(iLastYear).append("/").append(iLastMonth)).toString());

				if( (      importmethod.equals("Batch - By Year") && iLastYear != iCurrentYear )
						|| ( importmethod.equals("Batch - By Month") && ( iLastYear != iCurrentYear || iLastMonth != iCurrentMonth ) ) ){

					//createEvent();
					//createFile
					int newRow = dsNewFileInfo.addRow();

					if(importmethod.equals("Batch - By Year")){
						dsNewFileInfo.setString(newRow, "filedate", new StringBuffer(String.valueOf(iCurrentYear)).toString());
					}else{
						if(iCurrentMonth<10){
							dsNewFileInfo.setString(newRow, "filedate", new StringBuffer("0").append(String.valueOf(iCurrentMonth)).append("/").append(String.valueOf(iCurrentYear)).toString());
						}
						else{
							dsNewFileInfo.setString(newRow, "filedate", new StringBuffer(String.valueOf(iCurrentMonth)).append("/").append(String.valueOf(iCurrentYear)).toString());
						}
					}
					Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("filedate: ").append(dsNewFileInfo.getValue(newRow,"filedate","") )) );
					if(iIndexFile!=0){
						sNewEventid=createEvent(sOriginEventid, sSampleIds);
					}else{
						sNewEventid=sOriginEventid;
					}
					dsNewFileInfo.setString(newRow,"eventid",sNewEventid);

					StringBuffer newFileTitle = new StringBuffer("");
					newFileTitle.append(sOriginFileName.substring(0, sOriginFileName.lastIndexOf("."))).append("_").append(sNewEventid).append(".csv");
					dsNewFileInfo.setString(newRow, "filetitle", newFileTitle.toString());
					StringBuffer newFileName = new StringBuffer("");

					newFileName.append(sPathOrganization).append(File.separator).append(newFileTitle);
					dsNewFileInfo.setString(newRow, "filename", newFileName.toString());

					if( bwUploadFile != null )
						bwUploadFile.close();

					//fwUploadFile = new FileWriter(newFileName.toString());
					Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("newFileName = ") ).append(newFileName) );
					bwUploadFile = new BufferedWriter(new FileWriter(newFileName.toString()));
					//write first line with columns title
					bwUploadFile.write(sHeaderLine);
					iIndexFile++;

				}

				bwUploadFile.newLine();
				bwUploadFile.write(sCurrentline);
				iLastYear = iCurrentYear;
				iLastMonth = iCurrentMonth;

			}
			//close last file
			if( bwUploadFile != null )
				bwUploadFile.close();
			Logger.logInfo("DATAINTEGRATION_V2", "dsNewFileInfo");
			dsNewFileInfo.showData();
			Logger.logInfo("DATAINTEGRATION", "Method splitFile end.");

			return dsNewFileInfo;

		}
		finally{
			try{
				if( bwUploadFile != null )
					bwUploadFile.close();
			}
			catch(IOException e){
				Logger.logError((new StringBuffer("IOException (2) - ").append(e.getMessage())).toString());
				setError((new StringBuffer("IOException (2) - ").append(e.getMessage())).toString());
				throw new SapphireException((new StringBuffer("IOException (2) - ").append(e.getMessage())).toString());
			}
		}
	}

	/**
	 * createEvent :  create new Event and samples for each split file
	 * @param sOriginEventid : Event Selected
	 * @param sSampleIds :  list of samples links to event "template"
	 * @return New Event Id
	 * @throws Exception
	 */
	protected String createEvent(String sOriginEventid,String sSampleIds) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method createEvent Start...");

		//Creation Event
		ActionBlock ab = new ActionBlock();
		String an = "AddEvent";
		ab.setAction(an, "AddSDI", "1");
		ab.setActionProperty(an, "sdcid", "Event");
		ab.setActionProperty(an, "templateid", sOriginEventid);
		ab.setActionProperty(an, "copies","1");
		ap.processActionBlock(ab);
		String sNewEventId = ab.getActionProperty(an, "newkeyid1");

		String []sTabSampleIds=StringUtil.split(sSampleIds,";");


		for(int i=0;i<sTabSampleIds.length;i++){
			Logger.logInfo("DATAINTEGRATION_V2", (new StringBuffer("Copy Sample Start: ") ).append(sTabSampleIds[i]));

			ab = new ActionBlock();
			an = "AddSample";
			ab.setAction(an, "AddSDI", "1");
			ab.setActionProperty(an, "sdcid", "Sample");
			ab.setActionProperty(an, "templateid", sTabSampleIds[i]);
			ab.setActionProperty(an, "copies", "1");
			ab.setActionProperty(an, "u_eventid", sNewEventId);
			ap.processActionBlock(ab);
			String sNewSampleId = ab.getActionProperty(an, "newkeyid1");

			//get sdi link to sample
			StringBuffer sbSQLReportContact=new StringBuffer("");
			sbSQLReportContact.append("SELECT u_reportcontactid ");
			sbSQLReportContact.append("FROM u_reportcontact ");
			sbSQLReportContact.append("WHERE u_sdcid='Sample' ");
			sbSQLReportContact.append("AND u_keyid1='").append(sTabSampleIds[i]).append("'");
			DataSet dsReportContact=qp.getSqlDataSet(sbSQLReportContact.toString());
			Logger.logInfo("DATAINTEGRATION_V2", "dsReportContact:");
			dsReportContact.showData();

			for(int j=0;j<dsReportContact.getRowCount();j++){
				HashMap<String, String>  hmAddReportContact = new HashMap<String, String>();
				hmAddReportContact.put("sdcid", "ReportContact");
				hmAddReportContact.put("templateid", dsReportContact.getValue(j, "u_reportcontactid", ""));
				hmAddReportContact.put("copies", "1");
				hmAddReportContact.put("u_keyid1", sNewSampleId);
				ActionBlock ab2 = new ActionBlock();
				ab2.setAction( (new StringBuffer("AddReportContact") ).append(j).toString(), "AddSDI", "1", hmAddReportContact);
				ap.processActionBlock(ab2);
			}

		}

		Logger.logInfo("DATAINTEGRATION_V2", "Method createEvent End.");

		return sNewEventId;

	}

	/**
	 * addToDoList : add a schedule task (background process) for each split file
	 * @param dsNewFileEventInfo : Dataset include FIle info and new Eventinfo
	 * @param date_format : info on page Data Integration (must be the same for schedule task)
	 * @param hour_format : info on page Data Integration
	 * @param flagimport : info on page Data Integration
	 * @param samplepointid : info on page Data Integration
	 * @param paraminfile : info on page Data Integration
	 * @throws Exception
	 */
	protected void addToDoList(DataSet dsNewFileEventInfo, String date_format, String hour_format,
			String flagimport, String samplepointid, String paraminfile, String sPathOrganization) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method addDoToList Start...");

		HashMap<String, String> hmFilter=new HashMap<String, String>();

		StringBuffer sSQL = new StringBuffer();
		sSQL.append(" SELECT distinct s_sample.u_eventid,sdidataitem.keyid1, sdidataitem.paramlistid, sdidataitem.paramlistversionid, sdidataitem.variantid, ");
		sSQL.append(" sdidataitem.paramid, sdidataitem.paramtype, sdidataitem.displayunits, sdidataitem.dataset,sdidataitem.datatypes, Sym.aliasid AS aliasid ");
		sSQL.append(" FROM s_sample ");
		sSQL.append(" JOIN Sdidata ON sdidata.Sdcid = 'Sample' AND Sdidata.Keyid1 = s_sample.S_Sampleid AND sdidata.s_datasetstatus='Initial' ");
		sSQL.append(" JOIN sdidataitem ON sdidataitem.sdcid = 'Sample' AND sdidataitem.keyid1 = Sdidata.Keyid1 ");
		sSQL.append(" AND sdidata.paramlistid=sdidataitem.paramlistid and sdidata.paramlistversionid=sdidataitem.paramlistversionid ");
		sSQL.append(" AND sdidata.variantid=sdidataitem.variantid and sdidata.dataset=sdidataitem.dataset ");
		sSQL.append(" AND sdidataitem.paramid!='Date' and sdidataitem.datatypes!='NC' ");
		sSQL.append(" JOIN Sdialias Sym ON Sym.Sdcid='Param' AND Sym.Keyid1 = Sdidataitem.Paramid AND Sym.Aliastype =  Sdidata.U_Departmentid ");
		sSQL.append(" WHERE s_sample.u_eventid in ('").append(dsNewFileEventInfo.getColumnValues("eventid","','")).append("')");
		sSQL.append(" ORDER BY s_sample.u_eventid, sdidataitem.keyid1 ,sdidataitem.paramlistid, sdidataitem.paramlistversionid, sdidataitem.variantid, sdidataitem.paramid, sdidataitem.paramtype , sdidataitem.dataset, sdidataitem.datatypes ");
		DataSet dsAllDataEvents = qp.getSqlDataSet(sSQL.toString());
		Logger.logInfo("DATAINTEGRATION_V2", "dsAllDataEvents:");
		if( Logger.isDebugEnabled())
			dsAllDataEvents.showData();

		Calendar now = Calendar.getInstance();
		if(task_offset > 0)
			now.add(Calendar.MINUTE, task_offset);

		DataSet dsDateToRun = new DataSet(connectionInfo);
		dsDateToRun.addColumn("date", DataSet.DATE);
		dsDateToRun.addRow();

		//get last Hydretodolist info:
		sSQL = new StringBuffer("SELECT u_hydretodolistid, dataimportid, dataimportoptid from u_hydretodolist where u_hydretodolistid = '").append(sHYDREToDoListId).append("'");
		DataSet dsHydreToDolistInfo = qp.getSqlDataSet(sSQL.toString());
		Logger.logInfo("DATAINTEGRATION_V2", "dsHydreToDolistInfo:");
		if( Logger.isDebugEnabled())
			dsHydreToDolistInfo.showData();

		String sDataImportID=dsHydreToDolistInfo.getValue(0,"dataimportid","");
		String sDataImportOptID=dsHydreToDolistInfo.getValue(0,"dataimportoptid","");
		int iRow=0;
		StringBuffer sbHydretodoliststatus=new StringBuffer();
		StringBuffer sbSplitFileTask=new StringBuffer();
		for(int i=0;i<dsNewFileEventInfo.getRowCount();i++){
			sbHydretodoliststatus.append(";W");
			sbSplitFileTask.append(";").append(sapphire.action.BaseAction.NULL);
		}
		//Create Task in HYDRE ToDoList
		ActionBlock ab = new ActionBlock();
		ab.setAction("AddHydreToDoList", "AddSDI", "1");
		ab.setActionProperty("AddHydreToDoList", "sdcid", "HYDREToDoList");
		ab.setActionProperty("AddHydreToDoList", "templateid", sHYDREToDoListId);
		ab.setActionProperty("AddHydreToDoList", "copies", Integer.toString(dsNewFileEventInfo.getRowCount()));
		ab.setActionProperty("AddHydreToDoList", "hydretodoliststatus", sbHydretodoliststatus.toString().substring(1));
		ab.setActionProperty("AddHydreToDoList", "splitfiletask", sbSplitFileTask.toString().substring(1));
		ap.processActionBlock(ab);
		String[] sNewTaskIds = StringUtil.split(ab.getActionProperty("AddHydreToDoList", "newkeyid1"),";");

		//DataSet for Task properties
		DataSet dsTaskProperties = new DataSet();
		dsTaskProperties.addColumn("taskpropid", DataSet.CLOB);
		dsTaskProperties.addColumn("taskpropvalue", DataSet.CLOB);
		dsTaskProperties.addColumn("hydretodolistid", DataSet.STRING);
		dsTaskProperties.addColumn("dataimportid", DataSet.STRING);
		dsTaskProperties.addColumn("dataimportoptid", DataSet.STRING);
		int iRowStart=0;
		for(int i=0;i<dsNewFileEventInfo.getRowCount();i++){


			//String sActionToRun = "AddHYDREToDoList";

			hmFilter=new HashMap<String, String>();
			hmFilter.put("u_eventid", dsNewFileEventInfo.getValue(i, "eventid",""));
			DataSet dsOneEventData = dsAllDataEvents.getFilteredDataSet(hmFilter);

			iRow=dsTaskProperties.addRow();
			iRowStart=iRow;//used to update properties in dsTaskProperties like (dataimportid...etc)
			dsTaskProperties.setString(iRow, "taskpropid", "actionid");
			dsTaskProperties.setString(iRow, "taskpropvalue", "DataIntegration_v2");
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_keyid1");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsOneEventData.getColumnValues("keyid1","@@"));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_paramlistid");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsOneEventData.getColumnValues("paramlistid","@@"));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_paramlistversionid");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsOneEventData.getColumnValues("paramlistversionid","@@"));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_variantid");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsOneEventData.getColumnValues("variantid","@@"));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_dataset");
			dsTaskProperties.setString(iRow, "taskpropvalue",dsOneEventData.getColumnValues("dataset","@@"));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_paramid");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsOneEventData.getColumnValues("paramid","@@"));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_paramtype");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsOneEventData.getColumnValues("paramtype","@@"));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_datatypes");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsOneEventData.getColumnValues("datatypes","@@"));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_paraminfile");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsOneEventData.getColumnValues("aliasid","@@"));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_date_format");
			dsTaskProperties.setString(iRow, "taskpropvalue", date_format);
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_hour_format");
			dsTaskProperties.setString(iRow, "taskpropvalue", hour_format);
			String sTmp = ";";
			if( file_separator.equals(",") ){
				sTmp = "comma";
			}
			else if( file_separator.equals(";") ){
				sTmp = "semicolon";
			}
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_csvfile_separator");
			dsTaskProperties.setString(iRow, "taskpropvalue", sTmp);
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_import");
			dsTaskProperties.setString(iRow, "taskpropvalue", flagimport);
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_samplepointid");
			dsTaskProperties.setString(iRow, "taskpropvalue", samplepointid);
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_importmethod");
			dsTaskProperties.setString(iRow, "taskpropvalue", "Interactive Integration");
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_uploadfile");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsNewFileEventInfo.getValue(i,"filename",""));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_eventid");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsNewFileEventInfo.getValue(i,"eventid",""));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_pathorganization");
			dsTaskProperties.setString(iRow, "taskpropvalue", sPathOrganization);
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_splitdatefile");
			dsTaskProperties.setString(iRow, "taskpropvalue", dsNewFileEventInfo.getValue(i,"filedate",""));
			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_currentuser");
			dsTaskProperties.setString(iRow, "taskpropvalue", sUserDataImport);//connectionInfo.getSysuserId());


			iRow=dsTaskProperties.addRow();
			dsTaskProperties.setString(iRow, "taskpropid", "post_usertimezone");
			dsTaskProperties.setString(iRow, "taskpropvalue", sUsertimeZone);//connectionInfo.getTimeZone());

			for(int j=iRowStart;j<dsTaskProperties.getRowCount();j++){
				dsTaskProperties.setString(j,"dataimportid",sDataImportID);
				dsTaskProperties.setString(j,"dataimportoptid",sDataImportOptID);
				dsTaskProperties.setString(j,"hydretodolistid",sNewTaskIds[i]);
			}



		}

		if(dsTaskProperties.getRowCount()>0){
			ab=new ActionBlock();
			ab.setAction("HYDRETDLProp", "AddSDI", "1");
			ab.setActionProperty("HYDRETDLProp", "sdcid", "HYDRETDLProp");
			ab.setActionProperty("HYDRETDLProp", "dataimportid", dsTaskProperties.getColumnValues("dataimportid",";"));
			ab.setActionProperty("HYDRETDLProp", "dataimportoptid", dsTaskProperties.getColumnValues("dataimportoptid",";"));
			ab.setActionProperty("HYDRETDLProp", "taskpropid", dsTaskProperties.getColumnValues("taskpropid", ";"));
			ab.setActionProperty("HYDRETDLProp", "taskpropvalue", dsTaskProperties.getColumnValues("taskpropvalue", ";"));
			ab.setActionProperty("HYDRETDLProp", "hydretodolistid", dsTaskProperties.getColumnValues( "hydretodolistid", ";"));
			ab.setActionProperty("HYDRETDLProp", "copies", Integer.toString(dsTaskProperties.getRowCount()));
			ap.processActionBlock(ab);
		}

		//Action for edit current task status
		ab=new ActionBlock();
		ab.setAction("EditTaskStatus", "EditSDI", "1");
		ab.setActionProperty("EditTaskStatus", "sdcid", "HYDREToDoList");
		ab.setActionProperty("EditTaskStatus", "keyid1", sHYDREToDoListId);
		ab.setActionProperty("EditTaskStatus", "hydretodoliststatus", "D");
		ap.processActionBlock(ab);

		Logger.logInfo("DATAINTEGRATION_V2", "Method addDoToList End.");
	}

	/**
	 * createDataSet : create a DataSet with analyses on Sample Event
	 * @param keyid1
	 * @param paramlistid
	 * @param paramlistversionid
	 * @param variantid
	 * @param dataset
	 * @param paramid
	 * @param paramtype
	 * @param paraminfile
	 * @throws Exception
	 */
	protected void createDataSet(String keyid1, String paramlistid, String paramlistversionid, String variantid, String dataset,
			String paramid, String paramtype, String datatypes, String paraminfile, String sColpositioninfile) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method createDataSet Start...");
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tkeyid1 = ")).append(keyid1));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tparamlistid = ")).append(paramlistid));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tparamlistversionid = ")).append(paramlistversionid));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tvariantid = ")).append(variantid));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tdataset = ")).append(dataset));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tparamid = ")).append(paramid));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tparamtype = ")).append(paramtype));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tdatatypes = ")).append(datatypes));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tparaminfile = ")).append(paraminfile));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("sColpositioninfile = ")).append(sColpositioninfile));
		String[] tkeyid1 = StringUtil.split((String)keyid1, ";");
		String[] tparamlistid = StringUtil.split((String)paramlistid, ";");
		String[] tparamlistversionid = StringUtil.split((String)paramlistversionid, ";");
		String[] tvariantid = StringUtil.split((String)variantid, ";");
		String[] tdataset = StringUtil.split((String)dataset, ";");
		String[] tparamid = StringUtil.split((String)paramid, ";");
		String[] tparamtype = StringUtil.split((String)paramtype, ";");
		String[] tdatatypes = StringUtil.split((String)datatypes, ";");
		String[] tparaminfile = StringUtil.split((String)paraminfile, ";");
		String[] tColpositioninfile=null;
		if(!sColpositioninfile.equals(""))
			tColpositioninfile=StringUtil.split((String)sColpositioninfile,";");

		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tkeyid1 = ")).append(tkeyid1.length));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tparamlistid = ")).append(tparamlistid.length));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tparamlistversionid = ")).append(tparamlistversionid.length));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tvariantid = ")).append(tvariantid.length));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tdataset = ")).append(tdataset.length));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tparamid = ")).append(tparamid.length));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tparamtype = ")).append(tparamtype.length));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tdatatypes = ")).append(tdatatypes.length));
		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("tparaminfile = ")).append(tparaminfile.length));

		dsAnalysesInfos = new DataSet();
		dsAnalysesInfos.addColumn("keyid1", DataSet.STRING);
		dsAnalysesInfos.addColumn("paramlistid", DataSet.STRING);
		dsAnalysesInfos.addColumn("paramlistversionid", DataSet.STRING);
		dsAnalysesInfos.addColumn("variantid", DataSet.STRING);
		dsAnalysesInfos.addColumn("dataset", DataSet.STRING);
		dsAnalysesInfos.addColumn("paramid", DataSet.STRING);
		dsAnalysesInfos.addColumn("paramtype", DataSet.STRING);
		dsAnalysesInfos.addColumn("datatypes", DataSet.STRING);
		dsAnalysesInfos.addColumn("paraminfile", DataSet.STRING);
		dsAnalysesInfos.addColumn("indexinfile", DataSet.NUMBER);

		for(int i=0; i<tkeyid1.length; i++){
			dsAnalysesInfos.addRow();
			if(tkeyid1[i].trim().equals("")){
				tkeyid1[i] = null;
			}
			dsAnalysesInfos.setString(i, "keyid1", tkeyid1[i]);
			if(tparamlistid[i].trim().equals("")){
				tparamlistid[i]=null;
			}
			dsAnalysesInfos.setString(i, "paramlistid", tparamlistid[i]);
			if(tparamlistversionid[i].trim().equals("")){
				tparamlistversionid[i] = null;
			}
			dsAnalysesInfos.setString(i, "paramlistversionid", tparamlistversionid[i]);
			if(tvariantid[i].trim().equals("")){
				tvariantid[i] = null;
			}
			dsAnalysesInfos.setString(i, "variantid", tvariantid[i]);
			if(tdataset[i].trim().equals("")){
				tdataset[i] = null;
			}
			dsAnalysesInfos.setString(i, "dataset", tdataset[i]);
			if(tparamid[i].trim().equals("")){
				tparamid[i] = null;
			}
			dsAnalysesInfos.setString(i,"paramid", tparamid[i]);
			if(tparamtype[i].trim().equals("")){
				tparamtype[i] = null;
			}
			dsAnalysesInfos.setString(i, "paramtype", tparamtype[i]);
			if(tdatatypes[i].trim().equals("")){
				tdatatypes[i] = null;
			}
			dsAnalysesInfos.setString(i, "datatypes", tdatatypes[i]);
			if(tparaminfile[i].trim().equals("")){
				tparaminfile[i] = null;
			}
			dsAnalysesInfos.setString(i, "paraminfile", tparaminfile[i]);

			if(!sColpositioninfile.equals("")){
				if(!tColpositioninfile[i].trim().equals("")){
					dsAnalysesInfos.setValue(i, "indexinfile", tColpositioninfile[i]);
				}

			}


		}

		Logger.logInfo("DATAINTEGRATION_V2", "dsAnalysesInfos:");
		dsAnalysesInfos.showData();

		Logger.logInfo("DATAINTEGRATION_V2", "Method createDataSet End.");

	}


	/**
	 * getFileInfo : read the file and copy it in a ArrayList
	 * @param uploadfile : File path
	 * @throws Exception
	 */
	protected void getFileInfo(String uploadfile) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method getFileInfo Start...");

		FileReader file = new FileReader(uploadfile);
		buffer = new BufferedReader(file);
		line = new ArrayList<String>();
		String sLine="";
		while ((sLine =
			buffer.readLine()) != null) {
			Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("sLine = ") ).append(sLine) );
			line.add(sLine);
		}
		buffer.close();

		Logger.logInfo("DATAINTEGRATION_V2", "Method getFileInfo End.");

	}

	/**
	 * addIndexParamInFile : populated the DataSet Analyse info with selected param to import
	 * @throws Exception
	 */
	protected void addIndexParamInFile()throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method addIndexParamInFile Start...");

		String sTab0[]=StringUtil.split(line.get(0),file_separator);
		Logger.logInfo("----------------- ACTION DataIntegration tab0 ");
		for(int i=0;i<sTab0.length;i++){
			for(int j=0;j<dsAnalysesInfos.getRowCount();j++){
				if(dsAnalysesInfos.getValue(j,"paraminfile","").equals(sTab0[i].trim())){

					dsAnalysesInfos.setNumber(j,"indexinfile",i);
				}
			}
		}

		Logger.logInfo("DATAINTEGRATION_V2", "Method addIndexParamInFile End.");

	}

	/**
	 * createHTMLPage : create HTML code for Verify option : print the data file in a tab.
	 * @return StringBuilder: html code
	 * @throws Exception
	 */
	protected StringBuilder createHTMLPage() throws Exception{

		Logger.logInfo("DATAINTREGRATION_V2", "Method createHTMLPage Start...");

		StringBuilder sHTML=new StringBuilder();

		DataSet dsParamToShow=new DataSet();
		for(int i=0;i<dsAnalysesInfos.getRowCount();i++){
			if(!dsAnalysesInfos.getValue(i,"paraminfile","").equalsIgnoreCase("")){
				dsParamToShow.copyRow(dsAnalysesInfos,i,1);
			}
		}

		Logger.logInfo("DATAINTEGRATION_V2", "dsParamToShow:");
		dsParamToShow.showData();

		Logger.logDebug("DATAINTEGRATION_V2", "*** START PAGE TITLE ***");
		sHTML = new StringBuilder();
		sHTML.append("<table width=\"100%\">");
		sHTML.append("<tr><td><center><font size=4 color=green><b>File value</font></b></center></td></tr>");
		sHTML.append("</table>");
		Logger.logDebug("DATAINTEGRATION_V2", "*** END PAGE TITTE ***");
		Logger.logDebug("DATAINTEGRATION_V2", "*** START TABLE DATA ***");
		sHTML.append("<hr><center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" >");
		sHTML.append("<TR>");

		Logger.logDebug("DATAINTEGRATION_V2", "*** START TABLE TITLE COLUMN ***");
		sHTML.append("<TH>");
		sHTML.append("Date");
		sHTML.append("</TH>");

		sHTML.append("<TH>");
		sHTML.append("Hour");
		sHTML.append("</TH>");

		Logger.logDebug("DATAINTEGRATION_V2", "Param Code Title");

		@SuppressWarnings("unchecked")
		ArrayList<DataSet> aTittleColumnParamToShow = dsParamToShow.getGroupedDataSets("paraminfile");
		DataSet dsTemp;

		for(int i=0;i<aTittleColumnParamToShow.size();i++){

			dsTemp=aTittleColumnParamToShow.get(i);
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
		Logger.logDebug("DATAINTEGRATION_V2", "*** END TABLE TITLE COLUMN ***");
		Logger.logDebug("DATAINTEGRATION_V2", "*** START TABLE VALUE COLUMN ***");

		for(int i=1; i<line.size(); i++){

			String []sTabTmp=StringUtil.split(line.get(i),file_separator);
			sHTML.append("<TR>");
			//Date
			sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
			sHTML.append(sTabTmp[0]);
			sHTML.append("</B></TD>");
			//Time
			sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
			sHTML.append(sTabTmp[1]);
			sHTML.append("</B></TD>");

			if(aIndexLineOK.contains(""+i)){
				Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("aIndexLineOK OK ") ).append(i));
				for(int j=0;j<aTittleColumnParamToShow.size();j++){
					dsTemp=aTittleColumnParamToShow.get(j);
					sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
					if(dsTemp.getInt(0,"indexinfile",2)>=sTabTmp.length){
						Logger.logError("DATAINTEGRATION_V2", (new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
						throw new SapphireException((new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
					}
					sHTML.append(sTabTmp[dsTemp.getInt(0,"indexinfile",2)]);
					sHTML.append("</B></TD>");
				}
			}
			else{
				Logger.logInfo("DATAINTEGRATION_V2", (new StringBuffer("aIndexLineOK ELSE ") ).append(i));
				for(int j=0;j<aTittleColumnParamToShow.size();j++){
					sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
					sHTML.append("&nbsp");
					sHTML.append("</B></TD>");
				}

			}
			sHTML.append("</TR>");

		}
		sHTML.append("</table></center>");

		Logger.logInfo("DATAINTREGRATION_V2", "Method createHTMLPage End.");

		return sHTML;

	}

	/**
	 *
	 * @param samplepointid
	 * @throws Exception
	 */
	protected void getInfoToCalculateWaterLevel(String samplepointid) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method getInfoToCalculateWaterLevel Start...");

		DataSet dsSamplePointInfo=new DataSet();
		StringBuilder sql=new StringBuilder ();
		sql.append("SELECT ISNULL(u_refelevation.altitude,0) as ref_altitude, ISNULL(u_pointmark.mark_height,0) as point_mark_height ");
		sql.append("FROM u_refelevation, u_pointmark ");
		sql.append("WHERE u_refelevation.samplepointid='").append(samplepointid).append("' ");
		sql.append("AND u_refelevation.enddate is null  ");
		sql.append("AND u_pointmark.samplepointid='").append(samplepointid).append("' ");
		sql.append("AND u_pointmark.enddate is null");
		dsSamplePointInfo=qp.getSqlDataSet(sql.toString());
		altitude=dsSamplePointInfo.getBigDecimal(0,"ref_altitude",new BigDecimal("0.0"));
		height=dsSamplePointInfo.getBigDecimal(0,"point_mark_height",new BigDecimal("0.0"));

		Logger.logInfo("DATAINTEGRATION_V2", "Mehod getInfoToCalculateWaterLevel End.");

	}

	/**
	 * importData2 : Import Data in File in the DataBase
	 * @param Date_Format
	 * @param Hour_Format
	 * @return
	 * @throws Exception
	 */
	protected StringBuilder importData2(String Date_Format, String Hour_Format,String sCurrentuser) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method importData2 Strat...");

		StringBuilder sHTML = new StringBuilder();
		StringBuilder sFormatDate = new StringBuilder();
		HashMap <String, String>hmKey = null;
		StringBuilder sbListOfKeyid1 = null;
		sFormatDate.append(Date_Format).append(" ").append(Hour_Format);
		DataSet dsParamToImport=new DataSet();

		for(int i=0;i<dsAnalysesInfos.getRowCount();i++){
			if(!dsAnalysesInfos.getValue(i,"paraminfile","").equalsIgnoreCase("")){
				dsParamToImport.copyRow(dsAnalysesInfos,i,1);
			}
		}
		Logger.logInfo("DATAINTEGRATION_V2", "dsParamToShow:");
		dsParamToImport.showData();

		dsParamToImport.sort("keyid1,paramlistid,paramlistversionid,variantid,dataset,paraminfile");
		@SuppressWarnings("unchecked")
		ArrayList<DataSet> aDistinctSample=dsParamToImport.getGroupedDataSets("keyid1");

		for(int i=0;i<aDistinctSample.size();i++){

			hmKey=new HashMap<String, String>();
			sbListOfKeyid1=new StringBuilder();

			DataSet dsOneKey=aDistinctSample.get(i);

			createNewSample(dsOneKey,hmKey,sFormatDate,sbListOfKeyid1,sCurrentuser,Date_Format);

			dsOneKey.sort("keyid1,paramlistid,paramlistversionid,variantid,dataset,paraminfile");
			@SuppressWarnings("unchecked")
			ArrayList<DataSet> aAnalyseToImport=dsOneKey.getGroupedDataSets("keyid1,paramlistid,paramlistversionid,variantid,dataset");

			for(int j=0;j<aAnalyseToImport.size();j++){
				DataSet dsOneAnalyse=aAnalyseToImport.get(j);
				enterDataInAnalyse(hmKey,dsOneAnalyse);
			}

			updateStatus(sbListOfKeyid1);

		}

		editDateSample(sCurrentuser);

		sHTML.append("<center><tr><td><font color=green size=5><b>IMPORT : Operation Successful.</B></font></td></tr><center>");

		Logger.logInfo("DATAINTEGRATION_V2", "Method importData2 End.");

		return sHTML;

	}

	/**
	 * updateStatus : run UpdateDatasetStatus and SyncSDIDataSetStatus on all sample IDs
	 * @param sbListOfKeyid1 : list sample id separator : ";"
	 * @throws Exception
	 */
	protected void updateStatus(StringBuilder sbListOfKeyid1) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method updateStatus Start...");

		// put all sample id in a dataSet
		String[] tabkey=StringUtil.split(sbListOfKeyid1.toString(), ";");
		DataSet dsKey=new DataSet();
		dsKey.addColumn("sampleid", DataSet.STRING);
		int iRow = 0;
		for(int j=0; j<tabkey.length; j++){
			iRow = dsKey.addRow();
			dsKey.setString(iRow, "sampleid", tabkey[j]);
		}

		int MaxParameterInAction = 130;
		int tmp = dsKey.getRowCount() / MaxParameterInAction;
		int start = 0;
		int end = MaxParameterInAction;

		// Update DataSet Status
		for(int i=0;i<tmp;i++){

			HashMap<String, String>  hmpUpdateDatasetStatus = new HashMap<String, String>();
			hmpUpdateDatasetStatus.put("sdcid", "Sample");
			hmpUpdateDatasetStatus.put("keyid1", dsKey.getColumnValues("sampleid", start, end, ";"));
			ActionBlock abUpdateDatasetStatus = new ActionBlock();
			abUpdateDatasetStatus.setAction((new StringBuffer("UpdateDatasetStatus")).append(i).toString(), "UpdateDatasetStatus", "1", hmpUpdateDatasetStatus);
			ap.processActionBlock(abUpdateDatasetStatus);
			start = start + MaxParameterInAction;
			end = end + MaxParameterInAction;

		}
		if(MaxParameterInAction*tmp<dsKey.getRowCount()){
			start=MaxParameterInAction*tmp;
			end=dsKey.getRowCount();
			HashMap<String, String>  hmpUpdateDatasetStatus = new HashMap<String, String>();
			hmpUpdateDatasetStatus.put("sdcid", "Sample");
			hmpUpdateDatasetStatus.put("keyid1", dsKey.getColumnValues("sampleid", start, end, ";"));
			ActionBlock abUpdateDatasetStatus = new ActionBlock();
			abUpdateDatasetStatus.setAction("UpdateDatasetStatusLAST", "UpdateDatasetStatus", "1", hmpUpdateDatasetStatus);
			ap.processActionBlock(abUpdateDatasetStatus);
		}

		start = 0;
		end = MaxParameterInAction;

		// SyncSDIDataSetStatus
		for(int i=0;i<tmp;i++){
			HashMap<String, String>  hmpSyncSDIDataSetStatus = new HashMap<String, String>();
			hmpSyncSDIDataSetStatus.put("sdcid", "Sample");
			hmpSyncSDIDataSetStatus.put("keyid1", dsKey.getColumnValues("sampleid", start, end, ";"));

			ActionBlock abSyncSDIDataSetStatus = new ActionBlock();
			abSyncSDIDataSetStatus.setAction((new StringBuffer("SyncSDIDataSetStatus")).append(i).toString(), "SyncSDIDataSetStatus", "1", hmpSyncSDIDataSetStatus);
			ap.processActionBlock(abSyncSDIDataSetStatus);
			start=start+MaxParameterInAction;
			end=end+MaxParameterInAction;
		}
		if(MaxParameterInAction*tmp<dsKey.getRowCount()){
			start=MaxParameterInAction*tmp;
			end=dsKey.getRowCount();
			HashMap<String, String>  hmpSyncSDIDataSetStatus = new HashMap<String, String>();
			hmpSyncSDIDataSetStatus.put("sdcid", "Sample");
			hmpSyncSDIDataSetStatus.put("keyid1", dsKey.getColumnValues("sampleid", start, end, ";"));

			ActionBlock abUpdateDatasetStatus = new ActionBlock();
			abUpdateDatasetStatus.setAction("SyncSDIDataSetStatusLAST", "SyncSDIDataSetStatus", "1", hmpSyncSDIDataSetStatus);
			ap.processActionBlock(abUpdateDatasetStatus);
		}


		Logger.logInfo("DATAINTEGRATION_V2", "Method updateStatus End.");

	}

	/**
	 * editDateSample : Edit Sample Collection Date and inProgress Date
	 * @param sCurrentUser : User who run the action, it's used for timezone format
	 * @throws Exception
	 */
	protected void editDateSample(String sCurrentUser) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method editSample Start...");

		int MaxParameterInAction=130;
		int tmp = dsSampleDate_toUpdate.getRowCount()/MaxParameterInAction;
		int start = 0;
		int end = MaxParameterInAction;

		// Edit Sample Date

		for(int i=0;i<tmp;i++){

			HashMap<String, String>  hmpUpdateSampleDate = new HashMap<String, String>();
			hmpUpdateSampleDate.put("sdcid", "Sample");
			hmpUpdateSampleDate.put("keyid1", dsSampleDate_toUpdate.getColumnValues("sampleid", start, end, ";"));
			StringBuffer sbCollectionDt = new StringBuffer();
			String sCollectionDt = "";
			for(int j=start; j<end; j++)
				sbCollectionDt.append(";").append(dsSampleDate_toUpdate.getTimestamp(j, "newdate"));
			if( sbCollectionDt.length() > 1)
				sCollectionDt = sbCollectionDt.substring(1);
			else
				sCollectionDt = sbCollectionDt.toString();
			hmpUpdateSampleDate.put("collectiondt", sCollectionDt);
			StringBuffer sbInProgressDt = new StringBuffer();
			String sInProgressDt = "";
			for(int j=start; j<end; j++)
				sbInProgressDt.append(";").append(dsSampleDate_toUpdate.getTimestamp(j, "newdate"));
			if( sbInProgressDt.length() > 1)
				sInProgressDt = sbInProgressDt.substring(1);
			else
				sInProgressDt = sbInProgressDt.toString();
			hmpUpdateSampleDate.put("u_inprogress_date", sInProgressDt);
			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
			StringBuffer sbSamplingDt = new StringBuffer();
			String sSamplingDt = "";
			for(int j=start; j<end; j++)
				sbSamplingDt.append(";").append(dsSampleDate_toUpdate.getTimestamp(j, "date"));
			if( sbSamplingDt.length() > 1)
				sSamplingDt = sbSamplingDt.substring(1);
			else
				sSamplingDt = sbSamplingDt.toString();
			hmpUpdateSampleDate.put("u_sampling_dt", sSamplingDt);

			StringBuffer sbSamplingTime = new StringBuffer();
			String sSamplingTime = "";
			for(int j=start; j<end; j++)
				sbSamplingTime.append(";").append(dsSampleDate_toUpdate.getValue(j, "hour"));
			if( sbSamplingTime.length() > 1)
				sSamplingTime = sbSamplingTime.substring(1);
			else
				sSamplingTime = sbSamplingTime.toString();
			hmpUpdateSampleDate.put("u_samplingtime", sSamplingTime);
			/*---------------- End of Add --------------------------------------------*/
			ActionBlock abUpdateSampleDate = new ActionBlock();
			abUpdateSampleDate.setAction("hmpUpdateSampleDate"+i, "EditSDI", "1", hmpUpdateSampleDate);
			ap.processActionBlock(abUpdateSampleDate);
			start=start+MaxParameterInAction;
			end=end+MaxParameterInAction;
		}

		if(MaxParameterInAction*tmp<dsSampleDate_toUpdate.getRowCount()){

			start = MaxParameterInAction*tmp;
			end = dsSampleDate_toUpdate.getRowCount();

			HashMap<String, String>  hmpUpdateSampleDate = new HashMap<String, String>();
			hmpUpdateSampleDate.put("sdcid", "Sample");
			hmpUpdateSampleDate.put("keyid1", dsSampleDate_toUpdate.getColumnValues("sampleid", start, end,";"));
			StringBuffer sbCollectionDt = new StringBuffer();
			String sCollectionDt = "";
			for(int j=start; j<end; j++)
				sbCollectionDt.append(";").append(dsSampleDate_toUpdate.getTimestamp(j, "newdate"));
			if( sbCollectionDt.length() > 1)
				sCollectionDt = sbCollectionDt.substring(1);
			else
				sCollectionDt = sbCollectionDt.toString();
			hmpUpdateSampleDate.put("collectiondt", sCollectionDt);
			StringBuffer sbInProgressDt = new StringBuffer();
			String sInProgressDt = "";
			for(int j=start; j<end; j++)
				sbInProgressDt.append(";").append(dsSampleDate_toUpdate.getTimestamp(j, "newdate"));
			if( sbInProgressDt.length() > 1)
				sInProgressDt = sbInProgressDt.substring(1);
			else
				sInProgressDt = sbInProgressDt.toString();
			hmpUpdateSampleDate.put("u_inprogress_date", sInProgressDt);
			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
			StringBuffer sbSamplingDt = new StringBuffer();
			String sSamplingDt = "";
			for(int j=start; j<end; j++)
				sbSamplingDt.append(";").append(dsSampleDate_toUpdate.getTimestamp(j, "date"));
			if( sbSamplingDt.length() > 1)
				sSamplingDt = sbSamplingDt.substring(1);
			else
				sSamplingDt = sbSamplingDt.toString();
			hmpUpdateSampleDate.put("u_sampling_dt", sSamplingDt);

			StringBuffer sbSamplingTime = new StringBuffer();
			String sSamplingTime = "";
			for(int j=start; j<end; j++)
				sbSamplingTime.append(";").append(dsSampleDate_toUpdate.getValue(j, "hour"));
			if( sbSamplingTime.length() > 1)
				sSamplingTime = sbSamplingTime.substring(1);
			else
				sSamplingTime = sbSamplingTime.toString();
			hmpUpdateSampleDate.put("u_samplingtime", sSamplingTime);
			/*---------------- End of Add --------------------------------------------*/
			ActionBlock abUpdateSampleDate = new ActionBlock();
			abUpdateSampleDate.setAction("hmpUpdateSampleDateLAST", "EditSDI", "1", hmpUpdateSampleDate);
			ap.processActionBlock(abUpdateSampleDate);

		}

		Logger.logInfo("DATAINTEGRATION_V2", "Method editSample End.");

	}

	/**
	 * createNewSample : create new Sample for each line
	 * @param dsOneKey
	 * @param hmKey
	 * @param sFormatDate
	 * @param sbListOfKeyid1
	 * @throws Exception
	 */
	protected void createNewSample(DataSet dsOneKey, HashMap<String, String> hmKey,StringBuilder sFormatDate,StringBuilder sbListOfKeyid1,String sCurrentuser,String Date_format) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "METHOD createNewSample Start...");

		DataSet dsDate = new DataSet();

		Logger.logInfo("DATAINTEGRATION_V2", "dsOneKey:");
		dsOneKey.showData();

		String keyid1=dsOneKey.getValue(0,"keyid1","");

		//Get sdi link to sample
		StringBuffer sbSQLReportContact=new StringBuffer("");
		sbSQLReportContact.append("select u_reportcontactid ");
		sbSQLReportContact.append("from u_reportcontact ");
		sbSQLReportContact.append("where u_sdcid='Sample' ");
		sbSQLReportContact.append("and u_keyid1='").append(keyid1).append("'");
		DataSet dsReportContact=qp.getSqlDataSet(sbSQLReportContact.toString());
		Logger.logInfo("DATAINTEGRATION_V2", "dsReportContact:");
		dsReportContact.showData();

		for(int j=0;j<aIndexLineOK.size();j++){

			//Get Date (Collection and InProgress Dates)

			String sTabTmp[] = StringUtil.split(line.get(Integer.parseInt(aIndexLineOK.get(j))),file_separator);
			StringBuilder sDate = new StringBuilder();

			sDate.append(sTabTmp[0].trim()).append(" ").append(sTabTmp[1].trim());
			Date dtDateTmp = new SimpleDateFormat(sFormatDate.toString().trim()).parse(sDate.toString());
			Calendar cal = Calendar.getInstance();
			cal.setTime(dtDateTmp);

			if( !sCurrentuser.equals("") ){
				int iDAY = cal.get(Calendar.DAY_OF_MONTH);
				int iMonth = cal.get(Calendar.MONTH);
				int iYear = cal.get(Calendar.YEAR);
				int iHour = cal.get(Calendar.HOUR_OF_DAY);
				int iMinute = cal.get(Calendar.MINUTE);
				int iSecond = cal.get(Calendar.SECOND);
				cal.setTimeZone(TimeZone.getTimeZone(sUsertimeZone));
				cal.set(Calendar.DAY_OF_MONTH, iDAY);
				cal.set(Calendar.MONTH, iMonth);
				cal.set(Calendar.YEAR, iYear);
				cal.set(Calendar.HOUR_OF_DAY, iHour);
				cal.set(Calendar.MINUTE, iMinute);
				cal.set(Calendar.SECOND, iSecond);
			}
			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
			Date dtDateTmp2 = new SimpleDateFormat(Date_format.toString()).parse(sTabTmp[0].trim());
			Calendar calDateOnly = Calendar.getInstance();
			calDateOnly = transformDate(dtDateTmp2);
			/*---------------- End of Add --------------------------------------------*/

			int iRow = dsSampleDate_toUpdate.addRow();
			dsSampleDate_toUpdate.setDate(iRow, "newdate", (new Timestamp(cal.getTimeInMillis())));

			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
			dsSampleDate_toUpdate.setDate(iRow, "date", (new Timestamp(calDateOnly.getTimeInMillis())));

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

			if(j==0){
				ActionBlock editSample = new ActionBlock();
				editSample.setAction("EditSample", "EditSDI", "1");
				editSample.setActionProperty("EditSample", "sdcid", "Sample");
				editSample.setActionProperty("EditSample", "keyid1", keyid1);

				if(sCurrentuser.equals("")){
					editSample.setActionProperty("EditSample", "u_inprogress_by", connectionInfo.getSysuserId());
				}else{
					editSample.setActionProperty("EditSample", "u_inprogress_by", sCurrentuser);
				}
				ap.processActionBlock(editSample);
				hmKey.put(aIndexLineOK.get(j), keyid1);
				sbListOfKeyid1.append(keyid1);

				dsSampleDate_toUpdate.setString(iRow, "sampleid", keyid1);

			}
			else{
				String newkeyid1="";
				HashMap<String, String>  hmAddSample = new HashMap<String, String>();
				hmAddSample.put("sdcid","Sample");
				hmAddSample.put("templateid",keyid1);
				hmAddSample.put("copies","1");
				hmAddSample.put("collectiondt",""+dsDate.getTimestamp(0,"analysedate"));
				hmAddSample.put("u_inprogress_date",""+dsDate.getTimestamp(0,"analysedate"));
				if(sCurrentuser.equals("")){
					hmAddSample.put("u_inprogress_by",connectionInfo.getSysuserId());
				}else{
					hmAddSample.put("u_inprogress_by",sCurrentuser);
				}

				ActionBlock ab = new ActionBlock();
				ab.setAction("AddSample","AddSDI","1",hmAddSample);
				ap.processActionBlock(ab);
				newkeyid1=ab.getActionProperty("AddSample","newkeyid1");
				hmKey.put(aIndexLineOK.get(j),newkeyid1);
				sbListOfKeyid1.append(";").append(newkeyid1);

				dsSampleDate_toUpdate.setString(iRow,"sampleid",newkeyid1);

				for(int i=0;i<dsReportContact.getRowCount();i++){
					HashMap<String, String>  hmAddReportContact = new HashMap<String, String>();
					hmAddReportContact.put("sdcid","ReportContact");
					hmAddReportContact.put("templateid",dsReportContact.getValue(i,"u_reportcontactid",""));
					hmAddReportContact.put("copies","1");
					hmAddReportContact.put("u_keyid1",newkeyid1);
					ActionBlock ab2 = new ActionBlock();
					ab2.setAction((new StringBuffer("AddReportContact")).append(i).toString(),"AddSDI", "1", hmAddReportContact);
					ap.processActionBlock(ab2);
				}
			}
		}

		Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("sbListOfKeyid1")).append(sbListOfKeyid1.toString()));

		Logger.logInfo("DATAINTEGRATION_V2", "Method createNewSample End.");

	}

	/**
	 * addAnalyseOnNewSample : Add Analyses on Sample
	 * @param hmKey
	 * @param dsOneAnalyse
	 * @throws Exception
	 */
	protected void addAnalyseOnNewSample(HashMap<String, String> hmKey,DataSet dsOneAnalyse)throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method addAnalyseOnNewSample Start...");

		Logger.logInfo("DATAINTEGRATION_V2", "dsOneAnalyse:");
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

			//Add Analysis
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
			Logger.logDebug("DATAINTEGRATION_V2", "Start process All AddDataSet ");
			ap.processActionBlock(addDataSet);
		}

		Logger.logInfo("DATAINTEGRATION_V2", "Method addAnalyseOnNewSample End.");

	}

	/**
	 * enterDataInAnalyse : Enter Data Item present in file
	 * @param hmKey
	 * @param dsOneAnalyse
	 * @throws Exception
	 */
	protected void enterDataInAnalyse(HashMap<String, String> hmKey,DataSet dsOneAnalyse)throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Methid enterDataInAnalyse Start...");

		ActionBlock ab = new ActionBlock();

		//boolean bWaterLevelInAnalyseOk=false;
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
		String datatypes;
		//StringBuffer sbDataForRequest=new StringBuffer();
		DataSet dsAnalyseForRequest=new DataSet();
		dsAnalyseForRequest.addColumn("keyid1", DataSet.STRING);
		dsAnalyseForRequest.addColumn("paramlistid", DataSet.STRING);
		dsAnalyseForRequest.addColumn("paramlistversionid", DataSet.STRING);
		dsAnalyseForRequest.addColumn("variantid", DataSet.STRING);
		dsAnalyseForRequest.addColumn("dataset", DataSet.STRING);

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

			String sTab[] = StringUtil.split(line.get(Integer.parseInt(aIndexLineOK.get(i))), file_separator);

			dsAnalyseForRequest.addRow();
			dsAnalyseForRequest.setString(i, "keyid1", hmKey.get(aIndexLineOK.get(i)));
			dsAnalyseForRequest.setString(i, "paramlistid", dsOneAnalyse.getValue(0, "paramlistid", ""));
			dsAnalyseForRequest.setString(i, "paramlistversionid", dsOneAnalyse.getValue(0, "paramlistversionid", ""));
			dsAnalyseForRequest.setString(i, "variantid", dsOneAnalyse.getValue(0, "variantid", ""));
			dsAnalyseForRequest.setString(i, "dataset", "1");

			for(int j=0; j<dsOneAnalyse.getRowCount(); j++){
				if(dsOneAnalyse.getInt(j, "indexinfile", 0) >= sTab.length){
					Logger.logError("DATAINTEGRATION_V2", (new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
					throw new SapphireException((new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
				}
				if(!sTab[dsOneAnalyse.getInt(j, "indexinfile", 0)].trim().equalsIgnoreCase("")){

					keyid1s=hmKey.get(aIndexLineOK.get(i));
					paramlistids=dsOneAnalyse.getValue(j, "paramlistid", "");
					paramlistversionids=dsOneAnalyse.getValue(j, "paramlistversionid", "");
					variantids=dsOneAnalyse.getValue(j, "variantid", "");
					datasets = (new StringBuffer("")).append(iDataSet).toString();
					paramids=dsOneAnalyse.getValue(j, "paramid"," ");
					paramtypes=dsOneAnalyse.getValue(j, "paramtype", "");
					datatypes=dsOneAnalyse.getValue(j, "datatypes", "");
					replicateids = "1";
					entervalues=String.valueOf( sTab[dsOneAnalyse.getInt(j, "indexinfile", 0)].trim() );

					//check decimal separator if param is a number
					if(datatypes.equals("N")){
						try{
							String sValuetoparse="";
							String sComparator="";
							boolean bComparatorFlag=false;
							if(entervalues.contains(">=")||entervalues.contains("<=")){
								sComparator=entervalues.substring(0,2);
								sValuetoparse=entervalues.substring(2,entervalues.length());
								bComparatorFlag=true;
							}
							else if(entervalues.contains(">")||entervalues.contains("<")){
								sComparator=entervalues.substring(0,1);
								sValuetoparse=entervalues.substring(1,entervalues.length());
								bComparatorFlag=true;
							}
							else{
								sValuetoparse=entervalues;
								bComparatorFlag=false;
							}

							if( !sCurrentuser.equals("") )
								entervalues = sValuetoparse.replaceAll(",", "\\.");
							else
								entervalues = sValuetoparse.replaceAll(",", "\\.");
							//sapphire.util.FormatUtil.getInstance( connectionInfo ).format( new BigDecimal( String.valueOf( sValuetoparse ).replaceAll(",","\\.") ));

							if(bComparatorFlag){
								entervalues=sComparator+entervalues;
							}

							Logger.logDebug("DATAINTEGRATION_V2", ( new StringBuffer("input EnterDataItem i = ") ).append(i).append(" j = ").append(j).append(" entervalues after Parse Number: ").append(entervalues));
						}
						catch(Exception e){
							Logger.logError("DATAINTEGRATION_V2", (new StringBuffer("Exception while parsing number data ")).append(entervalues));
							throw new SapphireException((new StringBuffer("Error while parsing number data - ").append(entervalues)).toString());
						}
					}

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

				}

			}

		}
		if(ab.getActionCount()>0){
			Logger.logDebug("DATAINTEGRATION_V2", "Start process All EnterDataItem");
			ap.processActionBlock(ab);
		}
		enteredDataSetBlock(dsEnteredAnalyse, "Y");
		executeSQLResults(dsAnalyseForRequest);
		deleteEmptyParam(dsAnalyseForRequest);


		Logger.logInfo("DATAINTEGRATION_V2", "Method enterDataInAnalyse End.");

	}

	/**
	 * getParamInAnalyse: return a DataSet with all param in Analyse
	 * @param dsAnalyse : analyse info
	 * @return
	 * @throws Exception
	 */
	protected DataSet getParamInAnalyse(DataSet dsAnalyse) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method getParamInAnalyse Start...");

		StringBuilder sql=new StringBuilder();
		sql.append("select distinct paramid, paramtype from sdidataitem ");
		sql.append("where sdidataitem.sdcid='Sample' ");
		sql.append("and sdidataitem.keyid1='").append(dsAnalyse.getValue(0,"keyid1","")).append("' ");
		sql.append("and sdidataitem.paramlistid='").append(dsAnalyse.getValue(0,"paramlistid","")).append("' ");
		sql.append("and sdidataitem.paramlistversionid='").append(dsAnalyse.getValue(0,"paramlistversionid","")).append("' ");
		sql.append("and sdidataitem.variantid='").append(dsAnalyse.getValue(0,"variantid","")).append("' ");
		sql.append("and sdidataitem.dataset='").append(dsAnalyse.getValue(0,"dataset","")).append("' ");

		DataSet dsListParamInfo=qp.getSqlDataSet(sql.toString());

		Logger.logInfo("DATAINTEGRATION_V2", "Method getParamInAnalyse End.");
		return dsListParamInfo;
	}

    // function Added by TP 13/06/2012 Fix ticket FR2747: function to allow to execute the calcule rule with execSQL
    /**
     * updateStatus : run SQLResults on distinct sample in DataSet dsAnalyse
     * @param sbListOfKeyid1 : list sample id separator : ";"
     * @throws Exception
     */
	protected void executeSQLResults(DataSet dsAnalyse) throws Exception{
     	Logger.logInfo("----------------- ACTION DATAINTEGRATION : METHOD executeSQLResults START ----------------");
     	// put all distinct sample id in a dataSet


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
     		Logger.logInfo("----------------- ACTION DATAINTEGRATION : START SQLResults , start row="+start+" and end row="+end);
     		HashMap<String, String>  hmpSQLResults = new HashMap<String, String>();
     		hmpSQLResults.put("sdcid","Sample");
     		hmpSQLResults.put("keyid1",dsKey.getColumnValues("sampleid",start,end,";"));
     		ActionBlock abSQLResults = new ActionBlock();
     		abSQLResults.setAction("SQLResults"+i,"SQLResults","1",hmpSQLResults);
     		ap.processActionBlock(abSQLResults);
     		Logger.logInfo("----------------- ACTION DATAINTEGRATION : END SQLResults , start row="+start+" and end row="+end);
     		start=start+MaxParameterInAction;
     		end=end+MaxParameterInAction;
     	}
     	if(MaxParameterInAction*tmp<dsKey.getRowCount()){
     		start=MaxParameterInAction*tmp;
     		end=dsKey.getRowCount();
     		Logger.logInfo("----------------- ACTION DATAINTEGRATION : START SQLResults , start row="+start+" and end row="+end);
     		HashMap<String, String>  hmpSQLResults = new HashMap<String, String>();
     		hmpSQLResults.put("sdcid","Sample");
     		hmpSQLResults.put("keyid1",dsKey.getColumnValues("sampleid",start,end,";"));
     		ActionBlock abSQLResults = new ActionBlock();
     		abSQLResults.setAction("SQLResultsLAST","SQLResults","1",hmpSQLResults);
     		ap.processActionBlock(abSQLResults);
     		Logger.logInfo("----------------- ACTION DATAINTEGRATION : END SQLResults , start row="+start+" and end row="+end);
     	}



     	Logger.logInfo("----------------- ACTION DATAINTEGRATION : METHOD executeSQLResults END ----------------");

     }
	/**
	 * deleteEmptyParam :remove all param without no value
	 * @param dsAnalyseForRequest
	 * @throws Exception
	 */
	protected void deleteEmptyParam(DataSet dsAnalyseForRequest) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "METHOD deleteEmptyParam Start...");

		Logger.logInfo("DATAINTEGRATION_V2", "sbDataForRequest:");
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
				Logger.logDebug("DATAINTEGRATION_V2", "Start DeleteDataItem...");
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
				Logger.logDebug("DATAINTEGRATION_V2", "End DeleteDataItem.");
			}
			if(DeleteParam.getActionCount()>0){
				ap.processActionBlock(DeleteParam);
			}

		}

		Logger.logInfo("DATAINTEGRATION_V2", "Method deleteEmptyParam End.");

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



	/**
	 * getDataSetQuery : used to create a complex request
	 * @param dsParameter
	 * @param sbSelectClause
	 * @param sbFromClause
	 * @param sbWhereClause
	 * @return DataSet
	 */
	private DataSet getDataSetQuery(DataSet dsParameter,StringBuffer sbSelectClause,StringBuffer sbFromClause,StringBuffer sbWhereClause ){

		Logger.logInfo("DATAINTEGRATION_V2", "Method getDataSetQuery Start...");

		DataSet dsReturn = new DataSet();
		DataSet dsReturnTmp = new DataSet();
		StringBuffer sbSQL=new StringBuffer("");
		StringBuffer sbSdidataInfo=new StringBuffer("");
		int MaxParameterInRequest=50;

		if(dsParameter.getRowCount()>0){

			int nbCombination=dsParameter.getRowCount();
			int tmp=dsParameter.getRowCount()/MaxParameterInRequest;

			Logger.logDebug("DATAINTEGRATION_V2", (new StringBuffer("getDataSetQuery nbCombination = ")).append(nbCombination).append(" and tmp = ").append(tmp) );

			for(int i=1;i<(tmp+1);i++){
				dsReturnTmp = new DataSet();
				int cmpt_start=(i*MaxParameterInRequest)-MaxParameterInRequest;
				sbSdidataInfo.delete(0,sbSdidataInfo.length());
				Logger.logInfo("******CUSTOM INFO: getDataSetQuery loop="+i +" and cmpt_start="+cmpt_start+" and end_loop="+(i*MaxParameterInRequest));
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
				dsReturnTmp = super.getQueryProcessor().getSqlDataSet(sbSQL.toString());
				Logger.logInfo("DATAINTEGRATION_V2", (new StringBuffer("getDataSetQuery dsReturnTmp (loop) ")).append(dsReturnTmp.getRowCount()));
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
					sbSdidataInfo.append( " keyid1='").append(dsParameter.getValue(j,"keyid1","")).append("' AND ");
					sbSdidataInfo.append( " paramlistid='").append(dsParameter.getValue(j,"paramlistid","")).append("' AND ");
					sbSdidataInfo.append( " paramlistversionid='").append(dsParameter.getValue(j,"paramlistversionid","")).append("' AND ");
					sbSdidataInfo.append( " variantid='").append(dsParameter.getValue(j,"variantid","")).append("' AND ");
					sbSdidataInfo.append( " dataset='").append(dsParameter.getValue(j,"dataset","")).append("'");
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
				dsReturnTmp = super.getQueryProcessor().getSqlDataSet(sbSQL.toString());
				Logger.logInfo("DATAINTEGRATION_V2", (new StringBuffer("getDataSetQuery dsReturnTmp (last) ")).append(dsReturnTmp.getRowCount()));
				dsReturnTmp.showData();
				for(int k=0;k<dsReturnTmp.getRowCount();k++){
					dsReturn.copyRow(dsReturnTmp,k,1);
				}
			}

			Logger.logInfo("DATAINTEGRATION_V2", "dsReturn:");
			dsReturn.showData();

		}

		Logger.logInfo("DATAINTEGRATION_V2", "Method getDataSetQuery End.");
		return dsReturn;

	}

	/**
	 * addAttachmentEvent:  Add Attachment to Event if import method = Interactive integration and not a background process.
	 * @param sUploadFile
	 * @param sEventid
	 * @param sOriginFileName
	 * @throws Exception
	 */
	protected void addAttachmentEvent(String sUploadFile,String sEventid,String sOriginFileName) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method addAttachmentEvent Start...");

		ActionBlock ab = new ActionBlock();
		String an = "AddAttachment";
		ab.setAction(an, "AddSDIAttachment", "1");
		ab.setActionProperty(an, "sdcid", "Event");
		ab.setActionProperty(an, "keyid1", sEventid);
		ab.setActionProperty(an, "filename", sUploadFile);
		ab.setActionProperty(an, "type", "R");
		ab.setActionProperty(an, "description", "All Data");

		ap.processActionBlock(ab);

		Logger.logInfo("DATAINTEGRATION_V2", "Mthod addAttachmentEvent End");

	}

	/**
	 * addAttachmentEvent :  attach split file to new Event (before background process)
	 * @param dsNewFileEventInfo
	 * @throws Exception
	 */
	protected void addAttachmentEvent(DataSet dsNewFileEventInfo) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method addAttachmentEvent Start...");

		for(int i=0;i<dsNewFileEventInfo.getRowCount();i++){
			ActionBlock ab = new ActionBlock();
			String an = "AddAttachment";
			ab.setAction(an, "AddSDIAttachment", "1");
			ab.setActionProperty(an, "sdcid", "Event");
			ab.setActionProperty(an, "keyid1", dsNewFileEventInfo.getValue(i,"eventid",""));
			ab.setActionProperty(an, "filename", dsNewFileEventInfo.getValue(i,"filename",""));
			ab.setActionProperty(an, "type", "R");
			ab.setActionProperty(an, "description", "All Data");

			ap.processActionBlock(ab);

		}

		Logger.logInfo("DATAINTEGRATION_V2", "Method addAttachmentEvent End.");

	}


	/**
	 * sendBulletin: use in background process to prevent if succes or error during DataIntegration
	 * @param sEventid
	 * @param sUploadFile
	 * @param sCurrentuser
	 * @param bSuccessError
	 * @param sException
	 * @throws Exception
	 */
	protected void sendBulletin(String sEventid,String sUploadFile,String sCurrentuser,boolean bSuccessError,String sException,String sSplitDateFile) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method sendBulletin Start...");

		//sCurrentuser is not empty on background process.
		if(!sCurrentuser.equals("")||!sUserDataImport.equals("")){

			ActionBlock ab = new ActionBlock();

			//Action for send bulletin
			ab.setAction("SendBulletin", "SendBulletin", "1");

			//Action for edit task status
			ab.setAction("EditTaskStatus", "EditSDI", "1");
			ab.setActionProperty("EditTaskStatus", "sdcid", "HYDREToDoList");
			ab.setActionProperty("EditTaskStatus", "keyid1", sHYDREToDoListId);

			if(!sCurrentuser.equals("")){
				ab.setActionProperty("SendBulletin", "source", sCurrentuser);
				ab.setActionProperty("SendBulletin", "user", sCurrentuser);
			}else{
				ab.setActionProperty("SendBulletin", "source", sUserDataImport);
				ab.setActionProperty("SendBulletin", "user", sUserDataImport);
			}

			if(bSuccessError){

				//Success

				//SendBulletin Action
				if(sSplitDateFile.equals(""))
					ab.setActionProperty("SendBulletin", "description", (new StringBuffer("Success: import on the event \"").append(sEventid).append("\".")).toString());
				else
					ab.setActionProperty("SendBulletin", "description", (new StringBuffer("Success: import on the event \"").append(sEventid).append("\" for ").append(sSplitDateFile).append(".")).toString());
				ab.setActionProperty("SendBulletin", "body", (new StringBuffer("<font color=green>The file \"").append(sUploadFile).append("\" has been sucessfully imported on the event \"").append(sEventid).append("\".")).toString());
				ab.setActionProperty("SendBulletin", "priority", "N");

				//Edit HYDREDoToList status task
				ab.setActionProperty("EditTaskStatus", "hydretodoliststatus", "D");

			}else{

				//Fail

				//SendBulletin Action
				String errmsg=(new StringBuffer("<font color=red>The file \"").append(sUploadFile).append("\" has not been sucessfully imported on the event \"").append(sEventid).append("\". ").append(sException)).toString();
				if(sSplitDateFile.equals("")){
					ab.setActionProperty("SendBulletin", "description", (new StringBuffer("Error: import on the event \"").append(sEventid).append("\".")).toString());
				}else{
					ab.setActionProperty("SendBulletin", "description", (new StringBuffer("Error: import on the event \"").append(sEventid).append("\" for ").append(sSplitDateFile).append(".")).toString());
				}
				ab.setActionProperty("SendBulletin", "body", errmsg);
				ab.setActionProperty("SendBulletin", "priority", "Y");

				//Edit HYDREDoToList status task
				ab.setActionProperty("EditTaskStatus", "hydretodoliststatus", "E");

			}

			//Launch Next Task
			ab.setAction("LaunchNextTask", "RunHYDREToDoList", "1");

			ap.processActionBlock(ab, true);

		}

		Logger.logInfo("DataIntergation", "Procedure sendBulletin End.");

	}

	/**
	 * screateHTMLOut :  create HTML code on split file
	 * @param dsNewFileEventInfo
	 * @return
	 * @throws Exception
	 */
	protected StringBuilder screateHTMLOut(DataSet dsNewFileEventInfo,String sOrganizationPath) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method screateHTMLOut Start...");

		StringBuilder sHTML=new StringBuilder();

		sHTML.append("<table width=\"100%\">");
		sHTML.append("<tr><td><center><font size=4 color=green><b>IMPORT : Add in background process Successful.</font></b></center></td></tr>");
		sHTML.append("</table>");

		sHTML.append("<hr><center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" >");
		sHTML.append("<TR>");
		sHTML.append("<TH>");
		sHTML.append("All Data directory");
		sHTML.append("</TH>");
		sHTML.append("</TR>");
		sHTML.append("<TR>");
		sHTML.append("<TH>");
		sHTML.append(sOrganizationPath);
		sHTML.append("</TH>");
		sHTML.append("</TR>");
		sHTML.append("</table></center>");
		sHTML.append("<hr><center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" >");

		sHTML.append("<TR>");

		sHTML.append("<TH>");
		sHTML.append("Date");
		sHTML.append("</TH>");

		sHTML.append("<TH>");
		sHTML.append("Event ID");
		sHTML.append("</TH>");

		sHTML.append("<TH>");
		sHTML.append("FileName");
		sHTML.append("</TH>");

		sHTML.append("</TR>");

		for(int i=0;i<dsNewFileEventInfo.getRowCount();i++){

			sHTML.append("<TR>");
			//Date
			sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
			sHTML.append(dsNewFileEventInfo.getValue(i,"filedate",""));
			sHTML.append("</B></TD>");
			//Event
			sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
			sHTML.append(dsNewFileEventInfo.getValue(i,"eventid",""));
			sHTML.append("</B></TD>");
			//File Name
			sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
			sHTML.append(dsNewFileEventInfo.getValue(i,"filetitle",""));
			sHTML.append("</B></TD>");

			sHTML.append("</TR>");
		}

		sHTML.append("</table></center>");
		Logger.logDebug("DATAINTEGRATION_V2", "HTML OUT ");
		Logger.logDebug(sHTML.toString());

		Logger.logInfo("DATAINTEGRATION_V2", "Method screateHTMLOut End.");

		return sHTML;

	}

	private StringBuilder buildHTMLOutput(DataSet dsNewFileEventInfo) throws Exception{

		Logger.logInfo("DATAINTEGRATION_V2", "Method buildHTMLOutput Start...");

		StringBuilder sHTML=new StringBuilder();

		sHTML.append("<center><table border=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" WIDTH=\"600\" >");

		sHTML.append("<tr BGCOLOR=\"darkgray\">");

		sHTML.append("<th>");
		sHTML.append("Date");
		sHTML.append("</th>");

		sHTML.append("<th>");
		sHTML.append("Event ID");
		sHTML.append("</th>");

		sHTML.append("<th>");
		sHTML.append("FileName");
		sHTML.append("</th>");

		sHTML.append("</tr>");

		for(int i=0;i<dsNewFileEventInfo.getRowCount();i++){

			sHTML.append("<tr>");
			//Date
			sHTML.append("<td valign=MIDDLE align=MIDDLE WIDTH=\"20%\"><b>");
			sHTML.append(dsNewFileEventInfo.getValue(i, "filedate", ""));
			sHTML.append("</b></td>");
			//Event
			sHTML.append("<td valign=MIDDLE align=MIDDLE WIDTH=\"30%\"><b>");
			sHTML.append(dsNewFileEventInfo.getValue(i, "eventid", ""));
			sHTML.append("</b></td>");
			//File Name
			sHTML.append("<td valign=MIDDLE align=MIDDLE WIDTH=\"50%\"><b>");
			sHTML.append(dsNewFileEventInfo.getValue(i, "filetitle", ""));
			sHTML.append("</b></td>");

			sHTML.append("</tr>");
		}

		sHTML.append("</table></center>");
		return sHTML;

	}

	private Calendar transformDate(Date d) throws Exception{

		Logger.logInfo("DATAINTEGRATIOn_V2", "Method transformDate Start...");

		Logger.logInfo("Date d = " + d);

		DataSet dsDate = new DataSet(connectionInfo);
		dsDate.addColumn("dt_to_update", DataSet.DATE);
		dsDate.addRow();

		dsDate.setDate(0, "dt_to_update", new Timestamp(d.getTime()) );

		Logger.logInfo("", "dsDate = " + dsDate.getValue(0, "dt_to_update"));
		return dsDate.getCalendar(0, "dt_to_update");

	}

	/**
	 * Build the right ActionAction depending on if the system needs to inserts items in HYDRETDLProp SDC or execute DataIntergation action
	 * @param sActionToRun Action to execute (DataIntergration or AddSDI to insert items into HYDRETDLProp SDC)
	 * @param dsTaskProperties DataSet of properties for the action that needs to be run
	 * @param sNewTaskId New HYDREDoToList Id (used only for AddSDI actions)
	 * @return ActionBlock that will be executed
	 * @throws Exception
	 */
	protected static ActionBlock buildActionBlock(String sActionToRun, DataSet dsTaskProperties, String sNewTaskId) throws Exception{

		Logger.logInfo("DATAIMPORT", "Method buildActionBlock Start...");

		ActionBlock ab = new ActionBlock();

		Logger.logInfo("DATAIMPORT", "sActionToRun = " + sActionToRun);

		if( sActionToRun.equalsIgnoreCase("AddHYDREToDoList") ){

			for(int i=0; i<dsTaskProperties.getRowCount(); i++){
				StringBuffer sbActionName = new StringBuffer("AddHYDREDoToList_").append(i);
				ab.setAction(sbActionName.toString(), "AddSDI", "1");
				ab.setActionProperty(sbActionName.toString(), "sdcid", "HYDRETDLProp");
				ab.setActionProperty(sbActionName.toString(), "taskpropid", dsTaskProperties.getString(i, "taskpropid", ""));
				ab.setActionProperty(sbActionName.toString(), "taskpropvalue", dsTaskProperties.getString(i, "taskpropvalue", ""));
				ab.setActionProperty(sbActionName.toString(), "hydretodolistid", sNewTaskId);
			}

		}
		else{

			ab.setAction(sActionToRun, "DataIntegration_v2", "1");

			if( Logger.isDebugEnabled() ){
				Logger.logDebug("DATAIMPORT", "dsTaskProperties:");
				dsTaskProperties.showData();
			}

			for(int i=0; i<dsTaskProperties.getRowCount(); i++)
				ab.setActionProperty(sActionToRun, dsTaskProperties.getClob(i, "taskpropid", ""), dsTaskProperties.getClob(i, "taskpropvalue", ""));

		}

		return ab;

	}


}
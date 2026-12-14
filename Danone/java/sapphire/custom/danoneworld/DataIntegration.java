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
import java.util.Locale;
import java.util.TimeZone;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.FormatUtil;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

/**
 * <B>Description:</B> Create HTML code for right iFrame and Import Data into Event's Sample Analyses
 * @author Frédéric RABER
 * <BR>SPLIMS LabVantage
 * @version  TeleSurveillance.java
 * <BR> Creation: 2010/03/25
 * <BR> Modification:
 */
public class DataIntegration extends BaseAction{

	public QueryProcessor qp = null;
	public ActionProcessor ap = null;
	protected DataSet dsAnalysesInfos=null;
	protected DataSet dsSampleDate_toUpdate=null;
	protected BufferedReader buffer = null;
	protected StringBuilder sHTML= null;
	protected String file_separator=";";
	protected ArrayList<String> line=null;
	protected ArrayList<String> aIndexLineOK=null;
	protected BigDecimal altitude=null;
	protected BigDecimal height=null;
	protected String sCurrentuser = "";
	protected String sUserDataImport="";
	private int task_offset = -1;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("DATAINTEGRATION", "ACTION DataIntegration strat...");

		String eventid = "";
		String sOriginFileName = "";
		String sPathOrganization = "";
		String sSplitDateFile = "";

		try {

			//OPEN CONNECTIONS
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();

			//GET INPUT PROPERTIES

			String keyid1 = props.getProperty("post_keyid1");
			String paramlistid = props.getProperty("post_paramlistid");
			String paramlistversionid = props.getProperty("post_paramlistversionid");
			String variantid = props.getProperty("post_variantid");
			String dataset = props.getProperty("post_dataset");
			String paramid = props.getProperty("post_paramid");
			String paramtype = props.getProperty("post_paramtype");
			String datatypes = props.getProperty("post_datatypes");
			String paraminfile = props.getProperty("post_paraminfile");
			String uploadfile = props.getProperty("post_uploadfile");
			String date_format = props.getProperty("post_date_format");
			String hour_format = props.getProperty("post_hour_format");
			String csvfile_separator=props.getProperty("post_csvfile_separator");
			if(csvfile_separator.equals("comma")){
				file_separator=",";
			}
			else if(csvfile_separator.equals("semicolon")){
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

			// For big file, need to split file
			if( !importmethod.equalsIgnoreCase("Interactive Integration") && !flagimport.equalsIgnoreCase("N") ){

				getFileInfo(uploadfile);
				String sSampleIds=getEventInfo(eventid);
				int tmp=uploadfile.lastIndexOf(File.separator);
				String sPathName=uploadfile.substring(0,tmp);

				//Split File By Month or Year
				DataSet dsNewFileEventInfo=splitFile(importmethod,date_format,sOriginFileName,sPathName,eventid,sSampleIds,sPathOrganization);
				addAttachmentEvent(dsNewFileEventInfo);

				//Add To Do List Entry for each new File
				addToDoList(dsNewFileEventInfo,date_format,hour_format,flagimport,samplepointid,paraminfile,sPathOrganization);
				StringBuilder sHTML_out=screateHTMLOut(dsNewFileEventInfo,sPathOrganization);

				props.put("out_html", sHTML_out.toString());
				String sOutput = buildHTMLOutput(dsNewFileEventInfo).toString();
				logger.info("Setting HTML output : ", sOutput);
				props.put("data_import_out_html", sOutput);

			}

			else{

				// AttachFile and Move File (currentuser is Not Empty on BackGruond Process
				if(sCurrentuser.equals("")&&!flagimport.equalsIgnoreCase("N")){
					long start = System.currentTimeMillis();
					DataSet dsNewFileInfo=moveFile(uploadfile,eventid,sOriginFileName,sPathOrganization);
					uploadfile=dsNewFileInfo.getValue(0,"uploadfile", "");
					sOriginFileName=dsNewFileInfo.getValue(0,"newfilename", "");
					Logger.logInfo(new StringBuilder("**********CUSTOM INFO : END ************, TIME : ").append(( System.currentTimeMillis() - start )).append("ms").toString()) ;
					addAttachmentEvent(uploadfile,eventid,sOriginFileName);
				}

				createDataSet(keyid1,paramlistid,paramlistversionid,variantid,dataset,paramid,paramtype,datatypes,paraminfile);

				getFileInfo(uploadfile);

				addIndexParamInFile();
				aIndexLineOK=new ArrayList<String>();
				for(int i=1;i<line.size();i++){
					aIndexLineOK.add(""+i);
				}

				StringBuilder sHTML_out=new StringBuilder();
				if(flagimport.equalsIgnoreCase("N")){
					sHTML_out=createHTMLPage();
				}

				else{

					dsSampleDate_toUpdate=new DataSet();
					dsSampleDate_toUpdate.addColumn("sampleid",DataSet.STRING);
					dsSampleDate_toUpdate.addColumn("newdate",DataSet.DATE);
					/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
					dsSampleDate_toUpdate.addColumn("date",DataSet.DATE);
					dsSampleDate_toUpdate.addColumn("hour",DataSet.STRING);
					/*---------------- End of Add --------------------------------------------*/

					sHTML_out=importData2(date_format,hour_format,sCurrentuser);

					/*if(sCurrentuser.equals("")){
                        addAttachmentEvent(uploadfile,eventid,sOriginFileName);
                    }*/
					sendBulletin(eventid,sOriginFileName,sCurrentuser,true,"",sSplitDateFile);
					/*}
              		else{
                  		Logger.logError(new StringBuilder("Error: no Reference Elevation or no Point Mark link to the Sample Point. Please add info \"Altitude\" and \"Mark Height\" ").toString());
                  		throw new SapphireException(new StringBuilder("Error: no Reference Elevation or no Point Mark link to the Sample Point. Please add info \"Altitude\" and \"Mark Height\" ").toString());
              		}*/
				}

				props.put("out_html", sHTML_out.toString());

			}

			if(task_offset > -1){
				props.put("post_offset", ""+task_offset);
			}

			Logger.logInfo("DATAINTEGRATION", "Action DataIntegration end.");

		}

		catch (NumberFormatException nf_e) {
			Logger.logError((new StringBuilder("NumberFormatException - ").append(nf_e.getMessage())).toString());
			try{
				sendBulletin(eventid,sOriginFileName,sCurrentuser,false,(new StringBuffer("NumberFormatException - ").append(nf_e.getMessage())).toString(),sSplitDateFile);
				props.put("exception_msg", (new StringBuffer("NumberFormatException - ").append(nf_e.getMessage())).toString());
			}catch(Exception ebulletin){
				props.put("exception_msg", new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage()).toString());
				throw new SapphireException((new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage())).toString());
			}
			throw new SapphireException((new StringBuffer("NumberFormatException - ").append(nf_e.getMessage())).toString());
		}
		catch (IOException io_e) {
			Logger.logError((new StringBuilder("IOException - ").append(io_e.getMessage())).toString());
			try{
				props.put("exception_msg", (new StringBuffer("NumberFormatException - ").append(io_e.getMessage())).toString());
				sendBulletin(eventid,sOriginFileName,sCurrentuser,false,(new StringBuffer("IOException - ").append(io_e.getMessage())).toString(),sSplitDateFile);
			}catch(Exception ebulletin){
				props.put("exception_msg", new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage()).toString());
				throw new SapphireException((new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage())).toString());
			}
			throw new SapphireException((new StringBuffer("IOException - ").append(io_e.getMessage())).toString());
		}
		catch (SapphireException sapph_e){
			Logger.logError((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
			try{
				props.put("exception_msg", (new StringBuffer("NumberFormatException - ").append(sapph_e.getMessage())).toString());
				sendBulletin(eventid,sOriginFileName,sCurrentuser,false,(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString(),sSplitDateFile);
			}catch(Exception ebulletin){
				props.put("exception_msg", new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage()).toString());
				throw new SapphireException((new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage())).toString());
			}
			throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
		}catch (Exception e) {
			Logger.logError((new StringBuffer("Exception - ").append(e.getMessage())).toString());
			try{
				props.put("exception_msg", (new StringBuffer("NumberFormatException - ").append(e.getMessage())).toString());
				sendBulletin(eventid,sOriginFileName,sCurrentuser,false,(new StringBuffer("Exception - ").append(e.getMessage())).toString(),sSplitDateFile);
			}catch(Exception ebulletin){
				props.put("exception_msg", new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage()).toString());
				throw new SapphireException((new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage())).toString());
			}
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		finally{
			if (buffer!=null){
				try{
					buffer.close();
				}catch(IOException ioefinally){
					Logger.logError((new StringBuilder("IOException - ").append(ioefinally.getMessage())).toString());
					try{
						props.put("exception_msg", (new StringBuffer("NumberFormatException - ").append(ioefinally.getMessage())).toString());
						sendBulletin(eventid,sOriginFileName,sCurrentuser,false,(new StringBuffer("IOException - ").append(ioefinally.getMessage())).toString(),sSplitDateFile);
					}catch(Exception ebulletin){
						props.put("exception_msg", new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage()).toString());
						throw new SapphireException((new StringBuffer("Exception bulletin- ").append(ebulletin.getMessage())).toString());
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

		Logger.logInfo("DATAINTEGRATION", "Method getEventInfo start...");

		StringBuffer sSQL=new StringBuffer("");
		sSQL.append("SELECT s_sampleid from s_sample where u_eventid='").append(sEventid).append("'");
		DataSet dsSampleEvent=qp.getSqlDataSet(sSQL.toString());

		Logger.logInfo("DATAINTEGRATION", "Method getEventInfo end.");

		return dsSampleEvent.getColumnValues("s_sampleid",";");

	}

	/**
	 * getFileName : Return title of file selected without directory path (FORMAT [sysuserid]_CURRENT_TIMESTAMP_FILENAME, ex: "admin_1270216227703_test.csv")
	 * @param sUploadfilepath : file path : ex //sapphire2/Interface/Danone/DataIntegration/admin_1270216227703_test.csv
	 * @return
	 * @throws Exception
	 */
	protected String getFileName(String sUploadfilepath) throws Exception{

		Logger.logInfo("DATAINTEGRATION", "Method getFileName start...");

		String []sTabTmp=StringUtil.split(sUploadfilepath,File.separator);
		String sFileName=sTabTmp[sTabTmp.length-1];

		Logger.logInfo("DATAINTEGRATION", "Method getFileName end.");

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
	protected DataSet moveFile(String uploadfile,String eventid,String sOriginFileName,String sPathOrganization)throws Exception{

		Logger.logInfo("DATAINTEGRATION", "Method moveFile start...");

		//Check Organization Path
		if(sPathOrganization.length()==0){
			Logger.logError((new StringBuffer("All Data directory is not defined.")).toString());
			throw new SapphireException((new StringBuffer("All Data directory is not defined.")).toString());
		}
		if(sPathOrganization.substring(sPathOrganization.length()-1,sPathOrganization.length()).equals(File.separator)||
				sPathOrganization.substring(sPathOrganization.length()-1,sPathOrganization.length()).equals("/")){
			Logger.logInfo("********CUSTOM INFO : error path file separtor at the end");
			sPathOrganization=sPathOrganization.substring(0,sPathOrganization.length()-1);
		}
		//Update FileTittle
		//Remove [userid]_TIMESTAMP
		String []STabtmp=StringUtil.split(sOriginFileName.substring(0,sOriginFileName.lastIndexOf(".")),"_");
		StringBuffer newFileTitle=new StringBuffer("");
		if(STabtmp.length>2){
			for(int i=2;i<STabtmp.length;i++){
				if(i>2&&!(i>=STabtmp.length)) newFileTitle.append("_");
				newFileTitle.append(STabtmp[i]);
				Logger.logInfo("********CUSTOM INFO : STabtmp "+i +" sbTmp"+newFileTitle.toString());
			}
			newFileTitle.append("_").append(eventid).append(".csv");

		}
		else{
			newFileTitle = new StringBuffer(sOriginFileName);
		}


		DataSet dsNewFileInfo=new DataSet();
		dsNewFileInfo.addColumn("uploadfile",DataSet.STRING);
		dsNewFileInfo.addColumn("newfilename",DataSet.STRING);
		int newRow=dsNewFileInfo.addRow();
		dsNewFileInfo.setString(newRow,"newfilename",newFileTitle.toString());
		dsNewFileInfo.setString(newRow,"uploadfile",(new StringBuffer(sPathOrganization).append(File.separator).append(newFileTitle)).toString());
		Logger.logInfo("********CUSTOM INFO : dsNewFileInfo");
		dsNewFileInfo.showData();

		//CreatNewFile in new Folder
		BufferedWriter bwUploadFile=null;
		FileReader file =null;
		BufferedReader buffer1=null;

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

			Logger.logInfo("DATAINTEGRATION", "Method moveFile end.");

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
	protected DataSet splitFile(String importmethod,String Date_Format,String sOriginFileName, String sPathName,String sOriginEventid,String sSampleIds,String sPathOrganization) throws Exception{

		Logger.logInfo("DATAINTEGRATION", "Method splitFile Start...");

		//Check Organization Path
		if(sPathOrganization.length()==0){
			Logger.logError((new StringBuffer("All Data directory is not defined.")).toString());
			throw new SapphireException((new StringBuffer("All Data directory is not defined.")).toString());
		}

		if(sPathOrganization.substring(sPathOrganization.length()-1,sPathOrganization.length()).equals(File.separator)||
				sPathOrganization.substring(sPathOrganization.length()-1,sPathOrganization.length()).equals("/")){
			Logger.logInfo("********CUSTOM INFO : error path file separtor at the end");
			sPathOrganization=sPathOrganization.substring(0,sPathOrganization.length()-1);
		}

		//Update FileTittle
		//Remove [userid]_TIMESTAMP
		String []STabtmp=StringUtil.split(sOriginFileName.substring(0,sOriginFileName.lastIndexOf(".")),"_");
		StringBuffer sbTmp=new StringBuffer("");
		if(STabtmp.length>2){
			for(int i=2;i<STabtmp.length;i++){
				if(i>2&&!(i==(STabtmp.length-1))) sbTmp.append("_");
				sbTmp.append(STabtmp[i]);
			}
			sbTmp.append(".csv");
			sOriginFileName=sbTmp.toString();
		}

		BufferedWriter bwUploadFile = null;

		try{

			StringBuilder sFormatDate=new StringBuilder();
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
			dsNewFileInfo.addColumn("filename",DataSet.STRING);
			dsNewFileInfo.addColumn("eventid",DataSet.STRING);
			dsNewFileInfo.addColumn("filetitle",DataSet.STRING);
			dsNewFileInfo.addColumn("filedate",DataSet.STRING);

			for(int i=1;i<line.size();i++){

				//Get Line in the Origine Big FILE
				sCurrentline=(String)line.get(i);

				//Get Date in File
				String sTabTmp[] = StringUtil.split(sCurrentline,file_separator);
				calendar.setTime(new SimpleDateFormat(sFormatDate.toString()).parse(sTabTmp[0].trim()));

				iCurrentYear = calendar.get(GregorianCalendar.YEAR);
				iCurrentMonth = (calendar.get(GregorianCalendar.MONTH) + 1);
				Logger.logInfo("DATAINTEGRATION", (new StringBuffer("Current Years/Month: ").append(iCurrentYear).append("/").append(iCurrentMonth)).toString());
				Logger.logInfo("DATAINTEGRATION", (new StringBuffer("Last Years/Month: ").append(iLastYear).append("/").append(iLastMonth)).toString());

				if(    ( importmethod.equals("Batch - By Year") && iLastYear != iCurrentYear )
						|| ( importmethod.equals("Batch - By Month") && ( iLastYear != iCurrentYear || iLastMonth != iCurrentMonth ) ) ){

					//createEvent();
					//createFile
					int newRow = dsNewFileInfo.addRow();

					Logger.logInfo("DATAINTEGRATION", "Add Row");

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
					Logger.logInfo("********CUSTOM INFO : filedate "+dsNewFileInfo.getValue(newRow,"filedate",""));
					if(iIndexFile!=0){
						sNewEventid=createEvent(sOriginEventid,sSampleIds);
					}else{
						sNewEventid=sOriginEventid;
					}
					dsNewFileInfo.setString(newRow,"eventid",sNewEventid);

					StringBuffer newFileTitle=new StringBuffer("");
					newFileTitle.append(sOriginFileName.substring(0,sOriginFileName.lastIndexOf("."))).append("_").append(sNewEventid).append(".csv");
					dsNewFileInfo.setString(newRow,"filetitle",newFileTitle.toString());
					//newFileName.append(sPathName).append(File.separator).append(sOriginFileName.substring(0,sOriginFileName.lastIndexOf("."))).append("_").append(sNewEventid).append(".csv");
					StringBuffer newFileName=new StringBuffer("");
					//newFileName.append(sPathName).append(File.separator).append(newFileTitle);

					newFileName.append(sPathOrganization).append(File.separator).append(newFileTitle);
					dsNewFileInfo.setString(newRow,"filename",newFileName.toString());

					if( bwUploadFile != null )
						bwUploadFile.close();

					//fwUploadFile = new FileWriter(newFileName.toString());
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
			Logger.logInfo("DATAINTEGRATION", "dsNewFileInfo");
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

		Logger.logInfo("DATAINTEGRATION", "Method createEvent start...");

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
			Logger.logInfo("***CUSTOM INFO: Copy Sample Start "+sTabSampleIds[i]);

			ab = new ActionBlock();
			an = "AddSample";
			ab.setAction(an, "AddSDI", "1");
			ab.setActionProperty(an, "sdcid", "Sample");
			ab.setActionProperty(an, "templateid", sTabSampleIds[i]);
			ab.setActionProperty(an, "copies","1");
			ab.setActionProperty(an, "u_eventid",sNewEventId);
			ap.processActionBlock(ab);
			String sNewSampleId = ab.getActionProperty(an, "newkeyid1");

			//get sdi link to sample
			StringBuffer sbSQLReportContact=new StringBuffer("");
			sbSQLReportContact.append("select u_reportcontactid ");
			sbSQLReportContact.append("from u_reportcontact ");
			sbSQLReportContact.append("where u_sdcid='Sample' ");
			sbSQLReportContact.append("and u_keyid1='").append(sTabSampleIds[i]).append("'");
			DataSet dsReportContact=qp.getSqlDataSet(sbSQLReportContact.toString());
			Logger.logInfo("*****CUSTOM INFO : dsReportContact ");
			dsReportContact.showData();

			for(int j=0;j<dsReportContact.getRowCount();j++){
				HashMap<String, String>  hmAddReportContact = new HashMap<String, String>();
				hmAddReportContact.put("sdcid","ReportContact");
				hmAddReportContact.put("templateid",dsReportContact.getValue(j,"u_reportcontactid",""));
				hmAddReportContact.put("copies","1");
				hmAddReportContact.put("u_keyid1",sNewSampleId);
				ActionBlock ab2 = new ActionBlock();
				ab2.setAction("AddReportContact"+j,"AddSDI","1",hmAddReportContact);
				ap.processActionBlock(ab2);
			}

		}

		Logger.logInfo("DATAINTEGRATION", "Method createEvent end.");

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
	protected void addToDoList(DataSet dsNewFileEventInfo,String date_format,String hour_format,String flagimport,String samplepointid,String paraminfile,String sPathOrganization) throws Exception{
		Logger.logInfo("----------------- ACTION DataIntegration : METHOD addToDoList START ----------------");

		HashMap<String, String> hmFilter=new HashMap<String, String>();

		StringBuffer sSQL = new StringBuffer();
		sSQL.append(" select distinct s_sample.u_eventid,sdidataitem.keyid1, sdidataitem.paramlistid, sdidataitem.paramlistversionid, sdidataitem.variantid, ");
		sSQL.append(" sdidataitem.paramid, sdidataitem.paramtype, sdidataitem.displayunits, sdidataitem.dataset,sdidataitem.datatypes ");
		sSQL.append(" from s_sample, sdidataitem, sdidata ");
		sSQL.append(" where s_sample.u_eventid in ('").append(dsNewFileEventInfo.getColumnValues("eventid","','")).append("')");
		sSQL.append(" and sdidata.sdcid='Sample' and sdidata.keyid1=s_sample.s_sampleid ");
		sSQL.append(" and sdidataitem.sdcid=sdidata.sdcid and sdidataitem.keyid1=sdidata.keyid1 ");
		sSQL.append(" and sdidata.paramlistid=sdidataitem.paramlistid and sdidata.paramlistversionid=sdidataitem.paramlistversionid ");
		sSQL.append(" and sdidata.variantid=sdidataitem.variantid and sdidata.dataset=sdidataitem.dataset ");
		sSQL.append(" and sdidata.s_datasetstatus='Initial' ");
		sSQL.append(" and sdidataitem.paramid!='Date' and sdidataitem.datatypes!='NC' ");
		sSQL.append(" order by s_sample.u_eventid, sdidataitem.keyid1 ,sdidataitem.paramlistid, sdidataitem.paramlistversionid, sdidataitem.variantid, sdidataitem.paramid, sdidataitem.paramtype , sdidataitem.dataset, sdidataitem.datatypes ");
		DataSet dsAllDataEvents = qp.getSqlDataSet(sSQL.toString());
		Logger.logInfo("**********CUSTOM INFO : End Get EVENTs Info.");
		dsAllDataEvents.showData();

		Calendar now = Calendar.getInstance();
		if(task_offset > 0)
			now.add(Calendar.MINUTE, task_offset);

		DataSet dsDateToRun=new DataSet(connectionInfo);
		dsDateToRun.addColumn("date",DataSet.DATE);
		dsDateToRun.addRow();
		//Add To Do List Entry for each new File
		int iDelay = 0;
		for(int i=0;i<dsNewFileEventInfo.getRowCount();i++){

			iDelay = i * 1;
			Calendar cRelativeDate = (Calendar)now.clone();
			cRelativeDate.add(Calendar.MINUTE, iDelay);
			dsDateToRun.setDate(0, "date", cRelativeDate);

			dsNewFileEventInfo.setDate(i,"final_duedate", cRelativeDate);

			Logger.logInfo(new StringBuffer("**********CUSTOM INFO : AddToDoListEntry duedate =").append(dsDateToRun.getValue(0,"date","N")).toString());
			hmFilter=new HashMap<String, String>();
			hmFilter.put("u_eventid",dsNewFileEventInfo.getValue(i,"eventid",""));
			DataSet dsOneEventData=dsAllDataEvents.getFilteredDataSet(hmFilter);
			Logger.logInfo("**********CUSTOM INFO : End Get EVENTs Info.");
			String ActionName="AddTodoListDataIntegration";
			ActionBlock ab=new ActionBlock();
			ab.setAction(ActionName,"AddToDoListEntry","1");
			ab.setActionProperty(ActionName,"actionid","DataIntegration");
			ab.setActionProperty(ActionName,"delete", "Y");
			ab.setActionProperty(ActionName,"duedate", dsDateToRun.getValue(0,"date","N"));
			ab.setActionProperty(ActionName,"post_keyid1",dsOneEventData.getColumnValues("keyid1",";"));
			ab.setActionProperty(ActionName,"post_paramlistid",dsOneEventData.getColumnValues("paramlistid",";"));
			ab.setActionProperty(ActionName,"post_paramlistversionid",dsOneEventData.getColumnValues("paramlistversionid",";"));
			ab.setActionProperty(ActionName,"post_variantid",dsOneEventData.getColumnValues("variantid",";"));
			ab.setActionProperty(ActionName,"post_dataset",dsOneEventData.getColumnValues("dataset",";"));
			ab.setActionProperty(ActionName,"post_paramid",dsOneEventData.getColumnValues("paramid",";"));
			ab.setActionProperty(ActionName,"post_paramtype",dsOneEventData.getColumnValues("paramtype",";"));
			ab.setActionProperty(ActionName,"post_datatypes",dsOneEventData.getColumnValues("datatypes",";"));
			ab.setActionProperty(ActionName,"post_paraminfile",paraminfile);
			ab.setActionProperty(ActionName,"post_date_format",date_format);
			ab.setActionProperty(ActionName,"post_hour_format",hour_format);

			String sTmp=";";
			if(file_separator.equals(",")){
				sTmp="comma";
			}
			else if(file_separator.equals(";")){
				sTmp ="semicolon";
			}
			//ab.setActionProperty(ActionName,"post_csvfile_separator",file_separator);
			ab.setActionProperty(ActionName,"post_csvfile_separator",sTmp);


			ab.setActionProperty(ActionName,"post_import",flagimport);
			ab.setActionProperty(ActionName,"post_samplepointid",samplepointid);
			ab.setActionProperty(ActionName,"post_importmethod","Interactive Integration");
			ab.setActionProperty(ActionName,"post_uploadfile",dsNewFileEventInfo.getValue(i,"filename",""));
			ab.setActionProperty(ActionName,"post_eventid",dsNewFileEventInfo.getValue(i,"eventid",""));
			ab.setActionProperty(ActionName,"post_currentuser",connectionInfo.getSysuserId());
			ab.setActionProperty(ActionName,"post_pathorganization",sPathOrganization);
			ab.setActionProperty(ActionName,"post_splitdatefile",dsNewFileEventInfo.getValue(i,"filedate",""));
			ap.processActionBlock(ab);

		}

		if(task_offset > -1)
			task_offset = iDelay + 1;

		Logger.logInfo("----------------- ACTION DataIntegration : METHOD addToDoList END ----------------");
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
	 */protected void createDataSet(String keyid1,String paramlistid,String paramlistversionid,String variantid,String dataset,String paramid,String paramtype,String datatypes,String paraminfile)throws Exception{
		 Logger.logInfo("----------------- ACTION DataIntegration : METHOD createDataSet START ----------------");
		 String []tkeyid1=StringUtil.split((String)keyid1,";");
		 String []tparamlistid=StringUtil.split((String)paramlistid,";");
		 String []tparamlistversionid=StringUtil.split((String)paramlistversionid,";");
		 String []tvariantid=StringUtil.split((String)variantid,";");
		 String []tdataset=StringUtil.split((String)dataset,";");
		 String []tparamid=StringUtil.split((String)paramid,";");
		 String []tparamtype=StringUtil.split((String)paramtype,";");
		 String []tdatatypes=StringUtil.split((String)datatypes,";");
		 String []tparaminfile=StringUtil.split((String)paraminfile,";");
		 Logger.logInfo("---keyid1--- "+keyid1);
		 dsAnalysesInfos=new DataSet();
		 dsAnalysesInfos.addColumn("keyid1", DataSet.STRING);
		 dsAnalysesInfos.addColumn("paramlistid", DataSet.STRING);
		 dsAnalysesInfos.addColumn("paramlistversionid", DataSet.STRING);
		 dsAnalysesInfos.addColumn("variantid", DataSet.STRING);
		 dsAnalysesInfos.addColumn("dataset", DataSet.STRING);
		 dsAnalysesInfos.addColumn("paramid", DataSet.STRING);
		 dsAnalysesInfos.addColumn("paramtype", DataSet.STRING);
		 dsAnalysesInfos.addColumn("datatypes", DataSet.STRING);
		 dsAnalysesInfos.addColumn("paraminfile", DataSet.STRING);
		 dsAnalysesInfos.addColumn("indexinfile",DataSet.NUMBER);



		 for(int i=0;i<tkeyid1.length;i++){
			 dsAnalysesInfos.addRow();
			 if(tkeyid1[i].trim().equals("")){
				 tkeyid1[i]=null;
			 }
			 dsAnalysesInfos.setString(i,"keyid1",tkeyid1[i]);
			 if(tparamlistid[i].trim().equals("")){
				 tparamlistid[i]=null;
			 }
			 dsAnalysesInfos.setString(i,"paramlistid",tparamlistid[i]);
			 if(tparamlistversionid[i].trim().equals("")){
				 tparamlistversionid[i]=null;
			 }
			 dsAnalysesInfos.setString(i,"paramlistversionid",tparamlistversionid[i]);
			 if(tvariantid[i].trim().equals("")){
				 tvariantid[i]=null;
			 }
			 dsAnalysesInfos.setString(i,"variantid",tvariantid[i]);
			 if(tdataset[i].trim().equals("")){
				 tdataset[i]=null;
			 }
			 dsAnalysesInfos.setString(i,"dataset",tdataset[i]);
			 if(tparamid[i].trim().equals("")){
				 tparamid[i]=null;
			 }
			 dsAnalysesInfos.setString(i,"paramid",tparamid[i]);
			 if(tparamtype[i].trim().equals("")){
				 tparamtype[i]=null;
			 }
			 dsAnalysesInfos.setString(i,"paramtype",tparamtype[i]);
			 if(tdatatypes[i].trim().equals("")){
				 tdatatypes[i]=null;
			 }
			 dsAnalysesInfos.setString(i,"datatypes",tdatatypes[i]);
			 if(tparaminfile[i].trim().equals("")){
				 tparaminfile[i]=null;
			 }
			 dsAnalysesInfos.setString(i,"paraminfile",tparaminfile[i]);

			 dsAnalysesInfos.setString(i,"indexinfile",null);
		 }
		 Logger.logInfo("********CUSTOM SPLIMS INFO: input dataset dsAnalysesInfos:"+dsAnalysesInfos.getRowCount());
		 dsAnalysesInfos.showData();
		 Logger.logInfo("----------------- ACTION DataIntegration : METHOD createDataSet END ----------------");
	 }


	 /**
	  * getFileInfo : read the file and copy it in a ArrayList
	  * @param uploadfile : File path
	  * @throws Exception
	  */
	 protected void getFileInfo(String uploadfile) throws Exception{
		 Logger.logInfo("DATAINTEGRATION", "Method getFileInfo start...");
		 FileReader file = new FileReader(uploadfile);
		 buffer = new BufferedReader(file);
		 line = new ArrayList<String>();
		 String sLine="";
		 while ((sLine =
			 buffer.readLine()) != null) {
			 Logger.logInfo("**********CUSTOM SPLIMS INFO : "+sLine);
			 line.add(sLine);
		 }
		 buffer.close();
		 Logger.logInfo("DATAINTEGRATION", "Method getFileInfo end.");
	 }


	 /**
	  * addIndexParamInFile : populated the DataSet Analyse info with selected param to import
	  * @throws Exception
	  */protected void addIndexParamInFile()throws Exception{
		  Logger.logInfo("----------------- ACTION DataIntegration : METHOD addIndexParamInFile START ----------------");
		  String sTab0[]=StringUtil.split((String)line.get(0),file_separator);
		  Logger.logInfo("----------------- ACTION DataIntegration tab0 ");
		  for(int i=0;i<sTab0.length;i++){
			  for(int j=0;j<dsAnalysesInfos.getRowCount();j++){
				  if(dsAnalysesInfos.getValue(j,"paraminfile","").equals(sTab0[i].trim())){

					  dsAnalysesInfos.setNumber(j,"indexinfile",i);
				  }
			  }
		  }
		  Logger.logInfo("----------------- ACTION DataIntegration : METHOD addIndexParamInFile END ----------------");

	  }


	  /**
	   * createHTMLPage : create HTML code for Verify option : print the data file in a tab.
	   * @return StringBuilder: html code
	   * @throws Exception
	   */protected StringBuilder createHTMLPage() throws Exception{
		   Logger.logInfo("----------------- ACTION DataIntegration : METHOD CreateHTMLPage START ----------------");
		   StringBuilder sHTML=new StringBuilder();
		   // int indexselected=dsAnalysesInfos.getInt(lineselect,"indexinfile",0);
		   DataSet dsParamToShow=new DataSet();
		   for(int i=0;i<dsAnalysesInfos.getRowCount();i++){
			   if(!dsAnalysesInfos.getValue(i,"paraminfile","").equalsIgnoreCase("")){
				   dsParamToShow.copyRow(dsAnalysesInfos,i,1);
			   }
		   }
		   Logger.logInfo("*****CUSTOM INFO : dsParamToShow "+dsParamToShow.getRowCount());
		   dsParamToShow.showData();

		   Logger.logInfo("CUSTOM INFO : ********************START PAGE TITLE**************************");
		   sHTML=new StringBuilder();
		   sHTML.append("<table width=\"100%\">");
		   sHTML.append("<tr><td><center><font size=4 color=green><b>File value</font></b></center></td></tr>");
		   //sHTML.append("<tr><td><center>&nbsp;</center></td></tr>");
		   sHTML.append("</table>");
		   Logger.logInfo("CUSTOM INFO : ********************END PAGE TITTE**************************");
		   Logger.logInfo("CUSTOM INFO : ********************START TABLE DATA**************************");
		   sHTML.append("<hr><center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" >");
		   sHTML.append("<TR>");

		   Logger.logInfo("CUSTOM INFO : ********************START TABLE TITLE COLUMN**************************");
		   sHTML.append("<TH>");
		   sHTML.append("Date");
		   sHTML.append("</TH>");

		   sHTML.append("<TH>");
		   sHTML.append("Hour");
		   sHTML.append("</TH>");

		   /*
        Logger.logInfo("CUSTOM INFO : Param Selected Title");
        sHTML.append("<TH>");
        sHTML.append("File Value");//aParamidInFile.get(indexselected));
        sHTML.append("</TH>");
		    */
		   Logger.logInfo("CUSTOM INFO : Param Code Title");

		   ArrayList aTittleColumnParamToShow=dsParamToShow.getGroupedDataSets("paraminfile");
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
		   Logger.logInfo("CUSTOM INFO : ********************END TABLE TITLE COLUMN**************************");
		   Logger.logInfo("CUSTOM INFO : ********************START TABLE VALUE COLUMN**************************");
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
			   /*
            //File Value
            sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
            sHTML.append(sTabTmp[indexselected]);
            sHTML.append("</B></TD>");
			    */

			   if(aIndexLineOK.contains(""+i)){
				   Logger.logInfo("CUSTOM INFO : aIndexLineOK OK "+i);
				   for(int j=0;j<aTittleColumnParamToShow.size();j++){
					   dsTemp=(DataSet) aTittleColumnParamToShow.get(j);
					   sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
					   if(dsTemp.getInt(0,"indexinfile",2)>=sTabTmp.length){
						   Logger.logError((new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
						   throw new SapphireException((new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
					   }
					   sHTML.append(sTabTmp[dsTemp.getInt(0,"indexinfile",2)]);
					   //sHTML.append(sTabTmp[aParamidInFile.indexOf(aPrintParam.get(a))]);
					   sHTML.append("</B></TD>");
				   }
			   }
			   else{
				   Logger.logInfo("CUSTOM INFO : aIndexLineOK ELSE "+i);
				   for(int j=0;j<aTittleColumnParamToShow.size();j++){
					   sHTML.append("<TD VALIGN=MIDDLE align=MIDDLE><B>");
					   sHTML.append("&nbsp");
					   sHTML.append("</B></TD>");
				   }

			   }
			   sHTML.append("</TR>");

		   }
		   sHTML.append("</table></center>");

		   Logger.logInfo("CUSTOM INFO : ********************END TABLE DATA**************************");
		   Logger.logInfo("----------------- ACTION DataIntegration : METHOD CreateHTMLPage END ----------------");

		   return sHTML;
	   }

	   /**
	    *
	    * @param samplepointid
	    * @throws Exception
	    */protected void getInfoToCalculateWaterLevel(String samplepointid) throws Exception{
	    	Logger.logInfo("----------------- ACTION DataIntegration : METHOD getInfoToCalculateWaterLevel START ----------------");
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
	    	Logger.logInfo("----------------- ACTION DataIntegration : METHOD getInfoToCalculateWaterLevel END ----------------");
	    }


	    /**
	     * importData2 : Import Data in File in the DataBase
	     * @param Date_Format
	     * @param Hour_Format
	     * @return
	     * @throws Exception
	     */protected StringBuilder importData2(String Date_Format, String Hour_Format,String sCurrentuser) throws Exception{
	    	 Logger.logInfo("----------------- ACTION DataIntegration : METHOD importData2 START ----------------");
	    	 Logger.logInfo("----");

	    	 ActionBlock ab = new ActionBlock();
	    	 StringBuilder sHTML=new StringBuilder();
	    	 StringBuilder sFormatDate=new StringBuilder();
	    	 HashMap <String, String>hmKey=null;
	    	 StringBuilder sbListOfKeyid1=null;
	    	 sFormatDate.append(Date_Format).append(" ").append(Hour_Format);
	    	 DataSet dsParamToImport=new DataSet();

	    	 for(int i=0;i<dsAnalysesInfos.getRowCount();i++){
	    		 if(!dsAnalysesInfos.getValue(i,"paraminfile","").equalsIgnoreCase("")){
	    			 dsParamToImport.copyRow(dsAnalysesInfos,i,1);
	    		 }
	    	 }
	    	 Logger.logInfo("*****CUSTOM INFO : dsParamToShow "+dsParamToImport.getRowCount());
	    	 dsParamToImport.showData();

	    	 dsParamToImport.sort("keyid1,paramlistid,paramlistversionid,variantid,dataset,paraminfile");
	    	 ArrayList aDistinctSample=dsParamToImport.getGroupedDataSets("keyid1");

	    	 for(int i=0;i<aDistinctSample.size();i++){

	    		 hmKey=new HashMap<String, String>();
	    		 sbListOfKeyid1=new StringBuilder();

	    		 DataSet dsOneKey=(DataSet)aDistinctSample.get(i);

	    		 //createNewSample(dsOneKey,hmKey,sFormatDate,sbListOfKeyid1,sCurrentuser); removed by Marc Couture 06/20/2011
	    		 createNewSample(dsOneKey,hmKey,sFormatDate,sbListOfKeyid1,sCurrentuser,Date_Format);

	    		 dsOneKey.sort("keyid1,paramlistid,paramlistversionid,variantid,dataset,paraminfile");
	    		 ArrayList aAnalyseToImport=dsOneKey.getGroupedDataSets("keyid1,paramlistid,paramlistversionid,variantid,dataset");

	    		 for(int j=0;j<aAnalyseToImport.size();j++){
	    			 DataSet dsOneAnalyse=(DataSet)aAnalyseToImport.get(j);

	    			 //addAnalyseOnNewSample(hmKey,dsOneAnalyse);

	    			 enterDataInAnalyse(hmKey,dsOneAnalyse);
	    		 }

	    		 updateStatus(sbListOfKeyid1);


	    		 /*Logger.logInfo("*****CUSTOM INFO : START UpdateDatasetStatus : "+sbListOfKeyid1.toString());
            HashMap<String, String>  hmUpdateDatasetStatus = new HashMap<String, String>();
            hmUpdateDatasetStatus.put("sdcid","Sample");
            hmUpdateDatasetStatus.put("keyid1",sbListOfKeyid1.toString());
            hmUpdateDatasetStatus.put("eventnotify","Y");
            ab = new ActionBlock();
            ab.setAction("Update_Dataset_Status","UpdateDatasetStatus","1",hmUpdateDatasetStatus);
            ap.processActionBlock(ab);
            Logger.logInfo("*****CUSTOM INFO : END UpdateDatasetStatus : "+sbListOfKeyid1.toString());

            Logger.logInfo("*****CUSTOM INFO : START SyncSDIDataSetStatus : "+sbListOfKeyid1.toString());
            HashMap<String, String>  hmSyncSDIDataSetStatus = new HashMap<String, String>();
            hmSyncSDIDataSetStatus.put("sdcid","Sample");
            hmSyncSDIDataSetStatus.put("keyid1",sbListOfKeyid1.toString());
            ab = new ActionBlock();
            ab.setAction("SyncSDIDataSetStatus","SyncSDIDataSetStatus","1",hmSyncSDIDataSetStatus);
            ap.processActionBlock(ab);
            Logger.logInfo("*****CUSTOM INFO : END SyncSDIDataSetStatus : "+sbListOfKeyid1.toString());
	    		  */
	    	 }

	    	 editDateSample(sCurrentuser);

	    	 sHTML.append("<center><tr><td><font color=green size=5><b>IMPORT : Operation Successful.</B></font></td></tr><center>");
	    	 Logger.logInfo("----------------- ACTION DataIntegration : METHOD importData2 END ----------------");
	    	 return sHTML;
	     }

	     /**
	      * updateStatus : run UpdateDatasetStatus and SyncSDIDataSetStatus on all sample IDs
	      * @param sbListOfKeyid1 : list sample id separator : ";"
	      * @throws Exception
	      */
	     protected void updateStatus(StringBuilder sbListOfKeyid1) throws Exception{

	    	 Logger.logInfo("DATAINTEGRATION", "Method updateStatus starts...");

	    	 // put all sample id in a dataSet
	    	 String[] tabkey=StringUtil.split(sbListOfKeyid1.toString(),";");
	    	 DataSet dsKey=new DataSet();
	    	 dsKey.addColumn("sampleid",DataSet.STRING);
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
	    		 //hmpUpdateDatasetStatus.put("eventnotify", "Y");
	    		 ActionBlock abUpdateDatasetStatus = new ActionBlock();
	    		 abUpdateDatasetStatus.setAction("UpdateDatasetStatus"+i,"UpdateDatasetStatus","1",hmpUpdateDatasetStatus);
	    		 ap.processActionBlock(abUpdateDatasetStatus);
	    		 start = start + MaxParameterInAction;
	    		 end = end + MaxParameterInAction;

	    	 }
	    	 if(MaxParameterInAction*tmp<dsKey.getRowCount()){
	    		 start=MaxParameterInAction*tmp;
	    		 end=dsKey.getRowCount();
	    		 HashMap<String, String>  hmpUpdateDatasetStatus = new HashMap<String, String>();
	    		 hmpUpdateDatasetStatus.put("sdcid", "Sample");
	    		 hmpUpdateDatasetStatus.put("keyid1", dsKey.getColumnValues("sampleid",start,end,";"));
	    		 //hmpUpdateDatasetStatus.put("eventnotify","Y");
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
	    		 abSyncSDIDataSetStatus.setAction("SyncSDIDataSetStatus"+i, "SyncSDIDataSetStatus", "1", hmpSyncSDIDataSetStatus);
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


	    	 Logger.logInfo("DATAINTEGRATION", "Method updateStatus end.");

	     }



	     /**
	      * editDateSample : Edit Sample Collection Date and inProgress Date
	      * @param sCurrentUser : User who run the action, it's used for timezone format
	      * @throws Exception
	      */
	     protected void editDateSample(String sCurrentUser) throws Exception{

	    	 Logger.logInfo("DATAINTEGRATION", "Method editSample starts...");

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

	    	 Logger.logInfo("DATAINTEGRATION", "Method editSample end.");

	     }


	     /**
	      * createNewSample : create new Sample for each line
	      * @param dsOneKey
	      * @param hmKey
	      * @param sFormatDate
	      * @param sbListOfKeyid1
	      * @throws Exception
	      */
	     //protected void createNewSample(DataSet dsOneKey, HashMap<String, String> hmKey,StringBuilder sFormatDate,StringBuilder sbListOfKeyid1,String sCurrentuser) throws Exception{ removed by Marc Couture 06/20/2011
	     protected void createNewSample(DataSet dsOneKey, HashMap<String, String> hmKey,StringBuilder sFormatDate,StringBuilder sbListOfKeyid1,String sCurrentuser,String Date_format) throws Exception{

	    	 Logger.logInfo("DATAINTEGRATION", "METHOD createNewSample START...");

	    	 DataSet dsDate = new DataSet();

	    	 Logger.logInfo("********CUSTOM INFO : dsOneKey ");
	    	 dsOneKey.showData();

	    	 String keyid1=dsOneKey.getValue(0,"keyid1","");

	    	 //dsDate.addColumn("analysedate", DataSet.DATE);
	    	 //Logger.logInfo("*****CUSTOM INFO : connectionInfo "+connectionInfo.getConnectionId());
	    	 //Logger.logInfo("*****CUSTOM INFO : dsDate local" + dsDate.getLocale() );
	    	 //dsDate.addRow();

	    	 //get sdi link to sample
	    	 StringBuffer sbSQLReportContact=new StringBuffer("");
	    	 sbSQLReportContact.append("select u_reportcontactid ");
	    	 sbSQLReportContact.append("from u_reportcontact ");
	    	 sbSQLReportContact.append("where u_sdcid='Sample' ");
	    	 sbSQLReportContact.append("and u_keyid1='").append(keyid1).append("'");
	    	 DataSet dsReportContact=qp.getSqlDataSet(sbSQLReportContact.toString());
	    	 Logger.logInfo("*****CUSTOM INFO : dsReportContact ");
	    	 dsReportContact.showData();

	    	 for(int j=0;j<aIndexLineOK.size();j++){

	    		 //Get Date (Collection and InProgress Dates)

	    		 String sTabTmp[] = StringUtil.split((String)line.get(Integer.parseInt((String)aIndexLineOK.get(j))),file_separator);
	    		 StringBuilder sDate = new StringBuilder();
	    		 sDate.append(sTabTmp[0].trim()).append(" ").append(sTabTmp[1].trim());
	    		 Date dtDateTmp = new SimpleDateFormat(sFormatDate.toString()).parse(sDate.toString());
	    		 Calendar cal = Calendar.getInstance();
	    		 cal.setTime(dtDateTmp);
	    		 if( !sCurrentuser.equals("") ){
	    			 int iDAY = cal.get(Calendar.DAY_OF_MONTH);
	    			 int iMonth = cal.get(Calendar.MONTH);
	    			 int iYear = cal.get(Calendar.YEAR);
	    			 int iHour = cal.get(Calendar.HOUR_OF_DAY);
	    			 int iMinute = cal.get(Calendar.MINUTE);
	    			 int iSecond = cal.get(Calendar.SECOND);
	    			 Logger.logInfo("DATAINTEGRATION", "Set Timezone");
	    			 cal.setTimeZone( TimeZone.getTimeZone(connectionInfo.getTimeZone()) );
	    			 cal.set(Calendar.DAY_OF_MONTH, iDAY);
	    			 cal.set(Calendar.MONTH, iMonth);
	    			 cal.set(Calendar.YEAR, iYear);
	    			 cal.set(Calendar.HOUR_OF_DAY, iHour);
	    			 cal.set(Calendar.MINUTE, iMinute);
	    			 cal.set(Calendar.SECOND, iSecond);
	    			 Logger.logInfo("DATAINTEGRATION", "End build calendar.");
	    		 }
	    		 /*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
	    		 Logger.logInfo("********CUSTOM INFO : sTabTmp[0] = "+sTabTmp[0].trim());
	    		 Logger.logInfo("********CUSTOM INFO : sTabTmp[1] = "+sTabTmp[1].trim().substring(0, 5));
	    		 Date dtDateTmp2 = new SimpleDateFormat(Date_format.toString()).parse(sTabTmp[0].trim());
	    		 Logger.logInfo("********CUSTOM INFO : dsDateTmp2 = "+dtDateTmp2.toString());
	    		 Calendar calDateOnly=Calendar.getInstance();
	    		 calDateOnly = transformDate(dtDateTmp2);
	    		 Logger.logInfo("********CUSTOM INFO : before  calDateOnly = "+calDateOnly);
	    		 /*---------------- End of Add --------------------------------------------*/

	    		 int iRow = dsSampleDate_toUpdate.addRow();

	    		 Logger.logInfo("DATAINTEGRATION", "Set Date in DataSet.");
	    		 dsSampleDate_toUpdate.setDate(iRow, "newdate", (new Timestamp(cal.getTimeInMillis())));
	    		 Logger.logInfo("DATAINTEGRATION", "End Set Date in DataSet.");

	    		 /*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
	    		 Logger.logInfo("DATAINTEGRATION", "Set Date only in DataSet.");
	    		 dsSampleDate_toUpdate.setDate(iRow, "date", (new Timestamp(calDateOnly.getTimeInMillis())));
	    		 Logger.logInfo("DATAINTEGRATION", "End Set Date only in DataSet.");

	    		 if(sTabTmp[1].trim().length() > 5){
	    			 Logger.logInfo("DATAINTEGRATION", "Set Hour in DataSet.");
	    			 dsSampleDate_toUpdate.setString(iRow, "hour", sTabTmp[1].trim().substring(0, 5));
	    			 Logger.logInfo("DATAINTEGRATION", "End Set Hour in DataSet.");
	    		 }
	    		 else{
	    			 if(sTabTmp[1].equals("")){
	    				 Logger.logInfo("DATAINTEGRATION", "Set Hour in DataSet.");
	    				 dsSampleDate_toUpdate.setString(iRow, "hour", "00:00");
	    				 Logger.logInfo("DATAINTEGRATION", "End Set Hour in DataSet.");
	    			 }
	    			 else{
	    				 Logger.logInfo("DATAINTEGRATION", "Set Hour in DataSet.");
	    				 dsSampleDate_toUpdate.setString(iRow, "hour", sTabTmp[1].trim());
	    				 Logger.logInfo("DATAINTEGRATION", "End Set Hour in DataSet.");
	    			 }
	    		 }
	    		 /*---------------- End of Add --------------------------------------------*/

	    		 if(j==0){
	    			 ActionBlock editSample=new ActionBlock();
	    			 editSample.setAction("EditSample","EditSDI","1");
	    			 editSample.setActionProperty("EditSample","sdcid","Sample");
	    			 editSample.setActionProperty("EditSample","keyid1",keyid1);
	    			 //editSample.setActionProperty("EditSample","collectiondt",""+dsDate.getTimestamp(0,"analysedate"));
	    			 //editSample.setActionProperty("EditSample","u_inprogress_date",""+dsDate.getTimestamp(0,"analysedate"));
	    			 if(sCurrentuser.equals("")){
	    				 editSample.setActionProperty("EditSample","u_inprogress_by",connectionInfo.getSysuserId());
	    			 }else{
	    				 editSample.setActionProperty("EditSample","u_inprogress_by",sCurrentuser);
	    			 }
	    			 ap.processActionBlock(editSample);
	    			 hmKey.put(aIndexLineOK.get(j),keyid1);
	    			 sbListOfKeyid1.append(keyid1);

	    			 dsSampleDate_toUpdate.setString(iRow,"sampleid",keyid1);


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
	    				 Logger.logInfo("----------------- ACTION DataIntegration : START Add ReportContact to Sample "+dsReportContact.getValue(i,"u_reportcontactid",""));
	    				 HashMap<String, String>  hmAddReportContact = new HashMap<String, String>();
	    				 hmAddReportContact.put("sdcid","ReportContact");
	    				 hmAddReportContact.put("templateid",dsReportContact.getValue(i,"u_reportcontactid",""));
	    				 hmAddReportContact.put("copies","1");
	    				 hmAddReportContact.put("u_keyid1",newkeyid1);
	    				 ActionBlock ab2 = new ActionBlock();
	    				 ab2.setAction("AddReportContact"+i,"AddSDI","1",hmAddReportContact);
	    				 ap.processActionBlock(ab2);
	    				 Logger.logInfo("----------------- ACTION DataIntegration : END Add ReportContact to Sample "+dsReportContact.getValue(i,"u_reportcontactid",""));
	    			 }
	    		 }
	    	 }

	    	 Logger.logInfo("----------------- ACTION DataIntegration : METHOD createNewSample END ----------------sbListOfKeyid1 "+sbListOfKeyid1.toString());

	     }

	     /**
	      * addAnalyseOnNewSample : Add Analyses on Sample
	      * @param hmKey
	      * @param dsOneAnalyse
	      * @throws Exception
	      */protected void addAnalyseOnNewSample(HashMap<String, String> hmKey,DataSet dsOneAnalyse)throws Exception{
	    	  Logger.logInfo("----------------- ACTION DataIntegration : METHOD addAnalyseOnNewSample START ----------------");
	    	  Logger.logInfo("********CUSTOM INFO : dsOneAnalyse ");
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
	    		  paramlistids=dsOneAnalyse.getValue(0,"paramlistid","");
	    		  paramlistversionids=dsOneAnalyse.getValue(0,"paramlistversionid","");
	    		  variantids=dsOneAnalyse.getValue(0,"variantid","");

	    		  Logger.logInfo("********CUSTOM INFO input AddDataSet "+i+": sdcids : Sample" );
	    		  Logger.logInfo("********CUSTOM INFO input AddDataSet "+i+": keyid1s : "+keyid1s);
	    		  Logger.logInfo("********CUSTOM INFO input AddDataSet "+i+": paramlistids : "+paramlistids);
	    		  Logger.logInfo("********CUSTOM INFO input AddDataSet "+i+": paramlistversionids : "+paramlistversionids);
	    		  Logger.logInfo("********CUSTOM INFO input AddDataSet "+i+": variantids : "+variantids);


	    		  //Add Analyse
	    		  ActionName = "AddAnalyse"+i;
	    		  HashMap<String, String>  hmAddDataSet = new HashMap<String, String>();
	    		  hmAddDataSet.put("sdcid","Sample");
	    		  hmAddDataSet.put("keyid1",keyid1s);
	    		  hmAddDataSet.put("paramlistid",paramlistids);
	    		  hmAddDataSet.put("paramlistversionid",paramlistversionids);
	    		  hmAddDataSet.put("variantid",variantids);
	    		  hmAddDataSet.put("propsmatch","Y");
	    		  addDataSet.setAction(ActionName,"AddDataSet","1",hmAddDataSet);

	    		  Logger.logInfo("********CUSTOM INFO End AddDataSet "+i);
	    	  }
	    	  if(addDataSet.getActionCount()>0){
	    		  Logger.logInfo("********CUSTOM INFO START process All AddDataSet ");
	    		  ap.processActionBlock(addDataSet);
	    	  }
	    	  Logger.logInfo("----------------- ACTION DataIntegration : METHOD addAnalyseOnNewSample END ----------------");
	      }

	      /**
	       * enterDataInAnalyse : Enter Data Item present in file
	       * @param hmKey
	       * @param dsOneAnalyse
	       * @throws Exception
	       */
	      protected void enterDataInAnalyse(HashMap<String, String> hmKey,DataSet dsOneAnalyse)throws Exception{

	    	  Logger.logInfo("DATAINTEGRATION", "Methid enterDataInAnalyse start...");

	    	  ActionBlock ab = new ActionBlock();
	    	  HashMap<String, String>  hmEnterDataItem=null;
	    	  //boolean bWaterLevelInAnalyseOk=false;
	    	  int iDataSet=1;
	    	  String keyid1s;
	    	  String paramlistids;
	    	  String paramlistversionids;
	    	  String variantids;
	    	  String ActionName;
	    	  String datasets;
	    	  String paramids;
	    	  String paramtypes;
	    	  String replicateids;
	    	  String entervalues;
	    	  String datatypes;
	    	  //StringBuffer sbDataForRequest=new StringBuffer();
	    	  DataSet dsAnalyseForRequest=new DataSet();
	    	  dsAnalyseForRequest.addColumn("keyid1",DataSet.STRING);
	    	  dsAnalyseForRequest.addColumn("paramlistid",DataSet.STRING);
	    	  dsAnalyseForRequest.addColumn("paramlistversionid",DataSet.STRING);
	    	  dsAnalyseForRequest.addColumn("variantid",DataSet.STRING);
	    	  dsAnalyseForRequest.addColumn("dataset",DataSet.STRING);

	    	  //GAP KILLING V3 SEPTEMBRER 2010 : WATER LEVEL NOT USED IN DATA INTEGRATION
	    	  //DataSet dsListOfParam=getParamInAnalyse(dsOneAnalyse);
	    	  /*
         //check if param WaterLevel is a param of Analyse
         HashMap<String, String> hmFilter=new HashMap<String, String>();
         hmFilter.put("paramid","Water level");
         DataSet dsCheckWaterLevel=dsListOfParam.getFilteredDataSet(hmFilter);
         if(dsCheckWaterLevel.getRowCount()>0){
            bWaterLevelInAnalyseOk=true;
         }*/

	    	  //Update EnterDataItem
	    	  for(int i=0;i<aIndexLineOK.size();i++){

	    		  String sTab[]=StringUtil.split((String)line.get(Integer.parseInt((String)aIndexLineOK.get(i))),file_separator);

	    		  /*sbDataForRequest.append("'").append(hmKey.get(aIndexLineOK.get(i))).append(",");
            sbDataForRequest.append(dsOneAnalyse.getValue(0,"paramlistid","")).append(",");
            sbDataForRequest.append(dsOneAnalyse.getValue(0,"paramlistversionid","")).append(",");
            sbDataForRequest.append(dsOneAnalyse.getValue(0,"variantid","")).append(",");
            sbDataForRequest.append("1").append("'");

            if(i!=(aIndexLineOK.size()-1)){
                sbDataForRequest.append(",");
            }*/
	    		  dsAnalyseForRequest.addRow();
	    		  dsAnalyseForRequest.setString(i,"keyid1",hmKey.get(aIndexLineOK.get(i)));
	    		  dsAnalyseForRequest.setString(i,"paramlistid",dsOneAnalyse.getValue(0,"paramlistid",""));
	    		  dsAnalyseForRequest.setString(i,"paramlistversionid",dsOneAnalyse.getValue(0,"paramlistversionid",""));
	    		  dsAnalyseForRequest.setString(i,"variantid",dsOneAnalyse.getValue(0,"variantid",""));
	    		  dsAnalyseForRequest.setString(i,"dataset","1");

	    		  for(int j=0;j<dsOneAnalyse.getRowCount();j++){
	    			  if(dsOneAnalyse.getInt(j,"indexinfile",0)>=sTab.length){
	    				  Logger.logError((new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
	    				  throw new SapphireException((new StringBuffer("File exception - ").append("File format not ok : line ").append(i)).toString());
	    			  }
	    			  if(!sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim().equalsIgnoreCase("")){

	    				  keyid1s=hmKey.get(aIndexLineOK.get(i));
	    				  paramlistids=dsOneAnalyse.getValue(j,"paramlistid","");
	    				  paramlistversionids=dsOneAnalyse.getValue(j,"paramlistversionid","");
	    				  variantids=dsOneAnalyse.getValue(j,"variantid","");
	    				  datasets=""+iDataSet;
	    				  paramids=dsOneAnalyse.getValue(j,"paramid","");
	    				  paramtypes=dsOneAnalyse.getValue(j,"paramtype","");
	    				  datatypes=dsOneAnalyse.getValue(j,"datatypes","");
	    				  replicateids="1";
	    				  //Logger.logInfo("********CUSTOM INFO  : "+String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)] )+"ttttttt");
	    				  //Logger.logInfo("********CUSTOM INFO  : "+String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)] ).replaceAll(",","\\."));
	    				  //Logger.logInfo("********CUSTOM INFO  : "+new BigDecimal( String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim() ).replaceAll(",","\\.") ));
	    				  //entervalues=sapphire.util.FormatUtil.getInstance( connectionInfo ).format( new BigDecimal( String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim() ).replaceAll(",","\\.") ));
	    				  entervalues=String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim() );

	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": sdcids : Sample" );
	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": keyid1s : "+keyid1s);
	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": paramlistids : "+paramlistids);
	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": paramlistversionids : "+paramlistversionids);
	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": variantids : "+variantids);
	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": datasets : "+datasets);
	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": paramids : "+paramids);
	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": paramtypes : "+paramtypes);
	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": datatypes : "+datatypes);
	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": replicateids : "+replicateids);
	    				  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": entervalues before Parse Number : "+entervalues);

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
	    							  entervalues = sapphire.util.FormatUtil.getInstance( connectionInfo ).format( new BigDecimal( String.valueOf( sValuetoparse ).replaceAll(",","\\.") ));

	    						  if(bComparatorFlag){
	    							  entervalues=sComparator+entervalues;
	    						  }

	    						  Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": entervalues after Parse Number : "+entervalues);
	    					  }
	    					  catch(Exception e){
	    						  Logger.logError("********CUSTOM ERROR : Exception while parsing number data "+entervalues);
	    						  throw new SapphireException((new StringBuffer("Error while parsing number data - ").append(entervalues)).toString());
	    					  }
	    				  }

	    				  //EnterDataItem
	    				  ActionName = (new StringBuffer("EnterParamValue").append(i).append("-").append(j)).toString();
	    				  hmEnterDataItem = new HashMap<String, String>();
	    				  hmEnterDataItem.put("sdcid","Sample");
	    				  hmEnterDataItem.put("keyid1",keyid1s);
	    				  hmEnterDataItem.put("paramlistid",paramlistids);
	    				  hmEnterDataItem.put("paramlistversionid",paramlistversionids);
	    				  hmEnterDataItem.put("variantid",variantids);
	    				  hmEnterDataItem.put("dataset",datasets);
	    				  hmEnterDataItem.put("paramid",paramids);
	    				  hmEnterDataItem.put("paramtype",paramtypes);
	    				  hmEnterDataItem.put("replicateid",replicateids);
	    				  hmEnterDataItem.put("enteredtext",entervalues);
	    				  ab.setAction(ActionName,"EnterDataItem","1",hmEnterDataItem);
	    				  Logger.logInfo("********CUSTOM INFO End "+ActionName);

	    				  /*
                    if(dsOneAnalyse.getValue(j,"paramid","").equalsIgnoreCase("Depth")&&bWaterLevelInAnalyseOk){
                        Logger.logInfo("********CUSTOM INFO : START Calcul value of param Water level");
                        BigDecimal bdValueWaterLevel=altitude.add(height).add(new BigDecimal( String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim() ).replaceAll(",","\\.")).negate());
                        Logger.logInfo("********CUSTOM INFO : altitude = "+altitude+"; height = "+height +"; depth = "+String.valueOf(sTab[dsOneAnalyse.getInt(j,"indexinfile",0)] ).replaceAll(",","\\.")+"; Water Level value = "+bdValueWaterLevel);

                        keyid1s=hmKey.get(aIndexLineOK.get(i));
                        paramlistids=dsOneAnalyse.getValue(j,"paramlistid","");
                        paramlistversionids=dsOneAnalyse.getValue(j,"paramlistversionid","");
                        variantids=dsOneAnalyse.getValue(j,"variantid","");
                        datasets=""+iDataSet;
                        paramids="Water level";
                        paramtypes=dsCheckWaterLevel.getValue(0,"paramtype","");
                        replicateids="1";
                        entervalues=sapphire.util.FormatUtil.getInstance( connectionInfo ).format( bdValueWaterLevel );


                        Logger.logInfo("********CUSTOM INFO input EnterDataItem Water i="+i+" j="+j+": sdcids : Sample" );
                        Logger.logInfo("********CUSTOM INFO input EnterDataItem Water i="+i+" j="+j+": keyid1s : "+keyid1s);
                        Logger.logInfo("********CUSTOM INFO input EnterDataItem Water i="+i+" j="+j+": paramlistids : "+paramlistids);
                        Logger.logInfo("********CUSTOM INFO input EnterDataItem Water i="+i+" j="+j+": paramlistversionids : "+paramlistversionids);
                        Logger.logInfo("********CUSTOM INFO input EnterDataItem Water i="+i+" j="+j+": variantids : "+variantids);
                        Logger.logInfo("********CUSTOM INFO input EnterDataItem Water i="+i+" j="+j+": datasets : "+datasets);
                        Logger.logInfo("********CUSTOM INFO input EnterDataItem Water i="+i+" j="+j+": paramids : "+paramids);
                        Logger.logInfo("********CUSTOM INFO input EnterDataItem Water i="+i+" j="+j+": paramtypes : "+paramtypes);
                        Logger.logInfo("********CUSTOM INFO input EnterDataItem Water i="+i+" j="+j+": replicateids : "+replicateids);
                        Logger.logInfo("********CUSTOM INFO input EnterDataItem Water i="+i+" j="+j+": entervalues : "+entervalues);

                        //EnterDataItem
                        ActionName="EnterParamValueWater"+i+j;
                        hmEnterDataItem = new HashMap<String, String>();
                        hmEnterDataItem.put("sdcid","Sample");
                        hmEnterDataItem.put("keyid1",keyid1s);
                        hmEnterDataItem.put("paramlistid",paramlistids);
                        hmEnterDataItem.put("paramlistversionid",paramlistversionids);
                        hmEnterDataItem.put("variantid",variantids);
                        hmEnterDataItem.put("dataset",datasets);
                        hmEnterDataItem.put("paramid",paramids);
                        hmEnterDataItem.put("paramtype",paramtypes);
                        hmEnterDataItem.put("replicateid",replicateids);
                        hmEnterDataItem.put("enteredtext",entervalues);
                        ab.setAction(ActionName,"EnterDataItem","1",hmEnterDataItem);
                        Logger.logInfo("********CUSTOM INFO End "+ActionName);
                    }*/
	    			  }
	    		  }
	    	  }
	    	  if(ab.getActionCount()>0){
	    		  Logger.logInfo("********CUSTOM INFO START process All EnterDataItem ");
	    		  ap.processActionBlock(ab);
	    	  }

	    	  //START TP 13/06/2012 Fix ticket FR2747: allow to execute the calcule rule with execSQL
	    	  executeSQLResults(dsAnalyseForRequest);
	    	  //END TP 13/06/2012 Fix ticket FR2747: allow to execute the calcule rule with execSQL
	    	  //deleteEmptyParam(sbDataForRequest);
	    	  deleteEmptyParam(dsAnalyseForRequest);


	    	  Logger.logInfo("DATAINTEGRATION", "Methid enterDataInAnalyse end.");

	      }



	      /**
	       * getParamInAnalyse: return a DataSet with all param in Analyse
	       * @param dsAnalyse : analyse info
	       * @return
	       * @throws Exception
	       */protected DataSet getParamInAnalyse(DataSet dsAnalyse) throws Exception{
	    	   Logger.logInfo("----------------- ACTION DataIntegration : METHOD getParamInAnalyse START ----------------");

	    	   StringBuilder sql=new StringBuilder();
	    	   sql.append("select distinct paramid, paramtype from sdidataitem ");
	    	   sql.append("where sdidataitem.sdcid='Sample' ");
	    	   sql.append("and sdidataitem.keyid1='").append(dsAnalyse.getValue(0,"keyid1","")).append("' ");
	    	   sql.append("and sdidataitem.paramlistid='").append(dsAnalyse.getValue(0,"paramlistid","")).append("' ");
	    	   sql.append("and sdidataitem.paramlistversionid='").append(dsAnalyse.getValue(0,"paramlistversionid","")).append("' ");
	    	   sql.append("and sdidataitem.variantid='").append(dsAnalyse.getValue(0,"variantid","")).append("' ");
	    	   sql.append("and sdidataitem.dataset='").append(dsAnalyse.getValue(0,"dataset","")).append("' ");

	    	   DataSet dsListParamInfo=qp.getSqlDataSet(sql.toString());

	    	   Logger.logInfo("----------------- ACTION DataIntegration : METHOD getParamInAnalyse END ----------------");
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
	        	DataSet dsKey=new DataSet();
	        	dsKey.addColumn("sampleid",DataSet.STRING);
	        	dsAnalyse.sort("keyid1");
	        	ArrayList alSample=dsAnalyse.getGroupedDataSets("keyid1");
	        	int iRow=0;
	        	for(int i=0;i<alSample.size();i++){
	        		DataSet dsOneKeyid1=(DataSet) alSample.get(i);
	        		if(dsOneKeyid1.getRowCount()>0){
	        			iRow=dsKey.addRow();
	        			dsKey.setString(iRow,"sampleid",dsOneKeyid1.getValue(0,"keyid1",""));
	        		}
	        	}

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
	         */protected void deleteEmptyParam(DataSet dsAnalyseForRequest) throws Exception{
	        	 Logger.logInfo("----------------- ACTION DataIntegration : METHOD deleteEmptyParam START ----------------");
	        	 Logger.logInfo("----------------- ACTION DataIntegration : sbDataForRequest = "+dsAnalyseForRequest.getRowCount());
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
	        			 Logger.logInfo("----------------- ACTION DataIntegration : START DeleteDataItem , ");
	        			 HashMap<String, String>  hmDeleteParam = new HashMap<String, String>();
	        			 hmDeleteParam.put("sdcid","Sample");
	        			 hmDeleteParam.put("keyid1",dsEmptyParam.getValue(i,"keyid1",""));
	        			 hmDeleteParam.put("paramlistid",dsEmptyParam.getValue(i,"paramlistid",""));
	        			 hmDeleteParam.put("paramlistversionid",dsEmptyParam.getValue(i,"paramlistversionid",""));
	        			 hmDeleteParam.put("variantid",dsEmptyParam.getValue(i,"variantid",""));
	        			 hmDeleteParam.put("dataset",dsEmptyParam.getValue(i,"dataset",""));
	        			 hmDeleteParam.put("paramid",dsEmptyParam.getValue(i,"paramid",""));
	        			 hmDeleteParam.put("paramtype",dsEmptyParam.getValue(i,"paramtype",""));
	        			 hmDeleteParam.put("replicateid",dsEmptyParam.getValue(i,"replicateid",""));

	        			 DeleteParam.setAction("DeleteParameter"+i,"DeleteDataItem","1",hmDeleteParam);

	        			 Logger.logInfo("----------------- ACTION DataIntegration : END DeleteDataItem , ");

	        		 }
	        		 if(DeleteParam.getActionCount()>0){
	        			 ap.processActionBlock(DeleteParam);
	        		 }
	        		 /*if(dsEmptyParam.getRowCount()>0){
                int MaxParameterInAction=50;
                int tmp=dsEmptyParam.getRowCount()/MaxParameterInAction;
                int start=0;
                int end=MaxParameterInAction;
                for(int i=0;i<tmp;i++){
                    Logger.logInfo("----------------- ACTION DataIntegration : START DeleteDataItem , start row="+start+" and end row="+end);
                    HashMap<String, String>  hmDeleteParam = new HashMap<String, String>();
                    hmDeleteParam.put("sdcid","Sample");
                    hmDeleteParam.put("keyid1",dsEmptyParam.getColumnValues("keyid1",start,end,";"));
                    hmDeleteParam.put("paramlistid",dsEmptyParam.getColumnValues("paramlistid",start,end,";"));
                    hmDeleteParam.put("paramlistversionid",dsEmptyParam.getColumnValues("paramlistversionid",start,end,";"));
                    hmDeleteParam.put("variantid",dsEmptyParam.getColumnValues("variantid",start,end,";"));
                    hmDeleteParam.put("dataset",dsEmptyParam.getColumnValues("dataset",start,end,";"));
                    hmDeleteParam.put("paramid",dsEmptyParam.getColumnValues("paramid",start,end,";"));
                    hmDeleteParam.put("paramtype",dsEmptyParam.getColumnValues("paramtype",start,end,";"));
                    hmDeleteParam.put("replicateid",dsEmptyParam.getColumnValues("replicateid",start,end,";"));
                    hmDeleteParam.put("propsmatch","Y");
                    ActionBlock DeleteParam = new ActionBlock();
                    DeleteParam.setAction("DeleteParameter","DeleteDataItem","1",hmDeleteParam);
                    ap.processActionBlock(DeleteParam);
                    Logger.logInfo("----------------- ACTION DataIntegration : END DeleteDataItem , start row="+start+" and end row="+end);
                    start=start+MaxParameterInAction;
                    end=end+MaxParameterInAction;
                }
                if(MaxParameterInAction*tmp<dsEmptyParam.getRowCount()){
                    start=MaxParameterInAction*tmp;
                    end=dsEmptyParam.getRowCount();
                    Logger.logInfo("----------------- ACTION DataIntegration : START DeleteDataItem , start row="+start+" and end row="+end);
                    HashMap<String, String>  hmDeleteParam = new HashMap<String, String>();
                    hmDeleteParam.put("sdcid","Sample");
                    hmDeleteParam.put("keyid1",dsEmptyParam.getColumnValues("keyid1",start,end,";"));
                    hmDeleteParam.put("paramlistid",dsEmptyParam.getColumnValues("paramlistid",start,end,";"));
                    hmDeleteParam.put("paramlistversionid",dsEmptyParam.getColumnValues("paramlistversionid",start,end,";"));
                    hmDeleteParam.put("variantid",dsEmptyParam.getColumnValues("variantid",start,end,";"));
                    hmDeleteParam.put("dataset",dsEmptyParam.getColumnValues("dataset",start,end,";"));
                    hmDeleteParam.put("paramid",dsEmptyParam.getColumnValues("paramid",start,end,";"));
                    hmDeleteParam.put("paramtype",dsEmptyParam.getColumnValues("paramtype",start,end,";"));
                    hmDeleteParam.put("replicateid",dsEmptyParam.getColumnValues("replicateid",start,end,";"));
                    hmDeleteParam.put("propsmatch","Y");
                    ActionBlock DeleteParam = new ActionBlock();
                    DeleteParam.setAction("DeleteParameter","DeleteDataItem","1",hmDeleteParam);
                    ap.processActionBlock(DeleteParam);
                    Logger.logInfo("----------------- ACTION DataIntegration : END DeleteDataItem , start row="+start+" and end row="+end);
                }
            }*/


	        	 }
	        	 Logger.logInfo("----------------- ACTION DataIntegration : METHOD deleteEmptyParam END ----------------");
	         }


	         /**
	          * getDataSetQuery : used to create a complex request
	          * @param dsParameter
	          * @param sbSelectClause
	          * @param sbFromClause
	          * @param sbWhereClause
	          * @return DataSet
	          */private DataSet getDataSetQuery(DataSet dsParameter,StringBuffer sbSelectClause,StringBuffer sbFromClause,StringBuffer sbWhereClause ){
	        	  Logger.logInfo("******CUSTOM INFO: method getDataSetQuery START **********");
	        	  DataSet dsReturn = new DataSet();
	        	  DataSet dsReturnTmp = new DataSet();
	        	  StringBuffer sbSQL=new StringBuffer("");
	        	  StringBuffer sbSdidataInfo=new StringBuffer("");
	        	  int MaxParameterInRequest=50;

	        	  if(dsParameter.getRowCount()>0){

	        		  int nbCombination=dsParameter.getRowCount();
	        		  int tmp=dsParameter.getRowCount()/MaxParameterInRequest;

	        		  Logger.logInfo("******CUSTOM INFO: getDataSetQuery nbCombination = "+nbCombination+" and tmp = "+tmp );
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
	        				  sbSdidataInfo.append( " keyid1='").append(dsParameter.getValue(j,"keyid1","")).append("' AND ");
	        				  sbSdidataInfo.append( " paramlistid='").append(dsParameter.getValue(j,"paramlistid","")).append("' AND ");
	        				  sbSdidataInfo.append( " paramlistversionid='").append(dsParameter.getValue(j,"paramlistversionid","")).append("' AND ");
	        				  sbSdidataInfo.append( " variantid='").append(dsParameter.getValue(j,"variantid","")).append("' AND ");
	        				  sbSdidataInfo.append( " dataset='").append(dsParameter.getValue(j,"dataset","")).append("'");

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
	        			  Logger.logInfo("******CUSTOM INFO: getDataSetQuery dsReturnTmp (loop) "+dsReturnTmp.getRowCount());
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
	        			  dsReturnTmp=super.getQueryProcessor().getSqlDataSet(sbSQL.toString());
	        			  Logger.logInfo("******CUSTOM INFO: getDataSetQuery dsReturnTmp (last) "+dsReturnTmp.getRowCount());
	        			  dsReturnTmp.showData();
	        			  for(int k=0;k<dsReturnTmp.getRowCount();k++){
	        				  dsReturn.copyRow(dsReturnTmp,k,1);
	        			  }
	        		  }
	        		  Logger.logInfo("******CUSTOM INFO: getDataSetQuery dsReturn "+dsReturn.getRowCount());
	        		  dsReturn.showData();
	        	  }
	        	  Logger.logInfo("******CUSTOM INFO: method getDataSetQuery END **********");
	        	  return dsReturn;

	          }

	          /**
	           * addAttachmentEvent:  Add Attachment to Event if import method = Interactive integration and not a background process.
	           * @param sUploadFile
	           * @param sEventid
	           * @param sOriginFileName
	           * @throws Exception
	           */ protected void addAttachmentEvent(String sUploadFile,String sEventid,String sOriginFileName) throws Exception{
	        	   Logger.logInfo("----------------- ACTION DataIntegration : METHOD addAttachmentEvent START ----------------");
	        	   ActionBlock ab = new ActionBlock();
	        	   String an = "AddAttachment";
	        	   ab.setAction(an, "AddSDIAttachment", "1");
	        	   ab.setActionProperty(an, "sdcid", "Event");
	        	   ab.setActionProperty(an, "keyid1", sEventid);
	        	   ab.setActionProperty(an, "filename", sUploadFile);
	        	   ab.setActionProperty(an, "type", "R");
	        	   ab.setActionProperty(an, "description", "All Data");
	        	   /*if(sOriginFileName.length()>80){
            ab.setActionProperty(an, "description",sOriginFileName.substring(sUploadFile.length()-80,sUploadFile.length()));
        }else{
            ab.setActionProperty(an, "description", sOriginFileName);
        }*/
	        	   ap.processActionBlock(ab);

	        	   Logger.logInfo("----------------- ACTION DataIntegration : METHOD addAttachmentEvent END ----------------");

	           }

	           /**
	            * addAttachmentEvent :  attach split file to new Event (before background process)
	            * @param dsNewFileEventInfo
	            * @throws Exception
	            */protected void addAttachmentEvent(DataSet dsNewFileEventInfo) throws Exception{
	            	Logger.logInfo("----------------- ACTION DataIntegration : METHOD addAttachmentEvent dsNewFileEventInfo START ----------------");
	            	for(int i=0;i<dsNewFileEventInfo.getRowCount();i++){
	            		ActionBlock ab = new ActionBlock();
	            		String an = "AddAttachment";
	            		ab.setAction(an, "AddSDIAttachment", "1");
	            		ab.setActionProperty(an, "sdcid", "Event");
	            		ab.setActionProperty(an, "keyid1", dsNewFileEventInfo.getValue(i,"eventid",""));
	            		ab.setActionProperty(an, "filename", dsNewFileEventInfo.getValue(i,"filename",""));
	            		ab.setActionProperty(an, "type", "R");
	            		ab.setActionProperty(an, "description", "All Data");

	            		/*if(dsNewFileEventInfo.getValue(i,"filetitle","").length()>80){
                ab.setActionProperty(an, "description",dsNewFileEventInfo.getValue(i,"filetitle","").substring(dsNewFileEventInfo.getValue(i,"filetitle","").length()-80,dsNewFileEventInfo.getValue(i,"filetitle","").length()));
            }else{
                ab.setActionProperty(an, "description", dsNewFileEventInfo.getValue(i,"filetitle",""));
            }*/
	            		ap.processActionBlock(ab);
	            	}

	            	Logger.logInfo("----------------- ACTION DataIntegration : METHOD addAttachmentEvent dsNewFileEventInfo END ----------------");

	            }


	            /**
	             * sendBulletin: use in background process to prevent if succes or error during DataIntegration
	             * @param sEventid
	             * @param sUploadFile
	             * @param sCurrentuser
	             * @param bSuccessError
	             * @param sException
	             * @throws Exception
	             */protected void sendBulletin(String sEventid,String sUploadFile,String sCurrentuser,boolean bSuccessError,String sException,String sSplitDateFile) throws Exception{
	            	 Logger.logInfo("----------------- ACTION DataIntegration : METHOD sendBulletin START ----------------");
	            	 //sCurrentuser is not empty on background process.
	            	 if(!sCurrentuser.equals("")||!sUserDataImport.equals("")){
	            		 ActionBlock ab = new ActionBlock();
	            		 String an = "SendBulletin";
	            		 ab.setAction(an, "SendBulletin", "1");

	            		 if(!sCurrentuser.equals("")){
	            			 ab.setActionProperty(an, "source", sCurrentuser);
	            			 ab.setActionProperty(an, "user", sCurrentuser);
	            		 }else{
	            			 ab.setActionProperty(an, "source", sUserDataImport);
	            			 ab.setActionProperty(an, "user", sUserDataImport);
	            		 }
	            		 if(bSuccessError){
	            			 if(sSplitDateFile.equals("")){
	            				 ab.setActionProperty(an, "description", (new StringBuffer("Success: import on the event \"").append(sEventid).append("\".")).toString());
	            			 }else{
	            				 ab.setActionProperty(an, "description", (new StringBuffer("Success: import on the event \"").append(sEventid).append("\" for ").append(sSplitDateFile).append(".")).toString());
	            			 }
	            			 ab.setActionProperty(an, "body", (new StringBuffer("<font color=green>The file \"").append(sUploadFile).append("\" has been sucessfully imported on the event \"").append(sEventid).append("\".")).toString());
	            			 ab.setActionProperty(an, "priority", "N");
	            			 ap.processActionBlock(ab);
	            		 }else{
	            			 //String errmsg=(new StringBuffer("<font color=red>The file \"").append(sUploadFile).append("\" has not been sucessfully imported on the event \"").append(sEventid).append("\".</font>	").append(sException)).toString();
	            			 String errmsg=(new StringBuffer("<font color=red>The file \"").append(sUploadFile).append("\" has not been sucessfully imported on the event \"").append(sEventid).append("\". ").append(sException)).toString();
	            			 if(sSplitDateFile.equals("")){
	            				 ab.setActionProperty(an, "description", (new StringBuffer("Error: import on the event \"").append(sEventid).append("\".")).toString());
	            			 }else{
	            				 ab.setActionProperty(an, "description", (new StringBuffer("Error: import on the event \"").append(sEventid).append("\" for ").append(sSplitDateFile).append(".")).toString());
	            			 }
	            			 //ab.setActionProperty(an, "description", (new StringBuffer("Error: import on the event \"").append(sEventid).append("\".")).toString());
	            			 ab.setActionProperty(an, "body", errmsg);
	            			 ab.setActionProperty(an, "priority", "Y");
	            			 ap.processActionBlock(ab,true);
	            		 }


	            	 }
	            	 Logger.logInfo("----------------- ACTION DataIntegration : METHOD sendBulletin END ----------------");

	             }

	             /**
	              * screateHTMLOut :  create HTML code on split file
	              * @param dsNewFileEventInfo
	              * @return
	              * @throws Exception
	              */
	             protected StringBuilder screateHTMLOut(DataSet dsNewFileEventInfo,String sOrganizationPath) throws Exception{
	            	 Logger.logInfo("----------------- ACTION DataIntegration : METHOD screateHTMLOut START ----------------");
	            	 StringBuilder sHTML=new StringBuilder();

	            	 sHTML.append("<table width=\"100%\">");
	            	 sHTML.append("<tr><td><center><font size=4 color=green><b>IMPORT : Add in background process Successful.</font></b></center></td></tr>");
	            	 //sHTML.append("<tr><td><center>&nbsp;</center></td></tr>");
	            	 sHTML.append("</table>");

	            	 Logger.logInfo("CUSTOM INFO : ********************END PAGE TITTE**************************");
	            	 Logger.logInfo("CUSTOM INFO : ********************START FOLDER INFO**************************");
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
	            	 Logger.logInfo("CUSTOM INFO : ********************END FOLDER INFO**************************");

	            	 Logger.logInfo("CUSTOM INFO : ********************START TABLE DATA**************************");
	            	 sHTML.append("<hr><center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" >");


	            	 Logger.logInfo("CUSTOM INFO : ********************START TABLE TITLE COLUMN**************************");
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
	            	 Logger.logInfo("CUSTOM INFO : HTML OUT ");
	            	 Logger.logInfo(sHTML.toString());
	            	 Logger.logInfo("DATAINTEGRATION", "ACTION DataIntegration : METHOD screateHTMLOut END");
	            	 return sHTML;
	             }


	             private StringBuilder buildHTMLOutput(DataSet dsNewFileEventInfo) throws Exception{
	            	 Logger.logInfo("----------------- ACTION DataIntegration : METHOD screateHTMLOut START ----------------");
	            	 StringBuilder sHTML=new StringBuilder();

	            	 sHTML.append("<center><table border=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" >");

	            	 sHTML.append("<tr>");

	            	 sHTML.append("<th>");
	            	 sHTML.append("Date");
	            	 sHTML.append("</th>");

	            	 sHTML.append("<th>");
	            	 sHTML.append("Event ID");
	            	 sHTML.append("</th>");

	            	 sHTML.append("<th>");
	            	 sHTML.append("FileName");
	            	 sHTML.append("</th>");

	            	 sHTML.append("<th>");
	            	 sHTML.append("Due Date");
	            	 sHTML.append("</th>");

	            	 sHTML.append("</tr>");

	            	 for(int i=0;i<dsNewFileEventInfo.getRowCount();i++){

	            		 sHTML.append("<tr>");
	            		 //Date
	            		 sHTML.append("<td valign=MIDDLE align=MIDDLE><b>");
	            		 sHTML.append(dsNewFileEventInfo.getValue(i, "filedate", ""));
	            		 sHTML.append("</b></td>");
	            		 //Event
	            		 sHTML.append("<td valign=MIDDLE align=MIDDLE><b>");
	            		 sHTML.append(dsNewFileEventInfo.getValue(i, "eventid", ""));
	            		 sHTML.append("</b></td>");
	            		 //File Name
	            		 sHTML.append("<td valign=MIDDLE align=MIDDLE><b>");
	            		 sHTML.append(dsNewFileEventInfo.getValue(i, "filetitle", ""));
	            		 sHTML.append("</b></td>");
	            		 //Due Date
	            		 sHTML.append("<td valign=MIDDLE align=MIDDLE><b>");
	            		 sHTML.append(dsNewFileEventInfo.getValue(i, "final_duedate", ""));
	            		 sHTML.append("</b></td>");

	            		 sHTML.append("</tr>");
	            	 }

	            	 sHTML.append("</table></center>");
	            	 return sHTML;
	             }


	             /*------------------ Add by Marc Couture 06/20/2011 ---------------------*/
	             private Calendar transformDate(Date d) throws Exception{

	            	 Logger.logInfo("----------- TransformDate START -------------");

	            	 Logger.logInfo("Date d = " + d);

	            	 DataSet dsDate = new DataSet(connectionInfo);
	            	 dsDate.addColumn("dt_to_update", DataSet.DATE);
	            	 dsDate.addRow();

	            	 dsDate.setDate(0, "dt_to_update", new Timestamp(d.getTime()) );

	            	 Logger.logInfo("", "dsDate = " + dsDate.getValue(0, "dt_to_update"));
	            	 Logger.logInfo("----------- TransformDate END -------------");
	            	 return dsDate.getCalendar(0, "dt_to_update");


	             }
	             /*------------------ End of add -----------------------------------------*/
}
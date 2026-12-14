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

import com.vividsolutions.jts.geom.Coordinate;
import com.vividsolutions.jts.simplify.DouglasPeuckerLineSimplifier;

/**
 * <B>Description:</B> Create HTML code for right iFrame and Import Data into Event's Sample Analyses
 *
 *
 *
 * @author Frédéric RABER
 * <BR>SPLIMS LabVantage
 * @version  TeleSurveillance.java
 * <BR> Creation: 2010/03/25
 * <BR> Modification:
 */
public class TeleSurveillance extends BaseAction{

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

    public void processAction(PropertyList props) throws SapphireException{

        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance START ----------------");

        DataSet dsNewFileInfoCopy = null;

        try {
          Logger.logInfo("TeleSurveillance","**********CUSTOM INFO : START Douglas-Peucker Algorithm.");
          ap = this.getActionProcessor();
          qp = this.getQueryProcessor();

          //get input parameter
          String keyid1=props.getProperty("post_keyid1");
          String paramlistid=props.getProperty("post_paramlistid");
          String paramlistversionid=props.getProperty("post_paramlistversionid");
          String variantid=props.getProperty("post_variantid");
          String dataset=props.getProperty("post_dataset");
          String paramid=props.getProperty("post_paramid");
          String paramtype=props.getProperty("post_paramtype");
          String paraminfile=props.getProperty("post_paraminfile");
          double epsilon=Double.parseDouble(props.getProperty("post_epsilon").toString().replaceAll(",","\\."));
          String uploadfile=props.getProperty("post_uploadfile");
          String date_format=props.getProperty("post_date_format");
          String hour_format=props.getProperty("post_hour_format");
          //String decimal_separator=props.getProperty("post_decimal_separator");
          String csvfile_separator=props.getProperty("post_csvfile_separator");
          if(csvfile_separator.equals("comma")){
        	  file_separator=",";
          }
          else if(csvfile_separator.equals("semicolon")){
        	  file_separator=";";
          }

          int lineselect=Integer.parseInt((String)props.getProperty("post_lineselect"));
          String flagimport=props.getProperty("post_import");
          String samplepointid=props.getProperty("post_samplepointid");
          String eventid=props.getProperty("post_eventid");
          String sPathOrganization=props.getProperty("post_pathorganization","");
  		  Logger.logInfo("TeleSurveillance","**********CUSTOM INFO : eventid "+eventid);
  		  Logger.logInfo("TeleSurveillance","**********CUSTOM INFO : sPathOrganization "+sPathOrganization);
          String sOriginFileName="";
          sOriginFileName=getFileName(uploadfile);

          createDataSet(keyid1,paramlistid,paramlistversionid,variantid,dataset,paramid,paramtype,paraminfile);
          if(!flagimport.equalsIgnoreCase("N")){
        	  DataSet dsNewFileInfo=moveFile(uploadfile,eventid,sOriginFileName,sPathOrganization);
        	  dsNewFileInfoCopy = dsNewFileInfo;
        	  uploadfile=dsNewFileInfo.getValue(0,"uploadfile", "");
        	  sOriginFileName=dsNewFileInfo.getValue(0,"newfilename", "");
          }
          getFileInfo(uploadfile);

          addIndexParamInFile();

          Coordinate[] coordDPLS=executeDouglasPeucker(lineselect, epsilon,date_format);

          StringBuilder sHTML_out=new StringBuilder();
          if(flagimport.equalsIgnoreCase("N")){
        	  sHTML_out=createHTMLPage(lineselect);
          }
          else{
        	  dsSampleDate_toUpdate=new DataSet();
          	  dsSampleDate_toUpdate.addColumn("sampleid",DataSet.STRING);
          	  dsSampleDate_toUpdate.addColumn("newdate",DataSet.DATE);
          	  /*------------------ Add by Marc Couture 06/20/2011 ---------------------*/
          	  dsSampleDate_toUpdate.addColumn("date",DataSet.DATE);
          	  dsSampleDate_toUpdate.addColumn("hour",DataSet.STRING);
          	  /*------------------ End of add -----------------------------------------*/
        	  getInfoToCalculateWaterLevel(samplepointid);
        	  sHTML_out=importData2(lineselect,date_format,hour_format);
        	  addAttachmentEvent(uploadfile,eventid,sOriginFileName);
        	  sendBulletin(props, dsNewFileInfoCopy, null, null);
        	  /*}
        	  else{
        		  Logger.logError(new StringBuilder("Error: no Reference Elevation or no Point Mark link to the Sample Point. Please add info \"Altitude\" and \"Mark Height\" ").toString());
                  throw new SapphireException(new StringBuilder("Error: no Reference Elevation or no Point Mark link to the Sample Point. Please add info \"Altitude\" and \"Mark Height\" ").toString());
        	  }*/
          }
          Logger.logInfo("TeleSurveillance",new StringBuffer("****CUSTOM INFO: sHTML_out.toString() : ").append(sHTML_out.toString()).toString());
          props.setProperty("out_html", sHTML_out.toString());
          Logger.logInfo("TeleSurveillance",new StringBuffer("****CUSTOM INFO: props.getProperty(\"out_html\") : ").append(props.getProperty("out_html")).toString());
          Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance END ----------------");
        }

        catch (NumberFormatException nf_e) {
    	  Logger.logError("TELESURVEILLANCE ERROR",(new StringBuilder("NumberFormatException - ").append(nf_e.getMessage())).toString());
    	  sendBulletin(props, dsNewFileInfoCopy, "NumberFormatException - ", nf_e);
          throw new SapphireException((new StringBuffer("NumberFormatException - ").append(nf_e.getMessage())).toString());
        }
        catch (IOException io_e) {
          Logger.logError("TELESURVEILLANCE ERROR",(new StringBuilder("IOException - ").append(io_e.getMessage())).toString());
    	  sendBulletin(props, dsNewFileInfoCopy, "IOException - ", io_e);
          throw new SapphireException((new StringBuffer("IOException - ").append(io_e.getMessage())).toString());
        }
        catch (SapphireException sapph_e){
        	Logger.logError("TELESURVEILLANCE ERROR",(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
      	  	sendBulletin(props, dsNewFileInfoCopy, "SapphireException - ", sapph_e);
            throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
        }catch (Exception e){
        	Logger.logError("TELESURVEILLANCE ERROR",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
            sendBulletin(props, dsNewFileInfoCopy, "Exception - ", e);
            throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
        }
        finally{
          if (buffer!=null){
            try{
              buffer.close();
            }catch(IOException ioefinally){
            	Logger.logError("TELESURVEILLANCE ERROR",(new StringBuilder("IOException - ").append(ioefinally.getMessage())).toString());
            	sendBulletin(props, dsNewFileInfoCopy, "IOException - ", ioefinally);
                throw new SapphireException((new StringBuffer("IOException - ").append(ioefinally.getMessage())).toString());
            }
          }
        }
    }

    protected String getFileName(String sUploadfilepath) throws Exception{
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD getFileName START ----------------");

        String []sTabTmp=StringUtil.split(sUploadfilepath,File.separator);
        String sFileName=sTabTmp[sTabTmp.length-1];
        Logger.logInfo("TeleSurveillance","***CUSTOM INFO :  sFileName = "+sFileName);
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD getFileName END ----------------");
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
    protected DataSet moveFile(String uploadfile,String eventid,String sOriginFileName,String sPathOrganization)throws Exception{
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD moveFile START ----------------");

        //Check Organization Path
        if(sPathOrganization.length()==0){
            setError("No All Data directory defined.");
            Logger.logError((new StringBuffer("All Data directory is not defined.")).toString());
            throw new SapphireException((new StringBuffer("All Data directory is not defined.")).toString());
        }
        if(sPathOrganization.substring(sPathOrganization.length()-1,sPathOrganization.length()).equals(File.separator)||
            sPathOrganization.substring(sPathOrganization.length()-1,sPathOrganization.length()).equals("/")){
            Logger.logInfo("TeleSurveillance","********CUSTOM INFO : error path file separtor at the end");
            sPathOrganization=sPathOrganization.substring(0,sPathOrganization.length()-1);
        }
        //Update FileTittle
        //Remove [userid]_TIMESTAMP
        String []STabtmp=StringUtil.split(sOriginFileName.substring(0,sOriginFileName.lastIndexOf(".")),"_");
        Logger.logInfo("TeleSurveillance","********CUSTOM INFO : STabtmp "+STabtmp.length);
        StringBuffer newFileTitle=new StringBuffer("");
        if(STabtmp.length>2){
            for(int i=2;i<STabtmp.length;i++){
                if(i>2&&!(i>=STabtmp.length)) newFileTitle.append("_");
                newFileTitle.append(STabtmp[i]);
                Logger.logInfo("TeleSurveillance","********CUSTOM INFO : STabtmp "+i +" sbTmp"+newFileTitle.toString());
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
        Logger.logInfo("TeleSurveillance","********CUSTOM INFO : dsNewFileInfo");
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

        	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD moveFile END ----------------");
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



    protected void createDataSet(String keyid1,String paramlistid,String paramlistversionid,String variantid,String dataset,String paramid,String paramtype,String paraminfile)throws Exception{
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD createDataSet START ----------------");
        String []tkeyid1=StringUtil.split((String)keyid1,";");
        String []tparamlistid=StringUtil.split((String)paramlistid,";");
        String []tparamlistversionid=StringUtil.split((String)paramlistversionid,";");
        String []tvariantid=StringUtil.split((String)variantid,";");
        String []tdataset=StringUtil.split((String)dataset,";");
        String []tparamid=StringUtil.split((String)paramid,";");
        String []tparamtype=StringUtil.split((String)paramtype,";");
        String []tparaminfile=StringUtil.split((String)paraminfile,";");
        Logger.logInfo("TeleSurveillance","---keyid1--- "+keyid1);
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
            if(tparaminfile[i].trim().equals("")){
                tparaminfile[i]=null;
            }
            dsAnalysesInfos.setString(i,"paraminfile",tparaminfile[i]);

            dsAnalysesInfos.setString(i,"indexinfile",null);
        }
        Logger.logInfo("TeleSurveillance","********CUSTOM SPLIMS INFO: input dataset dsAnalysesInfos:"+dsAnalysesInfos.getRowCount());
        dsAnalysesInfos.showData();
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD createDataSet END ----------------");
    }


    protected void getFileInfo(String uploadfile) throws Exception{
      Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD getFileInfo START ----------------");
      FileReader file = new FileReader(uploadfile);
      buffer = new BufferedReader(file);
      line = new ArrayList<String>();
      String sLine="";
      while ((sLine = buffer.readLine()) != null) {
        Logger.logInfo("TeleSurveillance","**********CUSTOM SPLIMS INFO : "+sLine);
        line.add(sLine);
      }
      buffer.close();
      Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD getFileInfo START ----------------");
    }

    protected void addIndexParamInFile()throws Exception{
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD addIndexParamInFile START ----------------");
        String sTab0[]=StringUtil.split((String)line.get(0),file_separator);
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance tab0 ");
        for(int i=0;i<sTab0.length;i++){
            for(int j=0;j<dsAnalysesInfos.getRowCount();j++){
                if(dsAnalysesInfos.getValue(j,"paraminfile","").equals(sTab0[i].trim())){

                	dsAnalysesInfos.setNumber(j,"indexinfile",i);
                }
            }
        }
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD addIndexParamInFile END ----------------");

    }

    protected Coordinate[] executeDouglasPeucker(int lineselect, double epsilon, String sDateFormat)throws Exception{
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD executeDougmasPeuckler START ----------------");
        int indexselected=dsAnalysesInfos.getInt(lineselect,"indexinfile",0);
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : indexselected "+indexselected+" lineselect "+lineselect);
        //get size of Coordinate to pass to function DouglasPeuckerLineSimplifier
        int CoordTabSize=0;
        for(int i=1;i<line.size();i++){
            String sTabTmp[]=StringUtil.split((String)line.get(i),file_separator);
            if(!sTabTmp[indexselected].trim().equalsIgnoreCase("")){
                CoordTabSize++;
            }

        }

        Logger.logInfo("TeleSurveillance","******** CUSTOM SPLIMS START CREATE TAB COORDINATE ******************");
        Coordinate [] coord=new Coordinate[CoordTabSize];
        int num=0;
        for(int i=1;i<line.size();i++){
            String sTabTmp[]=StringUtil.split((String)line.get(i),file_separator);
            if(!sTabTmp[indexselected].trim().equalsIgnoreCase("")){
                double y =Double.parseDouble(sTabTmp[indexselected].trim().toString().replaceAll(",","\\."));
                double x= Double.parseDouble(String.valueOf( i ) );
                coord[num]=new Coordinate(x,y);
                Logger.logInfo("TeleSurveillance","******** CUSTOM SPLIMS COORDINATE coord["+num+"] "+coord[num].toString()+"******************");
                num++;
            }
        }
        Logger.logInfo("TeleSurveillance","******** CUSTOM SPLIMS END CREATE TAB COORDINATE ******************");
        Logger.logInfo("TeleSurveillance","******** CUSTOM SPLIMS START DouglasPeuckerLineSimplifier ******************");
        DouglasPeuckerLineSimplifier dpls=new DouglasPeuckerLineSimplifier(coord);
        Coordinate [] coordDPLS=dpls.simplify(coord,epsilon);
        Logger.logInfo("TeleSurveillance","******** CUSTOM SPLIMS COORDINATE AFTER ********************");
        ArrayList<String> aldouglasValue=new ArrayList<String>();
        for(int i=0;i<coordDPLS.length;i++){
            Logger.logInfo(coordDPLS[i].toString());
            int indexok=(int)coordDPLS[i].x;
            aldouglasValue.add(""+indexok);
        }

        atLeastOneResultPerDay(indexselected,aldouglasValue,sDateFormat);
        Logger.logInfo("TeleSurveillance","******** CUSTOM SPLIMS END DouglasPeuckerLineSimplifier Before (line OK : "+aldouglasValue.toString()+")******************");
        //Logger.logInfo("******** CUSTOM SPLIMS END DouglasPeuckerLineSimplifier (line OK : "+aIndexLineOK.toString()+")******************");
        /*aIndexLineOK=new ArrayList<String>();
        for(int i=0;i<coordDPLS.length;i++){
            Logger.logInfo(coordDPLS[i].toString());
            int indexok=(int)coordDPLS[i].x;
            aIndexLineOK.add(""+indexok);
        }*/
        Logger.logInfo("TeleSurveillance","******** CUSTOM SPLIMS END DouglasPeuckerLineSimplifier (line OK : "+aIndexLineOK.toString()+")******************");

        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD executeDougmasPeuckler END ----------------");
        return coord;
    }

    protected void atLeastOneResultPerDay(int indexselected, ArrayList alDouglasParam, String sDateFormat)throws Exception{
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD atLeastOneResultPerDay START ----------------");
        aIndexLineOK=new ArrayList<String>();
        StringBuilder sFormatDate=new StringBuilder();
        sFormatDate.append(sDateFormat);
        GregorianCalendar calendar = new GregorianCalendar();
        String sCurrentline="";
        StringBuffer sCurrentDate=new StringBuffer("");
        int iYears=-1;
        int iMonth=-1;
        int iDay=-1;
        int iLastYear=-1;
        int iLastMonth=-1;
        int iLastDay=-1;
        int firstIndexByDate=-1;
        boolean bAlreadyResult=false;
        boolean bFlag=false;
        for(int i=1;i<line.size();i++){
        	sCurrentline=(String)line.get(i);
        	//get Date in File
        	String sTabTmp[]=StringUtil.split(sCurrentline,file_separator);
			Logger.logInfo("********CUSTOM INFO : sDate = "+sTabTmp[0].trim());
			calendar.setTime(new SimpleDateFormat(sFormatDate.toString()).parse(sTabTmp[0].trim()));
			iYears=calendar.get(GregorianCalendar.YEAR);
			Logger.logInfo("********CUSTOM INFO : iYears = "+iYears);
			iMonth=calendar.get(GregorianCalendar.MONTH);
			Logger.logInfo("********CUSTOM INFO : iMonth = "+iMonth);
	        iDay=calendar.get(GregorianCalendar.DAY_OF_MONTH);
	        Logger.logInfo("TeleSurveillance","********CUSTOM INFO : iDay = "+iDay);
	        Logger.logInfo("TeleSurveillance","********CUSTOM INFO : aIndexLineOK ="+aIndexLineOK.toString());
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

        Logger.logInfo("TeleSurveillance","******** CUSTOM SPLIMS END DouglasPeuckerLineSimplifier (line OK : "+aIndexLineOK.toString()+")******************");

        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD atLeastOneResultPerDay END ----------------");

    }


    protected StringBuilder createHTMLPage(int lineselect) throws Exception{
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD CreateHTMLPage START ----------------");
        StringBuilder sHTML=new StringBuilder();
        int indexselected=dsAnalysesInfos.getInt(lineselect,"indexinfile",0);
        DataSet dsParamToShow=new DataSet();
        for(int i=0;i<dsAnalysesInfos.getRowCount();i++){
        	if(!dsAnalysesInfos.getValue(i,"paraminfile","").equalsIgnoreCase("")){
        		dsParamToShow.copyRow(dsAnalysesInfos,i,1);
        	}
        }
        Logger.logInfo("TeleSurveillance","*****CUSTOM INFO : dsParamToShow "+dsParamToShow.getRowCount());
        dsParamToShow.showData();

        Logger.logInfo("TeleSurveillance","CUSTOM INFO : ********************START PAGE TITLE**************************");
        sHTML=new StringBuilder();
        sHTML.append("<table width=\"100%\">");
        sHTML.append("<tr><td><center><font size=4 color=green><b>Douglas-Peucker Algorithm</font></b></center></td></tr>");
        //sHTML.append("<tr><td><center>&nbsp;</center></td></tr>");
        sHTML.append("</table>");
        Logger.logInfo("TeleSurveillance","CUSTOM INFO : ********************END PAGE TITTE**************************");
        Logger.logInfo("TeleSurveillance","CUSTOM INFO : ********************START TABLE DATA**************************");
        sHTML.append("<hr><center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" >");
        sHTML.append("<TR>");

        Logger.logInfo("TeleSurveillance","CUSTOM INFO : ********************START TABLE TITLE COLUMN**************************");
        sHTML.append("<TH>");
        sHTML.append("Date");
        sHTML.append("</TH>");

        sHTML.append("<TH>");
        sHTML.append("Hour");
        sHTML.append("</TH>");

        Logger.logInfo("TeleSurveillance","CUSTOM INFO : Param Selected Title");
        sHTML.append("<TH>");
        sHTML.append("File Value");//aParamidInFile.get(indexselected));
        sHTML.append("</TH>");

        Logger.logInfo("TeleSurveillance","CUSTOM INFO : Param Code Title");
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
        Logger.logInfo("TeleSurveillance","CUSTOM INFO : ********************END TABLE TITLE COLUMN**************************");
        Logger.logInfo("TeleSurveillance","CUSTOM INFO : ********************START TABLE VALUE COLUMN**************************");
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

        Logger.logInfo("TeleSurveillance","CUSTOM INFO : ********************END TABLE DATA**************************");
        Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD CreateHTMLPage END ----------------");

        return sHTML;
    }

    protected void getInfoToCalculateWaterLevel(String samplepointid) throws Exception{
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD getInfoToCalculateWaterLevel START ----------------");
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
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD getInfoToCalculateWaterLevel END ----------------");
    }


    protected StringBuilder importData2(int lineselect, String Date_Format, String Hour_Format) throws Exception{
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD importData2 START ----------------");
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

    		//createNewSample(dsOneKey,hmKey,sFormatDate,sbListOfKeyid1); removed by Marc Couture 06/20/2011
    		createNewSample(dsOneKey,hmKey,sFormatDate,sbListOfKeyid1,Date_Format);

    		dsOneKey.sort("keyid1,paramlistid,paramlistversionid,variantid,dataset,paraminfile");
    		ArrayList aAnalyseToImport=dsOneKey.getGroupedDataSets("keyid1,paramlistid,paramlistversionid,variantid,dataset");

    		for(int j=0;j<aAnalyseToImport.size();j++){
    			DataSet dsOneAnalyse=(DataSet)aAnalyseToImport.get(j);

        		//addAnalyseOnNewSample(hmKey,dsOneAnalyse);

        		enterDataInAnalyse(hmKey,dsOneAnalyse);
    		}
    		updateStatus(sbListOfKeyid1);

    		/*String[] tabkey=StringUtil.split(sbListOfKeyid1.toString(),";");
    		for(int j=0;j<tabkey.length;j++){
    			Logger.logInfo("*****CUSTOM INFO : START UpdateDatasetStatus : "+tabkey[j]);
            	HashMap<String, String>  hmUpdateDatasetStatus = new HashMap<String, String>();
        		hmUpdateDatasetStatus.put("sdcid","Sample");
        		hmUpdateDatasetStatus.put("keyid1",tabkey[j]);
        		hmUpdateDatasetStatus.put("eventnotify","Y");
        		ab = new ActionBlock();
        		ab.setAction("Update_Dataset_Status"+j,"UpdateDatasetStatus","1",hmUpdateDatasetStatus);
        		ap.processActionBlock(ab);
        		Logger.logInfo("*****CUSTOM INFO : END UpdateDatasetStatus : "+tabkey[j]);

        		Logger.logInfo("*****CUSTOM INFO : START SyncSDIDataSetStatus : "+tabkey[j]);
        		HashMap<String, String>  hmSyncSDIDataSetStatus = new HashMap<String, String>();
        		hmSyncSDIDataSetStatus.put("sdcid","Sample");
        		hmSyncSDIDataSetStatus.put("keyid1",tabkey[j]);
        		ab = new ActionBlock();
        		ab.setAction("SyncSDIDataSetStatus"+j,"SyncSDIDataSetStatus","1",hmSyncSDIDataSetStatus);
        		ap.processActionBlock(ab);
        		Logger.logInfo("*****CUSTOM INFO : END SyncSDIDataSetStatus : "+tabkey[j]);

    		}*/

/*    		Logger.logInfo("*****CUSTOM INFO : START UpdateDatasetStatus : "+sbListOfKeyid1.toString());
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

    	editDateSample();

    	sHTML.append("<center><tr><td><font color=green size=5><b>IMPORT : Operation Successful.</B></font></td></tr><center>");
		Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD importData2 END ----------------");
    	return sHTML;
    }

    /**
     * updateStatus : run UpdateDatasetStatus and SyncSDIDataSetStatus on all sample IDs
     * @param sbListOfKeyid1 : list sample id separator : ";"
     * @throws Exception
     */ protected void updateStatus(StringBuilder sbListOfKeyid1) throws Exception{
    	 Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD updateStatus START ----------------");
    	 // put all sample id in a dataSet
    	 String[] tabkey=StringUtil.split(sbListOfKeyid1.toString(),";");
    	 DataSet dsKey=new DataSet();
    	 dsKey.addColumn("sampleid",DataSet.STRING);
    	 int iRow=0;
    	 for(int j=0;j<tabkey.length;j++){
    		 iRow=dsKey.addRow();
    		 dsKey.setString(iRow,"sampleid",tabkey[j]);
    	 }

    	 int MaxParameterInAction=130;
         int tmp=dsKey.getRowCount()/MaxParameterInAction;
         int start=0;
         int end=MaxParameterInAction;


         // Update DataSet Status
         for(int i=0;i<tmp;i++){
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : START UpdateDatasetStatus , start row="+start+" and end row="+end);
             HashMap<String, String>  hmpUpdateDatasetStatus = new HashMap<String, String>();
             hmpUpdateDatasetStatus.put("sdcid","Sample");
             hmpUpdateDatasetStatus.put("keyid1",dsKey.getColumnValues("sampleid",start,end,";"));
             hmpUpdateDatasetStatus.put("eventnotify","Y");
             ActionBlock abUpdateDatasetStatus = new ActionBlock();
             abUpdateDatasetStatus.setAction("UpdateDatasetStatus"+i,"UpdateDatasetStatus","1",hmpUpdateDatasetStatus);
             ap.processActionBlock(abUpdateDatasetStatus);
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : END UpdateDatasetStatus , start row="+start+" and end row="+end);
             start=start+MaxParameterInAction;
             end=end+MaxParameterInAction;
         }
         if(MaxParameterInAction*tmp<dsKey.getRowCount()){
             start=MaxParameterInAction*tmp;
             end=dsKey.getRowCount();
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : START UpdateDatasetStatus , start row="+start+" and end row="+end);
             HashMap<String, String>  hmpUpdateDatasetStatus = new HashMap<String, String>();
             hmpUpdateDatasetStatus.put("sdcid","Sample");
             hmpUpdateDatasetStatus.put("keyid1",dsKey.getColumnValues("sampleid",start,end,";"));
             hmpUpdateDatasetStatus.put("eventnotify","Y");
             ActionBlock abUpdateDatasetStatus = new ActionBlock();
             abUpdateDatasetStatus.setAction("UpdateDatasetStatusLAST","UpdateDatasetStatus","1",hmpUpdateDatasetStatus);
             ap.processActionBlock(abUpdateDatasetStatus);
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : END UpdateDatasetStatus , start row="+start+" and end row="+end);
         }

         start = 0;
         end = MaxParameterInAction;

         // SyncSDIDataSetStatus
         for(int i=0;i<tmp;i++){
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : START SyncSDIDataSetStatus , start row="+start+" and end row="+end);
             HashMap<String, String>  hmpSyncSDIDataSetStatus = new HashMap<String, String>();
             hmpSyncSDIDataSetStatus.put("sdcid","Sample");
             hmpSyncSDIDataSetStatus.put("keyid1",dsKey.getColumnValues("sampleid",start,end,";"));

             ActionBlock abSyncSDIDataSetStatus = new ActionBlock();
             abSyncSDIDataSetStatus.setAction("SyncSDIDataSetStatus"+i,"SyncSDIDataSetStatus","1",hmpSyncSDIDataSetStatus);
             ap.processActionBlock(abSyncSDIDataSetStatus);
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : END SyncSDIDataSetStatus , start row="+start+" and end row="+end);
             start=start+MaxParameterInAction;
             end=end+MaxParameterInAction;
         }
         if(MaxParameterInAction*tmp<dsKey.getRowCount()){
             start=MaxParameterInAction*tmp;
             end=dsKey.getRowCount();
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : START SyncSDIDataSetStatus , start row="+start+" and end row="+end);
             HashMap<String, String>  hmpSyncSDIDataSetStatus = new HashMap<String, String>();
             hmpSyncSDIDataSetStatus.put("sdcid","Sample");
             hmpSyncSDIDataSetStatus.put("keyid1",dsKey.getColumnValues("sampleid",start,end,";"));

             ActionBlock abUpdateDatasetStatus = new ActionBlock();
             abUpdateDatasetStatus.setAction("SyncSDIDataSetStatusLAST","SyncSDIDataSetStatus","1",hmpSyncSDIDataSetStatus);
             ap.processActionBlock(abUpdateDatasetStatus);
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : END SyncSDIDataSetStatus , start row="+start+" and end row="+end);
         }


    	 Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD updateStatus END ----------------");

     }

     /**
      * editDateSample : Edit Sample Collection Date and inProgress Date
      * @param sCurrentUser : User who run the action, it's used for timezone format
      * @throws Exception
      */ protected void editDateSample() throws Exception{
     	 Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD editDateSample START ----------------");
     	 // put all sample id in a dataSet


     	  int MaxParameterInAction=130;
          int tmp=dsSampleDate_toUpdate.getRowCount()/MaxParameterInAction;
          int start=0;
          int end=MaxParameterInAction;

          // Edit Sample Date
          for(int i=0;i<tmp;i++){
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : START EDITSDI Sample , start row="+start+" and end row="+end);
              StringBuffer sbListDate=new StringBuffer();
              /*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
              StringBuffer sbListDateOnly=new StringBuffer();
              StringBuffer sbListHour=new StringBuffer();
              /*---------------- End of Add --------------------------------------------*/
              for(int z=start;z<end;z++){
            	  if(z>start)sbListDate.append(";");
            	  sbListDate.append(dsSampleDate_toUpdate.getTimestamp(z,"newdate"));
            	  /*---------------- Add by Marc Couture 06/20/2011 and Edit by TP 07/21/2011------------------------*/
            	  if(z>start)sbListDateOnly.append(";");
            	  sbListDateOnly.append(dsSampleDate_toUpdate.getTimestamp(z,"date"));
            	  if(z>start)sbListHour.append(";");
            	  sbListHour.append(dsSampleDate_toUpdate.getValue(z,"hour",""));
            	  /*---------------- End of Add an Edit--------------------------------------------*/
              }
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListDate length "+sbListDate.toString().length());
              /*---------------- Add by TP 07/21/2011 ------------------------*/
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListDateOnly length "+sbListDateOnly.toString().length());
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListDateOnly "+sbListDateOnly.toString());
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListHour length "+sbListHour.toString().length());
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListHour "+sbListHour.toString());
              /*---------------- End of Add --------------------------------------------*/
              HashMap<String, String>  hmpUpdateSampleDate = new HashMap<String, String>();
              hmpUpdateSampleDate.put("sdcid","Sample");
              hmpUpdateSampleDate.put("keyid1",dsSampleDate_toUpdate.getColumnValues("sampleid",start,end,";"));
              hmpUpdateSampleDate.put("collectiondt",sbListDate.toString());
              hmpUpdateSampleDate.put("u_inprogress_date",sbListDate.toString());
              /*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
              hmpUpdateSampleDate.put("u_sampling_dt",sbListDateOnly.toString());
              hmpUpdateSampleDate.put("u_samplingtime",sbListHour.toString());
              /*---------------- End of Add --------------------------------------------*/
              ActionBlock abUpdateSampleDate = new ActionBlock();
              abUpdateSampleDate.setAction("hmpUpdateSampleDate"+i,"EditSDI","1",hmpUpdateSampleDate);
              ap.processActionBlock(abUpdateSampleDate);
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : END EDITSDI Sample , start row="+start+" and end row="+end);
              start=start+MaxParameterInAction;
              end=end+MaxParameterInAction;
          }
          if(MaxParameterInAction*tmp<dsSampleDate_toUpdate.getRowCount()){
              start=MaxParameterInAction*tmp;
              end=dsSampleDate_toUpdate.getRowCount();
              StringBuffer sbListDate=new StringBuffer();
              /*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
              StringBuffer sbListDateOnly=new StringBuffer();
              StringBuffer sbListHour=new StringBuffer();
              /*---------------- End of Add --------------------------------------------*/
              for(int z=start;z<end;z++){
            	  if(z>start)sbListDate.append(";");
            	  sbListDate.append(dsSampleDate_toUpdate.getTimestamp(z,"newdate"));
            	  /*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
            	  if(z>start)sbListDateOnly.append(";");
            	  sbListDateOnly.append(dsSampleDate_toUpdate.getTimestamp(z,"date"));
            	  if(z>start)sbListHour.append(";");
            	  sbListHour.append(dsSampleDate_toUpdate.getValue(z,"hour",""));
            	  /*---------------- End of Add --------------------------------------------*/
              }
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListDate length "+sbListDate.toString().length());
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListDate "+sbListDate.toString());
              /*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListDateOnly length "+sbListDateOnly.toString().length());
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListDateOnly "+sbListDateOnly.toString());
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListHour length "+sbListHour.toString().length());
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : sbListHour "+sbListHour.toString());
              /*---------------- End of Add --------------------------------------------*/
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : START EDITSDI Sample , start row="+start+" and end row="+end);
              HashMap<String, String>  hmpUpdateSampleDate = new HashMap<String, String>();
              hmpUpdateSampleDate.put("sdcid","Sample");
              hmpUpdateSampleDate.put("keyid1",dsSampleDate_toUpdate.getColumnValues("sampleid",start,end,";"));
              hmpUpdateSampleDate.put("collectiondt",sbListDate.toString());
              hmpUpdateSampleDate.put("u_inprogress_date",sbListDate.toString());
              /*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
              hmpUpdateSampleDate.put("u_sampling_dt",sbListDateOnly.toString());
              hmpUpdateSampleDate.put("u_samplingtime",sbListHour.toString());
              /*---------------- End of Add --------------------------------------------*/
              ActionBlock abUpdateSampleDate = new ActionBlock();
          abUpdateSampleDate.setAction("hmpUpdateSampleDateLAST","EditSDI","1",hmpUpdateSampleDate);
              ap.processActionBlock(abUpdateSampleDate);
              Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : END EDITSDI Sample , start row="+start+" and end row="+end);
          }



     	 Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD editDateSample END ----------------");

      }


     /**
      * createNewSample : create new Sample for each line
      * @param dsOneKey
      * @param hmKey
      * @param sFormatDate
      * @param sbListOfKeyid1
      * @throws Exception
      */
     //protected void createNewSample(DataSet dsOneKey, HashMap<String, String> hmKey,StringBuilder sFormatDate,StringBuilder sbListOfKeyid1) throws Exception{ removed by Marc Couture 06/20/2011
      protected void createNewSample(DataSet dsOneKey, HashMap<String, String> hmKey,StringBuilder sFormatDate,StringBuilder sbListOfKeyid1, String Date_Format) throws Exception{
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD createNewSample START ----------------");
    	DataSet dsDate = new DataSet();

    	Logger.logInfo("********CUSTOM INFO : dsOneKey ");
    	dsOneKey.showData();

    	String keyid1=dsOneKey.getValue(0,"keyid1","");

    	dsDate.addColumn("analysedate", DataSet.DATE);
    	dsDate.addColumn("dateonly", DataSet.DATE); // Add by Marc Couture 06/20/2011
        //dsDate.setTimeZoneInsensitive("analysedate");
        Logger.logInfo("TeleSurveillance","*****CUSTOM INFO : connectionInfo "+connectionInfo.getConnectionId());
        Logger.logInfo("TeleSurveillance","*****CUSTOM INFO : dsDate local" +dsDate.getLocale() );
		dsDate.addRow();

//		get sdi link to sample
		StringBuffer sbSQLReportContact=new StringBuffer("");
		sbSQLReportContact.append("select u_reportcontactid ");
		sbSQLReportContact.append("from u_reportcontact ");
		sbSQLReportContact.append("where u_sdcid='Sample' ");
		sbSQLReportContact.append("and u_keyid1='").append(keyid1).append("'");
		DataSet dsReportContact=qp.getSqlDataSet(sbSQLReportContact.toString());
		Logger.logInfo("*****CUSTOM INFO : dsReportContact ");
		dsReportContact.showData();


		for(int j=0;j<aIndexLineOK.size();j++){


    		//get Date
    		String sTabTmp[]=StringUtil.split((String)line.get(Integer.parseInt((String)aIndexLineOK.get(j))),file_separator);
    		StringBuilder sDate=new StringBuilder();
    		sDate.append(sTabTmp[0].trim()).append(" ").append(sTabTmp[1].trim());
    		Logger.logInfo("********CUSTOM INFO : sDate = "+sDate.toString());
    		Date dtDateTmp = new SimpleDateFormat(sFormatDate.toString()).parse(sDate.toString());
    		Logger.logInfo("********CUSTOM INFO : dsDateTmp = "+dtDateTmp.toString());
    		Calendar cal=Calendar.getInstance();
    		cal.setTime(dtDateTmp);
    		Logger.logInfo("********CUSTOM INFO : before  cal = "+cal.toString());
    		dsDate.setDate(0,"analysedate",cal);
    		/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
    		Logger.logInfo("********CUSTOM INFO : sTabTmp[0] = "+sTabTmp[0].trim().toString());
    		Logger.logInfo("********CUSTOM INFO : sTabTmp[1] = "+sTabTmp[1].trim().substring(0, 5).toString());
    		SimpleDateFormat sdf = new SimpleDateFormat(Date_Format);
    		Date dtDateTmp2 = new Date();
    		dtDateTmp2 = sdf.parse(sTabTmp[0].trim());
    		Logger.logInfo("********CUSTOM INFO : dsDateTmp2 = "+dtDateTmp2.toString());
    		Calendar calDateOnly=Calendar.getInstance();
    		calDateOnly = transformDate(dtDateTmp2);
    		Logger.logInfo("********CUSTOM INFO : before  calDateOnly = "+calDateOnly.toString());
    		dsDate.setDate(0,"dateonly",calDateOnly);
    		/*---------------- End of Add --------------------------------------------*/

    		if(j==0){
    			ActionBlock editSample=new ActionBlock();
    			editSample.setAction("EditSample","EditSDI","1");
    			editSample.setActionProperty("EditSample","sdcid","Sample");
    			editSample.setActionProperty("EditSample","keyid1",keyid1);
    			editSample.setActionProperty("EditSample","collectiondt",""+dsDate.getTimestamp(0,"analysedate"));
    			editSample.setActionProperty("EditSample","u_inprogress_date",""+dsDate.getTimestamp(0,"analysedate"));
    			editSample.setActionProperty("EditSample","u_inprogress_by",connectionInfo.getSysuserId());
    			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
    			editSample.setActionProperty("EditSample","u_sampling_dt",""+dsDate.getTimestamp(0,"dateonly"));
    			if(sTabTmp[1].trim().length() > 5){
    				editSample.setActionProperty("EditSample","u_samplingtime",sTabTmp[1].trim().substring(0, 5));
    			}
    			else{
    				if(sTabTmp[1].equals("")){
    					editSample.setActionProperty("EditSample","u_samplingtime","00:00");
    				}
    				else{
    					editSample.setActionProperty("EditSample","u_samplingtime",sTabTmp[1].trim());
    				}
    			}
    			/*---------------- End of Add --------------------------------------------*/
    			ap.processActionBlock(editSample);
    			hmKey.put(aIndexLineOK.get(j),keyid1);
    			sbListOfKeyid1.append(keyid1);
    			int iRow=dsSampleDate_toUpdate.addRow();
                dsSampleDate_toUpdate.setString(iRow,"sampleid",keyid1);
                dsSampleDate_toUpdate.setDate(iRow,"newdate",dsDate.getTimestamp(0,"analysedate"));
                /*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
                dsSampleDate_toUpdate.setDate(iRow,"date",""+dsDate.getTimestamp(0,"dateonly"));
                if(sTabTmp[1].trim().length() > 5){
                	dsSampleDate_toUpdate.setString(iRow,"hour",sTabTmp[1].trim().substring(0, 5));
    			}
    			else{
    				if(sTabTmp[1].equals("")){
    					dsSampleDate_toUpdate.setString(iRow,"hour","00:00");
    				}
    				else{
    					dsSampleDate_toUpdate.setString(iRow,"hour",sTabTmp[1].trim());
    				}
    			}
                /*---------------- End of Add --------------------------------------------*/
    		}
    		else{
    			String newkeyid1="";
    			HashMap<String, String>  hmAddSample = new HashMap<String, String>();
    			hmAddSample.put("sdcid","Sample");
    			hmAddSample.put("templateid",keyid1);
    			hmAddSample.put("copies","1");
    			hmAddSample.put("collectiondt",""+dsDate.getTimestamp(0,"analysedate"));
    			hmAddSample.put("u_inprogress_date",""+dsDate.getTimestamp(0,"analysedate"));
    			hmAddSample.put("u_inprogress_by",connectionInfo.getSysuserId());
    			/*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
    			hmAddSample.put("u_sampling_dt",""+dsDate.getTimestamp(0,"dateonly"));
    			if(sTabTmp[1].trim().length() > 5){
    				hmAddSample.put("u_samplingtime",sTabTmp[1].trim().substring(0, 5));
    			}
    			else{
    				if(sTabTmp[1].equals("")){
    					hmAddSample.put("u_samplingtime","00:00");
    				}
    				else{
    					hmAddSample.put("u_samplingtime",sTabTmp[1].trim());
    				}
    			}
    			/*---------------- End of Add --------------------------------------------*/

    			// les liens à exclure
    			/*hmAddSample.put("excludeworkflow","Y");
    			hmAddSample.put("excludedataset","Y");
    			hmAddSample.put("excludedataitem","Y");
    			hmAddSample.put("excludedatalimit","Y");
    			hmAddSample.put("excludedataapproval","Y");
    			hmAddSample.put("excludedataspec","Y");
    			hmAddSample.put("excludespec","Y");
    			hmAddSample.put("excludespecrule","Y");
    			hmAddSample.put("excludeaddress","Y");
    			hmAddSample.put("excludecoc","Y");
    			hmAddSample.put("excludepricelist","Y");
    			hmAddSample.put("excludecategory","Y");
    			hmAddSample.put("excluderole","Y");
    			hmAddSample.put("excludeworkitem","Y");
    			hmAddSample.put("excludepricelistitem","Y");
    			hmAddSample.put("excludechargelistitem","Y");
    			hmAddSample.put("excludeworkgroupitem","Y");
    			hmAddSample.put("excludeworkgroupparamlist","Y");
    			hmAddSample.put("excludesdispec","Y");
    			hmAddSample.put("excludesdispecrule","Y");
    			hmAddSample.put("excludesdiworkitem","Y");
    			hmAddSample.put("excludesdiworkitemitem","Y");
    			hmAddSample.put("excludeapproval","Y");
    			hmAddSample.put("excludes_sampledetail","Y");*/
    			ActionBlock ab = new ActionBlock();
    			ab.setAction("AddSample","AddSDI","1",hmAddSample);
    			ap.processActionBlock(ab);
    			newkeyid1=ab.getActionProperty("AddSample","newkeyid1");
    			hmKey.put(aIndexLineOK.get(j),newkeyid1);
    			sbListOfKeyid1.append(";").append(newkeyid1);
    			int iRow=dsSampleDate_toUpdate.addRow();
                dsSampleDate_toUpdate.setString(iRow,"sampleid",newkeyid1);
                dsSampleDate_toUpdate.setDate(iRow,"newdate",dsDate.getTimestamp(0,"analysedate"));
                /*---------------- Add by Marc Couture 06/20/2011 ------------------------*/
                dsSampleDate_toUpdate.setDate(iRow,"date",dsDate.getTimestamp(0,"dateonly"));
                if(sTabTmp[1].trim().length() > 5){
                	dsSampleDate_toUpdate.setString(iRow,"hour",sTabTmp[1].trim().substring(0, 5));
    			}
    			else{
    				if(sTabTmp[1].equals("")){
    					dsSampleDate_toUpdate.setString(iRow,"hour","00:00");
    				}
    				else{
    					dsSampleDate_toUpdate.setString(iRow,"hour",sTabTmp[1].trim());
    				}
    			}
                /*---------------- End of Add --------------------------------------------*/

    			for(int i=0;i<dsReportContact.getRowCount();i++){
    				Logger.logInfo("----------------- ACTION TeleSurveillance : START Add ReportContact to Sample "+dsReportContact.getValue(i,"u_reportcontactid",""));
    				HashMap<String, String>  hmAddReportContact = new HashMap<String, String>();
        			hmAddReportContact.put("sdcid","ReportContact");
        			hmAddReportContact.put("templateid",dsReportContact.getValue(i,"u_reportcontactid",""));
        			hmAddReportContact.put("copies","1");
        			hmAddReportContact.put("u_keyid1",newkeyid1);
        			ActionBlock ab2 = new ActionBlock();
        			ab2.setAction("AddReportContact"+i,"AddSDI","1",hmAddReportContact);
        			ap.processActionBlock(ab2);
    				Logger.logInfo("----------------- ACTION TeleSurveillance : END Add ReportContact to Sample "+dsReportContact.getValue(i,"u_reportcontactid",""));
    			}
    		}

    	}

    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD createNewSample END ----------------");

    }

    protected void addAnalyseOnNewSample(HashMap<String, String> hmKey,DataSet dsOneAnalyse)throws Exception{
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD addAnalyseOnNewSample START ----------------");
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
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD addAnalyseOnNewSample END ----------------");
    }

    protected void enterDataInAnalyse(HashMap<String, String> hmKey,DataSet dsOneAnalyse)throws Exception{
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD enterDataInAnalyse START ----------------");
    	ActionBlock ab = new ActionBlock();
    	HashMap<String, String>  hmEnterDataItem=null;
    	boolean bWaterLevelInAnalyseOk=false;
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

		StringBuffer sbDataForRequest=new StringBuffer();
		DataSet dsAnalyseForRequest=new DataSet();
		dsAnalyseForRequest.addColumn("keyid1",DataSet.STRING);
		dsAnalyseForRequest.addColumn("paramlistid",DataSet.STRING);
		dsAnalyseForRequest.addColumn("paramlistversionid",DataSet.STRING);
		dsAnalyseForRequest.addColumn("variantid",DataSet.STRING);
		dsAnalyseForRequest.addColumn("dataset",DataSet.STRING);

    	DataSet dsListOfParam=getParamInAnalyse(dsOneAnalyse);
    	//check if param WaterLevel is a param of Analyse
    	HashMap<String, String> hmFilter=new HashMap<String, String>();
    	hmFilter.put("paramid","Water level");
    	DataSet dsCheckWaterLevel=dsListOfParam.getFilteredDataSet(hmFilter);
    	if(dsCheckWaterLevel.getRowCount()>0){
    		bWaterLevelInAnalyseOk=true;
    	}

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
					replicateids="1";
					Logger.logInfo("********CUSTOM INFO  : "+String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)] )+"ttttttt");
					Logger.logInfo("********CUSTOM INFO  : "+String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)] ).replaceAll(",","\\."));
					Logger.logInfo("********CUSTOM INFO  : "+new BigDecimal( String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim() ).replaceAll(",","\\.") ));
					entervalues=sapphire.util.FormatUtil.getInstance( connectionInfo ).format( new BigDecimal( String.valueOf( sTab[dsOneAnalyse.getInt(j,"indexinfile",0)].trim() ).replaceAll(",","\\.") ));

					Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": sdcids : Sample" );
					Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": keyid1s : "+keyid1s);
					Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": paramlistids : "+paramlistids);
					Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": paramlistversionids : "+paramlistversionids);
					Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": variantids : "+variantids);
					Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": datasets : "+datasets);
					Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": paramids : "+paramids);
					Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": paramtypes : "+paramtypes);
					Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": replicateids : "+replicateids);
					Logger.logInfo("********CUSTOM INFO input EnterDataItem i="+i+" j="+j+": entervalues : "+entervalues);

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

					if(dsOneAnalyse.getValue(j,"paramid","").equalsIgnoreCase("Water Depth")&&bWaterLevelInAnalyseOk){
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
						ActionName = (new StringBuffer("EnterParamValueWater").append(i).append("-").append(j)).toString();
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
					}
				}
			}
    	}
    	if(ab.getActionCount()>0){
    		Logger.logInfo("********CUSTOM INFO START process All EnterDataItem ");
    		ap.processActionBlock(ab);
    	}

    	executeSQLResults(dsAnalyseForRequest);
    	deleteEmptyParam(dsAnalyseForRequest);
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD enterDataInAnalyse END ----------------");
    }



    protected DataSet getParamInAnalyse(DataSet dsAnalyse) throws Exception{
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD getParamInAnalyse START ----------------");

    	StringBuilder sql=new StringBuilder();
    	sql.append("select distinct paramid, paramtype from sdidataitem ");
    	sql.append("where sdidataitem.sdcid='Sample' ");
    	sql.append("and sdidataitem.keyid1='").append(dsAnalyse.getValue(0,"keyid1","")).append("' ");
    	sql.append("and sdidataitem.paramlistid='").append(dsAnalyse.getValue(0,"paramlistid","")).append("' ");
    	sql.append("and sdidataitem.paramlistversionid='").append(dsAnalyse.getValue(0,"paramlistversionid","")).append("' ");
    	sql.append("and sdidataitem.variantid='").append(dsAnalyse.getValue(0,"variantid","")).append("' ");
    	sql.append("and sdidataitem.dataset='").append(dsAnalyse.getValue(0,"dataset","")).append("' ");

    	DataSet dsListParamInfo=qp.getSqlDataSet(sql.toString());

    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD getParamInAnalyse END ----------------");
    	return dsListParamInfo;
    }



    protected void deleteEmptyParam(DataSet dsAnalyseForRequest) throws Exception{
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD deleteEmptyParam START ----------------");
    	Logger.logInfo("----------------- ACTION TeleSurveillance : sbDataForRequest = "+dsAnalyseForRequest.getRowCount());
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
    			Logger.logInfo("----------------- ACTION TeleSurveillance : START DeleteDataItem , ");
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

				Logger.logInfo("----------------- ACTION TeleSurveillance : END DeleteDataItem , ");

    		}
    		if(DeleteParam.getActionCount()>0){
    			ap.processActionBlock(DeleteParam);
    		}

    		/*
    		if(dsEmptyParam.getRowCount()>0){
    			int MaxParameterInAction=50;
    			int tmp=dsEmptyParam.getRowCount()/MaxParameterInAction;
    			int start=0;
    			int end=MaxParameterInAction;
    			for(int i=0;i<tmp;i++){
    				Logger.logInfo("----------------- ACTION TeleSurveillance : START DeleteDataItem , start row="+start+" and end row="+end);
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
    				ActionBlock DeleteParam = new ActionBlock();
    				DeleteParam.setAction("DeleteParameter","DeleteDataItem","1",hmDeleteParam);
    				ap.processActionBlock(DeleteParam);
    				Logger.logInfo("----------------- ACTION TeleSurveillance : END DeleteDataItem , start row="+start+" and end row="+end);
    				start=start+MaxParameterInAction;
    				end=end+MaxParameterInAction;
    			}
    			if(MaxParameterInAction*tmp<dsEmptyParam.getRowCount()){
    				start=MaxParameterInAction*tmp;
    				end=dsEmptyParam.getRowCount();
    				Logger.logInfo("----------------- ACTION TeleSurveillance : START DeleteDataItem , start row="+start+" and end row="+end);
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
    				ActionBlock DeleteParam = new ActionBlock();
    				DeleteParam.setAction("DeleteParameter","DeleteDataItem","1",hmDeleteParam);
    				ap.processActionBlock(DeleteParam);
    				Logger.logInfo("----------------- ACTION TeleSurveillance : END DeleteDataItem , start row="+start+" and end row="+end);
    			}
    		}*/


    	}
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD deleteEmptyParam END ----------------");
    }


    private DataSet getDataSetQuery(DataSet dsParameter,StringBuffer sbSelectClause,StringBuffer sbFromClause,StringBuffer sbWhereClause ){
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

    protected void addAttachmentEvent(String sUploadFile,String sEventid,String sOriginFileName) throws Exception{
    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD addAttachmentEvent START ----------------");
    	ActionBlock ab = new ActionBlock();
		String an = "AddAttachment";
		ab.setAction(an, "AddSDIAttachment", "1");
		ab.setActionProperty(an, "sdcid", "Event");
		ab.setActionProperty(an, "keyid1", sEventid);
		ab.setActionProperty(an, "filename", sUploadFile);
		ab.setActionProperty(an, "type", "R");
		ab.setActionProperty(an, "description", "Interface Data Filtered");
		/*if(sOriginFileName.length()>80){
			ab.setActionProperty(an, "description",sOriginFileName.substring(sUploadFile.length()-80,sUploadFile.length()));
		}else{
			ab.setActionProperty(an, "description", sOriginFileName);
		}*/
		ap.processActionBlock(ab);

    	Logger.logInfo("----------------- ACTION TeleSurveillance : METHOD addAttachmentEvent END ----------------");

    }

    /**
     * updateStatus : run SQLResults on distinct sample in DataSet dsAnalyse
     * @param sbListOfKeyid1 : list sample id separator : ";"
     * @throws Exception
     */ protected void executeSQLResults(DataSet dsAnalyse) throws Exception{
    	 Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD executeSQLResults START ----------------");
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
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : START SQLResults , start row="+start+" and end row="+end);
             HashMap<String, String>  hmpSQLResults = new HashMap<String, String>();
             hmpSQLResults.put("sdcid","Sample");
             hmpSQLResults.put("keyid1",dsKey.getColumnValues("sampleid",start,end,";"));
             ActionBlock abSQLResults = new ActionBlock();
             abSQLResults.setAction("SQLResults"+i,"SQLResults","1",hmpSQLResults);
             ap.processActionBlock(abSQLResults);
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : END SQLResults , start row="+start+" and end row="+end);
             start=start+MaxParameterInAction;
             end=end+MaxParameterInAction;
         }
         if(MaxParameterInAction*tmp<dsKey.getRowCount()){
             start=MaxParameterInAction*tmp;
             end=dsKey.getRowCount();
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : START SQLResults , start row="+start+" and end row="+end);
             HashMap<String, String>  hmpSQLResults = new HashMap<String, String>();
             hmpSQLResults.put("sdcid","Sample");
             hmpSQLResults.put("keyid1",dsKey.getColumnValues("sampleid",start,end,";"));
             ActionBlock abSQLResults = new ActionBlock();
             abSQLResults.setAction("SQLResultsLAST","SQLResults","1",hmpSQLResults);
             ap.processActionBlock(abSQLResults);
             Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : END SQLResults , start row="+start+" and end row="+end);
         }



    	 Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD executeSQLResults END ----------------");

     }

     /*------------------ Add by Marc Couture 06/20/2011 ---------------------*/
     private Calendar transformDate(Date d) throws Exception{

 		Logger.logInfo("----------- TransformDate START -------------");

 		Logger.logInfo("Date d = " + d);

 		DataSet dsDate = new DataSet(connectionInfo);
 		dsDate.addColumn("dt_to_update", DataSet.DATE);
 		dsDate.addRow();

 		dsDate.setDate(0, "dt_to_update", new Timestamp(d.getTime()) );

 		Logger.logInfo("", "dsDate = " + dsDate.getCalendar(0, "dt_to_update"));
 		Logger.logInfo("----------- TransformDate END -------------");
 		return dsDate.getCalendar(0, "dt_to_update");


 	}
     /*------------------ End of add -----------------------------------------*/



     /**
     * Used in background to warn for succes or error during DataFiltered (TeleSurveillance)
     * @param dsNewFileInfoCopy
     * @param props
     * @param e
     * @throws Exception
     */
    private void sendBulletin(PropertyList props, DataSet dsNewFileInfoCopy, String sExceptionType, Exception excpt) throws SapphireException{
    	try{
    	 Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD sendBulletin START ----------------");

    	 String sEventid = props.getProperty("post_eventid", "");
    	 String sUploadFile = dsNewFileInfoCopy.getValue(0, "newfilename", "");
    	 String sCurrentuser = props.getProperty("post_userdataimport", "");

    	 if(sCurrentuser.length() == 0){
    		 Logger.logInfo("TeleSurveillance","*****CUSTOM INFO: sCurrentuser is null, METHOD sendBulletin END ----------------");
    		 return;
    	 }
    	 boolean bSuccess;
    	 if(excpt == null)
    		 bSuccess = true;
    	else
    		bSuccess = false;

    	 ActionBlock ab = new ActionBlock();
    	 String an = "SendBulletin";
    	 ab.setAction(an, "SendBulletin", "1");
    	 ab.setActionProperty(an, "source", sCurrentuser);
    	 ab.setActionProperty(an, "user", sCurrentuser);

    	 if(bSuccess){
    		 ab.setActionProperty(an, "description", (new StringBuffer("Success: import on the event \"").append(sEventid).append("\".")).toString());
    		 ab.setActionProperty(an, "body", (new StringBuffer("<font color=green>The file \"").append(sUploadFile).append("\" has been sucessfully imported on the event \"").append(sEventid).append("\".")).toString());
    		 ab.setActionProperty(an, "priority", "N");
    		 ap.processActionBlock(ab);
    	 }else{
        	 String sExceptionMsg = new StringBuilder(sExceptionType).append(excpt.getMessage()).toString();
    		 String errmsg=(new StringBuffer("<font color=red>The file \"").append(sUploadFile).append("\" has not been sucessfully imported on the event \"").append(sEventid).append("\". ").append(sExceptionMsg)).toString();
    		 ab.setActionProperty(an, "description", (new StringBuffer("Error: import on the event \"").append(sEventid).append("\".")).toString());
    		 ab.setActionProperty(an, "body", errmsg);
    		 ab.setActionProperty(an, "priority", "Y");
    		 ap.processActionBlock(ab, true);
    	 }


    	 Logger.logInfo("TeleSurveillance","----------------- ACTION TeleSurveillance : METHOD sendBulletin END ----------------");
    	}
    	catch(Exception e){
    		Logger.logError("TELESURVEILLANCE ERROR",(new StringBuilder("Exception - ").append(e.getMessage())).toString());
    		throw new SapphireException(new StringBuilder("Exception bulletin - ").append(e.getMessage()).toString());
    	}
     }


}
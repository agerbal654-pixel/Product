package sapphire.custom.danoneworld;


import java.util.HashMap;
import com.labvantage.opal.util.OpalUtil;
import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class VersionReportMulti extends BaseAction {
	/**
	 * <p>Title:  VersionReportMulti</p>
	 * <p>Description: Call Action VersionReport for each distinct parameter "keyid1"  </p>
	 *
	 * @version <BR>Company: SPLIMS
	 * 			<BR>$Author: dsoares $
	 *          <BR>$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/VersionReportMulti.java,v $
	 *          <BR>$version: 1.0 $
	 *          <BR>$Date: 2021/07/30 07:14:19 $
	 */


	private ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{
		try{
			Logger.logInfo("VersionReportMulti","----------------- ACTION VersionReportMulti START ----------------");

			ap = this.getActionProcessor();
			String sReportNumber="";
			StringBuffer sbOutputMsgSuccess=new StringBuffer();
			sbOutputMsgSuccess.append("Operation successfull !");

			Logger.logInfo("VersionReportMulti",new StringBuilder("***********CUSTOM INFO : INPUT PROPERTIES : ").append(props.toString()).toString());

			String sReportId = props.getProperty("reportid",null);
			String sReportVersionId = props.getProperty("reportversionid",null);
			String sSDCIdList = props.getProperty("sdcid",null);
			String sKeyId1List = props.getProperty("keyid1",null);
			String sKeyId2List = props.getProperty("keyid2",null);
			String sKeyId3List = props.getProperty("keyid3",null);
			String fileType = props.getProperty("filetype",null);
			String sMail =  props.getProperty("mail",null);
			String sParam1 =  props.getProperty("param1",null);
			String sParam2 =  props.getProperty("param2",null);
			String sParam3 =  props.getProperty("param3",null);
			Logger.logInfo("VersionReportMulti",new StringBuffer("***********CUSTOM INFO : sKeyId1List = ").append(sKeyId1List).toString());

			if(sKeyId1List==null){
				throw new SapphireException("Input property keyid1 is null");
			}

			HashMap<String, String> hmParams = new HashMap<String, String>();
			{
				int i=0;
				while(props.get(new StringBuilder("param").append(++i).toString()) != null
						&& ((String)props.get(new StringBuilder("param").append(i).toString())).length() != 0){
					hmParams.put(new StringBuilder("param").append(i).toString(), (String)props.get(new StringBuilder("param").append(i).toString()));
				}
			}


			String [] sKeyid1Tab=StringUtil.split(OpalUtil.getUniqueValues(sKeyId1List,";"),";");
			String [] sParam1Tab=StringUtil.split(OpalUtil.getUniqueValues(sParam1,";"),";");

			for(int i=0;i<sKeyid1Tab.length;i++){
				//Call Action VersionReport for each keyid1
				String ActionName="CallVersionReport";
				ActionBlock ab=new ActionBlock();
				ab.setAction(ActionName,"VersionReport","1");
				ab.setActionProperty(ActionName,"reportid",sReportId);
				ab.setActionProperty(ActionName,"reportversionid", sReportVersionId);
				ab.setActionProperty(ActionName,"sdcid", sSDCIdList);
				ab.setActionProperty(ActionName,"keyid1", sKeyid1Tab[i]);
				ab.setActionProperty(ActionName,"keyid2",sKeyId2List);
				ab.setActionProperty(ActionName,"keyid3",sKeyId3List);
				ab.setActionProperty(ActionName,"filetype",fileType);
				ab.setActionProperty(ActionName,"mail",sMail);
				ab.setActionProperty(ActionName,"param1",sParam1Tab[i]);
				ab.setActionProperty(ActionName,"param2",sParam2);
				ab.setActionProperty(ActionName,"param3",sParam3);
				//Process Action Blocks
				ap.processActionBlock(ab);

				sReportNumber=ab.getActionProperty(ActionName, "reportnumber");
				sbOutputMsgSuccess.append("<BR><a href='rc?command=ViewAttachment&sdcid=ReportVersion&keyid1=").append(sReportNumber).append("&attachmentnum=1' target='_blank'>View Document for element \"").append(sKeyid1Tab[i]).append("\"</a>");
			}
			props.setProperty("successoutputmsg",sbOutputMsgSuccess.toString());
			Logger.logInfo("VersionReportMulti","----------------- ACTION VersionReportMulti END ----------------");
		}
		catch(Exception e){
			Logger.logError("VersionReportMulti",new StringBuilder("*********Exception -> ").append(e.getMessage()).toString());
			throw new SapphireException("VersionReportMulti",e.getMessage());
		}
	}

}

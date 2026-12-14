package sapphire.custom.danoneworld;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class VersionReport extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;
	private String error="";
	private int nbrOfPK;//Problems due to return value set to Yes in pages list

	public void processAction(PropertyList props) throws SapphireException{

		info("----------------- ACTION VersionReport START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		info(new StringBuilder("INPUT PROPERTIES : ").append(props.toString()).toString());

		String sReportId = props.get("reportid")==null?"":(String)props.get("reportid");//Mandatory
		String sReportVersionId = props.get("reportversionid")==null?"":(String)props.get("reportversionid");//Mandatory
		String sSDCIdList = props.get("sdcid")==null?"":(String)props.get("sdcid");//Mandatory
		String sKeyId1List = (props.get("keyid1")==null || ((String)props.get("keyid1")).equals("(null)"))?"":(String)props.get("keyid1");
		String sKeyId2List = (props.get("keyid2")==null || ((String)props.get("keyid2")).equals("(null)"))?"":(String)props.get("keyid2");
		String sKeyId3List = (props.get("keyid3")==null || ((String)props.get("keyid3")).equals("(null)"))?"":(String)props.get("keyid3");
		String fileType = OpalUtil.isSapphireNull((String)props.get("filetype")) ? "PDF" : (String)props.get("filetype");
		boolean bNeedEMail = props.get("mail")!=null && ((String)props.get("mail")).equalsIgnoreCase("Y");
		

		
		StringBuilder outputSuccessMessage = new StringBuilder();
		outputSuccessMessage.append("Operation successfull !");

		info("sKeyId1List",sKeyId1List);

		HashMap<String, String> hmParams = new HashMap<String, String>();
		{
			int i=0;
			while(props.get(new StringBuilder("param").append(++i).toString()) != null
					&& ((String)props.get(new StringBuilder("param").append(i).toString())).length() != 0){
				hmParams.put(new StringBuilder("param").append(i).toString(), (String)props.get(new StringBuilder("param").append(i).toString()));
			}
		}

		sKeyId1List = sKeyId1List.equals("(null)")?"":sKeyId1List;
		info("sKeyId1List",sKeyId1List);
		sKeyId2List = sKeyId2List.equals("(null)")?"":sKeyId2List;
		sKeyId3List = sKeyId3List.equals("(null)")?"":sKeyId3List;

		if(sReportId.length()==0
				|| sReportVersionId.length()==0
				|| sSDCIdList.length()==0){
			error("One or more properties are missing (ReportId and/or ReportVersionId and/or SDCId)");
			info(new StringBuilder("sReportId = ").append(sReportId).append(", sReportVersionId = ").append(sReportVersionId).append(", sSDCIdList = ").append(sSDCIdList).toString());
			throw new SapphireException();
		}

		if(!fileType.equalsIgnoreCase("PDF") && !fileType.equalsIgnoreCase("XLS") && !fileType.equalsIgnoreCase("HTML")){
			error("Invalid generation format. Format must be PDF, HTML or XLS.");
			throw new SapphireException();
		}

		String sdcid = sSDCIdList.split(";")[0];
		nbrOfPK = getNumberOfPK(sdcid);

		info("sKeyId1List",sKeyId1List);
		int iActualVersion = getVersion(sReportId,sReportVersionId,sKeyId1List,sKeyId2List,sKeyId3List,sSDCIdList);

		if(iActualVersion<0){
			error(error);
			throw new SapphireException();
		}

		try{
			//Add Report Version
			String ActionName="AddReportVersion";
			ActionBlock ab=new ActionBlock();
			ab.setAction(ActionName,"AddSDI","1");
			ab.setActionProperty(ActionName,"sdcid","ReportVersion");
			ab.setActionProperty(ActionName,"REPORTID", sReportId);
			ab.setActionProperty(ActionName,"REPORTVERSIONID", sReportVersionId);
			ab.setActionProperty(ActionName,"VERSION", Integer.toString(++iActualVersion));

			//Process Action Blocks
			ap.processActionBlock(ab);

			String sNewReportVersionId = ab.getActionProperty(ActionName, "newkeyid1");

			props.setProperty("reportnumber", sNewReportVersionId);

			ab=new ActionBlock();
			String [] sKey1Tab = sKeyId1List.split(";");
			String [] sKey2Tab = sKeyId2List.split(";");
			String [] sKey3Tab = sKeyId3List.split(";");
			
			/**
			 * ------------------------------------------------------
			 * Add cancel reason to reports (S-WW-5002-R-COA-COF or S-WW-5002-R-COA-COFP or B-NZ-LAB_REPORT or ID2-COA-Report or APC_COA_REPORT)
			 * ------------------------------------------------------
			 * 
			 * @author Said MOJEMMI
			 * @version 1.0 Copyright: Copyright (c) 2016
			 * @throws SapphireException
			 */
			
			if(sReportId.equals("S-WW-5002-R-COA-COF") || sReportId.equals("S-WW-5002-R-COA-COFP") || sReportId.equals("B-NZ-LAB_REPORT")
					|| sReportId.equals("ID2-COA-Report") || sReportId.equals("APC_COA_REPORT")){
				
				String sCancelReason = (String)props.get("cancelreason");

				for(int i=0;i<sKey1Tab.length;i++){
					
					StringBuilder sbCancelReason = new StringBuilder();
					sbCancelReason.append("SELECT rvi.U_REPVERITEMID, ");
					sbCancelReason.append("  rvi.u_sdcid, ");
					sbCancelReason.append("  rvi.u_keyid1, ");
					sbCancelReason.append("  rv.U_REPORTVERSIONID, ");
					sbCancelReason.append("  rv.REPORTID, ");
					sbCancelReason.append("  rv.REPORTVERSIONID, ");
					sbCancelReason.append("  rv.VERSION ");
					sbCancelReason.append("FROM u_repveritem rvi ");
					sbCancelReason.append("JOIN u_reportversion rv ");
					sbCancelReason.append("ON rv.u_reportversionid = rvi.u_reportversionid ");
					sbCancelReason.append("JOIN ");
					sbCancelReason.append("  (SELECT rvi.u_sdcid, ");
					sbCancelReason.append("    rvi.u_keyid1, ");
					sbCancelReason.append("    rv.REPORTID, ");
					sbCancelReason.append("    rv.REPORTVERSIONID, ");
					sbCancelReason.append("    MAX(CONVERT(int, rv.VERSION)) maxversion ");
					sbCancelReason.append("  FROM u_repveritem rvi, ");
					sbCancelReason.append("    u_reportversion rv ");
					sbCancelReason.append("  WHERE rv.u_reportversionid = rvi.u_reportversionid ");
					sbCancelReason.append("  AND rv.reportid            = '");
					sbCancelReason.append(sReportId);
					sbCancelReason.append("'  AND rv.reportversionid     = '");
					sbCancelReason.append(sReportVersionId);
					sbCancelReason.append("'  AND rvi.u_keyid1           = '");
					sbCancelReason.append(sKey1Tab[i]);
					sbCancelReason.append("'  GROUP BY rvi.u_sdcid, ");
					sbCancelReason.append("    rvi.u_keyid1, ");
					sbCancelReason.append("    rv.REPORTID, ");
					sbCancelReason.append("    rv.REPORTVERSIONID ");
					sbCancelReason.append("  ) maxversion ");
					sbCancelReason.append("ON maxversion.REPORTID         = rv.REPORTID ");
					sbCancelReason.append("AND maxversion.REPORTVERSIONID = rv.REPORTVERSIONID ");
					sbCancelReason.append("AND maxversion.u_keyid1        = rvi.u_keyid1 ");
					sbCancelReason.append("AND maxversion.maxversion      = rv.VERSION ");
					sbCancelReason.append("WHERE rv.reportid              = '");
					sbCancelReason.append(sReportId);
					sbCancelReason.append("'  AND rv.reportversionid         = '");
					sbCancelReason.append(sReportVersionId);
					sbCancelReason.append("'  AND rvi.u_keyid1               = '");
					sbCancelReason.append(sKey1Tab[i]);
					sbCancelReason.append("'");
					
					DataSet dsCancelReason = qp.getSqlDataSet(sbCancelReason.toString());
					dsCancelReason.showData();
					
					
					if(dsCancelReason.getRowCount() > 0){
						
						for(int k = 0; k < dsCancelReason.getRowCount(); k++){
							
							String sRepveritemid = dsCancelReason.getValue(k, "U_REPVERITEMID", "");
							
							String ActionNameCR = new StringBuilder("AddCancelReason").append(i).append(k).toString();
							ab.setAction(ActionNameCR,"EditSDI","1");
							ab.setActionProperty(ActionNameCR,"sdcid","RepVerItem");
							ab.setActionProperty(ActionNameCR,"keyid1", sRepveritemid);
							ab.setActionProperty(ActionNameCR,"cancelreason", sCancelReason);
							
							//Process Action Blocks
							ap.processActionBlock(ab);
						}
					
					}
				}
			}
				
			//End

			//Add Report Version Items
			for(int i=0;i<sKey1Tab.length;i++){
				String ActionName2 = new StringBuilder("AddReportVersionItem").append(i).toString();
				ab.setAction(ActionName2,"AddSDI","1");
				ab.setActionProperty(ActionName2,"sdcid","RepVerItem");
				ab.setActionProperty(ActionName2,"U_REPORTVERSIONID", sNewReportVersionId);
				ab.setActionProperty(ActionName2,"U_SDCID", sdcid);
				ab.setActionProperty(ActionName2,"U_KEYID1", sKey1Tab[i]);
				if(nbrOfPK > 1 && sKey2Tab.length==sKey1Tab.length && !sKey2Tab[i].equalsIgnoreCase("undefined")){
					ab.setActionProperty(ActionName2,"U_KEYID2", sKey2Tab[i]);
				}
				if(nbrOfPK > 2 && sKey3Tab.length==sKey1Tab.length && !sKey3Tab[i].equalsIgnoreCase("undefined")){
					ab.setActionProperty(ActionName2,"U_KEYID3", sKey3Tab[i]);
				}
			}
			
			String sConnect = connectionInfo.getConnectionId().replace("|", "_");
			
			Logger.logInfo("yb cnx : "+sConnect);
			
			String fileName = new StringBuilder(getNBame(sReportId, sReportVersionId)).append("_").append(sConnect).append(".").append(fileType.toLowerCase()).toString();
			if(fileName.length()==0){
				throw new SapphireException();
			}

			Logger.logInfo("yb: "+fileName);
			
			//Generate Report
			String ActionName3="GenerateReport";
			ab.setAction(ActionName3,"GenerateReport","1");
			ab.setActionProperty(ActionName3,"destination","file");
			ab.setActionProperty(ActionName3,"filename", fileName);
			ab.setActionProperty(ActionName3,"filetype", fileType);
			ab.setActionProperty(ActionName3,"reportid", sReportId);
			ab.setActionProperty(ActionName3,"reportversionid", sReportVersionId);
			ab.setActionProperty(ActionName3,"keyid1", sKeyId1List);
			ab.setActionProperty(ActionName3,"keyid2", sKeyId2List);
			ab.setActionProperty(ActionName3,"keyid3", sKeyId3List);
			ab.setActionProperty(ActionName3,"reportnumber", sNewReportVersionId);
			
			Logger.logInfo(sKeyId1List); //
			
			if(hmParams.size() != 0)
				ab.setActionProperties(ActionName3, hmParams);
			ab.setActionProperty(ActionName3,"sdcid", sSDCIdList);


			//Process Action Blocks
			ap.processActionBlock(ab);

			//get new report Id.
			//String sNewReportId = ab.getActionProperty(ActionName, "newkeyid1");

			ab = new ActionBlock();
			//Add Attachment
			String ActionName4="AddSDIAttachment";
			ab.setAction(ActionName4,"AddSDIAttachment","1");
			ab.setActionProperty(ActionName4,"sdcid","ReportVersion");
			ab.setActionProperty(ActionName4,"keyid1", sNewReportVersionId);
			ab.setActionProperty(ActionName4,"filename", fileName);
			ab.setActionProperty(ActionName4,"type", "R");
			ab.setActionProperty(ActionName4,"description", fileName.substring(fileName.lastIndexOf(File.separator)));
			
			//Send Mail
			if(bNeedEMail){

				DataSet dsListOfReceiver = getLinkedMails(sKeyId1List, sdcid);
				if(dsListOfReceiver.getRowCount()==0){
					error("No (common) report contacts are defined for selected item(s), or a contact is linked twice for the same analysis.");
					throw new SapphireException();
				}

				String sSenderMail = qp.getSqlDataSet(
						new StringBuilder("SELECT email FROM sysuser WHERE sysuserid='")
						.append(connectionInfo.getSysuserId()).append("' ").toString()
						)
					.getValue(0, "email", "");
				if(sSenderMail.length()==0){
					error(new StringBuilder("No EMail address was found for ").append(connectionInfo.getSysuserName()).toString());
					throw new SapphireException();
				}

				String sListOfReceiver = dsListOfReceiver.getColumnValues("email", ";");

				//To (un)comment if the Send To & Copy To field must (not) be treated by this action
				{
					HashMap hmFilter = new HashMap();
					hmFilter.put("sent_to", "Y");
					sListOfReceiver = dsListOfReceiver.getFilteredDataSet(hmFilter).getColumnValues("email", ";");
					hmFilter.clear();
					hmFilter.put("copy_to", "Y");
					String sListOfCopy = dsListOfReceiver.getFilteredDataSet(hmFilter).getColumnValues("email", ";");
					if(sListOfReceiver.length()==0 && sListOfCopy.length()==0){
						error("No receiver (To and CC) are defined.");
						throw new SapphireException();
					}

					String ActionName5="SendMail";
					ab.setAction(ActionName5,"SendMail","1");
					ab.setActionProperty(ActionName5,"address",sListOfReceiver);
					ab.setActionProperty(ActionName5,"from", sSenderMail);
					ab.setActionProperty(ActionName5,"message", new StringBuilder("Reports concerning items ").append(sKeyId1List).append(" of type ").append(sdcid).toString());
					ab.setActionProperty(ActionName5,"subject", "Report from LIMS Application.");
					ab.setActionProperty(ActionName5,"filename", fileName);
					ab.setActionProperty(ActionName5,"cc", sListOfCopy);

				}

			}
			props.put("filetype", fileType);
			props.put("displaytype", fileType);
			//Process Action Blocks
			ap.processActionBlock(ab);

			outputSuccessMessage.append("<BR><a href='rc?command=ViewAttachment&sdcid=ReportVersion&keyid1=")
								.append(sNewReportVersionId).append("&attachmentnum=1' target='_blank'>View Document");

			props.setProperty("successoutputmsg",outputSuccessMessage.toString());


		}
		catch(ActionException ae){
			exception(ae);
			throw new SapphireException();
		}

		info("----------------- ACTION VersionReport END ----------------");
	}

	private void error(String msg) {
		info(msg);
		setError(msg);
	}

	private void exception(Exception e) {
		info(e.getMessage());
		e.printStackTrace();
		setError(e.getMessage());
	}

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * @param String msg le message
	 */
	private void info(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
		//System.out.println(msg);
	}

	private void info(String title,String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(title).append(" = ").append(msg).toString());
		//System.out.println(msg);
	}

	private int getVersion(String sReportId, String sReportVersionId, String sKeyId1List, String sKeyId2List, String sKeyId3List, String sdcid){

		while(sKeyId1List.endsWith(";")){
			sKeyId1List = sKeyId1List.substring(0, sKeyId1List.length()-1);
		}
		while(sKeyId2List.endsWith(";")){
			sKeyId2List = sKeyId2List.substring(0, sKeyId2List.length()-1);
		}
		while(sKeyId3List.endsWith(";")){
			sKeyId3List = sKeyId3List.substring(0, sKeyId3List.length()-1);
		}

		String [] keyid1 = sKeyId1List.split(";");
		info("sKeyId1List",sKeyId1List);
		String [] keyid2 = sKeyId2List.split(";");
		String [] keyid3 = sKeyId3List.split(";");

		if( keyid2.length>1 && keyid1.length!=keyid2.length || keyid3.length>1 && keyid1.length!=keyid3.length ){
			error = new StringBuilder("Number of items id are not conform.\n")
			.append("Number of keyid1 = ").append(keyid1.length).append("\n")
			.append("Number of keyid2 = ").append(keyid2.length).append("\n")
			.append("Number of keyid3 = ").append(keyid3.length).append("\n").toString();
			return -1;
		}
		else if(keyid1.length==0 || (keyid1.length==0 && keyid2.length==0 && keyid3.length==0) ){
			return 0;
		}

		DataSet dsReportKeyIds = new DataSet();
		dsReportKeyIds.addColumnValues("u_keyid1", DataSet.STRING, sKeyId1List, ";");
		if(nbrOfPK > 1 && sKeyId2List.length()>=1 && keyid2.length!=0){
			dsReportKeyIds.addColumnValues("u_keyid2", DataSet.STRING, sKeyId2List, ";");
		}
		if(nbrOfPK > 2 && sKeyId3List.length()>=1 && keyid3.length!=0){
			dsReportKeyIds.addColumnValues("u_keyid3", DataSet.STRING, sKeyId3List, ";");
		}
		dsReportKeyIds.setString(-1, "u_sdcid", sdcid);

		DataSet dsOldRVI = qp.getSqlDataSet(
				new StringBuilder("SELECT rv.u_reportversionid, CONVERT(int, rv.version) version, rvi.u_sdcid, rvi.u_keyid1, rvi.u_keyid2, rvi.u_keyid3 ")
				.append("FROM u_reportversion rv, u_repveritem rvi ")
				.append("WHERE rv.u_reportversionid = rvi.u_reportversionid ")
				.append("AND rv.reportid = '").append(sReportId).append("' ")
				.append("AND rv.reportversionid = '").append(sReportVersionId).append("' ")
				.append("AND rvi.u_reportversionid IN ")
				.append("(SELECT DISTINCT rvi2.u_reportversionid ")
				.append("FROM u_repveritem rvi2 ")
				.append("WHERE rvi2.u_sdcid = '").append(sdcid).append("' ")
				.append("AND rvi2.u_keyid1 = '").append(keyid1[0]).append("' ")
				.append(!(nbrOfPK > 1) || keyid2[0].length()==0?"":new StringBuilder("AND rvi2.u_keyid2 = '").append(keyid2[0]).append("' "))
				.append(!(nbrOfPK > 2) || keyid3[0].length()==0?"":new StringBuilder("AND rvi2.u_keyid3 = '").append(keyid3[0]).append("' "))
				.append(") ").toString());

		info("dsOldRVI :");
		dsOldRVI.showData();

		if(dsOldRVI.getRowCount()==0){
			return 0;
		}
		else{
			dsOldRVI.sort("version D");

			ArrayList alGroupByReportVersionId = dsOldRVI.getGroupedDataSets("u_reportversionid");
			for(Iterator it = alGroupByReportVersionId.iterator();it.hasNext();){
				DataSet dsExistVersion = (DataSet)it.next();

				if(dsExistVersion.getRowCount() != dsReportKeyIds.getRowCount()){
					continue;
				}
				else{
					boolean isEqual = true;
					for(int i=0;i<dsExistVersion.getRowCount();i++){

						dsExistVersion.sort("u_keyid1 A,u_keyid2 A,u_keyid3 A, u_sdcid A");
						dsReportKeyIds.sort("u_keyid1 A,u_keyid2 A,u_keyid3 A, u_sdcid A");

						info("Apres sort : ");

						info("dsExistVersion : ");
						dsExistVersion.showData();
						info("dsReportKeyIds : ");
						dsReportKeyIds.showData();

						if(!dsExistVersion.getValue(i, "u_keyid1", "").equals(dsReportKeyIds.getValue(i, "u_keyid1", ""))
								|| !dsExistVersion.getValue(i, "u_keyid2", "").equals(dsReportKeyIds.getValue(i, "u_keyid2", ""))
								|| !dsExistVersion.getValue(i, "u_keyid3", "").equals(dsReportKeyIds.getValue(i, "u_keyid3", ""))
								|| !dsExistVersion.getValue(i, "u_sdcid", "").equals(dsReportKeyIds.getValue(i, "u_sdcid", ""))){
							isEqual = false;
						}
					}
					if(isEqual){
						return Integer.parseInt(dsExistVersion.getValue(0, "version", "1"));
					}
					else{
						continue;
					}
				}
			}
		}
		return 0;
	}

	private String getNBame(String reportId, String reportVersion){
		SimpleDateFormat fmt = new SimpleDateFormat("yyMMdd_HHmmss");
		Date now = new Date();
		String chemin= qp.getSqlDataSet("SELECT value FROM u_variables WHERE u_variablesid='StockageRapport' ").getValue(0, "value", "");

		if(chemin.length()==0){
			error("Variable 'StockageRapport' in the variable SDC can't be found to export reports.");
			return "";
		}

		String finalPath = new StringBuilder(chemin).append(File.separator).append(reportId).append("_V").append(reportVersion).append("_").append(fmt.format(now)).toString();
		return finalPath;
	}

	/**
	 * Get mail addresses of user linked to SDI presents in list of keyid1 (sKeyId1List, each value separated by ';') for the specified sdcid.
	 * The target SDC is ReportContact (u_reportcontact)
	 * @param sKeyId1List
	 * @param sdcid
	 * @return A concatened list of mail, separate by semi-colon (;)
	 */
	private DataSet getLinkedMails(String sKeyId1List, String sdcid){
		String sSQLKeyid1List = sKeyId1List.replaceAll(";", "','");
		DataSet dsComonUsers = qp.getSqlDataSet(
				new StringBuilder("SELECT userid, email, sent_to, copy_to  ")
				.append("FROM u_reportcontact, sysuser  ")
				.append("WHERE userid IN  ")
				.append("    ( SELECT userid  ")
				.append("    FROM u_reportcontact  ")
				.append("    WHERE u_keyid1 IN ('").append(sSQLKeyid1List).append("')  ")
				.append("    GROUP BY userid HAVING COUNT(*) = ").append(sKeyId1List.split(";").length).append(") ")
				.append("AND u_keyid1 IN ('").append(sSQLKeyid1List).append("') ")
				.append("AND u_sdcid = '").append(sdcid).append("' ")
				.append("AND userid=sysuserid ")
				.append("AND email IS NOT NULL ")
				.append("GROUP BY userid, email, sent_to, copy_to ").toString());
		info("dsComonUsers : ");
		dsComonUsers.showData();

		return dsComonUsers;
	}

	final int getNumberOfPK(String sdcId){
		DataSet dsNumberOfPK = qp.getSqlDataSet(
				new StringBuilder("SELECT count(*) nbr_pk, sys.tableid ")
				.append("FROM syscolumn sys, sdc ")
				.append("WHERE sdc.tableid=sys.tableid ")
				.append("AND pkflag='Y' ")
				.append("AND sdcid='").append(sdcId).append("' ")
				.append("GROUP BY sys.tableid ").toString());
		info(new StringBuilder("Number ok PK for ").append(sdcId).toString());
		dsNumberOfPK.showData();
		return dsNumberOfPK.getInt(0, "nbr_pk", 1);
	}

}

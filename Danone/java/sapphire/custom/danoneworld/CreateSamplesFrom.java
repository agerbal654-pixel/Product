// Package
package sapphire.custom.danoneworld;

// Imports
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
import sapphire.xml.PropertyListCollection;

/**
 * Action to Create Samples From another Sample
 * @author Alexandre MAIRE
 * @version 2016/01/11
*/
public class CreateSamplesFrom extends BaseAction{

	public void processAction(PropertyList props) throws SapphireException{
    	Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" START...");
		// Variables
        String sNbSubject 		= (String) props.getProperty("nbsubject", "");
        String sSites			= (String) props.getProperty("site", "");
        String tabSites[]		= sSites.split(";");
        String sKeyId1			= (String) props.getProperty("keyid1", "");
        String sSendBulletinTo	= (String) props.getProperty("sendBulletinTo", "");
        String sRequestorid	= (String) props.getProperty("requestorid", "");
        
        
        

        int iNbSubject = Integer.parseInt(sNbSubject);

        PropertyList UTRECHTPolicy = this.getConfigurationProcessor().getPolicy("UTRECHTPolicy", "Custom");
		PropertyList PLCreateSamplesFrom = UTRECHTPolicy.getPropertyList("createsamplesfrom");

		PropertyListCollection PLCCopyColumns = PLCreateSamplesFrom.getCollection("copy");
		ArrayList<String> alCopyColumns = new ArrayList<String>();
		for(int i = 0; i < PLCCopyColumns.size(); i++){
			alCopyColumns.add(((PropertyList)PLCCopyColumns.get(i)).getProperty("column"));
		}

		PropertyListCollection PLCDefaultColumns = PLCreateSamplesFrom.getCollection("default");
		HashMap<String,String> hmDefaultColumn = new HashMap<String,String>();
		for(int i = 0; i < PLCDefaultColumns.size(); i++){
			hmDefaultColumn.put(((PropertyList)PLCDefaultColumns.get(i)).getProperty("column"),((PropertyList)PLCDefaultColumns.get(i)).getProperty("value"));
		}

		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append("SELECT s2.s_sampleid\n");
		sbQuery.append(getSelectClause("s2", alCopyColumns)).append("\n");
		sbQuery.append("FROM S_SAMPLE S JOIN S_SAMPLE S2 ON S.U_SUBJECTID = S2.U_SUBJECTID\n");
		sbQuery.append("where s.s_sampleid = '").append(sKeyId1).append("'\n");
		sbQuery.append("order by s2.s_sampleid");// Mantis 0023226
		DataSet dsSampleBatch = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		Logger.logInfo(this.getClass().getSimpleName(), "dsSampleBatch.showData() : "+dsSampleBatch.getRowCount());
		dsSampleBatch.showData();
		
		ActionBlock ab = new ActionBlock();

		for(int h=0; h<tabSites.length; h++){
			String sCurrentSite = tabSites[h];
			for(int i = 0; i < iNbSubject; i++){
				String sActionName = "AddSample-"+h+"-"+i;
				ab.setAction(sActionName, "AddSDI", "1");
				ab.setActionProperty(sActionName, "sdcid", "Sample");
				ab.setActionProperty(sActionName, "u_studysiteid", sCurrentSite);
				ab.setActionProperty(sActionName, "createby", sRequestorid);
				ab.setActionProperty(sActionName, "securityuser", sRequestorid);
				for(String sColumn : hmDefaultColumn.keySet()){ //Default value
					ab.setActionProperty(sActionName, sColumn, hmDefaultColumn.get(sColumn));
				}
				for(String sColumn : alCopyColumns){ //Copy Value
					ab.setActionProperty(sActionName, sColumn, dsSampleBatch.getColumnValues(sColumn, ";"));
				}
				ab.setActionProperty(sActionName, "copies", dsSampleBatch.getRowCount()+"");
			}
		}
		
		this.getActionProcessor().processActionBlock(ab);

		DataSet dsNewSample = new DataSet();
		dsNewSample.addColumn("s_sampleid", DataSet.STRING);
		for(int i = 0; i < ab.getActionCount(); i++){
			String[] stNewKeyId1 = ab.getActionProperty(i, "newkeyid1").split(";");
			for(int j = 0; j < stNewKeyId1.length; j++){
				int newRow = dsNewSample.addRow();
				dsNewSample.setString(newRow, "s_sampleid", stNewKeyId1[j]);
			}
		}

		props.setProperty("newkeyid1", dsNewSample.getColumnValues("s_sampleid", ";"));
		
		/*
		String sFrom = "System User";		
		String sObject = new StringBuffer("Copy to Site: ").append(sSites.replaceAll(";", ",")).toString();
		
		StringBuffer sbBulletinBody = new StringBuffer();
		*/int iNumSampleCreated = dsNewSample.getRowCount();
		
		sbQuery = new StringBuilder();
		sbQuery.append("SELECT s_studysite.s_studysiteid, department.departmentdesc sitename ");
		sbQuery.append("FROM s_studysite JOIN department On department.departmentid = s_studysite.departmentid ");
		sbQuery.append("WHERE s_studysite.s_studysiteid IN ('").append(sSites.replaceAll(";", "','")).append("') ");
		sbQuery.append("order by sitename asc");
		DataSet dsSiteName = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		Logger.logInfo(this.getClass().getSimpleName(), "dsSiteName.showData() : "+dsSiteName.getRowCount());
		dsSiteName.showData();
		String sSiteName = OpalUtil.getUniqueValues(dsSiteName.getColumnValues("sitename", ", "),";");
		
		sbQuery = new StringBuilder();
		sbQuery.append("SELECT s_sampleid,  u_subjectid ");
		sbQuery.append("FROM s_sample  ");
		sbQuery.append("WHERE s_sampleid IN ('").append(dsNewSample.getColumnValues("s_sampleid", "','")).append("') ");
		DataSet dsSubjectid = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		Logger.logInfo(this.getClass().getSimpleName(), "dsSubjectid.showData() : "+dsSubjectid.getRowCount());
		dsSubjectid.showData();
		
		String sSubjectId = OpalUtil.getUniqueValues(dsSubjectid.getColumnValues("u_subjectid", ";"),";");
		
		sendEmail(sSubjectId,sSendBulletinTo,sSites,iNumSampleCreated ,sNbSubject,sSiteName);

		Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" END...");
	}

	private String getSelectClause(String sTable, ArrayList<String> alColumns){

		StringBuilder sbSelect = new StringBuilder();
		if(alColumns.size() > 0){
			for(String sColumn : alColumns){
				sbSelect.append(",").append(sTable).append(".").append(sColumn);
			}
		}

		return sbSelect.toString();
	}
	
	/**
	 * Send bulletin with a link to the report CALISampleListing generated in folder defined in Variable PrintLabelDirectory
	 * @throws SapphireException
	 */
	private void sendEmail(String sSubjectids,String sSendBulletinTo,String sSites, int iNumSampleCreated,String sNbSubject,String sSiteName) throws SapphireException{
		Logger.logInfo("CreateSamplesFrom"," Action CreateSamplesFrom method sendEmail START");
				
		String sReportid="CALISampleListing";
		SimpleDateFormat fmt = new SimpleDateFormat("yyMMdd_HHmmss");
		Date now = new Date();
		
		DataSet dsReportPath = this.getQueryProcessor().getSqlDataSet("SELECT value, u_variablesid FROM u_variables WHERE u_variablesid = 'PrintLabelDirectory' ");
		Logger.logDebug("CreateSamplesFrom",new StringBuffer("*****CUSTOM INFO dsReportPath\n").append(dsReportPath).toString());

		String sChemin = dsReportPath.getValue(0, "value", "");
		if(sChemin.length() == 0) {
			throw new SapphireException(getTranslationProcessor().translate("Please, set variable PrintLabelDirectory."));
		}
		String sFileName= new StringBuffer("").append(fmt.format(now)).append("_").append(sReportid).append(".xls").toString();
		String sFinalPath = new StringBuilder(sChemin).append(File.separator).append(sFileName).toString();
		
		PropertyList pl = new PropertyList();
		pl.setProperty("destination", "file");
		pl.setProperty("filename",sFinalPath);
		pl.setProperty("filetype","xls");
		pl.setProperty("reportid", "CALISampleListing");
		pl.setProperty("reportversionid","1");
		pl.setProperty("subjects",sSubjectids);
		this.getActionProcessor().processAction("GenerateReport", "1", pl);
		
		
		StringBuffer sbBulletinBody = new StringBuffer();
		sbBulletinBody.append("Dear,<br />");
		sbBulletinBody.append("Please be informed that your ");
		sbBulletinBody.append(iNumSampleCreated);
		sbBulletinBody.append(" samples have been created for the ");
		sbBulletinBody.append(sNbSubject);
		sbBulletinBody.append(" subjects for the ");
		sbBulletinBody.append(sSiteName);
		sbBulletinBody.append(" sites.<br />");
		sbBulletinBody.append("Please find the details of created sample in attachment. <br />");
		//sbBulletinBody.append("<a href=\"file://").append(sFinalPath).append("\" title=\"").append(sFileName).append("\">").append(sFinalPath).append("</a><br />");
		sbBulletinBody.append("Best Regards,<br />");
		sbBulletinBody.append("CALI Team.");
		
		
		StringBuffer sbSQL=new StringBuffer("");
		sbSQL.append("SELECT sysuser.email from sysuser where sysuserid='").append(sSendBulletinTo).append("' ");
		DataSet dsEmailUser=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		//String sFrom = "System User";		
		String sObject = new StringBuffer("Copy to Site: ").append(sSites.replaceAll(";", ",")).toString();
		
		pl = new PropertyList();
		pl.setProperty("from", dsEmailUser.getValue(0,"email", ""));
		pl.setProperty("address",dsEmailUser.getValue(0,"email", ""));
		pl.setProperty("subject",sObject);
		pl.setProperty("message",sbBulletinBody.toString());
		pl.setProperty("filename",sFinalPath);
		pl.setProperty("mailformat","html");
		this.getActionProcessor().processAction("SendMail", "1", pl);
		
	
		Logger.logInfo("CreateSamplesFrom"," Action CreateSamplesFrom method sendEmail END");
	}
}
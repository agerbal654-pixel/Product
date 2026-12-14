package sapphire.custom.danoneworld;

import java.io.File;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.action.EditSDI;
import sapphire.action.GenerateReport;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class SendQNMail extends BaseAction {


	DataSet dsIncidentInfo=null;
	String sFullFilePath="";
	@Override
	public void processAction(PropertyList properties) throws SapphireException {
		try{
			Logger.logDebug(this.getClass().getSimpleName(), "******CUSTOM SendQNMail Start ...");
			String sIncidentid = properties.getProperty("incidentid","");
			String sSendnewqn = properties.getProperty("sendnewqn","N");//property to check if the action run since button "Send New QN" 
			if(sIncidentid.equals("")){
				throw new SapphireException("Input properties is empty.");
				
			}
			
			getIncidentInfo(sIncidentid);

			String sFromCurrentUser=getUserEmail();			
	
			updateIncident(sIncidentid);
			
			generateCSVFile(sIncidentid, sSendnewqn);
			
			generateReportQualityNotification(sIncidentid);
			
			sendReportByMail(sFromCurrentUser);
			
		}catch (SapphireException se) {
			Logger.logError(this.getClass().getSimpleName(),new StringBuffer("SapphireException - ").append(se.getMessage()).toString());
			throw new SapphireException(this.getClass().getSimpleName(),(new StringBuffer("SapphireException - ").append(se.getMessage())).toString());
		}
		catch (Exception e) {
			Logger.logError(this.getClass().getSimpleName(),new StringBuffer("Exception - ").append(e.getMessage()).toString());
			throw new SapphireException(this.getClass().getSimpleName(),(new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}finally{
			try{
				if(!sFullFilePath.equals("")){
					//Delete the file
					File fTemp = new File(sFullFilePath);
					if (fTemp.exists()) {
						fTemp.delete();
						Logger.logInfo(this.getClass().getSimpleName(),new StringBuffer("Temporary file ").append(sFullFilePath).append(" deleted.").toString());
					}
				}
			}catch(Exception e){
				Logger.logInfo(this.getClass().getSimpleName(),new StringBuffer("Error when deleting the file ").append(sFullFilePath).toString());
			}
		}
		Logger.logInfo(this.getClass().getSimpleName(), "******CUSTOM SendQNMail End ...");
	}

	/**
	 * Get information on Incident
	 * @param sIncidentsInfo
	 * @throws SapphireException
	 */
	private void getIncidentInfo(String sIncidentid) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method getIncidentInfo START -------------------");

		StringBuffer sbSQL=new StringBuffer("");
		sbSQL.append("SELECT incident.incidentid, incident.u_qnstatus, incident.u_toqn , incident.u_ccqn, ");
		sbSQL.append("incident.u_subjectqn, incident.u_bodyqn  ");
		sbSQL.append("FROM incident ");
		sbSQL.append("WHERE incident.incidentid ='").append(sIncidentid).append("' ");

		dsIncidentInfo=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		Logger.logDebug(this.getClass().getSimpleName(),new StringBuffer("*****CUSTOM INFO dsIncidentInfo\n").append(dsIncidentInfo).toString());

		if( dsIncidentInfo.getValue(0,"u_toqn","").equals("")){
			throw new SapphireException("The column \"To\" is empty. Action aborted.");
		}


		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method getIncidentInfo END -------------------");
	}


	/**email of current user
	 * @throws SapphireException
	 */
	private String getUserEmail() throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method getUserEmail START -------------------");

		StringBuilder sbQueryForEmail =new StringBuilder();
		sbQueryForEmail.append("SELECT ");
		sbQueryForEmail.append("	COALESCE(EMAIL, ");
		sbQueryForEmail.append("	'donoteply@labvantage.com') EMAIL ");
		sbQueryForEmail.append("FROM ");
		sbQueryForEmail.append("	SYSUSER ");
		sbQueryForEmail.append("WHERE ");
		sbQueryForEmail.append("	SYSUSERID = '?'");
		DataSet dsEmailQuery = this.getQueryProcessor().getSqlDataSet(sbQueryForEmail.toString().replace("?",connectionInfo.getSysuserId()));
		String sFrom = dsEmailQuery.getValue(0, "EMAIL");

		Logger.logDebug(this.getClass().getSimpleName(),new StringBuffer("*****CUSTOM INFO sFrom =").append(sFrom).toString());

		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method getUserEmail END -------------------");
		return sFrom;
	}

	/**
	 * Generate the Report "QualityNotification"
	 * @param sIncidentid
	 * @param sFrom
	 * @throws SapphireException
	 */
	private void  generateReportQualityNotification(String sIncidentid) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method generateReportQualityNotification START -------------------");

		
		
		String sFullFileName = "QualityNotification_" + sIncidentid;
		String tmpDir = System.getProperty("java.io.tmpdir");
		sFullFilePath = new StringBuilder(tmpDir).append(File.separator).append(sFullFileName).append(".pdf").toString();
		
		Logger.logInfo(this.getClass().getSimpleName(),new StringBuffer("Current file full  : " ).append(sFullFilePath).toString());
		
		PropertyList plPropsReport = new PropertyList();
		plPropsReport.setProperty(GenerateReport.PROPERTY_REPORTID, "QualityNotification");
		plPropsReport.setProperty(GenerateReport.PROPERTY_REPORTVERSIONID, "1");
		plPropsReport.setProperty(GenerateReport.PROPERTY_FILETYPE, "PDF");
		plPropsReport.setProperty(GenerateReport.PROPERTY_FILENAME, sFullFilePath);
		plPropsReport.setProperty(GenerateReport.PROPERTY_DESTINATION, "file");
		plPropsReport.setProperty("sdcid", "LV_Incdt");
		plPropsReport.setProperty("keyid1", sIncidentid);

		this.getActionProcessor().processAction(GenerateReport.ID, GenerateReport.VERSIONID, plPropsReport);

		File fTemp1 = new File(sFullFilePath);
		if (fTemp1.exists()) {
			Logger.logInfo(this.getClass().getSimpleName(),new StringBuffer("Temporary file ").append(sFullFilePath).append(" exists.").toString());
		} else {
			Logger.logError(this.getClass().getSimpleName(),new StringBuffer("Temporary file ").append(sFullFilePath).append(" doesn't exist.").toString());
			throw new SapphireException("Error during generate report \"QualityNotification\".");
		}
	

		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method generateReportQualityNotification END -------------------");	
		
	}
	
	/**
	 * Update Incident info : QNStatus, u_sendqnby and u_sendqndate
	 * @param sIncidentid
	 * @throws SapphireException
	 */
	private void updateIncident(String sIncidentid) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method updateIncident START -------------------");	
		
		PropertyList plEditIncdt = new PropertyList();
		plEditIncdt.setProperty(EditSDI.PROPERTY_SDCID	, "LV_Incdt");
		plEditIncdt.setProperty(EditSDI.PROPERTY_KEYID1	, sIncidentid);
		if (dsIncidentInfo.getValue(0,"u_qnstatus","").equals("10")) {
			plEditIncdt.setProperty("u_qnstatus", "20");
		}
		plEditIncdt.setProperty("u_sendqnby"	, connectionInfo.getSysuserId());
		plEditIncdt.setProperty("u_sendqndate" , "N");

		this.getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, plEditIncdt);

		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method updateIncident END -------------------");	
	}
	
	
	/**
	 * Generate CSV files
	 * @param sIncidentid
	 * @throws SapphireException
	 */
	private void generateCSVFile(String sIncidentid, String sSendnewqn) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method generateCSVFile START -------------------");	
		
		
		PropertyList plGenFile= new PropertyList();
		plGenFile.setProperty("keyid1", sIncidentid);
		plGenFile.setProperty("sendnewqn", sSendnewqn);
		
		this.getActionProcessor().processAction("GenerateFileSendQN", "1", plGenFile);

		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method generateCSVFile END -------------------");	
	}
	
	/**
	 * Send mail with the information on the Incident
	 * @param sFullFileName
	 * @param sFrom
	 * @throws SapphireException
	 */
	private void sendReportByMail(String sFrom) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method sendReportByMail START -------------------");
		
		String sSubject = dsIncidentInfo.getValue(0,"u_subjectqn","");
		String sCc = dsIncidentInfo.getValue(0,"u_ccqn","");
		String sTo = dsIncidentInfo.getValue(0,"u_toqn","");
		String sBody = dsIncidentInfo.getValue(0,"u_bodyqn","");

		PropertyList plPropsSendMail = new PropertyList();
		plPropsSendMail.setProperty("from", sFrom);
		plPropsSendMail.setProperty("to", sTo);
		plPropsSendMail.setProperty("subject", sSubject);
		plPropsSendMail.setProperty("message", sBody);
		plPropsSendMail.setProperty("mailformat", "HTML");
		plPropsSendMail.setProperty("filename", sFullFilePath);
		if(!sCc.equals(""))
			plPropsSendMail.setProperty("cc", sCc);

		this.getActionProcessor().processAction("SendMail", "1", plPropsSendMail);

				
	
		Logger.logInfo(this.getClass().getSimpleName(),"-----------------SendQNMail method sendReportByMail END -------------------");
	}
}

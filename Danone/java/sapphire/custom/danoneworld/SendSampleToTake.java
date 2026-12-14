package sapphire.custom.danoneworld;

import java.util.Date;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

public class SendSampleToTake extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		info("----------------- ACTION SendSampleToTake START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		String site = props.getProperty("site")==null?"":(String)props.getProperty("site");
		String intervall = props.getProperty("intervals")==null?"":(String)props.getProperty("intervals");
		String reportid = props.get("reportid")==null?"":(String)props.get("reportid");
		String reportversionid = props.get("reportversionid")==null?"":(String)props.get("reportversionid");

		if(site.length()==0 || intervall.length()==0 || reportid.length()==0 || reportversionid.length()==0){
			exception(new SapphireException("One or more input properties are empty."));
		}

		//Get information about Department contact
		DataSet dsRetrieved=qp.getSqlDataSet(
				new StringBuilder("SELECT sys.email AS tomail, dep.u_email AS frommail FROM department dep, sysuser sys WHERE dep.departmentid='")
				.append(site).append("' AND dep.u_contact=sys.sysuserid ").toString());
		info("dsRetrieved ");
		dsRetrieved.showData();


		//Get information about Department contact
		DataSet dsDepartmentUsers=qp.getSqlDataSet(new StringBuilder("SELECT DISTINCT ISNULL(s.u_samplecollecter,'') collector ")
		.append("FROM  departmentsysuser ds, sysuser sy, s_sample s ")
		.append("WHERE s.u_sampling_dt BETWEEN TO_DATE(to_char(from_tz(cast(sysdate as timestamp), 'Europe/Paris') at time zone (sy.timezone),'YYYY-MM-DD'),'YYYY-MM-DD')  ")
		.append("      AND  TO_DATE(to_char(from_tz(cast(sysdate+").append(intervall).append(" as timestamp), 'Europe/Paris') at time zone (sy.timezone),'YYYY-MM-DD'),'YYYY-MM-DD') ")
		.append("AND s.u_samplecollecter=sy.sysuserid  ")
		.append("AND ds.departmentid='").append(site).append("' ")
		.append("AND ds.sysuserid = sy.sysuserid ")
		.append("AND s.collectedby is null ")
		.append("AND s.collectiondt is null ").toString());
		info("dsDepartmentUsers ");
		dsDepartmentUsers.showData();

		if(dsDepartmentUsers.getRowCount()==0 || dsRetrieved.getRowCount()==0){
			info(new StringBuilder("No email return for oragnization ").append(site).append(" and/or no user (with sample collection to do) linked to this site, were found.").toString());
			info("----------------- ACTION SendSampleToTake END ----------------");
			return;
		}

		String frommail = dsRetrieved.getValue(0, "frommail", "");
		String tomail = dsRetrieved.getValue(0, "tomail", "");
		if(frommail.length()==0 || tomail.length()==0){
			error("The 'To' mail address (Organization => Email) and/or the 'From' mail address (mail of the default contact of the organization) are empty.");
		}

		String sTempPath = System.getProperty("java.io.tmpdir");
		StringBuilder totalFiles = new StringBuilder(dsDepartmentUsers.getRowCount()*40);

		try{
			for(int i=0;i<dsDepartmentUsers.getRowCount();i++){

				String sysuserId = dsDepartmentUsers.getValue(i, "collector", Integer.toString(i));
				String pathId = new StringBuilder(sTempPath).append(sysuserId).append("_").append(new Date().getTime()).append(".pdf").toString();

				String ActionName = "GenerateSampleCollection";
				ActionBlock ab=new ActionBlock();
				ab.setAction(ActionName, "GenerateReport", "1");

				//report information
				ab.setActionProperty(ActionName,"destination", "file");
				ab.setActionProperty(ActionName,"reportid", reportid);
				ab.setActionProperty(ActionName,"reportversionid", reportversionid);
				ab.setActionProperty(ActionName,"param3",sysuserId);
				ab.setActionProperty(ActionName,"param4",intervall);
				ab.setActionProperty(ActionName,"param5",site);

				//file information
				ab.setActionProperty(ActionName,"filename", pathId);
				ab.setActionProperty(ActionName,"filetype","PDF");
				if(i==0){
					totalFiles.append(pathId);
				}
				else{
					totalFiles.append(";").append(pathId);
				}
				ap.processActionBlock(ab);
			}

			String ActionName = "SendMail";
			ActionBlock ab=new ActionBlock();
			ab.setAction(ActionName, "SendMail", "1");

			//report information
			ab.setActionProperty(ActionName,"address", dsRetrieved.getValue(0, "tomail", ""));
			ab.setActionProperty(ActionName,"from", dsRetrieved.getValue(0, "frommail", ""));
			ab.setActionProperty(ActionName,"message", "");
			ab.setActionProperty(ActionName,"subject", "Sample(s) have to be collected.");
			ab.setActionProperty(ActionName,"filename", totalFiles.toString());

			ap.processActionBlock(ab);

		}
		catch(ActionException ae){
			exception(ae);
		}

		info("----------------- ACTION SendSampleToTake END ----------------");
	}

	private void error(String msg) throws SapphireException {
		info(msg);
		throw new SapphireException(msg);
	}

	private void exception(Exception e) throws SapphireException {
		info(e.getMessage());
		e.printStackTrace();
		throw new SapphireException(e.getMessage());
	}

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * @param String msg le message
	 */
	private void info(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

}

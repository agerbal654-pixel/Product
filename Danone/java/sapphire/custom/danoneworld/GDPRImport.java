/**
 * @author abounhar
 * @date 01/05/2019
 * @desc "151214_FDS_DANONE_UTRECHT_IMPORT_V3.4 section 2.2"
 * 
 * Date column must have the format dd/mm/yyyy. If format is not respected, an error appears, no specific message defined as this format is a prerequisite 
 * validateDate method not redisplayed because validation could depends of user timezone, and FRS does not request to have a clear message as the date should follow the recommended format
 */
package sapphire.custom.danoneworld;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import com.labvantage.sapphire.actions.sdi.EditSDI;
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.M18NUtil;
import sapphire.xml.PropertyList;

public class GDPRImport extends BaseAction {
	
	
	public void processAction(PropertyList properties) throws SapphireException {
		
		Logger.logInfo("GDPRImport","CUSTOM : ACTION GDPRImport START ... ");
		
		String sSubjectID = properties.getProperty("subjectid");
		String sSampleType = properties.getProperty("sampletype");
		String sDisposalTargetDT = properties.getProperty("disposaltargetdt");
		String sConsentType1 = properties.getProperty("consenttype1");
		String sConsentType2 = properties.getProperty("consenttype2");
		String sConsentType3 = properties.getProperty("consenttype3");
		
		checkEmptyCell(sSubjectID,sSampleType,sDisposalTargetDT,sConsentType1,sConsentType2,sConsentType3);
		//sDisposalTargetDT = validateDate(sDisposalTargetDT);
		checkSubjectId(sSubjectID);
		checkSampleType(sSampleType);
		checkConsentType(sConsentType1, sSubjectID);
		checkConsentType(sConsentType2, sSubjectID);
		checkConsentType(sConsentType3, sSubjectID);
		
		StringBuilder sbQuerySampleToEdit = new StringBuilder();
		sbQuerySampleToEdit.append("SELECT ");
		sbQuerySampleToEdit.append("	S_SAMPLEID ");
		sbQuerySampleToEdit.append("FROM ");
		sbQuerySampleToEdit.append("	S_SAMPLE ");
		sbQuerySampleToEdit.append("WHERE ");
		sbQuerySampleToEdit.append("	SAMPLETYPEID = '").append(sSampleType).append("' ");
		sbQuerySampleToEdit.append("	AND U_SUBJECTID = '").append(sSubjectID).append("' ");
		
		DataSet dsSampleToEdit = this.getQueryProcessor().getSqlDataSet(sbQuerySampleToEdit.toString());	
		if (dsSampleToEdit.getRowCount()<=0) {
			throw new SapphireException("Error "+sSubjectID+", "+sSampleType+" not linked to any sample the import is cancelled");
		}else {
			PropertyList plEditSample = new PropertyList();
			plEditSample.setProperty(EditSDI.PROPERTY_SDCID, "Sample");
			plEditSample.setProperty(EditSDI.PROPERTY_KEYID1, dsSampleToEdit.getColumnValues("s_sampleid", ";"));
			try {
				plEditSample.setProperty("u_expirationdt", getLocalDate(sDisposalTargetDT));
			} catch (ParseException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			
			if (!sConsentType1.isEmpty()) {
				plEditSample.setProperty("u_consenttype1", sConsentType1);
			}
			if (!sConsentType2.isEmpty()) {
				plEditSample.setProperty("u_consenttype2", sConsentType2);
			} 
			if (!sConsentType3.isEmpty()) {
				plEditSample.setProperty("u_consenttype3", sConsentType3);
			}
			
			this.getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, plEditSample);
			properties.setProperty("result", "1");
		}

		Logger.logInfo("GDPRImport","CUSTOM : ACTION GDPRImport END ... ");
	}
	private String getLocalDate( String sDateDay ) throws ParseException {

		Logger.logInfo(this.getClass().getSimpleName(),"Method getLocalDate Start");
		Logger.logInfo("GDPRImport Date  :" +sDateDay);
		// format that system defines during import, even if the format in the excel file is dd/mm/yyyy.

		M18NUtil m18n = new M18NUtil(connectionInfo);
		/*TimeZone tzTimeZone = m18n.getTimezone();
		
		String[] arDateFraments = sDateDay.split("/");
		int iDay = (new Integer(arDateFraments[1])).intValue(); 
		int iMonth = (new Integer(arDateFraments[0])).intValue() -1; 
		int iYear = (new Integer(20+arDateFraments[2])).intValue(); 

		Calendar gc = new GregorianCalendar(tzTimeZone);
		gc.set(Calendar.YEAR, iYear);
		gc.set(Calendar.MONTH, iMonth);
		gc.set(Calendar.DAY_OF_MONTH, iDay);		
		Logger.logInfo("GDPRImport", new StringBuffer("System Date = ").append(m18n.format(gc)).toString());*/

		Date sDateParse = new SimpleDateFormat("MM/dd/yyyy").parse(sDateDay);
		Calendar cOutDate = Calendar.getInstance();
		cOutDate.setTime(sDateParse);

		return m18n.format(cOutDate);
	}
	
	//updated for first remark/update of mantis 27788
	private void checkEmptyCell(String sSubjectID, String sSampleType, String sDisposalTargetDT, String sConsentType1,String sConsentType2, String sConsentType3) throws SapphireException {
		if (sSubjectID.equals("")) {
			throw new SapphireException("Subject ID is empty");
		}else if (sSampleType.equals("")) {
			throw new SapphireException("Sample Type ID is empty");
		}else if (sDisposalTargetDT.equals("")) {
			throw new SapphireException("Disposal target date is empty");
		}else if (sConsentType1.isEmpty() && sConsentType2.isEmpty() && sConsentType3.isEmpty() ) {
			throw new SapphireException("All of the Consent types are empty");
		}
	}

	private void checkSubjectId(String sSubjectID) throws SapphireException{
		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append("SELECT ");
		sbQuery.append("	DISTINCT U_SUBJECTID ");
		sbQuery.append("FROM ");
		sbQuery.append("	S_SAMPLE ");
		sbQuery.append("WHERE ");
		sbQuery.append("	U_SUBJECTID = '").append(sSubjectID).append("' ");
		DataSet dsVerif = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		
		if (dsVerif.getRowCount() == 0) {
			throw new SapphireException("Subject ID "+sSubjectID+" doesn't exist");
		}
	}
	
	//updated for third remark/update of mantis 27788
	private void checkSampleType(String sSampleType) throws SapphireException{
		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append("SELECT ");
		sbQuery.append("	DISTINCT SAMPLETYPEID ");
		sbQuery.append("FROM ");
		sbQuery.append("	S_SAMPLE ");
		sbQuery.append("WHERE ");
		sbQuery.append("	SAMPLETYPEID = '").append(sSampleType).append("' ");
		DataSet dsVerif = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		
		if (dsVerif.getRowCount() <= 0) {
			throw new SapphireException("Sample Type ID "+sSampleType+" not linked to any sample");
		}
	}
	
	//Answer seventh remark/update of mantis 22788
	//the error is due to not stopping the script for at least one null consent type
	private void checkConsentType(String sCT, String sSubjectID) throws SapphireException{
		StringBuilder sbQuery = new StringBuilder();
		
		if ( !sCT.isEmpty() ) {
			sbQuery.append("SELECT  ");
			sbQuery.append("	DISTINCT U_STUDYCONSTTYPE.U_STUDYCONSTTYPEID CONSENTTYPEID  ");
			sbQuery.append("FROM  ");
			sbQuery.append("	S_SAMPLE  ");
			sbQuery.append("JOIN U_STUDYCONSTTYPE ON  ");
			sbQuery.append("	U_STUDYCONSTTYPE.S_STUDYID = S_SAMPLE.SSTUDYID  ");
			sbQuery.append("WHERE  ");
			sbQuery.append("	S_SAMPLE.U_SUBJECTID = '"+sSubjectID+"'  ");
			sbQuery.append("	AND U_STUDYCONSTTYPE.CONSENTTYPEID = '"+sCT+"' ");
			
			DataSet dsVerif = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
			
			if (dsVerif.getRowCount() == 0) {
				throw new SapphireException("Consent Type ID "+sCT+" is not linked to the study of the sample having the Subject ID "+sSubjectID);
			}
		}
	}
	
//Answer to second point
//Even if the file have the specified format the DFD or LIMS (not sure which one does it) convert it to the format MM/dd/yy
//The ninth remark can't be done because lims change the format of the file so we need to revert it. 
//	public String validateDate(String dateString) throws SapphireException{
//		SimpleDateFormat sdfExcelFormat = new SimpleDateFormat("MM/dd/yy");
//		SimpleDateFormat sdfLimsFormat = new SimpleDateFormat("dd/MM/yyyy");
//
//	    try {
//	    	Date dDisposalTargetDT = sdfExcelFormat.parse(dateString);  
//	    	Logger.logInfo("ZF date "+sdfLimsFormat.format(dDisposalTargetDT));
//	    	return sdfLimsFormat.format(dDisposalTargetDT);
//	    } catch (ParseException ex) {
//	        throw new SapphireException("Date field has unrecognized format");
//	    }
//	}

	
}
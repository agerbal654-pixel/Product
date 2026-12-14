

/* *
 _______   _______ .______   .______       _______   ______     ___   .___________. _______  _______          ___       ______ .___________. __    ______   .__   __. 
|       \ |   ____||   _  \  |   _  \     |   ____| /      |   /   \  |           ||   ____||       \        /   \     /      ||           ||  |  /  __  \  |  \ |  | 
|  .--.  ||  |__   |  |_)  | |  |_)  |    |  |__   |  ,----'  /  ^  \ `---|  |----`|  |__   |  .--.  |      /  ^  \   |  ,----'`---|  |----`|  | |  |  |  | |   \|  | 
|  |  |  ||   __|  |   ___/  |      /     |   __|  |  |      /  /_\  \    |  |     |   __|  |  |  |  |     /  /_\  \  |  |         |  |     |  | |  |  |  | |  . `  | 
|  '--'  ||  |____ |  |      |  |\  \----.|  |____ |  `----./  _____  \   |  |     |  |____ |  '--'  |    /  _____  \ |  `----.    |  |     |  | |  `--'  | |  |\   | 
|_______/ |_______|| _|      | _| `._____||_______| \______/__/     \__\  |__|     |_______||_______/    /__/     \__\ \______|    |__|     |__|  \______/  |__| \__| 
                                                                                                                                                                      
Deprecated action and replaced in the page config with an OOB action.
 * */


/**
 * @author Anass BOUNHAR
 * @action  ActivateCompleteStudy,1
 * @Creation: 2019/05/23
 * @Description: The save button updates the study plan conditions to “Running” status. If no study plan found, 
 * it updates the study status to “Active” (case of storage study). 
 * FRS 190318_FDS_DANONE_BASTA_1.14 FRS_25b, FRS_20
 */


package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.action.EditSDI;
import sapphire.action.EditSDIDetail;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ActivateCompleteStudy extends BaseAction {
	
	@Override
	public void processAction(PropertyList properties) throws SapphireException {

		Logger.logInfo("Action ****** ActivateStudy **** START ");

		String sStudyId = properties.getProperty("keyid1");
		String sStatus = properties.getProperty("status");
		Logger.logInfo("Action ****** ActivateStudy **** inputs  keyid1 = "+sStudyId+" | status to update to = "+sStatus );
		
		if (!sStatus.equals("C") && !sStatus.equals("A")) {
			throw new SapphireException("wrong status property, only 'A' or 'C' are permitted");
		}
		
		StringBuilder sbTypeQuery = new StringBuilder();
		
		sbTypeQuery.append("SELECT ");
		sbTypeQuery.append("	u_studytype,studystatus ");
		sbTypeQuery.append("FROM ");
		sbTypeQuery.append("	study ");
		sbTypeQuery.append("WHERE ");
		sbTypeQuery.append("	STUDYID = '").append(sStudyId).append("'");
		DataSet dsStudyType = getQueryProcessor().getSqlDataSet(sbTypeQuery.toString());

		String sStudyType = dsStudyType.getString(0, "u_studytype") ;
		String sStudyStatus = dsStudyType.getString(0, "studystatus") ;
		Logger.logInfo("Action ****** ActivateStudy **** inputs  keyid1 = "+sStudyId+" | type = "+sStudyType+"| status = "+sStudyStatus );
		
		
			if (sStudyType.equals("Stability") || sStudyType.equals("Storage")) {
				if (sStudyType.equals("Stability")) {
					StringBuilder sbQuery = new StringBuilder();
					sbQuery.append("SELECT ");
					sbQuery.append("	study_scheduleplan.scheduleplanid, ");
					sbQuery.append("	schedulecondition.scheduleconditionid ");
					sbQuery.append("FROM ");
					sbQuery.append("	STUDY_SCHEDULEPLAN ");
					sbQuery.append("JOIN SCHEDULECONDITION ON ");
					sbQuery.append("	STUDY_SCHEDULEPLAN.SCHEDULEPLANID = SCHEDULECONDITION.SCHEDULEPLANID ");
					sbQuery.append("WHERE ");
					sbQuery.append("	STUDYID = '").append(sStudyId).append("' ");
					
					DataSet dsInfoSP = getQueryProcessor().getSqlDataSet(sbQuery.toString());

					Logger.logInfo("Action ****** ActivateStudy **** Query Result ");
					dsInfoSP.showData();
					
					//update the status of plans 
					if (dsInfoSP.getRowCount()>0) {
						PropertyList plEditSchedulePlan = new PropertyList();
						plEditSchedulePlan.setProperty(EditSDIDetail.PROPERTY_SDCID, "SchedulePlan");
						plEditSchedulePlan.setProperty(EditSDIDetail.PROPERTY_KEYID1, dsInfoSP.getColumnValues("scheduleplanid", ";"));
						plEditSchedulePlan.setProperty(EditSDIDetail.PROPERTY_LINKID, "PlanConditions");
						plEditSchedulePlan.setProperty("scheduleconditionid", dsInfoSP.getColumnValues("scheduleconditionid", ";"));
						
						if (sStatus.equals("A")) {
							plEditSchedulePlan.setProperty("conditionstatus", "R");
						}else if (sStatus.equals("C")) {
							plEditSchedulePlan.setProperty("conditionstatus", "C");
						}
						
						Logger.logInfo("Action ****** ActivateStudy **** EditSDIDetail properties "+plEditSchedulePlan.toJSONString());

						getActionProcessor().processAction(EditSDIDetail.ID, EditSDIDetail.VERSIONID, plEditSchedulePlan);
						
					}
					
					
				}

				//Study status is not updated even if all plans are in status Running
				//Thats why we need to update the status manually for both cases.
				//this block will be also executed from the historical page to activate a study
				PropertyList plEditStudy = new PropertyList();
				plEditStudy.setProperty(EditSDI.PROPERTY_SDCID, "StudySDC");
				plEditStudy.setProperty(EditSDI.PROPERTY_KEYID1, sStudyId);
				plEditStudy.setProperty("studystatus",sStatus);
				
				Logger.logInfo("Action ****** ActivateStudy **** EditSDI properties "+plEditStudy.toJSONString());
				getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, plEditStudy);
			}
			
		
		
		Logger.logInfo("Action ****** ActivateStudy **** END ");
						
		
	}

}

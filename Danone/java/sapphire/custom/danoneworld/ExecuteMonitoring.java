package sapphire.custom.danoneworld;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.ConnectionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.action.BaseScheduleTask;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

import com.labvantage.opal.util.OpalUtil;
import com.labvantage.sapphire.scheduler.ScheduleEvent;

public class ExecuteMonitoring extends BaseScheduleTask{

	ActionProcessor ap;
	QueryProcessor qp;
	DataSet dsMP;
	String sRequestId;


	public void execute() {

		info("********** ExecuteMonitoring V5 START ************");
		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		ap.setConnectionid(this.getConnectionid());

		long start = System.currentTimeMillis();
		int events = 1;

		//info(new StringBuilder("schedulePlanidList : ").append(schedulePlanidList.toString()).toString());

		try{
			if ( scheduleEvents != null ) {
				events = scheduleEvents.size();

				info(new StringBuilder("Event List:").append(scheduleEvents.toString()).toString());

				for(int h=0;h<events;h++){//event generated

					ScheduleEvent event = (ScheduleEvent)scheduleEvents.get(h);
					info(new StringBuilder("Event : ").append(event.toString()).toString());

					processExecution(event.getLinkKeyid1());

				}
			}
		}
		catch(Exception e){
			exception(e);
			throw new java.lang.RuntimeException();
		}
		info(new StringBuilder("********** ExecuteMonitoring END ************, TIME : ").append(( System.currentTimeMillis() - start )).append("ms").toString()) ;
	}

	final void processExecution(String sMonitoringPlanId) throws ActionException{


		String sql=(
				new StringBuilder("SELECT mp.u_monitorplanid, mp.createby, ")
				//add for Gap KILLING V3 September 2010
				.append("mp.event_due_date,mp.request_due_date, ")
				//end for Gap KILLING V3 September 2010
				.append("mp.sender_site, mp.receiver_site, mp.request_status, mp.request_template, mp.event_template, mp.point_group, mp.sample_source ")
				.append("FROM u_monitorplan mp ")
				.append("WHERE mp.u_monitorplanid='").append(sMonitoringPlanId).append("' ").toString());
		dsMP = qp.getSqlDataSet(sql);
		dsMP.showData();


		String recipientSite = dsMP.getValue(0, "receiver_site", "");
		String department1=(
				new StringBuilder("SELECT U_PARENT_DEPARTMENT ")
				.append("FROM department ")
				.append("WHERE departmentid='").append(recipientSite).append("' ").toString());
		DataSet dsDepart1 = qp.getSqlDataSet(department1);
		dsDepart1.showData();

		String requesterSite = dsMP.getValue(0, "sender_site", "");
		String department2=(
				new StringBuilder("SELECT u_parent_department ")
				.append("FROM department ")
				.append("WHERE departmentid='").append(requesterSite).append("' ").toString());
		DataSet dsDepart2 = qp.getSqlDataSet(department2);
		dsDepart2.showData();



		//Request Creation
		sRequestId = createRequest(dsMP);



		//Sample creation
		ArrayList<SampleFromTemplate> alCreatedSamples = new ArrayList<SampleFromTemplate>();
		HashSet<String> hsControlPoint = new HashSet<String>();



		String sPointGroup = dsMP.getValue(0, "point_group", "");
		DataSet dsGroup = null;
		//First Case, point_group is empty
		if(sPointGroup.length()==0){
			dsGroup = new DataSet();
			dsGroup.addRow();
			dsGroup.setString(0, "controlpointid", dsMP.getValue(0, "sample_source", ""));
		}
		//Second case, point_group is not empty
		else{
			dsGroup = qp.getSqlDataSet(
					new StringBuilder("SELECT s_samplepointid controlpointid ")
					.append("FROM u_groups_samplepoint ")
					.append("WHERE u_groupid = '").append(sPointGroup).append("' ").toString());
		}

		info("Control Point(s) in the Monitoring Plan : \n"+dsGroup.toString());

		//Samples creation
		if(dsMP.getValue(0, "event_template", "").length()==0){
			//if not linked to Event Template, take template information at request template level
			String sSQL = new StringBuilder("SELECT rs.s_sampleid sample, rs.numcopies FROM u_requestsample rs WHERE rs.s_requestid='").append(dsMP.getValue(0, "request_template", "")).append("' ").toString();
			info(sSQL);
			DataSet dsSampleTemplateSource = qp.getSqlDataSet(sSQL);
			info("Sample templates retrieved : ");
			info(dsSampleTemplateSource.toString());


			//For each sample template define at request template level
			for(int j=0;j<dsSampleTemplateSource.getRowCount();j++){

				int iNbrCP = 0;

				do{
					//Samples Creation
					ActionBlock ab1 = new ActionBlock();
					String an1 = "AddSample";
					ab1.setAction(an1, "AddSDI", "1");

					//Exclude all linked for link only specific items
					excludeItem(ab1, an1, dsSampleTemplateSource.getValue(j, "sample", ""));

					String sCPId = null;
					if(!OpalUtil.isSapphireNull(dsGroup.getValue(iNbrCP, "controlpointid"))) sCPId = dsGroup.getValue(iNbrCP, "controlpointid", "");

					ab1.setActionProperty(an1, "sdcid", "Sample" );
					ab1.setActionProperty(an1, "keyid1", "(auto)" );
					ab1.setActionProperty(an1, "overrideautokey", "N" );
					//ab1.setActionProperty(an1, "samplestatus", "Planned" );
					ab1.setActionProperty(an1, "createdt", "N" );
					
					if (dsMP.getValue(0, "createby", "").equals("(system)")) ab1.setActionProperty(an1, "u_planned_by", "BS" );
					else ab1.setActionProperty(an1, "u_planned_by", dsMP.getValue(0, "createby", "") );

					ab1.setActionProperty(an1, "copies", dsSampleTemplateSource.getValue(j, "numcopies", "1"));
					ab1.setActionProperty(an1, "u_localtime","N");
					ab1.setActionProperty(an1, "requestid", sRequestId);
					//add for Gap KILLING V3 September 2010
					if(dsMP.getInt(0, "request_due_date", -1)>0){
						ab1.setActionProperty(an1, "u_planned_date", (new StringBuffer("N+").append(dsMP.getInt(0, "request_due_date", -1))).toString() );
						ab1.setActionProperty(an1, "duedt", (new StringBuffer("N+").append(dsMP.getInt(0, "request_due_date", -1))).toString() );
					}else{
						ab1.setActionProperty(an1, "duedt", "N" );
						ab1.setActionProperty(an1, "u_planned_date", "N" );
					}

					//END add for Gap KILLING V3 September 2010
					if(sCPId != null)ab1.setActionProperty(an1, "samplepointid", sCPId);

					info("AddSample 1", ab1);

					ap.processActionBlock(ab1);

					String [] sTabCreatedSamples = ab1.getActionProperty(an1, "newkeyid1").split(";");
					for(int k=0;k<sTabCreatedSamples.length;k++){
						SampleFromTemplate sftCurrentSample = new SampleFromTemplate(sTabCreatedSamples[k],  dsSampleTemplateSource.getValue(j, "sample", ""));
						if(sCPId != null) sftCurrentSample.setSControlPoint(sCPId);
						alCreatedSamples.add(sftCurrentSample);
					}
					iNbrCP++;
				}
				while(iNbrCP<dsGroup.getRowCount());
			}
		}
		else{//If linked to Event, take information at Event template level
			dsGroup = createEvent(dsGroup);
			String sSQL = new StringBuilder("SELECT rs.s_sampleid sample, rs.numcopies FROM u_requestsample rs WHERE rs.u_eventid='").append(dsMP.getValue(0, "event_template", "")).append("' ").toString();
			info(sSQL);
			DataSet dsSampleTemplateSource = qp.getSqlDataSet(sSQL);
			info("Sample templates retrieved : ");
			info(dsSampleTemplateSource.toString());


			for(int i=0;i<dsGroup.getRowCount();i++){

				//For each sample define at event template
				for(int j=0;j<dsSampleTemplateSource.getRowCount();j++){

					//Samples Creation
					ActionBlock ab1 = new ActionBlock();
					String an1 = "AddSample";
					ab1.setAction(an1, "AddSDI", "1");

					//Exclude all linked for link only specific items
					excludeItem(ab1, an1, dsSampleTemplateSource.getValue(j, "sample", ""));

					ab1.setActionProperty(an1, "sdcid", "Sample" );
					ab1.setActionProperty(an1, "keyid1", "(auto)" );
					ab1.setActionProperty(an1, "overrideautokey", "N" );
					ab1.setActionProperty(an1, "createdt", "N" );
					ab1.setActionProperty(an1, "duedt", sapphire.action.BaseAction.NULL );
					//add for Gap KILLING V3 September 2010

					//Monitoring plan with an event linked to samples: No change comparing today's rule:
					//Sample created at initial
					ab1.setActionProperty(an1, "samplestatus", "Initial" );
					
					//Sample Initial date = Creation date of the sample
					ab1.setActionProperty(an1, "u_initial_date", "N" );
					if (dsMP.getValue(0, "createby", "").equals("(system)")) ab1.setActionProperty(an1, "u_initial_by", "BS" );
					else ab1.setActionProperty(an1, "u_initial_by", dsMP.getValue(0, "createby", "") );
					
					//Planned date of the sample not filled
					if (dsMP.getValue(0, "createby", "").equals("(system)")) ab1.setActionProperty(an1, "u_planned_by", "BS" );
					else ab1.setActionProperty(an1, "u_planned_by", dsMP.getValue(0, "createby", "") );

					if(sRequestId.equals("")){
						ab1.setActionProperty(an1, "u_planned_date", sapphire.action.BaseAction.NULL );
					}else{
						if(dsMP.getInt(0, "request_due_date", -1)>0){
							ab1.setActionProperty(an1, "u_planned_date", (new StringBuffer("N+").append(dsMP.getInt(0, "request_due_date", -1))).toString() );
						}else{
							ab1.setActionProperty(an1, "u_planned_date", "N" );
						}
					}
					//}
					//END for Gap KILLING V3 September 2010f

					ab1.setActionProperty(an1, "copies", dsSampleTemplateSource.getValue(j, "numcopies", "1"));
					ab1.setActionProperty(an1, "u_localtime","N");
					ab1.setActionProperty(an1, "requestid", sRequestId);
					String sEventId = dsGroup.getValue(i, "eventid", "");
					ab1.setActionProperty(an1, "u_eventid", sEventId);
					ab1.setActionProperty(an1, "samplepointid", dsGroup.getValue(i, "controlpointid", ""));


					info("AddSample 1", ab1);

					ap.processActionBlock(ab1);

					String [] sTabCreatedSamples = ab1.getActionProperty(an1,"newkeyid1").split(";");
					for(int k=0;k<sTabCreatedSamples.length;k++){
						SampleFromTemplate sftCurrentSample = new SampleFromTemplate(sTabCreatedSamples[k],  dsSampleTemplateSource.getValue(j, "sample", ""));
						sftCurrentSample.setSControlPoint(dsGroup.getValue(i, "controlpointid", ""));
						alCreatedSamples.add(sftCurrentSample);
					}
				}
			}
		}
		for(int i=0;i<dsGroup.getRowCount();i++){
			String sControlPointId = dsGroup.getValue(i, "controlpointid", "");
			if (sControlPointId.length()>0) hsControlPoint.add(sControlPointId);
		}



		//Add analysis
		addAnalysis(alCreatedSamples);


		//Add spec
		addSpecifications(hsControlPoint, alCreatedSamples);


	}

	final DataSet createEvent(DataSet dsControlPoints) throws ActionException{


		String sEventTemplate = dsMP.getValue(0, "event_template", "");
		int iEventDueDate = dsMP.getInt(0, "event_due_date", -1);

		//Get information about selected tempalte
		DataSet dsRetrieved=qp.getSqlDataSet(
				new StringBuilder("SELECT * FROM u_event WHERE u_eventid = '").append(sEventTemplate).append("' ").toString());
		info("dsRetrieved ");
		dsRetrieved.showData();


		HashMap<String, String> hmSampleToAddProperty = new HashMap<String, String>();
		for(int j=0; j<dsRetrieved.getColumnCount(); j++){

			String sCurrentColumnid = dsRetrieved.getColumnId(j).toLowerCase();
			if(dsRetrieved.getValue(0, sCurrentColumnid, "").length()>0) hmSampleToAddProperty.put(sCurrentColumnid, dsRetrieved.getValue(0, sCurrentColumnid, ""));
		}

		//Standards fields
		hmSampleToAddProperty.remove("tracelogid");
		hmSampleToAddProperty.remove("usersequence");
		hmSampleToAddProperty.remove("u_eventid");
		hmSampleToAddProperty.remove("createby");
		hmSampleToAddProperty.remove("createdt");
		hmSampleToAddProperty.remove("auditsequence");
		hmSampleToAddProperty.remove("modtool");
		hmSampleToAddProperty.remove("modby");
		hmSampleToAddProperty.remove("createtool");
		hmSampleToAddProperty.remove("moddt");

		DataSet dsEventCreated = new DataSet();

		for(int i=0;i<dsControlPoints.getRowCount();i++){

			ActionBlock ab = new ActionBlock();
			String an = "AddEvent";
			ab.setAction(an, "AddSDI", "1");
			ab.setActionProperties(an, hmSampleToAddProperty);
			ab.setActionProperty(an, "keyid1", "(auto)");
			ab.setActionProperty(an, "sdcid", "Event");
			//ab.setActionProperty(an, "createby", dsMP.getValue(0, "createby", "")); //need to be (System)
			ab.setActionProperty(an, "samplepointid", dsControlPoints.getValue(i, "controlpointid", ""));
			ab.setActionProperty(an, "templateflag", "N" );
			//add for Gap KILLING V3 September 2010
			if(iEventDueDate>=0){
				String sNewDate=(new StringBuffer("N+").append(iEventDueDate)).toString();
				ab.setActionProperty(an,"duedt",sNewDate);
			}else{
				ab.setActionProperty(an,"duedt","N");
			}
			//END for Gap KILLING V3 September 2010
			info("AddEvent", ab);
			ap.processActionBlock(ab);

			dsEventCreated.addRow();
			dsEventCreated.setString(i, "eventid", ab.getActionProperty(an,"newkeyid1"));
			dsEventCreated.setString(i, "controlpointid", dsControlPoints.getValue(i, "controlpointid", ""));
		}

		info(new StringBuilder("New Events created : ").append(dsEventCreated.toString()));
		return dsEventCreated;
	}



	private void exception(Exception e){
		info(new StringBuilder("EXCEPTION INTO EXECUTEMONITORINGPLAN").append(e.getMessage()).toString());
		e.printStackTrace();
		setError(e.getMessage());
	}


	final void info(String blockName, ActionBlock ab) throws ActionException{

		int iNbrAction = ab.getActionCount();
		info(new StringBuilder("Properties of action number ").append(iNbrAction).append(" from ActionBlock ").append(blockName).toString());
		for(int i=0;i<iNbrAction;i++){
			info(ab.getActionProperties(i).entrySet().toString());
		}
	}



	final String getSQLListOfTemplates (ArrayList<SampleFromTemplate> alSample){

		if (alSample==null) return "";

		StringBuilder sResultString = new StringBuilder(100);
		for(int i=0;i<alSample.size();i++){
			if (i==0) sResultString.append(alSample.get(i).getSTemplate());
			else sResultString.append("','").append(alSample.get(i).getSTemplate());
		}
		return sResultString.toString();
	}



	final String getSQLListOfCreatedSamples (ArrayList<SampleFromTemplate> alSample){

		if (alSample==null) return "";

		StringBuilder sResultString = new StringBuilder(100);
		for(int i=0;i<alSample.size();i++){
			if (i==0) sResultString.append(alSample.get(i).getSNewSampleId());
			else sResultString.append("','").append(alSample.get(i).getSNewSampleId());
		}
		return sResultString.toString();
	}


	final String getSQLListHashSet(HashSet<String> hsSample){

		if (hsSample==null) return "";
		StringBuilder sResultString = new StringBuilder(200);
		boolean bIsFirst = true;
		for(Iterator it=hsSample.iterator();it.hasNext();){
			String sCurrentString = (String)it.next();
			if (bIsFirst) sResultString.append(sCurrentString);
			else sResultString.append("','").append(sCurrentString);
			bIsFirst = false;
		}
		return sResultString.toString();
	}



	final String createRequest(DataSet dsMP) throws ActionException{

		String sMonitorPlanId = dsMP.getValue(0, "u_monitorplanid", "");
		String sRequestTemplate = dsMP.getValue(0, "request_template", "");
		int iRequestDueDate = dsMP.getInt(0, "request_due_date", -1);

		//Get information about selected tempalte
		DataSet dsRetrieved=qp.getSqlDataSet(
				new StringBuilder("SELECT * FROM s_request WHERE s_requestid = '").append(sRequestTemplate).append("' ").toString());
		info("dsRetrieved ");
		dsRetrieved.showData();


		HashMap<String, String> hmSampleToAddProperty = new HashMap<String, String>();
		for(int j=0; j<dsRetrieved.getColumnCount(); j++){

			String sCurrentColumnid = dsRetrieved.getColumnId(j).toLowerCase();
			if(dsRetrieved.getValue(0, sCurrentColumnid, "").length()>0) hmSampleToAddProperty.put(sCurrentColumnid, dsRetrieved.getValue(0, sCurrentColumnid, ""));

		}

		//Standards fields
		hmSampleToAddProperty.remove("tracelogid");
		hmSampleToAddProperty.remove("usersequence");
		hmSampleToAddProperty.remove("s_requestid");
		hmSampleToAddProperty.remove("createby");
		hmSampleToAddProperty.remove("u_planned_date");
		hmSampleToAddProperty.remove("u_expectedduedate");
		hmSampleToAddProperty.remove("duedt");

		if(sRequestTemplate.length()!=0){

			ActionBlock ab0 = new ActionBlock();
			String an0 = "AddRequest";
			ab0.setAction(an0, "AddSDI", "1");
			ab0.setActionProperties(an0, hmSampleToAddProperty);
			ab0.setActionProperty(an0, "sdcid", "Request");
			ab0.setActionProperty(an0, "createdt", "N" );
			ab0.setActionProperty(an0, "overrideautokey", "N" );
			ab0.setActionProperty(an0, "u_monitoring_plan", sMonitorPlanId);
			ab0.setActionProperty(an0, "requeststatus", dsMP.getValue(0, "request_status", "Planned"));
			ab0.setActionProperty(an0, "u_category","Monitoring");
			//ab0.setActionProperty(an0, "createby",dsMP.getValue(0, "createby", "")); //Need to be (System)
			ab0.setActionProperty(an0, "u_localtime", "N");
			if(dsMP.getValue(0, "request_status", "Planned").equals("Planned")){
				if (dsMP.getValue(0, "createby", "").equals("(system)")) ab0.setActionProperty(an0, "u_planned_by", "BS" );
				else ab0.setActionProperty(an0, "u_planned_by", dsMP.getValue(0, "createby", ""));
			}
			//add for Gap KILLING V3 September 2010
			if(iRequestDueDate>=0){
				String sNewDate=(new StringBuffer("N+").append(iRequestDueDate)).toString();
				ab0.setActionProperty(an0,"duedt",sNewDate);
				ab0.setActionProperty(an0,"u_expectedduedate",sNewDate);
				ab0.setActionProperty(an0, "u_planned_date", sNewDate);

			}else{
				ab0.setActionProperty(an0, "u_planned_date", "N");
				ab0.setActionProperty(an0,"duedt","N");
				ab0.setActionProperty(an0,"u_expectedduedate","N");
			}
			//END for Gap KILLING V3 September 2010

			ab0.setActionProperty(an0, "templateflag", "N" );
			info("AddRequest", ab0);

			ap.processActionBlock(ab0);

			return ab0.getActionProperty(an0,"newkeyid1");
		}

		return "";
	}



	/**
	 *
	 * @param alCreatedSamples ArrayList<String> containing the list of samples created from sample templates definitions.
	 * @throws ActionException
	 */
	final void addAnalysis(ArrayList<SampleFromTemplate> alCreatedSamples) throws ActionException {
		info("PROCEDURE ExecuteMonitoring.addAnalysis START...");

		//Retrieved list of templates for which sample created come from
		String sSQLSampleId = getSQLListOfTemplates(alCreatedSamples);

		//Get these templates analysis (standard and issued from workitem)
		DataSet dsAnalysis = qp.getSqlDataSet(new StringBuilder("SELECT sdi.keyid1 AS sampleid, ISNULL(swii.workitemid, '(null)') AS workitemid, ISNULL(CAST(swii.workiteminstance AS NVARCHAR), '(null)') AS workiteminstance, sdi.paramlistid, sdi.paramlistversionid, sdi.variantid, sdi.dataset, ")
		.append("u_departmentid ")
		.append("FROM sdiworkitemitem swii  ")
		.append("RIGHT JOIN sdidata sdi ON sdi.paramlistid = swii.itemkeyid1  ")
		.append("AND sdi.paramlistversionid = swii.itemkeyid2  ")
		.append("AND sdi.variantid = swii.itemkeyid3  ")
		.append("AND sdi.dataset = swii.iteminstance  ")
		.append("AND sdi.keyid1 = swii.keyid1  ")
		.append("AND swii.sdcid = sdi.sdcid  ")
		.append("AND swii.keyid1 = sdi.keyid1 ")
		.append("WHERE  sdi.keyid1 IN ('").append(sSQLSampleId).append("')   ")
		.append("ORDER BY sdi.keyid1, swii.workitemid ASC, swii.workiteminstance, sdi.paramlistid, sdi.paramlistversionid, sdi.variantid, sdi.dataset ").toString());
		info("Analysis linked to samples templates : ", dsAnalysis);

		ActionBlock ab = new ActionBlock();

		//For each sample created
		for(Iterator<SampleFromTemplate> it = alCreatedSamples.iterator();it.hasNext();){

			SampleFromTemplate sftCurrentSample = it.next();
			String sCurrentTemplate = sftCurrentSample.getSTemplate();

			HashMap<String, String> hmFilter = new HashMap<String, String>();
			hmFilter.put("sampleid", sCurrentTemplate);

			DataSet dsAnalysisBySample = dsAnalysis.getFilteredDataSet(hmFilter);


			String sSampleId = sftCurrentSample.getSNewSampleId();

			ArrayList<DataSet> dsFilteredOnWI = dsAnalysisBySample.getGroupedDataSets("workitemid,workiteminstance");
			StringBuilder sbWiIdList = new StringBuilder();

			//For each workitem (if empty means analysis linked directly)
			for (DataSet dsByWI : dsFilteredOnWI) {


				if(dsByWI.getValue(0, "workitemid", "").length()==0 || dsByWI.getValue(0, "workitemid", "").equals("(null)")){

					String sAN = concat("AddAnalysis_", sSampleId);
					ab.setAction(sAN, "AddDataSet", "1");
					ab.setActionProperty(sAN, "sdcid", "Sample");
					ab.setActionProperty(sAN, "keyid1", sSampleId);
					ab.setActionProperty(sAN, "paramlistid", dsByWI.getColumnValues("paramlistid", ";"));
					ab.setActionProperty(sAN, "paramlistversionid", dsByWI.getColumnValues("paramlistversionid", ";"));
					ab.setActionProperty(sAN, "variantid", dsByWI.getColumnValues("variantid", ";"));
					ab.setActionProperty(sAN, "propsmatch", "Y");

				}
				else{

					if(sbWiIdList.length() == 0)
						sbWiIdList.append(dsByWI.getValue(0, "workitemid", ""));
					else
						sbWiIdList.append(";").append(dsByWI.getValue(0, "workitemid", ""));

				}

			}

			if(sbWiIdList.length() > 0){
				String sAN = concat("AddSDIWorkItem_", sSampleId);
				ab.setAction(sAN, "AddSDIWorkItem", "1");
				ab.setActionProperty(sAN, "sdcid", "Sample");
				ab.setActionProperty(sAN, "keyid1", sSampleId);
				ab.setActionProperty(sAN, "workitemid", sbWiIdList.toString());
				ab.setActionProperty(sAN, "applyworkitem", "Y");
			}
		}

		if(ab.getActionCount() > 0)
			ap.processActionBlock(ab);

		//Get list of analysis linked above to the new samples
		DataSet dsInfoOnCreatedSamples = qp.getSqlDataSet(new StringBuilder("SELECT sdi.keyid1 AS sampleid, ISNULL(swii.workitemid, '(null)') AS workitemid, ISNULL(CAST(swii.workiteminstance AS NVARCHAR), '(null)') AS workiteminstance, sdi.paramlistid, sdi.paramlistversionid, sdi.variantid, sdi.dataset, ")
		.append("u_departmentid ")
		.append("FROM sdiworkitemitem swii ")
		.append("RIGHT JOIN sdidata sdi ON sdi.paramlistid = swii.itemkeyid1 ")
		.append("AND sdi.paramlistversionid = swii.itemkeyid2  ")
		.append("AND sdi.variantid = swii.itemkeyid3 ")
		.append("AND sdi.dataset = swii.iteminstance ")
		.append("AND sdi.keyid1 = swii.keyid1 ")
		.append("AND swii.sdcid = sdi.sdcid ")
		.append("AND swii.keyid1 = sdi.keyid1 ")
		.append("WHERE  sdi.keyid1 IN ('").append(getSQLListOfCreatedSamples(alCreatedSamples)).append("') ")
		.append("ORDER BY sdi.keyid1, swii.workitemid ASC, swii.workiteminstance, sdi.paramlistid, sdi.paramlistversionid, sdi.variantid, sdi.dataset ").toString());
		info("Analysis linked to samples created : ", dsInfoOnCreatedSamples);


		ab = new ActionBlock();
		for(Iterator<SampleFromTemplate> it = alCreatedSamples.iterator();it.hasNext();){

			SampleFromTemplate sftCurrentSample = it.next();
			String sCurrentTemplate = sftCurrentSample.getSTemplate();
			String sCurrentSample = sftCurrentSample.getSNewSampleId();

			//Get analysis and laboratory defined on sample template
			HashMap<String, String> hmTemplateFilter = new HashMap<String, String>();
			hmTemplateFilter.put("sampleid", sCurrentTemplate);
			DataSet dsTemplateAnalysis = dsAnalysis.getFilteredDataSet(hmTemplateFilter);

			//Get analysis defined on new sample
			HashMap<String, String> hmNewSampleFilter = new HashMap<String, String>();
			hmNewSampleFilter.put("sampleid", sCurrentSample);
			DataSet dsNewSampleAnalysis = dsInfoOnCreatedSamples.getFilteredDataSet(hmNewSampleFilter);
			info("DataSet for current created sample : ", dsNewSampleAnalysis);

			ArrayList<DataSet> alGroupedByWIDSId = dsTemplateAnalysis.getGroupedDataSets("workitemid,workiteminstance,paramlistid,paramlistversionid,variantid");
			for (DataSet dsCurrentWIDSId : alGroupedByWIDSId) {

				HashMap<String, String> hmFilterOnAnalysis = new HashMap<String, String>();
				String sWIId = dsCurrentWIDSId.getValue(0, "workitemid", "");
				String sWIVersionId = dsCurrentWIDSId.getValue(0, "workiteminstance", "");
				String sPLId = dsCurrentWIDSId.getValue(0, "paramlistid", "");
				String sPLVersionId = dsCurrentWIDSId.getValue(0, "paramlistversionid", "");
				String sVariantId = dsCurrentWIDSId.getValue(0, "variantid", "");

				hmFilterOnAnalysis.put("workitemid", sWIId);
				hmFilterOnAnalysis.put("workiteminstance", sWIVersionId);
				hmFilterOnAnalysis.put("paramlistid", sPLId);
				hmFilterOnAnalysis.put("paramlistversionid", sPLVersionId);
				hmFilterOnAnalysis.put("variantid", sVariantId);


				info("Filter : ", hmFilterOnAnalysis);
				info("Analysis (and laboratory) on sample template : ", dsCurrentWIDSId);


				DataSet dsNewSampleAnalysisFiltered = dsNewSampleAnalysis.getFilteredDataSet(hmFilterOnAnalysis);

				info("Analysis found on new Sample : ", dsNewSampleAnalysisFiltered);

				for(int i=0 ; i<dsCurrentWIDSId.getRowCount() && i<dsNewSampleAnalysisFiltered.getRowCount() ; i++){
					dsNewSampleAnalysisFiltered.setString(i, "u_departmentid", dsCurrentWIDSId.getValue(i, "u_departmentid", ""));
				}
			}

			String an = new StringBuilder("EditAnalysis_").append(sCurrentSample).toString();
			ab.setAction(an, "EditDataSet", "1");
			ab.setActionProperty(an, "sdcid", "Sample" );
			ab.setActionProperty(an, "keyid1", sCurrentSample);
			ab.setActionProperty(an, "paramlistid", dsNewSampleAnalysis.getColumnValues("paramlistid", ";"));
			ab.setActionProperty(an, "paramlistversionid", dsNewSampleAnalysis.getColumnValues("paramlistversionid", ";"));
			ab.setActionProperty(an, "variantid", dsNewSampleAnalysis.getColumnValues("variantid", ";"));
			ab.setActionProperty(an, "dataset", dsNewSampleAnalysis.getColumnValues("dataset", ";"));
			ab.setActionProperty(an, "u_departmentid", dsNewSampleAnalysis.getColumnValues("u_departmentid", ";"));
			ab.setActionProperty(an, "applylock", "N");

		}

		if(ab.getActionCount() > 0)
			ap.processActionBlock(ab);


		info("PROCEDURE ExecuteMonitoring.addAnalysis END...");
	}


	final void addSpecifications(HashSet<String> hsControlPoints, ArrayList<SampleFromTemplate> alCreatedSamples) throws ActionException {


		//Specifications on Control Point and Sample Template
		String sSQLSpec = new StringBuilder(
		"select s2.specid, sp.sdcid, sp.keyid1, s1.securitydepartment, max(s2.specversionid) specversionid ")
		.append("from sdispec sp, spec s1, spec s2 ")
		.append("where  sp.specid=s1.specid ")
		.append("and ( (sp.sdcid='Sample' and sp.keyid1 IN ('").append(getSQLListOfTemplates(alCreatedSamples))
		.append("') ) or (sp.sdcid='SamplePoint' and sp.keyid1 IN ('").append(getSQLListHashSet(hsControlPoints))
		.append("') ) ) ")
		.append("and s1.specid=sp.specid  ")
		.append("and s1.specversionid=sp.specversionid ")
		.append("and s1.specid=s2.specid ")
		.append("and s1.securitydepartment=s2.securitydepartment ")
		.append("and s2.versionstatus='A' ")
		.append("group by s2.specid, sp.sdcid, s1.securitydepartment, sp.keyid1").toString();

		info(sSQLSpec);
		DataSet dsSpec = qp.getSqlDataSet(sSQLSpec);
		info("Specifications retrieved : ");
		info(dsSpec.toString());
		dsSpec.showData();


		//Add specifications to samples
		if(dsSpec.getRowCount() > 0){

			DataSet dsSpecToApply = new DataSet();
			dsSpecToApply.addColumn("sdcid", DataSet.STRING);
			dsSpecToApply.addColumn("keyid1", DataSet.STRING);
			dsSpecToApply.addColumn("specid", DataSet.STRING);
			dsSpecToApply.addColumn("specversionid", DataSet.STRING);

			//Specification on samples
			HashMap<String, String> hmFilter = new HashMap<String, String>();
			hmFilter.put("sdcid", "Sample");
			DataSet dsSpecAtSampleLevel = dsSpec.getFilteredDataSet(hmFilter);

			for(Iterator<SampleFromTemplate> it = alCreatedSamples.iterator();it.hasNext();){

				SampleFromTemplate sftSample = it.next();

				if(dsSpecAtSampleLevel.getRowCount() > 0){


					String sSampleCreated = sftSample.getSNewSampleId();
					String sTemplateId = sftSample.getSTemplate();

					//hmFilter.clear();
					hmFilter.put("keyid1", sTemplateId);
					DataSet dsSpecForCurrentSample = dsSpecAtSampleLevel.getFilteredDataSet(hmFilter);

					for(int m=0;m<dsSpecForCurrentSample.getRowCount();m++){
						dsSpecToApply.copyRow(dsSpecForCurrentSample, m, 1);
						dsSpecToApply.setString(dsSpecToApply.getRowCount()-1, "keyid1", sSampleCreated);
					}

				}

			}


			//Specification on Control Points
			hmFilter.clear();
			hmFilter.put("sdcid", "SamplePoint");
			DataSet dsSpecAtControlPointLevel = dsSpec.getFilteredDataSet(hmFilter);
			info("Specifications at control point level : ");
			info(dsSpecAtControlPointLevel);

			info("Samples created : ");
			info(alCreatedSamples);

			for(Iterator<SampleFromTemplate> it = alCreatedSamples.iterator();it.hasNext();){

				SampleFromTemplate sftSample = it.next();
				String sControlPointId = sftSample.getSControlPoint();

				hmFilter.put("keyid1", sControlPointId);
				DataSet dsFilteredOnSpecToControlPointFound = dsSpecAtControlPointLevel.getFilteredDataSet(hmFilter);

				for(int m=0;m<dsFilteredOnSpecToControlPointFound.getRowCount();m++){
					dsSpecToApply.copyRow(dsFilteredOnSpecToControlPointFound, m, 1);
					dsSpecToApply.setString(dsSpecToApply.getRowCount()-1, "keyid1", sftSample.getSNewSampleId());
				}

			}

			info(new StringBuilder("Specification to apply : ").append(dsSpecToApply.toString()).toString());


			ActionBlock ab = new ActionBlock();

			for(int j=0;j<dsSpecToApply.getRowCount();j++){

				String an = new StringBuilder("AddSpecification").append(j).toString();
				ab.setAction(an, "AddSDISpec", "1");
				ab.setActionProperty(an, "sdcid", "Sample" );
				ab.setActionProperty(an, "keyid1", dsSpecToApply.getValue(j, "keyid1", ""));
				ab.setActionProperty(an, "specid", dsSpecToApply.getValue(j, "specid", ""));
				ab.setActionProperty(an, "specversionid", dsSpecToApply.getValue(j, "specversionid", ""));
				ab.setActionProperty(an, "applylock", "N");
			}

			info("AddSpecification ", ab);
			ap.processActionBlock(ab);
		}

	}

	private void createFromRequestTemplate(){

	}


	final void excludeItem(ActionBlock ab1, String an1, String sSampleTemplateId) throws ActionException{


		//Get information about selected tempalte
		DataSet dsRetrieved=qp.getSqlDataSet(
				new StringBuilder("SELECT * FROM s_sample WHERE s_sampleid = '").append(sSampleTemplateId).append("' ").toString());
		info("dsRetrieved ");
		dsRetrieved.showData();


		HashMap<String, String> hmSampleToAddProperty = new HashMap<String, String>();
		for(int j=0; j<dsRetrieved.getColumnCount(); j++){

			String sCurrentColumnid = dsRetrieved.getColumnId(j).toLowerCase();
			if(dsRetrieved.getValue(0, sCurrentColumnid, "").length()>0) hmSampleToAddProperty.put(sCurrentColumnid, dsRetrieved.getValue(0, sCurrentColumnid, ""));

		}

		//Standards fields
		hmSampleToAddProperty.remove("tracelogid");
		hmSampleToAddProperty.remove("usersequence");
		hmSampleToAddProperty.remove("s_sampleid");
		hmSampleToAddProperty.remove("auditsequence");
		hmSampleToAddProperty.remove("modtool");
		hmSampleToAddProperty.remove("modby");
		hmSampleToAddProperty.remove("createtool");
		hmSampleToAddProperty.remove("createby");
		hmSampleToAddProperty.remove("moddt");
		hmSampleToAddProperty.remove("createdt");

		ab1.setActionProperties(an1, hmSampleToAddProperty);

		ab1.setActionProperty(an1,"templateflag", "N" );

	}


	public void processAction(PropertyList props) {

		info("********** ExecuteMonitoring V2 START ************");
		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		long start = System.currentTimeMillis();

		try{
			processExecution("testMpR");
		}
		catch(ActionException ae){
			exception(ae);
			throw new java.lang.RuntimeException();
		}
		info(new StringBuilder("********** ExecuteMonitoring END ************, TIME : ").append(( System.currentTimeMillis() - start )).append("ms").toString()) ;
	}

	public static void main(String [] args){


		ConnectionProcessor cp = null;
		String connectionid = "";

		try{

			System.out.println("***** CUST_INFO : Action StandAlone Start...");

			//CONNEXION PARAMETERS
			String sRakFileName = "\\\\sapphire2\\ini\\DANONE_DEV.rak";  //Fichier RAK de connexion

			String sUserId = "fr";  //Id Utilisateur de connexion
			String sUserPass = "lvs";  //Password Utilisateur de connexion


			//INPUT PROPERTIES
			PropertyList props = new PropertyList();

			//OPEN CONNEXION (No modification required)
			System.out.println("***** CUST_INFO : Open Connection...");

			File rakFile = new File(sRakFileName);
			cp = new ConnectionProcessor(rakFile);
			connectionid = cp.getConnectionid( rakFile, sUserId, sUserPass );

			if(connectionid == null || connectionid.length() == 0){
				System.out.println("***** CUST_INFO : Connection Error !!!");
				System.exit(1);
			}

			System.out.println("***** CUST_INFO : BaseAction Creation...");

			BaseAction action = new ExecuteMonitoring();
			action.setConnectionId(connectionid);
			action.setRakFile(rakFile);

			System.out.println("***** CUST_INFO : Action StandAloneR5 Start...");

			action.processAction(props);

			System.out.println("***** CUST_INFO : Action StandAloneR5 End.");

		}
		catch (Exception e){
			e.printStackTrace();
			System.out.println("***** CUST_ERROR : Exception : " + e.getMessage());
		}
		finally{
			cp.clearConnection(connectionid);
		}
	}

	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private static void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString()).toString();

		Logger.logInfo(msg);

	}



	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private static void info(Object... objects) {
		info(concat(objects));
	}


	/**
	 * Concat String values by calling Object.toString()
	 * @param objects to concat values from
	 */
	private static String concat(Object... objects) {
		StringBuilder sb = new StringBuilder(100);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				sb.append("NULL OBJECT");
			else if (objects[i] instanceof DataSet)
				if (((DataSet) objects[i]).getRowCount() == 0)
					sb.append("No row returned from the DataSet.");
				else
					sb.append('\n').append(objects[i].toString());
			else
				sb.append(objects[i].toString());
		}
		return sb.toString();
	}

}


final class SampleFromTemplate{

	private String sNewSampleId;
	private String sTemplate;
	private String sControlPoint;

	@Override
	public String toString() {
		return new StringBuilder("\nSample Created ").append(sNewSampleId).append(" from Template ").append(sTemplate).append(", with control point ").append(sControlPoint).toString();
	}

	public SampleFromTemplate(String sNewSampleId){
		this.sNewSampleId = sNewSampleId;
	}

	public SampleFromTemplate(String sNewSampleId, String sTemplateId){

		this.sNewSampleId = sNewSampleId;
		this.sTemplate = sTemplateId;
	}

	private SampleFromTemplate(){

	}

	public String getSTemplate() {
		return sTemplate;
	}

	public void setSTemplate(String fromTemplate) {
		sTemplate = fromTemplate;
	}

	public String getSNewSampleId() {
		return sNewSampleId;
	}

	public String getSControlPoint() {
		return sControlPoint;
	}

	public void setSControlPoint(String controlPoint) {
		sControlPoint = controlPoint;
	}

}

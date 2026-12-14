package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;


/**
 * <B>Description:</B>
 * Add Event By a Event Tempalte Selected in a Prompt on WebPage "EventList".
 *
 *
 * @author Frédéric RABER
 * <BR>SPLIMS LabVantage
 * @version  AddEventByTemplate.java
 * <BR> Creation: 2010/09/21
 * <BR> Modification:
 */
public class AddEventByTemplate extends BaseAction{

    public QueryProcessor qp = null;
    public ActionProcessor ap = null;

    public void processAction(PropertyList props) throws SapphireException{

        Logger.logInfo("----------------- ACTION AddEventByTemplate START ----------------");
        try {
          ap = this.getActionProcessor();
          qp = this.getQueryProcessor();
          //get input parameter
          String sEventTemplateId=props.getProperty("eventtemplateid","");
          String sPointId=props.getProperty("point","");
          String sEquipementId=props.getProperty("equipment","");
          String sNbCopies=props.getProperty("nbcopies","1");
          ArrayList<String> alNewEventId=new ArrayList<String>();
          DataSet dsAllSampleTemp=new DataSet();
          DataSet dsAllSamplesAnalyses=new DataSet();
          DataSet dsAllSamplesSpecs=new DataSet();
          Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : input eventTemplateID: "+sEventTemplateId);
          Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : input point: "+sPointId);
          Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : input equipement: "+sEquipementId);
          Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : input nb copies: "+sNbCopies);

          if(sEventTemplateId.length()==0||sNbCopies.length()==0||((sPointId.length()+sEquipementId.length())==0)){
        	  Logger.logError("***CUSTOM ERROR: AddEventByTemplate : Some input not supplied in the action. Operation failed.");
  			  throw new SapphireException("Some input not supplied in the action. Operation failed.");
          }
          ArrayList alALLDataSet=getEventSampleTemplateInfo(sEventTemplateId,dsAllSampleTemp,dsAllSamplesAnalyses,dsAllSamplesSpecs);
          Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : dsAllSamplesAnalyses");
          dsAllSampleTemp=(DataSet)alALLDataSet.get(0);
          dsAllSamplesAnalyses=(DataSet)alALLDataSet.get(1);
          dsAllSamplesSpecs=(DataSet)alALLDataSet.get(2);

          createEvent(sEventTemplateId,sPointId,sEquipementId,sNbCopies,alNewEventId);
          createSample(sEventTemplateId,alNewEventId,dsAllSampleTemp,dsAllSamplesAnalyses,dsAllSamplesSpecs);
          StringBuffer sOutputNewEventIds=new StringBuffer("");
          for(int i=0;i<alNewEventId.size();i++){
        	  if(i!=0) sOutputNewEventIds.append(";");
        	  sOutputNewEventIds.append(alNewEventId.get(i));
          }
          props.setProperty("neweventid",sOutputNewEventIds.toString());
        }


        catch (SapphireException sapph_e){
            Logger.logError((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
        }catch (Exception e) {
            Logger.logError((new StringBuffer("Exception - ").append(e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
        }
    }

    protected ArrayList getEventSampleTemplateInfo(String sEventTemplateId,DataSet dsAllSampleTemp,DataSet dsAllSamplesAnalyses,DataSet dsAllSamplesSpecs) throws Exception{
        Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : METHOD getEventSampleTemplateInfo START ----------------");
        ArrayList<DataSet> alALLDataSet=new ArrayList<DataSet>();
        // Get Sample Template From Event Template.
        String sSQL = new StringBuilder("SELECT rs.s_sampleid sample, rs.numcopies FROM u_requestsample rs WHERE rs.u_eventid='").append(sEventTemplateId).append("' ").toString();
		dsAllSampleTemp = qp.getSqlDataSet(sSQL);
		Logger.logInfo("***CUSTOM INFO AddEventByTemplate : Sample templates retrieved : ");
		dsAllSampleTemp.showData();

		//Analyses on Samples Template
		String sSQLAnalysis = new StringBuilder(
		"select sd.keyid1, sd.u_departmentid, p2.paramlistid, max(p2.paramlistversionid) paramlistversionid, ")
		//.append("sd.u_remarks,sd.u_inter_printed,sd.u_start_date,sd.u_num_version,sd.u_relevant,sd.u_control_plan, ") Removed by Marc Couture 23/01/2012
		.append("sd.u_remarks,sd.u_inter_printed,sd.u_start_date,sd.u_num_version,sd.u_relevant,sd.u_control_plan,sd.u_relevant_conformity, ") //Add by Marc Couture 23/01/2012
		.append("p2.variantid, p1.securitydepartment, p2.securitydepartment, p2.versionstatus, ISNULL(sd.dataset, 1) dataset, sd.u_departmentid ")
		.append("from sdidata sd, paramlist p1, paramlist p2 ")
		.append("where sd.sdcid='Sample' and sd.keyid1 IN ('").append(dsAllSampleTemp.getColumnValues("sample","','")).append("') ")
		.append("and sd.paramlistid=p1.paramlistid ")
		.append("and sd.paramlistversionid=p1.paramlistversionid ")
		.append("and sd.variantid=p1.variantid ")
		.append("and p1.paramlistid=p2.paramlistid ")
		.append("and p1.variantid=p2.variantid ")
		.append("and p1.securitydepartment=p2.securitydepartment ")
		.append("and p2.versionstatus='A' ")
		.append("group by sd.keyid1, sd.u_departmentid, p2.paramlistid, p2.variantid, p1.securitydepartment, p2.securitydepartment, p2.versionstatus, sd.dataset, ")
		//.append("sd.u_remarks,sd.u_inter_printed,sd.u_start_date,sd.u_num_version,sd.u_relevant,sd.u_control_plan").toString(); Removed by Marc Couture 23/01/2012
		.append("sd.u_remarks,sd.u_inter_printed,sd.u_start_date,sd.u_num_version,sd.u_relevant,sd.u_control_plan,sd.u_relevant_conformity").toString(); //Add by Marc Couture 23/01/2012
		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : sSQLAnalysis : "+sSQLAnalysis);
		dsAllSamplesAnalyses = qp.getSqlDataSet(sSQLAnalysis);
		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : Analysis retrieved : ");
		dsAllSamplesAnalyses.showData();


		//Specifications on  Samples Template
		String sSQLSpec = new StringBuilder("select s2.specid, sp.sdcid, sp.keyid1, s1.securitydepartment, max(s2.specversionid) specversionid ")
		.append("from sdispec sp, spec s1, spec s2 ")
		.append("where  sp.specid=s1.specid ")
		.append("and sp.sdcid='Sample' and sp.keyid1 IN ('").append(dsAllSampleTemp.getColumnValues("sample","','")).append("') ")
		.append("and s1.specid=sp.specid  ")
		.append("and s1.specversionid=sp.specversionid ")
		.append("and s1.specid=s2.specid ")
		.append("and s1.securitydepartment=s2.securitydepartment ")
		.append("and s2.versionstatus='A' ")
		.append("group by s2.specid, sp.sdcid, s1.securitydepartment, sp.keyid1").toString();

		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : sSQLSpec : "+sSQLSpec);
		dsAllSamplesSpecs = qp.getSqlDataSet(sSQLSpec);
		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : Specifications retrieved : ");
		dsAllSamplesSpecs.showData();
		alALLDataSet.add(dsAllSampleTemp);
		alALLDataSet.add(dsAllSamplesAnalyses);
		alALLDataSet.add(dsAllSamplesSpecs);
		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : method getEventSampleTemplateInfo END **********");
		return alALLDataSet;
    }

    protected void createEvent(String sEventTemplateId,String sPointId,String sEquipementId,String sNbCopies, ArrayList<String> alNewEventID) throws Exception{
        Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : METHOD createEvent START ----------------");

        ActionBlock ab = new ActionBlock();
		String an = "AddEvent";
		ab.setAction(an, "AddSDI", "1");
		ab.setActionProperty(an, "sdcid", "Event");
		ab.setActionProperty(an, "templateid", sEventTemplateId);
		ab.setActionProperty(an, "copies",sNbCopies);
		ab.setActionProperty(an, "templateflag", "N" );
		if(sPointId.length()>0){
			ab.setActionProperty(an, "samplepointid", sPointId);
		}
		if(sEquipementId.length()>0){
			ab.setActionProperty(an, "instrumentid", sEquipementId );
		}
		ap.processActionBlock(ab);
		String sNewEventId = ab.getActionProperty(an, "newkeyid1");
		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : sNewEventId = "+sNewEventId);
		String [] sTabEvent=StringUtil.split(sNewEventId,";");
		for(int i=0;i<sTabEvent.length;i++){
			alNewEventID.add(sTabEvent[i]);
		}

    	Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : method createEvent END **********");
    }

    protected void createSample(String sEventTemplateId, ArrayList<String> alNewEventID,DataSet dsAllSampleTemp,DataSet dsAllSamplesAnalyses,DataSet dsAllSamplesSpecs) throws Exception{
        Logger.logInfo("***CUSTOM INFO AddEventByTemplate : METHOD createSample START ----------------");
        String sNewkeyid1="";
        DataSet dsOneSampleAnalyses=new DataSet();
        DataSet dsOneSampleSpecs=new DataSet();
        HashMap<String, String> hmFilter=new HashMap<String, String>();

		Logger.logInfo("***CUSTOM INFO AddEventByTemplate : Sample templates retrieved : ");
		dsAllSampleTemp.showData();

		for(int i=0;i<alNewEventID.size();i++){
			for(int j=0;j<dsAllSampleTemp.getRowCount();j++){
				Logger.logInfo("***CUSTOM INFO AddEventByTemplate : START LOOP new Event ID = "+alNewEventID.get(i) +" && SampleTemplate= " +dsAllSampleTemp.getValue(j,"sample","")+" && nb copies = "+dsAllSampleTemp.getValue(j,"numcopies",""));
				if(dsAllSampleTemp.getInt(j,"numcopies",0)>0){
					sNewkeyid1="";
					HashMap<String, String>  hmAddSample = new HashMap<String, String>();
					hmAddSample.put("sdcid","Sample");
					hmAddSample.put("templateid",dsAllSampleTemp.getValue(j,"sample",""));
					hmAddSample.put("copies",dsAllSampleTemp.getValue(j,"numcopies",""));
					hmAddSample.put("u_eventid", alNewEventID.get(i));
					hmAddSample.put("templateflag","N");
					// les liens à exclure
					hmAddSample.put("excludeworkflow","Y");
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
					hmAddSample.put("excludes_sampledetail","Y");

					ActionBlock ab = new ActionBlock();
					ab.setAction("AddSample","AddSDI","1",hmAddSample);
					ap.processActionBlock(ab);
					sNewkeyid1=ab.getActionProperty("AddSample","newkeyid1");

					Logger.logInfo("***CUSTOM INFO AddEventByTemplate : New Sample Created = "+sNewkeyid1);
					/*String []sTabSample=StringUtil.split(sNewkeyid1,";");
    			for(int k=0;k<sTabSample.length;k++){
    				alCreatedSamples.add(sTabSample[k]);
    			}*/
					hmFilter=new HashMap<String, String>();
					hmFilter.put("keyid1",dsAllSampleTemp.getValue(j,"sample",""));
					dsOneSampleAnalyses=dsAllSamplesAnalyses.getFilteredDataSet(hmFilter);
					dsOneSampleSpecs=dsAllSamplesSpecs.getFilteredDataSet(hmFilter);

					addAnalysis(dsAllSampleTemp.getValue(j,"sample",""),sNewkeyid1,dsOneSampleAnalyses);



					addSpecifications(dsAllSampleTemp.getValue(j,"sample",""),sNewkeyid1,dsOneSampleSpecs);
				}

			}
		}

       	Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : method createSample END **********");
    }


    protected void addAnalysis(String sTemplateSampleId, String sNewSampleIds,DataSet dsOneSampleAnalyses) throws ActionException {
    	Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : method addAnalysis START **********");
    	//create a tab with new sample ids
    	String []sTabSample=StringUtil.split(sNewSampleIds,";");
    	DataSet dsNewAnalysis = new DataSet();
    	DataSet dsNewAnalysisOK=new DataSet();
    	ActionBlock ab = new ActionBlock();

		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : Analysis retrieved : ");
		dsOneSampleAnalyses.showData();

		//Add Analysis from Sample Templates to Planned Samples created
		if(dsOneSampleAnalyses.getRowCount() > 0){

			dsNewAnalysis = new DataSet();
			dsNewAnalysis.addColumn("keyid1", DataSet.STRING);
			dsNewAnalysis.addColumn("paramlistid", DataSet.STRING);
			dsNewAnalysis.addColumn("paramlistversionid", DataSet.STRING);
			dsNewAnalysis.addColumn("variantid", DataSet.STRING);
			dsNewAnalysis.addColumn("dataset", DataSet.NUMBER);
			dsNewAnalysis.addColumn("u_departmentid", DataSet.STRING);
			dsNewAnalysis.addColumn("u_remarks", DataSet.STRING);
			dsNewAnalysis.addColumn("u_inter_printed", DataSet.STRING);
			dsNewAnalysis.addColumn("u_start_date", DataSet.STRING);
			dsNewAnalysis.addColumn("u_num_version", DataSet.STRING);
			dsNewAnalysis.addColumn("u_relevant", DataSet.STRING);
			dsNewAnalysis.addColumn("u_relevant_conformity", DataSet.STRING); //Add by Marc Couture 23/01/2012
			dsNewAnalysis.addColumn("u_control_plan", DataSet.STRING);

			for(int i=0;i<sTabSample.length;i++){
				for(int numRow=0 ; numRow < dsOneSampleAnalyses.getRowCount() ; numRow++){

					int newRow = dsNewAnalysis.addRow();
					dsNewAnalysis.setString(newRow, "keyid1", sTabSample[i]);
					dsNewAnalysis.setString(newRow, "paramlistid", dsOneSampleAnalyses.getValue(numRow, "paramlistid", ""));
					dsNewAnalysis.setString(newRow, "paramlistversionid", dsOneSampleAnalyses.getValue(numRow, "paramlistversionid", ""));
					dsNewAnalysis.setString(newRow, "variantid", dsOneSampleAnalyses.getValue(numRow, "variantid", ""));
					dsNewAnalysis.setNumber(newRow, "dataset", dsOneSampleAnalyses.getValue(numRow, "dataset", "1"));
					dsNewAnalysis.setString(newRow, "u_departmentid", dsOneSampleAnalyses.getValue(numRow, "u_departmentid", ""));
					dsNewAnalysis.setString(newRow, "u_remarks", dsOneSampleAnalyses.getValue(numRow, "u_remarks", ""));
					dsNewAnalysis.setString(newRow, "u_inter_printed", dsOneSampleAnalyses.getValue(numRow, "u_inter_printed", ""));
					dsNewAnalysis.setString(newRow, "u_start_date", dsOneSampleAnalyses.getValue(numRow, "u_start_date", ""));
					dsNewAnalysis.setString(newRow, "u_num_version", dsOneSampleAnalyses.getValue(numRow, "u_num_version", ""));
					dsNewAnalysis.setString(newRow, "u_relevant", dsOneSampleAnalyses.getValue(numRow, "u_relevant", ""));
					dsNewAnalysis.setString(newRow, "u_relevant_conformity", dsOneSampleAnalyses.getValue(numRow, "u_relevant_conformity", "")); //Add by Marc Couture 23/01/2012
					dsNewAnalysis.setString(newRow, "u_control_plan", dsOneSampleAnalyses.getValue(numRow, "u_control_plan", ""));
				}

			}
			Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : dsNewAnalysis for ActionBlock  ");
			dsNewAnalysis.showData();

			//update number of Dataset
			dsNewAnalysisOK=new DataSet();
			dsNewAnalysis.sort("keyid1,paramlistid,paramlistversionid,variantid");
			ArrayList aldsAnalyse=dsNewAnalysis.getGroupedDataSets("keyid1,paramlistid,paramlistversionid,variantid");
			for(int l=0;l<aldsAnalyse.size();l++){
				DataSet dsOneAnalyse=(DataSet)aldsAnalyse.get(l);
				for(int m=0;m<dsOneAnalyse.getRowCount();m++){
					int iDataset=m+1;
					dsOneAnalyse.setValue(m, "dataset",String.valueOf(iDataset) );
				}
				for(int k=0;k<dsOneAnalyse.getRowCount();k++){
					dsNewAnalysisOK.copyRow(dsOneAnalyse,k,1);
        		}
			}
			Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : dsNewAnalysisOK for ActionBlock : "+dsNewAnalysisOK.getRowCount());
			dsNewAnalysisOK.showData();

		}

		if(dsNewAnalysisOK.getRowCount()>0){
			Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : ADD Analysis START");
			ab = new ActionBlock();
			String an = "AddAnalysis";
			ab.setAction(an, "AddDataSet", "1");
			ab.setActionProperty(an, "sdcid", "Sample" );
			ab.setActionProperty(an, "keyid1", dsNewAnalysisOK.getColumnValues("keyid1",";"));
			ab.setActionProperty(an, "paramlistid", dsNewAnalysisOK.getColumnValues("paramlistid", ";"));
			ab.setActionProperty(an, "paramlistversionid", dsNewAnalysisOK.getColumnValues("paramlistversionid", ";"));
			ab.setActionProperty(an, "variantid", dsNewAnalysisOK.getColumnValues("variantid", ";"));
			ab.setActionProperty(an, "dataset", dsNewAnalysisOK.getColumnValues("dataset", ";"));
			ab.setActionProperty(an, "applylock", "N");
			ab.setActionProperty(an, "propsmatch", "Y");
			ap.processActionBlock(ab);
			Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : ADD Analysis END");

			Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : EDIT Analysis START (include custom columns)");
			ab = new ActionBlock();
			an = "EditAnalysis";
			ab.setAction(an, "EditDataSet", "1");
			ab.setActionProperty(an, "sdcid", "Sample" );
			ab.setActionProperty(an, "keyid1", dsNewAnalysisOK.getColumnValues("keyid1",";"));
			ab.setActionProperty(an, "paramlistid", dsNewAnalysisOK.getColumnValues("paramlistid", ";"));
			ab.setActionProperty(an, "paramlistversionid", dsNewAnalysisOK.getColumnValues("paramlistversionid", ";"));
			ab.setActionProperty(an, "variantid", dsNewAnalysisOK.getColumnValues("variantid", ";"));
			ab.setActionProperty(an, "dataset", dsNewAnalysisOK.getColumnValues("dataset", ";"));
			ab.setActionProperty(an, "u_departmentid", dsNewAnalysisOK.getColumnValues("u_departmentid", ";"));
			ab.setActionProperty(an, "u_remarks", dsNewAnalysisOK.getColumnValues("u_remarks", ";"));
			ab.setActionProperty(an, "u_inter_printed", dsNewAnalysisOK.getColumnValues("u_inter_printed", ";"));
			ab.setActionProperty(an, "u_start_date", dsNewAnalysisOK.getColumnValues("u_start_date", ";"));
			ab.setActionProperty(an, "u_num_version", dsNewAnalysisOK.getColumnValues("u_num_version", ";"));
			ab.setActionProperty(an, "u_relevant", dsNewAnalysisOK.getColumnValues("u_relevant", ";"));
			ab.setActionProperty(an, "u_relevant_conformity", dsNewAnalysisOK.getColumnValues("u_relevant_conformity", ";")); //Add by Marc Couture 23/01/2012
			ab.setActionProperty(an, "u_control_plan", dsNewAnalysisOK.getColumnValues("u_control_plan", ";"));
			ab.setActionProperty(an, "applylock", "N");
			ab.setActionProperty(an, "propsmatch", "Y");
			ap.processActionBlock(ab);
			Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : EDIT Analysis END (include custom columns)");

		}

		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : method addAnalysis END **********");
	}


	protected void addSpecifications(String sTemplateSampleId, String sNewSampleIds,DataSet dsOneSampleSpecs) throws ActionException {
		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : method addSpecifications START **********");
		//create a tab with new sample ids
    	String []sTabSample=StringUtil.split(sNewSampleIds,";");

		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : Specifications retrieved : ");
		dsOneSampleSpecs.showData();

		//Add specifications to samples
		if(dsOneSampleSpecs.getRowCount() > 0){

			DataSet dsSpecToApply = new DataSet();
			dsSpecToApply.addColumn("sdcid", DataSet.STRING);
			dsSpecToApply.addColumn("keyid1", DataSet.STRING);
			dsSpecToApply.addColumn("specid", DataSet.STRING);
			dsSpecToApply.addColumn("specversionid", DataSet.STRING);


			for(int i=0;i<sTabSample.length;i++){
				for(int numRow=0 ; numRow < dsOneSampleSpecs.getRowCount() ; numRow++){
					int newRow = dsSpecToApply.addRow();
					dsSpecToApply.setString(newRow, "keyid1", sTabSample[i]);
					dsSpecToApply.setString(newRow, "specid", dsOneSampleSpecs.getValue(numRow, "specid", ""));
					dsSpecToApply.setString(newRow, "specversionid", dsOneSampleSpecs.getValue(numRow, "specversionid", ""));
				}
			}
			Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : dsSpecToApply for ActionBlock  ");
			dsSpecToApply.showData();

			if(dsSpecToApply.getRowCount()>0){
				ActionBlock ab = new ActionBlock();
				Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : Add Specification START");
				for(int i=0;i<dsSpecToApply.getRowCount();i++){
					String an = new StringBuffer("AddSpecification").append(i).toString();
					ab.setAction(an, "AddSDISpec", "1");
					ab.setActionProperty(an, "sdcid", "Sample" );
					ab.setActionProperty(an, "keyid1", dsSpecToApply.getValue(i,"keyid1", ""));
					ab.setActionProperty(an, "specid", dsSpecToApply.getValue(i,"specid", ""));
					ab.setActionProperty(an, "specversionid", dsSpecToApply.getValue(i,"specversionid", ""));
					ab.setActionProperty(an, "applylock", "N");
				}
				if(ab.getActionCount()>0){
					ap.processActionBlock(ab);
				}
				Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : Add Specification END");
			}
		}
		Logger.logInfo("***CUSTOM INFO: AddEventByTemplate : method addSpecifications END **********");

	}


}

package sapphire.custom.danoneworld;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.accessor.SequenceProcessor;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ControlPlanRecorder {

	private final ActionProcessor ap;
	private QueryProcessor qp;
	private SequenceProcessor sp;
	private boolean incidentFlag = false;

	public ControlPlanRecorder(ActionProcessor ap){
		this.ap = ap;
	}
	
	public ControlPlanRecorder(ActionProcessor ap, QueryProcessor qp, SequenceProcessor sp){
		this.ap = ap;
		this.qp = qp;
		this.sp = sp;
	}

	/**
	 * Call to record data into database
	 * @throws ActionException
	 */
	public String persistData(DataSet dsSampleToCreate, DataSet dsAnalysisToCreate, DataSet dsSpecToCreate, boolean bInNewTransaction) throws ActionException{

			if(dsAnalysisToCreate.isValidColumn("incidentid")){
				incidentFlag = true;
			}
			
			debug("incidentFlag : "+incidentFlag);
			debug("Samples to create : ", dsSampleToCreate);

			//Record Samples
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "Sample");
			pl.setProperty("copies", Integer.toString(dsSampleToCreate.getRowCount()));
			pl.setProperty("sampledesc", dsSampleToCreate.getColumnValues("sampledesc", ";"));
			pl.setProperty("samplestatus", dsSampleToCreate.getColumnValues("samplestatus", ";"));
			pl.setProperty("batchid", dsSampleToCreate.getColumnValues("batchid", ";"));
			pl.setProperty("reviewrequiredflag", dsSampleToCreate.getColumnValues("reviewrequiredflag", ";"));
			pl.setProperty("u_sampling_dt", dsSampleToCreate.getColumnValues("u_sampling_dt", ";"));
			pl.setProperty("collectiondt", dsSampleToCreate.getColumnValues("collectiondt", ";"));
			pl.setProperty("productid", dsSampleToCreate.getColumnValues("productid", ";"));
			pl.setProperty("securitydepartment", dsSampleToCreate.getColumnValues("securitydepartment", ";"));
			pl.setProperty("supplierid", dsSampleToCreate.getColumnValues("u_supplierid", ";"));
			pl.setProperty("samplepointid", dsSampleToCreate.getColumnValues("samplepointid", ";"));
			pl.setProperty("u_process_phase", dsSampleToCreate.getColumnValues("u_process_phase", ";"));
			pl.setProperty("u_supplier", dsSampleToCreate.getColumnValues("u_supplier", ";"));
			pl.setProperty("u_productionstage", dsSampleToCreate.getColumnValues("u_productionstage", ";"));
			pl.setProperty("u_process_phase", dsSampleToCreate.getColumnValues("u_process_phase", ";"));
			pl.setProperty("sampletypeid", dsSampleToCreate.getColumnValues("sampletypeid", ";"));
			pl.setProperty("u_production_dt", dsSampleToCreate.getColumnValues("u_production_dt", ";"));
			pl.setProperty("u_prep_required_flag", dsSampleToCreate.getColumnValues("u_prep_required_flag", ";"));
			pl.setProperty("u_localtime", dsSampleToCreate.getColumnValues("u_localtime", ";"));
			pl.setProperty("securityuser", dsSampleToCreate.getColumnValues("securityuser", ";"));
			pl.setProperty("u_erp_number", dsSampleToCreate.getColumnValues("u_erp_number", ";"));
			pl.setProperty("u_first_carton", dsSampleToCreate.getColumnValues("u_first_carton", ";"));
			pl.setProperty("skipaddspecsfromproductsrule", "Y");

			if(dsSampleToCreate.isValidColumn("u_palletid"))
				pl.setProperty("u_palletid", dsSampleToCreate.getColumnValues("u_palletid", ";"));

			pl.setProperty("propsmatch", "Y");
			ap.processAction("AddSDI", "1", pl, bInNewTransaction);

			//get correspondance between increment and newkeyid1
			String sNewKeyid1List = pl.getProperty("newkeyid1");
			String []sNewKeyId1Tab = sNewKeyid1List.split(";");
			HashMap<Integer, String> hmSubstitutionCode = new HashMap<Integer, String>();
			for (int i = 0; i < dsSampleToCreate.getRowCount(); i++) {
				hmSubstitutionCode.put(dsSampleToCreate.getInt(i, "sampleincrement"), sNewKeyId1Tab[i]);
			}


			//Add dataset to samples
			for (int i = 0; i < dsAnalysisToCreate.getRowCount(); i++) {
				dsAnalysisToCreate.setString(i, "keyid1", hmSubstitutionCode.get(new Integer(dsAnalysisToCreate.getValue(i, "sampleincrement"))));
			}

			debug("dataset to create : ", dsAnalysisToCreate);

			ArrayList<DataSet> alDSByKeyId1 = dsAnalysisToCreate.getGroupedDataSets("keyid1");
			ActionBlock ab = new ActionBlock();
			int index=0;
			for (DataSet dataSet : alDSByKeyId1) {
				dataSet.addColumn("usersequencestring", DataSet.STRING);
				String nbdigit = new StringBuilder("%0").append(String.valueOf(dataSet.getRowCount()-1).length()).append("d").toString();
				for (int j=0; j<dataSet.getRowCount(); j++) dataSet.setString(j, "usersequencestring", String.format(nbdigit, j));
					
				debug("dataset to create by sample : ", dataSet);
				pl = new PropertyList();
				pl.setProperty("sdcid", "Sample");
				pl.setProperty("keyid1", dataSet.getColumnValues("keyid1", ";"));
				pl.setProperty("paramlistid", dataSet.getColumnValues("paramlistid", ";"));
				pl.setProperty("paramlistversionid", dataSet.getColumnValues("paramlistversionid", ";"));
				pl.setProperty("variantid", dataSet.getColumnValues("variantid", ";"));
				pl.setProperty("dataset", dataSet.getColumnValues("dataset", ";"));
				pl.setProperty("u_departmentid", dataSet.getColumnValues("laboratoryid", ";"));
				pl.setProperty("u_relevant", dataSet.getColumnValues("relevant", ";"));
				pl.setProperty("u_control_plan", dataSet.getColumnValues("planid", ";"));
				pl.setProperty("u_qcshipmentflag", dataSet.getColumnValues("u_qcshipmentflag", ";"));
				//qcshipmentflag
				pl.setProperty("u_relevant_conformity", dataSet.getColumnValues("relevant_conformity", ";"));
				pl.setProperty("usersequence", dataSet.getColumnValues("usersequencestring", ";"));
				pl.setProperty("propsmatch", "Y");
				pl.setProperty("skippostadddatasetrule", "Y");
				ab.setAction("adddataset".concat(Integer.toString(index++)), "AddDataSet", "1", pl);
			}
			ap.processActionBlock(ab, bInNewTransaction);
			
			if(incidentFlag){
				generateIncidentItem(dsAnalysisToCreate);
			}


			//Add spec to samples
			debug("spec to create : ", dsSpecToCreate);
			for (int i = 0; i < dsSpecToCreate.getRowCount(); i++) {
				dsSpecToCreate.setString(i, "keyid1", hmSubstitutionCode.get(new Integer(dsSpecToCreate.getValue(i, "sampleincrement"))));
			}
			ArrayList<DataSet> alSpecByKeyId1 = dsSpecToCreate.getGroupedDataSets("keyid1");
			ActionBlock ab2 = new ActionBlock();
			index=0;
			for (DataSet spec : alSpecByKeyId1) {
				pl = new PropertyList();
				pl.setProperty("sdcid", "Sample");
				pl.setProperty("keyid1", spec.getValue(0, "keyid1"));
				pl.setProperty("specid", spec.getColumnValues("specid", ";"));
				pl.setProperty("specversionid", spec.getColumnValues("specversionid", ";"));
				pl.setProperty("propsmatch", "Y");
				pl.setProperty("skipaddspecsfromproductsrule", "Y");
				ab2.setAction("addsdispec".concat(Integer.toString(index++)), "AddSDISpec", "1", pl);
			}
			ap.processActionBlock(ab2, bInNewTransaction);



			//update dataset status
			pl = new PropertyList();
			pl.setProperty("sdcid", "Sample");
			pl.setProperty("keyid1", sNewKeyid1List);
			ap.processAction("UpdateDatasetStatus", "1", pl, bInNewTransaction);


			return sNewKeyid1List;

	}

	private void generateIncidentItem(DataSet dsAnalysisToCreate) throws ActionException{
		Logger.logInfo(" Function generateIncidentItem start 3");
		String sSampleids = OpalUtil.getUniqueValues(dsAnalysisToCreate.getColumnValues("keyid1", ";"),";");
		StringBuffer sbSqlSdiDataItem = new StringBuffer();
		sbSqlSdiDataItem.append(" SELECT sdcid, keyid1, paramlistid, paramlistversionid, variantid, CAST(dataset AS NVARCHAR) AS chardataset, paramid, paramtype, CAST(replicateid AS NVARCHAR) AS charreplicateid ");
		sbSqlSdiDataItem.append(" FROM sdidataitem ");
		sbSqlSdiDataItem.append(" WHERE sdcid = 'Sample' ");
		sbSqlSdiDataItem.append(" AND keyid1 IN ('").append(sSampleids.replaceAll(";", "','")).append("')");
		
		DataSet dsSqlSdiDataItem = qp.getSqlDataSet(sbSqlSdiDataItem.toString());
		Logger.logInfo("dsSqlSdiDataItem.showData(): ");
		dsSqlSdiDataItem.showData();
		
		DataSet dsIncidenItem = new DataSet();
		
		for(int i=0; i<dsSqlSdiDataItem.getRowCount(); i++){
			String sCurtSampleid = dsSqlSdiDataItem.getValue(i, "keyid1", "");
			String sCurtPlid= dsSqlSdiDataItem.getValue(i, "paramlistid", "");
			String sCurtPlVersionid= dsSqlSdiDataItem.getValue(i, "paramlistversionid", "");
			String sCurtVariantid= dsSqlSdiDataItem.getValue(i, "variantid", "");
			String sCurtDataset= dsSqlSdiDataItem.getValue(i, "chardataset", "");
			String sCurtParamid= dsSqlSdiDataItem.getValue(i, "paramid", "");
			String sCurtParamtype= dsSqlSdiDataItem.getValue(i, "paramtype", "");
			String sCurtReplicateid= dsSqlSdiDataItem.getValue(i, "charreplicateid", "");

			Logger.logInfo("sCurtSampleid: "+sCurtSampleid);
			Logger.logInfo("sCurtPlid: "+sCurtPlid);
			Logger.logInfo("sCurtPlVersionid: "+sCurtPlVersionid);
			Logger.logInfo("sCurtVariantid: "+sCurtVariantid);
			Logger.logInfo("sCurtDataset: "+sCurtDataset);
			Logger.logInfo("sCurtParamid: "+sCurtParamid);
			Logger.logInfo("sCurtParamtype: "+sCurtParamtype);
			Logger.logInfo("sCurtReplicateid: "+sCurtReplicateid);
			
			HashMap<String, String> hmFilter = new HashMap<String, String>();
		    hmFilter.put("keyid1", sCurtSampleid);
		    hmFilter.put("paramlistid", sCurtPlid);
		    hmFilter.put("paramlistversionid", sCurtPlVersionid);
		    hmFilter.put("variantid", sCurtVariantid);
		    hmFilter.put("dataset", sCurtDataset);
  
		    DataSet dsAnalysisToCreateFiltered = dsAnalysisToCreate.getFilteredDataSet(hmFilter);
		    String sIncidentId = dsAnalysisToCreateFiltered.getValue(0, "incidentid", "");
		    
		    Logger.logInfo("dsAnalysisToCreateFiltered.showData(): ");
		    dsAnalysisToCreateFiltered.showData();
		    
		    Logger.logInfo("sIncidentId: "+sIncidentId);		
		   
			if(!sIncidentId.equals("")){
				int iRow = dsIncidenItem.addRow();
				dsIncidenItem.setString(iRow, "sampleid", sCurtSampleid);
				dsIncidenItem.setString(iRow, "paramlistid", sCurtPlid);
				dsIncidenItem.setString(iRow, "paramlistversionid", sCurtPlVersionid);
				dsIncidenItem.setString(iRow, "variantid", sCurtVariantid);
				dsIncidenItem.setString(iRow, "dataset", sCurtDataset);
				dsIncidenItem.setString(iRow, "paramid", sCurtParamid);
				dsIncidenItem.setString(iRow, "paramtype", sCurtParamtype);
				dsIncidenItem.setString(iRow, "replicateid", sCurtReplicateid);
				dsIncidenItem.setString(iRow, "incidentid", sIncidentId);
	
			} 
			
		}
		
		Logger.logInfo("dsIncidenItem: ");
		dsIncidenItem.showData();
		
		if(dsIncidenItem.getRowCount() > 0){
			for(int i=0 ; i<dsIncidenItem.getRowCount() ; i++){
				String sIncidentid = dsIncidenItem.getValue(i, "incidentid", "");
				Logger.logInfo("TEST : "+ sIncidentid);
				StringBuilder sbIncidentItemId = new StringBuilder(sIncidentid).append('-');
				int numSeq = sp.getSequence("incidentitem", sbIncidentItemId.toString(), 1, 1);
				DecimalFormat df2 = new DecimalFormat("0000");
				dsIncidenItem.setString(i, "incidentitemid", sbIncidentItemId.append(df2.format(numSeq)).toString());

				Logger.logInfo("TEST2 : "+ sbIncidentItemId.append(df2.format(numSeq)));
				
				
			}
			
			Logger.logInfo("incidentitemid: "+dsIncidenItem.getColumnValues("incidentitemid", ";"));
			
			try{
				ActionBlock ab = new ActionBlock();
				
				String ActionName = "AddIncitemItem";
				ab.setAction(ActionName, "AddSDIDetail", "1");
				ab.setActionProperty(ActionName, "sdcid", "LV_Incdt");
				ab.setActionProperty(ActionName, "incidentid", dsIncidenItem.getColumnValues("incidentid", ";"));
				ab.setActionProperty(ActionName, "incidentitemid", dsIncidenItem.getColumnValues("incidentitemid", ";"));
				ab.setActionProperty(ActionName, "linkid", "incident items");
				ab.setActionProperty(ActionName, "sourcesdcid", "Sample");
				ab.setActionProperty(ActionName, "sourcekeyid1", dsIncidenItem.getColumnValues("sampleid", ";"));
				ab.setActionProperty(ActionName, "paramlistid", dsIncidenItem.getColumnValues("paramlistid", ";"));
				ab.setActionProperty(ActionName, "paramlistversionid", dsIncidenItem.getColumnValues("paramlistversionid", ";"));
				ab.setActionProperty(ActionName, "variantid", dsIncidenItem.getColumnValues("variantid", ";"));
				ab.setActionProperty(ActionName, "dataset", dsIncidenItem.getColumnValues("dataset", ";"));
				ab.setActionProperty(ActionName, "paramid", dsIncidenItem.getColumnValues("paramid", ";"));
				ab.setActionProperty(ActionName, "paramtype", dsIncidenItem.getColumnValues("paramtype", ";"));
				ab.setActionProperty(ActionName, "replicateid", dsIncidenItem.getColumnValues("replicateid", ";"));
				ab.setActionProperty(ActionName, "propsmatch", "Y");
				ap.processActionBlock(ab);
			}catch(Exception e){
				Logger.logError("generateIncidentItem", new StringBuilder("Exception -> ").append(e.getMessage()).toString());
				throw new ActionException("generateIncidentItem", e.getMessage());
			}
		}

		Logger.logInfo(" Function generateIncidentItem end.");
	}

	private static void debug(Object ... o){
		CustomLogUtil.debug("ExecuteControlPlan", o);
	}


	private void info(Object ... o){
		CustomLogUtil.info("ExecuteControlPlan", o);
	}


}

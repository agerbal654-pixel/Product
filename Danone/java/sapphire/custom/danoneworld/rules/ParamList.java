package sapphire.custom.danoneworld.rules;

import java.util.ArrayList;
import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class ParamList extends BaseSDCRules {

	QueryProcessor qp;

	public void preAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{
		updateVersion(sdidata);
	}

	public void preEdit(SDIData sdidata, PropertyList propertylist) throws SapphireException{
		updateVersion(sdidata);
		updateAnalysis(sdidata);
	}

	private void updateVersion(SDIData sdidata){
		message("Business Rule ParamList pre(Add/Edit) START ...");
		qp = this.getQueryProcessor();
		DataSet dsParamList = sdidata.getDataset("primary");
		message("dsParamList");
		dsParamList.showData();

		if(dsParamList.isValidColumn("u_num_version") && dsParamList.isValidColumn("paramlistid") && dsParamList.isValidColumn("securitydepartment")){
			for(int i=0; i<dsParamList.getRowCount(); i++) {
				String newParamListId = dsParamList.getValue(i, "PARAMLISTID", "");
				String newDepartment = dsParamList.getValue(i, "securitydepartment", "");
				String newVariant = dsParamList.getValue(i, "variantid", "");
				String oldParamListId = getOldPrimaryValue(dsParamList, i, "PARAMLISTID");
				String oldDepartment = getOldPrimaryValue(dsParamList, i, "securitydepartment");
				String oldVariant = getOldPrimaryValue(dsParamList, i, "variantid");

				if(!newParamListId.equals(oldParamListId) || !newDepartment.equals(oldDepartment) || !newVariant.equals(oldVariant)){

					DataSet dsParamListBDD = qp.getSqlDataSet(
							new StringBuilder("select max(u_num_version) nummax ")
							.append("from paramlist ")
							.append("where paramlistid='").append(dsParamList.getValue(i, "paramlistid", "")).append("' ")
							.append("AND securitydepartment='").append(dsParamList.getValue(i, "securitydepartment", "")).append("' ")
							.append("AND variantid='").append(dsParamList.getValue(i, "variantid", "")).append("' ").toString());
					//Incrementation of the internal version number (Bamboo version) is the field "Department" is changed during edition
					if(dsParamListBDD.getRowCount()==0){
						dsParamList.setNumber(i, "u_num_version", 1);
					}
					else{
						int versionBDD = Integer.parseInt(dsParamListBDD.getValue(0, "nummax", "0"));
						dsParamList.setNumber(i, "u_num_version", ++versionBDD);
					}
				}
			}
		}
		message("Business Rule ParamList pre(Add/Edit) END ...");
	}
	
	/**
	 * When a paramlist is set to current, sdidata are updated in Sample Templates and Workitemtem
	 * See mantis 0019849 - FRS : 171020_FDS_BAMBOO_Mantis.docx 
	 * @param sdidata
	 * @throws SapphireException
	 */
	private void updateAnalysis(SDIData sdidata) throws SapphireException{
		Logger.logInfo("Business Rule ParamList preEdit updateAnalysis START...");
		
		DataSet dsPlSetToCurrent = getPlSetToCurrent(sdidata);
		updateAnalysisOnWi(dsPlSetToCurrent);
		updateAnalysisOnSmpTpl(dsPlSetToCurrent);
		
		Logger.logInfo("Business Rule ParamList preEdit updateAnalysis END.");
	}
	
	/**
	 * Return ParamList set to current
	 * @param sdidata
	 * @return
	 * @throws SapphireException
	 */
	private DataSet getPlSetToCurrent(SDIData sdidata) throws SapphireException{
		Logger.logInfo("Business Rule ParamList preEdit getPlSetToCurrent START...");
		
		DataSet dsParamList = sdidata.getDataset("primary");
		Logger.logInfo("dsParamList: ");
		dsParamList.showData();

//		DataSet dsBeforeParamList = (getBeforeEditImage()).getDataset("primary");
//		Logger.logInfo("dsBeforeParamList: ");
//		dsBeforeParamList.showData();
		
		DataSet dsPlSetToCurrent = new DataSet();
		
		if(dsParamList.isValidColumn("versionstatus")){
			String sOldVersionstatus;
			String sNewVersionstatus;
			
			for(int i=0; i<dsParamList.getRowCount(); i++){
				sOldVersionstatus = getOldPrimaryValue(dsParamList, i, "versionstatus");
				sNewVersionstatus = dsParamList.getValue(i, "versionstatus", "");

				if(!sOldVersionstatus.equals(sNewVersionstatus) && sNewVersionstatus.equals("C")){
					dsPlSetToCurrent.copyRow(dsParamList, i, 1);
				}
			}
		}
			
		
		Logger.logInfo("Business Rule ParamList preEdit getPlSetToCurrent END.");
		return dsPlSetToCurrent;
	}
	
	/**
	 * When a paramlist is set to current this method will
	 * - find all workitems containinig this analysis
	 * - update the analysis in the workitems to correspond to the new "Current analysis" 
	 * See mantis 0019849 - FRS : 171020_FDS_BAMBOO_Mantis.docx
	 * @param sdidata
	 * @throws SapphireException
	 */
	private DataSet updateAnalysisOnWi(DataSet dsPlSetToCurrent) throws SapphireException{
		Logger.logInfo("Business Rule ParamList preEdit updateAnalysisOnWi START...");
		
		if(dsPlSetToCurrent.getRowCount()>0){
			
//			Logger.logInfo("dsPlSetToCurrent: ");
//			dsPlSetToCurrent.showData();
			String sPlIds = dsPlSetToCurrent.getColumnValues("paramlistid", ";");

			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT workitemid, workitemitemid, workitemversionid, workitemitemdesc, sdcid, keyid1, keyid2, keyid3, ");
			sbSQL.append("mandatoryflag, forcenewflag, usersequence, repeatcount, workitemitemrule  ");
			sbSQL.append("FROM workitemitem ");
			sbSQL.append("WHERE sdcid='ParamList' ");
			sbSQL.append("AND keyid1 in ('").append(sPlIds.replaceAll(";", "','")).append("') ");
			sbSQL.append("ORDER BY workitemid, workitemitemid ");
			DataSet dsWiItemInfoToFilter = qp.getSqlDataSet(sbSQL.toString());
			
//			Logger.logInfo("dsWiItemInfoToFilter: ");
//			dsWiItemInfoToFilter.showData();
			
			if(dsWiItemInfoToFilter.getRowCount()>0){
				String sCurrentPlId;
				String sCurrentVersion;
				String sCurrentPlVar;
				HashMap<String,String> hmFilter;
				DataSet dsWiItemInfo = new DataSet();
				DataSet dsWiItemInfoFiltered;
				
				for(int i=0; i<dsPlSetToCurrent.getRowCount(); i++){
					sCurrentPlId = dsPlSetToCurrent.getValue(i, "paramlistid", "");
					sCurrentPlVar = dsPlSetToCurrent.getValue(i, "variantid", "");
					sCurrentVersion = dsPlSetToCurrent.getValue(i, "paramlistversionid", "");
					
					hmFilter = new HashMap<String,String>();
					hmFilter.put("keyid1",sCurrentPlId);
					hmFilter.put("keyid3",sCurrentPlVar);
					
					dsWiItemInfoFiltered = dsWiItemInfoToFilter.getFilteredDataSet(hmFilter);
					
//					Logger.logInfo("dsWiItemInfoFiltered: ");
//					dsWiItemInfoFiltered.showData();
					
					for(int j=0; j<dsWiItemInfoFiltered.getRowCount(); j++){
						dsWiItemInfo.copyRow(dsWiItemInfoFiltered, j, 1);
						dsWiItemInfo.setString((dsWiItemInfo.getRowCount()-1), "newplversion", sCurrentVersion);
					}
					
					
				}
				
				Logger.logInfo("dsWiItemInfo: ");
				dsWiItemInfo.showData();
				
				if(dsWiItemInfo.getRowCount()>0){
					
					String sWorkitemIds = dsWiItemInfo.getColumnValues("workitemid", ";");
					String sWorkitemversionids = dsWiItemInfo.getColumnValues("workitemversionid", ";");;
					String rsetid = getDAMProcessor().createLockedRSet("WorkItem",sWorkitemIds,sWorkitemversionids,null );
					
					PropertyList plDeleteWiItem= new PropertyList();
					plDeleteWiItem.setProperty("sdcid", "WorkItem");
					plDeleteWiItem.setProperty("linkid", "WorkItemItems");
					plDeleteWiItem.setProperty("workitemid", dsWiItemInfo.getColumnValues("workitemid", "|"));
					plDeleteWiItem.setProperty("workitemversionid", dsWiItemInfo.getColumnValues("workitemversionid", "|"));
					plDeleteWiItem.setProperty("workitemitemid", dsWiItemInfo.getColumnValues("workitemitemid", "|"));
					plDeleteWiItem.setProperty("separator", "|");
					this.getActionProcessor().processAction("DeleteSDIDetail","1",plDeleteWiItem);

					
					PropertyList plAddWiItem= new PropertyList();
					plAddWiItem.setProperty("sdcid", "WorkItem");
					plAddWiItem.setProperty("linkid", "WorkItemItems");
					plAddWiItem.setProperty("workitemid", dsWiItemInfo.getColumnValues("workitemid", "|"));
					plAddWiItem.setProperty("workitemversionid", dsWiItemInfo.getColumnValues("workitemversionid", "|"));
					plAddWiItem.setProperty("workitemitemid", dsWiItemInfo.getColumnValues("workitemitemid", "|"));
					plAddWiItem.setProperty("__sdcid", dsWiItemInfo.getColumnValues("sdcid", "|"));
					plAddWiItem.setProperty("__keyid1", dsWiItemInfo.getColumnValues("keyid1", "|"));
					plAddWiItem.setProperty("__keyid2", dsWiItemInfo.getColumnValues("newplversion", "|"));
					plAddWiItem.setProperty("__keyid3", dsWiItemInfo.getColumnValues("keyid3", "|"));
					plAddWiItem.setProperty("workitemitemdesc", dsWiItemInfo.getColumnValues("workitemitemdesc", "|"));
					plAddWiItem.setProperty("repeatcount", dsWiItemInfo.getColumnValues("repeatcount", "|"));
					plAddWiItem.setProperty("forcenewflag", dsWiItemInfo.getColumnValues("forcenewflag", "|"));
					plAddWiItem.setProperty("mandatoryflag", dsWiItemInfo.getColumnValues("mandatoryflag", "|"));
					plAddWiItem.setProperty("workitemitemrule", dsWiItemInfo.getColumnValues("workitemitemrule", "|"));
					plAddWiItem.setProperty("separator", "|");
					this.getActionProcessor().processAction("AddSDIDetail","1",plAddWiItem);	
					
					getDAMProcessor().clearRSet(rsetid);

				}
				
			}
			
		}
		
		Logger.logInfo("Business Rule ParamList preEdit updateAnalysisOnWi END");

		return dsPlSetToCurrent;
	}
	

	/**
	 * When a paramlist is set to current this method will
	 * - find all Sample Template containinig this analysis
	 * - update the analysis in the SampleTemplate to correspond to the new "Current analysis"
	 * See mantis 0019849 - FRS : 171020_FDS_BAMBOO_Mantis.docx 
	 * @param dsPlSetToCurrent
	 * @throws SapphireException
	 */
	private void updateAnalysisOnSmpTpl(DataSet dsPlSetToCurrent) throws SapphireException{
		Logger.logInfo("Business Rule ParamList preEdit updateAnalysisOnSmpTpl START...");

		if(dsPlSetToCurrent.getRowCount()>0){
			updateAnalysisLinkToWiOnSmpTpl(dsPlSetToCurrent);
			updateAnalysisNotLinkToWiOnSmpTpl(dsPlSetToCurrent);
		}
		
		
		Logger.logInfo("Business Rule ParamList preEdit updateAnalysisOnSmpTpl END");
	}
	
	private void updateAnalysisLinkToWiOnSmpTpl(DataSet dsPlSetToCurrent) throws SapphireException{
		Logger.logInfo("Business Rule ParamList preEdit updateAnalysisLinkToWiOnSmpTpl START...");

		String sPlIds = dsPlSetToCurrent.getColumnValues("paramlistid", ";");
		
		// Find DataSets link to a Workitem
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT sdiworkitem.sdcid, sdiworkitem.keyid1, sdiworkitem.workitemid, CAST(sdiworkitem.workiteminstance AS NVARCHAR) workiteminstance, sdiworkitem.workitemversionid, ");
		sbSQL.append("sdidata.paramlistid, sdidata.variantid ");
		sbSQL.append("FROM sdidata JOIN s_sample ON sdidata.keyid1=s_sample.s_sampleid ");
		sbSQL.append("AND sdidata.sdcid='Sample' AND s_sample.templateflag='Y'  ");
		sbSQL.append("JOIN sdiworkitem ON sdiworkitem.keyid1 = sdidata.keyid1 AND sdiworkitem.sdcid=sdidata.sdcid ");
		sbSQL.append("AND sdiworkitem.workitemid = sdidata.sourceworkitemid AND sdiworkitem.workiteminstance=sdidata.sourceworkiteminstance ");
		sbSQL.append("WHERE sdidata.paramlistid IN ('").append(sPlIds.replaceAll(";", "','")).append("') ");
		sbSQL.append("AND sdidata.sourceworkitemid is not null ");
		DataSet dsSdiWiToReplaceToFilter = qp.getSqlDataSet(sbSQL.toString());

//		Logger.logInfo("dsSdiWiToReplaceToFilter: ");
//		dsSdiWiToReplaceToFilter.showData();
		
		HashMap<String,String> hmfilter;
		DataSet dsSdiWiToReplaceTemp = new DataSet();
		DataSet dsSdiWiToReplace = new DataSet();
		
		for(int i=0; i<dsPlSetToCurrent.getRowCount(); i++){
			String sCurrentPlId = dsPlSetToCurrent.getValue(i, "paramlistid", "");
			String sCurrentPlVar = dsPlSetToCurrent.getValue(i, "variantid", "");
			
//			Logger.logInfo("sCurrentPlId: "+sCurrentPlId+", sCurrentPlVar: "+sCurrentPlVar);

			hmfilter = new HashMap<String,String>();
			hmfilter.put("paramlistid", sCurrentPlId);
			hmfilter.put("variantid", sCurrentPlVar);
			
			DataSet dsSdiWiToReplaceFilter = dsSdiWiToReplaceToFilter.getFilteredDataSet(hmfilter);
			for(int j=0; j<dsSdiWiToReplaceFilter.getRowCount(); j++){
				dsSdiWiToReplaceTemp.copyRow(dsSdiWiToReplaceFilter, j, 1);
			}
			
		}
		
		dsSdiWiToReplaceTemp.sort("keyid1, workitemid, workiteminstance");
//		Logger.logInfo("dsSdiWiToReplaceTemp: ");
//		dsSdiWiToReplaceTemp.showData();
		
		ArrayList<DataSet> alSdiWiToReplaceGrp = dsSdiWiToReplaceTemp.getGroupedDataSets("keyid1, workitemid, workiteminstance");
		
		for(DataSet dsSdiWiToReplaceOne : alSdiWiToReplaceGrp){
			Logger.logInfo("dsSdiWiToReplaceOne: ");
			dsSdiWiToReplaceOne.showData();
			
			int iRow = dsSdiWiToReplace.addRow();
			dsSdiWiToReplace.setString(iRow, "keyid1", dsSdiWiToReplaceOne.getValue(0, "keyid1", ""));
			dsSdiWiToReplace.setString(iRow, "workitemid", dsSdiWiToReplaceOne.getValue(0, "workitemid", ""));
			dsSdiWiToReplace.setString(iRow, "workiteminstance", dsSdiWiToReplaceOne.getValue(0, "workiteminstance", ""));
			dsSdiWiToReplace.setString(iRow, "workitemversionid", dsSdiWiToReplaceOne.getValue(0, "workitemversionid", ""));
		}
		
		Logger.logInfo("dsSdiWiToReplace: ");
		dsSdiWiToReplace.showData();
		
		if(dsSdiWiToReplace.getRowCount()>0){
			
			String sSampleTemplatesIds = OpalUtil.getUniqueValues(dsSdiWiToReplace.getColumnValues("keyid1", ";"), ";");
			
			String rsetid = getDAMProcessor().createLockedRSet("Sample",sSampleTemplatesIds,null,null );
			
			StringBuffer sbDataSetInfoBackupToFilter = new StringBuffer();
			sbDataSetInfoBackupToFilter.append("SELECT sdidata.sdcid, sdidata.keyid1, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, sdidata.dataset, ");
			sbDataSetInfoBackupToFilter.append("sdidata.modifiableflag, sdidata.availabilityflag, sdidata.usersequence, ");
			sbDataSetInfoBackupToFilter.append("sdidata.u_departmentid, sdidata.u_relevant, sdidata.u_relevant_conformity, sdidata.u_processphase, ");
			sbDataSetInfoBackupToFilter.append("sdidata.sourceworkitemid, CAST(sdidata.sourceworkiteminstance AS NVARCHAR) sourceworkiteminstance, sdidata.s_cancellableflag ");
			sbDataSetInfoBackupToFilter.append("FROM sdidata WHERE sdcid='Sample' ");
			sbDataSetInfoBackupToFilter.append("AND keyid1 IN ('").append(sSampleTemplatesIds.replaceAll(";","','")).append("') ");
			sbDataSetInfoBackupToFilter.append("ORDER BY sdidata.keyid1, sdidata.sourceworkitemid, sdidata.sourceworkiteminstance, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, sdidata.dataset");
			DataSet dsDataSetInfoBackupToFilter = qp.getSqlDataSet(sbDataSetInfoBackupToFilter.toString());
			
//			Logger.logInfo("dsDataSetInfoBackupToFilter: ");
//			dsDataSetInfoBackupToFilter.showData();
			
			if(dsSdiWiToReplace.getRowCount()>0){

				String sCurrentKeyid1;
				String sCurrentWorkitemid;
				String sCurrentWorkiteminstance;
				String sCurrentWorkitemversionid;
				for(int i=0; i<dsSdiWiToReplace.getRowCount(); i++){
					sCurrentKeyid1 = dsSdiWiToReplace.getValue(i, "keyid1", "");
					sCurrentWorkitemid = dsSdiWiToReplace.getValue(i, "workitemid", "");
					sCurrentWorkiteminstance = dsSdiWiToReplace.getValue(i, "workiteminstance", "");
					sCurrentWorkitemversionid = dsSdiWiToReplace.getValue(i, "workitemversionid", "");
					
					hmfilter = new HashMap<String,String>();
					hmfilter.put("keyid1", sCurrentKeyid1);
					hmfilter.put("sourceworkitemid", sCurrentWorkitemid);
					hmfilter.put("sourceworkiteminstance", sCurrentWorkiteminstance);
					
					DataSet dsDataSetInfoBackup = dsDataSetInfoBackupToFilter.getFilteredDataSet(hmfilter);
					
					Logger.logInfo("dsDataSetInfoBackup: ");
					dsDataSetInfoBackup.showData();
					
//					Logger.logInfo("Deleting sdiworkitem...");
//					Logger.logInfo("sCurrentKeyid1: "+sCurrentKeyid1);
//					Logger.logInfo("sCurrentWorkitemid: "+sCurrentWorkitemid);
//					Logger.logInfo("sCurrentWorkiteminstance: "+sCurrentWorkiteminstance);
					
					PropertyList plDeleteWi= new PropertyList();
					plDeleteWi.setProperty("sdcid", "Sample");
					plDeleteWi.setProperty("keyid1", sCurrentKeyid1);
					plDeleteWi.setProperty("workitemid",sCurrentWorkitemid);
					plDeleteWi.setProperty("workiteminstance", sCurrentWorkiteminstance);
					plDeleteWi.setProperty("cascadedeletes", "Y");
					this.getActionProcessor().processAction("DeleteSDIWorkItem","1",plDeleteWi);
					
					PropertyList plAddWi= new PropertyList();
					plAddWi.setProperty("sdcid", "Sample");
					plAddWi.setProperty("keyid1", sCurrentKeyid1);
					plAddWi.setProperty("workitemid",sCurrentWorkitemid);
					plAddWi.setProperty("workitemversionid", sCurrentWorkitemversionid);
					plAddWi.setProperty("propsmatch", "Y");
					this.getActionProcessor().processAction("AddSDIWorkItem","1",plAddWi);
					String sNewWiinstance = plAddWi.getProperty("workiteminstance","");
					
//					Logger.logInfo("Created sdiworkitem...");
//					Logger.logInfo("sCurrentKeyid1: "+sCurrentKeyid1);
//					Logger.logInfo("sCurrentWorkitemid: "+sCurrentWorkitemid);
//					Logger.logInfo("sCurrentWorkitemversionid: "+sNewWiinstance);
					
					
					StringBuffer sbDataSetCreatedInfo = new StringBuffer();
					sbDataSetCreatedInfo.append("SELECT sdidata.sdcid, sdidata.keyid1, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, sdidata.dataset, ");
					sbDataSetCreatedInfo.append("sdidata.modifiableflag, sdidata.availabilityflag, sdidata.usersequence, ");
					sbDataSetCreatedInfo.append("sdidata.u_departmentid, sdidata.u_relevant, sdidata.u_relevant_conformity, sdidata.u_processphase, ");
					sbDataSetCreatedInfo.append("sdidata.sourceworkitemid, sdidata.sourceworkiteminstance, sdidata.s_cancellableflag ");
					sbDataSetCreatedInfo.append("FROM sdidata WHERE sdcid='Sample' ");
					sbDataSetCreatedInfo.append("AND keyid1 ='").append(sCurrentKeyid1).append("' ");
					sbDataSetCreatedInfo.append("AND sourceworkitemid ='").append(sCurrentWorkitemid).append("' ");
					sbDataSetCreatedInfo.append("AND sourceworkiteminstance ='").append(sNewWiinstance).append("' ");
					sbDataSetCreatedInfo.append("ORDER BY sdidata.keyid1, sdidata.sourceworkitemid, sdidata.sourceworkiteminstance, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, sdidata.dataset");
					DataSet dsDataSetCreatedInfo = qp.getSqlDataSet(sbDataSetCreatedInfo.toString());

					for(int j=0; j<dsDataSetInfoBackup.getRowCount(); j++){
						dsDataSetInfoBackup.setString(j, "updated", "N"); 
					}
						
					Logger.logInfo("dsDataSetInfoBackup: "+i);
					dsDataSetInfoBackup.showData();
					
					Logger.logInfo("dsDataSetCreatedInfo: "+i);
					dsDataSetCreatedInfo.showData();
					
					StringBuffer sbErrorMessage = new StringBuffer("Error: <br/> ");
					sbErrorMessage.append("Analysis of the analysis group '").append(sCurrentWorkitemid).append("' ");
					sbErrorMessage.append("(version ").append(sCurrentWorkitemversionid).append(") ");
					sbErrorMessage.append("do not match with analysis on sample template ").append(sCurrentKeyid1).append(".");
					sbErrorMessage.append("<br/>");
					sbErrorMessage.append("You should probably remove this workitem from the sample template and add it again.");
					
					if(dsDataSetInfoBackup.getRowCount() != dsDataSetCreatedInfo.getRowCount() ){
						Logger.logError(sbErrorMessage.toString());
						throw new SapphireException(sbErrorMessage.toString());
					}

					HashMap<String, String> hmfilter2 ;
					for(int j=0; j<dsDataSetCreatedInfo.getRowCount(); j++){
						 hmfilter2 = new HashMap<String,String>();
						 hmfilter2.put("keyid1", dsDataSetCreatedInfo.getValue(j, "keyid1", ""));
						 hmfilter2.put("paramlistid", dsDataSetCreatedInfo.getValue(j, "paramlistid", ""));
						 hmfilter2.put("variantid", dsDataSetCreatedInfo.getValue(j, "variantid", ""));
						 hmfilter2.put("updated", "N");
						 
						 int iRow=dsDataSetInfoBackup.findRow(hmfilter2);
						 
						 if(iRow>-1){
							dsDataSetInfoBackup.setString(iRow, "updated", "Y");
							dsDataSetCreatedInfo.setString(j,"",dsDataSetInfoBackup.getValue(iRow,"s_sampleid",""));
							
							dsDataSetCreatedInfo.setString(j, "modifiableflag", dsDataSetInfoBackup.getValue(iRow, "modifiableflag", ""));
							dsDataSetCreatedInfo.setString(j, "availabilityflag", dsDataSetInfoBackup.getValue(iRow, "availabilityflag", ""));
							dsDataSetCreatedInfo.setString(j, "u_departmentid", dsDataSetInfoBackup.getValue(iRow, "u_departmentid", ""));
							dsDataSetCreatedInfo.setString(j, "u_relevant", dsDataSetInfoBackup.getValue(iRow, "u_relevant", ""));
							dsDataSetCreatedInfo.setString(j, "u_relevant_conformity", dsDataSetInfoBackup.getValue(iRow, "u_relevant_conformity", ""));
							dsDataSetCreatedInfo.setString(j, "u_relevant_conformity", dsDataSetInfoBackup.getValue(iRow, "u_relevant_conformity", ""));
							dsDataSetCreatedInfo.setString(j, "u_processphase", dsDataSetInfoBackup.getValue(iRow, "u_processphase", ""));
							dsDataSetCreatedInfo.setString(j, "s_cancellableflag", dsDataSetInfoBackup.getValue(iRow, "s_cancellableflag", ""));
							dsDataSetCreatedInfo.setString(j, "u_relevant", dsDataSetInfoBackup.getValue(iRow, "u_relevant", ""));
						}else{
							Logger.logError(sbErrorMessage.toString());
							throw new SapphireException(sbErrorMessage.toString());
						}
						 
						 
					
					}
					
					PropertyList plEditDS= new PropertyList();
					plEditDS.setProperty("sdcid", "Sample");
					plEditDS.setProperty("keyid1", dsDataSetCreatedInfo.getColumnValues("keyid1", ";"));
					plEditDS.setProperty("paramlistid", dsDataSetCreatedInfo.getColumnValues("paramlistid", ";"));
					plEditDS.setProperty("paramlistversionid", dsDataSetCreatedInfo.getColumnValues("paramlistversionid", ";"));
					plEditDS.setProperty("variantid", dsDataSetCreatedInfo.getColumnValues("variantid", ";"));
					plEditDS.setProperty("dataset", dsDataSetCreatedInfo.getColumnValues("dataset", ";"));
					plEditDS.setProperty("modifiableflag", dsDataSetCreatedInfo.getColumnValues("modifiableflag",";"));
					plEditDS.setProperty("availabilityflag", dsDataSetCreatedInfo.getColumnValues("availabilityflag",";"));
					plEditDS.setProperty("u_departmentid", dsDataSetCreatedInfo.getColumnValues("u_departmentid",";"));
					plEditDS.setProperty("u_relevant", dsDataSetCreatedInfo.getColumnValues("u_relevant",";"));
					plEditDS.setProperty("u_relevant_conformity", dsDataSetCreatedInfo.getColumnValues("u_relevant_conformity",";"));
					plEditDS.setProperty("u_processphase", dsDataSetCreatedInfo.getColumnValues("u_processphase",";"));
					plEditDS.setProperty("s_cancellableflag", dsDataSetCreatedInfo.getColumnValues("s_cancellableflag",";"));
					plEditDS.setProperty("u_relevant", dsDataSetCreatedInfo.getColumnValues("u_relevant",";"));
					plEditDS.setProperty("propsmatch", "Y");
					this.getActionProcessor().processAction("EditDataSet","1",plEditDS);
			
				}
				

			}

			getDAMProcessor().clearRSet(rsetid);
		}
		
		
		Logger.logInfo("Business Rule ParamList preEdit updateAnalysisLinkToWiOnSmpTpl END.");
	}	
	
	private void updateAnalysisNotLinkToWiOnSmpTpl(DataSet dsPlSetToCurrent) throws SapphireException{
		Logger.logInfo("Business Rule ParamList preEdit updateAnalysisNotLinkToWiOnSmpTpl START...");

		if(dsPlSetToCurrent.getRowCount()>0){
			String sPlIds = dsPlSetToCurrent.getColumnValues("paramlistid", ";");
			
			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT sdidata.sdcid, sdidata.keyid1, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, sdidata.dataset, ");
			sbSQL.append("sdidata.modifiableflag, sdidata.availabilityflag, sdidata.usersequence, ");
			sbSQL.append("sdidata.u_departmentid, sdidata.u_relevant, sdidata.u_relevant_conformity, sdidata.u_processphase, ");
			sbSQL.append("sdidata.sourceworkitemid, sdidata.sourceworkiteminstance, sdidata.s_cancellableflag ");
			sbSQL.append("FROM sdidata JOIN s_sample ON sdidata.keyid1=s_sample.s_sampleid ");
			sbSQL.append("AND sdidata.sdcid='Sample' AND s_sample.templateflag='Y' ");
			sbSQL.append("WHERE sdidata.paramlistid IN ('").append(sPlIds.replaceAll(";", "','")).append("') ");
			sbSQL.append("AND sdidata.sourceworkitemid is null ");
			sbSQL.append("ORDER BY sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, sdidata.dataset ");
			DataSet dsDataSetInfoToFilter = qp.getSqlDataSet(sbSQL.toString());
						
//			Logger.logInfo("dsDataSetInfoToFilter.showData(): ");
//			dsDataSetInfoToFilter.showData();

			if(dsDataSetInfoToFilter.getRowCount()>0){
				
				String sCurrentPlId;
				String sCurrentVersion;
				String sCurrentPlVar;
				HashMap<String,String> hmFilter;
				DataSet dsDataSetToUpdate = new DataSet();
				DataSet dsDataSetFiltered;
				
				for(int i=0; i<dsPlSetToCurrent.getRowCount(); i++){

					sCurrentPlId = dsPlSetToCurrent.getValue(i, "paramlistid", "");
					sCurrentVersion = dsPlSetToCurrent.getValue(i, "paramlistversionid", "");
					sCurrentPlVar = dsPlSetToCurrent.getValue(i, "variantid", "");
					
					Logger.logInfo("sCurrentPlId: "+sCurrentPlId+", sCurrentVersion: "+sCurrentVersion+", sCurrentPlVar: "+sCurrentPlVar);
					
					hmFilter = new HashMap<String,String>();
					hmFilter.put("paramlistid",sCurrentPlId);
					hmFilter.put("variantid",sCurrentPlVar);
					
					dsDataSetFiltered = dsDataSetInfoToFilter.getFilteredDataSet(hmFilter);
					
//					Logger.logInfo("dsDataSetNotLinkToWiInfoFiltered: ");
//					dsDataSetFiltered.showData();
					for(int j=0; j<dsDataSetFiltered.getRowCount(); j++){
						
						dsDataSetToUpdate.copyRow(dsDataSetFiltered, j, 1);
						Logger.logInfo("sCurrentVersion: "+sCurrentVersion);
						dsDataSetToUpdate.setString((dsDataSetToUpdate.getRowCount()-1), "newplversion", sCurrentVersion);
					}
					
				}
				

//				Logger.logInfo("dsDataSetNotLinkToWiToUpdate: ");
//				dsDataSetToUpdate.showData() ;
	
				
				if(dsDataSetToUpdate.getRowCount()>0){
					Logger.logInfo("Deleting datasets not link to workitems... ");
					

					String sSampleTemplatesIds = OpalUtil.getUniqueValues(dsDataSetToUpdate.getColumnValues("keyid1", ";"), ";");
					
					String rsetid = getDAMProcessor().createLockedRSet("Sample",sSampleTemplatesIds,null,null );
					
					Logger.logInfo("sSampleTemplatesIds:" +sSampleTemplatesIds);
					PropertyList plDeleteDS= new PropertyList();
					plDeleteDS.setProperty("sdcid", "Sample");
					plDeleteDS.setProperty("keyid1", dsDataSetToUpdate.getColumnValues("keyid1", ";"));
					plDeleteDS.setProperty("paramlistid", dsDataSetToUpdate.getColumnValues("paramlistid", ";"));
					plDeleteDS.setProperty("paramlistversionid", dsDataSetToUpdate.getColumnValues("paramlistversionid", ";"));
					plDeleteDS.setProperty("variantid", dsDataSetToUpdate.getColumnValues("variantid", ";"));
					plDeleteDS.setProperty("dataset", dsDataSetToUpdate.getColumnValues("dataset", ";"));
					this.getActionProcessor().processAction("DeleteDataSet","1",plDeleteDS);
					

					Logger.logInfo("Create new datasets not link to a workitems... ");
					PropertyList plAddDS= new PropertyList();
					plAddDS.setProperty("sdcid", "Sample");
					plAddDS.setProperty("keyid1", dsDataSetToUpdate.getColumnValues("keyid1", ";"));
					plAddDS.setProperty("paramlistid", dsDataSetToUpdate.getColumnValues("paramlistid", ";"));
					plAddDS.setProperty("paramlistversionid", dsDataSetToUpdate.getColumnValues("newplversion", ";")); // Create a new dataset with the correct version 
					plAddDS.setProperty("variantid", dsDataSetToUpdate.getColumnValues("variantid", ";"));
					plAddDS.setProperty("dataset", dsDataSetToUpdate.getColumnValues("dataset", ";"));
					plAddDS.setProperty("modifiableflag", dsDataSetToUpdate.getColumnValues("modifiableflag",";"));
					plAddDS.setProperty("availabilityflag", dsDataSetToUpdate.getColumnValues("availabilityflag",";"));
					plAddDS.setProperty("usersequence", dsDataSetToUpdate.getColumnValues("usersequence",";"));
					plAddDS.setProperty("u_departmentid", dsDataSetToUpdate.getColumnValues("u_departmentid",";"));
					plAddDS.setProperty("u_relevant", dsDataSetToUpdate.getColumnValues("u_relevant",";"));
					plAddDS.setProperty("u_relevant_conformity", dsDataSetToUpdate.getColumnValues("u_relevant_conformity",";"));
					plAddDS.setProperty("u_processphase", dsDataSetToUpdate.getColumnValues("u_processphase",";"));
					plAddDS.setProperty("s_cancellableflag", dsDataSetToUpdate.getColumnValues("s_cancellableflag",";"));
					plAddDS.setProperty("u_relevant", dsDataSetToUpdate.getColumnValues("u_relevant",";"));
					plAddDS.setProperty("propsmatch", "Y");
					this.getActionProcessor().processAction("AddDataSet","1",plAddDS);
					
					getDAMProcessor().clearRSet(rsetid);

				}
			}
		}
		
		Logger.logInfo("Business Rule ParamList preEdit updateAnalysisNotLinkToWiOnSmpTpl END.");
	}


	private void message(String message){
		logger.info(new StringBuilder("******** CUST_INFO : ").append(message).toString());
	}

	@Override
	public boolean requiresBeforeEditImage() {
		return true;
	}
}

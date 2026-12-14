// Package
package sapphire.custom.danoneworld;

// Imports
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
import sapphire.xml.PropertyListCollection;

import com.labvantage.sapphire.BaseAccessor;
import com.labvantage.sapphire.BaseCustom;
import sapphire.util.ConnectionInfo;
import sapphire.util.M18NUtil;

/**
 * Action to Import Sample
 * @author Alexandre MAIRE
 * @version 2016/01/31
 */
public class CALISampleImport extends BaseAction{

	private final String EMPTY_WELL_STRING = "NotAvailable";
	private final String EMPTY_WELL_DATE = "01/01/1999";

	private HashMap<String,String> hmSampleColInfo;
	HashMap<String,String> hmMandatoryField;
	HashMap<String,String> hmDefaultValues;

	public void processAction(PropertyList props) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" START...");

		//Init
		PropertyListCollection ImportPolicy = this.getConfigurationProcessor().getPolicy("CALIImportPolicy", "Custom").getCollection("import");
		hmMandatoryField = new HashMap<String, String>();
		hmDefaultValues = new HashMap<String, String>();
		for(int i = 0; i < ImportPolicy.size(); i++){
			if(((PropertyList)ImportPolicy.get(i)).getProperty("name").equals(this.getClass().getSimpleName())){
				PropertyList pl = (PropertyList)ImportPolicy.get(i);
				PropertyListCollection plcMandatory = pl.getCollection("mandatory");
				PropertyListCollection plcDefault = pl.getCollection("default");
				for(int j = 0; j < plcMandatory.size(); j++){
					hmMandatoryField.put(((PropertyList)plcMandatory.get(i)).getProperty("column"),"");
				}
				for(int j = 0; j < plcDefault.size(); j++){
					hmDefaultValues.put(((PropertyList)plcDefault.get(i)).getProperty("column"),((PropertyList)plcDefault.get(i)).getProperty("value"));
				}
			}
		}
		Logger.logInfo(this.getClass().getSimpleName(), "Mandatory Fields : "+hmMandatoryField);
		Logger.logInfo(this.getClass().getSimpleName(), "Default Values : "+hmDefaultValues);

		//Build DataSet of values
		DataSet dsProps = new DataSet(connectionInfo);

		Iterator it = props.entrySet().iterator();
		HashMap<String,String> hmValues = new HashMap<String,String>();
		while( it.hasNext() ) {

			Map.Entry pairs = (Map.Entry) it.next();

			String sKey = pairs.getKey().toString();
			String sValue = pairs.getValue().toString();
			String[] stValueStrings = sValue.split(";");

			if(!sKey.equals("applylock")){
				if(stValueStrings.length > 1)
					dsProps.addColumnValues(sKey, DataSet.STRING, sValue, ";");
				else
					hmValues.put(sKey, sValue);
			}
		}

		if(hmValues.size() > 0){
			for(String sKey : hmValues.keySet()){
				for(int i = 0; i < dsProps.getRowCount(); i++){
					dsProps.setString(i, sKey, hmValues.get(sKey));
				}
			}
		}

		Logger.logInfo(this.getClass().getSimpleName(), "dsProps.showData() : "+dsProps.getRowCount());
		dsProps.showData();

		//Manage Location
		HashMap<Integer,String> hmColLocation = new HashMap<Integer, String>();
		HashMap<String,String> hmLocation = new HashMap<String, String>();
		for(int i = 0; i < dsProps.getColumnCount(); i++){
			String sColumnId = dsProps.getColumnId(i);
			String sRegex = "z([0-9]{2})_.+";
			Pattern pattern = Pattern.compile(sRegex);
			Matcher matcher = pattern.matcher(sColumnId);

			if(matcher.matches()){
				int pos = Integer.parseInt(matcher.group(1));
				hmColLocation.put(pos, sColumnId);
			}
		}
		StringBuilder sbLabelLoc = new StringBuilder();
		for(int i = 0; i < dsProps.getRowCount(); i++){
			String sLocationLabel = generateLabelLocation(dsProps, hmColLocation, i);
			sbLabelLoc.append(";").append(sLocationLabel);
		}
		if(sbLabelLoc.length() > 0){
			StringBuilder sbQuery = new StringBuilder();
			sbQuery.append("SELECT STORAGEUNIT.STORAGEUNITID, STORAGEUNIT.LABELPATH\n");
			sbQuery.append("FROM STORAGEUNIT\n");
			sbQuery.append("WHERE STORAGEUNIT.LABELPATH IN ('").append(sbLabelLoc.toString().substring(1).replaceAll(";", "','")).append("')\n");
			DataSet dsLocation = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
			Logger.logInfo(this.getClass().getSimpleName(), "dsLocation.showData() : "+dsLocation.getRowCount());
			dsLocation.showData();
			for(int i = 0; i < dsLocation.getRowCount(); i++){
				hmLocation.put(dsLocation.getValue(i, "labelpath", ""),dsLocation.getValue(i, "storageunitid", ""));
			}

			sbQuery = new StringBuilder();
			sbQuery.append("SELECT STORAGEUNITID, TRACKITEMID\n");
			sbQuery.append("FROM RESERVESTORAGEUNIT\n");
			sbQuery.append("WHERE STORAGEUNITID in ('").append(dsLocation.getColumnValues("STORAGEUNITID", "','")).append("')\n");
			DataSet dsReservation = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
			Logger.logInfo(this.getClass().getSimpleName(), "dsReservation.showData() : "+dsReservation.getRowCount());
			dsReservation.showData();
			if(dsReservation.getRowCount() > 0){
				for(String sKey : hmLocation.keySet()){
					if(dsReservation.getValue(0, "STORAGEUNITID", "").equals(hmLocation.get(sKey))){
						throw new SapphireException("The following locations are reserved : "+sKey);
					}
				}
			}
		}

		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append("SELECT COLUMNID, DATATYPE\n");
		sbQuery.append("FROM SYSCOLUMN\n");
		sbQuery.append("WHERE TABLEID = 's_sample'\n");
		DataSet dsColInfo = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		Logger.logInfo(this.getClass().getSimpleName(), "dsColInfo.showData() : "+dsColInfo.getRowCount());
		dsColInfo.showData();
		hmSampleColInfo = new HashMap<String, String>();
		for(int i = 0; i < dsColInfo.getRowCount(); i++){
			hmSampleColInfo.put(dsColInfo.getValue(i, "COLUMNID", ""), dsColInfo.getValue(i, "DATATYPE", ""));
		}

		//Build DataSet of New Sample
		DataSet dsNewSample = new DataSet(connectionInfo);
		for(int i = 0; i < dsProps.getRowCount(); i++){
			dsNewSample.addRow();
		}
		initDefaultValue(dsNewSample);
		HashMap<Integer,String> hmVisit = new HashMap<Integer, String>();
		HashMap<Integer,String> hmSite = new HashMap<Integer, String>();
		HashMap<Integer,String> hmLaboratory = new HashMap<Integer, String>();
		for(int i = 0; i < dsProps.getColumnCount(); i++){
			String sColumnId = dsProps.getColumnId(i);
			if(sColumnId.equals("u_visitid")){
				for(int j = 0; j < dsProps.getRowCount(); j++){
					hmVisit.put(j, dsProps.getValue(j, "u_visitid", ""));
				}
			}else if(sColumnId.equals("u_studysiteid")){
				for(int j = 0; j < dsProps.getRowCount(); j++){
					hmSite.put(j, dsProps.getValue(j, "u_studysiteid", ""));
				}
			}else if(sColumnId.equals("u_laboratory")){
				for(int j = 0; j < dsProps.getRowCount(); j++){
					hmLaboratory.put(j, dsProps.getValue(j, "u_laboratory", ""));
				}
			}else{
				String sRegex = "z([0-9]{2})_.+";
				Pattern pattern = Pattern.compile(sRegex);
				Matcher matcher = pattern.matcher(sColumnId);

				if(!matcher.matches()){
					populateDataSet(dsProps, dsNewSample, sColumnId);
				}
			}
		}
		manageSpecificColumnSample("sstudyid", dsProps, dsNewSample, null);
		manageSpecificColumnSample("u_visitid", dsProps, dsNewSample, hmVisit);
		manageSpecificColumnSample("u_studysiteid", dsProps, dsNewSample, hmSite);
		manageSpecificColumnSample("u_laboratory", dsProps, dsNewSample, hmLaboratory);

		Logger.logInfo(this.getClass().getSimpleName(), "dsNewSample.showData() : "+dsNewSample.getRowCount());
		dsNewSample.showData();

		//Create Samples
		String sNewKeyId1 = processActionLoop("AddSDI", "Sample", dsNewSample);

		//Edit TI
		String[] stNewKeyId1 = sNewKeyId1.split(";");
		DataSet dsEditTI = new DataSet();
		dsEditTI.addColumn("keyid1", DataSet.STRING);
		dsEditTI.addColumn("currentstorageunitid", DataSet.STRING);
		for(int i = 0; i < dsProps.getRowCount(); i++){
			if(!hmLocation.containsKey(generateLabelLocation(dsProps, hmColLocation, i))){
				throw new SapphireException("This location '"+generateLabelLocation(dsProps, hmColLocation, i)+"' does not exist. (line "+(i+1)+")");
			}else{
				int newRow = dsEditTI.addRow();
				dsEditTI.setString(newRow, "keyid1", stNewKeyId1[i]);
				dsEditTI.setString(newRow, "currentstorageunitid", hmLocation.get(generateLabelLocation(dsProps, hmColLocation, i)));
			}
		}

		if(dsEditTI.getRowCount() > 0){
			processActionLoop("EditTrackItem", "Sample", dsEditTI);
		}

		Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" END...");
	}

	private void initDefaultValue(DataSet ds){
		Logger.logInfo(this.getClass().getSimpleName(), "Method initDefaultValue START...");

		for(String sKey : this.hmDefaultValues.keySet()){
			ds.addColumn(sKey, DataSet.STRING);
			for(int i = 0; i < ds.getRowCount(); i++){
				ds.setString(i, sKey, this.hmDefaultValues.get(sKey));
			}
		}

		Logger.logInfo(this.getClass().getSimpleName(), "Method initDefaultValue END...");
	}

	private void manageSpecificColumnSample(String sColumnid, DataSet dsFrom, DataSet dsTo, HashMap<Integer, String> hm) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(), "Method manageSpecificColumnSample START..."+sColumnid);
		dsTo.addColumn(sColumnid, hmSampleColInfo.get(sColumnid).equals("D") ? DataSet.DATE : DataSet.STRING);

		checkEmptyValue(dsFrom, sColumnid);

		if(sColumnid.equals("u_visitid")){
			StringBuilder sbQuery = new StringBuilder();
			sbQuery.append("SELECT SSTUDYID, S_CLINICALEVENTID, CLINICALEVENTDESC\n");
			sbQuery.append("FROM S_CLINICALEVENT\n");
			sbQuery.append("WHERE CLINICALEVENTDESC in (").append(getINclause(hm)).append(")\n");
			DataSet ds = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
			Logger.logInfo(this.getClass().getSimpleName(), "ds.showData() : "+ds.getRowCount());
			ds.showData();

			for(int i = 0; i < dsTo.getRowCount(); i++){
				HashMap<String, String> hmFilter = new HashMap<String, String>();
				hmFilter.put("sstudyid", dsTo.getValue(i, "sstudyid", ""));
				hmFilter.put("clinicaleventdesc",hm.get(i));
				DataSet dsFiltered = ds.getFilteredDataSet(hmFilter);
				if(dsFiltered.getRowCount() > 0){
					dsTo.setString(i, sColumnid, dsFiltered.getValue(0, "S_CLINICALEVENTID", ""));
				}else{
					throw new SapphireException("No visit found for the visit name '"+hm.get(i)+"' and the study '"+dsTo.getValue(i, "sstudyid", "")+"'.");
				}
			}
		}else if(sColumnid.equals("u_studysiteid")){
			StringBuilder sbQuery = new StringBuilder();
			sbQuery.append("SELECT S_STUDYSITE.S_STUDYSITEID, S_STUDYSITE.SSTUDYID, DEPARTMENT.DEPARTMENTDESC\n");
			sbQuery.append("FROM DEPARTMENT JOIN S_STUDYSITE ON S_STUDYSITE.DEPARTMENTID = DEPARTMENT.DEPARTMENTID\n");
			sbQuery.append("WHERE DEPARTMENT.DEPARTMENTDESC in (").append(getINclause(hm)).append(")\n");
			DataSet ds = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
			Logger.logInfo(this.getClass().getSimpleName(), "ds.showData() : "+ds.getRowCount());
			ds.showData();

			for(int i = 0; i < dsTo.getRowCount(); i++){
				HashMap<String, String> hmFilter = new HashMap<String, String>();
				hmFilter.put("sstudyid", dsTo.getValue(i, "sstudyid", ""));
				hmFilter.put("departmentdesc",hm.get(i));
				DataSet dsFiltered = ds.getFilteredDataSet(hmFilter);
				if(dsFiltered.getRowCount() > 0){
					dsTo.setString(i, sColumnid, dsFiltered.getValue(0, "S_STUDYSITEID", ""));
				}else{
					throw new SapphireException("No site found for the site name '"+hm.get(i)+"' and the study '"+dsTo.getValue(i, "sstudyid", "")+"'.");
				}
			}
		}else if(sColumnid.equals("u_laboratory")){
			StringBuilder sbQuery = new StringBuilder();
			sbQuery.append("SELECT DEPARTMENTID, DEPARTMENTDESC\n");
			sbQuery.append("FROM DEPARTMENT\n");
			sbQuery.append("WHERE DEPARTMENTDESC IN (").append(getINclause(hm)).append(")\n");
			DataSet ds = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
			Logger.logInfo(this.getClass().getSimpleName(), "ds.showData() : "+ds.getRowCount());
			ds.showData();

			for(int i = 0; i < dsTo.getRowCount(); i++){
				HashMap<String, String> hmFilter = new HashMap<String, String>();
				hmFilter.put("departmentdesc",hm.get(i));
				DataSet dsFiltered = ds.getFilteredDataSet(hmFilter);
				if(dsFiltered.getRowCount() > 0){
					dsTo.setString(i, sColumnid, dsFiltered.getValue(0, "DEPARTMENTID", ""));
				}else{
					throw new SapphireException("No Laboratory found for the description '"+hm.get(i)+"'.");
				}
			}
		}else if(sColumnid.equals("sstudyid")){
			StringBuilder sbQuery = new StringBuilder();
			sbQuery.append("SELECT s_studyid\n");
			sbQuery.append("FROM s_study\n");
			sbQuery.append("WHERE s_studyid IN ('").append(dsTo.getColumnValues("sstudyid", "','")).append("')\n");
			DataSet ds = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
			Logger.logInfo(this.getClass().getSimpleName(), "ds.showData() : "+ds.getRowCount());
			ds.showData();

			for(int i = 0; i < dsTo.getRowCount(); i++){
				HashMap<String,String> hmFilter = new HashMap<String, String>();
				hmFilter.put("s_studyid", dsTo.getValue(i, sColumnid, ""));
				DataSet dsFiltered = ds.getFilteredDataSet(hmFilter);
				if(dsFiltered.getRowCount() == 0){
					throw new SapphireException("The study '"+dsTo.getValue(i, sColumnid, "")+"' does not exist.");
				}
			}
		}

		Logger.logInfo(this.getClass().getSimpleName(), "Method manageSpecificColumnSample END...");
	}

	private void populateDataSet(DataSet dsFrom, DataSet dsTo, String sColumnid) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(), "Method populateDataSet START..."+sColumnid);

		String sDataType = hmSampleColInfo.get(sColumnid);
		Boolean bMandatory = hmMandatoryField.containsKey(sColumnid);

		dsTo.addColumn(sColumnid, (sDataType.equals("D") ? DataSet.DATE : DataSet.STRING));

		//Check No Empty Value
		for(int i = 0; i < dsFrom.getRowCount(); i++){
			String sValue = dsFrom.getValue(i, sColumnid, "");
			if(sValue.length() == 0){
				throw new SapphireException("The "+sColumnid+" line "+(i+1)+" must not be empty");
			}
			if(bMandatory){
				if(sDataType.equals("C")){
					if(sValue.equals(this.EMPTY_WELL_STRING)){
						//manage mandatory
						throw new SapphireException(sColumnid+" is mandatory.");
					}
				}else if(sDataType.equals("D")){
					if(sValue.equals(this.EMPTY_WELL_DATE)){
						//manage mandatory
						throw new SapphireException(sColumnid+" is mandatory.");
					}
				}
			}
			if(sDataType.equals("D")){
				dsTo.setDate(i, sColumnid, sValue);
			}else{
				dsTo.setString(i, sColumnid, sValue);
			}
		}

		Logger.logInfo(this.getClass().getSimpleName(), "Method populateDataSet END...");
	}

	private void checkEmptyValue(DataSet dsFrom, String sColumnid) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(), "Method checkEmptyValue START..."+sColumnid);

		String sDataType = hmSampleColInfo.get(sColumnid);
		Boolean bMandatory = hmMandatoryField.containsKey(sColumnid);

		//Check No Empty Value
		for(int i = 0; i < dsFrom.getRowCount(); i++){
			String sValue = dsFrom.getValue(i, sColumnid, "");
			if(sValue.length() == 0){
				throw new SapphireException("The "+sColumnid+" line "+(i+1)+" must not be empty");
			}
			if(bMandatory){
				if(sDataType.equals("C")){
					if(sValue.equals(this.EMPTY_WELL_STRING)){
						//manage mandatory
						throw new SapphireException(sColumnid+" is mandatory.");
					}
				}else if(sDataType.equals("D")){
					if(sValue.equals(this.EMPTY_WELL_DATE)){
						//manage mandatory
						throw new SapphireException(sColumnid+" is mandatory.");
					}
				}
			}
		}

		Logger.logInfo(this.getClass().getSimpleName(), "Method checkEmptyValue END...");

	}

	private String generateLabelLocation(DataSet ds, HashMap<Integer,String> hm, int row){
		Logger.logInfo(this.getClass().getSimpleName(), "Method generateLabelLocation START...");
		StringBuilder sb = new StringBuilder();
		for(int i = 0; i < hm.size(); i++){
			if(hm.containsKey(i+1)){
				if(ds.getValue(row, hm.get(i+1), "").length() > 0)
					sb.append("/").append(ds.getValue(row, hm.get(i+1), ""));
			}
		}

		Logger.logInfo(this.getClass().getSimpleName(), "Method generateLabelLocation END...");
		if(sb.length() > 0)
			return sb.toString();
		else
			return "";
	}

	private String getINclause(HashMap<Integer,String> hm){
		Logger.logInfo(this.getClass().getSimpleName(), "Method getINclause START...");
		StringBuilder sb = new StringBuilder();
		for(Integer iKey : hm.keySet()){
			sb.append(",'").append(hm.get(iKey).replaceAll("'", "''")).append("'");
		}
		Logger.logInfo(this.getClass().getSimpleName(), "Method getINclause END...");
		return (sb.length() > 0 ? sb.toString().substring(1) : "");
	}

	public String processActionLoop(String sActionId, String sSDCId, DataSet ds) throws SapphireException{

		Logger.logInfo(this.getClass().getSimpleName(),"method processActionLoop starts...");
		int MaxParameterInAction=200;
		int tmp=ds.getRowCount()/MaxParameterInAction;
		int start=0;
		int end=MaxParameterInAction;
		ActionBlock ab = new ActionBlock();
		StringBuilder sb = new StringBuilder();
		
		M18NUtil m18n = new M18NUtil();
		Logger.logInfo(this.getClass().getSimpleName(),"Locale server: "+m18n.getLocale());
		
		String sConnectionidRunAction=this.getConnectionid();
		Logger.logInfo(this.getClass().getSimpleName(),"processAction sConnectionid:  "+sConnectionidRunAction);
		
		String sConnectionInfoId=connectionInfo.getConnectionId();
		Logger.logInfo(this.getClass().getSimpleName(),"connectionInfo sConnectionid  "+sConnectionInfoId);
		Logger.logInfo(this.getClass().getSimpleName(),"connectionInfo local  "+connectionInfo.getLocale());
		
		Logger.logInfo(this.getClass().getSimpleName(),"ds local  "+ds.getLocale());
		
		for(int i=0;i<tmp;i++){
			Logger.logInfo(this.getClass().getSimpleName(),"Start ActionBlock  , start row="+start+" and end row="+end);

			String sActionName = sActionId+"-"+i;
			ab.setAction(sActionName, sActionId, "1");
			ab.setActionProperty(sActionName, "sdcid", sSDCId);
			for(int j = 0; j < ds.getColumnCount(); j++){
					ab.setActionProperty(sActionName, ds.getColumnId(j), ds.getColumnValues(ds.getColumnId(j), start,end,";") );
			}
			ab.setActionProperty(sActionName, "copies", (end-start)+"");
			start=start+MaxParameterInAction;
			end=end+MaxParameterInAction;
		}
		if(MaxParameterInAction*tmp<ds.getRowCount()){
			start=MaxParameterInAction*tmp;
			end=ds.getRowCount();

			Logger.logInfo(this.getClass().getSimpleName(),"Start ActionBlock  , start row="+start+" and end row="+end);
			String sActionName = sActionId;
			ab.setAction(sActionName, sActionId, "1");
			ab.setActionProperty(sActionName, "sdcid", sSDCId);
			for(int j = 0; j < ds.getColumnCount(); j++)
				ab.setActionProperty(sActionName, ds.getColumnId(j), ds.getColumnValues(ds.getColumnId(j), start,end,";") );
			ab.setActionProperty(sActionName, "copies", (end-start)+"");
		}
		if(ab.getActionCount() > 0){
			this.getActionProcessor().processActionBlock(ab);
			for(int i = 0; i < ab.getActionCount(); i++){
				sb.append(";").append(ab.getActionProperty(i, "newkeyid1"));
			}
		}
		return (sb.length() > 0 ? sb.toString().substring(1) : "");
	}
}
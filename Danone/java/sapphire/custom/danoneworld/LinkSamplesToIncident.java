package sapphire.custom.danoneworld;

import java.text.DecimalFormat;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.accessor.SequenceProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;


/**
 * <p>
 * Title: LinkSamplesToIncident
 * </p>
 * <p>
 * Description: FRS_04 FRS_BAMBOO_Lot23_Final updated_v19062017.docx
 * </p>
 *
 * @version <BR>
 *		Company: SPLIMS <BR>
 *		$Author: jdelage $ <BR>
 *		$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/LinkSamplesToIncident.java,v $ <BR>
 *		$version: 1.0 $ <BR>
 *		$Date: 2021/08/05 12:34:46 $
 */
public class LinkSamplesToIncident extends BaseAction {
	private QueryProcessor qp;
	private ActionProcessor ap;
	private SequenceProcessor sp;
	private String sIncidentid = "";
	private String sSampleids = "";
	private DataSet IncidentItemToAdd = null;
	int iRow;
	
	@Override
	public void processAction(PropertyList props) throws SapphireException {
		Logger.logInfo("LinkSamplesToIncident", "Action LinkSamplesToIncident Start...");
		try {
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();
			sp = this.getSequenceProcessor();
			
			sIncidentid = props.getProperty("incidentid");
			sSampleids = props.getProperty("sampleids");
			Logger.logInfo("Input property incidentid :"+sIncidentid);
			Logger.logInfo("Input property sampleids :"+sSampleids);
			
			
			IncidentItemToAdd = new DataSet();
			IncidentItemToAdd.addColumn("incidentitemid", DataSet.STRING);
			IncidentItemToAdd.addColumn("sampleid", DataSet.STRING);
			IncidentItemToAdd.addColumn("paramlistid", DataSet.STRING);
			IncidentItemToAdd.addColumn("paramlistversionid", DataSet.STRING);
			IncidentItemToAdd.addColumn("variantid", DataSet.STRING);
			IncidentItemToAdd.addColumn("dataset", DataSet.STRING);
			IncidentItemToAdd.addColumn("paramid", DataSet.STRING);
			IncidentItemToAdd.addColumn("paramtype", DataSet.STRING);
			IncidentItemToAdd.addColumn("replicateid", DataSet.STRING);
			
			StringBuilder sbSqlDataItemFromSelectedSamples  = new StringBuilder();
			sbSqlDataItemFromSelectedSamples.append(" SELECT sdcid, keyid1, paramlistid, paramlistversionid, variantid, CAST(dataset AS NVARCHAR) AS chardataset, paramid, paramtype, CAST(replicateid AS NVARCHAR) AS charreplicateid ");
			sbSqlDataItemFromSelectedSamples.append(" FROM sdidataitem ");
			sbSqlDataItemFromSelectedSamples.append(" WHERE sdcid='Sample' ");
			sbSqlDataItemFromSelectedSamples.append(" AND keyid1 IN ('").append(sSampleids.replaceAll(";","','")).append("')");
			
			DataSet dsSqlDataItemFromSelectedSamples = qp.getSqlDataSet(sbSqlDataItemFromSelectedSamples.toString());
			Logger.logInfo("dsSqlDataItemFromSelectedSamples: ");
			dsSqlDataItemFromSelectedSamples.showData();
			if(dsSqlDataItemFromSelectedSamples.getRowCount()==0) {Logger.logInfo("No result.");};
			
			
			StringBuilder sbSqlDataItemFromIncidentItem  = new StringBuilder();
			sbSqlDataItemFromIncidentItem.append(" SELECT incidentid, incidentitemid, sourcesdcid, sourcekeyid1, paramlistid, paramlistversionid, variantid, CAST(dataset AS NVARCHAR) AS chardataset, paramid, paramtype, CAST(replicateid AS NVARCHAR) AS charreplicateid ");
			sbSqlDataItemFromIncidentItem.append(" FROM incidentitem ");
			sbSqlDataItemFromIncidentItem.append(" WHERE sourcesdcid='Sample' ");
			sbSqlDataItemFromIncidentItem.append(" AND incidentid='").append(sIncidentid).append("'");
			
			DataSet dsSqlDataItemFromIncidentItem = qp.getSqlDataSet(sbSqlDataItemFromIncidentItem.toString());
			Logger.logInfo("dsSqlDataItemFromIncidentItem: ");
			dsSqlDataItemFromIncidentItem.showData(); 
			if(dsSqlDataItemFromIncidentItem.getRowCount()==0) {Logger.logInfo("No result.");};
			
			for(int i=0; i<dsSqlDataItemFromSelectedSamples.getRowCount(); i++){
				String sSampleid = dsSqlDataItemFromSelectedSamples.getValue(i,"keyid1","");
				String sParamlistid = dsSqlDataItemFromSelectedSamples.getValue(i,"paramlistid","");
				String sParamlistversionid = dsSqlDataItemFromSelectedSamples.getValue(i,"paramlistversionid","");
				String sVariantid = dsSqlDataItemFromSelectedSamples.getValue(i,"variantid","");
				String sChardataset = dsSqlDataItemFromSelectedSamples.getValue(i,"chardataset","");
				String sParamid = dsSqlDataItemFromSelectedSamples.getValue(i,"paramid","");
				String sParamtype = dsSqlDataItemFromSelectedSamples.getValue(i,"paramtype","");
				String sCharreplicateid = dsSqlDataItemFromSelectedSamples.getValue(i,"charreplicateid","");
				
				HashMap<String,String> hmFilter=new HashMap<String,String>();
				hmFilter.put("sourcekeyid1",sSampleid);
				hmFilter.put("paramlistid", sParamlistid);
				hmFilter.put("paramlistversionid", sParamlistversionid);
				hmFilter.put("variantid", sVariantid);
				hmFilter.put("chardataset", sChardataset);
				hmFilter.put("paramid", sParamid);
				hmFilter.put("paramtype", sParamtype);
				hmFilter.put("charreplicateid", sCharreplicateid);
				
				DataSet dsDataItemFiltered = dsSqlDataItemFromIncidentItem.getFilteredDataSet(hmFilter);
				Logger.logInfo("dsDataItemFiltered: ");
				dsDataItemFiltered.showData();
				if(dsDataItemFiltered.getRowCount()==0) {Logger.logInfo("No result.");};
				
				StringBuffer sbDataItemInfo = new StringBuffer();
				sbDataItemInfo.append("sampleid: ").append(sSampleid).append(" | ");
				sbDataItemInfo.append("paramlistid: ").append(sParamlistid).append(" | ");
				sbDataItemInfo.append("paramlistversionid: ").append(sParamlistversionid).append(" | ");
				sbDataItemInfo.append("variantid: ").append(sVariantid).append(" | ");
				sbDataItemInfo.append("dataset: ").append(sChardataset).append(" | ");
				sbDataItemInfo.append("paramid: ").append(sParamid).append(" | ");
				sbDataItemInfo.append("paramtype: ").append(sParamtype).append(" | ");
				sbDataItemInfo.append("replicateid: ").append(sCharreplicateid);
				String sDataItemInfo = sbDataItemInfo.toString();
				
				if(dsDataItemFiltered.getRowCount()>0){
					Logger.logInfo("LinkSamplesToIncident", "Following incident item not added because already present: ");
					Logger.logInfo("LinkSamplesToIncident", sDataItemInfo);
				}else{
					
					Logger.logInfo("LinkSamplesToIncident", "Following incident item added: ");
					Logger.logInfo("LinkSamplesToIncident", sDataItemInfo);
					iRow = IncidentItemToAdd.addRow();
					IncidentItemToAdd.setString(iRow, "sampleid", sSampleid);
					IncidentItemToAdd.setString(iRow, "paramlistid", sParamlistid);
					IncidentItemToAdd.setString(iRow, "paramlistversionid", sParamlistversionid);
					IncidentItemToAdd.setString(iRow, "variantid", sVariantid);
					IncidentItemToAdd.setString(iRow, "dataset", sChardataset);
					IncidentItemToAdd.setString(iRow, "paramid", sParamid);
					IncidentItemToAdd.setString(iRow, "paramtype", sParamtype);
					IncidentItemToAdd.setString(iRow, "replicateid", sCharreplicateid);
				}
				
			}
			
			Logger.logInfo("IncidentItemToAdd: ");
			IncidentItemToAdd.showData();
			if(IncidentItemToAdd.getRowCount()==0) {Logger.logInfo("No result.");};
			
			if(IncidentItemToAdd.getRowCount()>0){
				
				for(int i=0 ; i<IncidentItemToAdd.getRowCount() ; i++){
					StringBuilder sbIncidentItemId = new StringBuilder(sIncidentid).append('-');
					int numSeq = sp.getSequence("incidentitem", sbIncidentItemId.toString(), 1, 1);
					DecimalFormat df2 = new DecimalFormat("0000");
					IncidentItemToAdd.setString(i, "incidentitemid", sbIncidentItemId.append(df2.format(numSeq)).toString());
				}
				
				ActionBlock ab = new ActionBlock();
				
				String ActionName = "AddIncitemItem";
				ab.setAction(ActionName, "AddSDIDetail", "1");
				ab.setActionProperty(ActionName, "sdcid", "LV_Incdt");
				ab.setActionProperty(ActionName, "incidentid", sIncidentid);
				ab.setActionProperty(ActionName, "incidentitemid", IncidentItemToAdd.getColumnValues("incidentitemid", ";"));
				ab.setActionProperty(ActionName, "linkid", "incident items");
				ab.setActionProperty(ActionName, "sourcesdcid", "Sample");
				ab.setActionProperty(ActionName, "sourcekeyid1", IncidentItemToAdd.getColumnValues("sampleid", ";"));
				ab.setActionProperty(ActionName, "paramlistid", IncidentItemToAdd.getColumnValues("paramlistid", ";"));
				ab.setActionProperty(ActionName, "paramlistversionid", IncidentItemToAdd.getColumnValues("paramlistversionid", ";"));
				ab.setActionProperty(ActionName, "variantid", IncidentItemToAdd.getColumnValues("variantid", ";"));
				ab.setActionProperty(ActionName, "dataset", IncidentItemToAdd.getColumnValues("dataset", ";"));
				ab.setActionProperty(ActionName, "paramid", IncidentItemToAdd.getColumnValues("paramid", ";"));
				ab.setActionProperty(ActionName, "paramtype", IncidentItemToAdd.getColumnValues("paramtype", ";"));
				ab.setActionProperty(ActionName, "replicateid", IncidentItemToAdd.getColumnValues("replicateid", ";"));
				ap.processActionBlock(ab);

			}
		
		} catch (Exception e) {
			Logger.logError("LinkSamplesToIncident", new StringBuilder("Exception -> ").append(e.getMessage()).toString());
			throw new SapphireException("LinkSamplesToIncident", e.getMessage());
		}
		
		Logger.logInfo("LinkSamplesToIncident", "Action LinkSamplesToIncident End.");
	}
}

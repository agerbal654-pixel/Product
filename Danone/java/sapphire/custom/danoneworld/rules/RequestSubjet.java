package sapphire.custom.danoneworld.rules;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

/**
 * Ticket MANTIS 
 */
public class RequestSubjet extends BaseSDCRules {

	QueryProcessor query = null;
	ActionProcessor action = null;

	public void preAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {

		Logger.logInfo("RequestSubjet","========= CUST_SPLIMS: Action RequestSubjet.preAdd START");
		query = this.getQueryProcessor();
		action = this.getActionProcessor();

		DataSet dsPrimary = sdiData.getDataset("primary");

		Logger.logInfo("dsPrimary");
		dsPrimary.showData();

		for(int i=0;i<dsPrimary.getRowCount();i++){

			String sStudyId = dsPrimary.getValue(i, "studyid", "");
			String sPCRstandardId = dsPrimary.getValue(i, "pcrstandardid", "");
			String sPCRtargetId = dsPrimary.getValue(i, "pcrtargetid", "");
			String sPlasmidId = dsPrimary.getValue(i, "plasmidid", "");
			String sGMOId = dsPrimary.getValue(i, "gmoid", "");
			String sPhageId = dsPrimary.getValue(i, "phageid", "");
			String sStrainId = dsPrimary.getValue(i, "strainid", "");
			String sSampleId = dsPrimary.getValue(i, "sampleid", "");
			String sRequesId = dsPrimary.getValue(i, "requestid", "");
			String sEx_request_subjecId = dsPrimary.getValue(i, "ex_request_subject", "");

			StringBuffer sql = new StringBuffer("");
			sql.append(" select u_requestsubjetid ");
			sql.append(" from u_requestsubjet  ");
			if (!sStudyId.equals("")) sql.append(" where studyid='"+ sStudyId).append("' ");
			else sql.append(" where studyid is null ");

			if (!sPCRstandardId.equals("")) sql.append(" and pcrstandardid='"+ sPCRstandardId).append("' ");
			else sql.append(" and pcrstandardid is null ");

			if (!sPCRtargetId.equals("")) sql.append(" and pcrtargetid='"+ sPCRtargetId).append("' ");
			else sql.append(" and pcrtargetid is null ");

			if (!sPlasmidId.equals("")) sql.append(" and plasmidid='"+ sPlasmidId).append("' ");
			else sql.append(" and plasmidid is null ");

			if (!sGMOId.equals("")) sql.append(" and gmoid='"+ sGMOId).append("' ");
			else sql.append(" and gmoid is null ");

			if (!sPhageId.equals("")) sql.append(" and phageid='"+ sPhageId).append("' ");
			else sql.append(" and phageid is null ");

			if (!sStrainId.equals("")) sql.append(" and strainid='"+ sStrainId).append("' ");
			else sql.append(" and strainid is null ");

			if (!sSampleId.equals("")) sql.append(" and sampleid='"+ sSampleId).append("' ");
			else sql.append(" and sampleid is null ");

			if (!sRequesId.equals("")) sql.append(" and requestid='"+ sRequesId).append("' ");
			else sql.append(" and requestid is null ");

			if (!sEx_request_subjecId.equals("")) sql.append(" and ex_request_subject='"+ sEx_request_subjecId).append("' ");
			else sql.append(" and ex_request_subject is null ");

			DataSet dsReqSubjet = query.getSqlDataSet(sql.toString());
			Logger.logInfo("dsReqSubjet.showData() = ");
			dsReqSubjet.showData();

			if (dsReqSubjet.getRowCount()>0) {
				throw new SapphireException("This request subject is already linked to request : "+sRequesId);
			}			
		}
		
		Logger.logInfo("RequestSubjet","========= CUST_SPLIMS: Action RequestSubjet.preAdd START");
	}
	
	public void preDelete(String rsetid, PropertyList actionProps) throws SapphireException {
		
		Logger.logInfo("RequestSubjet", "Method RequestSubjet.preDelete Starts...");
		
		String sKeyId1 = (String) actionProps.getProperty("keyid1");
		
		Logger.logInfo("RequestSubjet", "RequestSubjet.preDelete.sKeyId1: "+sKeyId1);
		
		StringBuilder sql = new StringBuilder();
		sql.append(" select s.s_sampleid, s.u_samplerequestorderid ");
		sql.append(" from s_sample s ");
		sql.append(" join u_requestsubjet rs on rs.sampleid = s.s_sampleid ");
		sql.append(" join s_request r on r.s_requestid = rs.requestid ");
		sql.append(" where (s.u_samplerequestorderflag is not null or s.u_samplerequestorderid is not null) ");
		sql.append(" and r.s_requestid = (select rs2.requestid from u_requestsubjet rs2 where rs2.u_requestsubjetid = '").append(sKeyId1.split(";")[0]).append("') ");
		
		DataSet dsRequestSubjet = getQueryProcessor().getSqlDataSet( sql.toString() );
		
		if(dsRequestSubjet.getRowCount() > 0){
			
			String sSampleIds = OpalUtil.getUniqueValues(dsRequestSubjet.getColumnValues("s_sampleid", ";"), ";");
			
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "Sample");
			pl.setProperty("keyid1", sSampleIds);
			pl.setProperty("u_samplerequestorderflag", "N");
			pl.setProperty("u_samplerequestorderid", BaseAction.NULL);
			
			getActionProcessor().processAction("EditSDI", "1", pl );
			
		}

		Logger.logInfo("RequestSubjet", "Method RequestSubjet.preDelete Ends.");
	}
}


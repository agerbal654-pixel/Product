package sapphire.custom.danoneworld.ajax;

import java.util.ArrayList;


import javax.servlet.ServletContext;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import sapphire.accessor.QueryProcessor;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;

public class ReleaseAllCheck extends BaseAjaxRequest{

	private QueryProcessor qp;
	private AjaxResponse ajaxResponse;
	StringBuffer retourMessage = new StringBuffer();

	public void processRequest(HttpServletRequest arg0,	HttpServletResponse arg1, ServletContext arg2) throws ServletException {

		Logger.logInfo("ReleaseAllCheck", "Request ReleaseAllCheck Start...");

		ajaxResponse = new AjaxResponse(arg0, arg1);

		String sSampleIds = ajaxResponse.getRequestParameter("s_sampleid", "");
		StringBuffer sbSampleIds = new StringBuffer();
		
		qp = this.getQueryProcessor();

		String[] alSampleIds = sSampleIds.split(";");
		for(int i=0; i<alSampleIds.length; i++){
			if(sbSampleIds.indexOf(alSampleIds[i]) == -1 )
				sbSampleIds.append(";").append(alSampleIds[i]);
		}
		
		//Get all results with no specifications
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT sdidata.keyid1, sdidata.paramlistid, sdidata.variantid, sdidataitem.paramid ");
		sbSQL.append("FROM sdidata ");
		sbSQL.append("JOIN sdidataitem ON sdidataitem.Sdcid = Sdidata.Sdcid "); 
		sbSQL.append("AND sdidataitem.Keyid1 = Sdidata.Keyid1 ");
		sbSQL.append("AND sdidataitem.Paramlistid = Sdidata.Paramlistid ");
		sbSQL.append("AND sdidataitem.Paramlistversionid = Sdidata.Paramlistversionid "); 
		sbSQL.append("AND sdidataitem.Variantid = Sdidata.Variantid ");
		sbSQL.append("AND sdidataitem.Dataset = Sdidata.Dataset ");
		sbSQL.append("LEFT JOIN sdidataitemspec ON sdidataitemspec.sdcid = sdidataitem.sdcid ");
		sbSQL.append("AND sdidataitemspec.keyid1 = sdidataitem.keyid1 ");
		sbSQL.append("AND sdidataitemspec.paramlistid = sdidataitem.paramlistid ");
		sbSQL.append("AND sdidataitemspec.paramlistversionid = sdidataitem.paramlistversionid ");
		sbSQL.append("AND sdidataitemspec.variantid = sdidataitem.variantid ");
		sbSQL.append("AND sdidataitemspec.dataset = sdidataitem.dataset ");
		sbSQL.append("AND sdidataitemspec.paramid = sdidataitem.paramid ");
		sbSQL.append("AND sdidataitemspec.paramtype = sdidataitem.paramtype ");
		sbSQL.append("AND sdidataitemspec.replicateid = sdidataitem.replicateid ");
		sbSQL.append("WHERE sdidata.sdcid = 'Sample' ");
		sbSQL.append("AND sdidata.keyid1 IN ('").append(sbSampleIds.toString().replaceAll(";", "','")).append("') ");
		sbSQL.append("AND sdidata.U_RELEVANT = 'Y' ");
		sbSQL.append("AND sdidataitemspec.specid is null ");
		DataSet dsResultsWithNoSpec = qp.getSqlDataSet(sbSQL.toString()) ;
		dsResultsWithNoSpec.showData();

		if( Logger.isDebugEnabled() ){
			Logger.logInfo("ReleaseAllCheck", "dsResultsWithNoSpec:");
			dsResultsWithNoSpec.showData();
		}

		@SuppressWarnings("unchecked")
		ArrayList<DataSet> alItemsWithNoSpec = dsResultsWithNoSpec.getGroupedDataSets("keyid1,paramlistid,variantid,paramid");
		for(int i=0; i<alItemsWithNoSpec.size(); i++){
			DataSet dsOneItemWithNoSpec = (DataSet) alItemsWithNoSpec.get(i);
			if( Logger.isDebugEnabled() ){
				Logger.logInfo("ReleaseAllCheck", "dsOneItemWithNoSpec:");
				dsOneItemWithNoSpec.showData();
			}
			retourMessage.append(dsOneItemWithNoSpec.getValue(0, "keyid1", "?")).append("|");
			retourMessage.append(dsOneItemWithNoSpec.getValue(0, "paramlistid", "?")).append("|");
			retourMessage.append(dsOneItemWithNoSpec.getValue(0, "variantid", "?")).append("|");
			retourMessage.append(dsOneItemWithNoSpec.getValue(0, "paramid", "?")).append("\n");	
		}


		if( Logger.isDebugEnabled() )
			Logger.logInfo("ReleaseAllCheck", new StringBuffer("retourMessage = ").append(retourMessage));

		//Logger.logInfo(" Message : " + message );
		ajaxResponse.addCallbackArgument("returnmessage", retourMessage);
		ajaxResponse.print();

		Logger.logInfo("************* ReleaseAllCheck End ******* ");

		this.close();
	}

}
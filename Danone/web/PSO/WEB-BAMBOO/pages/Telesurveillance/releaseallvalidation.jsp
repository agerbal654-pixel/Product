<%@ page import="java.io.OutputStream"%>
<%@ page import="sapphire.accessor.QueryProcessor"%>
<%@ page import="sapphire.accessor.SDCProcessor"%>
<%@ page import="sapphire.accessor.SequenceProcessor"%>
<%@ page import="sapphire.util.ActionBlock"%>
<%@ page import="sapphire.util.DataSet"%>
<%@ page import="java.util.HashMap"%>
<%@ page import="java.util.Map"%>
<%@ page import="java.util.Iterator"%>
<%@ page import="java.util.Set"%>
<%@ page import="java.text.DecimalFormat"%>
<%@ page import="com.labvantage.opal.handler.DefaultErrorRenderer"%>
<%@ page import="sapphire.error.ErrorDetail"%>
<%@ page import="sapphire.error.ErrorHandler"%>
<%@ page import="sapphire.accessor.TranslationProcessor"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire"%>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c"%>

<sapphire:page layout="/WEB-CORE/layouts/standard/blank.jsp">
	<sapphire:pagecontent name="content">


		<%

	ServletOutputStream outStream = null;
	outStream = response.getOutputStream();
	response.setContentType("text/xml");
	response.setHeader("Cache-Control", "no-cache");

	Logger.logInfo("ReleaseAllCheck", "Request ReleaseAllCheck Start...");

	try{
		
	
	//Get Information
	String nameserver = application.getInitParameter("nameserverlist");
	String connectionid = pageinfo.getConnectionId();

	//Open connexion
	QueryProcessor qp = new QueryProcessor(nameserver, connectionid);
	String sqlSampleId = keyid1.replaceAll(";","','");
	ajaxResponse = new AjaxResponse(arg0, arg1);

	String sSampleIds = request.getParameter("s_sampleid", "");
	StringBuffer sbSampleIds = new StringBuffer();
		
	QueryProcessor qp = new QueryProcessor(nameserver, connectionid);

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
	ArrayList<DataSet> alItemsWithNoSpec = dsResultsWithNoSpec.getGroupedDataSets("keyid1;paramlistid;variantid;paramid");
	for(int i=0; i<alItemsWithNoSpec.size(); i++){
		DataSet dsOneItemWithNoSpec = (DataSet) alItemsWithNoSpec.get(i);
		retourMessage = retourMessage.concat(dsOneItemWithNoSpec.getValue(0, "keyid1")).concat("|")
		.concat(dsOneItemWithNoSpec.getValue(i, "paramlistid")).concat("|")
		.concat(dsOneItemWithNoSpec.getValue(i, "variantid")).concat("|")
		.concat(dsOneItemWithNoSpec.getValue(i, "paramid")).concat("\n");	
	}

	if( Logger.isDebugEnabled() )
		Logger.logInfo("ReleaseAllCheck", new StringBuffer("retourMessage = ").append(retourMessage));
	
	//Logger.logInfo(" Message : " + message );
	ajaxResponse.addCallbackArgument("returnmessage", retourMessage);
	ajaxResponse.print();
	Logger.logInfo("************* ReleaseAllCheck End ******* ");
	catch (Exception e) {
		String error = "Error : ";
		error += e.getMessage();
	}
	finally{
		outStream.flush();
		outStream.close();
	}


%>

	</sapphire:pagecontent>
</sapphire:page>
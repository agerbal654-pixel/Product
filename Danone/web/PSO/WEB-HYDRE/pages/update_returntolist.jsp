<%@ page import="sapphire.accessor.ConnectionProcessor" %>
<%@ page import="sapphire.util.DataSet" %>
<%@ page import="java.util.Calendar" %>
<%@ page import="sapphire.util.Logger" %>
<%@ page import="java.util.Date" %>
<%@ page import="java.util.*,
                 sapphire.xml.PropertyList,
                 sapphire.servlet.RequestContext,
                 sapphire.accessor.QueryProcessor" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<sapphire:page>

<%

String sCurrentPageId = request.getParameter("currentpageid");
String sParam1 = request.getParameter("param1");

//Get the orginal webpage
QueryProcessor qp = pageinfo.getQueryProcessor();
String sCurrentUserId = pageinfo.getProperty("sysuserid");

StringBuffer sURL = new StringBuffer("");

if( sCurrentPageId.equals("EventDataEntry") ){

	sURL.append("rc?command=page&page=EventList");

	StringBuffer sbSQL = new StringBuffer("SELECT samplepointid ");
	sbSQL.append("FROM u_event ");
	sbSQL.append("WHERE u_eventid = '" + sParam1 + "' ");

	sbSQL.append("WHERE wpl.sysuserid = '").append(sCurrentUserId).append("' ");
	sbSQL.append("AND wpl.webpagelogid = wplp.webpagelogid ");
	if( sCurrentPageId.equals("EventDataEntry") )
		sbSQL.append("AND webpagerequest = 'page=EventList'");
	else if( sCurrentPageId.equals("GroupMaint") )
		sbSQL.append("AND webpagerequest = 'page=GroupList'");

}

StringBuffer sbSQL = new StringBuffer("SELECT propertyid, propertyvalue ");
sbSQL.append("FROM webpagelog wpl, webpagelogproperty wplp ");
sbSQL.append("WHERE wpl.sysuserid = '").append(sCurrentUserId).append("' ");
sbSQL.append("AND wpl.webpagelogid = wplp.webpagelogid ");
if( sCurrentPageId.equals("EventDataEntry") )
	sbSQL.append("AND webpagerequest = 'page=EventList'");
else if( sCurrentPageId.equals("GroupMaint") )
	sbSQL.append("AND webpagerequest = 'page=GroupList'");

DataSet dsWebpageHistory = qp.getSqlDataSet(sbSQL.toString());

Logger.logInfo("ReturnToList JSP", "dsWebpageHistory");
dsWebpageHistory.showData();

if( dsWebpageHistory.getRowCount() != 0 ){

	StringBuffer sbURL = new StringBuffer();
	if( sCurrentPageId.equals("EventDataEntry") )
		sbURL.append("rc?command=page&page=EventList");
	else if( sCurrentPageId.equals("GroupMaint") )
		sbURL.append("rc?command=page&page=GroupList");

	//Get queryid
	int iNumLine = dsWebpageHistory.findRow("propertyid=queryid");
	if( iNumLine != -1 )
		sbURL.append("&queryid=").append(dsWebpageHistory.getString(iNumLine, "propertyvalue" ,""));
	//get param1
	iNumLine = dsWebpageHistory.findRow("propertyid=param1");
	if( iNumLine != -1 )
		sbURL.append("&param1=").append(dsWebpageHistory.getString(iNumLine, "propertyvalue" ,""));
	//get param2
	iNumLine = dsWebpageHistory.findRow("propertyid=param2");
	if( iNumLine != -1 )
		sbURL.append("&param2=").append(dsWebpageHistory.getString(iNumLine, "propertyvalue" ,""));

	out.print("<script>");
	//out.print("alert('" + sbURL.toString() + "');");
	out.print("parent.document.getElementById('returntolistpage').value = '" + sbURL.toString() + "';" );
	//out.print("alert(parent.document.getElementById('returntolistpage').value);");
	out.print( "</script>");

}

%>

</sapphire:page>
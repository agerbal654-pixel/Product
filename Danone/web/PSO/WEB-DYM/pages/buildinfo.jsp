<%@page contentType="text/html" %>
<%@page pageEncoding="UTF-8" %>

<%@ page import="com.labvantage.sapphire.admin.system.automation.Server" %>
<%@ page import="com.labvantage.sapphire.services.SapphireService" %>
<%@ page import="sapphire.SapphireException" %>
<%@ page import="sapphire.accessor.ActionProcessor" %>
<%@ page import="sapphire.accessor.ConnectionProcessor" %>
<%@ page import="sapphire.accessor.QueryProcessor" %>
<%@ page import="sapphire.util.ConnectionInfo" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Calendar" %>
<%@ page import="java.util.List" %>

<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>


<sapphire:controlledpage/>
<%
    final String MSG_NOT_FOUND = "Not found";
    ConnectionProcessor cp = new ConnectionProcessor(pageContext);
    ConnectionInfo ci = cp.getConnectionInfo(cp.getConnectionid());
    QueryProcessor qp = new QueryProcessor(pageContext);
    ActionProcessor ap = new ActionProcessor(pageContext);

    PropertyList dymProps = new PropertyList();
    try {
        ap.processAction("DYM_VersionInfo", "1", dymProps);
    } catch ( SapphireException e) {
     //do nothing
    }
%>

<html>
<body>
<h1>
    This page shows version information for DYM component
</h1>

<p>
    Labvantage Build: <%= com.labvantage.sapphire.Build.getBuild() %>
    Database: <%= ci.getDbms() %>
</p>

<p>
    Servers:<br/> <%

    String databaseid = ci.getDatabaseId();

    try {
        List<Server> servers = SapphireService.getFullServerList(databaseid);

        SimpleDateFormat format = new SimpleDateFormat("d MMMM yyyy, hh:mm:ss");

        for (Server server : servers) {
            String tmp = "";
            if (server.thisServer) {
                tmp = server.hostid + " (This server, Local Time: " + format.format(Calendar.getInstance().getTime()) + ")<br/>";
                out.append(tmp);
            } else {
                tmp = server.hostid + "<br/>";
                out.append(tmp);
            }
        }
    } catch(Exception e) {
        out.append(MSG_NOT_FOUND);
    }

%>

<p>
    <b>DYM version info:</b><br/>
    <%=dymProps.getProperty("msg", MSG_NOT_FOUND).replaceAll("(\r\n|\n)", "<br />") %>
</p>

</body>


</html>




<%@page contentType="text/html" %>
<%@page pageEncoding="UTF-8" %>

<%@ page import="com.labvantage.sapphire.admin.system.automation.Server" %>
<%@ page import="sapphire.SapphireException" %>
<%@ page import="sapphire.accessor.ActionProcessor" %>
<%@ page import="sapphire.accessor.ConnectionProcessor" %>
<%@ page import="sapphire.util.ConnectionInfo" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ page import="java.text.SimpleDateFormat" %>
<%@ page import="java.util.Calendar" %>
<%@ page import="com.labvantage.sapphire.platform.Configuration" %>

<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<sapphire:controlledpage/>
<%
    String MSG_NOT_FOUND = "Not found";
    ConnectionProcessor cp = new ConnectionProcessor(pageContext);
    ConnectionInfo ci = cp.getConnectionInfo(cp.getConnectionid());
    ActionProcessor ap = new ActionProcessor(pageContext);

    PropertyList spcProps = new PropertyList();
    try {
        ap.processAction("SPC_VersionInfo", "1", spcProps);
    } catch (SapphireException ignored) {
    }

    PropertyList dymProps = new PropertyList();
    try {
        ap.processAction("DYM_VersionInfo", "1", dymProps);
    } catch (SapphireException ignored) {
    }

%>
<!DOCTYPE html>
<html>
<head>
    <title><sapphire:translate>BuildInfo</sapphire:translate></title>
</head>

<body>
<sapphire:page html5="Y" layout="/WEB-CORE/layouts/standard/blank.jsp">
    <sapphire:pagecontent name="content">
        <div class="pagediv">
            <p>
            <h1><sapphire:translate>Version information for SPC component</sapphire:translate></h1></p>
            <div>Labvantage Build: <%= com.labvantage.sapphire.Build.getBuild() %>
            </div>
            <div>Database: <%= ci.getDbms() %>
            </div>

            <h3>Servers</h3>
            <p><%
                try {
                    Server server = Configuration.getInstance().getServer();
                    SimpleDateFormat format = new SimpleDateFormat("d MMMM yyyy, hh:mm:ss");

                    out.append(server.hostid).append(" (This server, Local Time: ").append(format.format(Calendar.getInstance().getTime())).append(")<br/>");
                } catch (Exception e) {
                    out.append(MSG_NOT_FOUND).append("<br/>");
                }
            %></p>

            <h3><sapphire:translate>SPC version</sapphire:translate></h3>
            <div><%=spcProps.getProperty("msg", MSG_NOT_FOUND).replaceAll("(\r\n|\n)", "<br />") %>
            </div>

            <h3><sapphire:translate>DYM version</sapphire:translate></h3>
            <div><%=dymProps.getProperty("msg", MSG_NOT_FOUND).replaceAll("(\r\n|\n)", "<br />") %>
            </div>
        </div>
    </sapphire:pagecontent></sapphire:page>
</body>
</html>

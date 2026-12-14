<%--
  Created by IntelliJ IDEA.
  User: kku
  Date: 15.3.2013
  Time: 12:50
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.labvantage.sapphire.services.SapphireConnection" %>
<%@ page import="com.labvantage.sapphire.util.cache.CacheUtil" %>
<%@ page import="sapphire.servlet.RequestContext" %>
<%@ page import="sapphire.accessor.ActionProcessor" %>
<%@ page import="sapphire.accessor.ConnectionProcessor" %>
<%@ page import="sapphire.accessor.TranslationProcessor" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ page import="com.softwarepoint.dym.util.Utils" %>

<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<html>
<head>
    <title></title>
</head>
<body>


<%

    RequestContext rc = RequestContext.getRequestContext(pageContext);
    String connectionId = rc.getConnectionId();

    ActionProcessor ap = new ActionProcessor(connectionId);
    TranslationProcessor tp = new TranslationProcessor(connectionId);

    String sdcid = request.getParameter("sdcid");
    String auditreason = request.getParameter("esigreason");
    String auditsignedflag = request.getParameter("auditsignedflag");
    String auditactivity = request.getParameter("auditactivity");
    String newitemcount = request.getParameter("newitemcount");
    String releaseonsave = request.getParameter("releaseonsave");
    String applyWorkItem = request.getParameter("applyworkitem");
    String applyTemplateWorkItem = request.getParameter("applytemplateworkitem");
    String pageId = request.getParameter("pageid");
    String formData = request.getParameter("formdata");
    String attachment = request.getParameter("attachment");

    String returncode;
    String msg;
    String newkeyid1;
    String newkeyid2;
    String newkeyid3;

    PropertyList pageProps = (PropertyList) session.getAttribute(Utils.DYM_PREFIX + pageId);

    if (pageProps == null) {
        returncode = "ERROR";
        msg = tp.translate("Server cache has been cleared, probably due to server restart. Refresh the page.");
        newkeyid1 = "";
        newkeyid2 = "";
        newkeyid3 = "";
    } else {
        PropertyList actionProps = new PropertyList();
        actionProps.setProperty("sdcid", sdcid);
        actionProps.setProperty("auditreason", auditreason);
        actionProps.setProperty("auditactivity", auditactivity);
        actionProps.setProperty("auditsignedflag", auditsignedflag);
        actionProps.setProperty("formdata", formData);
        actionProps.setProperty("attachment", attachment);
        actionProps.setProperty("newitemcount", newitemcount);
        actionProps.setProperty("releaseonsave", releaseonsave);
        actionProps.setProperty("applyworkitem", applyWorkItem);
        actionProps.setProperty("applytemplateworkitem", applyTemplateWorkItem);
        actionProps.setProperty("pageid", pageId);
        actionProps.put("session", session);

        try {
            ap.processActionClass("com.softwarepoint.dym.action.SaveSDI", actionProps);
            returncode = actionProps.getProperty("returncode", "");
            msg = actionProps.getProperty("msg", "");
            newkeyid1 = actionProps.getProperty("newkeyid1", "");
            newkeyid2 = actionProps.getProperty("newkeyid2", "");
            newkeyid3 = actionProps.getProperty("newkeyid3", "");

        } catch (Exception e) {
            returncode = "ERROR";
            msg = e.getMessage();
            newkeyid1 = "";
            newkeyid2 = "";
            newkeyid3 = "";
        }

        msg = msg.replaceAll("\"", "'");
        msg = msg.replaceAll("\n", "<br>");
    }
    out.println(returncode);

%>

<script>
    parent.dynamicmaint.saveCallback("<%=returncode%>","<%=msg%>","<%=newkeyid1%>","<%=newkeyid2%>","<%=newkeyid3%>");
    top.hideProcessingDiv();
</script>

</body>
</html>
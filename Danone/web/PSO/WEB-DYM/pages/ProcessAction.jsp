<%--
  Created by IntelliJ IDEA.
  User: kku
  Date: 15.3.2013
  Time: 12:50
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="org.json.JSONObject" %>
<%@ page import="sapphire.accessor.ActionProcessor" %>
<%@ page import="sapphire.accessor.TranslationProcessor" %>
<%@ page import="sapphire.servlet.RequestContext" %>
<%@ page import="sapphire.util.StringUtil" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ page import="java.util.HashSet" %>
<%@ page import="java.util.Map" %>

<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<html>
<head>
    <title></title>
</head>
<body>

<%!

    public String replaceVars(String s, PropertyList properties) {
        char[] chars = s.toCharArray();
        boolean isVariable = false;
        HashSet<String> variables = new HashSet<String>();
        StringBuilder var = new StringBuilder();
        for (char c : chars) {
            if (c == '[') {
                isVariable = true;
            } else if (c == ']') {
                isVariable = false;
                variables.add(var.toString());
                var = new StringBuilder();
            } else if (isVariable) {
                var.append(c);
            }
        }

        for (String variable : variables) {
            s = s.replaceAll("\\[" + variable + "\\]", properties.getProperty(variable));
        }

        return s;
    }

%>

<%

    RequestContext rc = RequestContext.getRequestContext(pageContext);
    String connectionId = rc.getConnectionId();

    ActionProcessor ap = new ActionProcessor(connectionId);
    TranslationProcessor tp = new TranslationProcessor(connectionId);

    Map map = request.getParameterMap();
    PropertyList actionProps = new PropertyList();

    for (Object key : map.keySet()) {
        if (key instanceof String && ((String) key).startsWith("action_")) {
            actionProps.setProperty(((String) key), request.getParameter((String) key));
        }
    }

    String actionbuttonconfig = request.getParameter("actionbuttonconfig");
    actionProps.setProperty("actionbuttonconfig", actionbuttonconfig);

    String successmsg = "";
    String failmsg = "";
    String gotoPage = "";
    String releaseLock = "";

    try {
        JSONObject json = new JSONObject(actionbuttonconfig);
        successmsg = json.optString("successmsg", "OK");
        failmsg = json.optString("failmsg", "FAILURE");
        gotoPage = json.optString("gotopage", "");
        releaseLock = json.optString("releaselock", "");

        successmsg = tp.translate(successmsg);
        successmsg = successmsg.replaceAll("\"", "'");
        failmsg = tp.translate(failmsg);
    } catch (Exception ignore) {
    }

    try {
        ap.processActionClass("com.softwarepoint.dym.action.ProcessActionButton", actionProps);

        if (!gotoPage.equals("")) {
            gotoPage = replaceVars(gotoPage, actionProps);
            out.println("<script>");
            out.println("top.navigateTo(\"" + gotoPage + "\", \"" + releaseLock + "\");");
            out.println("</script>");
        } else if (!successmsg.trim().equals("")) {
            successmsg = replaceVars(successmsg, actionProps);
            successmsg = StringUtil.replaceAll(successmsg, "\n", "<br>");
            out.println("<script>");
            out.println("  parent.dynamicmaint.showMessage(\"OK\", \"Action\", \"" + successmsg + "\", false, -1);parent.dynamicmaint.reload();");
            out.println("</script>");
        }

    } catch (Exception e) {
        failmsg = failmsg + "<br>" + e.getMessage();
        failmsg = failmsg.replaceAll("\"", "\\\\\"");
        out.println("<script>");
        out.println("  parent.dynamicmaint.showMessage(\"ERROR\", \"Action\", \"" + failmsg + "\", true);");
        out.println("</script>");

    }

%>

<script>
    top.hideProcessingDiv();
</script>

</body>
</html>
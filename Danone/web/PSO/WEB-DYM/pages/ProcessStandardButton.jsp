<%--
  Created by IntelliJ IDEA.
  User: kku
  Date: 15.3.2013
  Time: 12:50
  To change this template use File | Settings | File Templates.
--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.labvantage.opal.elements.advancedtoolbar.StandardButtonsUtil" %>
<%@ page import="org.json.JSONObject" %>
<%@ page import="sapphire.servlet.RequestContext" %>
<%@ page import="sapphire.util.JstlUtil" %>
<%@ page import="sapphire.util.StringUtil" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ page import="java.util.HashSet" %>
<%@ page import="java.util.Map" %>
<%@ page import="sapphire.util.HttpUtil" %>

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
    PropertyList pagedef = rc.getPropertyList("__pagedefinition");
    PropertyList pagedata = pagedef != null && pagedef.containsKey("pagedata") ? pagedef.getPropertyList("pagedata") : rc.getPropertyList("pagedata");

    pageContext.setAttribute("pagedata", pagedata);

    Map map = request.getParameterMap();
    PropertyList actionProps = new PropertyList();

    for (Object key : map.keySet()) {
        if (key instanceof String && ((String) key).startsWith("action_")) {
            actionProps.setProperty(((String) key), request.getParameter((String) key));
        }
    }

    String successmsg = "";
    String gotoPage = pagedata.getProperty("gotopage");

    try {
        
        String sbExecutionResult = StandardButtonsUtil.executeMaintListStandardButton(pageContext);
        if (sbExecutionResult != null && sbExecutionResult.trim().length() > 0) {
            successmsg = HttpUtil.encodeURIComponent(sbExecutionResult);
        }


        if (!gotoPage.equals("")) {
            out.println("<script>");
            out.println("  parent.dynamicmaint.showMessage(\"OK\", \"\", \"" + successmsg + "\", false, -1, true);");
            out.println("</script>");
            out.println(sbExecutionResult);
        } else if (!successmsg.trim().equals("")) {
            successmsg = replaceVars(successmsg, actionProps);
            successmsg = StringUtil.replaceAll(successmsg, "\n", "<br>");
            out.println("<script>");
            out.println("  parent.dynamicmaint.showMessage(\"OK\", \"\", \"" + successmsg + "\", false, -1, true);parent.dynamicmaint.reload();");
            out.println("</script>");
        }

    } catch (Exception e) {
        String failmsg = "<br>" + e.getMessage();
        failmsg = failmsg.replaceAll("\"", "\\\\\"");
        out.println("<script>");
        out.println("  parent.dynamicmaint.showMessage(\"ERROR\", \"\", \"" + failmsg + "\", true, -1, true);");
        out.println("</script>");

    }

%>

<script>
    top.hideProcessingDiv();
</script>

</body>
</html>
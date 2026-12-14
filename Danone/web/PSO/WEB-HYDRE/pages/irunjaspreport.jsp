<%@ page import="java.util.*,
                 sapphire.xml.PropertyList,
                 sapphire.servlet.RequestContext" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<sapphire:page layout="${layout.objectname}">
<sapphire:pagecontent name="content">


<%
  PropertyList pagedata = (PropertyList) sapphire.util.JstlUtil.evaluateExpression("${pagedata}", pageContext);
  String reportid = pageinfo.getProperty("reportid");
  //out.println("reportid = " + reportid);
%>
<script language="JavaScript" src="<%="WEB-CORE/scripts/lookup.js"%>"></script>

<%-- Expandable Tab (initially collapsed) --%>

<SCRIPT>
function addParameters(){
  alert("function test()");
  alert(reportform.list.options.length);
  reportform.list.options.length++;
  reportform.list.options[reportform.list.options.length-1].value = "Test4";
  reportform.list.options[reportform.list.options.length-1].text = "Calibration (Standard) - Résultat";
  alert("Fin");
}

function getParameters(){
   alert("function get()");
   for (var i = 0; i < reportform.list.options.length; i++) {
      alert(reportform.list.options[i].value);
      alert(reportform.list.options[i].selected);
   }
}

function removeParameters() {
   alert("function removeParameters()");
   var sel = document.getElementById("list");
   for (var i=0; i<sel.options.length; i++) {
     var opt = sel.options[i];
     if (opt.selected) {
       sel.removeChild(opt);
       i--;
     }
   }
   alert(reportform.list.options.length);
}

</SCRIPT>

<BODY>

<FORM NAME="reportform">

<sapphire:actionblock>
  <sapphire:action name="GetJaspReportParams" actionid="GetJaspReportParams">
  <sapphire:actionsetproperty propertyid="reportid" value="${pagedata.reportid}"/>
</sapphire:action>

<sapphire:actionblocksuccess>
  <sapphire:actiongetproperty name="GetJaspReportParams" propertyid="htmlcode"/>
</sapphire:actionblocksuccess>

<sapphire:actionblockfailure>
  <font Color=Red><b>Operation Failure ! Please contact your administrateur</b>
</sapphire:actionblockfailure>

</sapphire:actionblock>

<table>
<tr>
  <td align="right"><sapphire:button text="Refresh" action="closePopup()" /></td>
</tr>
</table>

</FORM>

</sapphire:pagecontent>
</sapphire:page>
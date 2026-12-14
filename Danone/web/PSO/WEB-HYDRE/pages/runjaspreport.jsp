<%@ page import="java.util.*,
                 sapphire.xml.PropertyList,
                 sapphire.servlet.RequestContext" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>


<sapphire:page layout="${layout.objectname}">
<sapphire:pagecontent name="content">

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

<%

PropertyList pagedata = pageinfo.getPropertyList( "pagedata" );
String reportid = pagedata.getProperty("reportid");

out.println("<IFRAME SRC='rc?command=page&page=iRunJaspReport&reportid=" + reportid + "' width='35%' HEIGHT='100%' BORDER='0' NAME=\"params\"></IFRAME>");
out.println("<IFRAME SRC='rc?command=viewreport&reportid=TrendChart&param=EEE&Status=RT' WIDTH='65%' HEIGHT='100%' NAME=\"reports\"></IFRAME>");

%>

</sapphire:pagecontent>
</sapphire:page>
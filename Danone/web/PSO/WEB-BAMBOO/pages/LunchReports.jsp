<%@page contentType="text/html" isErrorPage="true"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<!-- This content is already bounded by the standard <html> and <body> tags => don't add them here! -->
<sapphire:page layout="${layout.objectname}">
<sapphire:pagecontent name="content">

<link rel="stylesheet" href="WEB-CORE/stylesheets/sapphire.css" type="text/css">
<link rel="stylesheet" href="<c:out value="${layout.stylesheet}" default="WEB-OPAL/stylesheets/opal.css"/>" type="text/css">

<!--
--------------------------start param elements  --------------------------<br>
<c:forEach var="prop1" items="${param}">
	<c:out value="${prop1} <br>" escapeXml="false" />
</c:forEach>
--------------------------end param elements  --------------------------<br>
-->
<br>
 <sapphire:pagecontent name="pagetitle">
	<c:out value="${pagedata.title}" default="${layout.applicationtitle}"/>
<%@ page import="java.util.*,
                 sapphire.xml.PropertyList,
                 sapphire.xml.PropertyListCollection,
                 com.labvantage.opal.util.OpalUtil"%>
</sapphire:pagecontent>

<%
  PropertyList pagedata = (PropertyList) sapphire.util.JstlUtil.evaluateExpression("${pagedata}", pageContext);
  String keyid1 = pageinfo.getProperty("keyid1");
  String sdcid = "Batch";
%>


<form name="frmReload" action="" method="POST">
<input type="hidden" name="keyid1" value="<%=keyid1%>">

<table class=tblTemplateSelector cellspacing=0 cellpadding=1 border=0 id=templatetable>
  <tr class=trTemplateSelectorHeader>
    <td>Nombre de niveaux</td>
  </tr>
  <tr class=trTemplateSelectorRow id=template_1>
    <td>
      <input type="text" name="node" size="2" class="mandatoryfield" value="<%=node%>"></input>
    </td>
  </tr>
</table>

<table>
<tr>
  <td align="left"><sapphire:button text="Actualiser" action="changeNoLevel()" /></td>
  <td>&nbsp;</td>
  <td align="right"><sapphire:button text="Fermer" action="closePopup()" /></td>
</tr>
</table>

<table class=tblTemplateSelector cellspacing=0 cellpadding=1 border=0>
<tr class=trTemplateSelectorHeader>
  <td>Legend</td>
</tr>
<tr>
  <td align="left"><img src='WEB-METEX\images\SoucheValideBM.gif'> &nbsp;&nbsp; Validé BM</td>
</tr>
<tr>
  <td align="left"><img src='WEB-METEX\images\SoucheInvalideBM.gif'> &nbsp;&nbsp; Invalidé BM</td>
</tr>
<tr>
  <td align="left"><img src='WEB-METEX\images\SoucheNonValideBM.gif'> &nbsp;&nbsp; Non Validé BM</td>
</tr>
</table>
</form>

<br>

<sapphire:actionblock>
  <sapphire:action name="CreateSoucheTreeView" actionid="CreateSoucheTreeView">
  <sapphire:actionsetproperty propertyid="keyid1" value="${pagedata.keyid1}"/>
  <sapphire:actionsetproperty propertyid="node" value="${pagedata.node}"/>
</sapphire:action>

<sapphire:actionblocksuccess>
  <sapphire:actiongetproperty name="CreateSoucheTreeView" propertyid="htmlcode"/>
</sapphire:actionblocksuccess>

<sapphire:actionblockfailure>
  <font Color=Red><b>Echec de l'opération !</b>
  <b><sapphire:actiongetproperty name="CreateSoucheTreeView" propertyid="htmlcode"/></b>
</sapphire:actionblockfailure>

</sapphire:actionblock>

</sapphire:pagecontent>
</sapphire:page>
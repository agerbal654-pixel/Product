<%@ page language="java"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<%@ page import="java.util.*,sapphire.xml.PropertyList,sapphire.xml.PropertyListCollection"%>

<sapphire:page layout="${layout.objectname}">

<sapphire:pagecontent name="content">

<link rel="STYLESHEET" type="text/css" href="WEB-SHIVA/pagetypes/platetransfer/stylesheets/style.css" media="screen"></link>
<script language="JavaScript" src="WEB-SHIVA/pagetypes/platetransfer/scripts/adhoctransfer.js"></script>
<script language="JavaScript" src="WEB-OPAL/pagetypes/maint/scripts/maint_form_content.js"></script>
<script language="JavaScript" src="WEB-SHIVA/pagetypes/platetransfer/scripts/util_content.js"></script>
<script language="javascript" type="text/javascript">

function getElementsByClassName(className)
{
var arr = new Array();
var elems = document.getElementsByTagName("table");
for(var i = 0; i < elems.length; i++)
{
var elem = elems[i];
//var id = elem.getAttribute("id");
var cls = elem.getAttribute("class");
if(cls == className)
{
arr[arr.length] = elem;
}
}
return arr;
}
</script>
<script language="javascript" type="text/javascript">
    var query = window.location.search.substring(1);
    //alert(query);

    function childCall( sdcid, dataloaded ) {
        // Blank function to adsorb return from listcontent.jsp
	}

    sSrcSDCID = "<%=pageinfo.getPropertyList("list").getProperty("sdcid")%>"

    parent.document.getElementById("sourceinfo").innerText = sSrcSDCID + " SDC";
    //top.lSelectDone = true;
    parent.lSelectDone = true;

</script>

<form id='sourceform' name='sourceform'>
<%-- <center>
<table width="100%" height="100%">
<tr>
    <td>

	<sapphire:pagecontent layout="false" name="list" file="/WEB-CORE/pagetypes/list/list_content.jsp" iframeborder="0"
    iframe="true" iframewidth="100%" iframeheight="100%"/>

    </td>

</tr>
</table>
</center> --%>
</form>

<%-- TEMP IFRAME FOR ADSORPTION OF CALLS --%>
<iframe name="list_iframe" style="display:none"></iframe>

<%-- Below Is The Latest Version Of List_Content.jsp to overcome a problem --%>
<c:set var="queryid" value="${pagedata.queryid}"/>
<c:set var="param1" value="${pagedata.param1}"/>
<c:set var="param2" value="${pagedata.param2}"/>
<c:set var="param3" value="${pagedata.param3}"/>
<c:set var="param4" value="${pagedata.param4}"/>
<c:set var="param5" value="${pagedata.param5}"/>
<c:set var="queryfrom" value="${pagedata.queryfrom}"/>
<c:set var="querywhere" value="${pagedata.querywhere}"/>

<c:set var="message" value="${pagedata.message}" />
<c:if test="${pagedata.mode == 'Delete'}">
	<sapphire:actionblock>
	    <sapphire:action actionid="DeleteSDI" >
			<sapphire:actionsetproperty propertyid="sdcid" value="${pagedata.sdcid}" />
			<sapphire:actionsetproperty propertyid="keyid1" value="${pagedata.keyid1}" />
			<sapphire:actionsetproperty propertyid="keyid2" value="${pagedata.keyid2}" />
			<sapphire:actionsetproperty propertyid="keyid3" value="${pagedata.keyid3}" />
	    </sapphire:action>
	    <sapphire:actionblocksuccess>
		    <c:set var="message" value="${message} Successfully deleted ${list.sdcid}(s) '${pagedata.keyid1}'."/>
	    </sapphire:actionblocksuccess>
	    <sapphire:actionblockfailure>
			<c:set var="message" value="${message} <font color='red'>Failed to delete ${list.sdcid}(s) '${pagedata.keyid1}'. See your system administrator for more help.</font>"/>
	    </sapphire:actionblockfailure>
	</sapphire:actionblock>
	<br>
	<table cellspacing=0 cellpadding=10 border=1 bordercolor="#b0c4de"><tr><td><c:out value="${message}" escapeXml="false"/></td></tr></table>
	<br>
</c:if>
<c:if test="${not empty queryid or not empty queryfrom or not empty list.defaultquery.queryid or not empty list.defaultquery.queryfrom or not empty pagedata.keyid1}">
	<c:if test="${empty queryid and empty queryfrom and (empty pagedata.keyid1 or ( not empty pagedata.keyid1 and not empty pagedata.__formsuccess ) ) and empty pagedata.pageno }">
		<c:set var="queryid" value="${list.defaultquery.queryid}"/>
		<c:set var="param1" value="${list.defaultquery.params[0].value}"/>
		<c:set var="param2" value="${list.defaultquery.params[1].value}"/>
		<c:set var="param3" value="${list.defaultquery.params[2].value}"/>
		<c:set var="param4" value="${list.defaultquery.params[3].value}"/>
		<c:set var="param5" value="${list.defaultquery.params[4].value}"/>
		<c:set var="queryfrom" value="${list.defaultquery.queryfrom}"/>
		<c:set var="querywhere" value="${list.defaultquery.querywhere}"/>
	</c:if>
	<c:if test="${not empty pagedata.keyid1 and pagedata.mode != 'Delete'}">
		<c:set var="keyid1" value="${pagedata.keyid1}"/>
		<c:set var="keyid2" value="${pagedata.keyid2}"/>
		<c:set var="keyid3" value="${pagedata.keyid3}"/>
	</c:if>

	<sapphire:sdi elementlist="list" sdcid="${list.sdcid}" queryid="${queryid}" param1="${param1}" param2="${param2}" param3="${param3}" param4="${param4}" param5="${param5}" queryfrom="${queryfrom}" querywhere="${querywhere}" keyid1="${keyid1}" keyid2="${keyid2}" keyid3="${keyid3}">
		<sapphire:sdilist elementid="list"/>
	</sapphire:sdi>
    
</c:if>

<%-- --%>


</sapphire:pagecontent>

</sapphire:page>

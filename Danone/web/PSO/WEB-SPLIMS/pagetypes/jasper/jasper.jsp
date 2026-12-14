<!--
 * Copyright (c) 2006 SPLIMS LabVantage.  All rights reserved.
 * <p/>
 * This software and documentation is the confidential and proprietary
 * information of SPLIMS LabVantage. ("Confidential Information").
 * You shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement you
 * entered into with SPLIMS LabVantage.
 * <p/>
 * If you are not authorized by SPLIMS LabVantage to utilize this
 * software and/or documentation, you must immediately discontinue any
 * further use or viewing of this software and documentation.
 * Violaters will be prosecuted to the fullest extent of the law by
 * SPLIMS LabVantage.
 * <p/>
 * Developed by SPLIMS LabVantage.
 * 11, Jules Hardouin Mansart
 * 92600 ASNIERES SUR SEINE
 * <p/>
 *
 * @author David Goncalves SPL
 * <br> filename jasper.jsp
 -->

<%@ page import="java.util.Enumeration,
                 sapphire.xml.PropertyList,sapphire.xml.PropertyListCollection"%>
<%@ page import="sapphire.accessor.QueryProcessor"%>
<%@ page import="sapphire.util.DataSet"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<sapphire:page layout="${layout.objectname}">
<sapphire:pagecontent name="pagedoc">
<%! static final String LABVANTAGE_CVS_ID = "$Revision: 1.1.1.1 $"; %>
</sapphire:pagecontent>
<%
    String title = "";
    PropertyList pagedata = pageinfo.getPropertyList("pagedata");
     
%>
<sapphire:pagecontent name="pagetitle">
<%
    title = pageinfo.getPropertyList("pagedata").getProperty("title");
    title = com.labvantage.opal.util.EvaluateExpression.evaluate(title, "rapportpage", pageContext);
    out.println(title);
%>
</sapphire:pagecontent>
<sapphire:pagecontent name="operations">
    <!--------   Operations --------------->
    <c:if test="${not empty advancedtoolbar}">
        <c:set target="${advancedtoolbar}" property="rendermode" value="operation"/>
        <sapphire:element elementid="advancedtoolbar" type="advancedtoolbar" />
    </c:if>
</sapphire:pagecontent>
<sapphire:pagecontent name="content">
    <%-- javascript files are included here. --%>
    <script language="JavaScript" src="WEB-SPLIMS/pagetypes/jasper/scripts/jasper.js"></script>
    <!-- control scripts, function controlling basic functionality of list and lookup pages -->
<c:forEach items="${pagedata.includes}" var="include">
    <script language="JavaScript" src="<c:out value="${include.url}"/>"></script>
</c:forEach>
    <table border="0" cellspacing="0" cellpadding="0" width="100%" height="100%">
    <tr  class="pagebuttonsection" height="22">
    <td colspan="2">
        <table border="0" cellpadding="0" cellspacing="0" width="100%">
            <tr>
                <td colspan="2" align="left" valign="top">
                <table border=0  width=100% height=100%>
                    <!-- page title -->
                    <tr >
                    <c:if test="${layout.propertytreeid != 'GenericPopup'}">
                    <td id="pagetitle" valign=top width=20% class=layout_pagetitle >
                        <%out.println(title);%>
                    </td>
                    </c:if>
                    <td valign=top>
                        <table border=0 cellspacing=0 cellpadding=0>
                            <tr>
                                <td>
                                    <!------------------------- BUTTONS ------------------------>
                                    <c:if test="${not empty advancedtoolbar}">
                                        <c:set target="${advancedtoolbar}" property="rendermode" value="button"/>
                                        <sapphire:element elementid="advancedtoolbar" type="advancedtoolbar" />
                                    </c:if>
                                </td>
                            </tr>
                        </table>
                    </td>
                    </tr>
                </table>
                </td>
            </tr>
        </table>
    </td>
    </tr>
    <tr>
        <td>
<%
    //getting the currentuser and setting it inside pagedata
    //so that it becomes available inside maint_content in the iframe..
    String currentUser = pageinfo.getProperty("sysuserid");
		String mode="report";
    pageContext.setAttribute("currentuser",currentUser);
    if (request.getParameter("mode")!=null)
    {
    	mode=request.getParameter("mode");
    	if (mode!="save")
    	{
    		mode="report";
    	}
    }
    if (request.getParameter("type")!=null)
    		pagedata.getPropertyList("display").setProperty("type",request.getParameter("type"));
    if (request.getParameter("reportid")!=null)
    	pagedata.getPropertyList("report").setProperty("reportid",request.getParameter("reportid"));
    PropertyListCollection parameters=pagedata.getPropertyList("report").getCollection("parameters");
    String server = application.getInitParameter( "nameserverlist" );
    String connectionid = pageinfo.getConnectionId();
    pageContext.setAttribute("connectionid",connectionid);
		QueryProcessor queryProcessor = new QueryProcessor( server, connectionid );
    for (int i=0;i<parameters.size();i++){
		 String paramid =parameters.getPropertyList(i).getProperty("paramid");
		 if (request.getParameter(paramid)!=null)
    		parameters.getPropertyList(i).setProperty("value",request.getParameter(paramid));
    		String reftype=parameters.getPropertyList(i).getProperty("referencetype");
    		if(reftype.compareTo("")!=0){
    			DataSet ds = queryProcessor.getRefTypeDataSet(reftype);
    			PropertyListCollection refvaluelist= new PropertyListCollection();
    			for (int j=0;j<ds.getRowCount();j++)
    			{
    				PropertyList value=new PropertyList();
    				value.put("value",ds.getString(j,"refvalueid"));
    				refvaluelist.add(value);
    			}
    			parameters.getPropertyList(i).setProperty("list",refvaluelist);
    		}
    }
    pageContext.setAttribute("pagedata",pagedata);
    
    

%>
    <form name="jasperSubmit" method="post" id="jasperSubmit" action="WEB-SPLIMS/pagetypes/jasper/jasper_create.jsp" target="jasper_iframe">
    <br>
    <center>
    <table width="*" border="0" cellspacing="0" cellpadding="0"><tr><td>
    <sapphire:tab id="jrparameter" expandable="false" expanded="true" text="Jasper Report">
    	<table class="maintform_table" width="100%" cellpadding="3" cellspacing="0">
    		<input type="hidden" id="command" name="command" value="<%=mode%>">
    		<input type="hidden" id="reportid" name="reportid" value="<%=pagedata.getPropertyList("report").getProperty("reportid")%>">
				<input type="hidden" id="connectionid" name="connectionid" value="<%=pageinfo.getConnectionId()%>"> 
				<input type="hidden" id="currentuser" name="currentuser" value="<%=pageinfo.getProperty("sysuserid")%>"> 
				<input type="hidden" id="type" name="type" value="<%=pagedata.getPropertyList("display").getProperty("type")%>">
				<input type="hidden"  id="printer" name="printer" value="<%=pagedata.getPropertyList("display").getPropertyList("jasper").getProperty("printer")%>">
				<input type="hidden"  id="printdialog" name="printdialog" value="<%=pagedata.getPropertyList("display").getPropertyList("jasper").getProperty("printdialog")%>">
				<input type="hidden"  id="debug" name="debug" value="Y">
    		<c:forEach var="entry" items="${pagedata.report.parameters}">
    		<c:if test="${entry.mode!='hidden'}">
    			<tr>
    				<td class="maintform_fieldtitle"><c:out value="${entry.title}"/></td>
    				<td class="maintform_field">
    					<c:choose >
    						<c:when test="${entry.mode=='text'}">
									<input type="text" id="<c:out value="${entry.paramid}"/>" 
									name="<c:out value="${entry.paramid}"/>"  
									value="<c:out value="${entry.value}"/>" 
									maxlength="<c:out value="${entry.length}"/>"
									size="<c:out value="${entry.length*1.3}"/>">	
								</c:when>
								<c:when test="${entry.mode=='readonly'}">
									<input type="text" id="<c:out value="${entry.paramid}"/>" 
									name="<c:out value="${entry.paramid}"/>"  
									value="<c:out value="${entry.value}"/>" readonly >	
								</c:when>
								<c:when test="${entry.mode=='dropdowncombo'}">
									<select id="<c:out value="${entry.paramid}"/>" 
									name="<c:out value="${entry.paramid}"/>" />	
									<c:forEach var="list" items="${entry.list}">
										<option value="<c:out value="${list.value}"/>">
											<c:out value="${list.value}"/>
										</option>
									</c:forEach>
									</select>
								</c:when>
								<c:when test="${entry.mode=='lookup'}">
									<input type="text" id="<c:out value="${entry.paramid}"/>" 
									name="<c:out value="${entry.paramid}"/>"  
									value="<c:out value="${entry.value}"/>"
									maxlength="<c:out value="${entry.length}"/>"
									size="<c:out value="${entry.length*1.3}"/>">
									<a href="/Lookup" onClick="lookupfield('<c:out value="${entry.paramid}"/>'
									,'<c:out value="${entry.lookup}"/>');return false" tabindex="0">	
									<img alt="Lookup" border="0" src="WEB-CORE/elements/images/lookup.gif"></a>
								</c:when>
								<c:when test="${entry.mode=='datelookup'}">
									<input type="text" id="<c:out value="${entry.paramid}"/>" 
									name="<c:out value="${entry.paramid}"/>"  
									value="<c:out value="${entry.value}"/>" 
									maxlength="<c:out value="${entry.length}"/>"
									size="<c:out value="${entry.length*1.3}"/>" >	
									<a href="/Lookup a date" onClick="lookupdate( '<c:out value="${entry.paramid}"/>',
									'');return false" tabindex="0">
									<img alt="Lookup a date" border="0" src="WEB-CORE/elements/images/lookup_date.gif"></a>
								</c:when>
							</c:choose>
						</td>
					</tr>
					</c:if>
				</c:forEach>
    	</table>
    </sapphire:tab>
    </td></tr></table></center>
    </form>
<script>
document.getElementById('jasperSubmit').style.display ='none';
</script>



<c:choose>
	<c:when test="${pagedata.display.type=='jasper'}">
		<c:set value="/WEB-SPLIMS/pagetypes/jasper/jasper_content.jsp" var="action"/>
	</c:when>
	<c:otherwise>
		<c:set value="/WEB-SPLIMS/pagetypes/jasper/jasper_create.jsp" var="action"/>
	</c:otherwise>
</c:choose>

<c:url value="${action}" var="jrurl">
	<c:param name="command" value="report"/>
	<c:param name="reportid" value="${pagedata.report.reportid}"/> 
	<c:param name="connectionid" value="${connectionid}"/>
	<c:param name="currentuser" value="${currentuser}"/> 
	<c:param name="type" value="${pagedata.display.type}"/>
	<c:param name="printer" value="${pagedata.display.jasper.printer}"/>
	<c:param name="printdialog" value="${pagedata.display.jasper.printdialog}"/>
	<c:param name="debug" value="Y"/>
	<c:forEach var="entry" items="${pagedata.report.parameters}">
		<c:param name="${entry.paramid}" value="${entry.value}"/>
	</c:forEach>
</c:url>
<script>
    function setPageLoadCompleted(){
         _pageLoaded = true;
         top.hideProcessingDiv();
    
    }
    //window.attachEvent("onload", setPageLoadCompleted);

</script>
<div id="jasper_iframe_div" style="padding-left:0px; padding-top:0px; padding-right:0px; padding-bottom:0px; margin:0px; display:block">
</div>

 	<script language="JavaScript" type="text/javascript"> 
  document.getElementById("jasper_iframe_div").innerHTML ="<iframe id=\"jasper_iframe\" name=\"jasper_iframe\" src=\"about:blank\" frameborder=\"1\" width=\"100%\" height=\"100%\" onload=\"parent.hideProcessingDiv()\">Your browser does not support iframes!</iframe>";
	refreshReport();
</script> 


        </td>
    </tr>
    </table>

    <form name="submitdata" method="post" id="submitdata" target="jasper_iframe"
    action="rc?command=<%=pagedata.getProperty("command")%>&<%=pagedata.getProperty("command")%>=<%=pagedata.getProperty("page")%>&_iframename=jasper" onload="parent.hideProcessingDiv();" >
        <input name="returntolistpage" type="hidden" value="" />
        <!-- end esig/coc related fields -->
        <!-- start fields that need to be passed into actions -->
        <input name="action_currentuser" type="hidden" clearable="no" value="<%=pageinfo.getProperty("sysuserid")%>" />
    		<input name="action_plateid" type="hidden" clearable="no" value=''>
    		<input name="action_platewellid" type="hidden" clearable="no" value=''>
    </form>

    <script language="javascript">
		var pagedataPage = '<%=pagedata.getProperty("page")%>';
    var pagedataCommand = '<%=pagedata.getProperty("command")%>';
    
        function getActionButtonPage(){
        	return "rc?command=<%=pagedata.getProperty("command")%>&<%=pagedata.getProperty("command")%>=<%=pagedata.getProperty("page")%>&_iframename=jasper";
        }
        hideProcessingDiv();
   </script>
      
<%

    String returntolistpage = "";
    returntolistpage = pagedata.getProperty("returntolistpage");
    if (returntolistpage != null && returntolistpage.trim().length() > 0) {
        out.println("<script> returnToListPage = '" + returntolistpage + "'; </script>");
    }

%>    
    

</sapphire:pagecontent>
</sapphire:page>


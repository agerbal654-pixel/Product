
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
 * <br> filename jasper_printer.jsp
 *-->
<%@ page import="sapphire.xml.PropertyList,
                 com.labvantage.opal.pagetype.maint.MaintDetailProcessor,
                 com.labvantage.opal.util.SdcInfo,
                 sapphire.accessor.QueryProcessor,
                 sapphire.xml.PropertyListCollection,
                 com.labvantage.opal.util.OpalUtil,
                 sapphire.accessor.TranslationProcessor,
                 com.labvantage.opal.util.ExecuteAction,
                 sapphire.util.ActionBlock,
                 sapphire.accessor.ActionProcessor,
                 java.util.*,
                 com.labvantage.opal.util.Logger,
                 sapphire.accessor.ActionException"%>
<%@ page import="java.util.Enumeration"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>


<sapphire:page layout="${layout.objectname}">
<%
    String title = "";
    PropertyList pagedata = pageinfo.getPropertyList("pagedata");
    
%>
<sapphire:pagecontent name="content">
  
<%
    //getting the currentuser and setting it inside pagedata
    //so that it becomes available inside maint_content in the iframe..
    String currentUser = pageinfo.getProperty("sysuserid");
    pageContext.setAttribute("currentuser",currentUser);
    
    if (request.getParameter("printer")!=null)
    	pagedata.setProperty("printer",request.getParameter("printer"));	
     if (request.getParameter("printdialog")!=null)
    	pagedata.setProperty("printdialog",request.getParameter("printdialog"));		

    pageContext.setAttribute("pagedata",pagedata);
    String connectionid="";
	Cookie [] cookies=request.getCookies(); 
	for (int i=0; i<cookies.length ;i++)
	{
		if (cookies[i].getName().compareTo("connectionid")==0)
			connectionid=cookies[i].getValue();
	}
	pageContext.setAttribute("connectionid",connectionid);

%>
<c:url value="../jasper_create.jsp" var="jrurl">
<c:param name="command" value="report"/>
<c:param name="debug" value="N"/>
<c:param name="type" value="jasper"/>
<c:param name="currentuser" value="${currentuser}"/> 
	<c:forEach var="entry" items="${param}">
	<c:if test="${entry.key!='command'||entry.key!='printer'||entry.key!='printdialog'||entry.key!='connectionid'}">
		<c:param name="${entry.key}" value="${entry.value}"/>
	</c:if>
	</c:forEach>
</c:url>
<APPLET CODE="JasperAppletPrinter.class" CODEBASE="WEB-SPLIMS/pagetypes/jasper/applets"
	ARCHIVE="jasperreports-2.0.2-applet.jar" WIDTH="100%" HEIGHT="100%">
	<PARAM NAME=ARCHIVE VALUE="JasperApplet.jar,jasperreports-2.0.2-applet.jar">
	<PARAM NAME="type" VALUE="application/x-java-applet;version=1.2.2">
	<PARAM NAME="scriptable" VALUE="false">
	<PARAM NAME="url" VALUE="<c:out value="${jrurl}"/>">
	<PARAM Name="printer" Value="<c:out value="${pagedata.printer}"/>">
	<PARAM Name="printdialog" Value="<c:out value="${pagedata.printdialog}"/>">
	<PARAM Name="copies" Value="<c:out value="${param.copies}" default="1"/>">
	<PARAM Name="multiprinter" Value="<c:out value="${param.multiprinter}" default="N"/>">
	<PARAM Name="connectionid" Value="<c:out value="${connectionid}" />">
	<PARAM Name="debug" Value="N" />">
</APPLET>
 
</sapphire:pagecontent>
</sapphire:page>

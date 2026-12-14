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
 * <br> filename jasper_content.jsp
 -->
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<%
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
	<c:forEach var="entry" items="${param}">
		<c:param name="${entry.key}" value="${entry.value}"/>
	</c:forEach>
	<c:param name="connectionid" value="${connectionid}"/>
</c:url>
<APPLET CODE="JasperAppletViewer.class" CODEBASE="applets"
	ARCHIVE="JasperApplet.jar,jasperreports-2.0.2-applet.jar" WIDTH="100%" HEIGHT="100%">
	<PARAM NAME=ARCHIVE VALUE="JasperApplet.jar,jasperreports-2.0.2-applet.jar">
	<PARAM NAME="type" VALUE="application/x-java-applet;version=1.2.2">
	<PARAM NAME="scriptable" VALUE="false">
	<PARAM NAME="url" VALUE="<c:out value="${jrurl}"/>">
	<PARAM Name="printer" Value="<c:out value="${param.printer}"/>">
	<PARAM Name="printdialog" Value="<c:out value="${param.printdialog}"/>">
</APPLET>
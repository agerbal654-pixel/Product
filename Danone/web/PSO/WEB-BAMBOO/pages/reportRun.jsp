<%@ page import="com.labvantage.sapphire.report.SapphireReport" %>
<%@ page import="sapphire.accessor.ConnectionProcessor" %>
<%@ page import="sapphire.accessor.QueryProcessor" %>
<%@ page import="sapphire.accessor.TranslationProcessor" %>
<%@ page import="sapphire.servlet.RequestContext" %>
<%@ page import="sapphire.util.ConnectionInfo" %>
<%@ page import="sapphire.util.DataSet" %>
<%@ page import="sapphire.util.StringUtil" %>
<%--

 *  Copyright (c) 2000-2010 LabVantage Solutions, Inc.  All rights reserved.
 *
 *  No part of this work may be reproduced or distributed without the
 *  permission of LabVantage Solutions, Inc.
 *
 *  If you are not authorized by LabVantage to utilize this
 *  software and/or documentation, you must immediately discontinue any
 *  further use or viewing of this software and documentation.
 *  Violaters will be prosecuted to the fullest extent of the law by
 *  LabVantage Solutions, Inc.
 *
 *  Developed by LabVantage Solutions, Inc.
 *  1160 US Highway 22 East
 *  Bridgewater, NJ, 08807
 */

/**
 * Description: All the functions of this file are used for spec detail
 * element of the ProductMaint page.
 *
 * @author sayantans
 * @version $Author: dsoares $
 *          $Source: /extra/CVS/profserv/DanoneWorld/web/PSO/WEB-BAMBOO/pages/reportRun.jsp,v $
 *          $Revision: 1.1.1.1 $
 *          $Date: 2021/07/30 07:14:59 $
 *          $State: Exp $
 *          $Id: reportRun.jsp,v 1.1.1.1 2021/07/30 07:14:59 dsoares Exp $

--%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<sapphire:page layout="${layout.objectname}">
<sapphire:pagecontent name="content">
<%-- <script language="JavaScript" src="WEB-OPAL/pagetypes/reports/scripts/reportoption.js"></script> --%>
<script language="JavaScript" src="WEB-BAMBOO/scripts/reportParams.js"></script>
<script language="JavaScript" src="WEB-CORE/scripts/lookup.js"></script>
<script language="JavaScript" src="WEB-CORE/elements/scripts/lookup.js"></script>


<%
    // This code block is used to get information about the report to be run from database.
    String reportid = request.getParameter( "reportid" );
	String reportversionid = request.getParameter( "reportversionid" );
	String sql = "select reportdesc,reporttypeflag from report where reportid='" + reportid + "' and reportversionid='" + reportversionid + "'";
	QueryProcessor qp = pageinfo.getQueryProcessor();
	DataSet reportDataset = qp.getSqlDataSet( sql );
	String description = reportDataset.getColumnValues( "reportdesc", ";" );
	String type = reportDataset.getColumnValues( "reporttypeflag", ";" );
	String printerSQL = "select ADDRESSID from address where  ADDRESSTYPE='Device'";
	DataSet printerDataset = qp.getSqlDataSet( printerSQL );
	//String printerIds[] = StringUtil.split( printerDataset.getColumnValues( "ADDRESSID", ";" ), ";" );
	String printerIds[] = getValues( printerDataset, "ADDRESSID" );
	RequestContext requestContext = (RequestContext)request.getAttribute( RequestContext.NAME );
	TranslationProcessor tp = new TranslationProcessor( pageContext );
	ConnectionInfo connectionInfo = new ConnectionProcessor( requestContext.getConnectionId() ).getConnectionInfo( requestContext.getConnectionId() );
	SapphireReport sr = SapphireReport.getIntance( reportid, reportversionid, connectionInfo );
	String html = null;
	DataSet reportParamSet = sr.getParamds();
	String params = reportParamSet.getColumnValues( "PARAMID", ";" );
	String currentUser = pageinfo.getProperty( "sysuserid" );
%>
<%!
	private static String[] getValues( DataSet dataset, String columnName ) {
		return StringUtil.split( dataset.getColumnValues( columnName, ";" ), ";" );
	}
%>
<script language="JavaScript">
	var sParams = <%="'"+params+"'"%>
</script>
<center>

<table width="95%" height="100%">
<tr class="pagebuttonsection" height="20" width="100%" class="maintform_table">
	<td class="layout_pagetitle">
		<%=reportid%>, <%=tp.translate( "version" )%> (<%=reportversionid%>)
	</td>
</tr>
<tr>
	<td>
		<%if ( description != null && description.length() > 0 ) {%>
		<table>

			<tr>
				<td class="msgStyle">

					<%=tp.translate( description )%>

				</td>
			</tr>

		</table>
		<%
			}
		%>
	</td>
	<td></td>

</tr>
<tr height="100%" valign="top">
<td colspan=2>

	<legend wifth="90%"><%=tp.translate( "Enter Inputs For Report" )%>
	</legend>
	<%

		if ( sr.isPromptRequiredWithHiddenValue( request ) ) {

			html = sr.getPrompts( request );
		}
		if ( html == null ) {
			html = "<table><tr><td class=msgStyle>" + tp.translate( "No argument is specified for this report" ) + "</td></tr> </table>";
		}

	%>
	<%=html%>

</td>
</tr>
<tr>

	<td align="center">
        <sapphire:button text='<%= tp.translate("Run Report")%>' width='70' action='submitDataToGenerateReport()'/>
		&nbsp; &nbsp;
        <sapphire:button text='<%= tp.translate("Cancel")%>' width='70' action='cancel()'/>
	</td>
</tr>
</table>

</center>
<form action="rc?command=viewreport&mode=submitarg" id="submitoption" name="submitoption" method="post"
	  onsubmit="closeWindow()">
	<input type="hidden" name="viewonlocalwindow" id="viewonlocalwindow" value="">
	<input type="hidden" name="printer_option" id="printer_option" value="">
	<input type="hidden" name="printer_name" id="printer_name" value="">
	<input type="hidden" name="email_to_address_option" id="email_to_address_option" value="">
	<input type="hidden" name="email_address" id="email_address" value="">
	<input type="hidden" name="export_to_file_option" id="export_to_file_option" value="">
	<input type="hidden" name="file_path" id="file_path" value="">
	<input type="hidden" name="output_format" id="output_format" value="">
	<input type="hidden" name="filename_param" id="filename_param" value="">
	<input type="hidden" name="reportid" id="reportid_param" value="<%=reportid%>">
	<input type="hidden" name="reportversionid" id="reportversionid_param" value="<%=reportversionid%>">
	<input type="hidden" name="displaytype" id="displaytype_param" value="">
	<input type="hidden" name="page" id="page_param" value="">
	<input type="hidden" name="command" id="command_param" value="">
	<input type="hidden" name="parameters" id="parameters" value="">
	<input type="hidden" name="currentuser" id="currentuser" value="<%=currentUser%>">

	<%
		for ( int i = 0; i < reportParamSet.size(); i++ ) {
			String name = reportParamSet.getValue( i, "paraminto" ) == null ? "" : reportParamSet.getValue( i, "paraminto" );
	%>
	<input type="hidden" name="<%=reportParamSet.getValue(i,"PARAMID" )+"_param"%>"
		   id="<%=reportParamSet.getValue(i,"PARAMID" )+"_param"%>" value="">
	<input type="hidden" name="<%=name%>" id="<%=reportParamSet.getValue(i,"PARAMID" )+"_dup_param"%>" value="">
	<%
		}
	%>

</form>
</sapphire:pagecontent>
</sapphire:page>

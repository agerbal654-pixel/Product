<%--

  Copyright 2019 Software Point Oy. All Rights Reserved.

  This software is the proprietary information of Software Point Oy.

  Use is subject to license terms.

--%>

<%@page contentType="text/html" %>
<%@page pageEncoding="UTF-8" %>

<%@ page import="sapphire.servlet.RequestContext" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>


<sapphire:page html5="Y" layout="${layout.objectname}" module="${pagedata.module}">
    <script language="JavaScript" src="WEB-CORE/elements/datachart/scripts/dataentry.js"></script>

    <%

        RequestContext rc = RequestContext.getRequestContext( pageContext );
        PropertyList pagedata = rc.getPropertyList( "pagedata" );

        String sdcId = pagedata.getProperty( "sdcid", "" );
        String keyid1 = pagedata.getProperty( "keyid1", "" );
        String paramlistid = pagedata.getProperty( "paramlistid", "" );

        String keyId1s = pagedata.getProperty("keyid1");
        String keyId2s = pagedata.getProperty("keyid2");
        String keyId3s = pagedata.getProperty("keyid3");
        String paramListIds = pagedata.getProperty("paramlistid");
        String paramListVersionIds = pagedata.getProperty("paramlistversionid");
        String variantIds = pagedata.getProperty("variantid");
        String dataSets = pagedata.getProperty("dataset");
        String paramIds = pagedata.getProperty("paramid");
        String paramTypes = pagedata.getProperty("paramtype");
        String replicateIds = pagedata.getProperty("replicateid");



        String pageUrl = "SPC_ControlChartDE";

        if (keyid1.contains(";")) {
            pageUrl = "SPC_ControlChartDEMulti";
        } 





        String url = "rc?command=page&page=" + pageUrl + "&sdcid=" + sdcId + "&keyid1=" + keyId1s + "&keyid2=" + keyId2s + "&keyid3=" + keyId3s +
                "&paramlistid=" + paramListIds + "&paramlistversionid=" + paramListVersionIds +
                "&variantid=" + variantIds + "&dataset=" + dataSets + "&paramid=" + paramIds + "&paramtype=" + paramTypes + "&replicateid=" + replicateIds;



    %>
    <%-- <sapphire:forward method="post" autosubmit="true" message="Forwarding..." action="<%=url%>"></sapphire:forward> --%>

    <body>

    </body>
    <script>

        var isMultiSeries = isMultiSeriesDataChart();
        var paramListIds = "<%=paramlistid%>";
        var paramListVersionIds = "<%=paramListVersionIds%>";
        var variantIds = "<%=variantIds%>";
        var dataSets = "<%=dataSets%>";
        var keyId1s = "<%=keyId1s%>";
        var keyId2s = "<%=keyId2s%>";
        var keyId3s = "<%=keyId3s%>";
        var paramIds = "<%=paramIds%>";
        var paramTypes = "<%=paramTypes%>";
        var replicateIds = "<%=replicateIds%>";
        var sdcId = "<%=sdcId%>";

        var pageUrl = "SPC_ControlChartDE";

        if( isMultiSeries ) {
            pageUrl = "SPC_ControlChartDEMulti";
            paramListIds = runDataChartParentFunction('getSelectedDataItemParamListIds');
            paramListVersionIds = runDataChartParentFunction('getSelectedDataItemParamListVersionIds');
            variantIds = runDataChartParentFunction('getSelectedDataItemVariantIds');
            dataSets = runDataChartParentFunction('getSelectedDataItemDataSets');
            paramIds = runDataChartParentFunction('getSelectedDataItemParamIds');
            paramTypes = runDataChartParentFunction('getSelectedDataItemParamTypes');
            replicateIds = runDataChartParentFunction('getSelectedDataItemReplicateIds');
            keyId1s = runDataChartParentFunction('getSelectedDataItemKeyId1s');
        }

        var url = "rc?command=page&page=" + pageUrl + "&sdcid=" + sdcId + "&keyid1=" + keyId1s + "&keyid2=" + keyId2s + "&keyid3=" + keyId3s +
            "&paramlistid=" + paramListIds + "&paramlistversionid=" + paramListVersionIds +
            "&variantid=" + variantIds + "&dataset=" + dataSets + "&paramid=" + paramIds + "&paramtype=" + paramTypes + "&replicateid=" + replicateIds;


        window.location.href = url;


    </script>

    <%









    %>


</sapphire:page>
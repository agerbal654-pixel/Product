<%@ page import="sapphire.SapphireException" %>
<%@ page import="sapphire.accessor.ActionProcessor" %>
<%@ page import="sapphire.accessor.TranslationProcessor" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.CalculationMethodFunction.PROPERTY_TREND_MODE" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.CalculationMethodFunction.PROPERTY_CONTROL_CARD_PARAM_ITEM_VERSION_ID" %>
<%@ page import="static com.softwarepoint.spc.action.CalcMethodFn.PROPERTY_CALC_METHOD_ID" %>
<%@ page import="static com.softwarepoint.spc.action.CalcMethodFn.PROPERTY_CALC_METHOD_FUNCTION_ID" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.CalculationMethodFunction.PROPERTY_CONTROL_CARD_PARAM_ITEM_ID" %>
<%@ page import="sapphire.util.DataSet" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.CalculationMethodFunction.*" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.ftest.FTest.PROPERTY_DATA_SET_A" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.ftest.FTest.PROPERTY_DATA_SET_B" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.ftest.FTest.RETURN_STANDARD_DEVIATION_A" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.ftest.FTest.*" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.statistics.Statistics.PROPERTY_DATASET" %>
<%@ page import="static sapphire.action.BaseAction.RETURN" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ page import="java.math.BigDecimal" %>
<%@page contentType="text/html" %>
<%@page pageEncoding="UTF-8" %>

<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<sapphire:controlledpage/>
<%
    ActionProcessor ap = new ActionProcessor(pageContext);

    String ccparamitemId = request.getParameter( "ccparamitemid" );
    String ccparamitemVersionId = request.getParameter( "ccparamitemversionid" );

    PropertyList spcDataProps = new PropertyList();
    spcDataProps.setProperty(PROPERTY_CALC_METHOD_ID, "IndividualsChart");
    spcDataProps.setProperty(PROPERTY_CALC_METHOD_FUNCTION_ID, "data");
    spcDataProps.setProperty(PROPERTY_CONTROL_CARD_PARAM_ITEM_ID, ccparamitemId);
    spcDataProps.setProperty(PROPERTY_CONTROL_CARD_PARAM_ITEM_VERSION_ID, ccparamitemVersionId);

    PropertyList trainingDataProps = spcDataProps.copy();
    trainingDataProps.setProperty(PROPERTY_TREND_MODE, "training");

    spcDataProps.setProperty(PROPERTY_POINTS_BACK, "100");

    DataSet spcData = new DataSet();
    DataSet trainingData = new DataSet();

    boolean ok = true;

    StringBuilder errorMessageBuilder = new StringBuilder();

    try {
        ap.processAction("SPC_CalcMethodFn", "1", spcDataProps);

        spcData = (DataSet) spcDataProps.get(RETURN_DATA_SET);


        ap.processAction("SPC_CalcMethodFn", "1", trainingDataProps);

        trainingData = (DataSet) trainingDataProps.get(RETURN_DATA_SET);

    } catch ( SapphireException e) {
        errorMessageBuilder.append("Failed to load data.");
    }

    String n = "";
    String nTraining = "";
    String mean = "";
    String meanTraining = "";
    String standardDeviation = "";
    String standardDeviationTraining = "";
    String fValue = "";

    PropertyList fTestProps = new PropertyList();
    fTestProps.setProperty(PROPERTY_CALC_METHOD_ID, "FTest");
    fTestProps.setProperty(PROPERTY_CALC_METHOD_FUNCTION_ID, "equalityofvariances");
    fTestProps.setProperty(PROPERTY_CONTROL_CARD_PARAM_ITEM_ID, ccparamitemId);
    fTestProps.setProperty(PROPERTY_CONTROL_CARD_PARAM_ITEM_VERSION_ID, ccparamitemVersionId);
    fTestProps.setProperty(PROPERTY_SCALE, "5");

    if (spcData.isEmpty()) {
        errorMessageBuilder.append("No control card data found.");
    } else if (trainingData.isEmpty()) {
        errorMessageBuilder.append("No training data found.");
    } else {
        //noinspection unchecked
        fTestProps.put(PROPERTY_DATA_SET_A, spcData);
        //noinspection unchecked
        fTestProps.put(PROPERTY_DATA_SET_B, trainingData);

        try {
            ap.processAction("SPC_CalcMethodFn", "1", fTestProps);
            n = fTestProps.getProperty(RETURN_N_A);
            nTraining = fTestProps.getProperty(RETURN_N_B);
            mean = fTestProps.getProperty(RETURN_MEAN_A);
            meanTraining = fTestProps.getProperty(RETURN_MEAN_B);
            standardDeviation = fTestProps.getProperty(RETURN_STANDARD_DEVIATION_A);
            standardDeviationTraining = fTestProps.getProperty(RETURN_STANDARD_DEVIATION_B);
            fValue = fTestProps.getProperty(RETURN_F_VALUE);
        }  catch ( SapphireException e) {
            errorMessageBuilder.append("Failed to calculate F-test.");
        }
    }

    if (spcData.isEmpty() && trainingData.isEmpty()) {
        ok = false;
    }

    String[] quantiles = {};
    String[] quantileValues = {};

    String lower95Mean = "";
    String upper95Mean = "";
    String stDevErrMean = "";

    PropertyList statisticsProps = new PropertyList();
    statisticsProps.setProperty(PROPERTY_CALC_METHOD_ID, "Statistics");
    statisticsProps.setProperty(PROPERTY_CALC_METHOD_FUNCTION_ID, "statistics");
    statisticsProps.setProperty(PROPERTY_CONTROL_CARD_PARAM_ITEM_ID, ccparamitemId);
    statisticsProps.setProperty(PROPERTY_CONTROL_CARD_PARAM_ITEM_VERSION_ID, ccparamitemVersionId);
    statisticsProps.setProperty(PROPERTY_SCALE, "5");
    statisticsProps.setProperty(PROPERTY_INCLUDE_EMPTY, "N");
    //noinspection unchecked
    statisticsProps.put(PROPERTY_DATASET, spcData);
    try {
        ap.processAction("SPC_CalcMethodFn", "1", statisticsProps);
        quantiles = statisticsProps.getProperty(RETURN_QUANTILES, "").split(";");
        quantileValues = statisticsProps.getProperty(RETURN_QUANTILE_VALUES, "").split(";");

        stDevErrMean = statisticsProps.getProperty(RETURN_STDEV_ERRMEAN);
        upper95Mean = statisticsProps.getProperty(RETURN_UPPER_95_MEAN);
        lower95Mean = statisticsProps.getProperty(RETURN_LOWER_95_MEAN);
        if (n.isEmpty()) {
            n = statisticsProps.getProperty(RETURN_N);
        }
        if (mean.isEmpty()) {
            mean = statisticsProps.getProperty(RETURN_MEAN);
        }
        if (standardDeviation.isEmpty()) {
            standardDeviation = statisticsProps.getProperty(RETURN_STDEV);
        }
    } catch (SapphireException e) {
        errorMessageBuilder.append("Failed to calculate statistics");
    }
    String errorMessage = errorMessageBuilder.toString().trim();

    request.setAttribute("quantileTitles", quantiles);
    request.setAttribute("quantileValues", quantileValues);

    BigDecimal pointCnt = BigDecimal.ZERO;
    try {
        pointCnt = new BigDecimal(n);
    } catch (NumberFormatException ignore) {
        //ignored
    }


    String id = "SPC_StatisticsNPPChart";
    String url = "rc?command=page&page=" + id + "&controlcardparamitemid=" + ccparamitemId + "&controlcardparamitemversionid=" + ccparamitemVersionId;
    String normalityplot;

    TranslationProcessor tp = new TranslationProcessor(pageContext);

    if (pointCnt.compareTo(BigDecimal.valueOf(15)) < 0 || pointCnt.compareTo(BigDecimal.valueOf(50)) > 0) {
        normalityplot = "<p class=\"notice\">" + tp.translate("Normal Probability plot can be drawn only when point count between 15-50") + "</p>";
    } else {
        normalityplot = "<iframe frameborder='0' src='" + url + "' style='width: 90%; height: 90%;' name='" + id + "_iframe' id='" + id + "_iframe'></iframe>";
    }
%>
<!DOCTYPE html>
<html>
<head>
    <title><sapphire:translate>Controlcard Paramitem Statistics</sapphire:translate></title>
    <style>
        body {
            padding: 0 1em;
        }
        .notice {
            color: red;
        }
        th, td {
            padding: 0.25em;
        }
        td {
            text-align: right;
        }
    </style>
</head>
<body>
<sapphire:page html5="Y" layout="/WEB-CORE/layouts/standard/blank.jsp">
    <sapphire:pagecontent name="content">
        <p class="notice"><sapphire:translate><%=errorMessage%></sapphire:translate></p>
        <% if (ok) { %>
        <h1><sapphire:translate>Statistics</sapphire:translate></h1>
        <table style="border-collapse: collapse;">
            <tr>
                <th></th>
                <th class="maintform_fieldtitle"><sapphire:translate>n</sapphire:translate></th>
                <th class="maintform_fieldtitle"><sapphire:translate>Mean</sapphire:translate></th>
                <th class="maintform_fieldtitle"><sapphire:translate>Standard Deviation (&sigma;)</sapphire:translate></th>
                <th class="maintform_fieldtitle"><sapphire:translate>F-test</sapphire:translate></th>
                <th class="maintform_fieldtitle"><sapphire:translate>Std Err Mean</sapphire:translate></th>
                <th class="maintform_fieldtitle"><sapphire:translate>Upper 95% Mean</sapphire:translate></th>
                <th class="maintform_fieldtitle"><sapphire:translate>Lower 95% Mean</sapphire:translate></th>
            </tr>
            <tr>
                <th class="maintform_fieldtitle"><sapphire:translate>Training Data</sapphire:translate></th>
                <td class="maintform_field"><%=nTraining%></td>
                <td class="maintform_field"><%=meanTraining%></td>
                <td class="maintform_field"><%=standardDeviationTraining%></td>
                <td class="maintform_field" rowspan="2"><%=fValue%></td>
            </tr>
            <tr>
                <th class="maintform_fieldtitle"><sapphire:translate>Control Card Data</sapphire:translate></th>
                <td class="maintform_field"><%=n%></td>
                <td class="maintform_field"><%=mean%></td>
                <td class="maintform_field"><%=standardDeviation%></td>
                <td class="maintform_field"><%=stDevErrMean%></td>
                <td class="maintform_field"><%=upper95Mean%></td>
                <td class="maintform_field"><%=lower95Mean%></td>
            </tr>
        </table>
        <h1><sapphire:translate>Quantiles</sapphire:translate></h1>
        <table style="border-collapse: collapse;">
            <tr>
                <th class="maintform_fieldtitle"><sapphire:translate>Quantile</sapphire:translate></th>
                <c:forEach begin="0" var="quantiletitle" items="${quantileTitles}">
                    <td class="maintform_field"><c:out value="${quantiletitle}"/>&percnt;</td>
                </c:forEach>
            </tr>
            <tr>
                <th class="maintform_fieldtitle"><sapphire:translate>Value</sapphire:translate></th>
                <c:forEach begin="0" var="quantilevalue" items="${quantileValues}">
                    <td class="maintform_field"><c:out value="${quantilevalue}"/></td>
                </c:forEach>
            </tr>
        </table>
        <div>
            <%=normalityplot%>
        </div>
        <% }  %>
    </sapphire:pagecontent></sapphire:page>
</body>
</html>

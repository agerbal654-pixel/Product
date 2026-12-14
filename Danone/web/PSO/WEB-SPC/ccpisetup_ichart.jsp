<%@page contentType="text/html" %>
<%@page pageEncoding="UTF-8" %>

<%@ page import="com.labvantage.sapphire.I18nUtil" %>
<%@ page import="com.softwarepoint.spc.calcmethod.CalculationMethodFunction" %>
<%@ page import="sapphire.SapphireException" %>
<%@ page import="sapphire.accessor.ActionProcessor" %>
<%@ page import="sapphire.accessor.ConnectionProcessor" %>
<%@ page import="sapphire.accessor.QueryProcessor" %>
<%@ page import="sapphire.util.DataSet" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="java.text.DecimalFormat" %>
<%@ page import="java.text.NumberFormat" %>
<%@ page import="java.util.Locale" %>
<%@ page import="static com.softwarepoint.spc.action.CalcMethodFn.PROPERTY_CALC_METHOD_ID" %>
<%@ page import="static com.softwarepoint.spc.action.CalcMethodFn.PROPERTY_CALC_METHOD_FUNCTION_ID" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.CalculationMethodFunction.PROPERTY_CONTROL_CARD_PARAM_ITEM_ID" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.CalculationMethodFunction.PROPERTY_CONTROL_CARD_PARAM_ITEM_VERSION_ID" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.CalculationMethodFunction.PROPERTY_RESULT_COLUMN_ID" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.CalculationMethodFunction.PROPERTY_TREND_MODE" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.andersondarlingtest.AndersonDarlingTest.RETURN_A2_ASTERISK" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.CalculationMethodFunction.*" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.andersondarlingtest.AndersonDarlingTest.PROPERTY_STDEV_METHOD" %>
<%@ page import="static com.softwarepoint.spc.calcmethod.andersondarlingtest.AndersonDarlingTest.*" %>
<%@ page import="static java.math.BigDecimal.ZERO" %>
<%@ page import="static java.math.BigDecimal.ONE" %>

<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>


<sapphire:controlledpage/>
<%
    ActionProcessor ap = new ActionProcessor(pageContext);
    QueryProcessor qp = new QueryProcessor(pageContext);
    ConnectionProcessor cp = new ConnectionProcessor(pageContext);

    String ccparamitemId = request.getParameter( "ccparamitemid" );
    String ccparamitemVersionId = request.getParameter( "ccparamitemversionid" );

    PropertyList iChartProps = new PropertyList();

    iChartProps.setProperty(PROPERTY_CALC_METHOD_ID, "IndividualsChart");
    iChartProps.setProperty(PROPERTY_CALC_METHOD_FUNCTION_ID, "data");
    iChartProps.setProperty(PROPERTY_CONTROL_CARD_PARAM_ITEM_ID, ccparamitemId);
    iChartProps.setProperty(PROPERTY_CONTROL_CARD_PARAM_ITEM_VERSION_ID, ccparamitemVersionId);
    iChartProps.setProperty(PROPERTY_TREND_MODE, "training");

    try {
        ap.processAction("SPC_CalcMethodFn", "1", iChartProps);
    } catch (SapphireException ignore) {}

    DataSet dataSet = (DataSet) iChartProps.get(CalculationMethodFunction.RETURN_DATA_SET);

    PropertyList andersonDarlingProps = new PropertyList();

    andersonDarlingProps.setProperty(PROPERTY_CALC_METHOD_ID, "AndersonDarling");
    andersonDarlingProps.setProperty(PROPERTY_CALC_METHOD_FUNCTION_ID, "test");
    andersonDarlingProps.setProperty(PROPERTY_RESULT_COLUMN_ID, "spcvalue");
    andersonDarlingProps.setProperty(PROPERTY_CONTROL_CARD_PARAM_ITEM_ID, ccparamitemId);
    andersonDarlingProps.setProperty(PROPERTY_CONTROL_CARD_PARAM_ITEM_VERSION_ID, ccparamitemVersionId);
    //noinspection unchecked
    andersonDarlingProps.put(RETURN_DATA_SET, dataSet);

    int n = dataSet.size();

    BigDecimal andersonDarlingRMS = ZERO;
    BigDecimal andersonDarlingMR = ZERO;
    BigDecimal mean = ZERO;
    BigDecimal standardDeviation = ZERO;

    try {
        andersonDarlingProps.setProperty(PROPERTY_STDEV_METHOD, STDEV_METHOD_RMS);
        ap.processAction("SPC_CalcMethodFn", "1", andersonDarlingProps);

        andersonDarlingRMS = new BigDecimal(andersonDarlingProps.getProperty(RETURN_A2_ASTERISK, ""));
        mean = new BigDecimal(andersonDarlingProps.getProperty(RETURN_MEAN, ""));
        standardDeviation = new BigDecimal(andersonDarlingProps.getProperty(RETURN_STDEV, ""));

        andersonDarlingProps.setProperty(PROPERTY_STDEV_METHOD, STDEV_METHOD_MR);
        ap.processAction("SPC_CalcMethodFn", "1", andersonDarlingProps);

        andersonDarlingMR = new BigDecimal(andersonDarlingProps.getProperty(RETURN_A2_ASTERISK, ""));
    } catch ( SapphireException ignored) {}

    String interpretation = "";

    switch (andersonDarlingRMS.compareTo(ONE) + 2 * andersonDarlingMR.compareTo(ONE)) {
        case -3: // both < 1
            interpretation = "When both A&sup2;* values are &lt;&lt;&nbsp;1, the data is likely to be normal, " +
                    "independent, and with adequate measurement resolution.";
            break;
        case 1: // RMS < 1 & MR >= 1
            interpretation = "When A&sup2;* RMS is &lt;&lt;&nbsp;1 but A&sup2;* MR is &gt;&nbsp;1, it is indicative " +
                    "that the test results are serially correlated, or not independent.";
            break;
        case -1: // RMS >= 1 & MR < 1
            interpretation = "";
            break;
        case 3: // both >= 1
            interpretation = "When both A&sup2;* values are &gt;&gt;&gt;&nbsp;1, and the normal probability plot shows " +
                    "‘staircases’ there is strong evidence that there is inadequate variation in the dataset due to " +
                    "inadequate numerical resolution."; // TODO: Add instruction on how to deal with this.
            break;
    }

    // Check if calculation of limits is allowed
    boolean readOnly = false;
    String sql = "SELECT autoversionflag, versionstatus FROM spc_ccparamitem " +
            "JOIN spc_controlcard ON spc_controlcardid = controlcardid " +
            "WHERE spc_ccparamitemid = ? AND spc_ccparamitemversionid = ?";
    DataSet readOnlyDS = qp.getPreparedSqlDataSet(sql, new String[]{ccparamitemId, ccparamitemVersionId});
    if (!readOnlyDS.isEmpty()) {
        boolean manualVersioning = readOnlyDS.getString(0, "autoversionflag", "").equals("M");
        String versionStatus = readOnlyDS.getString(0, "versionstatus", "");
        // For manually versioned control cards, only provisional versions can be edited.
        // Otherwise only current versions can be edited.
        readOnly = manualVersioning ? !versionStatus.equals("P") : !versionStatus.equals("C");
    }


    Locale locale = I18nUtil.getConnectionLocale(cp.getConnectionInfo(cp.getConnectionid()));
    NumberFormat nf = NumberFormat.getNumberInstance(locale);
    if (nf instanceof DecimalFormat) {
        nf.setMinimumFractionDigits(2);
        nf.setMaximumFractionDigits(5);
        nf.setGroupingUsed(false);
    }
%>
<!DOCTYPE html>
<html>
<head>
    <style>
        body {
            display: flex;
            align-items: baseline;
        }
        body > * {
            flex-grow: 1;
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
    <title><sapphire:translate>Controlcard Paramitem Setup</sapphire:translate></title>
</head>
<body>
<sapphire:page html5="Y" layout="/WEB-CORE/layouts/standard/blank.jsp">
    <sapphire:pagecontent name="content">

        <div>
            <h1><sapphire:translate>Training Data Statistics</sapphire:translate></h1>
            <% if (n > 0) { %>
                <table>
                    <tr>
                        <th class="maintform_fieldtitle"><sapphire:translate>N</sapphire:translate></th>
                        <th class="maintform_fieldtitle"><sapphire:translate>Mean</sapphire:translate></th>
                        <th class="maintform_fieldtitle"><sapphire:translate>Standard Deviation (&sigma;)</sapphire:translate></th>
                    </tr>
                    <tr>
                        <td class="maintform_field"><%=nf.format(n)%></td>
                        <td class="maintform_field"><%=nf.format(mean)%></td>
                        <td class="maintform_field"><%=nf.format(standardDeviation)%></td>
                    </tr>
                </table>
                <% if (!readOnly) { %>
                    <p>
                        <sapphire:button id="limitsetup1" text="Set Up Limits Based on Training Data" action="sapphire.top.SPC.getXChartLimits('IndividualsChart', 'limits')" />
                    </p>
                <% } %>
            <% } else { %>
                <p class="notice"><sapphire:translate>Load training data first.</sapphire:translate></p>
            <% } %>
        </div>
        <% if (n > 0) { %>
        <div>
            <h1><sapphire:translate>Anderson Darling Test</sapphire:translate></h1>
            <table>
                <tr>
                    <th class="maintform_fieldtitle"><sapphire:translate>A&sup2;* (Root Mean Square)</sapphire:translate></th>
                    <th class="maintform_fieldtitle"><sapphire:translate>A&sup2;* (Moving Range)</sapphire:translate></th>
                </tr>
                <tr>
                    <td class="maintform_field"><%=nf.format(andersonDarlingRMS)%></td>
                    <td class="maintform_field"><%=nf.format(andersonDarlingMR)%></td>
                </tr>
            </table>
            <p><%=interpretation%></p>
        </div>
        <% } %>


    </sapphire:pagecontent>

</sapphire:page>



</body>


</html>




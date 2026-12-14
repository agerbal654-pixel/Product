<%@ page import="com.labvantage.sapphire.tagext.JavaScriptAPITag" %>
<%@ page import="com.labvantage.sapphire.util.http.HttpUtil" %>
<%@ page import="com.softwarepoint.dym.element.ElementContainer" %>
<%@ page import="sapphire.accessor.ConfigurationProcessor" %>
<%@ page import="sapphire.accessor.SDCProcessor" %>
<%@ page import="sapphire.accessor.TranslationProcessor" %>
<%@ page import="sapphire.servlet.RequestContext" %>
<%@ page import="sapphire.util.Browser" %>
<%@ page import="sapphire.util.DataSet" %>
<%@ page import="sapphire.util.StringUtil" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ page import="sapphire.xml.PropertyListCollection" %>
<%@ page import="java.util.Arrays" %>
<%@ page import="java.util.HashSet" %>
<%@ page import="java.util.Set" %>
<%@ page import="com.labvantage.sapphire.pageelements.maint.Maint" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<%
    RequestContext rc = RequestContext.getRequestContext(pageContext);
    PropertyList pagedata = rc.getPropertyList("pagedata");
    if (pagedata == null) {
        pagedata = new PropertyList();
        rc.setProperty("pagedata", pagedata);
        pageContext.setAttribute("pagedata", pagedata);
    }
    PropertyList toolbarElement = rc.getPropertyList("advancedtoolbar");
    if (toolbarElement == null) {
        toolbarElement = new PropertyList();
        toolbarElement.setId("advancedtoolbar");
        rc.setProperty("advancedtoolbar", toolbarElement);
        pageContext.setAttribute("advancedtoolbar", toolbarElement);
    }

    boolean showNavigationButtons = pagedata.getPropertyListNotNull("toolbar").getProperty("shownavigationbuttons", "N").startsWith("Y");
    boolean versionNavigation = pagedata.getPropertyListNotNull("toolbar").getProperty("versionnavigation", "N").startsWith("Y");

    if (showNavigationButtons) {

        PropertyListCollection buttons = toolbarElement.getCollectionNotNull("buttons");


        PropertyList firstB = new PropertyList();
        firstB.setProperty("id", "vcrFirst");
        firstB.setProperty("buttontype", "User");
        PropertyList commonprops = new PropertyList();
        TranslationProcessor tp = new TranslationProcessor(pageContext);
        commonprops.setProperty("text", "&nbsp;");
        commonprops.setProperty("tip", tp.translate("Move to first"));
        commonprops.setProperty("image", "WEB-CORE/imageref/basic_application_icons/arrows_and_navigation/navigation2/32/navigate_beginning.png");
        commonprops.setProperty("group", "Navigate");
        firstB.setProperty("commonprops", commonprops);

        PropertyList userButtonProps = new PropertyList();
        userButtonProps.setProperty("action", versionNavigation ? "dynamicmaint.firstVersion()" : "dynamicmaint.first()");
        firstB.setProperty("userbuttonprops", userButtonProps);

        buttons.add(firstB);

        PropertyList prevB = new PropertyList();
        prevB.setProperty("id", "vcrPrev");
        prevB.setProperty("buttontype", "User");
        commonprops = new PropertyList();
        commonprops.setProperty("text", "&nbsp;");
        commonprops.setProperty("tip", tp.translate("Move to previous"));
        commonprops.setProperty("image", "WEB-CORE/imageref/basic_application_icons/arrows_and_navigation/navigation2/32/navigate_left.png");
        commonprops.setProperty("group", "Navigate");
        prevB.setProperty("commonprops", commonprops);

        userButtonProps = new PropertyList();
        userButtonProps.setProperty("action",  versionNavigation ? "dynamicmaint.prevVersion()" :"dynamicmaint.prev()");
        prevB.setProperty("userbuttonprops", userButtonProps);

        buttons.add(prevB);

        PropertyList selectionB = new PropertyList();
        selectionB.setProperty("id", "selectedindex");
        selectionB.setProperty("buttontype", "User");
        commonprops = new PropertyList();
        commonprops.setProperty("text", "&nbsp;");
        commonprops.setProperty("tip", "");
        commonprops.setProperty("image", "");
        commonprops.setProperty("group", "Navigate");
        selectionB.setProperty("commonprops", commonprops);

        userButtonProps = new PropertyList();
        userButtonProps.setProperty("action", "");
        selectionB.setProperty("userbuttonprops", userButtonProps);

        buttons.add(selectionB);

        PropertyList nextB = new PropertyList();
        nextB.setProperty("id", "vcrNext");
        nextB.setProperty("buttontype", "User");
        commonprops = new PropertyList();
        commonprops.setProperty("text", "&nbsp;");
        commonprops.setProperty("tip", tp.translate("Move to next"));
        commonprops.setProperty("image", "WEB-CORE/imageref/basic_application_icons/arrows_and_navigation/navigation2/32/navigate_right.png");
        commonprops.setProperty("group", "Navigate");
        nextB.setProperty("commonprops", commonprops);


        userButtonProps = new PropertyList();
        userButtonProps.setProperty("action", versionNavigation ? "dynamicmaint.nextVersion()" : "dynamicmaint.next()");
        nextB.setProperty("userbuttonprops", userButtonProps);


        buttons.add(nextB);

        PropertyList lastB = new PropertyList();
        lastB.setProperty("id", "vcrLast");
        lastB.setProperty("buttontype", "User");
        commonprops = new PropertyList();
        commonprops.setProperty("text", "&nbsp;");
        commonprops.setProperty("tip", tp.translate("Move to last"));
        commonprops.setProperty("image", "WEB-CORE/imageref/basic_application_icons/arrows_and_navigation/navigation2/32/navigate_end.png");
        commonprops.setProperty("group", "Navigate");
        lastB.setProperty("commonprops", commonprops);

        userButtonProps = new PropertyList();
        userButtonProps.setProperty("action", versionNavigation ? "dynamicmaint.lastVersion()" :  "dynamicmaint.last()");
        lastB.setProperty("userbuttonprops", userButtonProps);

        buttons.add(lastB);



    }
    PropertyList layout = rc.getPropertyList("layout");
    if (layout == null) {
        layout = new PropertyList();
        layout.setId("layout");
        rc.setProperty("layout", layout);
        pageContext.setAttribute("layout", layout);
    }
    String layoutId = layout.getProperty("propertytreeid");

    TranslationProcessor tp = new sapphire.accessor.TranslationProcessor(pageContext);
    String title = pagedata.getProperty("pagetitle");
    title = tp.translate(title);

    //remove the supported token replacement strings from the page title that is saved into recent items and in the title
    title = StringUtil.replaceAll(title, "[keyid1]", "");
    title = StringUtil.replaceAll(title, "[keyid2]", "");
    title = StringUtil.replaceAll(title, "[keyid3]", "");
    title = StringUtil.replaceAll(title, "[sdcid]", "");
    title = StringUtil.replaceAll(title, "<br>", " ");
    title = StringUtil.replaceAll(title, "<br/>", " ");
    toolbarElement.setProperty("pagetitle", title);

    String sdcid = pagedata.getProperty("sdcid", "");
    String defaultmode = pagedata.getProperty("defaultmode", "edit");
    String mode = pagedata.getProperty("mode", defaultmode).toLowerCase();
    String editRoles = pagedata.getProperty("editroles", "");
    String toolbarDisplayStyle = toolbarElement.getProperty("displaystyle", "");
    String parentSdcId = pagedata.getPropertyListNotNull("parent").getProperty("parentsdcid", "");
    String parentLinkId = pagedata.getPropertyListNotNull("parent").getProperty("parentlinkid", "");
    String postClearFunc = pagedata.getPropertyListNotNull("automations").getProperty("postclear", "");
    String postLoadFunc = pagedata.getPropertyListNotNull("automations").getProperty("postload", "");

    String activesdi = pagedata.getProperty("activesdi", "");
    if (activesdi.equals("null") || activesdi.equals("(null)")) {
        activesdi = "";
    }

    pagedata.setProperty("toolbardisplaystyle", toolbarDisplayStyle);

    //define layout
    String layoutStyle = "lv7";
    try {
        PropertyList guiPolicy = new ConfigurationProcessor(pageContext).getPolicy("GUIPolicy", "Sapphire Custom");
        if (guiPolicy != null && guiPolicy.size() > 0) {
            layoutStyle = "lv71";
        }
    } catch (Exception ignore) {
    }
    pagedata.setProperty("layoutstyle", layoutStyle);


    String parentLinkField = "";
    if (!parentLinkId.equals("")) {
        SDCProcessor sdcProcessor = new SDCProcessor(pageContext);
        DataSet primaryLinks = sdcProcessor.getLinksData(sdcid);
        for (int i = 0; i < primaryLinks.getRowCount(); i++) {
            if (primaryLinks.getString(i, "linksdcid", "").equals(parentSdcId) && primaryLinks.getString(i, "linkid", "").equals(parentLinkId)) {
                parentLinkField = primaryLinks.getString(i, "sdccolumnid", "");
                break;
            }
        }
    }
    pagedata.getPropertyListNotNull("parent").setProperty("parentlinkfield", parentLinkField);

    String userRoles = rc.getProperty("rolelist");
    Set<String> userRoleSet = new HashSet<String>(Arrays.asList(userRoles.split(";")));

    if (!editRoles.equals("") && mode.equals("edit")) {
        mode = "view";
        String[] splitRoles = editRoles.split(";");
        for (String role : splitRoles) {
            if (userRoleSet.contains(role)) {
                mode = "edit";
                break;
            }
        }
    }

%>


<sapphire:page layout="${layout.objectname}" html5="N" module="${pagedata.module}">

<sapphire:pagecontent name="pagetitle">
    <span class="layout_apptitle" style="position:relative; left:0%;"></span>
</sapphire:pagecontent>

<sapphire:pagecontent name="operations">
    <c:if test="${not empty advancedtoolbar}">
        <c:set target="${advancedtoolbar}" property="rendermode" value="operation"/>
        <sapphire:element elementid="advancedtoolbar" type="advancedtoolbar"/>
    </c:if>
</sapphire:pagecontent>

<sapphire:pagecontent name="content">
    <style>
        .html5body #layoutbody{
            overflow:auto !important;
        }
    </style>

<%
    pagedata.setProperty("mode", mode);

    ElementContainer elementContainer = new ElementContainer();
    elementContainer.setPageContext(pageContext);
    elementContainer.setElementid("elementcontainer");
    elementContainer.setConnectionId(pageinfo.getConnectionId());
    elementContainer.setBrowser(new Browser(pageContext));
    String html = elementContainer.getHtml();
    String actionButtonConfig = elementContainer.getActionButtonConfig();
    pagedata.setProperty("keycolumns", elementContainer.getKeyColumns(sdcid));
    if (!parentSdcId.isEmpty()) {
        pagedata.setProperty("parentkeycolumns", elementContainer.getKeyColumns(parentSdcId));
    }
%>


<c:forEach items="${pagedata.includes}" var="include">
    <script language="JavaScript" src="<c:out value="${include.javascript}"/>"></script>
</c:forEach>

<link rel="stylesheet" href="WEB-CORE/stylesheets/labvantageapi.css" type="text/css">
<link rel="stylesheet" href="WEB-CORE/stylesheets/gwt.css" type="text/css">
<link rel="stylesheet" href="WEB-CORE/stylesheets/sapphire.css" type="text/css">
<link rel="stylesheet" href="WEB-OPAL/stylesheets/opal.css" type="text/css">

<%
        if (layoutStyle.equals("lv71")) {
            out.println("<link rel=\"stylesheet\" href=\"WEB-CORE/stylesheets/labvantage.css\" type=\"text/css\">");
            out.println("<link rel=\"stylesheet\" href=\"WEB-CORE/stylesheets/opensans.css\" type=\"text/css\">");
        }

%>

<script language="JavaScript" src="WEB-OPAL/scripts/esig.js"></script>
<script language="JavaScript" src="WEB-CORE/scripts/tags.js"></script>
<!--script language="JavaScript" src="WEB-CORE/scripts/grid.js"></script-->

<script language="JavaScript" src="WEB-DYM/scripts/gridhandler.js"></script>

<script language="JavaScript" src="WEB-DYM/scripts/dataloader.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/datamanager.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/columnmanager.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/dynamicdatasetgrid.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/dynamicmaint.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/dynamicform.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/dynamicgrid.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/dynamicmultimaint.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/dmgridhandler.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/dynamicinnerpage.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/toolbar.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/dmapi.js"></script>
<script language="JavaScript" src="WEB-DYM/scripts/dialog.js"></script>
<%= JavaScriptAPITag.getJQueryAPI(true, false, null, pageContext) %>

    <script type="text/javascript" src="WEB-CORE/elements/scripts/maint.js"></script>

<style type="text/css">
.scrollgrid_top_Table {
    border: 0;
    padding: 0;
    margin: 0;
    border-collapse: collapse;
}

.scrollgrid_Table {
    border: 0;
    padding: 0;
    margin: 0;
    border-collapse: collapse
}

.scrollDiv {
    border: 0;
    padding: 0;
    margin: 0;
    border-collapse: collapse
}

.scrollgrid_topleft_Div {
    height: 100%;
    width: 50px;
    border-bottom: 2px groove grey;
    border-right: 2px groove grey;
}

.scrollgrid_topright_Div {
    border-bottom: 2px groove grey;
    overflow-x: hidden;
    overflow-y: hidden;
}

.scrollgrid_bottomLeft_Div {
    overflow-y: hidden;
    overflow-x: hidden;
    border-right: 2px groove grey;
}

.scrollgrid_bottomright_Div {
    overflow: auto;
    border: 0
}

.menushadow {
    width: 117px;
    background-color: black;
    position: absolute;
    filter: alpha(opacity=50);
}

.menuholder {
    cursor: default;
    width: 120px;
    background-color: #FFFFFF;
    border: solid 1px #9C9EA5;
    padding: 2px 2px 2px 2px;
    font-family: "Open Sans", Arial, sans-serif;
    font-size: 11px;
}

.menuselected {
    width: 100%;
    padding: 2px 2px 2px 10px;
    background-color: #BDB6C6;
    color: black;
}

.menu {
    width: 100%;
    padding: 2px 2px 2px 10px;
}

.menusep1 {
    font-size: 1px;
    height: 3px;
    border-bottom: solid gray 1px;
}

.menusep2 {
    font-size: 1px;
    height: 3px;
    border-bottom: solid white 1px;
}

.dataentrycell_mandatory {
    background-color: lightyellow;
}

.dataentrycell_calc {
    background-color: whitesmoke;
}

.dataentrycell_error {
    background-color: red;
}

.dataentrycell_outlier {
    background-color: grey;
}

input[type="text"]:focus {
    background-color: AliceBlue;
    border: 1px lightgrey solid;
    padding-left: 1px;
    padding-right: 1px;
    padding-top: 2px;
    padding-bottom: 2px;
    outline: none;
}

textarea:focus, select:focus {
    background-color: AliceBlue;
    border: 1px lightgrey solid;
    outline: none;
}

.dataentrycell:focus {
    background-color: AliceBlue;
    border: 1px lightgrey;
    padding: 1px;
    outline: none;
}

.maint_standardfield {
}

.maint_standardfield_template {
    font-style: italic;
}

.maint_readonlyfield {
    border: none;
    padding: 2px;
}

.maint_readonlyfield_template {
    border: none;
    padding: 2px;
    font-style: italic;
}

.lockedfield {
    background-color: Gainsboro;
    border: 1px lightgrey solid;
    padding-left: 1px;
    padding-right: 1px;
    padding-top: 2px;
    padding-bottom: 2px;
    outline: none;
    margin: 1px;
}

.highlightworkitems {
    background-color: #affed0;
}

.workitemruleapplied {
    background-color: #fafeb7;
}

<%
    if (layoutStyle.equals("lv71")) {
    out.println("body{ background-color: #e3e9f0;}");
    }
%>

</style>

<!--
for some additional bling add these to focus style:
-moz-box-shadow: 0 0 10px #B6D5F7;
-webkit-box-shadow: 0 0 10px #B6D5F7;
box-shadow: 0 0 10px #B6D5F7;
-->


<script language='JavaScript' type="text/javascript">

    if ($ ===  undefined) {
        $ = sapphire.page.getTop().$;
    }
    var dd_dropdownvalues = { };
    var refdisplayvalues = { };
    var refdisplayicons = { };
    var scrollgridspecmap = [ ];
    var __rsetlist = "";
    var dynamicmaint = new DynamicMaint();

    //if (typeof(dynamicmaint) == undefined) {
    //    var dynamicmaint = new DynamicMaint();
    //}


    <%
    if (layoutStyle.equals("lv71")) {
    out.println("dynamicmaint.setLayoutStyle('lv71');");
    }
    %>

    function saveSetup() {
        return true;
    }

    function preSave() {
        return dynamicmaint.preSave();
    }

    function save() {
        return dynamicmaint.save();
    }

    function clear() {
        return dynamicmaint.clear();
    }

    function addSDI() {
        if (dynamicmaint.isMultiEdit()) {
             dynamicmaint.addPrimaryRow();
        } else {
            dynamicmaint.clear();
        }
    }

    function cancelAndReturnToList() {
        return dynamicmaint.cancelAndReturnToList();
    }

    function cancelPopup() {
        if (dynamicmaint.getChangesMade() && !confirm(dynamicmaint.msg_you_have_unsaved_modifications_continue)) {
            return;
        }
        window.close();
    }

    function refreshList() {
        dynamicmaint.reload();
    }

    function getChangesMade() {
        return dynamicmaint.getChangesMade();
    }

    function setESigReason(reason, operation, signedflag) {
        return dynamicmaint.setESigReason(reason, operation, signedflag);
    }

    /**
     * Returns SDC id
     *
     * @returns {string} sdcid
     */
    function getSdcId() {
        return dynamicmaint.getSdcid();
    }

    /**
     * Required for action handling etc.
     *
     * @return {string} active keyid1(s)
     */
    function getSelectedIds() {
        return dynamicmaint.getSelectedIds().replaceAll(";", "%3B");
    }

    /**
     * Required for audit viewing etc.
     *
     * @return {string} active keyid1(s)
     */
    function getSelectedKeyIds() {
        return dynamicmaint.getSelectedIds().replaceAll(";", "%3B");
    }


    //Fixes for LV-maintpage compatibility
    sapphire.page.maint.getSDCId = getSdcId;
    sapphire.page.maint.getSelectedColumnValue = dynamicmaint.getSelectedColumnValue;
    window.validate = undefined;


    /**
     * Show/hide SDI Notes component.
     */
    function toggleSDINotes() {
        if (document.getElementById("sdinotes")) {
            if (document.getElementById("sdinotes").style.display !== "none") {
                dynamicmaint.hideNotes();
            } else {
                dynamicmaint.showNotes();
            }
        }
    }

    /**
     * Show/hide SDI Notes component.
     */
    function addSDINote() {
        if (document.getElementById("sdinotes") && top.sdiNotes) {
            if (document.getElementById("sdinotes").style.display === "none") {
                dynamicmaint.showNotes();
            }
            sdiNotes.addNote("<%=sdcid%>", dynamicmaint.getKeyid1(), dynamicmaint.getKeyid2(), dynamicmaint.getKeyid3(), '', true);
        }
    }

    /**
     * Required for action handling.
     *
     * @return {string} action button frame (where to submit the form)
     */
    function getActionButtonIframe() {
        return "action_iframe";
    }

    /**
     * Required for action handling.
     *
     * @return {string} that shows action return message
     */
    function getActionButtonPage() {
        var actionbuttonid = document.forms.submitdata.actionbuttonid.value;
        var config = {<%=actionButtonConfig%>};
        document.forms.submitdata.actionbuttonconfig.value = config[actionbuttonid];
        return "rc?command=file&file=WEB-DYM/pages/ProcessAction.jsp";
        //return "rc?command=page&page=CRL_ProcessAction";
    }

    /**
     * Required for Standard Button handling.
     *
     * @return {string} that shows action return message
     */
    function getStandardButtonPage() {
        return "rc?command=file&file=WEB-DYM/pages/ProcessStandardButton.jsp";
    }

    //*******************************************
    //START COMPATIBILITY WITH STANDARD BUTTONS
    //*******************************************
    function approveConfirmation() {
        var out = false;
        try {
            var sSel = getSelectedIds();
            if (sSel != null && sSel.length > 0 && sSel.indexOf("%3B") == -1) {
                if (confirmChangesMade()) {
                    if (sapphire.ui != undefined) {
                        var oDialog = sapphire.ui.dialog.confirm(top.confirmApproveVersion, top.confirmApproveSDIMsg + sSel, "");
                        // If you assign the yescallback properities to the dialog object and do not provide a return function then these will be called automatically
                        oDialog.yescallback = this.callback; // assign the callback object that is available to validation functions
                        oDialog.yescallbackarguments = this.arguments; // assign the callback arguments object that is available to validation functions
                        out = {}; // if you return a non boolean from the validation then it will become asyncronous and you will need to call this.callback
                    }
                    else {
                        return confirm(top.confirmApproveSDIMsg + formatSampleIds(itemsselected));

                    }
                }
            }
            else {
                top.showMessage(top.selectOnlyOneItemMsg);
            }

        } catch (err) {
            top.showMessage(top.selectOnlyOneItemMsg);
        }
        return out;
    }

    // Added for Effectivity Date
    function approveVersion(url, target, initValidation) {
        if (!_pageLoaded) return false;

        var sSel = dynamicmaint.getKeyid1() + ";" + dynamicmaint.getKeyid2() + ";" + dynamicmaint.getKeyid3() + ";" + dynamicmaint.getFormValue("versionstatus");
        var sdcId = getSdcId();

        if (typeof (url) != "undefined") {
            if (typeof (submitdata.gotopage) == "undefined") {
                addField(submitdata, "hidden", "gotopage", getSdcId(), "gotopage", false);
                submitdata.gotopage.value = url;
            }
            else {
                submitdata.gotopage.value = url;
            }
        }

        if (sSel != null && sSel.length > 0 && sSel.indexOf("%3B") == -1) {
            var submitdata = document.getElementById("submitdata");
            var saSel = sSel.split(";");

            if (saSel.length == 4) {
                if (saSel[3].toLowerCase() == 'c' || saSel[3].toLowerCase() == 'current') {
                    sapphire.alert("You cannot approve a Current SDI.", true);
                    return;
                }
                if (saSel[3].toLowerCase() != 'e' && saSel[3].toLowerCase() != 'expired') {
                    var keyId1 = saSel[0];
                    var keyId2 = saSel[1];
                    var keyId3 = saSel[2];
                    sapphire.ajax.callClass("com.labvantage.sapphire.ajax.operations.ValidateEffectiveDate", "handleApproveVersion", {
                        sdcId: sdcId,
                        keyId1: keyId1,
                        keyId2: keyId2,
                        keyId3: keyId3
                    }, true);
                }
                else {
                    top.showMessage("You cannot change the version status of an Expired SDI.");
                }
            }
            else {
                top.showMessage("The approve version feature requires the 'versionstatus' column present.");
            }

        }
        else {
            top.showMessage(top.selectOnlyOneItemMsg);
        }
    }

    function handleApproveVersion(data) {
        var arrData = new Array();
        arrData = data.split("#tilde#");

        var sdiapproval = arrData[0];
        var futureED = arrData[1];
        var sdcId = arrData[2];
        var keyId1 = arrData[3];
        var keyId2 = arrData[4];
        var keyId3 = arrData[5];

        if (futureED == "futureED") {
            var dialog = sapphire.ui.dialog.confirm('Warning', sapphire.translate('Effective Date is Before Effective Date of other versions.. \nDo you want to contine?'), '', true, 'Yes;No');
            dialog.yescallback = continueApproval;
            dialog.yescallbackarguments = [sdcId, keyId1, keyId2, keyId3, sdiapproval];
        }
        else {
            if (sdiapproval == "sdiapproval") {
                showSDIApprovals('rc?command=page&page=LV_SDIApproval&approvalfunction=Versioned&keyid1=' + keyId1 + '&keyid2=' + keyId2 + '&keyid3=' + keyId3 + '&sdcid=' + sdcId, sapphire.translate('Approval Dialog'));
            }
            else {
                submitdata.keyid1.value = keyId1;
                submitdata.keyid2.value = keyId2;
                submitdata.keyid3.value = keyId3;

                submitdata.message.value = "";
                submitdata.target = getActionButtonIframe();
                submitdata.action = getStandardButtonPage();
                submitdata.mode.value = "ApproveVersion";
                submitdata.submit();
            }
        }
    }

    function continueApproval(sdcId, keyId1, keyId2, keyId3, sdiapproval) {
        if (sdiapproval == "sdiapproval") {
            showSDIApprovals('rc?command=page&page=LV_SDIApproval&approvalfunction=Versioned&keyid1=' + keyId1 + '&keyid2=' + keyId2 + '&keyid3=' + keyId3 + '&sdcid=' + sdcId, sapphire.translate('Approval Dialog'));
        }
        else {
            submitdata.keyid1.value = keyId1;
            submitdata.keyid2.value = keyId2;
            submitdata.keyid3.value = keyId3;

            submitdata.target = getActionButtonIframe();
            submitdata.action = getStandardButtonPage();
            submitdata.message.value = "";
            submitdata.mode.value = "ApproveVersion";
            submitdata.submit();
        }
    }

    function checkNavigatorLayout(url) {
        if (typeof (sapphire.page.data.layout) != 'undefined' && sapphire.page.data.layout == 'navigator') {
            url += '&layout=navigator';
        }
        return url;
    }

    /**
     *      Function to confirm only one item is selected, returns true if only
     *  one selected else returns false.
     *  @return     true    When only one SDI is selected.
     *              false   When either none or more than one SDI is selected.
     *  @public function CheckOneSelection
     */
    function CheckOneSelection() {
        var keyids;
        keyids = getSelectedKeyIds();
        if (keyids.length > 0) {
            if (keyids.split('%3B').length > 1) {
                //alert('Please select only one item to perform this function');
                top.showMessage(top.selectOnlyOneItemMsg);
            }
            else {
                return true;
            }
        }
        else {
            if (getStyle() == 'form') {
                //alert('This functions can only be executed after an SDI has been created!');
                top.showMessage(top.needsSDICrationMsg);
            }
            else {
                //alert('Nothing is selected!');
                top.showMessage(top.selectItemMsg);
            }
            return false;
        }
    }

    function showSDIApprovals(url, title, width, height) {
        url = checkNavigatorLayout(url);
        if (_pageLoaded) {
            if (CheckOneSelection()) {
                if (sapphire.page.getTop().sapphire.page.maint.getLocked()) {
                    sapphire.alert(sapphire.top.itemsLockedMsg);
                }
                else {
                    if (width == undefined) width = 780;
                    if (height == undefined) height = 550;

                    if (sapphire.ui != undefined) {
                        sapphire.ui.dialog.open(title, url, true, width, height, null, null);
                    }
                    else {
                        sapphire.alert(sapphire.top.coreSapphireObjectMissing);
                    }
                }
            }
        }
    }


    // End of Addition for Effectivity Date

    function newVersion(url, target, initValidation) {
        if (typeof (initValidation) != "undefined" && initValidation != null && initValidation.length > 0) {
            if (!eval(initValidation)) return false;
        }

        var submitdata = document.getElementById("submitdata");
        submitdata.message.value = "";
        submitdata.mode.value = "NewVersion";
        if (typeof (url) == "undefined") {
            url = "rc?command=page&page=" + sapphire.page.data.webpageid + "&keyid1=[newkeyid1]&keyid2=[newkeyid2]";
        }
        if (typeof (submitdata.gotopage) == "undefined") {
            addField(submitdata, "hidden", "gotopage", getSdcId(), "gotopage", false);
            submitdata.gotopage.value = url;
        }
        else {
            submitdata.gotopage.value = url;
        }

        submitdata.keyid1.value = dynamicmaint.getKeyid1();
        submitdata.keyid2.value = dynamicmaint.getKeyid2();
        submitdata.keyid3.value = dynamicmaint.getKeyid3();
        submitdata.sdcid.value = getSdcId();

        submitdata.target = getActionButtonIframe();
        submitdata.action = getStandardButtonPage();

        submitdata.submit();
    }

    //*******************************************
    //END COMPATIBILITY WITH STANDARD BUTTONS
    //*******************************************


    var reportWindow;
    var newReportShowFlag;
    var reportEventId = "";
    var reportUrl = "";
    var reportTarget = "";

    function launchReport( addPage, addTarget, initValidation ) {
        reportUrl = addPage;
        reportTarget = addTarget;
        newReportShowFlag = true;
        var sdcid = getSdcId();
        if (!_pageLoaded) return false;

        if ( addPage == undefined ) {
            top.showMessage(top.allInputsNotSuppliedMsg);
            return;
        }

        if (initValidation != undefined && !eval(initValidation)) return false;

        if (addTarget == '' || addTarget == '_blank' )
        {
            addTarget = 'Report';
        }

        try {
            itemsselected = getSelectedIds();
        } catch( err ) {
            top.showMessage(top.exceptionCaughtMsg + ": " + err.message);
            return;
        }

        if ( itemsselected == null || itemsselected.length == 0 ) {
            top.showMessage(top.selectAtleastOneItemMsg);
        } else {
            sapphire.ajax.callClass('com.labvantage.sapphire.ajax.operations.GetReportEventDetailForSDI',
                'reprotEventdataForBatchAjaxCallResponse', { 'keyid1':itemsselected , 'sdcid': sdcid , 'reportid': getReportId(addPage)  }, true, true);
            if ( newReportShowFlag ) {
                openNewReport(addPage, addTarget);
            }
        }
    }

    function openNewReport( addPage, addTarget ) {


        rptform = document.getElementById('rptForm');
        if ( rptform == null )
        {
            // Create new form to submit report parameter (sdcid, keyid, etc)
            // to ReportManager page to then pass to BO
            rptform = document.createElement('FORM');
            document.body.appendChild(rptform);
            rptform.name = 'rptForm';
            rptform.id = 'rptForm';
            rptform.method = 'post';
            rptform.action = '';
            addField(rptform, 'hidden', 'sdcid', '', 'sdcid');
            addField(rptform, 'hidden', 'keyid1', '', 'keyid1');
            addField(rptform, 'hidden', 'keyid2', '', 'keyid2');
            addField(rptform, 'hidden', 'keyid3', '', 'keyid3');
            addField(rptform, 'hidden', 'currentuser', '', 'currentuser');
        }

        // Set form values - pass sdcid, keyids, and currentuser to report page
        rptform.action = addPage;
        rptform.sdcid.value = getSdcId();
        rptform.currentuser.value = sapphire.connection.sysUserId;
        setKeyidValues(itemsselected, rptform.id);
        try {//for generating report from list page.
            addField(rptform, 'hidden', 'pageid', sapphire.page.name);
            addField(rptform, 'hidden', 'title', document.title);
            addField(rptform, 'hidden', 'groupby', list_iframe.pagingform.groupby.value);
        }
        catch ( err ) {
        }
        /*if ( addTarget == 'Report' )
         {   //close old
         // closeReportWindow();
         // Open new window for report
         reportWindow = openWindow('', addTarget, 800, 600, 'resizable');
         reportWindow.focus();
         }*/
        rptform.target = addTarget;

        if ( addTarget.toLowerCase() == 'report' || addTarget == '_blank' || addTarget.length == 0 ){
            sapphire.lookup.util.openWindow('ReportWindow', 'Report', addPage, 800, 600, false, sapphire.util.propertyList.create(rptform), false );
        }
        else{
            rptform.submit();
        }
    }


    function getReportId( addPage ) {
        var arrPage = addPage.split('&');
        var arrReportid = arrPage[1].split('=');
        return arrReportid[1];
    }

    function reprotEventdataForBatchAjaxCallResponse( data ) {
        if ( data != 'No Data Found' ) {
            reportEventId = data.substring(0,data.indexOf(";"));
            var oDialog = sapphire.ui.dialog.create(300, 220, 'Confirm', top.reportexists + data.substring(data.indexOf(";") + 1, data.length),
                {'View Prior Report': 'sapphire.ui.dialog.callbackConfirm( sapphireDialog' + sapphire.ui.dialog.dialogCount + ',\'\', true);', 'Print New Report' : 'sapphire.ui.dialog.callbackConfirm( sapphireDialog' + sapphire.ui.dialog.dialogCount + ', \'\', false);'},
                false, true, true, 15, 'sapphire.ui.dialog.callbackConfirm( sapphireDialog' + sapphire.ui.dialog.dialogCount + ', \'\', null)');
            oDialog.dialogType = 'confirm';
            oDialog.yescallback = yesReturn;
            oDialog.nocallback = noReturn;
            newReportShowFlag = false;
        }
    }

    function yesReturn() {
        var url = "rc?command=viewreport&reporteventid=" + reportEventId;
        openNewReport(url, reportTarget);
        //window.open("rc?command=viewreport&reporteventid=" + reportEventId, reportTarget);
    }

    function noReturn() {
        openNewReport(reportUrl, reportTarget);
    }



    function onLoad() {
        if (sapphire.page.getTop === undefined) {
            sapphire.page.getTop = function() {
                return top;
            }
        }

        document.title = "<%=title%>";
        //(sapphire.page.data.mode == null ? "<%=mode%>" : sapphire.page.data.mode)
        dynamicmaint.init(<%=pagedata.toJSONString()%>);

        dynamicmaint.clearPreviousRset();
        if (!dynamicmaint.isMultiEdit() && "<%=activesdi%>" != "") {
            dynamicmaint.setActiveSDI("<%=activesdi%>");
        }

        dynamicmaint.updateMaintDivHeight();

        dynamicmaint.postClear = function () {
            try {
                <%=postClearFunc%>
            } catch (err) {
                sapphire.alert("Failed to run post-clear function");
            }
        };

        dynamicmaint.postLoad = function () {
            try {
                <%=postLoadFunc%>
            } catch (err) {
                sapphire.alert("Failed to run post-load function");
            }
        };

        <%
        if (layoutId.equals("GenericPopup") && pagedata.getPropertyListNotNull("window").getProperty("resizepopupwindow", "").equals("Y")) {
            out.println("window.resizeTo(" + pagedata.getPropertyListNotNull("window").getProperty("width", "") + "," +
                pagedata.getPropertyListNotNull("window").getProperty("height", "") + ");");
        }
        %>

        dynamicmaint.reload();
        if (dynamicmaint.isMultiEdit() && "<%=activesdi%>" != "") {
            dynamicmaint.setActiveSDI("<%=activesdi%>");
        }

        if (document.getElementById("__validationframe")) {
            document.getElementById("__validationframe").style.display = "none";
        }
    }

    function unLoad() {
        dynamicmaint.clearRset();
    }

    sapphire.events.attachEvent(window, "onload", onLoad);
    sapphire.events.attachEvent(window, sapphire.browser.id=='SA' ? 'onunload' : 'onbeforeunload', unLoad );

    //Fix for not asking from navigating away from webpage via toolbar or mountain-icon
    window.onbeforeunload = function() {
        if (getChangesMade()) {
            return top.discardChangesMadeMsg
        } else {
            return;
        }
    }

    <%=Maint.getValidationVariables(null, pageContext)%>
    
</script>

<form id="savedata" method="post" target="save_iframe" action="rc?command=file&file=WEB-DYM/pages/Save.jsp">
    <input name="sdcid" type="hidden" clearable="yes" value="<%=sdcid%>">
    <input name="esigreason" type="hidden" clearable="yes" value="">
    <input name="auditsignedflag" type="hidden" clearable="yes" value="">
    <input name="auditactivity" type="hidden" clearable="yes" value="">
    <input name="newitemcount" type="hidden" clearable="yes" value="">
    <input name="releaseonsave" type="hidden" clearable="yes" value="">
    <input name="applyworkitem" type="hidden" clearable="yes" value="">
    <input name="applytemplateworkitem" type="hidden" clearable="yes" value="">
    <input name="pageid" type="hidden" clearable="yes" value="">
    <input name="formdata" type="hidden" clearable="yes" value="">
</form>

<!--for save-->
<iframe id="save_iframe" name="save_iframe" style="width:500px;height:200px;display:none;resize:none;"></iframe>

<!--for showing LV combobox dropdown-->
<div style="position:absolute; display:none" id="dd_div" class="dropdowndiv" onkeydown="dd_divKeyPress()"
     onmouseover="this.onblur = null;" onmouseout="this.onblur = dd_divBlur;"></div>

<!--for running actions-->
<iframe id="action_iframe" name="action_iframe" style="width:500px;height:200px;display:none;resize:none;"></iframe>

<!--LV's clipboard - must be present for cut/paste-->
<textarea style="display:none;width:0px;height:0px;resize:none;" id="clipboard"></textarea>

<!--for looking up new SDIs-->
<input id="sdiselection" type="hidden" onchange="dynamicmaint.loadSDIs();">

<form id='submitdata' method='post'>
    <input id="__formid" name="__formid" type="hidden" clearable="no" value="submitdata">

    <!-- for esig processing -->
    <input name="sdcid" type="hidden" clearable="yes" value="<%=sdcid%>">
    <input name="esigpage" type="hidden" clearable="yes">
    <input name="auditreasonreftype" type="hidden" clearable="yes">
    <input name="reasonpromptoption" type="hidden" clearable="yes">
    <input name="message" type="hidden" clearable="yes">
    <input name="operation" type="hidden" clearable="yes">
    <input name="callback" type="hidden" clearable="yes">
    <input name="setesigreasoncallback" type="hidden" clearable="yes">

    <!-- for action processing -->
    <input name="action_sdcid" type="hidden" clearable="yes" value="<%=sdcid%>">
    <input name="action_keyid1" type="hidden" clearable="yes" value="">
    <input name="action_keyid2" type="hidden" clearable="yes" value="">
    <input name="action_keyid3" type="hidden" clearable="yes" value="">
    <input name="message" type="hidden" clearable="yes" value="">
    <input name="actionbuttonid" type="hidden" clearable="yes" value="">
    <input name="actionbuttonconfig" type="hidden" clearable="yes" value="">

    <!-- for standard buttons -->
    <input name="keyid1" type="hidden" clearable="yes" value="">
    <input name="keyid2" type="hidden" clearable="yes" value="">
    <input name="keyid3" type="hidden" clearable="yes" value="">
    <input name="mode" type="hidden" clearable="yes" value="">

</form>


<!-- audit page form - for some reason "submitdata" is not used -->
<form id='frmSubmit' method='post'>
    <input name="sdcid" type="hidden" clearable="yes" value="<%=sdcid%>">
    <input name="keyid1" type="hidden" clearable="yes" value="">
    <input name="keyid2" type="hidden" clearable="yes" value="">
    <input name="keyid3" type="hidden" clearable="yes" value="">
</form>

<form id='sdiedit' style="margin:0;border:0;position:absolute;height:100%;width:100%;top:0;left:0;display:block;overflow:hidden;">
    <%  //support for hiding the advancedtoolbar
        if ( !pageinfo.isTaskPage() ) {
    %>
    <table border="0" cellspacing="0" cellpadding="0" width="100%">
        <!----- BUTTON SECTION ----->
        <tr class="pagebuttonsection" height="22">
            <td colspan="2">
                <table border="0" cellpadding="0" cellspacing="0" height=100% width="100%">
                    <tr>
                        <td colspan="2" align="left" valign="top">
                            <!--wrapper table-->
                            <table border=0 width=100% height=100% cellpadding="0" cellspacing="0">
                                <tr>
                                    <td valign=top>
                                        <!----- ADVANCEDTOOLBAR BUTTONS ----->
                                            <%-- To render as Operations change the c:set value to operation --%>
                                        <c:if test="${not empty advancedtoolbar}">
                                            <c:set target="${advancedtoolbar}" property="rendermode" value="button"/>
                                            <sapphire:element elementid="advancedtoolbar" type="advancedtoolbar"/>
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
    <%
        }
    %>
    <%
        out.println(html);

    %>

    <%= HttpUtil.getShortcutKeyHTML( rc ) %>

    <!-- invisible input field is needed because of IE feature from HTML 2.0 -specification:
    "When there is only one single-line text input field in a form,
    the user agent should accept Enter in that field as a request to submit the form -->
    <input type="text" style="display:none">

</form>

</sapphire:pagecontent>

</sapphire:page>


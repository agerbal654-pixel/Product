<%@ page import="java.util.Enumeration,
                 sapphire.xml.PropertyList"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<%@ page import="com.labvantage.opal.elements.advancedtoolbar.ExecuteActionButton"%>

<c:forEach items="${pagedata}" var="item">
    <c:out value="${item}<br/>" escapeXml="false" />
</c:forEach>   <br/><br/>
<sapphire:page layout="${layout.objectname}">
<sapphire:pagecontent name="pagedoc">

<%--
    /**
     *  Description:
     *      custompagewrapper page type is used to wrap the custom pages so
     *  that they can be used within the the ELIMS frame work and have the
     *  look and feel of ELIMS. Layout and toolbars are managed by this page.
     *  The url given in the includeurl property of the page is included
     *  in the iframe.
     *
     *  Pagetype based on this page:
     *      CustomPageWrapper
     *
     *  Elements used:
     *      advancedtoolbar
     *
    * 	@author Sarvesh Gowda
    *	@version
    * 		$Author: dsoares $
    * 		$Source: /extra/CVS/profserv/DanoneWorld/web/PSO/WEB-SPLIMS/pagetypes/custompage/custompage.jsp,v $
    * 		$Revision: 1.1.1.1 $
    * 		$Date: 2021/07/30 07:15:03 $
    * 		$State: Exp $
    * 		$Id: custompage.jsp,v 1.1.1.1 2021/07/30 07:15:03 dsoares Exp $
     */
--%>
<%! static final String LABVANTAGE_CVS_ID = "$Revision: 1.1.1.1 $"; %>
</sapphire:pagecontent>
<%
    String title = "";
    String includedurl="";
    PropertyList pagedata = pageinfo.getPropertyList("pagedata");
%>
<sapphire:pagecontent name="pagetitle">
<%
    title = pageinfo.getPropertyList("pagedata").getProperty("title");
    includedurl = pageinfo.getPropertyList("pagedata").getProperty("includedurl");
    title = com.labvantage.opal.util.EvaluateExpression.evaluate(title, "custompage", pageContext);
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
    <script language="JavaScript" src="WEB-SPLIMS/pagetypes/custompage/scripts/custompage.js"></script>
    <table border="0" cellspacing="0" cellpadding="0" width="100%" height="100%">
    <div id="pagebuttonsection">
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
 		</div>
    <tr>
        <td>
           <sapphire:pagecontent layout="false" name="maint" file="<%=includedurl%>" iframeborder="0" iframe="true" iframewidth="100%" iframeheight="100%"/>
        </td>
    </tr>
    </table>

    <form name="submitdata" method="post" id="submitdata" target="maint_iframe"
        action="rc?command=<%=pagedata.getProperty("command")%>&<%=pagedata.getProperty("command")%>=<%=pagedata.getProperty("page")%>&_iframename=maint" >
       <input name="sdcid" type="hidden" clearable="no" value="<%=pagedata.getProperty("sdcid")%>">
        <input name="keyid1" type="hidden" clearable="yes" value='<%=pagedata.getProperty("keyid1")%>'>
        <input name="keyid2" type="hidden" clearable="yes" value='<%=pagedata.getProperty("keyid2")%>'>
        <input name="keyid3" type="hidden" clearable="yes" value='<%=pagedata.getProperty("keyid3")%>'>
        <input name="nexturl" type="hidden" clearable="yes" value=''/>
        <input name="actionbuttonid" type="hidden" clearable="yes" value="" />
        
        <input type=hidden name="advancedtoolbarid" clearable="yes" value="" />
            <!-- start esig/coc related fields -->
      <input name="esigpage" type="hidden"  clearable="yes" />
        <input name="auditreasonreftype" type="hidden"  clearable="yes" />
        <input name="reasonpromptoption" type="hidden"  clearable="yes" />
        <input name="message" type="hidden"  clearable="yes" />
       <input name="operation" type="hidden"  clearable="yes" />
        <input name="callback" type="hidden"  clearable="yes" />
        <input name="setesigreasoncallback" type="hidden"  clearable="yes" />
        <input name="keysfromlookup" type="hidden" clearable="yes" value="" />
        <!-- end esig/coc related fields -->

        <!-- start fields that need to be passed into actions -->
       <input name="action_sdcid" type="hidden" clearable="no" value="<%=pagedata.getProperty("sdcid")%>">
        <input name="action_keyid1" type="hidden" clearable="no" value='<%=pagedata.getProperty("keyid1")%>'>
        <input name="action_keyid2" type="hidden" clearable="no" value='<%=pagedata.getProperty("keyid2")%>'>
        <input name="action_keyid3" type="hidden" clearable="no" value='<%=pagedata.getProperty("keyid3")%>'>
        <input name="action_currentuser" type="hidden" clearable="no" value="<%=pageinfo.getProperty("sysuserid")%>" />
   
 
    <%
        Enumeration parameterNames = request.getParameterNames();
        String parameterName = null;
        String parameterValue = null;
        while (parameterNames.hasMoreElements()) {
            parameterName = (String) parameterNames.nextElement();
            parameterValue = request.getParameter(parameterName);
            if(!parameterName.equalsIgnoreCase("page") ){
            if(!parameterName.equalsIgnoreCase("command")){
            if(!parameterName.equalsIgnoreCase("sdcid")){
            if(!parameterName.equalsIgnoreCase("keyid1")){
            if(!parameterName.equalsIgnoreCase("keyid2")){  
            if(!parameterName.equalsIgnoreCase("keyid3")){
            if(!parameterName.equalsIgnoreCase("actionbuttonid")){
            if(!parameterName.equalsIgnoreCase("nexturl")){
     
    %> <input type=hidden name="<%=parameterName%>" value="<%=parameterValue%>" />
    <%
  }}}}}}}}
        }
    %>
    </form>
    <%/*=com.labvantage.opal.util.OpalUtil.getActionButtonFormFields(pageinfo.getPropertyList("pagedata"),"submitdata")*/%>
    <script language="javascript">
        returnToListPage = "<c:out value="${pagedata.returntolistpage}" />";
        
						/**
						 *      get the page containing the serverside code to execute action buttons.
						 *  @public function getActionButtonPage
						 */
						function getActionButtonPage(){
						    return "rc?command=<%=pagedata.getProperty("command")%>&<%=pagedata.getProperty("command")%>=<%=pagedata.getProperty("page")%>&_iframename=maint";
						}

</script>
    <form name="frmSubmit" method="post" id="frmSubmit" action=""
    target="">
        <input name="sdcid" type="hidden" clearable="no" value="<%=pagedata.getProperty("sdcid")%>">
        <input name="keyid1" type="hidden" clearable="yes" value='<%=pagedata.getProperty("keyid1")%>'>
        <input name="keyid2" type="hidden" clearable="yes" value='<%=pagedata.getProperty("keyid2")%>'>
        <input name="keyid3" type="hidden" clearable="yes" value='<%=pagedata.getProperty("keyid3")%>'>
    </form>

<script>
  
function setPageLoadCompleted(){
    if (maint_iframe._pageLoaded == true){
        hideProcessingDiv();
    }
}
</script>

 
</sapphire:pagecontent>
</sapphire:page>

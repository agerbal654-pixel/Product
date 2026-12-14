<%@ page import="java.util.*" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ page import="sapphire.servlet.RequestContext" %>
<%@ page import="com.labvantage.opal.elements.advancedtoolbar.StandardButtonsUtil"%>
<%@ page import="java.io.BufferedReader"%>
<%@ page import="java.io.File"%>
<%@ page import="java.io.FileReader"%>
<%@ page import="java.io.IOException"%>
<%@ page import="java.io.PrintStream"%>
<%@ page import="java.io.FileOutputStream" %>
<%@ page import="sapphire.accessor.ConnectionProcessor" %>
<%@ page import="sapphire.accessor.QueryProcessor"%>
<%@ page import="sapphire.util.DataSet" %>
<%@ page import="java.sql.Timestamp" %>
<%@ page import="sapphire.util.StringUtil" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>


<sapphire:page layout="${layout.objectname}">
<sapphire:pagecontent name="content" >


<script language="JavaScript" src="<%="WEB-CORE/scripts/lookup.js"%>"></script>
<script language="JavaScript" src="<%="WEB-CORE/elements/scripts/lookup.js"%>"></script>

<%-- Expandable Tab (initially collapsed) --%>


<SCRIPT>




</SCRIPT>

<table border="0" cellpadding="0" cellspacing="0" width="100%" >
		<tr class="pagebuttonsection" height="5" >
			<!------------------------- BUTTONS ------------------------>
				<td align="left" valign="top">
				    <table border=0 cellspacing=0 cellpadding=0 height=100%>
					<tr>
					    <td id=titlespan class=layout_pagetitle width="15%">
						    <!--title set using javascript later on -->
					    </td>
					    <td valign=top align=MIDDLE width="55%">
					       <table><tr><td>
							<c:if test="${not empty advancedtoolbar}">
							    <c:set target="${advancedtoolbar}" property="rendermode" value="button"/>
							    <sapphire:element elementid="advancedtoolbar" type="advancedtoolbar" />

							</c:if>
					       </td></tr></table>
					     </td>
					</tr>
				     </table>
				</td>
				<td width="5%">&nbsp</td>
		</tr>
</table>
<!--<table  width="25%" cellpadding=0 cellspacing=0 border=0>
                  <tr>
                            <td class=\"layout_pageshadow\" style= "overflow: auto"></td>
                        </tr>
                        <tr>
                           <td align="left" valign="top" style= "overflow: auto">
                                <div id=contentdiv style=" overflow:auto;">
                                <IFRAME SRC='rc?command=page&page=test&reportid=ReportFred2&reportversionid=1' BORDER='0' NAME="params"  >Your browser does not support iframes!</iframe>

                                </div>
                            </td>
                        </tr>
                    </table><body>-->



<!--
<IFRAME SRC='rc?command=page&page=test&reportid=ReportFred2&reportversionid=1' WIDTH='35%' HEIGHT='100%' scrolling="yes" NAME="params" id="params" >Your browser does not support iframes!</iframe>

<div style="width=25%;HEIGHT=100%; overflow:auto;style=display:block">
<IFRAME SRC='rc?command=page&page=test&reportid=ReportFred2&reportversionid=1' WIDTH='100%' HEIGHT='100%' frameborder=1 marginwidth="0" marginheight="0"  scrolling="yes" NAME="params" id="params" >Your browser does not support iframes!</iframe>
</div>
  <IFRAME  SRC='rc?command=viewreport&reportid=ReportFred2&reportversionid=1'  WIDTH='65%' HEIGHT='100%' NAME="reports" id="reports"></IFRAME>


<div id="pagebody" style="overflow:auto;width:100%;height:100%;" >
            <table border="0" cellspacing="0" cellpadding="0" width="100%" height="100%">
                <tr>
                    <td valign="top" align="left">
                            <iframe id="content_iframe" name="content_iframe" src="rc?command=page&page=iRunJaspReport&reportid=ReportFR&reportversionid=1&_iframename=content&__crc=crc_1268669718217" frameborder="0" width="35%" height="100%" >Your browser does not support iframes!</iframe>
                    </td>
					<td valign="top" align="left">
							<iframe id="content_iframe" name="content_iframe" src="rc?command=page&page=iRunJaspReport&reportid=ReportFR&reportversionid=1&_iframename=content&__crc=crc_1268669718217" frameborder="0" width="65%" height="100%" >Your browser does not support iframes!</iframe>
                    </td>
                </tr>
            </table>
        </div>-->
<%

PropertyList pagedata = pageinfo.getPropertyList("pagedata");
String uploadfile = pagedata.getProperty("uploadfile");
String eventid = pagedata.getProperty("keyid1");
out.println("<IFRAME SRC='rc?command=file&file=WEB-BAMBOO/pages/Telesurveillance/itelesurveillance_left.jsp&uploadfile="+uploadfile+"&keyid1="+eventid+"' width='40%' HEIGHT='95%' BORDER='1' NAME=\"params\" SCROLLING=\"YES\" ></IFRAME>");
out.println("<IFRAME SRC='' width='60%' HEIGHT='95%' BORDER='1' NAME=\"tabvalue\" SCROLLING=\"YES\" ></IFRAME>");
%>

</sapphire:pagecontent>
</sapphire:page>
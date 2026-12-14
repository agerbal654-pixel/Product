<%@ page import="java.util.*,
                 sapphire.xml.PropertyList,
                 sapphire.servlet.RequestContext,
                 com.labvantage.opal.elements.advancedtoolbar.StandardButtonsUtil" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>


<sapphire:page layout="${layout.objectname}">
<sapphire:pagecontent name="content" >


<script language="JavaScript" src="<%="WEB-CORE/scripts/lookup.js"%>"></script>
<script language="JavaScript" src="<%="WEB-CORE/elements/scripts/lookup.js"%>"></script>

<%-- Expandable Tab (initially collapsed) --%>




<SCRIPT>
function iFrameHeight() {
var h = 0;
if ( !document.all ) {
	h = document.params.getElementById('params').contentDocument.width;
	document.getElementById('divtest').style.width = (h + 110) + 'px';
	alert(h);
	//alert(document.getElementById('params').style.overflow);
	//document.getElementById('params').style.overflow='auto';
} else if( document.all ) {

	h = document.frames('params').document.body.scrollWidth;
	alert(h);
	//alert(document.frames('params').document.body.clientWidth);
	//h=document.frames('params').document.body.clientWidth;
	//document.all.params.style.width = (h + 70) + 'px';
	document.all.params.scrollIntoView(true);
	alert(h);
	//alert(document.all.params.style.overflow);
	//document.all.params.style.overflow = 'auto';

	}
}

function iFrameHeight2() {
var h = 0;
if ( !document.all ) {
	h = document.getElementById('reports').contentDocument.width;
	document.getElementById('reports').style.width = (h + 110) + 'px';
} else if( document.all ) {
	h = document.frames('reports').document.body.scrollWidth;
	document.all.reports.style.width = (h + 70) + 'px';
}
}

//window.attachEvent("onload", calcWidth);

</SCRIPT>
<table border="0" cellpadding="0" cellspacing="0" width="100%">
			<tr class="pagebuttonsection" height="5">
			<!------------------------- BUTTONS ------------------------>
				<td align="left" valign="top">
				    <table border=0 cellspacing=0 cellpadding=5 height=100%>
					<tr>
					    <td id=titlespan class=layout_pagetitle width="15%">
						    <!--title set using javascript later on -->
					    </td>
					    <td valign=top width="55%">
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

PropertyList pagedata = pageinfo.getPropertyList( "pagedata" );
String reportid = pagedata.getProperty("reportid");
String reportversionid = pagedata.getProperty("reportversionid");
String width= pagedata.getProperty("width");
String height= pagedata.getProperty("height");

out.println("<IFRAME  SRC='rc?command=file&file=WEB-BAMBOO/pages/RunReport/irunjaspreport.jsp&reportid=" + reportid + "&reportversionid="+reportversionid+"'  BORDER='1'   scrolling=\"yes\" NAME=\"params\" id=\"params\" width=\"30%\" height=\"95%\" ></IFRAME>");
//out.println("<IFRAME SRC='rc?command=file&file=WEB_BAMBOO/pages/ReportSelect/irunjaspreport.jsp&reportid=" + reportid + "&reportversionid="+reportversionid+"' width='25%' HEIGHT='100%' BORDER='0' NAME=\"params\" SCROLLING=YES ></IFRAME>");
//out.println("<IFRAME  SRC='rc?command=page&page=iRunJaspReport&reportid=" + reportid + "&reportversionid="+reportversionid+"&width="+width+"&height="+height+"'  BORDER='1' frameborder=1 marginwidth=\"0\" marginheight=\"0\"  scrolling=\"yes\" NAME=\"params\" id=\"params\" width=\"30%\" height=\"100%\" ></IFRAME>");
//out.println("<IFRAME WIDTH='75%' HEIGHT='100%' SRC='NAME=\"reports\" id=\"reports\"></IFRAME>");
out.println("<IFRAME width=\"70%\" height=\"95%\"  SRC=''  NAME=\"reports\" id=\"reports\"></IFRAME>");
//out.println("</div>");
//out.println("<IFRAME SRC='rc?command=file&file=WEB_BAMBOO/pages/ReportSelect/irunjaspreport.jsp&reportid=" + reportid + "&reportversionid="+reportversionid+"' width='25%' HEIGHT='100%' BORDER='0' NAME=\"params\" SCROLLING=YES ></IFRAME>");
//out.println("<IFRAME SRC='rc?command=viewreport&reportid="+reportid+"&reportversionid="+reportversionid+"' WIDTH='75%' HEIGHT='100%' NAME=\"reports\" id=\"reports\">></IFRAME>");
//out.println("<IFRAME SRC='rc?command=viewreport&reportid=SampleDetail&keyid1=S-100308-00001' WIDTH='65%' HEIGHT='100%' NAME=\"reports\"></IFRAME>");
//out.println("<IFRAME WIDTH='75%' HEIGHT='100%' NAME=\"reports\" id=\"reports\"></IFRAME>");
%>

</sapphire:pagecontent>
</sapphire:page>
<%@ page language="java"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<%@ page import="java.util.*,sapphire.xml.PropertyList,sapphire.xml.PropertyListCollection"%>
<%@ page import="sapphire.accessor.QueryProcessor,sapphire.accessor.TranslationProcessor"%>
<%@ page import="sapphire.util.DataSet"%>
<sapphire:page layout="${layout.objectname}">
<sapphire:pagecontent name="content">

<c:forEach items="${pagedata.includes}" var="include">
    <c:if test="${empty include.position or include.position == 'Head'}">
        <script language="JavaScript" src="<c:out value="${include.url}"/>"></script>
    </c:if>
</c:forEach>


<script language="JavaScript" src="WEB-SPL/scripts/getSelectedColumnValue.js"></script>

<!-- MG -->
<%
    String sKeyID1          = pageinfo.getProperty( "keyid1" );
    String sQueryID         = pageinfo.getProperty( "queryid" );
    String sTarget          = pageinfo.getProperty( "target" );
    String sHoldertypeID    = pageinfo.getProperty( "holdertypeid" );
    
    String server = application.getInitParameter( "nameserverlist" );
    String connectionid = pageinfo.getConnectionId();
		QueryProcessor query = new QueryProcessor( server, connectionid );
		TranslationProcessor trans = new TranslationProcessor(pageContext );
		PropertyListCollection parameters=pageinfo.getPropertyList("pagedata").getCollection("transferinfo");
		for (int i=0;i<parameters.size();i++){
    		String reftype=parameters.getPropertyList(i).getProperty("reftype");
    		if(reftype.compareTo("")!=0){
    			DataSet ds = query.getRefTypeDataSet(reftype);
    			PropertyListCollection refvaluelist= new PropertyListCollection();
    			for (int j=0;j<ds.getRowCount();j++)
    			{
    				PropertyList value=new PropertyList();
    				value.put("value",ds.getString(j,"refvalueid"));
    				refvaluelist.add(value);
    			}
    			parameters.getPropertyList(i).setProperty("list",refvaluelist);
    		}
    }
    pageContext.setAttribute("pagedata",pageinfo.getPropertyList("pagedata"));
		
		

		
		PropertyList source = pageinfo.getPropertyList("pagedata").getPropertyList("source");
		PropertyList target = pageinfo.getPropertyList("pagedata").getPropertyList("target");
		PropertyList navigation = pageinfo.getPropertyList("pagedata").getPropertyList("navigation");
		
		
    String sSourceURL       = source.getPropertyList("plate").getProperty("url");
    String sUseListPage     = source.getProperty("islist");
    String sSourceListURL   = source.getPropertyList("list").getProperty("url");
    String sTargetURL       = target.getProperty( "url" );
    String sPlateListURL    = "";// pageinfo.getPropertyList( "pagedata" ).getProperty( "plate_list_url" );
    String sDefaultHolder   = target.getProperty( "holdertypeid" );
    String sDefaultDialog   = target.getProperty( "defaultdialog" );
    String sNewAfterSave    = target.getProperty( "newwhensave" );
    String queryid= source.getPropertyList("list").getPropertyList("query").getProperty("queryid");
    if (sQueryID!=null && sQueryID.compareTo("")!=0)
    {
    	queryid=sQueryID;
    }  
    
    
    String sScrolling       = "yes";
    String sSourceTitle     = "Source Plate:";
    String sSourceInfo      = "<table class='info' width='90%'><tr><td>" +
                              "<div id='sourceinfo' name='sorceinfo'>&nbsp;</div></td></tr></table>";
    String sSelectMethod    = "<input type='radio' name='selectmethod' value='singlewell' checked accesskey='S' " +
                              "onClick='clickSelectMethod()'><label><u>S</u>ingle Well</label>" +
                              "<input type='radio' name='selectmethod' value='cornertocorner' accesskey='C' " +
                              "onClick='clickSelectMethod()'><label><u>C</u>orner to Corner</label>";
    String sBlockDisabled   = "";




    String sDisabledText    = ""; // used to diable buttons if using page as task

    boolean lUseList        = false;  // use page as list source page
    boolean lNewAfterSave   = false;  // will create a new plate after save if yes

    // Below uses the default if specified:
    if (sDefaultHolder.length() > 0 && sHoldertypeID.length() == 0){
        sHoldertypeID = sDefaultHolder;
    }

    if (sUseListPage.equalsIgnoreCase("Y") &&
        sSourceListURL != ""){
            lUseList       = true;
            sSourceURL = sSourceListURL;
            sScrolling     = "yes";
            sSourceTitle   = trans.translate("Source List")+":";
            sSourceInfo    = "<div id='sourceinfo'>&nbsp;</div>";
            sSelectMethod  = "<input type='radio' checked disabled><label>"+trans.translate("<u>L</u>ist Page")+"</label>";
            sBlockDisabled = "disabled";
  	}
  	else
  	{
  					lUseList       = false;
            sScrolling     = "yes";
            sSourceTitle   = trans.translate("Source Plate")+":";
            sSourceInfo    = "<div id='sourceinfo'>&nbsp;</div>";
            sSelectMethod  = "<input type='radio' checked disabled><label>"+trans.translate("<u>P</u>late Page")+"</label>";
            sBlockDisabled = "disabled";  		
  	}

    if (sNewAfterSave.equalsIgnoreCase("Y")){
        lNewAfterSave = true;
    }
%>
<link rel="STYLESHEET" type="text/css" href="WEB-SHIVA/pagetypes/platetransfer/stylesheets/style.css" media="screen"></link>
<script language="JavaScript" src="WEB-SHIVA/pagetypes/platetransfer/scripts/adhoctransfer.js"></script>
<script language="JavaScript">
var dToDay     = new Date();
var sTheDate   = dToDay.getSeconds() + "" + dToDay.getMinutes() + "" + dToDay.getHours() + dToDay.getDate() + "" +
  (dToDay.getMonth() + 1) + "" + dToDay.getYear();
var sCancelURL = "<c:out value="${pagedata.navigation.cancel.url}" escapeXml="false"/>";
var sDoneURL   = "<c:out value="${pagedata.navigation.next.url}" escapeXml="false"/>";

sPlateListURL    = "<%=sPlateListURL%>";
lUseListAsSource = <%=lUseList%>;   // set global variable

lNewAfterSave    = <%=lNewAfterSave%>; // set global var

document.onkeypress = doKeyPress;


</script>

</br>

<!-- MG -->

<style type="text/css">

#transfertvolume{
	background-color:silver;

}
</style>
<div id="oContainer" style="text-align:center">

    <%-- FORM TO SELF SUBMIT DATA TO SOURCE IFRAME: --%>
    <form name="frmSourceTask" id="frmSourceTask" target="sourceiframe" method="post" action="<%=sSourceURL%>">
        <input type="hidden" name="keyid1" value="<%=sKeyID1%>">
        <input type="hidden" name="queryid" value="<%=queryid%>">
    <c:set  var="paramidx" value="0" />
    <c:forEach var="parameter" items="${pagedata.source.list.query.param}" >  
    	<c:set  var="paramidx" value="${paramidx+1}" />
    	<c:set  var="paramid" value="param${paramidx}" />
			<c:choose>
					<c:when test="${empty param[paramid]}"> 
						<input type="hidden" name="<c:out value="${paramid}"/>" value="<c:out value="${parameter.value}"/>">
					</c:when>
					<c:otherwise>
						<input type="hidden" name="<c:out value="${paramid}"/>" value="<c:out value="${param[paramid]}"/>">
					</c:otherwise> 
			</c:choose>
		</c:forEach>
    </form>
    <%--  -------------------------------------   --%>

    <form id="itemform" name="itemform" method="post">
        <input type="hidden" name="sourceplateid" id="sourceplateid" value="<%=sKeyID1%>">
        <input type="hidden" name="targetplateid" id="targetplateid" value="<%=sTarget%>">
        <input type="hidden" name="holdertypeid"  id="holdertypeid"  value="<%=sHoldertypeID%>">
        <!-- Main Table That Holds All Frames -->
        <table id="tbMain" class="ptMain" cellspacing="0" cellpadding="0" WIDTH="98%" height="96%">
        <tr height="28">
            <td colspan="2" width="100%">
                    <table class="ptSub" cellspacing="0" width="100%" height="100%">
                    <tr height="28">
                        <td align="left" width="70%">
                            <table border="0" cellspacing="0" cellpadding="0" width="100%">
	                               	<c:forEach var="entry" items="${pagedata.transferinfo}">
														    		<c:if test="${entry.mode!='hidden'}">
														    				<td width="<c:out value="${entry.width}" default="200"/>" >
														    					<c:out value="${entry.text}"/> :
														    					<c:choose >
														    						<c:when test="${entry.mode=='text'}">
																							<input type="text" id="<c:out value="${entry.id}"/>" 
																							name="<c:out value="${entry.id}"/>"  
																							value="<c:out value="${entry.defaultvalue}"/>" 
																							maxlength="<c:out value="${entry.length}"/>"
																							size="<c:out value="${entry.length*1.3}"/>">	
																						</c:when>
																						<c:when test="${entry.mode=='readonly'}">
																							<input type="text" id="<c:out value="${entry.id}"/>" 
																							name="<c:out value="${entry.id}"/>"  
																							value="<c:out value="${entry.defaultvalue}"/>" readonly >	
																						</c:when>
																						<c:when test="${entry.mode=='dropdowncombo'}">
																							<select id="<c:out value="${entry.id}"/>" 
																							name="<c:out value="${entry.id}"/>" />	
																							<c:forEach var="list" items="${entry.list}">
																								<option value="<c:out value="${list.value}"/>"
																									<c:if test="${list.value==entry.defaultvalue}">
																										selected
																									</c:if>
																									>
																									<c:out value="${list.value}"/>
																								</option>
																							</c:forEach>
																							</select>
																						</c:when>
																						<c:when test="${entry.mode=='lookup'}">
																							<input type="text" id="<c:out value="${entry.id}"/>" 
																							name="<c:out value="${entry.id}"/>"  
																							value="<c:out value="${entry.defaultvalue}"/>"
																							maxlength="<c:out value="${entry.length}"/>"
																							size="<c:out value="${entry.length*1.3}"/>">
																							<a href="/Lookup" onClick="lookupfield('<c:out value="${entry.id}"/>'
																							,'<c:out value="${entry.lookup}"/>');return false" tabindex="0">	
																							<img alt="Lookup" border="0" src="WEB-CORE/elements/images/lookup.gif"></a>
																						</c:when>
																					</c:choose>
																				</td>
																			</c:if>
																		</c:forEach>
                                 
                                    <td width="*">
                                        &nbsp;
                                    </td>
                                </tr>
                            </table>

                        </td>
                        <td align="right">
                            <!--<input type="button" class="button" name="btUndo" id="undo" value="Undo" disabled="true" onClick="targetiframe.undoTransfer();">-->
                            <c:if test="${pagedata.navigation.next.show!='N'}">
                            <input type="button" class="button" name="btAllDone"  value="<c:out value="${pagedata.navigation.next.text}" />" onClick="doDone()">
                          	</c:if>
                            <c:if test="${pagedata.navigation.cancel.show!='N'}">
                            <input type="button" class="button" name="btCancel" value="<c:out value="${pagedata.navigation.cancel.text}" />" onClick="doCancel()">
                        		</c:if>
                        </td>
                    </tr>
                </table>
                <!-- End of first sub table that holds top forms -->

            </td>
        </tr>
        <tr height="28">
            <td width="50%">

                <!-- Sub Table That Holds second row of Top Forms -->
                <table class="ptSub" border="0" cellspacing="0" cellpadding="1" width="100%">
                    <tr height="28">
                        <td width="100">
                            <b>&nbsp;<%=trans.translate("Select Method")+":"%></b>
                        </td>
                        <td>
                            <%=sSelectMethod%>
                        </td>
                    </tr>
                </table>
                <!-- End of second sub table that holds second row of top forms -->

            </td>
            <td width="50%">

                <!-- Sub Table That Holds third row of Top Forms -->
                <table class="ptSubTarget" border="0" cellspacing="0" cellpadding="1" width="100%">
                    <tr height="28">
                        <td><b>&nbsp;<%=trans.translate("Transfer Style")+" :"%> </b>
                            <input type="radio" name="transferstyle" value="horizontal" 
                            <c:if test="${pagedata.target.tranfermode.horizontal=='disabled'}"> 
                            	disabled
                          	</c:if>	
                          	<c:if test="${pagedata.target.tranfermode.defaultselected=='horizontal'}"> 
                            	checked
                          	</c:if>	
                            	 accesskey="H"
                            onClick="clickTransferStyle()"><label><%=trans.translate("<u>H</u>orizontal")%></label>
                            <input type="radio" name="transferstyle" value="vertical" accesskey="V"
                             <c:if test="${pagedata.target.tranfermode.vertical=='disabled'}"> 
                            	disabled
                          	</c:if>	
                          	<c:if test="${pagedata.target.tranfermode.defaultselected=='vertical'}"> 
                            	checked
                          	</c:if>
                            onClick="clickTransferStyle()"><label><%=trans.translate("<u>V</u>ertical")%></label>
                            
                        </td>
                    </tr>
                </table>
                <!-- End of third sub table that holds third row of top forms -->

            </td>
        </tr>
        <tr height="28">
            <td>

                <!-- Sub Table That shows first iframes header details -->
                <table class="ptSub" border="0" cellspacing="0" width="100%" height="100%">
                    <tr height="28">
                        <td width="100">
                            <b>&nbsp;<%=sSourceTitle%></b>
                        </td>
                        <td width="*">
                             <%=sSourceInfo%>
                        </td>
                    </tr>
                </table>
                <!-- end of Sub Table That shows first iframes header details -->

            </td>
            <td>

                <!-- Sub Table That shows second iframes header details -->
                <table class="ptSubTarget" border="0" cellspacing="0" width="100%">
                    <tr height="28">
                        <td width="100">
                            <b>&nbsp;<%=trans.translate("Target Plate")+":"%></b>
                        </td>
                        <td width="*">
                            <!-- Table used for source info: -->
                            <table class="info" width="90%">
                                <tr>
                                    <td>
                                        <div id='targetinfo' name='targetinfo'>&nbsp;</div>
                                    </td>
                               </tr>
                            </table>
                        </td>
                    </tr>
                </table>
                <!-- end of Sub Table That shows first iframes header details -->

            </td>
        </tr>
        <tr height="100%">
            <td>

                <iframe id="sourceiframe" name="sourceiframe" frameborder="0" scrolling="<%=sScrolling%>" src=""
                width="100%" height="100%" ></iframe>
                <%-- SELF SUBMIT FORM TO SEND LARGE DATA ACCROSS --%>
                <script>
                    frmSourceTask.submit();
                </script>
                <%-- ------------------------------------------- --%>

            </td>
            <td>
                <!-- Table to hold right iframes -->
                <table class="ptTarget" border="0" cellspacing="0" cellpadding="0" width="100%" height="100%">
                <tr height="335">
                    <td>
                        <iframe id="targetiframe" name="targetiframe" frameborder="0" scrolling="yes"
                        src="<%=sTargetURL%>&holdertypeid=<%=sHoldertypeID%>&keyid1=<%=sTarget%>&defaultdialog=<%=sDefaultDialog%>&disabled=<%=sDisabledText%>"
                        width="100%" height="100%"></iframe>
                    </td>
                 </tr>
                 <tr height="100%">
                    <td>
                        <table  border="0" cellspacing="0" cellpadding="0" width="100%" height="100%">
                        <tr height="28">
                            <td>
                                        <div id="platecount"><b><%=trans.translate("Target Plate Log")%>:</b>&nbsp;
                                        <%--<span id="oRowsRetrieved">0 row</span> retrieved--%></div>
                            </td>
                        </tr>
                        <tr>
                            <td>
                               <iframe id="logiframe" name="logiframe" frameborder="0" scrolling="yes"
                        src="rc?command=file&file=WEB-SHIVA/pagetypes/platetransfer/log.jsp"
                        width="100%" height="100%"></iframe>
                            </td>
                        </tr>
                        </table>
                    </td>
                </tr>
                </table>
                <!-- end of Table to hold right iframes -->

            </td>
        </tr>
        </table>
        <!-- end ofMain Table That Holds All Frames -->

    </form>

</div>
<script language="JavaScript">
	var sTransferStyle='';
	function clickTransferStyle(){
    if (event.srcElement.checked){
        sTransferStyle = event.srcElement.value;
    }
	}
	var plateList=new Array;
	function addPlate(plateid)
	{ 
		for(var p=0;p<plateList.length;p++)
		{
			if (plateList[p]==plateid)
			{
				return;
			}
		}
		plateList.push(plateid);
	}
</script>
	<c:if test="${pagedata.target.tranfermode.defaultselected=='horizontal'}"> 
   <script language="JavaScript">sTransferStyle='horizontal';</script>
  </c:if>
  <c:if test="${pagedata.target.tranfermode.defaultselected=='vertical'}"> 
   <script language="JavaScript">sTransferStyle='vertical';</script>
  </c:if>
<c:forEach items="${pagedata.includes}" var="include">
    <c:if test="${include.position == 'Foot'}">
        <script language="JavaScript" src="<c:out value="${include.url}"/>"></script>
    </c:if>
</c:forEach>

</sapphire:pagecontent>
</sapphire:page>

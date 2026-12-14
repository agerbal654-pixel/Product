<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<%@ page import="java.io.PrintWriter,
                 sapphire.xml.PropertyList,
                 sapphire.xml.PropertyListCollection"%>

<%@ page import="java.io.*,
java.net.*"%>

<div id="tab">
<!-- START ACTION BUTTONS  -->
<%=com.labvantage.opal.elements.advancedtoolbar.ExecuteActionButton.execute(pageContext)%>
<!-- END ACTION BUTTONS  -->
</div >
<table style="margin:10px">
<c:if test="${not empty pagedata.plateid && pagedata.plateid !='(null)'}">
	<tr>
		<td>
			<sapphire:tab id="plate" expanded="true" bodywidth="600"  text="Plate" >
		<table class="scrollgrid_top_Table">
		<tr height="28"><td class="gridmaint_fieldtitle" id="mainttr_td0"><b>Plate ID</b></td>
		<td class="gridmaint_fieldtitle" id="mainttr_td0"><b>Danone ID</b></td>
		<td class="gridmaint_fieldtitle" id="mainttr_td0"><b>Delete</b></td>
		</tr>
					<sapphire:sdiform id="plate">
					<sapphire:sdi primarylock="false" datalock="false" request="primary" sdcid="Plate" keyid1="${pagedata.plateid}"  nullvalue="&nbsp;">
										<sapphire:sdirow data="primary">
							<tr id="maintbl_r<%=sdiinfo.getRowId( "primary" )%>" height="28">
									<td nowrap class="gridmaint_field" >
															<sapphire:sdivalue columnid="s_plateid"/></td>
									<td nowrap class="gridmaint_field" >
									<sapphire:sdivalue columnid="u_danoneid" nullvalue="&nbsp;"/></td>
										<td nowrap class="gridmaint_field" >
										<% if (sdiinfo.getValue( "primary" ,"u_status").compareTo("Deleted")!=0){%>
							<select name="pr<%=sdiinfo.getRowId( "primary" )%>_deleted" id="pr<%=sdiinfo.getRowId( "primary" )%>_deleted" maxlength="20"
 					onchange="sdiSetRowUpdate(event)" onfocus="" >
 					<option value=""></option>
 					<option value="Yes" >Yes</option>
 					<option value="No"selected>No</option>
 					</select>
 					<%} else{ %>
 						&nbsp;Deleted
 						<input type=hidden name="pr<%=sdiinfo.getRowId( "primary" )%>_deleted" id="pr<%=sdiinfo.getRowId( "primary" )%>_deleted" value="No">
 					<%} %>
										</td>

							</tr>
							</sapphire:sdirow>
			</sapphire:sdi>
			</sapphire:sdiform>
			</table>
			</sapphire:tab>
</c:if>
<c:if test="${not empty pagedata.racktubeid && pagedata.racktubeid !='(null)'}">
	<tr>
		<td>
			<sapphire:tab id="rack" expanded="true" bodywidth="600"  text="RackTube" >
		<table class="scrollgrid_top_Table">
		<tr height="28"><td class="gridmaint_fieldtitle" id="mainttr_td0"><b>RackTube ID</b></td>
		<td class="gridmaint_fieldtitle" id="mainttr_td0"><b>Danone ID</b></td>
		<td class="gridmaint_fieldtitle" id="mainttr_td0"><b>Delete</b></td>
		</tr>
					<sapphire:sdiform id="racktube">
					<sapphire:sdi primarylock="false" datalock="false" request="primary" sdcid="RackTube" keyid1="${pagedata.racktubeid}"  nullvalue="&nbsp;">
							<sapphire:sdirow data="primary">
							<tr id="maintbl_r<%=sdiinfo.getRowId( "primary" )%>" height="28">
									<td nowrap class="gridmaint_field" >
									<sapphire:sdivalue columnid="s_racktubeid"/></td>
										<td nowrap class="gridmaint_field" >
									<sapphire:sdivalue columnid="u_danoneid" nullvalue="&nbsp;"/></td>
										<td nowrap class="gridmaint_field" >
										<% if (sdiinfo.getValue( "primary" ,"u_status").compareTo("Deleted")!=0){%>
							<select name="pr<%=sdiinfo.getRowId( "primary" )%>_deleted" id="pr<%=sdiinfo.getRowId( "primary" )%>_deleted" maxlength="20"
 					onchange="sdiSetRowUpdate(event)" onfocus="" >
 					<option value=""></option>
 					<option value="Yes" >Yes</option>
 					<option value="No"selected>No</option>
 					</select>
 					<%} else{ %>
 					<input type=hidden name="pr<%=sdiinfo.getRowId( "primary" )%>_deleted" id="pr<%=sdiinfo.getRowId( "primary" )%>_deleted" value="No">
 						&nbsp;Deleted
 					<%} %>
										</td>

							</tr>
							</sapphire:sdirow>
			</sapphire:sdi>
			</sapphire:sdiform>
			</table>
			</sapphire:tab>
</c:if>
</table>

<script>
    function setPageLoadCompleted(){
         _pageLoaded = true;
         parent.hideProcessingDiv();
    }

    window.attachEvent("onload", setPageLoadCompleted);

</script>
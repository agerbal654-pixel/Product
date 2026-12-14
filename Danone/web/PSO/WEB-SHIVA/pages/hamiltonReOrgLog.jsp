<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<%@ page import="java.io.PrintWriter,
                 sapphire.xml.PropertyList,
                 sapphire.xml.PropertyListCollection"%>

<%@ page import="java.io.*,
java.net.*"%>
<script language="JavaScript" type="text/javascript"
        src="WEB-OPAL/pagetypes/list/scripts/maintenance_list_content.js"></script>
<div id="tab">
<!-- START ACTION BUTTONS  -->
<%=com.labvantage.opal.elements.advancedtoolbar.ExecuteActionButton.execute(pageContext)%>
<!-- END ACTION BUTTONS  -->
</div >
<table style="margin:10px">
<c:if test="${not empty pagedata.plateid}">
	<tr>
		<td>
			<sapphire:tab id="plate" expanded="true" bodywidth="600"  text="Plate" >
					<table class="list_table" cellspacing="0">
					<tr class="list_tablehead">
						<td>Plate ID</td>
					</tr>
					<sapphire:sdi sdcid="Plate" keyid1="${pagedata.plateid}" nullvalue="&nbsp;">
					<sapphire:sdirow>
					<tr class="list_tablerow">
						<td class="list_tablebodycell" ><sapphire:sdivalue columnid="s_plateid"/></td>
					</tr>
					</sapphire:sdirow>
				</sapphire:sdi> 
				</table>
			</sapphire:tab>
		</td>
	</tr>
</c:if>

<c:if test="${not empty pagedata.rackid}">
<tr>
<td>
<sapphire:tab id="rack" expanded="true" bodywidth="600"  text="Rack" >
		<table class="list_table" cellspacing="0">
		<tr class="list_tablehead">
			<td>Rack ID</td>
		</tr>
	<sapphire:sdi sdcid="Rack" keyid1="${pagedata.rackid}" nullvalue="&nbsp;">
		<sapphire:sdirow>
		<tr class="list_tablerow">
			<td class="list_tablebodycell" ><sapphire:sdivalue columnid="s_rackid"/></td>
		</tr>
		</sapphire:sdirow>
</sapphire:sdi> 
	</table>
</sapphire:tab>
</td>
</tr>
</c:if>
</table>
<script>

 		if (document.getElementById("logpath")!=null){
	 		var tab = document.getElementById("tab_import__expanded");
	 		var table = tab.getElementsByTagName("table")[0];	
	 		var tbody=document.createElement("tbody"); 
	 		var tr = document.createElement("tr");
	 		var boldtd = document.createElement("b");
	 		var logpath2 = document.createElement("input");
	 		var button = document.createElement("input");
	 		tr.setAttribute("height","8");
	 		var tdfieldtitle = document.createElement("td");
	 		tdfieldtitle.className="maintform_fieldtitle";
	 		var tdfield = document.createElement("td");	
	 		tdfield.className="maintform_field";
	 		tdfield.setAttribute("colspan","3");
	 		table.appendChild(tbody);
	 		tbody.appendChild(tr); 
	 		tr.appendChild(tdfieldtitle);
	 		boldtd.appendChild(document.createTextNode("Fichier log :"));
	 		tdfieldtitle.appendChild(boldtd);
	 		tr.appendChild(tdfield);
	 		logpath2.id="logpath2";
	 		logpath2.type="text";
	 		logpath2.readonly=true;
	 		logpath2.value=document.getElementById("logpath").value;
	 		logpath2.size="60";
	 		tdfield.appendChild(document.createTextNode(document.getElementById("logpath").value +"    "));
	 		button.id="logbutton";
	 		button.value="Journal";
	 		button.type="button";
	 		button.attachEvent("onclick",read);
	 		tdfield.appendChild(button);
 		}

	
	
		function read(){
					win = window.open("", "Journal", 'width=800,height=600') ;
					win.document.write("<HTML>");
					win.document.write("<HEAD>");		
					win.document.write("<meta http-equiv=\"Content-Type\" content=\"text/html; charset=iso-8859-1\">");
					win.document.write("<TITLE>Journal Importation puncher</TITLE>");
					win.document.write("</HEAD>");
					win.document.write("<FRAMESET>");
					win.document.write("<FRAME id='journal' src='"+document.getElementById("logpath").value+"'>");
					win.document.write("</FRAMESET>");
					win.document.write("</HTML>");
					win.document.write("");
			}
			

	
    function setPageLoadCompleted(){
         _pageLoaded = true;
         parent.hideProcessingDiv();
    }

    window.attachEvent("onload", setPageLoadCompleted);

</script>
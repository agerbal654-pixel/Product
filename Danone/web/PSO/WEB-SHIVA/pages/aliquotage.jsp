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
	<tr>
		<td>
<sapphire:tab id="import" expanded="true" bodywidth="600"  text="Copie Number" >
	<table class="maintform_table" cellpadding="3" cellspacing="0" style="margin:10px">
<tr height="8">
<td class="maintform_fieldtitle"><b>Copies : </b></td>
<td class="maintform_field" colspan="3"><input type="text" id="copie" name="copie" size="10" ></td>
</tr>
</table>
</sapphire:tab>
</td>
</tr>
</table>
<script>	
    function setPageLoadCompleted(){
         _pageLoaded = true;
         parent.hideProcessingDiv();
    }

    window.attachEvent("onload", setPageLoadCompleted);

</script>
<%@ page import="java.util.*,
                 sapphire.xml.PropertyList,
                 sapphire.servlet.RequestContext,
                 com.labvantage.opal.elements.advancedtoolbar.StandardButtonsUtil" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<%-- <sapphire:page layout="${layout.objectname}"> --%>
<sapphire:page layout="/WEB-CORE/layouts/standard/blank.jsp">
<%-- <sapphire:pagecontent name="content" iframe="true" iframewidth="${pagedata.width}px" iframeheight="${pagedata.height}px" >--%>
<sapphire:pagecontent name="content"  >
<%
  PropertyList pagedata = (PropertyList) sapphire.util.JstlUtil.evaluateExpression("${pagedata}", pageContext);
  String reportid = pageinfo.getProperty("reportid");
  String reportversionid = pageinfo.getProperty("reportversionid");
  String width= pageinfo.getProperty("width");
  String height= pageinfo.getProperty("height");
%>
<script language="JavaScript" src="<%="WEB-CORE/scripts/lookup.js"%>"></script>
<script language="JavaScript" src="<%="WEB-CORE/elements/scripts/lookup.js"%>"></script>
<%-- Expandable Tab (initially collapsed) --%>

<SCRIPT><!--


 function supprime() {
 if (sel.selectedIndex>=0){
 	for (var n=sel.selectedIndex;n<sel.length-1;n++){
 		sel[n].text=sel[n+1].text;
 	}
 	sel.length--;
 	sel2.length--;
 }
}
function addParameters(listmulti_id,selectedids){
  //alert("function addParameters()");
  var params=selectedids.split('%3B');
  for(var i=0;i<params.length;i++){
  	document.getElementById(listmulti_id).options.length++;
  	document.getElementById(listmulti_id).options[document.getElementById(listmulti_id).options.length-1].value = params[i];
  	document.getElementById(listmulti_id).options[document.getElementById(listmulti_id).options.length-1].text = params[i];
  	document.getElementById(listmulti_id).options[document.getElementById(listmulti_id).options.length-1].selected = true;
  }

}

function removeParameters(listmulti_id) {
   var sel = document.getElementById(listmulti_id);
   var paramdeleted=false;

   for (var i=0; i<sel.options.length; i++) {
   	 var opt = sel.options[i];
     if (opt.selected) {
       paramdeleted=true;
       sel.removeChild(opt);
       i--;
     }
   }
   if(!paramdeleted){
   		alert(top.selectItemsMsg);
   }

}


function isInputFieldInForm( form, fieldName ) {
	var retValue = false;
	if( typeof( form ) != 'undefined'
			&& typeof( fieldName ) != 'undefined'
			/*&& fieldName.trim() != '' */) {
		try {
			if( eval( 'form.' + fieldName ) )  {
				retValue = true;
			}
		} catch( err ) {
			retValue = false;
		}
	}
	return retValue;
}

function addField (form, fieldType, fieldName, fieldValue, fieldId, addnew ) {
	/**Begin: Defaults begin here  **/
	if( typeof( addnew ) == 'undefined' ) {
		addnew = false;
	}
	if( typeof( fieldId ) == 'undefined' ) {
		fieldId = fieldName;
	}
	/**End: Defaults end here  **/
	if (document.getElementById) {
		// Browser is IE.
		var isFldInFrm = isInputFieldInForm( form, fieldName );
		if( !isFldInFrm ) {
			// Field doesn't exist. Then add the field.
			addnew = true;
		}
		if( addnew ) {
			var input = document.createElement('INPUT');
			input.type = fieldType;
			input.name = fieldName;
			input.value = fieldValue;
			input.id = fieldId;
			form.appendChild(input);
    	}
		else {
			eval( "form." + fieldName + ".value = '" + fieldValue + "'; ");
		}
	}
}

//return option selected
function getSelections(select){
  var options = select.options,sOptions = [], opt, k=0;
  while(opt = options[k++])
    if(opt.selected)
      sOptions[sOptions.length] = opt;
  return sOptions;
}


function getParameters(){

   var nbparams=parseInt(document.getElementById('nbparam').value);
   var connectionid=document.getElementById('sapphireconnectionid').value;
   var reportid=document.getElementById('reportid').value;
   var reportversionid=document.getElementById('reportversionid').value;
   var fileformat=document.getElementById("fileformat").value;
   if(fileformat==''){
   		fileformat='PDF';
   }
   var tabvalue=new Array();
   var tabparamreport=new Array();
   var tabparamrequired=new Array();
   var flagMandatoryOK=true;
   var flagNumberOK=true;
   var paramtype="";

   for(var i=0;i<nbparams;i++){
   		paramtype=document.getElementById('reportparamtype'+i).value;
   		tabparamreport[i]=document.getElementById('reportparam'+i).value;
   		tabparamrequired[i]=document.getElementById('reportparamrequired'+i).value;

   		if(paramtype=='multiplelist'){
   			var valuetmp="";
			var multiplelistSelection = document.getElementById(i);
  			var selectedmultiplelist = getSelections(multiplelistSelection);
  			for(var k=0;k<selectedmultiplelist.length;k++){
				if(k==0) valuetmp=selectedmultiplelist[k].value;
				else valuetmp= valuetmp+"','"+selectedmultiplelist[k].value;
  			}
  			tabvalue[i]=valuetmp;
   		}
   		else{
   			tabvalue[i]=document.getElementById(i).value;
   		}
   		if(paramtype=='number'&&tabvalue[i]!=''){
   			if(isNaN(tabvalue[i])){
   				document.getElementById(i).style.backgroundColor = "#FF9900";
   				flagNumberOK=false;
   			}
   			else{
   				if(tabparamrequired[i]=='Y') document.getElementById(i).style.backgroundColor = "#FFFFCC";
   				else document.getElementById(i).style.backgroundColor = "white";
   			}
   		}
   		if(tabparamrequired[i]=='Y'&&tabvalue[i]==''){
			document.getElementById(i).style.backgroundColor =  "#FF9900";
			flagMandatoryOK=false;
   		}
   		if(tabparamrequired[i]=='Y'&&tabvalue[i]!=''&& paramtype!='number'){
   			document.getElementById(i).style.backgroundColor = "#FFFFCC";
   		}
   }
   if(!flagMandatoryOK){
   		alert(top.allInputsNotSuppliedMsg);
   		return false;
   }
   if(!flagNumberOK){
   		alert(top.invalidInputMsg+": "+top.numberNotFound);
   		return false;
   }
   var submitdata =document.getElementById("submitdata");

   var urlreport='rc?command=viewreport&reportid='+reportid+'&reportversionid='+reportversionid+'&mode=submitarg&displaytype='+fileformat;


   for(var i=0;i<tabvalue.length;i++){
			//urlreport=urlreport+'&'+tabparamreport[i]+'='+tabvalue[i];

			if( typeof(eval('submitdata.'+tabparamreport[i])) == 'undefined'){
            	addField (submitdata, "hidden",tabparamreport[i] , tabvalue[i] ,tabparamreport[i]);

   			}
   			else{
            	eval('submitdata.'+tabparamreport[i]).value =  tabvalue[i];

   			}

   }
   //ajout du connection id
   if( typeof(eval('submitdata.sapphireconnectionid')) == 'undefined'){
           addField (submitdata, "hidden",'sapphireconnectionid', connectionid ,'sapphireconnectionid');

   	}
   	else{
           submitdata.sapphireconnectionid.value =  connectionid;

   	}

	submitdata.action=urlreport;
    submitdata.submit();

}


//pagebuttonsection
//pagebuttonsection
//trTemplateSelectorHeader
//"layout_popupmenu"
//search_titlebar_back
--></SCRIPT>

<!-- <body class=search_titlebar_back>-->
<form id="submitdata" name="submitdata" method="post" target="reports"
   action="">
       <input type="hidden" name="keyid1" value="">
       <input type="hidden" name="queryid" value="">
       <input type="hidden" id="displaytype" name="displaytype" value="">
</form>

<form id="submitdata2" name="submitdata" method="post" target="reports"
   action="">
       <input type="hidden" name="keyid1" value="">
       <input type="hidden" name="queryid" value="">
</form>

<FORM NAME="reportform">

<sapphire:actionblock>
  <sapphire:action name="GetJaspReportParams" actionid="GetJaspReportParams">
  <sapphire:actionsetproperty propertyid="reportid" value="${pagedata.reportid}"/>
  <sapphire:actionsetproperty propertyid="reportversionid" value="${pagedata.reportversionid}"/>
</sapphire:action>

<sapphire:actionblocksuccess>

  <sapphire:actiongetproperty name="GetJaspReportParams" propertyid="htmlcode"/>
</sapphire:actionblocksuccess>

<sapphire:actionblockfailure>
  <font Color=Red><b>Operation Failure ! Please contact your administrateur</b>
</sapphire:actionblockfailure>

</sapphire:actionblock>
<table border=0 width="50%">
<tr>
  <td width="50%" align="middle" >
  <sapphire:button tip="View Report ${pagedata.reportid}" highlight="true" appearance="Standard" img="WEB-CORE/images/gif/CheckIn.gif" text="View Report" action="getParameters()"    />
  </td>

</tr>
</table>

</FORM>

<!--<div style="width=65%;overflow:auto;">
<IFRAME   SRC='' WIDTH='100%' HEIGHT='100%' NAME="reports" id="reports"></IFRAME>
</div>-->
</sapphire:pagecontent>

</sapphire:page>
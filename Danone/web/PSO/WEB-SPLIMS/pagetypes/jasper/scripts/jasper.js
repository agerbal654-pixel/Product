var newlookup;
var visible=false;
function getPdfReport()
{
document.jasperSubmit.action="WEB-SPLIMS/pagetypes/jasper/jasper_create.jsp";
document.jasperSubmit.type.value='pdf';
document.jasperSubmit.command.value='report';	
document.jasperSubmit.submit();
}
function savePdfReport()
{
document.jasperSubmit.action="WEB-SPLIMS/pagetypes/jasper/jasper_create.jsp";
document.jasperSubmit.type.value='pdf';
document.jasperSubmit.command.value='save';	
document.jasperSubmit.submit();
}
function getHtmlReport()
{
document.jasperSubmit.action="WEB-SPLIMS/pagetypes/jasper/jasper_create.jsp";
document.jasperSubmit.type.value='html';
document.jasperSubmit.command.value='report';	
document.jasperSubmit.submit();
}
function saveHtmlReport()
{
document.jasperSubmit.action="WEB-SPLIMS/pagetypes/jasper/jasper_create.jsp";
document.jasperSubmit.type.value='html';
document.jasperSubmit.command.value='save';	
document.jasperSubmit.submit();
}
function getXlsReport()
{
document.jasperSubmit.action="WEB-SPLIMS/pagetypes/jasper/jasper_create.jsp";	
document.jasperSubmit.type.value='xls';
document.jasperSubmit.command.value='report';	
document.jasperSubmit.submit();
}
function saveXlsReport()
{
document.jasperSubmit.action="WEB-SPLIMS/pagetypes/jasper/jasper_create.jsp";	
document.jasperSubmit.type.value='xls';
document.jasperSubmit.command.value='save';	
document.jasperSubmit.submit();
}
function getJasperReport()
{
document.jasperSubmit.action="WEB-SPLIMS/pagetypes/jasper/jasper_content.jsp";	
document.jasperSubmit.type.value='jasper';
document.jasperSubmit.command.value='report';	
document.jasperSubmit.submit();	
}
function saveJasperReport()
{
document.jasperSubmit.action="WEB-SPLIMS/pagetypes/jasper/jasper_create.jsp";	
document.jasperSubmit.type.value='jasper';
document.jasperSubmit.command.value='save';	
document.jasperSubmit.submit();	
}
function refreshReport()
{
	if (document.jasperSubmit.type.value=='jasper')
	{
		document.jasperSubmit.action="WEB-SPLIMS/pagetypes/jasper/jasper_content.jsp";	
		document.jasperSubmit.type.value='jasper';
		document.jasperSubmit.command.value='report';	
		document.jasperSubmit.submit();	
	}
else
	{
		document.jasperSubmit.action="WEB-SPLIMS/pagetypes/jasper/jasper_create.jsp";	
		document.jasperSubmit.submit();	
	}
}


function showParameter(show)
{
	if (!show)
		document.getElementById('jasperSubmit').style.display ='none';
	else
		document.getElementById('jasperSubmit').style.display ='block';
}
function showhideParameter()
{
	if (visible)
	{
		document.getElementById('jasperSubmit').style.display ='none';
		visible=false;
	}
	else
	{
		document.getElementById('jasperSubmit').style.display ='block';
		visible=true;
	}
}

function lookupfield( fieldid, pageid ) {
	var left = ( window.screen.availWidth / 2 ) - 100;
	var top = ( window.screen.availHeight / 2 ) - 100;
	if ( newlookup ) newlookup.close();
	var url = "rc?command=file&file=WEB-CORE/lookup/lookup.jsp";
	if ( pageid != undefined && pageid.length > 0 ) {
	    if ( pageid.indexOf( 'rc?' ) >= 0 ) url = pageid;
		else url = "rc?command=page&page=" + pageid;
	}
	newlookup = window.open( url + "&fieldid=" + fieldid, "", "resizable=yes,height=400,width=600,left=" + left + ",top=" + top );
}

function lookupdate( fieldid) {
	var left = ( window.screen.availWidth / 2 ) - 250;
	var top = ( window.screen.availHeight / 2 ) - 170;
	if ( newlookup ) newlookup.close();
	newlookup = window.open( "rc?command=file&file=WEB-CORE/lookup/calendar.jsp&fieldid=" + fieldid, "", "height=170,width=250,left=" + left + ",top=" + top );
}
function closeAndRefreshPopup() {
    if (!_pageLoaded) return false;
    if ( window.opener != undefined ) {
        if(confirmChangesMade()) {
            //window.opener.refreshList(maint_iframe.__rsetlist);
            window.opener.refreshList();
            window.close();
        } else {
            return;
        }
    }
}

function cancelPopup(){
    if (!_pageLoaded) return false;
    if ( window.opener != undefined ) {
        if (confirmChangesMade()){
            closePopupWindow();
        }else {
            return;
        }
    }
}

function cancelAndReturnToList(nextPage){
    if (!_pageLoaded) return false;
        if (nextPage != undefined && nextPage != "" ){
            location.href = nextPage;
        } else if( returnToListPage != undefined && returnToListPage != "" ) {
            location.href = returnToListPage;
        } else {
            //alert("Page not specified: cannot return to list page");
            top.showMessage(top.allInputsNotSuppliedMsg);
        }
}


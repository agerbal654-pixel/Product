document.write( "<div style=\"display:none\" id=\"validationDiv\"></div>" );

function onloadUpdateUserDefaultDepartment() {

  //document.getElementById( dueDateFieldId ).value = requestDate;
  //If you tried the previous line, you would have to add 7 days and 8 hours, then consider that the user's locale and timezone be properly formatted. This is too complex for JavaScript... it has to go server-side...
  //document.getElementById( dueDateFieldId ).className = 'ValidationFail';
  eval("var elt = document.getElementById('pr0_securitydepartment') ");
  if( elt == null )
  	return;
  //alert(elt.value);
  src = 'rc?command=file&file=WEB-BAMBOO/pages/updateUserDefaultDepartment.jsp';
  //The adventurous could also use AJAX here.
  document.getElementById( "validationDiv" ).innerHTML = "<iframe style=\"display:none\" id=\"validationFrame\" src=\"" + src + "\"></iframe>";

}

window.attachEvent("onload", onloadUpdateUserDefaultDepartment);
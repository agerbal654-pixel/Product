/*
 Author: dsoares
 Creation Date: 2010/10/20
 Description: this function is used to open a jsp to update the returntolist property.
 WebPages: EventDataEntry
*/

document.write( "<div style=\"display:none\" id=\"validationDiv\"></div>" );

function updateReturnToList(){

  try{
    //alert(sapphire.page.name);
    var returntourlsplims = document.getElementById('action_returntourlsplims');
    //alert(returntourlsplims);
    document.getElementById('returntolistpage').value = document.getElementById('action_returntourlsplims').value;
  }
  catch(err){
  }

}

window.attachEvent("onload", updateReturnToList);
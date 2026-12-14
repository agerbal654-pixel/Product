/**
 *	Projet SPLIMS
 *
 *	Description : Script in order to release and save results on a dataentry page
 *

 * 	@author Laurent TIPHINE
 *
 *
 */


 function released(flag){

  var elements = rightframe.getSelectedDataitemElements();

  if(elements.length>0){
  	  var elementStatus = new Array();
      for (var i = 0; i < elements.length; i++) {
        var index = elements[i].diindex;
          elementStatus[i] = rightframe.frmDataEntry("__di" + index + "_rs");
           if ( flag== "released" && rightframe.getChangesMadeDataItemStatus( elementStatus[i] ) ) {
				top.showMessage( top.modifiedDICannotBeReleasedMsg );
				return false;
			}
      }

      if(flag=='released'){
      	setReleaseFlag(true);
      }
      else if(flag=='unreleased'){
    	setReleaseFlag(false);
      }
      save();
  }
  else{
      top.showMessage(top.diSelectAtleastOneItemMsg);
  }


}

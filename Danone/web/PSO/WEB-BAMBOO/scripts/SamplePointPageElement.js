
/*

Projet Danone Bamboo

@author Laurent TIPHINE - SPLims

{
SamplePointPageElement () :$Date: 2021/07/30 07:15:00 $
This script is on the page elements Reference Elevation and Point Marks
This script checks if all the elements are closed before adding a new one}

{
SamplePointPageElement2 () :$Date: 2021/07/30 07:15:00 $
This script is on the Edit page of SamplePoint
This script checks if all the elements of the page elements are closed before adding a new one
and returns an error message when trying to save}
*/





function SamplePointPageElement(elementid) {
   eval( 'var a2array = a2_' + elementid );
   eval( 'var c1array = c1_' + elementid );

   if(a2array.length>=1) {

	var colId = -1;

	for (i =0;i<c1array.length;i++){
	   if (c1array[i][0] == 'enddate'){
	       colId = i;
            }
        }
        for (i=0; i<a2array.length; i++) {
             if (a2array[i][colId] == "") {
	          if (elementid == 'referenceelevation') {
                          top.showMessage(" All previous References Elevations linked to the Point must be closed ");
                          }
                  if (elementid == 'pointmark') {
                          top.showMessage(" All previous Points Marks linked to the Point must be closed ");
                          }
              }
       }
    }
    return true;
}


function SamplePointPageElement2(type){

if (type=='FA') {return true;}

if ((type=='SU') || (type=='MS')) {


       //check if mode !=Add
     if(document.maint_iframe.sdiedit.mode.value =='Add'){
           return true;
     }
     //check if not Grid mode
     var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;
     if(nbrows==1){
          if(checkEndDate('referenceelevation','References Elevations')==false){
              return false;
          }

          return true;
     }
     else

     {
          return true;
     }

}

if (type=='GW') {

       //check if mode !=Add
     if(document.maint_iframe.sdiedit.mode.value =='Add'){
           return true;
     }
     //check if not Grid mode
     var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;
     if(nbrows==1){
          if(checkEndDate('referenceelevation','References Elevations')==false){
              return false;
          }
          if(checkEndDate('pointmark','Points Marks')==false){
              return false;
          }

          return true;
     }
     else{
          return true;
     }

}
}


function checkEndDate(elementid,nameelement){

    var col_enddate=-1;
    var nb=0;

    //get Info on element page :referenceelevation
    var tab_a1 = eval('document.maint_iframe.a1_'+elementid);
    var tab_a2 = eval('document.maint_iframe.a2_'+elementid);
    var tab_c1 = eval('document.maint_iframe.c1_'+elementid);

    //search number of column where columnid = enddate
    for (var j =0;j<tab_c1.length;j++){
      if(tab_c1[j][0]=='enddate'){
        col_enddate =j;
      }
    }
    //if not exist columnid enddate
    if(col_enddate==-1){
       top.showMessage("Error : System can\'t find the column ID : enddate");
       return false;
    }

    //Count number of enddate empty
    for (var i = 0; i<tab_a2.length;i++){
      if( tab_a2[i][col_enddate] == ''){
        nb++;
       }
    }

    if(nb>1){
      top.showMessage(" All previous "+nameelement+" linked to the Point must be closed : Impossible to Save. ");
      return false;
    }

    return true;
}










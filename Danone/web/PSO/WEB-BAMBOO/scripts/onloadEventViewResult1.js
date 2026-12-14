



/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{
onloadEventViewResult1 : $Date: 2021/07/30 07:15:00 $
This script put the fields where data are entered in read only mode }


*/




window.attachEvent("onload", onloadEventViewResult1);

function onloadEventViewResult1() {


     //Getting the number of parameters
     var rows1 = parent.window.rightframe.document.getElementById('__di_rows').value;

     for (i=0; i<rows1; i++) {

               parent.window.rightframe.document.getElementById('di' + i + '_enteredtext').readOnly = true;

     }


}
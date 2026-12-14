


/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{
onloadsidebarEventMaint : $Date: 2021/07/30 07:15:00 $
this script pass into the fields samplepointid and equipment id the keyid1 of the equipment or the samplepoint linked to the Event }


*/



window.attachEvent("onload", onloadsidebarEventMaint);

function onloadsidebarEventMaint() {

  var nbrows=document.getElementById('__pr_rows').value;

  // Getting the parameters from the url
  var type = top.sapphire.page.request.data.cond2;
  var mode = top.sapphire.page.request.data.mode;
  var keyid1 = top.sapphire.page.request.data.cond1;
  var samplepointid = "";

  // This scripts execute only if the the mode is Add
  if (mode=='Edit'){
    return true
  }

  if (mode=='Add'){

    for(i=0; i<nbrows; i++){

      //If the page is associate with the trameline Equipment
      if (type == 'Equipment'){
        document.getElementById('pr'+i+'_instrumentid').value=keyid1;
        document.getElementById('pr'+i+'_instrumentid').fireEvent('onchange');
      }

      //If the page is associate with the trameline SamplePoint
      if (type == 'SamplePoint') {
        document.getElementById('pr'+i+'_samplepointid').value=keyid1;
        document.getElementById('pr'+i+'_samplepointid').fireEvent('onchange');
      }

    }

  }

}
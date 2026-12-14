




/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{
onloadEventMaint : $Date: 2021/07/30 07:15:00 $
}


*/


window.attachEvent("onload", onloadEventMaint);


function onloadEventMaint(){

  var nbrows = document.getElementById('__pr_rows').value;
  var mode = top.sapphire.page.request.data.mode;
  var keyid1 = "";
  var sdcid = top.sapphire.page.request.data.sdcid;

  if (sdcid == 'SamplePoint')
    keyid1 = top.sapphire.page.request.data.point;
  if (sdcid == 'Instrument')
    keyid1 = top.sapphire.page.request.data.equipment;

  if (mode=='Add'){
    if (sdcid == 'SamplePoint'){
      for(i=0; i<nbrows; i++) {
        if (document.getElementById('pr'+i+'_samplepointid').value == "") {
          document.getElementById('pr'+i+'_samplepointid').value=keyid1;
          document.getElementById('pr'+i+'_samplepointid').fireEvent('onchange');
        }
      }
    }
    if (sdcid == 'Instrument'){
      for(i=0; i<nbrows; i++) {
        if (document.getElementById('pr'+i+'_instrumentid').value == ""){
          document.getElementById('pr'+i+'_instrumentid').value=keyid1;
          document.getElementById('pr'+i+'_instrumentid').fireEvent('onchange');
        }
      }

    }

  }
  else {
    return true;
  }

}
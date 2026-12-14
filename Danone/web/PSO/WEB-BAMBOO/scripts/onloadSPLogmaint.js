

/*

Projet Danone Bamboo

@author Laurent TIPHINE - SPLims


{ Page : SPLogMaint
First part of the script :$Date: 2021/07/30 07:15:00 $
This script is on the page SPLogMaint and pass into the hidden field parentid
the keyid1 of the samplepoint }


*/


window.attachEvent("onload", onloadSPLogmaint);

function onloadSPLogmaint () {

  var samplepointid = top.sapphire.page.request.data.param1;
  var mode = top.sapphire.page.request.data.mode;

  if (mode == "Add") {
    document.getElementById('pr0_parentid').value=samplepointid;
    document.getElementById('pr0_parentid').fireEvent('onchange');
  }

}
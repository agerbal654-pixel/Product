

/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ onloadDocumentSidebarMaint() : $Date: 2021/07/30 07:15:00 $


*/


window.attachEvent("onload", onloadDocumentSidebarMaint)

function onloadDocumentSidebarMaint() {

  var sdcid = top.sapphire.page.request.data.param1;
  var Keyid1= top.sapphire.page.request.data.param2;
  var mode= top.sapphire.page.request.data.mode;

  if (mode == 'Edit'){
        return true;
  }

  if (mode == 'Add') {
    document.getElementById('pr0_u_sdcid').value= sdcid;
    document.getElementById('pr0_u_sdcid').fireEvent('onchange');
    document.getElementById('pr0_u_keyid1').value=  Keyid1;
    document.getElementById('pr0_u_keyid1').fireEvent('onchange');
  }

}
/*
 * Projet Danone Bamboo
 */


window.attachEvent("onload", onloadSPEquipment);

function onloadSPEquipment () {

  var samplepointid = top.sapphire.page.request.data.param1;
  var mode = top.sapphire.page.request.data.mode;
  var securitydept = top.sapphire.page.request.data.securitydept;

  if (document.submitdetail.waslastsavesuccessful.value=='yes'){
    return true
  }

  else{
    if(mode=='Add'){

      if(samplepointid != "" && typeof(top.sapphire.page.request.data.param1) != 'undefined' &&
          typeof(top.sapphire.page.request.data.securitydept) != 'undefined'  && securitydept != "") {
        document.getElementById('pr0_u_samplepointid').value=samplepointid;
        document.getElementById('pr0_u_samplepointid').fireEvent('onchange');
        document.getElementById('pr0_securitydepartment').value=securitydept;
        document.getElementById('pr0_securitydepartment').fireEvent('onchange');
      }
    }
  }

}
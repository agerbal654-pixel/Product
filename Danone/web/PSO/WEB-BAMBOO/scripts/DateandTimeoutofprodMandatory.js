/*
Projet Danone Hydre
@author Laurent TIPHINE - SPLims
initvalidationEvent() : $Date: 2021/07/30 07:15:00 $
This script make the field "Date & time out of prod" Mandatory when the value of the field "network intervention" is Yes}
initialvalidationEvent2() : &Date: 16/02/2010 $
This script is used in the case Onclick; }
*/

function DateandTimeoutofprodMandatory() {

  var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;
  var dateandtime=""
  var dateandtime2 = "";
  var eventid ="";

  for (j=0; j<nbrows ; j++) {

    dateandtime2 = eval("document.maint_iframe.sdiedit.pr"+ j+ "_outofprodt").value;

    eventid = eval("document.maint_iframe.sdiedit.pr"+ j + "_u_eventid").value;

    dateandtime = eval("document.maint_iframe.sdiedit.pr"+ j+ "_outofprodt")

    if ((dateandtime2 == "") && (dateandtime.className == 'mandatoryfield')) {

      top.showMessage('The mandatory field \"Date & time out of prod\" is not filled for the event ' + eventid)
      return false;
      break;

    }

  }

  return true;

}


window.attachEvent("onload", DateandTimeoutofprodMandatory2);

function DateandTimeoutofprodMandatory2() {

  try{
    var nbrows=document.getElementById('__pr_rows').value;
    var networkintervention = '';
    var dateandtime = "";
    var dateandtime2 = "";
    var eventid ="";
    var type = "";

    for (i=0; i<nbrows ; i++) {

      var networkvalue = ''
      type = document.getElementById('pr'+i+'_type').value;
      networkintervention  = document.getElementById('pr'+i+'_network_intervention_0');

      if ((type == 'DIS') || (type == 'INV') || (type == 'REH') || (type == 'MO')) {
        if (networkintervention.checked == true) {
          networkvalue = networkintervention.value
        }
        dateandtime = document.getElementById('pr'+i+'_outofprodt');

        if (networkvalue == 'Y') {
          validations['outofprodt'] = 'Mandatory';
          dateandtime.className = 'mandatoryfield';
        }
        else {
          validations['outofprodt'] = '';
          dateandtime.className = '';
        }

      }

    }

  }
  catch(e){}

}
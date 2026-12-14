/*
Projet Danone Hydre
@author Laurent TIPHINE - SPLims
onloadEventSampleLookup : $Date: 2021/07/30 07:15:00 $
This script get the value of the event in the url of the page and put it into the hidden field EventID}

*/

window.attachEvent("onload", onloadEventSampleLookup )

function onloadEventSampleLookup () {

var url = top.document.location.href;

  var tabURL = url.split("?");
  var tabParametres = tabURL[1].split("&");
  var keyids ="";

  for(var k = 0; k < tabParametres.length; k++){

    var tabParamValue = tabParametres[k].split("=");
    if(tabParamValue[0] == 'event'){
      keyid = tabParamValue[1];
	}
    if(tabParamValue[0] == 'mode'){
      mode = tabParamValue[1];
    }

  }

  if (document.getElementById('mode').value == "Add"){

    var oNoLines = document.getElementById('__pr_rows').value;

    for(i=0; i<oNoLines; i++){

      var oElementId = document.getElementById('pr' + i + '_u_eventid');
      oElementId.value=keyid;
      oElementId.fireEvent('onchange');

    }

  }

}
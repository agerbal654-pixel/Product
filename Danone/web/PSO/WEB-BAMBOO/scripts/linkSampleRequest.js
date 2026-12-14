


/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ Page : SampleLookup2
linkSampleRequest () :$Date: 2021/07/30 07:15:00 $
This makes an action field to link a sample to a request }

*/


function linkSampleRequest () {

var url = top.document.location.href;

var requestid = "";

var tabURL = url.split("?");

var tabParametres = tabURL[1].split("&");

for(var k = 0; k < tabParametres.length; k++){

                  var tabParamValue = tabParametres[k].split("=");

                  if(tabParamValue[0] == 'param1'){

                        requestid = tabParamValue[1];
                  }
            }


addField (document.getElementById('submitdata'), 'hidden', 'action_requestid', requestid, 'action_requestid');

return true;
}
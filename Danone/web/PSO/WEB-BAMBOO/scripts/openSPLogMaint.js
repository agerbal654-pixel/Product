
/*

Projet Danone Bamboo

@author Laurent TIPHINE - SPLims


{ Page : SPLogList
openSPLogMaint () :$Date: 2021/07/30 07:15:00 $
This script opens the page SPLogMaint and pass in the URL the keyid1 of the samplepoint }

{ Page : SPLogList
openSPLogMaint2 () :$Date: 2021/07/30 07:15:00 $
This script opens the page SPLogMaint from the button Edit on the SPLogList Page }
*/


function openSPLogMaint () {


var url = top.document.location.href;

var samplepointid="";

var tabURL = url.split("?");

var tabParametres = tabURL[1].split("&");

 for(var k = 0; k < tabParametres.length; k++){

                  var tabParamValue = tabParametres[k].split("=");

                  if(tabParamValue[0] == 'param1'){

                        samplepointid = tabParamValue[1];
                  }
            }

window.open('rc?command=page&page=SPLogMaint&mode=Add&param1='+samplepointid);

}


function openSPLogMaint2 (mode) {

var keyids=getSelectedIds();
if (keyids.length>0){
var regEx = new RegExp("%3B","g");
		keyids = keyids.replace(regEx,";");}


if (mode == 'Edit') {
			window.open('rc?command=page&page=SPLogMaint&mode=Edit&sdcid=Log&keyid1='+ keyids);

		}

if (mode == 'View') {
			window.open('rc?command=page&page=SPLogView&mode=View&sdcid=Log&keyid1=' + keyids);

		}

}


/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ Page : LogList
  Javascript: advancetoolbar_LogList.js
  $Date: 2021/07/30 07:15:00 $

}
*/



function AddLog () {

  var keyid1 = sapphire.page.request.data.param1;
  parent.navigateTo('rc?command=page&page=LogMaint&mode=Add&param1='+keyid1);

}


function EditLog () {

  var keyid1 = sapphire.page.request.data.param1;
  var keyids=getSelectedIds();

  if (keyids.length>0){
    var regEx = new RegExp("%3B","g");
	keyids = keyids.replace(regEx,";");}

  parent.navigateTo('rc?command=page&page=LogMaint&mode=Edit&param1='+keyid1+'&sdcid=Log&keyid1='+keyids);

}


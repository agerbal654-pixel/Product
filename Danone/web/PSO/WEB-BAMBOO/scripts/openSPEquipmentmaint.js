/*

Projet Danone Bamboo

@author Laurent TIPHINE - SPLims


{ Page : SPLogMaint
openSPLogMaint () :$Date: 2021/07/30 07:15:00 $
This script opens the page EququipmentMaint and pass in the URL the keyid1 of the samplepoint }


*/


function openSPEquipmentMaint () {

  var samplepointid = sapphire.page.request.data.param1;
  var securitydept = sapphire.page.request.data.param2;

  window.open('rc?command=page&page=EquipmentMaint2Add&mode=Add&param1='+samplepointid+'&param2='+securitydept);

}


function openSPEquipmentMaint2 () {

  var keyids=getSelectedIds();

  if (keyids.length>0){
    var regEx = new RegExp("%3B","g");
	keyids = keyids.replace(regEx,";")
  }

  window.open('rc?command=page&page=EquipmentMaint2&mode=Edit&sdcid=Instrument&keyid1='+ keyids);

}
/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ Page : EquipmentList
  Javascript: advancetoolbar_EquipmentList.js
  $Date: 2021/07/30 07:15:00 $

}
*/



function AddEquipment() {

  var samplepointid = top.sapphire.page.request.data.param1;
  var securitydept = sapphire.page.request.data.param2;

  //If the equipment is not associated with a SamplePoint
  if( samplepointid == 'undefined' )
    sapphire.page.navigate('rc?command=page&page=EquipmentMaint&mode=Add&sdcid=Instrument');
  //If the equipment is associated with a SamplePoint
  else
    sapphire.page.navigate('rc?command=page&page=EquipmentMaint&mode=Add&sdcid=Instrument&point='+samplepointid+'&securitydept='+securitydept);

}

function EditEquipment () {

  var samplepointid = sapphire.page.request.data.param1;
  var securitydept = sapphire.page.request.data.param2;

  //Getting the Id of the selected Equipment
  var keyids=getSelectedIds();
  if (keyids.length>0){
    var regEx = new RegExp("%3B","g");
	keyids = keyids.replace(regEx,";");
  }

  //If the equipment is not associated with a SamplePoint
  if (samplepointid == "")
    parent.navigateTo('rc?command=page&page=EquipmentMaint&mode=Edit&sdcid=Instrument&keyid1='+keyids);
  //If the equipment is associated with a SamplePoint
  else
    parent.navigateTo('rc?command=page&page=EquipmentMaint&mode=Edit&sdcid=Instrument&point='+samplepointid+'&securitydept='+securitydept+'&keyid1='+keyids);

}

function ViewEquipment(column){

  var samplepointid = sapphire.page.request.data.param1;
  var securitydept = sapphire.page.request.data.param2;

  //Getting the Id of the selected Equipment
  if (column == '') {
    var keyids=getSelectedIds();
    if (keyids.length>0){
      var regEx = new RegExp("%3B","g");
	  keyids = keyids.replace(regEx,";");
	}
  }

  else{
    keyids = column
  }

  //If the equipment is not associated with a SamplePoint
  if (samplepointid == "")
    parent.navigateTo('rc?command=page&page=EquipmentView&sdcid=Instrument&keyid1='+keyids);
  //If the equipment is associated with a SamplePoint
  else
    parent.navigateTo('rc?command=page&page=EquipmentView&sdcid=Instrument&point='+samplepointid+'&securitydept='+securitydept+'&keyid1='+keyids);

}
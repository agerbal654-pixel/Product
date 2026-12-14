

/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{
openEventEditMaint : $Date: 2021/07/30 07:15:00 $
This script opens the Edit page of Events from the page EventList}


*/

function openEventEditAfterCreateTemplate(keyids,equipmentid,samplepointid){

	if ((samplepointid.length==0) && (equipmentid.length == 0)) {
		parent.navigateTo('rc?command=page&page=EventMaint&mode=Edit&sdcid=Event&keyid1='+ keyids);
	}
	else if (samplepointid.length>0){
        parent.navigateTo('rc?command=page&page=EventMaint&mode=Edit&sdcid=Event&keyid1='+ keyids+'&point='+samplepointid);
    }
	else if (equipmentid.length>0){
        parent.navigateTo('rc?command=page&page=EventMaint&mode=Edit&sdcid=Event&keyid1='+ keyids+'&equipment='+equipmentid);
    }

}

function openEventEditMaint() {

  var samplepointid = "";
  var equipmentid = "";
  var type = sapphire.page.request.data.param2;

  if (type == 'SamplePoint')
    samplepointid = sapphire.page.request.data.param1;
  if (type == 'Equipment')
    equipmentid = sapphire.page.request.data.param1;

  var keyids=getSelectedIds();
  if (keyids.length>0){
    var regEx = new RegExp("%3B","g");
	keyids = keyids.replace(regEx,";");
  }
  if ((samplepointid == "") && (equipmentid == "")) {
    parent.navigateTo('rc?command=page&page=EventMaint&mode=Edit&sdcid=Event&keyid1='+ keyids);
  }
  else {
    if (type == 'SamplePoint'){
      parent.navigateTo('rc?command=page&page=EventMaint&mode=Edit&sdcid=Event&keyid1='+ keyids+'&point='+samplepointid);
    }
    if (type == 'Equipment'){
      parent.navigateTo('rc?command=page&page=EventMaint&mode=Edit&sdcid=Event&keyid1='+ keyids+'&equipment='+equipmentid);
    }
  }

}

function AddEvent() {

  var samplepointid = "";
  var equipmentid = "";
  var type = sapphire.page.request.data.type;

  if (type == 'SamplePoint')
    samplepointid = sapphire.page.request.data.param1;
  if (type == 'Equipment')
    equipmentid = sapphire.page.request.data.param1;

  if ((samplepointid == "") && (equipmentid == "")) {
            top.showMessage("Sample point ID or Equipment ID is unknown. Events must be added coming from the point menu or the equipment menu only");
            return false;
  }
  else {
      if (type == 'SamplePoint') {
             parent.navigateTo('rc?command=page&page=EventMaint&mode=Add&sdcid=SamplePoint&point='+ samplepointid);
      }
      if (type == 'Equipment') {
            parent.navigateTo('rc?command=page&page=EventMaint&mode=Add&sdcid=Instrument&equipment='+ equipmentid);
      }
  }
}



function initAddEventByTemplate() {

  var samplepointid = "";
  var equipmentid = "";
  var type = sapphire.page.request.data.type;

  if (type == 'SamplePoint')
    samplepointid = sapphire.page.request.data.param1;
  if (type == 'Equipment')
    equipmentid = sapphire.page.request.data.param1;

  if ((samplepointid == "") && (equipmentid == "")) {
            top.showMessage("Sample point ID or Equipment ID is unknown. Events must be added coming from the point menu or the equipment menu only");
            return false;
  }
  else {
  	  var FormId = 'submitdata';
      var Form = document.forms[FormId];
      if (type == 'SamplePoint') {
	      //Creation d'un champ cache qui permettra a l'action de recuperer le code eventfileid
    	  if ( typeof(Form.action_point) == 'undefined' ){
       		 addField (Form,'hidden','action_point',samplepointid,'action_point');
  	 	  }
      	  else{
	 	     Form.action_point.value = samplepointid;
          }
      }
      if (type == 'Equipment') {
      	  if ( typeof(Form.action_equipment) == 'undefined' ){
       		 addField (Form,'hidden','action_equipment',equipmentid,'action_equipment');
  	 	  }
      	  else{
	 	     Form.action_equipment.value = equipmentid;
          }
      }
  }
  return true;
}

function ViewEvent(column) {

  var samplepointid = "";
  var equipmentid = "";
  var type = sapphire.page.request.data.type;

  if (type == 'SamplePoint')
    samplepointid = sapphire.page.request.data.param1;
  if (type == 'Equipment')
    equipmentid = sapphire.page.request.data.param1;

  if(column == '') {
	 var keyids=getSelectedIds();
	 if (keyids.length>0){
		var regEx = new RegExp("%3B","g");
		keyids = keyids.replace(regEx,";");
	 }
  }
  else{
 	 keyids = column
  }
  if((samplepointid == "") && (equipmentid == "")) {
      parent.navigateTo('rc?command=page&page=EventView&sdcid=Event&keyid1='+ keyids);
  }
  else {
      if (type == 'SamplePoint') {
           parent.navigateTo('rc?command=page&page=EventView&sdcid=SamplePoint&point='+ samplepointid+'&keyid1=' +keyids);
      }
      if (type == 'Equipment') {
           parent.navigateTo('rc?command=page&page=EventView&sdcid=Instrument&equipment='+ equipmentid+'&keyid1=' +keyids);
      }
   }
}
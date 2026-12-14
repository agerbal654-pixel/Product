/*
Projet Danone Hydre
@author Laurent TIPHINE - SPLims
Page : EquipmentList
Javascript: advancetoolbar_GroupList.js
$Date: 2021/07/30 07:15:00 $
}
*/

function AddGroup() {

  var samplepointid = sapphire.page.request.data.param1;

  if (samplepointid == "")
    sapphire.page.list.add('rc?command=page&page=GroupMaint', '_top');
  else
    sapphire.page.list.add('rc?command=page&page=GroupMaint&param1=' + samplepointid, '_top');

}

function EditGroup() {

  var samplepointid = sapphire.page.request.data.param1;

  var keyids=getSelectedIds();
  if (keyids.length>0){
    var regEx = new RegExp("%3B","g");
	  keyids = keyids.replace(regEx,";");}

  //Opening new page
  if( samplepointid == "" )
    parent.navigateTo('rc?command=page&page=GroupMaint&mode=Edit&sdcid=Group&keyid1='+keyids);
  else
    parent.navigateTo('rc?command=page&page=GroupMaint&mode=Edit&param1='+samplepointid+'&sdcid=Group&keyid1='+keyids);

}

function ViewGroup(column) {

  var samplepointid = sapphire.page.request.data.param1;

  if (column == ''){
    var keyids=getSelectedIds();

	if( keyids.length>0 ){
	var regEx = new RegExp("%3B","g");
	  keyids = keyids.replace(regEx,";");
	}
  }
  else{
    keyids = column
  }

  //Opening new page

  if( samplepointid == "" )
    parent.navigateTo('rc?command=page&page=GroupView&sdcid=Group&keyid1='+keyids);
  else
    parent.navigateTo('rc?command=page&page=GroupView&param1='+samplepointid+'&sdcid=Group&keyid1='+keyids);

}
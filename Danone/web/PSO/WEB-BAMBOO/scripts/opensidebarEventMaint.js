/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{
opensidebarEventMaint : $Date: 2021/07/30 07:15:00 $
this script opens the maint page of events from the page EquipEventList or the page SPEventList }

{opensidebarEventMaint2 : $Date: 2021/07/30 07:15:00 $
this script opens the Edit page of events from the page EquipEventList or the page SPEventList}
*/


function opensidebarEventMaint() {

  var keyid = top.sapphire.page.request.data.param1;
  var type = top.sapphire.page.request.data.param1;

  //Opening new page
  window.open('rc?command=page&page=SidebarEventMaint&mode=Add&cond1='+keyid+'&cond2='+type);
}



function opensidebarEventMaint2 () {

  var keyids = getSelectedIds();
  if (keyids.length>0){
    var regEx = new RegExp("%3B","g");
    keyids = keyids.replace(regEx,";");
  }

  window.open('rc?command=page&page=SidebarEventMaint&mode=Edit&sdcid=Event&keyid1='+ keyids);

}
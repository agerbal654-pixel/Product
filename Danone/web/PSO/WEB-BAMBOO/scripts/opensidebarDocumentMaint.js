/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ opensidebarDocumentMaint() : $Date: 2021/07/30 07:15:00 $

This scripts opens DocumentMaint pages from link of the side bar

*/


function opensidebarDocumentMaint(mode) {

  var sdcid = top.sapphire.page.request.data.param1;
  var Keyid1 = top.sapphire.page.request.data.param2;
  var mode = top.sapphire.page.request.data.mode;

  if (mode == 'Add'){
    window.open('rc?command=page&page=SidebarDocumentMaint&mode=Add&param1=' + sdcid + '&param2=' + Keyid1);
  }

  if (mode == 'Edit'){
    var keyids = getSelectedIds();
    var regEx = new RegExp("%3B","g");
	keyids = keyids.replace(regEx,";")

    window.open('rc?command=page&page=SidebarDocumentMaint&mode=Edit&sdcid=' + sdcid + '&keyid1=' + keyids);

  }

}
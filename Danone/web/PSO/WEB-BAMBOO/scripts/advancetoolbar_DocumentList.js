

/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ Page : DocumentList
  Javascript: advancetoolbar_DocumentList.js
  $Date: 2021/07/30 07:15:00 $

}
*/



function AddDocument () {

  var sdcid = sapphire.page.request.data.param1;
  var keyid1 = sapphire.page.request.data.param2;

  //Opening new page
  if ((keyid1 == "" || keyid1 == "undefined" || keyid1==null ) || (sdcid == "" || sdcid == "undefined" || sdcid==null )) {
    parent.navigateTo('rc?command=page&page=DocumentMaint&mode=Add');}
  else{
    parent.navigateTo('rc?command=page&page=DocumentMaint2&mode=Add&param2='+keyid1+'&param1='+sdcid);
  }

}


function EditDocument () {

  var sdcid = sapphire.page.request.data.param1;
  var keyid1 = sapphire.page.request.data.param2;

  var keyids=getSelectedIds();

  if (keyids.length>0){
    var regEx = new RegExp("%3B","g");
	keyids = keyids.replace(regEx,";");}

  //Opening new page
  if ((keyid1 == "") || (sdcid == "")) {
    parent.navigateTo('rc?command=page&page=DocumentMaint&mode=Edit&keyid1='+keyids+'&sdcid=Document');}
  else {
    parent.navigateTo('rc?command=page&page=DocumentMaint2&mode=Edit&param2='+keyid1+'&param1='+sdcid+'&keyid1='+keyids+'&sdcid=Document');
  }

}

function ViewDocument (column) {

  var sdcid = sapphire.page.request.data.param1;
  var keyid1 = sapphire.page.request.data.param2;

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

  //Opening new page
  if ((keyid1 == "") || (sdcid == "")) {
    parent.navigateTo('rc?command=page&page=DocumentView&keyid1='+keyids+'&sdcid=Document');
  }
  else{
    parent.navigateTo('rc?command=page&page=DocumentView&param2='+keyid1+'&param1='+sdcid+'&keyid1='+keyids+'&sdcid=Document');
  }

}
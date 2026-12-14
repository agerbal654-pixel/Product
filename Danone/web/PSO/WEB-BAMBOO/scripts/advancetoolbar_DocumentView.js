/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ Page : DocumentView
  Javascript: advancetoolbar_DocumentView.js
  $Date: 2021/07/30 07:15:00 $

}
*/



function ReturnToDocumentList() {

  var sdcid = sapphire.page.request.data.param1;
  var keyid1 = sapphire.page.request.data.param2;

  //Opening new page

  if ((keyid1 == "") || (sdcid == "")) {
    parent.navigateTo('rc?command=page&page=DocumentList');
  }
  else {
    parent.navigateTo('rc?command=page&page=DocumentList&param2='+keyid1+'&param1='+sdcid+'&queryid=AllLinkDocuments');
  }

}
/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ Page : GroupMaint
  Javascript: advancetoolbar_GroupMaint.js
  $Date: 2021/07/30 07:15:00 $

}
*/


function ReturnToGroupList() {

  var samplepointid = sapphire.page.request.data.param1;

  if (samplepointid == "")
    parent.navigateTo('rc?command=page&page=GroupList');
  else
    parent.navigateTo('rc?command=page&page=GroupList&queryid=AllPointsGroup&param1='+samplepointid);

}
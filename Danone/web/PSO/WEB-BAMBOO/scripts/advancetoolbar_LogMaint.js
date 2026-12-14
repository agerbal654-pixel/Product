/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ Page : LogMaint
  Javascript: advancetoolbar_LogMaint.js
  $Date: 2021/07/30 07:15:00 $

}
*/


function returnToLogList() {

  var keyid1 = sapphire.page.request.data.param1;
  parent.navigateTo('rc?command=page&page=LogList&param1='+keyid1+'&queryid=LogsSamplePoint');

}
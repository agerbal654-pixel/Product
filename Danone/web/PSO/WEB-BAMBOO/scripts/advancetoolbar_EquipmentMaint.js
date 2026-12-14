/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ Page : EquipmentMaint
  Javascript: advancetoolbar_EquipmentMaint.js
  $Date: 2021/07/30 07:15:00 $

}
*/



function ReturnToEquipmentList() {

  var samplepointid = sapphire.page.request.data.point;
  var securitydept = sapphire.page.request.data.securitydept;

  //If the equipment is not associated with a SamplePoint
  if (samplepointid == "")
    parent.navigateTo('rc?command=page&page=EquipmentList');
  //If the equipment is associated with a SamplePoint
  else
    parent.navigateTo('rc?command=page&page=EquipmentList&queryid=AllPointsEquipment&param1='+samplepointid+'&param2='+securitydept);

}
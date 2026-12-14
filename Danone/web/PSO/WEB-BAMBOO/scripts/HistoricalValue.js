


function EditHistoricalValue(){

  var samplepointid = top.sapphire.page.request.data.param1;
  var forward_sdcid = top.sapphire.page.request.data.param2;

  var keyids=getSelectedIds();
  if (keyids.length>0){
  var regEx = new RegExp("%3B","g");
  keyids = keyids.replace(regEx,";")}

  parent.navigateTo('rc?command=page&page=HistoricalValueMaint&param1='+samplepointid+'&keyid1='+keyids+'&forward_sdcid='+forward_sdcid);

}




function ReturnToListHistorical() {

  var Info=eval(document.maint_iframe.sdiedit.pr0_infocode).value;
  var samplepointid = top.sapphire.page.request.data.param1;
  var forward_sdcid = top.sapphire.page.request.data.forward_sdcid;
  parent.navigateTo('rc?command=page&page=HistoricalValueList&queryid=historicvaluepopup&param1='+samplepointid+'&param2='+forward_sdcid+'&param3='+Info);

}
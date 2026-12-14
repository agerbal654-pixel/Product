/*
 Author: dsoares
 Creation Date: 2011/02/18
 Description: Use to select multi ParamListId | VariantId for queries
 Web Page: ParamListLookup4
 */

function selectMultiParamList() {

  var sSelectedId1s = sapphire.page.list.getSelectedKeyId1();
  var sSelectedId3s = sapphire.page.list.getSelectedKeyId3();
  
  var alSelectedId1s = sSelectedId1s.split('%3B');
  var alSelectedId3s = sSelectedId3s.split('%3B');
  var i=0;
  var sReturns = "";

  while(alSelectedId1s[i]!= null){
    sReturns = sReturns + alSelectedId1s[i];
    sReturns = sReturns + "|";
    sReturns = sReturns + alSelectedId3s[i];
    i++;
    if( alSelectedId3s.length != i )
      sReturns = sReturns + "%3B";
  }

  accept(sReturns);

}
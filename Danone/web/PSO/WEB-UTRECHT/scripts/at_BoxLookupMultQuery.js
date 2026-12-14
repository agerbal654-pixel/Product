/*
 Author: rahmed
 Creation Date: 2017/11/15
 Description: Use to select multi Lab
 Web LV_RL_BoxLookupMultForQueries 
 */

function selectMultiBox() {

  var sSelectedId1s = sapphire.page.list.getSelectedKeyId1();

  var sReturns=sSelectedId1s.replaceAll("%3B","','");

  accept(sReturns);

}
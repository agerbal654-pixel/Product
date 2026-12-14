/*
 Author: kayrault
 Creation Date: 2017/11/03
 Description: Use to select multi Lab
 Web Page:DepartmentLabLookup
 */

function selectMultiLab() {

  var sSelectedId1s = sapphire.page.list.getSelectedKeyId1();

  var sReturns=sSelectedId1s.replaceAll("%3B","','");

  accept(sReturns);

}
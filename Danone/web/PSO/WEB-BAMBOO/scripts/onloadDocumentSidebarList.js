
/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ onloadDocumentSidebarList() : $Date: 2021/07/30 07:15:00 $


*/



window.attachEvent("onload", onloadDocumentSidebarList)

function onloadDocumentSidebarList() {

  var query = "AllLinkDocuments" ;
  var param1 = document.getElementById('param1').value;
  var param2 = document.getElementById('param2').value;

  if (document.getElementById(query + "_arg1") && param1 != "") {
    document.getElementById(query + "_arg1").value = param1;
    document.getElementById(query + "_arg1").readOnly = true;
  }

  // Getting the parameters from the url

  var sdcid = top.sapphire.page.request.data.param1;

  // If the param1 has for value "Point"
  if (sdcid == "Point") {
    var query = "AllLinkDocByType" ;
    if (document.getElementById(query + "_arg1") && param1 != "") {
      document.getElementById(query + "_arg1").value = param1;
      document.getElementById(query + "_arg1").readOnly = true;
    }
    if (document.getElementById(query + "_arg2") && param2 != "") {
      document.getElementById(query + "_arg2").value = param2;
      document.getElementByid(query + "_arg2").readonly = true;
    }

  }

}
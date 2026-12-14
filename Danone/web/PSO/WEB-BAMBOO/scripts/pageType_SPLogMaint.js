
/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{  $Date: 2021/07/30 07:15:00 $

The different functions of this script are under the buttons of the element page Documents on the page SPLogMaint }

*/

function EditDocument() {


     var itemsselected = getSelectedRowID('document').split(';');

     if (itemsselected == "") {top.showMessage(top.selectAtleastOneItemMsg);
                               return false;}


     var element = parent.maint_iframe.a2_document;
     var element2 = parent.maint_iframe.c1_document;


     var colId = -1;
     var documentids ="";

     for (j=0; j<element2.length; j++) {

          if (element2[j][0] == 'u_documentid') {

                    colId = j}}

     for (k=0; k<itemsselected.length; k++) {

          documentids += ";"  +  element[itemsselected[k]][colId];
          }

      documentids = documentids.substring(1);

      window.open('rc?command=page&page=SidebarDocumentMaint&sdcid=Log&keyid1=' + documentids + '&mode=Edit');


     }


function AddDocument () {

var Keyid1 = getSelectedIds();

window.open('rc?command=page&page=SidebarDocumentMaint&param1=Log&param2=' + Keyid1 + '&mode=Add');


}


function ViewDocument() {


     var itemsselected = getSelectedRowID('document').split(';');
     if (itemsselected == "") {top.showMessage(top.selectAtleastOneItemMsg);
                               return false;}


     var element = parent.maint_iframe.a2_document;
     var element2 = parent.maint_iframe.c1_document;


     var colId = -1;
     var documentids ="";

     for (j=0; j<element2.length; j++) {

          if (element2[j][0] == 'u_documentid') {

                    colId = j}}

     for (k=0; k<itemsselected.length; k++) {

          documentids += ";"  + element[itemsselected[k]][colId];
          }

      documentids = documentids.substring(1);

      window.open('rc?command=page&page=DocumentView&sdcid=Log&keyid1=' + documentids + '&mode=View');


     }

























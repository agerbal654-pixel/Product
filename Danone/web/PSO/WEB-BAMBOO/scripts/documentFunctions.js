/**
 *	Projet Danone HYDRE
 *
 *	Description : Script with functions for Linkedsdimaint "document"
 * 	@author Marc COUTURE
 *	@date: 15/04/2011
 *
 */

function EditDocument() {

	 var sdcId = getSdcId();
     var itemsselected = getSelectedRowID('document').split(';');

     if (itemsselected == ""){
     	top.showMessage(top.selectAtleastOneItemMsg);
        return false;
     }

     var element = parent.maint_iframe.a2_document;
     var element2 = parent.maint_iframe.c1_document;

     var colId = -1;
     var documentids ="";

	for (j=0; j<element2.length; j++){
		if (element2[j][0] == 'u_documentid'){
			colId = j
		}
	}

	for (k=0; k<itemsselected.length; k++) {
		documentids += ";"  +  element[itemsselected[k]][colId];
	}

	documentids = documentids.substring(1);

    window.open('rc?command=page&page=SidebarDocumentMaint&sdcid=' + sdcId +'&keyid1=' + documentids + '&mode=Edit');
}


function AddDocument () {

	var Keyid1 = getSelectedIds();
	var sdcId = getSdcId();

	window.open('rc?command=page&page=SidebarDocumentMaint&param1=' + sdcId + '&param2=' + Keyid1 + '&mode=Add');
}


function ViewDocument() {

	 var sdcId = getSdcId();
     var itemsselected = getSelectedRowID('document').split(';');

     if (itemsselected == "") {
     	top.showMessage(top.selectAtleastOneItemMsg);
     	return false;
     }

     var element = parent.maint_iframe.a2_document;
     var element2 = parent.maint_iframe.c1_document;
     var colId = -1;
     var documentids ="";

	for (j=0; j<element2.length; j++) {
		if (element2[j][0] == 'u_documentid') {
			colId = j
		}
	}

	for (k=0; k<itemsselected.length; k++) {
		documentids += ";"  + element[itemsselected[k]][colId];
	}

	documentids = documentids.substring(1);

	window.open('rc?command=page&page=DocumentView&sdcid=' + sdcId + '&keyid1=' + documentids + '&mode=View');
}
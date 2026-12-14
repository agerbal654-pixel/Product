/*
 * Fonction permettant de sélectionner une analyses par l'affectation de celle-ci à un laboratoire.
 * Elle rappatrie l'id, la version, la variante et le laboratoire par défaut de l'analyse sélectionnée dans 3 champs différents.
 *
 * Auteur: SOARES David
 * Société: SPLIMS
 * Fichier: AcceptAnalyse.js crée le 01/08/06
 * Page: ControlplanMaint
 * Button: Add in Page Element
 * Modification: 08/04/09 par Zhufu LIU
 *
 */

 /* Fonctions de David Goncalves pour la recherche d'une valeur d'une colonne dans une page liste */

function getNodeValue(node) {
         if (node.childNodes.length==0) {
            if (node.nodeName=='#text') {
	       return node.nodeValue;
            }
	    else {
	         if (node.nodeName=='INPUT') {
                    return node.value;
                 }
	         else return '';
            }
         }
	 else {
	      return getNodeValue(node.childNodes[0]);
	 }
}

/* Fonction rappatriant l'id du plan de controle et son unite */

function acceptAnalysesForPlanItem(columnids) {

	// return the name of Page Element in ControlplanMaint
	eval('var elementid=window.opener.elementid;');

	var columnnames = columnids.split('|');
	var selected =getSelectedIds();

	if (selected=="") {
		top.showMessage(top.saveBeforeEditMsg );
		return
	}
	else {
		var list=selected.split('%3B');
		//var labos = getSelectedColumnValue("Labo").split(';');
		var labos = getSelectedColumnValue("securitydepartment").split(';');
		eval('var k=window.opener.a2_'+elementid+'.length-1;');

		for (var i=0;i<list.length;i++) {

            window.opener.fnInsertNewItem_linkedsdi( elementid );
			var paramlist = list[i].split('|');

			k=k+1;

			window.opener.document.getElementById(elementid+'_'+columnnames[0]+'_'+k).value = paramlist[0];
		    window.opener.document.getElementById(elementid+'_'+columnnames[0]+'_'+k).fireEvent( "onchange" );
			window.opener.document.getElementById(elementid+'_'+columnnames[0]+'_'+k).setAttribute('readOnly','readOnly');

			if(labos[i].length == 1 )
				window.opener.document.getElementById(elementid+'_'+columnnames[1]+'_'+k).value = ' ';
			else
				window.opener.document.getElementById(elementid+'_'+columnnames[1]+'_'+k).value = labos[i];
     		window.opener.document.getElementById(elementid+'_'+columnnames[1]+'_'+k).setAttribute('readOnly','readOnly');
       		window.opener.document.getElementById(elementid+'_'+columnnames[1]+'_'+k).fireEvent( "onchange" );

			window.opener.document.getElementById(elementid+'_'+columnnames[2]+'_'+k).value = paramlist[2];
		    window.opener.document.getElementById(elementid+'_'+columnnames[2]+'_'+k).fireEvent( "onchange" );
			window.opener.document.getElementById(elementid+'_'+columnnames[2]+'_'+k).setAttribute('readOnly','readOnly');

  		}

	}

	window.close();

}

function getSelectedColumnValue(columnid) {
	var columnidlist= document.list_iframe.columnlistmap['list_columnidlist'];
	var columnidtab=columnidlist.split(';');
	var col=-1;
	var i=0;
	while (i<columnidtab.length && col==-1) {
		if(columnidtab[i]==columnid) {
				col=i+1;
		}
		i++;
	}
	var listselected=getSelectedIds();
	var list=listselected.split("%3B");
	var valueSelected='';
	for (var j=0;j<list.length;j++) {
		var obj = list_iframe.document.getElementById(list[j]);
		var row=obj.primaryrow;
		if (list_iframe.document.getElementById('pr'+row+'_'+columnid)==undefined) {
			var node =obj.parentNode.parentNode;
			if (columnidtab.length==node.childNodes.length) {
				valueSelected = valueSelected + ';' + getNodeValue(node.childNodes[col]);
			}
			else {
				var l=0;
				var k=0;
				while (k <node.childNodes.length && l<=columnidtab.length && l<col+1) {
					if (node.childNodes[k].nodeName=="TD") {
						if (l==col) {
							valueSelected = valueSelected + ';' + getNodeValue(node.childNodes[k]);
						}
						l++;
						k++;
					}
					else
					if (node.childNodes[k].nodeName=="") {
						var m=0
						while (m <node.childNodes[k].childNodes.length && l<col+1) {
							if (l==col) {
								valueSelected = valueSelected + ';' + getNodeValue(node.childNodes[k].childNodes[m]);
							}
							l++;
							m++;
						}
						k++;
					}
				}
			}
		}
		else {
			valueSelected = valueSelected + ';' + getNodeValue(node.childNodes[k].childNodes[m]);
		}
	}
	return valueSelected.substring(1,valueSelected.lenght);
}


/*
 * Task: SampleSelection
 * Page :etShSampleSelection1
 * Bouton javascript de destockage des echantillons à paillasse
 * Auteur: David Gonçalves
 * Société: SPLIMS
 * Fichier: sampleselectionTaskListPage.js
 * crée le 15 juin 2007
 * modifié le 7 juillet 2007 par David Gonçalves
 */

function isequal(columnid,value,msg){
	 	//var valuelist=getSelectedColumnValue(columnid);
		var valuetab=	getSelectedColumnValue(columnid).split(';');
		var isequalB=true;
		for(var i=0;i<valuetab.length;i++)
		{
			if (valuetab[i]!=value){
				isequalB=false;
			}
		}
		if (!isequalB)
		{
			if (typeof(msg)!='undefined')
				alert(msg);
		}
		return isequalB;
}

function notequal(columnid,value,msg){
	 	//var valuelist=getSelectedColumnValue(columnid);
		var valuetab=	getSelectedColumnValue(columnid).split(';');
		var isequalB=true;
		for(var i=0;i<valuetab.length;i++)
		{
			if (valuetab[i]==value){
				isequalB=false;
			}
		}
		if (!isequalB)
		{
			if (typeof(msg)!='undefined')
				alert(msg);
		}
		return isequalB;
}

// function recuperation une valeur dans un noeud
function getNodeValue(node){
	// si il n y a pas de fils
	if (node.childNodes.length==0){
		if (node.nodeName=='#text'){
	 			return node.nodeValue;
	 		}
	 	else
	 	{
	 		// si le fils est champs cache ou non
		 	if (node.nodeName=='INPUT')
		 		{
		 			return node.value;
		 		}
	 		else return '';
	 	}
	 }
	else
		{
			// sinon on descend d'un cran
			return getNodeValue(node.childNodes[0]);
		}
	 			
}


//function recuperation la valeur dans une liste

function getSelectedColumnValue(columnid){
	//recuperation de la liste des colonnes
	var columnidlist= document.list_iframe.columnlistmap['list_columnidlist'];
	var columnidtab=columnidlist.split(';');
	var col=-1;
	var i=0;
	while (i<columnidtab.length && col==-1){
		if(columnidtab[i]==columnid){ 	
				col=i+1;
		}
		i++;
	}
	var listselected=getSelectedIds();
	var list=listselected.split("%3B");
	var valueSelected='';
	for (var j=0;j<list.length;j++){
		var obj = list_iframe.document.getElementById(list[j]);
		var row=obj.primaryrow;
		if (list_iframe.document.getElementById('pr'+row+'_'+columnid)==undefined)
		{
			// remonter 2 crans 
			// 1er cran colonne
			// 2ieme cran la ligne
			var node =obj.parentNode.parentNode;
			// si le nombre de colonne est nombre de fils de la ligne moins 1
			// moins 1 car il faut compter le checkbox qui compte comme fils
			if (columnidtab.length+1==node.childNodes.length)
			{
				valueSelected+=';'+ getNodeValue(node.childNodes[col]);	
			}
			else
			{
				// possibilité de champs cachés
				var l=0;
				var k=0;
				while (k <=node.childNodes.length && l<=columnidtab.length && l<col+1)
				{		
					//une colonne
					if (node.childNodes[k].nodeName=="TD")
					{
						//si l =num colonne à recuperer
						if (l==col)
						{
							//recuperation de valeur
							valueSelected+=';'+ getNodeValue(node.childNodes[k]);
						}
						l++;
						k++;
					}
					else
					//if (node.childNodes[k].nodeName=="")
					{
						//pas une colonne
						// un champ cache
						var m=0
						// group de champs de caches qui se suivent
						while (m <node.childNodes[k].childNodes.length && l<col+1)
						{
							//s il y a des fils
							if (l==col)
							{
								//recuperation de valeur
								valueSelected+=';'+ getNodeValue(node.childNodes[k].childNodes[m]);
							}
							l++;
							m++;
						}
						k++;
					}
				}
				
			}
				
		}
		else
		{
			//si champs cache ou cle 
			valueSelected+=';'+ list_iframe.document.getElementById('pr'+row+'_'+columnid).value;	
		}
	}
	valueSelected=valueSelected.substring(1,valueSelected.length);
	// si resultat pas vide
	if (valueSelected!='\u00a0')
	{
		return valueSelected;
	}
	else
		{
			//resultat vide
		return '';
	}

}
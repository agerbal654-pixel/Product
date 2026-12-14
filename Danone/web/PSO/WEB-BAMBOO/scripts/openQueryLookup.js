/**
 *	Projet IRCGN
 *
 *	Description : Script permettant l'ouverture d'une lookup avec un paramètre
 * pour la requête par défaut.
 *
 * 	@author Emmanuelle Gicquello - SPLims
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:00 $
 *
 */
 function openQueryLookup(paramId, fielId, lookupPage){
     // Récupération de la valeur courante du champ
	var paramValue = eval('document.sdiedit.' + paramId + '.value');

	var url = 'rc?command=page&page=' + lookupPage + '&param1=' + paramValue + '&fieldid=' + fielId;
	window.open(url, '', 'status=yes');
	return true;
}



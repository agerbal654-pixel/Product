/*
 * Task: Centrifugation
 * Page :etCentrifugation2
 * Bouton javascript de selection des échantillons
 * Auteur: David Gonçalves
 * Société: SPLIMS
 * Fichier: centrifugationTaskListPage.js
 * crée le 4 juin 2007
 */
 
function selectSample()
{
	if(checkAtleastOneSelected())
	{
		var sampleid=getSample();
		top.addTaskVariable('sampleid',sampleid); 
		top.resetKeyID1AndSDCID();
	  top.callNextPageLS(false);
	}
}

function getSample()
{
	var sampleidTab=getSelectedIds().split('%3B');
	var sampleids='';
	for (var s=0;s<sampleidTab.length;s++)
	{
		sampleids+=';'+sampleidTab[s];
	}
	if (sampleids.length>0)
	{
		sampleids=sampleids.substring(1);
	}
	return sampleids;
	
}


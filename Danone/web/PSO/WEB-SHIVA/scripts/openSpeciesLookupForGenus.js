/*
Ce script est utilisé sur la page PrefixMaint: il permet d'ouvrir la lookup des espèces
avec les espèces correpsondant au genre sélectionné
Auteur: Aurélien Barjou
*/
function openSpeciesLookupForGenus(fieldid){
	var rowid=fieldid.substring( 2, fieldid.indexOf( "_" ) );
	var genus=eval('document.sdiedit.pr'+rowid+'_genus.value');
	fnOpenWindow('rc?command=page&page=SpeciesLookup2&queryid=Species%20by%20genus&param1='+genus+'&fieldid=pr'+rowid+'_species','View','800','600','',true);
}
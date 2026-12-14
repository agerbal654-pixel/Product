/*
Ce script est utilisé sur la page PrefixMaint: il permet d'ouvrir la lookup des sous-espèces
avec les sous-espèces correpsondant au genre et à l'espèce sélectionnés
Auteur: Aurélien Barjou
*/

function openSubSpeciesLookupForGenusAndSpecies(fieldid){
	var rowid=fieldid.substring( 2, fieldid.indexOf( "_" ) );
	var genus=eval('document.sdiedit.pr'+rowid+'_genus.value');
	var species=eval('document.sdiedit.pr'+rowid+'_species.value');
	fnOpenWindow('rc?command=page&page=SubSpeciesLookup&queryid=Subsp. by Phylogeny&param1='+genus+'&param2='+species+'&fieldid=pr'+rowid+'_subspecies','View','800','600','',true);
}

function openSubSpeciesLookupByGenusAndSpeciesId(fieldid){
	var rowid=fieldid.substring( 2, fieldid.indexOf( "_" ) );
	var genus=eval('document.sdiedit.pr'+rowid+'_genus.value');
	var species=eval('document.sdiedit.pr'+rowid+'_species.value');
	//fnOpenWindow('rc?command=page&page=SubSpeciesLookup&queryid=Ssp. by Phylo. (ADD)&param1='+genus+'&param2='+species+'&fieldid=pr'+rowid+'_subspecies','View','800','600','',true); //Removed By SM 27/08/12 Ticket MANTIS 4129
	fnOpenWindow('rc?command=page&page=SubSpeciesR6Lookup&queryid=Ssp. by Phylo. (ADD)&param1='+genus+'&param2='+species+'&fieldid=pr'+rowid+'_subspecies','View','800','600','',true); //Added By SM 27/08/12 Ticket MANTIS 4129

}
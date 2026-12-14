/*
Page: StrainMaint. ce script affiche et masque ceratins champs selon la valeur du champ origintype
Auteur: Aur�lien Barjou
*/
//JS change by Danone Team
window.attachEvent('onload',showFields);
//Removed By SM 29/08/12 Ticket MANTIS 0004124
/*
function showFields() {
		document.sdiedit.pr0_origintype.parentNode.parentNode.style.display='block';		
		var origin = document.sdiedit.pr0_origintype.value;
		//alert("origin |"+origin+"|");
		if(origin=='Commercial'){
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_benchmark.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_ref.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_company.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_project.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_sample_project_ref.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_commercial_strain_ref.parentNode.parentNode.style.display='block';
		}
		else if(origin=='Craft'){
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_benchmark.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_ref.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_company.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_project.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_sample_project_ref.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_commercial_strain_ref.parentNode.parentNode.style.display='none';
		}
		else if(origin=='Collection'){		
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_benchmark.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_ref.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_company.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_project.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_sample_project_ref.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_commercial_strain_ref.parentNode.parentNode.style.display='none';
		}
		else if(origin=='Other'){
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_ref.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_company.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_project.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_sample_project_ref.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_commercial_strain_ref.parentNode.parentNode.style.display='none';
		}
		else if(origin=='Unknown'){
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_ref.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_company.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_project.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_sample_project_ref.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_commercial_strain_ref.parentNode.parentNode.style.display='none';
		}		
		else if(origin==''){
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_ref.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_benchmark_company.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_project.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_sample_project_ref.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_commercial_strain_ref.parentNode.parentNode.style.display='block';
		}
}*///END Removed By SM 29/08/12 Ticket MANTIS 0004124

//Added By SM 29/08/12 Ticket MANTIS 0004124
function showFields() {
		document.sdiedit.pr0_origintype.style.display='block';		
		var origin = document.sdiedit.pr0_origintype.value;
		//alert("origin |"+origin+"|");
		if(origin=='Commercial'){
			document.sdiedit.pr0_manufacturer.style.display='block';
			document.sdiedit.pr0_gpindustriel.style.display='block';
			document.sdiedit.pr0_productname.style.display='block';
			document.sdiedit.pr0_origincountry.style.display='block';
			document.sdiedit.pr0_region.style.display='none';
			document.sdiedit.pr0_town.style.display='none';
			document.sdiedit.pr0_village.style.display='none';
			document.sdiedit.pr0_collector.style.display='none';
			document.sdiedit.pr0_collectioname.style.display='none';
			document.sdiedit.pr0_refcollection.style.display='none';
			document.sdiedit.pr0_refcolannexe.style.display='none';
			document.sdiedit.pr0_benchmark.style.display='block';
			document.sdiedit.pr0_benchmark_ref.style.display='block';
			document.sdiedit.pr0_benchmark_company.style.display='block';
			document.sdiedit.pr0_project.style.display='none';
			document.sdiedit.pr0_sample_project_ref.style.display='none';
			document.sdiedit.pr0_commercial_strain_ref.style.display='block';
		}
		else if(origin=='Craft'){
			document.sdiedit.pr0_productname.style.display='block';
			document.sdiedit.pr0_origincountry.style.display='block';
			document.sdiedit.pr0_region.style.display='block';
			document.sdiedit.pr0_town.style.display='block';
			document.sdiedit.pr0_village.style.display='block';
			document.sdiedit.pr0_collector.style.display='block';
			document.sdiedit.pr0_manufacturer.style.display='block';
			document.sdiedit.pr0_gpindustriel.style.display='block';
			document.sdiedit.pr0_collectioname.style.display='none';
			document.sdiedit.pr0_refcollection.style.display='none';
			document.sdiedit.pr0_refcolannexe.style.display='none';
			document.sdiedit.pr0_benchmark.style.display='block';
			document.sdiedit.pr0_benchmark_ref.style.display='block';
			document.sdiedit.pr0_benchmark_company.style.display='block';
			document.sdiedit.pr0_project.style.display='block';
			document.sdiedit.pr0_sample_project_ref.style.display='block';
			document.sdiedit.pr0_commercial_strain_ref.style.display='none';
		}
		else if(origin=='Collection'){		
			document.sdiedit.pr0_refcollection.style.display='block';
			document.sdiedit.pr0_refcolannexe.style.display='block';
			document.sdiedit.pr0_collectioname.style.display='block';
			document.sdiedit.pr0_productname.style.display='none';
			document.sdiedit.pr0_origincountry.style.display='none';
			document.sdiedit.pr0_region.style.display='none';
			document.sdiedit.pr0_town.style.display='none';
			document.sdiedit.pr0_village.style.display='none';
			document.sdiedit.pr0_collector.style.display='none';
			document.sdiedit.pr0_manufacturer.style.display='none';
			document.sdiedit.pr0_gpindustriel.style.display='none';
			document.sdiedit.pr0_benchmark.style.display='block';
			document.sdiedit.pr0_benchmark_ref.style.display='block';
			document.sdiedit.pr0_benchmark_company.style.display='block';
			document.sdiedit.pr0_project.style.display='none';
			document.sdiedit.pr0_sample_project_ref.style.display='none';
			document.sdiedit.pr0_commercial_strain_ref.style.display='none';
		}
		else if(origin=='Other'){
			document.sdiedit.pr0_productname.style.display='none';
			document.sdiedit.pr0_origincountry.style.display='none';
			document.sdiedit.pr0_region.style.display='none';
			document.sdiedit.pr0_town.style.display='none';
			document.sdiedit.pr0_village.style.display='none';
			document.sdiedit.pr0_collector.style.display='none';
			document.sdiedit.pr0_manufacturer.style.display='none';
			document.sdiedit.pr0_gpindustriel.style.display='none';
			document.sdiedit.pr0_collectioname.style.display='block';
			document.sdiedit.pr0_refcollection.style.display='block';
			document.sdiedit.pr0_refcolannexe.style.display='block';
			document.sdiedit.pr0_benchmark.style.display='block';
			document.sdiedit.pr0_benchmark_ref.style.display='block';
			document.sdiedit.pr0_benchmark_company.style.display='block';
			document.sdiedit.pr0_project.style.display='block';
			document.sdiedit.pr0_sample_project_ref.style.display='block';
			document.sdiedit.pr0_commercial_strain_ref.style.display='none';
		}
		else if(origin=='Unknown'){
			document.sdiedit.pr0_collectioname.style.display='block';
			document.sdiedit.pr0_refcollection.style.display='block';
			document.sdiedit.pr0_productname.style.display='block';
			document.sdiedit.pr0_origincountry.style.display='block';
			document.sdiedit.pr0_region.style.display='block';
			document.sdiedit.pr0_town.style.display='block';
			document.sdiedit.pr0_village.style.display='block';
			document.sdiedit.pr0_collector.style.display='block';
			document.sdiedit.pr0_manufacturer.style.display='block';
			document.sdiedit.pr0_gpindustriel.style.display='block';
			document.sdiedit.pr0_refcolannexe.style.display='block';
			document.sdiedit.pr0_benchmark.style.display='block';
			document.sdiedit.pr0_benchmark_ref.style.display='block';
			document.sdiedit.pr0_benchmark_company.style.display='block';
			document.sdiedit.pr0_project.style.display='none';
			document.sdiedit.pr0_sample_project_ref.style.display='none';
			document.sdiedit.pr0_commercial_strain_ref.style.display='none';
		}		
		else if(origin==''){
			document.sdiedit.pr0_collectioname.style.display='block';
			document.sdiedit.pr0_refcollection.style.display='block';
			document.sdiedit.pr0_productname.style.display='block';
			document.sdiedit.pr0_origincountry.style.display='block';
			document.sdiedit.pr0_region.style.display='block';
			document.sdiedit.pr0_town.style.display='block';
			document.sdiedit.pr0_village.style.display='block';
			document.sdiedit.pr0_collector.style.display='block';
			document.sdiedit.pr0_manufacturer.style.display='block';
			document.sdiedit.pr0_gpindustriel.style.display='block';
			document.sdiedit.pr0_refcolannexe.style.display='block';
			document.sdiedit.pr0_benchmark.style.display='block';
			document.sdiedit.pr0_benchmark_ref.style.display='block';
			document.sdiedit.pr0_benchmark_company.style.display='block';
			document.sdiedit.pr0_project.style.display='block';
			document.sdiedit.pr0_sample_project_ref.style.display='block';
			document.sdiedit.pr0_commercial_strain_ref.style.display='block';
		}
}//END Added By SM 29/08/12 Ticket MANTIS 0004124

/* Add in comment by FR change by DANONE 16/05/2012
window.attachEvent('onload',showFields);
function showFields() {
		document.sdiedit.pr0_origintype.parentNode.parentNode.style.display='block';		
		var origin = document.sdiedit.pr0_origintype.value;
		//alert("origin |"+origin+"|");
		if(origin=='Commercial'){
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='none';
		}
		else if(origin=='Craft'){
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='none';
		}
		else if(origin=='Collection'){		
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='none';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='none';
		}
		else if(origin=='Unknown'){
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='block';
		}		
		else if(origin==''){
			document.sdiedit.pr0_collectioname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcollection.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_productname.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_origincountry.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_region.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_town.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_village.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_collector.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_manufacturer.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_gpindustriel.parentNode.parentNode.style.display='block';
			document.sdiedit.pr0_refcolannexe.parentNode.parentNode.style.display='block';
		}
}*/


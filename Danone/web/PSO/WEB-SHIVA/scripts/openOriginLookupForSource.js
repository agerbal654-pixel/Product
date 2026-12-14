/*
Ce script est utilis� sur la page SampleShivaStrainMaint et SampleShivaGMOMaint: il permet d'ouvrir la lookup des samples
avec les samples correpsondant a la source s�lectionn�e
*/
function openOriginLookupForGMO(fieldid){
	var rowid=fieldid.substring( 2, fieldid.indexOf( "_" ) );
	var genus=eval('document.sdiedit.pr'+rowid+'_u_gmoid.value');
	fnOpenWindow('rc?command=page&page=OriginByGMOLookup&queryid=OriginByGMOSelected&param1='+genus+'&fieldid=pr'+rowid+'_u_origin&restrictivewhere=s_sample.u_gmoid=\''+genus+'\' or LEN(\''+genus+'\')=0 and u_shivasamplesource=\'G\'','View','800','600','',true);
}

function openOriginLookupForStrain(fieldid){
	var rowid=fieldid.substring( 2, fieldid.indexOf( "_" ) );
	var genus=sapphire.page.maint.getFieldValue('u_strainid','', '', '', '[rowid]');
	//eval('document.sdiedit.pr'+rowid+'_u_strainid.value');
	fnOpenWindow('rc?command=page&page=OriginByStrainLookup&queryid=OriginByStrainSelected&param1='+genus+'&fieldid=pr'+rowid+'_u_origin&restrictivewhere=s_sample.u_strainid=\''+genus+'\' or LEN(\''+genus+'\')=0 and u_shivasamplesource=\'S\'','View','800','600','',true);

	/*var url1 = 'rc?command=page&page=OriginByStrainLookup&queryid=OriginByStrainSelected&param1='+genus+'&fieldid=pr'+rowid+'_u_origin&';

	var sql = 's_sample.u_strainid=\''+genus+'\' or LEN(\''+genus+'\')=0 and u_shivasamplesource=\'S\'';

	var oPL = sapphire.util.propertyList.create();
	oPL.set('restrictivewhere',sql);
	sapphire.page.navigate(url1,'N','_blank',sapphire.util.propertyList.toForm(oPL));*/
	//setPageLoadCompleted();

}
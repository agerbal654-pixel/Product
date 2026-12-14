function openLookupSTRAIN(fieldid)
{
	var rowid=fieldid.substring( 2, fieldid.indexOf( "_" ) );
	var genus=eval('document.sdiedit.pr'+rowid+'_u_strainid.value');
	fnOpenWindow('rc?command=page&page=OriginByStrainLookup&queryid=OriginByStrainSelected&param1='+genus+'&fieldid=pr'+rowid+'_u_origin&restrictivewhere=s_sample.u_strainid=\''+genus+'\' or LEN(\''+genus+'\') is null and u_shivasamplesource=\'S\'','View','800','600','',true);

}
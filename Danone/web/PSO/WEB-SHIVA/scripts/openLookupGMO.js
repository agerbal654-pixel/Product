function openLookupGMO(fieldid)
{
	var rowid=fieldid.substring( 2, fieldid.indexOf( "_" ) );
	var genus=eval('document.sdiedit.pr'+rowid+'_u_gmoid.value');
	fnOpenWindow('rc?command=page&page=OriginByGMOLookup&queryid=OriginByGMOSelected&param1='+genus+'&fieldid=pr'+rowid+'_u_origin&restrictivewhere=s_sample.u_gmoid=\''+genus+'\' or LEN(\''+genus+'\') is null and u_shivasamplesource=\'G\'','View','800','600','',true);
}

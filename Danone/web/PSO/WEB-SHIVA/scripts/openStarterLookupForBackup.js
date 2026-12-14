function openStarterLookupForBackup(){
	addbackup();
	fnOpenWindow('rc?command=page&page=StarterLookup2&queryid=StartersForBackup&param1='+getSelectedIds()+'&fieldid=backup_childstarterid_'+a1_backup.length
							,'View','800','600','',true);
}
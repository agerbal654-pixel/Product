/*
ce script bloque le danone ID une fois qu'il est saisi et enregistr� (pages RackTubeMaint et PlateMaint).
bloque �galement le holdertypeid
Auteur: Aur�lien Barjou
*/
//called on 	linkedsdimaint (support) on different pages (strain, DNA, starter, ...) but seems to be anymore used, called or displayed
window.attachEvent('onload',BlockDanoneID);
function BlockDanoneID(){
	var rows = document.sdiedit.__pr_rows.value;
	for(var i=0;i<rows;i++)
		if(eval('document.sdiedit.pr'+i+'_u_danoneid').value!='')
			eval('document.sdiedit.pr'+i+'_u_danoneid.readOnly=true');
}
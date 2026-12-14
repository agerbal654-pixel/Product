function checkVersion(){

	var globalLocal = document.getElementsByName('pr0_u_global_local');
	var globalLocalvalue = '';
	var param1 = "";
	for (i=0;i<globalLocal.length;i++){
		if(globalLocal[i].checked==true){
			globalLocalvalue = globalLocal[i].value;
		}
	}
	if(globalLocalvalue=='Global'){
		param1="'Region','WBU'";
	}
	else{
		param1="'CBU','Laboratory','Site','Team'";
	}
	window.open('rc?command=page&page=DeptByParamListVer&fieldid=pr0_securitydepartment&queryid=DeptByVersion&param1='+param1);
}

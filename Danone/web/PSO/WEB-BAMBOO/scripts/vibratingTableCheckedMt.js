window.attachEvent("onload", vibratingTableChecked);

function vibratingTableChecked(ckVal){
	
	var e = document.getElementById("pr0_vibratingtablecomment");
	
	
	if(ckVal==='Y'){
		e.className = "input_field mandatoryfield ";
	}else {
		e.className = "input_field ";
	}
}




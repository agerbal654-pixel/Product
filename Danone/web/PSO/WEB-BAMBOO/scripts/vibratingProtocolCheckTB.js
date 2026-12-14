function checkVibratingProtocol(){
	var e = maint_iframe.pr0_vibratingtablecomment;
    if(maint_iframe.pr0_vibratingtable_chx.value === "Y"){
        if (maint_iframe.pr0_vibratingtablecomment.value.replace(/\s/g,'')== ""){
            			
			e.className = "input_field validationfail ";
			
            top.showMessage("The highlighted field(s) do not contain valid input:\nStacking Reference *\nMandatory field not filled!");
        }else{
			e.className = "input_field mandatoryfield ";
			return true;
		}
    }else{
        return true;
    }
}	
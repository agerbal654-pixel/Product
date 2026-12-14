window.attachEvent("onload",prodStage);
function prodStage(){


	var producttype = document.getElementsByName('pr0_producttype');
	var producttypevalue = '';
	for (i=0;i<producttype.length;i++){
		if(producttype[i].checked==true){
			producttypevalue = producttype[i].value;
		}
	}
	if(document.getElementById('pr0_productionstage').type!='hidden'){
		if(producttypevalue == 'Finished'){
			validations['productionstage'] = 'Mandatory';
			document.getElementById('pr0_productionstage').className='mandatoryfield';
		}
		else{
			validations['productionstage'] = '';
			document.getElementById('pr0_productionstage').className='';
		}
	}
}
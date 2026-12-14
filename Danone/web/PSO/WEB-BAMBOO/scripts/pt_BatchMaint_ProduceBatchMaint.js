window.attachEvent("onload", ProductTypeDependant);

function ProductTypeDependant(){

	var productionOrderField = document.getElementById('pr0_u_workorderid');
	var batchStatus = document.getElementById('pr0_batchstatus');

	if (productionOrderField.type=='text' && batchStatus.value != 'P' ){
		validations['u_workorderid'] = 'Mandatory';
		productionOrderField.className = 'mandatoryfield';
	}

}


function ProductTypeDependant2(){


	sdiSetRowUpdate(event);

	var productionOrderField = document.getElementById('pr0_u_workorderid');
	var productType = document.getElementById('pr0_type');
	if (productionOrderField.type=='text' && (productType.value == 'Finished' || productType.value == 'Semi Finished' || productType.value == 'Intermediate') ){
		validations['u_workorderid'] = 'Mandatory';
		productionOrderField.className = 'mandatoryfield';
	}
	else{
		validations['u_workorderid'] = '';
		productionOrderField.className = '';
	}

}
window.attachEvent("onload", checkMandatory);

function checkMandatory(){

	var sSampleSource = document.getElementById('pr0_sample_source');
	var sPointGroup = document.getElementById('pr0_point_group');
	var sEntityType = document.getElementById('pr0_entity_type');
	var sRequestId = document.getElementById('pr0_request_template');

	if(sSampleSource.type!='hidden'){
		validations['sample_source'] = 'Mandatory';
		sSampleSource.className='mandatoryfield';
		validations['point_group'] = '';
		sPointGroup.className='';
	}
	else{
		validations['sample_source'] = '';
		sSampleSource.className='';
	}

	if(sPointGroup.type!='hidden'){
		validations['point_group'] = 'Mandatory';
		sPointGroup.className='mandatoryfield';
		validations['sample_source'] = '';
		sSampleSource.className='';
	}
	else{
		validations['point_group'] = '';
		sPointGroup.className='';
	}

	if(sEntityType.value=='Product'){
		validations['request_template'] = 'Mandatory';
		sRequestId.className='mandatoryfield';
	}
	else{
		validations['request_template'] = '';
		sRequestId.className='';
	}

}

function checkMandatory2(value){


	sdiSetRowUpdate(event);

	var sSampleSource = document.getElementById('pr0_sample_source');
	var sPointGroup = document.getElementById('pr0_point_group');
	var sRequestId = document.getElementById('pr0_request_template');

	if(value=='Point' && sSampleSource.type!='hidden'){
		validations['sample_source'] = 'Mandatory';
		sSampleSource.className='mandatoryfield';
		validations['point_group'] = '';
		sPointGroup.className='';
	}
	else{
		validations['sample_source'] = '';
		sSampleSource.className='';
	}

	if(value=='Group' && sPointGroup.type!='hidden'){
		validations['point_group'] = 'Mandatory';
		sPointGroup.className='mandatoryfield';
		validations['sample_source'] = '';
		sSampleSource.className='';
	}
	else{
		validations['point_group'] = '';
		sPointGroup.className='';
	}

	if(value=='Product'){
		validations['request_template'] = 'Mandatory';
		sRequestId.className='mandatoryfield';
	}
	else{
		validations['request_template'] = '';
		sRequestId.className='';
	}

}

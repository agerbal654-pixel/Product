var iRowId = 0;
var sFieldId = '';

function getRefTypeValue(iSelectedRowId, sSelectedField, tmp){

	iRowId = iSelectedRowId;
        sFieldId = sSelectedField;

	var sRefTypeId = sapphire.page.maint.getFieldValue(sFieldId, '', '', '', iRowId).split(';')[0];

	if (sRefTypeId.length == 0){
		var sEltIdToEmpty = '';
		if( sFieldId == 'reasoncode' || sFieldId == 'u_reasoncode'){
			sEltId = 'pr' + iRowId + '_reasonrefvalue';
		}
		else{
			sEltId = 'pr' + iRowId + '_graderefvalue';
		}
		document.getElementById(sEltId).value = '';
	}

	else {

		var sql = '';
		if( sFieldId == 'reasoncode' || sFieldId == 'u_reasoncode'){
			sql = 'select refdisplayvalue from refvalue where reftypeid = \'PalletReasonCode\' and refvalueid = \'' + sRefTypeId + '\' ';
		}
		else{
			sql = 'select refdisplayvalue from refvalue where reftypeid = \'PalletGradeValue\' and refvalueid = \'' + sRefTypeId + '\' ';
		}

		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'executequerycallback', {'sql': sql}, true, true, 'executequerycallbackerror');
	}
	return;

}

function executequerycallback(dataset, errmsg){
	if(errmsg.length == 0 && dataset.length == 1){
  	  var sRefTypeValue = dataset[0].refdisplayvalue;
	  var sEltId = '';
	  if( sFieldId == 'reasoncode' || sFieldId == 'u_reasoncode'){
            sEltId = 'pr' + iRowId + '_reasonrefvalue';
          }
          else{
            sEltId = 'pr' + iRowId + '_graderefvalue';
          }
          //alert(sEltId);

	  document.getElementById(sEltId).value = sRefTypeValue;
	}else{
		
		if(errmsg.length == 0)sapphire.ui.dialog.alert(top.sapphire.translate('Input value not valid'));
		else sapphire.ui.dialog.alert(top.sapphire.translate(errmsg));
		
		
	}
}

function executequerycallbackerror(){
	sapphire.ui.dialog.alert(top.sapphire.translate('An error occured when checking the validity of the batch status.'));
	batchvalidity = false;
}
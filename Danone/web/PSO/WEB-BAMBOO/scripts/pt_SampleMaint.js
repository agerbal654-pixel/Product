function SendMailtoLaboratory() {

	if (getChangesMade()) {
		top.showMessage(top.saveBeforeAction);
		return false;
	}

	var tab_value = top.document.maint_iframe.a2_paramlist;
	var tab_column = top.document.maint_iframe.c1_paramlist;

	var s_sampleid = top.document.getElementById('keyid1').value;

	var selectedRow = top.document.maint_iframe.getSelectedRowID('paramlist').split(';');

		if ( top.document.maint_iframe.getSelectedRowID('paramlist')== "" )
		{
			//alert('Veuiller selectionner une Analyse  ');
			top.showMessage('Please select an analysis');
			//return false ;
		}else {
			var indexparamlistidColumn = -1;
			var indexparamlistversionidColumn = -1;
			var indexvariantidColumn = -1;

			for ( var j = 0; j < tab_column.length; j++) {
				if (tab_column[j][0] == 'paramlistid') {
					indexparamlistidColumn = j;
				}
				if (tab_column[j][0] == 'paramlistversionid') {
					indexparamlistversionidColumn = j;
				}
				if (tab_column[j][0] == 'variantid') {
					indexvariantidColumn = j;
				}
			}


			var analyses = "";
			for ( var i = 0; i < selectedRow.length; i++) {

				var paramlistid = tab_value[selectedRow[i]][indexparamlistidColumn];
				// alert(paramlistid);
				var paramlistversionid = tab_value[selectedRow[i]][indexparamlistversionidColumn];
				// alert(paramlistversionid);
				var variantid = tab_value[selectedRow[i]][indexvariantidColumn];
				// alert(variantid);
				
				analyses = analyses.concat(paramlistid + ";" + paramlistversionid + ";"
						+ variantid + "@");
			}



			// id user connected
			var custsysuserid = sapphire.connection.sysUserId;

			if (custsysuserid == '')
				custsysuserid = top.document.submitdata.currentuser.value;

			top.showProcessingDiv();
			sapphire.ajax.callClass(
					'sapphire.custom.danoneworld.ajax.SendMailtoLaboratory',
					'RollbackFunction', {
						's_sampleid' : s_sampleid,
						'analyses' : analyses,
						'custsysuserid' : custsysuserid
					}, true, false);		

		
		}
}

function RollbackFunction(returnmessage) {
	top.hideProcessingDiv();
	top.document.maint_iframe.refreshMaintForm();
	
	
	if (returnmessage == "erreurTo_erreurFrom"){
		top.showMessage("the Send address or destination address is wrong");
	}
	
	if (returnmessage == "success"){
		top.showMessage("Mail sent successfully");
	}
	
	
}

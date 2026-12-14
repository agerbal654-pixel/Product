sapphire.events.attachEvent(this,'onload', retrieveBlowingField);

function retrieveBlowingField(){
	var pilotRequestId= sapphire.page.maint.getSelectedColumnValue('pilotrequestid');
	sSQL = "select pil.u_pilotrequestid, blowing.blowingmachine, blowing.brimfullvolume , blowing.fillinglevel "+
			"from u_pilotrequest pil "+
			"left join u_blowingtrial blowing on blowing.pilotrequestid = pil.u_pilotrequestid "+
			"where u_pilotrequestid IN ('"+pilotRequestId+"') order by u_pilotrequestid ";

	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'treatment', {'sql': sSQL}, true, true, 'executeNotOK');

}

function treatment(dataset){
	var icount=0;
	while (icount<dataset.length){
		var blowingmachine = dataset[icount].blowingmachine;
		var brimfullvolume = dataset[icount].brimfullvolume;
		var fillinglevel = dataset[icount].fillinglevel;

		if (blowingmachine!=''){
			if (sapphire.page.maint.getFieldValue("bottlemachine") == ''){
				sapphire.page.maint.setFieldValue('sdiedit', 'bottlemachine', blowingmachine,'', false, true);
			}
		}
		if (brimfullvolume!=''){
			if (sapphire.page.maint.getFieldValue("brimfullvolume") == ''){
				sapphire.page.maint.setFieldValue('sdiedit', 'brimfullvolume', brimfullvolume,'', false, true);
			}
		}
		if (fillinglevel!=''){
			if (sapphire.page.maint.getFieldValue("fillinglevel") == ''){
				sapphire.page.maint.setFieldValue('sdiedit', 'fillinglevel', fillinglevel,'', false, true);
			}
		}
		icount++;
	}
}

function executeNotOK(){
	//sapphire.alert('error BH');
}
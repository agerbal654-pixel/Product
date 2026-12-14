function editSamplingDate(){

	var elementid = 'qcbatchitemmaint';

	var c1array = eval('c1_'+elementid);
	var a2array = eval('a2_'+elementid);

	var sampleToEdit = '';
	var selectedIndex = parseInt(getColumnIndex(elementid, "keyid1"));
	for(var i=0 ; i<a2array.length ; i++){
		if(a2array[i][c1array.length] == 'N'){
			sampleToEdit += ';' + a2array[i][selectedIndex];
		}
	}

	if(sampleToEdit.substring(0, 1) == ';'){
		sampleToEdit = sampleToEdit.substring(1);
	}

	if(sampleToEdit.length > 0)
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.EditSamplingDate', 'ajaxReturnSPL', {'keyid1':sampleToEdit}, true, true);
	else
		return true;

}

function ajaxReturnSPL(){
	top.sapphire.page.maint.save();
}
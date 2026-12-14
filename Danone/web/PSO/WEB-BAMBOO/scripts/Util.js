/**
 *
 */

if(typeof sapphire.util.custom == 'undefined'){
	sapphire.util.custom = new Object();
}

sapphire.util.custom.containsUniqueValues = function (value, delimiter){

	if(typeof delimiter == 'undefined') delimiter = ';';

	if(!value)return true;
	else{

		var valuesTab = value.split(delimiter);
		if(valuesTab.length == 1)
			return true;
		else{
			var firstValue = valuesTab[0];
			for (var int = 1; int < valuesTab.length; int++) {
				if(valuesTab[int] != firstValue){
					return false;
				}
			}
			return true;
		}
	}
}

function customDataSet(){

	var globalResult;

	this.getSQLDataSet = function(sql){
		 sapphire.ajax.callClass( 'sapphire.custom.danoneworld.ajax.getSQLDataSet', 'custUtil.customCallback', { 'sql':sql }, true, true );
		 return globalResult;
	}

	this.customCallback = function(result){
		globalResult = sapphire.util.dataSet.create(result);
	}

	this.findRow = function(dataset, string){

		var tab0 = string.split(',');//tab = ["s_sampleid=S-0001", "samplestatus=Initial"];
		var tab1;
		for(var i=0 ; i<dataset.getRowCount() ; i++){
			var allFound = true;
			for(var j = 0 ; j<tab0.length ; j++){
				tab1 = tab0[j].split('=');//tab0 = ['s_sampleid', 'S-0001']
				if(tab1[1] != dataset.getValue(i, tab1[0], "")){
					allFound = false;
					break;
				}
			}
			if(allFound)
				return i;
		}
		return -1;
	}
}

var custUtil = new customDataSet();

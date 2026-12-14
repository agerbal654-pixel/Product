function IsValidTime(timeStr) {
	
	// Checks if time is in HH:MM format.

	var nbrows = document.sdiedit.__pr_rows.value;
	for(var i =0;i<nbrows;i++){
		var timeStr = eval('document.sdiedit.pr'+i+'_u_samplingtime.value');
		//alert(timeStr);

		if(timeStr!=''){

			var timePat = /^(\d{1,2}):(\d{2}):(\d{2})$/;
			var timePat2 = /^(\d{1,2}):(\d{2})$/;
			//alert(timePat);

			var matchArray = timeStr.match(timePat);
			var matchArray2 = timeStr.match(timePat2);
			if (matchArray == null && matchArray2 == null) {
				alert("Field \"Sampling time\": Time is not in a valid format (HH:MM:SS) or (HH:MM).");
				return false;
			}
			
			if (matchArray2 == null) {
				hour = matchArray[1];
				minute = matchArray[2];
			}
			else {
				hour = matchArray2[1];
				minute = matchArray2[2];			
			}

			if (hour < 0  || hour > 23) {
				alert("Field \"Sampling time\": Hour must be between 0 and 23.");
				return false;
			}

			if (minute<0 || minute > 59) {
				alert ("Field \"Sampling time\": Minute must be between 0 and 59.");
				return false;
			}
		}
	}
	return true;
	
}







/*function IsValidTime(timeStr) {
	// Checks if time is in HH:MM:SS AM/PM format.
	// The seconds and AM/PM are optional.
	var timeStr = document.sdiedit.pr0_u_samplingtime.value;
	alert(timeStr);
	var timePat = /^(\d{1,2}):(\d{2})(:(\d{2}))?(\s?(AM|am|PM|pm))?$/;
	alert(timePat);
	var matchArray = timeStr.match(timePat);
	if (matchArray == null) {
		alert("Time is not in a valid format.");
		return false;
	}
	hour = matchArray[1];
	minute = matchArray[2];
	second = matchArray[4];
	ampm = matchArray[6];

	if (second=="") { second = null; }
	if (ampm=="") { ampm = null }

	if (hour < 0  || hour > 23) {
		alert("Hour must be between 1 and 12. (or 0 and 23 for military time)");
		return false;
	}
	if (hour <= 12 && ampm == null) {
		if (confirm("Please indicate which time format you are using.  OK = Standard Time, CANCEL = Military Time")) {
			alert("You must specify AM or PM.");
			return false;
		}
	}
	if  (hour > 12 && ampm != null) {
		alert("You can't specify AM or PM for military time.");
		return false;
	}
	if (minute<0 || minute > 59) {
		alert ("Minute must be between 0 and 59.");
		return false;
	}
	if (second != null && (second < 0 || second > 59)) {
		alert ("Second must be between 0 and 59.");
		return false;
	}	
	return false;
}*/
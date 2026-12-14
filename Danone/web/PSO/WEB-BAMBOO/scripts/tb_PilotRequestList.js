var pilotRequestObj = new Object();

function checkRequiredField(){

	var pilotRequestListId = sapphire.page.getKeyId1().replace(/%3B/g, "','").replace(/;/g, "','");

	var dataset = top.custUtil.getSQLDataSet(
			"select pil.u_pilotrequestid, pil.pilotrequestdesc, pil.brand, pil.udrivecode, pil.country, pil.neck, pil.neckcomment, pil.volume, pil.testobjective, pil.weight, pil.material, "+
			"u_injctiontrialid, injection.stackingreference as injectionstackingreference, injection.packagingtype as injectionpackagingtype, injection.stackingcomment as injectionstackingcomment, "+
			"u_blowingtrialid, blowing.blowingmachine as blowingmachine, blowing.color as blowingcolor, blowing.brimfullvolume as blowingbrimfullvolume, blowing.fillinglevel as blowingfillinglevel, "+
			"u_captrialid, cap.captype as captype, cap.supplier as capsupplier, cap.other as capother, cap.othercomment as capothercomment, "+
			"u_pallettrialid, pallet.pallettypetest as pallettypetest, pallet.captype as palletcaptype, pallet.requesttype as palletrequesttype, pallet.fillinglevel as palletfillinglevel, pallet.palletnumber as palletpalletnumber, pallet.shrinkwrapfilm as palletshrinkwrapfilm, pallet.thicknesswrappingfilm as palletthicknesswrappingfilm, pallet.widthwrappingfilm as palletwidthwrappingfilm, "+
			"u_expetrialid, expedition.contactid as expeditioncontactid, "+
			"u_injectionrefid, ir.quantityforprod, ir.quantityformaterial, ir.quantityforparts, ir.samplingpoint, "+
			"u_injrfmaterialid, im.injrfmaterialdesc, im.dosage "+
			"from u_pilotrequest pil "+
			"left join u_injctiontrial injection on injection.pilotrequestid = pil.u_pilotrequestid "+
			"left join u_injectionref ir on ir.injctiontrialid =  injection.u_injctiontrialid "+
			"left join u_injrfmaterial im on ir.u_injectionrefid = im.injectionrefid "+
			"left join u_blowingtrial blowing on blowing.pilotrequestid = pil.u_pilotrequestid "+
			"left join u_captrial cap on cap.pilotrequestid = pil.u_pilotrequestid "+
			"left join u_pallettrial pallet on pallet.pilotrequestid = pil.u_pilotrequestid "+
			"left join u_expetrial expedition on expedition.pilotrequestid = pil.u_pilotrequestid "+
			"where u_pilotrequestid IN ('"+pilotRequestListId+"') order by u_pilotrequestid ");

	var msg = processData(dataset);

	if(msg.length > 0){

		var outputMsg = "One or more of the selected Pilot Requests is incomplete. Please below the missing information :\r\n";
		outputMsg += msg + "\r\nAre you sure you want to continue?"
		pilotRequestObj = new Object();
		return confirm(outputMsg);

	}
	else{
		return true;
	}
}


function processData(dataset){

	var error = false;
	var outputMsg = "";
	var requestsObject = new Object();
	var check=true;

	var previousPilotRequest = "";
	var icount=0;
	while (icount<dataset.getRowCount()){

		var currentPilotRequest = dataset.getValue(icount, 'u_pilotrequestid');
		requestsObject[currentPilotRequest] = "";

		if(previousPilotRequest != currentPilotRequest){
			previousPilotRequest = currentPilotRequest;
		}

		var prMap = {"pilotrequestdesc":"Description", "brand":"Brand", "udrivecode":"Project Code (uDrive)", "country":"Country","neck":"Neck","volume":"Volume (cl)","testobjective":"Test Objective","weight":"Weight (g)","material":"Material"};
		requestsObject[currentPilotRequest] += checkFields(prMap, dataset, icount);

		if(dataset.getValue(icount, 'neck') == 'Other' && dataset.getValue(icount, 'neckcomment') == ""){
			requestsObject[currentPilotRequest] += "\tNeck Comment\r\n";
		}
		//INJECTION
		if(dataset.getValue(icount, "u_injctiontrialid") != ''){
			var injectionMap = {"injectionstackingreference":"Stacking Reference",
					"injectionpackagingtype":"Packaging Type"};
			requestsObject[currentPilotRequest] += checkFields(injectionMap, dataset, icount);

			if(dataset.getValue(icount, 'injectionstackingreference') == 'Y' && dataset.getValue(icount, 'injectionstackingcomment') == ""){
				requestsObject[currentPilotRequest] += "\tStacking Comment\r\n";
			}
			var inext=icount+1
			//INJECTION REFERENCE
			var previousInjectionref = "";
			while (inext>icount){				
				var currentInjectionref=dataset.getValue(icount, "u_injectionrefid");
				if( currentInjectionref!= '' & currentInjectionref!=previousInjectionref){
					var injectionReference = {"quantityforprod":"Quantity for production",
							"quantityformaterial":"Material Sampling",
							"quantityforparts":"Sampling Quantity for Parts",
							"samplingpoint":"Sampling Point"};
					requestsObject[currentPilotRequest] += checkFieldsUnique(injectionReference, dataset, icount, requestsObject[currentPilotRequest]);
					previousInjectionref=currentInjectionref
				}
				//INJECTION REFERENCE MATERIAL
				if(dataset.getValue(icount, "u_injrfmaterialid") != ''){
					var injectionReferenceMaterial = {"injrfmaterialdesc":"Material",
							"dosage":"Dosage (%)"};
					requestsObject[currentPilotRequest] += checkFieldsUnique(injectionReferenceMaterial, dataset, icount, requestsObject[currentPilotRequest]);
				}

				if(inext<dataset.getRowCount() && dataset.getValue(icount, "u_injctiontrialid") == dataset.getValue(inext, "u_injctiontrialid")){
					icount++;
					inext++;
				}
				else inext=icount;
			}
		}

		//BLOWING
		if(dataset.getValue(icount, "u_blowingtrialid") != ''){
			var blowingMap = {"blowingmachine":"Blowing Machine",
					"blowingcolor":"Color",
					"blowingbrimfullvolume":"Brim full volume (cc)",
					"blowingfillinglevel":"Filling Level (mm)"};
			requestsObject[currentPilotRequest] += checkFields(blowingMap, dataset, icount);
		}

		//CAP
		if(dataset.getValue(icount, "u_captrialid") != ''){
			var capMap = {"captype":"Cap Type",
					"capsupplier":"Supplier"};
			requestsObject[currentPilotRequest] += checkFields(capMap, dataset, icount);

			if(dataset.getValue(icount, 'capother') == 'Y' && dataset.getValue(icount, 'capothercomment') == ""){
				requestsObject[currentPilotRequest] += "\tOther Comment\r\n";
			}
		}

		//PALLET
		if(dataset.getValue(icount, "u_pallettrialid") != ''){
			var palletMap = {"pallettypetest":"Pallet Type Test",
					"palletcaptype":"Cap Type",
					"palletrequesttype":"Request Type",
					"palletfillinglevel":"Filling Level (mm)",
					"palletpalletnumber":"Number"};
			requestsObject[currentPilotRequest] += checkFields(palletMap, dataset, icount);

			if(dataset.getValue(icount, 'palletshrinkwrapfilm') == 'Y' && dataset.getValue(icount, 'palletthicknesswrappingfilm') == ""){
				requestsObject[currentPilotRequest] += "\tThickness\r\n";
			}
			if(dataset.getValue(icount, 'palletshrinkwrapfilm') == 'Y' && dataset.getValue(icount, 'widthwrappingfilm') == ""){
				requestsObject[currentPilotRequest] += "\tWidth\r\n";
			}
		}

		//EXPEDITION
		if(dataset.getValue(icount, "u_expetrialid") != ''){
			var expeditionMap = {"expeditioncontactid":"Contact ID"};
			requestsObject[currentPilotRequest] += checkFields(expeditionMap, dataset, icount);
		}

		if(requestsObject[currentPilotRequest].length > 0){
			outputMsg += "\r\n"+currentPilotRequest+"\r\n";
			outputMsg += requestsObject[currentPilotRequest];
		}
		icount++;
	}

	if(outputMsg.length > 0){
		return outputMsg;
	}
	else return "";

}

function checkFields(map, dataset, rownumber){

	var outputMsg = "";

	for ( var key in map) {

		if(dataset.getValue(rownumber, key, "nullblanckvaluefieldmandatory") == "nullblanckvaluefieldmandatory"){
			outputMsg += "\t"+map[key]+"\r\n";
		}
	}
	return outputMsg;
}


function checkFieldsUnique(map, dataset, rownumber,inputMsg){

	var outputMsg = "";

	for ( var key in map) {
		if(dataset.getValue(rownumber, key) == ''){
			if(!inputMsg.match(map[key])) {
				outputMsg += "\t"+map[key]+"\r\n";
			}
		}
	}
	return outputMsg;
}

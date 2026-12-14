var pilotRequestObj = new Object();
var needconfirm;
var msg;

function checkRequiredFields(){
	var pilotRequestListId = sapphire.page.getKeyId1().replace(/%3B/g, "','").replace(/;/g, "','");
	addField (document.getElementById('submitdata'), 'hidden', 'action_keyid1', sapphire.page.getKeyId1(), 'action_keyid1');
	var sPilotRequestSent = '';
	if(sapphire.page.getPageType() == 0){
		sPilotRequestSent= sapphire.page.list.getSelectedValue('pilotrequestsent');
	}else {
		sPilotRequestSent= sapphire.page.maint.getSelectedColumnValue('pilotrequestsent');

	}

	//sapphire.alert('test2: ' + pilotRequestListId);

	sSQL = "select pil.u_pilotrequestid, pil.pilotrequestdesc, pil.brand, pil.udrivecode, pil.country, pil.neck, pil.neckcomment, pil.volume, pil.testobjective, pil.weight, pil.material, "+
			"u_injctiontrialid, injection.stackingreference as injectionstackingreference, injection.packagingtype as injectionpackagingtype, injection.stackingcomment as injectionstackingcomment, "+
			"u_blowingtrialid, blowing.blowingmachine as blowingmachine, blowing.color as blowingcolor, blowing.brimfullvolume as blowingbrimfullvolume, blowing.fillinglevel as blowingfillinglevel, "+
			"u_bottletrialid, bottle.bottlemachine as bottlemachine, bottle.brimfullvolume as bottlebrimfullvolume, bottle.fillinglevel as bottlefillinglevel, "+
			"u_captrialid, cap.captype as captype, cap.supplier as capsupplier, cap.other as capother, cap.othercomment as capothercomment, cap.cappingcondition as cappingcondition, "+
			"u_pallettrialid, pallet.pallettypetest as pallettypetest, pallet.captype as palletcaptype, pallet.requesttype as palletrequesttype, pallet.fillinglevel as palletfillinglevel, pallet.palletnumber as palletpalletnumber, pallet.shrinkwrapfilm as palletshrinkwrapfilm, pallet.thicknesswrappingfilm as palletthicknesswrappingfilm, pallet.widthwrappingfilm as palletwidthwrappingfilm, "+
			"u_expetrialid, expedition.contactid as expeditioncontactid, "+
			"u_injectionrefid, ir.quantityforprod, ir.quantityformaterial, ir.quantityforparts, ir.samplingpoint, "+
			"u_injrfmaterialid, im.injrfmaterialdesc, im.dosage, "+
			"u_printing3did, printing3d.volume volume3d, printing3d.printing3dmachine, printing3d.numberofelement "+
			"from u_pilotrequest pil "+
			"left join u_injctiontrial injection on injection.pilotrequestid = pil.u_pilotrequestid "+
			"left join u_injectionref ir on ir.injctiontrialid =  injection.u_injctiontrialid "+
			"left join u_injrfmaterial im on ir.u_injectionrefid = im.injectionrefid "+
			"left join u_blowingtrial blowing on blowing.pilotrequestid = pil.u_pilotrequestid "+
			"left join u_bottletrial bottle on bottle.pilotrequestid = pil.u_pilotrequestid "+
			"left join u_captrial cap on cap.pilotrequestid = pil.u_pilotrequestid "+
			"left join u_pallettrial pallet on pallet.pilotrequestid = pil.u_pilotrequestid "+
			"left join u_expetrial expedition on expedition.pilotrequestid = pil.u_pilotrequestid "+
			"left join u_printing3d printing3d on printing3d.pilotrequestid = pil.u_pilotrequestid "+
			"where u_pilotrequestid IN ('"+pilotRequestListId+"') order by u_pilotrequestid ";
	if (sPilotRequestSent.indexOf('Y')>-1){
		var confirmDialog = sapphire.ui.dialog.confirm( sapphire.translate('At Least one Pilot Request sent'), sapphire.translate('Would you like to send a new email notification ?') );
		confirmDialog.yescallback = function(){
				addField (document.getElementById('submitdata'), 'hidden', 'action_confirmsent', "Y", 'action_confirmsent');
				sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'intermediate', {'sql': sSQL}, true, true, 'executeNotOK');
				if (needconfirm){
					var outputMsg = "One or more of the selected Pilot Requests is incomplete. Please below the missing information :\r\n";
					outputMsg += msg + "\r\nAre you sure you want to continue?"
					pilotRequestObj = new Object();
					if(confirm(outputMsg)){
						continueProcess();
					}
				}
				else {
					continueProcess();
				}
		};
		confirmDialog.nocallback = function() {
			addField(document.getElementById('submitdata'), 'hidden', 'action_confirmsent', "N", 'action_confirmsent');
			sapphire.ajax.callClass( 'sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'intermediate', { 'sql' : sSQL }, true, true, 'executeNotOK');

			if (needconfirm) {
				var outputMsg = "One or more of the selected Pilot Requests is incomplete. Please below the missing information :\r\n";
				outputMsg += msg + "\r\nAre you sure you want to continue?"
				pilotRequestObj = new Object();
				if (confirm(outputMsg)) {
					continueProcess();
				}
			} else {
				continueProcess();
			}
		};
	}else{
		sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'intermediate', {'sql': sSQL}, true, true, 'executeNotOK');
		if (needconfirm){
			var outputMsg = "One or more of the selected Pilot Requests is incomplete. Please below the missing information :\r\n";
			outputMsg += msg + "\r\nAre you sure you want to continue?"
			pilotRequestObj = new Object();
			if(confirm(outputMsg)){
				continueProcess();
			}
		}else {
			continueProcess();
		}
	}
}

function intermediate(dataset){
	var outputMsg = testt (dataset,"notok");
	if(outputMsg.length > 0){
		msg=outputMsg;
		needconfirm=true;
	}
	else{
		needconfirm=false;
	}
}

function testt(dataset,errmsg){

	var error = false;
	var outputMsg = "";
	var requestsObject = new Object();
	var check=true;

	var previousPilotRequest = "";
	var icount=0;
	while (icount<dataset.length){
		var currentPilotRequest = dataset[icount].u_pilotrequestid;
		requestsObject[currentPilotRequest] = "";

		if(previousPilotRequest != currentPilotRequest){
			previousPilotRequest = currentPilotRequest;
		}

		var prMap = {"pilotrequestdesc":"Description", "brand":"Brand", "udrivecode":"Project Code (uDrive)", "country":"Country","neck":"Neck","volume":"Volume (cl)","testobjective":"Test Objective","weight":"Weight (g)","material":"Material"};
		requestsObject[currentPilotRequest] += checkFieldss(prMap, dataset, icount);

		if(dataset[icount].neck == 'Other' && dataset[icount].neckcomment == ""){
			requestsObject[currentPilotRequest] += "\tNeck Comment\r\n";
		}
		//INJECTION
		if(dataset[icount].u_injctiontrialid != ''){
			var injectionMap = {"injectionstackingreference":"Stacking Reference",
					"injectionpackagingtype":"Packaging Type"};
			requestsObject[currentPilotRequest] += checkFieldss(injectionMap, dataset, icount);

			if(dataset[icount].injectionstackingreference == 'Y' && dataset[icount].injectionstackingcomment == ""){
				requestsObject[currentPilotRequest] += "\tStacking Comment\r\n";
			}
			var inext=icount+1
			//INJECTION REFERENCE
			var previousInjectionref = "";
			while (inext>icount){
				var currentInjectionref=dataset[icount].u_injectionrefid;
				if( currentInjectionref!= '' & currentInjectionref!=previousInjectionref){
					var injectionReference = {"quantityforprod":"Quantity for production",
							"quantityformaterial":"Material Sampling",
							"quantityforparts":"Sampling Quantity for Parts",
							"samplingpoint":"Sampling Point"};
					requestsObject[currentPilotRequest] += checkFieldsUniques(injectionReference, dataset, icount, requestsObject[currentPilotRequest]);
					//alert (requestsObject[currentPilotRequest]);
					previousInjectionref=currentInjectionref
				}
				//INJECTION REFERENCE MATERIAL
				if(dataset[icount].u_injrfmaterialid != ''){
					var injectionReferenceMaterial = {"injrfmaterialdesc":"Material",
							"dosage":"Dosage (%)"};
							//alert("injection ref mat after");

					requestsObject[currentPilotRequest] += checkFieldsUniques(injectionReferenceMaterial, dataset, icount, requestsObject[currentPilotRequest]);
					//alert (requestsObject[currentPilotRequest]);
				}
				if(inext<dataset.length && dataset[icount].u_injctiontrialid == dataset[inext].u_injctiontrialid){//inext<dataset.getRowCount() && dataset.getValue(icount, "u_injctiontrialid") == dataset.getValue(inext, "u_injctiontrialid" )){//dataset[icount].u_injctiontrialid == dataset[inext].u_injctiontrialid){
					icount++;
					inext++;
				}
				else inext=icount;

			}
		}
		//BLOWING
		if(dataset[icount].u_blowingtrialid != ''){
			var blowingMap = {"blowingmachine":"Blowing Machine (Blowing)",
					"blowingcolor":"Color",
					"blowingbrimfullvolume":"Brim full volume (cc)",
					"blowingfillinglevel":"Filling Level (mm)"};
			requestsObject[currentPilotRequest] += checkFieldss(blowingMap, dataset, icount);
		}

		//CAP
		if(dataset[icount].u_captrialid != ''){
			var capMap = {"captype":"Cap Type",
					"capsupplier":"Supplier",
					"cappingcondition" : "Capping Condition"};
			requestsObject[currentPilotRequest] += checkFieldss(capMap, dataset, icount);

			if(dataset[icount].capother == 'Y' && dataset[icount].capothercomment == ""){
				requestsObject[currentPilotRequest] += "\tOther Comment\r\n";
			}
		}

		//BOTTLE
		if(dataset[icount].u_bottletrialid != ''){
			var bottleMap = {"bottlemachine":"Blowing Machine (Bottle)",
					"bottlebrimfullvolume":"Brim full volume (cc)",
					"bottlefillinglevel":"Filling Level (mm)"};
			requestsObject[currentPilotRequest] += checkFieldss(bottleMap, dataset, icount);
		}

		//PALLET
		if(dataset[icount].u_pallettrialid != ''){
			var palletMap = {"pallettypetest":"Pallet Type Test",
					"palletcaptype":"Cap Type",
					"palletrequesttype":"Request Type",
					"palletfillinglevel":"Filling Level (mm)",
					"palletpalletnumber":"Number"};
			requestsObject[currentPilotRequest] += checkFieldss(palletMap, dataset, icount);

			if(dataset[icount].palletshrinkwrapfilm == 'Y' && dataset[icount].palletthicknesswrappingfilm == ""){
				requestsObject[currentPilotRequest] += "\tThickness\r\n";
			}
			if(dataset[icount].palletshrinkwrapfilm == 'Y' && dataset[icount].widthwrappingfilm == ""){
				requestsObject[currentPilotRequest] += "\tWidth\r\n";
			}
		}

		//EXPEDITION
		if(dataset[icount].u_expetrialid != ''){
			var expeditionMap = {"expeditioncontactid":"Contact ID"};
			requestsObject[currentPilotRequest] += checkFieldss(expeditionMap, dataset, icount);
		}


		//PRINTING3D
	    if(dataset[icount].u_printing3did != ''){
            var printing3dgMap = {"printing3dmachine":"3d Printing Machine",
            		             "numberofelement":"Number Of Element ",
            				     "volume3d":"Volume (cc) "};
            requestsObject[currentPilotRequest] += checkFieldss(printing3dgMap, dataset, icount);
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
	//alert('outputMsg: ' + outputMsg);
}

function checkFieldss(map, dataset, rownumber){

	var outputMsg = "";
	for ( var key in map) {
		if(key == "pilotrequestdesc")
		if(dataset[rownumber].pilotrequestdesc == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "brand")
		if(dataset[rownumber].brand == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}

		if(key == "udrivecode")
		if(dataset[rownumber].udrivecode == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "country")
		if(dataset[rownumber].country == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "neck")
		if(dataset[rownumber].neck == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "volume")
		if(dataset[rownumber].volume == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "testobjective")
		if(dataset[rownumber].testobjective == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "weight")
		if(dataset[rownumber].weight == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}

		if(key == "material")
		if(dataset[rownumber].material == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "injectionstackingreference")
		if(dataset[rownumber].injectionstackingreference == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "injectionpackagingtype")
		if(dataset[rownumber].injectionpackagingtype == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "blowingmachine")
		if(dataset[rownumber].blowingmachine == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "blowingcolor")
		if(dataset[rownumber].blowingcolor == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "blowingbrimfullvolume")
		if(dataset[rownumber].blowingbrimfullvolume == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "blowingfillinglevel")
		if(dataset[rownumber].blowingfillinglevel == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "captype")
		if(dataset[rownumber].captype == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "capsupplier")
		if(dataset[rownumber].capsupplier == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "cappingcondition")
		if(dataset[rownumber].cappingcondition == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "bottlemachine")
		if(dataset[rownumber].bottlemachine == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "bottlebrimfullvolume")
		if(dataset[rownumber].bottlebrimfullvolume == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "bottlefillinglevel")
		if(dataset[rownumber].bottlefillinglevel == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "pallettypetest")
		if(dataset[rownumber].pallettypetest == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "palletcaptype")
		if(dataset[rownumber].palletcaptype == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "palletrequesttype")
		if(dataset[rownumber].palletrequesttype == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "palletfillinglevel")
		if(dataset[rownumber].palletfillinglevel == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "palletpalletnumber")
		if(dataset[rownumber].palletpalletnumber == ""){
			outputMsg += "\t"+map[key]+"\r\n";
		}
		if(key == "printing3dmachine")
        if(dataset[rownumber].printing3dmachine == ""){
        	outputMsg += "\t"+map[key]+"\r\n";
        }
        if(key == "numberofelement")
        if(dataset[rownumber].numberofelement == ""){
            outputMsg += "\t"+map[key]+"\r\n";
        }
        if(key == "volume3d")
        if(dataset[rownumber].volume3d == ""){
            outputMsg += "\t"+map[key]+"\r\n";
        }
	}
	return outputMsg;
}


function checkFieldsUniques(map, dataset, rownumber,inputMsg){

	var outputMsg = "";

	for ( var key in map) {
		if(dataset[rownumber].key == ''){
			if(!inputMsg.match(map[key])) {
				outputMsg += "\t"+map[key]+"\r\n";
			}
		}
	}
	return outputMsg;
}

function executeNotOK(){
	//sapphire.alert('error BH');
}

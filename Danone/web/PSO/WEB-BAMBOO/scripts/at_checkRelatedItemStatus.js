/**
 *	Project Danoneworld
 *
 *	Description :
 *
 *  Pages:  SampleSearchList, SampleView, BatchMaint
 *
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:00 $
 *
 */

 var msg;
 function allCheckStatus(origine){
   if (origine=="batch"){
     var sSelectedSample = getSelectedColumnValue('sample', 's_sampleid');
   }
   else if (origine == "view"){
   	 var sSelectedSample= top.sapphire.page.maint.getSelectedKeyId1();
   }
   else{
     var sSelectedSample= top.sapphire.page.list.getSelectedKeyId1().replaceAll('%3B',';');
   }

  sSelectedSample=sSelectedSample.replaceAll(";","','");
   sSQL = "select s.s_sampleid, s.samplestatus, b.batchstatus, b.s_batchid, p.u_palletid, p.analyticalstatus, r.s_requestid, r.requeststatus "+
  "from s_sample s "+
  "left join s_batch b on s.batchid=b.s_batchid "+
  "left join u_pallet p on s.u_palletid=p.u_palletid "+
  "left join s_request r on s.requestid=r.s_requestid "+
  "where s.s_sampleid in('"+sSelectedSample+"')";

  sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'intermediate', {'sql': sSQL}, true, true, 'executeNotOK');
  sSelectedSample=sSelectedSample.replaceAll("','",";");
  if (msg=="OK"){
  	if (origine=='batch'){
  		if ( typeof(document.submitdetail.action_sbdetailkeyid1) == 'undefined' ){
			addField (document.submitdetail ,'hidden','action_sbdetailkeyid1',sSelectedSample,'action_sbdetailkeyid1');
		}
		else {
			document.submitdetail.action_sbdetailkeyid1.value = sSelectedSample;
		}
  	}
  	else{
	  	var Form = document.forms['submitdata'];
	   	if ( typeof(Form.action_keyid1) == 'undefined' ) {
	   		addField (Form ,'hidden','action_keyid1',sSelectedSample,'action_keyid1');
	   	}
	   	else {
	    	document.submitdata.action_keyid1.value = sSelectedSample;
	    }
	}
    continueProcess();
   }
   else{
     var outputMsg = "One or more of the selected Sample are related to items that are not in the wright status :\r\n";
     outputMsg += msg;
     sapphire.alert(outputMsg);
     return false;
   }
 }

 function intermediate(dataset){
  var outputMsg = test(dataset,"notok");
  if(outputMsg.length > 0){
    msg=outputMsg;
  }
  else{
    msg="OK";
  }
 }

 function test(dataset,errmsg){
   var error = false;
  var outputMsg = "";
  var requestsObject = new Object();
  var check=true;

  var previousSample = "";
  var icount=0;
  while (icount<dataset.length){
    var currentSample = dataset[icount].s_sampleid;
    requestsObject[currentSample] = "";

    if(previousSample != currentSample){
      previousSample = currentSample;
    }

    var prMap = {"samplestatus":"Sample Status"};
    requestsObject[currentSample] += checkFieldss(prMap, dataset, icount);

    //Batch
    if(dataset[icount].s_batchid != ''){
      var batchMap = {"batchstatus":"Batch Status"};
      requestsObject[currentSample] += checkFieldss(batchMap, dataset, icount);
    }

    //Pallet
    if(dataset[icount].u_palletid != ''){
      var palletMap = {"analyticalstatus":"Analytical status"};
      requestsObject[currentSample] += checkFieldss(palletMap, dataset, icount);
    }

    //Request
    if(dataset[icount].s_requestid != ''){
      var requestMap = {"requeststatus":"Request Status"};
      requestsObject[currentSample] += checkFieldss(requestMap, dataset, icount);
    }

    if(requestsObject[currentSample].length > 0){
		outputMsg += "\r\n"+currentSample+"\r\n";
		outputMsg += requestsObject[currentSample];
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
    if(key == "samplestatus")
    if(dataset[rownumber].samplestatus != "Closed"){
      outputMsg += "\t Sample status not in the status Closed \r\n";
    }
    if(key == "batchstatus")
    if(dataset[rownumber].batchstatus != "IP" && dataset[rownumber].batchstatus != "AD" && dataset[rownumber].batchstatus != "PA"){
      outputMsg += "\t Batch status not in the status In Progress, Awaiting Decision or Pending Approval \r\n";
    }
    if(key == "analyticalstatus")
    if(dataset[rownumber].analyticalstatus != "IP" && dataset[rownumber].analyticalstatus != "AD"){
      outputMsg += "\t Pallet status not in the status In Progress or Awaiting Decision  \r\n";
    }
    if(key == "requeststatus")
    if(dataset[rownumber].requeststatus != "Completed" && dataset[rownumber].requeststatus != "InProgress"){
      outputMsg += "\t Request status not in the status In Progress or Completed \r\n";
    }
  }
  return outputMsg;
}

function executeNotOK(){
	//sapphire.alert('error BH');
}
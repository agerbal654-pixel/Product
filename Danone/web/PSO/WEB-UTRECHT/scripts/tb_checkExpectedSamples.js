/**
 * @author maennami
 * @version 10/10/2015
 * @description Only Expected Samples and display message Warning: Are you OK to change sample status to ‘Directly to lab?"
 * <BR>Web Page : SampleCALIReceptList
 */

/*
 * this function is for the first validation in buton Directly Sent to External Lab in page SampleCALIReceptList
 * */
function doCheckSampleSatutExpected(){
	
	
	
	var itemsselected = getSelectedIds();
	if(itemsselected == ''){
        sapphire.ui.dialog.alert('Select at least one item.');
        return false;
	}
	
	
	 var sCaliStatus = sapphire.page.list.getSelectedValue('u_cali_status','').split('%3B');

     document.submitdata.action_keyid1.value = itemsselected.replaceAll('%3B',';');
     
     var statutOK = true;
     for(var i=0;i<sCaliStatus.length;i++){
    	 if(sCaliStatus[i]!='Expected'){
             statutOK = false;  
       }
    }

    if (!statutOK){ 
         
         sapphire.ui.dialog.alert("Only Expected Samples can be marked ‘Directly to lab’.");
        
         return false;
         
         
    }
    return(statutOK);
	
}

/*
 * this function is for the second validation in buton Directly Sent to External Lab in page SampleCALIReceptList
 * */
function doDisplayConfirmForOk(){
	
	
	 var returnvalue = true;
	
	
	
	if (confirm("Warning: Are you OK to change sample status to ‘Directly to lab’?")==true){
		returnvalue= true;
	}else{
		returnvalue= false;
	}
	
	
	
	
	return returnvalue;
	
	
}




/*
 * this function is for the first validation in buton Reconciliation to do and Reconciliation done in page SampleCALIReceptList
 * */
function doCheckSampleSatutReceived(){
	
	
	
	var itemsselected = getSelectedIds();
	if(itemsselected == ''){
        sapphire.ui.dialog.alert('Select at least one item.');
        return false;
	}
	
	
	 var sCaliStatus = sapphire.page.list.getSelectedValue('u_cali_status','').split('%3B');

     document.submitdata.action_keyid1.value = itemsselected.replaceAll('%3B',';');
     
     var statutOK = true;
     for(var i=0;i<sCaliStatus.length;i++){
    	 if(sCaliStatus[i]!='Received'){
             statutOK = false;  
       }
    }

    if (!statutOK){ 
         
         sapphire.ui.dialog.alert("Only Received Samples marked ‘Sent for Reconciliation’.");
        
         return false;
         
         
    }
    return(statutOK);
	
}


/*
 * this function is for the first validation in buton Unmark Sent for reconciliation  in page SampleCALIReceptList
 * */
function doCheckSampleSatutReceivedForUSFR(){
	
	
	
	var itemsselected = getSelectedIds();
	if(itemsselected == ''){
        sapphire.ui.dialog.alert('Select at least one item.');
        return false;
	}  
	
	
	 var sCaliStatus = sapphire.page.list.getSelectedValue('u_cali_status','').split('%3B');

     document.submitdata.action_keyid1.value = itemsselected.replaceAll('%3B',';');
     
     var statutOK = true;
     for(var i=0;i<sCaliStatus.length;i++){
    	 if(sCaliStatus[i]!='Received'){
             statutOK = false;  
       }
    }

    if (!statutOK){ 
         
         sapphire.ui.dialog.alert("Only Received Samples can be Unmarked Sent for Reconciliation.");
        
         return false;
         
         
    }
    return(statutOK);
	
}




 




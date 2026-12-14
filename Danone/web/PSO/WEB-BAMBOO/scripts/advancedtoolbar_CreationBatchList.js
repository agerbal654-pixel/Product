function batchSampleValidation(){

	var batchlimitpalet= sapphire.page.list.getSelectedValue('batchlimitpalet').split('%3B')[0];
	var batchlimitsample= sapphire.page.list.getSelectedValue('batchlimitsample').split('%3B')[0];
	var noofbatchsample= sapphire.page.list.getSelectedValue('S').split('%3B');
	var noofbatchpallet= sapphire.page.list.getSelectedValue('P').split('%3B');
	var selectionCount=sapphire.page.list.getSelectedValue('s_batchid').split('%3B').length;
	
		
	if(batchlimitpalet=="" || batchlimitsample=="" || batchlimitsample==null || batchlimitpalet==null){
		sapphire.alert("Error -  Check the Variable BAMBOO BatchLimitSample and BatchLimitPalet");
		return false;
	} else {
		for(var i=0; i<selectionCount; i++){
			if(parseInt(noofbatchpallet[i])>parseInt(batchlimitpalet)){
				
				sapphire.alert("Error -  At least one of batch selected have more pallets to display this page. Please use the Edit Only button");
				return false;
			}
			else if(parseInt(noofbatchsample[i])>parseInt(batchlimitsample)){
				
				
				sapphire.alert("Error -  At least one of batch selected have more samples to display this pages. Please use the Edit Only button");
				return false;
				
			}
			else {
				
				return true;
			}
			
			
		}
		
		
		
		
	}

}
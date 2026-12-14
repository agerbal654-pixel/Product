function ExpectedDueDate(){

	if(typeof(document.maint_iframe)=='undefined'){
		var root = document.sdiedit;
	}
	else{
		var root = document.maint_iframe.sdiedit;
	}
	var nbrows = root.__pr_rows.value;

	if(typeof(nbrows)!='undefined'){
		for(var i = 0; i <nbrows; i++){
			var dueDate = eval('root.pr'+i+'_duedt.value');
			if(dueDate!=''){
				var expectedDueDate = eval('root.pr'+i+'_u_expectedduedate');
				expectedDueDate.value = dueDate;
				expectedDueDate.fireEvent('onchange');
			}
		}
	}
}
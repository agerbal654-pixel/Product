sapphire.events.attachEvent(this,'onload',onSampleCreation);

//WARNING : Be sure that the default value of the fiel createdt is set to N on the form where sample are added

function onSampleCreation(){
	var root = document.sdiedit;
	var nbrows = root.__pr_rows.value;
	if (root.mode.value == 'Add'){
	for(var boucle = 0; boucle <nbrows; boucle++){
			eval('root.pr'+boucle+'_u_localtime.value=root.pr'+boucle+'_createdt.value');
			eval('root.pr'+boucle+'_u_localtime.fireEvent("onchange")');
		}

	}

}




sapphire.events.registerLoadListener(setBatchId, false);
sapphire.events.registerLoadListener(setPalletId, false);
sapphire.events.registerLoadListener(setProductId, false);
sapphire.events.registerLoadListener(setControlPointID, false);
sapphire.events.registerLoadListener(setProductionLineID, false);

function setBatchId(){

	if(top.sapphire.page.request.data.batchid){
		var root = document.sdiedit;
		var nbrows = sapphire.page.maint.getRowCount();
		if (root.mode.value == 'Add'){
			for(var boucle = 0; boucle <nbrows; boucle++){
				var element = eval('root.pr'+boucle+'_batchid');
				element.value = top.sapphire.page.request.data.batchid;
				sapphire.events.fireEvent(element, 'onchange');
			}
		}
	}
}


function setControlPointID(){

	//sapphire.ui.dialog.alert("top.sapphire.page.request.data.productid == "+top.sapphire.page.request.data.productid);

	if(top.sapphire.page.request.data.controlpointid){

		var root = document.sdiedit;
		var nbrows = sapphire.page.maint.getRowCount();

		if (root.mode.value == 'Add'){
			for(var boucle = 0; boucle <nbrows; boucle++){
				var element = eval('root.pr'+boucle+'_samplepointid');
				element.value = top.sapphire.page.request.data.controlpointid;
				sapphire.events.fireEvent(element, 'onchange');
			}
		}
	}

}


function setProductionLineID(){


	if(top.sapphire.page.request.data.productionline){

		var root = document.sdiedit;
		var nbrows = sapphire.page.maint.getRowCount();

		if (root.mode.value == 'Add'){
			for(var boucle = 0; boucle <nbrows; boucle++){
				var element = eval('root.pr'+boucle+'_productionline');
				element.value = top.sapphire.page.request.data.productionline;
				sapphire.events.fireEvent(element, 'onchange');
			}
		}
	}




}


function setProductId(){

	//sapphire.ui.dialog.alert("top.sapphire.page.request.data.productid == "+top.sapphire.page.request.data.productid);



	if(top.sapphire.page.request.data.productid){

		var root = document.sdiedit;
		var nbrows = sapphire.page.maint.getRowCount();

		if (root.mode.value == 'Add'){
			for(var boucle = 0; boucle <nbrows; boucle++){
				var element = eval('root.pr'+boucle+'_productid');
				element.value = top.sapphire.page.request.data.productid;
				sapphire.events.fireEvent(element, 'onchange');
			}
		}
	}

}

function setPalletId(){

	if(top.sapphire.page.request.data.u_palletid){
		var root = document.sdiedit;
		var nbrows = sapphire.page.maint.getRowCount();
		if (root.mode.value == 'Add'){
			for(var boucle = 0; boucle <nbrows; boucle++){
				var element = eval('root.pr'+boucle+'_u_palletid');
				element.value = top.sapphire.page.request.data.u_palletid;
				sapphire.events.fireEvent(element, 'onchange');
			}
		}
	}
}





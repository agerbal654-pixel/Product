function initFields(){


	if(typeof(document.maint_iframe)=='undefined'){
		var root = document.sdiedit;
	}
	else{
		var root = document.maint_iframe.sdiedit;
	}
	var nbrows = root.__pr_rows.value;

	//alert('sdc: ' + root.sdcid.value);

	if(root.sdcid.value=='Sample'){		
		
	     // Get field from URL
	     var field = "";
	     var url = top.document.location.href;
	     var tabURL = url.split("?");
	     var tabParametres = tabURL[1].split("&");
	     for(var k = 0; k < tabParametres.length; k++){
	          var tabParamValue = tabParametres[k].split("=");
	          if(eval("tabParamValue[0] == 'field'")){
	               field = tabParamValue[1];
	          }
	     }

	     // Get Value from URL
	     var value = "";
	     var url = top.document.location.href;
	     var tabURL = url.split("?");
	     var tabParametres = tabURL[1].split("&");
	     for(var k = 0; k < tabParametres.length; k++){
	          var tabParamValue = tabParametres[k].split("=");
	          if(eval("tabParamValue[0] == 'value'")){
	               value = tabParamValue[1];
	          }
	     }

		var keyid1="";
		//fill field keyid1...
		if (root.mode.value == 'Add'){
		for(var i = 0; i <nbrows; i++){
				eval('root.pr'+i+'_u_localtime.value=root.pr'+i+'_createdtw.value');
				eval('sapphire.events.fireEvent(root.pr'+i+'_u_localtime, "onchange")');
				if(field!='' && typeof(eval('root.pr' + i + '_' + field))!='undefined'){
					if(eval('root.pr' + i + '_' + field + '.value == ""')){
			    		eval('root.pr' + i + '_' + field + '.value = "' + value + '"');
		     		}
				}

			}
		}
	}
	else{
		if (root.mode.value == 'Add'){
			//alert('add request');
			
		for(var i = 0; i <nbrows; i++){
			
				eval('root.pr'+i+'_u_localtime.value=root.pr'+i+'_createdtw.value');
				eval('sapphire.events.fireEvent(root.pr'+i+'_u_localtime, "onchange")');
				
				
			
			}
		}
	}
	return true;
}
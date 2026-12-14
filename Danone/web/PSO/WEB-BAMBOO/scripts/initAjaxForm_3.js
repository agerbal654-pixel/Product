

function initAjaxForm_3(){



	try{

	var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;

	//if(nbrows>1){

		var keyid1list = '';

		for(i=0; i<nbrows; i++){

			var statuttest = eval('document.maint_iframe.sdiedit.pr'+i+'_status').value;

			if( statuttest=='Discarded'){
				keyid1list += ";"+ eval("document.maint_iframe.sdiedit.pr"+i+"_u_eventid.value");
			}

			//keyid1list += ";"+ eval("document.maint_iframe.sdiedit.pr"+i+"_u_eventid.value");
		}



		var elt = document.getElementById("ajaxForm").keyid2;
  		elt.value = keyid1list.substring(1);

	//}

  	}
  	catch(e){
  	}

	return true;
}
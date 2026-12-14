window.attachEvent("onload",initAddSampleTemplate);

function initAddSampleTemplate(){

		var request="";
		/*
        var url = top.document.location.href;
        var tabURL = url.split("?");
        var tabParametres = tabURL[1].split("&");
        for(var k = 0; k < tabParametres.length; k++){

          var tabParamValue = tabParametres[k].split("=");
          if(tabParamValue[0] == 'requesttemplateid'){
              request = tabParamValue[1];
			}
		}*/
        
        request=top.document.submitdata.action_requesttemplateid.value;
      
		//submitdata
		var FormId = 'submitdata';
        var Form = parent.document.forms[FormId];

	    if ( typeof(Form.action_requesttemplateid) == 'undefined' ){
     		addField (Form,'hidden','action_requesttemplateid',request,'action_requesttemplateid');
      	}
      	else{
            Form.action_requesttemplateid.value = request;
      	}
		if(document.submitdetail.waslastsavesuccessful.value=='yes'){

			var s_sampleid = document.submitdetail.keyid1.value;

		    if ( typeof(Form.action_s_sampleid) == 'undefined' ){
				var input = parent.document.createElement('INPUT');
				input.type = 'hidden';
				input.name = 'action_s_sampleid';
				input.value = s_sampleid;
				input.id = 'action_s_sampleid';
				Form.appendChild(input);
	      	}
			parent.actionbuttonscript('Sample', 'advancedtoolbar', 'AddSDI', 'submitdata', '', '', 'getAndSetAtLeastOneSelectionForACB("submitdata")', '', '');
		}
}
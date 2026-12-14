function initReplicate(){

	var keyid1=0;
	var paramlistid=1;
	var paramlistversionid=2;
	var variantid=3;
	var dataset=4;
	var paramid=5;
	var paramtype=6;
	var replicateid=7;

	var info = getSelectedDataitems();
	alert(info);
	if(info == ''){
		top.showMessage(top.selectAtleastOneItemMsg);
		return false;
	}
	else{
		var newTab = new Array();
		var tabItems = info.split("%3B");
		var tabInfo = tabItems[0].split(';');
		if(tabInfo.length!=8){
			top.showMessage('Function error.');
			return false;
		}
		else{
			for(i=0;i<tabInfo.length;i++){
				for(j=0;j<tabItems.length;j++){
				var tabInfo2 = tabItems[j].split(';');
					if(j==0){
						newTab[i]=tabInfo2[i];
					}
					else{
						newTab[i]+=';'+tabInfo2[i];
					}
				}
			}

			//fill field keyid1...
			if (typeof(document.submitdata.action_keyid1) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_keyid1', '', 'action_keyid1');
			}
			document.submitdata.action_keyid1.value = newTab[keyid1];

			//fill field paramlistid...
			if (typeof(document.submitdata.action_paramlistid) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_paramlistid', '', 'action_paramlistid');
			}
			document.submitdata.action_paramlistid.value = newTab[paramlistid];

			//fill field paramlistversionid...
			if (typeof(document.submitdata.action_paramlistversionid) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_paramlistversionid', '', 'action_paramlistversionid');
			}
			document.submitdata.action_paramlistversionid.value = newTab[paramlistversionid];

			//fill field variantid...
			if (typeof(document.submitdata.action_variantid) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_variantid', '', 'action_variantid');
			}
			document.submitdata.action_variantid.value = newTab[variantid];

			//fill field dataset...
			if (typeof(document.submitdata.action_dataset) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_dataset', '', 'action_dataset');
			}
			document.submitdata.action_dataset.value = newTab[dataset];

			//fill field paramid...
			if (typeof(document.submitdata.action_paramid) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_paramid', '', 'action_paramid');
			}
			document.submitdata.action_paramid.value = newTab[paramid];

			//fill field paramtype...
			if (typeof(document.submitdata.action_paramtype) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_paramtype', '', 'action_paramtype');
			}
			document.submitdata.action_paramtype.value = newTab[paramtype];

			//fill field replicateid...
			if (typeof(document.submitdata.action_replicateid) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_replicateid', '', 'action_replicateid');
			}
			document.submitdata.action_replicateid.value = newTab[replicateid];

			//fill field sdcid...
			if (typeof(document.submitdata.action_sdcid) == 'undefined'){
			    addField (document.getElementById('submitdata'), 'hidden', 'action_sdcid', '', 'action_sdcid');
			}
			document.submitdata.action_sdcid.value = 'Sample';

			return true;
		}
	}
}
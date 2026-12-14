sapphire.events.attachEvent(this,'onload', onLoadRequesterSite);
function onLoadRequesterSite(){
var nbrows = document.sdiedit.__pr_rows.value;
var root = document.sdiedit;
	for(var i = 0; i <nbrows; i++){
		var currentStatus = eval('root.pr'+i+'_requeststatus');
		currentStatus.disabled=true;
		/*eval ('root.pr'+i+'_requeststatus_img.style.display="none"');*/
	}
	if (root.mode.value != 'Add'){
		for(var i = 0; i <nbrows; i++){
			eval ('root.pr'+i+'_u_requester_site.className="mandatoryfield"');
			if(document.submitdetail.waslastsavesuccessful.value=='no'){
				var databaseStatus = eval ('root.pr'+i+'_databasestatus');
				var currentStatus = eval ('root.pr'+i+'_requeststatus');
				if(databaseStatus.value!=currentStatus.value && currentStatus.value=='Confirmed'){
					eval ('root.pr'+i+'_u_confirmed_by.value=\'\'');
					eval ('root.pr'+i+'_u_confirmed_date.value=\'\'');
					currentStatus.value=databaseStatus.value;
					currentStatus.fireEvent('onchange');

					//Recipient site
					var recipientSite = eval('root.pr'+i+'_u_recipient_site');
					var img = eval ('pr'+i+'_u_recipient_site_img');
					img.style.display="block";
					recipientSite.disabled=false;

					//Requester contact
					var requesterContact = eval('root.pr'+i+'_u_requester_contact');
					var img2 = eval ('pr'+i+'_u_requester_contact_img');
					img2.style.display="block";
					requesterContact.disabled=false;
				}
				else if(databaseStatus.value!=currentStatus.value && databaseStatus.value!=''){
					currentStatus.value = databaseStatus.value;
					currentStatus.fireEvent('onchange');
				}
			}
			if(document.submitdetail.waslastsavesuccessful.value!='no'){
				var databaseStatus = eval ('root.pr'+i+'_databasestatus');
				var currentStatus = eval ('root.pr'+i+'_requeststatus');
				if(databaseStatus.value!=currentStatus.value && currentStatus.value=='Confirmed' && databaseStatus.value!=''){
					eval ('root.pr'+i+'_u_confirmed_by.value=\'\'');
					eval ('root.pr'+i+'_u_confirmed_date.value=\'\'');
				}
				else if(databaseStatus.value!=currentStatus.value && databaseStatus.value!=''){
					currentStatus.value = databaseStatus.value;
					currentStatus.fireEvent('onchange');
				}
			}
		}
	}
}
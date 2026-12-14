sapphire.events.attachEvent(this,'onload',localTimeZone);

function localTimeZone(){
var keyid1="";
var root = document.sdiedit;
var nbrows = root.__pr_rows.value;

	//fill field keyid1...
	if (root.mode.value == 'Add'){
		for(var i = 0; i <nbrows; i++){
			
			eval('root.pr'+i+'_u_localtime.value=root.pr'+i+'_createdtw.value');
			eval('sapphire.events.fireEvent(root.pr'+i+'_u_localtime, "onchange")');
		}
	}
	else{
		for(var i = 0; i <nbrows; i++){
			var status = eval('root.pr'+i+'_requeststatus.value');
			if(status!='Planned' && status!='Initial'){
				//Recipient site
				var recipientSite = eval('root.pr'+i+'_u_recipient_site');
				var img = eval ('pr'+i+'_u_recipient_site_img');
				img.style.display="none";
				recipientSite.disabled=true;

				//Requester contact
				var requesterContact = eval('root.pr'+i+'_u_requester_contact');
				var img2 = eval ('pr'+i+'_u_requester_contact_img');
				img2.style.display="none";
				requesterContact.disabled=true;
			}
		}
	}
}
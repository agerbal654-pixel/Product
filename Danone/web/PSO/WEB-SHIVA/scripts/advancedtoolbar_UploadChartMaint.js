/**
 *	Projet SHIVA
 *
 *	Description : Script permettant initial les valeurs des champs note et location avant le sauvegarde. eviter les characteres vide
 *
 *  Page:
 *	Button: Save
 *
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:03 $
 *
 */

 function initSaveUploadChart(){

	 if(preSave()){

			var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;

			for (var i=0;i<nbrows;i++){

					var note=eval('document.maint_iframe.sdiedit.pr'+i+'_notes').value;
					var location=eval('document.maint_iframe.sdiedit.pr'+i+'_location').value;
					var caracterisation=eval('document.maint_iframe.sdiedit.pr'+i+'_caracterisation').value;
					var caracsouchedate=eval('document.maint_iframe.sdiedit.pr'+i+'_caracsouchedate').value;
					//alert("note avant: " + note );
					note = note.replace(/\r|\n|\r\n/g, " ");
					location = location.replace(/\r|\n|\r\n/g, " ");
					caracterisation = caracterisation.replace(/\r|\n|\r\n/g, " ");
					caracsouchedate = caracsouchedate.replace(/\r|\n|\r\n/g, " ");
					//alert("note apres: " + note );

					eval('document.maint_iframe.sdiedit.pr'+i+'_notes').value = note;
					eval('document.maint_iframe.sdiedit.pr'+i+'_location').value = location;
					eval('document.maint_iframe.sdiedit.pr'+i+'_caracterisation').value = caracterisation;
					eval('document.maint_iframe.sdiedit.pr'+i+'_caracsouchedate').value = caracsouchedate;

					var strainid=parent.document.URL.substring(parent.document.URL.lastIndexOf('=')+1);
					//var keyid1= strainid.replace("%3B",";"); //retourne 004_000;SM1_0002%3BSM1_0003 donc pas ok!
					var keyid1Array= strainid.split("%3B");
					var keyid1="";
					for (i = 0 ;i < keyid1Array.length ; i++) {
						if ( keyid1Array[i].length > 0 ) {
							if(i==0){
								keyid1=keyid1Array[i];
								}
							else{
								keyid1=keyid1+';'+keyid1Array[i];

								}

						}
					}
					addField(document.getElementById('submitdata'), 'hidden', 'action_keyid1', keyid1, 'action_keyid1');
					addField(document.getElementById('submitdata'), 'hidden', 'action_note', note, 'action_note');
					addField(document.getElementById('submitdata'), 'hidden', 'action_location', location, 'action_location');
					addField(document.getElementById('submitdata'), 'hidden', 'action_caracterisation', caracterisation, 'action_caracterisation');
					addField(document.getElementById('submitdata'), 'hidden', 'action_caracsouchedate', caracsouchedate, 'action_caracsouchedate');

					return true;
			}

	}
	else{
		return false;
	}
}

function initSaveUploadChart2(){

	 if(preSave()){

			var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;

			var note = eval('document.maint_iframe.sdiedit.pr0_notes').value;
			var location = eval('document.maint_iframe.sdiedit.pr0_location').value;
			var caracterisation = eval('document.maint_iframe.sdiedit.pr0_caracterisation').value; // we always have only one characterization in this case
			var caracsouchedate = eval('document.maint_iframe.sdiedit.pr0_caracsouchedate').value;
			var strainid = eval('document.maint_iframe.sdiedit.pr0_strainid').value;

			for (var i=1;i<nbrows;i++){

					note += ';'+eval('document.maint_iframe.sdiedit.pr'+i+'_notes').value;
					location += ';'+eval('document.maint_iframe.sdiedit.pr'+i+'_location').value;
					caracsouchedate += ';'+eval('document.maint_iframe.sdiedit.pr'+i+'_caracsouchedate').value;
					strainid += ';'+eval('document.maint_iframe.sdiedit.pr'+i+'_strainid').value;
			}

			addField(document.getElementById('submitdata'), 'hidden', 'action_note', note, 'action_note');
			addField(document.getElementById('submitdata'), 'hidden', 'action_location', location, 'action_location');
			addField(document.getElementById('submitdata'), 'hidden', 'action_caracterisation', caracterisation, 'action_caracterisation');
			addField(document.getElementById('submitdata'), 'hidden', 'action_caracsouchedate', caracsouchedate, 'action_caracsouchedate');
			addField(document.getElementById('submitdata'), 'hidden', 'action_strainid', strainid, 'action_strainid');

			return true;
	}
	else{
		return false;
	}
}

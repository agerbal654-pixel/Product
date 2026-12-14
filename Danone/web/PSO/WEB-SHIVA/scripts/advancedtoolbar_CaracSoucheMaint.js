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

 function initSaveCaracSouche(){

 	if(preSave()){

		var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;

		for (var i=0;i<nbrows;i++){

				var note=eval('document.maint_iframe.sdiedit.pr'+i+'_notes').value;
				var location=eval('document.maint_iframe.sdiedit.pr'+i+'_location').value;

				//alert("note avant: " + note );
				note = note.replace(/\r|\n|\r\n/g, " ");
				location = location.replace(/\r|\n|\r\n/g, " ");
				//alert("note apres: " + note );

				eval('document.maint_iframe.sdiedit.pr'+i+'_notes').value = note;
				eval('document.maint_iframe.sdiedit.pr'+i+'_location').value = location;

				return true;
		}

	}
	else{
		return false;
	}

 }

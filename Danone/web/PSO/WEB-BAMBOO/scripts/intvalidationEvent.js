


/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{
initvalidationEvent : $Date: 2021/07/30 07:15:00 $
This script checks if the fields "Done/Undone" and "comment if undone or cancelled" are not null
when the status is put to "Closed"}


*/

document.write( "<div style=\"display:none\" id=\"validationDiv\"></div>" );


 function initvalidationEvent() {


	var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;

	 var Status="";
	 var doneundone="";
	 var commentdoneundone="";

	/*
	 // si selectionner plusieur event, utiliser JSP pour controler les condicion des sample tous sont closed
	 if(nbrows>1){

	 	var keyid1list = '';

		for(i=0; i<nbrows; i++){

			var statuttest = eval('document.maint_iframe.sdiedit.pr'+i+'_status').value;

			if( statuttest=='Closed'){
				keyid1list += ";"+ eval("document.maint_iframe.sdiedit.pr"+i+"_u_eventid.value");
			}

			//keyid1list += ";"+ eval("document.maint_iframe.sdiedit.pr"+i+"_u_eventid.value");
		}

	 	src = 'rc?command=file&file=WEB-BAMBOO/pages/validerCloseEvent.jsp&param1=' + keyid1list.substring(1) ;
	 	alert('src: ' + src)

		//The adventurous could also use AJAX here.
	 	document.getElementById( "validationDiv" ).innerHTML = "<iframe style=\"display:none\" id=\"validationFrame\" src=\"" + src + "\"></iframe>";


	 }
	*/

	 // verifier tous les condiction

	 for (i=0; i<nbrows ; i++) {

	 	Status = eval("document.maint_iframe.sdiedit.pr"+i+"_status.value");

	    if (Status == 'Closed') {

	    	doneundone = eval("document.maint_iframe.sdiedit.pr"+i+"_done_undone.value");
			commentdoneundone = eval("document.maint_iframe.sdiedit.pr"+i+"_comment_undone.value");

			// 1. si le champ Done/Undone est vide Cloture impossible, message derruer a afficher << Please fill Done Undone field and Comment if nessary
			if (doneundone=="" || doneundone==null || doneundone=='undefined' ) {
				top.showMessage( "Please Fill Done/Undone field and Comment if necessary ");
				return false;
				//break;
			}

			// 2.Si le champ Done Undone = N a Cloture possible si Commentaires non vide.
			else if(doneundone=='N' && commentdoneundone.length==0){
				top.showMessage( "Comment field is required when the event is undone");
				return false;
				//break;
			}

			// 3.Si le champ Done  Undone =  a Cloture possible.
			// faire rien

			// 4.Verifier tous les sample sont closed ou cancelled
			if (typeof(document.maint_iframe.a2_sample) != "undefined"){

                var tab = document.maint_iframe.a2_sample;
                var message = '';
		        var tab_nom =   document.maint_iframe.c1_sample;
		        var listEtat =  new Array();

                //on recupere le numero de colonne du Etat
                var etatColonne = -1;
                for (var j =0;j<tab_nom.length;j++){
                	if(tab_nom[j][0]=='samplestatus'){
						etatColonne =j;
               		}
                }

                for (var i = 0; i<tab.length;i++){

					etatBeCheck = tab[i][etatColonne];

					if(etatBeCheck!='Closed' && (etatBeCheck!='Cancelled')){
                    	top.showMessage("You can not close the event because at least one sample's status is different from 'Closed' or 'Cancelled'") ;
                       	return false;
                    }
				}
			}
		}
		if (Status == 'Discarded'){
		//Vérifier que tous les sample ont un statut Cancelled
			if (typeof(document.maint_iframe.a2_sample) != "undefined"){

                var tab = document.maint_iframe.a2_sample;
                var message = '';
		        var tab_nom =   document.maint_iframe.c1_sample;
		        var listEtat =  new Array();

                //on recupere le numero de colonne du Etat
                var etatColonne = -1;
                for (var j =0;j<tab_nom.length;j++){
                	if(tab_nom[j][0]=='samplestatus'){
						etatColonne =j;
               		}
                }

                for (var i = 0; i<tab.length;i++){

					etatBeCheck = tab[i][etatColonne];

					if(etatBeCheck!='Cancelled'){
                    	top.showMessage("You can not discard the event because at least one sample's status is different from 'Cancelled'") ;
                       	return false;
                    }
				}
			}
		}
	}

	return true;
 }




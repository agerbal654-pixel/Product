
function getColIndex(columnid) {
   if (columnid.length > 0) {
       var columnlist = list_iframe.columnlistmap['list_returncolidlist'].split(';');
       for (i = 0; i < columnlist.length; i++) {
           if (columnlist[i] == columnid) {
               return i;
           }
       }
       return false;
   }
   else {
       return false;
   }
}

/**
creerPar AJ
regarde si u_preparation_status a le bon statut
Le statut peut etre (null) pour le bouton InPreparation
ou In Preparation pour le bouton Ready for lab
ou Ready for lab pour  le bouton Started

Puis il met les keyid1 et batchid dans les champs actions

exemple
checkPreparationStatus('(null)');
checkPreparationStatus('In preparation');
checkPreparationStatus('Ready for lab')
*/
function checkPreparationStatus(unSeulstatut){

	if(!(checkAtleastOneSelected())){
		//top.showMessage('Select at least one item.')
		return false;
	}

	// a retourner
	var les_sampleid='';
	var les_batchid=''; // pour Ready for lab
	var les_u_preparation_status='';

	var indiceColonneSampleid=getColIndex('s_sampleid');
	var indiceColonne_u_preparation_status=getColIndex('u_preparation_status');
	var indiceColonneBatchid=getColIndex('batchid');


	var selectedIds=getSelectedIds();
	var tabLigne=selectedIds.split('%3B');
	for (var numLigne = 0; numLigne < tabLigne.length; numLigne++){
		var ligne =tabLigne[numLigne];
		var tab=ligne.split('|');

		var sampleid=tab[indiceColonneSampleid];
		var batchid=tab[indiceColonneBatchid];

		var u_preparation_status=tab[indiceColonne_u_preparation_status];

		if(u_preparation_status==''){u_preparation_status='(null)';}

		if(!(unSeulstatut==u_preparation_status)){
			var message='';
			if(unSeulstatut=='(null)'){
				message='The preparation status of a selected sample '+sampleid+' is not empty, action abort ';
			}
			if(unSeulstatut=='In preparation'){
				message='The preparation status of a selected sample '+sampleid+' is not In preparation, action abort ';
			}

			if(unSeulstatut=='Ready for lab'){
				message='The preparation status of a selected sample '+sampleid+' is not Ready for lab, action abort ';
			}
			top.showMessage(message);
			return false;
		} // if(!(unSeulstatut==u_preparation_status)){

		les_sampleid	=les_sampleid+';'+sampleid;

		les_batchid		=les_batchid+';'+batchid;
		les_u_preparation_status=les_u_preparation_status+';'+u_preparation_status;

	}

	les_sampleid=les_sampleid.substring(1);
	les_batchid=les_batchid.substring(1);
	les_u_preparation_status=les_u_preparation_status.substring(1);

	var Form = document.forms['submitdata'];

	// copie des champs pour les champs actions

    if ( typeof(Form.action_keyid1) == 'undefined' ) {
    	addField (Form ,'hidden','action_keyid1',les_sampleid,'action_keyid1');
    }else {
           //document.submitdetail.action_keyid1.value = les_sampleid;
           document.submitdata.action_keyid1.value = les_sampleid;
    }
    if ( typeof(Form.action_batchid) == 'undefined' ) {
    	addField (Form ,'hidden','action_batchid',les_batchid,'action_batchid');
    }else {
           document.submitdata.action_batchid.value = les_batchid;
    }

    if ( typeof(Form.action_u_preparation_status) == 'undefined' ) {
    	addField (Form ,'hidden','action_u_preparation_status',les_u_preparation_status,'action_u_preparation_status');
    }else {
           document.submitdata.action_u_preparation_status.value = les_u_preparation_status;
    }

	//initAjaxForm();

    return true;

}

function initAjaxForm(){

	//Add By RM
	try{
		var keyid1 = getSelectedIds();
		var exp = new RegExp("\\|\\|","g");
		var newKey = keyid1.replace(exp, "");
		var tabKeyId1 = newKey.split("%3B");
		var newKeyId1 = "";
		for(i=0;i<tabKeyId1.length;i++){
			if(i==0){
				newKeyId1 = tabKeyId1[i];
			}
			else{
				newKeyId1 += ';'+ tabKeyId1[i];
			}
		}
  		var elt = document.getElementById("ajaxForm").keyid1;
  		elt.value = newKeyId1;
  	}
  	catch(e){
  	}
  	//End Add

}




/**
*  Cr�er par AJ le 28/08/09
* elle ouvre la page PageAOuvrir, et met comme sdcid=Sample&keyid1='+sampleid
* si plusieurs champ retourner le premier dit etre sampleid
*/
function SampleMaintOpen(PageAOuvrir){


	if(!(checkOnlyOneSelected())){
		return false;
	}

	var selectedIds_=getSelectedIds();
	var tab=selectedIds_.split('|');
	var sampleid=tab[0];
	var url ='rc?command=page&page='+PageAOuvrir+'&sdcid=Sample&keyid1='+sampleid;
	fnOpenWindow( url, '', '800', '600', 'scrollbars,resizable' );

	return true;


}


/**
* creer par AJ 18/09/09
* return false si sampleStatus ='Cancelled' ou storagedisposalstatus est vide
* dans la page list remarque getSelectedIds(); retourne  sampleid|samplestatus|storagedisposalstatus%3B
*/
function checkSampleStatusCopy(){
	//checkOnlyOneSelected();

	var selectedIds=getSelectedIds();
	//var selectedIds='sampleid|autre|Marked for Disposal';
	var tabLigne=selectedIds.split('%3B');
	for (var numLigne = 0; numLigne < tabLigne.length; numLigne++){
		var ligne =tabLigne[numLigne];
		var tab=ligne.split('|');
		var sampleid=tab[getColIndex('s_sampleid')];
		var samplestatus=tab[getColIndex('samplestatus')];
		var storagedisposalstatus=tab[getColIndex('storagedisposalstatus')];

		if(samplestatus=='Cancelled'){
			top.showMessage('The status of a selected sample '+sampleid+' is Cancelled, action abort ');
			return false;
		}

		if(storagedisposalstatus=='undefined'){return false;}
		//if(storagedisposalstatus=='(null)'){;return false;}

		if(storagedisposalstatus=='Disposed'){
			top.showMessage('The disposal status of a selected sample '+sampleid+' is Disposed, action abort ');
			return false;
		}
		if(storagedisposalstatus=='Marked for Disposal'){
			top.showMessage('The disposal status of a selected sample '+sampleid+' is Marked for Disposal, action abort ');
			return false;
		}
	}
	return true;

}





/**
* creer par AJ 18/09/09
* return true si sampleStatus ='Cancelled'
* dans la page list on retourne sampleid|samplestatus|storagedisposalstatus
* retourne false  si un des status qui sont selectionnees n'est pas dans la liste lesStatusQuiPassent
* lesStatusQuiPassent status separe par des ;

* exemple checkStatus('expect','Closed;Cancelled')
*/
function checkStatus(expectOuOnly,lesStatusQuiPassent){

	var les_sampleid='';
	var les_samplestatus='';
	var les_storagedisposalstatus='';
	var les_requestid='';
	var les_u_statuspreviewhold='';

	var tabStatusQuiPassent=lesStatusQuiPassent.split(';');
	var expect=false;

	if(expectOuOnly=='except'){
		expect=true;
	}else{
		expect=false;
	}

	var selectedIds=getSelectedIds();

	//selectedIds='sampleid|Closered|'
	var tabLigne=selectedIds.split('%3B');
	for(numLigne=0; numLigne<tabLigne.length; numLigne++){
		var pourContinuer=false;
		var ligne =tabLigne[numLigne];
		var tab=ligne.split('|');

		var sampleid=tab[getColIndex('s_sampleid')];
		var samplestatus=tab[getColIndex('samplestatus')];
		var storagedisposalstatus=tab[getColIndex('storagedisposalstatus')];
		var requestid= tab[getColIndex('requestid')];
		var u_statuspreviewhold=tab[getColIndex('u_statuspreviewhold')];

		les_sampleid		=les_sampleid+';'+sampleid;
		les_samplestatus	=les_samplestatus+';'+samplestatus;
		les_storagedisposalstatus	=les_storagedisposalstatus+';'+storagedisposalstatus;
		les_requestid		=les_requestid+';'+requestid;
		les_u_statuspreviewhold=les_u_statuspreviewhold+';'+u_statuspreviewhold;

		for (var indiceStatu in tabStatusQuiPassent){
			if (samplestatus==tabStatusQuiPassent[indiceStatu]){
				if(expect){
					top.showMessage('The status of a selected sample '+sampleid+' is '+samplestatus+", sample in this status can't be selected, action abort ");

					return false;
				}else{
					// only
					pourContinuer=true;
					continue;
				}
			}
		}//for (var indiceStatu in tabStatusQuiPassent){

		if(pourContinuer){
			continue;
		}else{
			if(!(expect)){
				// only on a parcouru tous les tabStatusQuiPassent et il n'y en a pas qui match (pourContinuer=false)=> return false
				top.showMessage('The status of a selected sample '+sampleid+' is '+samplestatus+", sample in this status can't be selected, action abort ");
				return false;
			}
		}
	}

	les_sampleid=les_sampleid.substring(1);
	les_samplestatus=les_samplestatus.substring(1);
	les_storagedisposalstatus=les_storagedisposalstatus.substring(1);
	les_requestid=les_requestid.substring(1);
	les_u_statuspreviewhold=les_u_statuspreviewhold.substring(1);

	var Form = document.forms['submitdata'];

	// copie des champs pour les champs actions

    if ( typeof(Form.action_keyid1) == 'undefined' ) {
    	addField (Form ,'hidden','action_keyid1',les_sampleid,'action_keyid1');
    }else {
           //document.submitdetail.action_keyid1.value = les_sampleid;
           document.submitdata.action_keyid1.value = les_sampleid;
    }

    if ( typeof(Form.action_samplestatus) == 'undefined' ) {
    	addField (Form ,'hidden','action_samplestatus',les_samplestatus,'action_samplestatus');
    }else {
           document.submitdata.action_samplestatus.value = les_samplestatus;
    }

    if ( typeof(Form.action_storagedisposalstatus) == 'undefined' ) {
    	addField (Form ,'hidden','action_storagedisposalstatus',les_storagedisposalstatus,'action_storagedisposalstatus');
    }else {
           document.submitdata.action_storagedisposalstatus.value = les_storagedisposalstatus;
    }

    if ( typeof(Form.action_requestid) == 'undefined' ) {
    	addField (Form ,'hidden','action_requestid',les_requestid,'action_requestid');
    }else {
           document.submitdata.action_requestid.value = les_requestid;
    }

    if ( typeof(Form.action_u_statuspreviewhold) == 'undefined' ) {
    	addField (Form ,'hidden','action_u_statuspreviewhold',les_u_statuspreviewhold,'action_u_statuspreviewhold');
    }else {
           document.submitdata.action_u_statuspreviewhold.value = les_u_statuspreviewhold;
    }


	return true;

}



/**
* creer par AJ 18/09/09
* return true si sampleStatus ='Cancelled' or 'Closed' and storagedisposalstatus not 'Disposed'
* dans la page list on retourne sampleid|samplestatus|storagedisposalstatus
*/
function checkDispose(){

	var les_sampleid='';

	var selectedIds=getSelectedIds();
	//selectedIds='sampleid|Closered|'
	var tabLigne=selectedIds.split('%3B');
	for (i=0; i<tabLigne.length; i++){
		var ligne =tabLigne[i];
		var tab=ligne.split('|');
		var sampleid=tab[getColIndex('s_sampleid')];
		var samplestatus=tab[getColIndex('samplestatus')];
		var storagedisposalstatus=tab[getColIndex('storagedisposalstatus')];

		les_sampleid=les_sampleid+';'+sampleid;

		if(!(
				(samplestatus=='Cancelled')
				||
				(samplestatus=='Closed')
			  )
			){
			top.showMessage('The status of a selected sample '+sampleid+' is '+samplestatus+' only Cancelled or Closed sample can be selected, action abort ');
			return false;
		}

		if(storagedisposalstatus=='Disposed'){
			top.showMessage('The disposal status of a selected sample '+sampleid+' is Disposed, action abort ');
			return false;
		}

	}

	les_sampleid=les_sampleid.substring(1);
	var Form = document.forms['submitdata'];

    if ( typeof(Form.action_keyid1) == 'undefined' ) {
    	addField (Form ,'hidden','action_keyid1',les_sampleid,'action_keyid1');
    }else {
           //document.submitdetail.action_keyid1.value = les_sampleid;
           document.submitdata.action_keyid1.value = les_sampleid;
    }


	return true;

}



/**
cette fonction a pour vocatoin de mettre les champs actions

exemple recupereInfoCopy(checkOnlyOneSelected ,checkSampleStatusCopy)
*/
function recupereInfoCopy(_NbSelection,autreFonction){

	// genre checkOnlyOneSelected();
	if(!(_NbSelection())){
		return false;
	}

	if(!(autreFonction==null)){
		if(!(autreFonction=='undefined')){
			if(!(autreFonction())){
				return false;
			}
		}
	}

	var les_sampleid = decodeURIComponent(sapphire.page.list.getSelectedValue('s_sampleid'));
	var les_samplestatus = decodeURIComponent(sapphire.page.list.getSelectedValue('samplestatus'));
	var les_storagedisposalstatus = decodeURIComponent(sapphire.page.list.getSelectedValue('storagedisposalstatus'));
	var les_requestid = decodeURIComponent(sapphire.page.list.getSelectedValue('requestid'));

	//var Form = document.forms['submitdetail'];
	var Form = document.forms['submitdata'];

    if ( typeof(Form.action_keyid1) == 'undefined' ) {
    	addField (Form ,'hidden','action_keyid1',les_sampleid,'action_keyid1');
    }else {
           //document.submitdetail.action_keyid1.value = les_sampleid;
           document.submitdata.action_keyid1.value = les_sampleid;
    }

    if ( typeof(Form.action_samplestatus) == 'undefined' ) {
    	addField (Form ,'hidden','action_samplestatus',les_samplestatus,'action_samplestatus');
    }else {
           //document.submitdetail.action_samplestatus.value = les_samplestatus;
           document.submitdata.action_samplestatus.value = les_samplestatus;
    }

    if ( typeof(Form.action_requestid) == 'undefined' ) {
    	addField (Form ,'hidden','action_requestid',les_requestid,'action_requestid');

    }else {
           //document.submitdetail.action_requestid.value = les_requestid;
           document.submitdata.action_requestid.value = les_requestid;

    }



	return true;
}

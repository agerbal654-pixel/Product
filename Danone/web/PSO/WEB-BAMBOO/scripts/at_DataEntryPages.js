/**
*	PROJET : Blendina
*	Description: Ouverture rapport depuis le bouton Report des pages Data Entry.
* 	@author : Alexandra NADASAN
*	@version
* 		$Author: dsoares $
* 		$Date: 2021/07/30 07:15:00 $
*/

function initReport()
{
  if (getChangesMade()) {
    top.showMessage("Please save changes.");
    return false;
  }

  var selection = rightframe.getSelectedDataitems();

  if (selection == '' || selection == undefined){
    top.showMessage("Please select at least one sample.");
        return false;
  }

  var submitdata =document.getElementById('submitdata');
  var urlreport='rc?command=viewreport&reportid=B-FR-3000-B-TOWER_X&reportversionid=1&mode=submitarg&displaytype=XLS';
  if( typeof(submitdata.param3) == 'undefined'){
  	addField (submitdata, 'hidden','param3' , selection ,'param3');
  }
  else{
    submitdata.param3.value =  selection;
  }

  submitdata.action=urlreport;
  submitdata.target='blank';
  submitdata.submit();


  //window.open('rc?command=viewreport&reportid=B-FR-3000-B-TOWER_X&reportversionid=1&param1=&param3='+selection+'&displaytype=XLS');//&mode=submitarg');
}






__remeasurepreesigflagcustom = false;

/**
 * Performs Pre-Remeasure validations
 */
function fnRemeasurePreCustom() {
    __remeasurepreesigflag = true;
    if ( rightframe.document.submitdata ) {
        var selecteddataitems = null;
        var selecteddatasets = null;
        var ds = null;
        var sdcid = 'Sample';
        var keyid1 = '';
        var paramlistid = '';
        var paramlistversionid = '';
        var variantid = '';
        var dataset = '';

        try {
            selecteddatasets = rightframe.getSelectedDatasets();
            if ( selecteddatasets.length == 0 ) {
                selecteddataitems = rightframe.getSelectedDataitems();
                if ( selecteddataitems.length == 0 ) {
                    //alert( 'You must select a DataSet to Remeasure.' );
                    top.showMessage(top.dsSelectAtleastOneItemMsg);
                    return;
                }
                else {

                    ds = selecteddataitems.split( '%3B' );
                }
            }
            else {
                ds = selecteddatasets.split( '%3B' );
            }

            if ( getChangesMade() ) {
                //confirmmsg = 'You have selected following DataSet(s) to Remeasure.\n';
                confirmmsg = top.remeasureConfirmMsg;
                for ( var x=0; x<ds.length; x++ ) {
                    confirmmsg += '\n - ' + ds[x];
                }
                //confirmmsg += '\n\nAll modifications will be lost. \n\nContinue?';
                confirmmsg += top.modificationsLoseMsg;
                return confirm( confirmmsg );
            }
            else {
                return true;
            }
        }
        catch ( exception ) {
            //alert( 'You must select a DataSet to Remeasure.' );
            top.showMessage(top.dsSelectAtleastOneItemMsg);
            return false;
        }
    }
    else {
        //alert( "Nothing to ReMeasure !" );
        top.showMessage(top.nothingToRemeasure);
    }

    return false;
}

/**
 * Remeasures a DataSet
 */
function fnRemeasureDataSetCustom() {
    if ( fnRemeasurePreCustom() && rightframe.document.submitdata ) {
        var selecteddataitems = null;
        var selecteddatasets = null;
        var ds = null;
        var sdcid = 'Sample';
        var keyid1 = '';
        var paramlistid = '';
        var paramlistversionid = '';
        var variantid = '';
        var dataset = '';

        selecteddatasets = rightframe.getSelectedDatasets();
        if ( selecteddatasets.length == 0 ) {
            selecteddataitems = rightframe.getSelectedDataitems();
            if ( selecteddataitems.length == 0 ) {
                //alert( 'You must select a DataSet to Remeasure.' );
                top.showMessage(top.dsSelectAtleastOneItemMsg);
                return;
            }
            else {
                ds = selecteddataitems.split( '%3B' );
            }
        }
        else {
            ds = selecteddatasets.split( '%3B' );

        }

        for ( var x=0; x<ds.length; x++ ) {
            var set = ds[x].split( ';' );
            keyid1 += set[0] + ';';
            paramlistid += set[1] + ';';
            paramlistversionid += set[2] + ';';
            variantid += set[3] + ';';
            dataset += set[4] + ';';
        }


	/*
        // iterate through the list of samples and make sure that all of the
        // references are to a single sample (same sample id) - See DI07064
        var tempkeyid1 = keyid1
        var sampleid = tempkeyid1.substring(0,tempkeyid1.indexOf(';'));
        while(tempkeyid1.indexOf(';') > 0 ){
            var token = tempkeyid1.substring(0,tempkeyid1.indexOf(';'));
            if(token != sampleid) {
                top.showMessage( top.remeasureOneSample );
                return;
            }
            tempkeyid1=tempkeyid1.substring(token.length+1);
        }*/
        keyid1 = keyid1.substring( 0, keyid1.length - 1 );


        if ( keyid1.length > 0 ) {
        	
        	var form=document.getElementById('submitdata');

        	if ( typeof(form.action_keyid1) == 'undefined' ) { 
                addField( form, "hidden", "action_keyid1", keyid1, "action_keyid1" );
            }else {
                form.action_keyid1.value = keyid1;
            }
        	
        	if ( typeof(form.action_paramlistid) == 'undefined' ) {
                addField( form, "hidden", "action_paramlistid", paramlistid.substring( 0, paramlistid.length - 1 ), "action_paramlistid" );
            }else {
                form.action_paramlistid.value = paramlistid.substring( 0, paramlistid.length - 1 );
            }
        	
        	if ( typeof(form.action_paramlistversionid) == 'undefined' ) {
                addField( form, "hidden", "action_paramlistversionid", paramlistversionid.substring( 0, paramlistversionid.length - 1 ), "action_paramlistversionid" );
            }else {
                form.action_paramlistversionid.value = paramlistversionid.substring( 0, paramlistversionid.length - 1 );
            }
        	
        	if ( typeof(form.action_variantid) == 'undefined' ) {
                addField( form, "hidden", "action_variantid", variantid.substring( 0, variantid.length - 1 ), "action_variantid" );
            }else {
                form.action_variantid.value = variantid.substring( 0, variantid.length - 1 );
            }
        	
        	if ( typeof(form.action_dataset) == 'undefined' ) {
                addField( form, "hidden", "action_dataset", dataset.substring( 0, dataset.length - 1 ), "action_dataset");
            }else {
                form.action_dataset.value = dataset.substring( 0, dataset.length - 1 );
            }
        	
            if ( getChangesMade() && !__remeasurepreesigflagcustom ) {
                //confirmmsg = 'You have selected following DataSet(s) to Remeasure.\n';
                confirmmsg = top.remeasureConfirmMsg;
                for ( var x=0; x<ds.length; x++ ) {
                    confirmmsg += '\n - ' + ds[x];
                }
                //confirmmsg += '\n\nAll modifications will be lost. \n\nContinue?';
                confirmmsg += top.modificationsLoseMsg;
                return confirm( confirmmsg );
            }
            else {
                return true;
            }
        }
    }

    return false;
}

/**
 *      set the audit reason back onto the opener page
 *  @public function setDSESigReason
 */
function setDSESigReason( reason, operation, signedflag ) {
    try {
        if ( reason.length > 0 ) {
            if ( typeof( document.submitdata.__pr_extraprops ) == 'undefined' ) {
                addField( document.getElementById( 'submitdata' ), 'hidden', '__pr_extraprops', '', '__pr_extraprops' );
            }

            if ( document.submitdata.__pr_extraprops.value == "" ) {
                document.submitdata.__pr_extraprops.value = "auditreason=" + reason;
            } else {
                document.submitdata.__pr_extraprops.value = document.submitdata.__pr_extraprops.value + ";auditreason=" + reason;
            }
        }

		if ( operation != undefined && operation.length > 0 ) {
            if ( typeof( document.submitdata.__pr_extraprops ) == 'undefined' ) {
                addField( document.getElementById( 'submitdata' ), 'hidden', '__pr_extraprops', '', '__pr_extraprops' );
            }

            if ( document.submitdata.__pr_extraprops.value == "" ) {
                document.submitdata.__pr_extraprops.value = "auditactivity=" + operation;
            } else {
                document.submitdata.__pr_extraprops.value = document.submitdata.__pr_extraprops.value + ";auditactivity=" + operation;
            }
        }

		if ( signedflag != undefined && signedflag.length > 0 ) {
            if ( typeof( document.submitdata.__pr_extraprops ) == 'undefined' ) {
                addField( document.getElementById( 'submitdata' ), 'hidden', '__pr_extraprops', '', '__pr_extraprops' );
            }

            if ( document.submitdata.__pr_extraprops.value == "" ) {
                document.submitdata.__pr_extraprops.value = "auditsignedflag=" + signedflag;
            } else {
                document.submitdata.__pr_extraprops.value = document.submitdata.__pr_extraprops.value + ";auditsignedflag=" + signedflag;
            }
        }
	}
    catch( err ) {
        top.showMessage( top.auditReasonSetFailMsg );
    }
}

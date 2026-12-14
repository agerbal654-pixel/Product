

function openPageCustom( addPage, addTarget,sdcid,keyid1,queryid,param1,param2,param3) {
    if (!_pageLoaded) return false;

    if ( addPage == undefined ) {
        //alert('The page is not specified.');
        top.showMessage(top.allInputsNotSuppliedMsg);
        return;
    }
    if (addTarget == undefined || addTarget ==''  )
    {
        addTarget = '_self';
    }
    try {
        //itemsselected = list_iframe.getSelectedInAllPages();
        itemsselected = getSelectedIds();
    } catch( err ) {
        //alert( 'Exception caught while getting selected items: ' + err );
        top.showMessage(top.exceptionCaughtMsg + ": " + err.description);
        return;
    }

    openform = document.getElementById('openpage' );
    if ( openform == null )
    {
        // Create new form to submit report parameter (sdcid, keyid, etc)
        // to ReportManager page to then pass to BO
        openform = document.createElement( 'FORM' );
        document.appendChild( openform );
        openform.name = 'openpage';
        openform.id = 'openpage';
        openform.method = 'post';
        openform.action = '';
        addField( openform, 'hidden', 'sdcid', '', 'sdcid' );
        addField( openform, 'hidden', 'keyid1', '', 'keyid1' );
        addField( openform, 'hidden', 'queryid', '', 'queryid' );
        addField( openform, 'hidden', 'param1', '', 'param1' );
        addField( openform, 'hidden', 'param2', '', 'param2' );
        addField( openform, 'hidden', 'param3', '', 'param3' );
        addField( openform, 'hidden', 'returntolistpage', '', 'returntolistpage' );
    }

    // Set form values - pass sdcid, keyids, and currentuser to report page
    openform.action = addPage;
    if (sdcid!=undefined){ openform.sdcid.value = sdcid ; }else{openform.sdcid.value = ''} ;
    if (keyid1!=undefined){ openform.keyid1.value = keyid1; }else {openform.keyid1.value = ''};
    if (queryid!=undefined){ openform.queryid.value = queryid;}else{ openform.queryid.value =''};
    if (param1!=undefined){ openform.param1.value = param1; }else {openform.param1.value=''};
    if (param2!=undefined){ openform.param2.value = param2; }else {openform.param2.value =''};
    if (param3!=undefined){ openform.param3.value = param3;}else {openform.param3.value =''};
    var returntolistpage = 'rc?command='+pagedataCommand+'&'+pagedataCommand+'='+pagedataPage;
    openform.returntolistpage.value = returntolistpage;
    openform.target = addTarget; 
    openform.submit();

}
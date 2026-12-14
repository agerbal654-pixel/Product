
// Calls the adhoctransder page. sPage is the pagename of the plate load page (not the url).
function doAdhoc(sPage){
    var sKeyID = list_iframe.getSelectedInAllPages();//getSDISelectionLS();
    if (sKeyID == ""){
        alert('There are no plates selected.');
    }
    else{
  
        //submitdata.keyid1.value = sKeyID;//getSDISelectionLS(); // pass
    	setKeyidValues( sKeyID, "submitdata" );
        submitdata.target = '_top';
        submitdata.action = 'rc?command=page&page=' + sPage;
        submitdata.submit();
    }
}

// Calls the plate load page. sPage is the pagename of the plate load page (not the url) and sDiffSourceList is the
// pagename of the page to show as the source list (allows overriding of the source plate list specified in evergreen):
function doPlateLoad(sPage, sDiffSourceList){
    var sKeyID;
    
    sKeyID = getSDISelectionLS();

    if (sKeyID == ""){
        alert('There are no items selected.');
    }
    else{
        submitdata.keyid1.value = getSDISelection(); // pass
        submitdata.target = '_top';

        if (sDiffSourceList != ''){
            submitdata.action = 'rc?command=page&page=' + sPage + "&diffsourcelist=" + sDiffSourceList;
        }
        else{
            submitdata.action = 'rc?command=page&page=' + sPage;
        }
        submitdata.submit();
    }

}

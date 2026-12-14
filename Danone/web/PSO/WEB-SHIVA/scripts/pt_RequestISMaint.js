/*
 Author: Marc Couture
 Creation Date: 2011/11/07
 Description: Script for opening sample lookup 
 
 Web Page: RequestISMaint
 			RequestESMaint
 			
 */

function openLookup( lookupPage ){
    var form = document.getElementById("submitdetail");
    if (typeof(form) != "undefined") {
        form.action = lookupPage;
        form.method = "post";

        if (typeof(submitdetail.mainkey) == 'undefined')
            addField(form, "hidden", "mainkey", sapphire.page.maint.getFieldValue('s_requestid', null, null, null, 0), "mainkey");
        else
            submitdetail.mainkey.value = sapphire.page.maint.getFieldValue('s_requestid', null, null, null, 0);
 
        sapphire.lookup.util.openWindow('TestWindow', 'Test', lookupPage, 800, 600, false, sapphire.util.propertyList.create(form), false);
    }   
}
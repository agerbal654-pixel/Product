/*
 * Task: Storage Tubes 
 * Page :eetStorageTubes4
 * Bouton javascript de Next
 * Auteur: David Gonçalves
 * Société: SPLIMS
 * Fichier: storagetubesTaskMaintPage.js
 * crée le 13 juille 2007
 */


    function callNextPageGetSupport(lDoConfirm, lDoPreSave, lForceSave){
        var lContinue;
        var sTheMsg;

        top.doDebug_task_private('task_maintinclude.js callNextPageFromMaint called (lDoConfirm = ' +
            lDoConfirm + ', lDoPreSave = ' + lDoPreSave + ', lForceSave = ' + lForceSave + ')...');

        lContinue = true;
				
        if (lDoPreSave){
            if (!preSave()){
                lContinue = false;
            }
        }

        if (lContinue && lDoConfirm){
            if (lForceSave){
                sTheMsg = sConfirmMsg2LS;
            }
            else{
                sTheMsg = sConfirmMsg1LS;
            }

            if (!doConfirmChanges(sTheMsg, lForceSave)){
                lContinue = false;
            }
        }

        if (lContinue){
        		getAndSetSupport();
            parent.callNextPageLS(false);
        }
    }
    
    function getAndSetSupport()
    {
    	var rows =document.maint_iframe.sdiedit.__pr_rows.value;
    	var supportid='';
    	for (var r=0;r<rows;r++)
    	{
    		if (eval("document.maint_iframe.sdiedit.pr"+r+"_samplestatus.value!='Deleted'"))
    		{
    			if (eval("document.maint_iframe.sdiedit.pr"+r+"_u_mainholdersdc.value=='RackTube'"))
    			{
    				supportid+=';'+eval("document.maint_iframe.sdiedit.pr"+r+"_u_mainholderkeyid1.value");
    				
    			}
    			
    		}
    		
    	}
    	if (supportid.length>0)
    	{
    		
    		supportid=supportid.substring(1);
    	}
    	parent.addTaskVariable('sdcid','RackTube');
    	parent.addTaskVariable('keyid1',supportid);
    	parent.addTaskVariable('queryid','');
    	parent.addTaskVariable('param1','');
    }
/*

* Copyright (c) 2010 LabVantage. All rights reserved.

* This software and documentation is the confidential and proprietary

* information of LabVantage. ("Confidential Information").

* You shall not disclose such Confidential Information and shall use

* it only in accordance with the terms of the license agreement you

* entered into with LabVantage.

* If you are not authorized by LabVantage to utilize this

* software and/or documentation, you must immediately discontinue any

* further use or viewing of this software and documentation.

* Violaters will be prosecuted to the fullest extent of the law by

* LabVantage.

*

* Developed by LabVantage.

* 265 Davidson Avenue

* Somerset, NJ 08873

*

* @author puja.agarwal
* @version : puja.agarwal $
            : 07-08-2024 $
            : /extra/CVS/profserv/DanoneWorld/java//at_RemoveAttachmentsfromBatches $
            : $
            : at_RemoveAttachmentsfromBatches $
*/


function CheckAttachmenttoRemove(){

    let ajaxValidationReturn = '';

    this.checkSelectedAttachments= function(){
        var batchid = document.getElementById('pr0_s_batchid').value;
        var attachmentRows = document.getElementById('at_table').rows.length;
        var checkCount = 0;
		var attachmentLinkId= '';
        if(attachmentRows > 1){
            for(var i = 1; i< attachmentRows; i++){
                var isChecked = document.getElementById('check_'+ (i-1)).checked;
                if(isChecked) {
                checkCount= checkCount + 1;
                attachmentLinkId += ';' + document.getElementById('at'+(i-1)+'_u_attachmentlinkid').value;
                }
            }
            attachmentLinkId = attachmentLinkId.substring(1);
            if(checkCount === 0){
                sapphire.ui.dialog.alert('Select at least one item.');
            }
            else if(checkCount >= 5){
                sapphire.ui.dialog.alert('Max. 5 records can be selected at a time only.');
            }
            else{
                sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.RemoveAttachmentfromMultiBatch', 'checkAttachmenttoRemove.attachmentWithOtherBatches', {'u_batchid': batchid,'u_attachmentlinkid': attachmentLinkId}, true, true);
            }
        }
    }

    this.attachmentWithOtherBatches= function(attachmentBatches){
        if(attachmentBatches === 'False'){
            sapphire.ui.dialog.alert("No Batch records found for the selected attachments.");
            ajaxValidationReturn = false;
        }
        else{
            var oDialog = sapphire.ui.dialog.create(400, 200, sapphire.translate('BatchLookup'), sapphire.translate(attachmentBatches) , {
                          "<div style=font:menu;line-height:200%;>Remove</div>": "sapphire.ui.dialog.callbackConfirm(this.dialog,'',true);",
                          "<div style=font:menu;line-height:200%;>Cancel</div>": "sapphire.ui.dialog.callbackConfirm(this.dialog,'',null);"
                          }, true, true, true, 20,"", true);
            oDialog.yesscript = "checkAttachmenttoRemove.removeBatchAttachment_YesCallback()";
            return false;
        }
    }

    this.removeBatchAttachment_YesCallback = function(){
        var batchid = document.getElementById('pr0_s_batchid').value;
		var attachmentRows = document.getElementById('at_table').rows.length;
        //var checkCount = 0;
		var attachmentLinkId= '';
		var attachnum = '';
        if(attachmentRows > 1){
            for(var i = 1; i< attachmentRows; i++){
                var isChecked = document.getElementById('check_'+ (i-1)).checked;
                if(isChecked) {
                //checkCount= checkCount + 1;
                attachmentLinkId += ';' + document.getElementById('at'+(i-1)+'_u_attachmentlinkid').value;
                attachnum += ';' + document.getElementById('at'+(i-1)+'_attachmentnum').value;
                }
            }
            attachmentLinkId = (attachmentLinkId === '') ? '' : attachmentLinkId.substring(1);
            attachnum = attachnum.substring(1);

            sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.RemoveAttachmentfromMultiBatchAction', 'checkAttachmenttoRemove.attachmenttoRemovefromBatches', {'u_batchid': batchid,'u_attachmentlinkid': attachmentLinkId, 'attachmentnum': attachnum}, true, true);

    }
    }

    this.attachmenttoRemovefromBatches = function(Message){
//        function PauseIt(){top.closePopupWindow();}
//        top.window.opener.refreshList()
        if(Message === 'Successful!!'){
            location.reload();
            return true;
        }

        return false;
    }
}


var checkAttachmenttoRemove= new CheckAttachmenttoRemove();
function checkAttachment(){

    this.checkSelectedTypeflag= function(){

        var batchid= document.getElementById('pr0_s_batchid').value;
        var attachmentRows = document.getElementById('at_table').rows.length;
        var checkCount = 0;
        var description = '';
        var filename = '';
        var attachnum = '';
        var attachmentLinkId= '';
        if(attachmentRows > 1){
            for(var i = 1; i< attachmentRows; i++){
                var isChecked = document.getElementById('check_'+ (i-1)).checked;
                    if(isChecked) {
                        checkCount= checkCount + 1;
                        var typeflag = document.getElementById('at'+(i-1)+'_typeflag').value;
                        if (typeflag === null || typeflag !== 'R') {
                        sapphire.ui.dialog.alert('Select Attachments of Type = Reference only.');
                        return false;
                        }
                        else{
                            //store attachment details
                            description= description + ';' + document.getElementById('at'+(i-1)+'_attachmentdesc').value;
                            filename= filename + ';' + document.getElementById('at'+(i-1)+'_filename_server').value;
                            attachnum= attachnum + ';' + document.getElementById('at'+(i-1)+'_attachmentnum').value;
                            attachmentLinkId += ';' + document.getElementById('at'+(i-1)+'_u_attachmentlinkid').value;
                        }
                    }
            }
            description = description.substring(1);
            filename = filename.substring(1);
            attachnum = attachnum.substring(1);
            attachmentLinkId = attachmentLinkId.substring(1)
            if(checkCount === 0){
                sapphire.ui.dialog.alert('Select at least one item.');
            }
            else{
                sapphire.ui.dialog.open('Batch Lookup','rc?command=page&page=BatchAttachLookupMulti&sdcid=Batch&typeflag=R&attachmentdesc='+description+'&filename='+filename+'&attachmentnum='+attachnum+'&batchid='+batchid+'&attachmentcount='+checkCount+'&u_attachmentlinkid='+attachmentLinkId+'&restrictivewhere=s_batchid not in (\''+batchid+'\')');
            }
        }
    }
}

var attachmentChecks = new checkAttachment();
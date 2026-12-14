function collectsample(){

    this.atleastSelectone = function(){
        var workids = sapphire.page.elements.sdcLinkMaint.getSelected('test', 'workitemid');
        console.log(workids);
        workids = workids.split('|').join(';');
        console.log(workids);

        var workitemversionids = sapphire.page.elements.sdcLinkMaint.getSelected('test','workitemversion');
        console.log(workitemversionids);
        workitemversionids = workitemversionids.split('|').join(';');
        console.log(workitemversionids);

        // if workid length is 0 then no test method selected
        if(workids.length === 0){
            sapphire.alert("No Tests selected.\n Select atleast one Test to collect sample");
            return false;
        }

        // if one or more test are selected create fields in the submit detail form
        var formId = document.getElementById('submitdetail');
        addField(formId,'hidden','action_workitemid', workids, true);
        addField(formId,'hidden','action_workitemversion', workitemversionids, true);
        return true;
    };


    this.performDataEntry = function(elementid){
        var sampleid = sapphire.page.elements.sdcLinkMaint.getSelected(elementid, 'collectedsample');
        var sampleids = sampleid.replaceAll('|', ';');
        if(sampleid == '') {
            sapphire.ui.dialog.alert('Select Atleast One Value');
            return false;
        }
        else{
            var submitdata = sapphire.page.getTop().document.getElementById('submitdata');
            addField(submitdata, 'hidden', 'action_sampleid', sampleids, 'action_sampleid');
            return true;
        }
    }

}
var collectsample = new collectsample();
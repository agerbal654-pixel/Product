function collectsampledataentry() {

    this.performDataEntry = function(elementid) {

        // Get selected sample IDs
        var sampleid = sapphire.page.elements.sdcLinkMaint.getSelected(elementid, 'collectedsampleid');
        if (!sampleid) {
            sapphire.ui.dialog.alert('Select At Least One Value');
            return false;
        }

        var sampleids = sampleid.replace(/\|/g, ';');

        // Add hidden field
        var submitdata = sapphire.page.getTop().document.getElementById('submitdata');

        addField(submitdata, 'hidden', 'action_sampleid', sampleids, 'action_sampleid');
        var a = document.getElementById("submitdetail");
        a.target='_parent';
        a.action = "rc?command=page&page=LV_PersonDataEntry";
        a.keyid1.value = sampleids;
        a.submit()

        return true;
    };
}

// Create object
var collectsampledataentry = new collectsampledataentry();
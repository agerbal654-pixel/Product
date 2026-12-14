function personsample() {

    this.atleastOne = function () {
        var workids = sapphire.page.elements.sdcLinkMaint.getSelected('tests','workitemid');
        console.log(workids);
        workids = workids.split('|').join(';');
        console.log(workids);

        var workitemversionids = sapphire.page.elements.sdcLinkMaint.getSelected('tests', 'workitemversionid');
        console.log(workitemversionids);
        workitemversionids = workitemversionids.split('|').join(';');
        console.log(workitemversionids);

        if(workids.length === 0){
            sapphire.alert("No Tests selected.\nSelect at-least one WorkItem to collect sample");
            return false;
        }

        // Create hidden fields in submit form
        var formId = document.getElementById('submitdetail');
        addField(formId, 'hidden', 'action_workitemid', workids, 'action_workitemid', true);
        addField(formId, 'hidden', 'action_workitemversionid', workitemversionids, 'action_workitemversionid', true);
        return true;
    };
}

var personsample = new personsample();
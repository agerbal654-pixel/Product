
function collectsample(){
    this.atleastOne = function(){
        var workids = sapphire.page.elements.sdcLinkMaint.getSelected('tests', 'workitemid');
        var workitemversionids = sapphire.page.elements.sdcLinkMaint.getSelected('tests','workitemversionid');
        var keyid1 = document.getElementById('pr0_u_personrequestid').value;

        if(workids.length === 0){
            sapphire.alert("No Tests selected.\n Select at-least one WorkItem to collect sample");
            return false;
        }

         // Confirmation popup
         var confirmProcess = confirm("Are you sure you want to collect sample?");
         if(!confirmProcess){
            console.log("User cancelled");
            return false;
         }

        workids = workids.split('|').join(';');
        workitemversionids = workitemversionids.split('|').join(';');


        console.log(workids);
        console.log(workitemversionids);

        sapphire.ajax.callClass(
            "com.labvantage.pso.my_project.ajax.SampleCollect",
            "collectsample.callback",
            {
                workids: workids,
                workitemversionids: workitemversionids,
                keyid1: keyid1
            },
            true,
            true
        );

    }

    this.callback = function(success, sampleid, message) {
        console.log("Success : ", success);
        console.log("Sample Id : ", sampleid);

        if (!success) {
            sapphire.ui.dialog.alert(message);
            return;
        }

        sapphire.ui.dialog.alert(message);
        window.location.reload();
    }

}


var collectsample = new collectsample();
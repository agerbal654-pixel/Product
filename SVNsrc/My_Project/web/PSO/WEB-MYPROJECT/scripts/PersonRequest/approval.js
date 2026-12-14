
function approval(){
    this.countSize = function(){
        let keyid1 = sapphire.page.getKeyId1();
        let status = sapphire.page.maint.getFieldValue('status')


        console.log("Key ID:", keyid1);
        console.log("Status:", status);

        if(status === 'PendingApproval')
            return;

//        const rowCount = document.querySelectorAll("#sdiapproval tbody tr").length;
//        console.log("Approval row count:", rowCount);
//
//        if(rowCount > 0){
            sapphire.ajax.callClass(
                "com.labvantage.pso.my_project.ajax.Approval", "approval.callback_doOnload",{
//                    rows: rowCount,
                    keyid1: keyid1
                },
                    true,
                    true
                );
//        }

    }

    this.callback_doOnload = function () {
        console.log("Approval AJAX completed");
    };


}


var approval = new approval();
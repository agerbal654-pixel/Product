

function getStatus(){
    this.clickChangeStatus = function(status){
        console.log(status);


        if(status == "Active"){
            // Confirmation popup
            var confirmProcess = confirm("Are you want to change status (Active -> InActive)?");
            if(!confirmProcess){
                console.log("User cancelled");
                return false;
            }

        }
        else if(status == "InActive"){
            var confirmProcess = confirm("Are you want to change status (InActive -> Active)?");
        }
    }
}


var status = new status();
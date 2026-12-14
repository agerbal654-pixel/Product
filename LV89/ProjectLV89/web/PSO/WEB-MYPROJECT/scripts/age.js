
function getDate(){
    this.doOnload = function (dob){
        console.log(dob);
        const dateTime = new Date(dob);
        console.log(dateTime);
        const date = new Date(dateTime.getFullYear(), dateTime.getMonth(), dateTime.getDay());
        const formattedDate = date.toISOString().split('T')[0];
        console.log(formattedDate);
        sapphire.ajax.callClass( "com.labvantage.pso.my_project.ajax.DateToAge", "getDate.callback_doOnload",
        {
            dob: formattedDate
        }, true, true );
    }

    this.callback_doOnload = function(age){
        document.getElementById('pr0_age').value = age;
    }
}

var getDate = new getDate();
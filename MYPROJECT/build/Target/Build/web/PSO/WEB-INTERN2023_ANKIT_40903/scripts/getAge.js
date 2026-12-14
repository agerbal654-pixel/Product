function getAge() {

    this.doOnload = function (dob) {

        console.log("Hi");
        console.log(dob);
//        const dateTimeString = dob;
        const dateTime = new Date(dob);
        const date = new Date(dateTime.getFullYear(), dateTime.getMonth(), dateTime.getDate()+1);
        console.log(date);
        const formattedDate = date.toISOString().split('T')[0];
        console.log(formattedDate);

        sapphire.ajax.callClass( "com.labvantage.pso.intern2023_ankit_40903.ajax.DateToAge", "getAge.callback_doOnload",
        {
            dob: formattedDate
        }, true, true );
    };

    this.callback_doOnload = function (age) {
        document.getElementById('pr0_age').value = age;
    }
}

var getAge = new getAge();



























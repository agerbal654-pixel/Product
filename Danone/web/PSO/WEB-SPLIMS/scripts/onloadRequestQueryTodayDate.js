/***
 Description : This script puts the today date in the parameter of the query RequestBetweenDt

 Included at : RequestCreatList, RequestManageList, RequestSearchList pages

 */


window.attachEvent('onload',onloadRequestQueryTodayDate);



function onloadRequestQueryTodayDate() {

   try{

		var now = new Date();
		var day = now.getDate();
		var month = now.getMonth() + 1;
		var year = (now.getFullYear()+'').substring(2);

		//date format
    	if((month==1)||(month==2)||(month==3)||(month==4)||(month==5)||(month==6)||(month==7)||(month==8)||(month==9)){
    	month = "0"+month;
    	}
    	if((day==1)||(day==2)||(day==3)||(day==4)||(day==5)||(day==6)||(day==7)||(day==8)||(day==9)){
    	day = "0"+day;
    	}
    	var thedate= day+'/'+month+'/'+year;

		var query = "RequestBetweenDt";
		if (document.getElementById(query + "_arg2")) {
			document.getElementById(query + "_arg2").value = thedate;
		}

    }

    catch(e){
      }

}


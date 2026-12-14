function setQueriesParams(){

	alert("setqueriesparam");

	var arrQueries = new Array() ;
	alert(window.opener.window.document.URL);
    var param1 = window.opener.window.getSelectedKeyIds().split('|')[0];
    alert(param1);
    var arrDivs = document.getElementsByTagName("DIV");

    for (var i = 0; i < arrDivs.length; i++) {
        var div = arrDivs[i];
        if ((div.id).indexOf("argsdiv_") == 0) {
            var query = (div.id).substring(("argsdiv_").length);
            //alert(div.id + "\n" + query)
            arrQueries.push(query);
        }
    }

    for (var j = 0; j < arrQueries.length; j++) {
        var query = arrQueries[j];
        //alert("query=" + query + "\nexists=" + document.getElementById(query + "_arg1") + "\nparam1=" + param1)
        if (document.getElementById(query + "_arg1") && param1 != "") {
            document.getElementById(query + "_arg1").value = param1;
            document.getElementById(query + "_arg1").readOnly = true;
        }
    }

}

window.attachEvent("onload", setQueriesParams);
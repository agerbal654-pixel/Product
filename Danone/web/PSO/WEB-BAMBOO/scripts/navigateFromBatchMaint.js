function navigateFromBatchMaint(){
     // Get field from URL
     var listpage = "";
     var url = top.document.location.href;
     var tabURL = url.split("?");
     var tabParametres = tabURL[1].split("&");
     for(var k = 0; k < tabParametres.length; k++){
          var tabParamValue = tabParametres[k].split("=");
          if(eval("tabParamValue[0] == 'listpage'")){
               listpage = tabParamValue[1];
          }
     }
	window.navigateTo('rc?command=page&page='+listpage);
}

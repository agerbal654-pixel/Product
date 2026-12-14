function openSDIListInfo(url, title){

	if (_pageLoaded){


		if( checkOnlyOneSelected () ){

			var itemsselected = getSelectedKeyIds().split('|')[0];
			//alert("Selected Ids = " + itemsselected);

			/*
			var submitdata = document.getElementById("frmSubmit");
			//alert("submitdata = " + submitdata);
			clearForm("frmSubmit");
			addField( submitdata, '', 'basekeyid1', itemsselected, 'basekeyid1');
			submitdata.action = url + "&queryid=HistoricValueBySP&basekeyid1=P-000002";
            submitdata.target = 'pointinfo';
            var windowProps = "resizable=yes,scrollbars=yes,height=500,width=600";
            var left = ( window.screen.availWidth / 2 ) - 300;
            var topPosition = ( window.screen.availHeight / 2 ) - 250;
            windowProps += ", top="+topPosition+", left="+left;
			var pointinfowindow = window.open( "", "pointinfo", windowProps);
            //submitdata.submit();
			if( pointinfowindow != null ){
                pointinfowindow.focus();
            }
            */
            window.open("rc?command=page&page=HistoricValueList&queryid=HistoricValueBySP&param1=P-000002");
		}

	}

}
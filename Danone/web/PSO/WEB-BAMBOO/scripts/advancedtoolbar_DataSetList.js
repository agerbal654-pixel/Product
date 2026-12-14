/**
*
*
*	Script Open Page with sampleIDs to execute Report
*
*
*/
//openReportWithSampleIDs('ReportListByQueryV2','Dataset',sapphire.connection.connectionId,getCurrentUser());
function openReportWithSampleIDs(pageid,categoryid,connectionid,currentuser){

	var sampleids=getUniqueKeyids(decodeURIComponent(sapphire.page.list.getSelectedValue('keyid1','')));
	alert(sampleids);

	var oPL = top.sapphire.util.propertyList.create();
	oPL.set('sampleids',sampleids);

	var url='rc?command=page&page='+pageid+'&query=ReportByCategory&param1='+categoryid;
	url=url+'&reportitemsdcid=Sample&reportitemkeyid2='+connectionid;
	url=url+'&reportitemkeyid3='+currentuser;

	top.sapphire.page.navigate(url,'N','_blank',top.sapphire.util.propertyList.toForm(oPL));
	top.setPageLoadCompleted(); // hides the progress bar

}

function getUniqueKeyids(multikey){

	var uniquevalue="";
	var flagOK=true;
	var sampleTab=multikey.split(";");

	for(var i=0;i<sampleTab.length;i++){
		flagOK=true;
		for(var j=(i+1);j<sampleTab.length;j++){
			if(sampleTab[i] == sampleTab[j]){
				flagOK=false;
			}
		}
		if(flagOK){
			uniquevalue=uniquevalue+";"+sampleTab[i];
		}
	}
	if(uniquevalue.length>0){
		uniquevalue=uniquevalue.substring(1);
	}

	return uniquevalue;
}
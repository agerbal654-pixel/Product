/**
 *	Projet Bamboo
 *
 *	Description : Script to open the ReviewRemarksForm page aplied on the SampleReviewForm
 * 	@author Laurent TIPHINE
 *
 *
 */





function ReviewRemarks(){



 var KEYID1="";

 var sampleids ="";

 var sampletab2ids="";

 var sampletabids=getSelectedDataitems().split("%3B");

  for ( i=0; i<sampletabids.length; i++) {

     sampletab2ids=sampletabids[i].split(";");
     sampleids += ";" + sampletab2ids[0];

}
     sampleids = sampleids.substring(1);

     sampleids=sampleids.split(";");

     var keyids = sampleids;

    var num=0;


    for (j=0; j<sampleids.length; j++) {
        KEYID1 = keyids[num];
        if (sampleids[j]!=keyids[num]) {
             KEYID1 += ";" + sampleids[j];
            num = num + 1;
}}

window.open("rc?command=page&page=SampleReviewRemarks&keyid1=" + KEYID1);
}
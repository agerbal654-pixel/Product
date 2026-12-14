

/*

Projet Danone Bamboo

@author Laurent TIPHINE - SPLims


{Page : SampleReviewList
$Date: 2021/07/30 07:15:00 $
This script is on the page SampleReviewList and opens
the data entry page by query : SampleReviewForm3}


*/


function OpenReviewForm () {

var itemsselected = getSelectedIds().split("%3B");

var keyids = "";

if (itemsselected == "") {top.showMessage(top.selectAtleastOneItemMsg);
                          return false;}

for (i =0; i<itemsselected.length; i++) {

     var itemsselected2 = itemsselected[i].split("|");

     keyids += "','" + itemsselected2[0];

     }

     keyids = keyids.substring(3);

     parent.navigateTo('rc?command=page&page=SampleReviewForm3&param1='+keyids+'&queryid=SampleToReview');
}
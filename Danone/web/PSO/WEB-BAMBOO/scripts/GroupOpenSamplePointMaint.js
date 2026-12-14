/*

Projet Danone Bamboo

@author Laurent TIPHINE - SPLims


{ Page : SPLogMaint
GroupOpenSamplePointMaint() :$Date: 2021/07/30 07:15:00 $
This script is on the page GroupMaint (on the page element) and opens the edit form of SamplePoints depending on there type}


*/

function GroupOpenSamplePointMaint () {


var itemsselected = getSelectedRowID('samplepoint').split(';');

var element = parent.maint_iframe.a2_samplepoint;

var element2 = parent.maint_iframe.c1_samplepoint;


if ( itemsselected ==""  || itemsselected.length == 0 ) {

		//SI pas de selection

		top.showMessage(top.selectItemsMsg);

		return false;
}



var colId = -1;
var colId2 = -1

for (var i =0;i<element2.length;i++){

if (element2[i][0]=='spttype'){

colId = i;

	      }
if (element2[i][0]=='s_samplepointid'){

colId2 = i;

	      }

     }

//Checking if all the selected points have all the same type

if (itemsselected.length >1) {

	    for (i=1; i<itemsselected.length; i++) {

	         if (element[itemsselected[i]][colId] != element[itemsselected[0]][colId]) {

	         			top.showMessage ('The selected SamplePoints have not the same type');

			return false;
            }
      }
}

// Getting the type and the keyids of the selected samplepoints

var PointType ="" ;
var keyids = "" ;

for (i=0; i<itemsselected.length; i++) {
	if(i==0){
      PointType =element[itemsselected[i]][colId];
	 }
      keyids += ";" + element[itemsselected[i]][colId2];
      }


keyids = keyids.substring(1);

// Opening new page

window.open('rc?command=page&page='+ PointType +'PointMaint2&mode=Edit&sdcid=SamplePoint&keyid1='+ keyids);


}




/*

Projet Danone Bamboo

@author Laurent TIPHINE - SPLims


{ Page : AllPointsList
openSamplePointsMaint () :$Date: 2021/07/30 07:15:00 $
This script checks ils the selected SamplePoints are all the same type and opens the edit form or the view form of this SamplePoints,
depending on the type }

{
returntoSamplePointList () :$Date: 2021/07/30 07:15:00 $
This script defines on which list we return for each SamplePoints Maint page }

{
opensidebarlinks () :$Date: 2021/07/30 07:15:00 $
This script permits to open list pages from the side bar of SamplePointMaint pages}


*/


function openSamplePointsMaint (form) {

//Getting the type and the primary key of the selected SamplePoints

var indiceType = getColIndex('u_spttype');
var indicekeyid1 = getColIndex('s_samplepointid');


var samplepoints=getSelectedIds().split('%3B');

var samplepoints2="";
var type = "";
var keyids1 = "";


for (i=0; i<samplepoints.length; i++) {

	samplepoints2= samplepoints[i].split('|');

	type += ";" + samplepoints2[indiceType];

    keyids1 += ";" + samplepoints2[indicekeyid1];
	}

type = type.substring(1);
keyids1 = keyids1.substring(1);

var type2=type.split(';');


//Check if all types are the same

for (j=1; j<type2.length; j++) {

	if (type2[j]!=type2[0]) {

			top.showMessage ('The selected SamplePoints have not the same type');

			return false;
            }
      }




//Opening new pages
if (form=='Edit') {
	if (type2[0]=='GW') {parent.navigateTo('rc?command=page&page=GWPointMaint&mode=Edit&type=no&sdcid=SamplePoint&keyid1='+keyids1);}
	if (type2[0]=='SU') {parent.navigateTo('rc?command=page&page=SUPointMaint&mode=Edit&type=no&sdcid=SamplePoint&keyid1='+keyids1);}
	if (type2[0]=='FA') {parent.navigateTo('rc?command=page&page=FAPointMaint&mode=Edit&type=no&sdcid=SamplePoint&keyid1='+keyids1);}
	if (type2[0]=='MS') {parent.navigateTo('rc?command=page&page=MSPointMaint&mode=Edit&type=no&sdcid=SamplePoint&keyid1='+keyids1);}
}

if (form=='View') {
	if (type2[0]=='GW') {parent.navigateTo('rc?command=page&page=GWPointView&sdcid=SamplePoint&type=no&keyid1='+keyids1);}
	if (type2[0]=='SU') {parent.navigateTo('rc?command=page&page=SUPointView&sdcid=SamplePoint&type=no&keyid1='+keyids1);}
	if (type2[0]=='FA') {parent.navigateTo('rc?command=page&page=FAPointView&sdcid=SamplePoint&type=no&keyid1='+keyids1);}
	if (type2[0]=='MS') {parent.navigateTo('rc?command=page&page=MSPointView&sdcid=SamplePoint&type=no&keyid1='+keyids1);}
}

}





function returntoSamplePointList () {

  //Getting the paramater "type" in the url of the page
  var type = top.sapphire.page.request.data.type;

  // Getting the type of SamplePoint
  var PointType=eval(document.maint_iframe.sdiedit.pr0_u_spttype).value;

  //Opening List pages
  if (type=='no'){
    parent.navigateTo('rc?command=page&page=AllPointsList');
  }

  else {
    if (PointType=='GW') {parent.navigateTo('rc?command=page&page=GroundWaterPointList');}
    if (PointType=='SU') {parent.navigateTo('rc?command=page&page=SurfacePointList');}
    if (PointType=='FA') {parent.navigateTo('rc?command=page&page=FacilityPointList');}
    if (PointType=='MS') {parent.navigateTo('rc?command=page&page=MeteoPointList');}
  }

}


function opensidebarlinks(liste) {

//Getting the selected keyids

var keyids=getSelectedIds().split('%3B');

var Keyid="";

//Link of the side bar Logs

if (liste == 'Logs') {

	if (keyids.length >1 ) {

			top.showMessage(top.selectOnlyOneItemMsg);

			return false;
		}

	if (keyids=="") {

			top.showMessage(top.selectAtleastOneItemMsg);

			return false;
		}


        Keyid = keyids[0].split("|");

        // Opening new page

		parent.navigateTo('rc?command=page&page=LogList&queryid=LogsSamplePoint&param1=' + Keyid[0]);

		}


//Link of the side bar Groups

if (liste == 'Groups') {

	if (keyids.length >1 ) {

			top.showMessage(top.selectOnlyOneItemMsg);

			return false;
		}

	if (keyids=="") {

			top.showMessage(top.selectAtleastOneItemMsg);

			return false;
		}


        Keyid = keyids[0].split("|");

        // Opening new page

		 parent.navigateTo('rc?command=page&page=GroupList&queryid=AllPointsGroup&param1=' + Keyid[0]);

		}


//Link of the side bar Specifications

if (liste == 'Specifications') {

	 if (keyids.length >1 ) {

			top.showMessage(top.selectOnlyOneItemMsg);

			return false;
		}

	if (keyids=="") {

			top.showMessage(top.selectAtleastOneItemMsg);

			return false;
		}


		Keyid = keyids[0].split("|");

		//Opening new page

        window.open('rc?command=page&page=SPSDISpecMaint&sdcid=SamplePoint&keyid1=' + Keyid[0]);


        }

//Link of the side bar Equipments

if (liste == 'Equipments') {


     if (keyids=="") {

			top.showMessage(top.selectAtleastOneItemMsg);

			return false;
		}



	 if (keyids.length >1 ) {

			top.showMessage(top.selectOnlyOneItemMsg);

			return false;
		}

		var securitydept =eval(document.maint_iframe.sdiedit.pr0_securitydepartment).value;

		Keyid = keyids[0].split("|");

		//Opening new page

        parent.navigateTo('rc?command=page&page=EquipmentList&queryid=AllPointsEquipment&param1=' + Keyid[0] + '&param2=' + securitydept);


        }

}










function getColIndex(columnid) {
    if (columnid.length > 0) {
        var columnlist = list_iframe.columnlistmap['list_returncolidlist'].split(';');
        for (i = 0; i < columnlist.length; i++) {
            if (columnlist[i] == columnid) {
                return i;
            }
        }
        return false;
    }
    else {
        return false;
    }
}


















/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ opensidebarlinks2() : $Date: 2021/07/30 07:15:00 $

This scripts opens pages from links of the side bar

input properties : --> trameline on which the links is
                   --> type of the link
*/



function opensidebarlinks2 (trameline,type) {


//Getting the selected keyids

var keyids=getSelectedIds().split('%3B');

var Keyid="";


//Link of the side bar Events

if (type == 'Events') {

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

		if (trameline == 'SamplePoint'){

		      // parent.navigateTo('rc?command=page&page=EventList&queryid=SamplePointsEvents&param2=SamplePoint&param1=' +Keyid[0]);
parent.navigateTo('rc?command=page&page=EventList&queryid=Event%20By%20Analysis&param1=' +Keyid[0]+'&type=SamplePoint');
			}

		if (trameline == 'Event') {

		        parent.navigateTo('rc?command=page&page=EventList&queryid=EquipmentsEvent&type=Equipment&param1=' +Keyid[0]);

            }




}

if (type == 'Events2') {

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

		if (trameline == 'SamplePoint'){

		       //parent.navigateTo('rc?command=page&page=EventList2&queryid=SamplePointsEvents&param2=SamplePoint&param1=' +Keyid[0]);
parent.navigateTo('rc?command=page&page=EventList2&queryid=Event%20By%20Analysis&param1=' +Keyid[0]+'&type=SamplePoint');
			}

		if (trameline == 'Event') {

		        parent.navigateTo('rc?command=page&page=EventList2&queryid=EquipmentsEvent&type=Equipment&param1=' +Keyid[0]);

            }




}


}
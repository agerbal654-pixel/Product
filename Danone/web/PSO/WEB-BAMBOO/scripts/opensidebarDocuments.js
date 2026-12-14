/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ opensidebarDocuments() : $Date: 2021/07/30 07:15:00 $

This scripts opens pages for Documents from links of the side bar

input properties : --> sdcid corresponding to the page on which the link of the side bar is

*/


function opensidebarDocuments(sdcid) {

  		var keyids=getSelectedIds().split('%3B');




		if (keyids.length >1 ) {

			top.showMessage(top.selectOnlyOneItemMsg);

			return false;
		}

		if (keyids=="") {

			top.showMessage(top.selectAtleastOneItemMsg);

			return false;
		}


        var Keyid = keyids[0].split("|");





		if (sdcid == "Point") {

		parent.navigateTo('rc?command=page&page=DocumentList&param1=' + sdcid + '&param2=' + Keyid + '&queryid=AllLinkDocuments');

        }


        if (sdcid == "Group of points") {

        parent.navigateTo('rc?command=page&page=DocumentList&param2=' + Keyid +  '&param1=' + sdcid + '&queryid=AllLinkDocuments');

        }

        if (sdcid == "Equipment") {

        parent.navigateTo('rc?command=page&page=DocumentList&param1=' + sdcid + '&param2=' + Keyid + '&queryid=AllLinkDocuments');

        }

        if (sdcid == "Event") {

       parent.navigateTo('rc?command=page&page=DocumentList&param1=' + sdcid + '&param2=' + Keyid + '&queryid=AllLinkDocuments');

        }

}


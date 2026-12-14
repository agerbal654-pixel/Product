/*
Projet Danone Bamboo
@author Laurent TIPHINE - SPLims
{Pages : EventList and EventMaint
$Date: 2021/07/30 07:15:00 $
This script opens the data entry page for Events }
 */

function openEventDataEntry(page, button) {

	var keyids = getSelectedIds();
	var url = "";
	var Keyids = "";

	if (page == 'list') {
		keyids = sapphire.page.list.getSelectedKeyId1();
		if (keyids.length > 0) {
			var regEx = new RegExp("%3B", "g");
			keyids = keyids.replace(regEx, "','");
		}

		if (button == 'DataEntry') {
			var pageid = 'EventDataEntry';
			var oPL = sapphire.util.propertyList.create();
			oPL.set('sdcid', 'Event');
			oPL.set('queryid', 'EventDataEntry1');
			oPL.set('param1', keyids);
			oPL.set('returntolistpage', 'rc?command=page&page=EventList&sdcid=Event' );
			sapphire.page.navigate('rc?command=page&page=' + pageid, 'N', '_parent', sapphire.util.propertyList.toForm(oPL));
			
		}

		if (button == 'ViewResults1') {
			url = 'rc?command=page&page=EventDataEntry2&sdcid=Event&queryid=EventDataEntry3&param1=' + keyids;
			openNewWindow(url, '', '1200', '800', 'scrollbars,resizable');
		}

		if (button == 'ViewResults2') {
			url = 'rc?command=page&page=EventDataEntry3&sdcid=Event&queryid=EventDataEntry2&param1=' + keyids;
			openNewWindow(url, '', '1200', '800', 'scrollbars,resizable');
		}

	}

	if (page == 'maint') {

		if (keyids.length == 0) {
			top.showMessage(selectAtleastOneItemMsg);
			return false;
		}

		if (keyids.length > 0) {
			var keyids1 = keyids.split("%3B");
			for (i = 0; i < keyids1.length; i++) {
				var keyids2 = keyids1[i].split("|");
				Keyids += "\',\'" + keyids2[0];
			}

			Keyids = Keyids.substring(3);

		}

		if (button == 'DataEntry') {
			url = 'rc?command=page&page=EventDataEntry4&sdcid=Event&queryid=EventDataEntry1&param1=' + Keyids
			openNewWindow(url, '', '1200', '800', 'scrollbars,resizable');
		}

		if (button == 'ViewResults1') {
			url = 'rc?command=page&page=EventDataEntry2&sdcid=Event&queryid=EventDataEntry1&param1=' + Keyids;
			openNewWindow(url, '', '1200', '800', 'scrollbars,resizable');
		}

		if (button == 'ViewResults2') {
			url = 'rc?command=page&page=EventDataEntry3&sdcid=Event&queryid=EventDataEntry2&param1=' + Keyids;
			openNewWindow(url, '', '1200', '800', 'scrollbars,resizable');
		}

	}

}
/*
@author AGaude
@version 2016/12/20
@description: The button can be used only on "Initial" WorkOrders.
WebPage : WorkOrderList2
 */

function checkWOStatusAtInitial() {

	if (getAndSetAtLeastOneSelectionForACB()) {
		var statusRequired = "Initial";
		var sStatus = sapphire.page.list.getSelectedValue('status');
		// For each item
		for (var i = 0; i < sStatus.split("%3B").length; i++) {
			if (sStatus.split("%3B")[i] != statusRequired) {
				top
						.showMessage('Action failed : One of the selected WorkOrders is not at "'
								+ statusRequired + '" status');
				return false;
			}
		}
		return true;
	} else {
		return false;
	}
}

function checkWOStatusAtInitialOrSenttoLab() {

	if (getAndSetAtLeastOneSelectionForACB()) {
		var statusRequired1 = "Initial";
		var statusRequired2 = "Sent to lab";
		var sStatus = sapphire.page.list.getSelectedValue('status');
		// For each item
		for (var i = 0; i < sStatus.split("%3B").length; i++) {
			if (sStatus.split("%3B")[i] != statusRequired1 && sStatus.split("%3B")[i] != statusRequired2) {
				top
						.showMessage('Action failed : One of the selected WorkOrders is not at "'
								+ statusRequired1 + '" or "'+ statusRequired2 +'" status');
				return false;
			}
		}
		return true;
	} else {
		return false;
	}
}
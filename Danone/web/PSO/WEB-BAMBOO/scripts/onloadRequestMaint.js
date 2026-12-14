/*
@author AGaude
@version 2016/11/30
@description: WorkOrder needs to be set as Y for an external request and null for an internal request. Recipient ID needs to be set as 'AS Internal Lab' for an internal request.
WebPage : RequestMaintEdit2
 */

window.attachEvent("onload", onloadRequestMaint);

function onloadRequestMaint() {

	top.showMessage('TEST : onloadRequestMaint');

	var IntExt = top.sapphire.page.request.data.IntExt;
	var root = document.sdiedit;
	var nbrows = root.__pr_rows.value;

	for (var i = 0; i < nbrows; i++) {
		if (IntExt == 'Int') {
			top.showMessage('TEST : onloadRequestMaint - Internal');
			sapphire.page.maint.setFieldValue('sdiedit', 'recipientid',
					'AS Internal Labs', '', false, true);
		} else if (IntExt == 'Ext') {
			top.showMessage('TEST : onloadRequestMaint - External');
			sapphire.page.maint.setFieldValue('sdiedit', 'u_workorder', 'Y',
					'', false, true);
		}
	}
}

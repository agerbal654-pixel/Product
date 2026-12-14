/*
@Author : Zine Fenjar;
@Date : 10/11/2018 14:50
@Description : Setting value from linked sdc columns
@webpage : LV_IncdtActiveMaint(U)
*/

sapphire.events.attachEvent(this,'onload', doIt);

function doIt(){
	var complaintquantity = sapphire.page.maint.getFieldValue('u_complaintquantity');
	var batchqty = sapphire.page.maint.getFieldValue('batchqty');
	var returnedquantity = sapphire.page.maint.getFieldValue('u_returnedquantity');

	if (!Boolean(returnedquantity)){
		document.getElementById('pr0_u_returnedquantity').value = batchqty
		};
	if (!Boolean(complaintquantity)){
		document.getElementById('pr0_u_complaintquantity').value = batchqty
		};

}
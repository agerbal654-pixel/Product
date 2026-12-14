/**
 *	Projet DANONE SHIVA
 *
 *	Description :
 *
 *
 * 	@author Sylvette Grandino - SPLIMS Date: 22/07/2013
 *	@version 1
 */
sapphire.events.attachEvent( window, "onload", CheckAllSDIs);

function CheckAllSDIs(fields) {

	var nbrows = document.sdiedit.__pr_rows.value;
	if (nbrows > '1') {
		document.getElementById('maint_selectAll').checked = true;
		document.getElementById('maint_selectAll').disabled = true;
	}

    return true;
}
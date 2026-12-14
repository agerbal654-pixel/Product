/**
 *	Projet Bamboo
 *
 *	Description : Script changer the caractere of element page
 *
 * 	@author Zhufu LIU - SPLims
 *
 * 		$Vision: 1.0 $
 * 		$Date: 2021/07/30 07:15:00 $
 *
 */

 window.attachEvent('onload', onloadControlplanMaint);

 function onloadControlplanMaint(){

	var form = window.parent.document.maint_iframe;
	var a2_tab = form.a2_controlitem;

	var rows = a2_tab.length;

	for(i=0; i<rows; i++){

		/*
    	document.getElementById('controlitem_paramlistversionid_' + i).fireEvent( "onchange" );
		document.getElementById('controlitem_paramlistversionid_' + i).setAttribute('readOnly','readOnly');
		*/


		document.getElementById('controlitem_paramlistid_' + i).fireEvent( "onchange" );
		document.getElementById('controlitem_paramlistid_' + i).setAttribute('readOnly','readOnly');

		document.getElementById('controlitem_variantid_' + i).fireEvent( "onchange" );
		document.getElementById('controlitem_variantid_' + i).setAttribute('readOnly','readOnly');

		/*
		document.getElementById('controlitem_department_' + i).fireEvent( "onchange" );
		document.getElementById('controlitem_department_' + i).setAttribute('readOnly','readOnly');
		*/
	}
 }

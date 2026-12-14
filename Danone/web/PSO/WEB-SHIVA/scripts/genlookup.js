/**
 *	Copyright (c) 2004 LabVantage.  All rights reserved.
 *
 * 	This software and documentation is the confidential and proprietary
 * 	information of LabVantage. ("Confidential Information").
 * 	You shall not disclose such Confidential Information and shall use
 * 	it only in accordance with the terms of the license agreement you
 * 	entered into with LabVantage.
 *
 * 	If you are not authorized by LabVantage to utilize this
 * 	software and/or documentation, you must immediately discontinue any
 * 	further use or viewing of this software and documentation.
 * 	Violaters will be prosecuted to the fullest extent of the law by
 * 	LabVantage.
 *
 * 	Developed by LabVantage.
 * 	1160 US Highway 22 East
 * 	Bridgewater, NJ, 08807
 */
/**
 *	Description:
 *    This Script will be used to make the generic Lookup page for different parameters.
*     User can used it for all purpose for lookup value assigning on the different fields on the maint form.
*     This functuin can assign n numbers of values on the maint form field or any custom form filed also.
*
*     Invoking this function an example is given below:
*     Example :javascript:parent.genLookup('empid=[u_employeeid];fname=[firstname];lname=[lastname];email=[enailofficial]')
*     where empid, fname, lname, email are form field name and
*     u_employeeid, firstname, lastname, enailofficial all are the SDC fields which must be available on the Lookuppage.
*     all key=value must be ";" (semicolon) separated.

 * 	@author Subrata
 *	@version
 * 		$Author: dsoares $
 * 		$Source: /extra/CVS/profserv/DanoneWorld/web/PSO/WEB-SHIVA/scripts/genlookup.js,v $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:03 $
 * 		$State: Exp $
 * 		$Id: genlookup.js,v 1.1.1.1 2021/07/30 07:15:03 dsoares Exp $
 */

function genLookup(parameterfield) 	{
	var rowprefix = "";
	var arr;
	var startpos;
	var endpos;
	var fieldArray;
	
	// check the null  of parameterfield
	if(parameterfield != '') {
		fieldArray = parameterfield.split(';');
	}
	
	for (i = 0 ;i < fieldArray.length ; i++) {
		if ( fieldArray[i].length > 0 ) {
			if(fieldId != undefined && fieldId != '') {
				// Evaluating prefix
				var re = new RegExp("_pr[0-9]{1,}_","");
				re.compile("pr[0-9]{1,}_","");
				arr = re.exec(fieldId); 
				if (arr != null){
					startpos = arr.index;//17
					endpos = arr.lastIndex;//23
					rowprefix = fieldId.substring(0, endpos); //_pr12_
				}
				var idx = fieldArray[i].indexOf("=");
				var fieldName = "";
				var fieldValue = "";
				if(idx >= 0 ){
					fieldName = fieldArray[i].substring(0,idx);
					fieldValue = fieldArray[i].substring(idx + 1);
					try{							
						window.opener.document.getElementById( rowprefix + fieldName).value = fieldValue;
						window.opener.document.getElementById(rowprefix + fieldName).fireEvent( "onchange" );
						window.opener.sdiSetRowUpdateFromId(rowprefix + fieldName);
					}catch(err){}
				}
			}
		}
	}
	window.close();
}



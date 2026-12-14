/**
 *	Copyright (c) 2003 LabVantage.  All rights reserved.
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
 *	Description: To load the Upload.jsp and call the action AcceptELW.
 *
 *
 * 	@author Subrata Haldar
 *	@version
 * 		$Author: dsoares $
 * 		$Source: /extra/CVS/profserv/DanoneWorld/web/PSO/WEB-SHIVA/scripts/acceptelw.js,v $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:03 $
 * 		$State: Exp $
 * 		$Id: acceptelw.js,v 1.1.1.1 2021/07/30 07:15:03 dsoares Exp $
 */

function loadAcceptELW(Type){
  var user = document.frmSubmit.currentuser;
  var keyid1 = getSelectedIds();
  if(keyid1=='' || keyid1==null){
     alert("Please Select the ELW record");
     return false;
  }
  window.open('rc?command=page&page=AcceptELW&keyid1='+keyid1);
  return true;
}
/**
 * Copyright (c) 2007 SPLIMS LabVantage.  All rights reserved.
 * <p/>
 * This software and documentation is the confidential and proprietary
 * information of SPLIMS LabVantage. ("Confidential Information").
 * You shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement you
 * entered into with SPLIMS LabVantage.
 * <p/>
 * If you are not authorized by SPLIMS LabVantage to utilize this
 * software and/or documentation, you must immediately discontinue any
 * further use or viewing of this software and documentation.
 * Violaters will be prosecuted to the fullest extent of the law by
 * SPLIMS LabVantage.
 * <p/>
 * Developed by SPLIMS LabVantage.
 * 11, Jules Hardouin Mansart
 * 92600 ASNIERES SUR SEINE
 * <p/>
 **/
/**
 * Author: SOARES David
 * Society: SPLIMS
 * File: getCommentForELW.js
 * Creation: 2007/09/04
 * Modifications:
 *
 **/

/* This function open a javascript prompt to enter a comment for ELW generation */

function getCommentsForELW() {
 
  var message = "Comment:";
  var comments = prompt(message, "");
  //alert(comments);
  
  var fieldid = "document.submitdata.action_comments.value"; 
  
  try {
    eval(fieldid);
    //alert("Update existing field with " + comments);
    var oField = document.submitdata.action_comments;
    eval( document.submitdata.action_comments.value = comments);
  }

  catch(err) {
    //alert("Creation new field with " + comments);
    addField(document.getElementById("submitdata"), "hidden", "action_comments", comments, "action_comments");
  }
  
  return true;
   
}
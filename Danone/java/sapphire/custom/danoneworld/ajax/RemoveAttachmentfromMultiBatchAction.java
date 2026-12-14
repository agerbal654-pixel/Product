/*

 * Copyright (c) 2010 LabVantage. All rights reserved.

 * This software and documentation is the confidential and proprietary

 * information of LabVantage. ("Confidential Information").

 * You shall not disclose such Confidential Information and shall use

 * it only in accordance with the terms of the license agreement you

 * entered into with LabVantage.

 * If you are not authorized by LabVantage to utilize this

 * software and/or documentation, you must immediately discontinue any

 * further use or viewing of this software and documentation.

 * Violaters will be prosecuted to the fullest extent of the law by

 * LabVantage.

 *

 * Developed by LabVantage.

 * 265 Davidson Avenue

 * Somerset, NJ 08873

 *

 * $$Author: tathagatad $

 * $$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/ajax/RemoveAttachmentfromMultiBatchAction.java,v $

 * $$Revision: 1.3 $

 * $$Date: 2024/08/11 18:37:22 $

 * $$State: Exp $

 * $$Id: RemoveAttachmentfromMultiBatchAction.java,v 1.3 2024/08/11 18:37:22 tathagatad Exp $

 *

 */
package sapphire.custom.danoneworld.ajax;

import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


public class RemoveAttachmentfromMultiBatchAction extends BaseAjaxRequest {
    static final String LABVANTAGE_CVS_ID = "$$Revision: 1.3 $";
    private AjaxResponse ajaxResponse;
    public void processRequest(HttpServletRequest request, HttpServletResponse response,
                               ServletContext servletContext) throws ServletException {

        ajaxResponse = new AjaxResponse(request, response);

        String batchid = this.ajaxResponse.getRequestParameter("u_batchid", ""); //getting batchid from JS
        String attachmentLinkIdStr = this.ajaxResponse.getRequestParameter("u_attachmentlinkid", ""); //getting attachmentlinkids from JS
        String attachmentnum = this.ajaxResponse.getRequestParameter("attachmentnum", ""); //getting attachmentnum from JS

        String[] arrAttachmentnum = attachmentnum.split( ";" );

        String[] arrAttachmentLinkId = attachmentLinkIdStr.split(";");

        String stAttachmentLinkIdFinal = "";

        if(arrAttachmentLinkId != null && arrAttachmentLinkId.length != 0){ //clearing all the blanks from attachmentLinkIdStr
            for(int i = 0; i < arrAttachmentLinkId.length; i++){
                if(!arrAttachmentLinkId[i].isEmpty()){
                    stAttachmentLinkIdFinal += ";"+arrAttachmentLinkId[i];
                }
            }
            stAttachmentLinkIdFinal = stAttachmentLinkIdFinal.isEmpty() ? "" : stAttachmentLinkIdFinal.substring( 1 );
        }

        if(!stAttachmentLinkIdFinal.isEmpty()){ // When in selected values, there exists copied attachment

            SafeSQL sf = new SafeSQL();
            String getConnectedBatches = "select keyid1, attachmentnum from sdiattachment where sdcid= 'Batch' and u_attachmentlinkid in ("+sf.addIn(stAttachmentLinkIdFinal, BaseAction.DEFAULT_SEPARATOR)+ ") and keyid1 <> " +sf.addVar(batchid) + " order by u_attachmentlinkid";

            DataSet connectedBatchesDS = this.getQueryProcessor().getPreparedSqlDataSet(getConnectedBatches, sf.getValues());

            if(connectedBatchesDS != null && connectedBatchesDS.getRowCount() > 0) {

                for ( int i = 0; i < arrAttachmentnum.length; i++ ) {
                    int newRow = connectedBatchesDS.addRow();
                    connectedBatchesDS.setValue( newRow, "keyid1", batchid );
                    connectedBatchesDS.setValue( newRow, "attachmentnum", arrAttachmentnum[i] );
                }

                String batchIds = connectedBatchesDS.getColumnValues("keyid1", ";");
                String attachmentNum = connectedBatchesDS.getColumnValues("attachmentnum", ";");
                PropertyList deletePl = new PropertyList();
                deletePl.setProperty("sdcid","Batch");
                deletePl.setProperty("keyid1", batchIds);
                deletePl.setProperty("attachmentnum", attachmentNum);
                try {
                    this.getActionProcessor().processAction("DeleteSDIAttachment", "1", deletePl);
                    ajaxResponse.addCallbackArgument("Message", "Successful!!");
                    ajaxResponse.print();
                }catch (ActionException e){
                    Logger.logInfo(e.getMessage());
                    ajaxResponse.addCallbackArgument("Message", "Failed!!");
                    ajaxResponse.print();
                }

            }
        }
        else{
            String keyid1s = "";
            for ( int i = 0; i < arrAttachmentnum.length; i++ ) {
                keyid1s += ";"+batchid;
            }
            keyid1s = keyid1s.substring( 1 );

            PropertyList deletePl = new PropertyList();
            deletePl.setProperty("sdcid","Batch");
            deletePl.setProperty("keyid1", keyid1s);
            deletePl.setProperty("attachmentnum", attachmentnum);
            try {
                this.getActionProcessor().processAction("DeleteSDIAttachment", "1", deletePl);
                ajaxResponse.addCallbackArgument("Message", "Successful!!");
                ajaxResponse.print();
            }catch (ActionException e){
                Logger.logInfo(e.getMessage());
                ajaxResponse.addCallbackArgument("Message", "Failed!!");
                ajaxResponse.print();
            }

        }


    }

}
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

 * $$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/ajax/RemoveAttachmentfromMultiBatch.java,v $

 * $$Revision: 1.3 $

 * $$Date: 2024/08/11 18:26:55 $

 * $$State: Exp $

 * $$Id: RemoveAttachmentfromMultiBatch.java,v 1.3 2024/08/11 18:26:55 tathagatad Exp $

 *

 */
package sapphire.custom.danoneworld.ajax;

import com.labvantage.sapphire.PropertyList;
import sapphire.action.BaseAction;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;

public class RemoveAttachmentfromMultiBatch extends BaseAjaxRequest {

    private AjaxResponse ajaxResponse;
    static final String LABVANTAGE_CVS_ID = "$$Revision: 1.3 $";

    @Override
    public void processRequest(HttpServletRequest request, HttpServletResponse response,
                               ServletContext servletContext) throws ServletException {

        ajaxResponse = new AjaxResponse(request, response);

        String batchid = this.ajaxResponse.getRequestParameter("u_batchid", ""); //getting batchid from JS
        String attachmentLinkIdStr = this.ajaxResponse.getRequestParameter("u_attachmentlinkid", ""); //getting attachmentlinkids from JS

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

        StringBuilder connectedBatches = new StringBuilder();

        if(!stAttachmentLinkIdFinal.isEmpty()){
            SafeSQL sf = new SafeSQL();
            String getConnectedBatches = "select keyid1, attachmentdesc from sdiattachment where sdcid= 'Batch' and u_attachmentlinkid in ("+sf.addIn(stAttachmentLinkIdFinal, BaseAction.DEFAULT_SEPARATOR)+ ") and keyid1 <> " +sf.addVar(batchid) + " order by u_attachmentlinkid";

            DataSet connectedBatchesDS = this.getQueryProcessor().getPreparedSqlDataSet(getConnectedBatches, sf.getValues());

            if( connectedBatchesDS != null && connectedBatchesDS.getRowCount() > 0 ){
                connectedBatchesDS.sort( "attachmentdesc" );
                ArrayList<DataSet> alConnectedBatches = connectedBatchesDS.getGroupedDataSets( "attachmentdesc" );

                if ( alConnectedBatches.size() > 0 ){
                    for(DataSet dsConnectedBatches : alConnectedBatches){
                        String desc = dsConnectedBatches.getValue(0, "attachmentdesc");
                        Logger.logInfo("Attachment Desc: " + desc);
                        String batchIds = dsConnectedBatches.getColumnValues("keyid1", ",");
                        Logger.logInfo("Batch Ids: " + batchIds);
                        connectedBatches.append(desc+": "+batchIds+"<br>");
                        Logger.logInfo("Message: " + connectedBatches);
                    }
                }
            }
            else{
                connectedBatches.append("False");
            }
        }
        else{
            connectedBatches.append("False");
        }
        ajaxResponse.addCallbackArgument("attachmentBatches", connectedBatches);
        ajaxResponse.print();

    }
}
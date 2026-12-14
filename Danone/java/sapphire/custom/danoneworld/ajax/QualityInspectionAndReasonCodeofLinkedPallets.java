package sapphire.custom.danoneworld.ajax;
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
* Description:
*
* @author puja.agarwal
* @version Author: puja.agarwal $
Date: 5/9/2024 $
Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/ajax/QualityInspectionAndReasonCodeofLinkedPallets $
Revision: $
Id: QualityInspectionAndReasonCodeofLinkedPallets $
*/

import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


public class QualityInspectionAndReasonCodeofLinkedPallets extends BaseAjaxRequest {

    private AjaxResponse ajaxResponse;

    public void processRequest(HttpServletRequest request,
                               HttpServletResponse response, ServletContext servletContext)
            throws ServletException {

        ajaxResponse = new AjaxResponse(request, response);

        String incidentid = ajaxResponse.getRequestParameter("incidentid", "");
        SafeSQL sf = new SafeSQL();
        String checkQI = "select u_qualityinspection from incidentu_pallet where incidentid= " + sf.addVar(incidentid);

        DataSet QIds = this.getQueryProcessor().getPreparedSqlDataSet(checkQI, sf.getValues());
        sf.reset();
        String flagQI = "false";

        if (QIds.getRowCount() > 0) {
            for (int i = 0; i < QIds.getRowCount(); i++) {
                String str2 = QIds.getValue(i, "u_qualityinspection");
                if (str2.equalsIgnoreCase("Y")) {
                    flagQI = "true";  //Checking if the pallets of current incident are already blocked.
                    break;
                }
            }
        }
        Logger.logInfo("FlagQI: "+ flagQI);
        if (flagQI.equalsIgnoreCase("true")) {
            ajaxResponse.addCallbackArgument("checkQIReasonCode", flagQI);
            ajaxResponse.print();
            return;
        }

        String reasonCodeflag = checkReasonCodeforConnectedIncidents(incidentid);
        ajaxResponse.addCallbackArgument("checkQIReasonCode", reasonCodeflag);
        ajaxResponse.print();

    }
    // Method to check if the reasoncode for all other incidents linked with the pallet is similar or not.
    private String checkReasonCodeforConnectedIncidents(String incidentid) {

        SafeSQL sf = new SafeSQL();
        String currentReasonCode = "select u_reasoncode from incident where incidentid= " + sf.addVar(incidentid);
        DataSet reasonCodeDs = this.getQueryProcessor().getPreparedSqlDataSet(currentReasonCode, sf.getValues());
        String reasoncode = "";

        if (reasonCodeDs.getRowCount() > 0) {
            reasoncode= reasonCodeDs.getValue(0,"u_reasoncode");
        }

        sf.reset();
        String connectedReasonCodes = "select incidentid, u_reasoncode from incident where incidentid in \n" +
                "(select distinct ip.incidentid from incidentu_pallet ip where ip.incidentid in \n" +
                "(select ip.incidentid from incidentu_pallet ip where ip.u_palletid in \n" +
                "(select u_palletid from incidentu_pallet where incidentid= "+ sf.addVar(incidentid)+") \n" +
                "and ip.incidentid <> "+ sf.addVar(incidentid)+") )" ;
        DataSet connectedReasonCodesDs = this.getQueryProcessor().getPreparedSqlDataSet(connectedReasonCodes, sf.getValues());

        String flag = "NotSimilar";

        if (connectedReasonCodesDs.getRowCount() > 0) {
            for(int i=0;i<connectedReasonCodesDs.getRowCount();i++){
                if(connectedReasonCodesDs.getValue(i, "u_reasoncode").equalsIgnoreCase(reasoncode)){
                    flag = "Similar";
                    break;
                }
            }
        }
        return flag;
    }
}
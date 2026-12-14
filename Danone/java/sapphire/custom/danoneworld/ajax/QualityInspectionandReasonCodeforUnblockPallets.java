package sapphire.custom.danoneworld.ajax;/*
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
Date: 5/20/2024 $
Source: /extra/CVS/profserv/java/java/sapphire.custom.danoneworld.ajax/QualityInspectionforUnblockPallets $
Revision: $
Id: QualityInspectionforUnblockPallets $
*/

import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;
import sapphire.util.Logger;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class QualityInspectionandReasonCodeforUnblockPallets extends BaseAjaxRequest {

    private AjaxResponse ajaxResponse;
    @Override
    public void processRequest(HttpServletRequest request, HttpServletResponse response,
                               ServletContext servletContext) throws ServletException {

        ajaxResponse = new AjaxResponse(request, response);

        String incidentid = ajaxResponse.getRequestParameter("incidentid", "");

        String palletid = this.ajaxResponse.getRequestParameter("u_palletid", "");

        String reasoncode= checkReasonCode(incidentid);

        if (reasoncode == null || reasoncode.isEmpty()) {
            ajaxResponse.addCallbackArgument("checkReasonCodeValueandQI", reasoncode);
            ajaxResponse.print();
            return;
        }
        String flagQI= checkQualityInspection(incidentid,palletid);

        ajaxResponse.addCallbackArgument("checkReasonCodeValueandQI", flagQI);
        ajaxResponse.print();

    }

    // Checking if reason code for the incident is present or not.
    private String checkReasonCode(String incidentid){

        SafeSQL sf = new SafeSQL();

        String currentReasonCode = "select u_reasoncode from incident where incidentid= " + sf.addVar(incidentid);
        DataSet reasonCodeDs = this.getQueryProcessor().getPreparedSqlDataSet(currentReasonCode, sf.getValues());
        String reasoncode = "";

        if (reasonCodeDs.getRowCount() > 0) {
            reasoncode= reasonCodeDs.getValue(0,"u_reasoncode");
        }

        return  reasoncode;
    }
    // Checking QI value
    private String checkQualityInspection(String incidentid, String palletid){

        SafeSQL sf = new SafeSQL();
        String checkQI = "select u_qualityinspection from incidentu_pallet where incidentid= " + sf.addVar(incidentid) + " and u_palletid in ('" + palletid.replaceAll(";", "','") + "')";
        DataSet QIds = this.getQueryProcessor().getPreparedSqlDataSet(checkQI, sf.getValues());

        String flagQI = "false";

        if (QIds.getRowCount() > 0) {
            for (int i = 0; i < QIds.getRowCount(); i++) {
                String str2 = QIds.getValue(i, "u_qualityinspection");
                if (str2== null || str2.equalsIgnoreCase("N")) {
                    flagQI = "true";
                    break;
                }
            }
        }
        Logger.logInfo("FlagQI: "+ flagQI);

        return flagQI;

    }
}

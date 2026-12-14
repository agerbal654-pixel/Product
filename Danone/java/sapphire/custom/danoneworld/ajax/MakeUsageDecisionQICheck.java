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
Date: 5/27/2024 $
Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/ajax/MakeUsageDecision $
Revision: $
Id: MakeUsageDecision $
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
import java.util.HashMap;

public class MakeUsageDecisionQICheck extends BaseAjaxRequest {

    private AjaxResponse ajaxResponse;


    @Override
    public void processRequest(HttpServletRequest request, HttpServletResponse response,
                               ServletContext servletContext) throws ServletException {


        ajaxResponse = new AjaxResponse(request, response);

        String palletidStr = this.ajaxResponse.getRequestParameter("u_palletid", ""); //getting palletIds from JS
        String[] palletidArr = palletidStr.split(";");
        String newUDStr = this.ajaxResponse.getRequestParameter("newUsageDecision");  //getting UsageDesicion(New) from JS
        String[] newUDArr = newUDStr.split(";");
        String palletsQIStr = this.ajaxResponse.getRequestParameter("qualityInspection");  //getting qualityInspection from JS
        String[] palletsQIArr = palletsQIStr.split(";");
        String currentUDStr = this.ajaxResponse.getRequestParameter("currentUsageDecision");  //getting qualityInspection from JS
        String[] currentUDArr = currentUDStr.split(";");
        //String reasonCode= this.ajaxResponse.getRequestParameter("reasonCode");  //getting qualityInspection from JS

        String returnFlag = "";

        // setting conditions for allowable and non-allowable status(usage decision) changes
        for (int i = 0; i < palletidArr.length; i++) {
            String currentUD = currentUDArr[i];
            if (currentUD.equalsIgnoreCase("Approved")) {
                //handle the approved currentUD
                String newUD = newUDArr[i];
                if (newUD.equalsIgnoreCase("9")) {
                    //handle Reworked after approved
                    returnFlag = "allowed";
                } else if (newUD.equalsIgnoreCase("8")) {
                    //handle rejected after approved
                    String qualityInspection = palletsQIArr[i];
                    if (qualityInspection.equalsIgnoreCase("No")) {
                        returnFlag = "allowed";
                    } else {
                        //if QI= Yes, compare reason code of connected incidents
                        String palletId = palletidArr[i];
                        String reasonCodeFlag = checkReasonCode(palletId);
                        if (reasonCodeFlag.equalsIgnoreCase("NotSimilar")) {
                            returnFlag = "allowed";
                        } else {
                            returnFlag = "Similar";
                            ajaxResponse.addCallbackArgument("checkCurrentUDandReason", returnFlag);
                            ajaxResponse.print();
                            return;
                        }
                    }
                } else {
                    returnFlag = "notAllowed";
                    ajaxResponse.addCallbackArgument("checkCurrentUDandReason", returnFlag);
                    ajaxResponse.print();
                    return;
                }

            } else {
                //handle the 'null' currentUD
                String newUD = newUDArr[i];
                if (newUD.equalsIgnoreCase("0")) {
                    //handle approved
                    returnFlag = "allowed";
                } else if (newUD.equalsIgnoreCase("1")) {
                    //handle reworked
                    returnFlag = "allowed";
                } else if (newUD.equalsIgnoreCase("2")) {
                    //handle rejected
                    String qualityInspection = palletsQIArr[i];
                    if (qualityInspection.equalsIgnoreCase("No")) {
                        returnFlag = "allowed";
                    } else {
                        String palletId = palletidArr[i];
                        String reasonCodeFlag = checkReasonCode(palletId);
                        if (reasonCodeFlag.equalsIgnoreCase("NotSimilar")) {
                            returnFlag = "allowed";
                        } else {
                            returnFlag = "Similar";
                            ajaxResponse.addCallbackArgument("checkCurrentUDandReason", returnFlag);
                            ajaxResponse.print();
                            return;
                        }
                    }
                } else {
                    returnFlag = "notAllowed";
                    ajaxResponse.addCallbackArgument("checkCurrentUDandReason", returnFlag);
                    ajaxResponse.print();
                    return;
                }

            }
        }

        ajaxResponse.addCallbackArgument("checkCurrentUDandReason", returnFlag);
        ajaxResponse.print();

    }

    //Checking reason code conditions for changing status of pallet to rejected.
    private String checkReasonCode(String palletIDwithQIYes) {

        SafeSQL sf = new SafeSQL();
        String getincidentReasonCode = "select ip.incidentid, u_reasoncode, ip.u_palletid from incidentu_pallet ip" +
                " join incident inc on ip.incidentid= inc.incidentid" +
                " where ip.u_palletid in (" + sf.addVar(palletIDwithQIYes) + ") order by ip.u_palletid;";

        DataSet reasonCodeofIncidents = this.getQueryProcessor().getPreparedSqlDataSet(getincidentReasonCode, sf.getValues());

        sf.reset();

        String getPalletReasonCode = "select u_palletid, reasoncode from u_pallet where u_palletid in (" + sf.addVar(palletIDwithQIYes) + ")";
        DataSet reasonCodeofPallets = this.getQueryProcessor().getPreparedSqlDataSet(getPalletReasonCode, sf.getValues());

        String[] palltetids = palletIDwithQIYes.split("','");

        String reasonCodeFlag = "NotSimilar";

        if (reasonCodeofPallets != null && reasonCodeofPallets.getRowCount() > 0) {

            for (int i = 0; i < reasonCodeofPallets.getRowCount(); i++) {
                String palletId = reasonCodeofPallets.getValue(i, "u_palletid");
                String reasonCode = reasonCodeofPallets.getValue(i, "reasoncode");

                if (reasonCode != null && !reasonCode.isEmpty()) {
                    HashMap hmFilter = new HashMap();
                    hmFilter.put("u_palletid", palletId);
                    DataSet dsFilter = reasonCodeofIncidents.getFilteredDataSet(hmFilter);  //Filtering Dataset as of palletid
                    if (dsFilter.getRowCount() > 0) {
                        for (int j = 0; j < dsFilter.getRowCount(); j++) {
                            String incidentReasonCode = dsFilter.getValue(j, "u_reasoncode");
//                            Logger.logInfo("Reason Code: " + reasonCode);
//                            Logger.logInfo("Incident Reason Code: " + incidentReasonCode);
//                            Logger.logInfo("if condition 1" + reasonCode.equalsIgnoreCase(incidentReasonCode));
                            if (reasonCode.equalsIgnoreCase(incidentReasonCode)) {
                                reasonCodeFlag = "Similar";
                                break;
                            }
                        }
//                        Logger.logInfo("Incident Reason Code: " + reasonCodeFlag);
//                        Logger.logInfo("if condition 2: " + reasonCodeFlag.equalsIgnoreCase("Similar"));
                        if (reasonCodeFlag.equalsIgnoreCase("Similar")) {
                            break;
                        }
                    }
                    hmFilter.clear();
                    dsFilter.clear();
                    //continue;
                }
//                else {
//                    HashMap hmFilter = new HashMap();
//                    hmFilter.put("u_palltetid", palletId);
//                    DataSet dsFilter = reasonCodeofIncidents.getFilteredDataSet(hmFilter);  //Filtering Dataset as of palletid
//                    if (dsFilter.getRowCount() > 0) {
//                        for (int j = 0; j < dsFilter.getRowCount(); j++) {
//                            String incidentReasonCode = dsFilter.getValue(j, "u_reasoncode");
//                            Logger.logInfo("Reason Code: " + reasonCode);
//                            Logger.logInfo("Incident Reason Code: " + incidentReasonCode);
//                            Logger.logInfo("if condition 1" + reasonCode.equalsIgnoreCase(incidentReasonCode));
//                            if (reasonCode.equalsIgnoreCase(incidentReasonCode)) {
//                                reasonCodeFlag = "Similar";
//                                break;
//                            }
//                        }
//                        Logger.logInfo("Incident Reason Code: " + reasonCodeFlag);
//                        Logger.logInfo("if condition 2: " + reasonCodeFlag.equalsIgnoreCase("Similar"));
//                        if (reasonCodeFlag.equalsIgnoreCase("Similar")) {
//                            break;
//                        }
//                    }
//                    hmFilter.clear();
//                    dsFilter.clear();
//                }
            }
        }
        Logger.logInfo("Returned value: " + reasonCodeFlag);

        return reasonCodeFlag;
    }
}

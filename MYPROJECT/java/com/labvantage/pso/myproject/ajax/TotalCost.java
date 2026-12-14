package com.labvantage.pso.myproject.ajax;

import org.freehep.graphics2d.font.Symbol;
import sapphire.SapphireException;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.util.SafeSQL;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.sql.ResultSet;
import java.time.Period;
import  java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class TotalCost extends BaseAjaxRequest {
    @Override
    public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext) throws ServletException {
        logger.logInfo("Int Ajax");
        AjaxResponse ajaxResponse = new AjaxResponse(request, response);

        SDIData sdiData = new SDIData();
        DataSet patRequestDetail = sdiData.getDataset(SDIData.getDatasetNameByTableName("u_patientrequest3_detail"));
        int count = patRequestDetail.getRowCount();
        System.out.println(count);

        int total_cost=0;
        for (int i = 0; i < patRequestDetail.size(); i++) {
            int test_cost = Integer.parseInt(patRequestDetail.getValue(i, "costtest"));
            total_cost += test_cost;
        }

        System.out.println(total_cost);

        try{
//            int costtest = 0;
//            SafeSQL sf = new SafeSQL();
//            String strSQL = "select sum(costtest) from u_patientrequest3_detail group by u_patientrequests3id;";
//            DataSet mydataSet = getQueryProcessor().getPreparedSqlDataSet(strSQL, sf.getValues());
//            costtest = Integer.parseInt(mydataSet.getValue(0, "costtest"));
//
////            logger.logInfo();
//
//            if(mydataSet == null) {
//                throw new SapphireException("General Error", SapphireException.TYPE_FAILURE, "failed get Sample details");
//            }

            logger.logInfo("End");
//            stateList = mydataSet.getColumnValues("cost", ";");
            ajaxResponse.addCallbackArgument("cost", total_cost) ;
            ajaxResponse.print();

        }
        catch (Exception se) {
            logger.error("Ajax Class Exception" + logName + se.getMessage());
        }

    }
}





//    public void postAddDetail(SDIData sdiData, PropertyList actionProps ) throws SapphireException {
//        Logger.logInfo( "SDCRule for Patient Request postAddDetail Starts" );
//
//        DataSet patRequestDetail = sdiData.getDataset(SDIData.getDatasetNameByTableName("u_patient_request_test"));
//        int count = patRequestDetail.getRowCount();
//
//        int total_cost = 0;
//        String pReqID = patRequestDetail.getValue(0,"u_patient_requestid");
//        SafeSQL sf = new SafeSQL();
//        String strSQL = "select * from u_patient_request where u_patient_requestid= " + sf.addVar(pReqID) + "";
//        DataSet patReqData = getQueryProcessor().getPreparedSqlDataSet(strSQL, sf.getValues());
//        total_cost += Integer.parseInt(patReqData.getValue(0, "total_cost"));
//
//
//        PropertyList incPl = new PropertyList();
//        incPl.setProperty(EditSDI.PROPERTY_SDCID, "Patient_Request");
//        incPl.setProperty(EditSDI.PROPERTY_KEYID1, pReqID);
//
//        if(count > 0) {
//            for (int i = 0; i < patRequestDetail.size(); i++) {
//                int test_cost = Integer.parseInt(patRequestDetail.getValue(i, "test_cost"));
//                total_cost += test_cost;
//            }
//            try {
//                logger.logInfo("Inside try action");
//                incPl.setProperty("total_cost", String.valueOf(total_cost));
//                getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, incPl);
//            } catch (ActionException ae) {
//                logger.logInfo("Exception Caught");
//            }
//        } else {
//            throw new SapphireException("Failure", SapphireException.TYPE_FAILURE, "Exception Occured in Patient Request");
//        }
//    }




















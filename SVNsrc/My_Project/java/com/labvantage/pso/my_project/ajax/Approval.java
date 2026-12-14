package com.labvantage.pso.my_project.ajax;

import sapphire.action.EditSDI;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Approval extends BaseAjaxRequest {

    @Override
    public void processRequest(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, ServletContext servletContext) throws ServletException {

        logger.info("Approval Started...");
        logger.info("Request: " + httpServletRequest);

        AjaxResponse ajaxResponse = new AjaxResponse(httpServletRequest, httpServletResponse);
        try{
//            String rows = ajaxResponse.getRequestParameter("rows");
            String keyid1 = ajaxResponse.getRequestParameter("keyid1");

            logger.info("Key ID: " + keyid1);

            SafeSQL safeSQL = new SafeSQL();
            String countQuery = "select count(*) as countRows from sdiapproval where sdcid='PersonRequest' and keyid1=" + safeSQL.addVar(keyid1) + "";
            DataSet countDataSet = getQueryProcessor().getPreparedSqlDataSet(countQuery, safeSQL.getValues());
            int rows = countDataSet.getRowCount();

            logger.info("Rows: " + rows);

            if (Integer.parseInt(String.valueOf(rows)) > 0) {
                PropertyList propertyList = new PropertyList();

                propertyList.setProperty(EditSDI.PROPERTY_SDCID, "PersonRequest");
                propertyList.setProperty(EditSDI.PROPERTY_KEYID1, keyid1);
                propertyList.setProperty("status", "PendingApproval");

                getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, propertyList);
                logger.info("PersonRequest " + keyid1 + " status updated to PendingApproval.");
            }

        }
        catch(Exception exception){
            logger.error("Ajax error exception " + exception.getMessage());
            System.out.println(exception);
        }

        ajaxResponse.print();

    }
}

package com.labvantage.pso.myproject.ajax;
import sapphire.SapphireException;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
public class CountryState extends BaseAjaxRequest {
    @Override
    public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext) throws ServletException {

        AjaxResponse ajaxResponse = new AjaxResponse(request, response);
        String countryCode = ajaxResponse.getRequestParameter("countryCode");
        String stateList = " ";

        try {
            StringBuilder sqlquery = new StringBuilder("select state from u_statesofcountry where u_eagles_countryid =  " + "'"  + countryCode + "'"  );
            DataSet mydataSet = getQueryProcessor().getSqlDataSet(sqlquery.toString());
            System.out.println(mydataSet);
            if(mydataSet == null){
                throw new SapphireException("General Error", SapphireException.TYPE_FAILURE, "failed get Sample details");
            }
            stateList = mydataSet.getColumnValues("state", ";");
            ajaxResponse.addCallbackArgument("state",stateList) ;
            ajaxResponse.print();
        }
        catch (Exception se) {
            logger.error("Ajax Class Exception" + logName + se.getMessage());
        }

    }
}
package com.labvantage.pso.my_project.ajax;

import sapphire.SapphireException;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class CountryStates extends BaseAjaxRequest {
    @Override
    public void processRequest(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, ServletContext servletContext) throws ServletException {
        logger.info("CountryStates Started...");
        logger.info("Request: " + httpServletRequest);

        AjaxResponse ajaxResponse = new AjaxResponse(httpServletRequest, httpServletResponse);
        try{
            String country = ajaxResponse.getRequestParameter("country");
            StringBuilder states = new StringBuilder();
            logger.info(country);
            if(country == null || country.isEmpty()) {
                ajaxResponse.addCallbackArgument("success", false);
                ajaxResponse.addCallbackArgument("message", "Country is required");
                ajaxResponse.print();
                return;
            }

            StringBuilder sqlquery = new StringBuilder("select state from u_statesofcountry where u_countryid='" + country + "'");
            DataSet dataSet = getQueryProcessor().getSqlDataSet(sqlquery.toString());
            logger.info(dataSet.toString());
            System.out.println(dataSet);
            if(dataSet.isEmpty()){
                ajaxResponse.addCallbackArgument("success", false);
                ajaxResponse.addCallbackArgument("message", "No states found");
                ajaxResponse.print();
                return;
            }

            states.append(dataSet.getColumnValues("state", ";"));
            ajaxResponse.addCallbackArgument("state", states);
        }
        catch(Exception exception){
            logger.error("Ajax error exception " + exception.getMessage());
            System.out.println(exception);
        }

        ajaxResponse.print();
    }
}

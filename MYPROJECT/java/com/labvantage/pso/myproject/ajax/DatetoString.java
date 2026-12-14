package com.labvantage.pso.myproject.ajax;

import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.DateTimeFormatter;
import java.text.SimpleDateFormat;
import java.time.temporal.ChronoUnit;
import java.util.Date;

public class DatetoString extends BaseAjaxRequest {
    @Override
    public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext) throws ServletException {

        AjaxResponse ajaxResponse = new AjaxResponse(request, response);
        String crdt = ajaxResponse.getRequestParameter("crdt");
        String cdt = ajaxResponse.getRequestParameter("cdt");

        DateTimeFormatter crformatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter cformatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        logger.logInfo("Create" + cformatter);


        try{
            LocalDate createdt = LocalDate.parse(crdt, crformatter);
            LocalDate compdt = LocalDate.parse(cdt, cformatter);

            logger.logInfo("Inside tryyyyy " + createdt, "+ " + compdt);
            long diffInDays = ChronoUnit.DAYS.between(createdt, compdt);

            logger.logInfo("days" + diffInDays);

            ajaxResponse.addCallbackArgument("totaldays", (int)diffInDays);   // state is same as function (state) inside call back
            ajaxResponse.print();

        }
         catch (Exception se) {
            logger.error("Ajax Class Exception" + logName + se.getMessage());
        }


    }
}

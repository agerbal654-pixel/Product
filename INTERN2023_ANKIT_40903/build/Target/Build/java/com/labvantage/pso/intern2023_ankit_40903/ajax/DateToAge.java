package com.labvantage.pso.intern2023_ankit_40903.ajax;

import sapphire.SapphireException;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.time.Period;
import  java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class DateToAge extends BaseAjaxRequest {
    @Override
    public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext) throws ServletException {

        AjaxResponse ajaxResponse = new AjaxResponse(request, response);
        String dob = ajaxResponse.getRequestParameter("dob");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        try{
            LocalDate doB = LocalDate.parse(dob, formatter);

            logger.logInfo("Inside tryyyyy" + doB);

            // Get the current date.
            LocalDate currentDate = LocalDate.now();
                // Calculate the age.
            int age = currentDate.getYear() - doB.getYear();
            if (currentDate.getDayOfYear() < doB.getDayOfYear()) {
                age--;
            }
                // Display the age.
                logger.logInfo("Your age is: " + age);
                //throw new SapphireException("General Error", SapphireException.TYPE_FAILURE, "failed get department details");
            ajaxResponse.addCallbackArgument("age", age);   // state is same as function (state) inside call back
            ajaxResponse.print();
        }
        catch (Exception se) {
            logger.error("Ajax Class Exception" + logName + se.getMessage());
        }

    }
}
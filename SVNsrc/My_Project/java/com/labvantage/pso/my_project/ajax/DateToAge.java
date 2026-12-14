package com.labvantage.pso.my_project.ajax;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class DateToAge extends BaseAjaxRequest {
    @Override
    public void processRequest(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, ServletContext servletContext) throws ServletException {
        try{
            AjaxResponse ajaxResponse = new AjaxResponse(httpServletRequest, httpServletResponse);
            String dob = ajaxResponse.getRequestParameter("dob");

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            LocalDate dobDate = LocalDate.parse(dob, formatter);
            LocalDate currDate = LocalDate.now();
            int age = currDate.getYear()-dobDate.getYear();
            if(currDate.getDayOfYear() < dobDate.getDayOfYear()){
                age--;
            }

            ajaxResponse.addCallbackArgument("age", age);
            ajaxResponse.print();
        }
        catch(Exception e){
            logger.error("Ajax error exception " + e.getMessage());
            System.out.println(e);
        }
    }
}

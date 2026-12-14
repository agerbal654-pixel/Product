package sapphire.custom.danoneworld.ajax;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.ActionBlock;
import sapphire.util.Logger;

/**
 * ------------------------------------------------------
 * ConfirmRequest
 * ------------------------------------------------------
 * 
 * Update the fields requeststatus, u_confirmed_by and u_confirmed_date
 *
 * Ajax :  JS file  : WEB-SPLIMS/scripts/saveconfirm.js 
 * 
 * Title: CheckReportVersion 
 * Company: SPLIMS
 * 
 * @author Celia Boisson
 * @version 2017/07/12
 */

public class ConfirmRequest extends BaseAjaxRequest {

	private ActionProcessor ap;
	private AjaxResponse ajaxResponse;

	public void processRequest(HttpServletRequest arg0,HttpServletResponse arg1, ServletContext arg2)throws ServletException {

		Logger.logInfo("************* ConfirmRequest START ******* ");
		ap = this.getActionProcessor();
		ajaxResponse = new AjaxResponse(arg0, arg1);

		String keyid1 = ajaxResponse.getRequestParameter("keyid1").replace("%3B",";");
		String u_confirmed_by = ajaxResponse.getRequestParameter("u_confirmed_by");
		String u_confirmed_date = "N";
		String requeststatus = "Confirmed";
		String errmsg = "";
		
		String sAN = "EditRequest";
		ActionBlock ab = new ActionBlock();

		try{
			ab.setAction(sAN, "EditSDI", "1");
			ab.setActionProperty(sAN, "sdcid", "Request");
			ab.setActionProperty(sAN, "keyid1", keyid1);
			ab.setActionProperty(sAN, "u_confirmed_by", u_confirmed_by);
			ab.setActionProperty(sAN, "u_confirmed_date", u_confirmed_date);
			ab.setActionProperty(sAN, "requeststatus", requeststatus);
			ap.processActionBlock(ab);
		}
		catch(ActionException ae){
			errmsg = ae.getMessage();
			logError(ae.getMessage());
			throw new ServletException(ae);
		}
		ajaxResponse.addCallbackArgument("errmsg",errmsg);
		ajaxResponse.print();

		
		Logger.logInfo("************* ConfirmRequest END ******* ");
	}



}

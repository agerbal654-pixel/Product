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

public class EditSamplingDate extends BaseAjaxRequest {

	private ActionProcessor ap;
	private AjaxResponse ajaxResponse;
	String retourMessage = "";
	String List_incidents = "" ;
	String[] List_batches = null ;
	String rqt_batchs ="" ;

	public void processRequest(HttpServletRequest arg0,HttpServletResponse arg1, ServletContext arg2)throws ServletException {

		info("AJAX CALL TO EditSamplingDate START");

		ap = this.getActionProcessor();
		ajaxResponse = new AjaxResponse(arg0, arg1);

		String sAN = "EditSample";
		ActionBlock ab = new ActionBlock();

		try{
			ab.setAction(sAN, "EditSDI", "1");
			ab.setActionProperty(sAN, "sdcid", "Sample");
			ab.setActionProperty(sAN, "keyid1", ajaxResponse.getRequestParameter("keyid1"));
			ab.setActionProperty(sAN, "u_sampling_dt", "N");
			ap.processActionBlock(ab);
		}
		catch(ActionException ae){
			throw new ServletException(ae);
		}


		ajaxResponse.print();

		info("AJAX CALL TO EditSamplingDate END");

	}

	private void info(String msg){
		Logger.logInfo(this.getClass().getSimpleName(), msg);
	}

}

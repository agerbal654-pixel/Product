package sapphire.custom.danoneworld.ajax;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;

public class getSQLDataSet extends BaseAjaxRequest{
	QueryProcessor qp;
	ActionProcessor ap;

	@Override
	public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext) throws ServletException{
		info("AJAX getSQLDataSet START");

		AjaxResponse ajaxResponse=new AjaxResponse(request,response);

		String testsId=ajaxResponse.getRequestParameter("sql","");

		try {
			QueryProcessor qp = getQueryProcessor();
			 DataSet dsTestsMandatory = qp.getSqlDataSet(testsId);

			ajaxResponse.addCallbackArgument("result", dsTestsMandatory.toJSONString());
			ajaxResponse.print();

		}catch(Exception e){
			Logger.logInfo("SynchronizeDB","***** CUST_INFO : Synchronize error = " + e.getMessage());
			ajaxResponse.addCallbackArgument("error",e.getMessage());
			ajaxResponse.print();
		}

		info("AJAX getSQLDataSet END");
	}


	private void info(Object... o) {
		CustomLogUtil.info(this.getClass().getSimpleName(), o);
	}

	private void debug(Object... o) {
		CustomLogUtil.debug(this.getClass().getSimpleName(), o);
	}}



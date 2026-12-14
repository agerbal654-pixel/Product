package sapphire.custom.danoneworld.ajax;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;

import static sapphire.custom.danoneworld.util.StringUtil.concat;


public class CheckOpenedIncident extends BaseAjaxRequest {

	private AjaxResponse ajaxResponse;

	public void processRequest(HttpServletRequest request,
			HttpServletResponse response, ServletContext servletContext)
					throws ServletException {

		ajaxResponse = new AjaxResponse(request, response);

		String palletid = ajaxResponse.getRequestParameter("u_palletid", "");

		DataSet dsSamplesAnalysis = getQueryProcessor().getSqlDataSet(concat("select inc.incidentid from incidentu_pallet ip join incident inc on inc.incidentid = ip.incidentid ",
				"where ip.u_palletid in ('",palletid.replaceAll(";", "','"),"') and inc.incidentstatus not in ('Completed', 'Closed' ,'Cancelled')"));
		debug("Query result : ", dsSamplesAnalysis);



		if(dsSamplesAnalysis.getRowCount() > 0){
			ajaxResponse.addCallbackArgument("incidents_exists", dsSamplesAnalysis.getColumnValues("incidentid", ", "));
			ajaxResponse.print();
		}
		else{
			ajaxResponse.addCallbackArgument("no_response", "");
			ajaxResponse.print();
		}
	}

	private void debug(Object ... o){
		CustomLogUtil.debug("Sample", o);
	}


}

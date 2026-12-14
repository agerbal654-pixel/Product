package sapphire.custom.danoneworld.ajax;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.accessor.QueryProcessor;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;

public class BatchFinalDecision extends BaseAjaxRequest {

	private QueryProcessor qp;
	private AjaxResponse ajaxResponse;
	String retourMessage = "";
	String List_incidents = "" ;
	String[] List_batches = null ;
	String rqt_batchs ="" ;

	public void processRequest(HttpServletRequest arg0,HttpServletResponse arg1, ServletContext arg2)throws ServletException {

		Logger.logInfo("************* BatchFinalDecision START ******* ");
		qp = this.getQueryProcessor();
		ajaxResponse = new AjaxResponse(arg0, arg1);

		List_batches = ajaxResponse.getRequestParameter("s_batch").split("%3B");
		Logger.logInfo("List_batches : " + ajaxResponse.getRequestParameter("s_batch") + " List_batches.length : "+ List_batches.length);
		for (int j =0 ; j< List_batches.length ; j++){
			if (j == 0){
				rqt_batchs = rqt_batchs.concat(List_batches[j]);
			}else{
				rqt_batchs = rqt_batchs.concat("','").concat(List_batches[j]);
			}
		}
		Logger.logInfo("rqt_batchs : " + rqt_batchs);

		if (!List_batches.equals("")){
			StringBuffer sql_ = new StringBuffer().append(" select s_batch.s_batchid ,  incident.incidentid  from incident , s_batch ")
			.append(" where s_batch.S_BATCHID = incident.U_LINKKEYID1 and incident.U_LINKSDCID = 'Batch' ")
			.append(" and s_batch.s_batchid in ('")
			.append( rqt_batchs )
			.append("') and incident.INCIDENTSTATUS not in ('Completed','Cancelled','Closed') ");

			DataSet ds_sql = qp.getSqlDataSet(sql_.toString()) ;
			ds_sql.showData();

			String[] incidents = ds_sql.getColumnValues("incidentid", ";").split(";");
			Logger.logInfo("ds_sql.getColumnValues : " + ds_sql.getColumnValues("incidentid", ";"));

			if (!ds_sql.getColumnValues("incidentid", ";").equals("")){
				Logger.logInfo(" incident . length > 0 ");
				for (int i =0 ; i< incidents.length  ; i++){
					if (i==0){
						List_incidents = List_incidents.concat(incidents[i]);
					}else {
						List_incidents = List_incidents.concat(";").concat(incidents[i]);
				}
			}

				retourMessage = List_incidents.toString();
				ajaxResponse.addCallbackArgument("retourMessage", retourMessage);
				ajaxResponse.addCallbackArgument("s_batch",ajaxResponse.getRequestParameter("s_batch").replace("%3B", ";"));
				Logger.logInfo(ajaxResponse.getRequestParameter("s_batch").replace("%3B", ";") + "   " + retourMessage);
				ajaxResponse.print();

			}else {

				retourMessage = "fail";
				ajaxResponse.addCallbackArgument("retourMessage", retourMessage);
				ajaxResponse.addCallbackArgument("s_batch",ajaxResponse.getRequestParameter("s_batch").replace("%3B", ";"));
				Logger.logInfo(ajaxResponse.getRequestParameter("s_batch").replace("%3B", ";") + "   " + retourMessage);
				ajaxResponse.print();

			}
		}
		Logger.logInfo("************* BatchFinalDecision END ******* ");
	}



}

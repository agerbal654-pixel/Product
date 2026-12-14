package sapphire.custom.danoneworld.ajax;

import sapphire.servlet.BaseAjaxRequest;
import sapphire.servlet.AjaxResponse;
import sapphire.util.DataSet;
import sapphire.util.Logger;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.ServletException;
import javax.servlet.ServletContext;

import com.labvantage.sapphire.Trace;

import java.util.*;

public class GetDatasetBySql extends BaseAjaxRequest {
	public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext) throws ServletException {
		Trace.logDebug( "In GetDatasetBySql..." );
		AjaxResponse ajaxResponse=new AjaxResponse(request,response);
		String sqlStatement=ajaxResponse.getRequestParameter("sql","");
		Trace.logDebug( "In GetDatasetBySql...sqlStatement "+sqlStatement );
		String errormsg="";
		if(sqlStatement.length()>0){
			DataSet dsPrimary = null;
			try{
				dsPrimary=getQueryProcessor().getSqlDataSet(sqlStatement);
				Trace.logDebug( "In GetDatasetBySql : dsPrimary");
				Logger.logDebug( this.getClass().getSimpleName(), dsPrimary );
			}catch(Exception e){
				logError(e.getMessage());
				ajaxResponse.addCallbackArgument("errmsg",errormsg);
			}
			ajaxResponse.addCallbackArgument("dataset",dsPrimary);
			ajaxResponse.addCallbackArgument("errmsg",errormsg);

			Map requestParams = new HashMap();
			requestParams.remove("sql");
			requestParams.remove("timestamp");
			Iterator it =requestParams.entrySet().iterator();
			while(it.hasNext()){
				Map.Entry pairs = (Map.Entry) it.next();
				ajaxResponse.addCallbackArgument(pairs.getKey().toString(),pairs.getValue());
			}
			ajaxResponse.print();
		}
	}

}

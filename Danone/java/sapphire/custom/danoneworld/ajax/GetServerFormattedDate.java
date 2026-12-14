package sapphire.custom.danoneworld.ajax;

import java.util.Calendar;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.accessor.ConnectionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;

public class GetServerFormattedDate extends BaseAjaxRequest{

	private QueryProcessor qp;
	private ConnectionProcessor cp;
	private AjaxResponse ajaxResponse;
	
	@Override
	public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext context) throws ServletException {
		
		Logger.logInfo("************* GetServerFormattedDate START ******* ");
		qp = this.getQueryProcessor();
		ajaxResponse = new AjaxResponse(request, response);
		cp = this.getConnectionProcessor();
		String sDateToFormat = ajaxResponse.getRequestParameter( "datetoformat","");
		
		Logger.logInfo("GetServerFormattedDate Date : "+sDateToFormat);
		
		DataSet ds = new DataSet( cp.getConnectionInfo( cp.getConnectionid() ) );
		ds.addColumn( "date", DataSet.DATE );
		ds.addRow();
		ds.setValue( 0, "date", sDateToFormat);
		Calendar newDate = ds.getCalendar( 0, "date" );

		int sYear = newDate.get(Calendar.YEAR);
		int sMonth = newDate.get(Calendar.MONTH)+1;
		int sDay = newDate.get(Calendar.DAY_OF_MONTH);


		Logger.logInfo("GetServerFormattedDate new Date : "+newDate);

		ajaxResponse.addCallbackArgument("year",sYear);
		ajaxResponse.addCallbackArgument("month",sMonth);
		ajaxResponse.addCallbackArgument("day",sDay);
		ajaxResponse.print();
		
		Logger.logInfo("*************  GetServerFormattedDate END  ******* ");
	}

}

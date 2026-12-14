package sapphire.custom.danoneworld;


import java.io.IOException;
import java.io.PrintWriter;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.accessor.QueryProcessor;
import sapphire.util.DataSet;

import com.labvantage.opal.validation.BaseValidation;

public class ValidationCloseEvent extends BaseValidation{

	PrintWriter out;
	QueryProcessor qp;

	public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext)throws ServletException {

		info("ValidationCloseEvent START");

			try {

				out = response.getWriter();
				qp = getQueryProcessor();

				String keyid1 = request.getParameter("keyid1");
				String keyid2 = request.getParameter("keyid2");

	//			StringBuilder message = new StringBuilder("");


				DataSet dsEventSample = qp.getSqlDataSet(
						new StringBuilder(" SELECT e.u_eventid , e.status, s.s_sampleid, s.samplestatus ")
						.append("  FROM u_event e, s_sample s ")
						.append(" WHERE  e.u_eventid IN ('").append(keyid1.replaceAll(";", "','")).append("') ")
						.append(" AND s.samplestatus <> 'Closed' ")
						.append(" AND s.samplestatus <> 'Cancelled' ")
						.append(" AND s.u_eventid = e.u_eventid ").toString());

				if(dsEventSample.getRowCount()>0){
					//String sampleid = dsEventSample.getColumnValues("u_devisid","<br>- ");
					String test = new StringBuilder(" You can not close the(these) event(s) because at least one sample's status is different from Closed or Cancelled.<br>").toString();

					//message.append(test);
					out.print(test);
				}



				DataSet dsEventSample2 = qp.getSqlDataSet(
						new StringBuilder(" SELECT e.u_eventid , e.status, s.s_sampleid, s.samplestatus ")
						.append("  FROM u_event e, s_sample s ")
						.append(" WHERE  e.u_eventid IN ('").append(keyid2.replaceAll(";", "','")).append("') ")
						.append(" AND s.samplestatus <> 'Cancelled' ")
						.append(" AND s.u_eventid = e.u_eventid ").toString());

				if(dsEventSample2.getRowCount()>0){
					//String sampleid = dsEventSample.getColumnValues("u_devisid","<br>- ");
					String test = new StringBuilder(" You can not discard the(these) event(s) because at least one sample's status is different from Cancelled.<br>").toString();

					//message.append(test);
					out.print(test);
				}

				//out.println(message.toString());

				out.flush();
				out.close();

				info("ValidationCloseEvent END");
			}
			catch (IOException e) {
				logger.error(e.getMessage(), e);
			}
		}

		final void info(String msg){
			logger.info("***** CUST_INFO : "+msg);
		}

}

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

public class ControlPlanValidation extends BaseValidation {

	PrintWriter out;
	QueryProcessor qp;

	public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext)throws ServletException {

	logger.info("***** CUST_INFO: Validation Class");

		try {

			out = response.getWriter();
			qp = getQueryProcessor();

			String keyid1 = request.getParameter("keyid1");
			logger.info(new StringBuilder("***** CUST_INFO: keyid1 = ").append(keyid1).toString());

			//Get Souche Information
			DataSet dsRequest = qp.getSqlDataSet(
					new StringBuilder("SELECT   p.u_planid ")
					.append("  FROM   u_plan p ")
					.append(" WHERE   p.u_planid IN ('").append(keyid1.replaceAll(";", "','")).append("') ")
					.append("   AND	  p.planstatus IN ('Approved','Expired') ").toString());

			if ( dsRequest.getRowCount()!=0 ) {
				String test = new StringBuilder("You can't modify an approved or expired Control Plan.").toString();
				out.println(test);
			}
			out.flush();
			out.close();
		}
		catch (IOException e) {
			logger.error(e.getMessage(), e);
		}
	}
}
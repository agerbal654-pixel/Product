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

public class RequestValidation extends BaseValidation {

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
					new StringBuilder("SELECT   sa.s_sampleid ")
					.append("  FROM   s_request r, s_sample sa ")
					.append(" WHERE   sa.s_sampleid IN ('").append(keyid1.replaceAll(";", "','")).append("') ")
					.append("   AND   sa.requestid = r.s_requestid ")
					.append("   AND	  r.requeststatus in ('Planned','Initial') ").toString());

			if ( dsRequest.getRowCount()!=0 ) {
				String sampleid = dsRequest.getColumnValues("s_sampleid","<br>- ");
				String test = new StringBuilder("This operation isn't avalaible on samples linked to a Request at status 'Planned' or 'Initial'.</br>")
				.append("List of incriminated samples : <br><br>- ").append(sampleid).toString();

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
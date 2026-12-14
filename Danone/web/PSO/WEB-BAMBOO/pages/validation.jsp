<%@ page import="java.io.OutputStream"%>
<%@ page import="sapphire.accessor.QueryProcessor"%>
<%@ page import="sapphire.accessor.SDCProcessor"%>
<%@ page import="sapphire.accessor.SequenceProcessor"%>
<%@ page import="sapphire.util.ActionBlock"%>
<%@ page import="sapphire.util.DataSet"%>
<%@ page import="java.util.HashMap"%>
<%@ page import="java.util.Map"%>
<%@ page import="java.util.Iterator"%>
<%@ page import="java.util.Set"%>
<%@ page import="java.text.DecimalFormat"%>
<%@ page import="com.labvantage.opal.handler.DefaultErrorRenderer"%>
<%@ page import="sapphire.error.ErrorDetail"%>
<%@ page import="sapphire.error.ErrorHandler"%>
<%@ page import="sapphire.accessor.TranslationProcessor"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire"%>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c"%>

<sapphire:page layout="/WEB-CORE/layouts/standard/blank.jsp">
<sapphire:pagecontent name="content">


<%

	ServletOutputStream outStream = null;
	outStream = response.getOutputStream();
	response.setContentType("text/xml");
	response.setHeader("Cache-Control", "no-cache");

	//Get Information
	String nameserver = application.getInitParameter("nameserverlist");
	String connectionid = pageinfo.getConnectionId();
	String currentuser = pageinfo.getProperty("sysuserid");
	String keyid1 = request.getParameter("keyid1");

	//Open connexion
	QueryProcessor qp = new QueryProcessor(nameserver, connectionid);
	String sqlSampleId = keyid1.replaceAll(";","','");

	try {

		//Get Souche Information
		DataSet dsRequest = qp.getSqlDataSet(
				"SELECT   sa.s_sampleid " +
				"  FROM   s_request r, s_sample sa " +
				" WHERE   sa.s_sampleid IN ('"+sqlSampleId+"') "+
				"   AND   sa.requestid = r.s_requestid "+
				"   AND	  r.requeststatus in ('Planned','Initial') ");
		//System.out.println("keyid1 : "+keyid1);

		if ( dsRequest.getRowCount()!=0 ) {
			String sampleid = dsRequest.getColumnValues("s_sampleid",";");
			String test = "<font color=\"#FF0000\"><strong>Operation forbidden : </strong></font></br>This operation isn't avalaible on samples linked to a Request at status 'Planned' or 'Initial'.</br>"+
			"List of incriminated samples : "+sampleid;
			outStream.write(test.getBytes());
		}

	}

	catch (Exception e) {
		String error = "Error : ";
		error += e.getMessage();
	}
	finally{
		outStream.flush();
		outStream.close();
	}


%>

</sapphire:pagecontent>
</sapphire:page>
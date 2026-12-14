<%@ page import="sapphire.accessor.ConnectionProcessor" %>
<%@ page import="sapphire.accessor.QueryProcessor"%>
<%@ page import="sapphire.util.DataSet" %>
<%@ page import="java.util.Calendar" %>
<%@ page import="java.util.Date" %>
<%@ page import="java.sql.Timestamp" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<sapphire:page>

<% //Construct locale timezone DataSet object
System.out.println("**********CUSTOM INFO : ValidationCloseEvent START.");
ConnectionProcessor cp = pageinfo.getConnectionProcessor();
String connectionid = pageinfo.getConnectionId();
String nameserver = application.getInitParameter("nameserverlist");
String currentuser = pageinfo.getProperty("sysuserid");
String param1 = pageinfo.getProperty("param1");


if(param1.length()>0){

//DataSet ds = new DataSet( cp.getConnectionInfo( cp.getConnectionid() ) );
//String sql="select defaultdepartment from sysuser where sysuserid='"+currentuser+"'";
//QueryProcessor qp = new QueryProcessor(nameserver, connectionid);
//ds=qp.getSqlDataSet(sql);
//System.out.println("Default Department = " + ds.getValue(0,"defaultdepartment",""));


		String msg = "" ;

		String sql = " SELECT e.u_eventid , e.status, s.s_sampleid, s.samplestatus " +
		 			 " FROM u_event e, s_sample s " +
		 			 " WHERE  e.u_eventid IN ('" + param1.replaceAll(";", "','") + "') " +
					 " AND s.samplestatus <> 'Closed' " +
					 " AND s.samplestatus <> 'Cancelled' " +
					 " AND s.u_eventid = e.u_eventid " ;

		QueryProcessor qp = new QueryProcessor(nameserver, connectionid);
		DataSet dsEventSample=qp.getSqlDataSet(sql);


		//dsWorkItem.showData();

		if(dsEventSample.getRowCount()>0){

			msg += "You can not close the(these) event(s) because at least one sample\\'s status is different from Closed or Cancelled";


			out.print("<script>");
			out.print(" top.showMessage('" + msg +  "');");
			out.print( "</script>");
		}



//out.print("<script>");
//out.print("alert('Default Department = " + ds.getValue(0,"defaultdepartment","") + "');");

//out.print("alert('Default param1 = " + param1 + " param2: " + param2 +  " aliquots: " + aliquots + "');");
//out.print(" top.showMessage('" + msg +  "');");
//out.print("var nbrows = parent.document.sdiedit.__pr_rows.value;");
//out.print("parent.document.getElementById('pr0_comments').value = '123';" );
//out.print("for (var i=0;i<nbrows;i++){ ");
//out.print("if(parent.document.getElementById('pr'+i+'_u_site').value==''){");
//out.print("parent.document.getElementById('pr'+i+'_u_site').value = '" + ds.getValue( 0, "defaultdepartment","" ) + "';" );
//out.print("parent.document.getElementById('pr'+i+'_u_site').className = '';" );
//out.print("parent.document.getElementById('pr'+i+'_u_site').fireEvent('onchange');" );
//out.print("}}");
//out.print( "</script>");

}
System.out.println("**********CUSTOM INFO : END ValidationCloseEvent ");
%>

</sapphire:page>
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
System.out.println("**********CUSTOM INFO : START UPDATE DEFAULT DEPARTMENT.");
ConnectionProcessor cp = pageinfo.getConnectionProcessor();
String connectionid = pageinfo.getConnectionId();
String nameserver = application.getInitParameter("nameserverlist");
String currentuser = pageinfo.getProperty("sysuserid");

DataSet ds = new DataSet( cp.getConnectionInfo( cp.getConnectionid() ) );
String sql="select defaultdepartment from sysuser where sysuserid='"+currentuser+"'";
QueryProcessor qp = new QueryProcessor(nameserver, connectionid);
ds=qp.getSqlDataSet(sql);
System.out.println("Default Department = " + ds.getValue(0,"defaultdepartment",""));

out.print("<script>");
//out.print("alert('Default Department = " + ds.getValue(0,"defaultdepartment","") + "');");
out.print("var nbrows = parent.document.sdiedit.__pr_rows.value;");
out.print("for (var i=0;i<nbrows;i++){ ");
out.print("if(parent.document.getElementById('pr'+i+'_securitydepartment').value==''){");
out.print("parent.document.getElementById('pr'+i+'_securitydepartment').value = '" + ds.getValue( 0, "defaultdepartment","" ) + "';" );
//out.print("parent.document.getElementById('pr'+i+'_securitydepartment').className = '';" );
out.print("parent.document.getElementById('pr'+i+'_securitydepartment').fireEvent('onchange');" );
out.print("}}");
out.print( "</script>");
System.out.println("**********CUSTOM INFO : END UPDATE DEFAULT DEPARTMENT");
%>

</sapphire:page>
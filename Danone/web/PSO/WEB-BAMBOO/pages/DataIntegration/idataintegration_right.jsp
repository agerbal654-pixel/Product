<%@ page import="java.util.*" %>
<%@ page import="sapphire.xml.PropertyList" %>
<%@ page import="sapphire.servlet.RequestContext" %>
<%@ page import="com.labvantage.opal.elements.advancedtoolbar.StandardButtonsUtil"%>
<%@ page import="java.io.BufferedReader"%>
<%@ page import="java.io.File"%>
<%@ page import="java.io.FileReader"%>
<%@ page import="java.io.IOException"%>
<%@ page import="java.io.PrintStream"%>
<%@ page import="java.io.FileOutputStream" %>
<%@ page import="sapphire.SapphireException" %>
<%@ page import="sapphire.accessor.ActionException" %>
<%@ page import="sapphire.accessor.ConnectionProcessor" %>
<%@ page import="sapphire.accessor.QueryProcessor"%>
<%@ page import="sapphire.accessor.ActionProcessor"%>
<%@ page import="sapphire.action.BaseAction"%>
<%@ page import="sapphire.util.ActionBlock"%>
<%@ page import="sapphire.util.DataSet" %>
<%@ page import="java.sql.Timestamp" %>
<%@ page import="sapphire.util.StringUtil" %>
<%@ page import="com.labvantage.opal.handler.DefaultErrorRenderer"%>

<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<sapphire:page layout="/WEB-CORE/layouts/standard/blank.jsp">
<sapphire:pagecontent name="content">

<script type="text/javascript" language="javascript">

    function setPageLoadCompleted() {
        _pageLoaded = true;
        parent.hideProcessingDiv();
    }

    window.attachEvent("onload", setPageLoadCompleted);
</script>

<%
String file_separator=";";
try {
  System.out.println("**********CUSTOM INFO : START Douglas-Peucker Algorithm.");
  //get parameter page
  PropertyList pagedata = pageinfo.getPropertyList("pagedata");
  String keyid1=pagedata.getProperty("post_keyid1");
  String paramlistid=pagedata.getProperty("post_paramlistid");
  String paramlistversionid=pagedata.getProperty("post_paramlistversionid");
  String variantid=pagedata.getProperty("post_variantid");
  String dataset=pagedata.getProperty("post_dataset");
  String paramid=pagedata.getProperty("post_paramid");
  String paramtype=pagedata.getProperty("post_paramtype");
  String datatypes=pagedata.getProperty("post_datatypes");
  String paraminfile=pagedata.getProperty("post_paraminfile");
  String uploadfile=pagedata.getProperty("post_uploadfile");
  String date_format=pagedata.getProperty("post_date_format");
  String hour_format=pagedata.getProperty("post_hour_format");
  String decimal_separator=pagedata.getProperty("post_decimal_separator");
  String csvfile_separator=pagedata.getProperty("post_csvfile_separator");
  String flagimport=pagedata.getProperty("post_import");
  String samplepointid=pagedata.getProperty("post_samplepointid");
  String importmethod=pagedata.getProperty("post_importmethod");
  String eventid=pagedata.getProperty("post_eventid");
  String pathorganization=pagedata.getProperty("post_pathorganization");
  //Construct locale timezone DataSet ActionBlock object
  ConnectionProcessor cp = pageinfo.getConnectionProcessor();
  String connectionid = pageinfo.getConnectionId();
  String nameserver = application.getInitParameter("nameserverlist");
  String currentuser = pagedata.getProperty("sysuserid");
  QueryProcessor qp = new QueryProcessor(nameserver, connectionid);
  ActionProcessor ap= new ActionProcessor(nameserver, connectionid);
  String ActionName=null;

  ActionName="DataIntegration_Create_HTML";
  ActionBlock ab=new ActionBlock();
  ab.setAction(ActionName,"DataIntegration","1");
  ab.setActionProperty(ActionName,"post_keyid1",keyid1);
  ab.setActionProperty(ActionName,"post_paramlistid",paramlistid);
  ab.setActionProperty(ActionName,"post_paramlistversionid",paramlistversionid);
  ab.setActionProperty(ActionName,"post_variantid",variantid);
  ab.setActionProperty(ActionName,"post_dataset",dataset);
  ab.setActionProperty(ActionName,"post_paramid",paramid);
  ab.setActionProperty(ActionName,"post_paramtype",paramtype);
  ab.setActionProperty(ActionName,"post_datatypes",datatypes);
  ab.setActionProperty(ActionName,"post_paraminfile",paraminfile);
  ab.setActionProperty(ActionName,"post_uploadfile",uploadfile);
  ab.setActionProperty(ActionName,"post_date_format",date_format);
  ab.setActionProperty(ActionName,"post_hour_format",hour_format);
  ab.setActionProperty(ActionName,"post_decimal_separator",decimal_separator);
  ab.setActionProperty(ActionName,"post_csvfile_separator",csvfile_separator);
  //ab.setActionProperty(ActionName,"post_lineselect",lineselect);
  ab.setActionProperty(ActionName,"post_import",flagimport);
  ab.setActionProperty(ActionName,"post_samplepointid",samplepointid);

  ab.setActionProperty(ActionName,"post_importmethod",importmethod);
  ab.setActionProperty(ActionName,"post_eventid",eventid);
  ab.setActionProperty(ActionName,"post_pathorganization",pathorganization);
  ap.processActionBlock(ab);
  String sHTML=ab.getActionProperty(ActionName,"out_html");
  out.println(sHTML);
  if(flagimport.equalsIgnoreCase("Y")){
  	out.println("<SCRIPT>top.params.document.getElementById(\"button_import\").disabled=true;</SCRIPT>");
  }
}
catch (IOException ioe) {
  out.println("<tr><td><font color=red size=4>ERROR IOException: "+ ioe.getMessage() + "</font></td></tr>");
  System.out.println("<tr><td><font color=red size=4>ERROR IOException: "+ ioe.getMessage() + "</font></td></tr>");

}catch(ActionException ae){
	DefaultErrorRenderer DER = new DefaultErrorRenderer();
	DER.setErrorHandler(ae.getErrorHandler());
	out.println(new String(DER.getFormHTML(pageContext)));
	out.println(new String(DER.getHTML(pageContext)));
	//out.println("<tr><td><font color=red size=4>ERROR : " + ae.getErrorHandler() + "</font></td></tr>");
	System.out.println("<tr><td><font color=red size=4>ERROR : " + ae.getErrorHandler() + "</font></td></tr>");
	 //System.out.println("<tr><td><font color=red size=4>ERROR ActionException: " + setErrors(ae.getErrorHandler()) + "</font></td></tr>");
}catch (SapphireException se) {
	  out.println("<tr><td><font color=red size=4>ERROR SapphireException: " + se.getMessage() + "</font></td></tr>");
	  System.out.println("<tr><td><font color=red size=4>ERROR SapphireException: " + se.getMessage() + "</font></td></tr>");
}catch (Exception e) {
  out.println("<tr><td><font color=red size=4>ERROR Exception: " + e.getMessage()+ "</font></td></tr>");
  System.out.println("<tr><td><font color=red size=4>ERROR Exception: " + e.getMessage()+ "</font></td></tr>");
}

%>

</sapphire:pagecontent>
</sapphire:page>
<%@ page import="java.util.*,java.io.*"%>
<%@ page import="sapphire.accessor.QueryProcessor"%>
<%@ page import="sapphire.util.DataSet"%>
<%@ page import="java.io.File"%>
<%@ page import="java.util.HashMap"%>
<%@ page import="java.util.Map"%>
<%@ page import="java.util.Enumeration"%>
<%@ page import="net.sf.jasperreports.engine.JasperPrint"%>
<%@ page import="sapphire.custom.splims.jasper.CreateJasperReport"%>
<%
 	boolean debug=true;
  String connectionid = request.getParameter("connectionid");
 	if (debug) System.out.println("CUSTOM_INFO  :Connectionid:"+connectionid);
 	String nameserver= application.getInitParameter( "nameserverlist" );
 	if (debug) System.out.println("CUSTOM_INFO  :nameserver:"+nameserver);
 	CreateJasperReport crJR=new CreateJasperReport(nameserver,connectionid);
  QueryProcessor  query= new QueryProcessor(nameserver,connectionid);
  String reportid = request.getParameter("reportid");
  if (debug) System.out.println("CUSTOM_INFO  :reportid:"+reportid);
  String display = request.getParameter("type");
  if (debug) System.out.println("CUSTOM_INFO  :display:"+display);
  String command = request.getParameter("command");
  if (debug) System.out.println("CUSTOM_INFO  :command:"+command);
  StringBuffer sql =new StringBuffer();
  sql.append("select  u_jasperreportid,path,key_128_bit,\n");
  sql.append("encripted,user_password,owner_password,\n");
  sql.append("permissions,trim_rows_html,img_align,\n");
  sql.append("white_backgrd_html,html_header,html_page,\n");
  sql.append("html_footer,detect_cell_type,one_page_sheet,\n");
  sql.append("trim_rows_xls,white_backgrd_xls\n");
  sql.append("from u_jasperreport\n");
  sql.append("where u_jasperreportid='"+reportid+"'");
  DataSet dsInfoJasper=query.getSqlDataSet(sql.toString());
  dsInfoJasper.showData();
  if (dsInfoJasper.getRowCount()>0)
  {
  	Map parameters = new HashMap();
  	if (debug) System.out.println("CUSTOM_INFO  :Debut paramètres");
  	Enumeration enum =request.getParameterNames();
  	while(enum.hasMoreElements())
  	{
     	String param=(String) enum.nextElement();
     	String value=request.getParameter(param);
     	if (debug)  System.out.println("CUSTOM_INFO  :Paramètre  "+param+":"+value);
     	parameters.put(param,value);
  	}
  	String pathFile=dsInfoJasper.getString(0,"path","");
  	File reportCompile = new File(pathFile);
  	File reportCompileW = new File(request.getSession().getServletContext().getRealPath(pathFile));
  	if (reportCompile.exists() || reportCompileW.exists() ) { 
  	 JasperPrint jasperPrint =null;
  	 if (reportCompile.exists())
  	 {
  					parameters.put("path",reportCompile.getParent());
  					jasperPrint =crJR.createJasperPrint(reportCompile.getPath(), parameters);
  	 				//jasperPrint =JasperFillManager.fillReport(reportCompile.getPath(), parameters, connect);
            if (debug) System.out.println("CUSTOM_INFO  :Path :"+reportCompile.getParent());
  	 }
  	 if (reportCompileW.exists())
  	 {
  					parameters.put("path",reportCompileW.getParent());
  					jasperPrint =crJR.createJasperPrint(reportCompileW.getPath(), parameters);
  	 				//jasperPrint =JasperFillManager.fillReport(reportCompileW.getPath(), parameters, connect);
            if (debug) System.out.println("CUSTOM_INFO  :Path :"+reportCompileW.getParent());
  	 }
  	 if(jasperPrint!=null)
			{
				System.out.println(1+":"+display);
	  	 	if (display.compareTo("pdf") == 0) {
	  	 	
	      // pdf
	      if (command.compareTo("report") == 0)
	          response.setContentType("application/pdf");
	      else
	      {
	          response.setContentType("application/x-msdownload");
	          response.setHeader("Content-Disposition", "attachment; filename="+jasperPrint.getName()+".pdf");
	      } 
	      if (debug) System.out.println("CUSTOM_INFO  :-------------------------------------");
	     	if (debug) System.out.println("CUSTOM_INFO  :--------------PDF--------------------");
	      ServletOutputStream ouputStream = response.getOutputStream();
	      if (debug) System.out.println("CUSTOM_INFO  :-------------------------------------");	
	      crJR.exportPDF(ouputStream,dsInfoJasper);
	  	 	ouputStream.flush();
		    ouputStream.close();
	  	 	}
	  	 	if (display.compareTo("html") == 0) {
	  	 	
	      // html
	       if (command.compareTo("report") == 0)
         {
             response.setContentType("text/html");
         }
         else
         {
             response.setContentType("application/x-msdownload");
             response.setHeader("Content-Disposition", "attachment; filename="+jasperPrint.getName()+".html");
         }
	 
	      if (debug) System.out.println("CUSTOM_INFO  :-------------------------------------");
	     	if (debug) System.out.println("CUSTOM_INFO  :--------------HTML--------------------");
	      ServletOutputStream ouputStream = response.getOutputStream();
	      if (debug) System.out.println("CUSTOM_INFO  :-------------------------------------");	
	      crJR.exportHTML(ouputStream,request,dsInfoJasper);
	  	 	ouputStream.flush();
		    ouputStream.close();
	  	 	}
	  	 	if (display.compareTo("xls") == 0) {
	  	 	
	      // html
	       if (command.compareTo("report") == 0)
         {
             response.setContentType("application/vnd.ms-excel");
         }
         else
         {
             response.setContentType("application/x-msdownload");
              response.setHeader("Content-Disposition", "attachment; filename="+jasperPrint.getName()+".xls");
         }
	      System.out.println(3);
	      if (debug) System.out.println("CUSTOM_INFO  :-------------------------------------");
	     	if (debug) System.out.println("CUSTOM_INFO  :--------------EXCEL--------------------");
	      ServletOutputStream ouputStream = response.getOutputStream();
	      if (debug) System.out.println("CUSTOM_INFO  :-------------------------------------");	
	      crJR.exportXLS(ouputStream,dsInfoJasper);
	  	 	ouputStream.flush();
		    ouputStream.close();
	  	 	}
	  	 	if (display.compareTo("odt") == 0) {
		  	 	
	  	      // Open Office 
	  	      if (debug) System.out.println("CUSTOM_INFO  :------------"+command+"-----------------");
	  	       if (command.compareTo("report") == 0)
	           {
	  	    	 			response.setContentType("application/vnd.oasis.opendocument.text");
	           }
	           else
	           {
	               response.setContentType("application/x-msdownload");
	               response.setHeader("Content-Disposition", "attachment; filename="+jasperPrint.getName()+".odt");
	           }
	  	      if (debug) System.out.println("CUSTOM_INFO  :-------------------------------------");
	  	     	if (debug) System.out.println("CUSTOM_INFO  :-------------- Open Office ----------");
	  	      ServletOutputStream ouputStream = response.getOutputStream();
	  	      if (debug) System.out.println("CUSTOM_INFO  :-------------------------------------");	
	  	    	crJR.exportODT(ouputStream,dsInfoJasper);
	  	  	 	//ouputStream.flush();
	  		    ouputStream.close();
	  	  	 	}
	  	 	if (display.compareTo("jasper") == 0) {
		  	 	
	  	      // html
	  	    	if (debug) System.out.println("-------------------------------------");
	  	  		if (debug) System.out.println("-------------Jasper------------------");
	  				if (debug) System.out.println("-------------------------------------");
        	
            if (command.compareTo("report") == 0)
                response.setContentType("application/octet-stream");
            else
            {
                response.setContentType("application/x-msdownload");
                response.setHeader("Content-Disposition", "attachment; filename="+jasperPrint.getName()+".jrprint");
            }
           ;
            ServletOutputStream ouputStream = response.getOutputStream();
            crJR.exportJasperReport(ouputStream);
            ouputStream.flush();
		    		ouputStream.close();

	  	  	 	}
  	 	}
  	}
  	else
  		{
  			 response.setContentType("text/html"); 
		     out.println("<html>"); 
		     out.println("<head>");
		     out.println("<title>JasperReports - Sapphire</title>");
		     out.println("</head>");
		     out.println("<body>");
		     out.println("<table align=\"center\">");
		     out.println("<tr><td style=\"color=black;font_size=18pt\"><h1>Unknown Jasper File</h1></td></tr>");
		     out.println("<tr><td style=\"color=red;font_size=16pt\"><h2>Not exist jasper file  "+reportid+"</h2></td></tr>"); 
		     out.println("<tr><td style=\"color=black;font-style=italic;font_size=14pt\"><h3>");
		     out.println("");
		     out.println("</h3></td></tr></table>"); 
		     out.println("</body>");
		     out.println("</html>"); 
  		}
  		
  	System.out.println(" INFO :Fin paramètres");
  	System.out.println("Repertoire "+request.getSession().getServletContext().getRealPath("/WEB-SPL/pagetypes/jasper/jasper_content.jsp"));
  }
else
	{
		 response.setContentType("text/html"); 
     out.println("<html>"); 
     out.println("<head>");
     out.println("<title>JasperReports - Sapphire</title>");
     out.println("</head>");
     out.println("<body>");
     out.println("<table align=\"center\">");
     out.println("<tr><td style=\"color=black;font_size=18pt\"><h1>Unknown JasperReport</h1></td></tr>");
     out.println("<tr><td style=\"color=red;font_size=16pt\"><h2>Not exist JasperReport "+reportid+"</h2></td></tr>"); 
     out.println("<tr><td style=\"color=black;font-style=italic;font_size=14pt\"><h3>");
     out.println("");
     out.println("</h3></td></tr></table>"); 
     out.println("</body>");
     out.println("</html>"); 
	
	}
  
  
  
  
  
  
 %>
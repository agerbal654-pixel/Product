<%@ page language="java" import="java.io.*,java.sql.*,java.util.*" %>
<%@ page import="org.apache.commons.fileupload.*,org.apache.commons.fileupload.disk.*,org.apache.commons.fileupload.servlet.*" %>
<%@ page import="org.apache.commons.io.*,org.apache.commons.io.output.*" %>

<%!static public FileWriter fw;%>
<%!private void logImport(String s) {
		System.out.println(s);
		/*try{
			fw.write(s);
			fw.write('\n');
		}
		catch(Exception e){

		}*/
	}%>

<%
	try {

		logImport("******************** Parse Uploaded Files START ********************");
		// Directory to store all the uploaded files
		String ourTempDirectory = System.getenv("ELABUPLOAD");

		logImport("Upload directory retrieved from environment variable ELABUPLOAD : " + ourTempDirectory);

		byte[] cr = { 13 };
		byte[] lf = { 10 };
		String CR = new String(cr);
		String LF = new String(lf);
		String CRLF = CR + LF;
		out.println("Before a LF=chr(10)" + LF
				+ "Before a CR=chr(13)" + CR
				+ "Before a CRLF" + CRLF);

		//Initialization for chunk management.
		boolean bLastChunk = false;
		int numChunk = 0;

		//CAN BE OVERRIDEN BY THE postURL PARAMETER: if error=true is passed as a parameter on the URL
		boolean sendRequest = false;

		response.setContentType("text/plain");

		java.util.Enumeration headers = request.getHeaderNames();

		while (headers.hasMoreElements()) {
			String header = (String) headers.nextElement();
			logImport("Header " + header + ": " + request.getHeader(header));
		}

		// Get URL Parameters.
		Enumeration paraNames = request.getParameterNames();
		String pname;
		String pvalue;
		while (paraNames.hasMoreElements()) {
			pname = (String) paraNames.nextElement();
			pvalue = request.getParameter(pname);
			logImport("Request parameter : " + pname + " = " + pvalue);
			if (pname.equals("jufinal")) {
				bLastChunk = pvalue.equals("1");
			}
			else if (pname.equals("jupart")) {
				numChunk = Integer.parseInt(pvalue);
			}

			//For debug convenience, putting readRequest=true as a URL parameter, will send back the request content
			//into the response of this page.
			if (pname.equals("sendRequest") && pvalue.equals("true")) {
				sendRequest = true;
			}

		}

		int ourMaxMemorySize = 10000000;
		int ourMaxRequestSize = 2000000000;

		// Create a factory for disk-based file items
		DiskFileItemFactory factory = new DiskFileItemFactory();

		// Set factory constraints
		factory.setSizeThreshold(ourMaxMemorySize);
		factory.setRepository(new File(ourTempDirectory));

		// Create a new file upload handler
		ServletFileUpload upload = new ServletFileUpload(factory);

		// Set overall request size constraint
		upload.setSizeMax(ourMaxRequestSize);

		// Parse the request
		if (sendRequest) {
			//For debug only. Should be removed for production systems.
			InputStream is = request.getInputStream();
			int c;
			while ((c = is.read()) >= 0) {
				out.write(c);
			}
			is.close();
		}
		else if (!request.getContentType().startsWith("multipart/form-data")) {
			logImport("No multipart/form-data content type.");
		}
		else {
			logImport("Content type of the request : " + request.getContentType());
			File fout;
			try {
				List items = new ServletFileUpload(new DiskFileItemFactory()).parseRequest(request);
				for (Iterator it = items.iterator(); it.hasNext();) {
					logImport("In for loop for file itme ");
					FileItem item = (FileItem) it.next();
					if (item.isFormField()) {
						String fieldname = item.getFieldName();
						logImport("Current fieldname : " + fieldname);
					}
					else {
						String fieldname = item.getFieldName();
						logImport("Fieldname for current file field : " + fieldname);
						String uploadedFilename = org.apache.commons.io.FilenameUtils.getName(item.getName());
						logImport("File name of uploaded file : " + uploadedFilename);
						InputStream filecontent = item.getInputStream();

						fout = new File(ourTempDirectory + (new File(uploadedFilename)).getName());
						logImport("Absolute path of generated file : " + fout.getAbsolutePath());
						// write the file
						item.write(fout);
						item.delete();
					}
				}
			}
			catch (FileUploadException e) {
				throw new ServletException("Cannot parse multipart request.", e);
			}
		}
	}
	catch (Exception e) {
		logImport(e.getMessage());
		StackTraceElement [] ste =  e.getStackTrace();
		for(int i=0 ; i<ste.length ; i++){
			logImport(ste.toString());
		}
	}
	logImport("******************** Parse Uploaded Files END ********************");

	Thread.sleep(500);

	/*if(fw != null)
		fw.close();*/

	out.println("SUCCESS");
%>
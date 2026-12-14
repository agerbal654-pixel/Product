<%@ page import="java.util.*"%>
<%@ page import="java.text.*"%>

<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN" "http://www.w3.org/TR/html4/loose.dtd">
<html>
<head>
<meta http-equiv="Content-Type" content="text/html; charset=ISO-8859-1">
<title>BAMBOO - EXTERNAL LAB - WEB PAGES FOR FILES UPLOAD</title>
</head>
<body bgcolor='#CCFF99'>

<strong><span style='font-size:16.0pt;font-family:"Verdana","sans-serif";color:green;'>Welcome on the Bamboo Web Portal for External Laboratories!</span></strong></p>
<br>
<span style='font-size:12.0pt;font-family:"Verdana","sans-serif";color:green;'>
<b>This webpage is designed for external laboratories users to upload manually analyses results into Bamboo (Danone LIMS application).</b>
</span>
<br><br>
<center>
	<jsp:plugin type="applet" code="wjhk.jupload2.JUploadApplet"
		width="640" height="480" codebase="."
		archive="extjar_wjhk.jupload.jar" >
			<jsp:params>
				<jsp:param value="false" name="showLogWindow" />
				<jsp:param value="system" name="lookAndFeel" />
				<jsp:param value="parseRequest.jsp" name="postURL" />
				<jsp:param value="serverparam" name="formdata" />
			</jsp:params>
			<jsp:fallback>
		  		<p>Unable to load applet</p>
		  </jsp:fallback>
	</jsp:plugin>
</center>

<br><br>
<span style='font-size:12.0pt;font-family:"Verdana","sans-serif";color:black;'>
If you have any troubles with the upload page, please contact your CBU support team.
</span>

<br><br>
<img width='200' src="WEB-PORTAL/images/image001.png" alt="Bamboo Logo" border='0'>
<img width='200' src="WEB-PORTAL/images/image002.png" alt="DANIS Logo" border='0'>

</body>
</html>
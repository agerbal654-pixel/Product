<%@ page language="java" isErrorPage="true" import="sapphire.xml.*,java.util.HashMap,java.io.File,
                                                    com.jspsmart.upload.*,
                                                    sapphire.accessor.*, sapphire.util.*" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>

<sapphire:page layout="${layout.objectname}">
<sapphire:pagecontent name="pagedoc">


<!--
   /**
	*	Copyright (c) 2004 LabVantage.  All rights reserved.
	*
	* 	This software and documentation is the confidential and proprietary
	* 	information of LabVantage. ("Confidential Information").
	* 	You shall not disclose such Confidential Information and shall use
	* 	it only in accordance with the terms of the license agreement you
	* 	entered into with LabVantage.
	*
	* 	If you are not authorized by LabVantage to utilize this
	* 	software and/or documentation, you must immediately discontinue any
	* 	further use or viewing of this software and documentation.
	* 	Violaters will be prosecuted to the fullest extent of the law by
	* 	LabVantage.
	*
	* 	Developed by LabVantage.
	* 	245 US Highway 22 West
	* 	Bridgewater, NJ, 08807
	*/
-->
<!--
   /**
    *	Description:
    *
    *      Shows a file browser to accept a file that is to be uploaded  in a specified folder on apllication server
    *
    *   Pagetype based on this page: UploadFile
    *
    *   Pagetype Properties:
    *       -    None
    *
    *	Elements Used:
    *       -    None
    *
    *	Comments:
    *
    *       Multiple values should be separated by semi-colons, eg, &sdcid=Sample&keyid1=s1234;s5678
    *
    * 	@author Subrata Haldar
    *	@version
    * 		$Author: dsoares $
    * 		$Source: /extra/CVS/profserv/DanoneWorld/web/PSO/WEB-SHIVA/pagetypes/upload/uploadfile.jsp,v $
    * 		$Revision: 1.1.1.1 $
    * 		$Date: 2021/07/30 07:15:03 $
    * 		$State: Exp $
    * 		$Id: uploadfile.jsp,v 1.1.1.1 2021/07/30 07:15:03 dsoares Exp $
    */
-->

<%! static final String LABVANTAGE_CVS_ID = "$Revision: 1.1.1.1 $"; %>
</sapphire:pagecontent>
<sapphire:pagecontent name="content" >
<%
    //Directory where the file needs to be uploaded.
    String directory = pageinfo.getProperty("direc");
    //Name of the file that needs to be uploaded.
    String file = pageinfo.getProperty("uploadobj");
    String tempFileName = file.replace('\\','/');
    String fileNameSplit[] = tempFileName.split("/");
    String fileName = fileNameSplit[fileNameSplit.length - 1];
    String keyid1 = pageinfo.getProperty("keyid1");
    SmartUpload mySmartUpload = new SmartUpload();
    QueryProcessor qp = new QueryProcessor(pageContext);
    DataSet dsTMP =qp.getSqlDataSet("select value from u_variable where u_variableid='TMPDirectory'");
    if (dsTMP.getRowCount()>0)
    {
    	directory = dsTMP.getString(0, "value", "");
    }
    else
    {	
    	directory = "C:/tmp";
    }
    System.out.println("Directory :"+directory);
    fileName = directory + File.separator+ fileName;
    try{
        //Upload operation starts
        //Saving the file on the server directory
        java.io.File fl = new File(fileName);
        if(fl.exists()){
            fl.delete();
        }
        mySmartUpload.initialize(pageContext);
        mySmartUpload.setTotalMaxFileSize(1000000000);
        mySmartUpload.upload();
        int count = mySmartUpload.save(directory);
        System.out.println("CUSTOM_INFO :: Inside uploadfile.jsp: Successfully uploaded");
       //Upload operation complete
    } catch (Exception e){
        System.out.println("CUSTOM_ERR :: Inside uploadfile.jsp: Error in uploadfile.jsp -> Exception  " + e.getMessage());
    }
    
    if(file.length() > 0 ){
        HashMap hmAcceptElw = new HashMap();
        hmAcceptElw.put("keyid1",keyid1); 
        hmAcceptElw.put("filename",fileName);
        ActionProcessor ap = new ActionProcessor(pageContext);
        ap.processAction("AcceptELW","1",hmAcceptElw);
        out.println((String)hmAcceptElw.get("errmsg"));
        // if the statistics information is required to attach with ELW record then the code will be here.
        // just create a .html file from teh errmsg and check where the acceptelw is success then attachen the .html file
        
        %>
          <p align="center"><b><sapphire:button text="Close" action="cancelOperation()" /></b></p>

        <%
    }


%>
<script>
             //This function checks whether the user has selected a file or not
             function checkUploadFilename(){
              if( document.frmUpload.uploadFileName.value == "" ){
                   alert("File Name can not be blank");
            	   document.frmUpload.uploadFileName.focus();
              }
              else{
                  document.frmUpload.mode.value="Y";
            	  document.frmUpload.action="rc?command=page&page=AcceptELW&keyid1=<%=keyid1%>&uploadobj="+document.frmUpload.uploadFileName.value+"&direc=<%=directory%>";
                  document.frmUpload.submit();
              }

           }
           // cancel operation
           function cancelOperation(){
            window.close();
           }

</script>
<%
    if(file.length() <= 0 ) {
%>
    <form  name="frmUpload" action=""  enctype="multipart/form-data" method="POST">
    <input type="hidden" name="mode" value="">
    <input type="hidden" name="keyid1" value="<%=keyid1%>">
    <table  class="maintform_table">
    <tr>
       <td width="100%" align="center">
         <div align="center">

          <table class="maintform_table">
          <tr>
            <td width="100%" colspan="4" class="maintform_fieldtitle">
                <p align="center"><font size="2" face="Verdana"><b>Upload Form</b></font>
            </td>
          </tr>
          <tr>
            <td class="maintform_fieldtitle"><b>File to Upload:</b></td>
            <td><input type="file" name="uploadFileName" size="60" class="mandatoryfield"></td>
          </tr>

         <table border="0" width="30%" cellspacing="0" cellpadding="0" >
          <tr>
           <td  align="right">
            <sapphire:button text="Cancel" action="cancelOperation()" />
           </td><td>&nbsp;</td>
           <td align="left">
            <sapphire:button text="Upload" action="checkUploadFilename()" />
           </td>
          </tr>
         </table>

      </table>

    </div>
    </td>
    </tr>
    </table>
    </form>
 <%
}
 %>
</sapphire:pagecontent>
</sapphire:page>
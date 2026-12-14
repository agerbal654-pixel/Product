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
<%@ page import="sapphire.accessor.ConnectionProcessor" %>
<%@ page import="sapphire.accessor.QueryProcessor"%>
<%@ page import="sapphire.util.DataSet" %>
<%@ page import="java.sql.Timestamp" %>
<%@ page import="sapphire.util.StringUtil" %>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<sapphire:page layout="/WEB-CORE/layouts/standard/blank.jsp">
<sapphire:pagecontent name="content"  >





<SCRIPT language="JavaScript">

function verify(importflag){
	//alert("start verify !");
    var keyid1="";
    var paramlistid="";
    var paramlistversionid="";
    var variantid="";
    var dataset="";
    var paramid="";
    var paramtype="";
    var datatypes="";
    var paraminfile="";
    var lineselect="";
    var samplepointid="";
	var uploadfile=document.getElementById("uploadfile").value;
    var date_format=document.getElementById("date_format").value;
	var hour_format=document.getElementById("hour_format").value;
	var decimal_separator=document.getElementById("decimal_separator").value;
	var csvfile_separator=document.getElementById("csvfile_separator").value;
	if(csvfile_separator==''){
		alert("\"CSV File separator\" must be filled with \",\" or \";\".");
		return false;
	}
 	var nbparams=document.getElementById("nbparams").value;
 	var importmethod=document.getElementById("importmethod").value;
 	var eventid=document.getElementById("eventid").value;
 	var pathorganization=document.getElementById("pathorganization").value;

 	//var epsilon=document.getElementById("epsilon").value;
 	//var regEx = new RegExp(",","g");
	//epsilon = epsilon.replace(regEx,".");
 	var samplepointid=document.getElementById("samplepointid").value;

	if(importflag=='Y'){
		if(!confirm('Are you sure you want to Import Data ?')){
			return false;
		}
	}
 	//if(!checkEpsilon(epsilon)){
 		//return false;
 	//}
	//get line select in Table Douglas_Peucker
  /* 	var radio=document.form_dataintegration.paramselect;
	var tablength;
	if(typeof(radio.length)!='undefined'){
		tablength=radio.length;
		for(var i=0; i<radio.length;i++) {
         	if (radio[i].checked) {
            	lineselect=radio[i].value;
         	}
        }
    }
    else{
    	lineselect=radio.value;
    	tablength=1;
    }
    if(lineselect==''){
		alert(top.allInputsNotSuppliedMsg);
		return false;
    }*/
    var tablength=nbparams;
    //getValue from Tab Douglas Peucker
    var checkifDataSelect=false;
    for(var i=0; i<tablength;i++) {
    	if(i==0){
    		keyid1=eval('document.form_dataintegration.pr_'+i+'_keyid1').value;
			paramlistid=eval('document.form_dataintegration.pr_'+i+'_paramlistid').value;
			paramlistversionid=eval('document.form_dataintegration.pr_'+i+'_paramlistversionid').value;
			variantid=eval('document.form_dataintegration.pr_'+i+'_variantid').value;
			paramid=eval('document.form_dataintegration.pr_'+i+'_paramid').value;
			dataset=eval('document.form_dataintegration.pr_'+i+'_dataset').value;
			paramtype=eval('document.form_dataintegration.pr_'+i+'_paramtype').value;
			datatypes=eval('document.form_dataintegration.pr_'+i+'_datatypes').value;
			paraminfile=eval('document.form_dataintegration.pr_'+i+'_paraminfile').value;
    	}else{
    		keyid1=keyid1+";"+eval('document.form_dataintegration.pr_'+i+'_keyid1').value;
			paramlistid=paramlistid+";"+eval('document.form_dataintegration.pr_'+i+'_paramlistid').value;
			paramlistversionid=paramlistversionid+";"+eval('document.form_dataintegration.pr_'+i+'_paramlistversionid').value;
			variantid=variantid+";"+eval('document.form_dataintegration.pr_'+i+'_variantid').value;
			dataset=dataset+";"+eval('document.form_dataintegration.pr_'+i+'_dataset').value;
			paramid=paramid+";"+eval('document.form_dataintegration.pr_'+i+'_paramid').value;
			paramtype=paramtype+";"+eval('document.form_dataintegration.pr_'+i+'_paramtype').value;
			datatypes=datatypes+";"+eval('document.form_dataintegration.pr_'+i+'_datatypes').value;
			paraminfile=paraminfile+";"+eval('document.form_dataintegration.pr_'+i+'_paraminfile').value;
		}
		if(eval('document.form_dataintegration.pr_'+i+'_paraminfile').value!=''){
			//eval('document.form_dataintegration.pr_'+i+'_paraminfile').style.backgroundColor =  "#FF9900";
			//alert(top.allInputsNotSuppliedMsg);
			checkifDataSelect=true;
		}
		else{
			//eval('document.form_dataintegration.pr_'+i+'_paraminfile').style.backgroundColor = "#FFFFCC";
		}
    }
    if(!checkifDataSelect){
    	alert(top.allInputsNotSuppliedMsg);
	    return false;
    }

	var submitdata =document.getElementById("submitdata");
	submitdata.post_keyid1.value =keyid1;
	submitdata.post_paramlistid.value =paramlistid;
	submitdata.post_paramlistversionid.value =paramlistversionid;
	submitdata.post_variantid.value =variantid;
	submitdata.post_dataset.value =dataset;
	submitdata.post_paramid.value =paramid;
	submitdata.post_paramtype.value =paramtype;
	submitdata.post_datatypes.value =datatypes;
	submitdata.post_paraminfile.value =paraminfile;
	//submitdata.post_epsilon.value =epsilon;
	submitdata.post_uploadfile.value =uploadfile;
	submitdata.post_date_format.value =date_format;
	submitdata.post_hour_format.value =hour_format;
	submitdata.post_decimal_separator.value =decimal_separator;
	submitdata.post_csvfile_separator.value =csvfile_separator;
	//submitdata.post_lineselect.value =lineselect;
	submitdata.post_import.value = importflag;
	submitdata.post_samplepointid.value = samplepointid;
	submitdata.post_importmethod.value=importmethod;
	submitdata.post_eventid.value=eventid;
	submitdata.post_pathorganization.value=pathorganization;
    submitdata.action ="rc?command=file&file=WEB-BAMBOO/pages/DataIntegration/idataintegration_right.jsp";
    submitdata.submit();
    parent.showProcessingDiv();

}

/*
function checkEpsilon(epsilon){
//Epsilon is Mandatory and must be a number
   	if(epsilon==''){
		document.getElementById("epsilon").style.backgroundColor =  "#FF9900";
		alert(top.allInputsNotSuppliedMsg);
   		return false;
   	}
	else{
		if(isNaN(epsilon)){
			document.getElementById("epsilon").style.backgroundColor =  "#FF9900";
			alert(top.invalidInputMsg+": "+top.numberNotFound);
   			return false;
   		}
		else{
			document.getElementById("epsilon").style.backgroundColor = "#FFFFCC";
		}
	}
	return true;
}*/
</SCRIPT>


<form id="submitdata" name="submitdata" method="post" target="tabvalue" action="">
	<input type="hidden" name="post_keyid1" value=""/>
	<input type="hidden" name="post_paramlistid" value=""/>
	<input type="hidden" name="post_paramlistversionid" value=""/>
	<input type="hidden" name="post_variantid" value=""/>
	<input type="hidden" name="post_dataset" value=""/>
	<input type="hidden" name="post_paramid" value=""/>
	<input type="hidden" name="post_paramtype" value=""/>
	<input type="hidden" name="post_paraminfile" value=""/>
	<input type="hidden" name="post_datatypes" value=""/>
	<input type="hidden" name="post_uploadfile" value=""/>
	<input type="hidden" name="post_date_format" value=""/>
	<input type="hidden" name="post_hour_format" value=""/>
	<input type="hidden" name="post_decimal_separator" value=""/>
	<input type="hidden" name="post_csvfile_separator" value=""/>
	<input type="hidden" name="post_import" value=""/>
	<input type="hidden" name="post_samplepointid" value=""/>
	<input type="hidden" name="post_importmethod" value=""/>
	<input type="hidden" name="post_eventid" value=""/>
	<input type="hidden" name="post_pathorganization" value=""/>
</form>

<FORM NAME="form_dataintegration">
<%
	BufferedReader buffer = null;
	StringBuilder sql= null;
	StringBuilder sHTML= null;
	String separator =";";

try {
	System.out.println("**********CUSTOM INFO : START dataintegration.");
	//get parameter page
	PropertyList pagedata = pageinfo.getPropertyList("pagedata");
	String uploadfile = pagedata.getProperty("uploadfile");
	String eventid = pagedata.getProperty("keyid1");

	//Construct locale timezone DataSet object

	ConnectionProcessor cp = pageinfo.getConnectionProcessor();
	String connectionid = pageinfo.getConnectionId();
	String nameserver = application.getInitParameter("nameserverlist");
	String currentuser = pagedata.getProperty("sysuserid");
	QueryProcessor qp = new QueryProcessor(nameserver, connectionid);


	//***********get Event Info
	System.out.println("**********CUSTOM INFO : START Get EVENT Info.");
	sql = new StringBuilder();
	/*sql.append(" select distinct u_event.u_eventid, u_event.date_format, u_event.hour_format, u_event.decimal_separator, u_event.samplepointid, u_event.securitydepartment, ");
	sql.append(" (select s_samplepoint.u_label from s_samplepoint where s_samplepoint.s_samplepointid=u_event.samplepointid) AS labelpoint, ");
	sql.append(" (select department.u_dataintdirect from department where department.departmentid=u_event.securitydepartment) AS pathorganization, ");
	sql.append(" sdidataitem.keyid1, sdidataitem.paramlistid, sdidataitem.paramlistversionid, sdidataitem.variantid, ");
	sql.append(" sdidataitem.paramid, sdidataitem.paramtype, sdidataitem.displayunits, sdidataitem.dataset,sdidataitem.datatypes ");
	sql.append(" from s_sample, u_event, sdidataitem, sdidata ");
	sql.append(" where u_event.u_eventid='"+eventid+"' and s_sample.u_eventid=u_event.u_eventid ");
	sql.append(" and sdidata.sdcid='Sample' and sdidata.keyid1=s_sample.s_sampleid ");
	sql.append(" and sdidataitem.sdcid=sdidata.sdcid and sdidataitem.keyid1=sdidata.keyid1 ");
	sql.append(" and sdidata.paramlistid=sdidataitem.paramlistid and sdidata.paramlistversionid=sdidataitem.paramlistversionid ");
	sql.append(" and sdidata.variantid=sdidataitem.variantid and sdidata.dataset=sdidataitem.dataset ");
	sql.append(" and sdidata.s_datasetstatus='Initial' ");
	sql.append(" and sdidataitem.paramid!='Date' and sdidataitem.datatypes!='NC' ");
	sql.append(" order by sdidataitem.keyid1 ,sdidataitem.paramlistid, sdidataitem.paramlistversionid, sdidataitem.variantid, sdidataitem.paramid, sdidataitem.paramtype , sdidataitem.dataset,sdidataitem.datatypes ");*/

	//START change SFD : "Gaps go live Hydre Jan11_DS" FR 11/04/15
	sql.append(" select distinct u_event.u_eventid, u_event.csvfile_separator, u_event.date_format, u_event.hour_format, u_event.decimal_separator, u_event.samplepointid, u_event.securitydepartment, ");
	sql.append(" (select s_samplepoint.u_label from s_samplepoint where s_samplepoint.s_samplepointid=u_event.samplepointid) AS labelpoint, ");
	sql.append(" (select department.u_dataintdirect from department where department.departmentid=u_event.securitydepartment) AS pathorganization, ");
	sql.append(" sdidataitem.keyid1, sdidataitem.paramlistid, sdidataitem.paramlistversionid, sdidataitem.variantid, ");
	sql.append(" sdidataitem.paramid, sdidataitem.paramtype, sdidataitem.displayunits, sdidataitem.dataset,sdidataitem.datatypes, paramlist.versionstatus ");
	sql.append(" from s_sample ");
	sql.append(" JOIN u_event ON s_sample.u_eventid=u_event.u_eventid ");
	sql.append(" JOIN sdidata ON sdidata.sdcid='Sample' and sdidata.keyid1=s_sample.s_sampleid and sdidata.s_datasetstatus='Initial' ");
	sql.append(" JOIN paramlist ON paramlist.paramlistid=sdidata.paramlistid AND paramlist.paramlistversionid=sdidata.paramlistversionid AND paramlist.variantid=sdidata.variantid ");
	sql.append(" JOIN sdidataitem ON  sdidataitem.sdcid=sdidata.sdcid and sdidataitem.keyid1=sdidata.keyid1 ");
	sql.append(" and sdidata.paramlistid=sdidataitem.paramlistid and sdidata.paramlistversionid=sdidataitem.paramlistversionid ");
	sql.append(" and sdidata.variantid=sdidataitem.variantid and sdidata.dataset=sdidataitem.dataset ");
	sql.append(" and sdidataitem.paramid!='Date' and sdidataitem.datatypes!='NC' ");
	sql.append(" where u_event.u_eventid='").append(eventid).append("' ");
	sql.append(" order by sdidataitem.keyid1 ,sdidataitem.paramlistid, sdidataitem.paramlistversionid, sdidataitem.variantid, sdidataitem.paramid, sdidataitem.paramtype , sdidataitem.dataset,sdidataitem.datatypes ");
	//END change SFD : "Gaps go live Hydre Jan11_DS" FR 11/04/15
	DataSet dsDataEvent1 = new DataSet(cp.getConnectionInfo(cp.getConnectionid()));
	dsDataEvent1 = qp.getSqlDataSet(sql.toString());
	System.out.println("**********CUSTOM INFO : End Get EVENT Info.");
	//*********************************************
	if(!(dsDataEvent1.getRowCount()>0)){
		//out.println("<tr><td><font color=red size=4>ERROR : No Analysis found.</font></td></tr>");
		out.println("<tr><td><font color=red size=4><center>ERROR</center><BR>One analysis at least must be linked and all analysis must be active.</font></td></tr>");
		System.out.println("<tr><td><font color=red size=4>ERROR : No Analysis found.</font></td></tr>");
		//buffer.close();
	}else{
		boolean bflagOnlyActive=true;
		for(int m=0;m<dsDataEvent1.getRowCount();m++){
			if(!dsDataEvent1.getValue(m,"versionstatus","").equals("A")){
				bflagOnlyActive=false;
				break;
			}
		}

		separator=dsDataEvent1.getValue(0,"csvfile_separator","");

		boolean bSeparatorOK=true;
		if(separator.equals("comma")){
			separator=",";
		}else if(separator.equals("semicolon")){
			separator=";";
		}else if(separator.equals("")){
			bSeparatorOK=false;
		}

		if(bflagOnlyActive&&bSeparatorOK){


			//********Get File Info
			System.out.println("*************************************************************************");
			System.out.println("**********CUSTOM INFO : START Get File Info.*****************************");

			FileReader file = new FileReader(uploadfile);
			buffer = new BufferedReader(file);
			String sLine =buffer.readLine();
			buffer.close();
			String [] sTab= StringUtil.split(sLine,separator);
			ArrayList aParamid=new ArrayList();
			if(sTab.length>2){
				for(int j=2;j<sTab.length;j++){
					aParamid.add(sTab[j].trim());
				}
				System.out.println("**********CUSTOM INFO : Paramid in FILE : "+aParamid.toString());
				//out.println("**********CUSTOM INFO : Paramid in FILE : "+aParamid.toString());
				//Hidden table for util data

				//out.println("<tr><td>&nbsp;</center></td></tr>");
				sHTML=new StringBuilder();
				sHTML.append("<table width=\"100%\">");
				sHTML.append("<tr><td><center><font size=4 color=green><b>All Data</font></b></center></td></tr>");
				//sHTML.append("<tr><td><center>&nbsp;</center></td></tr>");
				sHTML.append("</table>");
				out.println(sHTML.toString());
				sHTML=new StringBuilder();
				/*sHTML.append("<TABLE width=\"100%\">");
				sHTML.append( "<TR><TD><INPUT name=\"uploadfile\" id=\"uploadfile\" TYPE=\"hidden\" value =\""+uploadfile+"\"></TD></TR>");
				sHTML.append( "<TR><TD><INPUT name=\"eventid\" id=\"eventid\" TYPE=\"hidden\" value =\""+eventid+"\"></TD></TR>");
				sHTML.append( "<TR><TD><INPUT name=\"nbparams\" id=\"nbparams\" TYPE=\"hidden\" value =\""+dsDataEvent1.getRowCount()+"\"></TD></TR>");
				sHTML.append( "<TR><TD><INPUT name=\"date_format\" id=\"date_format\" TYPE=\"hidden\" value =\""+dsDataEvent1.getValue(0,"date_format","")+"\"></TD></TR>");
				sHTML.append( "<TR><TD><INPUT name=\"hour_format\" id=\"hour_format\" TYPE=\"hidden\" value =\""+dsDataEvent1.getValue(0,"hour_format","")+"\"></TD></TR>");
				sHTML.append( "<TR><TD><INPUT name=\"decimal_separator\" id=\"decimal_separator\" TYPE=\"hidden\" value =\""+dsDataEvent1.getValue(0,"decimal_separator","")+"\"></TD></TR>");
				sHTML.append("</table>");*/
				out.println(sHTML.toString());
				sHTML.append( "<INPUT name=\"uploadfile\" id=\"uploadfile\" TYPE=\"hidden\" value =\""+uploadfile+"\">");
				sHTML.append( "<INPUT name=\"eventid\" id=\"eventid\" TYPE=\"hidden\" value =\""+eventid+"\">");
				sHTML.append( "<INPUT name=\"nbparams\" id=\"nbparams\" TYPE=\"hidden\" value =\""+dsDataEvent1.getRowCount()+"\">");
				sHTML.append( "<INPUT name=\"date_format\" id=\"date_format\" TYPE=\"hidden\" value =\""+dsDataEvent1.getValue(0,"date_format","")+"\">");
				sHTML.append( "<INPUT name=\"hour_format\" id=\"hour_format\" TYPE=\"hidden\" value =\""+dsDataEvent1.getValue(0,"hour_format","")+"\">");
				sHTML.append( "<INPUT name=\"decimal_separator\" id=\"decimal_separator\" TYPE=\"hidden\" value =\""+dsDataEvent1.getValue(0,"decimal_separator","")+"\">");

				sHTML.append( "<INPUT name=\"csvfile_separator\" id=\"csvfile_separator\" TYPE=\"hidden\" value =\""+dsDataEvent1.getValue(0,"csvfile_separator","")+"\">");

				sHTML.append( "<INPUT name=\"samplepointid\" id=\"samplepointid\" TYPE=\"hidden\" value =\""+dsDataEvent1.getValue(0,"samplepointid","")+"\">");
				sHTML.append( "<INPUT name=\"pathorganization\" id=\"pathorganization\" TYPE=\"hidden\" value =\""+dsDataEvent1.getValue(0,"pathorganization","")+"\">");
				out.println(sHTML.toString());
				//**************************START Event Data******************************************
				sHTML.append("<hr><center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\" >");
				sHTML.append("<CAPTION><B><font color=blue> Event Data </font></B></CAPTION>");
				//Event ID
				sHTML.append("<TR>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append("Event: ");
				sHTML.append("</B></TD>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append(dsDataEvent1.getValue(0,"u_eventid",""));
				sHTML.append("</B></TD>");
				sHTML.append("</TR>");
				//Point
				sHTML.append("<TR>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append("Point label: ");
				sHTML.append("</B></TD>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append(dsDataEvent1.getValue(0,"labelpoint",""));
				sHTML.append("</B></TD>");
				sHTML.append("</TR>");
				//Date Format
				sHTML.append("<TR>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append("Date Format: ");
				sHTML.append("</B></TD>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append(dsDataEvent1.getValue(0,"date_format",""));
				sHTML.append("</B></TD>");
				sHTML.append("</TR>");
				//Hour
				sHTML.append("<TR>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append("Hour Format: ");
				sHTML.append("</B></TD>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append(dsDataEvent1.getValue(0,"hour_format",""));
				sHTML.append("</B></TD>");
				sHTML.append("</TR>");
				//Decimal separator decimal_separator
				sHTML.append("<TR>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append("Decimal separator: ");
				sHTML.append("</B></TD>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append(dsDataEvent1.getValue(0,"decimal_separator",""));
				sHTML.append("</B></TD>");
				sHTML.append("</TR>");
				//sHTML.append("</table></center>");

				//CSV FILE separator decimal_separator
				sHTML.append("<TR>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append("CSV File separator: ");
				sHTML.append("</B></TD>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				if(dsDataEvent1.getValue(0,"csvfile_separator","").equals("semicolon")){
					sHTML.append(";");
				}else if(dsDataEvent1.getValue(0,"csvfile_separator","").equals("comma")){
					sHTML.append(",");
				}
				//sHTML.append(dsDataEvent1.getValue(0,"csvfile_separator",""));
				sHTML.append("</B></TD>");
				sHTML.append("</TR>");
				sHTML.append("</table></center>");

				//sHTML.append("</td></tr>");
				out.println(sHTML.toString());
				out.println("<tr><td>&nbsp;</td></tr>");
		//***********************END Event Data **************************************

		//***********************START Douglas-Peucker Params ************************
				sHTML=new StringBuilder();
				sHTML.append("<hr><center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\">");
				sHTML.append("<CAPTION><B><font color=blue> Choose corresponding parameters </font></B></CAPTION>");
				sHTML.append("<TR>");

				//sHTML.append("<TH></TH>");

				sHTML.append("<TH>Samples Parameters</TH>");
				//sHTML.append("<TH>Analyses</TH>");
				//sHTML.append("<TH>Methods</TH>");
				//sHTML.append("<TH>Parameters</TH>");
				//sHTML.append("<TH>Units</TH>");
				sHTML.append("<TH>File Parameters</TH>");
				sHTML.append("</TR>");
				StringBuilder tmp=new StringBuilder();

				ArrayList aDataEventWithoutDataSet=dsDataEvent1.getGroupedDataSets("keyid1,paramlistid,paramlistversionid,variantid,paramid,paramtype,datatypes");
				//for(int k=0;k<dsDataEvent.getRowCount();k++){
				for(int k=0;k<aDataEventWithoutDataSet.size();k++){

					DataSet dsDataEvent=(DataSet) aDataEventWithoutDataSet.get(k);
					sHTML.append("<TR>");

					//sHTML.append("<TD VALIGN=MIDDLE ALIGN=LEFT ><INPUT type=radio name=\"paramselect\" value=\""+k+"\">");
					//sHTML.append("</TD>");

					tmp=new StringBuilder();
					tmp.append(" - Sample Code: ").append(dsDataEvent.getValue(0,"keyid1","")).append(" \n");
					tmp.append(" - Analysis: ").append(dsDataEvent.getValue(0,"paramlistid","")).append(" \n");
					tmp.append(" - Method: ").append(dsDataEvent.getValue(0,"variantid","")).append(" \n");
					tmp.append(" - Parameter Code: ").append(dsDataEvent.getValue(0,"paramid","")).append(" \n");
					tmp.append(" - Unit: ").append(dsDataEvent.getValue(0,"displayunits","")).append(" \n");

					//Parameter Code
					sHTML.append("<TD VALIGN=MIDDLE ALIGN=LEFT >");
					sHTML.append("<img alt=\""+tmp.toString()+"\" src=\"WEB-OPAL/images/viewdata.gif\">");
					sHTML.append("<INPUT value=\""+dsDataEvent.getValue(0,"paramid","")+"\" name=\"pr_"+k+"_paramid\" id=\"pr_"+k+"_paramid\" size=\"26\" style=\";border-style: none;\" readonly >");
					sHTML.append("</TD>");
					//Analysis(hidden)
					sHTML.append( "<INPUT value=\""+dsDataEvent.getValue(0,"paramlistid","")+"\" name=\"pr_"+k+"_paramlistid\" id=\"pr_"+k+"_paramlistid\" TYPE=\"hidden\" >");
					//Analysis version (hidden)
					sHTML.append( "<INPUT value=\""+dsDataEvent.getValue(0,"paramlistversionid","")+"\" name=\"pr_"+k+"_paramlistversionid\" id=\"pr_"+k+"_paramlistversionid\" TYPE=\"hidden\" >");
					//Method (hidden)
					sHTML.append( "<INPUT value=\""+dsDataEvent.getValue(0,"variantid","")+"\" name=\"pr_"+k+"_variantid\" id=\"pr_"+k+"_variantid\" TYPE=\"hidden\" >");
					//paramtype
					sHTML.append( "<INPUT value=\""+dsDataEvent.getValue(0,"paramtype","")+"\" name=\"pr_"+k+"_paramtype\" id=\"pr_"+k+"_paramtype\" TYPE=\"hidden\" >");
					//Sample (hidden)
					sHTML.append( "<INPUT value=\""+dsDataEvent.getValue(0,"keyid1","")+"\" name=\"pr_"+k+"_keyid1\" id=\"pr_"+k+"_keyid1\" TYPE=\"hidden\" >");
					//DataSet (hidden)
					sHTML.append( "<INPUT value=\""+dsDataEvent.getValue(0,"dataset","")+"\" name=\"pr_"+k+"_dataset\" id=\"pr_"+k+"_dataset\" TYPE=\"hidden\" >");
		//			DataTypes (hidden)
					sHTML.append( "<INPUT value=\""+dsDataEvent.getValue(0,"datatypes","")+"\" name=\"pr_"+k+"_datatypes\" id=\"pr_"+k+"_datatypes\" TYPE=\"hidden\" >");
					//param in File aParamid
					//sHTML.append("<TR>");
					sHTML.append("<TD VALIGN=MIDDLE ALIGN=LEFT><select name=\"pr_"+k+"_paraminfile\" id=\"pr_"+k+"_paraminfile\" class=\"mandatoryfield\" >");
					sHTML.append("<option value=\"\"></option>");
					for(int a=0;a<aParamid.size();a++){
						sHTML.append("<option value=\""+aParamid.get(a)+"\">"+aParamid.get(a)+"</option>");
					}
					sHTML.append("</select></TD>");

					sHTML.append("</TR>");
				}
				sHTML.append("</table></center>");
				out.println(sHTML.toString());
				out.println("<tr><td>&nbsp;</td></tr>");


				//Data Integration Method
				sHTML=new StringBuilder();
				sHTML.append("<hr><center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\">");
				sHTML.append("<CAPTION><B><font color=blue> All Data Method </font></B></CAPTION>");
				sHTML.append("<TR>");


				//sHTML.append("<center><TABLE BORDER=\"1\" cellpadding=\"5\" cellspacing=\"2\" frame=\"border\" bgcolor=\"gainsboro\">");
				//sHTML.append("<TR>");
				sHTML.append("<TD VALIGN=MIDDLE><B>");
				sHTML.append("Import Method: ");
				sHTML.append("</B></TD>");
				sHTML.append("<TD VALIGN=MIDDLE>");

				sHTML.append("<select name=\"importmethod\" id=\"importmethod\" class=\"mandatoryfield\" >");
				sHTML.append("<option value=\"Interactive Integration\">Interactive Integration</option>");
				sHTML.append("<option value=\"Batch - By Month\">Batch - By Month</option>");
				sHTML.append("<option value=\"Batch - By Year\">Batch - By Year</option>");
				sHTML.append("</select></TD>");


				sHTML.append("</TR>");
				sHTML.append("</table></center><hr>");
				out.println(sHTML.toString());
				out.println("<tr><td>&nbsp;</td></tr>");

		//***********************END Douglas-Peucker Params ************************


			}
			else{
				out.println("<tr><td><font color=red size=4>ERROR : No Param found in selected file.</font></td></tr>");
				System.out.println("<tr><td><font color=red size=4>ERROR : No Param found in selected file.</font></td></tr>");
				//buffer.close();
			}
		}else if(!bflagOnlyActive){
			out.println("<tr><td><font color=red size=4><center>ERROR</center><BR>One analysis at least must be linked and all analysis must be active.</font></td></tr>");
			System.out.println("<tr><td><font color=red size=4>ERROR : One analysis at least must be linked and all analysis must be active.</font></td></tr>");
		}else if(!bSeparatorOK){
	  		out.println("<tr><td><font color=red size=4><center>ERROR</center><BR>CSV file separtor must be filled with \";\" or \",\".</font></td></tr>");
			System.out.println("<tr><td><font color=red size=4>ERROR : CSV file separtor must be filled with \";\" or \",\".</font></td></tr>");
	  	}
  	}
}
catch (IOException ioe) {
	out.println("<tr><td><font color=red size=4>ERROR : "+ ioe.getMessage() + "</font></td></tr>");
	System.out.println("<tr><td><font color=red size=4>ERROR : "+ ioe.getMessage() + "</font></td></tr>");

} catch (Exception e) {
	out.println("<tr><td><font color=red size=4>ERROR : " + e.getMessage()+ "</font></td></tr>");
	System.out.println("<tr><td><font color=red size=4>ERROR : " + e.getMessage()+ "</font></td></tr>");
}
finally{
	if (buffer!=null){
		try{
			buffer.close();
		}catch(IOException ioefinally){
			out.println("<tr><td><font color=red size=4>ERROR : " + ioefinally.getMessage()+ "</font></td></tr>");
			System.out.println("<tr><td><font color=red size=4>ERROR : " + ioefinally.getMessage()+ "</font></td></tr>");
		}
	}
}


%>

<center><table border="0">
<tr>
  <td align="middle" >
  <sapphire:button id="button_verify" tip="Verify" highlight="true"  appearance="Standard" img="WEB-CORE/images/gif/CheckIn.gif" text="Verify" action="verify('N')"    />
  </td>
  <td align="middle" >
  <sapphire:button id="button_import" tip="Import" highlight="true"  appearance="Standard" img="WEB-CORE/modules/webadmin/transfer/images/import.gif" text="Import" action="verify('Y')"    />
  </td>
</tr>
</table></center>


</FORM>
</sapphire:pagecontent>
</sapphire:page>

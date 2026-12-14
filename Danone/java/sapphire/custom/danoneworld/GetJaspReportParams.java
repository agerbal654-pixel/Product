package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;


public class GetJaspReportParams extends BaseAction{

	public QueryProcessor qp = null;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("***** CUST_SPLIMS : Action GetJaspReportParams starts...");

		String sReportId = props.getProperty("reportid");
		String sReportVersionId= props.getProperty("reportversionid");
		qp = this.getQueryProcessor();
		int reportparamid=0;
		StringBuffer sHTML = new StringBuffer();


		DataSet dsReportParams = getReportParams(sReportId,sReportVersionId);
		//sHTML.append("<div style=\"width=98%;overflow:auto;\">");
		sHTML.append("<TABLE width=\"100%\">");
		sHTML.append("<TR>");
		//sHTML.append("<TR class=\"search_titlebar_back\">");
		sHTML.append("<TR class=\"pagebuttonsection\">");

		sHTML.append("<TD VALIGN=TOP COLSPAN=2>");
		sHTML.append("<B><hr><center>LAUNCH REPORT: "+sReportId+" (version: "+sReportVersionId+")</center><hr></B>");
		sHTML.append("<P></B></TD></TR>");
		sHTML.append( "<TR><TD><INPUT name=\"reportid\" id=\"reportid\" TYPE=\"hidden\" value =\""+sReportId+"\"></TD></TR>");
		sHTML.append( "<TR><TD><INPUT name=\"reportversionid\" id=\"reportversionid\" TYPE=\"hidden\" value =\""+sReportVersionId+"\"></TD></TR>");
		sHTML.append( "<TR><TD><INPUT name=\"nbparam\" id=\"nbparam\" TYPE=\"hidden\" value =\""+dsReportParams.getRowCount()+"\"></TD></TR>");
		sHTML.append( "<TR><TD><INPUT name=\"sapphireconnectionid\" id=\"sapphireconnectionid\" TYPE=\"hidden\" value =\""+connectionInfo.getConnectionId()+"\"></TD></TR>");
		reportparamid=0;
		for(int i=0; i<dsReportParams.getRowCount(); i++){

			String paramid = dsReportParams.getValue(i, "paramid", "");
			String paramdesc = dsReportParams.getValue(i, "tittle", "");
			String paramtype = dsReportParams.getValue(i, "paramtype", "");
			String sdcid = dsReportParams.getValue(i, "sdcid", "");
			String weblookupurl = dsReportParams.getValue(i, "weblookupurl", "");
			String paraminto = dsReportParams.getValue(i, "paraminto", "");
			String reftype = dsReportParams.getValue(i, "reftypeid", "");
			String paramdata = dsReportParams.getValue(i, "paramdata", "");
			String requiredflag = dsReportParams.getValue(i, "requiredflag", "");

			sHTML.append( "<TR><TD><INPUT name=\"reportparam"+i+"\" id=\"reportparam"+i+"\" TYPE=\"hidden\" value =\""+paraminto+"\"></TD></TR>");
			sHTML.append( "<TR><TD><INPUT name=\"reportparamrequired"+i+"\" id=\"reportparamrequired"+i+"\" TYPE=\"hidden\" value =\""+requiredflag+"\"></TD></TR>");
			sHTML.append( "<TR><TD><INPUT name=\"reportparamtype"+i+"\" id=\"reportparamtype"+i+"\" TYPE=\"hidden\" value =\""+paramtype+"\"></TD></TR>");
			if( paramtype.equalsIgnoreCase("hidden")){
				continue;
			}

			sHTML.append("<TR>");//class=tabs_main>");
			sHTML.append("<TD VALIGN=MIDDLE><B>  ");
			sHTML.append(paramdesc);
			sHTML.append(" : </B></TD>");

			if( paramtype.equalsIgnoreCase("string")|| paramtype.equalsIgnoreCase("number"))
				sHTML.append(getStringField(paramid,paramdesc,paraminto,reportparamid,requiredflag));
			else if( paramtype.equalsIgnoreCase("sdc") )
				sHTML.append(getSDCField(paramid,paramdesc, paraminto, sdcid, weblookupurl,reportparamid,requiredflag));
			else if( paramtype.equalsIgnoreCase("absreldt") )
				sHTML.append(getDateField(paramid,paramdesc, paraminto,reportparamid,requiredflag));
			else if (paramtype.equalsIgnoreCase("dateonly"))
				sHTML.append(getDateOnlyField(paramid,paramdesc,paraminto,reportparamid,requiredflag));
			else if( paramtype.equalsIgnoreCase("multiplelist") )
				sHTML.append(getMultiField(paramdesc, paraminto, sdcid, reftype, paramdata,reportparamid,requiredflag,weblookupurl));
			else if( paramtype.equalsIgnoreCase("reftype") )
				sHTML.append(getRefTypeField(paramid,paramdesc,reftype, paraminto,reportparamid,requiredflag));
			else if( paramtype.equalsIgnoreCase("ddsdc") )
				sHTML.append(getSDCDropDownField(paramid,paramdesc,sdcid, paraminto,reportparamid,requiredflag));
			else if( paramtype.equalsIgnoreCase("ddsql") )
				sHTML.append(getSQLDropDownField(paramid,paramdesc,paramdata, paraminto,reportparamid,requiredflag));

			sHTML.append("</TR>");
			reportparamid++;
		}

		sHTML.append("</TABLE>");

		sHTML.append("<hr><center><TABLE>");
		sHTML.append("<TD VALIGN=MIDDLE><B>");
		sHTML.append("File Format: ");
		sHTML.append("</B></TD>");
		sHTML.append("<TD VALIGN=MIDDLE>");

		sHTML.append("<select name=\"fileformat\" id=\"fileformat\" class=\"mandatoryfield\" >");
		sHTML.append("<option value=\"XLS\">XLS</option>");
		sHTML.append("<option value=\"PDF\">PDF</option>");
		sHTML.append("</select></TD>");


		sHTML.append("</TR>");
		sHTML.append("</TABLE></center><hr>");

		//sHTML.append("</div>");
		props.put("htmlcode", sHTML.toString());

	}

	public DataSet getReportParams(String sReportId, String sReportVersionId){

		Logger.logInfo("***** CUST_SPLIMS : Function getReportParams starts...");

		DataSet dsReportParams = qp.getSqlDataSet(
				"SELECT reportparam.paramid, ISNULL(reportparam.paramdesc,reportparam.paraminto) AS tittle, reportparam.paramtype, reportparam.sdcid, reportparam.weblookupurl, reportparam.paraminto, reportparam.reftypeid, reportparam.paramdata, ISNULL(reportparam.mandatoryflag,'N') as requiredflag " +
				"FROM reportparam " +
				"WHERE reportparam.reportid = '"+sReportId+"' and reportparam.reportversionid ='"+sReportVersionId+"' " +
				"and reportparam.paramtype!='hidden' " +
				"ORDER BY reportparam.usersequence");
		Logger.logInfo("***** CUST_SPLIMS : dsReportParams");
		dsReportParams.showData();
		return dsReportParams;

	}

	public String getStringField(String paramid,String paramdesc, String paraminto, int reportparamid, String requiredflag){

		Logger.logInfo("***** CUST_SPLIMS : Function getStringField starts...");
		String sFieldHTML = "";
		if(requiredflag.equals("Y"))
			sFieldHTML += "<TD><INPUT name=\"" + paraminto + "\" id=\"" + reportparamid + "\" class=\"mandatoryfield\"  TYPE=\"input\"></TD>";
		else
			sFieldHTML += "<TD><INPUT name=\"" + paraminto + "\" id=\"" + reportparamid + "\"  TYPE=\"input\"></TD>";

		return sFieldHTML;

	}

	public String getSDCField(String paramid, String paramdesc, String paraminto, String sdcid, String weblookupurl,int reportparamid, String requiredflag){

		Logger.logInfo("***** CUST_SPLIMS : Function getSDCField starts..."+weblookupurl);
		Logger.logInfo("***** CUST_SPLIMS : sdcid "+sdcid);
		String sFieldHTML = "";
		if(!sdcid.equalsIgnoreCase("")){
			if(requiredflag.equals("Y"))
				sFieldHTML += "<TD><INPUT id=\"" + reportparamid + "\" name=\"" + paraminto + "\" class=\"mandatoryfield\" TYPE=\"input\">";
			else
				sFieldHTML += "<TD><INPUT id=\"" + reportparamid + "\" name=\"" + paraminto + "\" TYPE=\"input\">";

			if(weblookupurl.equals("")){
				sFieldHTML += "<a  href=\"/Lookup\" onClick=\"lookupfield( '" + reportparamid + "', '" + sdcid + "', '', '','','','','', '', '', '', '" + weblookupurl + "');return false\" tabindex=\"0\">";
			}
			else{
				sFieldHTML += "<a style='display:inline;' href=\"/Lookup\" onClick=\"window.open('"+weblookupurl + "&fieldid=" + reportparamid + "','_blank','resizable=yes,scrollbars=yes,height=500,width=700');return false\" tabindex=\"0\">";
			}
			sFieldHTML += "<img alt=\"Looking up a "+sdcid+"\" border=\"0\" src=\"WEB-CORE/elements/images/lookup.gif\"></a>";
			sFieldHTML += "</TD>";
		}
		return sFieldHTML;

	}

	public String getDateField(String paramid,String paramdesc, String paraminto, int reportparamid, String requiredflag){

		Logger.logInfo("***** CUST_SPLIMS : Function getDateField starts...");

		String sFieldHTML = "";
		if(requiredflag.equals("Y"))
			sFieldHTML += "<TD><INPUT name=\"" + paraminto + "\" id=\"" + reportparamid + "\" class=\"mandatoryfield\" TYPE=\"input\">";
		else
			sFieldHTML += "<TD><INPUT name=\"" + paraminto + "\" id=\"" + reportparamid + "\" TYPE=\"input\">";
		sFieldHTML += "<a style='display:inline;' href=\"/Lookup a date\" onClick=\"lookupdate( '" + reportparamid + "','', 'pr', '0', 'begindate', '' );return false\" tabindex=\"0\">";
		sFieldHTML += "<img alt=\"Lookup a date\" border=\"0\" src=\"WEB-CORE/elements/images/lookup_date.gif\"></a>";
		sFieldHTML += "</TD>";
		return sFieldHTML;

	}

	public String getMultiField(String paramdesc, String paraminto, String sdcid, String reftypeid, String paramdata,int reportparamid,String requiredflag,String weblookupurl){

		Logger.logInfo("***** CUST_SPLIMS : Function getMultiField starts...");

		String sFieldHTML = "";

		/*if( !sdcid.equals("") ){
			sFieldHTML += "<TD><SELECT NAME=\"" + paraminto + "\" multiple SIZE=3>";
			sFieldHTML += "</SELECT></I>";
			sFieldHTML += "<a style='display:inline;' href=\"/Lookup a date\" onClick=\"lookupdate( '" + paraminto + "','', 'pr', '0', 'begindate', '' );return false\" tabindex=\"0\">";
			sFieldHTML += "<img alt=\"Lookup a date\" border=\"0\" src=\"WEB-CORE/elements/images/lookup_date.gif\"></a>";
			sFieldHTML += "</TD>";
		}*/
		if(!weblookupurl.equalsIgnoreCase("")){
			if(requiredflag.equals("Y"))
				sFieldHTML += "<TD><SELECT id=\"" + reportparamid + "\" name=\"" + paraminto + "\" class=\"mandatoryfield\" multiple SIZE=7>";
			else
				sFieldHTML += "<TD><SELECT id=\"" + reportparamid + "\" name=\"" + paraminto + "\"  multiple SIZE=7>";
			//sFieldHTML += "<option value=\"Please, add parameter!\">Please, add parameter!</option>";
			sFieldHTML += "</select>";
			sFieldHTML += "<a style='display:inline;' href=\"/Lookup\" onClick=\"window.open('"+weblookupurl + "&fieldid=" + reportparamid + "','_blank','resizable=yes,scrollbars=yes,height=500,width=700');return false\" tabindex=\"0\">";
			//sFieldHTML += "<a style='display:inline;' href=\"/Lookup\" onClick=\"addParameters('"+reportparamid+"');return false\" tabindex=\"0\">";
			sFieldHTML += "<img alt=\"Add Parameter\" border=\"1\" src=\"WEB-OPAL/images/add.gif\"></a>";
			sFieldHTML += "<a style='display:inline;' href=\"/Lookup\" onClick=\"removeParameters('"+reportparamid+"');return false\" tabindex=\"0\">";
			sFieldHTML += "<img alt=\"Remove Parameter\" border=\"1\" src=\"WEB-CORE/images/gif/Delete.gif\"></a>";
			sFieldHTML += "</TD>";
		}
		else if( !sdcid.equals("") ){
			DataSet dsOracleTable= qp.getSqlDataSet("select tableid from sdc where sdcid='"+sdcid+"'");
			Logger.logInfo("***** CUST_SPLIMS : dsOracleTable (sdcid = "+sdcid+"). ");
			dsOracleTable.showData();
			if(dsOracleTable.getRowCount()>0){
				String keyid=dsOracleTable.getValue(0,"tableid","")+"id";

				DataSet dsSDI = qp.getSqlDataSet(
					"select distinct "+keyid+" " +
					"from "+dsOracleTable.getValue(0,"tableid","")+" " +
					"where templateflag<>'Y' or templateflag is null "+
					"order by "+keyid+"");
				Logger.logInfo("***** CUST_SPLIMS : dsSDI (sdcid = "+sdcid+"). ");
				dsSDI.showData();
				int sizetmp;
				if(dsSDI.getRowCount()<= 4)
					sizetmp=dsSDI.getRowCount()+1;
				else{
					sizetmp=5;
				}
				sFieldHTML += "<TD>";
				if(requiredflag.equals("Y"))
					sFieldHTML += "<SELECT name=\"" + paraminto + "\" id=\"" + reportparamid + "\" class=\"mandatoryfield\" multiple=\"true\" size=\""+sizetmp+"\">";
				else
					sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" multiple=\"true\" size=\""+sizetmp+"\">";
				sFieldHTML += "<option value=\"\"></option>";
				for(int i=0;i<dsSDI.getRowCount();i++){
					sFieldHTML += "<option value=\""+dsSDI.getValue(i,keyid,"")+"\">"+dsSDI.getValue(i,keyid,"")+"</option>";
				}
				sFieldHTML += "</select>";
				sFieldHTML += "</TD>";
			}
		}
		else if( !reftypeid.equals("") ){
			Logger.logInfo("***** CUST_SPLIMS : Function getRefTypeField starts...");
			DataSet dsRefValue = qp.getSqlDataSet(
					"select distinct refvalueid, refvaluedesc, refdisplayvalue, usersequence " +
					"from refvalue " +
					"where reftypeid='"+reftypeid+"' " +
					"order by usersequence");
			Logger.logInfo("***** CUST_SPLIMS : dsRefValue (reftype = "+reftypeid+"). ");
			dsRefValue.showData();
			int sizetmp;
			if(dsRefValue.getRowCount()<= 4)
				sizetmp=dsRefValue.getRowCount()+1;
			else{
				sizetmp=5;
			}
			sFieldHTML += "<TD>";
			if(requiredflag.equals("Y"))
				sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" class=\"mandatoryfield\" multiple=\"true\" size=\""+sizetmp+"\">";
			else
				sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" multiple=\"true\" size=\""+sizetmp+"\">";
			if( dsRefValue.getRowCount() == 0 )
				sFieldHTML += "<option value=\"\"></option>";
			for(int i=0;i<dsRefValue.getRowCount();i++){
				sFieldHTML += "<option value=\""+dsRefValue.getValue(i,"refvalueid","")+"\" SELECTED=\"true\">"+dsRefValue.getValue(i,"refdisplayvalue",dsRefValue.getValue(i,"refvalueid",""))+"</option>";
			}
			sFieldHTML += "</select>";
			sFieldHTML += "</TD>";
		}
		else if( !paramdata.equals("") ){
			Logger.logInfo("***** CUST_SPLIMS : sql = "+paramdata);
			DataSet dsSDI = qp.getSqlDataSet(paramdata);
			Logger.logInfo("***** CUST_SPLIMS : dsSDI ");
			dsSDI.showData();
			int sizetmp;
			if(dsSDI.getRowCount()<= 4)
				sizetmp=dsSDI.getRowCount()+1;
			else{
				sizetmp=5;
			}
			if(dsSDI.getRowCount()>0){
				String columnid=dsSDI.getColumnId(0);
				sFieldHTML += "<TD>";
				if(requiredflag.equals("Y"))
					sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" class=\"mandatoryfield\" multiple=\"true\" size=\""+sizetmp+"\" >";
				else
					sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" multiple=\"true\" size=\""+sizetmp+"\">";
				if( dsSDI.getRowCount() == 0 )
					sFieldHTML += "<option value=\"\"></option>";
				for(int i=0;i<dsSDI.getRowCount();i++){
					sFieldHTML += "<option value=\""+dsSDI.getValue(i,columnid,"")+"\" SELECTED=\"true\">"+dsSDI.getValue(i,columnid,"")+"</option>";
				}
				sFieldHTML += "</select>";
				sFieldHTML += "</TD>";
			}

		}
		return sFieldHTML;

	}

	public String getDateOnlyField(String paramid, String paramdesc, String paraminto,int reportparamid,String requiredflag){

		Logger.logInfo("***** CUST_SPLIMS : Function getAbsDateField starts...");

		String sFieldHTML = "";
		if(requiredflag.equals("Y"))
			sFieldHTML += "<TD><INPUT id=\""+reportparamid+"\" name=\"" + paraminto + "\" class=\"mandatoryfield\" TYPE=\"input\">";
		else
			sFieldHTML += "<TD><INPUT id=\""+reportparamid+"\" name=\"" + paraminto + "\" TYPE=\"input\">";
		sFieldHTML += "<a style='display:inline;' href=\"/Lookup a date\" onClick=\"lookupdate( '" + reportparamid + "','', '', '', '', 'OM');return false\" tabindex=\"0\">";
		sFieldHTML += "<img alt=\"Lookup a date\" border=\"0\" src=\"WEB-CORE/elements/images/lookup_date.gif\"></a>";
		sFieldHTML += "</TD>";
		return sFieldHTML;

	}

	public String getRefTypeField(String paramid,String paramdesc,String reftypeid, String paraminto,int reportparamid, String requiredflag){

		Logger.logInfo("***** CUST_SPLIMS : Function getRefTypeField starts...");
		String sFieldHTML = "";
		if(!reftypeid.equalsIgnoreCase("")){
			DataSet dsRefValue = qp.getSqlDataSet(
					"select refvalueid, refvaluedesc, refdisplayvalue, usersequence " +
					"from refvalue " +
					"where reftypeid='"+reftypeid+"' " +
			"order by usersequence");
			Logger.logInfo("***** CUST_SPLIMS : dsRefValue (reftype = "+reftypeid+"). ");
			dsRefValue.showData();


			sFieldHTML += "<TD>";
			if(requiredflag.equals("Y"))
				sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" class=\"mandatoryfield\" >";
			else
				sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" >";
			sFieldHTML += "<option value=\"\"></option>";
			for(int i=0;i<dsRefValue.getRowCount();i++){
				sFieldHTML += "<option value=\""+dsRefValue.getValue(i,"refvalueid","")+"\">"+dsRefValue.getValue(i,"refdisplayvalue",dsRefValue.getValue(i,"refvalueid",""))+"</option>";
			}
			sFieldHTML += "</select>";
			sFieldHTML += "</TD>";
		}
		return sFieldHTML;


	}
	public String getSDCDropDownField(String paramid,String paramdesc,String sdcid, String paraminto,int reportparamid, String requiredflag){

		Logger.logInfo("***** CUST_SPLIMS : Function getSDCDropDownField starts...");
		String sFieldHTML = "";
		if(!sdcid.equalsIgnoreCase("")){
			String keyid="";
			DataSet dsOracleTable= qp.getSqlDataSet("select tableid from sdc where sdcid='"+sdcid+"'");
			Logger.logInfo("***** CUST_SPLIMS : dsOracleTable (sdcid = "+sdcid+"). ");
			dsOracleTable.showData();
			if(dsOracleTable.getRowCount()>0){
				keyid=dsOracleTable.getValue(0,"tableid","")+"id";

				DataSet dsSDI = qp.getSqlDataSet(
						"select "+keyid+" " +
						"from "+dsOracleTable.getValue(0,"tableid","")+" " +
						"where templateflag<>'Y' or templateflag is null "+
						"order by "+keyid+"");
				Logger.logInfo("***** CUST_SPLIMS : dsSDI (sdcid = "+sdcid+"). ");
				dsSDI.showData();
				sFieldHTML += "<TD>";
				if(requiredflag.equals("Y"))
					sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" class=\"mandatoryfield\" >";
				else
					sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" >";
				sFieldHTML += "<option value=\"\"></option>";
				for(int i=0;i<dsSDI.getRowCount();i++){
					sFieldHTML += "<option value=\""+dsSDI.getValue(i,keyid,"")+"\">"+dsSDI.getValue(i,keyid,"")+"</option>";
				}
				sFieldHTML += "</select>";
				sFieldHTML += "</TD>";
			}
		}
		return sFieldHTML;

	}

	public String getSQLDropDownField(String paramid,String paramdesc,String sql, String paraminto,int reportparamid, String requiredflag){

		Logger.logInfo("***** CUST_SPLIMS : Function getSQLDropDownField starts...");
		Logger.logInfo("***** CUST_SPLIMS : sql = "+sql);
		String sFieldHTML = "";
		if(!sql.equalsIgnoreCase("")){
			DataSet dsSDI = qp.getSqlDataSet(sql);
			Logger.logInfo("***** CUST_SPLIMS : dsSDI ");
			dsSDI.showData();
			if(dsSDI.getRowCount()>0){
				String columnid=dsSDI.getColumnId(0);
				sFieldHTML += "<TD>";
				if(requiredflag.equals("Y"))
					sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" class=\"mandatoryfield\" >";
				else
					sFieldHTML += "<select name=\"" + paraminto + "\" id=\""+reportparamid+"\" >";
				if( dsSDI.getRowCount() == 0 )
					sFieldHTML += "<option value=\"\"></option>";
				for(int i=0;i<dsSDI.getRowCount();i++){
					sFieldHTML += "<option value=\""+dsSDI.getValue(i,columnid,"")+"\" SELECTED=\"TRUE\">"+dsSDI.getValue(i,columnid,"")+"</option>";
				}
				sFieldHTML += "</select>";
				sFieldHTML += "</TD>";
			}
		}
		return sFieldHTML;

	}


}
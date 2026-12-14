<%@ page import="java.math.*" %>
<%@ page import="java.util.*" %>
<%@ page language="java"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ page import="sapphire.accessor.QueryProcessor,sapphire.accessor.TranslationProcessor"%>
<%@ page import="sapphire.xml.PropertyList,sapphire.xml.PropertyListCollection"%>
<%@ page import="sapphire.util.DataSet"%>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<sapphire:page>
<html>
<head>

<link rel="STYLESHEET" type="text/css" href="WEB-SHIVA/pagetypes/platetransfer/stylesheets/style.css" media="screen"></link>
<link rel="stylesheet" href="WEB-CORE/stylesheets/sapphire.css" type="text/css">
<link rel="stylesheet" href="WEB-OPAL/stylesheets/opal.css" type="text/css">
<script language="JavaScript" src="WEB-SHIVA/pagetypes/platetransfer/scripts/adhoctransfer.js"></script>
<script language="JavaScript" src="WEB-CORE/elements/scripts/lookup.js"></script>

</head>
<body class="ptFrame" id=layoutbody>
<iframe id=saveprocessingdiviframe class=processingdiviframe></iframe><div id="saveprocessingdiv" class="processingdiv">In the course of recording, please wait...<img src="WEB-OPAL/images/loadingbar.gif"/></div>



<%!    
    int iTotalRow =0;
    int iTotalCol =0;
    QueryProcessor query;
    String plateid="";
    String holdertypeid="";
    List rowTab;
    List colTab;
    List plateColumns;
    List plateWellColumns;
    List locColumns;
    String defaultwellimage="";
    HashMap wellimage;
    String imgWellColumnId;
    
    String newPlate(){
    	rowTab=new ArrayList();
      colTab=new ArrayList();
    	StringBuffer platev= new StringBuffer();
    	plateid="New";
    	platev.append("<table  class=\"plateHolder\" cellspacing=\"0\" cellpadding=\"8\">\n");
    	platev.append("<tr><td>\n");
      platev.append("<a name=\"" + plateid + "_plate\" id=\"" + plateid + "_plate\">\n");
      platev.append(plateid + "</a><br>\n");
      String pcolumns="";
      for (int c=0;c<plateColumns.size();c++)
      {
      		pcolumns+="|"+((String)plateColumns.get(c)).split(":")[0];
      	
      }
      if (pcolumns.length()>0){pcolumns=pcolumns.substring(1);}
      platev.append("<input type=\"hidden\" id=\"i_p__columnlist\" name=\"i_p__columnlist\" value=\""+pcolumns+"\" >\n");
      //platev.append("<input type=\"hidden\" id=\"i_p_sdcid\" name=\"i_p_sdcid\" value=\"Rack\" >\n");
      platev.append("<input type=\"hidden\" id=\"i_p_s_rackid\" name=\"i_p_s_rackid\" value=\"New\" >\n");
      platev.append("<input type=\"hidden\" id=\"i_p_holdertypeid\" name=\"i_p_holdertypeid\" value=\""+holdertypeid+"\" >\n");
      for (int c=0;c<plateColumns.size();c++)
      	{
      		String[] colTab=((String)plateColumns.get(c)).split(":");
      		String columnid=colTab[0];
      		String defaultValue="";
      		if (colTab.length==2){ defaultValue=colTab[1];}
      		platev.append("<input type=\"hidden\" id=\"i_p_"+columnid+"\" name=\"i_p_"+columnid+"\" value=\""+defaultValue+"\" >\n");
      	
      	}
      platev.append("<input type=\"hidden\" id=\"i_p__status\" name=\"i_p__status\" value=\"N\" >\n");
      platev.append("<table border=\"0\" cellpadding=\"0\" cellspacing=\"0\">\n");
      platev.append("<tr><td style=\"font-size:10pt\" >&nbsp;</td>\n"); 
      DataSet dsWell = getStructure (); 
      iTotalCol=colTab.size();
      iTotalRow=rowTab.size();
      // entête colonne
      for (int c = 0; c < colTab.size(); c++ ) {
            platev.append("<td style=\"font-size:10pt\" align=\"center\">" + colTab.get(c) + "&nbsp;</td>\n");
      }
      //ligne
      String row ="";
      int rowCount=0;
      String sWell   =defaultwellimage;
      String pwcolumns="";
      for (int c=0;c<plateWellColumns.size();c++)
      {
      		pwcolumns+="|"+((String)plateWellColumns.get(c)).split(":")[0];
      	
      }
      if (pwcolumns.length()>0){pwcolumns=pwcolumns.substring(1);}
      
      platev.append("<input type=\"hidden\" id=\"i_pw__columnlist\" name=\"i_pw__columnlist\" value=\""+pwcolumns+"\" >\n");
      String lcolumns="";
      for (int c=0;c<locColumns.size();c++)
      {
      		lcolumns+="|"+((String)locColumns.get(c)).split(":")[0];
      	
      }
      if (lcolumns.length()>0){lcolumns=lcolumns.substring(1);}
      platev.append("<input type=\"hidden\" id=\"i_l__columnlist\" name=\"i_l__columnlist\" value=\""+lcolumns+"\" >\n");
      platev.append("<input type=\"hidden\" id=\"i_pw__rows\" name=\"i_pw__rows\" value=\""+dsWell.getRowCount()+"\" >\n");
      for (int r=0; r<dsWell.getRowCount();r++)
      {
 				//entête ligne
      	if (dsWell.getValue(r,"rowval","").compareTo(row)!=0)
      	{
      		platev.append("</tr>\n");
      		platev.append("<tr><td style=\"font-size:10pt\">"); 
      		platev.append(rowTab.get(rowCount)+""); 
      		platev.append("</td>\n");
      		row=dsWell.getValue(r,"rowval","");
      		rowCount++; 
      	}
      	// puits
      	platev.append("<td class=\"well\" class=\"cursor\" style=\"cursor: hand\">\n");
      	int colidx= Integer.parseInt(dsWell.getValue(r,"colval",""));
				int rowidx=Character.getNumericValue(dsWell.getValue(r,"rowval","").charAt(0))-9;

      	// champ caché
      	//platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_sdcid\" name=\"i_pw_"+r+"_sdcid\" value=\"PlateWell\" >\n");
      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_s_racktubeid\" name=\"i_pw_"+r+"_s_racktubeid\" value=\"New-"+dsWell.getValue(r,"rowval","")+dsWell.getValue(r,"colval","")+"\">\n");
      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_rackid\" name=\"i_pw_"+r+"_rackid\" value=\"New\" >\n");
      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_rowval\" name=\"i_pw_"+r+"_rowval\" value=\""+dsWell.getValue(r,"rowval","")+"\" >\n");
      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_colval\" name=\"i_pw_"+r+"_colval\" value=\""+dsWell.getValue(r,"colval","")+"\" >\n");
      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_metarow\" name=\"i_pw_"+r+"_metarow\" value=\""+dsWell.getValue(r,"metarow","")+"\" >\n");
      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_metacol\" name=\"i_pw_"+r+"_metacol\" value=\""+dsWell.getValue(r,"metacol","")+"\" >\n");
      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_holderzoneid\" name=\"i_pw_"+r+"_holderzoneid\" value=\""+dsWell.getValue(r,"holderzoneid","")+"\" >\n");
      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_usersequence\" name=\"i_pw_"+r+"_usersequence\" value=\""+((colidx-1)*iTotalRow+rowidx)+"\" >\n");
      	for (int c=0;c<plateWellColumns.size();c++)
      	{
      		String[] colTab=((String)plateWellColumns.get(c)).split(":");
      		String columnid=colTab[0];
      		String defaultValue="";
      		if (colTab.length==2){ defaultValue=colTab[1];}
      		platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_"+columnid+"\" name=\"i_pw_"+r+"_"+columnid+"\" value=\""+defaultValue+"\" >\n");
      	
      	}
      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"__status\" name=\"i_pw_"+r+"__status\" value=\"N\" >\n");
      	//loccontent
      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_l__nb\" name=\"i_pw_"+r+"_l__nb\" value=\"0\" >\n");
      	

      	//image puit
      	platev.append("<img border='0' id=\"i_pw_"+r+"\" colval=\""+dsWell.getValue(r,"colval","")+"\"");
      	platev.append(" rowval=\""+dsWell.getValue(r,"rowval","")+"\"");
      	platev.append(" num=\""+r+"\"");
      	platev.append(" row=\""+rowidx+"\"");
      	platev.append(" col=\""+colidx+"\"");
      	platev.append(" src=\"" + sWell + "\"");
      	platev.append(" onMouseOver=\"mouseEnterWell(this, 'targetinfo')\" onMouseOut=\"mouseLeaveWell(this, 'targetinfo')\"");
      	platev.append(" onMouseDown=\"transferWells('T', this )\">");
      	platev.append("</td>\n");
      }
      
      platev.append("</tr>\n");
      platev.append("</table>\n");
      platev.append("</td>\n");
      platev.append("</tr>\n");
      platev.append("</table>\n");
      platev.append("<script>\n");
      platev.append("var iTotalRow="+iTotalRow+";\n");
      platev.append("var iTotalCol="+iTotalCol+";\n");
      platev.append("var locColumns=new Array;\n");
      for (int c=0;c<locColumns.size();c++)
	      {
	      	platev.append("locColumns["+c+"]=new Array;\n");
  				String[] colTab=((String)locColumns.get(c)).split(":");
  				//platev.append("locColumns["+c+"][0]='"+colTab[0]+"';\n");
  				if (colTab[0].trim().startsWith("("))
  					platev.append("locColumns["+c+"][0]='"+colTab[0].substring(colTab[0].lastIndexOf(")")+1).trim()+"';\n");
  				else
  					platev.append("locColumns["+c+"][0]='"+colTab[0]+"';\n");
  				if (colTab.length>1)
  				{
  					platev.append("locColumns["+c+"][1]='"+colTab[1]+"';\n");
  				}
  			else
  				{
  					platev.append("locColumns["+c+"][1]='';\n");
  				}
      	}
      platev.append("</script>\n");
     return platev.toString();
    }

    
    
    void setQueryProcessor(QueryProcessor queryS)
    {
    	query=queryS;
    }
    
    void setPlateID(String plateidS)
    {
    	plateid =plateidS;
    }
    
    void setHolderType (String holderTypeS)
    {
    	holdertypeid=holderTypeS;
    }
    

    
    DataSet getStructure ()
    {
    	StringBuffer sql= new StringBuffer();
    	sql.append("select holderloc.rowval,holderloc.colval,holderloc.holderzoneid,holderloc.metarow,\n");
 			sql.append("holderloc.metacol,holdertype.maxamountunits\n");
 			sql.append("from s_holderloc holderloc,s_holderzone holderzone,s_holdertype holdertype\n");
 			sql.append("where\n"); 
 			sql.append("holdertype.s_holdertypeid = '"+holdertypeid +"' and\n");
 			sql.append("holdertype.s_holdertypeid = holderzone.holdertypeid and holderzone.s_holderzoneid =\n");
 			sql.append("holderloc.holderzoneid\n");
 			sql.append("order by holderloc.rowval,holderloc.colval\n");
 			DataSet dsWell=query.getSqlDataSet(sql.toString());
 			String row="";
 			boolean endrow=false; 
 			if (dsWell.getRowCount()>0)
 			{
 				row=dsWell.getValue(0,"rowval","");
 				rowTab.add(dsWell.getValue(0,"rowval",""));
 			}
 			for (int i=0;i<dsWell.getRowCount();i++)
 			{
 				if (dsWell.getValue(i,"rowval","").compareTo(row)==0 && !endrow)
 				{
 					colTab.add(dsWell.getValue(i,"colval",""));
 				}
 				else{
	 				if (dsWell.getValue(i,"rowval","").compareTo(row)!=0 )
	 				{
	 					row=dsWell.getValue(i,"rowval","");
	 					rowTab.add(dsWell.getValue(i,"rowval",""));
	 					//System.out.println("\tAdd ROW");
	 					endrow=true;
	 				}
 				}
 			}
    	return dsWell;
    }
    


    DataSet getPlateWell ()
    {
    	StringBuffer sql= new StringBuffer();
    	sql.append("select holderloc.rowval,holderloc.colval,holderloc.holderzoneid,holderloc.metarow,\n");
 			sql.append("holderloc.metacol,holdertype.maxamountunits\n");
 			sql.append("from s_holderloc holderloc,s_holderzone holderzone,s_holdertype holdertype\n");
 			sql.append("where\n"); 
 			sql.append("holdertype.s_holdertypeid = '"+holdertypeid +"' and\n");
 			sql.append("holdertype.s_holdertypeid = holderzone.holdertypeid and holderzone.s_holderzoneid =\n");
 			sql.append("holderloc.holderzoneid\n");
 			sql.append("order by holderloc.rowval,holderloc.colval\n");
 			DataSet dsWell=query.getSqlDataSet(sql.toString());
 			String row="";
 			boolean endrow=false; 
 			if (dsWell.getRowCount()>0)
 			{
 				row=dsWell.getValue(0,"rowval","");
 				rowTab.add(dsWell.getValue(0,"rowval",""));
 			}
 			for (int i=0;i<dsWell.getRowCount();i++)
 			{
 				if (dsWell.getValue(i,"rowval","").compareTo(row)==0 && !endrow)
 				{
 					colTab.add(dsWell.getValue(i,"colval",""));
 					//System.out.println("\tAdd COL");
 				}
 				else{
	 				if (dsWell.getValue(i,"rowval","").compareTo(row)!=0 )
	 				{
	 					row=dsWell.getValue(i,"rowval","");
	 					rowTab.add(dsWell.getValue(i,"rowval",""));
	 					//System.out.println("\tAdd ROW");
	 					endrow=true;
	 				}
 				}
 			}
    	return dsWell;
    }    

    
    List getPlateColumn(PropertyListCollection platecolumn)
    {
    	String columnlist="";
    	List columns=new ArrayList();
    	columns.add("s_rackid");
    	columns.add("holdertypeid");
    	List cols=new ArrayList();
    	for (int i=0;i<platecolumn.size();i++)
    	{
    		String columnid=platecolumn.getPropertyList(i).getProperty("columnid");
    		String defaultvalue=platecolumn.getPropertyList(i).getProperty("defaultvalue");
    		if (!columns.contains(columnid))
    		{
    			
    			columnlist=columnid;
    			if (defaultvalue.compareTo("")!=0)
    			{	
    					columnlist+=":"+defaultvalue;
    			}
    			cols.add(columnlist);
    		}
    		
    	}
    	plateColumns=cols;
    	return cols;
    
    }
    
   	List getPlateWellColumn(PropertyListCollection platewellcolumn)
    {
    	String columnlist="";
    	List columns=new ArrayList();
    	columns.add("s_racktubeid");
    	columns.add("plateid");
    	columns.add("rowval");
    	columns.add("colval");
    	columns.add("metarow");
    	columns.add("metacol");
    	columns.add("holderzoneid");
    	columns.add("usersequence");
    	List cols=new ArrayList();
    	for (int i=0;i<platewellcolumn.size();i++)
    	{
    		String columnid=platewellcolumn.getPropertyList(i).getProperty("columnid");
    		String defaultvalue=platewellcolumn.getPropertyList(i).getProperty("defaultvalue");
    		if (!columns.contains(columnid))
    		{
    			
    			columnlist=columnid;
    			if (defaultvalue.compareTo("")!=0)
    			{	
    					columnlist+=":"+defaultvalue;
    			}
    			cols.add(columnlist);
    		}
    		
    	}
    	plateWellColumns=cols;
    	return cols;
    
    }
    
    List getLocColumn(PropertyListCollection loccolumn)
    {
    	String columnlist="";
    	List columns=new ArrayList();
    	columns.add("s_loccontentid");
    	columns.add("locsdcid");
    	columns.add("lockeyid1");
    	columns.add("contsdcid");
    	columns.add("contkeyid1");

    	List cols=new ArrayList();
    	for (int i=0;i<loccolumn.size();i++)
    	{
    		String columnid=loccolumn.getPropertyList(i).getProperty("columnid");
    		String defaultvalue=loccolumn.getPropertyList(i).getProperty("defaultvalue");
    		if (!columns.contains(columnid))
    		{
    			
    			
    			columnlist=columnid;
    			if (defaultvalue.compareTo("")!=0)
    			{	
    					columnlist+=":"+defaultvalue;
    			}
    			cols.add(columnlist);
    		}
    		
    	}
    	locColumns=cols;
    	return cols;
    
    }
  
  	String showPlate(String plateid2){
    	rowTab=new ArrayList();
      colTab=new ArrayList();
    	StringBuffer platev= new StringBuffer();
    	plateid=plateid2;
    	platev.append("<table  class=\"plateHolder\" cellspacing=\"0\" cellpadding=\"8\">\n");
    	platev.append("<tr><td>\n");
      platev.append("<a name=\"" + plateid + "_plate\" id=\"" + plateid + "_plate\">\n");
      platev.append(plateid + "</a><br>\n");
      String pcolumns="";
      String sqlcolumns="";
      for (int c=0;c<plateColumns.size();c++)
      {
    	  	String colID=((String)plateColumns.get(c)).split(":")[0].trim();
    	  	colID=colID.trim();
    	  	if (colID.startsWith("("))
					{
			  		colID=(colID.substring(colID.lastIndexOf(")")+1)).trim();
			  		sqlcolumns+=","+((String)plateColumns.get(c)).split(":")[0].trim();
			  		plateColumns.remove(c);
			  		plateColumns.add(c,colID);
					}
    	  	else
    	  	{
      			pcolumns+="|"+((String)plateColumns.get(c)).split(":")[0];
      			sqlcolumns+=","+((String)plateColumns.get(c)).split(":")[0];
    	  	}
      }
      if (pcolumns.length()>0){pcolumns=pcolumns.substring(1);}
      String pwcolumns="";
      String pwsqlcolumns="";
      for (int c=0;c<plateWellColumns.size();c++)
      {
    	  	String colID=((String)plateWellColumns.get(c)).split(":")[0].trim();
    	  	colID=colID.trim();
    	  	if (colID.startsWith("("))
					{
    	  		colID=(colID.substring(colID.lastIndexOf(")")+1)).trim();
    	  		pwsqlcolumns+=","+((String)plateWellColumns.get(c)).split(":")[0].trim();
    	  		plateWellColumns.remove(c);
    	  		plateWellColumns.add(c,colID);
					}
    	  	else
    	  	{
      			pwcolumns+="|"+((String)plateWellColumns.get(c)).split(":")[0];
      			pwsqlcolumns+=","+((String)plateWellColumns.get(c)).split(":")[0];
    	  	}
      }
      if (pwcolumns.length()>0){pwcolumns=pwcolumns.substring(1);}    
      String lcolumns="";
	    String lsqlcolumns="";
      for (int c=0;c<locColumns.size();c++)
      {
    	  	String colID=((String)locColumns.get(c)).split(":")[0].trim();
    	  	colID=colID.trim();
    	  	if (colID.startsWith("("))
    			{
    	  		colID=(colID.substring(colID.lastIndexOf(")")+1)).trim();
	      		lsqlcolumns+=","+((String)locColumns.get(c)).split(":")[0].trim();
	      		locColumns.remove(c);
	      		locColumns.add(c,colID);
	      		
    			}
    	  	else
    	  	{
    	  		lcolumns+="|"+colID;
	      		lsqlcolumns+=",l."+colID;
    	  	}
      }
      if (lcolumns.length()>0){lcolumns=lcolumns.substring(1);}
 			String sqlP="select s_rackid,holdertypeid"+sqlcolumns+" from s_rack where s_rackid='"+plateid+"'";
 			DataSet dsP=query.getSqlDataSet(sqlP);
 			if (dsP.getRowCount()>0)
 			{          
	      platev.append("<input type=\"hidden\" id=\"i_p__columnlist\" name=\"i_p__columnlist\" value=\""+pcolumns+"\" >\n");
	      //platev.append("<input type=\"hidden\" id=\"i_p_sdcid\" name=\"i_p_sdcid\" value=\"Plate\" >\n");
	      platev.append("<input type=\"hidden\" id=\"i_p_s_rackid\" name=\"i_p_s_rackid\" value=\""+dsP.getValue(0,"s_rackid","")+"\" >\n");
	      platev.append("<input type=\"hidden\" id=\"i_p_holdertypeid\" name=\"i_p_holdertypeid\" value=\""+dsP.getValue(0,"holdertypeid","")+"\" >\n");
	      for (int c=0;c<plateColumns.size();c++)
	      	{
	      		String[] colTab=((String)plateColumns.get(c)).split(":");
	      		String columnid=colTab[0];
	      		String defaultValue="";
	      		/*if (colTab.length==2){ defaultValue=colTab[1];}*/
	      		platev.append("<input type=\"hidden\" id=\"i_p_"+columnid+"\" name=\"i_p_"+columnid+"\" value=\""+dsP.getValue(0,columnid,"")+"\" >\n");
	      	}
	      platev.append("<input type=\"hidden\" id=\"i_p__status\" name=\"i_p__status\" value=\"\" >\n");
	      platev.append("<table border=\"0\" cellpadding=\"0\" cellspacing=\"0\">\n");
	      platev.append("<tr><td style=\"font-size:10pt\" >&nbsp;</td>\n"); 
	      
	      String pwsql="select s_racktubeid,rackid,rowval,colval,metarow,metacol,holderzoneid,usersequence,";
				pwsql+="(select count(s_loccontentid) from  s_loccontent where locsdcid='RackTube'";
				pwsql+=" and lockeyid1=s_racktubeid) nb_loc"+pwsqlcolumns;
				pwsql+=" from s_racktube";
				pwsql+=" where rackid='"+plateid+"'";
				pwsql+=" order by rowval,to_number(colval)";
	      DataSet dsWell=query.getSqlDataSet(pwsql);
	      String row1="";
 				boolean endrow=false; 
 				if (dsWell.getRowCount()>0)
 				{
 						row1=dsWell.getValue(0,"rowval","");
 						rowTab.add(dsWell.getValue(0,"rowval",""));
 				}
	 			for (int i=0;i<dsWell.getRowCount();i++)
	 			{
	 				if (dsWell.getValue(i,"rowval","").compareTo(row1)==0 && !endrow)
	 				{
	 					colTab.add(dsWell.getValue(i,"colval",""));
	 					//System.out.println("\tAdd COL");
	 				}
	 				else{
		 				if (dsWell.getValue(i,"rowval","").compareTo(row1)!=0 )
		 				{
		 					row1=dsWell.getValue(i,"rowval","");
		 					rowTab.add(dsWell.getValue(i,"rowval",""));
		 					//System.out.println("\tAdd ROW");
		 					endrow=true;
		 				}
	 				}
	 			}
	 			iTotalCol=colTab.size();
      	iTotalRow=rowTab.size();
	 			String lsql="select l.s_loccontentid,l.locsdcid,l.lockeyid1,l.contsdcid,l.contkeyid1"+lsqlcolumns; 
				lsql+=" from s_loccontent l left outer join";  
				lsql+=" s_racktube pw on "; 
				lsql+=" l.lockeyid1=pw.s_racktubeid"; 
				lsql+=" where l.locsdcid='RackTube' and pw.rackid='"+plateid+"'"; 
				lsql+=" order by pw.rowval,pw.colval,s_loccontentid"; 
	 			DataSet dsLoc=query.getSqlDataSet(lsql);
	      // entête colonne
	      for (int c = 0; c < colTab.size(); c++ ) {
	            platev.append("<td style=\"font-size:10pt\" align=\"center\">" + colTab.get(c) + "&nbsp;</td>\n");
	      }
	      //ligne
	      String row ="";
	      int rowCount=0;
	      String sWell   = "WEB-SHIVA/pagetypes/platetransfer/images/well28empty.gif";
	      int locIdx=0;
	      platev.append("<input type=\"hidden\" id=\"i_pw__columnlist\" name=\"i_pw__columnlist\" value=\""+pwcolumns+"\" >\n");
  
	      platev.append("<input type=\"hidden\" id=\"i_l__columnlist\" name=\"i_l__columnlist\" value=\""+lcolumns+"\" >\n");
	      platev.append("<input type=\"hidden\" id=\"i_pw__rows\" name=\"i_pw__rows\" value=\""+dsWell.getRowCount()+"\" >\n");
	      for (int r=0; r<dsWell.getRowCount();r++)
	      {
	 				//entête ligne
	      	if (dsWell.getValue(r,"rowval","").compareTo(row)!=0)
	      	{
	      		platev.append("</tr>\n");
	      		platev.append("<tr><td style=\"font-size:10pt\">"); 
	      		platev.append(rowTab.get(rowCount)+""); 
	      		platev.append("</td>\n");
	      		row=dsWell.getValue(r,"rowval","");
	      		rowCount++; 
	      	}
	      	// puits
	      	platev.append("<td class=\"well\" class=\"cursor\" style=\"cursor: hand\">\n");
	      	int colidx= Integer.parseInt(dsWell.getValue(r,"colval",""));
					int rowidx=Character.getNumericValue(dsWell.getValue(r,"rowval","").charAt(0))-9;
	      	// champ caché
	      	//platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_sdcid\" name=\"i_pw_"+r+"_sdcid\" value=\"RackTube\" >\n");
	      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_s_racktubeid\" name=\"i_pw_"+r+"_s_racktubeid\" value=\""+dsWell.getValue(r,"s_racktubeid","")+"\">\n");
	      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_rackid\" name=\"i_pw_"+r+"_rackid\" value=\""+dsWell.getValue(r,"rackid","")+"\" >\n");
	      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_rowval\" name=\"i_pw_"+r+"_rowval\" value=\""+dsWell.getValue(r,"rowval","")+"\" >\n");
	      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_colval\" name=\"i_pw_"+r+"_colval\" value=\""+dsWell.getValue(r,"colval","")+"\" >\n");
	      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_metarow\" name=\"i_pw_"+r+"_metarow\" value=\""+dsWell.getValue(r,"metarow","")+"\" >\n");
	      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_metacol\" name=\"i_pw_"+r+"_metacol\" value=\""+dsWell.getValue(r,"metacol","")+"\" >\n");
	      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_holderzoneid\" name=\"i_pw_"+r+"_holderzoneid\" value=\""+dsWell.getValue(r,"holderzoneid","")+"\" >\n");
	      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_usersequence\" name=\"i_pw_"+r+"_usersequence\" value=\""+dsWell.getValue(r,"usersequence","")+"\" >\n");
	      	for (int c=0;c<plateWellColumns.size();c++)
	      	{
	      		String[] colTab=((String)plateWellColumns.get(c)).split(":");
	      		String columnid=colTab[0];
	      		String defaultValue="";
	      		if (colTab.length==2){ defaultValue=colTab[1];}
	      		platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_"+columnid+"\" name=\"i_pw_"+r+"_"+columnid+"\" value=\""+dsWell.getValue(r,columnid,"")+"\" >\n");
	      	}
	      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"__status\" name=\"i_pw_"+r+"__status\" value=\"\" >\n");
	      	//loccontent
	      	platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_l__nb\" name=\"i_pw_"+r+"_l__nb\" value=\""+dsWell.getValue(r,"nb_loc","")+"\" >\n");
	      	
	      	if (dsWell.getInt(r,"nb_loc",0)>0)
	      	{
	      		int locIdx2=0;
	      		while(dsLoc.getValue(locIdx,"lockeyid1","").compareTo(dsWell.getValue(r,"s_racktubeid",""))==0)
	      		{
	      			platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_l_"+locIdx2+"_s_loccontentid\" name=\"i_pw_"+r+"_l_"+locIdx2+"_s_loccontentid\" value=\""+dsLoc.getValue(locIdx,"s_loccontentid","")+"\" >\n");
	      			platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_l_"+locIdx2+"_locsdcid\" name=\"i_pw_"+r+"_l_"+locIdx2+"_locsdcid\" value=\""+dsLoc.getValue(locIdx,"locsdcid","")+"\" >\n");
	      			platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_l_"+locIdx2+"_lockeyid1\" name=\"i_pw_"+r+"_l_"+locIdx2+"_lockeyid1\" value=\""+dsLoc.getValue(locIdx,"lockeyid1","")+"\" >\n");
	      			platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_l_"+locIdx2+"_contsdcid\" name=\"i_pw_"+r+"_l_"+locIdx2+"_contsdcid\" value=\""+dsLoc.getValue(locIdx,"contsdcid","")+"\" >\n");	
	      			platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_l_"+locIdx2+"_contkeyid1\" name=\"i_pw_"+r+"_l_"+locIdx2+"_contkeyid1\" value=\""+dsLoc.getValue(locIdx,"contkeyid1","")+"\" >\n");	
	      			for (int c=0;c<locColumns.size();c++)
	      			{
	      				String[] colTab=((String)locColumns.get(c)).split(":");
	      				String columnid=colTab[0];
	      				platev.append("<input type=\"hidden\" id=\"i_pw_"+r+"_l_"+locIdx2+"_"+columnid+"\" name=\"i_pw_"+r+"_l_"+locIdx2+"_"+columnid+"\" value=\""+dsLoc.getValue(locIdx,columnid,"")+"\" >\n");	
	      			}
	      			locIdx+=1;
	      			locIdx2++;
	      		}
	      	
	      	}
	      	
	      	//image puit
	      	String imgWell=defaultwellimage;
	      	/*if (dsWell.getValue(r,"u_status","").compareTo("Empty")!=0)
	      	{
	      		imgWell="WEB-PMS/pagetypes/platetransfer/images/well28blue.gif";
	      	}*/
	      	if (wellimage.containsKey(dsWell.getValue(r,imgWellColumnId,"")))
	      	{
	      		imgWell=(String)wellimage.get(dsWell.getValue(r,imgWellColumnId,""));
	      	}
	      	
	      	platev.append("<img border='0' vspace='0' id=\"i_pw_"+r+"\" colval=\""+dsWell.getValue(r,"colval","")+"\"");
	      	platev.append(" rowval=\""+dsWell.getValue(r,"rowval","")+"\"");
	      	platev.append(" num=\""+r+"\"");
	      	platev.append(" row=\""+rowidx+"\"");
	      	platev.append(" col=\""+colidx+"\"");
	      	platev.append(" src=\"" + imgWell + "\"");
	      	platev.append(" onMouseOver=\"mouseEnterWell(this, 'targetinfo')\" onMouseOut=\"mouseLeaveWell(this, 'targetinfo')\"");
	      	platev.append(" onMouseDown=\"transferWells('T', this )\">");
	      	
	      	platev.append("</td>\n");
	      }
	      platev.append("</tr>\n");
	      platev.append("</table>\n");
      }
      platev.append("</td>\n");
      platev.append("</tr>\n");
      platev.append("</table>\n");
      platev.append("<script>\n");
      platev.append("var iTotalRow="+iTotalRow+";\n");
      platev.append("var iTotalCol="+iTotalCol+";\n");
      platev.append("var locColumns=new Array;\n");
      for (int c=0;c<locColumns.size();c++)
	      {
	      	platev.append("locColumns["+c+"]=new Array;\n");
  				String[] colTab=((String)locColumns.get(c)).split(":");
  				platev.append("locColumns["+c+"][0]='"+colTab[0]+"';\n");
  				if (colTab.length>1)
  				{
  					platev.append("locColumns["+c+"][1]='"+colTab[1]+"';\n");
  				}
  			else
  				{
  					platev.append("locColumns["+c+"][1]='';\n");
  				}
      	}
      platev.append("</script>\n");
     return platev.toString();
    }
    
    void setDefaultWellImage(String defaultwellimageV)
    {
    	defaultwellimage=defaultwellimageV;
    
    }
    void setWellImage(PropertyListCollection wellimageV)
    {
    	wellimage=new HashMap();
    		for (int i=0;i<wellimageV.size();i++)
    	{
    		String status=wellimageV.getPropertyList(i).getProperty("status");
    		String image=wellimageV.getPropertyList(i).getProperty("image");
    		wellimage.put(status,image);
    		}
    }
    void setWellColumnIDImg(String wellimgcolumnid)
    {
    imgWellColumnId=wellimgcolumnid;
    }

%>
	
<%
    String plateid = pageinfo.getProperty("keyid1");
    String holdertypeid = pageinfo.getProperty("holdertypeid");
    String defaultdialog = pageinfo.getProperty("defaultdialog");
    String sDisabledText="";
    String sPlateLayout="";
    String sShowPlateID="";
    PropertyListCollection platecolumn=pageinfo.getPropertyList("pagedata").getCollection("rack");
    PropertyListCollection wellcolumn=pageinfo.getPropertyList("pagedata").getCollection("racktube");
    PropertyListCollection loccolumn=pageinfo.getPropertyList("pagedata").getCollection("loccontent");
    PropertyListCollection wellimage=pageinfo.getPropertyList("pagedata").getPropertyList("well").getCollection("wellimage");
    String defaultwellimage=pageinfo.getPropertyList("pagedata").getPropertyList("well").getProperty("emptyimage");
    String wellimagecolumnid=pageinfo.getPropertyList("pagedata").getPropertyList("well").getProperty("columnid");
    setDefaultWellImage(defaultwellimage);
    setWellImage(wellimage);
    setWellColumnIDImg(wellimagecolumnid);
    //column
    getPlateColumn(platecolumn);
    getPlateWellColumn(wellcolumn);
    getLocColumn(loccolumn);
    
    QueryProcessor qpQuery;
    TranslationProcessor trans;
    qpQuery = new QueryProcessor(application.getInitParameter("nameserverlist"), pageinfo.getConnectionid());
    trans= new TranslationProcessor(pageContext );
    setQueryProcessor(qpQuery);
    setHolderType(holdertypeid);
		//sPlateLayout=newPlate();
		if (plateid.compareTo("")==0)
		{
			sPlateLayout=newPlate();
		}
	else
		{
			sPlateLayout=showPlate(plateid);
		}
		
		
		
		
%>
<script>
	
var command='<%=pageinfo.getPropertyList("pagedata").getProperty("command")%>';
var page='<%=pageinfo.getPropertyList("pagedata").getProperty("page")%>';


</script>
<form id="targetform" name="targetform" method="post" action="rc?command=<%=pageinfo.getPropertyList("pagedata").getProperty("command")%>&<%=pageinfo.getPropertyList("pagedata").getProperty("command")%>=<%=pageinfo.getPropertyList("pagedata").getProperty("page")%>">
<div id="oNewPlate" style="display: none;">
    <table align="center" cellspacing="5" width="364">
        <tr height="50">
            <td colspan="2">
                &nbsp;
            </td>
        </tr>
        <tr>
            <td colspan="2">
                <table>
                <tr>
                    <td class="textForm"><img src="WEB-SHIVA/pagetypes/platetransfer/images/newplate.gif"></td>
                    <td width="90%"><hr></td>
                </tr>
                </table>
            </td>
        </tr>
        <tr height="30">
            <td colspan="2" class="textForm">
                <%=trans.translate("Please select a holder type for the target")%>:
            </td>
        </tr>
        <tr>
            <td colspan="2">&nbsp;</td>
        </tr>
        <tr>
            <td class="textForm">
                <%=trans.translate("Holder type")%>:
            </td>
            <td>
                <input type="text" readonly id="holdertypeid" name="holdertypeid" style="width:220" maxlength="20"
                value=""> 
            </td>
            <td>	
                <a href="/Lookup a holder type"
                onClick="window.open('<%=pageinfo.getPropertyList("pagedata").getPropertyList("lookup").getProperty("holdertype")%>');return false;">
                <!-- lookupfield( 'holdertypeid', 'HolderType', '', 'N', 'updateHolderType' );event.returnValue=false -->
                <img alt="lookup a holder type" border="0" src="WEB-LIFESCI/images/lookup.gif"></a>
            </td>
        </tr>
        <tr>
            <td colspan="2">&nbsp;</td>
        </tr>
        <tr>
            <td style="text-align: right;" colspan="2">
                <input type="button" name="btViewPlate" value="<%=trans.translate("View")%>" onClick="viewPlate(false, '');">
                <span id="oCancel1"><input type="button" disabled value="<%=trans.translate("Cancel")%>"></span>
           </td>
        </tr>
        <tr>
            <td colspan="2"><hr></td>
        </tr>
    </table>
</div>
<div id="oExistingPlate" style="display: none;">
    <table align="center" cellspacing="5" width="364">
        <tr height="50">
            <td colspan="2">
                &nbsp;
            </td>
        </tr>
        <tr>
            <td colspan="2">
                <table>
                <tr>
                    <td class="textForm"><img src="WEB-SHIVA/pagetypes/platetransfer/images/openplate.gif"></td>
                    <td width="90%"><hr></td>
                </tr>
                </table>
            </td>
        </tr>
        <tr height="30">
            <td colspan="2" class="textForm">
                <%=trans.translate("Please select an existing rack for the target")%>:
            </td>
        </tr>
        <tr>
            <td colspan="2">&nbsp;</td>
        </tr>
        <tr>
            <td class="textForm">
                <%=trans.translate("Item ID")%>:
            </td>
            <td>
                <input type="text" id="keyid1" name="keyid1" style="width:220" maxlength="20" value=""> 
                </td>
            		<td>
                <a href="/Looking up a Rack"
                onClick="window.open('<%=pageinfo.getPropertyList("pagedata").getPropertyList("lookup").getProperty("plate")%>');return false;"
                tabindex="0">
                <img alt="Looking up a Project" border="0" src="WEB-CORE/elements/images/lookup.gif"></a>
            </td>
        </tr>
        <tr>
            <td colspan="2">&nbsp;</td>
        </tr>
        <tr>
            <td style="text-align: right;" colspan="2">
                <input type="button" name="btOpenPlate" value="<%=trans.translate("View")%>" onClick="viewPlate(true, targetform.keyid1.value);">
                <span id="oCancel2"><input type="button" disabled value="<%=trans.translate("Cancel")%>"></span>
            </td>
        </tr>
        <tr>
            <td colspan="2"><hr></td>
        </tr>
    </table>
</div>

<div id="oThePlate" style="display: none;">
    <table align="center" cellspacing="0" width="364">
        <tr height="28">
            <td style="text-align: right;">
                <input class="button" <%=sDisabledText%> type="button" name="btNewPlate" value="  <%=trans.translate(" New ")%>  " onClick="newPlate();">
                <input class="button" <%=sDisabledText%> type="button" name="btExistingPlate" value=" <%=trans.translate(" Open ")%> " onClick="existingPlate();">
                <input class="button" <%=sDisabledText%> type="button" name="btSavePlate" value=" <%=trans.translate(" Save ")%> "  onClick="doSavePlate();">
            		<input class="button" <%=sDisabledText%> type="button" name="btUndo" value=" <%=trans.translate(" Undo ")%> "  onClick="doUndo();">
            </td>
        </tr>
        <tr>
            <td style="text-align:right;">
                <%=sPlateLayout%>
            </td>
        </tr>
    </table>
</div>

<input type="hidden" id="findplate" name="findplate" value="no">
</form>

<script language="JavaScript">
    var sTheHoldertype = "<%=holdertypeid%>";
    var sThePlate      = "<%=plateid%>";
    var sDialog        = "<%=defaultdialog%>"

    iTargetRows = <%=iTotalRow%>;
    iTargetCols = <%=iTotalCol%>;

    if ((sTheHoldertype.length > 0 || sThePlate.length > 0)){
        document.all("oThePlate").style.display = "block";
    }
    else {
        if (sDialog == 'Open'){
            document.all("oExistingPlate").style.display = "block";
        }
        else{
            document.all("oNewPlate").style.display = "block";
        }
    }
    window.parent.document.all("targetplateid").value = '<%=sShowPlateID%>';
</script>
<c:forEach items="${pagedata.includes}" var="include">
        <script language="JavaScript" src="<c:out value="${include.url}"/>"></script>
</c:forEach>
</body>
</html>
</sapphire:page>
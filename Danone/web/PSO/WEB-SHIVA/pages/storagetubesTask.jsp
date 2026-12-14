<%@ page import="java.io.OutputStream" %>
<%@ page import="sapphire.accessor.QueryProcessor"%>
<%@ page import="sapphire.accessor.ActionProcessor"%>
<%@ page import="sapphire.util.ActionBlock"%>
<%@ page import="sapphire.util.DataSet"%>
<%@ page import="java.util.HashMap"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c" %>
<sapphire:page layout="/WEB-CORE/layouts/standard/blank.jsp">
	<sapphire:pagecontent name="content">	
<table width="100%">
<tr><td><center><font color=red><b>Save Rack</font></b></center></td></tr>


		<%!
			DataSet getRackInfo(HttpServletRequest request)
			{
				// create Array
				DataSet ds= new DataSet();
				ds.addColumn("s_rackid",DataSet.STRING);
				ds.addColumn("holdertypeid",DataSet.STRING);
				ds.addColumn("_status",DataSet.STRING);
				String[] columnlist = request.getParameter("i_p__columnlist").split("\\|");
				for (int i=0; i<columnlist.length;i++)
				{
					ds.addColumn(columnlist[i],DataSet.STRING);
				}
				// get Informations
				int row =ds.addRow();
				ds.setString(row,"s_rackid",request.getParameter("i_p_s_rackid"));
				ds.setString(row,"holdertypeid",request.getParameter("i_p_holdertypeid"));
				ds.setString(row,"_status",request.getParameter("i_p__status"));
				for (int i=0; i<columnlist.length;i++)
				{
					ds.setString(row,columnlist[i],request.getParameter("i_p_"+columnlist[i]));
				}
				ds.showData();
				return ds;
			}
		DataSet getRackTubeInfo(HttpServletRequest request)
			{
				// create Array
				DataSet ds= new DataSet();
				ds.addColumn("s_racktubeid",DataSet.STRING);
				ds.addColumn("rackid",DataSet.STRING);
	    	ds.addColumn("rowval",DataSet.STRING);
	    	ds.addColumn("colval",DataSet.STRING);
	    	ds.addColumn("metarow",DataSet.STRING);
	    	ds.addColumn("metacol",DataSet.STRING);
	    	ds.addColumn("holderzoneid",DataSet.STRING);
	    	ds.addColumn("usersequence",DataSet.STRING);
				ds.addColumn("_status",DataSet.STRING);
				String[] columnlist = request.getParameter("i_pw__columnlist").split("\\|");
				for (int i=0; i<columnlist.length;i++)
				{
					ds.addColumn(columnlist[i],DataSet.STRING);
				}
				// get Informations
				int rows=Integer.parseInt(request.getParameter("i_pw__rows"));
				for (int r=0;r<rows;r++){
					ds.addRow();
					ds.setString(r,"s_racktubeid",request.getParameter("i_pw_"+r+"_s_racktubeid"));
	    		ds.setString(r,"rackid",request.getParameter("i_pw_"+r+"_rackid"));
	    		ds.setString(r,"rowval",request.getParameter("i_pw_"+r+"_rowval"));
	    		ds.setString(r,"colval",request.getParameter("i_pw_"+r+"_colval"));
	    		ds.setString(r,"metarow",request.getParameter("i_pw_"+r+"_metarow"));
	    		ds.setString(r,"metacol",request.getParameter("i_pw_"+r+"_metacol"));
	    		ds.setString(r,"holderzoneid",request.getParameter("i_pw_"+r+"_holderzoneid"));
	    		ds.setString(r,"usersequence",request.getParameter("i_pw_"+r+"_usersequence"));
	    		ds.setString(r,"_status",request.getParameter("i_pw_"+r+"__status"));
					for (int i=0; i<columnlist.length;i++)
					{
						ds.setString(r,columnlist[i],request.getParameter("i_pw_"+r+"_"+columnlist[i]));
					}
				}
				ds.showData();
				return ds;
			}				
			DataSet getLocInfo(HttpServletRequest request)
			{
				// create Array
				DataSet ds= new DataSet();			
				ds.addColumn("s_loccontentid",DataSet.STRING);
    		ds.addColumn("locsdcid",DataSet.STRING);
    		ds.addColumn("lockeyid1",DataSet.STRING);
    		ds.addColumn("contsdcid",DataSet.STRING);
    		ds.addColumn("contkeyid1",DataSet.STRING);
				ds.addColumn("_status",DataSet.STRING);
				String[] columnlist = request.getParameter("i_l__columnlist").split("\\|");
				//System.out.println("DEBUG "+columnlist.length);
				for (int i=0; i<columnlist.length;i++)
				{
					//System.out.println("DEBUG i ? "+i+":"+columnlist[i]);
					if(columnlist[i].trim().compareTo("")!=0)
					{
						//System.out.println("DEBUG i="+i+":"+columnlist[i].trim().compareTo(""));
					 ds.addColumn(columnlist[i],DataSet.STRING);
					 }
				}
				// get Informations
				int rows=Integer.parseInt(request.getParameter("i_pw__rows"));
				for (int r=0;r<rows;r++){
					int loc_nb=Integer.parseInt(request.getParameter("i_pw_"+r+"_l__nb"));
					
					for (int c=0;c<loc_nb;c++)
					{
						int r1=ds.addRow();
						ds.setString(r1,"s_loccontentid",request.getParameter("i_pw_"+r+"_l_"+c+"_s_loccontentid"));
    				ds.setString(r1,"locsdcid",request.getParameter("i_pw_"+r+"_l_"+c+"_locsdcid"));;
			    	ds.setString(r1,"lockeyid1",request.getParameter("i_pw_"+r+"_l_"+c+"_lockeyid1"));
			    	ds.setString(r1,"contsdcid",request.getParameter("i_pw_"+r+"_l_"+c+"_contsdcid"));
			    	ds.setString(r1,"contkeyid1",request.getParameter("i_pw_"+r+"_l_"+c+"_contkeyid1"));
						ds.setString(r1,"_status",request.getParameter("i_pw_"+r+"_l_"+c+"__status"));
						for (int i=0; i<columnlist.length;i++)
							{
								if(columnlist[i].trim().compareTo("")!=0)
								{
									ds.setString(r1,columnlist[i],request.getParameter("i_pw_"+r+"_l_"+c+"_"+columnlist[i]));
								}
							}
					}
				}
				ds.showData();
				return ds;
			}
			

			
			DataSet getTubeInfo(HttpServletRequest request)
			{
				// create Array
				DataSet ds= new DataSet();			
				ds.addColumn("u_tubeid",DataSet.STRING);
				// get Informations
				if (request.getParameter("edit_source_nb")!=null)
				{
				int rows=Integer.parseInt(request.getParameter("edit_source_nb"));
				for (int r=0;r<rows;r++){

						ds.addRow();
						ds.setString(r,"u_tubeid",request.getParameter("edit_source_"+r+"_id"));
				}
				ds.showData();}
				return ds;
			}
			
			
		%>
		<%
			OutputStream outStream = null;
			outStream = response.getOutputStream();
			String nameserver= application.getInitParameter( "nameserverlist" );
			String connectionid = pageinfo.getConnectionId();
			String currentUser = pageinfo.getProperty("sysuserid");
			ActionProcessor action=new ActionProcessor(nameserver,connectionid);
			QueryProcessor query=new QueryProcessor(nameserver,connectionid);
			System.out.println("Rack");
			DataSet dsPlate= getRackInfo(request);
			System.out.println("Rack Tube");
			DataSet dsPlateWell= getRackTubeInfo(request);
			System.out.println("Loc Content");
			DataSet dsLoc= getLocInfo(request);
			System.out.println("Tube");
			DataSet dsTube= getTubeInfo(request);
			String plateid="";
			try {
				if (dsPlate.getString(0,"_status","").compareTo("N")==0)
				{
					DataSet dslocation= query.getSqlDataSet("select storageunitid,labelpath from storageunit where labelpath='/Paillasse'");
					System.out.println("DEBUG -> INFO :BEGIN  New Rack");
					// New Plate
					System.out.println("DEBUG -> INFO :Create New Rack");
					ActionBlock addRack= new ActionBlock();
					addRack.setAction("addRack","AddSDI","1");
					addRack.setActionProperty("addRack","sdcid","Rack");
					addRack.setActionProperty("addRack","holdertypeid",dsPlate.getString(0,"holdertypeid",""));
					for (int c=3 ;c<dsPlate.getColumnCount();c++)
					{
						addRack.setActionProperty("addRack",dsPlate.getColumnId(c),dsPlate.getString(0,dsPlate.getColumnId(c),""));
					}
					if (dslocation.getRowCount()>0)
					{
						addRack.setActionProperty("addRack","u_location",dslocation.getString(0,"storageunitid",""));
						addRack.setActionProperty("addRack","u_labelpath",dslocation.getString(0,"labelpath",""));
					}
					action.processActionBlock(addRack);
					System.out.println("DEBUG -> INFO : Rack created");
					plateid=addRack.getActionProperty("addRack","newkeyid1");
					System.out.println("Plate ID :"+plateid);
					//Well
					System.out.println("DEBUG -> INFO :Create Rack Tubes  ");
					System.out.println("Add "+dsPlateWell.getRowCount()+" tubes for rack :"+plateid);
					ActionBlock addRackTube=new ActionBlock();
					for (int w=0;w<dsPlateWell.getRowCount();w++)
					{
						addRackTube.setAction("addRackTube"+w,"AddSDI","1");
						addRackTube.setActionProperty("addRackTube"+w,"sdcid","RackTube");
						//addRackTube.setActionProperty("addRackTube"+w,"keyid1",dsPlateWell.getColumnValues("s_ractubeid",";").replaceAll("New",plateid));
						addRackTube.setActionProperty("addRackTube"+w,"rackid",plateid);
						addRackTube.setActionProperty("addRackTube"+w,"rowval",dsPlateWell.getValue(w,"rowval",""));
						addRackTube.setActionProperty("addRackTube"+w,"colval",dsPlateWell.getValue(w,"colval",""));
						addRackTube.setActionProperty("addRackTube"+w,"metarow",dsPlateWell.getValue(w,"metarow",""));
						addRackTube.setActionProperty("addRackTube"+w,"metacol",dsPlateWell.getValue(w,"metacol",""));
						addRackTube.setActionProperty("addRackTube"+w,"holderzoneid",dsPlateWell.getValue(w,"holderzoneid",""));
						addRackTube.setActionProperty("addRackTube"+w,"usersequence",dsPlateWell.getValue(w,"usersequence",""));
						//addRackTube.setActionProperty("addRackTube"+w,"copies",String.valueOf(dsPlateWell.getRowCount()));
						for (int c=9 ;c<dsPlateWell.getColumnCount();c++)
						{
							addRackTube.setActionProperty("addRackTube"+w,dsPlateWell.getColumnId(c),dsPlateWell.getValue(w,dsPlateWell.getColumnId(c),""));
						}
						
					}
					action.processActionBlock(addRackTube);
					System.out.println("DEBUG -> INFO : Rack Tubes Created");
					System.out.println("DEBUG -> INFO : Create Correspondance Table Rack Tube  ");
					HashMap rackTubeID= new HashMap();
					for (int w=0;w<dsPlateWell.getRowCount();w++)
					{
						rackTubeID.put(dsPlateWell.getValue(w,"s_racktubeid",""),addRackTube.getActionProperty("addRackTube"+w,"newkeyid1"));
					}
					System.out.println("DEBUG -> INFO : Correpondance Table created");
					System.out.println("DEBUG -> INFO : Modify Sample");
					System.out.println("Modify  "+dsLoc.getRowCount()+" samples");
					if (dsLoc.getRowCount()>0)
					{
						ActionBlock editSample=new ActionBlock();
						for (int l=0;l<dsLoc.getRowCount();l++)
						{
							editSample.setAction("editSample"+l,"EditSDI","1");
							editSample.setActionProperty("editSample"+l,"sdcid","Sample");
							editSample.setActionProperty("editSample"+l,"keyid1",dsLoc.getValue(l,"contkeyid1",""));
							editSample.setActionProperty("editSample"+l,"u_holdersdc",dsLoc.getValue(l,"locsdcid",""));
							editSample.setActionProperty("editSample"+l,"u_holderkeyid1",(String)rackTubeID.get(dsLoc.getValue(l,"lockeyid1","")));
							editSample.setActionProperty("editSample"+l,"u_mainholdersdc","Rack");
							editSample.setActionProperty("editSample"+l,"u_mainholderkeyid1",plateid);
					
						}
						action.processActionBlock(editSample);
					}
					System.out.println("DEBUG -> INFO : Samples Modified");
					System.out.println("Add "+dsLoc.getRowCount()+" contents  :"+plateid);
					System.out.println("DEBUG -> INFO : Create Loc Content ");
					if (dsLoc.getRowCount()>0)
					{
						ActionBlock addRackTubeLoc=new ActionBlock();
						for (int l=0;l<dsLoc.getRowCount();l++)
						{
							addRackTubeLoc.setAction("addRackTubeLoc"+l,"AddSDI","1");
							addRackTubeLoc.setActionProperty("addRackTubeLoc"+l,"sdcid","LocContent");
							addRackTubeLoc.setActionProperty("addRackTubeLoc"+l,"locsdcid",dsLoc.getValue(l,"locsdcid",""));
							addRackTubeLoc.setActionProperty("addRackTubeLoc"+l,"lockeyid1",(String)rackTubeID.get(dsLoc.getValue(l,"lockeyid1","")));
							addRackTubeLoc.setActionProperty("addRackTubeLoc"+l,"contsdcid",dsLoc.getValue(l,"contsdcid",""));
							addRackTubeLoc.setActionProperty("addRackTubeLoc"+l,"contkeyid1",dsLoc.getValue(l,"contkeyid1",""));
							//addRackTubeLoc.setActionProperty("addRackTubeLoc"+l,"copies",String.valueOf(dsLoc.getRowCount()));
							for (int c=6 ;c<dsLoc.getColumnCount();c++)
							{
									
								addRackTubeLoc.setActionProperty("addRackTubeLoc"+l,dsLoc.getColumnId(c),dsLoc.getValue(l,dsLoc.getColumnId(c),""));
							}
						}
						action.processActionBlock(addRackTubeLoc);
					}
					System.out.println("DEBUG -> INFO : Loc content created");
				}
					else
				{
					
					//edit plate
					System.out.println("DEBUG -> INFO : Modify Rack");
					plateid=dsPlate.getString(0,"s_rackid","");
					if (dsPlate.getString(0,"_status","").compareTo("E")==0)
					{
						
						ActionBlock editRack= new ActionBlock();
						editRack.setAction("editRack","EditSDI","1");
						editRack.setActionProperty("editRack","sdcid","Rack");
						editRack.setActionProperty("editRack","keyid1",dsPlate.getString(0,"s_rackid",""));
						editRack.setActionProperty("editRack","holdertypeid",dsPlate.getString(0,"holdertypeid",""));
						for (int c=3 ;c<dsPlate.getColumnCount();c++)
						{
							editRack.setActionProperty("editRack",dsPlate.getColumnId(c),dsPlate.getString(0,dsPlate.getColumnId(c),""));
						}
						action.processActionBlock(editRack);
						System.out.println("DEBUG -> INFO : Rack modified");
						System.out.println("Edit Rack ID:"+plateid);
					}
					//copy   dsPlateWell only columnid
					System.out.println("DEBUG -> INFO : Create DataSet Rack Tubes Modify ");
					DataSet dsPlateWellE=new DataSet();
					for (int c=0 ;c<dsPlateWell.getColumnCount();c++)
					{
						dsPlateWellE.addColumn(dsPlateWell.getColumnId(c),DataSet.STRING);
					}
					for(int r=0;r<dsPlateWell.getRowCount();r++)
					{
						if (dsPlateWell.getString(r,"_status","").compareTo("E")==0)
						{
							int r2=dsPlateWellE.addRow();
							for (int c=0 ;c<dsPlateWell.getColumnCount();c++)
							{
								dsPlateWellE.setString(r2,dsPlateWell.getColumnId(c),dsPlateWell.getValue(r,dsPlateWell.getColumnId(c),""));
							}
							
						}
					}
					System.out.println("DEBUG -> INFO : DataSet Rack Tubes Modified");
					if (dsPlateWellE.getRowCount()>0)
					{
							//Well
						System.out.println("Update tubes for rack :"+plateid);
						System.out.println("DEBUG -> INFO : Update tubes rack");
						ActionBlock editRackWell=new ActionBlock();
						editRackWell.setAction("editRackWell","EditSDI","1");
						editRackWell.setActionProperty("editRackWell","sdcid","RackTube");
						editRackWell.setActionProperty("editRackWell","keyid1",dsPlateWellE.getColumnValues("s_racktubeid",";"));
						editRackWell.setActionProperty("editRackWell","rackid",dsPlateWellE.getColumnValues("rackid",";"));
						editRackWell.setActionProperty("editRackWell","rowval",dsPlateWellE.getColumnValues("rowval",";"));
						editRackWell.setActionProperty("editRackWell","colval",dsPlateWellE.getColumnValues("colval",";"));
						editRackWell.setActionProperty("editRackWell","metarow",dsPlateWellE.getColumnValues("metarow",";"));
						editRackWell.setActionProperty("editRackWell","holderzoneid",dsPlateWellE.getColumnValues("holderzoneid",";"));
						editRackWell.setActionProperty("editRackWell","usersequence",dsPlateWellE.getColumnValues("usersequence",";"));
						//editRackWell.setActionProperty("editRackWell","copies",String.valueOf(dsPlateWellE.getRowCount()));
						for (int c=9 ;c<dsPlateWellE.getColumnCount();c++)
						{
							editRackWell.setActionProperty("editRackWell",dsPlateWellE.getColumnId(c),dsPlateWellE.getColumnValues(dsPlateWellE.getColumnId(c),";"));
						}
						action.processActionBlock(editRackWell);
						System.out.println("DEBUG -> INFO :Tubes Rack updated");
					}
					System.out.println("DEBUG -> INFO : Copy Column DSLOC");
					//2 copy   dsLoc only columnid
					DataSet dsLocA=new DataSet();
					for (int c=0 ;c<dsLoc.getColumnCount();c++)
					{
						dsLocA.addColumn(dsLoc.getColumnId(c),DataSet.STRING);
					}
					System.out.println("DEBUG -> INFO : Columns DSLOC copied");
					DataSet dsLocE=new DataSet();
					System.out.println("DEBUG -> INFO : Copy Column DSLOC");
					for (int c=0 ;c<dsLoc.getColumnCount();c++)
					{
						dsLocE.addColumn(dsLoc.getColumnId(c),DataSet.STRING);
					}
					System.out.println("DEBUG -> INFO : Columns DSLOC copied");
					System.out.println("DEBUG -> INFO : Group New Update");
					for(int r=0;r<dsLoc.getRowCount();r++)
					{
						// New LocContent
						if (dsLoc.getString(r,"_status","").compareTo("N")==0)
						{
							int r2=dsLocA.addRow();
							for (int c=0 ;c<dsLoc.getColumnCount();c++)
							{
								dsLocA.setString(r2,dsLoc.getColumnId(c),dsLoc.getValue(r,dsLoc.getColumnId(c),""));
							}
						}	
						// Edit LocContent				
						if (dsLoc.getString(r,"_status","").compareTo("E")==0)
						{
							int r2=dsLocE.addRow();
							for (int c=0 ;c<dsLoc.getColumnCount();c++)
							{
								dsLocE.setString(r2,dsLoc.getColumnId(c),dsLoc.getValue(r,dsLoc.getColumnId(c),""));
							}
						}
					}
					System.out.println("DEBUG -> INFO : New Update grouped");
					System.out.println("Modify  "+dsLocA.getRowCount()+" Samples");
					System.out.println("DEBUG -> INFO : Modify Samples");
					if (dsLocA.getRowCount()>0)
					{
						ActionBlock editSample=new ActionBlock();
						for (int l=0;l<dsLocA.getRowCount();l++)
						{
						
							editSample.setAction("editSample"+l,"EditSDI","1");
							editSample.setActionProperty("editSample"+l,"sdcid","Sample");
							editSample.setActionProperty("editSample"+l,"keyid1",dsLocA.getValue(l,"contkeyid1",""));
							editSample.setActionProperty("editSample"+l,"u_holdersdc",dsLocA.getValue(l,"locsdcid",""));
							editSample.setActionProperty("editSample"+l,"u_holderkeyid1",dsLocA.getValue(l,"lockeyid1",""));
							editSample.setActionProperty("editSample"+l,"u_mainholdersdc","Rack");
							editSample.setActionProperty("editSample"+l,"u_mainholderkeyid1",plateid);
					
						}
						action.processActionBlock(editSample);
					}
					System.out.println("DEBUG -> INFO : Samples modified");
					// Add Loc Content
					System.out.println("DEBUG -> INFO : Add Loc Content");
					if (dsLocA.getRowCount()>0)
					{
						System.out.println("Add  Content  :"+plateid);
						ActionBlock addRackTubeLoc1=new ActionBlock();
						addRackTubeLoc1.setAction("addRackTubeLoc1","AddSDI","1");
						addRackTubeLoc1.setActionProperty("addRackTubeLoc1","sdcid","LocContent");
						addRackTubeLoc1.setActionProperty("addRackTubeLoc1","locsdcid",dsLocA.getColumnValues("locsdcid",";"));
						addRackTubeLoc1.setActionProperty("addRackTubeLoc1","lockeyid1",dsLocA.getColumnValues("lockeyid1",";"));
						addRackTubeLoc1.setActionProperty("addRackTubeLoc1","contsdcid",dsLocA.getColumnValues("contsdcid",";"));
						addRackTubeLoc1.setActionProperty("addRackTubeLoc1","contkeyid1",dsLocA.getColumnValues("contkeyid1",";"));
						addRackTubeLoc1.setActionProperty("addRackTubeLoc1","copies",String.valueOf(dsLocA.getRowCount()));
						for (int c=6 ;c<dsLocA.getColumnCount();c++)
						{
							addRackTubeLoc1.setActionProperty("addRackTubeLoc1",dsLocA.getColumnId(c),dsLocA.getColumnValues(dsLocA.getColumnId(c),";"));
						}
						action.processActionBlock(addRackTubeLoc1);
					}
					System.out.println("DEBUG -> INFO : Loc content added");
					// Edit Loc Content
					System.out.println("DEBUG -> INFO : Modify Loc Content");
					if (dsLocE.getRowCount()>0)
					{
						System.out.println("Edit  Content  :"+plateid);
						ActionBlock editRackWellLoc=new ActionBlock();
						editRackWellLoc.setAction("editRackWellLoc","EditSDI","1");
						editRackWellLoc.setActionProperty("editRackWellLoc","sdcid","LocContent");
						editRackWellLoc.setActionProperty("editRackWellLoc","keyid1",dsLocE.getColumnValues("s_loccontentid",";"));
						editRackWellLoc.setActionProperty("editRackWellLoc","locsdcid",dsLocE.getColumnValues("locsdcid",";"));
						editRackWellLoc.setActionProperty("editRackWellLoc","lockeyid1",dsLocE.getColumnValues("lockeyid1",";"));
						editRackWellLoc.setActionProperty("editRackWellLoc","contsdcid",dsLocE.getColumnValues("contsdcid",";"));
						editRackWellLoc.setActionProperty("editRackWellLoc","contkeyid1",dsLocE.getColumnValues("contkeyid1",";"));
						editRackWellLoc.setActionProperty("editRackWellLoc","copies",String.valueOf(dsLocE.getRowCount()));
						for (int c=6 ;c<dsLocE.getColumnCount();c++)
						{
							editRackWellLoc.setActionProperty("editRackWellLoc",dsLocE.getColumnId(c),dsLocE.getColumnValues(dsLocE.getColumnId(c),";"));
						}
						action.processActionBlock(editRackWellLoc);
					}
					System.out.println("DEBUG -> INFO :  Loc Content modified");
				}
				
				//save tube
				
				if (dsTube.getRowCount()>0)
				{
					System.out.println("DEBUG -> INFO : Modify old Tubes");
					//DataSet dslocation= query.getSqlDataSet("select storageunitid,labelpath from storageunit where storageunitlabel='Garbage'");
					ActionBlock editTube = new ActionBlock();
					for (int t=0;t<dsTube.getRowCount();t++)
					{
						editTube.setAction("editTube"+t,"EditSDI","1");
						editTube.setActionProperty("editTube"+t,"sdcid","RackTube");
						editTube.setActionProperty("editTube"+t,"keyid1",dsTube.getValue(t,"u_tubeid",""));
						//editTube.setActionProperty("editTube"+t,"volume",dsTube.getValue(t,"totalcontent",""));
						editTube.setActionProperty("editTube"+t,"u_storageid","(null)");
						editTube.setActionProperty("editTube"+t,"u_status","Deleted");
						editTube.setActionProperty("editTube"+t,"auditreason","Storage Tubes Transfer");
					}
					action.processActionBlock(editTube);
				}	
				System.out.println("DEBUG -> INFO : old Tubes modified");	
				outStream.write(new String("<root>").getBytes());
				outStream.write(new String("<result>").getBytes());
				outStream.write(new String("OK").getBytes());
				outStream.write(new String("</result>\n").getBytes());
				outStream.write(new String("<rackid>").getBytes());
				outStream.write(plateid.getBytes());
				outStream.write(new String("</rackid>\n").getBytes());
				outStream.write(new String("</root>").getBytes());
			} 
			catch (Exception e)
			{
				outStream.write(new String("<root>").getBytes());
				outStream.write(new String("<result>").getBytes());
				outStream.write(new String("ERROR").getBytes());
				outStream.write(new String("</result>\n").getBytes());
				outStream.write(new String("<error>").getBytes());
				outStream.write(new String("\t<message>").getBytes());
				outStream.write(new String("\t\t"+e.getMessage()).getBytes());
				outStream.write(new String("\t</message>\n").getBytes());
				outStream.write(new String("\t<cause>").getBytes());
				outStream.write(new String("\t\t"+e.getCause().toString()).getBytes());
				outStream.write(new String("\t</cause>\n").getBytes());
				outStream.write(new String("</error>\n").getBytes());
				outStream.write(new String("</root>").getBytes());
				
			}
			outStream.flush();
			outStream.close();
			
		%>
</table>	
	
	
	</sapphire:pagecontent>
</sapphire:page>
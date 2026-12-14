<%@ page import="java.io.OutputStream" %>
<%@ page import="sapphire.accessor.QueryProcessor"%>
<%@ page import="sapphire.accessor.ActionProcessor"%>
<%@ page import="sapphire.accessor.SequenceProcessor"%>
<%@ page import="sapphire.util.ActionBlock"%>
<%@ page import="sapphire.util.DataSet"%>
<%@ page import="java.util.HashMap"%>
<%@ page import="java.text.DecimalFormat"%>
<%@ page import="java.text.SimpleDateFormat"%>
<%@ taglib uri="/WEB-INF/tlds/sapphire.tld" prefix="sapphire" %>
<%@ taglib uri="/WEB-INF/tlds/c.tld" prefix="c"%>
<sapphire:page layout="/WEB-CORE/layouts/standard/blank.jsp">
	<sapphire:pagecontent name="content">	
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
				for (int i=0; i<columnlist.length;i++)
				{
					ds.addColumn(columnlist[i],DataSet.STRING);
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
								ds.setString(r1,columnlist[i],request.getParameter("i_pw_"+r+"_l_"+c+"_"+columnlist[i]));
							}
					}
				}
				ds.showData();
				return ds;
			}
			
			DataSet getSourceInfo(HttpServletRequest request)
			{
				// create Array
				DataSet ds= new DataSet();			
				ds.addColumn("sourceid",DataSet.STRING);
    		ds.addColumn("sourcelockeyid1",DataSet.STRING);
    		ds.addColumn("entitysdc",DataSet.STRING);
    		ds.addColumn("entitykeyid1",DataSet.STRING);
				//ds.addColumn("vol",DataSet.STRING);
				// get Informations
				if (request.getParameter("edit_source_nb")!=null)
				{
				int rows=Integer.parseInt(request.getParameter("edit_source_nb"));
				for (int r=0;r<rows;r++){

						ds.addRow();
						ds.setString(r,"sourceid",request.getParameter("edit_source_"+r+"_id"));		
    				ds.setString(r,"sourcelockeyid1",request.getParameter("edit_source_"+r+"_loc"));
    				ds.setString(r,"entitysdc",request.getParameter("edit_source_"+r+"_sdc"));
    				ds.setString(r,"entitykeyid1",request.getParameter("edit_source_"+r+"_keyid1"));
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
			SequenceProcessor seq=new SequenceProcessor(nameserver,connectionid);
			System.out.println("Rack");
			DataSet dsRack= getRackInfo(request);
			System.out.println("Rack Tube");
			DataSet dsRackTube= getRackTubeInfo(request);
			System.out.println("Loc Content");
			DataSet dsLoc= getLocInfo(request);
			System.out.println("Source");
			DataSet dsSource= getSourceInfo(request);
			String rackid="";
			HashMap racktubeList=new HashMap();
			String sampleids="";
			String oldsamples="";
			try {
				if (dsRack.getString(0,"_status","").compareTo("N")==0)
				{
					System.out.println("CUSTOM_INFO :"+"New Rack");
					DataSet dslocation= query.getSqlDataSet("select storageunitid,labelpath from storageunit where storageunitlabel='Paillasse'");
					dslocation.showData();
					// New Plate
					ActionBlock addRack= new ActionBlock();
					addRack.setAction("addRack","AddSDI","1");
					addRack.setActionProperty("addRack","sdcid","Rack");
					addRack.setActionProperty("addRack","holdertypeid",dsRack.getString(0,"holdertypeid",""));
					for (int c=3 ;c<dsRack.getColumnCount();c++)
					{
						addRack.setActionProperty("addRack",dsRack.getColumnId(c),dsRack.getString(0,dsRack.getColumnId(c),""));
					}
					if (dslocation.getRowCount()>0)
					{
						addRack.setActionProperty("addRack","u_location",dslocation.getString(0,"storageunitid",""));
						addRack.setActionProperty("addRack","u_labelpath",dslocation.getString(0,"labelpath",""));
					}
					action.processActionBlock(addRack);
					rackid=addRack.getActionProperty("addRack","newkeyid1");
					System.out.println("CUSTOM_INFO :Rack ID"+rackid);
					//Well
					
					System.out.println("CUSTOM_INFO :Plate Well Creation ");
					ActionBlock addRackTube=new ActionBlock();
					for (int rt=0;rt<dsRackTube.getRowCount();rt++)
					{
						addRackTube.setAction("addRackTube"+rt,"AddSDI","1");
						addRackTube.setActionProperty("addRackTube"+rt,"sdcid","RackTube");
						//addRackTube.setActionProperty("addRackTube"+rt,"keyid1",dsRackTube.getString(rt,"s_platewellid","").replaceAll("New",plateid));
						addRackTube.setActionProperty("addRackTube"+rt,"rackid",rackid);
						addRackTube.setActionProperty("addRackTube"+rt,"rowval",dsRackTube.getString(rt,"rowval",""));
						addRackTube.setActionProperty("addRackTube"+rt,"colval",dsRackTube.getString(rt,"colval",""));
						addRackTube.setActionProperty("addRackTube"+rt,"metarow",dsRackTube.getString(rt,"metarow",""));
						addRackTube.setActionProperty("addRackTube"+rt,"metacol",dsRackTube.getString(rt,"metacol",""));
						addRackTube.setActionProperty("addRackTube"+rt,"holderzoneid",dsRackTube.getString(rt,"holderzoneid",""));
						addRackTube.setActionProperty("addRackTube"+rt,"usersequence",dsRackTube.getString(rt,"usersequence",""));
						//addRackTube.setActionProperty("addRackTube","copies",String.valueOf(dsRackTube.getRowCount()));
						for (int c=9 ;c<dsRackTube.getColumnCount();c++)
						{
						addRackTube.setActionProperty("addRackTube"+rt,dsRackTube.getColumnId(c),dsRackTube.getString(rt,dsRackTube.getColumnId(c),""));
						}
					}
					action.processActionBlock(addRackTube);
					System.out.println("CUSTOM_INFO :Rack Tube Created ");
					System.out.println("CUSTOM_INFO :Rack Tube Correspondance");
					for (int rt=0;rt<dsRackTube.getRowCount();rt++)
					{
						racktubeList.put(dsRackTube.getValue(rt,"s_racktubeid",""),addRackTube.getActionProperty("addRackTube"+rt,"newkeyid1"));
						
					}
					System.out.println("CUSTOM_INFO :Rack Tube Correspondance Finished");
				}
					else
				{
					
					//edit rack
					rackid=dsRack.getString(0,"s_rackid","");
					if (dsRack.getString(0,"_status","").compareTo("E")==0)
					{
						System.out.println("CUSTOM_INFO :Modify Rack "+dsRack.getString(0,"s_rackid",""));
						ActionBlock editRack= new ActionBlock();
						editRack.setAction("editRack","EditSDI","1");
						editRack.setActionProperty("editRack","sdcid","Rack");
						editRack.setActionProperty("editRack","keyid1",dsRack.getString(0,"s_rackid",""));
						editRack.setActionProperty("editRack","holdertypeid",dsRack.getString(0,"holdertypeid",""));
						for (int c=3 ;c<dsRack.getColumnCount();c++)
						{
							editRack.setActionProperty("editRack",dsRack.getColumnId(c),dsRack.getString(0,dsRack.getColumnId(c),""));
						}
						action.processActionBlock(editRack);
						System.out.println("CUSTOM_INFO :Rack "+dsRack.getString(0,"s_rackid","")+" is modified");
					}
					//copy   dsRackTube only columnid
					System.out.println("CUSTOM_INFO :Create DataSet dsRackTubeE");
					DataSet dsRackTubeE=new DataSet();
					for (int c=0 ;c<dsRackTube.getColumnCount();c++)
					{
						dsRackTubeE.addColumn(dsRackTube.getColumnId(c),DataSet.STRING);
					}
					System.out.println("CUSTOM_INFO :DataSet dsRackTubeE Created");
					System.out.println("CUSTOM_INFO :Find Plate Well Modified");
					for(int r=0;r<dsRackTube.getRowCount();r++)
					{
						if (dsRackTube.getString(r,"_status","").compareTo("E")==0)
						{
							int r2=dsRackTubeE.addRow();
							for (int c=0 ;c<dsRackTube.getColumnCount();c++)
							{
								dsRackTubeE.setString(r2,dsRackTube.getColumnId(c),dsRackTube.getValue(r,dsRackTube.getColumnId(c),""));
							}
							
						}
					}
					System.out.println("CUSTOM_INFO :NB Rack Tube Modified : "+dsRackTubeE.getRowCount());
					if (dsRackTubeE.getRowCount()>0)
					{
							//Well
						System.out.println("CUSTOM_INFO :Update Tube for rack : "+rackid);
						ActionBlock editRackTube=new ActionBlock();
						editRackTube.setAction("editRackTube","EditSDI","1");
						editRackTube.setActionProperty("editRackTube","sdcid","RackTube");
						editRackTube.setActionProperty("editRackTube","keyid1",dsRackTubeE.getColumnValues("s_racktubeid",";"));
						editRackTube.setActionProperty("editRackTube","plateid",dsRackTubeE.getColumnValues("rackid",";"));
						editRackTube.setActionProperty("editRackTube","rowval",dsRackTubeE.getColumnValues("rowval",";"));
						editRackTube.setActionProperty("editRackTube","colval",dsRackTubeE.getColumnValues("colval",";"));
						editRackTube.setActionProperty("editRackTube","metarow",dsRackTubeE.getColumnValues("metarow",";"));
						editRackTube.setActionProperty("editRackTube","holderzoneid",dsRackTubeE.getColumnValues("holderzoneid",";"));
						editRackTube.setActionProperty("editRackTube","usersequence",dsRackTubeE.getColumnValues("usersequence",";"));
						editRackTube.setActionProperty("editRackTube","copies",String.valueOf(dsRackTubeE.getRowCount()));
						for (int c=9 ;c<dsRackTubeE.getColumnCount();c++)
						{
							editRackTube.setActionProperty("editRackTube",dsRackTubeE.getColumnId(c),dsRackTubeE.getColumnValues(dsRackTubeE.getColumnId(c),";"));
						}
						action.processActionBlock(editRackTube);
						System.out.println("CUSTOM_INFO : Tube for plate : "+rackid +" Updated");
					}
				}
					System.out.println("CUSTOM_INFO :Samples Creation ");
					HashMap samples=new HashMap();
					if (dsSource.getRowCount()>0)
					{
						ActionBlock addSample=new ActionBlock();
						System.out.println("CUSTOM_INFO :Add Sample ");
						String seqStr="";
						DecimalFormat decfmt=new DecimalFormat("00000");
						SimpleDateFormat dateFmt= new SimpleDateFormat("yyMMdd");
						for (int s=0;s<dsSource.getRowCount();s++)
						{
						addSample.setAction("addSample"+s,"AddSDI","1");
						addSample.setActionProperty("addSample"+s,"sdcid","Sample");
						String[] splID=dsSource.getValue(s,"sourceid","").split("-");
						seqStr=splID[0]+"-P-"+dateFmt.format(new java.util.Date());
						int seqCompt= seq.getSequence("Sample",seqStr,1,1 );
						String sampleid=seqStr+"-"+decfmt.format(seqCompt);
						addSample.setActionProperty("addSample"+s,"templateid",dsSource.getValue(s,"sourceid",""));
						addSample.setActionProperty("addSample"+s,"basedonsampleid",dsSource.getValue(s,"sourceid",""));
						addSample.setActionProperty("addSample"+s,"keyid1",sampleid);
						addSample.setActionProperty("addSample"+s,"u_type","P");
						addSample.setActionProperty("addSample"+s,"u_entitysdc",dsSource.getString(s,"entitysdc",""));
						addSample.setActionProperty("addSample"+s,"u_entitykeyid1",dsSource.getString(s,"entitykeyid1",""));
						addSample.setActionProperty("addSample"+s,"u_holdersdc","RackTube");
						if (dsRack.getString(0,"_status","").compareTo("N")==0)
						{
							addSample.setActionProperty("addSample"+s,"u_holderkeyid1",(String)racktubeList.get(dsSource.getString(s,"sourcelockeyid1","")));
						}
						else
						{
							addSample.setActionProperty("addSample"+s,"u_holderkeyid1",dsSource.getString(s,"sourcelockeyid1",""));
						}
						addSample.setActionProperty("addSample"+s,"u_mainholdersdc","Rack");
						addSample.setActionProperty("addSample"+s,"u_mainholderkeyid1",rackid);
						addSample.setActionProperty("addSample"+s,"samplestatus","Available");
						addSample.setActionProperty("addSample"+s,"Excludedataset","Y");
						addSample.setActionProperty("addSample"+s,"Excludedataitem","Y");
						addSample.setActionProperty("addSample"+s,"Excludedataspec","Y");
						addSample.setActionProperty("addSample"+s,"Excludedataapproval","Y");
						addSample.setActionProperty("addSample"+s,"Excludedatalimit","Y");
						addSample.setActionProperty("addSample"+s,"Excludespec","Y");
						addSample.setActionProperty("addSample"+s,"Excludespecrule","Y");
						addSample.setActionProperty("addSample"+s,"Excludeworkitem","Y");
						addSample.setActionProperty("addSample"+s,"Excludeworkitemitem","Y");
						addSample.setActionProperty("addSample"+s,"Excludeworkflow","Y");
						addSample.setActionProperty("addSample"+s,"Excludeaddress","Y");
						addSample.setActionProperty("addSample"+s,"Excludecoc","Y");
						addSample.setActionProperty("addSample"+s,"Excludepricelist","Y");
						addSample.setActionProperty("addSample"+s,"Excludecategory","Y");
						addSample.setActionProperty("addSample"+s,"Excludepricelistitem","Y");
						addSample.setActionProperty("addSample"+s,"Excludechargelistitem","Y");
						addSample.setActionProperty("addSample"+s,"Excludeworkgroupitem","Y");
						addSample.setActionProperty("addSample"+s,"Excludeworkgroupparamlist","Y");
						addSample.setActionProperty("addSample"+s,"overrideautokey", "Y");
						samples.put(dsSource.getValue(s,"sourceid","")+"|"+dsSource.getValue(s,"sourcelockeyid1",""),sampleid);
						sampleids+=";"+sampleid;
						oldsamples+=";"+dsSource.getValue(s,"sourceid","");
						}
						//addSample.setActionProperty("addSample","copies",String.valueOf(dsSource.getRowCount()));

						action.processActionBlock(addSample);
					}
					System.out.println("CUSTOM_INFO :Sample Created ");
					System.out.println("CUSTOM_INFO :Create DataSet dsLocA");
					//2 copy   dsLoc only columnid
					DataSet dsLocA=new DataSet();
					for (int c=0 ;c<dsLoc.getColumnCount();c++)
					{
						dsLocA.addColumn(dsLoc.getColumnId(c),DataSet.STRING);
					}
					System.out.println("CUSTOM_INFO :DataSet dsLocA Created");
					System.out.println("CUSTOM_INFO :Create DataSet dsLocE");
					DataSet dsLocE=new DataSet();
					for (int c=0 ;c<dsLoc.getColumnCount();c++)
					{
						dsLocE.addColumn(dsLoc.getColumnId(c),DataSet.STRING);
					}
					System.out.println("CUSTOM_INFO :DataSet dsLocE Created");
					
					System.out.println("CUSTOM_INFO :Find Content created or modified");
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
					
					
					// Add Loc Content
					if (dsLocA.getRowCount()>0)
					{
						System.out.println("CUSTOM_INFO :Add Content :"+rackid);
						ActionBlock addRackTubeLoc1=new ActionBlock();
						for (int l=0;l<dsLocA.getRowCount();l++)
						{
							addRackTubeLoc1.setAction("addRackTubeLoc1"+l,"AddSDI","1");
							addRackTubeLoc1.setActionProperty("addRackTubeLoc1"+l,"sdcid","LocContent");
							addRackTubeLoc1.setActionProperty("addRackTubeLoc1"+l,"locsdcid",dsLocA.getString(l,"locsdcid",""));
							if (dsRack.getString(0,"_status","").compareTo("N")==0)
							{
								addRackTubeLoc1.setActionProperty("addRackTubeLoc1"+l,"lockeyid1",(String)racktubeList.get(dsLocA.getString(l,"lockeyid1","")));
							}
							else
							{
								addRackTubeLoc1.setActionProperty("addRackTubeLoc1"+l,"lockeyid1",dsLocA.getString(l,"lockeyid1",""));
							}
							addRackTubeLoc1.setActionProperty("addRackTubeLoc1"+l,"contsdcid",dsLocA.getString(l,"contsdcid",""));
							addRackTubeLoc1.setActionProperty("addRackTubeLoc1"+l,"contkeyid1",dsLocA.getString(l,"contkeyid1",""));
							//addPlateWellLoc1.setActionProperty("addPlateWellLoc1"+l,"copies",String.valueOf(dsLocA.getRowCount()));
							for (int c=6 ;c<dsLocA.getColumnCount();c++)
							{
								addRackTubeLoc1.setActionProperty("addRackTubeLoc1"+l,dsLocA.getColumnId(c),dsLocA.getString(l,dsLocA.getColumnId(c),""));
							}
							addRackTubeLoc1.setActionProperty("addRackTubeLoc1"+l,"u_sampleid",(String)samples.get(dsLocA.getString(l,"u_sampleid","")+"|"+dsLocA.getString(l,"lockeyid1","")));
							
						}
						action.processActionBlock(addRackTubeLoc1);
						
						System.out.println("CUSTOM_INFO :Content :"+rackid +" added");
					}
					// Edit Loc Content
					if (dsLocE.getRowCount()>0)
					{
						
						System.out.println("CUSTOM_INFO :Edit Content :"+rackid);
						ActionBlock editRackTubeLoc=new ActionBlock();
						for (int l=0;l<dsLocA.getRowCount();l++)
						{
							editRackTubeLoc.setAction("editRackTubeLoc","EditSDI","1");
							editRackTubeLoc.setActionProperty("editRackTubeLoc"+l,"sdcid","LocContent");
							editRackTubeLoc.setActionProperty("editRackTubeLoc"+l,"keyid1",dsLocE.getString(l,"s_loccontentid",""));
							editRackTubeLoc.setActionProperty("editRackTubeLoc"+l,"locsdcid",dsLocE.getString(l,"locsdcid",""));
							editRackTubeLoc.setActionProperty("addRackTubeLoc1"+l,"lockeyid1",dsLocE.getString(l,"lockeyid1",""));
							editRackTubeLoc.setActionProperty("editRackTubeLoc"+l,"contsdcid",dsLocE.getString(l,"contsdcid",""));
							editRackTubeLoc.setActionProperty("editRackTubeLoc"+l,"contkeyid1",dsLocE.getString(l,"contkeyid1",""));
							//editRackTubeLoc.setActionProperty("editRackTubeLoc"+l,"copies",String.valueOf(dsLocE.getRowCount()));
							for (int c=6 ;c<dsLocE.getColumnCount();c++)
							{
								editRackTubeLoc.setActionProperty("editRackTubeLoc"+l,dsLocE.getColumnId(c),dsLocE.getColumnValues(dsLocE.getColumnId(c),";"));
							}
						editRackTubeLoc.setActionProperty("editRackTubeLoc"+l,"u_sampleid",(String)samples.get(dsLocE.getString(l,"u_sampleid","")+"|"+dsLocE.getString(l,"lockeyid1","")));
						}
						action.processActionBlock(editRackTubeLoc);
						System.out.println("CUSTOM_INFO :Content :"+rackid +" edited");
					}	
					if (sampleids.length()>0)
					{
						sampleids=sampleids.substring(1);
					}
					if (oldsamples.length()>0)
					{
						oldsamples=oldsamples.substring(1);
					}
					outStream.write(new String("<root>").getBytes());
					outStream.write(new String("<result>").getBytes());
					outStream.write(new String("OK").getBytes());
					outStream.write(new String("</result>\n").getBytes());
					outStream.write(new String("<rackid>").getBytes());
					outStream.write(rackid.getBytes());
					outStream.write(new String("</rackid>\n").getBytes());
					outStream.write(new String("<sampleid>").getBytes());
					outStream.write(sampleids.getBytes());
					outStream.write(new String("</sampleid>\n").getBytes());
					outStream.write(new String("<oldsampleid>").getBytes());
					outStream.write(oldsamples.getBytes());
					outStream.write(new String("</oldsampleid>\n").getBytes());
					outStream.write(new String("</root>").getBytes());
					//outStream.write(new String("<plateid>"+plateid+"</plateid>").getBytes());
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
	
	
	</sapphire:pagecontent>
</sapphire:page>
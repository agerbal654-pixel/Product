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
			DataSet getPlateInfo(HttpServletRequest request)
			{ 
				// create Array
				DataSet ds= new DataSet();
				ds.addColumn("s_plateid",DataSet.STRING);
				ds.addColumn("holdertypeid",DataSet.STRING);
				ds.addColumn("_status",DataSet.STRING);
				String[] columnlist = request.getParameter("i_p__columnlist").split("\\|");
				for (int i=0; i<columnlist.length;i++)
				{
					ds.addColumn(columnlist[i],DataSet.STRING);
				}
				// get Informations
				int row =ds.addRow();
				ds.setString(row,"s_plateid",request.getParameter("i_p_s_plateid"));
				ds.setString(row,"holdertypeid",request.getParameter("i_p_holdertypeid"));
				ds.setString(row,"_status",request.getParameter("i_p__status"));
				for (int i=0; i<columnlist.length;i++)
				{
					ds.setString(row,columnlist[i],request.getParameter("i_p_"+columnlist[i]));
				}
				ds.showData();
				return ds;
			}
		DataSet getPlateWellInfo(HttpServletRequest request)
			{
				// create Array
				DataSet ds= new DataSet();
				ds.addColumn("s_platewellid",DataSet.STRING);
				ds.addColumn("plateid",DataSet.STRING);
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
					ds.setString(r,"s_platewellid",request.getParameter("i_pw_"+r+"_s_platewellid"));
	    		ds.setString(r,"plateid",request.getParameter("i_pw_"+r+"_plateid"));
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
			
				DataSet getPlateWellInfo2(HttpServletRequest request)
			{
				// create Array
				DataSet ds= new DataSet();
				ds.addColumn("s_platewellid",DataSet.STRING);
				ds.addColumn("plateid",DataSet.STRING);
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
					ds.setString(r,"s_platewellid",request.getParameter("i_pw_"+r+"_s_platewellid"));
	    		ds.setString(r,"plateid",request.getParameter("i_pw_"+r+"_plateid"));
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
			System.out.println("Plate");
			DataSet dsPlate= getPlateInfo(request);
			System.out.println("Plate Well");
			DataSet dsPlateWell= getPlateWellInfo(request);
			System.out.println("Loc Content");
			DataSet dsLoc= getLocInfo(request);
			System.out.println("Tube");
			DataSet dsSource= getSourceInfo(request);
			String plateid="";
			String sampleids="";
			String oldsamples="";
			
			try {
				if (dsPlate.getString(0,"_status","").compareTo("N")==0)
				{
					System.out.println("CUSTOM_INFO :"+"New Plate");
					DataSet dslocation= query.getSqlDataSet("select storageunitid,labelpath from storageunit where storageunitlabel='Paillasse'");
					dslocation.showData();
					// New Plate
					ActionBlock addPlate= new ActionBlock();
					addPlate.setAction("addPlate","AddSDI","1");
					addPlate.setActionProperty("addPlate","sdcid","Plate");
					addPlate.setActionProperty("addPlate","holdertypeid",dsPlate.getString(0,"holdertypeid",""));
					for (int c=3 ;c<dsPlate.getColumnCount();c++)
					{
						addPlate.setActionProperty("addPlate",dsPlate.getColumnId(c),dsPlate.getString(0,dsPlate.getColumnId(c),""));
					}
					if (dslocation.getRowCount()>0)
					{
						addPlate.setActionProperty("addPlate","u_location",dslocation.getString(0,"storageunitid",""));
						addPlate.setActionProperty("addPlate","u_labelpath",dslocation.getString(0,"labelpath",""));
					}
					action.processActionBlock(addPlate);
					plateid=addPlate.getActionProperty("addPlate","newkeyid1");
					System.out.println("CUSTOM_INFO :Plate ID"+plateid);
					//Well
					
					System.out.println("CUSTOM_INFO :Plate Well Creation ");
					ActionBlock addPlateWell=new ActionBlock();
					addPlateWell.setAction("addPlateWell","AddSDI","1");
					addPlateWell.setActionProperty("addPlateWell","sdcid","PlateWell");
					addPlateWell.setActionProperty("addPlateWell","keyid1",dsPlateWell.getColumnValues("s_platewellid",";").replaceAll("New",plateid));
					addPlateWell.setActionProperty("addPlateWell","plateid",dsPlateWell.getColumnValues("plateid",";").replaceAll("New",plateid));
					addPlateWell.setActionProperty("addPlateWell","rowval",dsPlateWell.getColumnValues("rowval",";"));
					addPlateWell.setActionProperty("addPlateWell","colval",dsPlateWell.getColumnValues("colval",";"));
					addPlateWell.setActionProperty("addPlateWell","metarow",dsPlateWell.getColumnValues("metarow",";"));
					addPlateWell.setActionProperty("addPlateWell","metacol",dsPlateWell.getColumnValues("metacol",";"));
					addPlateWell.setActionProperty("addPlateWell","holderzoneid",dsPlateWell.getColumnValues("holderzoneid",";"));
					addPlateWell.setActionProperty("addPlateWell","usersequence",dsPlateWell.getColumnValues("usersequence",";"));
					addPlateWell.setActionProperty("addPlateWell","copies",String.valueOf(dsPlateWell.getRowCount()));
					for (int c=9 ;c<dsPlateWell.getColumnCount();c++)
					{
						addPlateWell.setActionProperty("addPlateWell",dsPlateWell.getColumnId(c),dsPlateWell.getColumnValues(dsPlateWell.getColumnId(c),";"));
					}
					action.processActionBlock(addPlateWell);
					System.out.println("CUSTOM_INFO :Plate Well Created ");
				}
					else
				{
					
					//edit plate
					plateid=dsPlate.getString(0,"s_plateid","");
					if (dsPlate.getString(0,"_status","").compareTo("E")==0)
					{
						System.out.println("CUSTOM_INFO :Modify Plate "+dsPlate.getString(0,"s_plateid",""));
						ActionBlock editPlate= new ActionBlock();
						editPlate.setAction("editPlate","EditSDI","1");
						editPlate.setActionProperty("editPlate","sdcid","Plate");
						editPlate.setActionProperty("editPlate","keyid1",dsPlate.getString(0,"s_plateid",""));
						editPlate.setActionProperty("editPlate","holdertypeid",dsPlate.getString(0,"holdertypeid",""));
						for (int c=3 ;c<dsPlate.getColumnCount();c++)
						{
							editPlate.setActionProperty("editPlate",dsPlate.getColumnId(c),dsPlate.getString(0,dsPlate.getColumnId(c),""));
						}
						action.processActionBlock(editPlate);
						System.out.println("CUSTOM_INFO :Plate "+dsPlate.getString(0,"s_plateid","")+" is modified");
					}
					//copy   dsPlateWell only columnid
					System.out.println("CUSTOM_INFO :Create DataSet dsPlateWellE");
					DataSet dsPlateWellE=new DataSet();
					for (int c=0 ;c<dsPlateWell.getColumnCount();c++)
					{
						dsPlateWellE.addColumn(dsPlateWell.getColumnId(c),DataSet.STRING);
					}
					System.out.println("CUSTOM_INFO :DataSet dsPlateWellE Created");
					System.out.println("CUSTOM_INFO :Find Plate Well Modified");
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
					System.out.println("CUSTOM_INFO :NB Plate Well Modified : "+dsPlateWellE.getRowCount());
					if (dsPlateWellE.getRowCount()>0)
					{
							//Well
						System.out.println("CUSTOM_INFO :Update Well for plate : "+plateid);
						ActionBlock editPlateWell=new ActionBlock();
						editPlateWell.setAction("editPlateWell","EditSDI","1");
						editPlateWell.setActionProperty("editPlateWell","sdcid","PlateWell");
						editPlateWell.setActionProperty("editPlateWell","keyid1",dsPlateWellE.getColumnValues("s_platewellid",";"));
						editPlateWell.setActionProperty("editPlateWell","plateid",dsPlateWellE.getColumnValues("plateid",";"));
						editPlateWell.setActionProperty("editPlateWell","rowval",dsPlateWellE.getColumnValues("rowval",";"));
						editPlateWell.setActionProperty("editPlateWell","colval",dsPlateWellE.getColumnValues("colval",";"));
						editPlateWell.setActionProperty("editPlateWell","metarow",dsPlateWellE.getColumnValues("metarow",";"));
						editPlateWell.setActionProperty("editPlateWell","holderzoneid",dsPlateWellE.getColumnValues("holderzoneid",";"));
						editPlateWell.setActionProperty("editPlateWell","usersequence",dsPlateWellE.getColumnValues("usersequence",";"));
						editPlateWell.setActionProperty("editPlateWell","copies",String.valueOf(dsPlateWellE.getRowCount()));
						for (int c=9 ;c<dsPlateWellE.getColumnCount();c++)
						{
							editPlateWell.setActionProperty("editPlateWell",dsPlateWellE.getColumnId(c),dsPlateWellE.getColumnValues(dsPlateWellE.getColumnId(c),";"));
						}
						action.processActionBlock(editPlateWell);
						System.out.println("CUSTOM_INFO : Well for plate : "+plateid +" Updated");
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
						seqStr=splID[0]+"-"+splID[1].substring(0, 1)+"-"+dateFmt.format(new java.util.Date());
						int seqCompt= seq.getSequence("Sample",seqStr,1,1 );
						String sampleid=seqStr+"-"+decfmt.format(seqCompt);
						addSample.setActionProperty("addSample"+s,"templateid",dsSource.getValue(s,"sourceid",""));
						addSample.setActionProperty("addSample"+s,"basedonsampleid",dsSource.getValue(s,"sourceid",""));
						addSample.setActionProperty("addSample"+s,"keyid1",sampleid);
						addSample.setActionProperty("addSample"+s,"u_entitysdc",dsSource.getString(s,"entitysdc",""));
						addSample.setActionProperty("addSample"+s,"u_entitykeyid1",dsSource.getString(s,"entitykeyid1",""));
						addSample.setActionProperty("addSample"+s,"u_holdersdc","PlateWell");
						addSample.setActionProperty("addSample"+s,"u_holderkeyid1",dsSource.getString(s,"sourcelockeyid1","").replaceAll("New",plateid));
						addSample.setActionProperty("addSample"+s,"u_mainholdersdc","Plate");
						addSample.setActionProperty("addSample"+s,"u_mainholderkeyid1",plateid);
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
						System.out.println("CUSTOM_INFO :Add Content :"+plateid);
						ActionBlock addPlateWellLoc1=new ActionBlock();
						for (int l=0;l<dsLocA.getRowCount();l++)
						{
						addPlateWellLoc1.setAction("addPlateWellLoc1"+l,"AddSDI","1");
						addPlateWellLoc1.setActionProperty("addPlateWellLoc1"+l,"sdcid","LocContent");
						addPlateWellLoc1.setActionProperty("addPlateWellLoc1"+l,"locsdcid",dsLocA.getString(l,"locsdcid",""));
						addPlateWellLoc1.setActionProperty("addPlateWellLoc1"+l,"lockeyid1",dsLocA.getString(l,"lockeyid1","").replaceAll("New",plateid));
						addPlateWellLoc1.setActionProperty("addPlateWellLoc1"+l,"contsdcid",dsLocA.getString(l,"contsdcid",""));
						addPlateWellLoc1.setActionProperty("addPlateWellLoc1"+l,"contkeyid1",dsLocA.getString(l,"contkeyid1",""));
						//addPlateWellLoc1.setActionProperty("addPlateWellLoc1"+l,"copies",String.valueOf(dsLocA.getRowCount()));
						for (int c=6 ;c<dsLocA.getColumnCount();c++)
						{
							addPlateWellLoc1.setActionProperty("addPlateWellLoc1"+l,dsLocA.getColumnId(c),dsLocA.getString(l,dsLocA.getColumnId(c),""));
						}
						addPlateWellLoc1.setActionProperty("addPlateWellLoc1"+l,"u_sampleid",(String)samples.get(dsLocA.getString(l,"u_sampleid","")+"|"+dsLocA.getString(l,"lockeyid1","")));
						
						}
						action.processActionBlock(addPlateWellLoc1);
						
						System.out.println("CUSTOM_INFO :Content :"+plateid +" added");
					}
					// Edit Loc Content
					if (dsLocE.getRowCount()>0)
					{
						
						System.out.println("CUSTOM_INFO :Edit Content :"+plateid);
						ActionBlock editPlateWellLoc=new ActionBlock();
						editPlateWellLoc.setAction("editPlateWellLoc","EditSDI","1");
						editPlateWellLoc.setActionProperty("editPlateWellLoc","sdcid","LocContent");
						editPlateWellLoc.setActionProperty("editPlateWellLoc","keyid1",dsLocE.getColumnValues("s_loccontentid",";"));
						editPlateWellLoc.setActionProperty("editPlateWellLoc","locsdcid",dsLocE.getColumnValues("locsdcid",";"));
						editPlateWellLoc.setActionProperty("editPlateWellLoc","lockeyid1",dsLocE.getColumnValues("lockeyid1",";").replaceAll("New",plateid));
						editPlateWellLoc.setActionProperty("editPlateWellLoc","contsdcid",dsLocE.getColumnValues("contsdcid",";"));
						editPlateWellLoc.setActionProperty("editPlateWellLoc","contkeyid1",dsLocE.getColumnValues("contkeyid1",";"));
						editPlateWellLoc.setActionProperty("editPlateWellLoc","copies",String.valueOf(dsLocE.getRowCount()));
						for (int c=6 ;c<dsLocE.getColumnCount();c++)
						{
							editPlateWellLoc.setActionProperty("editPlateWellLoc",dsLocE.getColumnId(c),dsLocE.getColumnValues(dsLocE.getColumnId(c),";"));
						}
						action.processActionBlock(editPlateWellLoc);
						System.out.println("CUSTOM_INFO :Content :"+plateid +" edited");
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
					outStream.write(new String("<plateid>").getBytes());
					outStream.write(plateid.getBytes());
					outStream.write(new String("</plateid>\n").getBytes());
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
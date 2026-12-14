package sapphire.custom.danoneworld.rules;



import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class SamplePoint extends BaseSDCRules{

	private ActionProcessor apm;
	private QueryProcessor qp;
	private String sql="";

	public void preAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		logger.info("***** CUST_INFO : Business Rule SAMPLEPOINT preAdd START...");
		logger.info("************************************************************");

		apm = this.getActionProcessor();
		qp = this.getQueryProcessor();

		DataSet dsSamplePoint = sdidata.getDataset("primary");
		logger.info("***** CUST_INFO : dsSamplePoint");
		dsSamplePoint.showData();


		for (int i=0 ; i<dsSamplePoint.getRowCount() ; i++) {
		String SamplePointStatus =dsSamplePoint.getValue(i,"u_status","");
		String SamplePointEndDate = dsSamplePoint.getValue(i,"u_enddt","");
		String SamplePointid=dsSamplePoint.getValue(i,"s_samplepointid","");


		if (!SamplePointEndDate.equals("") && !SamplePointStatus.equals("Stopped")){
			dsSamplePoint.setString(i,"u_status", "Stopped");}

		if (SamplePointEndDate.equals("") && SamplePointStatus.equals("Stopped")){
			dsSamplePoint.setDate(i,"u_enddt","N");}




	}
		logger.info("***********************************************************");
		logger.info("***** CUST_INFO : Business Rule SAMPLEPOINT preAdd END...");

	}

	public void postAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{

		logger.info("***** CUST_INFO : Business Rule SAMPLEPOINT postAdd START...");
		logger.info("************************************************************");

		apm = this.getActionProcessor();
		qp = this.getQueryProcessor();

		DataSet dsSamplePoint = sdidata.getDataset("primary");
		logger.info("***** CUST_INFO : dsSamplePoint");
		dsSamplePoint.showData();



		for (int i=0 ; i<dsSamplePoint.getRowCount() ; i++){

			String SamplePointid=dsSamplePoint.getValue(i,"s_samplepointid","");
			String label = dsSamplePoint.getValue(i,"u_label","");
			String label1 = dsSamplePoint.getValue(i,"u_label1","");
			String label2=dsSamplePoint.getValue(i,"u_label2","");
			String label3=dsSamplePoint.getValue(i,"u_label3","");
			//String startdate=dsSamplePoint.getValue(i,"u_startdt","");
			String extractiomode=dsSamplePoint.getValue(i,"u_extr_mode","");
			String regulatorystatus=dsSamplePoint.getValue(i,"u_cur_reg_status","");
			String pointstatus=dsSamplePoint.getValue(i,"u_status","");
			String owner=dsSamplePoint.getValue(i,"u_owner","");
			String goal=dsSamplePoint.getValue(i,"u_goal","");
			String pointusage=dsSamplePoint.getValue(i,"u_usage","");
			//String CoordinatesSystem=dsSamplePoint.getValue(i,"u_coord_system","");

			// Start modification by Raphaël AUGUIN, the 14th of April 2011
			String treatmenttype=dsSamplePoint.getValue(i,"u_treatment_type","");



			// Get the last label save.
			String [] infosamplepoint = new String[11];    //Before modif: String[10]
			// End modification by Raphael AUGUIN, the 14th of April 2011

			infosamplepoint[0]  = label;
			infosamplepoint[1]  = label1;
			infosamplepoint[2]  = label2;
			infosamplepoint[3]  = label3;
			//if (!startdate.equals("")){infosamplepoint[4]  = startdate.substring(0,9);}
			//else {infosamplepoint[4]  = startdate;}
			infosamplepoint[4]  = extractiomode;
			infosamplepoint[5]  = regulatorystatus;
			infosamplepoint[6]  = pointstatus;
			infosamplepoint[7]  = owner;
			infosamplepoint[8]  = goal;
			infosamplepoint[9]  = pointusage;
			//infosamplepoint[11] =  CoordinatesSystem;
			// Start modification by Raphaël AUGUIN, the 14th of April 2011
			infosamplepoint[10] = treatmenttype;


			String [] nameofvalue = new String[11];  //Before modif: String[10]
			// End modification by Raphaël AUGUIN, the 14th of April 2011
			nameofvalue[0] = "Label";
			nameofvalue[1] = "Label1";
			nameofvalue[2] = "Label2";
			nameofvalue[3] = "Label3";
			//nameofvalue[4] = "Start_up_date";
			nameofvalue[4] = "Extraction_mode";
			nameofvalue[5] = "Regulatory_Status";
			nameofvalue[6] = "Point_Status";
			nameofvalue[7] = "Owner";
			nameofvalue[8] = "Goal";
			nameofvalue[9] = "Point_Usage";
			//nameofvalue[11] = "Coordinates_System";

			// Start modification by Raphaël AUGUIN, the 14th of April 2011
			nameofvalue[10] = "Treatment_Type";
			// End modification by Raphaël AUGUIN, the 14th of April 2011


			for (int j=0 ; j<infosamplepoint.length ; j++){

				if (!infosamplepoint[j].equals("")){

								// create a new historic
								logger.info("Create NEW HistoricValue.");
								ActionBlock AddHistoricValue= new ActionBlock();
								AddHistoricValue.setAction("AddHistoricValue","AddSDI", "1");
								AddHistoricValue.setActionProperty("AddHistoricValue","sdcid","HistoricValue");
								AddHistoricValue.setActionProperty("AddHistoricValue","u_keyid1",SamplePointid);
								AddHistoricValue.setActionProperty("AddHistoricValue","u_sdcid","SamplePoint");
								AddHistoricValue.setActionProperty("AddHistoricValue","value",infosamplepoint[j]);
								AddHistoricValue.setActionProperty("AddHistoricValue","infocode",nameofvalue[j]);
								AddHistoricValue.setActionProperty("AddHistoricValue","begindate","N");
								apm.processActionBlock(AddHistoricValue);}

				}
			}

		logger.info("***********************************************************");
		logger.info("***** CUST_INFO : Business Rule SAMPLEPOINT postAdd END...");
	}


	public void preEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		logger.info("***** CUST_INFO : Business Rule SAMPLEPOINT preEdit START...");
		logger.info("************************************************************");

		apm = this.getActionProcessor();
		qp = this.getQueryProcessor();
        boolean date = false;

		DataSet dsSamplePoint = sdidata.getDataset("primary");
		logger.info("***** CUST_INFO : dsSamplePoint");
		dsSamplePoint.showData();


		for (int i=0 ; i<dsSamplePoint.getRowCount() ; i++) {
		String SamplePointStatus =dsSamplePoint.getValue(i,"u_status","");
		String SamplePointEndDate = dsSamplePoint.getValue(i,"u_enddt","");
		String SamplePointid=dsSamplePoint.getValue(i,"s_samplepointid","");

		sql=new StringBuilder("select u_status from s_samplepoint ")
		.append("where s_samplepointid='")
		.append(SamplePointid).append("' ").toString();

	    DataSet dsOldSamplePoint = qp.getSqlDataSet(sql);

	    String OldStatus = dsOldSamplePoint.getValue(0,"u_status");

		if((!SamplePointStatus.equals("OldStatus")) && (OldStatus.equals("Stopped"))){

			dsSamplePoint.setDate(i, "u_enddt", sapphire.action.BaseAction.NULL);
			date = true;
		}

		if (!SamplePointEndDate.equals("") && !SamplePointStatus.equals("Stopped")&& (date == false)){
			dsSamplePoint.setString(i,"u_status", "Stopped");}

		if (SamplePointEndDate.equals("") && SamplePointStatus.equals("Stopped")){
			dsSamplePoint.setDate(i,"u_enddt","N");}




	}
		logger.info("***********************************************************");
		logger.info("***** CUST_INFO : Business Rule SAMPLEPOINT preEdit END...");

	}


	public void postEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		logger.info("***** CUST_INFO : Business Rule SAMPLEPOINT postEdit START...");
		logger.info("************************************************************");

		apm = this.getActionProcessor();
		qp = this.getQueryProcessor();

		DataSet dsSamplePoint = sdidata.getDataset("primary");
		logger.info("***** CUST_INFO : dsSamplePoint");
		dsSamplePoint.showData();

		for (int i=0 ; i<dsSamplePoint.getRowCount() ; i++){

			String SamplePointid=dsSamplePoint.getValue(i,"s_samplepointid","");
			String label = dsSamplePoint.getValue(i,"u_label","");
			String label1 = dsSamplePoint.getValue(i,"u_label1","");
			String label2=dsSamplePoint.getValue(i,"u_label2","");
			String label3=dsSamplePoint.getValue(i,"u_label3","");
			//String startdate=dsSamplePoint.getValue(i,"u_startdt","");
			String extractiomode=dsSamplePoint.getValue(i,"u_extr_mode","");
			String regulatorystatus=dsSamplePoint.getValue(i,"u_cur_reg_status","");
			String pointstatus=dsSamplePoint.getValue(i,"u_status","");
			String owner=dsSamplePoint.getValue(i,"u_owner","");
			String goal=dsSamplePoint.getValue(i,"u_goal","");
			String pointusage=dsSamplePoint.getValue(i,"u_usage","");
			//String CoordinatesSystem=dsSamplePoint.getValue(i,"u_coord_system","");

			// Start modification by Raphaël AUGUIN, the 14th of April 2011
			String treatmenttype=dsSamplePoint.getValue(i,"u_treatment_type","");



			// Get the last label save.
			String [] infosamplepoint = new String[11];  //Before modification: String [10]
			// End modification by Raphaël AUGUIN, the 14th of April 2011

			infosamplepoint[0]  = label;
			infosamplepoint[1]  = label1;
			infosamplepoint[2]  = label2;
			infosamplepoint[3]  = label3;
			//if (!startdate.equals("")){infosamplepoint[4]  = startdate.substring(0,9);}
			//else {infosamplepoint[4]  = startdate;}
			infosamplepoint[4]  = extractiomode;
			infosamplepoint[5]  = regulatorystatus;
			infosamplepoint[6]  = pointstatus;
			infosamplepoint[7]  = owner;
			infosamplepoint[8]  = goal;
			infosamplepoint[9]  = pointusage;
			//infosamplepoint[11] =  CoordinatesSystem;

			// Start modification by Raphaël AUGUIN, the 14th of April 2011
			infosamplepoint[10] = treatmenttype;


			String [] nameofvalue = new String[11]; //Before modification: String[10]
			// End modification by Raphaël AUGUIN, the 14th of April 2011
			nameofvalue[0] = "Label";
			nameofvalue[1] = "Label1";
			nameofvalue[2] = "Label2";
			nameofvalue[3] = "Label3";
			//nameofvalue[4] = "Start_up_date";
			nameofvalue[4] = "Extraction_mode";
			nameofvalue[5] = "Regulatory_Status";
			nameofvalue[6] = "Point_Status";
			nameofvalue[7] = "Owner";
			nameofvalue[8] = "Goal";
			nameofvalue[9] = "Point_Usage";
			//nameofvalue[11] = "Coordinates_System";

			// Start modification by Raphaël AUGUIN, the 14th of April 2011
			nameofvalue[10]= "Treatment_Type";
			// End modification by Raphaël AUGUIN, the 14th of April 2011

			for (int j=0 ; j<infosamplepoint.length ; j++){

				sql=new StringBuilder("select u_historicvalueid , value, enddate from u_historicvalue ")
					.append("where u_keyid1='")
					.append(SamplePointid).append("' and u_sdcid='SamplePoint' and infocode='")
					.append(nameofvalue[j]).append("' and sysenddate is null").toString();

				DataSet dsHistoric = qp.getSqlDataSet(sql);

				String Endate = dsHistoric.getValue(0,"enddate");

				if(dsHistoric.getRowCount()==1){

					if(!infosamplepoint[j].equals(dsHistoric.getValue(0,"value"))){
					// Edit the last historic and create a new historic

	            		logger.info(new StringBuilder("Edit HistoricValue : ").append(dsHistoric.getValue(0,"u_historicvalueid")).toString());
	            		ActionBlock EditHistoricValue= new ActionBlock();
	            		EditHistoricValue.setAction("EditHistoricValue","EditSDI", "1");
	            		EditHistoricValue.setActionProperty("EditHistoricValue", "sdcid","HistoricValue");
	            		EditHistoricValue.setActionProperty("EditHistoricValue", "keyid1",dsHistoric.getValue(0,"u_historicvalueid"));
	            		EditHistoricValue.setActionProperty("EditHistoricValue", "sysenddate","N");
	            		if (Endate.equals("")){EditHistoricValue.setActionProperty("EditHistoricValue", "enddate","N");}
	            		apm.processActionBlock(EditHistoricValue);


						logger.info("Create NEW HistoricValue.");
						ActionBlock AddHistoricValue= new ActionBlock();
						AddHistoricValue.setAction("AddHistoricValue","AddSDI", "1");
						AddHistoricValue.setActionProperty("AddHistoricValue","sdcid","HistoricValue");
						AddHistoricValue.setActionProperty("AddHistoricValue","u_keyid1",SamplePointid);
						AddHistoricValue.setActionProperty("AddHistoricValue","u_sdcid","SamplePoint");
					    AddHistoricValue.setActionProperty("AddHistoricValue","value",infosamplepoint[j]);
						AddHistoricValue.setActionProperty("AddHistoricValue","infocode",nameofvalue[j]);
						AddHistoricValue.setActionProperty("AddHistoricValue","begindate","N");
						apm.processActionBlock(AddHistoricValue);
					}
				}

				else {if (dsHistoric.getRowCount()==0){

					if (!infosamplepoint[j].equals("")){

					logger.info("Create NEW HistoricValue.");


					ActionBlock AddHistoricValue= new ActionBlock();
					AddHistoricValue.setAction("AddHistoricValue","AddSDI", "1");
					AddHistoricValue.setActionProperty("AddHistoricValue","sdcid","HistoricValue");
					AddHistoricValue.setActionProperty("AddHistoricValue","u_keyid1",SamplePointid);
					AddHistoricValue.setActionProperty("AddHistoricValue","u_sdcid","SamplePoint");
					AddHistoricValue.setActionProperty("AddHistoricValue","value",infosamplepoint[j]);
					AddHistoricValue.setActionProperty("AddHistoricValue","infocode",nameofvalue[j]);
					AddHistoricValue.setActionProperty("AddHistoricValue","begindate","N");
					apm.processActionBlock(AddHistoricValue);}}
				}
			}

		}

		logger.info("***********************************************************");
		logger.info("***** CUST_INFO : Business Rule SAMPLEPOINT postEdit END...");
	}






}


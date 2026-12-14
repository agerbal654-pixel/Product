package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;


public class Event extends BaseSDCRules {

	private QueryProcessor qp;
	private String sql="";
	private ActionProcessor apm;

	public void preAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{


		logger.info("***** CUST_INFO : Business Rule Event preAdd START...");
		logger.info("************************************************************");

		qp = this.getQueryProcessor();

		DataSet dsEvent = sdidata.getDataset("primary");
		logger.info("***** CUST_INFO : dsEvent");
		dsEvent.showData();

		for(int i=0; i < dsEvent.getRowCount(); i++){
			String Equipment = dsEvent.getValue(i, "instrumentid","");
			logger.info("***** CUST_INFO : Equipment " + Equipment);

			if (!Equipment.equals("")) {

				sql = new StringBuilder ("select s1.s_samplepointid,  s1.securitydepartment ")
				.append("from s_samplepoint s1,instrument ")
				.append("where s1.s_samplepointid=instrument.u_samplepointid ")
				.append("and instrumentid='")
				.append(Equipment)
				.append("' ").toString();

				logger.info("***** CUST_INFO :sql =" + sql);


				DataSet dsInstrument = qp.getSqlDataSet(sql);
				logger.info("***** CUST_INFO : dsInstrument");
				dsInstrument.showData();

				String SamplePoint = dsInstrument.getValue(0,"s_samplepointid");
				String Organization = dsInstrument.getValue(0,"securitydepartment");

				dsEvent.setString(i,"samplepointid",SamplePoint);
				dsEvent.setString(i,"securitydepartment",Organization);

			}

			else {

				String Samplepointid = dsEvent.getValue(i, "samplepointid","");

				if (!Samplepointid.equals("")) {

					sql = new StringBuilder ("select securitydepartment ")
					.append("from s_samplepoint ")
					.append("where s_samplepointid='")
					.append(Samplepointid)
					.append("' ").toString();

					DataSet dsSamplePoint = qp.getSqlDataSet(sql);
					logger.info("***** CUST_INFO : dsSamplepoint");
					dsSamplePoint.showData();

					String Organization = dsSamplePoint.getValue(0,"securitydepartment");

					dsEvent.setString(i,"securitydepartment",Organization);


				}


			}


			String Status = dsEvent.getValue(i, "status", "");
			logger.info("***** CUST_INFO :status =" + Status);

			if (Status.equals("Initial")) {dsEvent.setDate(i, "acknowdt", "N");}

			if (Status.equals("InProgress")) {dsEvent.setDate(i, "begindate", "N");}

			if (Status.equals("Closed")) {dsEvent.setDate(i, "closedt", "N");}




		}

		logger.info("***** CUST_INFO : Business Rule Event preAdd END...");
		logger.info("************************************************************");


	}



	public void preEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{


		logger.info("***** CUST_INFO : Business Rule Event preEdit START...");
		logger.info("************************************************************");

		qp = this.getQueryProcessor();
		apm = this.getActionProcessor();

		DataSet dsEvent = sdidata.getDataset("primary");
		logger.info("***** CUST_INFO : dsEvent");
		dsEvent.showData();


		for (int i =0; i<dsEvent.getRowCount(); i++ ) {


		String Status = dsEvent.getValue(i, "status", "");
        logger.info("***** CUST_INFO :status =" + Status);

        if (Status.equals("Initial")) {dsEvent.setDate(i, "acknowdt", "N");}

        if (Status.equals("InProgress")) {dsEvent.setDate(i, "begindate", "N");}

        if (Status.equals("Closed")) {dsEvent.setDate(i, "closedt", "N");}

		}

		for (int i =0; i<dsEvent.getRowCount(); i++ ) {

			String Eventid = dsEvent.getValue(i,"u_eventid");
			String Eventstatus =dsEvent.getValue(i,"status","");

			sql = new StringBuilder ("select status from u_event ")
			.append("where u_eventid = '")
			.append(Eventid).append("' ").toString();

			DataSet dsOldEvent = qp.getSqlDataSet(sql);

            dsOldEvent.showData();

			String OldStatus = dsOldEvent.getValue(0,"status");

			logger.info("**********" + OldStatus);

			if((!Eventstatus.equals(OldStatus)) && (OldStatus.equals("Planned")&& (!Eventstatus.equals("Closed")))){

				sql =  new StringBuilder ("select s_sampleid from s_sample ")
				.append("where u_eventid = '")
				.append(Eventid).append("' ").toString();

				DataSet dsSampleEvent =qp.getSqlDataSet(sql);

                dsSampleEvent.showData();

                if (dsSampleEvent.getRowCount()>0){

				String EventSample =  dsSampleEvent.getColumnValues("s_sampleid", ";");

				logger.info("**********" + EventSample);

				logger.info("Block Sample Start.");
        		ActionBlock EditSampleEvent = new ActionBlock();
        		EditSampleEvent.setAction("EditSampleEvent","EditSDI", "1");
        		EditSampleEvent.setActionProperty("EditSampleEvent", "sdcid","Sample");
        		EditSampleEvent.setActionProperty("EditSampleEvent", "keyid1", EventSample);
        		EditSampleEvent.setActionProperty("EditSampleEvent", "samplestatus","Initial");
        		apm.processActionBlock(EditSampleEvent);
        		logger.info("Block Sample End.");
			     }
                }




	}
		logger.info("***** CUST_INFO : Business Rule Event preEdit END...");
		logger.info("************************************************************");



}

}


















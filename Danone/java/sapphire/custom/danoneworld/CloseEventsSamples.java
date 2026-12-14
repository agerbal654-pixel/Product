package sapphire.custom.danoneworld;


import java.util.ArrayList;



import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;


import sapphire.xml.PropertyList;

public class CloseEventsSamples extends BaseAction{

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("CloseEventsSamples","----------------- ACTION CloseEventsSamples START ----------------");
		try{
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();
			StringBuffer sbSQL;
			String keyid1=props.getProperty("keyid1","");
			String ActionName;
			StringBuffer sbClosedEventSelected=new StringBuffer("");
			if(keyid1.equalsIgnoreCase("")){
				throw new SapphireException("Error no input property.");

			}

			sbSQL=new StringBuffer();
			sbSQL.append("SELECT u_event.u_eventid,u_event.closedt,u_event.done_undone, u_event.status, ")
			.append("s_sample.s_sampleid, samplestatus ")
			.append("FROM  u_event LEFT JOIN s_sample ON s_sample.u_eventid=u_event.u_eventid and s_sample.samplestatus not in ('Closed','Cancelled') ")
			.append("WHERE u_event.u_eventid in ('").append(keyid1.replaceAll(";","','")).append("') ");
			DataSet dsAllEvent=qp.getSqlDataSet(sbSQL.toString());
			Logger.logInfo ("CloseEventsSamples","*********CUSTOM INFO : dsAllEvent");
			dsAllEvent.showData();

			dsAllEvent.sort("u_eventid");
			ArrayList alEventId=dsAllEvent.getGroupedDataSets("u_eventid");




			for(int i=0;i<alEventId.size();i++){
				DataSet dsOneEvent=(DataSet) alEventId.get(i);
				Logger.logInfo ("CloseEventsSamples","*********CUSTOM INFO : dsOneEvent");
				dsOneEvent.showData();
				
				if(dsOneEvent.getRowCount()>0){
					Logger.logInfo ("CloseEventsSamples","*********CUSTOM INFO : Check if Closed Event have been selected !");
					if(dsOneEvent.getValue(0,"status","").equals("Closed")){
						
						if(sbClosedEventSelected.length()>0){
							sbClosedEventSelected.append(",\"").append(dsOneEvent.getValue(0,"u_eventid","")).append("\"");
						}else{
							sbClosedEventSelected.append("\"").append(dsOneEvent.getValue(0,"u_eventid","")).append("\"");
						}
					
					}
					else{	
						if(!dsOneEvent.getValue(0,"s_sampleid","").equals("")){
							Logger.logInfo ("CloseEventsSamples","*********CUSTOM INFO : Sample(s) are linked to the current Event");

							ActionBlock abSample=new ActionBlock();
							for(int j=0;j<dsOneEvent.getRowCount();j++){
								ActionName=new StringBuffer("EditSample").append(j).toString();
								abSample.setAction(ActionName,"EditSDI","1");
								abSample.setActionProperty(ActionName,"sdcid","Sample");
								abSample.setActionProperty(ActionName,"keyid1",dsOneEvent.getValue(j,"s_sampleid",""));
								abSample.setActionProperty(ActionName,"samplestatus","Closed");
								abSample.setActionProperty(ActionName, "u_closed_date", "N" );
								abSample.setActionProperty(ActionName, "u_closed_by", connectionInfo.getSysuserId() );

							}
							if(abSample.getActionCount()>0){
								ap.processActionBlock(abSample);
							}
						}
						Logger.logInfo ("CloseEventsSamples","*********CUSTOM INFO :START EDITSDI CLOSED EVENT");
						ActionName=new StringBuffer("EditEvent").append(i).toString();
						ActionBlock abEvent=new ActionBlock();
						abEvent.setAction(ActionName,"EditSDI","1");
						abEvent.setActionProperty(ActionName,"sdcid","Event");
						abEvent.setActionProperty(ActionName,"keyid1",dsOneEvent.getValue(0,"u_eventid",""));
						abEvent.setActionProperty(ActionName,"status","Closed");
						abEvent.setActionProperty(ActionName,"closedt","N");
						abEvent.setActionProperty(ActionName,"Done_undone","Y");	
						ap.processActionBlock(abEvent);
					}

				}
			}
			StringBuffer sbMsg=new StringBuffer("");
			if(sbClosedEventSelected.length()>0){
				sbMsg.append("<BR>These events ").append(sbClosedEventSelected.toString()).append(" have been closed before this action. Nothing has changed on these events");
				
			}
			props.setProperty("msg","");
			
			Logger.logInfo("CloseEventsSamples","----------------- ACTION CloseEventsSamples END ----------------");

		}
		catch (SapphireException sapph_e){
			Logger.logError("CloseEventsSamples",(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
		}catch (Exception e) {
			Logger.logError("CloseEventsSamples",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
	}



}

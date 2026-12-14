package sapphire.custom.danoneworld;

import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
import sapphire.SapphireException;
import sapphire.action.BaseAction;


public class CompleteStrainReq extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("CompleteStrainReq","----------------- ACTION CompleteStrainReq START ----------------");
		try{
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();
			String sKeyid1 = (String)props.getProperty("keyid1","");
			if(sKeyid1.equals("")){
				throw new SapphireException("A parameter is missing.");
			}
			
			StringBuffer sqlRequest = new StringBuffer("select sampleid, trackitemid from u_requestsubjet join trackitem ")
			.append(" on u_requestsubjet.sampleid=trackitem.linkkeyid1 WHERE requestid='")
			.append(sKeyid1).append("' and trackitem.linksdcid='Sample' ");
			DataSet dsRequest = qp.getSqlDataSet(sqlRequest.toString());
			Logger.logInfo("CompleteStrainReq","query dsRequest ");
			dsRequest.showData();
			
			
			//Passe la Request au statut Completed
			 String actionName="EditRequest";
			 ActionBlock editRequest=new ActionBlock();
			 editRequest.setAction(actionName, "EditSDI", "1");
			 editRequest.setActionProperty(actionName, "sdcid", "Request");
			 editRequest.setActionProperty(actionName, "keyid1", sKeyid1);
			 editRequest.setActionProperty(actionName, "u_status", "Completed");

			 ap.processActionBlock(editRequest);
			 
			 if (dsRequest.getRowCount()>0){
				//Passe les echantillons lie a la Request au statut Sent 
				 actionName="EditSample";
				 ActionBlock editSample=new ActionBlock();
				 editSample.setAction(actionName, "EditSDI", "1");
				 editSample.setActionProperty(actionName, "sdcid", "Sample");
				 editSample.setActionProperty(actionName, "keyid1", dsRequest.getColumnValues("sampleid", ";"));
				 editSample.setActionProperty(actionName, "u_status", "Sent");
	
				 ap.processActionBlock(editSample);
				 
				//Libere les echantillons lie a la Request de leur lieu de stockage
				 actionName="EditTrackitem";
				 ActionBlock editTrackitem=new ActionBlock();
				 editTrackitem.setAction(actionName, "EditSDI", "1");
				 editTrackitem.setActionProperty(actionName, "sdcid", "TrackitemSDC");
				 editTrackitem.setActionProperty(actionName, "keyid1", dsRequest.getColumnValues("trackitemid", ";"));
				 //editTrackitem.setActionProperty(actionName, "currentstorageunitid", "");
				
		         editTrackitem.setActionProperty(actionName, "custodialuserid", connectionInfo.getSysuserId());
		         editTrackitem.setActionProperty(actionName, "custodytakendt", "n");
		         editTrackitem.setActionProperty(actionName, "currentstorageunitid", "(null)");
		         editTrackitem.setActionProperty(actionName, "reservelocation", "N");
	
				 ap.processActionBlock(editTrackitem);					
			 }
			 else {
				 Logger.logInfo("CompleteStrainReq","-----------------Pas d echantillons trouves pour la request----------------");
			 }
			 
			Logger.logInfo("CompleteStrainReq","----------------- ACTION CompleteStrainReq END ----------------");
		}
		catch (Exception e) {
			Logger.logError((new StringBuffer("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}

	}



	
}
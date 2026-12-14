package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

/**
 * <B>Description:</B> <BR>
 * 				Ajoute les fichiers selectionne du requestsubject au request courant.
 * <BR>Paramètre de l'action (propertylist)
 * <BR> - INPUT <B>attachmentnum</B> (only One) : Identifiant attachmentnumber de sdiattachment
 * <BR> - INPUT <B>keyid1</B> (at least one): Identifiant de la request courante
 * 
 * 
 * @page: ReqSubjectAddAttachmt
 * 
 * @author Sandra MAIGNE
 * <BR>SPLIMS
 * @version  LinkFileToRequest
 * <BR> Creation: 2012/07/10
 * 
 * 
 */

public class LinkFileToRequest extends BaseAction {

	private ActionProcessor action=null;
	private QueryProcessor query=null;
	
	public void processAction(PropertyList props) throws SapphireException{
		try{

			Logger.logInfo("LinkFileToRequest","=================== Start LinkFileToRequest ===================");

			action = this.getActionProcessor();
			query = this.getQueryProcessor();
			
			String attachmentnum=(String)props.get("attachmentnum");
			String requestid=(String)props.get("requestid");
			String requestsubjectid=(String)props.get("keyid1");
			
			
			DataSet fileDS=query.getSqlDataSet("select filename, attachmentdesc from sdiattachment where sdcid='RequestSubjet' and keyid1='"+requestsubjectid+"' and attachmentnum in ('"+attachmentnum+"')");

            if (fileDS.getRowCount()>0){
            	Logger.logInfo("LinkFileToRequest","******CUSTOM INFO:  addAttachments START ****************** ");	
				ActionBlock addAttachment = new ActionBlock();
				String actionName = "";
				
				String Tabfilename[] =  StringUtil.split(fileDS.getColumnValues("filename", ";"),";");
				String Tabattachmentdesc[] =  StringUtil.split(fileDS.getColumnValues("attachmentdesc", ";"),";");
				Logger.logInfo("AttachOtherFiles","******CUSTOM INFO:  addAttachments START ****************** ");	
				for (int i=0; i<Tabfilename.length; i++){
					actionName = "addAttachments"+i;
					addAttachment.setAction(actionName, "AddSDIAttachment", "1");
					addAttachment.setActionProperty(actionName, "sdcid", "Request");
					addAttachment.setActionProperty(actionName, "keyid1", requestid);
					addAttachment.setActionProperty(actionName, "filename", Tabfilename[i]);
					addAttachment.setActionProperty(actionName, "type", "R");
					addAttachment.setActionProperty(actionName, "description", Tabattachmentdesc[i]);
				}
				if(addAttachment.getActionCount() >0){
					action.processActionBlock(addAttachment);
				}
				
				Logger.logInfo("LinkFileToRequest","=================== End addAttachments ===================");
				
				
				DataSet sourceID=query.getSqlDataSet("select sampleid, strainid, phageid, gmoid, plasmidid, pcrtargetid, pcrstandardid, studyid from u_RequestSubjet where u_requestsubjetid='"+requestsubjectid+"'");

	            if (sourceID.getRowCount()==1){
	            	
				Logger.logInfo("LinkFileToRequest","******CUSTOM INFO:  addReqSubject START ****************** ");	
				ActionBlock addReqSubject = new ActionBlock();
	
				actionName = "addReqSubject";
				addReqSubject.setAction("addReqSubject", "AddSDI", "1");
				addReqSubject.setActionProperty(actionName, "sdcid", "RequestSubjet");
				addReqSubject.setActionProperty(actionName, "requestid", requestid);
				addReqSubject.setActionProperty(actionName, "ex_request_subject",requestsubjectid);
				addReqSubject.setActionProperty(actionName, "attachmentnum", attachmentnum.replace("'",""));
				//
				addReqSubject.setActionProperty(actionName, "sampleid", sourceID.getValue(0, "sampleid", ""));
				addReqSubject.setActionProperty(actionName, "strainid", sourceID.getValue(0, "strainid", ""));
				addReqSubject.setActionProperty(actionName, "phageid", sourceID.getValue(0, "phageid", ""));
				addReqSubject.setActionProperty(actionName, "gmoid", sourceID.getValue(0, "gmoid", ""));
				addReqSubject.setActionProperty(actionName, "plasmidid", sourceID.getValue(0, "plasmidid", ""));
				addReqSubject.setActionProperty(actionName, "pcrtargetid", sourceID.getValue(0, "pcrtargetid", ""));
				addReqSubject.setActionProperty(actionName, "pcrstandardid", sourceID.getValue(0, "pcrstandardid", ""));
				addReqSubject.setActionProperty(actionName, "studyid", sourceID.getValue(0, "studyid", ""));
				//
				action.processActionBlock(addReqSubject);
				
				Logger.logInfo("LinkFileToRequest","******CUSTOM INFO:  addReqSubject END ****************** ");
				}
	            else {
	            	Logger.logInfo("LinkFileToRequest","=================== No source ID corresponding with requestsubject: "+ requestsubjectid +" ===================");
	             }
	             Logger.logInfo("LinkFileToRequest","=================== End addReqSubject ===================");
            }
            else{
            	setError("ERROR AttachOtherFiles", " No files corresponding for attachment number: " + attachmentnum + "of request subject "+ requestsubjectid);
            }
	            
            props.setProperty("closepopup","<script>try{top.window.opener.refreshMaintForm()}catch(exp){try{top.window.opener.refreshList()}catch(Excp){}} top.closePopupWindow();</script>");
			Logger.logInfo("LinkFileToRequest","=================== END LinkFileToRequest ===================");

		}
		catch(Exception e) {
			Logger.logError("LinkFileToRequest",(new StringBuilder("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		

	}

}

package sapphire.custom.danoneworld;
import java.io.File;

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
 * 				Ajoute les fichiers appartenant au meme dossier que l element selectionne pour la requestsubject en cours
 * <BR>Paramètre de l'action (propertylist)
 * <BR> - INPUT <B>attachmentnum</B> (only One) : Identifiant attachmentnumber de sdiattachment
 * <BR> - INPUT <B>keyid1</B> (at least one): Identifiant de la request courante
 * 
 * @author Sandra MAIGNE
 * <BR>SPLIMS
 * @version  AttachOtherFiles
 * <BR> Creation: 2012/07/10
 * 
 */

public class AttachOtherFiles extends BaseAction {

	private ActionProcessor action=null;
	private QueryProcessor query=null;
	
	public void processAction(PropertyList props) throws SapphireException{
		try{

			Logger.logInfo("AttachOtherFiles","=================== Start AttachOtherFiles ===================");

			action = this.getActionProcessor();
			query = this.getQueryProcessor();
			
			String attachmentnum=(String)props.get("attachmentnum");
			String reqsubjetid=(String)props.get("keyid1");
			
			//DataSet contenant les fichiers deja attaches au request subject courant
			DataSet fileReqSubject=query.getSqlDataSet("select filename, attachmentnum from sdiattachment where sdcid='RequestSubjet' and keyid1='"+reqsubjetid+"' ");
			String fileReqSubjID= fileReqSubject.getColumnValues("filename", ";");
			
			//DataSet contenant le fichiers selectionne pour attacher les fichiers du meme dossier
			DataSet fileDS=query.getSqlDataSet("select filename, attachmentnum from sdiattachment where sdcid='RequestSubjet' and keyid1='"+reqsubjetid+"' and attachmentnum='"+attachmentnum+"'");
			/*
			HashMap hmFileSelected = new HashMap(); 
			hmFileSelected.put("attachmentnum",attachmentnum);
        	DataSet fileDS = fileReqSubject.getFilteredDataSet(hmFileSelected);*/ // Not work
        	
        	if (fileDS.getRowCount()!=1){
        		setError("ERROR AttachOtherFiles", " Some files or any file are found for attachment number: " + attachmentnum);
        	}
        	else{
	        	Logger.logInfo("AttachOtherFiles","******CUSTOM INFO:  File selected: "+fileDS.getValue(0, "filename", ""));
	  			
				File dossier = new File(fileDS.getValue(0, "filename", "")).getParentFile(); //recupere le dossier parent du fils
	            
				StringBuffer filsListToAdd = new StringBuffer();
				StringBuffer filsNameListToAdd = new StringBuffer();
		           
	            for(int i = 0 ; i < dossier.listFiles().length ; i++){                  
	            	Logger.logInfo("AttachOtherFiles","******CUSTOM INFO:  File in same folder than file selected ===> dossier.listFiles()["+i+"]: "+dossier.listFiles()[i]);
	      			File fils = dossier.listFiles()[i];
	                  if(fils.isFile()) { //test si le fils parcouru est un fichier
	                    Logger.logInfo("AttachOtherFiles","******CUSTOM INFO:  File teste ===> fils.getAbsolutePath(): "+fils.getAbsolutePath());
	          		
	          			boolean alreadyAttach=false;
          				for(int j = 0 ; j < fileReqSubjID.split(";").length ; j++){
          					File f = new File(fileReqSubjID.split(";")[j]);
          					
          					if(f.equals(fils)){ //si le fichier est deja attache, alors on ne l ajoute pas
          						 alreadyAttach=true;
          						 Logger.logInfo("AttachOtherFiles","******CUSTOM INFO:  f deja attache: "+f);
          					}	      
          				}
          				
          				if (!alreadyAttach) {
          					filsNameListToAdd.append(";").append(fils.getName());
          					filsListToAdd.append(";").append(fils.getAbsolutePath());
          					
          				}
	                  }
	            }
	            Logger.logInfo("AttachOtherFiles","******CUSTOM INFO:  filsListToAdd: "+filsListToAdd);
	            
	            if (filsListToAdd.length()>0){
	            	String actionName ="";
	            	ActionBlock addAttachment = new ActionBlock();
	            	
	            	String TabfilsListToAddStr[] =  StringUtil.split(filsListToAdd.substring(1).toString(),";");
					String TabfilsNameListToAddStr[] =  StringUtil.split(filsNameListToAdd.substring(1).toString(),";");
					Logger.logInfo("AttachOtherFiles","******CUSTOM INFO:  addAttachments START ****************** ");	
					for (int i=0; i<TabfilsListToAddStr.length; i++){
						actionName = "addAttachments"+i;
						addAttachment.setAction(actionName, "AddSDIAttachment", "1");
						addAttachment.setActionProperty(actionName, "sdcid", "RequestSubjet");
						addAttachment.setActionProperty(actionName, "keyid1", reqsubjetid);
						addAttachment.setActionProperty(actionName, "filename", TabfilsListToAddStr[i]);
						addAttachment.setActionProperty(actionName, "type", "R");
						addAttachment.setActionProperty(actionName, "description", TabfilsNameListToAddStr[i]);
					}
					if(addAttachment.getActionCount() >0){
						action.processActionBlock(addAttachment);
					}
					
	            	/*Logger.logInfo("AttachOtherFiles","******CUSTOM INFO:  addAttachments START ****************** ");	
					ActionBlock addAttachment = new ActionBlock();
		
					String actionName = "addAttachments";
					addAttachment.setAction("addAttachments", "AddSDIAttachment", "1");
					addAttachment.setActionProperty(actionName, "sdcid", "RequestSubjet");
					addAttachment.setActionProperty(actionName, "keyid1", reqsubjetid);
					addAttachment.setActionProperty(actionName, "filename", filsListToAdd.toString());
					addAttachment.setActionProperty(actionName, "type", "R");
					addAttachment.setActionProperty(actionName, "description", filsNameListToAdd.toString());
					addAttachment.setActionProperty(actionName, "propsmatch", "Y");
					action.processActionBlock(addAttachment);
					*/
					Logger.logInfo("AttachOtherFiles","=================== End addAttachments ===================");
	            }
        	}
            Logger.logInfo("AttachOtherFiles","=================== END AttachOtherFiles ===================");

		}
		catch(Exception e) {
			Logger.logError("AttachOtherFiles",(new StringBuilder("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		

	}

}

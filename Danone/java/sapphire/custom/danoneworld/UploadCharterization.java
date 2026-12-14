package sapphire.custom.danoneworld;

import java.io.File;
import java.util.ArrayList;
import java.util.regex.Pattern;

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
 * 				Create caracsouche link to strain selected (strainid) and link file attached on strain selected
 * <BR>Paramètre de l'action (propertylist)
 * <BR> - INPUT <B>uploadfile</B> Chemin des fichiers attaches
 * <BR> - INPUT <B>strainid</B> (at least one): Identifiant des souches (strains) selectionnees
 * <BR> - INPUT <B>filename</B> Nom des fichiers attaches
 * <BR> - INPUT <B>sdcid</B> (only One) : SDC de l element a ajouter: CaracSouche
 *
 * Action cree car il pouvait y avoir plusieurs fichiers attaches a une souche ou un fichier a plusieurs souches
 *
 * @Page: UploadChartMaint
 * @author Sandra MAIGNE
 * <BR>SPLIMS
 * @version  UploadCharterization
 * <BR> Creation: 2012/07/19
 *
 */

public class UploadCharterization extends BaseAction {

	private ActionProcessor action=null;
	private QueryProcessor qp;

	public void processAction(PropertyList props) throws SapphireException{
		try{
			Logger.logInfo("UploadCharterization","=================== Start UploadCharterization ===================");

			action = this.getActionProcessor();
			qp = this.getQueryProcessor();

			String sdcid=(String)props.get("sdcid");
			String strainid = (String)props.getProperty("strainid", "");
			String uploadfile=(String)props.get("uploadfile");
			String filename=(String)props.get("filename");
			String note=(String)props.get("note");
			String location=(String)props.get("location");
			String caracterisation=(String)props.get("caracterisation");
			String caracsouchedate=(String)props.get("caracsouchedate");

			String mode = (String)props.getProperty("mode", "");
			String caracsoucheid = (String)props.getProperty("caracsoucheid", "");

			String TabFileUploadfile[] =  StringUtil.split(uploadfile,";");
			String TabUploadfile[] =  StringUtil.split(uploadfile,";");
			if (filename.equals("")){
				Logger.logInfo("UploadCharterization","******CUSTOM INFO:  filename : "+filename+" ****************** ");
				filename="";
				for(int j = 0 ; j < TabUploadfile.length ; j++){
					File f = new File(TabUploadfile[j]);
					String separatorPath=File.separator;

					int lengthsplit=f.getPath().split(Pattern.quote(separatorPath)).length;
					TabFileUploadfile[j]= f.getPath().split(Pattern.quote(separatorPath))[lengthsplit-1];
				}
			}
			else {
				TabFileUploadfile =  StringUtil.split(filename,";");
			}

			Logger.logInfo("UploadCharterization","******CUSTOM INFO:  addsdi START ****************** ");

			String actionName="";
			String TabStrainID[] =  StringUtil.split(strainid,";");
			//DataSet ds_attachments = null;//FR3408
			StringBuffer sql_caracsoucheids = new StringBuffer();
			DataSet ds_caracsoucheids = null;
			if( mode.equals("Add"))
			{
				//Check if the characterization selected already exists for these strains
				sql_caracsoucheids = new StringBuffer();
				sql_caracsoucheids.append("SELECT u_caracsoucheid, strainid FROM u_caracsouche ");
				sql_caracsoucheids.append("WHERE caracterisation='"+caracterisation+"' ");
				sql_caracsoucheids.append("and strainid IN ('");
				sql_caracsoucheids.append(strainid.replaceAll(";", "','"));
				sql_caracsoucheids.append("') ");

				ds_caracsoucheids = qp.getSqlDataSet(sql_caracsoucheids.toString());
				if(Logger.isDebugEnabled()){
					Logger.logDebug("OpenUploadChaUploadCharterizationracterization", "ds_caracsoucheids");
					ds_caracsoucheids.showData();
				}
				if( ds_caracsoucheids.getRowCount() == 0 )
				{

					for(int j = 0 ; j < TabStrainID.length ; j++)
					{
						Logger.logInfo("UploadCharterization","******CUSTOM INFO:  ADD TabStrainID[j] : "+TabStrainID[j]+"****************** ");
						ActionBlock addsdi = new ActionBlock();
						actionName = "addsdi"+j;
						addsdi.setAction(actionName, "AddSDI", "1");
						addsdi.setActionProperty(actionName, "sdcid", sdcid);
						addsdi.setActionProperty(actionName, "strainid", TabStrainID[j]);
						addsdi.setActionProperty(actionName, "notes", note);
						addsdi.setActionProperty(actionName, "location", location);
						addsdi.setActionProperty(actionName, "caracterisation", caracterisation);
						addsdi.setActionProperty(actionName, "caracsouchedate", caracsouchedate);
						action.processActionBlock(addsdi);

						String keyCaracSoucheNow= addsdi.getActionProperty(actionName, "newkeyid1");
						Logger.logInfo("UploadCharterization","******CUSTOM INFO:  Mode Add - keyCaracSoucheNow = "+keyCaracSoucheNow+" ****************** ");

						Logger.logInfo("UploadCharterization","******CUSTOM INFO:  addAttachments START ****************** ");
						String actionNameAtt="";
						ActionBlock addAttachment = new ActionBlock();
						for(int k = 0 ; k < TabUploadfile.length ; k++){

							actionNameAtt = "addAttachments"+k;
							addAttachment.setAction(actionNameAtt, "AddSDIAttachment", "1");
							addAttachment.setActionProperty(actionNameAtt, "sdcid", sdcid);
							addAttachment.setActionProperty(actionNameAtt, "keyid1", keyCaracSoucheNow);
							addAttachment.setActionProperty(actionNameAtt, "filename", TabUploadfile[k]);
							addAttachment.setActionProperty(actionNameAtt, "type", "R");
							addAttachment.setActionProperty(actionNameAtt, "description", TabFileUploadfile[k]);
						}
						if(addAttachment.getActionCount() >0 && !uploadfile.equals("")){
							action.processActionBlock(addAttachment);
							Logger.logInfo("UploadCharterization","******CUSTOM INFO:  addAttachments END ****************** ");
						}
						else{
							Logger.logInfo("UploadCharterization","******CUSTOM INFO:  No Attachments linked ****************** ");

						}
					}
				}
			else
			{
				Logger.logError("UploadCharterization",(new StringBuilder("Exception - ")).append(caracterisation).append(" already exists for these strains: ").append(ds_caracsoucheids.getColumnValues("strainid",";")).toString());
				throw new SapphireException((new StringBuffer("Exception - ").append("The characterization ").append(caracterisation).append(" already exists for these strains: ").append(ds_caracsoucheids.getColumnValues("strainid",";"))).toString());
			}
		}
		else if( mode.equals("Edit"))
		{
			ActionBlock addAttachment = null;
			String actionNameAtt="";
			String keyCaracSoucheNow = "";
			Logger.logInfo("UploadCharterization","******CUSTOM INFO:  caracsoucheid = "+caracsoucheid+" ****************** ");
			Logger.logInfo("UploadCharterization","******CUSTOM INFO:  note = "+note+" ****************** ");
			Logger.logInfo("UploadCharterization","******CUSTOM INFO:  location = "+location+" ****************** ");
			Logger.logInfo("UploadCharterization","******CUSTOM INFO:  caracsouchedate = "+caracsouchedate+" ****************** ");
			//-1 in split method written to get NULL values if note or location or caracsouchedate fields are empty
			//otherwise the system throws an exception and makes a rollback
			String[] tab_caracsoucheid = caracsoucheid.split(";");
			String[] tab_note = note.split(";",-1);
			String[] tab_location = location.split(";",-1);
			String[] tab_caracsouchedate = caracsouchedate.split(";",-1);

			Logger.logInfo("UploadCharterization","******CUSTOM INFO:  Mode Edit - tab_caracsoucheid.length = "+tab_caracsoucheid.length+" ****************** ");
			Logger.logInfo("UploadCharterization","******CUSTOM INFO:  Mode Edit - tab_note.length = "+tab_note.length+" ****************** ");
			Logger.logInfo("UploadCharterization","******CUSTOM INFO:  Mode Edit - tab_location.length = "+tab_location.length+" ****************** ");
			Logger.logInfo("UploadCharterization","******CUSTOM INFO:  Mode Edit - tab_caracsouchedate.length = "+tab_caracsouchedate.length+" ****************** ");

			for(int i=0; i < tab_caracsoucheid.length; i++){

				keyCaracSoucheNow = tab_caracsoucheid[i];
				Logger.logInfo("UploadCharterization","******CUSTOM INFO:  Mode Edit - tab_caracsoucheid["+i+"] = "+tab_caracsoucheid[i]+" ****************** ");
				Logger.logInfo("UploadCharterization","******CUSTOM INFO:  Mode Edit - notes["+i+"] = "+tab_note[i]+" ****************** ");
				Logger.logInfo("UploadCharterization","******CUSTOM INFO:  Mode Edit - location["+i+"] = "+tab_location[i]+" ****************** ");
				Logger.logInfo("UploadCharterization","******CUSTOM INFO:  Mode Edit - tab_caracsouchedate["+i+"] = "+tab_caracsouchedate+" ****************** ");

				//we don't save the caracterisation and the strainid again as it's an Edit action. So we just can save the modification of
				//the other fields for the couple caracterisation/strainid
				ActionBlock editsdi = new ActionBlock();
				actionName = "editsdi"+i;
				editsdi.setAction(actionName, "EditSDI", "1");
				editsdi.setActionProperty(actionName, "sdcid", sdcid);
				editsdi.setActionProperty(actionName, "keyid1", keyCaracSoucheNow);
				editsdi.setActionProperty(actionName, "notes", tab_note[i]);
				editsdi.setActionProperty(actionName, "location", tab_location[i]);
				editsdi.setActionProperty(actionName, "caracsouchedate", tab_caracsouchedate[i]);
				action.processActionBlock(editsdi);

				addAttachment = new ActionBlock();
				for(int k = 0 ; k < TabUploadfile.length ; k++){

					Logger.logInfo("UploadCharterization","******CUSTOM INFO:  addAttachments START ****************** ");
					actionNameAtt = "addAttachments"+k;
					addAttachment.setAction(actionNameAtt, "AddSDIAttachment", "1");
					addAttachment.setActionProperty(actionNameAtt, "sdcid", sdcid);
					addAttachment.setActionProperty(actionNameAtt, "keyid1", keyCaracSoucheNow);
					addAttachment.setActionProperty(actionNameAtt, "filename", TabUploadfile[k]);
					addAttachment.setActionProperty(actionNameAtt, "type", "R");
					addAttachment.setActionProperty(actionNameAtt, "description", TabFileUploadfile[k]);

					Logger.logInfo("UploadCharterization","******CUSTOM INFO:  addAttachments END ****************** ");
				}
				if(addAttachment.getActionCount() >0 && !uploadfile.equals("")){
					action.processActionBlock(addAttachment);
					Logger.logInfo("UploadCharterization","******CUSTOM INFO: FINAL addAttachments ****************** ");
				}
				else{
					Logger.logInfo("UploadCharterization","******CUSTOM INFO:  No Attachments linked ****************** ");

				}
			}
		}
		Logger.logInfo("UploadCharterization","=================== END UploadCharterization ===================");

	}
	catch(Exception e) {
		Logger.logError("UploadCharterization",(new StringBuilder("Exception - ").append(e.getMessage())).toString());
		throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
	}
}
}

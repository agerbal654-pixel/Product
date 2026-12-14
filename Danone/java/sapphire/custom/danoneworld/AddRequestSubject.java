package sapphire.custom.danoneworld;
import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.StringUtil;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * <B>Description:</B> <BR>
 * Cette action permet d'ajouter des éléments dans une table de jointure custom (par exemple sur un bouton select and return d'une lookup) : 
 * <BR>
 * <BR>Variable globale à modifier directement dans l'action (fichier .java)
 * <BR> - <B>sNom_TableJointureCustom</B>  : Nom de la table oracle pour la jointure (exemple: u_scelledos)
 * <BR> - <B>sColumnJointureCustom_Principal</B> : Nom de la colonne pour l'identifiant du formulaire principal (exemple : u_scelleid)
 * <BR> - <B>sColumnJointureCustom_Selected</B> : Nom de la colonne des éléments sélectionnés (exemple : u_scelleid)
 * <BR> - <B>sSDCid</B> : Nom du SDCID (exemple : ScelleDos) 
 * <BR>
 * <BR>Paramètre de l'action (propertylist)
 * <BR> - INPUT <B>mainkey</B> (only One) : Identifiant de l'élément principal
 * <BR> - INPUT <B>selecteditems</B> (at least one): liste des indentifiants sélectionnés dans la lookup 
 * <BR> - OUPUT <B>closepopup</B> : script permettant de raffraichir si besoin la fenetre principale et de fermer la popup
 * 
 * 
 * 
 * @author Frédéric RABER
 * <BR>SPLIMS
 * @version  AddRequestSubject
 * <BR> Creation: 2012/02/07
 * 
 * 
 */

public class AddRequestSubject extends BaseAction {

	private ActionProcessor action;
	private QueryProcessor query;
	
	//info sur table de jointure custom (SDC qui fait le lien entre les elements)
	String sNom_TableJointureCustom="u_requestsubjet";
	String sColumnJointureCustom_Principal="requestid";
	//String sColumnJointureCustom_Selected="sampleid";
	String sSDCid="RequestSubjet";
	
	
	public void processAction(PropertyList props) throws SapphireException{
		try{

			Logger.logInfo("AddRequestSubject","=================== Start AddRequestSubject ===================");

			action = this.getActionProcessor();
			query = this.getQueryProcessor();
			StringBuffer sbSQL=null;
			
			Logger.logInfo("AddRequestSubject","******CUSTOM INFO:  action parameters info START ****************** ");
			Logger.logInfo("AddRequestSubject",new StringBuffer("******CUSTOM INFO: sNom_TableJointureCustom = ").append(sNom_TableJointureCustom).toString());
			Logger.logInfo("AddRequestSubject",new StringBuffer("******CUSTOM INFO: sSDCid = ").append(sSDCid).toString());
			Logger.logInfo("AddRequestSubject",new StringBuffer("******CUSTOM INFO: sColumnJointureCustom_Principal = ").append(sColumnJointureCustom_Principal).toString());
			//Logger.logInfo("AddRequestSubject",new StringBuffer("******CUSTOM INFO: sColumnJointureCustom_Selected = ").append(sColumnJointureCustom_Selected).toString());
			Logger.logInfo("AddRequestSubject","******CUSTOM INFO:  action parameters info END ****************** ");
			
			String sParamPrincipal = (String) props.getProperty("mainkey","");
			String sParamSelected = (String) props.getProperty("selecteditems","");
			String sColumnJointureCustom_Selected=(String) props.getProperty("fieldsubject","");
			
			Logger.logInfo("AddRequestSubject",new StringBuffer("******CUSTOM INFO: input  mainkey = ").append(sParamPrincipal).toString());
			Logger.logInfo("AddRequestSubject",new StringBuffer("******CUSTOM INFO: input  selecteditems = ").append(sParamSelected).toString());
			
			if (sParamPrincipal.equals("") || sParamSelected.equals("")) {
				//setError("Analyse ID not found");
				throw new SapphireException("Input property is not valid.");
			}

			String sParamSelectedTab[] = StringUtil.split(sParamSelected,";");

			for(int i=0; i<sParamSelectedTab.length; i++){
				sbSQL = new StringBuffer();
				//requete pour verifier si l'élément sélectionné n'est pas déjà lié à l'élément principal
				sbSQL.append(" SELECT * FROM ").append(sNom_TableJointureCustom).append(" ");
				sbSQL.append(" WHERE ").append(sColumnJointureCustom_Selected).append("='").append(sParamSelectedTab[i]).append("' ");
				sbSQL.append(" AND ").append(sColumnJointureCustom_Principal).append(" = '").append(sParamPrincipal).append("' ");

				DataSet dsCheckExistance = query.getSqlDataSet(sbSQL.toString());
				Logger.logInfo("AddRequestSubject",new StringBuffer("******CUSTOM INFO: dsCheckExistance = ").append(dsCheckExistance.getRowCount()).toString());
				dsCheckExistance.showData();

				if(dsCheckExistance.getRowCount()==0){

					String actionName = "AddCustomAction";
					ActionBlock addCustom = new ActionBlock();
					addCustom.setAction(actionName,"AddSDI","1");
					addCustom.setActionProperty(actionName,"sdcid", sSDCid);
					addCustom.setActionProperty(actionName,sColumnJointureCustom_Principal, sParamPrincipal);
					addCustom.setActionProperty(actionName,sColumnJointureCustom_Selected, sParamSelectedTab[i]);
					action.processActionBlock(addCustom);
				}

			}
			props.setProperty("closepopup","<script>try{top.window.opener.refreshMaintForm()}catch(exp){try{top.window.opener.refreshList()}catch(Excp){}} top.closePopupWindow();</script>");
			Logger.logInfo("AddRequestSubject","=================== End AddRequestSubject ===================");
		}
		catch(Exception e) {
			Logger.logError("AddRequestSubject",(new StringBuilder("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		

	}

}

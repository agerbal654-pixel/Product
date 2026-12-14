package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

/**
 * <p>Title:  Sample</p>
 * 
 * @version <BR>Company: SPLIMS
 * 			<BR>$Author: dsoares $
 *          <BR>$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/rules/User.java,v $
 *          <BR>$version: 1.0 $
 *          <BR>$Date: 2021/07/30 07:14:20 $
 */

public class User extends BaseSDCRules {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;
	
	public boolean requiresBeforeEditImage() {
		return true;
	}
	
	public void postAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{

	        info("----------------- RULES postAdd ON User START ----------------");

	        ap = this.getActionProcessor();
	        qp = this.getQueryProcessor();

	        //Get Primary info
	        DataSet dsPrimary = sdidata.getDataset("primary");
	        info("DataSet Primary : ");
	        dsPrimary.showData();

	        ActionBlock ab = new ActionBlock();
	        String ActionName = "EditSDI";

			ab.setAction(ActionName, "EditSDI", "1");
	        for(int i=0;i<dsPrimary.getRowCount();i++){

	        	String sSysuserid = dsPrimary.getValue(i, "sysuserid", "");
	            String sNameduserflag = dsPrimary.getValue(i, "nameduserflag", "");
	            String sSecuritydepartment = dsPrimary.getValue(i, "securitydepartment", "");
	            String sDefaultdepartment = dsPrimary.getValue(i, "defaultdepartment", "");
	            
	            info("----------------- RULES postAdd ON User START ----------------"+sNameduserflag);
	            info("----------------- RULES postAdd ON User START ----------------"+sSecuritydepartment);
	            info("----------------- RULES postAdd ON User START ----------------"+sDefaultdepartment);
	            
	            if(!sNameduserflag.equals('U')){
	                ab.setActionProperty(ActionName, "sdcid", "User");
	                ab.setActionProperty(ActionName,"keyid1", sSysuserid);
	                ab.setActionProperty(ActionName, "securitydepartment", sDefaultdepartment);
	                ab.setActionProperty(ActionName, "securityuser", sSysuserid);
	                ap.processActionBlock(ab);
	            }
	            
	           
	        }

		        info("----------------- RULES postAdd ON User END ----------------");
	            
	         
	    }
	
	public void postEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{
		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();
		
		info("----------------- RULES postEdit ON User START ----------------");
				
		// Récupération des champs de la SDC primary
		DataSet dsPrimary = sdidata.getDataset("primary");
		//dsPrimary.showData();

		// Récupération des champs de la SDC BeforeEdit
		DataSet dsInitialprimary = getBeforeEditImage().getDataset("primary");
		//dsInitialprimary.showData();
		
		
			
			String sDefaultdepartment = dsInitialprimary.getValue(0, "defaultdepartment", "");
			String sDefaultdepartmentAffter = dsPrimary.getValue(0, "defaultdepartment", "");
			
			info("----------------- sDefaultdepartment ----------------"+sDefaultdepartment);
			info("----------------- sDefaultdepartment ----------------"+sDefaultdepartmentAffter);
			
			if(!sDefaultdepartmentAffter.equals(sDefaultdepartment) && !sDefaultdepartmentAffter.equals("")){
				ActionBlock ab = new ActionBlock();
		        String ActionName = "EditSDI";

				ab.setAction(ActionName, "EditSDI", "1");
				

		        	String sSysuserid = dsPrimary.getValue(0, "sysuserid", "");
		            String sNameduserflag = dsPrimary.getValue(0, "nameduserflag", "");
		            String sSecuritydepartment = dsPrimary.getValue(0, "securitydepartment", "");
		            
		            info("----------------- RULES postAdd ON User START ----------------"+sNameduserflag);
		            info("----------------- RULES postAdd ON User START ----------------"+sSecuritydepartment);
		            info("----------------- RULES postAdd ON User START ----------------"+sDefaultdepartment);
		            
		            if(!sNameduserflag.equals('U')){
		                ab.setActionProperty(ActionName, "sdcid", "User");
		                ab.setActionProperty(ActionName,"keyid1", sSysuserid);
		                ab.setActionProperty(ActionName, "securitydepartment", sDefaultdepartmentAffter);
		                ap.processActionBlock(ab);
		            }
		            
		           
		        
				
			}
			
			
			info("----------------- RULES postEdit ON User START ----------------");
		
		
	}
	
	
	
	
	
	/**
     * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
     * @param String msg le message
     */
    final void info(String msg) {
        logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
    }
	
}
// FrontEnd Plus GUI for JAD
// DeCompiled : Shiva_DeleteSDI.class
/*
 * RAF:
 * 	- S'assurer que la suppression par table au lieu de sdcid fonctionne bien !
 */
package sapphire.custom.danoneworld;

import java.util.HashMap;
import sapphire.accessor.*;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class Shiva_DeleteSDI extends BaseAction
{
    public Shiva_DeleteSDI()
    { super(); }
    
    public int processAction(String actionid, String actionversionid, HashMap properties)
    {
        ActionProcessor ap = getActionProcessor();
        QueryProcessor qp = getQueryProcessor();
        HashMap hashprop = new HashMap();
        String sdcPrincipal = (String)properties.get("sdcPrincipal"); 	// "Strain" or "Starter" 
        String colonne[] = ((String)properties.get("colonne")).split(";"); 
        String sdiPrincipal[] = ((String)properties.get("keyid1")).split(";");
        String sdcLiee[] = ((String)properties.get("sdcLiee")).split(";");
        String tabLiee[] = ((String)properties.get("tabLiee")).split(";");
        DataSet dataSet = null;
        if (sdcLiee.length != tabLiee.length || sdcLiee.length != colonne.length) {            
            this.setError("Error occured during the deletion. Please contact your administrator.");
            logError(">> Error in Action [Shiva_DeleteSDI] ! Settings for action is not correct. "+sdcLiee.length+" items for \"sdcLie\", "+tabLiee.length+" items for \"tabLiee\" and "+colonne.length+" items for \"colonne\".");
            return FAILURE;
        }        	
        for(int i = 0; i < sdcLiee.length; i++)
        {        
	        for(int j = 0; j < sdiPrincipal.length; j++)
	        {
	        	String elementASupprimer = "";
	        	if (sdcLiee[i].equalsIgnoreCase("Filiation")) {
	        		dataSet = qp.getSqlDataSet("select u_filiationid from u_filiation where childstrainid = '" + sdiPrincipal[j]+ "' or parentstrainid = '" + sdiPrincipal[j] + "'"
	        				+ " or childstarterid = '" + sdiPrincipal[j]+ "' or parentstarterid = '" + sdiPrincipal[j] + "'");
	        		elementASupprimer = dataSet.getColumnValues("u_filiationid", ";");
	        	}
	        	/*	        	 
	        	 else if (sdcLiee[i].equalsIgnoreCase("LocContent")) { 
	        		dataSet = qp.getSqlDataSet("select s_loccontentid from s_loccontent where contsdcid='" + sdcPrincipal + "' " + "and contkeyid1='" + sdiPrincipal[j] + "'");
	        		elementASupprimer = dataSet.getColumnValues("s_loccontentid", ";");
		        }
	        	else if (sdcLiee[i].equalsIgnoreCase("Support")) {
	        		dataSet = qp.getSqlDataSet("select u_supportid from u_support where sourcesdc='" + sdcPrincipal + "' " + "and sourcekeyid1='" + sdiPrincipal[j] + "'");
	        		elementASupprimer = dataSet.getColumnValues("u_supportid", ";");
	        	}
	        	*/
	        	else if (sdcLiee[i].equalsIgnoreCase("Patent")) {
	        		dataSet = qp.getSqlDataSet("select u_patentid from u_patentu_strain where u_strainid='" + sdiPrincipal[j] + "'");
	        		elementASupprimer = dataSet.getColumnValues("u_patentid", ";");
		        }
	        	else {
	               dataSet = qp.getSqlDataSet("select " + tabLiee[i] + "id " + "from " + tabLiee[i] + " where " + colonne[i] + "='" + sdiPrincipal[j] + "'");
	               elementASupprimer = dataSet.getColumnValues(tabLiee[i] + "id", ";");	
	        	}
	        	//
	            if(elementASupprimer != null && !elementASupprimer.equals(""))
	            	try {
	            		hashprop.clear();
	            		ActionBlock ab = new ActionBlock();
		            	if (sdcLiee[i].equalsIgnoreCase("Patent")) {	                
			                ab.setAction("deleteLinkedElt", "DeleteSDIDetail", "1");
			                hashprop.put("sdcid", "Patent");
			                hashprop.put("keyid1", elementASupprimer);
			                hashprop.put("linkid", "StrainPatent");
			                hashprop.put("u_strainid", sdiPrincipal[j]);			                		                            	
		            	}
		            	else  {
		                    ab.setAction("deleteLinkedElt", "DeleteSDI", "1");
			                hashprop.put("sdcid", sdcLiee[i]);
			                hashprop.put("keyid1", elementASupprimer);
		                }
		            	ab.setActionProperties("deleteLinkedElt",hashprop);
		            	ap.processActionBlock(ab);		            		
	            	}	            
	                catch(ActionException e) {
	                	this.setError("Error occured during the deletion. Please contact your administrator.");
	                    logError(">> Error in Action [Shiva_DeleteSDI] = ["+e.getMessage()+"]");
	                    return FAILURE;
	                }                
	        }
        }
        // Suppression du principal  
        try
        {
        	ActionBlock ab = new ActionBlock();
            ab.setAction("DeletePrincipal", "DeleteSDI", "1");
            ab.setActionProperty("DeletePrincipal", "sdcid", sdcPrincipal);
            ab.setActionProperty("DeletePrincipal", "keyid1", (String)properties.get("keyid1"));
            ap.processActionBlock(ab);
        }
        catch(ActionException e)
        {
        	this.setError("Error occured during the deletion. Please contact your administrator.");
            logError(">> Error in Action [Shiva_DeleteSDI] = ["+e.getMessage()+"]");
            return FAILURE ;
        }        
        return SUCCESS;
    }
}

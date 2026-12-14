// FrontEnd Plus GUI for JAD
// DeCompiled : CascadedDeletion.class
/*
 * Objet:
 * 	Permet de supprimer physiquement dans la base tous les éléments liés à la suppression d'un éléments de base.
 *  Cela concernera uniquement les données inscrites dans trois SDC:
 *  	- Samples 
 *  	- Loccontent
 *  	- Support
 *  Les données liées aux expériences et taches ne sont pas supprimées
 * RAF:
 * 	- S'assurer que la suppression par table au lieu de sdcid fonctionne bien !
 */
package sapphire.custom.danoneworld;

import java.util.HashMap;
import sapphire.accessor.*;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class CascadedDeletion extends BaseAction
{    
    public int processAction(String actionid, String actionversionid, HashMap properties)
    {
        ActionProcessor ap = getActionProcessor();
        QueryProcessor qp = getQueryProcessor();
        String sdi[] = ((String)properties.get("Sdiitem")).split(";");
        String sdcid = (String)properties.get("sdcid");
        DataSet ds1 = null;
        DataSet ds2 = null;
        ActionBlock ab = null;
        int res = 0;
        try {
	        for(int i = 0; i < sdi.length; i++)
		    {        
	        	this.logTrace(">> INFO in CascadedDeletion.processAction : Processing element ["+sdi[i]+"]");
		        // Execution de la requete hierarchique
	        	ds1 = qp.getSqlDataSet("select level, lc.S_LOCCONTENTID, lc.CONTKEYID1, lc.CONTSDCID, lc.LOCKEYID1, lc.LOCSDCID, lc.U_SAMPLEID "
									+ " from s_loccontent lc"
									+ " where lc.LOCKEYID1 = '"+sdi[i]+"' and lc.LOCSDCID = '"+sdcid+"'"
									+ " union"
									+ " select level, lc.S_LOCCONTENTID, lc.CONTKEYID1, lc.CONTSDCID, lc.LOCKEYID1, lc.LOCSDCID, lc.U_SAMPLEID"
									+ " from s_loccontent lc"
									+ " connect by prior lc.LOCKEYID1 = lc.CONTKEYID1"
									+ " start with lc.CONTKEYID1 = '"+sdi[i]+"' and lc.CONTSDCID = '"+sdcid+"'");
		       
	        	for (int j =0; j < ds1.getRowCount(); j++)
	        	{
	        		String CurSamp = ds1.getString(j, "U_SAMPLEID", "");
	        		if (CurSamp.equals("")) {
	        			CurSamp = ds1.getString(j, "CONTKEYID1", "");
	        		}
	        		if (!(CurSamp.equals(""))) {
	        			// requete permettant de savoir si il y a une ou plusieurs instances de l'objet sur le Main support ( => suppression ou pas dans la SDC support)
		        		ds2 = qp.getSqlDataSet("select sa.U_ENTITYKEYID1, sa.U_ENTITYSDC, sa.U_MAINHOLDERKEYID1, sa.U_MAINHOLDERSDC"
		        							   + " from s_sample sa"
		        							   + " where (sa.U_ENTITYKEYID1, sa.U_ENTITYSDC, sa.U_MAINHOLDERKEYID1, sa.U_MAINHOLDERSDC) "
		        							   + "					in (select sa.U_ENTITYKEYID1, sa.U_ENTITYSDC, sa.U_MAINHOLDERKEYID1, sa.U_MAINHOLDERSDC "
		        							   + " 						from s_sample sa "
		        							   + " 					 	where sa.S_SAMPLEID = '"+CurSamp+"')" 
		        							   + " group by sa.U_ENTITYKEYID1, sa.U_ENTITYSDC, sa.U_MAINHOLDERKEYID1, sa.U_MAINHOLDERSDC"
		        							   + " having count(1) < 2");
		        		// il n'y a q'une instance => donc il faut supprimer le SDI dans la SDC Support...  
		        		if (ds2.getRowCount() == 1) {
		        			res = qp.execSQL("delete u_support su "
			        			+ " where  su.SOURCEKEYID1 = '"+ds2.getString(0,"U_ENTITYKEYID1","")+"'"
			        			+ " and su.SOURCESDC = '"+ds2.getString(0,"U_ENTITYSDC","")+"'"
			        			+ " and su.SUPPORTKEYID1 = '"+ds2.getString(0,"U_MAINHOLDERKEYID1","")+"'"
			        			+ " and su.SUPPORTSDC = '"+ds2.getString(0,"U_MAINHOLDERSDC","")+"'");
		        			if (res != 1) {
		            			throw new ClassNotFoundException("Error during execution of \"execSQL\" " + qp.getLastErrorMessage());
		        			}
		        		}
		        		// suppression du sample
		            	ab = new ActionBlock();
		                ab.setAction("DeleteSample", "DeleteSDI", "1");
		                ab.setActionProperty("DeleteSample", "sdcid", "Sample");
		                ab.setActionProperty("DeleteSample", "keyid1", CurSamp);
		                ap.processActionBlock(ab);		        		
	        		}
	        		// suppression de l'entrée dans loccontent
        			res = qp.execSQL("delete S_LOCCONTENT  where  S_LOCCONTENTID = '"+ds1.getString(j,"S_LOCCONTENTID","")+"'");
	        		if (res != 1) 
	            		throw new ClassNotFoundException("Error during execution of \"execSQL\" " + qp.getLastErrorMessage());	
	        	}
		     }
        }     
        catch(Exception e)
        {
        	this.setError("Error occured during the deletion. Please contact your administrator.");
            logError(">> Error in Action [CascadedDeletion] = ["+e.getMessage()+"]");
            return FAILURE ;
        }        
        return SUCCESS;
    }
}

package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

/**
 * Cette Business Rule permet de créer l'identifiant des GMO (OGM) par rapport au prefixe associé
 * au genre, à l'espèce et éventuellement à la sous-espèce de l'OGM
 * @author Aurélien Barjou
 */
public class GMO extends BaseSDCRules {
	
	
	public void preAdd(SDIData sdidata, PropertyList propertylist)
    throws SapphireException
    {
		String gmoid = "";
		String message = "";
	    QueryProcessor qp = getQueryProcessor();
	    DataSet gmoData = sdidata.getDataset("primary");
	    String strain = gmoData.getString(0, "strainid","");	    
	    gmoData.showData();
	    
	    if (gmoData.getString(0, "createtool","").equalsIgnoreCase("DataMigration")) {
	    	gmoid = gmoData.getString(0, "u_gmoid", "");
		} else {
			if (!(strain.trim()).equals("")) {
		        DataSet strainData = qp.getSqlDataSet("select genus, species, subspecies from u_strain where u_strainid='" + strain + "'");
		        String genus = strainData.getString(0, "genus");
		        String species = strainData.getString(0, "species");
		        String subspecies = strainData.getString(0, "subspecies", "");
		        String query = "";
		        if(!subspecies.equals(""))
		            query = "select u_prefixid from u_prefix where genus='" + genus + "' " + "and species='" + species + "' " + "and subspecies='" + subspecies + "' " + "and prefixtype='GMO'";
		        else
		            query = "select u_prefixid from u_prefix where genus='" + genus + "' " + "and species='" + species + "' " + "and subspecies is null " + "and prefixtype='GMO'";
		        DataSet prefixData = qp.getSqlDataSet(query);
		        String prefix = prefixData.getString(0, "u_prefixid");
		        if(prefix == null)
		        {	            
		            if(!subspecies.equals(""))
		                message = "<br><br><b>There is no prefix of type GMO for the genus, species and subspecies selected</b><br><br>";
		            else
		                message = "<br><br><b>There is no prefix of type GMO for the genus and species selected</b><br><br>";
		            throw new SapphireException(message);
		        }
		        DataSet allGMOs = qp.getSqlDataSet("select u_gmoid from u_gmo where u_gmoid like '" + prefix + "%'" + "order by u_gmoid desc");
		        int i = 0;
		        String lastGMO;
		        for(lastGMO = ""; !lastGMO.matches(prefix + "_[0-9][0-9][0-9][0-9]") && i < allGMOs.getRowCount(); i++)
		            lastGMO = allGMOs.getString(i, "u_gmoid");
		        
		        if(!lastGMO.equals(""))
		        {
		            Integer chrono = new Integer(Integer.parseInt(lastGMO.substring(4)) + 10001);
		            gmoid = prefix + "_" + chrono.toString().substring(1);
		        } else
		        {
		            gmoid = prefix + "_0001";
		        }
		    } else {
		    	gmoid = gmoData.getString(0, "u_gmoid", "");
		    	if ((gmoid.trim()).equals("")) {
		            message = "<br><br><b>If you don't select a strain you must manualy affect a new ID for the GMO</b><br><br>";
		            throw new SapphireException(message);        		
		    	}
		    }
		}  

		/*if (!(strain.trim()).equals("")) {
	        DataSet strainData = qp.getSqlDataSet("select genus, species, subspecies from u_strain where u_strainid='" + strain + "'");
	        String genus = strainData.getString(0, "genus");
	        String species = strainData.getString(0, "species");
	        String subspecies = strainData.getString(0, "subspecies", "");
	        String query = "";
	        if(!subspecies.equals(""))
	            query = "select u_prefixid from u_prefix where genus='" + genus + "' " + "and species='" + species + "' " + "and subspecies='" + subspecies + "' " + "and prefixtype='GMO'";
	        else
	            query = "select u_prefixid from u_prefix where genus='" + genus + "' " + "and species='" + species + "' " + "and subspecies is null " + "and prefixtype='GMO'";
	        DataSet prefixData = qp.getSqlDataSet(query);
	        String prefix = prefixData.getString(0, "u_prefixid");
	        if(prefix == null)
	        {	            
	            if(!subspecies.equals(""))
	                message = "<br><br><b>There is no prefix of type GMO for the genus, species and subspecies selected</b><br><br>";
	            else
	                message = "<br><br><b>There is no prefix of type GMO for the genus and species selected</b><br><br>";
	            throw new SapphireException(message);
	        }
	        DataSet allGMOs = qp.getSqlDataSet("select u_gmoid from u_gmo where u_gmoid like '" + prefix + "%'" + "order by u_gmoid desc");
	        int i = 0;
	        String lastGMO;
	        for(lastGMO = ""; !lastGMO.matches(prefix + "_[0-9][0-9][0-9][0-9]") && i < allGMOs.getRowCount(); i++)
	            lastGMO = allGMOs.getString(i, "u_gmoid");
	        
	        if(!lastGMO.equals(""))
	        {
	            Integer chrono = new Integer(Integer.parseInt(lastGMO.substring(4)) + 10001);
	            gmoid = prefix + "_" + chrono.toString().substring(1);
	        } else
	        {
	            gmoid = prefix + "_0001";
	        }
	    } else {
	    	gmoid = gmoData.getString(0, "u_gmoid", "");
	    	if ((gmoid.trim()).equals("")) {
	            message = "<br><br><b>If you don't select a strain you must manualy affect a new ID for the GMO</b><br><br>";
	            throw new SapphireException(message);        		
	    	}
	    }*/
	    
	    gmoData.setString(0, "u_gmoid", gmoid);
	}
}
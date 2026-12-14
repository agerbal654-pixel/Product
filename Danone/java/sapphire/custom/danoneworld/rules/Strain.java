package sapphire.custom.danoneworld.rules;

import java.text.DecimalFormat;

import com.labvantage.sapphire.actions.automation.AddToDoListEntry;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

/**
 * Cette Business Rule permet de cr�er l'identifiant des Strains (souches) par rapport au prefixe associ�
 * au genre, � l'esp�ce et �ventuellement � la sous-esp�ce de la souche.
 * @author Aur�lien Barjou
 */
public class Strain extends BaseSDCRules {



    public void preAdd(SDIData sdidata, PropertyList propertylist)
            throws SapphireException
    {

        QueryProcessor qp = getQueryProcessor();
        DataSet strainData = sdidata.getDataset("primary");
        strainData.showData();

        if (!strainData.getValue(0, "createtool", "").equalsIgnoreCase("DataMigration")) {


            DecimalFormat df=new DecimalFormat("0000");
            String genus = strainData.getString(0, "genus");
            String species = strainData.getString(0, "species");
            String subspecies = strainData.getString(0, "subspecies", "");
            String query = "";
            if(!subspecies.equals(""))
                query = "select u_prefixid from u_prefix where genus='" + genus + "' " + "and species='" + species + "' " + "and subspecies='" + subspecies + "' " + "and prefixtype='Strain'";
            else
                query = "select u_prefixid from u_prefix where genus='" + genus + "' " + "and species='" + species + "' " + "and subspecies is null " + "and prefixtype='Strain'";
    	/* Mantis 28473
        query = "select u_prefixid from u_prefix where genus='" + genus + "' " + "and species='" + species + "' " + "and prefixtype='Strain'";
       */
            DataSet prefixData = qp.getSqlDataSet(query);
            String prefix = prefixData.getString(0, "u_prefixid");
            if(prefix == null)
            {
                String message = "";
                if(!subspecies.equals(""))
                    message = "<br><br><b>There is no prefix of type Strain for the genus, species and subspecies selected</b><br><br>";
                else
                    message = "<br><br><b>There is no prefix of type Strain for the genus and species selected</b><br><br>";
                throw new SapphireException(message);
            }

       /*String sql = "SELECT '"+prefix+"_'||LPAD(isnull(MAX(TO_NUMBER(SUBSTR(u_strainid,5))),0)+1,4,'0') as newstrainid FROM U_STRAIN \n"
       + "WHERE u_strainid LIKE '"+prefix+"\\_%' ESCAPE '\\' \n"
       + "AND owa_pattern.amatch(u_strainid,1,'^"+prefix+"_\\d{4}$',NULL) > 0 ";*/

            StringBuffer sbSQL=new StringBuffer("SELECT ISNULL(MAX(u_strainid),'").append(prefix).append("_0000') as newstrainid ")
                    .append(" FROM u_strain ")
                    .append(" WHERE u_strainid LIKE '").append(prefix).append("\\_%' ESCAPE '\\' ");

            DataSet allStrains = qp.getSqlDataSet(sbSQL.toString());
            Logger.logInfo("*******************************CUST_INFO : Dataset allStrains :");
            allStrains.showData();

            String sNumSeq=allStrains.getString(0, "newstrainid").substring(prefix.length()+1,allStrains.getString(0, "newstrainid").length());
            Logger.logInfo("CUSTOM INFO newstrainid "+new StringBuffer(prefix).append("_").append(df.format(Integer.parseInt(sNumSeq)+1)).toString());
            strainData.setString(0, "u_strainid", new StringBuffer(prefix).append("_").append(df.format(Integer.parseInt(sNumSeq)+1)).toString());//allStrains.getString(0, "newstrainid"));
            Logger.logInfo("CUSTOM INFO strainData ");
            strainData.showData();

        }

    }
}
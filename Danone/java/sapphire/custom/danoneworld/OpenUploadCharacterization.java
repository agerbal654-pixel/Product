package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.accessor.TranslationProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
import sapphire.util.ActionBlock;

/**
 * <B>Description:</B> <BR>
 * 				Check if strains are already linked to a characterization or not
 * 				If it does, the LIMS opens an Edit maint form on the characterization to update files
 * 				If it doens't, the LIMS opens an Add maint form to add a characterization to update files
 * <BR>Paramètre de l'action (propertylist)
 * <BR> - INPUT <B>strainid</B> (at least one): Identifiant des souches (strains) selectionnees
 * <BR> - OUTPUT <B>nextURL</B> Page to open in Add or Edit mode
 *
 * @Page: StrainList
 * @author Sylvette Grandino
 * <BR>SPLIMS Support - Ticket FR3408
 * @version  OpenUploadCharterization
 * <BR> Creation: 2013/07/18
 *
 */


public class OpenUploadCharacterization extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;


	public void processAction(PropertyList props) throws SapphireException{

		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();

		try
		{
			Logger.logInfo("OpenUploadCharacterization","=================== Start OpenUploadCharacterization ===================");

			String strainid = (String)props.getProperty("strainid", "");
			String caracterisation = (String)props.getProperty("caracterisation", "");

			Logger.logInfo("OpenUploadCharacterization","******CUSTOM INFO:  Open the right page according to this condition: if strains are already linked to a characterization or not ****************** ");

			StringBuffer sql_caracsoucheids = new StringBuffer();
			sql_caracsoucheids.append("SELECT u_caracsoucheid FROM u_strain ");
			sql_caracsoucheids.append("JOIN u_caracsouche ON u_caracsouche.strainid=u_strain.u_strainid ");
			sql_caracsoucheids.append("WHERE caracterisation='"+caracterisation+"' ");
			sql_caracsoucheids.append("and u_strain.u_strainid IN ('");
			sql_caracsoucheids.append(strainid.replaceAll(";", "','"));
			sql_caracsoucheids.append("') ");

			DataSet ds_caracsoucheids = qp.getSqlDataSet(sql_caracsoucheids.toString());
			if(Logger.isDebugEnabled()){
				Logger.logDebug("OpenUploadCharacterization", "ds_caracsoucheids");
				ds_caracsoucheids.showData();
			}

			String nextURL = "";

			if( ds_caracsoucheids.getRowCount() == 0 )
			{
				nextURL = new StringBuffer("rc?command=page&page=UploadChartMaint&mode=Add&sdcid=CaracSouche&charact=").append(caracterisation).append("&parentstrain=").append(strainid).toString();
				Logger.logInfo("OpenUploadCharacterization","******CUSTOM INFO:  Add Mode - nextURL ="+nextURL+" ****************** ");

			}
			else
			{
				nextURL = new StringBuffer("rc?command=page&page=UploadChartMaint2&mode=Edit&parentstrain=").append(strainid).append("&keyid1=").append(ds_caracsoucheids.getColumnValues("u_caracsoucheid", ";")).append("&sdcid=CaracSouche&charact=").append(caracterisation).toString();
				Logger.logInfo("OpenUploadCharacterization","******CUSTOM INFO:  Edit Mode - nextURL ="+nextURL+" ****************** ");
			}

			props.setProperty("nexturl",nextURL);
			Logger.logInfo("OpenUploadCharacterization","=================== END OpenUploadCharacterization ===================");

		}
		catch(Exception e) {
			Logger.logError("OpenUploadCharacterization",(new StringBuilder("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
	}
}

package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * Ajoute une ligne dans la sdc GroupItem qui est une table de jointure entre un Groupe et un samplePoint
 * u_sdcid et u_groupid sont les infos emanant du group
 * u_keyid1 est la cle du samplePoint; ils peuvent être separer par ';'
 * @author Jaona
 *
 */
public class AddPointGroupItem extends BaseAction{

	QueryProcessor qp = null;
	ActionProcessor ap = null;

	public void processAction(PropertyList props) throws SapphireException{

		try{

			Logger.logInfo("***** CUST_SPLIMS: Action AddGroupItem start...");

			//INPUT PROPERTIES
			String sdcid = props.getProperty("sdcid");
			if(sdcid==null){
				setError("The SDCid is null");
			}
			String u_sdcid = props.getProperty("u_sdcid");
			if(u_sdcid==null){
				setError("The u_sdcid is null");
			}

			String u_groupid = props.getProperty("u_groupid");
			if(u_groupid==null){
				setError("The u_groupid is null");
			}

			String u_keyid1 = props.getProperty("u_keyid1");
			if(u_keyid1==null){
				setError("The u_keyid1 is null");
			}

			//OPEN CONNECTION
			qp = this.getQueryProcessor();
			ap = this.getActionProcessor();

			Logger.logInfo(new StringBuilder("***** CUST_SPLIMS: u_keyid1 ").append(u_keyid1).toString());
			Logger.logInfo(new StringBuilder("***** CUST_SPLIMS: u_sdcid ").append(u_sdcid).toString());
			Logger.logInfo(new StringBuilder("***** CUST_SPLIMS: u_keyid1 ").append(u_keyid1).toString());
			String [] tabu_keyid1=u_keyid1.split(";");

			for (String u_keyid1Courant: tabu_keyid1) {
				ActionBlock ab = new ActionBlock();

				ab.setAction("addPlanAnalysis", "AddSDI", "1");
				ab.setActionProperty("addPlanAnalysis", "sdcid", sdcid);
				ab.setActionProperty("addPlanAnalysis", "u_sdcid", u_sdcid);
				ab.setActionProperty("addPlanAnalysis", "u_groupid",u_groupid );
				ab.setActionProperty("addPlanAnalysis", "u_keyid1", u_keyid1Courant);

				ap.processActionBlock(ab);

			}


		}
		catch(SapphireException e){
			Logger.logError(new StringBuilder("***** SPLIMS : Sapphire Exception = ").append(e.getMessage()).toString());
			throw new SapphireException(e.getMessage());
		}
		catch(Exception e){
			throw new SapphireException(e.getMessage());
		}

		Logger.logInfo("***** CUST_SPLIMS: Action AddGroupItem end ...");

	}
}
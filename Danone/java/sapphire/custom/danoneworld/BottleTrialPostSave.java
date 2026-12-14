package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * Projet Danone World
 *
 *
 * @author Bader HAMIDOUCHE
 * <BR>SPLIMS LabVantage
 * @version BottleTrialPostSave.java
 * <BR> Creation: 11/18/2014
 */

public class BottleTrialPostSave extends BaseAction{


    public void processAction(PropertyList props) throws SapphireException{

        Logger.logInfo("-----------------DEBUT ACTION : BottleTrialPostSave-------------------");


        String trial = props.getProperty("keyid1");

        String auditactivity = props.getProperty("auditactivity");

        if (auditactivity.equals(getTranslationProcessor().translate("Next")) || auditactivity.equals(getTranslationProcessor().translate("Previous"))) {

        	StringBuilder sqlPilotRequest = new StringBuilder("");
            sqlPilotRequest.append("select pr.CADFLAG, PR.CAEFLAG, pr.PRINTING3DFLAG, PR.INJECTIONFLAG, PR.BLOWINGFLAG, PR.CAPFLAG, PR.BOTTLEFLAG, PR.PALLETFLAG, PR.EXPEDITIONFLAG,  pr.analysisrequestflag, rq.s_requestid  ");
            sqlPilotRequest.append("from u_pilotrequest PR ");
            sqlPilotRequest.append("left join u_BottleTrial BOT on BOT.PILOTREQUESTID = PR.U_PILOTREQUESTID ")
            .append(" left join s_request rq on rq.u_pilotrequestid = pr.u_pilotrequestid ");
            sqlPilotRequest.append("where BOT.U_BOTTLETRIALID = '").append(trial).append("' ");

            DataSet dsPilotRequest = this.getQueryProcessor().getSqlDataSet(sqlPilotRequest.toString());
            Logger.logDebug( this.getClass().getSimpleName(), "dsPilotRequest :"+dsPilotRequest.getRowCount() );
            Logger.logDebug( this.getClass().getSimpleName(), dsPilotRequest );

			String sPilotRequest = trial.substring(0, trial.length() - 4);

            if (dsPilotRequest.getRowCount() > 0) {

            	if (props.getProperty("auditactivity").equals(getTranslationProcessor().translate("Next"))) {

                	if (dsPilotRequest.getValue(0, "PALLETFLAG").equals("Y")) {
        				displayNextPage("PalletTrialMaint&sdcid=PalletTrial",sPilotRequest, "-PAL", props);
        			} else if (dsPilotRequest.getValue(0, "EXPEDITIONFLAG").equals("Y")) {
        				displayNextPage("ExpeTrialMaint&sdcid=ExpeTrial", sPilotRequest, "-EXP", props);
        			}else if (dsPilotRequest.getValue(0, "analysisrequestflag", "").equals("Y")) {
        				displayNextPage("AnalysisRequestMaintWiz", dsPilotRequest.getValue(0, "s_requestid", "")+"&sdcid=Request", "", props);
        			}else {
        				displayNextPage("PilotRequestMaint&sdcid=PilotRequest", sPilotRequest, "", props);
        			}

            	} else if (props.getProperty("auditactivity").equals(getTranslationProcessor().translate("Previous"))) {

            		if (dsPilotRequest.getValue(0, "CAPFLAG").equals("Y")) {
    					displayNextPage("CapTrialMaint&sdcid=CapTrial", sPilotRequest, "-CAP", props);
    				} else if (dsPilotRequest.getValue(0, "BLOWINGFLAG").equals("Y")) {
    					displayNextPage("BlowingTrialMaint&sdcid=BlowingTrial", sPilotRequest, "-BLO", props);
    				}else if(dsPilotRequest.getValue(0, "PRINTING3DFLAG").equals("Y")){
						displayNextPage("Printing3DMaint&sdcid=Printing3D", sPilotRequest,"-PRI",  props);
					} else if (dsPilotRequest.getValue(0, "INJECTIONFLAG").equals("Y")) {
    					displayNextPage("InjctionTrialMaint&sdcid=InjctionTrial", sPilotRequest, "-INJ", props);
    				}else if (dsPilotRequest.getValue(0, "CAEFLAG").equals("Y")) {
						displayNextPage("CAETrialMaint&sdcid=CAE", sPilotRequest, "-CAE", props);
					}else if (dsPilotRequest.getValue(0, "CADFLAG").equals("Y")) {
						displayNextPage("CADTrialMaint&sdcid=CAD", sPilotRequest, "-CAD", props);
					} else  {

    					displayNextPage("PilotRequestAddMaint&sdcid=PilotRequest", sPilotRequest, "", props);

    				}
            	}
            }

        }else{
        	props.setProperty("message", "Operation Successful");
        }

        Logger.logInfo("-----------------FIN ACTION : BottleTrialPostSave-------------------");

    }

	/**
	 *
	 * @param page
	 * @param keyid1
	 * @param suffixe
	 * @param props
	 */
	private void displayNextPage(String page, String keyid1, String suffixe, PropertyList props) {

		Logger.logInfo("-----------------DEBUT METHODE : displayNextPage-------------------");

		String output = "Operation Successful<script>top.window.open('rc?command=page&page="+page+"&keyid1="+keyid1+suffixe+"', '_self');</script>";
		props.setProperty("message", output);

		Logger.logInfo("-----------------FIN METHODE : displayNextPage-------------------");
	}

}

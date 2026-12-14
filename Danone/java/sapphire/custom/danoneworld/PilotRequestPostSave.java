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
 * @version PilotRequestPostSave.java
 * <BR> Creation: 11/18/2014
 */

public class PilotRequestPostSave extends BaseAction{


    public void processAction(PropertyList properties) throws SapphireException{

        Logger.logInfo("-----------------DEBUT ACTION : PilotRequestPostSave-------------------");

        String pilotRequest = properties.getProperty("keyid1");
        //String outputMessage = properties.getProperty("message");


        Logger.logInfo("keyid1: "+ pilotRequest);

        displayTrial(pilotRequest, properties);

        Logger.logInfo("-----------------FIN ACTION : PilotRequestPostSave-------------------");

    }

    /**
     *
     * @param sPilotRequest
     * @throws SapphireException
     */
    private void displayTrial(String sPilotRequest, PropertyList props) throws SapphireException {

    	Logger.logInfo("-----------------DEBUT METHODE : displayTrial-------------------");


        StringBuilder sqlPilotRequest = new StringBuilder("");
        sqlPilotRequest.append("select pr.CADFLAG, PR.CAEFLAG, pr.PRINTING3DFLAG, PR.INJECTIONFLAG, PR.BLOWINGFLAG, PR.CAPFLAG, PR.BOTTLEFLAG, PR.PALLETFLAG, PR.EXPEDITIONFLAG,  pr.analysisrequestflag, rq.s_requestid ");
        sqlPilotRequest.append("from u_pilotrequest PR left join s_request rq on rq.u_pilotrequestid = pr.u_pilotrequestid ");
        sqlPilotRequest.append("where pr.u_pilotrequestid = '").append(sPilotRequest).append("' ");

        DataSet dsPilotRequest = this.getQueryProcessor().getSqlDataSet(sqlPilotRequest.toString());
        Logger.logDebug( this.getClass().getSimpleName(), "dsPilotRequest :"+dsPilotRequest.getRowCount() );
        Logger.logDebug( this.getClass().getSimpleName(), dsPilotRequest );
        if (dsPilotRequest.getRowCount() > 0) {
			if (dsPilotRequest.getValue(0, "CADFLAG").equals("Y")) {
				displayNextPage(sPilotRequest+"-CAD", "CADTrialMaint&sdcid=CAD",  props);
			} else if (dsPilotRequest.getValue(0, "CAEFLAG").equals("Y")) {
				displayNextPage(sPilotRequest+"-CAE", "CAETrialMaint&sdcid=CAE", props);
			}else if (dsPilotRequest.getValue(0, "INJECTIONFLAG").equals("Y")) {
            	displayNextPage(sPilotRequest+"-INJ", "InjctionTrialMaint&sdcid=InjctionTrial",  props);
			}else if(dsPilotRequest.getValue(0, "PRINTING3DFLAG").equals("Y")){
				displayNextPage(sPilotRequest+"-PRI", "Printing3DMaint&sdcid=Printing3D",  props);
			}else if (dsPilotRequest.getValue(0, "BLOWINGFLAG").equals("Y")) {
				displayNextPage(sPilotRequest+"-BLO", "BlowingTrialMaint&sdcid=BlowingTrial", props);
			} else if (dsPilotRequest.getValue(0, "CAPFLAG").equals("Y")) {
				displayNextPage(sPilotRequest+"-CAP", "CapTrialMaint&sdcid=CapTrial", props);
			} else if (dsPilotRequest.getValue(0, "BOTTLEFLAG").equals("Y")) {
				displayNextPage(sPilotRequest+"-BOT", "BottleTrialMaint&sdcid=BottleTrial",  props);
			} else if (dsPilotRequest.getValue(0, "PALLETFLAG").equals("Y")) {
				displayNextPage(sPilotRequest+"-PAL", "PalletTrialMaint&sdcid=PalletTrial",  props);
			} else if (dsPilotRequest.getValue(0, "EXPEDITIONFLAG").equals("Y")) {
				displayNextPage(sPilotRequest+"-EXP", "ExpeTrialMaint&sdcid=ExpeTrial",  props);
			} else if (dsPilotRequest.getValue(0, "analysisrequestflag").equals("Y")) {
				displayNextPage(dsPilotRequest.getValue(0, "s_requestid")+"&sdcid=Request", "AnalysisRequestMaintWiz",  props);
			}

        }

        Logger.logInfo("-----------------FIN METHODE : displayTrial---------------");

    }


	/**
	 *
	 * @param //request
	 * @param page
	 * @param //suffixe
	 * @param props
	 */
	private void displayNextPage(String keyid1, String page, PropertyList props) {

		Logger.logInfo("-----------------DEBUT METHODE : displayNextPage-------------------");

		String output = "Operation Successful<script>top.window.open('rc?command=page&page=" + page + "&keyid1=" + keyid1 + "', '_self');</script>";
		props.setProperty("message", output);

		Logger.logInfo("-----------------FIN METHODE : displayNextPage-------------------");
	}
	
}

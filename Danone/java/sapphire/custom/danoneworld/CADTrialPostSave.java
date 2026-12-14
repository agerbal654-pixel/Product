package sapphire.custom.danoneworld;/*
* Copyright (c) 2010 LabVantage. All rights reserved.
* This software and documentation is the confidential and proprietary
* information of LabVantage. ("Confidential Information").
* You shall not disclose such Confidential Information and shall use
* it only in accordance with the terms of the license agreement you
* entered into with LabVantage.
* If you are not authorized by LabVantage to utilize this
* software and/or documentation, you must immediately discontinue any
* further use or viewing of this software and documentation.
* Violaters will be prosecuted to the fullest extent of the law by
* LabVantage.
*
* Developed by LabVantage.
* 265 Davidson Avenue
* Somerset, NJ 08873
*
* Description:
*
* @author anmolks
* @version Author: anmolks $
Date: 05-01-2024 $
Source: /extra/CVS/profserv/DanoneWorld/java/sapphire.custom.danoneworld/CADTrialPostSave $
Revision: $
Id: CADTrialPostSave $
*/

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class CADTrialPostSave extends BaseAction {


    public void processAction( PropertyList props) throws SapphireException {

        Logger.logInfo("-----------------DEBUT ACTION : CADTrialPostSave-------------------");


        String trial = props.getProperty("keyid1");

        String auditactivity = props.getProperty("auditactivity");

        if (auditactivity.equals(getTranslationProcessor().translate("Next")) || auditactivity.equals(getTranslationProcessor().translate("Previous"))) {

            StringBuilder sqlPilotRequest = new StringBuilder("");
            sqlPilotRequest.append("select pr.CADFLAG, PR.CAEFLAG,pr.PRINTING3DFLAG, PR.INJECTIONFLAG, PR.BLOWINGFLAG, PR.CAPFLAG, PR.BOTTLEFLAG, PR.PALLETFLAG, PR.EXPEDITIONFLAG,  pr.analysisrequestflag, rq.s_requestid  ");
            sqlPilotRequest.append("from u_pilotrequest PR ");
            sqlPilotRequest.append("left join u_cad CD on CD.PILOTREQUESTID = PR.U_PILOTREQUESTID ")
                    .append(" left join s_request rq on rq.u_pilotrequestid = pr.u_pilotrequestid ");
            sqlPilotRequest.append("where CD.U_CADID = '").append(trial).append("' ");

            String sPilotRequest = trial.substring(0, trial.length() - 4);

            DataSet dsPilotRequest = this.getQueryProcessor().getSqlDataSet(sqlPilotRequest.toString());
            Logger.logDebug( this.getClass().getSimpleName(), "dsPilotRequest :"+dsPilotRequest.getRowCount() );
            Logger.logDebug( this.getClass().getSimpleName(), dsPilotRequest );
            if (dsPilotRequest.getRowCount() > 0) {
                Logger.logInfo( "++++Log 1+++" );

                if (auditactivity.equals(getTranslationProcessor().translate("Next"))) {
                    if (dsPilotRequest.getValue(0, "CAEFLAG").equals("Y")) {
                        displayNextPage("CAETrialMaint&sdcid=CAE", sPilotRequest, "-CAE", props);
                    }else if (dsPilotRequest.getValue(0, "INJECTIONFLAG").equals("Y")) {
                        displayNextPage("InjctionTrialMaint&sdcid=InjctionTrial", sPilotRequest, "-INJ", props);
                    } else if(dsPilotRequest.getValue(0, "PRINTING3DFLAG").equals("Y")){
                        displayNextPage("Printing3DMaint&sdcid=Printing3D", sPilotRequest,"-PRI",  props);
                    }else if (dsPilotRequest.getValue(0, "BLOWINGFLAG").equals("Y")) {
                        displayNextPage("BlowingTrialMaint&sdcid=BlowingTrial", sPilotRequest, "-BLO", props);
                    } else if (dsPilotRequest.getValue(0, "CAPFLAG").equals("Y")) {
                        displayNextPage("CapTrialMaint&sdcid=CapTrial", sPilotRequest, "-CAP", props);
                    }else if (dsPilotRequest.getValue(0, "BOTTLEFLAG").equals("Y")) {
                        displayNextPage("BottleTrialMaint&sdcid=BottleTrial", sPilotRequest, "-BOT", props);
                    } else if (dsPilotRequest.getValue(0, "PALLETFLAG").equals("Y")) {
                        displayNextPage("PalletTrialMaint&sdcid=PalletTrial", sPilotRequest, "-PAL", props);
                    } else if (dsPilotRequest.getValue(0, "EXPEDITIONFLAG").equals("Y")) {
                        displayNextPage("ExpeTrialMaint&sdcid=ExpeTrial", sPilotRequest, "-EXP", props);
                    }else if (dsPilotRequest.getValue(0, "analysisrequestflag", "").equals("Y")) {
                        displayNextPage("AnalysisRequestMaintWiz", dsPilotRequest.getValue(0, "s_requestid", "")+"&sdcid=Request", "", props);
                    }else {
                     
                        displayNextPage("PilotRequestMaint&sdcid=PilotRequest", sPilotRequest, "", props);
                    }

                } else if (auditactivity.equals(getTranslationProcessor().translate("Previous"))) {
                    
                        displayNextPage("PilotRequestAddMaint&sdcid=PilotRequest", sPilotRequest, "", props);

                    }
            }
        }else{
            props.setProperty("message", "Operation Successful");
        }

        Logger.logInfo("-----------------FIN ACTION : CADTrialPostSave-------------------");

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
        Logger.logInfo( "Message Test " + output );
        props.setProperty("message", output);

        Logger.logInfo("-----------------FIN METHODE : displayNextPage-------------------");
    }

}

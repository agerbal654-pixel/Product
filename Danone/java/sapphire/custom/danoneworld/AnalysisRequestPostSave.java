package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;



public class AnalysisRequestPostSave extends BaseAction {

    public void processAction(PropertyList props) throws SapphireException{

        //info("Action AnalysisRequestPostSave Start");

        String keyid1 = props.getProperty("keyid1");

        String auditactivity = props.getProperty("auditactivity");

        if (auditactivity.equals(getTranslationProcessor().translate("Next")) || auditactivity.equals(getTranslationProcessor().translate("Previous"))) {

            DataSet dsPilotRequest = getQueryProcessor().getSqlDataSet(new StringBuilder(250)
            .append("select pr.CADFLAG, PR.CAEFLAG, pr.PRINTING3DFLAG, pr.u_pilotrequestid, PR.INJECTIONFLAG, PR.BLOWINGFLAG, PR.CAPFLAG, PR.BOTTLEFLAG, PR.PALLETFLAG, PR.EXPEDITIONFLAG,  pr.analysisrequestflag, rq.s_requestid ")
            .append("from u_pilotrequest PR ")
            .append(" right join s_request rq on rq.u_pilotrequestid = pr.u_pilotrequestid ")
            .append("where rq.s_requestid = '").append(keyid1).append("' ").toString());
            dsPilotRequest.showData();

            if (dsPilotRequest.getRowCount() > 0) {

            	if (props.getProperty("auditactivity").equals(getTranslationProcessor().translate("Next"))) {

            			displayNextPage("PilotRequestMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", "")+"&sdcid=PilotRequest", "", props);

            	} else if (props.getProperty("auditactivity").equals(getTranslationProcessor().translate("Previous"))) {
					if (dsPilotRequest.getValue(0, "CADFLAG").equals("Y")) {
						displayNextPage("CADTrialMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", ""), "-CAD", props);
					}else if (dsPilotRequest.getValue(0, "CAEFLAG").equals("Y")) {
						displayNextPage("CAETrialMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", ""), "-CAE", props);
					}else if(dsPilotRequest.getValue(0, "PRINTING3DFLAG").equals("Y")){
						displayNextPage("Printing3DMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", ""),"-PRI",  props);
					}else if (dsPilotRequest.getValue(0, "EXPEDITIONFLAG").equals("Y")) {
        				displayNextPage("ExpeTrialMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", ""), "-EXP", props);
        			}else if (dsPilotRequest.getValue(0, "PALLETFLAG").equals("Y")) {
    					displayNextPage("PalletTrialMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", ""), "-PAL", props);
    				} else if (dsPilotRequest.getValue(0, "BOTTLEFLAG").equals("Y")) {
    					displayNextPage("BottleTrialMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", ""), "-BOT", props);
    				} else if (dsPilotRequest.getValue(0, "CAPFLAG").equals("Y")) {
    					displayNextPage("CapTrialMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", ""), "-CAP", props);
    				} else if (dsPilotRequest.getValue(0, "BLOWINGFLAG").equals("Y")) {
    					displayNextPage("BlowingTrialMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", ""), "-BLO", props);
    				} else if (dsPilotRequest.getValue(0, "INJECTIONFLAG").equals("Y")) {
    					displayNextPage("InjctionTrialMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", ""), "-INJ", props);
    				} else  {

    					displayNextPage("PilotRequestAddMaint", dsPilotRequest.getValue(0, "u_pilotrequestid", "")+"&sdcid=PilotRequest", "", props);

    				}
            	}
            }
        }else{
        	props.setProperty("message", "Operation Successful");
        }

        //info("Action AnalysisRequestPostSave End");

    }

	/**
	 *
	 * @param page
	 * @param keyid1
	 * @param suffixe
	 * @param props
	 */
	private void displayNextPage(String page, String keyid1, String suffixe, PropertyList props) {

		String output = "Operation Successful<script>top.window.open('rc?command=page&page="+page+"&keyid1="+keyid1+suffixe+"', '_self');</script>";
		//info("output: ", output);
		props.setProperty("message", output);

	}


	//private void info(Object ... o){
		//CustomLogUtil.info(this.getClass().getSimpleName(), o);
	//}
}



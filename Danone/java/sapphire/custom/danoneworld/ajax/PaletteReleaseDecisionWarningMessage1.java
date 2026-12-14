package sapphire.custom.danoneworld.ajax;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;

import static sapphire.custom.danoneworld.util.StringUtil.concat;


public class PaletteReleaseDecisionWarningMessage1 extends BaseAjaxRequest
{
    private AjaxResponse ajaxResponse;

    public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext) throws ServletException
    {
        Logger.logInfo("************* PaletteReleaseDecisionWarningMessage1 START ******* ");
        this.ajaxResponse = new AjaxResponse(request, response);

        String palletid = this.ajaxResponse.getRequestParameter("u_palletid", "");

        addWarningParameters(palletid);

        Logger.logInfo("************* PaletteReleaseDecisionWarningMessage1 END ******* ");
    }

    //Method added as part of JIRA-335 to merge palletid and incidentid for the new alert(puja.agarwal)
    private void addWarningParameters(String palletid)
    {
        String DELIMITER = "##||||##";
        String batchIds = checkBatchStatusIsAD(palletid);
        String incidentIds = incidentsInQualityInspection(palletid);
        String batchesAndIncidents = batchIds + DELIMITER + incidentIds;
        ajaxResponse.addCallbackArgument("batchesAndIncidents", batchesAndIncidents);
        ajaxResponse.print();
    }

    private String checkBatchStatusIsAD(String palletid)
    {
        DataSet dsBatchID = getQueryProcessor().getSqlDataSet(concat(new Object[] { "SELECT DISTINCT BATCHID FROM U_PALLET where U_PALLETID in ('", palletid.replaceAll(";", "','"), "')" }));
        Logger.logInfo("PaletteReleaseDecisionWarningMessage1 - checkBatchStatusIsAD: Pallet ID(s) is "+palletid);

        String sbatchIDs="";

        if (dsBatchID.getRowCount() > 0)
        {
            String batchIds = dsBatchID.getColumnValues("batchid", ";");
            Logger.logInfo("PaletteReleaseDecisionWarningMessage1 - checkBatchStatusIsAD: Batch(es) ID(s) are "+batchIds);
            DataSet dsBatchStatus = getQueryProcessor().getSqlDataSet(concat(new Object[]{"SELECT DISTINCT S_BATCHID FROM S_BATCH WHERE BATCHSTATUS <> 'AD' AND S_BATCHID in ('", batchIds.replaceAll(";", "','"), "')"}));

            if (dsBatchStatus.getRowCount() > 0)
            {
                sbatchIDs = dsBatchStatus.getColumnValues("s_batchid", ";");
                Logger.logInfo("PaletteReleaseDecisionWarningMessage1 - checkBatchStatusIsAD: Batch(es) ID(s) that status is not AD: "+batchIds);
               // this.ajaxResponse.addCallbackArgument("batch_ids_not_in_AD",sbatchIDs.replaceAll(";", " , "));
               // this.ajaxResponse.print();
            }
            /*else
            {
                ajaxResponse.addCallbackArgument("batch_ids_not_in_AD", "");
                ajaxResponse.print();
            }*/
        }
        return sbatchIDs;
    }

    //Method added as part of JIRA-335 to pick incidents connected to pallet in QualityInspection(puja.agarwal)
    private String incidentsInQualityInspection(String palletid){

        DataSet dsIncidentList = getQueryProcessor().getSqlDataSet(concat("select inc.incidentid from incidentu_pallet ip join incident inc on inc.incidentid = ip.incidentid ",
                "where ip.u_palletid in ('",palletid.replaceAll(";", "','"),"') and ip.u_qualityinspection= 'Y'"));

        String incidentinQI="";

        if(dsIncidentList.getRowCount() > 0){
            incidentinQI = dsIncidentList.getColumnValues("incidentid", ";");
            Logger.logInfo("PaletteReleaseDecisionWarningMessage1 - The pallet is in Quality Inspection, Incident no. "+incidentinQI);
        }

        return incidentinQI;
    }

}
package sapphire.custom.danoneworld.ajax;


import java.util.HashMap;
import java.util.ArrayList;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import com.labvantage.opal.util.OpalUtil;



public class PaletteReleaseDecisionWarningMessage2 extends BaseAjaxRequest{
    private AjaxResponse ajaxResponse;
    private StringBuffer sbMessageOut;
    
    public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext) throws ServletException {
        Logger.logInfo("************* PaletteReleaseDecisionWarningMessage2 START ******* ");
        this.ajaxResponse = new AjaxResponse(request, response);
        String palletid = this.ajaxResponse.getRequestParameter("u_palletid", "");
        sbMessageOut=new StringBuffer("");
        getBatchIncidentsAndNonConformaParamList(palletid);
        Logger.logInfo(new StringBuffer("************* sbMessageOut ").append(sbMessageOut).toString());
        if(sbMessageOut.length()>0){
        	sbMessageOut.append("\nDo you want to continue ? ");
        	ajaxResponse.addCallbackArgument("msg",sbMessageOut.toString());
        }else{
        	ajaxResponse.addCallbackArgument("msg","");
        }
        
       /* String batchIDs = checkIfBatchesHaveIncidents(palletid);
        checkForConform(batchIDs);
        checkIfPaletteHasIncident(palletid);*/

        ajaxResponse.print();
        Logger.logInfo("************* PaletteReleaseDecisionWarningMessage2 END ******* ");
    }
    
    
    
    /**
     * Get Incident linked to Batch linked to the selected Pallet.
     * Incident must have :
     * - Status different of 'Completed', 'Closed' and'Cancelled'
     * - u_recommendation = null or ='Rejected'
     * 
     * If incidents are linked , get the non conformance PL (linked to a spec with a condition='Fail" and sdidata.U_RELEVANT_CONFORMITY='Y')
     * 
     */
    private void getBatchIncidentsAndNonConformaParamList(String sPalletids){
    	Logger.logInfo("************* PaletteReleaseDecisionWarningMessage2 method getBatchIncident  START ******* ");
    	HashMap<String,String> hmFilter=null;

    	StringBuffer sbSQL=new StringBuffer("");
    	sbSQL.append("SELECT DISTINCT BATCHID FROM U_PALLET ");
    	sbSQL.append("WHERE U_PALLETID in ('").append(sPalletids.replaceAll(";", "','")).append("') ");

    	DataSet dsBatchID = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

    	if (dsBatchID.getRowCount() > 0) {
    		String batchesIDs = dsBatchID.getColumnValues("batchid", ";");
    		Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkIfBatchesHaveIncidents: getBatchIncidents(es) ID(s) are " + batchesIDs);
    		sbSQL=new StringBuffer("");
    		sbSQL.append("SELECT DISTINCT U_LINKKEYID1 as batchid, INCIDENTID FROM INCIDENT ");
    		sbSQL.append("WHERE U_LINKKEYID1 IN ('").append(batchesIDs.replaceAll(";", "','")).append("') ");
    		sbSQL.append("AND incidentstatus not in ('Completed', 'Closed' ,'Cancelled')  ");
    		sbSQL.append("AND (u_recommendation is null or u_recommendation='Rejected')  ");
    		DataSet dsIncidentsIDs = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());


    		if (dsIncidentsIDs.getRowCount() > 0){	

    			dsIncidentsIDs.sort("batchid,incidentid");
    			Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkIfBatchesHaveIncidents: Batch(es) ID(s) are " + dsIncidentsIDs.getColumnValues("batchid", ", "));
    			Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkIfBatchesHaveIncidents: Incident(s) are " + dsIncidentsIDs.getColumnValues("incidentid", ", "));


    			sbSQL=new StringBuffer("");
    			sbSQL.append("SELECT DISTINCT s_sample.batchid, sdidata.paramlistid ");
    			sbSQL.append("FROM s_sample ");
    			sbSQL.append("JOIN sdidata ON sdidata.sdcid='Sample' and sdidata.keyid1=s_sample.s_sampleid AND sdidata.U_RELEVANT_CONFORMITY='Y' and sdidata.s_datasetstatus not in ('Initial','Cancelled') ");
    			sbSQL.append("JOIN SDIDATAITEMSPEC ON SDIDATAITEMSPEC.sdcid='Sample' and SDIDATAITEMSPEC.keyid1=s_sample.s_sampleid ");
    			sbSQL.append("AND SDIDATAITEMSPEC.paramlistid=sdidata.paramlistid and SDIDATAITEMSPEC.paramlistversionid=sdidata.paramlistversionid ");
    			sbSQL.append("AND SDIDATAITEMSPEC.variantid=sdidata.variantid and SDIDATAITEMSPEC.dataset=sdidata.dataset ");
    			sbSQL.append("AND SDIDATAITEMSPEC.CONDITION='Fail' ");
    			sbSQL.append("WHERE s_sample.batchid IN ('").append(OpalUtil.getUniqueValues(dsIncidentsIDs.getColumnValues("batchid",";"),";").replaceAll(";","','")).append("') ");
    			DataSet dsSamplePLNonConform=getQueryProcessor().getSqlDataSet(sbSQL.toString());
    			Logger.logDebug("PaletteReleaseDecisionWarningMessage2",new StringBuffer("*****CUSTOM INFO :dsSamplePLNonConform : \n").append(dsSamplePLNonConform).toString());

    			ArrayList<DataSet> alOneBatchIncidents=dsIncidentsIDs.getGroupedDataSets("batchid");
    			for (int i=0;i<alOneBatchIncidents.size();i++){
    				DataSet dsOneBatchIncidents=(DataSet)alOneBatchIncidents.get(i);
    				sbMessageOut.append("Batches \"").append(dsOneBatchIncidents.getValue(0,"batchid","")).append("\" - Incident \"").append(dsOneBatchIncidents.getColumnValues("incidentid", ", ")).append("\" ").append("are not in status approuved / completed.");

    				hmFilter=new HashMap<String,String>();
    				hmFilter.put("batchid", dsOneBatchIncidents.getValue(0,"batchid",""));
    				DataSet dsOneBatchPLNonConfom=dsSamplePLNonConform.getFilteredDataSet(hmFilter);
    				if(dsOneBatchPLNonConfom.getRowCount()>0){
    					sbMessageOut.append(" Non conformance on parameter \"").append(OpalUtil.getUniqueValues(dsOneBatchPLNonConfom.getColumnValues("paramlistid",";"),";").replaceAll(";",", ")).append("\".");
    				}
    				sbMessageOut.append("\n");

    			}



    		}


    	}

    	Logger.logInfo("************* PaletteReleaseDecisionWarningMessage2 method getBatchIncident  END ******* ");
    }
    
    
    
    /*
    private void checkForConform(String batchesIDs) {
        DataSet dsSampleIDs = getQueryProcessor().getSqlDataSet(concat("SELECT S_SAMPLEID FROM S_SAMPLE WHERE BATCHID IN ('", batchesIDs.replaceAll(";", "','"), "')"));
        Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkForConform: Batch(es) ID(s) are " + batchesIDs);

        String sampleIDS = dsSampleIDs.getColumnValues("s_sampleid", ";");

        if (sampleIDS.length() > 0) {
            Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkForConform: Sample ID(s) are " + sampleIDS);
            DataSet dsParamListIds = getQueryProcessor().getSqlDataSet(concat("SELECT PARAMLISTID FROM SDIDATAITEMSPEC WHERE CONDITION='Fail' AND KEYID1 IN ('", sampleIDS.replaceAll(";", "','"), "')"));

            if (dsParamListIds.getRowCount() > 0) {
                String paramListIds = dsParamListIds.getColumnValues("paramlistid", ";");
                Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkForConform: Param List ID(s) are " + dsParamListIds.getColumnValues("paramlistid", ";"));

                DataSet dsRelevantForConformity = getQueryProcessor().getSqlDataSet(concat("SELECT PARAMLISTID FROM SDIDATA WHERE U_RELEVANT_CONFORMITY='Y' AND PARAMLISTID IN ('", paramListIds.replaceAll(";", "','"), "') AND KEYID1 IN ('", sampleIDS.replaceAll(";", "','"), "')"));

                if (dsRelevantForConformity.getRowCount() > 0) {
                    Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkForConform: Conform Param List ID(s) are " + dsParamListIds.getColumnValues("paramlistid", ";"));
                    ajaxResponse.addCallbackArgument("conform_batches_IDs", batchesIDs.replaceAll(";", " , "));
                    ajaxResponse.addCallbackArgument("conform_batches_params", dsRelevantForConformity.getColumnValues("paramlistid", ", "));
                }
                else
                {
                    Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkForConform: NO ENTRIES");
                    ajaxResponse.addCallbackArgument("conform_batches_IDs", "");
                    ajaxResponse.addCallbackArgument("conform_batches_params", "");
                }
            }
        }
    }
    
//conform_batches_IDs && conform_batches_params
    private String checkIfBatchesHaveIncidents(String palletIDs) {
        DataSet dsBatchID = getQueryProcessor().getSqlDataSet(concat(new Object[]{"SELECT BATCHID FROM U_PALLET where U_PALLETID in ('", palletIDs.replaceAll(";", "','"), "')"}));

        if (dsBatchID.getRowCount() > 0) {
            String batchesIDs = dsBatchID.getColumnValues("batchid", ";");

            Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkIfBatchesHaveIncidents: Batch(es) ID(s) are " + batchesIDs);
            DataSet dsIncidentsIDs = getQueryProcessor().getSqlDataSet(concat("SELECT U_LINKKEYID1, INCIDENTID FROM INCIDENT WHERE U_LINKKEYID1 IN ('", batchesIDs.replaceAll(";", "','"), "') and incidentstatus not in ('Completed', 'Closed' ,'Cancelled')"));

            if (dsIncidentsIDs.getRowCount() > 0)
            {
                Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkIfBatchesHaveIncidents: Batch(es) ID(s) are " + dsIncidentsIDs.getColumnValues("u_linkkeyid1", ", "));
                Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkIfBatchesHaveIncidents: Incident(s) are " + dsIncidentsIDs.getColumnValues("incidentid", ", "));

                ajaxResponse.addCallbackArgument("batches_incidents", dsIncidentsIDs.getColumnValues("incidentid", ", "));
                ajaxResponse.addCallbackArgument("batches_for_incidents", batchesIDs.replaceAll(";", " , "));
                return batchesIDs;
            }

            Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkIfBatchesHaveIncidents: NO ENTRIES");

            ajaxResponse.addCallbackArgument("batches_incidents", "");
            ajaxResponse.addCallbackArgument("batches_for_incidents", "");

        }
        return "";
    }
    
    private void checkIfPaletteHasIncident(String palletids) {
        DataSet dsSamplesAnalysis = getQueryProcessor().getSqlDataSet(concat("select inc.incidentid from incidentu_pallet ip join incident inc on inc.incidentid = ip.incidentid ",
                "where ip.u_palletid in ('", palletids.replaceAll(";", "','"), "') and inc.incidentstatus not in ('Completed', 'Closed' ,'Cancelled')"));
        Logger.logInfo("checkIfPaletteHasIncident: Query result : " + dsSamplesAnalysis);

        if (dsSamplesAnalysis.getRowCount() > 0) {
            Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkIfPaletteHasIncident: Incident ID(s) are " + dsSamplesAnalysis.getColumnValues("incidentid", ";"));
            Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkIfPaletteHasIncident: Pallet ID(s) are " + palletids);

            ajaxResponse.addCallbackArgument("incidents_of_pallets", dsSamplesAnalysis.getColumnValues("incidentid", ", "));
            ajaxResponse.addCallbackArgument("pallets_of_incidents", palletids.replaceAll(";", " , "));
        }
        else
        {
            Logger.logInfo("PaletteReleaseDecisionWarningMessage2 checkIfPaletteHasIncident: NO ENTRIES");

            ajaxResponse.addCallbackArgument("incidents_of_pallets", "");
            ajaxResponse.addCallbackArgument("pallets_of_incidents", "");
        }
    }
    */
    
}
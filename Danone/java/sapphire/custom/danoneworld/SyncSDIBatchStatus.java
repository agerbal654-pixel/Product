package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.HashMap;

import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class SyncSDIBatchStatus extends BaseAction {

  QueryProcessor qp;
  ActionProcessor ap;

  private String sInSpecCondition;
  private String sToleranceCondition;
  private String sWarningCondition;
  private String sFailCondition;

  @Override
  @SuppressWarnings("unchecked")
  public void processAction(PropertyList properties) throws sapphire.SapphireException {

    message("Action SyncSDIBatchStatus Start");

    ap = this.getActionProcessor();
    qp = this.getQueryProcessor();
    String sBatchId = properties.getProperty("keyid1", "");
    String sqlBatchId = sBatchId.replaceAll(";", "','");
    sInSpecCondition = "Pass";
    sToleranceCondition = "Tolerance";
    sWarningCondition = "Warning";
    sFailCondition = "Fail";

    // get information on
    DataSet dsSDIDataItem =
        qp.getSqlDataSet(new StringBuilder(
            "SELECT sdi.keyid1 AS keyid1, sdi.paramlistid AS paramlistid, CAST(sdi.paramlistversionid AS NVARCHAR) AS paramlistversionid, sdi.variantid AS variantid, sdi.s_datasetstatus AS datasetstatus, ").append(
            "CAST(sdi.dataset AS NVARCHAR) AS dataset, ").append(
            "sdii.paramid AS paramid, sdii.paramtype AS paramtype, CAST(sdii.replicateid AS NVARCHAR) AS replicateid, s.batchid as batchid, b.u_productionstage AS productionstage, b.securitydepartment ").append(
            "FROM sdidataitem sdii, sdidata sdi, s_sample s, s_batch b ").append("WHERE sdi.sdcid = 'Sample' ").append(
            "AND sdi.paramlistid = sdii.paramlistid ").append("AND sdi.paramlistversionid = sdii.paramlistversionid ").append(
            "AND sdi.variantid = sdii.variantid ").append("AND sdi.dataset = sdii.dataset ").append("AND sdi.keyid1 = s.s_sampleid ").append(
            "AND s.batchid IN ('").append(sqlBatchId).append("') ").append("AND sdi.keyid1=sdii.keyid1 ").append("AND s.samplestatus <> 'Cancelled' ").append(
            "AND sdii.sdcid=sdi.sdcid ").append("AND sdi.u_relevant = 'Y' ").append("AND b.s_batchid=s.batchid ").append("ORDER BY s.batchid ").toString());
    debug("All relevant for batch status analysis linked to the sample of selected batch : ");
    debug(dsSDIDataItem);

    DataSet dsSDIDataItemSpec =
        qp.getSqlDataSet(new StringBuilder(
            "SELECT keyid1 AS keyid1, paramlistid AS paramlistid, CAST(paramlistversionid AS NVARCHAR) AS paramlistversionid, variantid AS variantid, CAST(dataset AS NVARCHAR) AS dataset, ").append(
            "paramid AS paramid, paramtype AS paramtype, CAST(replicateid AS NVARCHAR) AS replicateid, condition AS condition, s.batchid as batchid ").append(
            "FROM sdidataitemspec sdis, s_sample s ").append("WHERE sdis.sdcid = 'Sample' ").append("AND sdis.keyid1 = s.s_sampleid ").append(
            "AND s.samplestatus <> 'Cancelled' ").append("AND s.batchid IN ('").append(sqlBatchId).append("') ").append("ORDER BY s.batchid ").toString());
    debug("All specifications linked to the sample of selected batch : ");
    debug(dsSDIDataItemSpec);

    ArrayList<DataSet> alGroupedByBatch = dsSDIDataItem.getGroupedDataSets("batchid");

    // For eaach batch
    for (DataSet dsBatchAnalysis : alGroupedByBatch) {



      boolean bAllRelevantCompleted = false;
      boolean bSpecNoConform = false;
      boolean bOnProductionStage = false;
      boolean bAllRelevantEntered = false;


      String sSite = dsBatchAnalysis.getValue(0, "securitydepartment");

      /* By IA - 12/01/16 - Mantis 14218 */
      /* Manual Approval */
      StringBuilder sbSQL = new StringBuilder("");
      sbSQL.append("SELECT u_batchmanuappflag, u_hydreflag ");
      sbSQL.append("FROM department ");
      sbSQL.append("WHERE DEPARTMENTID = '");
      sbSQL.append(sSite);
      sbSQL.append("'");
      DataSet dsSQL = qp.getSqlDataSet(sbSQL.toString());
      dsSQL.showData();



      boolean isManualApproval = false;
      boolean isHydre = false;
      isManualApproval = dsSQL.getValue(0, "u_batchmanuappflag").equals("Y");
      isHydre = dsSQL.getValue(0, "u_hydreflag").equals("Y");
      lg(" isManualApproval == " + isManualApproval);

      /**/

      String sCurrentBatchId = dsBatchAnalysis.getValue(0, "batchid", "");
      message(new StringBuilder("Current batch treated : ").append(sCurrentBatchId).toString());

      HashMap<String, String> hmFilter = new HashMap<String, String>();
      hmFilter.put("datasetstatus", "Completed");
      DataSet dsCompletedAnalysis = dsBatchAnalysis.getFilteredDataSet(hmFilter);

      hmFilter.clear();
      hmFilter.put("datasetstatus", "Released");
      DataSet dsReleasedAnalysis = dsBatchAnalysis.getFilteredDataSet(hmFilter);

      if (dsCompletedAnalysis.getRowCount() + dsReleasedAnalysis.getRowCount() == dsBatchAnalysis.getRowCount()) {
        message("All analysis releveant for the batch status are completed or released");
        bAllRelevantEntered = true;
      }


      if (dsCompletedAnalysis.getRowCount() == dsBatchAnalysis.getRowCount()) {
        message("All analysis releveant for the batch status are completed.");
        bAllRelevantCompleted = true;
      }

      String sProdStage = dsBatchAnalysis.getValue(0, "productionstage", "");
      if (sProdStage.length() == 0 || sProdStage.equals("End of batch") || sProdStage.equals("End of production")) {
        message("Production stage of the batch is NULL, End of batch or End of production.");
        bOnProductionStage = true;
      }

      if (bAllRelevantEntered) { // If condition add by TP the 07/12/2012 for FR2841
        dsBatchAnalysis.sort("paramlistid A,paramlistversionid A,variantid A,dataset A");
        ArrayList<DataSet> alGroupedByAnalysis = dsBatchAnalysis.getGroupedDataSets("paramlistid,paramlistversionid,variantid,dataset");

        // For each analysis
        eachAnalysis: for (DataSet dsOneBatchOneAnalysis : alGroupedByAnalysis) {

          // Scan all analysis of a batch
          for (int i = 0; i < dsOneBatchOneAnalysis.getRowCount(); i++) {

            hmFilter.clear();
            hmFilter.put("keyid1", dsOneBatchOneAnalysis.getString(i, "keyid1", ""));
            hmFilter.put("paramlistid", dsOneBatchOneAnalysis.getString(i, "paramlistid", ""));
            hmFilter.put("paramlistversionid", dsOneBatchOneAnalysis.getValue(i, "paramlistversionid", ""));
            hmFilter.put("variantid", dsOneBatchOneAnalysis.getValue(i, "variantid", ""));
            hmFilter.put("dataset", dsOneBatchOneAnalysis.getValue(i, "dataset", ""));
            hmFilter.put("paramid", dsOneBatchOneAnalysis.getValue(i, "paramid", ""));
            hmFilter.put("paramtype", dsOneBatchOneAnalysis.getValue(i, "paramtype", ""));
            hmFilter.put("replicateid", dsOneBatchOneAnalysis.getValue(i, "replicateid", ""));
            hmFilter.put("batchid", dsOneBatchOneAnalysis.getValue(i, "batchid", ""));

            DataSet dsSDIDataItemSpecExist = dsSDIDataItemSpec.getFilteredDataSet(hmFilter);
            Logger.logInfo("***** CUST_INFO: dsSDIDataItemSpecExist");
            dsSDIDataItemSpecExist.showData();

            HashMap<String, String> hmCompleted = new HashMap<String, String>(hmFilter);
            hmCompleted.put("datasetstatus", "Completed");
            DataSet dsCompletedAndOutOfSpec = dsOneBatchOneAnalysis.getFilteredDataSet(hmCompleted);

            if (dsCompletedAndOutOfSpec.getRowCount() > 0) {
//              if (dsSDIDataItemSpecExist.getRowCount() == 0 && (sSite.equals("B-FR-3003") || sSite.equals("B-FR-3001") || sSite.equals("B-FR-3202"))) {
              if (dsSDIDataItemSpecExist.getRowCount() == 0 && isHydre) {
                Logger.logInfo("***** CUST_INFO: One relevant (of completed analysis) result has no Spec found");
                bSpecNoConform = true;
                break eachAnalysis;
              }
              // if a relevant spec with spec items on a parameter is found
              for (int k = 0; k < dsSDIDataItemSpecExist.getRowCount(); k++) {
                String sCondition = dsSDIDataItemSpecExist.getString(k, "condition", "");

                // site hors Bl�dina
//                if (!sSite.equals("B-FR-3003") && !sSite.equals("B-FR-3001") && !sSite.equals("B-FR-3202") && !sCondition.equals(sInSpecCondition)
                if (!isHydre && !sCondition.equals(sInSpecCondition)
                        && !sCondition.equals(sToleranceCondition) && sCondition.length() != 0) {
                  Logger.logInfo("***** CUST_INFO: One relevant (of completed analysis) result Out Of Spec found");
                  bSpecNoConform = true;
                  break eachAnalysis;
                }
                // Mantis 0010546: site Bl�dina
//                else if ((sSite.equals("B-FR-3003") || sSite.equals("B-FR-3001") || sSite.equals("B-FR-3202"))
                else if (isHydre
                        && (sCondition.equals(sFailCondition) || sCondition.equals(sWarningCondition) || sCondition.length() == 0)) {
                  Logger.logInfo("***** CUST_INFO: One relevant (of completed analysis) result Out Of Spec found or has no Spec : " + sCondition);
                  bSpecNoConform = true;
                  break eachAnalysis;
                }
              }
            }
          }
        }
      }

      message(new StringBuilder("Condition : Spec not conform = ").append(bSpecNoConform).append(
          ", production stage is null, end of batch or end of production : ").append(bOnProductionStage).append(
          " and all relevant analysis for the batch are completed : ").append(bAllRelevantCompleted).append(" and site : ").append(sSite).toString());



      /* By IA - 12/01/16 - Mantis 14218 */
      /* Manual Approval */
      lg("Batch status is being adressed according to flow (Mantis 14218) ");
      if (bAllRelevantEntered && isManualApproval && !bSpecNoConform) {
        // 1 - All relevant analysis are either Released or completed
        // 2 - Conformed
        // 2 - Batch production site uses manual approbation (departement.u_batchmanuappflag = 'Y')
        lg(" Condition fulfilled = Analysis ( completed or released ) and conformed and manual departement approbation is ON ");


        ActionBlock ab = new ActionBlock();
        ab.setAction("editBatch", "EditSDI", "1");
        ab.setActionProperty("editBatch", "sdcid", "Batch");
        ab.setActionProperty("editBatch", "keyid1", sCurrentBatchId);
        ab.setActionProperty("editBatch", "batchstatus", "AD");
        ab.setActionProperty("editBatch", "u_decision_date", "N");
        ap.processActionBlock(ab);

      }
      /**/
      else if (bSpecNoConform) {

        // At least one result is not conform
        ActionBlock ab = new ActionBlock();
        ab.setAction("editBatch", "EditSDI", "1");
        ab.setActionProperty("editBatch", "sdcid", "Batch");
        ab.setActionProperty("editBatch", "keyid1", sCurrentBatchId);
        ab.setActionProperty("editBatch", "batchstatus", "AD");
        ab.setActionProperty("editBatch", "u_decision_date", "N");
        ap.processActionBlock(ab);

      } else {

        if (bOnProductionStage && bAllRelevantCompleted) {
          message(new StringBuilder("Production Stage = ").append(sProdStage).toString());
          message("All relevant analysis for the batch are completed and no one isn't conform.");
          message("Batch status set to Approved.");

          ActionBlock ab = new ActionBlock();
          ab.setAction("editBatch", "EditSDI", "1");
          ab.setActionProperty("editBatch", "sdcid", "Batch");
          ab.setActionProperty("editBatch", "keyid1", sCurrentBatchId);
          ab.setActionProperty("editBatch", "batchstatus", "A");
          ab.setActionProperty("editBatch", "u_decision_date", "N");
          ap.processActionBlock(ab);
        }
      }

      properties.put("message", "");
    }
    message("Action SyncSDIBatchStatus End");
  }

  /**
   * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log et
   *              dans le journal si la cr�ation de celui-ci � �t� r�ussie.
   * @param String msg le message
   */
  private void message(String msg) {
    logger.info("SyncSDIBatchStatus", msg);
  }

  private void debug(Object msg) {
    Logger.logDebug("SyncSDIBatchStatus", msg);
  }

  public void lg(String msg) {
    Logger.logInfo(" SyncSDIBatchStatus.java ", msg);
  }

}

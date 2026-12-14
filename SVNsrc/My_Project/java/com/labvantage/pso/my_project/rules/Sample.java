package com.labvantage.pso.my_project.rules;

import sapphire.SapphireException;
import sapphire.action.BaseSDCRules;
import sapphire.action.EditSDI;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;
import sapphire.util.SafeSQL;

import java.time.LocalDateTime;

public class Sample extends BaseSDCRules {
//    static final String LABVANTAGE_SVN_ID = "$$Rev: $";

//    public void preAdd(SDIData sdiData, PropertyList actionProps ) throws SapphireException{
//        logger.info("Sample rule preAdd starts");
//        DataSet primary = sdiData.getDataset(sdiData.PRIMARY);
//        PropertyList pl1 = new PropertyList();
//
//        pl1.setProperty("description", "bulletin of Sample Creation");
//        pl1.setProperty("body", "bulletin of Sample Creation");
//        pl1.setProperty("source", "admin");
//        pl1.setProperty("user", "admin");
//
//        try{
//            getActionProcessor().processAction("SendBulletin", "1", pl1);
//        }
//        catch (ActionException e) {
//            throw new SapphireException("Error Occurred, Reason : " + e.getMessage());
//        }
//    }


    public void postEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
        try {
            String sampleId = actionProps.getProperty("keyid1");

            SafeSQL safeSQL = new SafeSQL();
            // Find the Person Request for this sample
            String query = "select ur.u_personrequestid as requestId " +
                    "from u_requesttest ur " +
                    "where ur.collectedsampleid = " + safeSQL.addVar(sampleId);
            DataSet requestDS = getQueryProcessor().getPreparedSqlDataSet(query, safeSQL.getValues());
            safeSQL.reset();

            if (requestDS == null || requestDS.getRowCount() == 0)
                return;

            String requestId = requestDS.getValue(0, "requestId");

            // Check status of ALL samples for this request
            String statusQuery = "select ur.collectedsampleid as collectedSampleId, " +
                    "ur.sampletypeid as requestSampleType, " +
                    "ur.samplestatus as requestSampleStatus, " +
                    "s.samplestatus as sampleStatus, " +
                    "s.moddt as modifyDate " +
                    "from s_sample s " +
                    "join u_requesttest ur on s.s_sampleid = ur.collectedsampleid " +
                    "where ur.u_personrequestid = " + safeSQL.addVar(requestId);

            DataSet statusDS = getQueryProcessor().getPreparedSqlDataSet(statusQuery, safeSQL.getValues());
            safeSQL.reset();
            if (statusDS == null || statusDS.getRowCount() == 0)
                return;

            boolean allInitial=true;
            boolean allCompleted=true;

            // If any sample is not completed, do nothing
            for (int i = 0; i < statusDS.getRowCount(); i++) {
                String sampleStatus = statusDS.getValue(i, "sampleStatus");
                String sampleType = statusDS.getValue(i, "requestSampleType");
                String collectedSampleId = statusDS.getValue(i, "collectedSampleId");

                if (sampleStatus == null || !sampleStatus.equalsIgnoreCase("Initial"))
                    allInitial = false;

                if (sampleStatus == null || !sampleStatus.equalsIgnoreCase("Completed"))
                    allCompleted = false;

                if(sampleType != null || !sampleType.isBlank()){
                    safeSQL.reset();

                    String updateQuery = "update u_requesttest " +
                            " set sampletypeid = " + safeSQL.addVar(sampleType) +
                            " where u_personrequestid = " + safeSQL.addVar(requestId) +
                            " and collectedsampleid = " + safeSQL.addVar(collectedSampleId);

                    logger.info("Update Sample Type Query : " + updateQuery);

                    int updated = getQueryProcessor().execPreparedUpdate(updateQuery, safeSQL.getValues());
                    logger.info("Sample Type Rows updated : " + updated);
                    if (updated < 1) {
                        throw new SapphireException("Failed to update Sample Type for Sample : " + collectedSampleId);
                    }
                }

                // If status is not Initial, update the status of sample in u_requesttest
                if(!"Initial".equalsIgnoreCase(sampleStatus)){
                    safeSQL.reset();

                    String updateQuery = "update u_requesttest " +
                            " set samplestatus = " + safeSQL.addVar(sampleStatus) +
                            " where u_personrequestid = " + safeSQL.addVar(requestId) +
                            " and collectedsampleid = " + safeSQL.addVar(collectedSampleId);

                    logger.info("Update sample status query : " + updateQuery);

                    int updated = getQueryProcessor().execPreparedUpdate(updateQuery, safeSQL.getValues());
                    logger.info("Rows updated : " + updated);
                    if (updated < 1) {
                        throw new SapphireException("Failed to update RequestTest for Sample : " + collectedSampleId);
                    }

                }
            }


            // All samples are in Initial -> update Person Request status



            // If any samples are in Progress -> update Person Request status




            // All samples completed -> update Person Request status
            if(allCompleted) {
                PropertyList propertyList = new PropertyList();
                propertyList.setProperty(EditSDI.PROPERTY_SDCID, "PersonRequest");
                propertyList.setProperty(EditSDI.PROPERTY_KEYID1, requestId);
                propertyList.setProperty("status", "Completed");
                propertyList.setProperty("completeddt", String.valueOf(LocalDateTime.now()));
//        propertyList.setProperty("completeddate", statusDS.getValue(0, "modifyDate"));

                getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, propertyList);
                logger.info("PersonRequest " + requestId + " marked as Completed.");
            }



            // All samples are either Reviewed/Disposed/Cancelled -> update Person Request status



        }
        catch (Exception e){
            logger.error("Error while updating PersonRequest status.", e);
            throw new SapphireException("Failure", SapphireException.TYPE_FAILURE, "Exception occurred while updating PersonRequest status.");
        }

    }




}
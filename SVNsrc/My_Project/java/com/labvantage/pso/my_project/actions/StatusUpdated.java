package com.labvantage.pso.my_project.actions;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.action.EditSDI;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

/**
 * Transitions an SDI's {@code samplestatus} to {@code InProgress}
 * once all tests associated with the PersonRequest have collected samples.
 */
public class StatusUpdated extends BaseAction {

    @Override
    public void processAction(PropertyList properties) throws SapphireException {
        logger.info("[StatusUpdated] Action execution started.");

        // 1. Validate mandatory input properties
        String sdcId = (properties != null) ? properties.getProperty("sdcid") : null;
        String requestId = (properties != null) ? properties.getProperty("keyid1") : null;

        if (sdcId == null || sdcId.trim().isEmpty()) {
            logger.error("[StatusUpdated] Missing required input property: sdcid");
            throw new SapphireException("Missing required property: sdcid");
        }
        if (requestId == null || requestId.trim().isEmpty()) {
            logger.error("[StatusUpdated] Missing required input property: keyid1");
            throw new SapphireException("Missing required property: keyid1");
        }
        sdcId = sdcId.trim();
        requestId = requestId.trim();

        SafeSQL safeSQL = new SafeSQL();

        try {
            // 2. Query collected sample count and total test count for the PersonRequest
            String query = "SELECT COUNT(collectedsampleid) AS sampleCount, "
                    + "COUNT(workitemid) AS testCount "
                    + "FROM u_requesttest "
                    + "WHERE u_personrequestid = " + safeSQL.addVar(requestId);
            logger.debug("[StatusUpdated] Executing request test count query for keyid1=" + requestId);
            DataSet ds = getQueryProcessor().getPreparedSqlDataSet(query, safeSQL.getValues());

            if (ds == null || ds.getRowCount() == 0) {
                logger.info("[StatusUpdated] No request test records found for keyid1=" + requestId + ". Exiting.");
                return;
            }

            String sampleCountStr = ds.getValue(0, "sampleCount");
            String testCountStr = ds.getValue(0, "testCount");
            int sampleCount = (sampleCountStr != null && !sampleCountStr.trim().isEmpty()) ? Integer.parseInt(sampleCountStr.trim()) : 0;
            int testCount = (testCountStr != null && !testCountStr.trim().isEmpty()) ? Integer.parseInt(testCountStr.trim()) : 0;

            logger.info("[StatusUpdated] Counts for keyid1=" + requestId
                    + " - collectedSamples=" + sampleCount + ", totalTests=" + testCount);

            // 3. Update samplestatus to InProgress only when every test has a collected sample
            if (testCount > 0 && sampleCount == testCount) {
                logger.info("[StatusUpdated] All samples collected. Updating samplestatus to 'InProgress' for sdcid="
                        + sdcId + ", keyid1=" + requestId);

                PropertyList editProps = new PropertyList();
                editProps.setProperty(EditSDI.PROPERTY_SDCID, sdcId);
                editProps.setProperty(EditSDI.PROPERTY_KEYID1, requestId);
                editProps.setProperty("samplestatus", "InProgress");

                getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, editProps);
                logger.info("[StatusUpdated] Successfully updated samplestatus to 'InProgress' for sdcid="
                        + sdcId + ", keyid1=" + requestId);
            } else {
                logger.info("[StatusUpdated] Status update not required for keyid1=" + requestId
                        + " (collectedSamples=" + sampleCount + ", totalTests=" + testCount + ").");
            }
        } catch (SapphireException e) {
            logger.error("[StatusUpdated] SapphireException while processing sdcid=" + sdcId + ", keyid1=" + requestId, e);
            throw e;
        } catch (Exception e) {
            logger.error("[StatusUpdated] Unexpected error while processing sdcid=" + sdcId + ", keyid1=" + requestId, e);
            throw new SapphireException("Failed to update status for " + requestId + ": " + e.getMessage(), e);
        } finally {
            safeSQL.reset();
            logger.info("[StatusUpdated] Action execution completed for sdcid=" + sdcId + ", keyid1=" + requestId);
        }
    }
}

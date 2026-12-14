package com.labvantage.pso.my_project.actions;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.action.EditSDI;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

/**
 * Transitions a {@code PersonRequest} record to {@code PendingApproval}
 * when one or more approval entries exist in {@code sdiapproval}.
 */
public class Approval extends BaseAction {

    @Override
    public void processAction(PropertyList actionProps) throws SapphireException {
        logger.info("[Approval] Action execution started.");

        // 1. Validate mandatory input property
        String requestId = (actionProps != null) ? actionProps.getProperty("keyid1") : null;
        if (requestId == null || requestId.trim().isEmpty()) {
            logger.error("[Approval] Missing required input property: keyid1");
            throw new SapphireException("Missing required property: keyid1");
        }
        requestId = requestId.trim();

        SafeSQL safeSQL = new SafeSQL();

        try {
            // 2. Fetch current status of the PersonRequest
            String statusQuery = "SELECT status FROM u_personrequest WHERE u_personrequestid = " + safeSQL.addVar(requestId);
            logger.debug("[Approval] Executing status lookup for keyid1=" + requestId);
            DataSet statusDataSet = getQueryProcessor().getPreparedSqlDataSet(statusQuery, safeSQL.getValues());

            if (statusDataSet == null || statusDataSet.getRowCount() == 0) {
                logger.info("[Approval] PersonRequest not found for keyid1=" + requestId + ". Exiting.");
                return;
            }

            String currentStatus = statusDataSet.getValue(0, "status");
            logger.info("[Approval] Current status for keyid1=" + requestId + " is '" + currentStatus + "'.");

            if ("PendingApproval".equalsIgnoreCase(currentStatus)) {
                logger.info("[Approval] keyid1=" + requestId + " is already 'PendingApproval'. Skipping update.");
                return;
            }

            safeSQL.reset();

            // 3. Count approval records linked to this PersonRequest
            String countQuery = "SELECT COUNT(*) AS countRows "
                    + "FROM sdiapproval "
                    + "WHERE sdcid = " + safeSQL.addVar("PersonRequest") + " "
                    + "AND keyid1 = " + safeSQL.addVar(requestId);
            logger.debug("[Approval] Executing approval count query for keyid1=" + requestId);
            DataSet countDataSet = getQueryProcessor().getPreparedSqlDataSet(countQuery, safeSQL.getValues());

            String countValue = (countDataSet != null && countDataSet.getRowCount() > 0)
                    ? countDataSet.getValue(0, "countRows")
                    : null;
            int approvalRowCount = (countValue != null && !countValue.trim().isEmpty())
                    ? Integer.parseInt(countValue.trim())
                    : 0;

            logger.info("[Approval] Approval record count for keyid1=" + requestId + ": " + approvalRowCount);

            // 4. Update PersonRequest status to PendingApproval when approval rows exist
            if (approvalRowCount > 0) {
                logger.info("[Approval] Updating status to 'PendingApproval' for keyid1=" + requestId);

                PropertyList editProps = new PropertyList();
                editProps.setProperty(EditSDI.PROPERTY_SDCID, "PersonRequest");
                editProps.setProperty(EditSDI.PROPERTY_KEYID1, requestId);
                editProps.setProperty("status", "PendingApproval");

                getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, editProps);
                logger.info("[Approval] Successfully updated status to 'PendingApproval' for keyid1=" + requestId);
            } else {
                logger.info("[Approval] No approval records found for keyid1=" + requestId + ". Status unchanged.");
            }
        } catch (SapphireException e) {
            logger.error("[Approval] SapphireException while processing keyid1=" + requestId, e);
            throw e;
        } catch (Exception e) {
            logger.error("[Approval] Unexpected error while processing keyid1=" + requestId, e);
            throw new SapphireException("Failed to process Approval action for " + requestId + ": " + e.getMessage(), e);
        } finally {
            safeSQL.reset();
            logger.info("[Approval] Action execution completed for keyid1=" + requestId);
        }
    }
}

package com.labvantage.pso.my_project.actions;

import sapphire.SapphireException;
import sapphire.action.AddSDI;
import sapphire.action.AddSDIWorkItem;
import sapphire.action.BaseAction;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

/**
 * Creates a new {@code Sample} SDI from a template, links it to each selected
 * work item in {@code u_requesttest}, and attaches those work items to the sample.
 */
public class CollectSample extends BaseAction {

    @Override
    public void processAction(PropertyList actionProps) throws SapphireException {
        logger.info("[CollectSample] Action execution started.");

        // 1. Validate mandatory input properties
        String requestId = (actionProps != null) ? actionProps.getProperty("keyid1") : null;
        String workItemIdsRaw = (actionProps != null) ? actionProps.getProperty("workitemid") : null;
        String workItemVersionsRaw = (actionProps != null) ? actionProps.getProperty("workitemversionid") : null;
        String templateId = (actionProps != null) ? actionProps.getProperty("sampletemplate") : null;

        if (requestId == null || requestId.trim().isEmpty()) {
            logger.error("[CollectSample] Missing required input property: keyid1");
            throw new SapphireException("Missing required property: keyid1");
        }
        if (workItemIdsRaw == null || workItemIdsRaw.trim().isEmpty()) {
            logger.error("[CollectSample] Missing required input property: workitemid");
            throw new SapphireException("Missing required property: workitemid");
        }
        if (workItemVersionsRaw == null || workItemVersionsRaw.trim().isEmpty()) {
            logger.error("[CollectSample] Missing required input property: workitemversionid");
            throw new SapphireException("Missing required property: workitemversionid");
        }
        if (templateId == null || templateId.trim().isEmpty()) {
            logger.error("[CollectSample] Missing required input property: sampletemplate");
            throw new SapphireException("Missing required property: sampletemplate");
        }

        requestId = requestId.trim();
        templateId = templateId.trim();

        String[] workItemIds = workItemIdsRaw.split(";");
        String[] workItemVersionIds = workItemVersionsRaw.split(";");

        if (workItemIds.length != workItemVersionIds.length) {
            logger.error("[CollectSample] Mismatch between workitemid count (" + workItemIds.length
                    + ") and workitemversionid count (" + workItemVersionIds.length + ") for keyid1=" + requestId);
            throw new SapphireException("Mismatch between work item IDs and work item version IDs.");
        }

        SafeSQL safeSQL = new SafeSQL();

        try {
            // 2. Create a new Sample SDI using the provided sample template
            logger.info("[CollectSample] Creating Sample SDI using templateId=" + templateId + " for keyid1=" + requestId);
            PropertyList addSampleProps = new PropertyList();
            addSampleProps.setProperty(AddSDI.PROPERTY_SDCID, "Sample");
            addSampleProps.setProperty(AddSDI.PROPERTY_TEMPLATEID, templateId);

            getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, addSampleProps);
            String newSampleId = addSampleProps.getProperty("newkeyid1");

            if (newSampleId == null || newSampleId.trim().isEmpty()) {
                logger.error("[CollectSample] AddSDI did not return a new Sample ID for keyid1=" + requestId);
                throw new SapphireException("Failed to create new Sample SDI.");
            }
            newSampleId = newSampleId.trim();
            logger.info("[CollectSample] Created Sample SDI: " + newSampleId + " for keyid1=" + requestId);

            // 3. Link the new Sample to each work item in u_requesttest and attach work items to the Sample
            for (int i = 0; i < workItemIds.length; i++) {
                String currentWorkItemId = workItemIds[i].trim();
                String currentWorkItemVersionId = workItemVersionIds[i].trim();

                logger.debug("[CollectSample] Linking Sample=" + newSampleId
                        + " to workitemid=" + currentWorkItemId + " (version=" + currentWorkItemVersionId + ")");

                String updateQuery = "UPDATE u_requesttest "
                        + "SET collectedsampleid = " + safeSQL.addVar(newSampleId) + " "
                        + "WHERE u_personrequestid = " + safeSQL.addVar(requestId) + " "
                        + "AND workitemid = " + safeSQL.addVar(currentWorkItemId);

                int updatedRows = getQueryProcessor().execPreparedUpdate(updateQuery, safeSQL.getValues());
                safeSQL.reset();

                if (updatedRows != 1) {
                    logger.error("[CollectSample] Expected 1 row updated in u_requesttest, got " + updatedRows
                            + " for keyid1=" + requestId + ", workitemid=" + currentWorkItemId);
                    throw new SapphireException("Failed to update u_requesttest for workitemid: " + currentWorkItemId);
                }

                PropertyList addWorkItemProps = new PropertyList();
                addWorkItemProps.setProperty(AddSDIWorkItem.PROPERTY_SDCID, "Sample");
                addWorkItemProps.setProperty(AddSDIWorkItem.PROPERTY_KEYID1, newSampleId);
                addWorkItemProps.setProperty(AddSDIWorkItem.PROPERTY_WORKITEMID, currentWorkItemId);
                addWorkItemProps.setProperty(AddSDIWorkItem.PROPERTY_WORKITEMVERSIONID, currentWorkItemVersionId);

                getActionProcessor().processAction(AddSDIWorkItem.ID, AddSDIWorkItem.VERSIONID, addWorkItemProps);
                logger.info("[CollectSample] Attached workitemid=" + currentWorkItemId
                        + " to Sample=" + newSampleId);
            }

            logger.info("[CollectSample] Successfully collected Sample=" + newSampleId
                    + " for " + workItemIds.length + " work item(s) on keyid1=" + requestId);
        } catch (SapphireException e) {
            logger.error("[CollectSample] SapphireException while collecting samples for keyid1=" + requestId, e);
            throw e;
        } catch (Exception e) {
            logger.error("[CollectSample] Unexpected error while collecting samples for keyid1=" + requestId, e);
            throw new SapphireException("Failed to collect samples for " + requestId + ": " + e.getMessage(), e);
        } finally {
            safeSQL.reset();
            logger.info("[CollectSample] Action execution completed for keyid1=" + requestId);
        }
    }
}

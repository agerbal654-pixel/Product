package com.labvantage.pso.my_project.ajax;

import sapphire.SapphireException;
import sapphire.action.AddSDI;
import sapphire.action.AddSDIWorkItem;
import sapphire.action.EditSDI;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;


public class SampleCollect extends BaseAjaxRequest {

    @Override
    public void processRequest(HttpServletRequest httpServletRequest, HttpServletResponse httpServletResponse, ServletContext servletContext) throws ServletException {
        logger.info("SampleCollect Started...");
        logger.info("Request: " + httpServletRequest);

        AjaxResponse ajaxResponse = new AjaxResponse(httpServletRequest, httpServletResponse);
        try {
            String workids = ajaxResponse.getRequestParameter("workids");
            String versions = ajaxResponse.getRequestParameter("workitemversionids");
            String keyid1 = ajaxResponse.getRequestParameter("keyid1");

            logger.info("workids : " + workids);
            logger.info("versions : " + versions);
            logger.info("keyid1 : " + keyid1);

            if(workids == null || workids.isEmpty()){
                ajaxResponse.addCallbackArgument("success", false);
                ajaxResponse.addCallbackArgument("message", "Workitems required");
                ajaxResponse.print();
                return;
            }

            String[] workitemid = workids.split(";");
            String[] workitemversionid = versions.split(";");

            SafeSQL safeSQL = new SafeSQL();

            // validate sample  not collected
            for(int i=0; i<workitemid.length; i++){
                String checkQuery = "select collectedsampleid from u_requesttest where u_personrequestid = " + safeSQL.addVar(keyid1) +
                                " and workitemid = " + safeSQL.addVar(workitemid[i]);
                logger.info("Validation Query : " + checkQuery);
                DataSet ds = getQueryProcessor().getPreparedSqlDataSet(checkQuery, safeSQL.getValues());
                safeSQL.reset();

                if(ds.getRowCount()>0){
                    String collectedSampleId = ds.getValue(0, "collectedsampleid");
                    if (collectedSampleId != null && !collectedSampleId.trim().isEmpty()) {
                        throw new SapphireException("Sample is already collected for Work Item : " + workitemid[i]);
                    }
                }
            }

            // create Sample
            PropertyList propertyList = new PropertyList();
            propertyList.setProperty(AddSDI.PROPERTY_SDCID, "Sample");
            getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, propertyList);

            String sampleId = propertyList.getProperty("newkeyid1");
            logger.info("Created Sample : " + sampleId);


            // read sample status & sample type
            String sampleStatus = "";
            String sampleTypeId = "";
            String sampleQuery = "select samplestatus, sampletypeid from s_sample " +
                    "where s_sampleid = " + safeSQL.addVar(sampleId);
            DataSet sampleDS = getQueryProcessor().getPreparedSqlDataSet(sampleQuery, safeSQL.getValues());
            safeSQL.reset();

            if(sampleDS.getRowCount() > 0) {
                sampleStatus = sampleDS.getValue(0, "samplestatus");
                sampleTypeId = sampleDS.getValue(0, "sampletypeid");
            }
            logger.info("Sample Status : " + sampleStatus);
            logger.info("Sample Type : " + sampleTypeId);


            // update request test and add work items
            for(int i=0; i<workitemid.length; i++){
                String updateQuery = "update u_requesttest set collectedsampleid = " + safeSQL.addVar(sampleId) +
                        ", samplestatus = " + safeSQL.addVar(sampleStatus) + ", sampletypeid = " + safeSQL.addVar(sampleTypeId) +
                        " where u_personrequestid = " + safeSQL.addVar(keyid1) + " and workitemid = " + safeSQL.addVar(workitemid[i]);

                logger.info("Update query : " + updateQuery);

                int updated = getQueryProcessor().execPreparedUpdate(updateQuery, safeSQL.getValues());
                logger.info("Rows updated : " + updated);
                if(updated < 1){
                    throw new SapphireException("Update failed for workitem " + workitemid[i]);
                }
                safeSQL.reset();

                PropertyList workItemProp = new PropertyList();
                workItemProp.setProperty(AddSDIWorkItem.PROPERTY_SDCID, "Sample");
                workItemProp.setProperty(AddSDIWorkItem.PROPERTY_KEYID1, sampleId);
                workItemProp.setProperty(AddSDIWorkItem.PROPERTY_WORKITEMID, workitemid[i]);
                workItemProp.setProperty(AddSDIWorkItem.PROPERTY_WORKITEMVERSIONID, workitemversionid[i]);
                getActionProcessor().processAction(AddSDIWorkItem.ID, AddSDIWorkItem.VERSIONID, workItemProp);
            }

            ajaxResponse.addCallbackArgument("success", true);
            ajaxResponse.addCallbackArgument("sampleid", sampleId);
            ajaxResponse.addCallbackArgument("message", "Sample collected successfully.");

        }
        catch(Exception exception){
            logger.error("SampleCollect Ajax error", exception);
            ajaxResponse.addCallbackArgument("success", false);
            ajaxResponse.addCallbackArgument("sampleid", "");
            ajaxResponse.addCallbackArgument("message", exception.getMessage());
        }

        ajaxResponse.print();

    }
}
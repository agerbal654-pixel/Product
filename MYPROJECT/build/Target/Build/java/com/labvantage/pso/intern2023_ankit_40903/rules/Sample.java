package com.labvantage.pso.intern2023_ankit_40903.rules;
import sapphire.accessor.ActionException;
import sapphire.SapphireException;
import sapphire.action.BaseSDCRules;
import sapphire.action.EditSDI;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;
public class Sample extends BaseSDCRules {
    public void postEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
        String sampleIds[] = actionProps.getProperty("keyid1").split(";");
        SafeSQL sfSQL = new SafeSQL();

        String statusQuery = "SELECT s.samplestatus as sampleStatus, " +
                "u1.u_patientrequests3id as patientRequestId, s.moddt as modifyDate " +
                "from s_sample as s inner join u_patientrequest3_detail as u1 on s.s_sampleid = u1.collectedsample " +
                "inner join u_patientrequest3_detail as u2 on u1.u_patientrequests3id = u2.u_patientrequests3id" +
                " where u2.collectedsample ="+ sfSQL.addVar(sampleIds[0]) +"";

        DataSet sampleStatusDs = getQueryProcessor().getPreparedSqlDataSet(statusQuery, sfSQL.getValues());
        sfSQL.reset();

        if(sampleStatusDs!= null && sampleStatusDs.getRowCount()> 0){
            for(int index = 0;index<sampleStatusDs.getRowCount();index++) {
                String sStatus = sampleStatusDs.getValue(index, "sampleStatus");
                if (!sStatus.equalsIgnoreCase("Completed")) {
                    return;
                }
            }

            PropertyList patientRequestStatusPl = new PropertyList();
            patientRequestStatusPl.setProperty(EditSDI.PROPERTY_SDCID,"PatientRequests3");
            patientRequestStatusPl.setProperty(EditSDI.PROPERTY_KEYID1, sampleStatusDs.getValue(0,"patientRequestId"));
            patientRequestStatusPl.setProperty("status", "Completed");
            patientRequestStatusPl.setProperty("completeddate",sampleStatusDs.getValue(0,"modifyDate"));
            try {
                getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, patientRequestStatusPl);
            }
            catch (ActionException ae){
                Logger.logInfo(ae.getMessage());
            }
        }
    }
}

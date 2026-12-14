package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.action.*;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * As per FRS ID - 161110_FTU_BAMBOO_SMILE_2.0_V10.9_V1.0  ( TU_FRS_25, FRS_022a )
 *
 * This custom Action is required to develop the FRS no - TU_FRS_25, FRS_022a
 * solve the mantis no - 26510
 */
public class ResultReintegration extends BaseAction {

    public void processAction(PropertyList actionProps) throws SapphireException{

        String requestid = actionProps.getProperty("requestid");
        String dataitemdetail = actionProps.getProperty("dataitemdetail");
        String reason  = actionProps.getProperty("reason");        
 

        //Get the workorder info w.r.t. selected requestid
        DataSet dsWorkOrderInfo = getWorkOrderInfo(requestid);

        String workorderid = dsWorkOrderInfo.getValue(0, "u_workorderid");
        //Check Current Workorder id status
        String workorderstatus = dsWorkOrderInfo.getValue(0, "status");
        if (workorderstatus.equals("In Progress") || workorderstatus.equals("Completed")){
        	
           	DataSet dsResultReintegrationInfo = new DataSet();

        	dsResultReintegrationInfo.addColumn("keyid1", DataSet.STRING);
        	dsResultReintegrationInfo.addColumn("paramlistid", DataSet.STRING);
        	dsResultReintegrationInfo.addColumn("paramlistversionid", DataSet.STRING);
        	dsResultReintegrationInfo.addColumn("variantid", DataSet.STRING);
        	dsResultReintegrationInfo.addColumn("dataset", DataSet.STRING);
        	dsResultReintegrationInfo.addColumn("paramid", DataSet.STRING);
        	dsResultReintegrationInfo.addColumn("paramtype", DataSet.STRING);
        	dsResultReintegrationInfo.addColumn("replicateid", DataSet.STRING);


            String[] arr_dataitemdetail = dataitemdetail.split("%3B");
            for (int i = 0; i < arr_dataitemdetail.length; i++) {
            	
            	String[] arr_temp = arr_dataitemdetail[i].split(";");
            	
            	int row=dsResultReintegrationInfo.addRow();
            	
            	dsResultReintegrationInfo.setValue(row, "keyid1", arr_temp[0]);
            	dsResultReintegrationInfo.setValue(row, "paramlistid", arr_temp[1]);
            	dsResultReintegrationInfo.setValue(row, "paramlistversionid", arr_temp[2]);
            	dsResultReintegrationInfo.setValue(row, "variantid", arr_temp[3]);
            	dsResultReintegrationInfo.setValue(row, "dataset", arr_temp[4]);
            	dsResultReintegrationInfo.setValue(row, "paramid", arr_temp[5]);
            	dsResultReintegrationInfo.setValue(row, "paramtype", arr_temp[6]);
            	dsResultReintegrationInfo.setValue(row, "replicateid", arr_temp[7]);
            }
            
    		Logger.logDebug("dsResultReintegrationInfo inputting : \n".concat(dsResultReintegrationInfo.toString()));



            try {
            	
                //Dataitem unrelease 
                DataItemUnRelase(dsResultReintegrationInfo, reason);
                
                PropertyList pl = new PropertyList();
        		pl.setProperty("sdcid", "Sample");
        		pl.setProperty("keyid1", dsResultReintegrationInfo.getColumnValues("keyid1",";"));
        		getActionProcessor().processAction("UpdateDatasetStatus", "1", pl);
        		getActionProcessor().processAction("SyncSDIWIStatus", "1", pl);
        		
                //Sample status update
               updateSampleStatus(dsResultReintegrationInfo.getColumnValues("keyid1",";"));
                
                //Workorder Status update
                updateWorkorderStatus(workorderid, reason);

            } catch (Exception e) {
                e.printStackTrace();
                throw new SapphireException();
            }
        } else {
            throw new SapphireException("Action failed: The current WorkOrder for selected results is not at In Progress or Completed status");
        }
    }

    private void DataItemUnRelase(DataSet dsResultReintegrationInfo, String reason) throws SapphireException {

        PropertyList propertyList = new PropertyList();

        propertyList.setProperty(EditDataItem.PROPERTY_SDCID, "Sample");
        propertyList.setProperty(EditDataItem.PROPERTY_KEYID1, dsResultReintegrationInfo.getColumnValues("keyid1",";"));
        propertyList.setProperty(EditDataItem.PROPERTY_PARAMLISTID, dsResultReintegrationInfo.getColumnValues("paramlistid",";"));
        propertyList.setProperty(EditDataItem.PROPERTY_PARAMLISTVERSIONID, dsResultReintegrationInfo.getColumnValues("paramlistversionid",";"));
        propertyList.setProperty(EditDataItem.PROPERTY_VARIANTID, dsResultReintegrationInfo.getColumnValues("variantid",";"));
        propertyList.setProperty(EditDataItem.PROPERTY_DATASET, dsResultReintegrationInfo.getColumnValues("dataset",";"));
        propertyList.setProperty(EditDataItem.PROPERTY_PARAMID, dsResultReintegrationInfo.getColumnValues("paramid",";"));
        propertyList.setProperty(EditDataItem.PROPERTY_PARAMTYPE, dsResultReintegrationInfo.getColumnValues("paramtype",";"));
        propertyList.setProperty(EditDataItem.PROPERTY_REPLICATEID, dsResultReintegrationInfo.getColumnValues("replicateid",";"));
        propertyList.setProperty(EditDataItem.PROPERTY_PROPSMATCH, "Y");
        propertyList.setProperty("auditreason", reason);

        try {
            getActionProcessor().processAction(UnReleaseDataItem.ID, UnReleaseDataItem.VERSIONID, propertyList);
        } catch (Exception e) {
            Logger.logInfo("Error to execute the action............"+e.getLocalizedMessage()+" Cause : "+e.getCause());
            throw new SapphireException();
        }
    }



 
    /**
     * Method to update Sample
     * @param keyid1
     */
    private void updateSampleStatus(String keyid1) {
        PropertyList propertyList = new PropertyList();

        propertyList.setProperty(EditSDI.PROPERTY_SDCID, "Sample");
        propertyList.setProperty(EditSDI.PROPERTY_KEYID1, keyid1);
        propertyList.setProperty("samplestatus", "InProgress");

        try {
            getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, propertyList);
        } catch (Exception e) {
            Logger.logInfo("Error to execute the action............"+e.getLocalizedMessage()+" Cause : "+e.getCause());
        }
    }

  
    /**
     * Method to update workorder
     * @param keyid1
     * @param status
     * @param reason
     */
    private void updateWorkorderStatus(String keyid1, String reason) {

        PropertyList propertyList = new PropertyList();

        propertyList.setProperty(EditSDI.PROPERTY_SDCID, "WorkOrder");
        propertyList.setProperty(EditSDI.PROPERTY_KEYID1, keyid1);
        propertyList.setProperty("u_reintegrationreason", reason);
        propertyList.setProperty("u_reintegrationdemand", "N");
        propertyList.setProperty("auditreason", reason);

        try {
            getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, propertyList);
        } catch (Exception e) {
            Logger.logInfo("Error to execute the action............"+e.getLocalizedMessage()+" Cause : "+e.getCause());
        }
    }


    /**
     * Method to get the workorder info
     * @param requestid
     * @return
     */
    private DataSet getWorkOrderInfo(String requestid) {
        DataSet dataSet = new DataSet();
        String strSql = "select u_workorderid, status, createdt from U_WORKORDER where requestid = '"+requestid+"' order by createdt desc";
        try {
            dataSet = getQueryProcessor().getSqlDataSet(strSql);
        } catch (Exception e){
            Logger.logInfo("Error to get the workorder info w.r.t. requestid = "+requestid);
        }
        return dataSet;
    }

}

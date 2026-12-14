package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import com.labvantage.sapphire.actions.sdi.AddSDIDetail;
import com.labvantage.sapphire.actions.storage.EditTrackItem;


import sapphire.custom.danoneworld.util.UnitUtil;

import com.labvantage.opal.exception.ActionBlockException;
import com.labvantage.sapphire.actions.sdi.EditSDI;
import com.labvantage.sapphire.stability.action.SetupSampleForWOComp;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * @author Anass BOUNHAR
 * @action  PicklistCompletion,1
 * @Creation: 2019/05/23
 * @Description: FRS_31
 * 
 *	1.	Run the OOB “Pre Complete” action. It generates sample identifiers for selected workorders
 *	2.	Complete the selected workorders
 *	3.	Decrease the current container quantity linked to the workorder’study condition by the pull quantity defined on current workorder. This will help user to make inventory by study if required a day. In case a study is stored in different shelf, decrease container for which the quantity is not equals to 0.
 * Requirement : Quantity should be Container for the Workorder and Study Trackitem
 * FRS 190318_FDS_DANONE_BASTA_1.14 FRS_31 PicklistCompletion button
 */

public class PicklistCompletion extends BaseAction {

	public void processAction(PropertyList properties) throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(),"ACTION PicklistCompletion START...");
		String sWorkOrders = properties.getProperty("keyid1");
		String samplesResult = "";
		Logger.logDebug( this.getClass().getSimpleName(), "workorders :"+sWorkOrders);

		//Validation for ruuning action only on uncompleted workorders
		StringBuilder sbWO = new StringBuilder();
		sbWO.append("SELECT  workorderid, workorderstatus,  ");
		sbWO.append("CASE  workorderstatus WHEN 'Complete' THEN  workorderstatus ");
		sbWO.append("      ELSE 'ToComplete' END as status  ");
		sbWO.append("FROM  workorder  ");
		sbWO.append("WHERE  workorderid IN ('").append(sWorkOrders.replaceAll(";","','")).append("') ");
		DataSet dsWO = this.getQueryProcessor().getSqlDataSet(sbWO.toString());
		Logger.logDebug( this.getClass().getSimpleName(), "dsWO:"+dsWO.getRowCount() );

		HashMap<String,String> hmFilter=new HashMap<String,String>();
		hmFilter.put("status","ToComplete");

		DataSet dsUncompletedWO=dsWO.getFilteredDataSet(hmFilter);

		if (dsUncompletedWO.getRowCount() > 0) {

			String sWorkOrdersToComplete = dsUncompletedWO.getColumnValues("workorderid", ";");
			Logger.logDebug(this.getClass().getSimpleName(),"sWorkOrderID to Complete:"+sWorkOrdersToComplete);

			StringBuilder sbWOInfo = new StringBuilder();
			sbWOInfo.append("SELECT  workorder.workorderid ,workorder.studyid ,s.containertypeid ,CONTAINERTYPE.sizevalue ,CONTAINERTYPE.sizeunits  ");
			sbWOInfo.append(",sc.scheduleconditionid ,workorder.scheduleplanid ,workorder.scheduleplanitemid ,wp.propertyvalue ,wp.propertyid ");
			sbWOInfo.append(",trackitem.trackitemid ,trackitem.qtycurrent ,trackitem.qtyunits ,trackitem.qtycurrenttype  ");
			sbWOInfo.append("FROM  WORKORDER ");
			sbWOInfo.append("JOIN study s ON s.studyid=WORKORDER.studyid ");
			sbWOInfo.append("JOIN CONTAINERTYPE ON CONTAINERTYPE.CONTAINERTYPEID = s.CONTAINERTYPEID ");
			sbWOInfo.append("JOIN SCHEDULEPLANITEM ON ");
			sbWOInfo.append("	WORKORDER.SCHEDULEPLANID = SCHEDULEPLANITEM.SCHEDULEPLANID ");
			sbWOInfo.append("	AND WORKORDER.SCHEDULEPLANITEMID = SCHEDULEPLANITEM.SCHEDULEPLANITEMID ");
			sbWOInfo.append("JOIN SCHEDULECONDITION SC ON ");
			sbWOInfo.append("	SC.SCHEDULEPLANID = WORKORDER.SCHEDULEPLANID ");
			sbWOInfo.append("	AND SC.SCHEDULECONDITIONID = SCHEDULEPLANITEM.SCHEDULECONDITIONID ");
			sbWOInfo.append("JOIN SCHEDULECONDITION_TRACKITEM SCT ON ");
			sbWOInfo.append("	SCT.SCHEDULEPLANID = WORKORDER.SCHEDULEPLANID   ");
			sbWOInfo.append("	AND SCT.SCHEDULECONDITIONID = SCHEDULEPLANITEM.SCHEDULECONDITIONID ");
			sbWOInfo.append("JOIN TRACKITEM ON ");
			sbWOInfo.append("	TRACKITEM.TRACKITEMID = SCT.TRACKITEMID ");
			sbWOInfo.append("	AND TRACKITEM.QTYCURRENT > 0 ");
			sbWOInfo.append("JOIN WORKORDERPROPERTY wp ON wp.PROPERTYID in ('quantity','units') AND WORKORDER.WORKORDERID=wp.WORKORDERID ");
			sbWOInfo.append("WHERE  workorder.workorderid IN ('").append(sWorkOrdersToComplete.replaceAll(";","','")).append("') ");
			DataSet dsInfoUncompletedWO = this.getQueryProcessor().getSqlDataSet(sbWOInfo.toString());
			dsInfoUncompletedWO.sort("workorderid");
			Logger.logDebug( this.getClass().getSimpleName(), "dsInfoUncompletedWO:"+dsInfoUncompletedWO.getRowCount() );
			dsInfoUncompletedWO.showData();




			//1.	Running the OOB Pre Complete action (SetupSampleForWOComp,1) 
			//It generates sample identifiers for selected workorders

			PropertyList plPreComplete = new PropertyList();
			plPreComplete.setProperty(SetupSampleForWOComp.PROPERTY_WORKORDERID, sWorkOrdersToComplete);
			plPreComplete.setProperty(SetupSampleForWOComp.PROPERTY_SEPARATOR, ";");
			try {
				this.getActionProcessor().processAction(SetupSampleForWOComp.ID, SetupSampleForWOComp.VERSIONID, plPreComplete);
			}catch (SapphireException s) {
				throw new SapphireException(s.getCause());
			}

			ArrayList<DataSet> alGroupByWorkOrder = dsInfoUncompletedWO.getGroupedDataSets("workorderid");

			DataSet dsToCompleteWO = new DataSet(connectionInfo);
			dsToCompleteWO.addColumn("keyid1", DataSet.STRING);
			dsToCompleteWO.addColumn("wop_pulledamounts", DataSet.STRING);
			dsToCompleteWO.addColumn("studyid", DataSet.STRING);
			dsToCompleteWO.addColumn("scheduleplanitemid", DataSet.STRING);
			dsToCompleteWO.addColumn("scheduleplanid", DataSet.STRING);
			dsToCompleteWO.addColumn("conditionid", DataSet.STRING);
			dsToCompleteWO.addColumn("nbcontainers", DataSet.STRING);
			dsToCompleteWO.addColumn("sizevalue", DataSet.STRING);
			dsToCompleteWO.addColumn("sizeunits", DataSet.STRING);

			Double restToSub = new Double(0);


			DataSet dsUpdateTreackitemWO = new DataSet(connectionInfo);
			dsUpdateTreackitemWO.addColumn("keyid1", DataSet.STRING);
			dsUpdateTreackitemWO.addColumn("qtycurrenttype", DataSet.STRING);
			dsUpdateTreackitemWO.addColumn("qtycurrent", DataSet.STRING);


			for(Iterator<DataSet> it = alGroupByWorkOrder.iterator();it.hasNext();){

				DataSet dsOneWO = (DataSet)it.next();
				boolean bWOcontainer=false;
				String sContainerSize= dsOneWO.getValue(0, "sizevalue");
				String sContainerUnits=dsOneWO.getValue(0, "sizeunits");


				dsOneWO.sort("qtycurrent D,trackitemid D");

				ArrayList<DataSet> alGroupByTrackitem = dsOneWO.getGroupedDataSets("trackitemid");

				for(Iterator<DataSet> it2 = alGroupByTrackitem.iterator();it2.hasNext();){

					DataSet dsOneTrackitem = (DataSet)it2.next();
					if (!bWOcontainer){
						String sQuantity="";
						String sUnit="";


						for (int i = 0; i < dsOneTrackitem.getRowCount(); i++){
							if (dsOneTrackitem.getValue(i, "propertyid").equals("quantity"))
								sQuantity=dsOneTrackitem.getValue(i, "propertyvalue");
							if (dsOneTrackitem.getValue(i, "propertyid").equals("units"))
								sUnit=dsOneTrackitem.getValue(i, "propertyvalue");
						}

						Double resConvert = convertToNbContainer(sContainerSize, sContainerUnits, sQuantity, sUnit);
						String sResConvertValue ="";
						Logger.logDebug( this.getClass().getSimpleName(), "res :"+resConvert );
						if ((resConvert % 1) == 0){//to delete .0
							sResConvertValue= Integer.toString(resConvert.intValue());
						}else{
							sResConvertValue= Double.toString(resConvert);
						}

						int row=dsToCompleteWO.addRow();
						dsToCompleteWO.setValue(row, "keyid1", dsOneTrackitem.getValue(0, "workorderid"));
						dsToCompleteWO.setValue(row, "wop_pulledamounts", dsOneTrackitem.getValue(0, "workorderid")+";"+sQuantity);
						dsToCompleteWO.setValue(row, "studyid", dsOneTrackitem.getValue(0, "studyid"));
						dsToCompleteWO.setValue(row, "scheduleplanitemid", dsOneTrackitem.getValue(0, "scheduleplanitemid"));
						dsToCompleteWO.setValue(row, "scheduleplanid", dsOneTrackitem.getValue(0, "scheduleplanid"));
						dsToCompleteWO.setValue(row, "conditionid", dsOneTrackitem.getValue(0, "scheduleconditionid"));
						dsToCompleteWO.setValue(row, "nbcontainers", sResConvertValue);
						dsToCompleteWO.setValue(row, "sizevalue", String.valueOf(dsOneTrackitem.getDouble(0, "sizevalue")));
						dsToCompleteWO.setValue(row, "sizeunits", dsOneTrackitem.getValue(0, "sizeunits"));

						restToSub=resConvert;
						bWOcontainer=true;
					}

					String sTrackItemID = dsOneTrackitem.getString(0, "trackitemid");
					Double dTrackItemQty = dsOneTrackitem.getDouble(0, "qtycurrent");
					String sQtyCurrentType = dsOneTrackitem.getString( 0, "qtycurrenttype");
					String sQtyUnits = dsOneTrackitem.getString( 0, "qtyunits" );

					Logger.logInfo(this.getClass().getSimpleName(),"Trackitem id : "+sTrackItemID);
					Logger.logDebug(this.getClass().getSimpleName(),"quantity : "+dTrackItemQty);
					Logger.logDebug( this.getClass().getSimpleName(), "units :"+ sQtyUnits );
					Logger.logDebug( this.getClass().getSimpleName(),"qtycurrenttype :"+ sQtyCurrentType );
					Logger.logDebug( this.getClass().getSimpleName(), "restToSub:"+restToSub );


					//Decrease the current container quantity linked to the workorder’study condition 
					//by the pull quantity defined on current workorder. 
					//This will help user to make inventory by study if required a day. 
					//In case a study is stored in different shelf, 
					//decrease container for which the quantity is not equals to 0.
					if (dTrackItemQty>=restToSub) {

						int row2=dsUpdateTreackitemWO.addRow();
						dsUpdateTreackitemWO.setValue(row2, "keyid1", dsOneTrackitem.getValue(0, "trackitemid"));
						dsUpdateTreackitemWO.setValue(row2, "qtycurrenttype", dsOneTrackitem.getValue(0, "qtycurrenttype"));
						dsUpdateTreackitemWO.setValue(row2, "qtycurrent", String.valueOf(dTrackItemQty-restToSub));
						break;
					}else if(dTrackItemQty<restToSub) {

						int row2=dsUpdateTreackitemWO.addRow();
						dsUpdateTreackitemWO.setValue(row2, "keyid1", dsOneTrackitem.getValue(0, "trackitemid"));
						dsUpdateTreackitemWO.setValue(row2, "qtycurrenttype", dsOneTrackitem.getValue(0, "qtycurrenttype"));
						dsUpdateTreackitemWO.setValue(row2, "qtycurrent", "0");

						restToSub = restToSub-dTrackItemQty;
					}
				}

			}


			Logger.logDebug( this.getClass().getSimpleName(), "dsToCompleteWO:"+dsToCompleteWO.getRowCount() );
			dsToCompleteWO.showData();

			PropertyList plAddSDIDetail = new PropertyList();
			plAddSDIDetail.setProperty( AddSDIDetail.PROPERTY_SDCID, "WorkOrderSDC" );
			plAddSDIDetail.setProperty( "workorderid", dsToCompleteWO.getColumnValues( "keyid1", ";" ) );
			plAddSDIDetail.setProperty( "propertyid", sapphire.util.StringUtil.repeat( "nbcontainer", dsToCompleteWO.getRowCount(), ";" ));
			plAddSDIDetail.setProperty(  AddSDIDetail.PROPERTY_LINKID, "WorkOrderProperties" );
			plAddSDIDetail.setProperty( "propertyvalue", dsToCompleteWO.getColumnValues( "nbcontainers", ";" ) );
			this.getActionProcessor().processAction( AddSDIDetail.ID, AddSDIDetail.VERSIONID, plAddSDIDetail );

			PropertyList plCompleteWorkOrder = new PropertyList();
			plCompleteWorkOrder.setProperty(EditSDI.PROPERTY_SDCID,"WorkOrderSDC");
			plCompleteWorkOrder.setProperty(EditSDI.PROPERTY_KEYID1,dsToCompleteWO.getColumnValues( "keyid1", ";" ) );
			plCompleteWorkOrder.setProperty("wop_pulledamounts",dsToCompleteWO.getColumnValues( "wop_pulledamounts", "|" ).replace(";", "#semicolon#"));
			plCompleteWorkOrder.setProperty("studyid",dsToCompleteWO.getColumnValues( "studyid", ";" ));
			plCompleteWorkOrder.setProperty("workorderstatus",sapphire.util.StringUtil.repeat( "Complete", dsToCompleteWO.getRowCount(), ";" ));
			plCompleteWorkOrder.setProperty("completedt",sapphire.util.StringUtil.repeat( "N", dsToCompleteWO.getRowCount(), ";" ));
			plCompleteWorkOrder.setProperty("scheduleplanitemid",dsToCompleteWO.getColumnValues( "scheduleplanitemid", ";" ) );
			plCompleteWorkOrder.setProperty("scheduleplanid",dsToCompleteWO.getColumnValues( "scheduleplanid", ";" ) );
			plCompleteWorkOrder.setProperty("conditionid",dsToCompleteWO.getColumnValues( "conditionid", ";" ) );
			plCompleteWorkOrder.setProperty("propsmatch","Y");
			this.getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, plCompleteWorkOrder);

			Logger.logDebug( this.getClass().getSimpleName(), "dsUpdateTreackitemWO:"+dsUpdateTreackitemWO.getRowCount() );
			dsUpdateTreackitemWO.showData();
			PropertyList plEditTrackitemWO = new PropertyList();
			plEditTrackitemWO.setProperty(EditSDI.PROPERTY_SDCID, "TrackItemSDC");
			plEditTrackitemWO.setProperty(EditSDI.PROPERTY_KEYID1, dsUpdateTreackitemWO.getColumnValues( "keyid1", ";" ));
			plEditTrackitemWO.setProperty( "qtycurrenttype", dsUpdateTreackitemWO.getColumnValues( "qtycurrenttype", ";" ) );
			plEditTrackitemWO.setProperty("qtycurrent", dsUpdateTreackitemWO.getColumnValues( "qtycurrent", ";" ));
			this.getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, plEditTrackitemWO);


			StringBuilder sbSamplesWO = new StringBuilder();
			sbSamplesWO.append("SELECT ");
			sbSamplesWO.append("	distinct s_sampleid, WORKORDERID, TRACKITEMID, QTYCURRENT, QTYUNITS, U_NBCONTAINER  ");
			sbSamplesWO.append("FROM ");
			sbSamplesWO.append("	S_SAMPLE ");
			sbSamplesWO.append("JOIN TRACKITEM ON   ");
			sbSamplesWO.append("	TRACKITEM.LINKSDCID = 'Sample'   ");
			sbSamplesWO.append("	AND TRACKITEM.LINKKEYID1 = S_SAMPLE.S_SAMPLEID   ");
			sbSamplesWO.append("WHERE ");
			sbSamplesWO.append("	S_SAMPLE.WORKORDERID in ('").append(sWorkOrders.replaceAll(";","','")).append("') ");
			DataSet dsSamplesWO = this.getQueryProcessor().getSqlDataSet(sbSamplesWO.toString());

			Logger.logDebug( this.getClass().getSimpleName(), "dsSamplesWO:"+dsSamplesWO.getRowCount() );
			dsSamplesWO.showData();

			DataSet dsTrackitemToUpdate=new DataSet(connectionInfo);
			dsTrackitemToUpdate.addColumn("trackitemid", DataSet.STRING);
			dsTrackitemToUpdate.addColumn("nbcontainer", DataSet.STRING);

			dsSamplesWO.sort("workorderid");

			ArrayList<DataSet> alGroupByWorkorder = dsSamplesWO.getGroupedDataSets("workorderid");

			for(Iterator<DataSet> it = alGroupByWorkorder.iterator();it.hasNext();){

				DataSet dsSamplesOneWO = (DataSet)it.next();

				hmFilter.clear();
				hmFilter.put("keyid1",dsSamplesOneWO.getValue(0, "workorderid", ""));
				int findrow=dsToCompleteWO.findRow(hmFilter);

				if (findrow>=0){

					String sContainerSize=dsToCompleteWO.getValue(findrow, "sizevalue");
					String sContainerUnits=dsToCompleteWO.getValue(findrow, "sizeunits");

					for (int i = 0; i < dsSamplesOneWO.getRowCount(); i++){

						if (dsSamplesWO.getDouble(i, "u_nbcontainer", -1)<0){

							Double dNbContainer = convertToNbContainer(sContainerSize, sContainerUnits, dsSamplesOneWO.getValue(i, "qtycurrent"), dsSamplesOneWO.getValue(i, "qtyunits"));
							int row=dsTrackitemToUpdate.addRow();
							dsTrackitemToUpdate.setValue(row, "trackitemid", dsSamplesOneWO.getValue(i, "trackitemid"));
							dsTrackitemToUpdate.setValue(row, "nbcontainer", String.valueOf(dNbContainer));
						}
					}
				}
			}

			Logger.logDebug( this.getClass().getSimpleName(), "dsTrackitemToUpdate:"+dsTrackitemToUpdate.getRowCount() );
			dsTrackitemToUpdate.showData();

			PropertyList plEditTrackitemSample = new PropertyList();
			plEditTrackitemSample.setProperty( EditSDI.PROPERTY_SDCID, "TrackItemSDC" );
			plEditTrackitemSample.setProperty( EditSDI.PROPERTY_KEYID1, dsTrackitemToUpdate.getColumnValues( "trackitemid", ";" ) );
			plEditTrackitemSample.setProperty( "u_nbcontainer", dsTrackitemToUpdate.getColumnValues( "nbcontainer", ";" ) );
			this.getActionProcessor().processAction( EditSDI.ID, EditSDI.VERSIONID, plEditTrackitemSample );


			Logger.logDebug( this.getClass().getSimpleName(), "samples:"+dsSamplesWO.getColumnValues("s_sampleid",";") );
			properties.setProperty("samples", dsSamplesWO.getColumnValues("s_sampleid",";"));

		}else{

			StringBuilder sbSamples = new StringBuilder();
			sbSamples.append("SELECT ");
			sbSamples.append("	distinct s_sampleid ");
			sbSamples.append("FROM ");
			sbSamples.append("	S_SAMPLE ");
			sbSamples.append("WHERE ");
			sbSamples.append("	S_SAMPLE.WORKORDERID in ('").append(sWorkOrders.replaceAll(";","','")).append("') ");
			DataSet dsSamples = this.getQueryProcessor().getSqlDataSet(sbSamples.toString());
			Logger.logDebug( this.getClass().getSimpleName(), "dsSamples:"+dsSamples.getRowCount() );
			Logger.logDebug( this.getClass().getSimpleName(), dsSamples );

			Logger.logDebug( this.getClass().getSimpleName(), "samples:"+dsSamples.getColumnValues("s_sampleid",";") );
			properties.setProperty("samples", dsSamples.getColumnValues("s_sampleid",";"));
		}

		Logger.logInfo( this.getClass().getSimpleName(), "ACTION PicklistCompletion END" );

	}

	Double convertToNbContainer(String sContainerSize, String sContainerUnits, String sQuantity, String sQuantityUnits) throws SapphireException{

		Double res = UnitUtil.covertToContainersFromUnitsWithoutRound( this.getQueryProcessor(), sContainerSize, sContainerUnits, sQuantity, sQuantityUnits ) ;

		return res;
	}

}

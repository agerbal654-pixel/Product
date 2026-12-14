package sapphire.custom.danoneworld;


import java.util.ArrayList;


import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;


/**
 * <B>Description:</B>
 * Action RemeasureDataSetCust (replace RemeasureDataSet) can permit user to RemeasureDataSet for multi sample

 * @author Frédéric RABER
 * <BR>SPLIMS LabVantage
 * @version  RemeasureDataSetCust.java
 * <BR> Creation: 2015/08/26
 * <BR> Modification:
 */
public class RemeasureDataSetCust extends BaseAction{


	public ActionProcessor ap = null;


	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("RemeasureDataSetCust","----------------- ACTION RemeasureDataSetCust START ----------------");
		try{
			ap = this.getActionProcessor();

			//get input parameter
			String sAuditreason=props.getProperty("auditreason","");
			String sNewDSStatus=props.getProperty("newdsstatus","");
			DataSet dsInput=new DataSet();
			populateDsInput(props, dsInput);

			dsInput.sort("keyid1");
			ArrayList alDsInputBySample=dsInput.getGroupedDataSets("keyid1");
			for(int i=0;i<alDsInputBySample.size();i++){
				DataSet dsOneSample=(DataSet)alDsInputBySample.get(i);
				
				ArrayList alByDataSet = dsOneSample.getGroupedDataSets("paramlistid,paramlistversionid,variantid,dataset");
				for(int j=0;j<alByDataSet.size();j++){
					DataSet dsOneDataSet=(DataSet)alByDataSet.get(j);
					//Process RemeasureDataSet Standard Action for One Sample (Error when different parameter keyid1 in Action )
					PropertyList pl = new PropertyList();
					pl.setProperty("sdcid", "Sample");
					pl.setProperty("keyid1", dsOneDataSet.getValue(0,"keyid1",""));
					pl.setProperty("paramlistid", dsOneDataSet.getColumnValues("paramlistid",";"));
					pl.setProperty("paramlistversionid", dsOneDataSet.getColumnValues("paramlistversionid",";"));
					pl.setProperty("variantid", dsOneDataSet.getColumnValues("variantid",";"));
					pl.setProperty("dataset", dsOneDataSet.getColumnValues("dataset",";"));
					pl.setProperty("newdsstatus", sNewDSStatus);
					if(!sAuditreason.equals("")){
						pl.setProperty("auditreason", sAuditreason);
					}
					
					pl.setProperty("u_departmentid", dsOneDataSet.getColumnValues("u_departmentid",";"));
					pl.setProperty("u_relevant", dsOneDataSet.getColumnValues("u_relevant",";"));
					pl.setProperty("u_relevant_conformity", dsOneDataSet.getColumnValues("u_relevant_conformity",";"));
					pl.setProperty("u_qcshipmentflag",dsOneDataSet.getColumnValues("u_qcshipmentflag",";"));
					pl.setProperty("propsmatch", "Y");
					
					ap.processAction("RemeasureDataSet", "1", pl);
					
				}

				
			}
/*
			//Process UpdateDatasetStatus Action
			PropertyList pl = new PropertyList();
			pl.setProperty("sdcid", "Sample");
			pl.setProperty("keyid1", OpalUtil.getUniqueValues(dsInput.getColumnValues("keyid1",";"),";"));
			pl.setProperty("eventnotify", "Y");
			if(!sAuditreason.equals("")){
				pl.setProperty("auditreason", sAuditreason);
			}
			ap.processAction("UpdateDatasetStatus", "1", pl);

			//Process SyncSDIDataSetStatus Action
			pl = new PropertyList();
			pl.setProperty("sdcid", "Sample");
			pl.setProperty("keyid1", OpalUtil.getUniqueValues(dsInput.getColumnValues("keyid1",";"),";"));
			if(!sAuditreason.equals("")){
				pl.setProperty("auditreason", sAuditreason);
			}
			ap.processAction("SyncSDIDataSetStatus", "1", pl);

*/
		}
		catch (SapphireException sapph_e){
			Logger.logError("RemeasureDataSetCust",(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
			throw new SapphireException("RemeasureDataSetCust",(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
		}catch (Exception e) {
			Logger.logError("RemeasureDataSetCust",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException("RemeasureDataSetCust",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		Logger.logInfo("RemeasureDataSetCust","----------------- ACTION RemeasureDataSetCust END ----------------");
	}

	/**
	 * Method populateDsInput : use to create DataSet dsInput with action input properties
	 * @param props
	 * @param dsInput
	 * @throws SapphireException
	 */
	private void populateDsInput(PropertyList props, DataSet dsInput) throws SapphireException{
		Logger.logInfo("RemeasureDataSetCust","----------------- ACTION RemeasureDataSetCust method populateDsInput START ----------------");

		String sKeyIds=props.getProperty("keyid1","");
		String sParamListIds=props.getProperty("paramlistid","");
		String sVersionIds=props.getProperty("paramlistversionid","");
		String sVariantIds=props.getProperty("variantid","");
		String sDataSetIds=props.getProperty("dataset","");

		if(sKeyIds.equals("")){
			throw new SapphireException("Input properties is empty");
		}


		String[] sKeyid1Tab=StringUtil.split(sKeyIds,";");
		String[] sParamListIdsTab=StringUtil.split(sParamListIds,";");
		String[] sVersionIdsTab=StringUtil.split(sVersionIds,";");
		String[] sVariantIdsTab=StringUtil.split(sVariantIds,";");
		String[] sDataSetIdsTab=StringUtil.split(sDataSetIds,";");
		int iRow=0;
		for(int i=0;i<sKeyid1Tab.length;i++){
			iRow=dsInput.addRow();
			dsInput.setString(iRow,"keyid1",sKeyid1Tab [i]);
			dsInput.setString(iRow,"paramlistid",sParamListIdsTab [i]);
			dsInput.setString(iRow,"paramlistversionid",sVersionIdsTab [i]);
			dsInput.setString(iRow,"variantid",sVariantIdsTab [i]);
			dsInput.setString(iRow,"dataset",sDataSetIdsTab [i]);
			
			StringBuffer sbSdidataInfo = new StringBuffer();
			sbSdidataInfo.append(" SELECT keyid1, paramlistid, paramlistversionid, variantid, dataset, u_departmentid, u_relevant, u_relevant_conformity , u_qcshipmentflag ");
			sbSdidataInfo.append(" FROM sdidata ");
			sbSdidataInfo.append(" WHERE keyid1 = '").append(sKeyid1Tab [i]).append("'");
			sbSdidataInfo.append(" AND paramlistid = '").append(sParamListIdsTab [i]).append("'");
			sbSdidataInfo.append(" AND paramlistversionid = '").append(sVersionIdsTab [i]).append("'");
			sbSdidataInfo.append(" AND variantid = '").append(sVariantIdsTab [i]).append("'");
			sbSdidataInfo.append(" AND dataset = '").append(sDataSetIdsTab [i]).append("'");
			
			DataSet dsSdidataInfo = this.getQueryProcessor().getSqlDataSet(sbSdidataInfo.toString());
			
			dsInput.setString(iRow, "u_departmentid", dsSdidataInfo.getValue(0, "u_departmentid", ""));
			dsInput.setString(iRow, "u_relevant", dsSdidataInfo.getValue(0, "u_relevant", ""));
			dsInput.setString(iRow, "u_relevant_conformity", dsSdidataInfo.getValue(0, "u_relevant_conformity", ""));
			dsInput.setString(iRow,"u_qcshipmentflag",dsSdidataInfo.getValue(0,"u_qcshipmentflag",""));
			
		}
		Logger.logInfo("RemeasureDataSetCust","****CUSTOM INFO : dsInput");
		dsInput.showData();
		Logger.logInfo("RemeasureDataSetCust","----------------- ACTION RemeasureDataSetCust method populateDsInput END ----------------");
	}

}

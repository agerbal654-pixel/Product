package sapphire.custom.danoneworld.rules;


import java.util.HashMap;
import com.labvantage.opal.util.OpalUtil;
import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;


public class HYDREToDoList extends BaseSDCRules{

	private QueryProcessor qp;
	private ActionProcessor ap;


	public boolean requiresBeforeEditImage(){
		return true;
	}

	public void postAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{
		Logger.logInfo("HYDREToDoList.postAdd","----------------- RULES postAdd ON HYDREToDoList START ----------------");
		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();

		DataSet dsPrimary = sdidata.getDataset("primary");
		Logger.logInfo("HYDREToDoList.postAdd","***CUSTOM INFO : dsPrimary");
		dsPrimary.showData();

		if(dsPrimary.getRowCount()>0){
			changeStatusDataImportOpt(OpalUtil.getUniqueValues(dsPrimary.getColumnValues("dataimportoptid",";"),";"));
			changeStatusDataImport(OpalUtil.getUniqueValues(dsPrimary.getColumnValues("dataimportid",";"),";"));
		}

		Logger.logInfo("HYDREToDoList.postAdd","----------------- RULES postAdd ON HYDREToDoList END ----------------");
	}


	public void postEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		Logger.logInfo("HYDREToDoList.postEdit","----------------- RULES postEdit ON HYDREToDoList START ----------------");

		qp = this.getQueryProcessor();
		ap = this.getActionProcessor();

		DataSet dsPrimary = sdiData.getDataset("primary");
		dsPrimary.sort("u_hydretodolistid");
		Logger.logInfo("HYDREToDoList.postEdit","***CUSTOM INFO : dsPrimary");
		dsPrimary.showData();

		DataSet dsInitialprimary = getBeforeEditImage().getDataset("primary");
		dsInitialprimary.sort("u_hydretodolistid");
		Logger.logInfo("HYDREToDoList.postEdit","***CUSTOM INFO : dsInitialprimary");
		dsInitialprimary.showData();

		DataSet dsHydreTDLStatusChange=new DataSet();
		for(int i=0;i<dsPrimary.getRowCount();i++){
			if(!dsPrimary.getValue(i,"hydretodoliststatus","").equals("")
					&&!dsPrimary.getValue(i,"hydretodoliststatus","").equals(dsInitialprimary.getValue(i,"hydretodoliststatus",""))){
				if(dsPrimary.getValue(i,"dataimportid","").equals("")){
					dsPrimary.setString(i,"dataimportid",dsInitialprimary.getValue(i,"dataimportid",""));
				}
				if(dsPrimary.getValue(i,"dataimportoptid","").equals("")){
					dsPrimary.setString(i,"dataimportoptid",dsInitialprimary.getValue(i,"dataimportoptid",""));
				}
				dsHydreTDLStatusChange.copyRow(dsPrimary,i,1);
			}
		}
		if(dsHydreTDLStatusChange.getRowCount()>0){
			changeStatusDataImportOpt(OpalUtil.getUniqueValues(dsHydreTDLStatusChange.getColumnValues("dataimportoptid",";"),";"));
			changeStatusDataImport(OpalUtil.getUniqueValues(dsHydreTDLStatusChange.getColumnValues("dataimportid",";"),";"));
		}

		Logger.logInfo("HYDREToDoList.postEdit","----------------- RULES postEdit ON HYDREToDoList END ----------------");
	}



	public void preDelete(String rsetid, PropertyList actionProps)throws SapphireException{
		Logger.logInfo("HYDREToDoList.preDelete","----------------- RULES HYDREToDoList.preDelete START ----------------");

		qp = getQueryProcessor();
		ap = getActionProcessor();

		String sHydreTDLIds = actionProps.getProperty("keyid1", "");

		DataSet dsHYDREToDoListProp = qp.getSqlDataSet(new StringBuilder("SELECT u_hydretodolist.u_hydretodolistid, u_hydretodolist.hydretodoliststatus, u_hydretdlprop.u_hydretdlpropid, dataimportid ")
		.append("FROM u_hydretodolist ")
		.append("LEFT JOIN u_hydretdlprop ON u_hydretdlprop.hydretodolistid=u_hydretodolist.u_hydretodolistid ")
		.append("WHERE u_hydretodolistid IN ('").append(sHydreTDLIds.replaceAll(";", "','")).append("') ").toString());
		Logger.logInfo("HYDREToDoList.preDelete","HYDREToDoList options linked to selected HYDREToDoList : ");
		dsHYDREToDoListProp.showData();

		for(int i=0;i<dsHYDREToDoListProp.getRowCount();i++){
			if(!dsHYDREToDoListProp.getValue(i,"hydretodoliststatus","").equals("C")){
				throw new SapphireException("Delete Error","Only \"Cancelled\" HydreToDoList can be deleted.");
			}
		}
		String sDistinctHYDREToDoListPropIDs=OpalUtil.getUniqueValues(dsHYDREToDoListProp.getColumnValues("u_hydretdlpropid",";"),";");
		if(!sDistinctHYDREToDoListPropIDs.equals("")){
			String sAN = "HYDREToDoListPropDeletion";
			ActionBlock ab = new ActionBlock();
			ab.setAction(sAN, "DeleteSDI", "1");
			ab.setActionProperty(sAN, "sdcid", "HYDRETDLProp");
			ab.setActionProperty(sAN, "keyid1", dsHYDREToDoListProp.getColumnValues("u_hydretdlpropid", ";"));
			ap.processActionBlock(ab);
		}


		Logger.logInfo("HYDREToDoList.preDelete","----------------- RULES HYDREToDoList.preDelete END ----------------");
	}



	/**
	 * Update Status on SDC DataImportOpt:
	 *
	 * Status = Waiting if all Hydretodolist are "W"
	 * Status = Running if at least one Hydretodolist are "R" and no Hydretodolist are "E"
	 * Status = Error if at least one Hydretodolist are "E"
	 * Status = Done if all Hydretodolist are "D"
	 *
	 * @param sDataImportIDS : distinc dataimportopt ID linked to SDI Hydretodolist
	 * @throws SapphireException
	 */
	private void changeStatusDataImportOpt(String sDataImportOptIDS) throws SapphireException {
		Logger.logInfo("HYDREToDoList","----------------- RULES ON HYDREToDoList method changeStatusDataImportOpt START ----------------");

		HashMap<String,String> hmFilter=new HashMap<String,String>();
		int iRow=0;
		DataSet dsDataImportOptUpdate=new DataSet();
		dsDataImportOptUpdate.addColumn("u_dataimportoptid",DataSet.STRING);
		dsDataImportOptUpdate.addColumn("status",DataSet.STRING);



		StringBuffer sbSQL=new StringBuffer("SELECT u_hydretodolist.u_hydretodolistid, u_hydretodolist.dataimportoptid, u_hydretodolist.hydretodoliststatus, ")
		.append("u_dataimportopt.status ")
		.append("FROM u_hydretodolist ")
		.append("JOIN u_dataimportopt ON u_hydretodolist.dataimportoptid=u_dataimportopt.u_dataimportoptid ")
		.append("WHERE u_dataimportopt.u_dataimportoptid IN ('").append(sDataImportOptIDS.replaceAll(";","','")).append("')");

		DataSet dsHydreTDList=qp.getSqlDataSet(sbSQL.toString());
		Logger.logInfo("HYDREToDoList","****CUSTOM INFO dsHydreTDList ");
		dsHydreTDList.showData();
		String [] sDistinctDataImportOPTTab=StringUtil.split(sDataImportOptIDS,";");
		for(int i=0;i<sDistinctDataImportOPTTab.length;i++){
			hmFilter.put("dataimportoptid",sDistinctDataImportOPTTab[i]);
			DataSet dsOneDataImportOpt=dsHydreTDList.getFilteredDataSet(hmFilter);
			int iNBDone=0,iNBError=0,iNBWaiting=0,iNBRunning=0,iNBCancelled=0;
			for(int j=0;j<dsOneDataImportOpt.getRowCount();j++){
				if(dsOneDataImportOpt.getValue(j,"hydretodoliststatus","").equals("D")){
					iNBDone++;
				}
				else if(dsOneDataImportOpt.getValue(j,"hydretodoliststatus","").equals("E")){
					iNBError++;
				}
				else if(dsOneDataImportOpt.getValue(j,"hydretodoliststatus","").equals("W")){
					iNBWaiting++;
				}
				else if(dsOneDataImportOpt.getValue(j,"hydretodoliststatus","").equals("R")){
					iNBRunning++;
				}
				else if(dsOneDataImportOpt.getValue(j,"hydretodoliststatus","").equals("C")){
					iNBCancelled++;
				}

			}
			if(iNBCancelled==dsOneDataImportOpt.getRowCount()){
				if(!dsOneDataImportOpt.getValue(0,"status","").equals("Cancelled")){
					iRow=dsDataImportOptUpdate.addRow();
					dsDataImportOptUpdate.setString(iRow,"u_dataimportoptid", dsOneDataImportOpt.getValue(0,"dataimportoptid",""));
					dsDataImportOptUpdate.setString(iRow,"status", "Cancelled");
				}
			}
			else if(iNBDone==(dsOneDataImportOpt.getRowCount()-iNBCancelled)){
				if(!dsOneDataImportOpt.getValue(0,"status","").equals("Done")){
					iRow=dsDataImportOptUpdate.addRow();
					dsDataImportOptUpdate.setString(iRow,"u_dataimportoptid", dsOneDataImportOpt.getValue(0,"dataimportoptid",""));
					dsDataImportOptUpdate.setString(iRow,"status", "Done");
				}
			}
			else if(iNBError>0){
				if(!dsOneDataImportOpt.getValue(0,"status","").equals("Error")){
					iRow=dsDataImportOptUpdate.addRow();
					dsDataImportOptUpdate.setString(iRow,"u_dataimportoptid", dsOneDataImportOpt.getValue(0,"dataimportoptid",""));
					dsDataImportOptUpdate.setString(iRow,"status", "Error");
				}
			}else if(iNBRunning>0){
				if(!dsOneDataImportOpt.getValue(0,"status","").equals("Running")){
					iRow=dsDataImportOptUpdate.addRow();
					dsDataImportOptUpdate.setString(iRow,"u_dataimportoptid", dsOneDataImportOpt.getValue(0,"dataimportoptid",""));
					dsDataImportOptUpdate.setString(iRow,"status", "Running");
				}
			}else if(iNBWaiting>0){
				if(!dsOneDataImportOpt.getValue(0,"status","").equals("Waiting")){
					iRow=dsDataImportOptUpdate.addRow();
					dsDataImportOptUpdate.setString(iRow,"u_dataimportoptid", dsOneDataImportOpt.getValue(0,"dataimportoptid",""));
					dsDataImportOptUpdate.setString(iRow,"status", "Waiting");
				}
			}
		}

		if(dsDataImportOptUpdate.getRowCount()>0){

			 ActionBlock ab = new ActionBlock();
		     String sAN = "EditDataImportOptStatus";
		     ab.setAction(sAN, "EditSDI", "1");
		     ab.setActionProperty(sAN, "sdcid", "DataImportOpt");
		     ab.setActionProperty(sAN, "keyid1", dsDataImportOptUpdate.getColumnValues("u_dataimportoptid",";"));
		     ab.setActionProperty(sAN, "status", dsDataImportOptUpdate.getColumnValues("status",";"));
		     ab.setActionProperty(sAN, "propsmatch","Y");
		     ap.processActionBlock(ab);
		}

		Logger.logInfo("HYDREToDoList.postEdit","----------------- RULES ON HYDREToDoList method changeStatusDataImportOpt END ----------------");
	}




	/**
	 * Update Status on SDC DataImport:
	 *
	 * Status = Waiting if all Hydretodolist are "W"
	 * Status = Running if at least one Hydretodolist are "R" and no Hydretodolist are "E"
	 * Status = Error if at least one Hydretodolist are "E"
	 * Status = Done if all Hydretodolist are "D"
	 *
	 * @param sDataImportIDS : distinc dataimport ID linked to SDI Hydretodolist
	 * @throws SapphireException
	 */
	private void changeStatusDataImport(String sDataImportIDS) throws SapphireException {
		Logger.logInfo("HYDREToDoList.postEdit","----------------- RULES ON HYDREToDoList method changeStatusDataImport START ----------------");

		HashMap<String,String> hmFilter=new HashMap<String,String>();
		int iRow=0;
		DataSet dsDataImportUpdate=new DataSet();
		dsDataImportUpdate.addColumn("u_dataimportid",DataSet.STRING);
		dsDataImportUpdate.addColumn("dataimportstatus",DataSet.STRING);
		dsDataImportUpdate.addColumn("enddate",DataSet.STRING);


		StringBuffer sbSQL=new StringBuffer("SELECT u_hydretodolist.u_hydretodolistid, u_hydretodolist.dataimportid, u_hydretodolist.hydretodoliststatus, ")
		.append("u_dataimport.dataimportstatus ")
		.append("FROM u_hydretodolist ")
		.append("JOIN u_dataimport ON u_hydretodolist.dataimportid=u_dataimport.u_dataimportid ")
		.append("WHERE u_hydretodolist.dataimportid IN ('").append(sDataImportIDS.replaceAll(";","','")).append("')");
		DataSet dsHydreTDList=qp.getSqlDataSet(sbSQL.toString());
		Logger.logInfo("HYDREToDoList.postAdd","****CUSTOM INFO dsHydreTDList ");
		dsHydreTDList.showData();
		String [] sDistinctDataImportTab=StringUtil.split(sDataImportIDS,";");
		for(int i=0;i<sDistinctDataImportTab.length;i++){
			hmFilter.put("dataimportid",sDistinctDataImportTab[i]);
			DataSet dsOneDataImport=dsHydreTDList.getFilteredDataSet(hmFilter);
			int iNBDone=0,iNBError=0,iNBWaiting=0,iNBRunning=0,iNBCancelled=0;
			for(int j=0;j<dsOneDataImport.getRowCount();j++){
				if(dsOneDataImport.getValue(j,"hydretodoliststatus","").equals("D")){
					iNBDone++;
				}
				else if(dsOneDataImport.getValue(j,"hydretodoliststatus","").equals("E")){
					iNBError++;
				}
				else if(dsOneDataImport.getValue(j,"hydretodoliststatus","").equals("W")){
					iNBWaiting++;
				}
				else if(dsOneDataImport.getValue(j,"hydretodoliststatus","").equals("R")){
					iNBRunning++;
				}
				else if(dsOneDataImport.getValue(j,"hydretodoliststatus","").equals("C")){
					iNBCancelled++;
				}

			}
			if(iNBCancelled==dsOneDataImport.getRowCount()){
				if(!dsOneDataImport.getValue(0,"dataimportstatus","").equals("Cancelled")){
					iRow=dsDataImportUpdate.addRow();
					dsDataImportUpdate.setString(iRow,"u_dataimportid", dsOneDataImport.getValue(0,"dataimportid",""));
					dsDataImportUpdate.setString(iRow,"dataimportstatus", "Cancelled");
					dsDataImportUpdate.setString(iRow,"enddate", sapphire.action.BaseAction.NULL );
				}
			}
			else if(iNBDone==(dsOneDataImport.getRowCount()-iNBCancelled)){
				if(!dsOneDataImport.getValue(0,"dataimportstatus","").equals("Done")){
					iRow=dsDataImportUpdate.addRow();
					dsDataImportUpdate.setString(iRow,"u_dataimportid", dsOneDataImport.getValue(0,"dataimportid",""));
					dsDataImportUpdate.setString(iRow,"dataimportstatus", "Done");
					dsDataImportUpdate.setString(iRow,"enddate", "N");
				}
			}
			else if(iNBError>0){
				if(!dsOneDataImport.getValue(0,"dataimportstatus","").equals("Error")){
					iRow=dsDataImportUpdate.addRow();
					dsDataImportUpdate.setString(iRow,"u_dataimportid", dsOneDataImport.getValue(0,"dataimportid",""));
					dsDataImportUpdate.setString(iRow,"dataimportstatus", "Error");
					dsDataImportUpdate.setString(iRow,"enddate", sapphire.action.BaseAction.NULL );
				}
			}else if(iNBRunning>0){
				if(!dsOneDataImport.getValue(0,"dataimportstatus","").equals("Running")){
					iRow=dsDataImportUpdate.addRow();
					dsDataImportUpdate.setString(iRow,"u_dataimportid", dsOneDataImport.getValue(0,"dataimportid",""));
					dsDataImportUpdate.setString(iRow,"dataimportstatus", "Running");
					dsDataImportUpdate.setString(iRow,"enddate", sapphire.action.BaseAction.NULL );
				}
			}else if(iNBWaiting>0){
				if(!dsOneDataImport.getValue(0,"dataimportstatus","").equals("Waiting")){
					iRow=dsDataImportUpdate.addRow();
					dsDataImportUpdate.setString(iRow,"u_dataimportid", dsOneDataImport.getValue(0,"dataimportid",""));
					dsDataImportUpdate.setString(iRow,"dataimportstatus", "Waiting");
					dsDataImportUpdate.setString(iRow,"enddate", sapphire.action.BaseAction.NULL );
				}
			}
		}

		if(dsDataImportUpdate.getRowCount()>0){
			//
			 ActionBlock ab = new ActionBlock();
		     String sAN = "EditDataImportStatus";
		     ab.setAction(sAN, "EditSDI", "1");
		     ab.setActionProperty(sAN, "sdcid", "DataImport");
		     ab.setActionProperty(sAN, "keyid1", dsDataImportUpdate.getColumnValues("u_dataimportid",";"));
		     ab.setActionProperty(sAN, "dataimportstatus", dsDataImportUpdate.getColumnValues("dataimportstatus",";"));
		     ab.setActionProperty(sAN, "enddate", dsDataImportUpdate.getColumnValues("enddate",";"));
		     ab.setActionProperty(sAN, "propsmatch","Y");
		     ap.processActionBlock(ab);
		}

		Logger.logInfo("HYDREToDoList.postEdit","----------------- RULES ON HYDREToDoList method changeStatusDataImport END ----------------");
	}


}
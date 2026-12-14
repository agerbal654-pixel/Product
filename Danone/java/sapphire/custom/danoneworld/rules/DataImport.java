package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class DataImport extends BaseSDCRules {

	QueryProcessor qp;
	ActionProcessor ap;

	public boolean requiresBeforeEditImage(){
		return true;
	}

	public void preEdit(SDIData sdidata, PropertyList propertylist) throws SapphireException {
		Logger.logInfo("DataImport.preEdit","----------------- RULES preEdit ON DataImport START ----------------");

		DataSet dsPrimary = sdidata.getDataset("primary");
		dsPrimary.sort("u_dataimportid");
		Logger.logInfo("DataImport.postEdit","***CUSTOM INFO : dsPrimary");
		dsPrimary.showData();

		DataSet dsInitialprimary = getBeforeEditImage().getDataset("primary");
		dsInitialprimary.sort("u_dataimportid");
		Logger.logInfo("HYDREToDoList.preEdit","***CUSTOM INFO : dsInitialprimary");
		dsInitialprimary.showData();

		for(int i=0;i<dsPrimary.getRowCount();i++){
			String sDataImportStatus=dsPrimary.getValue(i,"dataimportstatus",dsInitialprimary.getValue(i,"dataimportstatus",""));
			if(sDataImportStatus.equals("Waiting")||sDataImportStatus.equals("Running")){
				if(dsPrimary.getValue(i,"checkingdate",dsInitialprimary.getValue(i,"checkingdate","")).equals("")){
					dsPrimary.setDate(i, "checkingdate", "N");
				}
			}
		}

		Logger.logInfo("DataImport.preEdit","----------------- RULES preEdit ON DataImport END ----------------");
	}


	public void preDelete(String rsetid, PropertyList actionProps)throws SapphireException{
		info("Procedure DataImport.preDelete START");

		qp = getQueryProcessor();
		ap = getActionProcessor();

		String sDataImportId = actionProps.getProperty("keyid1", "");

		DataSet dsDataImportOpt = qp.getSqlDataSet(new StringBuilder("SELECT u_dataimportoptid, dataimportid ")
		.append("FROM u_dataimportopt ")
		.append("WHERE dataimportid IN ('").append(sDataImportId.replaceAll(";", "','")).append("') ").toString());
		info("DataImport options linked to selected DataImport : ", dsDataImportOpt);

		if(dsDataImportOpt.getRowCount()>0){
			String sAN = "DataImportOptionDeletion";
			ActionBlock ab = new ActionBlock();
			ab.setAction(sAN, "DeleteSDI", "1");
			ab.setActionProperty(sAN, "sdcid", "DataImportOpt");
			ab.setActionProperty(sAN, "keyid1", dsDataImportOpt.getColumnValues("u_dataimportoptid", ";"));
			ap.processActionBlock(ab);
		}


		info("Procedure DataImport.preDelete END");
	}



	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString()).toString();

		Logger.logInfo(msg);
		System.out.println(msg);

	}

	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private void info(Object... objects) {
		info(concat(objects));
	}

	/**
	 * Concat String values by calling Object.toString()
	 * @param objects to concat values from
	 */
	private String concat(Object... objects) {
		StringBuilder sb = new StringBuilder(100);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				info(objects[i]);
			else if (objects[i] instanceof DataSet)
				if (((DataSet) objects[i]).getRowCount() == 0)
					sb.append("No row returned from the DataSet.");
				else
					sb.append('\n').append(objects[i].toString());
			else
				sb.append(objects[i].toString());
		}
		return sb.toString();
	}

}


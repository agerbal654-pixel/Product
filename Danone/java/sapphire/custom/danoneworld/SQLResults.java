package sapphire.custom.danoneworld;
import java.util.ArrayList;
import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;

public class SQLResults extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;

	public int processAction( String actionid, String actionversionid, HashMap properties ) {

		info("----------------- ACTION SQLResults START ----------------");

		//Get input properties
		String sdcid = (String)properties.get("sdcid");
		String skeyid = (String)properties.get("keyid1");
		logger.info(new StringBuilder("list des keyid1 : ").append(skeyid).toString());

		try {
			//Open connexion
			qp = this.getQueryProcessor();
			ap = this.getActionProcessor();

			//GET SQL Results
			//Récupération des samples, mais distinct les keyid1
			String uniquekey = OpalUtil.getUniqueValues(skeyid, ";");

			logger.info(new StringBuilder("list des keyid1 unique: ").append(uniquekey).toString());
			DataSet dsSQLResults = qp.getSqlDataSet(
					new StringBuilder("SELECT keyid1, paramlistid, paramlistversionid, variantid, dataset, enteredtext, ")
					.append("paramid, paramtype, replicateid, calcrule ")
					.append("FROM sdidataitem ")
					.append("WHERE sdcid = '").append(sdcid).append("' ")
					.append("AND keyid1 IN ('").append(uniquekey.replaceAll(";", "','")).append("') ")
					.append("AND calcrule like '$G{execSQL%' ").toString());
			info("dsSQLResults");
			dsSQLResults.showData();

			DataSet dsEnteredResult=new DataSet();
			dsEnteredResult.addColumn("keyid1", DataSet.STRING);
			dsEnteredResult.addColumn("paramlistid", DataSet.STRING);
			dsEnteredResult.addColumn("paramlistversionid", DataSet.STRING);
			dsEnteredResult.addColumn("variantid", DataSet.STRING);
			dsEnteredResult.addColumn("dataset", DataSet.STRING);
			dsEnteredResult.addColumn("paramid", DataSet.STRING);
			dsEnteredResult.addColumn("paramtype", DataSet.STRING);
			dsEnteredResult.addColumn("replicateid", DataSet.STRING);
			dsEnteredResult.addColumn("result", DataSet.STRING);

			for(int i=0; i<dsSQLResults.getRowCount(); i++) {
				String sql = dsSQLResults.getString(i, "calcrule", "");
				if( sql.equals("") )
					continue;

				String keyid1 = dsSQLResults.getString(i, "keyid1", "");
				String paramlistid = dsSQLResults.getString(i, "paramlistid", "");
				String paramlistversionid = dsSQLResults.getString(i, "paramlistversionid", "");
				String variantid = dsSQLResults.getString(i, "variantid", "");
				String dataset = dsSQLResults.getValue(i, "dataset", "");
				String paramid = dsSQLResults.getString(i, "paramid", "");
				String paramtype = dsSQLResults.getString(i, "paramtype", "");
				String replicateid = dsSQLResults.getValue(i, "replicateid", "");
				String enteredtext= dsSQLResults.getValue(i, "enteredtext", "");
				info("sql = ",sql);

				sql = sql.replaceAll("\\[keyid1\\]", keyid1);
				sql = sql.replaceAll("\\[paramlistid\\]", paramlistid);
				sql = sql.replaceAll("\\[paramlistversionid\\]", paramlistversionid);
				sql = sql.replaceAll("\\[variantid\\]", variantid);
				sql = sql.replaceAll("\\[dataset\\]", dataset);
				sql = sql.replaceAll("\\[paramid\\]", paramid);
				sql = sql.replaceAll("\\[paramtype\\]", paramtype);
				sql = sql.replaceAll("\\[replicateid\\]", replicateid);
				info("sql = ",sql);

				sql = sql.substring(11, sql.length()-2);

				DataSet dsResults = qp.getSqlDataSet(sql);
				dsSQLResults.setString(i, "result", dsResults.getValue( 0, dsResults.getColumnId(0), ""));
				String result = dsResults.getValue( 0, dsResults.getColumnId(0), "");
				info("result = ",result);

				if (!enteredtext.equals(result)){

					int intRow=dsEnteredResult.addRow();
					dsEnteredResult.setString(intRow, "keyid1", keyid1);
					dsEnteredResult.setString(intRow, "paramlistid", paramlistid);
					dsEnteredResult.setString(intRow, "paramlistid", paramlistid);
					dsEnteredResult.setString(intRow, "paramlistversionid", paramlistversionid);
					dsEnteredResult.setString(intRow, "variantid", variantid);
					dsEnteredResult.setString(intRow, "dataset", dataset);
					dsEnteredResult.setString(intRow, "paramid", paramid);
					dsEnteredResult.setString(intRow, "paramtype", paramtype);
					dsEnteredResult.setString(intRow, "replicateid", replicateid);
					dsEnteredResult.setString(intRow, "result", result);

				}

			}
			info("dsEnteredResult");
			dsEnteredResult.showData();
			if (dsEnteredResult.getRowCount() > 0) enteredDataSetBlock(dsEnteredResult, "Y");

			info("----------------- ACTION SQLResults END ----------------");
			return SUCCESS;
		}
		catch(Exception e){
			info(e);
			return SUCCESS;
		}
	}

	public void enteredDataSetBlock(DataSet dsDataSet, String sPropsmatch) throws Exception{
		try{

			Logger.logInfo("SQLResults","method enteredDataSetBlock starts...");
			int MaxParameterInAction=200;
			int tmp=dsDataSet.getRowCount()/MaxParameterInAction;
			int start=0;
			int end=MaxParameterInAction;
			for(int i=0;i<tmp;i++){
				Logger.logInfo("SQLResults","Start enteredDataSetBlock  , start row="+start+" and end row="+end);
				HashMap<String, String>  hmEnterDataItem = new HashMap<String, String>();
				hmEnterDataItem.put("sdcid","Sample");
				hmEnterDataItem.put("keyid1", dsDataSet.getColumnValues("keyid1",start,end,";"));
				hmEnterDataItem.put("paramlistid", dsDataSet.getColumnValues("paramlistid",start,end,";"));
				hmEnterDataItem.put("paramlistversionid", dsDataSet.getColumnValues("paramlistversionid",start,end,";"));
				hmEnterDataItem.put("variantid",dsDataSet.getColumnValues("variantid",start,end,";"));
				hmEnterDataItem.put("dataset",dsDataSet.getColumnValues("dataset",start,end,";"));
				hmEnterDataItem.put("paramid", dsDataSet.getColumnValues("paramid", start,end,";"));
				hmEnterDataItem.put("paramtype", dsDataSet.getColumnValues("paramtype", start,end,";"));
				hmEnterDataItem.put("replicateid", dsDataSet.getColumnValues("replicateid", start,end,";"));
				hmEnterDataItem.put("enteredtext", dsDataSet.getColumnValues("result", start,end,";"));
				hmEnterDataItem.put("flagcalcullaunched","true");
				hmEnterDataItem.put("propsmatch",sPropsmatch);

				ActionBlock abEnteredDataSet = new ActionBlock();
				abEnteredDataSet.setAction("enterSQLResult","EnterDataItem","1",hmEnterDataItem);
				ap.processActionBlock(abEnteredDataSet);

				Logger.logInfo("SQLResults","enteredDataSetBlock  , start row="+start+" and end row="+end);
				start=start+MaxParameterInAction;
				end=end+MaxParameterInAction;
			}
			if(MaxParameterInAction*tmp<dsDataSet.getRowCount()){
				start=MaxParameterInAction*tmp;
				end=dsDataSet.getRowCount();
				Logger.logInfo("SQLResults","Start enteredDataSetBlock  , start row="+start+" and end row="+end);
				HashMap<String, String>  hmEnterDataItem = new HashMap<String, String>();
				hmEnterDataItem.put("sdcid","Sample");
				hmEnterDataItem.put("keyid1", dsDataSet.getColumnValues("keyid1",start,end,";"));
				hmEnterDataItem.put("paramlistid", dsDataSet.getColumnValues("paramlistid",start,end,";"));
				hmEnterDataItem.put("paramlistversionid", dsDataSet.getColumnValues("paramlistversionid",start,end,";"));
				hmEnterDataItem.put("variantid",dsDataSet.getColumnValues("variantid",start,end,";"));
				hmEnterDataItem.put("dataset",dsDataSet.getColumnValues("dataset",start,end,";"));
				hmEnterDataItem.put("paramid", dsDataSet.getColumnValues("paramid", start,end,";"));
				hmEnterDataItem.put("paramtype", dsDataSet.getColumnValues("paramtype", start,end,";"));
				hmEnterDataItem.put("replicateid", dsDataSet.getColumnValues("replicateid", start,end,";"));
				hmEnterDataItem.put("enteredtext", dsDataSet.getColumnValues("result", start,end,";"));
				hmEnterDataItem.put("flagcalcullaunched","true");
				hmEnterDataItem.put("propsmatch",sPropsmatch);


				ActionBlock abEnteredDataSet = new ActionBlock();
				abEnteredDataSet.setAction("enterSQLResult","EnterDataItem","1",hmEnterDataItem);
				ap.processActionBlock(abEnteredDataSet);

				Logger.logInfo("SQLResults","End enteredDataSetBlock  , start row="+start+" and end row="+end);
			}
		}catch(SapphireException e){
			Logger.logError((new StringBuilder("Exception - ")).append(e.getMessage()).toString());
			setError("ACTION Error","Error add dataset SQLResults.");
			throw new SapphireException("Exception - " + e.getMessage());
		}
	}


	final void error(String msg) {
		info(msg);
		setError(msg);
	}

	final void info(Exception e) {
		info(e.getMessage());
		e.printStackTrace();
		setError(e.getMessage());
	}

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * @param String msg le message
	 */
	final void info(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

	final void info(String title, String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(title).append(" : ").append(msg).toString());
	}

}

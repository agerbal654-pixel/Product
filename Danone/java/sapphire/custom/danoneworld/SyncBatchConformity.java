package sapphire.custom.danoneworld;

import java.util.ArrayList;

import java.util.Iterator;
import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.rules.Pallet;
import sapphire.custom.danoneworld.util.StringUtil;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * Callable either for batch or pallet conformity. Pallets or Batches are indicated hereafter as conditioning
 */
public class SyncBatchConformity extends BaseAction {

	private final String sInSpecCondition = "Pass";
	private final String sToleranceCondition = "Tolerance";

	private StringBuilder conditioningToEdit = new StringBuilder();
	private StringBuilder conformityToEdit = new StringBuilder();

	public void processAction(PropertyList properties) throws SapphireException{

		Logger.logInfo("SYNCBATCHCONFORMITY", "Action SyncBatchConformity Start...");

		String batchIds = properties.getProperty("keyid1");
		String batchIdsSQLFormatted = batchIds.replaceAll(";", "','");

		boolean updateOnlyPalletConformity = properties.getProperty("onlyupdatepalletconformity", "").equals("Y");

		DataSet dsSDIDATAItemSpec = this.getSDIDATAItemSpec(batchIdsSQLFormatted);

		if( !updateOnlyPalletConformity ){
			this.checkConditioningConformity("batchid", dsSDIDATAItemSpec);
		}

		this.checkConditioningConformity("palletid", dsSDIDATAItemSpec);

		Logger.logInfo("SYNCBATCHCONFORMITY", "Action SyncBatchConformity End.");

	}

	private DataSet getSDIDATAItemSpec(String batchIdsSQLFormatted) throws SapphireException{

		Logger.logInfo("SYNCBATCHCONFORMITY", "Method getSDIDATAItemSpec Start...");

		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("SELECT sdi.keyid1 AS keyid1 ");//The cast method may return wrong result if the casted data is bigger than 30 characters
		sbSQL.append(" , sdi.paramlistid AS paramlistid, cast(sdi.paramlistversionid AS varchar) AS paramlistversionid, sdi.variantid AS variantid, cast(sdi.dataset AS varchar) AS dataset ");
		sbSQL.append(" , sdi.s_datasetstatus AS datasetstatus ");
		sbSQL.append(" , sdii.paramid AS paramid, sdii.paramtype AS paramtype, cast(sdii.replicateid AS varchar) AS replicateid ");
		sbSQL.append(" , s.s_sampleid as sampleid, s.u_palletid as palletid, s.batchid as batchid, b.u_productionstage AS productionstage, pal.analyticalstatus ");
		sbSQL.append(" , sdis.specid AS specid, sdis.condition as resultcondition ");
		sbSQL.append(" , b.u_conformity AS conformitybatch, pal.conformity AS conformitypallet ");
		sbSQL.append("FROM s_sample s ");
		sbSQL.append("join sdidata sdi on sdi.sdcid = 'Sample' ");
		sbSQL.append("  and sdi.keyid1 = s.s_sampleid ");
		sbSQL.append("join sdidataitem sdii on sdii.sdcid=sdi.sdcid ");
		sbSQL.append("  and sdi.keyid1=sdii.keyid1 ");
		sbSQL.append("  and sdi.paramlistid = sdii.paramlistid ");
		sbSQL.append("  and sdi.paramlistversionid = sdii.paramlistversionid ");
		sbSQL.append("  and sdi.variantid = sdii.variantid ");
		sbSQL.append("  and sdi.dataset = sdii.dataset  ");
		sbSQL.append("join s_batch b on b.s_batchid=s.batchid ");
		sbSQL.append("left join sdidataitemspec sdis on sdis.sdcid = sdii.sdcid ");
		sbSQL.append("  and sdis.keyid1 = sdii.keyid1 ");
		sbSQL.append("  and sdis.paramlistid = sdii.paramlistid ");
		sbSQL.append("  and sdis.paramlistversionid = sdii.paramlistversionid ");
		sbSQL.append("  and sdis.variantid = sdii.variantid ");
		sbSQL.append("  and sdis.dataset = sdii.dataset ");
		sbSQL.append("  and sdis.paramid = sdii.paramid ");
		sbSQL.append("  and sdis.paramtype = sdii.paramtype ");
		sbSQL.append("  and sdis.replicateid = sdii.replicateid ");
		sbSQL.append("left join u_pallet pal on pal.u_palletid = s.u_palletid ");
		sbSQL.append("WHERE  s.batchid IN ('").append(batchIdsSQLFormatted).append("') ");
		sbSQL.append("  AND s.samplestatus <> 'Cancelled' ");
		sbSQL.append("  AND sdi.u_relevant_conformity = 'Y' ");

		DataSet dsSDIDATAItemSpec = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		Logger.logInfo("SYNCBATCHCONFORMITY", "dsSDIDATAItemSpec:");
		dsSDIDATAItemSpec.showData();

		return dsSDIDATAItemSpec;

	}


	private void checkConditioningConformity(String sConditioningType, DataSet dsSDIDATAItemSpec) throws SapphireException{

		Logger.logInfo("SYNCBATCHCONFORMITY", "Method checkConditioningConformity Start...");

		Logger.logInfo("Clear Conditioning");
		conditioningToEdit = new StringBuilder();
		conformityToEdit = new StringBuilder();

		//Sort dsSDIDATAItemSpec by Batch or Pallet + ParamList Id
		StringBuilder sbSort = new StringBuilder();
		sbSort.append(sConditioningType).append(" A,").append("keyid1 A,paramlistid A,paramlistversionid A,variantid A,dataset A");
		dsSDIDATAItemSpec.sort(sbSort.toString());

		//Group DatSet dsSDIDATAItemSpec by conditioning
		@SuppressWarnings("unchecked")
		ArrayList<DataSet> alSDIDATAItemSpecByCondit = dsSDIDATAItemSpec.getGroupedDataSets(sConditioningType);
		Iterator<DataSet> itConditioning = alSDIDATAItemSpecByCondit.iterator();

		while( itConditioning.hasNext() ){

			DataSet dsSDIDATAItemSpecOneCondit = (DataSet) itConditioning.next();

			String sConditioningId = dsSDIDATAItemSpecOneCondit.getString(0, sConditioningType, "");

			Logger.logInfo("Conditioning Id = " + sConditioningId);
			if( sConditioningId.length() == 0 ){
				continue;
			}

			String sConditioningStatus = dsSDIDATAItemSpecOneCondit.getString(0, "analyticalstatus", "");

			if( sConditioningType.equals("palletid") && sConditioningStatus.equals(Pallet.CLOSED) )
				continue;

			String sConformityBefor = "";
			if( sConditioningType.equals("batchid")) sConformityBefor=dsSDIDATAItemSpecOneCondit.getString(0, "conformitybatch", "");
			if( sConditioningType.equals("palletid")) sConformityBefor=dsSDIDATAItemSpecOneCondit.getString(0, "conformitypallet", "");

			//Group DataSet dsSDIDATAItemSpecOneCondit by analysis
			@SuppressWarnings("unchecked")
			ArrayList<DataSet> alSDIDATAItemSpecByAnalysis = dsSDIDATAItemSpecOneCondit.getGroupedDataSets("keyid1,paramlistid,paramlistversionid,variantid,dataset");
			Iterator<DataSet> itAnalysis = alSDIDATAItemSpecByAnalysis.iterator();

			boolean bFindCompletedAnalysis = false;
			boolean bFindNotConformeAnalysis = false;
			boolean bFindConformeAnalysis = false;

			while( itAnalysis.hasNext() ){

				DataSet dsOnAnalysis = (DataSet) itAnalysis.next();

				//Check if the current analysis is completed
				if( dsOnAnalysis.getString(0, "datasetstatus", "").equals("Completed") ){
					bFindCompletedAnalysis = true;
				}
				else{
					continue;
				}

				//Check analysis conformity
				String sAnalysisConformity = checkAnalysisConformity(dsOnAnalysis);

				if( sAnalysisConformity.equals("Conform") ){
					bFindConformeAnalysis = true;
				}
				else if( sAnalysisConformity.equals("Not conform") ){
					bFindNotConformeAnalysis = true;
				}

			}

			//Check current conditioning conformity
			if( bFindCompletedAnalysis ){
				if( bFindNotConformeAnalysis){
					if (!sConformityBefor.equals("Not conform")) appendConformityEntry(sConditioningId, "Not conform");
				}
				else if( bFindConformeAnalysis){
					if (!sConformityBefor.equals("Conform")) appendConformityEntry(sConditioningId, "Conform");
				}
			}
			else{
				if(!sConformityBefor.equals("")) appendConformityEntry(sConditioningId, "");
			}

		}

		recordConformity(sConditioningType);

	}

	private String checkAnalysisConformity(DataSet dsAnalysisSDIDATAItemSpec){

		Logger.logInfo("SYNCBATCHCONFORMITY", "Method checkAnalysisConformity Start...");

		for(int i=0; i<dsAnalysisSDIDATAItemSpec.getRowCount(); i++){

			StringBuilder sbResultId = new StringBuilder();
			sbResultId.append(dsAnalysisSDIDATAItemSpec.getString(i, "keyid1", "")).append("|");
			sbResultId.append(dsAnalysisSDIDATAItemSpec.getString(i, "paramlistid", "")).append("|");
			sbResultId.append(dsAnalysisSDIDATAItemSpec.getString(i, "paramlistversionid", "")).append("|");
			sbResultId.append(dsAnalysisSDIDATAItemSpec.getString(i, "variantid", "")).append("|");
			sbResultId.append(dsAnalysisSDIDATAItemSpec.getString(i, "dataset", "")).append("|");
			sbResultId.append(dsAnalysisSDIDATAItemSpec.getString(i, "paramid", "")).append("|");
			sbResultId.append(dsAnalysisSDIDATAItemSpec.getString(i, "paramtype", "")).append("|");
			sbResultId.append(dsAnalysisSDIDATAItemSpec.getString(i, "replicateid", ""));

			String sResultCondition = dsAnalysisSDIDATAItemSpec.getString(i, "resultcondition", "");
			String sSpecId = dsAnalysisSDIDATAItemSpec.getString(i, "specid", "");

			if( sSpecId.length() != 0 && !sResultCondition.equalsIgnoreCase(sInSpecCondition) && !sResultCondition.equalsIgnoreCase(sToleranceCondition) ){
				//Result no conform found
				Logger.logDebug("SYNCBATCHCONFORMITY", new StringBuilder("Result ").append(sbResultId).append(" no conform!").toString());
				return "Not conform";
			}
			else if( sSpecId.length() == 0 ){
				Logger.logDebug("SYNCBATCHCONFORMITY", new StringBuilder("Result ").append(sbResultId).append(" with no spec!").toString());
				return "Not conform";
			}

			Logger.logDebug("SYNCBATCHCONFORMITY", new StringBuilder("Result ").append(sbResultId).append(" conform.").toString());

		}

		return "Conform";

	}

	private void recordConformity(String conditionning) throws ActionException {

		Logger.logInfo("SYNCBATCHCONFORMITY", "Method recordConformity Start...");

		String conditioningId = StringUtil.trimSemiColon(conditioningToEdit.toString());
		String conformities = StringUtil.trimSemiColon(conformityToEdit.toString());

		if(conditioningId.length() > 0){

			PropertyList pl = new PropertyList();

			if(conditionning.equals("batchid")){
				pl.setProperty("sdcid","Batch");
				pl.setProperty("u_conformity", conformities);
			}
			else if (conditionning.equals("palletid")){
				pl.setProperty("sdcid","Pallet");
				pl.setProperty("conformity", conformities);
			}

			pl.setProperty("keyid1", conditioningId);
			this.getActionProcessor().processAction("EditSDI", "1", pl);

		}

	}

	private void appendConformityEntry(String conditioningId, String conformity){

		Logger.logInfo("SYNCBATCHCONFORMITY", "Method appendConformityEntry Start...");

		conditioningToEdit.append(conditioningId).append(';');
		conformityToEdit.append(conformity).append(';');

	}

}

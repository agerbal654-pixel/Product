package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

/**
 * 151120_FDS_DANONE_UTRECHT_V4.2
 * FRS_18 and FRS_39a postEdit method added in order to udpate Sample status and Study field in LV_Box SDC
 */
public class TrackItemSDC extends BaseSDCRules {

	public void postAdd(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(), "RULES POSTADD "+this.getClass().getSimpleName()+" START");

		DataSet dsPrimary = sdiData.getDataset("primary");
		dsPrimary.sort("trackitemid");
		Logger.logInfo(this.getClass().getSimpleName(), "dsPrimary.showData() : "+dsPrimary.getRowCount());
		dsPrimary.showData();


		if(dsPrimary.isValidColumn("currentstorageunitid") && !dsPrimary.getValue(0, "createtool", "").equalsIgnoreCase("DataMigration")){
			StringBuilder sbTrackItemId = new StringBuilder();
			StringBuilder sbTILinkSample = new StringBuilder();
			for(int i = 0; i < dsPrimary.getRowCount(); i++){
				if(dsPrimary.getValue(i, "linksdcid", "").equals("Study")
						&& !dsPrimary.getValue(i, "currentstorageunitid", "EMPTYNULL").equals("EMPTYNULL")){
					sbTrackItemId.append(";").append(dsPrimary.getValue(i, "trackitemid", ""));
				}else if(dsPrimary.getValue(i, "linksdcid", "").equals("Sample")
						&& !dsPrimary.getValue(i, "currentstorageunitid", "EMPTYNULL").equals( "EMPTYNULL")){
					sbTILinkSample.append(";").append(dsPrimary.getValue(i, "trackitemid", ""));
				}
			}
			if(sbTrackItemId.length() > 0){
				sbTrackItemId = new StringBuilder(sbTrackItemId.toString().substring(1));
				StringBuilder sbQuery = new StringBuilder();
				sbQuery.append("select distinct trackitem.linkkeyid1, s_box.s_boxid\n");
				sbQuery.append("from trackitem join storageunit su on trackitem.currentstorageunitid = su.storageunitid\n");
				sbQuery.append("join storageunit box on su.parentid = box.storageunitid\n");
				sbQuery.append("join s_box on box.linksdcid = 'LV_Box' and box.linkkeyid1 = s_box.s_boxid\n");
				sbQuery.append("where ");				

				// the goal of following loop is to manage the limit of 1000 values in the "IN" of the sql query
				int blockAdd = 1000;
				int max_i=0;
				String [] tabTrackitemid = sbTrackItemId.toString().split(";");
				StringBuffer sbCurrentTI;
				StringBuffer sbSQLTrackItem = new StringBuffer("");
				for (int line=0; line< tabTrackitemid.length; line+=blockAdd){
					max_i = line+blockAdd;
					if ( (line+blockAdd) >tabTrackitemid.length ){
						max_i =tabTrackitemid.length;
					}

					sbCurrentTI = new StringBuffer();
					for(int i=line; i<max_i; i++){
						sbCurrentTI.append(tabTrackitemid[i]);
						sbCurrentTI.append(";");
					}
					String sCurrentTI = sbCurrentTI.substring(0, (sbCurrentTI.lastIndexOf(";")));

					sbSQLTrackItem.append("or trackitem.trackitemid IN ('").append(sCurrentTI.replaceAll(";","','")).append("')\n");

				}

				sbQuery.append(sbSQLTrackItem.substring(2));

				sbQuery.append("and (trackitem.linkkeyid1 != s_box.sstudyid\n");
				sbQuery.append("or s_box.sstudyid is null)\n");
				DataSet dsBox = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
				Logger.logInfo(this.getClass().getSimpleName(), "dsBox.showData() : "+dsBox.getRowCount());
				dsBox.showData();

				if(dsBox.getRowCount() > 0){

					String sActionName = "EditBox";
					ActionBlock ab = new ActionBlock();
					ab.setAction(sActionName, "EditSDI", "1");
					ab.setActionProperty(sActionName, "sdcid", "LV_Box");
					ab.setActionProperty(sActionName, "keyid1", dsBox.getColumnValues("s_boxid", ";"));
					ab.setActionProperty(sActionName, "sstudyid", dsBox.getColumnValues("linkkeyid1", ";"));
					this.getActionProcessor().processActionBlock(ab);
				}
			}
			if(sbTILinkSample.length() > 0){
				sbTILinkSample = new StringBuilder(sbTILinkSample.toString().substring(1));
				StringBuilder sbQuery = new StringBuilder();
				sbQuery.append("SELECT s_sample.s_sampleid\n");
				sbQuery.append("FROM TRACKITEM JOIN S_SAMPLE ON TRACKITEM.LINKSDCID = 'Sample' AND TRACKITEM.LINKKEYID1 = S_SAMPLE.S_SAMPLEID\n");
				sbQuery.append("WHERE TRACKITEM.TRACKITEMID IN ('").append(sbTILinkSample.toString().replaceAll(";", "','")).append("')\n");
				sbQuery.append("and s_sample.u_cali_status = 'Expected'\n");
				DataSet dsSampleToUpdate = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
				Logger.logInfo(this.getClass().getSimpleName(), "dsSampleToUpdate.showData() : "+dsSampleToUpdate.getRowCount());
				dsSampleToUpdate.showData();

				if(dsSampleToUpdate.getRowCount() > 0){
					String sActionName = "EditSample";
					ActionBlock ab = new ActionBlock();
					ab.setAction(sActionName, "EditSDI", "1");
					ab.setActionProperty(sActionName, "sdcid", "Sample");
					ab.setActionProperty(sActionName, "keyid1", dsSampleToUpdate.getColumnValues("s_sampleid", ";"));
					ab.setActionProperty(sActionName, "u_cali_status", "Received");
					this.getActionProcessor().processActionBlock(ab);
				}
			}
		}

		Logger.logInfo(this.getClass().getSimpleName(), "RULES POSTADD "+this.getClass().getSimpleName()+" END");
	}

	public void postEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(), "RULES POSTEDIT "+this.getClass().getSimpleName()+" START");

		DataSet dsPrimary = sdiData.getDataset("primary");
		dsPrimary.sort("trackitemid");
		Logger.logInfo(this.getClass().getSimpleName(), "dsPrimary.showData() : "+dsPrimary.getRowCount());
		dsPrimary.showData();

		DataSet dsBeforePrimary = getBeforeEditImage().getDataset("primary");
		dsBeforePrimary.sort("trackitemid");
		Logger.logDebug(this.getClass().getSimpleName(), "dsBeforePrimary.showData() : "+dsBeforePrimary.getRowCount());
		dsBeforePrimary.showData();

		if(dsPrimary.isValidColumn("currentstorageunitid")){
			StringBuilder sbTrackItemId = new StringBuilder();
			StringBuilder sbTILinkSample = new StringBuilder();
			for(int i = 0; i < dsPrimary.getRowCount(); i++){
				if(dsBeforePrimary.getValue(i, "linksdcid", "").equals("Study")
						&& !dsBeforePrimary.getValue(i, "currentstorageunitid", "").equals(dsPrimary.getValue(i, "currentstorageunitid", ""))){
					sbTrackItemId.append(";").append(dsPrimary.getValue(i, "trackitemid", ""));
				}else if(dsBeforePrimary.getValue(i, "linksdcid", "").equals("Sample")
						&& !dsBeforePrimary.getValue(i, "currentstorageunitid", "").equals(dsPrimary.getValue(i, "currentstorageunitid", ""))
						&& dsBeforePrimary.getValue(i, "currentstorageunitid", "").length() == 0){
					sbTILinkSample.append(";").append(dsPrimary.getValue(i, "trackitemid", ""));
				}
			}
			if(sbTrackItemId.length() > 0){
				sbTrackItemId = new StringBuilder(sbTrackItemId.toString().substring(1));
				StringBuilder sbQuery = new StringBuilder();
				sbQuery.append("select distinct trackitem.linkkeyid1, s_box.s_boxid\n");
				sbQuery.append("from trackitem join storageunit su on trackitem.currentstorageunitid = su.storageunitid\n");
				sbQuery.append("join storageunit box on su.parentid = box.storageunitid\n");
				sbQuery.append("join s_box on box.linksdcid = 'LV_Box' and box.linkkeyid1 = s_box.s_boxid\n");
				sbQuery.append("where ");				

				// the goal of following loop is to manage the limit of 1000 values in the "IN" of the sql query
				int blockAdd = 1000;
				int max_i=0;
				String [] tabTrackitemid = sbTrackItemId.toString().split(";");
				StringBuffer sbCurrentTI;
				StringBuffer sbSQLTrackItem = new StringBuffer("");
				for (int line=0; line< tabTrackitemid.length; line+=blockAdd){
					max_i = line+blockAdd;
					if ( (line+blockAdd) >tabTrackitemid.length ){
						max_i =tabTrackitemid.length;
					}

					sbCurrentTI = new StringBuffer();
					for(int i=line; i<max_i; i++){
						sbCurrentTI.append(tabTrackitemid[i]);
						sbCurrentTI.append(";");
					}
					String sCurrentTI = sbCurrentTI.substring(0, (sbCurrentTI.lastIndexOf(";")));

					sbSQLTrackItem.append("or trackitem.trackitemid IN ('").append(sCurrentTI.replaceAll(";","','")).append("')\n");

				}

				sbQuery.append(sbSQLTrackItem.substring(2));

				sbQuery.append("and (trackitem.linkkeyid1 != s_box.sstudyid\n");
				sbQuery.append("or s_box.sstudyid is null)\n");
				DataSet dsBox = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
				Logger.logInfo(this.getClass().getSimpleName(), "dsBox.showData() : "+dsBox.getRowCount());
				dsBox.showData();

				if(dsBox.getRowCount() > 0){

					String sActionName = "EditBox";
					ActionBlock ab = new ActionBlock();
					ab.setAction(sActionName, "EditSDI", "1");
					ab.setActionProperty(sActionName, "sdcid", "LV_Box");
					ab.setActionProperty(sActionName, "keyid1", dsBox.getColumnValues("s_boxid", ";"));
					ab.setActionProperty(sActionName, "sstudyid", dsBox.getColumnValues("linkkeyid1", ";"));
					this.getActionProcessor().processActionBlock(ab);
				}
			}
			if(sbTILinkSample.length() > 0){
				sbTILinkSample = new StringBuilder(sbTILinkSample.toString().substring(1));
				StringBuilder sbQuery = new StringBuilder();
				sbQuery.append("SELECT s_sample.s_sampleid\n");
				sbQuery.append("FROM TRACKITEM JOIN S_SAMPLE ON TRACKITEM.LINKSDCID = 'Sample' AND TRACKITEM.LINKKEYID1 = S_SAMPLE.S_SAMPLEID\n");
				sbQuery.append("WHERE TRACKITEM.TRACKITEMID IN ('").append(sbTILinkSample.toString().replaceAll(";", "','")).append("')\n");
				sbQuery.append("and s_sample.u_cali_status = 'Expected'\n");
				DataSet dsSampleToUpdate = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
				Logger.logInfo(this.getClass().getSimpleName(), "dsSampleToUpdate.showData() : "+dsSampleToUpdate.getRowCount());
				dsSampleToUpdate.showData();

				if(dsSampleToUpdate.getRowCount() > 0){
					String sActionName = "EditSample";
					ActionBlock ab = new ActionBlock();
					ab.setAction(sActionName, "EditSDI", "1");
					ab.setActionProperty(sActionName, "sdcid", "Sample");
					ab.setActionProperty(sActionName, "keyid1", dsSampleToUpdate.getColumnValues("s_sampleid", ";"));
					ab.setActionProperty(sActionName, "u_cali_status", "Received");
					this.getActionProcessor().processActionBlock(ab);
				}
			}
		}

		Logger.logInfo(this.getClass().getSimpleName(), "RULES POSTEDIT "+this.getClass().getSimpleName()+" END");
	}
	@Override
	public boolean requiresBeforeEditImage() {
		return true;
	}
}

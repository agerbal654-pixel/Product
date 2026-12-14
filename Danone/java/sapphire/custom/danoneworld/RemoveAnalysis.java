package sapphire.custom.danoneworld;


import com.labvantage.opal.util.OpalUtil;
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.action.DeleteSDIDetail;
import sapphire.action.EditDataSet;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class RemoveAnalysis extends BaseAction {

	public void processAction( PropertyList properties) throws SapphireException {
		Logger.logInfo( this.getClass().getSimpleName(), "ACTION RemoveAnalysis START..." );
		String sSdiDataID = properties.getProperty("sdidataid");
		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append("SELECT S_QCBATCHID, s_qcbatchitemid, sdcid, keyid1, paramlistid , paramlistversionid,variantid, dataset ");
		sbQuery.append("FROM SDIDATA ");
		sbQuery.append("WHERE sdidataid in ('").append(sSdiDataID.replaceAll(BaseAction.DEFAULT_SEPARATOR,"','")).append("')");
		DataSet dsDataset = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		Logger.logDebug(this.getClass().getSimpleName(), "dsDataset :"+dsDataset.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(), dsDataset);
		if(dsDataset.getRowCount()>0){
			Logger.logDebug(this.getClass().getSimpleName(), "Remove Link between QCBacth and DataSet ");
			PropertyList pl = new PropertyList();
			pl.setProperty(EditDataSet.PROPERTY_SDCID, "Sample");
			pl.setProperty(EditDataSet.PROPERTY_KEYID1, dsDataset.getColumnValues("keyid1",BaseAction.DEFAULT_SEPARATOR));
			pl.setProperty(EditDataSet.PROPERTY_PARAMLISTID, dsDataset.getColumnValues("paramlistid",BaseAction.DEFAULT_SEPARATOR));
			pl.setProperty(EditDataSet.PROPERTY_PARAMLISTVERSIONID, dsDataset.getColumnValues("paramlistversionid",BaseAction.DEFAULT_SEPARATOR));
			pl.setProperty(EditDataSet.PROPERTY_VARIANTID, dsDataset.getColumnValues("variantid",BaseAction.DEFAULT_SEPARATOR));
			pl.setProperty(EditDataSet.PROPERTY_DATASET,dsDataset.getColumnValues("dataset",BaseAction.DEFAULT_SEPARATOR));
			pl.setProperty("s_qcbatchid", StringUtil.repeat( "(null)", dsDataset.getRowCount(), BaseAction.DEFAULT_SEPARATOR ));
			pl.setProperty("s_qcbatchitemid" , StringUtil.repeat( "(null)", dsDataset.getRowCount(), BaseAction.DEFAULT_SEPARATOR ));
			getActionProcessor().processAction(EditDataSet.ID, EditDataSet.VERSIONID, pl);

			Logger.logDebug(this.getClass().getSimpleName(), "Found QCBatch ID ( same for all dataset edited");
			String sQcBatchID = dsDataset.getValue(0, "S_QCBATCHID");
			Logger.logDebug(this.getClass().getSimpleName(), "sQcBatchid :"+sQcBatchID);

			String sQCBatchItem = OpalUtil.getUniqueValues(dsDataset.getColumnValues("s_qcbatchitemid", BaseAction.DEFAULT_SEPARATOR),BaseAction.DEFAULT_SEPARATOR);
			Logger.logDebug(this.getClass().getSimpleName(), "Check if Qcbatchitem(s) is without analysis :"+sQCBatchItem);
			String [] stQCBatchItem = sQCBatchItem.split(BaseAction.DEFAULT_SEPARATOR);
			for (int i = 0; i < stQCBatchItem.length; i++) {
				sbQuery = new StringBuilder();
				sbQuery.append("SELECT count(*) res ");
				sbQuery.append("FROM sdidata ");
				sbQuery.append("WHERE s_qcbatchitemid ='").append(stQCBatchItem[i]).append("' ");
				sbQuery.append("AND s_qcbatchid ='").append(sQcBatchID).append("' ");
				DataSet dsDataSetLinked = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
				int iRes = dsDataSetLinked.getInt(0,"res");
				Logger.logDebug(this.getClass().getSimpleName(), "Last Analysis linked :"+iRes);
				if (iRes == 0){
					Logger.logDebug(this.getClass().getSimpleName(), "Remove QCBatchItem : "+stQCBatchItem[i]);
					pl = new PropertyList();
					pl.setProperty(DeleteSDIDetail.PROPERTY_SDCID, "QCBatch");
					pl.setProperty(DeleteSDIDetail.PROPERTY_LINKID, "QCBatchItem");
					pl.setProperty(DeleteSDIDetail.PROPERTY_KEYID1, sQcBatchID);
					pl.setProperty("s_qcbatchitemid", stQCBatchItem[i]);
					getActionProcessor().processAction(DeleteSDIDetail.ID,DeleteSDIDetail.VERSIONID, pl);


				}
			}

			pl = new PropertyList();
			pl.setProperty("qcbatchid", sQcBatchID);
			getActionProcessor().processAction("UpdateQCBatchStatus", "1", pl);
			Logger.logDebug( this.getClass().getSimpleName(), "QCBatch Status Updated" );



		}
		Logger.logInfo( this.getClass().getSimpleName(), "ACTION RemoveAnalysis END" );


	}
}
package sapphire.custom.danoneworld;

import java.util.ArrayList;
import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class SyncWOStatus extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;


	public void processAction(PropertyList properties) throws SapphireException {
		info("Action SyncWOStatus START");

		qp = getQueryProcessor();
		ap = getActionProcessor();

		String sWOId = properties.getProperty("workorderid", "");

		DataSet dsWOAnalysisInfo = getWOInfoAnalysesStatus(sWOId);

		DataSet dsWOWithStatus = getWOStatus(dsWOAnalysisInfo);

		editWO(dsWOWithStatus);

		info("Action SyncWOStatus END");
	}



	private void editWO(DataSet dsWOWithStatus) throws ActionException {
		info("Procedure SyncWOStatus.editWO START");

		ActionBlock ab = new ActionBlock();
		String sAN;
		for(int i=0 ; i<dsWOWithStatus.getRowCount() ; i++){

			String sWOStatus = dsWOWithStatus.getValue(i, "status", "");

			if(sWOStatus.length() > 0){

				String sWOId = dsWOWithStatus.getValue(i, "workorderid", "");
				sAN = new StringBuilder("EditWorkOrder_").append(sWOId).toString();
				ab.setAction(sAN, "EditSDI", "1");
				ab.setActionProperty(sAN, "sdcid", "WorkOrder");
				ab.setActionProperty(sAN, "keyid1", sWOId);
				ab.setActionProperty(sAN, "status", sWOStatus);

			}
		}
		if(ab.getActionCount() > 0)
			ap.processActionBlock(ab);

		info("Procedure SyncWOStatus.editWO END");
	}



	/**
	 * Compute the workorder status workflow and returns a DataSet containing only row for which workorder status has evolved
	 * @param dsWOAnalysisInfo DataSet containing workorder info (status, id) and workorderitems (sample, analysis, status of analysis, ...)
	 * @return A DataSet with two columns 'status' and 'workorderid' and only rows for which workorder computed status has been modified regarding what's in database.
	 */
	@SuppressWarnings("unchecked")

	private DataSet getWOStatus(DataSet dsWOAnalysisInfo) {
		info("Procedure SyncWOStatus.getWOStatus START");

		DataSet dsRet = new DataSet();
		ArrayList<DataSet> alGroupedByWO = dsWOAnalysisInfo.getGroupedDataSets("workorderid");
		
		for(int i=0;i<alGroupedByWO.size();i++){
			DataSet dsCurrentWO=(DataSet) alGroupedByWO.get(i);

			String sWOId = dsCurrentWO.getValue(0, "workorderid", "");
			String sWOStatus = dsCurrentWO.getValue(0, "status", "");

			if(!sWOStatus.equals ("Invoiced") && !sWOStatus.equals("Cancelled")){

				boolean bAnalysisCompleted = false;
				boolean bAnalysisInProgress = false;
				boolean bAnalysisInitial = false;
				boolean bAnalysisDataEntered = false;
				boolean bAnalysisCancelled = false;
				boolean bAnalysisReleased = false;

				int iLengthDataSet=dsCurrentWO.getRowCount();
				for(int j=0 ; j<dsCurrentWO.getRowCount() ; j++){

					String sAnalysisStatus = dsCurrentWO.getValue(j, "s_datasetstatus", "");

					if( sAnalysisStatus.equals("Completed"))
						bAnalysisCompleted = true;
					if( sAnalysisStatus.equals("InProgress"))
						bAnalysisInProgress = true;
					if( sAnalysisStatus.equals("Initial"))
						bAnalysisInitial = true;
					if( sAnalysisStatus.equals("DataEntered"))
						bAnalysisDataEntered = true;
					if( sAnalysisStatus.equals("Cancelled"))
						bAnalysisCancelled = true;
					if( sAnalysisStatus.equals("Released"))
						bAnalysisReleased = true;

				}
				String sNewStatus = null;
				
				info("bAnalysisCompleted ", bAnalysisCompleted);
				info("bAnalysisInProgress ", bAnalysisInProgress);
				info("bAnalysisInitial ", bAnalysisInitial);
				info("bAnalysisDataEntered ", bAnalysisDataEntered);
				info("bAnalysisCancelled ", bAnalysisCancelled);
				info("bAnalysisReleased ", bAnalysisReleased);
				

				if(bAnalysisInProgress || bAnalysisDataEntered || bAnalysisReleased
						|| (bAnalysisInitial && bAnalysisCompleted))
					sNewStatus = "In Progress";

				if((bAnalysisCompleted && iLengthDataSet==1) 
						|| (bAnalysisCompleted && bAnalysisCancelled && iLengthDataSet==2))
					sNewStatus = "Completed";

				if(sNewStatus != null && !sWOStatus.equals(sNewStatus))
				{
					int iLastRow = dsRet.addRow();
					dsRet.setString(iLastRow, "workorderid", sWOId);
					dsRet.setString(iLastRow, "status", sNewStatus);
				}
			}
		}

		info("Workorder with calculated status : ", dsRet);
		info("Procedure SyncWOStatus.getWOStatus END");

		return dsRet;

	}

	/*private DataSet getWOStatus(DataSet dsWOAnalysisInfo) {
        info("Procedure SyncWOStatus.getWOStatus START");

        DataSet dsRet = new DataSet();
        ArrayList<DataSet> alGroupedByWO = dsWOAnalysisInfo.getGroupedDataSets("workorderid");
        for(DataSet dsCurrentWO : alGroupedByWO){

            String sWOId = dsCurrentWO.getValue(0, "workorderid", "");
            String sWOStatus = dsCurrentWO.getValue(0, "status", "");

            boolean bAllAnalysisCompleted = true;
            boolean bOneAnalysisInProgress = false;

            boolean bIsInvoiced = "Invoiced".equals(sWOStatus);

            for(int i=0 ; i<dsCurrentWO.getRowCount() ; i++){

            	String sAnalysisStatus = dsCurrentWO.getValue(i, "s_datasetstatus", "");

                if( sAnalysisStatus.equals("InProgress") || sAnalysisStatus.equals("Initial") )
                    bAllAnalysisCompleted = false;

                if( !sAnalysisStatus.equals("Cancelled") && !sAnalysisStatus.equals("Initial") )
                    bOneAnalysisInProgress = true;

            }
            String sNewStatus = null;

            if(bOneAnalysisInProgress)
                sNewStatus = "In Progress";

            if(bAllAnalysisCompleted)
                sNewStatus = "Completed";

             if(sNewStatus != null && !sWOStatus.equals(sNewStatus) && !bIsInvoiced
                    // added by AN; ticket Mantis 3250
                    &&!sWOStatus.equals("Cancelled"))
            {
                int iLastRow = dsRet.addRow();
                dsRet.setString(iLastRow, "workorderid", sWOId);
                dsRet.setString(iLastRow, "status", sNewStatus);
            }
        }

        info("Workorder with calculated status : ", dsRet);
        info("Procedure SyncWOStatus.getWOStatus END");

        return dsRet;

    }*/



	/* private DataSet getWOInfo(String sWOId) {
        info("Procedure SyncWOStatus.getWOInfo START");

        DataSet dsTemp = qp.getSqlDataSet(
                new StringBuilder("SELECT woi.workorderid, sdi.keyid1, sdi.paramlistid, sdi.paramlistversionid, sdi.variantid, sdi.dataset, sdi.s_datasetstatus, wo.status ")
                .append("FROM u_workorderitem woi ")
                .append("JOIN u_workorder wo ON wo.u_workorderid = woi.workorderid ")
                .append("JOIN sdidata sdi ON woi.sampleid = sdi.keyid1 AND sdi.sdcid='Sample' AND woi.paramlisid = sdi.paramlistid AND woi.paramlistversionid = sdi.paramlistversionid AND woi.variantid = sdi.variantid AND woi.instanceid = sdi.dataset ")
                .append("WHERE woi.workorderid IN ('").append(sWOId.replaceAll(";", "','")).append("') ")
                .append("ORDER BY workorderid ").toString());
        info("Data retrieved from database concerning work order ", sWOId, " : ", dsTemp);

        info("Procedure SyncWOStatus.getWOInfo END");
        return dsTemp;

    }*/

	private DataSet getWOInfoAnalysesStatus(String sWOId) {
		info("Procedure SyncWOStatus.getWOInfo START");

		DataSet dsTemp = qp.getSqlDataSet(
				new StringBuilder("SELECT woi.workorderid, wo.status, sdi.s_datasetstatus ")
				.append("FROM u_workorderitem woi ")
				.append("JOIN u_workorder wo ON wo.u_workorderid = woi.workorderid ")
				.append("JOIN sdidata sdi ON woi.sampleid = sdi.keyid1 AND sdi.sdcid='Sample' AND woi.paramlisid = sdi.paramlistid AND woi.paramlistversionid = sdi.paramlistversionid AND woi.variantid = sdi.variantid AND woi.instanceid = sdi.dataset ")
				.append("WHERE woi.workorderid IN ('").append(sWOId.replaceAll(";", "','")).append("') ")
				.append("GROUP BY woi.workorderid, wo.status, sdi.s_datasetstatus ")
				.append("ORDER BY workorderid ").toString());
		info("Data retrieved from database concerning work order ", sWOId, " : ", dsTemp);

		info("Procedure SyncWOStatus.getWOInfo END");
		return dsTemp;

	}

	/**
	 * Ecriture d'un message pour le debugage de l'action dans le fichier sapphire.log
	 * @param String Message à écrire
	 */
	private void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString()).toString();

		Logger.logInfo("SyncWOStatus", msg);
	}


	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private void info(Object... objects) {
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
		info(sb.toString());
	}

}


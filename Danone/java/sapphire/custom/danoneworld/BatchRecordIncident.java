package sapphire.custom.danoneworld;

import java.text.DecimalFormat;
import java.util.ArrayList;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.accessor.SequenceProcessor;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

@SuppressWarnings("unchecked")
public class BatchRecordIncident extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;
	private SequenceProcessor sp;

	private ArrayList<String> incidentList;

	public void processAction(PropertyList props) throws SapphireException {
		info("Action BatchRecordIncident Start");

		qp = getQueryProcessor();
		ap = getActionProcessor();
		sp = getSequenceProcessor();
		incidentList = new ArrayList<String>();

		//GET INPUT PROPERTIES
		String samples = OpalUtil.getUniqueValues(props.getProperty("samples", ""), ";");
		String sIncidentTemplate = props.getProperty("incidenttmpl", "");
		
		

		if(samples.length() == 0)
			throw new SapphireException("No samples code provided.");

		//Get List of batches
		DataSet ds_batch = qp.getSqlDataSet(new StringBuilder(1500)
		.append("SELECT sa.s_sampleid, ba.s_batchid, ba.securitydepartment, inc.incidentid, inci.incidentitemid, ")
		.append("sdiis.sdcid, sdiis.keyid1, sdiis.paramlistid, sdiis.paramlistversionid, sdiis.variantid, sdiis.paramid, sdiis.paramtype, sdiis.replicateid, sdiis.dataset, ")
		.append("ba.u_erp_code, erp.u_erpnumber, erp.erpcodedesc ")
		.append("FROM s_batch ba ")
		.append("JOIN s_product pdct ON pdct.s_productid = ba.productid AND pdct.s_productversionid = ba.productversionid ")
		.append("LEFT JOIN u_erpcode erp on erp.u_keyid1=pdct.s_productid ")//and erp.u_keyid2=pdct.s_productversionid null for moment
		.append("AND erp.U_DEPARTMENTID = ba.securitydepartment ")
		.append("JOIN s_sample sa ON sa.batchid = ba.s_batchid ")
		.append("JOIN sdidataitemspec sdiis ON sdiis.sdcid = 'Sample' AND sdiis.keyid1 = sa.s_sampleid ")
		.append("LEFT JOIN incident inc ON inc.u_linksdcid = 'Batch' AND inc.u_linkkeyid1 = ba.s_batchid ")
		.append("LEFT JOIN incidentitem inci ON inci.sourcesdcid = sdiis.sdcid ")
		.append("AND inci.incidentid = inc.incidentid ")
		.append("AND inci.sourcekeyid1 = sdiis.keyid1 ")
		.append("AND inci.paramlistid = sdiis.paramlistid ")
		.append("AND inci.paramlistversionid = sdiis.paramlistversionid ")
		.append("AND inci.variantid = sdiis.variantid ")
		.append("AND inci.dataset = sdiis.dataset ")
		.append("AND inci.paramid = sdiis.paramid ")
		.append("AND inci.paramtype = sdiis.paramtype ")
		.append("AND inci.replicateid = sdiis.replicateid ")
		.append("WHERE sa.s_sampleid IN ('").append(samples.replaceAll(";", "','")).append("') AND sdiis.CONDITION = 'Fail' ")
		.append("AND (inc.incidentid IS NULL OR inci.incidentitemid IS NULL) ")
		.append("AND erp.U_STATUS = 'Active' ")
		.append("ORDER BY ba.s_batchid, sa.s_sampleid ").toString());
		debug("Spec conditions fail for selected samples and incident/incidentitems respectively linked to the batch/samples : ", ds_batch);

		if(ds_batch.getRowCount() == 0){
			DataSet dsIncident = qp.getSqlDataSet(new StringBuilder(200)
			.append("SELECT DISTINCT inc.incidentid ")
			.append("FROM s_sample sa ")
			.append("JOIN incident inc ON sa.batchid = inc.u_linkkeyid1 AND inc.u_linksdcid = 'Batch' ")
			.append("WHERE sa.s_sampleid IN ('").append(samples.replaceAll(";", "','")).append("') ").toString());
			debug("List of existing incidents : ", dsIncident);

			if(dsIncident.getRowCount() == 0)
				throw new SapphireException("No incident have been found or created.");

			incidentList.addAll(OpalUtil.toList(dsIncident.getColumnValues("incidentid", ";"), ";"));

		}

		ArrayList<DataSet> alByBatch = ds_batch.getGroupedDataSets("s_batchid");

		for(DataSet dsCurrentBatch : alByBatch){

			String sBatchId = dsCurrentBatch.getValue(0, "s_batchid", "");
			String sBatchDepartmentId = dsCurrentBatch.getValue(0, "securitydepartment", "");
			String sIncidentId = dsCurrentBatch.getValue(0, "incidentid", "");

			//Add incident if not exists
			if(sIncidentId.length() == 0){

				StringBuilder sIncidentDesc = new StringBuilder("Auto ").append(dsCurrentBatch.getValue(0, "u_erp_code", ""))
				.append(" / ").append(dsCurrentBatch.getValue(0, "u_erpnumber", ""))
				.append(" ").append(dsCurrentBatch.getValue(0, "erpcodedesc", ""));

				String sAN = "AddIncident";
				ActionBlock ab = new ActionBlock();
				ab.setAction(sAN, "AddSDI", "1");
				ab.setActionProperty(sAN, "sdcid", "LV_Incdt");
				ab.setActionProperty(sAN, "u_linksdcid", "Batch");
				ab.setActionProperty(sAN, "u_linkkeyid1", sBatchId);
				ab.setActionProperty(sAN, "incidentdt", "N");
				ab.setActionProperty(sAN, "reportedby", connectionInfo.getSysuserId());
				ab.setActionProperty(sAN, "departmentid", sBatchDepartmentId);
				ab.setActionProperty(sAN, "incidenttype", "OOS");
				ab.setActionProperty(sAN, "incidentstatus", "Initial");
				ab.setActionProperty(sAN, "incidentcategory", "UnPlanned");
				ab.setActionProperty(sAN, "u_incidentdescription", sIncidentDesc.toString());
				ab.setActionProperty(sAN, "u_incidenttemplate", sIncidentTemplate);
				ab.setActionProperty(sAN, "templateid", sIncidentTemplate);

				ap.processActionBlock(ab);

				sIncidentId = ab.getActionProperty(sAN, "newkeyid1");

				dsCurrentBatch.setString(-1, "incidentid", sIncidentId);
			}

			//Populate incidentList for action's output property
			incidentList.add(sIncidentId);

			//Create incidentitemid for all query records
			ActionBlock ab = new ActionBlock();
			for(int i=0 ; i<dsCurrentBatch.getRowCount() ; i++){

				StringBuilder sbIncidentItemId = new StringBuilder(sIncidentId).append('-');
				int numSeq = sp.getSequence("incidentitem", sbIncidentItemId.toString(), 1, 1);
				DecimalFormat df2 = new DecimalFormat("0000");
				dsCurrentBatch.setString(i, "incidentitemid", sbIncidentItemId.append(df2.format(numSeq)).toString());

			}

			//Insert new incidentitems for all query records
			String sAN = "AddIncidentItem";
			ab.setAction(sAN, "AddSDIDetail", "1");
			ab.setActionProperty(sAN, "sdcid", "LV_Incdt");
			ab.setActionProperty(sAN, "linkid", "incident items");
			ab.setActionProperty(sAN, "incidentitemid", dsCurrentBatch.getColumnValues("incidentitemid", ";"));
			ab.setActionProperty(sAN, "incidentid", dsCurrentBatch.getColumnValues("incidentid", ";"));
			ab.setActionProperty(sAN, "sourcesdcid", dsCurrentBatch.getColumnValues("sdcid", ";"));
			ab.setActionProperty(sAN, "sourcekeyid1", dsCurrentBatch.getColumnValues("keyid1", ";"));
			ab.setActionProperty(sAN, "paramlistid", dsCurrentBatch.getColumnValues("paramlistid", ";"));
			ab.setActionProperty(sAN, "paramlistversionid", dsCurrentBatch.getColumnValues("paramlistversionid", ";"));
			ab.setActionProperty(sAN, "variantid", dsCurrentBatch.getColumnValues("variantid", ";"));
			ab.setActionProperty(sAN, "dataset", dsCurrentBatch.getColumnValues("dataset", ";"));
			ab.setActionProperty(sAN, "paramid", dsCurrentBatch.getColumnValues("paramid", ";"));
			ab.setActionProperty(sAN, "paramtype", dsCurrentBatch.getColumnValues("paramtype", ";"));
			ab.setActionProperty(sAN, "replicateid", dsCurrentBatch.getColumnValues("replicateid", ";"));
			ab.setActionProperty(sAN, "propsmatch", "Y");

			ap.processActionBlock(ab);


		}
		props.setProperty("incidents", OpalUtil.toDelimitedString(incidentList, ";"));

		info("Action BatchRecordIncident End");
	}


	private void info(Object ... o){
		CustomLogUtil.info("BatchRecordIncident", o);
	}

	private void debug(Object ... o){
		CustomLogUtil.debug("BatchRecordIncident", o);
	}


}
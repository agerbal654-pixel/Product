package sapphire.custom.danoneworld;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.M18NUtil;
import sapphire.xml.PropertyList;

public class FullCopyRequest extends BaseAction {
	public void processAction(PropertyList properties) throws SapphireException {

		ActionProcessor ap = getActionProcessor();

		Logger.logInfo("******* Action FullCopyRequest start********");

		String sRequestiIds = properties.getProperty("keyid1");
		String[] stRequestIds = sRequestiIds.split(";");
		Logger.logInfo(new StringBuilder("****** RequestsIds = ").append(
				properties.getProperty("keyid1").split(";")).toString());
		String FullCopyRequestID = "";
		String listKeyID = "";
		HashMap<String,String> hmSampleIdMapping = new HashMap<>();

		// initialiser le champs  U_localtime avec date d'aujourd'hui
		//Date d = new java.util.Date();
		////String sU_localtime = fmt.format(d);
		M18NUtil m18n = new M18NUtil(connectionInfo);
		Calendar gc = new GregorianCalendar();
		gc =Calendar.getInstance();
		Logger.logInfo(this.getClass().getSimpleName(), "Local Date with m18N = " + m18n.format(gc));
		String sU_localtime =m18n.format(gc);

		// Recuperer les samples de toutes les requests selectionnees
		DataSet dsLinkedSamples = this.getQueryProcessor().getSqlDataSet(
				new StringBuilder("SELECT requestid, s_sampleid, sampledesc, u_mastersampleid, u_expected_startdt, usersequence ")
						.append(" FROM s_sample ")
						.append(" WHERE requestid in ('").append(sRequestiIds.replaceAll(";", "','")).append("') ").toString());
		Logger.logInfo("FullCopyRequest", "dsLinkedSample:");
		dsLinkedSamples.sort("requestid A, s_sampleid A");
		dsLinkedSamples.showData();

		// Recuperer les Workitem de tous les samples de la request
		DataSet dsLinkedWorkitemRequest = this
				.getQueryProcessor()
				.getSqlDataSet(
						new StringBuilder(
								"SELECT s.requestid, s.s_sampleid, wi.workitemid, swi.keyid1, swi.workiteminstance, wi.versionstatus, swi.usersequence, max (wi.workitemversionid) as maxversionid ")
								.append(" FROM  workitem wi INNER JOIN sdiworkitem swi ON wi.workitemid = swi.workitemid  JOIN s_sample s on swi.sdcid = 'Sample' and swi.keyid1 = s_sampleid ")
								.append(" WHERE wi.versionstatus in ('C','A') and ((swi.workitemtypeflag='W' and swi.groupid is null) OR (swi.workitemtypeflag='P')) ")
								.append(" AND requestid in ('").append(sRequestiIds.replaceAll(";", "','")).append("')")
								.append(" GROUP BY s.requestid, s.s_sampleid, wi.workitemid, swi.keyid1, swi.workiteminstance, wi.versionstatus, swi.usersequence ")
								.toString());

		Logger.logInfo("FullCopyRequest", "dsLinkedWorkitemRequest not linked to a workitem Group:");
		dsLinkedWorkitemRequest.sort("requestid A, s_sampleid A, usersequence A, workitemid A, workiteminstance A");
		dsLinkedWorkitemRequest.showData();

		// Recuperer les analyses de tous les samples de la request
		DataSet dsLinkedAnalysisRequest = this
				.getQueryProcessor()
				.getSqlDataSet(
						new StringBuilder(
								"SELECT s.requestid, s.s_sampleid, pl.paramlistid, sd.keyid1, pl.variantid, sd.dataset, sd.usersequence, max (pl.paramlistversionid) as maxversionid ")
								.append("  FROM paramlist pl INNER JOIN sdidata sd ON pl.paramlistid = sd.paramlistid and pl.variantid = sd.variantid ")
								.append("Join s_sample s on sd.sdcid = 'Sample' and sd.keyid1=s.s_sampleid  ")
								.append("  WHERE pl.versionstatus = 'A' and sd.sourceworkitemid is null AND requestid in ('").append(sRequestiIds.replaceAll(";", "','")).append("')")
								.append("  GROUP BY s.requestid, s.s_sampleid, pl.paramlistid, sd.keyid1, pl.variantid, sd.dataset, sd.usersequence")
								.toString());

		// Recuperer les attachments de toutes les requests selectionnees
		DataSet dsLinkedAttachments = this.getQueryProcessor()
				.getSqlDataSet(
						new StringBuilder("SELECT * ")
								.append(" FROM   sdiattachment ")
								.append(" WHERE  keyid1 in ('")
								.append(sRequestiIds.replaceAll(";", "','")).append("') and sdcid = 'Request'").toString());
		Logger.logInfo("FullCopyRequest", "dsLinkedAttachment:");
		dsLinkedAttachments.sort("keyid1 A");
		dsLinkedAttachments.showData();

		HashMap<String, String> hmFilterRequest = new HashMap<String, String>();

		for (int i = 0; i < stRequestIds.length; i++) {

//			try {
				// copy Request
				logger.info("Debut Copy Request");
				ActionBlock ab1 = new ActionBlock();
				ab1.setAction("FullCopyRequest", "AddSDI", "1");
				ab1.setActionProperty("FullCopyRequest", "sdcid", "Request");
				ab1.setActionProperty("FullCopyRequest","requeststatus","InProgress");
				ab1.setActionProperty("FullCopyRequest", "templateid", stRequestIds[i]);
				ab1.setActionProperty("FullCopyRequest", "u_localtime", sU_localtime);
				ab1.setActionProperty("FullCopyRequest", "copies", "1");
				ap.processActionBlock(ab1);
				logger.info("Fin Copy Request");

				// Get the new Request ID
				FullCopyRequestID = ab1.getActionProperty("FullCopyRequest",
						"newkeyid1");
				listKeyID += " " + FullCopyRequestID;
				Logger.logInfo("FullCopyRequestID...=" + FullCopyRequestID);

				hmFilterRequest.clear();
				hmFilterRequest.put("requestid", stRequestIds[i]);

				DataSet dsLinkedSampleCurrentRequestid= dsLinkedSamples.getFilteredDataSet(hmFilterRequest);

				if (dsLinkedSampleCurrentRequestid.getRowCount()>0) {

					Logger.logInfo("FullCopyRequest", "dsLinkedAnalysisRequest not linked to sdiworkitem:");
					dsLinkedAnalysisRequest.sort("keyid1 A, usersequence A");
					dsLinkedAnalysisRequest.showData();

					HashMap<String, String> hmFilterSample = new HashMap<String, String>();
					String sCurrentSample="";

					dsLinkedSampleCurrentRequestid.addColumn( "requestid", DataSet.STRING );
					dsLinkedSampleCurrentRequestid.setValue( -1, "requestid", FullCopyRequestID);
					dsLinkedSampleCurrentRequestid.addColumn( "samplesatus", DataSet.STRING );
					dsLinkedSampleCurrentRequestid.setValue( -1, "samplesatus", "Initial");

					// copy Sample
					logger.info("Debut Copy Sample");
					ActionBlock ab2 = new ActionBlock();
					ab2.setAction("FullCopyRequest", "AddSDI", "1");
					ab2.setActionProperty("FullCopyRequest", "sdcid", "Sample");
					ab2.setActionProperty("FullCopyRequest", "sampledesc", dsLinkedSampleCurrentRequestid.getColumnValues("sampledesc", ";"));
					ab2.setActionProperty("FullCopyRequest", "u_mastersampleid", dsLinkedSampleCurrentRequestid.getColumnValues("u_mastersampleid", ";"));
					ab2.setActionProperty("FullCopyRequest", "u_expected_startdt", dsLinkedSampleCurrentRequestid.getColumnValues("u_expected_startdt", ";"));
					ab2.setActionProperty("FullCopyRequest", "usersequence", dsLinkedSampleCurrentRequestid.getColumnValues("usersequence",";"));
					ab2.setActionProperty("FullCopyRequest", "requestid", dsLinkedSampleCurrentRequestid.getColumnValues("requestid",";"));
					ab2.setActionProperty("FullCopyRequest", "samplesatus", dsLinkedSampleCurrentRequestid.getColumnValues("samplesatus",";"));
					ab2.setActionProperty("FullCopyRequest", "copies", ""+dsLinkedSampleCurrentRequestid.getRowCount());
					ap.processActionBlock(ab2);
					logger.info("Fin Copy Sample");


					// Get new Sample ID
					String sNewSampleId = ab2.getActionProperty(
							"FullCopyRequest", "newkeyid1");
					Logger.logInfo("sNewSampleId...=" + sNewSampleId);
					String[] stSampleIds = sNewSampleId.split( ";" );
					for(int j = 0; j < dsLinkedSampleCurrentRequestid.getRowCount(); j++){
						hmSampleIdMapping.put( dsLinkedSampleCurrentRequestid.getValue( j, "s_sampleid", "" ), stSampleIds[j] );
					}

					//Modify the analysis dataset to link the newly created sample to the analysis that yet still need to be copied
					for ( int j = 0; j < dsLinkedAnalysisRequest.getRowCount(); j++) {
						if(hmSampleIdMapping.containsKey( dsLinkedAnalysisRequest.getValue( j, "s_sampleid","" ))){
							dsLinkedAnalysisRequest.setValue( j, "s_sampleid", hmSampleIdMapping.get( dsLinkedAnalysisRequest.getValue( j, "s_sampleid","" ) ) );
						}
					}



					HashMap<String, String> hmFilter = new HashMap<String, String>();

					for (int j=0 ; j < dsLinkedSampleCurrentRequestid.getRowCount() ; j++) {
						sCurrentSample=dsLinkedSampleCurrentRequestid.getValue(j, "s_sampleid","");

						hmFilterSample.clear();
						hmFilterSample.put("keyid1", sCurrentSample);

						DataSet  dsLinkedWorkitemCurrent= dsLinkedWorkitemRequest.getFilteredDataSet(hmFilterSample);

						if (dsLinkedWorkitemCurrent.getRowCount()>0) {

							ArrayList<DataSet> alLinkedWorkitem = dsLinkedWorkitemCurrent.getGroupedDataSets("workitemid, workiteminstance, usersequence");
							DataSet dsWorkitemToCopy = new DataSet(connectionInfo);
							for (DataSet dsWorkitem : alLinkedWorkitem) {
								if (dsWorkitem.getRowCount()==1) dsWorkitemToCopy.copyRow(dsWorkitem, 0, 1);
								else {
									hmFilter = new HashMap<String, String>();
									hmFilter.put("versionstatus", "C");
									int rowNum = dsWorkitem.findRow(hmFilter);
									if(rowNum >=0 ) dsWorkitemToCopy.copyRow(dsWorkitem, rowNum, 1);
								}
							}

							if (dsWorkitemToCopy.getRowCount()>0) {
								dsWorkitemToCopy.addColumn("propsmatchtestmethodorder", DataSet.NUMBER);
								dsWorkitemToCopy.setSequence(0, dsWorkitemToCopy.getRowCount(), "propsmatchtestmethodorder", 0);
								// copy Group of Analyses to sdiworkitem
								logger.info("D�but Copy Group Analyses");
								ActionBlock ab4 = new ActionBlock();
								ab4.setAction("FullCopyRequest", "AddSDIWorkItem", "1");
								ab4.setActionProperty("FullCopyRequest", "sdcid","Sample");
								ab4.setActionProperty("FullCopyRequest", "keyid1", sNewSampleId.split( ";" )[j]);
								ab4.setActionProperty("FullCopyRequest", "workitemid", dsWorkitemToCopy.getColumnValues("workitemid", ";"));
								ab4.setActionProperty("FullCopyRequest", "workitemversionid", dsWorkitemToCopy.getColumnValues("maxversionid", ";"));
								ab4.setActionProperty("FullCopyRequest", "propsmatch", "Y");
								ab4.setActionProperty("FullCopyRequest", "propsmatchtestmethodorder", dsWorkitemToCopy.getColumnValues("propsmatchtestmethodorder", ";"));
								ap.processActionBlock(ab4);
								logger.info("Fin Copy Group Analyses");
							}
						}
					}
					//DataSet  dsLinkedAnalysisCurrent= dsLinkedAnalysisRequest.getFilteredDataSet(hmFilterSample);
					if (dsLinkedAnalysisRequest.getRowCount()>0) {
						logger.info(dsLinkedAnalysisRequest.toString());
						logger.info("D�but Copy Analyses");
						ActionBlock ab3 = new ActionBlock();
						dsLinkedAnalysisRequest.addColumn("usersequencecopy", DataSet.NUMBER);
						dsLinkedAnalysisRequest.setSequence(0, dsLinkedAnalysisRequest.getRowCount(), "usersequencecopy", 0);
						ab3.setAction("FullCopyRequest", "AddDataSet", "1");
						ab3.setActionProperty("FullCopyRequest", "sdcid", "Sample");
						ab3.setActionProperty("FullCopyRequest", "keyid1", dsLinkedAnalysisRequest.getColumnValues("s_sampleid", ";"));
						ab3.setActionProperty("FullCopyRequest", "paramlistid", dsLinkedAnalysisRequest.getColumnValues("paramlistid", ";"));
						ab3.setActionProperty("FullCopyRequest", "paramlistversionid", dsLinkedAnalysisRequest.getColumnValues("maxversionid", ";"));
						ab3.setActionProperty("FullCopyRequest", "variantid", dsLinkedAnalysisRequest.getColumnValues("variantid", ";"));
						ab3.setActionProperty("FullCopyRequest", "propsmatch", "Y");
						ab3.setActionProperty("FullCopyRequest", "usersequence", dsLinkedAnalysisRequest.getColumnValues("usersequencecopy", ";"));
						ap.processActionBlock(ab3);
						logger.info("Fin Copy Analyses");
					}
				}

				DataSet  dsLinkedAttachmentCurrentRequestid= dsLinkedAttachments.getFilteredDataSet(hmFilterRequest);

				for (int j=0 ; j < dsLinkedAttachmentCurrentRequestid.getRowCount() ; j++) {

					logger.info("D�but Copy Attachement");
					ActionBlock ab5 = new ActionBlock();
					ab5.setAction("FullCopyRequest", "AddSDIAttachment", "1");
					ab5.setActionProperty("FullCopyRequest", "sdcid", "Request");
					ab5.setActionProperty("FullCopyRequest", "keyid1",
							FullCopyRequestID);
					ab5.setActionProperty("FullCopyRequest", "type", "R");
					ab5.setActionProperty("FullCopyRequest", "description",
							dsLinkedAttachmentCurrentRequestid.getValue(j, "description"));
					ab5.setActionProperty("FullCopyRequest", "filename",
							dsLinkedAttachmentCurrentRequestid.getValue(j, "filename"));
					ap.processActionBlock(ab5);
					logger.info("Fin Copy Attachement");
				}

//			} catch (Exception ae) {
//				setError("ERROR",
//						"Error occured during the copy of the selected Request");
//				new SapphireException(
//						"Error occured during the copy of the selected Request!");
//			}
		}
		properties.setProperty("listKeyID", listKeyID);
		Logger.logInfo("******* Action FullCopyRequest End********");
	}
}

package sapphire.custom.danoneworld.interfacesam;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.util.CustomLog;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * <p>Title:  Sample Request Order</p>
 *
 * @version <BR>Company: SPLIMS LabVantage
 * 			<BR>$Author: nelins $
 *          <BR>$version: 1.0 $
 *          <BR>$Date: 2021/09/20 07:00:31 $
 */
public class SampleRequestOrder extends BaseAction{

	private String sClassName = this.getClass().getSimpleName();

	private String sSAMExportFolder = "";
	private String sLogsFolder = "";

	private SimpleDateFormat sdf = new SimpleDateFormat("yymmddHHmmss");

	@SuppressWarnings("unchecked")
	public void processAction(PropertyList props) throws SapphireException{

		try{

			Logger.logInfo(sClassName, "Action SampleRequestOrder Start...");

			String sKeyId1 = props.get("keyid1") == null ? "" : (String) props.get("keyid1");
			
			sKeyId1 = OpalUtil.getUniqueValues(sKeyId1, ";");
			
			if(sKeyId1.split(";").length > 1)
				throw new SapphireException("SampleRequestOrder: Please select only one request.");

			init();

			PropertyList pl = new PropertyList();
			pl.setProperty( "sdcid", "SAMOrder" );
			getActionProcessor().processAction("AddSDI", "1", pl );

			String sSAMOrderID = pl.getProperty("newkeyid1");

			CustomLog.LogInfo("Created SAM Order ID: "+sSAMOrderID, false);

			if(sSAMOrderID.equals(""))
				throw new SapphireException("Enable to create the SAM Order ID.");

			String sLogFileAbsolutePath = sLogsFolder + File.separator + sdf.format(new Date()) + "_" + connectionInfo.getSysuserId() + "_SampleRequestOrder_"+sSAMOrderID+".log";

			String sSampleRequestOrderFile = sSAMExportFolder + File.separator + sKeyId1 + ".csv";

			CustomLog.LogFilepath = sLogFileAbsolutePath;
			CustomLog.TagLog = "[SampleRequestOrder]";
			CustomLog.SeparateErrorFileLogFlag = false;

			CustomLog.LogInfo("Start generating Sample Request Order for the request:"+sKeyId1, false);
			
			StringBuilder sql = new StringBuilder();
			sql.append(" select ");
			sql.append(" s.s_sampleid, ");
			sql.append(" s.u_strainid, ");
			sql.append(" CONCAT(CONCAT(FORMAT(s.u_batch_number, 'dd/MM/yy'),' '),FORMAT(s.u_batch_number, 'HH:mm:ss')) u_batch_number, ");
			sql.append(" s.u_barcode, ");
			sql.append(" su.labelpath, ");
			sql.append(" (case when lower(su.labelpath) like '%sam' then 'Y' else 'N' end ) samflag, ");
			sql.append(" s.u_starflag, ");
			sql.append(" r.s_requestid, ");
			sql.append(" r.u_requestor, ");
			sql.append(" g.genusdesc, ");
			sql.append(" sp.speciesdesc ");
			sql.append(" from s_sample s ");
			sql.append(" left join u_strain st on st.u_strainid = s.u_strainid ");
			sql.append(" join u_requestsubjet rs on rs.sampleid = s.s_sampleid ");
			sql.append(" join s_request r on r.s_requestid = rs.requestid ");
			sql.append(" left join u_genus g on g.u_genusid = st.genus ");
			sql.append(" left join u_species sp on sp.u_speciesid = st.species ");
			sql.append(" left join trackitem t on t.linksdcid='Sample' and t.linkkeyid1 = s.s_sampleid ");
			sql.append(" left join storageunit su on t.currentstorageunitid = su.storageunitid ");
			sql.append(" where r.s_requestid = '").append(sKeyId1).append("' ");
			sql.append(" order by samflag desc, rs.usersequence  ");

			DataSet dsLIMSRequestInfo = getQueryProcessor().getSqlDataSet( sql.toString() );

			if(dsLIMSRequestInfo.getRowCount() == 0)
				throw new SapphireException("No data found. The query returns 0 rows.");

			CustomLog.LogInfo("Retrieved data for Sample Request Order", dsLIMSRequestInfo, false);

			PrintStream psExport = null;

			try{

				CustomLog.LogInfo("Start printing lines...", false);

				if(new File(sSampleRequestOrderFile).exists())
					new File(sSampleRequestOrderFile).delete();

				psExport = new PrintStream(sSampleRequestOrderFile, "UTF-8");

				String sHeaderLine = "Barcode,Request number,Requestor,Sample ID,Strain ID,Batch number,Genus,Species";

				psExport.println(sHeaderLine);

				HashMap<String, String> hm = new HashMap<String, String>();
				hm.put("u_starflag", "Y");
				
				DataSet dsStarFlag = dsLIMSRequestInfo.getFilteredDataSet(hm);
				
				if(dsStarFlag.getRowCount() == 0)
					throw new SapphireException("Failed to generate the Sample Request Order. No SAM sample found in the request: "+sKeyId1);
				
				hm = new HashMap<String, String>();
				hm.put("samflag", "Y");
				
				DataSet ds1 = dsLIMSRequestInfo.getFilteredDataSet(hm);
				
				hm.put("samflag", "N");

				DataSet ds2 = dsLIMSRequestInfo.getFilteredDataSet(hm);

				ArrayList<DataSet> al = new ArrayList<DataSet>();
				al.add(ds1);
				al.add(ds2);

				for(int i = 0 ; i < al.size() ; i++){
					
					DataSet ds = al.get(i);
					
					for(int j = 0 ; j < ds.getRowCount() ; j++){
						
						String sSampleId = ds.getValue(j, "s_sampleid", "");
						String sRequestor = ds.getValue(j, "u_requestor", "");
						String sStrainId = ds.getValue(j, "u_strainid", "");
						String sBatchNumber = ds.getValue(j, "u_batch_number", "");
						String sBarecode = ds.getValue(j, "u_barcode", "");
						String sGenusDesc = ds.getValue(j, "genusdesc", "");
						String sSpeciesDesc = ds.getValue(j, "speciesdesc", "");

						String sLine = sBarecode
						+ "," + sKeyId1
						+ "," + sRequestor
						+ "," + sSampleId
						+ "," + sStrainId
						+ "," + sBatchNumber
						+ "," + sGenusDesc
						+ "," + sSpeciesDesc;

						psExport.println(sLine);
					}

				}

			}catch(FileNotFoundException e){
				String message = (new StringBuilder("SampleRequestOrder.FileNotFoundException - ").append(e.getMessage())).toString();
				CustomLog.LogError(message, false);
				throw new SapphireException(message);
			}catch(Exception e){
				String message = (new StringBuilder("SampleRequestOrder.Exception - ").append(e.getMessage())).toString();
				CustomLog.LogError(message, false);
				throw new SapphireException(message);
			}finally{
				if(psExport != null)
					psExport.close();
			}

			int MaxParameterInAction = 180;
			int tmp = dsLIMSRequestInfo.getRowCount() / MaxParameterInAction;
			int start = 0;
			int end = MaxParameterInAction;

			for(int k = 0 ; k < tmp ; k++){

				pl = new PropertyList();
				pl.setProperty("sdcid", "Sample");
				pl.setProperty("keyid1", dsLIMSRequestInfo.getColumnValues("s_sampleid",start,end,";"));
				pl.setProperty("u_samplerequestorderflag", "Y");
				pl.setProperty("u_samplerequestorderid", sSAMOrderID);

				getActionProcessor().processAction("EditSDI", "1", pl );

				start = start+MaxParameterInAction;
				end = end+MaxParameterInAction;
			}

			if(MaxParameterInAction * tmp < dsLIMSRequestInfo.getRowCount()){
				
				start = MaxParameterInAction * tmp;
				end = dsLIMSRequestInfo.getRowCount();
				
				pl = new PropertyList();
				pl.setProperty("sdcid", "Sample");
				pl.setProperty("keyid1", dsLIMSRequestInfo.getColumnValues("s_sampleid",start,end,";"));
				pl.setProperty("u_samplerequestorderflag", "Y");
				pl.setProperty("u_samplerequestorderid", sSAMOrderID);
				getActionProcessor().processAction("EditSDI", "1", pl );
			}

			pl = new PropertyList();
			pl.setProperty( "sdcid", "SAMOrder");
			pl.setProperty( "keyid1", sSAMOrderID);
			pl.setProperty( "filename", sSampleRequestOrderFile);
			pl.setProperty( "type", "R");
			pl.setProperty( "description", sSAMOrderID+": Sample Request Order");
			getActionProcessor().processAction("AddSDIAttachment", "1", pl );

			props.put("samorderid", sSAMOrderID);
			
			Logger.logInfo(sClassName,"END action SampleRequestOrder.");

		}catch(Exception e) {
			String message = (new StringBuilder("Exception - ").append(e.getMessage())).toString();
			CustomLog.LogError(message, false);
			throw new SapphireException(message);
		}finally{
			CustomLog.LogInfo("End of Sample Request Order.", true);
		}
	}

	private void init() throws SapphireException{

		Logger.logInfo(sClassName,"START METHOD SampleRequestOrder.init... ");

		PropertyList plPropList = this.getConfigurationProcessor().getPolicy("InterfaceSAM","Settings");

		sSAMExportFolder = plPropList.getProperty("samexportfolderpath");
		sLogsFolder = plPropList.getProperty("logsfolderpath");

		Logger.logInfo(sClassName, "SampleRequestOrder.init.SAMEXPORTFOLDER: "+sSAMExportFolder);
		Logger.logInfo(sClassName, "SampleRequestOrder.init.LOGSFOLDER: "+sLogsFolder);

		if(!new File(sSAMExportFolder).exists())
			throw new SapphireException("Policy InterfaceSAM is not correctly configured. 'SAM EXPORT folder path' not found: "+sSAMExportFolder+". Please contact the administrator.");

		if(!new File(sLogsFolder).exists())
			throw new SapphireException("Policy InterfaceSAM is not correctly configured. 'LOGS folder path' not found: "+sLogsFolder+". Please contact the administrator.");

		Logger.logInfo(sClassName,"END METHOD SampleRequestOrder.init.");

	}
}

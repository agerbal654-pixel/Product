package sapphire.custom.danoneworld;

import java.text.ParseException;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * <B>Description:</B>
 * Permit to copy results from composite sample to all child samples for the selected composite samples
 * <BR>SPLIMS LabVantage
 * @version  ValidateComposite.java
 * <BR> Creation: 2011/03/24
 * <BR> Modification: 
 */
public class ValidateComposite extends BaseAction{


	private StringBuilder sMsg = new StringBuilder();
	   
	 

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("VALIDATECOMPOSITE", "Action ValidateComposite Start");

		try{
    
			//get input parameter
			String sCompositeIds = props.getProperty("compositeids","");
			
			Logger.logInfo("*********sCompositeIds:"+sCompositeIds);

			if (sCompositeIds == null || sCompositeIds.length() <= 0) {
				throw new SapphireException("Composite ID not found.");
			}

			int iCompositeResults = this.checkCompositeResults(sCompositeIds);
			if( iCompositeResults != 0 ){
				throw new SapphireException("All the mandatory results of the composite sample have not been entered");		
			}
			
			DataSet dsComposition = this.getComposition(sCompositeIds);

			if( !this.checkComposition(dsComposition) ){
				throw new SapphireException(sMsg.toString());
			}

			DataSet dsChildSampleResult = this.getChildSampleResults(sCompositeIds);

			
		
			this.updateChildSampleReults(dsChildSampleResult);
				
			

			this.updateReleases(dsChildSampleResult);
			this.updateStatus(dsChildSampleResult);
			
			if( sMsg.length() == 0)
				props.setProperty("msg", "Operation Successful");
			else
				props.setProperty("msg", sMsg.toString());
			
		
		}  
		catch (SapphireException sapph_e){
			Logger.logError("VALIDATECOMPOSITE", (new StringBuilder("SapphireException - ").append(sapph_e.getMessage())).toString());
			throw new SapphireException((new StringBuilder("SapphireException - ").append(sapph_e.getMessage())).toString());
		}catch (Exception e) {
			Logger.logError("VALIDATECOMPOSITE", (new StringBuilder("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuilder("Exception - ").append(e.getMessage())).toString());
		}

		Logger.logInfo("VALIDATECOMPOSITE", "Action ValidateComposite End");

	}

	/**
	 * @param sCompositeIds Composite Ids
	 * @return DataSet containing all mandatory results without value
	 */
	private int checkCompositeResults(String sCompositeIds) {

		Logger.logInfo("VALIDATECOMPOSITE", "Method checkCompositeResults Starts...");

		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("select count(*) as nbsamples ");
		sbSQL.append("from sdidataitem ");
		sbSQL.append("where mandatoryflag = 'Y' and (enteredtext is null or enteredtext = '' or enteredtext = '(null)') ");
		sbSQL.append(" and sdcid = 'Sample' ");
		sbSQL.append(" and keyid1 in ('").append(sCompositeIds.replaceAll(";", "','")).append("') ");
		
		Logger.logInfo("**********sbSQL"+sbSQL.toString());

		DataSet dsCompositeResults = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

		return dsCompositeResults.getInt(0, "nbsamples");
		
	}

	/**
	 * @param sCompositeIds Composite Ids
	 * @return DataSet containing comparaison between composite anlyses and child samples analyses
	 */
	private DataSet getComposition(String sCompositeIds) {

		Logger.logInfo("VALIDATECOMPOSITE", "Method getComposition Starts...");

		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("select sdidatacomposite.keyid1 as compositeid, u_samplelinked.sampleid as childsampleid ");
		sbSQL.append(" , sdidatacomposite.paramlistid as cparamlistid, sdidatacomposite.paramlistversionid as cparamlistversionid, sdidatacomposite.variantid as cvariantid ");
		sbSQL.append(" , sdidatachild.paramlistid sparamlistid, sdidatachild.paramlistversionid as sparamlistversionid, sdidatachild.variantid as svariantid ");
		sbSQL.append("from sdidata sdidatacomposite ");
		sbSQL.append("join u_samplelinked on u_samplelinked.compositeid = sdidatacomposite.keyid1 ");
		sbSQL.append("left join sdidata sdidatachild on sdidatachild.sdcid = 'Sample' ");
		sbSQL.append(" and sdidatachild.keyid1 = u_samplelinked.sampleid ");
		sbSQL.append(" and sdidatachild.paramlistid = sdidatacomposite.paramlistid ");
		sbSQL.append(" and sdidatachild.paramlistversionid = sdidatacomposite.paramlistversionid ");
		sbSQL.append(" and sdidatachild.variantid = sdidatacomposite.variantid ");
		sbSQL.append("where sdidatacomposite.sdcid = 'Sample' ");
		sbSQL.append(" and sdidatacomposite.keyid1 in ('").append(sCompositeIds.replaceAll(";", "','")).append("') ");
		
		Logger.logInfo("**********sbSQL"+sbSQL.toString());

		DataSet dsComposition = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

		return dsComposition;

	}

	/**
	 * @param sCompositeIds Composite Ids
	 * @return DataSet containing the comparaison between analyses on composites and analyses on child samples
	 * @throws SapphireException
	 */
	private boolean checkComposition(DataSet dsComposition) throws SapphireException{

		Logger.logInfo("VALIDATECOMPOSITE", "Method checkComposition Starts...");

		boolean bCheckComposition = true;

		for(int i=0; i<dsComposition.getRowCount(); i++){
			if( dsComposition.getString(i, "sparamlistid", "").length() == 0 ){
				sMsg.append("<BR>The analysis ").append(dsComposition.getValue(i, "cparamlistid", ""));
				sMsg.append(" (").append(dsComposition.getValue(i, "cparamlistversionid", ""));
				sMsg.append(";").append(dsComposition.getValue(i, "cvariantid","")).append(") ");
				sMsg.append(" is not present on child sample ").append(dsComposition.getValue(i, "childsampleid",""));
				sMsg.append(" for composite ").append(dsComposition.getValue(i, "compositeid","")).append(".<BR>");
				bCheckComposition = false;
			}

		}

		return bCheckComposition;

	}

	/**
	 * @param sCompositeIds Composite Ids
	 * @return DataSet containing all child sample results to update
	 * @throws SapphireException
	 */
	private DataSet getChildSampleResults(String sCompositeIds) throws SapphireException{

		Logger.logInfo("VALIDATECOMPOSITE", "Method getChildSampleResults Start");

		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("select sdiicomposite.keyid1 as compositeid, u_samplelinked.sampleid as childsampleid ");
		sbSQL.append(" , sdiicomposite.enteredtext as cresult ");
		/*Start: Add by maennami for the mantis 0010317*/
		
		sbSQL.append(" , sdiicomposite.u_start_testing_dt as stdt ");
		sbSQL.append(" , sdiicomposite.u_cofrac as cofrac ");
		
		/*End*/
		sbSQL.append(" , sdiichild.paramlistid sparamlistid, sdiichild.paramlistversionid as sparamlistversionid, sdiichild.variantid as svariantid, CAST(sdiichild.dataset AS NVARCHAR) as sdataset ");
		sbSQL.append(" , sdiichild.paramid as sparamid, sdiichild.paramtype as sparamtype, CAST(sdiichild.replicateid AS NVARCHAR) as sreplicateid ");
		sbSQL.append("from sdidataitem sdiicomposite ");
		sbSQL.append("join u_samplelinked on u_samplelinked.compositeid = sdiicomposite.keyid1 ");
		sbSQL.append("join sdidataitem sdiichild on sdiichild.sdcid = 'Sample' ");
		sbSQL.append(" and sdiichild.keyid1 = u_samplelinked.sampleid ");
		sbSQL.append(" and sdiichild.paramlistid = sdiicomposite.paramlistid ");
		sbSQL.append(" and sdiichild.paramlistversionid = sdiicomposite.paramlistversionid ");
		sbSQL.append(" and sdiichild.variantid = sdiicomposite.variantid ");
		sbSQL.append(" and sdiichild.paramid = sdiicomposite.paramid ");
		sbSQL.append(" and sdiichild.paramtype = sdiicomposite.paramtype ");
		sbSQL.append(" and sdiichild.replicateid = sdiicomposite.replicateid ");
		/*Mantis 0018765 FRS_004 (Start)*/  
		sbSQL.append(" and sdiichild.dataset = sdiicomposite.dataset ");
		/*Mantis 0018765 FRS_004 (End)*/
		sbSQL.append("where sdiicomposite.sdcid = 'Sample' ");
		sbSQL.append(" and sdiicomposite.keyid1 in ('").append(sCompositeIds.replaceAll(";", "','")).append("') ");
		
		
		Logger.logInfo("**********sbSQL"+sbSQL.toString());
		

		DataSet dsChildSampleResult = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		
		Logger.logInfo("*******u_start_testing_dt:"+dsChildSampleResult.getColumnValues("stdt", ";"));
		Logger.logInfo("*******u_cofrac:"+dsChildSampleResult.getColumnValues("cofrac", ";"));

		Logger.logInfo("VALIDATECOMPOSITE", "Method getChildSampleResults End");

		return dsChildSampleResult;

	}

	/**
	 * @param dsChildSampleResult DataSet containing all child sample results to update
	 * @throws SapphireException
	 * @throws ParseException 
	 */
	@SuppressWarnings("unchecked")
	private void updateChildSampleReults(DataSet dsChildSampleResult) throws SapphireException, ParseException{

		Logger.logInfo("VALIDATECOMPOSITE", "Method udpateChildSampleReults Starts...");
		
		
	

		PropertyList plEnterDataItem = new PropertyList();
		plEnterDataItem.put("sdcid", "Sample");
		plEnterDataItem.put("keyid1", dsChildSampleResult.getColumnValues("childsampleid", ";"));
		plEnterDataItem.put("paramlistid", dsChildSampleResult.getColumnValues("sparamlistid", ";"));
		plEnterDataItem.put("paramlistversionid", dsChildSampleResult.getColumnValues("sparamlistversionid", ";"));
		plEnterDataItem.put("variantid", dsChildSampleResult.getColumnValues("svariantid", ";"));
		plEnterDataItem.put("dataset", dsChildSampleResult.getColumnValues("sdataset", ";"));
		plEnterDataItem.put("paramid", dsChildSampleResult.getColumnValues("sparamid", ";"));
		plEnterDataItem.put("paramtype", dsChildSampleResult.getColumnValues("sparamtype", ";"));
		plEnterDataItem.put("replicateid", dsChildSampleResult.getColumnValues("sreplicateid", ";"));
		plEnterDataItem.put("enteredtext", dsChildSampleResult.getColumnValues("cresult", ";"));
		this.getActionProcessor().processAction("EnterDataItem", "1", plEnterDataItem);
		
		
		/*
		 * Start
		 * Add By maennami for the Mantis 0018765 FRS_004
		 * 
		 * */
			
		PropertyList plEditDataItem = new PropertyList();
		plEditDataItem.setProperty("sdcid", "Sample");  
		plEditDataItem.setProperty("keyid1",plEnterDataItem.getProperty("keyid1",";"));
		plEditDataItem.setProperty("paramlistid",plEnterDataItem.getProperty("paramlistid",";"));
		plEditDataItem.setProperty("paramlistversionid",plEnterDataItem.getProperty("paramlistversionid",";"));
		plEditDataItem.setProperty("variantid",plEnterDataItem.getProperty("variantid",";"));
		plEditDataItem.setProperty("dataset",plEnterDataItem.getProperty("dataset",";"));
		plEditDataItem.setProperty("paramid",plEnterDataItem.getProperty("paramid",";"));
		plEditDataItem.setProperty("paramtype",plEnterDataItem.getProperty("paramtype",";"));
		plEditDataItem.setProperty("replicateid",plEnterDataItem.getProperty("replicateid",";"));
		plEditDataItem.setProperty("u_start_testing_dt",dsChildSampleResult.getColumnValues("stdt",";"));
		plEditDataItem.setProperty("u_cofrac", dsChildSampleResult.getColumnValues("cofrac",";"));
		plEditDataItem.setProperty("propsmatch", "Y");  
		this.getActionProcessor().processAction("EditDataItem", "1", plEditDataItem);
		
		
		/*
		 * End
		 * */
		
		
		
		
		Logger.logInfo("VALIDATECOMPOSITE", "Method udpateChildSampleReults End.");

	}

	@SuppressWarnings("unchecked")
	private void updateStatus(DataSet dsComposition) throws SapphireException{

		Logger.logInfo("VALIDATECOMPOSITE", "Method updateStatus Starts...");

		//Update DataSet Status
		PropertyList plUpdateStatus = new PropertyList();
		plUpdateStatus.put("sdcid", "Sample");
		plUpdateStatus.put("keyid1", dsComposition.getColumnValues("childsampleid", ";"));

		this.getActionProcessor().processAction("UpdateDatasetStatus", "1", plUpdateStatus);

		this.getActionProcessor().processAction("SyncSDIDataSetStatus", "1", plUpdateStatus);

		Logger.logInfo("VALIDATECOMPOSITE", "Method updateStatus End.");

	}


	@SuppressWarnings("unchecked")
	public void updateReleases(DataSet dsComposition) throws SapphireException{

		Logger.logInfo("VALIDATECOMPOSITE", "Method updateReleases Starts...");

		//Update DataSet Status
		PropertyList plUpdateStatus = new PropertyList();

		plUpdateStatus.put("sdcid", "Sample");
		plUpdateStatus.put("keyid1", dsComposition.getColumnValues("childsampleid", ";"));
		plUpdateStatus.put("paramlistid", dsComposition.getColumnValues("sparamlistid", ";"));
		plUpdateStatus.put("paramlistversionid", dsComposition.getColumnValues("sparamlistversionid", ";"));
		plUpdateStatus.put("variantid", dsComposition.getColumnValues("svariantid", ";"));
		plUpdateStatus.put("dataset", dsComposition.getColumnValues("sdataset", ";"));
		plUpdateStatus.put("allowmandatorynulls", "Y");

		StringBuilder sbSQL = new StringBuilder();
		sbSQL.append("select U_COMPOSITESAMPLESFLAG from department where departmentid =  ");
		sbSQL.append("(select defaultdepartment from  sysuser where sysuserid = '").append(connectionInfo.getSysuserId()).append("') ");
		DataSet dsDeptCompositeFlag = getQueryProcessor().getSqlDataSet(sbSQL.toString());

		if( dsDeptCompositeFlag != null && dsDeptCompositeFlag.getRowCount() > 0 ){

			String sDeptCompositeFlag = dsDeptCompositeFlag.getValue(0, "U_COMPOSITESAMPLESFLAG", "");
			if( sDeptCompositeFlag.equals("Y") ){
				getActionProcessor().processAction("ReleaseDataSet", "1", plUpdateStatus);
			}

		}

		Logger.logInfo("VALIDATECOMPOSITE", "Method updateStatus End.");

	}

}
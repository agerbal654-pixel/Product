package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.Calendar;

import com.labvantage.sapphire.actions.sdidata.AddDataSet;
import sapphire.SapphireException;

import sapphire.action.AddSDI;
import sapphire.action.AddSDISpec;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;


/**
 * <B>Description:</B>
 * creates a new Composite Sample
 * The system assigns to this new Composite Samples the selected analysis
 * and all the specifications linked to the selected samples
 * <BR>SPLIMS LabVantage
 * @version  AddComposite.java
 * <BR> Creation: 2011/03/24
 * <BR> Modification:
 */
public class AddComposite extends BaseAction {


	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo(this.getClass().getSimpleName(), "Action AddComposite Start...");

		try{

			//DataSet dsAllData=new DataSet();
			String newCompositeID="";
			//get input parameter
			String sSamples=props.getProperty("sampleid","");
			String sParamLists=props.getProperty("paramlistid","");
			String sVersions=props.getProperty("paramlistversionid","");
			String sVariants=props.getProperty("variantid","");
			String sDatasets=props.getProperty("dataset","");
			String sDelay=props.getProperty("delayinminutes","");
			String sNumber=props.getProperty("numberofsamples","");
			String sY=props.getProperty("y","0");
			String sIsRecipeSample=props.getProperty("isrecipesample","N");
			String sRecipeprodorder=props.getProperty("u_recipeprodorder","N");
			String sRecipematerialid=props.getProperty("u_recipematerialid","N");
			String sRecipebatchid=props.getProperty("u_recipebatchid","N");

			if (sSamples == null || sSamples.length() <= 0) {
				throw new SapphireException("Sample ID not found.");
			}
			if (sParamLists == null || sParamLists.length() <= 0) {
				throw new SapphireException(getTranslationProcessor().translate("Paramlist ID not found."));
			}
			if(sNumber.equals("")&&sDelay.equals("")){
				throw new SapphireException(getTranslationProcessor().translate("You have to enter value for a delay in minutes OR for a number of samples."));
			}
			if(!sNumber.equals("")&&!sDelay.equals("")){
				throw new SapphireException(getTranslationProcessor().translate("You have to enter value for a delay in minutes OR for a number of samples, not for the twice."));
			}

			DataSet dsSample=getSampleInfo(sSamples);
			ArrayList<String> alListofCompositeIds= new ArrayList<>();
			if(!sNumber.equals("")){
				int iNumberOfSample=Integer.parseInt(sNumber);
				StringBuilder sSampleToLinked=new StringBuilder();
				int iSampleUsed=0;
				for(int i=0;i<dsSample.getRowCount();i++){

					if(iSampleUsed<iNumberOfSample){
						if(iSampleUsed>0){
							sSampleToLinked.append(";");
						}
						sSampleToLinked.append(dsSample.getValue(i,"s_sampleid",""));
						iSampleUsed++;
					}
					if(iSampleUsed==iNumberOfSample||i==(dsSample.getRowCount()-1)){
						newCompositeID=createOneNewComposite(sSampleToLinked.toString(),sParamLists,sVersions,sVariants, sDatasets,
								sIsRecipeSample, sRecipeprodorder, sRecipematerialid, sRecipebatchid);
						alListofCompositeIds.add(newCompositeID);
						sSampleToLinked=new StringBuilder();
						iSampleUsed=0;
					}
				}
			}
			else{
				long lDelayInMillisecond=Integer.parseInt(sDelay)*60000;
				long lYinMillisecond=Integer.parseInt(sY)*60000;
				Logger.logInfo(this.getClass().getSimpleName(),"lDelayInMillisecond+lYinMillisecond = "+(lDelayInMillisecond+lYinMillisecond)+" |||| lDelayInMillisecond-lYinMillisecond = "+(lDelayInMillisecond-lYinMillisecond));
				StringBuilder sSampleToLinked=new StringBuilder();
				Calendar cSampleCurrentCreatedt=dsSample.getCalendar(0,"collectiondt");
				for(int i=0;i<dsSample.getRowCount();i++){
					Calendar cSampleNextCreatedt=dsSample.getCalendar(i,"collectiondt");
					long lDelta=cSampleNextCreatedt.getTimeInMillis()-cSampleCurrentCreatedt.getTimeInMillis();
					Logger.logInfo(this.getClass().getSimpleName(),"i = "+i);
					Logger.logInfo(this.getClass().getSimpleName(),"cSampleNextCreatedt = "+cSampleNextCreatedt.toString());
					Logger.logInfo(this.getClass().getSimpleName(),"cSampleNextCreatedt = "+cSampleCurrentCreatedt.toString());
					Logger.logInfo(this.getClass().getSimpleName(),"sDelta = "+lDelta);
					if((lDelta<(lDelayInMillisecond+lYinMillisecond))||(lDelta<(lDelayInMillisecond-lYinMillisecond))){

						if(sSampleToLinked.length()>0){
							sSampleToLinked.append(";");
						}
						sSampleToLinked.append(dsSample.getValue(i,"s_sampleid",""));
						Logger.logInfo(this.getClass().getSimpleName(),"IN delta ");
					}else{
						Logger.logInfo(this.getClass().getSimpleName(),"IN sSampleToLinked new composite "+sSampleToLinked.toString());
						newCompositeID=createOneNewComposite(sSampleToLinked.toString(),sParamLists,sVersions,sVariants,sDatasets,
								sIsRecipeSample, sRecipeprodorder, sRecipematerialid, sRecipebatchid);
						alListofCompositeIds.add(newCompositeID);
						sSampleToLinked=new StringBuilder(dsSample.getValue(i,"s_sampleid",""));
						cSampleCurrentCreatedt=dsSample.getCalendar(i,"collectiondt");

					}
					if(i==(dsSample.getRowCount()-1)){
						Logger.logInfo(this.getClass().getSimpleName(),"IN sSampleToLinked LAST new composite "+sSampleToLinked.toString());
						newCompositeID=createOneNewComposite(sSampleToLinked.toString(),sParamLists,sVersions,sVariants,sDatasets,
								sIsRecipeSample, sRecipeprodorder, sRecipematerialid, sRecipebatchid);
						alListofCompositeIds.add(newCompositeID);
					}
				}

			}
			StringBuilder sbNewCompositeids=new StringBuilder();
			for(int i=0;i<alListofCompositeIds.size();i++){
				if(i>0) sbNewCompositeids.append(";");
				sbNewCompositeids.append(alListofCompositeIds.get(i));
			}

			props.setProperty("newcompositeid",sbNewCompositeids.toString());

		}
		catch (SapphireException sapph_e){
			Logger.logError(this.getClass().getSimpleName(),"SapphireException - "+sapph_e.getMessage());
			throw new SapphireException("SapphireException - " + sapph_e.getMessage());
		}catch (Exception e) {
			Logger.logError(this.getClass().getSimpleName(),"Exception - " + e.getMessage());
			throw new SapphireException("Exception - " + e.getMessage());
		}
        Logger.logInfo( this.getClass().getSimpleName(), "ACTION AddComposite END" );
	}

	private String createOneNewComposite(String sSamples,String sParamLists,String sVersions,String sVariants, String sDatsets,
										 String sIsRecipeSample, String sRecipeprodorder, String sRecipematerialid, String sRecipebatchid) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"Method createOneNewComposite START...");

		DataSet dsAllData=getAnalyseInfo(sParamLists,sVersions,sVariants,sDatsets,sSamples);

		checkAnalyseSelected(dsAllData,sSamples);

		String newCompositeID=createComposite(sSamples,dsAllData.getValue(0,"u_departmentid"),
				sIsRecipeSample, sRecipeprodorder, sRecipematerialid, sRecipebatchid);

		addSpecification(newCompositeID,sSamples);

		addAnalysis(newCompositeID,dsAllData);
		addSampleToComposite(newCompositeID,sSamples);
		Logger.logInfo(this.getClass().getSimpleName(),"Method createOneNewComposite END");
		return newCompositeID;

	}
	private void addSampleToComposite(String sComposite, String sSamples) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"ACTION Method addSampleToComposite START...");

		String[] sSampleTab = StringUtil.split(sSamples, BaseAction.DEFAULT_SEPARATOR);
		PropertyList pl = new PropertyList();
		pl.setProperty(AddSDI.PROPERTY_SDCID, "SampleLinked");
		pl.setProperty("sampleid", sSamples);
		pl.setProperty("compositeid", StringUtil.repeat(sComposite, sSampleTab.length, BaseAction.DEFAULT_SEPARATOR));
		pl.setProperty(AddSDI.PROPERTY_KEYID1, StringUtil.repeat(BaseAction.NULL, sSampleTab.length, BaseAction.DEFAULT_SEPARATOR));
		pl.setProperty(AddSDI.PROPERTY_OVERRIDEAUTOKEY, BaseAction.NO);
		pl.setProperty(AddSDI.PROPERTY_COPIES, Integer.toString(sSampleTab.length));
		getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID, pl);

		Logger.logInfo(this.getClass().getSimpleName(), "ACTION Method addSampleToComposite END");
	}
	private DataSet getSampleInfo(String sSampleid) {
	    Logger.logInfo( this.getClass().getSimpleName(), "Method getSampleInfo START..." );
		SafeSQL safeSQL = new SafeSQL();
        StringBuilder sbSQL=new StringBuilder();
        sbSQL.append("SELECT s_sample.s_sampleid, s_sample.collectiondt ");
        sbSQL.append("FROM s_sample ");
        sbSQL.append("WHERE s_sampleid IN (").append(safeSQL.addIn(sSampleid,BaseAction.DEFAULT_SEPARATOR)).append(") ");
        sbSQL.append("ORDER BY s_sample.collectiondt, s_sample.s_sampleid ");
		DataSet dsSampleInfo=this.getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(),safeSQL.getValues());
        Logger.logDebug(this.getClass().getSimpleName(), "dsSampleInfo :"+dsSampleInfo.getRowCount());
        Logger.logDebug(this.getClass().getSimpleName(), dsSampleInfo);
        Logger.logInfo( this.getClass().getSimpleName(), "Method getSampleInfo STOP" );
		return dsSampleInfo;
	}

	/**
	 * Get info on analyse selected
	 * @param
	 * @return
	 * @throws SapphireException
	 */
	private DataSet getAnalyseInfo(String sParamLists,String sVersions,String sVariants,String sDatasets,String sSamples) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"Method getAnalyseInfo START...");
		
		DataSet dsAnalyseForRequest=new DataSet();
		dsAnalyseForRequest.addColumn("paramlistid",DataSet.STRING);
		dsAnalyseForRequest.addColumn("paramlistversionid",DataSet.STRING);
		dsAnalyseForRequest.addColumn("variantid",DataSet.STRING);
		dsAnalyseForRequest.addColumn("dataset",DataSet.STRING);

		String[] TabParamlistids = sParamLists.split(";");
		String[] TabVersionids = sVersions.split(";");
		String[] TabVariantids = sVariants.split(";");
		String[] TabDatasets = sDatasets.split(";");

		for(int i=0;i<TabParamlistids.length;i++){
			dsAnalyseForRequest.addRow();
			dsAnalyseForRequest.setString(i,"paramlistid",TabParamlistids[i]);
			dsAnalyseForRequest.setString(i,"paramlistversionid",TabVersionids[i]);
			dsAnalyseForRequest.setString(i,"variantid",TabVariantids[i]);
			dsAnalyseForRequest.setString(i,"dataset",TabDatasets[i]);

		}

		StringBuilder sbSelectClause=new StringBuilder();
        StringBuilder sbFromClause=new StringBuilder();
        StringBuilder sbWhereClause=new StringBuilder();

		sbSelectClause.append(" sdidata.keyid1, sdidata.paramlistid, sdidata.paramlistversionid, sdidata.variantid, ");
		sbSelectClause.append(" sdidata.dataset, sdidata.u_departmentid, sdidata.sdidataid ");

		sbFromClause.append(" sdidata ");

		sbWhereClause.append(" sdidata.sdcid='Sample' AND sdidata.keyid1 in ('").append(sSamples.replaceAll(";","','")).append("') ");

		DataSet dsAllData=getDataSetQuery(dsAnalyseForRequest,sbSelectClause,sbFromClause,sbWhereClause);
		Logger.logDebug(this.getClass().getSimpleName(), "dsAllData :"+dsAllData.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(), dsAllData);

		Logger.logInfo(this.getClass().getSimpleName(),"Method getAnalyseInfo END");
		return dsAllData;

	}




	/**
	 * Analyse must be on all selected sample and link to the same department
	 * @param
	 * @throws SapphireException
	 */
	private void checkAnalyseSelected(DataSet dsAllData ,String sSamples) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"Method checkAnalyseSelected START...");

		//check department
		for(int i=1;i<dsAllData.getRowCount();i++){
			if(!dsAllData.getValue(0,"u_departmentid","").equals(dsAllData.getValue(i,"u_departmentid",""))){
				throw new SapphireException(getTranslationProcessor().translate("Selected analysis are not planned to be performed in the same laboratory."));
			}
		}

		//check	link on all seledted sample
		boolean flagOK;
		String[] sSampletab=StringUtil.split(sSamples,";");
		dsAllData.sort("paramlistid,paramlistversionid,variantid,dataset");
		ArrayList alDistinctAnalysis=dsAllData.getGroupedDataSets("paramlistid,paramlistversionid,variantid,dataset");
		for(int i=0;i<alDistinctAnalysis.size();i++){
			DataSet dsOneAnalyse=(DataSet) alDistinctAnalysis.get(i);
            Logger.logDebug(this.getClass().getSimpleName(), "dsOneAnalyse :"+dsOneAnalyse.getRowCount());
            Logger.logDebug(this.getClass().getSimpleName(), dsOneAnalyse);
			for(int j=0;j<sSampletab.length;j++){
				flagOK=false;
				for(int k=0;k<dsOneAnalyse.getRowCount();k++){
					if(dsOneAnalyse.getValue(k,"keyid1", "").equals(sSampletab[j])){
						flagOK=true;
						break;
					}
				}
				if(!flagOK){
					throw new SapphireException(getTranslationProcessor().translate("Selected analysis are not linked to all selected samples."));
				}
			}
		}


		Logger.logInfo(this.getClass().getSimpleName(),"Method checkAnalyseSelected END");

	}



	/**
	 * Create a Composite Sample
	 * @param sSamples
	 * @param labo
	 * @return
	 * @throws SapphireException
	 */
	private String createComposite(String sSamples, String labo, String sIsRecipeSample, String sRecipeprodorder, String sRecipematerialid, String sRecipebatchid) throws SapphireException{
		 Logger.logInfo(this.getClass().getSimpleName(),"Method createComposite START ...");
		 boolean flag;
		 SafeSQL safeSQL = new SafeSQL();
		 StringBuilder sbSQL=new StringBuilder();
		 sbSQL.append(" select s_sampleid, s_sample.batchid, s_sample.requestid, s_sample.sampletypeid, s_sample.samplestatus, s_sample.samplepointid, ")
		 .append(" s_sample.u_remarks_coa, s_sample.productid, s_sample.duedt, s_sample.createdt,s_sample.receiveddt, s_sample.securitydepartment, ")
		 .append(" s_product.u_family3 ")
		 .append(" from s_sample ")
		 .append(" left join s_product on s_product.s_productid = s_sample.productid ")
		 .append("where s_sampleid in (").append(safeSQL.addIn(sSamples,BaseAction.DEFAULT_SEPARATOR)).append(") ")
		 .append("order by createdt ");

		 DataSet dsSample=this.getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(),safeSQL.getValues());
        Logger.logDebug(this.getClass().getSimpleName(), "dsSample :"+dsSample.getRowCount());
        Logger.logDebug( this.getClass().getSimpleName(), dsSample );

		 //description
        StringBuilder sbDesc=new StringBuilder();
        if(sIsRecipeSample.equals("Y")) {
			sbDesc.append("Recipe Sample");
		} else {
			sbDesc.append("Composite for ").append(labo).append(" (").append(dsSample.getRowCount()).append(" samples)");
		}

		 //Batch ID common of all selected samples if these samples are linked to the same batch.
		 // Otherwise take the Batch Id of the oldest sample (based on the creation date).
		 String sBatchid = BaseAction.NULL;
		 String sProductFamilyId = BaseAction.NULL;
		 flag = true;
		 boolean bProductFamily = true;
		 for(int i=1;i<dsSample.getRowCount();i++){
			 if(!dsSample.getValue(0,"batchid","").equals(dsSample.getValue(i,"batchid",""))){
				 flag=false;
			 }
			 if(!dsSample.getValue(0,"u_family3","").equals(dsSample.getValue(i,"u_family3",""))){
				 bProductFamily=false;
			 }
		 }
		 if(flag){
			 sBatchid=dsSample.getValue(0,"batchid","");
		 }else{
			 dsSample.sort("createdt");
			 flag=false;
			 for(int i=0;i<dsSample.getRowCount();i++){
				 if(!dsSample.getValue(i,"batchid","").equals("")){
					 sBatchid=dsSample.getValue(i,"batchid","");
					 break;
				 }
			 }
		 }
		 
		 if( bProductFamily ){
			 sProductFamilyId = dsSample.getValue(0, "u_family3", "");
		 }

		 //Request ID common of all selected samples if all these samples are linked to the same request.
		 //Otherwise take the Batch Id of the odest sample (based on the creation date).
		 String sRequestid=sapphire.action.BaseAction.NULL;
		 flag=true;
		 for(int i=1;i<dsSample.getRowCount();i++){
			 if(!dsSample.getValue(0,"requestid","").equals(dsSample.getValue(i,"requestid",""))){
				 flag=false;
			 }
		 }
		 if(flag){
			 sRequestid=dsSample.getValue(0,"requestid","");
		 }else{
			 dsSample.sort("createdt");
			 for(int i=0;i<dsSample.getRowCount();i++){
				 if(!dsSample.getValue(i,"requestid","").equals("")){
					 sRequestid=dsSample.getValue(i,"requestid","");
					 break;
				 }
			 }
		 }

		 //ControlPoint common of all selected samples (only if all selected samples are linled to the same control point).
		 String sControlPoint="";
		flag=true;
		 for(int i=1;i<dsSample.getRowCount();i++){
			 if(!dsSample.getValue(0,"samplepointid","").equals(dsSample.getValue(i,"samplepointid",""))){
				 flag=false;
			 }
		 }
		 if(flag){
			 sControlPoint=dsSample.getValue(0,"samplepointid","");
		 }else{
			 sControlPoint=sapphire.action.BaseAction.NULL;
		 }

		 //Product ID common of all selected samples (only if all selected samples are linled to the same product).
		 String sProductid="";
		flag=true;
		 for(int i=1;i<dsSample.getRowCount();i++){
			 if(!dsSample.getValue(0,"productid","").equals(dsSample.getValue(i,"productid",""))){
				 flag=false;
			 }
		 }
		 if(flag){
			 sProductid=dsSample.getValue(0,"productid","");
		 }else{
			 sProductid=sapphire.action.BaseAction.NULL;
		 }


		 //the concatenation of the notes from all selected samples.
		 //Sample Sample ID: note of the selected sample
		 StringBuilder sbNotes=new StringBuilder();
		 for(int i=0;i<dsSample.getRowCount();i++){
			 sbNotes.append("Sample ").append(dsSample.getValue(i,"s_sampleid",""));
			 if(!dsSample.getValue(i,"u_remarks_coa","").equals("")){
				 sbNotes.append(": ").append(dsSample.getValue(i,"u_remarks_coa",""));
			 }
			 if(i<(dsSample.getRowCount()-1))
				 sbNotes.append("\n");
		 }


		 //Creation Composite
		 PropertyList pl = new PropertyList();
		 pl.setProperty(AddSDI.PROPERTY_SDCID,"Sample");
		 pl.setProperty("sampledesc",sbDesc.toString());
		 pl.setProperty("batchid",sBatchid);
		 pl.setProperty("requestid",sRequestid);
		 pl.setProperty("sampletypeid","Composite Sample");
		 pl.setProperty("samplestatus","Received");
		 pl.setProperty("samplepointid",sControlPoint);
		 pl.setProperty("productid",sProductid);
		 pl.setProperty("collectiondt","N");
		 pl.setProperty("u_productfamily", sProductFamilyId);
		 if(sIsRecipeSample.equals("Y")){
			 pl.setProperty("u_recipeprodorder", sRecipeprodorder);
			 pl.setProperty("u_recipematerialid", sRecipematerialid);
			 pl.setProperty("u_recipebatchid", sRecipebatchid);
		 }

		 pl.setProperty("securitydepartment",dsSample.getValue(0,"securitydepartment", BaseAction.NULL));


		 //sort not ok where empty value
		 DataSet dsDuedtNotEmpty=new DataSet(connectionInfo);
		 for(int i=0;i<dsSample.getRowCount();i++){
			 if(!dsSample.getValue(i,"duedt","").equals("")){
				 dsDuedtNotEmpty.copyRow(dsSample,i,1);
			 }
		 }
		 Logger.logInfo(this.getClass().getSimpleName()," dsDuedtNotEmpty :"+dsDuedtNotEmpty.getRowCount());
		 dsDuedtNotEmpty.sort("duedt A");
        Logger.logDebug(this.getClass().getSimpleName(), dsDuedtNotEmpty);
		 if(dsDuedtNotEmpty.getRowCount()>0){
             pl.setProperty("duedt",dsDuedtNotEmpty.getValue(0,"duedt",BaseAction.NULL));
		 }
		 else{
             pl.setProperty("duedt",sapphire.action.BaseAction.NULL);
		 }
		 //sort not ok where empty value for received date Mantis 15855
		 DataSet dsreceiveddtNotEmpty = new DataSet(connectionInfo);
		 
		 for(int i=0;i<dsSample.getRowCount();i++){
			 if(!dsSample.getValue(i,"receiveddt","").equals("")){
				 dsreceiveddtNotEmpty.copyRow(dsSample,i,1);
			 }
		 }
		 
		 Logger.logInfo(this.getClass().getSimpleName(),"dsDuedtNotEmpty :"+dsreceiveddtNotEmpty.getRowCount());
		 dsreceiveddtNotEmpty.sort("receiveddt A");
        Logger.logDebug(this.getClass().getSimpleName(), "dsreceiveddtNotEmpty :"+dsreceiveddtNotEmpty.getRowCount());
        Logger.logDebug(this.getClass().getSimpleName(), dsreceiveddtNotEmpty);
		 if(dsreceiveddtNotEmpty.getRowCount()>0){
             pl.setProperty("receiveddt", dsreceiveddtNotEmpty.getValue(0, "receiveddt", BaseAction.NULL));
		 }
		 else{
             pl.setProperty("receiveddt", BaseAction.NULL);
		 }
		 // end


		 //Check length of notes
		 if(sbNotes.toString().length()>2000){
             pl.setProperty("u_remarks_coa",sbNotes.substring(0,2000));
		 }else{
             pl.setProperty("u_remarks_coa",sbNotes.toString());
		 }
		 getActionProcessor().processAction(AddSDI.ID, AddSDI.VERSIONID,pl);
		 String sNewKeyid1 = pl.getProperty(AddSDI.RETURN_NEWKEYID1);


		Logger.logDebug(this.getClass().getSimpleName(), "sNewKeyid1 :" + sNewKeyid1);
		Logger.logInfo(this.getClass().getSimpleName(), "Method createComposite END");
		return sNewKeyid1;
	 }




	 /**
	  * all the specifications linked to the selected samples must be added to new Composite
	  * @param
	  * @return
	  * @throws SapphireException
	  */
	 private void addSpecification(String sNewComposite ,String sSamples) throws SapphireException{
		 Logger.logInfo(this.getClass().getSimpleName(),"Method addSpecification START...");
		 SafeSQL safeSQL = new SafeSQL();
		 StringBuilder sbSQL=new StringBuilder();
		 sbSQL.append("SELECT distinct specid, specversionid ");
		 sbSQL.append("FROM sdispec ");
		 sbSQL.append("WHERE sdcid='Sample' AND keyid1 IN (").append(safeSQL.addIn(sSamples,BaseAction.DEFAULT_SEPARATOR)).append(") ");

		 DataSet dsSpec=this.getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(),safeSQL.getValues());
		 Logger.logInfo(this.getClass().getSimpleName(),"dsSpec :"+dsSpec.getRowCount());
         Logger.logDebug(this.getClass().getSimpleName(), dsSpec);

		 for(int i=0;i<dsSpec.getRowCount();i++){
		 	PropertyList pl = new PropertyList();
		 	pl.setProperty(AddSDISpec.PROPERTY_SDCID,"Sample");
		 	pl.setProperty(AddSDISpec.PROPERTY_KEYID1,sNewComposite);
		 	pl.setProperty(AddSDISpec.PROPERTY_SPECID,dsSpec.getValue(i,"specid",BaseAction.NULL));
		 	pl.setProperty(AddSDISpec.PROPERTY_SPECVERSIONID,dsSpec.getValue(i,"specversionid",BaseAction.NULL));
			getActionProcessor().processAction(AddSDISpec.ID,AddSDISpec.VERSIONID,pl);
		 }

		 Logger.logInfo(this.getClass().getSimpleName(),"Method addSpecification END");

	 }


	 /**
	  * all analysis linked to the selected samples must be added to new Composite
	  * @param
	  * @return
	  * @throws SapphireException
	  */
	 private void addAnalysis(String sNewComposite ,DataSet dsAllData) throws SapphireException{
		 Logger.logInfo(this.getClass().getSimpleName(),"Method addAnalysis START...");

		 dsAllData.sort("paramlistid,paramlistversionid,variantid,dataset");
		 ArrayList alDistinctAnalysis=dsAllData.getGroupedDataSets("paramlistid,paramlistversionid,variantid,dataset");

		 for(int i=0;i<alDistinctAnalysis.size();i++) {
			 DataSet dsOneAnalyse=(DataSet) alDistinctAnalysis.get(i);
			 Logger.logDebug(this.getClass().getSimpleName(),"dsOneAnalyse " + dsOneAnalyse.getRowCount());
			 Logger.logDebug(this.getClass().getSimpleName(),dsOneAnalyse );

			 String sParamlistId = dsOneAnalyse.getValue(0,"paramlistid" );
			 String sParamlistVersionId = dsOneAnalyse.getValue(0,"paramlistversionid" );
			 String sVariantId = dsOneAnalyse.getValue(0,"variantid" );
			 String sDataSet = dsOneAnalyse.getValue(0,"dataset" );

			 PropertyList pl = new PropertyList();
			 pl.setProperty(AddDataSet.PROPERTY_SDCID, "Sample");
			 pl.setProperty(AddDataSet.PROPERTY_KEYID1, sNewComposite );
			 pl.setProperty(AddDataSet.PROPERTY_PARAMLISTID, sParamlistId );
			 pl.setProperty(AddDataSet.PROPERTY_PARAMLISTVERSIONID, sParamlistVersionId );
			 pl.setProperty(AddDataSet.PROPERTY_VARIANTID, sVariantId );
			 pl.setProperty(AddDataSet.PROPERTY_DATASET, sDataSet );
			 pl.setProperty("u_departmentid", dsOneAnalyse.getValue(0,"u_departmentid" ));
			 getActionProcessor().processAction(AddDataSet.ID, AddDataSet.VERSIONID, pl);

			 Logger.logDebug(this.getClass().getSimpleName(),"Create Link on DataSetLinked" );
			 pl = new PropertyList();
			 pl.setProperty(AddSDI.PROPERTY_SDCID, "DataSetLinked") ;
			 pl.setProperty("u_sdcidfrom", StringUtil.repeat("Sample", dsOneAnalyse.getRowCount(), BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_keyid1from",  dsOneAnalyse.getColumnValues("keyid1",BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_paramlistidfrom", dsOneAnalyse.getColumnValues("paramlistid", BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_paramlistversionidfrom", dsOneAnalyse.getColumnValues("paramlistversionid", BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_variantidfrom", dsOneAnalyse.getColumnValues("variantid", BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_datasetfrom", dsOneAnalyse.getColumnValues("dataset", BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_sdidataidfrom", dsOneAnalyse.getColumnValues("sdidataid", BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_sdcidto", StringUtil.repeat("Sample", dsOneAnalyse.getRowCount(), BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_keyid1to",  StringUtil.repeat(sNewComposite, dsOneAnalyse.getRowCount(),BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_paramlistidto", StringUtil.repeat(sParamlistId, dsOneAnalyse.getRowCount(),BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_paramlistversionidto", StringUtil.repeat(sParamlistVersionId, dsOneAnalyse.getRowCount(),BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_variantidto", StringUtil.repeat(sVariantId, dsOneAnalyse.getRowCount(),BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty("u_datasetto", StringUtil.repeat(sDataSet, dsOneAnalyse.getRowCount(),BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty(AddSDI.PROPERTY_KEYID1, StringUtil.repeat(BaseAction.NULL,dsOneAnalyse.getRowCount(),BaseAction.DEFAULT_SEPARATOR));
			 pl.setProperty(AddSDI.PROPERTY_OVERRIDEAUTOKEY, BaseAction.NO);
			 pl.setProperty(AddSDI.PROPERTY_COPIES, Integer.toString(dsOneAnalyse.getRowCount()));
			 getActionProcessor().processAction(AddSDI.ID,AddSDI.VERSIONID, pl);
		 }






		 Logger.logInfo(this.getClass().getSimpleName(),"Method addAnalysis END");

	 }




	//	 changer MaxParameterInRequest du 200 au 50, car le probl�me de requete trop long; mail 23/06 RC
	 private DataSet getDataSetQuery(DataSet dsParameter,StringBuilder sbSelectClause,StringBuilder sbFromClause,StringBuilder sbWhereClause ){
		 Logger.logInfo(this.getClass().getSimpleName(),"Method getDataSetQuery START...");
		 DataSet dsReturn = new DataSet();
		 DataSet dsReturnTmp ;
		 StringBuilder sbSQL=new StringBuilder();
         StringBuilder sbSdidataInfo=new StringBuilder();
		 int MaxParameterInRequest=50;

		 if(dsParameter.getRowCount()>0){

			 int nbCombination=dsParameter.getRowCount();
			 int tmp=dsParameter.getRowCount()/MaxParameterInRequest;

			 Logger.logInfo(this.getClass().getSimpleName(),"nbCombination = " +nbCombination+" and tmp = "+tmp);
			 for(int i=1;i<(tmp+1);i++){
				 dsReturnTmp = new DataSet();
				 int cmpt_start=(i*MaxParameterInRequest)-MaxParameterInRequest;
				 sbSdidataInfo.delete(0,sbSdidataInfo.length());
				 Logger.logInfo(this.getClass().getSimpleName(),new StringBuffer("getDataSetQuery loop=").append(i).append(" and cmpt_start=").append(cmpt_start).append(" and end_loop= ").append((i*MaxParameterInRequest)).toString());
				 for(int j=cmpt_start;j<(i*MaxParameterInRequest);j++){
					 if(j==cmpt_start){
						 sbSdidataInfo.append("(");
					 }
					 sbSdidataInfo.append( "( ");

					 sbSdidataInfo.append( " sdidata.paramlistid='").append(dsParameter.getValue(j,"paramlistid","")).append("' AND ");
					 sbSdidataInfo.append( " sdidata.paramlistversionid='").append(dsParameter.getValue(j,"paramlistversionid","")).append("' AND ");
					 sbSdidataInfo.append( " sdidata.variantid='").append(dsParameter.getValue(j,"variantid","")).append("' AND ");
					 sbSdidataInfo.append( " sdidata.dataset='").append(dsParameter.getValue(j,"dataset","")).append("'");

					 sbSdidataInfo.append(") ");
					 if(j!=(i*MaxParameterInRequest)-1){
						 sbSdidataInfo.append(" OR ");
					 }
					 if(j==(i*MaxParameterInRequest)-1){
						 sbSdidataInfo.append(")");
					 }
				 }
				 sbSQL.delete(0,sbSQL.length());
				 sbSQL.append(" SELECT ");
				 sbSQL.append(sbSelectClause.toString());
				 sbSQL.append(" FROM ");
				 sbSQL.append(sbFromClause.toString());
				 sbSQL.append(" WHERE ");
				 if(sbWhereClause.length()!=0){
					 sbSQL.append(sbWhereClause.toString());
					 sbSQL.append(" AND ");
				 }
				 sbSQL.append(sbSdidataInfo.toString());
				 dsReturnTmp=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
                 Logger.logDebug(this.getClass().getSimpleName(), "dsReturnTmp :"+dsReturnTmp.getRowCount());
                 Logger.logDebug(this.getClass().getSimpleName(), dsReturnTmp);
				 for(int k=0;k<dsReturnTmp.getRowCount();k++){
					 dsReturn.copyRow(dsReturnTmp,k,1);
				 }
			 }
			 if(nbCombination>(tmp*MaxParameterInRequest)){
				 dsReturnTmp=new DataSet();
				 int cmpt_start=tmp*MaxParameterInRequest;
				 sbSdidataInfo.delete(0,sbSdidataInfo.length());
				 for(int j=cmpt_start;j<nbCombination;j++){
					 if(j==cmpt_start){
						 sbSdidataInfo.append("(");
					 }
					 sbSdidataInfo.append( "( ");
					 sbSdidataInfo.append( " sdidata.paramlistid='").append(dsParameter.getValue(j,"paramlistid","")).append("' AND ");
					 sbSdidataInfo.append( " sdidata.paramlistversionid='").append(dsParameter.getValue(j,"paramlistversionid","")).append("' AND ");
					 sbSdidataInfo.append( " sdidata.variantid='").append(dsParameter.getValue(j,"variantid","")).append("' AND ");
					 sbSdidataInfo.append( " sdidata.dataset='").append(dsParameter.getValue(j,"dataset","")).append("'");
					 sbSdidataInfo.append( ") ");
					 if(j!=nbCombination-1){
						 sbSdidataInfo.append(" OR ");
					 }
					 if(j==nbCombination-1){
						 sbSdidataInfo.append(")");
					 }
				 }
				 sbSQL.delete(0,sbSQL.length());
				 sbSQL.append(" SELECT ");
				 sbSQL.append(sbSelectClause.toString());
				 sbSQL.append(" FROM ");
				 sbSQL.append(sbFromClause.toString());
				 sbSQL.append(" WHERE ");
				 if(sbWhereClause.length()!=0){
					 sbSQL.append(sbWhereClause.toString());
					 sbSQL.append(" AND ");
				 }
				 sbSQL.append(sbSdidataInfo.toString());
				 dsReturnTmp=super.getQueryProcessor().getSqlDataSet(sbSQL.toString());
                 Logger.logDebug(this.getClass().getSimpleName(), "dsReturnTmp:"+dsReturnTmp.getRowCount());
                 Logger.logDebug(this.getClass().getSimpleName(), dsReturnTmp);
				 for(int k=0;k<dsReturnTmp.getRowCount();k++){
					 dsReturn.copyRow(dsReturnTmp,k,1);
				 }
			 }
             Logger.logDebug(this.getClass().getSimpleName(), "dsReturn :"+dsReturn.getRowCount());
             Logger.logDebug(this.getClass().getSimpleName(), dsReturn);
		 }
		 Logger.logInfo(this.getClass().getSimpleName(),"Method getDataSetQuery END ");
		 return dsReturn;

	 }

}
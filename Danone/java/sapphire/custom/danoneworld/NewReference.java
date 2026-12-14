package sapphire.custom.danoneworld;

import java.sql.Timestamp;
import java.util.HashMap;

import com.labvantage.sapphire.PropertyList;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;

/**
 *
 * @author Aur�lien Barjou
 * Cette action permet la cr�ation d'une souche � partir d'une autre (bouton new reference)
 *
 */
public class NewReference extends BaseAction {
	public int processAction(String actionid, String actionversionid, HashMap properties) {
		ActionProcessor ap=getActionProcessor();
		QueryProcessor qp=getQueryProcessor();
		String childStrain=(String)properties.get("childstrain");

		//on r�cup�re certaines infos de la souche-m�re
		/*DataSet parentData=qp.getSqlDataSet(
				"select p.notes, p.antdate, p.coldate, p.lastculturedate, p.intellectproperty, p.risklevelreason, p.origintype, p.manufacturer, " +
				"p.gpindustriel, p.productname, p.region, p.town, p.village, p.collector, p.collectioname, p.refcollection, p.isolmedium, p.temperature, " +
				"p.atmosphere, p.mediumtype, p.incubtime, p.origincountry, p.u_strainid, p.straintype, p.iprisklevelid, "+
				"p.culturemedium, p.refcolannexe, p.research_center, p.nitro_storage, c.parentstrain " +
				", p.benchmark, p.benchmark_company, p.benchmark_ref "+ 
				"from u_strain c, u_strain p " +
				"where c.u_strainid='"+childStrain+"' " +
		"and p.u_strainid=c.parentstrain");*/

		//To solve the mantis 27371 the sql is modified.
		DataSet parentData=qp.getSqlDataSet(
				"select p.notes, p.antdate, p.coldate, p.lastculturedate, p.intellectproperty, p.risklevelreason, p.origintype, p.manufacturer, " +
						"p.gpindustriel, p.region, p.town, p.village, p.collector, p.collectioname, p.refcollection, p.isolmedium, p.temperature, " +
						"p.atmosphere, p.mediumtype, p.incubtime, p.origincountry, p.u_strainid, p.straintype, p.iprisklevelid, "+
						"p.culturemedium, p.refcolannexe, p.research_center, p.nitro_storage, c.parentstrain " +
						", p.benchmark, p.benchmark_company, p.benchmark_ref "+
						"from u_strain c, u_strain p " +
						"where c.u_strainid='"+childStrain+"' " +
						"and p.u_strainid=c.parentstrain");
		Logger.logDebug("*******************************CUST_INFO : parentData : "+parentData);


		Timestamp antDate=parentData.getTimestamp(0,"antdate");
		Timestamp colDate=parentData.getTimestamp(0,"coldate");
		Timestamp lastCultureDate=parentData.getTimestamp(0,"lastculturedate");
		String parentStrain=parentData.getString(0,"u_strainid","");
		String notes = parentData.getString(0,"notes","");
		String intProp = parentData.getString(0,"intellectproperty","");
		String riskReason = parentData.getString(0,"risklevelreason","");
		String origin = parentData.getString(0,"origintype","");
		String manufacturer = parentData.getString(0,"manufacturer","");
		String gpInd = parentData.getString(0,"gpindustriel","");
		String prodName = parentData.getString(0,"productName","");
		String region = parentData.getString(0,"region","");
		String town = parentData.getString(0,"town","");
		String village = parentData.getString(0,"village","");
		String collector = parentData.getString(0,"collector","");
		String colName = parentData.getString(0,"collectioname","");
		String refCol = parentData.getString(0,"refcollection","");
		String isolMed = parentData.getString(0,"isolmedium","");
		String atm = parentData.getString(0,"atmosphere","");
		String medType = parentData.getString(0,"mediumtype","");
		String country = parentData.getString(0,"origincountry","");
		String strainType=parentData.getString(0, "straintype", "");
		String ipRiskLevelId=parentData.getString(0, "iprisklevelid", "");
		String cultureMedium=parentData.getString(0, "culturemedium", "");
		String refColAnnexe=parentData.getString(0, "refColAnnexe", "");
		String researchCenter=parentData.getString(0, "research_center", "");
		String nitroStorage=parentData.getString(0, "nitro_storage", "");
		String parentalStrain=parentData.getString(0, "parentstrain", "");
		String benchmark=parentData.getString(0, "benchmark", "");
		String benchmark_company=parentData.getString(0, "benchmark_company", "");
		String benchmark_ref=parentData.getString(0, "benchmark_ref", "");
		int temperature = parentData.getInt(0,"temperature",Integer.MIN_VALUE);
		int incubTime = parentData.getInt(0,"incubtime",-1);


		Logger.logInfo("*******************************CUST_INFO : parentalStrain"+parentalStrain);

		// r�cup�ration d'autres infos venant de la souche-mere: filiation.
		DataSet FiliationSoucheMere=qp.getSqlDataSet(
				"select u_filiationid " +
				"from u_strain , u_filiation " +
				"where u_strainid='"+parentalStrain+"' " +
		"and u_filiation.childstrainid =u_strain.u_strainid ");
		Logger.logDebug("*******************************CUST_INFO : FiliationSoucheMere : "+FiliationSoucheMere);

		for(int i=0;i<FiliationSoucheMere.getRowCount();i++){

			String u_filiationid=FiliationSoucheMere.getString(i, "u_filiationid", "");
			Logger.logInfo("*******************************CUST_INFO : filiationid : "+u_filiationid);

			//Changement du lien pour la filiation.
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("update","EditSDI","1");
				ab.setActionProperty("update","sdcid","Filiation");
				ab.setActionProperty("update","keyid1",u_filiationid);
				ab.setActionProperty("update","childstrainid",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}

		// r�cup�ration d'autres infos venant de la souche-mere: Characterization (CaracSouche).
		DataSet CaracSoucheMere=qp.getSqlDataSet(
				"select u_caracsoucheid " +
				"from u_strain , u_caracsouche " +
				"where u_strainid='"+parentalStrain+"' " +
		"and u_caracsouche.strainid =u_strain.u_strainid ");
		Logger.logDebug("*******************************CUST_INFO : CaracSoucheMere : "+CaracSoucheMere);

		for(int i=0;i<CaracSoucheMere.getRowCount();i++){

			String u_caracsoucheid=CaracSoucheMere.getString(i, "u_caracsoucheid", "");
			Logger.logInfo("*******************************CUST_INFO : caracsoucheid : "+u_caracsoucheid);

			//Changement du lien pour la Characterization.
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("update","EditSDI","1");
				ab.setActionProperty("update","sdcid","CaracSouche");
				ab.setActionProperty("update","keyid1",u_caracsoucheid);
				ab.setActionProperty("update","strainid",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}

//		 r�cup�ration d'autres infos venant de la souche-mere: Morphology.
		DataSet MorphologySoucheMere=qp.getSqlDataSet(
				"select u_morphologyid " +
				"from u_strain , u_morphology " +
				"where u_strainid='"+parentalStrain+"' " +
		"and u_morphology.strainid =u_strain.u_strainid ");
		Logger.logDebug("*******************************CUST_INFO : MorphologySoucheMere : "+MorphologySoucheMere);

		for(int i=0;i<MorphologySoucheMere.getRowCount();i++){

			String u_morphologyid=MorphologySoucheMere.getString(i, "u_morphologyid", "");
			Logger.logInfo("*******************************CUST_INFO : u_morphologyid : "+u_morphologyid);

			//Changement du lien pour la Morphology.
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("update","EditSDI","1");
				ab.setActionProperty("update","sdcid","Morphology");
				ab.setActionProperty("update","keyid1",u_morphologyid);
				ab.setActionProperty("update","strainid",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}

/*
//		 r�cup�ration d'autres infos venant de la souche-mere: Support.
		DataSet SupportSoucheMere=qp.getSqlDataSet(
				"select u_supportid " +
				"from u_strain , u_support " +
				"where u_strainid='"+parentalStrain+"' " +
		"and u_support.sourcekeyid1 =u_strain.u_strainid ");
		SupportSoucheMere.showData();

		for(int i=0;i<SupportSoucheMere.getRowCount();i++){

			String u_supportid=SupportSoucheMere.getString(i, "u_supportid", "");
			Logger.logInfo("*******************************CUST_INFO : u_supportid : "+u_supportid);

			//Changement du lien pour la Support.
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("update","EditSDI","1");
				ab.setActionProperty("update","sdcid","Support");
				ab.setActionProperty("update","keyid1",u_supportid);
				ab.setActionProperty("update","sourcekeyid1",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}*/

//		 r�cup�ration d'autres infos venant de la souche-mere: StarterCompo.
		DataSet StarterCompoSoucheMere=qp.getSqlDataSet(
				"select u_startercompoid " +
				"from u_strain , u_startercompo " +
				"where u_strainid='"+parentalStrain+"' " +
		"and u_startercompo.strainid =u_strain.u_strainid ");
		Logger.logDebug("*******************************CUST_INFO : StarterCompoSoucheMere : "+StarterCompoSoucheMere);

		for(int i=0;i<StarterCompoSoucheMere.getRowCount();i++){

			String u_startercompoid=StarterCompoSoucheMere.getString(i, "u_startercompoid", "");
			Logger.logInfo("*******************************CUST_INFO : u_startercompoid : "+u_startercompoid);

			//Changement du lien pour la StarterCompo.
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("update","EditSDI","1");
				ab.setActionProperty("update","sdcid","StarterCompo");
				ab.setActionProperty("update","keyid1",u_startercompoid);
				ab.setActionProperty("update","strainid",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}

//		 r�cup�ration d'autres infos venant de la souche-mere: StrainPhage.
		DataSet StrainPhageSoucheMere=qp.getSqlDataSet(
				"select u_strainphageid " +
				"from u_strain , u_strainphage " +
				"where u_strainid='"+parentalStrain+"' " +
		"and u_strainphage.strainid =u_strain.u_strainid ");
		Logger.logDebug("*******************************CUST_INFO : StrainPhageSoucheMere : "+StrainPhageSoucheMere);

		for(int i=0;i<StrainPhageSoucheMere.getRowCount();i++){

			String u_strainphageid=StrainPhageSoucheMere.getString(i, "u_strainphageid", "");
			Logger.logInfo("*******************************CUST_INFO : u_strainphageid : "+u_strainphageid);

			//Changement du lien pour la StrainPhage.
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("update","EditSDI","1");
				ab.setActionProperty("update","sdcid","StrainPhage");
				ab.setActionProperty("update","keyid1",u_strainphageid);
				ab.setActionProperty("update","strainid",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}

//		 r�cup�ration d'autres infos venant de la souche-mere: StrainMix.
		DataSet StrainMixSoucheMere=qp.getSqlDataSet(
				"select u_strainmixid " +
				"from u_strain , u_strainmix " +
				"where u_strainid='"+parentalStrain+"' " +
		"and u_strainmix.strainid =u_strain.u_strainid ");
		Logger.logDebug("*******************************CUST_INFO : StrainMixSoucheMere : "+StrainMixSoucheMere);

		for(int i=0;i<StrainMixSoucheMere.getRowCount();i++){

			String u_strainmixid=StrainMixSoucheMere.getString(i, "u_strainmixid", "");
			Logger.logInfo("*******************************CUST_INFO : u_strainmixid : "+u_strainmixid);

			//Changement du lien pour la StrainMix.
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("update","EditSDI","1");
				ab.setActionProperty("update","sdcid","StrainMix");
				ab.setActionProperty("update","keyid1",u_strainmixid);
				ab.setActionProperty("update","strainid",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}

//		 r�cup�ration d'autres infos venant de la souche-mere: GMO.
		DataSet GMOSoucheMere=qp.getSqlDataSet(
				"select u_gmoid " +
				"from u_strain , u_gmo " +
				"where u_strainid='"+parentalStrain+"' " +
		"and u_gmo.strainid =u_strain.u_strainid ");
		Logger.logDebug("*******************************CUST_INFO : GMOSoucheMere : "+GMOSoucheMere);

		for(int i=0;i<GMOSoucheMere.getRowCount();i++){

			String u_gmoid=GMOSoucheMere.getString(i, "u_gmoid", "");
			Logger.logInfo("*******************************CUST_INFO : u_gmoid : "+u_gmoid);

			//Changement du lien pour la GMO.
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("update","EditSDI","1");
				ab.setActionProperty("update","sdcid","GMO");
				ab.setActionProperty("update","keyid1",u_gmoid);
				ab.setActionProperty("update","strainid",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}

//		 r�cup�ration d'autres infos venant de la souche-mere: DNA.
		DataSet DNASoucheMere=qp.getSqlDataSet(
				"select s_dnaid " +
				"from u_strain , s_dna " +
				"where u_strain.u_strainid='"+parentalStrain+"' " +
		"and s_dna.u_strainid =u_strain.u_strainid ");
		Logger.logDebug("*******************************CUST_INFO : DNASoucheMere : "+DNASoucheMere);

		for(int i=0;i<DNASoucheMere.getRowCount();i++){

			String s_dnaid=DNASoucheMere.getString(i, "s_dnaid", "");
			Logger.logInfo("*******************************CUST_INFO : s_dnaid : "+s_dnaid);

			//Changement du lien pour la DNA.
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("update","EditSDI","1");
				ab.setActionProperty("update","sdcid","DNA");
				ab.setActionProperty("update","keyid1",s_dnaid);
				ab.setActionProperty("update","u_strainid",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}

		//r�cup�ration d'autres infos venant de la souche-mere: patent.
		DataSet patentSoucheMere=qp.getSqlDataSet(
				"select u_patentid " +
				"from u_patentu_strain " +
				"where u_strainid='"+parentalStrain+"' ");
		Logger.logDebug("*******************************CUST_INFO : patentSoucheMere : "+patentSoucheMere);

		for(int i=0;i<patentSoucheMere.getRowCount();i++){

			String u_patentid=patentSoucheMere.getString(i, "u_patentid", "");
			Logger.logInfo("*******************************CUST_INFO : u_patentid : "+u_patentid);

			//Changement du lien pour la Phage.
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("update","AddSDIDetail","1");
				ab.setActionProperty("update","sdcid","Patent");
				ab.setActionProperty("update","keyid1",u_patentid);
				ab.setActionProperty("update","linkid","StrainPatent");
				ab.setActionProperty("update","u_strainid",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}


		//r�cup�ration d'autres infos venant de la souche-mere: Attachments.
		Logger.logInfo("*******************************CUST_INFO : Attachment");
		String new_by=connectionInfo.getSysuserId();

		Logger.logInfo("***** childStrain: "+ childStrain);
		Logger.logInfo("***** new_by: "+ new_by);

		StringBuffer sqlInsert=new StringBuffer();
		sqlInsert.append("insert into sdiattachment ");
		sqlInsert.append("(SDCID, KEYID1, KEYID2, KEYID3, ATTACHMENTNUM, ATTACHMENTDESC, FILENAME, OLECLASS, ATTACHMENT, TYPEFLAG, CREATEDT, CREATEBY, CREATETOOL, MODDT, MODBY, MODTOOL)\n");
		sqlInsert.append("select SDCID, '"+childStrain+"', KEYID2, KEYID3, ATTACHMENTNUM, ATTACHMENTDESC, FILENAME, OLECLASS, ATTACHMENT, TYPEFLAG, GETDATE(), '"+new_by+"', CREATETOOL, GETDATE(), '"+new_by+"', MODTOOL\n");
		sqlInsert.append("from SDIATTACHMENT where keyid1 ='"+parentalStrain+"' and sdcid='Strain'");

		try {
			Logger.logDebug("***** sqlInsert.toString(): "+ sqlInsert.toString());
			database.executeSQL(sqlInsert.toString());
			Logger.logDebug("***** executeSQL excnd: ");
		} catch (SapphireException e1) {
			properties.put("message","An error occured while creating the new reference");
			return FAILURE;
		}

		//on compl�te la nouvelle souche avec ces infos
		try{
			ActionBlock ab=new ActionBlock();
			ab.setAction("copy","EditSDI","1");
			ab.setActionProperty("copy","sdcid","Strain");
			ab.setActionProperty("copy","keyid1",childStrain);
			if(antDate!=null){
				String ant=antDate.toString();
				ab.setActionProperty("copy","antdate",ant);
			}
			if(colDate!=null){
				String col=colDate.toString();
				ab.setActionProperty("copy","coldate",col);
			}
			if(lastCultureDate!=null){
				String lc=lastCultureDate.toString();
				ab.setActionProperty("copy","lastculturedate",lc);
			}
			if(temperature>Integer.MIN_VALUE){
				String temp=""+temperature;
				ab.setActionProperty("copy","temperature",temp);
			}
			if(incubTime!=-1){
				String incub=""+incubTime;
				ab.setActionProperty("copy","incubtime",incub);
			}
			ab.setActionProperty("copy","notes",notes);
			ab.setActionProperty("copy","intellectproperty",intProp);
			ab.setActionProperty("copy","risklevelreason",riskReason);
			ab.setActionProperty("copy","origintype",origin);
			ab.setActionProperty("copy","manufacturer",manufacturer);
			ab.setActionProperty("copy","gpindustriel",gpInd);
			ab.setActionProperty("copy","productname",prodName);
			ab.setActionProperty("copy","region",region);
			ab.setActionProperty("copy","town",town);
			ab.setActionProperty("copy","village",village);
			ab.setActionProperty("copy","collector",collector);
			ab.setActionProperty("copy","collectioname",colName);
			ab.setActionProperty("copy","refcollection",refCol);
			ab.setActionProperty("copy","isolmedium",isolMed);
			ab.setActionProperty("copy","atmosphere",atm);
			ab.setActionProperty("copy","mediumtype",medType);
			ab.setActionProperty("copy","origincountry",country);
			ab.setActionProperty("copy", "straintype", strainType);
			ab.setActionProperty("copy", "iprisklevelid", ipRiskLevelId);
			ab.setActionProperty("copy", "culturemedium", cultureMedium);
			ab.setActionProperty("copy", "refcolannexe", refColAnnexe);
			ab.setActionProperty("copy", "research_center", researchCenter);
			ab.setActionProperty("copy", "nitro_storage", nitroStorage);
			//ab.setActionProperty("copy", "parentstrain", parentalStrain);
			ab.setActionProperty("copy", "benchmark", benchmark);
			ab.setActionProperty("copy", "benchmark_company", benchmark_company);
			ab.setActionProperty("copy", "benchmark_ref", benchmark_ref);
			ap.processActionBlock(ab);
		}
		catch(ActionException e){
			properties.put("message","An error occured while creating the new reference");
			return FAILURE;
		}

		//la souche-m�re passe au statut inactive (souche-fille au statut active).
		try{
			ActionBlock ab=new ActionBlock();
			ab.setAction("update","EditSDI","1");
			ab.setActionProperty("update","sdcid","Strain");
			ab.setActionProperty("update","keyid1",parentStrain);
			ab.setActionProperty("update","strainstatus","Inactive");
			ap.processActionBlock(ab);
		}
		catch(ActionException e){
			properties.put("message","An error occured while creating the new reference");
			return FAILURE;
		}

		//on cr�e une entr�e dans la table filiation pour la souche-fille et la souche-m�re
		try{
			ActionBlock ab=new ActionBlock();
			ab.setAction("filiation","AddSDI","1");
			ab.setActionProperty("filiation","sdcid","Filiation");
			ab.setActionProperty("filiation","filiationtype","Strain");
			ab.setActionProperty("filiation","parentstrainid",parentStrain);
			ab.setActionProperty("filiation","childstrainid",childStrain);
			ap.processActionBlock(ab);
		}
		catch(ActionException e){
			properties.put("message","An error occured while creating the new reference");
			return FAILURE;
		}

		//ainsi que pour toutes les souches dont descend la souche-m�re
		DataSet ancestors=qp.getSqlDataSet(
				"select parentstrainid " +
				"from u_filiation " +
				"where filiationtype='Strain' " +
				"and childstrainid='"+parentStrain+"'");
		for(int i=0;i<ancestors.getRowCount();i++){
			String ancestor=ancestors.getString(i,"parentstrainid");
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("filiation"+i,"AddSDI","1");
				ab.setActionProperty("filiation"+i,"sdcid","Filiation");
				ab.setActionProperty("filiation"+i,"filiationtype","Strain");
				ab.setActionProperty("filiation"+i,"parentstrainid",ancestor);
				ab.setActionProperty("filiation"+i,"childstrainid",childStrain);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
		}
		
		/*L ensemble des echantillons et des demandes lies a la souche d origine 
		 * doivent etre delies de la souche d origine et lies � la nouvelle souche
		 */
		StringBuffer sqlRequest=new StringBuffer();
		sqlRequest.append("select u_requestsubjetid from u_requestsubjet where strainid='" + parentStrain+ "'");
	    DataSet requestStrain= qp.getSqlDataSet(sqlRequest.toString());
	    Logger.logDebug("*******************************CUST_INFO : Dataset requestStrain :" + requestStrain);
        if (requestStrain.getRowCount()>0) { //si il y a des requests lies a la strain pour laquelle on definit une nouvelle reference
        	try{
	        	Logger.logDebug("Strain RULES","---------------------START Edit RequestSubject------------------");
				String ActionName="EditRequestSubject";
		        ActionBlock addTracktiem=new ActionBlock();
		        addTracktiem.setAction(ActionName, "EditSDI", "1");
		        addTracktiem.setActionProperty(ActionName,"sdcid","RequestSubjet");
		        addTracktiem.setActionProperty(ActionName,"keyid1",requestStrain.getColumnValues("u_requestsubjetid", ";"));
		        addTracktiem.setActionProperty(ActionName,"strainid",childStrain);
		        
		        ap.processActionBlock(addTracktiem);		        
		        Logger.logDebug("Strain RULES","---------------------END Edit RequestSubject------------------"); 
        	}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
        }
        sqlRequest=new StringBuffer("select s_sampleid from s_sample where u_strainid='" + parentStrain+ "'");
        DataSet sampleStrain = qp.getSqlDataSet(sqlRequest.toString());
        Logger.logDebug("*******************************CUST_INFO : Dataset sampleStrain :" + sampleStrain);

        if (sampleStrain.getRowCount()>0) { //si il y a des requests lies a la strain pour laquelle on definit une nouvelle reference
        	try{
	        	Logger.logDebug("Strain RULES","---------------------START Edit Sample------------------");
				String ActionName="EditSample";
		        ActionBlock addTracktiem=new ActionBlock();
		        addTracktiem.setAction(ActionName, "EditSDI", "1");
		        addTracktiem.setActionProperty(ActionName,"sdcid","Sample");
		        addTracktiem.setActionProperty(ActionName,"keyid1",sampleStrain.getColumnValues("s_sampleid", ";"));
		        addTracktiem.setActionProperty(ActionName,"u_strainid",childStrain);
		        
		        ap.processActionBlock(addTracktiem);	        
		        Logger.logDebug("Strain RULES","---------------------END Edit Sample------------------");
        	}
			catch(ActionException e){
				properties.put("message","An error occured while creating the new reference");
				return FAILURE;
			}
       }
        
		return SUCCESS;
	}
}
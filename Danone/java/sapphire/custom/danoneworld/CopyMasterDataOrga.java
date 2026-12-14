package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class CopyMasterDataOrga extends BaseAction {
	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("******CUST INFO : Action CopyMasterDataOrga  starts...");

		 String sParamelistId = (String)props.get("sParamelistId");
		 String sParameVersionId = (String)props.get("sParameVersionId");
	     String sVariantId = (String)props.get("sVariantId");


	     Logger.logInfo("***** sParamelistId = " + sParamelistId);
	     Logger.logInfo("***** sParameVersionId = " + sParameVersionId);
		 Logger.logInfo("***** sVariantId = " + sVariantId);



		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		StringBuilder sbSQL=new StringBuilder("SELECT paramlistid,variantid,modifiableflag,versionstatus,tracelogid,paramlistversionid,securitydepartment ")
 		.append("FROM   paramlist ")
 		.append("WHERE   paramlistid = '")
 		.append(sParamelistId)
 		.append("' and variantid='")
 		.append(sVariantId)
 		.append("' and paramlistversionid='")
 		.append(sParameVersionId)
 		.append("' and versionstatus='")
 		.append("A")
 		.append("' and securitydepartment='")
 		.append("B-CN-2200")
 		.append("'");


		 Logger.logInfo("***** sbSQL = " + sbSQL);


		DataSet dsParamList = qp.getSqlDataSet(sbSQL.toString());


	/*	DataSet dsDepartment = qp.getSqlDataSet(
		 		new StringBuilder("SELECT   departmentid ")
		 		.append("FROM   department ")
		 		.append("WHERE    departmentid = '")
		 		.append("' ").toString()); */



		String sParamlistid =dsParamList.getValue(0,"paramlistid" );
		String sVersionstatus = dsParamList.getValue(0,"versionstatus");
		String sParamlistversion = dsParamList.getValue(0,"paramlistversionid");
		String sSecuritydepartment = dsParamList.getValue(0,"securitydepartment");
		String sModifiableflag = dsParamList.getValue(0,"modifiableflag");


		//String sDepartementid  = dsParamList.getValue(0,"departementid") ;
		//String[] output = sDepartementid.split("-");
		//String outputpart1 = output[0];
		//String outputpart2=  output[1];
		//String code ="outputpart2"+"outputpart3";


		  //ab.setActionProperty("CopyMasterDataOrga", output[0], "SHANY"+code);



		 Logger.logInfo("***** Paramlistid = " + sParamlistid);
		 Logger.logInfo("***** sVersionstatus = " + sVersionstatus);
		 Logger.logInfo("***** sParamlistversion = " + sParamlistversion);
		 Logger.logInfo("***** sSecuritydepartment = " + sSecuritydepartment);



		 if(dsParamList.getRowCount() != 0)
         {

		 ActionBlock ab = new ActionBlock();

        			String ssParamlistid = sParamlistid+"_Y";

        		    Logger.logInfo("***** AddSDI STARTS**** ");
        			ab.setAction("CopyMasterDataOrga", "AddSDI", "1");
        			ab.setActionProperty("CopyMasterDataOrga", "sdcid", "ParamList");
        			ab.setActionProperty("CopyMasterDataOrga", "keyid1", ssParamlistid);
        			ab.setActionProperty("CopyMasterDataOrga", "keyid2", sParamlistversion);
        			ab.setActionProperty("CopyMasterDataOrga", "keyid3", sVariantId);
        			ab.setActionProperty("CopyMasterDataOrga", "templatekeyid1", sParamlistid);
        		    ab.setActionProperty("CopyMasterDataOrga", "templatekeyid2", sParameVersionId);
        		    ab.setActionProperty("CopyMasterDataOrga", "templatekeyid3", sVariantId);
        		    ab.setActionProperty("CopyMasterDataOrga", "copies", "1");
        		    ab.setActionProperty("CopyMasterDataOrga", "securitydepartment", "B-CN-2300");
        		    ab.setActionProperty("CopyMasterDataOrga", "modifiableflag",sModifiableflag);




         	         ap.processActionBlock(ab);




         }

	}
}

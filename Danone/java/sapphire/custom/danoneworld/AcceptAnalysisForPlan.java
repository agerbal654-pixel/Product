package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class AcceptAnalysisForPlan extends BaseAction{

	QueryProcessor qp = null;
	ActionProcessor ap = null;

	public void processAction(PropertyList props) throws SapphireException{

		try{

			Logger.logInfo("***** CUST_SPLIMS: Action AcceptAnalysisForPlan start...");

			//INPUT PROPERTIES
			String sPlanId = props.getProperty("planid", "");

			String[] alParamListId = props.getProperty("keyid1", "").split(";");
			String[] alVersionId = props.getProperty("keyid2", "").split(";");
			String[] alVariantId = props.getProperty("keyid3", "").split(";");

			if( alParamListId.length != alVersionId.length || alParamListId.length != alVariantId.length || alParamListId.length == 0	|| sPlanId.equals("") )
				throw new SapphireException("System Action Failure");

			//OPEN CONNECTION
			qp = this.getQueryProcessor();
			ap = this.getActionProcessor();

			DataSet dsPlanItems = createPlanItemDS("PlanItem", sPlanId, alParamListId, alVersionId, alVariantId);

			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT max(usersequence) as usersequence FROM u_planitem where planid = ? ");
			Logger.logInfo("++++++++++++++++++++++++");
			DataSet dsUserSequence = qp.getPreparedSqlDataSet(sbSQL.toString(), new Object[]{sPlanId});
			dsUserSequence.showData();
			int iNoLines = dsUserSequence.getInt(0, "usersequence", -1);
			Logger.logInfo("++++++++++++++++++++++++" + iNoLines);
			ActionBlock ab = new ActionBlock();
			for(int i=0; i<dsPlanItems.getRowCount(); i++){
				iNoLines = iNoLines+1;
				String sbAn = new StringBuilder("addPlanAnalysis").append(i).toString();
				ab.setAction(sbAn, "AddSDI", "1");
				ab.setActionProperty(sbAn, "sdcid", "PlanItem");
				ab.setActionProperty(sbAn, "paramlistid", dsPlanItems.getString(i, "paramlistid", ""));
				ab.setActionProperty(sbAn, "variantid", dsPlanItems.getString(i, "variantid", ""));
				ab.setActionProperty(sbAn, "planid", dsPlanItems.getString(i, "planid", ""));
				ab.setActionProperty(sbAn, "organization", dsPlanItems.getString(i, "organization", ""));
				ab.setActionProperty(sbAn, "laboratoryid", dsPlanItems.getString(i, "laboratoryid", ""));
				ab.setActionProperty(sbAn, "many_samples_flag", "N");
				ab.setActionProperty(sbAn, "usersequence", ""+iNoLines);
				//add in comment by FR (06/02/2011) for Ticket FR1821: default value "Y" is not specificated in SFD
				//ab.setActionProperty(sbAn, "relevant_conformity", "Y"); // Add by Marc Couture 19/01/2012
			}
			ap.processActionBlock(ab);

		}
		catch(SapphireException e){
			Logger.logError(new StringBuilder("***** SPLIMS : Sapphire Exception = ").append(e.getMessage()).toString());
			throw new SapphireException(e.getMessage());
		}
		catch(Exception e){
			throw new SapphireException(e.getMessage());
		}

	}

	protected DataSet createPlanItemDS(String sdcid, String sPlanId, String[] alParamListId, String[] alVersionId, String[] alVariantId) throws Exception{

		Logger.logInfo("***** CUST_SPLIMS: Function createPlanItemDS start...");

		DataSet dsPlanItems = new DataSet();
		dsPlanItems.addColumn("sdcid", DataSet.STRING);
		dsPlanItems.addColumn("paramlistid", DataSet.STRING);
		dsPlanItems.addColumn("variantid", DataSet.STRING);
		dsPlanItems.addColumn("planid", DataSet.STRING);
		dsPlanItems.addColumn("organization", DataSet.STRING);
		dsPlanItems.addColumn("laboratoryid", DataSet.STRING);

		for(int i=0; i<alParamListId.length; i++){
			dsPlanItems.addRow();
			dsPlanItems.setString(i, "sdcid", sdcid);
			dsPlanItems.setString(i, "paramlistid", alParamListId[i]);
			dsPlanItems.setString(i, "variantid", alVariantId[i]);
			dsPlanItems.setString(i, "planid", sPlanId);
			DataSet dsDepartment = qp.getSqlDataSet(
					new StringBuilder("SELECT securitydepartment AS securitydepartment ")
					.append("FROM paramlist ")
					.append("WHERE paramlistid = '").append(alParamListId[i]).append("' ")
					.append("AND paramlistversionid = '").append(alVersionId[i]).append("' ")
					.append("AND variantid = '").append(alVariantId[i]).append("' ").toString());
			Logger.logInfo("***** CUST_INFO : dsDepartment");
			dsDepartment.showData();
			dsPlanItems.setString(i, "organization", dsDepartment.getString(0, "securitydepartment", ""));

			//Get the site of the current user.
			DataSet dsUserSite = qp.getSqlDataSet(
					new StringBuilder("WITH deptlist(departmentid,u_parent_department,u_level) AS  ")
					.append(" (SELECT departmentid,u_parent_department,u_level ")
                    .append(" FROM department ")
					.append(" WHERE departmentid =  '").append(connectionInfo.getDefaultDepartment()).append("' ")
					.append(" UNION ALL ")
					.append(" SELECT dept.departmentid,dept.u_parent_department,dept.u_level ")
					.append(" FROM department as dept,deptlist ")
					.append(" WHERE dept.departmentid = deptlist.u_parent_department) ")
					.append(" SELECT * FROM deptlist ").toString());
			Logger.logInfo("***** CUST_INFO : dsUserSite");
			dsUserSite.showData();


			int iNoLine = dsUserSite.findRow("u_level=Site");
			if( iNoLine > -1 ){//If the current user belong to a site (or a site's child)
				DataSet dsDefaultLab = qp.getSqlDataSet(
						new StringBuilder("SELECT   cbd.departmentid ")
						.append("FROM   u_cbudept cbd ")
						.append(" WHERE   cbd.u_sdcid = 'ParamList' ")
						.append("     AND cbd.u_keyid1 = '").append(alParamListId[i]).append("' ")
						.append("     AND cbd.u_keyid3 = '").append(alVariantId[i]).append("' ")
						.append("     AND cbd.cbu = '").append(dsUserSite.getString(iNoLine, "department", "")).append("' ")
						.append("AND cbd.u_keyid2=(SELECT MAX(p2.paramlistversionid) FROM paramlist p2 WHERE ")
							.append("p2.versionstatus='A' ")
							.append("AND p2.paramlistid=cbd.u_keyid1 ")
							.append("AND p2.variantid=cbd.u_keyid3) ").toString());//Column CBU = Site
				Logger.logInfo("***** CUST_INFO : dsDefaultLab");
				dsDefaultLab.showData();

				//Set the deflaut laboratory (u_cbudept) of the Site (organization with Site level) to which the current user belong to.
				dsPlanItems.setString(i, "laboratoryid", dsDefaultLab.getString(0, "departmentid", ""));
			}
			else
				dsPlanItems.setString(i, "laboratoryid", "");
		}

		Logger.logInfo("***** CUST_SPLIMS: dsPlanItems");
		dsPlanItems.showData();

		return dsPlanItems;

	}

}
package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class Plan extends BaseSDCRules{

	public boolean requiresBeforeEditImage(){
		return true;
	}

	//PRE ADD BUSINESS RULE
	//Update Approved By and Approved Date

	public void preAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		Logger.logInfo("***** CUST_INFO: Business Rule preAdd on Plan start...");

		DataSet dsPrimary = sdidata.getDataset("primary");
		Logger.logInfo("***** CUST_INFO : dsPrimary");
		dsPrimary.showData();

		for(int i=0;i<dsPrimary.getRowCount();i++){

			if( dsPrimary.getString(i, "planstatus", "").equals("Approved") ){
				if(i==0 && !dsPrimary.isValidColumn("approveddt"))dsPrimary.addColumn("approveddt", DataSet.DATE);
				dsPrimary.setValue(i, "approveddt", "N");
				dsPrimary.setString(i, "approvedby", connectionInfo.getSysuserId());
			}

		}

	}

	//PRE EDIT BUSINESS RULE
	//Update Approved By and Approved Date

	public void preEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{
		Logger.logInfo("***** CUST_INFO: Business Rule preEdit on Plan start...");

		DataSet dsPrimary = sdidata.getDataset("primary");
		Logger.logInfo("***** CUST_INFO : dsPrimary");
		dsPrimary.showData();


		for(int i=0;i<dsPrimary.getRowCount();i++){

			String sOldStatus = getOldPrimaryValue(dsPrimary, i, "planstatus");
			String sNewStatus = dsPrimary.getString(i, "planstatus", "");

			if( !sOldStatus.equals(sNewStatus) && sNewStatus.equals("Approved") ){
				if(sOldStatus.equals("Expired")){
					throwError("Plan_preEdit",TYPE_VALIDATION,"You can not approve an expired control plan.");
				}
				if(i==0 && !dsPrimary.isValidColumn("approveddt"))dsPrimary.addColumn("approveddt", DataSet.DATE);
				dsPrimary.setValue(i, "approveddt", "N");
				dsPrimary.setString(i, "approvedby", connectionInfo.getSysuserId());
			}

		}

	}

	public void postEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{
		checkCPGroup(sdidata.getDataset("primary"));
	}

	public void postAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{
		checkCPGroup(sdidata.getDataset("primary"));
	}

	final void checkCPGroup(DataSet dsPrimary)throws SapphireException{
		for(int i=0;i<dsPrimary.getRowCount();i++){
			String sGroup = dsPrimary.getValue(i, "point_group", "");
			String sControlPoint= dsPrimary.getValue(i, "samplepointid", "");
			if(sGroup.length()!=0 && sControlPoint.length()!=0)
				throwError("Plan_preEdit",TYPE_VALIDATION,"Either Control Point Id or Point Group can be filled. Not both.");
		}

	}

}

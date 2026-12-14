package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;
import sapphire.action.AddSDISpec;
import sapphire.action.RemoveSDISpec;

public class SpecSDC extends BaseSDCRules{

	QueryProcessor qp;

	public void preAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{
		updateVersion(sdidata);
	}

	public void preEdit(SDIData sdidata, PropertyList propertylist) throws SapphireException{
		updateVersion(sdidata);
	}

	private void updateVersion(SDIData sdidata){
		message("Business Rule SpecSDC pre(Add/Edit) START ...");
		qp = this.getQueryProcessor();
		DataSet dsSpec = sdidata.getDataset("primary");
		message("dsSpec");
		dsSpec.showData();

		if(dsSpec.isValidColumn("u_num_version") && dsSpec.isValidColumn("specid") && dsSpec.isValidColumn("securitydepartment")){
			for(int i=0; i<dsSpec.getRowCount(); i++) {
				String currentSpecId = dsSpec.getValue(i, "specid", "");
				String currentDept = dsSpec.getValue(i, "securitydepartment", "");
				String oldSpecId = getOldPrimaryValue(dsSpec, i, "specid");
				String oldDept = getOldPrimaryValue(dsSpec, i, "securitydepartment");
				if(!currentSpecId.equals(oldSpecId) || !currentDept.equals(oldDept)){
					DataSet dsSpecBDD = qp.getSqlDataSet(
							new StringBuilder("select max(u_num_version) nummax ")
							.append("from spec ")
							.append("where specid='").append(currentSpecId).append("' ")
							.append("AND securitydepartment='").append(currentDept).append("' ").toString());
					//Incrementation of the internal version number (Bamboo version) is the field "Department" is changed during edition
					int versionBDD = Integer.parseInt(dsSpecBDD.getValue(0, "nummax", "0"));
					dsSpec.setNumber(i, "u_num_version", ++versionBDD);
				}
			}
		}
		message("Business Rule SpecSDC pre(Add/Edit) END ...");
	}

	private void message(String message){
		logger.info(new StringBuilder("******** CUST_INFO : ").append(message).toString());
	}

	@Override
	public void postEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
		DataSet dsPrimary = sdiData.getDataset("primary");
		DataSet dsBeforeImage = getBeforeEditImage().getDataset("primary");

		if (dsPrimary.isValidColumn("versionstatus") && dsBeforeImage.isValidColumn("versionstatus")) {
			String beforestatus = dsBeforeImage.getString(0, "VERSIONSTATUS");
			String afterstatus = dsPrimary.getString(0, "VERSIONSTATUS");
			String specid = dsPrimary.getString(0, "SPECID");
			String specversionid = dsPrimary.getString(0, "SPECVERSIONID");

			if (!beforestatus.equalsIgnoreCase("A") && afterstatus.equalsIgnoreCase("A")) {
				StringBuilder stringBuilder = new StringBuilder();
				stringBuilder.append("SELECT ");
				stringBuilder.append("  SDISPEC.sdcid, ");
				stringBuilder.append("  SDISPEC.keyid1, ");
				stringBuilder.append("  SDISPEC.keyid2, ");
				stringBuilder.append("  SDISPEC.specid, ");
				stringBuilder.append("  SDISPEC.specversionid ");
				stringBuilder.append("FROM ");
				stringBuilder.append("  SDISPEC ");
				stringBuilder.append("INNER JOIN S_PRODUCT ON ");
				stringBuilder.append("  SDISPEC.KEYID1 = S_PRODUCT.S_PRODUCTID  ");
				stringBuilder.append(" AND SDISPEC.KEYID2 = S_PRODUCT.S_PRODUCTVERSIONID   ");
				stringBuilder.append("WHERE ");
				stringBuilder.append("  SDISPEC.SPECID = '").append(specid).append("' ");
				stringBuilder.append("  AND SDISPEC.SDCID = 'Product'  ");
				stringBuilder.append("  AND S_PRODUCT.PRODUCTSTAGE != 'Inactive'");

				StringBuffer sbSQL = new StringBuffer(stringBuilder.toString());
				DataSet dsToReacreateAndDelete = getQueryProcessor().getSqlDataSet(sbSQL.toString());

				if (dsToReacreateAndDelete.getRowCount() > 0) {
					for (int i = 0; i < dsToReacreateAndDelete.getRowCount(); i++) {

						if (!specversionid.equals(dsToReacreateAndDelete.getString(i, "specversionid"))){
							PropertyList plAddSDISpec = new PropertyList();
							plAddSDISpec.setProperty(AddSDISpec.PROPERTY_SDCID, dsToReacreateAndDelete.getString(i, "sdcid"));
							plAddSDISpec.setProperty(AddSDISpec.PROPERTY_KEYID1, dsToReacreateAndDelete.getString(i, "keyid1"));
							plAddSDISpec.setProperty(AddSDISpec.PROPERTY_KEYID2, dsToReacreateAndDelete.getString(i, "keyid2"));
							plAddSDISpec.setProperty(AddSDISpec.PROPERTY_SPECID, dsToReacreateAndDelete.getString(i, "specid"));
							plAddSDISpec.setProperty(AddSDISpec.PROPERTY_SPECVERSIONID, specversionid);
							this.getActionProcessor().processAction(AddSDISpec.ID, AddSDISpec.VERSIONID, plAddSDISpec);

							PropertyList plToDeleteOldSpecRow = new PropertyList();
							plToDeleteOldSpecRow.setProperty(RemoveSDISpec.PROPERTY_SDCID, dsToReacreateAndDelete.getString(i, "sdcid"));
							plToDeleteOldSpecRow.setProperty(RemoveSDISpec.PROPERTY_KEYID1, dsToReacreateAndDelete.getString(i, "keyid1"));
							plToDeleteOldSpecRow.setProperty(RemoveSDISpec.PROPERTY_KEYID2, dsToReacreateAndDelete.getString(i, "keyid2"));
							plToDeleteOldSpecRow.setProperty(RemoveSDISpec.PROPERTY_SPECID, dsToReacreateAndDelete.getString(i, "specid"));
							plToDeleteOldSpecRow.setProperty(RemoveSDISpec.PROPERTY_SPECVERSIONID, dsToReacreateAndDelete.getString(i, "specversionid"));
							this.getActionProcessor().processAction(RemoveSDISpec.ID, RemoveSDISpec.VERSIONID, plToDeleteOldSpecRow);
						}
					}
				}
			}
		}
	}

	public boolean requiresBeforeEditImage(){
		return true;
	}
}
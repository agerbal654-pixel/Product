package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class UpdateParamListItemFGCoaFlag extends BaseAction {
	 /**
     * <p>Title:  UpdateParamListItemFGCoaFlag</p>
     * <p>Description: SYSTEM ACTION USED TO UPDATE U_FG_COA_FLAG ON PARAMLISTITEM TABLE. </p>
     * <p>This field must be mandatory. Replace null values by the default value: 'Y' </p>
     *
     * @version <BR>Company: SPLIMS
     * 			<BR>$Author: dsoares $
     *          <BR>$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/UpdateParamListItemFGCoaFlag.java,v $
     *          <BR>$version: 1.0 $
     *          <BR>$Date: 2021/07/30 07:14:19 $
     */
	
	public void processAction(PropertyList properties) throws SapphireException {
		Logger.logInfo("UpdateParamListItemFGCoaFlag", "Action UpdateParamListItemFGCoaFlag Start...");
		
		try {
			
			StringBuilder sbQuery = new StringBuilder();
			
			sbQuery.append(" SELECT paramlistid, paramlistversionid, variantid, paramid, paramid, paramtype, u_fg_coa, 'Y' AS newFgCoaFlag ");
			sbQuery.append(" FROM paramlistitem ");
			sbQuery.append(" WHERE u_fg_coa is null ");
			DataSet dsSQL = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		
			updateSampleTypeField(dsSQL);
			
		}catch (Exception e) {
			Logger.logError("UpdateParamListItemFGCoaFlag",new StringBuilder("Exception -> ").append(e.getMessage()).toString());
			throw new SapphireException("UpdateParamListItemFGCoaFlag",e.getMessage());
		}
		
		
		
		Logger.logInfo(this.getClass().getSimpleName(), new StringBuilder().append("Action custom : ").append(" END "));
	}
	
	private void updateSampleTypeField(DataSet dsSQL) throws SapphireException {
		Logger.logInfo("UpdateParamListItemFGCoaFlag", "Method updateSampleTypeField Start...");
		
		int iMaxActionData = 150;
		PropertyList plEditSDIDetail = new PropertyList();

		try {
			if (dsSQL.getRowCount() > 0) {
				int iMax = iMaxActionData;
				int lineTreated = 0;
				while (lineTreated < dsSQL.getRowCount()) {
					int sMaxIndice = lineTreated + iMax;
					sMaxIndice = sMaxIndice > dsSQL.getRowCount() ? dsSQL.getRowCount() : sMaxIndice;

					plEditSDIDetail = new PropertyList();

					plEditSDIDetail.setProperty("sdcid", "ParamList");
					plEditSDIDetail.setProperty("keyid1", dsSQL.getColumnValues("paramlistid", lineTreated, sMaxIndice, ";"));
					plEditSDIDetail.setProperty("keyid2", dsSQL.getColumnValues("paramlistversionid", lineTreated, sMaxIndice, ";"));
					plEditSDIDetail.setProperty("keyid3", dsSQL.getColumnValues("variantid", lineTreated, sMaxIndice, ";"));
					plEditSDIDetail.setProperty("linkid", "param list items");
					plEditSDIDetail.setProperty("paramid", dsSQL.getColumnValues("paramid", lineTreated, sMaxIndice, ";"));
					plEditSDIDetail.setProperty("paramtype", dsSQL.getColumnValues("paramtype", lineTreated, sMaxIndice, ";"));
					plEditSDIDetail.setProperty("u_fg_coa", dsSQL.getColumnValues("newFgCoaFlag", lineTreated, sMaxIndice, ";"));
					
					
					this.getActionProcessor().processAction("EditSDIDetail", "1", plEditSDIDetail);
					lineTreated += iMax;
				}
			}
		} catch (Exception e) {
			Logger.logError("UpdateParamListItemFGCoaFlag",new StringBuilder("Exception -> ").append(e.getMessage()).toString());
		}
		

		Logger.logInfo("UpdateParamListItemFGCoaFlag", "Method updateSampleTypeField End.");
	}

}

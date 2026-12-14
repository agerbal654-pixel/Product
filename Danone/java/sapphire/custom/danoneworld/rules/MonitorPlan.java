package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class MonitorPlan extends BaseSDCRules{

	QueryProcessor qp;

	public void preAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{
		logger.info("***************** Rule preAdd on MonitorPlan START *********************");
		updateVersion(sdidata);
		logger.info("***************** Rule preAdd on MonitorPlan END *********************");
	}

	public void preEdit(SDIData sdidata, PropertyList propertylist) throws SapphireException{
		logger.info("***************** Rule preEdit on MonitorPlan START *********************");
		updateVersion(sdidata);
		logger.info("***************** Rule preEdit on MonitorPlan END *********************");
	}

	public void postAdd(SDIData sdidata, PropertyList propertylist)throws SapphireException{
		logger.info("***************** Rule POSTADD on MonitorPlan START *********************");

		checkPointOrGroup(sdidata);

		logger.info("***************** Rule POSTADD on MonitorPlan END *********************");
	}

	public void postEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{
		logger.info("***************** Rule POSTEDIT on MonitorPlan START *********************");

		checkPointOrGroup(sdidata);

		logger.info("***************** Rule POSTEDIT on MonitorPlan END *********************");
	}

	final void checkPointOrGroup(SDIData sdidata) throws SapphireException{
		message("Method checkPointOrGroup");

		DataSet dsPrimary = sdidata.getDataset("primary");
		for(int i=0 ; i<dsPrimary.getRowCount() ; i++){
			if(dsPrimary.getValue(i, "sample_source", "").length() != 0 && dsPrimary.getValue(i, "point_group", "").length() != 0) throw new SapphireException("You can't fill in both Group and Control Point.");
		}
	}


	private void updateVersion(SDIData sdidata) throws SapphireException{
		qp = this.getQueryProcessor();
		DataSet dsMonitorPlan = sdidata.getDataset("primary");
		message("data set Monitoring plan");
		dsMonitorPlan.showData();

		if(dsMonitorPlan.isValidColumn("num_version") && dsMonitorPlan.isValidColumn("u_monitorplanid")){
			for(int i=0; i<dsMonitorPlan.getRowCount(); i++) {
				int iVersion = dsMonitorPlan.getInt(i, "num_version", 0);
				String sOldVersion = getOldPrimaryValue(dsMonitorPlan, i, "num_version");
				int iOldVersion = Integer.parseInt(sOldVersion.length()==0?"0":sOldVersion);
				if(iVersion<iOldVersion){
					throw new SapphireException("New version number can't be smaller than old version.");
				}
			}
		}
	}


	final void message(String msg){
		logger.info(new StringBuilder("********* CUST_INFO : ").append(msg).toString());
	}


	public boolean requiresBeforeEditImage(){
		return true;
	}
}

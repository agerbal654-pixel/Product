package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;


public class CheckOutSample extends BaseAction {
	/**
	 * check out sample from storageunit and update sample status
	 */
	
	private ActionProcessor action;
	private QueryProcessor query;
	
	public void processAction(PropertyList props) throws SapphireException{
		try{

			Logger.logInfo("CheckOutSample","=================== Start CheckOutSample ===================");

			action = this.getActionProcessor();
			query = this.getQueryProcessor();
			
			String sampleid = (String) props.getProperty("keyid1","");
			String u_check_out_reason = (String) props.getProperty("u_check_out_reason","");
			String u_status=(String) props.getProperty("u_status","");
			
			String samples = sampleid.replaceAll(";", "','");
						
			StringBuilder sqlTrackitem = new StringBuilder(" SELECT trackitemid FROM trackitem ");
			sqlTrackitem.append(" WHERE linksdcid = 'Sample' ");
			sqlTrackitem.append(" AND linkkeyid1 in ('").append(samples).append("') ");

			DataSet dsTrackitem = query.getSqlDataSet(sqlTrackitem.toString());
			Logger.logInfo("dsTrackitem.showData() = ");
			dsTrackitem.showData();

			if(dsTrackitem.getRowCount()>0) {
				String trackitemid = dsTrackitem.getColumnValues("trackitemid", ";");
				Logger.logInfo("FILIATION RULES","--------Un Tracktiem existe pour l echantillon : "+ sampleid +"------------------");
				
				Logger.logInfo("FILIATION RULES","---------------------START EditTracktiem------------------");
				String ActionName="editTracktiem";
		        ActionBlock editTracktiem=new ActionBlock();
		        /*editTracktiem.setAction(ActionName, "EditSDI", "1");
		        editTracktiem.setActionProperty(ActionName,"sdcid","TrackitemSDC");
		        editTracktiem.setActionProperty(ActionName,"keyid1",trackitemid);
		        editTracktiem.setActionProperty(ActionName,"custodialuserid","");
		        editTracktiem.setActionProperty(ActionName,"custodialdepartmentid",""); 
		        editTracktiem.setActionProperty(ActionName,"custodytakendt","");
		        
		        action.processActionBlock(editTracktiem);
		        editTracktiem=new ActionBlock();*/
		        editTracktiem.setAction(ActionName, "EditTrackItem", "1");
		        editTracktiem.setActionProperty(ActionName, "trackitemid",trackitemid);
		        //editTracktiem.setActionProperty(ActionName, "currentstorageunitid","");
		        editTracktiem.setActionProperty(ActionName, "custodialuserid", connectionInfo.getSysuserId());
		        editTracktiem.setActionProperty(ActionName, "custodytakendt", "n");
		        editTracktiem.setActionProperty(ActionName, "currentstorageunitid", "(null)");
		        editTracktiem.setActionProperty(ActionName, "reservelocation", "N");
		        action.processActionBlock(editTracktiem);
	
				String actionName = "ediSample";
				ActionBlock editsample = new ActionBlock();
				editsample.setAction(actionName,"EditSDI","1");
				editsample.setActionProperty(actionName,"sdcid", "Sample");
				editsample.setActionProperty(actionName,"keyid1", sampleid);
				editsample.setActionProperty(actionName,"u_status", u_status);
				editsample.setActionProperty(actionName,"u_check_out_reason", u_check_out_reason);
				action.processActionBlock(editsample);
				
		        Logger.logInfo("FILIATION RULES","---------------------END EditTracktiem------------------");
			}
			else {
				Logger.logInfo("FILIATION RULES","--------Nombre de Tracktiem existant pour l echantillon et empechant la mise a jour du lieu de stockage: "+ dsTrackitem.getRowCount() +"------------------");
			}
		}
		catch(Exception e) {
			Logger.logError("CheckOutSample",(new StringBuilder("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}
		
	}
}

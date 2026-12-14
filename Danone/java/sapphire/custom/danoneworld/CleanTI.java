// Package
package sapphire.custom.danoneworld;

// Imports
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * Action to clean TI linked to no existing SDI
 * @author Alexandre MAIRE
 * @version 2016/01/11
*/
public class CleanTI extends BaseAction{
	
	public void processAction(PropertyList props) throws SapphireException{
    	Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" START...");
		// Variables
        String sSDCid 	= (String) props.getProperty("sdcid", "");
        
        Logger.logInfo(this.getClass().getSimpleName(), this.getSDCProcessor().getProperties(sSDCid).toXMLString());
        
        PropertyList pl = this.getSDCProcessor().getProperties(sSDCid);
        String sTable = pl.getProperty("tableid");
        
        StringBuilder sbQuery = new StringBuilder();
        sbQuery.append("SELECT trackitem.trackitemid keyid1\n");
        sbQuery.append("FROM TRACKITEM\n");
        sbQuery.append("WHERE TRACKITEM.LINKSDCID = '").append(sSDCid).append("'\n");
        sbQuery.append("AND NOT EXISTS(\n");
        sbQuery.append("SELECT *\n");
        sbQuery.append("FROM ").append(sTable).append("\n");
        sbQuery.append("where \n");
        int iKeyColNb = Integer.parseInt(pl.getProperty("keycolumns"));
        for(int i = 0; i < iKeyColNb; i++){
        	if(i != 0) sbQuery.append("AND ");
        	sbQuery.append(sTable).append(".").append(pl.getProperty("keycolid"+(i+1))).append(" = trackitem.linkkeyid").append(i+1).append("\n");
        }
        sbQuery.append(")\n");
        
        DataSet dsTI = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
        Logger.logInfo(this.getClass().getSimpleName(), "dsTI.showData() : "+dsTI.getRowCount());
        dsTI.showData();
        
        if(dsTI.getRowCount() > 0){
        	processActionLoop("DeleteSDI", "TrackItemSDC", dsTI);
        }
        
		Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" END...");
	}
	
	public void processActionLoop(String sActionId, String sSDCId, DataSet ds) throws SapphireException{

        Logger.logInfo(this.getClass().getSimpleName(),"method processActionLoop starts...");
        int MaxParameterInAction=200;
        int tmp=ds.getRowCount()/MaxParameterInAction;
        int start=0;
        int end=MaxParameterInAction;
        ActionBlock ab = new ActionBlock();

        for(int i=0;i<tmp;i++){
            Logger.logInfo(this.getClass().getSimpleName(),"Start ActionBlock  , start row="+start+" and end row="+end);

            String sActionName = sActionId+"-"+i;
            ab.setAction(sActionName, sActionId, "1");
            ab.setActionProperty(sActionName, "sdcid", sSDCId);
            for(int j = 0; j < ds.getColumnCount(); j++)
            	ab.setActionProperty(sActionName, ds.getColumnId(j), ds.getColumnValues(ds.getColumnId(j), start,end,";") );
            start=start+MaxParameterInAction;
            end=end+MaxParameterInAction;
        }
        if(MaxParameterInAction*tmp<ds.getRowCount()){
            start=MaxParameterInAction*tmp;
            end=ds.getRowCount();

            Logger.logInfo(this.getClass().getSimpleName(),"Start ActionBlock  , start row="+start+" and end row="+end);
            String sActionName = sActionId;
            ab.setAction(sActionName, sActionId, "1");
            ab.setActionProperty(sActionName, "sdcid", sSDCId);
            for(int j = 0; j < ds.getColumnCount(); j++)
            	ab.setActionProperty(sActionName, ds.getColumnId(j), ds.getColumnValues(ds.getColumnId(j), start,end,";") );
        }
        if(ab.getActionCount() > 0){
        	this.getActionProcessor().processActionBlock(ab);
        }
    }
}
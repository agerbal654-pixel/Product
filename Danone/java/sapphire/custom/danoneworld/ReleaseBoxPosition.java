// Package
package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * Action to Release Box Position
 * @author Alexandre MAIRE
 * @version 2016/01/06
*/
public class ReleaseBoxPosition extends BaseAction{

	public void processAction(PropertyList props) throws SapphireException{
    	Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" START...");
		// Variables
        String sNbPosition 	= (String) props.getProperty("nbposition", "");
        String sSDC			= (String) props.getProperty("sdcid", "");
        String sKeyId1		= (String) props.getProperty("keyid1", "");

        int iNbPosition		= Integer.parseInt(sNbPosition);

        StringBuilder sbQuery = new StringBuilder();
    	sbQuery.append("select storageunitid\n");
    	sbQuery.append("from storageunit\n");
    	sbQuery.append("where \n");
    	if(sSDC.equals("StorageUnitSDC")) sbQuery.append("storageunitid = '").append(sKeyId1).append("'\n");
    	else if(sSDC.equals("LV_Box")) sbQuery.append("linkkeyid1 = '").append(sKeyId1).append("'\n");
    	sbQuery.append("and linksdcid = 'LV_Box'\n");
    	DataSet dsSU = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
    	Logger.logInfo(this.getClass().getSimpleName(), "dsSU.showData() : "+dsSU.getRowCount());
    	dsSU.showData();

    	if(dsSU.getRowCount() == 0){
    		throw new SapphireException(this.getTranslationProcessor().translate("This SU isn't a Box."));
    	}

    	sbQuery = new StringBuilder();

        if(sSDC.equals("StorageUnitSDC")){
        	sbQuery.append("select storageunit.storageunitid, storageunit.storageunitlabel, reservestorageunit.trackitemid\n");
        	sbQuery.append("from storageunit join reservestorageunit on storageunit.storageunitid = reservestorageunit.storageunitid\n");
        	sbQuery.append("join trackitem on reservestorageunit.trackitemid = trackitem.trackitemid\n");
        	sbQuery.append("where storageunit.storageunittype = 'BoxPos'\n");
        	sbQuery.append("and storageunit.parentid = '").append(sKeyId1).append("'\n");
        	sbQuery.append("and trackitem.linksdcid = 'Study'\n");
        	sbQuery.append("order by storageunit.storageunitindex\n");
        }else if(sSDC.equals("LV_Box")){
        	sbQuery.append("select storageunit.storageunitid, storageunit.storageunitlabel, reservestorageunit.trackitemid\n");
        	sbQuery.append("from storageunit box join storageunit on box.storageunitid = storageunit.parentid\n");
        	sbQuery.append("join reservestorageunit on storageunit.storageunitid = reservestorageunit.storageunitid\n");
        	sbQuery.append("join trackitem on reservestorageunit.trackitemid = trackitem.trackitemid\n");
        	sbQuery.append("where storageunit.storageunittype = 'BoxPos'\n");
        	sbQuery.append("and box.linkkeyid1 = '").append(sKeyId1).append("'\n");
        	sbQuery.append("and box.linksdcid = 'LV_Box'\n");
        	sbQuery.append("and trackitem.linksdcid = 'Study'\n");
        	sbQuery.append("order by storageunit.storageunitindex\n");
        }

        DataSet ds = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
        Logger.logInfo(this.getClass().getSimpleName(), "ds.showData() : "+ds.getRowCount());
        ds.showData();

        if(ds.getRowCount() > 0){
	        DataSet dsTIToUnReserve = new DataSet();
	        dsTIToUnReserve.addColumn("trackitemid", DataSet.STRING);

	        for(int i = 0; i < ds.getRowCount() && i < iNbPosition; i++){
	        	int newRow = dsTIToUnReserve.addRow();
	        	dsTIToUnReserve.setString(newRow, "trackitemid", ds.getValue(i, "trackitemid", ""));
	        }
	        Logger.logInfo(this.getClass().getSimpleName(), "dsTIToUnReserve.showData() : "+dsTIToUnReserve.getRowCount());
	        dsTIToUnReserve.showData();

	        if(dsTIToUnReserve.getRowCount() > 0){
	        	String sActionName = "EditSU";
	        	ActionBlock ab = new ActionBlock();
	        	ab.setAction(sActionName, "UnReserveTrackItem", "1");
				ab.setActionProperty(sActionName, "trackitemid", dsTIToUnReserve.getColumnValues("trackitemid", ";"));
	        	this.getActionProcessor().processActionBlock(ab);
	        }
        }

		Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" END...");
	}
}
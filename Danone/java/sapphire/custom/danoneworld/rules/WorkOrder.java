/**
 *
 */
package sapphire.custom.danoneworld.rules;

import java.util.Date;
import java.util.Iterator;

import javax.print.attribute.HashAttributeSet;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

/**
 * @author mmaadallah
 *
 */
public class WorkOrder extends BaseSDCRules {

	private ActionProcessor ap = null ;
	private QueryProcessor qp = null ;

	public boolean requiresBeforeEditImage(){
		return true;
	}


	public void preEdit(SDIData sdiData, PropertyList actionProps)throws SapphireException {
		info(" Business Rule preEdit on WorkOrder start   .... ");
		qp = getQueryProcessor();
		ap = getActionProcessor();
		// RECUPERER LA VALEUR DU CHAMP STATUS OF WORKORDER INITIAL
		DataSet dsPrimary = sdiData.getDataset("primary");
		info("dsPrimary");
		dsPrimary.showData();

		// RECUPERER LA VALEUR DU CHAMP STATUS OF WORKORDER ACTUEL
		DataSet dsBeforeEditImage = ( getBeforeEditImage() ).getDataset("primary");
		info("dsBeforeEditImage");
		dsBeforeEditImage.showData();


		String[] sPrimary  = dsPrimary.getColumnValues("status", ";").split(";");
		info(" >> " + sPrimary.toString());
		boolean bUpdateFirstReceiptDate=false;
		for (int i = 0 ; i< sPrimary.length ; i++){
			Logger.logInfo("DATE >> " ,"now");// new Date().toLocaleString());
			Logger.logInfo("hasPrimaryValueChanged >> " + hasPrimaryValueChanged(dsPrimary, i, "STATUS"));
			Logger.logInfo("sPrimary[i] >> " + sPrimary[i]);
			// MODIFICATION DU CHAMP first_receipt_dt
			if (hasPrimaryValueChanged(dsPrimary, i, "STATUS")){
				if ((sPrimary[i].equals("In Progress") || sPrimary[i].equals("Completed")) && dsBeforeEditImage.getValue(i,"first_receipt_dt","").equals("")){
					Logger.logInfo("  >>>> Dans le IF ");
						dsPrimary.setDate(i, "first_receipt_dt", "N");
						bUpdateFirstReceiptDate=true;
				}
			}
		}
		if(bUpdateFirstReceiptDate){
			for (int i = 0 ; i< sPrimary.length ; i++){
				if(dsPrimary.getValue(i,"first_receipt_dt","").equals("") && !dsBeforeEditImage.getValue(i,"first_receipt_dt","").equals("")){
					dsPrimary.setDate(i,"first_receipt_dt",dsBeforeEditImage.getCalendar(i,"first_receipt_dt"));
				}
			}
		}
	}

	final void info(String msg){
		logger.info(new StringBuilder("******* CUST-INFO : ").append(msg).toString());
	}

}

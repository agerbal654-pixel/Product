package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;


/**
 * <B>Description:</B>
 * Updated after clicking on Save button with the following rule.
 * Take pallets in order defined on the page element:
 * -	1st Pallet = N = First carton/Pallet/bag number of the batch
 * -	2nd Pallet = N+1
 * -	3rd Pallet = N+2…
 *
 * <BR>SPLIMS LabVantage
 * @version  UpdatePalletLocalNum.java
 * <BR> Creation: 2011/03/24
 * <BR> Modification:
 */
public class UpdatePalletLocalNum extends BaseAction{

    public QueryProcessor qp = null;
    public ActionProcessor ap = null;

    public void processAction(PropertyList props) throws SapphireException{

        Logger.logInfo("UpdatePalletLocalNum","----------------- ACTION UpdatePalletLocalNum START ----------------");
        try{
            ap = this.getActionProcessor();
            qp = this.getQueryProcessor();
            ActionBlock ab=new ActionBlock();
            StringBuffer sbSQL=new StringBuffer();
            HashMap<String, String> hmFilter;
            HashMap<String, String> hmEditPallet;

            //get input parameter
            String sBatchids=props.getProperty("batchids","");

            if (sBatchids == null || sBatchids.length() <= 0) {
                throw new SapphireException("Batch ID not found.");
            }

            sbSQL=new StringBuffer();
        	sbSQL.append("SELECT u_pallet.u_palletid, u_pallet.usersequence, u_pallet.local_number, s_batch.s_batchid, s_batch.u_first_carton_bag ")
        	.append("FROM s_batch JOIN u_pallet ON u_pallet.batchid=s_batch.s_batchid ")
        	.append("WHERE s_batchid in ('").append(sBatchids.replaceAll(";","','")).append("') ")
        	.append("ORDER BY s_batch.s_batchid, u_pallet.usersequence");
        	DataSet dsPallet=qp.getSqlDataSet(sbSQL.toString());
            Logger.logInfo("UpdatePalletLocalNum",new StringBuffer("******CUSTOM INFO: dsPallet ").append(dsPallet.getRowCount()).toString());
            dsPallet.showData();


            String []sBatchTab=StringUtil.split(sBatchids,";");
            for(int i=0;i<sBatchTab.length;i++){
            	hmFilter=new HashMap<String, String>();
                hmFilter.put("s_batchid",sBatchTab[i]);
                DataSet dsPalletOneBatch=dsPallet.getFilteredDataSet(hmFilter);
                Logger.logInfo("UpdatePalletLocalNum",new StringBuffer("******CUSTOM INFO: dsPalletOneBatch (batchid = ").append(sBatchTab[i]).append(") ").append(dsPallet.getRowCount()).toString());
                dsPalletOneBatch.showData();

            	if(dsPalletOneBatch.getRowCount()>0){
                	//update Local Number
            		int iFirstCartonNumber=Integer.parseInt(dsPalletOneBatch.getValue(0,"u_first_carton_bag","-1111"));
            		if(iFirstCartonNumber!=-1111){
            			dsPalletOneBatch.sort("usersequence");
            			for(int j=0;j<dsPalletOneBatch.getRowCount();j++){
            				int iOldNumberLocal=dsPalletOneBatch.getInt(j,"local_number",-1);
            				int iNewNumberLocal=iFirstCartonNumber+j;
            				if(iNewNumberLocal!=iOldNumberLocal){
            					Logger.logInfo("UpdatePalletLocalNum",new StringBuffer("******CUSTOM INFO: EDIT PALLET (palletid = ").append(dsPalletOneBatch.getValue(j,"u_palletid","")).append(" et local number =").append(iNewNumberLocal).append(").").toString());
            					String ActionName = (new StringBuffer("EditPallet").append(i).append("-").append(j)).toString();
            					hmEditPallet = new HashMap<String, String>();
            					hmEditPallet.put("sdcid","Pallet");
            					hmEditPallet.put("keyid1",dsPalletOneBatch.getValue(j,"u_palletid",""));
            					hmEditPallet.put("local_number",new StringBuffer("").append(iNewNumberLocal).toString() );
            					ab.setAction(ActionName,"EditSDI","1",hmEditPallet);
            				}

            			}
            		}
            		else{
            			if(!dsPalletOneBatch.getValue(0,"local_number","").equals("")){
            				for(int j=0;j<dsPalletOneBatch.getRowCount();j++){
            					Logger.logInfo("UpdatePalletLocalNum",new StringBuffer("******CUSTOM INFO: EDIT PALLET (palletid = ").append(dsPalletOneBatch.getValue(j,"u_palletid","")).append(" et local number = NULL )").toString());
            					String ActionName = (new StringBuffer("EditPalletNull").append(i).append("-").append(j)).toString();
            					hmEditPallet = new HashMap<String, String>();
            					hmEditPallet.put("sdcid","Pallet");
            					hmEditPallet.put("keyid1",dsPalletOneBatch.getValue(j,"u_palletid",""));
            					hmEditPallet.put("local_number",sapphire.action.BaseAction.NULL );
            					ab.setAction(ActionName,"EditSDI","1",hmEditPallet);
            				}
            			}
            		}
                }
            }
            if(ab.getActionCount()>0){
            	 ap.processActionBlock(ab);
            }

        }
        catch (SapphireException sapph_e){
            Logger.logError("UpdatePalletLocalNum",(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
        }catch (Exception e) {
            Logger.logError("UpdatePalletLocalNum",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
        }

        Logger.logInfo("UpdatePalletLocalNum","----------------- ACTION UpdatePalletLocalNum END ----------------");
    }


}


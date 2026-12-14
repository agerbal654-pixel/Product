package sapphire.custom.danoneworld;

import java.util.HashMap;


import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;
import sapphire.SapphireException;
import sapphire.action.BaseAction;


public class DeleteProduct extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;
/**
 * delete product selected and starterprod linked
 */
	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("DeleteProduct","----------------- ACTION DeleteProduct START ----------------");
		try{
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();
			String sKeyid1s = (String)props.getProperty("keyid1","");
			String sKeyid2s = (String)props.getProperty("keyid2","");
			if(sKeyid1s.equals("")){
				throw new SapphireException("A parameter is missing.");
			}
			String sKeyidTab1[]=StringUtil.split(sKeyid1s,";");
			String sKeyidTab2[]=StringUtil.split(sKeyid2s,";");
			for(int i=0;i<sKeyidTab1.length;i++){
				String sql = new StringBuilder("select u_starterprodid from u_starterprod ")
				.append("WHERE u_starterprod.productid='").append(sKeyidTab1[i]).append("' ")
				.append("AND (u_starterprod.s_productversionid='").append(sKeyidTab2[i]).append("' or u_starterprod.s_productversionid is NULL) ").toString();
				DataSet dsStarterProd = qp.getSqlDataSet( sql );
				Logger.logInfo("DeleteProduct","query dsStarterProd ");
				dsStarterProd.showData();
				
				if(dsStarterProd.getRowCount()>0){
					HashMap  hmDeleteStarter = new HashMap();
					hmDeleteStarter.put("sdcid", "StarterProd");
					hmDeleteStarter.put("keyid1",dsStarterProd.getColumnValues("u_starterprodid",";"));
					ActionBlock ab = new ActionBlock();
					ab.setAction(new StringBuffer("DeleteStarterProd").append(i).toString(),"DeleteSDI","1",hmDeleteStarter);
					ap.processActionBlock(ab);
				}
				
				HashMap  hmDeleteProduct = new HashMap();
				hmDeleteProduct.put("sdcid", "Product");
				hmDeleteProduct.put("keyid1",sKeyidTab1[i]);
				hmDeleteProduct.put("keyid2",sKeyidTab2[i]);
				ActionBlock ab = new ActionBlock();
				ab.setAction(new StringBuffer("DeleteProduct").append(i).toString(),"DeleteSDI","1",hmDeleteProduct);
				ap.processActionBlock(ab);
			}
						

			Logger.logInfo("DeleteProduct","----------------- ACTION DeleteProduct END ----------------");
		}
		catch (Exception e) {
			Logger.logError((new StringBuffer("Exception - ").append(e.getMessage())).toString());
			throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
		}

	}



	
}
package sapphire.custom.danoneworld.ajax;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;

public class EditBoxLocation extends BaseAjaxRequest {

	private ActionProcessor ap;
	private AjaxResponse ajaxResponse;
	String retourMessage = "";
	String List_incidents = "" ;
	String[] List_batches = null ;
	String rqt_batchs ="" ;

	public void processRequest(HttpServletRequest arg0,HttpServletResponse arg1, ServletContext arg2)throws ServletException {

		info("AJAX CALL TO EditBoxLocation START");

		ap = this.getActionProcessor();
		ajaxResponse = new AjaxResponse(arg0, arg1);

		String sAN = "EditBoxLocation";
		ActionBlock ab = new ActionBlock();

		try{
			StringBuilder sbTypeQuery = new StringBuilder();
			sbTypeQuery.append("SELECT ");
			sbTypeQuery.append("	storageunitid ");
			sbTypeQuery.append("FROM ");
			sbTypeQuery.append("	storageunit ");
			sbTypeQuery.append("WHERE ");
			sbTypeQuery.append("	linkkeyid1 = '").append(ajaxResponse.getRequestParameter("linkkeyid1")).append("'");
			DataSet ds= getQueryProcessor().getSqlDataSet(sbTypeQuery.toString());

			String storageunitid = ds.getString(0, "storageunitid") ;
			
			ActionBlock ab2 =new ActionBlock();
			ab2.setAction("MoveStorageUnit", "MoveStorageUnit", "1");
			ab2.setActionProperty("MoveStorageUnit", "storageunitid", storageunitid);
			ab2.setActionProperty("MoveStorageUnit", "parentid", ajaxResponse.getRequestParameter("keyid1"));
			ap.processActionBlock(ab2);
			
		}
		catch(ActionException ae){
			throw new ServletException(ae);
		}


		ajaxResponse.print();

		info("AJAX CALL TO EditBoxLocation END");

	}

	private void info(String msg){
		Logger.logInfo(this.getClass().getSimpleName(), msg);
	}

}

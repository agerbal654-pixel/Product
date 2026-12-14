package sapphire.custom.danoneworld.ajax;

import static sapphire.custom.danoneworld.util.StringUtil.concat;

import java.util.ArrayList;
import java.util.HashMap;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.custom.danoneworld.util.DataSetUtil;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;

public class GetCommonPL extends BaseAjaxRequest {
	
	private AjaxResponse ajaxResponse;

	public void processRequest(HttpServletRequest request, HttpServletResponse response, ServletContext servletContext)	throws ServletException {
		
		Logger.logInfo("GetCommonPL", "GetCommonPL Start...");
		
		ajaxResponse = new AjaxResponse(request, response);
		
		String sSampleIds = ajaxResponse.getRequestParameter("s_sampleid", "");
		
		DataSet dsSamplesAnalysis = getQueryProcessor().getSqlDataSet(concat("select keyid1, sdidataid, paramlistid, paramlistversionid, variantid, dataset ",
				"from sdidata where sdcid='Sample' and keyid1 in ('", sSampleIds.replaceAll(";", "','"), "') order by keyid1, paramlistid, paramlistversionid, variantid, dataset "));
		
		Logger.logInfo("dsSamplesAnalysis : ");
		dsSamplesAnalysis.showData();
		
		ArrayList<DataSet> alOfDSBySample = dsSamplesAnalysis.getGroupedDataSets("keyid1");
		
		DataSet dsCommonAnalysis = new DataSet();

		DataSet dsReferenceSet = alOfDSBySample.get(0);

		for (int i = 0; i < dsReferenceSet.getRowCount(); i++) {

			String sPLId= dsReferenceSet.getValue(i, "paramlistid");
			String sPLVersionId = dsReferenceSet.getValue(i, "paramlistversionid");
			String sVariantId = dsReferenceSet.getValue(i, "variantid");

			HashMap<String, String> hmFilter = new HashMap<String, String>();
			boolean bFoundForEachSample = true;
			for (DataSet dataSet : alOfDSBySample) {

				hmFilter.put("paramlistid", sPLId);
				hmFilter.put("paramlistversionid", sPLVersionId);
				hmFilter.put("variantid", sVariantId);

				if(DataSetUtil.customFind(dataSet, hmFilter) == -1){
					bFoundForEachSample = false;
					break;
				}
			}

			if(bFoundForEachSample){
				dsCommonAnalysis.copyRow(dsReferenceSet, i, 1);
			}
		}
		
		ArrayList<DataSet> alCommonAnalysisGroup = dsCommonAnalysis.getGroupedDataSets("paramlistid, paramlistversionid");
		
		DataSet dsCommonPL = new DataSet();
		
		for(DataSet dsCurrentAnalysis : alCommonAnalysisGroup){
			int iRow = dsCommonPL.addRow();
			dsCommonPL.setString(iRow, "paramlistid", dsCurrentAnalysis.getValue(0, "paramlistid", ""));
			dsCommonPL.setString(iRow, "paramlistversionid", dsCurrentAnalysis.getValue(0, "paramlistversionid", ""));
			dsCommonPL.setString(iRow, "variantid", dsCurrentAnalysis.getValue(0, "variantid", ""));
		}
		
		Logger.logInfo("dsCommonPL :");
		dsCommonPL.showData();
		
		if(dsCommonPL.getRowCount() > 0){
			ajaxResponse.addCallbackArgument("paramlistid", dsCommonPL.getColumnValues("paramlistid", ";"));
			ajaxResponse.addCallbackArgument("paramlistversionid", dsCommonPL.getColumnValues("paramlistversionid", ";"));
			ajaxResponse.addCallbackArgument("variantid", dsCommonPL.getColumnValues("variantid", ";"));
			ajaxResponse.addCallbackArgument("selectedSamples", sSampleIds);
			ajaxResponse.print();
		}
		else{
			ajaxResponse.addCallbackArgument("paramlistid", "");
			ajaxResponse.addCallbackArgument("paramlistversionid", "");
			ajaxResponse.addCallbackArgument("variantid", "");
			ajaxResponse.addCallbackArgument("selectedSamples", sSampleIds);
			ajaxResponse.print();
		}
		
		Logger.logInfo("GetCommonPL", "GetCommonPL END.");
	}
}

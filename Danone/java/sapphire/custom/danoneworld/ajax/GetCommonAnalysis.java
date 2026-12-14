package sapphire.custom.danoneworld.ajax;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.custom.danoneworld.util.DataSetUtil;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import static sapphire.custom.danoneworld.util.StringUtil.concat;

import java.util.ArrayList;
import java.util.HashMap;

public class GetCommonAnalysis extends BaseAjaxRequest {

	private AjaxResponse ajaxResponse;

	public void processRequest(HttpServletRequest request,
			HttpServletResponse response, ServletContext servletContext)
					throws ServletException {

		ajaxResponse = new AjaxResponse(request, response);

		String sSampleIds = ajaxResponse.getRequestParameter("s_sampleid", "");

		DataSet dsSamplesAnalysis = getQueryProcessor().getSqlDataSet(concat("select keyid1, sdidataid, paramlistid, paramlistversionid, variantid, dataset ",
				"from sdidata where sdcid='Sample' and keyid1 in ('", sSampleIds.replaceAll(";", "','"), "') order by keyid1, paramlistid, paramlistversionid, variantid, dataset "));
		debug("Sample and associated analysis : ", dsSamplesAnalysis);
		
		Logger.logInfo("dsSamplesAnalysis: ");
		dsSamplesAnalysis.showData();

		ArrayList<DataSet> alOfDSBySample = dsSamplesAnalysis.getGroupedDataSets("keyid1");

		DataSet dsCommonAnalysis = new DataSet();

		DataSet dsReferenceSet = alOfDSBySample.get(0);

		for (int i = 0; i < dsReferenceSet.getRowCount(); i++) {

			String sPLId= dsReferenceSet.getValue(i, "paramlistid");
			String sPLVersionId = dsReferenceSet.getValue(i, "paramlistversionid");
			String sVariantId = dsReferenceSet.getValue(i, "variantid");
			String sDataset = dsReferenceSet.getValue(i, "dataset");

			HashMap<String, String> hmFilter = new HashMap<String, String>();
			boolean bFoundForEachSample = true;
			for (DataSet dataSet : alOfDSBySample) {

				hmFilter.put("paramlistid", sPLId);
				hmFilter.put("paramlistversionid", sPLVersionId);
				hmFilter.put("variantid", sVariantId);
				hmFilter.put("dataset", sDataset);

				if(DataSetUtil.customFind(dataSet, hmFilter) == -1){
					bFoundForEachSample = false;
					break;
				}
			}

			if(bFoundForEachSample){
				dsCommonAnalysis.copyRow(dsReferenceSet, i, 1);
			}
		}
		Logger.logInfo("dsCommonAnalysis :");
		dsCommonAnalysis.showData();

		if(dsCommonAnalysis.getRowCount() > 0){
			ajaxResponse.addCallbackArgument("param1", dsCommonAnalysis.getColumnValues("sdidataid", ","));
			ajaxResponse.addCallbackArgument("sampleid", sSampleIds);
			ajaxResponse.print();
			debug("Returned property param1 : ", dsCommonAnalysis.getColumnValues("sdidataid", ","));
			debug("Returned property sampleid : ", sSampleIds);
		}
		else{
			ajaxResponse.addCallbackArgument("sdidataid", "");
			ajaxResponse.addCallbackArgument("sampleid", sSampleIds);
			ajaxResponse.print();
		}
	}

	private void debug(Object ... o){
		CustomLogUtil.debug("Sample", o);
	}


}

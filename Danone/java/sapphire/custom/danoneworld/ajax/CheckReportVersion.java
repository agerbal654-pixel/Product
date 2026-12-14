package sapphire.custom.danoneworld.ajax;

import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.servlet.AjaxResponse;
import sapphire.servlet.BaseAjaxRequest;
import sapphire.util.DataSet;
import static sapphire.custom.danoneworld.util.StringUtil.concat;


/**
 * ------------------------------------------------------
 * CheckReportVersion
 * ------------------------------------------------------
 * 
 * Afficher la derniere version du rapport
 *
 * Ajax :  JS file  : advancedtoolbar_ReportListByQueryV3 
 * lient de js file : /danoneworld_dev/webapp/WEB-BAMBOO/scripts/advancedtoolbar_ReportListByQueryV3.js
 * 
 * Title: CheckReportVersion 
 * Company: SPLIMS
 * 
 * @author Said MOJEMMI
 * @version 1.0 Copyright: Copyright (c) 2016
 */

public class CheckReportVersion extends BaseAjaxRequest {
	
	private AjaxResponse ajaxResponse;

	public void processRequest(HttpServletRequest request,
			HttpServletResponse response, ServletContext servletContext)
					throws ServletException {

		ajaxResponse = new AjaxResponse(request, response);

		String sReportId = ajaxResponse.getRequestParameter("reportid", "");
		String sReportVersionId = ajaxResponse.getRequestParameter("reportversionid", "");
		String sRequestid = ajaxResponse.getRequestParameter("reportitemkeyid1", "");
		
		debug("Query result : ", sReportId);
		debug("Query result : ", sReportVersionId);
		debug("Query result : ", sRequestid);
		
		

		StringBuilder sbCancelReason = new StringBuilder();
		sbCancelReason.append("SELECT rvi.U_REPVERITEMID, ");
		sbCancelReason.append("  rvi.u_sdcid, ");
		sbCancelReason.append("  rvi.u_keyid1, ");
		sbCancelReason.append("  rv.U_REPORTVERSIONID, ");
		sbCancelReason.append("  rv.REPORTID, ");
		sbCancelReason.append("  rv.REPORTVERSIONID, ");
		sbCancelReason.append("  rv.VERSION ");
		sbCancelReason.append("FROM u_repveritem rvi ");
		sbCancelReason.append("JOIN u_reportversion rv ");
		sbCancelReason.append("ON rv.u_reportversionid = rvi.u_reportversionid ");
		sbCancelReason.append("JOIN ");
		sbCancelReason.append("  (SELECT rvi.u_sdcid, ");
		sbCancelReason.append("    rvi.u_keyid1, ");
		sbCancelReason.append("    rv.REPORTID, ");
		sbCancelReason.append("    rv.REPORTVERSIONID, ");
		sbCancelReason.append("    MAX(CONVERT(int, rv.VERSION)) maxversion ");
		sbCancelReason.append("  FROM u_repveritem rvi, ");
		sbCancelReason.append("    u_reportversion rv ");
		sbCancelReason.append("  WHERE rv.u_reportversionid = rvi.u_reportversionid ");
		sbCancelReason.append("  AND rv.reportid            = '");
		sbCancelReason.append(sReportId);
		sbCancelReason.append("'  AND rv.reportversionid     = '");
		sbCancelReason.append(sReportVersionId);
		sbCancelReason.append("'  AND rvi.u_keyid1           = '");
		sbCancelReason.append(sRequestid);
		sbCancelReason.append("'  GROUP BY rvi.u_sdcid, ");
		sbCancelReason.append("    rvi.u_keyid1, ");
		sbCancelReason.append("    rv.REPORTID, ");
		sbCancelReason.append("    rv.REPORTVERSIONID ");
		sbCancelReason.append("  ) maxversion ");
		sbCancelReason.append("ON maxversion.REPORTID         = rv.REPORTID ");
		sbCancelReason.append("AND maxversion.REPORTVERSIONID = rv.REPORTVERSIONID ");
		sbCancelReason.append("AND maxversion.u_keyid1        = rvi.u_keyid1 ");
		sbCancelReason.append("AND maxversion.maxversion      = rv.VERSION ");
		sbCancelReason.append("WHERE rv.reportid              = '");
		sbCancelReason.append(sReportId);
		sbCancelReason.append("'  AND rv.reportversionid         = '");
		sbCancelReason.append(sReportVersionId);
		sbCancelReason.append("'  AND rvi.u_keyid1               = '");
		sbCancelReason.append(sRequestid);
		sbCancelReason.append("'");
		
		DataSet dsCancelReason = getQueryProcessor().getSqlDataSet(sbCancelReason.toString());
		dsCancelReason.showData();
		
		debug("Query result : ", dsCancelReason);
		
		
		if(dsCancelReason.getRowCount() > 0){
		
			ajaxResponse.addCallbackArgument("VERSION_exists", dsCancelReason.getColumnValues("VERSION", ", "));
			ajaxResponse.print();
		}
		else{
			ajaxResponse.addCallbackArgument("no_response", "");
			ajaxResponse.print();
		}
		
	}

	private void debug(Object ... o){
		CustomLogUtil.debug("request", o);
	}
}

//END OF FILE


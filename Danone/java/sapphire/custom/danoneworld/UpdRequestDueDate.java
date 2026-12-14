package sapphire.custom.danoneworld;

import java.util.Calendar;
import java.util.HashMap;
import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.M18NUtil;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;


/**
 * <B>Description:</B>
 * Updated after clicking on In Progress button on page list "Manage Opened requests".
 * When the request goes to InProgress status (G-10949), the system updates the field "u_expectedduedate" in Request SDC with the following calculation rule:
 * s_request.u_expectedduedate = s_request.u_inprogress_date + maximum value of u_analysis_lead_time from linked sample’ paramlist not at cancelled status (sample and paramlist).
 *
 * <BR>SPLIMS LabVantage
 * @version  UpdRequestDueDate.java
 * <BR> Creation: 2018/03/20
 * <BR> Modification:
 */
public class UpdRequestDueDate extends BaseAction{

    public QueryProcessor qp = null;
    public ActionProcessor ap = null;

    public void processAction(PropertyList props) throws SapphireException{

        Logger.logInfo("UpdRequestDueDate","----------------- ACTION UpdRequestDueDate START ----------------");
        try{
            
            M18NUtil m18n = new M18NUtil(connectionInfo);
           
            StringBuffer sbSQL=new StringBuffer();
            HashMap<String, String> hmFilter;
           
            //get input parameter
            String sRequests=props.getProperty("requestids","");

            if (sRequests == null || sRequests.length() <= 0) {
                throw new SapphireException("Request ID not found.");
            }
            
            String[] sRequestTab=StringUtil.split(sRequests,";");
            
            sbSQL=new StringBuffer("");
			sbSQL.append("select max(pl.u_analysis_lead_time) u_analysis_lead_time, r.s_requestid, r.u_inprogress_date ");
			sbSQL.append("FROM s_request r ");
			sbSQL.append("JOIN s_sample s ON r.s_requestid=s.requestid ");
			sbSQL.append("JOIN sdidata sd ON sd.sdcid='Sample' and sd.keyid1=s.s_sampleid and s_datasetstatus!='Cancelled' ");
			sbSQL.append("JOIN paramlist pl ON pl.paramlistid=sd.paramlistid AND pl.paramlistversionid=sd.paramlistversionid and pl.variantid=sd.variantid AND pl.u_analysis_lead_time is not null ");
			sbSQL.append("where r.s_requestid IN ('").append(sRequests.replaceAll(";","','")).append("') and s.samplestatus != 'Cancelled' ");
			sbSQL.append("GROUP BY r.s_requestid, r.u_inprogress_date ");
			DataSet dsAllMaxAnalysisLeadTime=this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
			
            for(int i=0;i<sRequestTab.length;i++){
            	hmFilter=new HashMap<String,String>();
            	hmFilter.put("s_requestid", sRequestTab[i]);
            	DataSet dsMaxAnalysisLeadTime=dsAllMaxAnalysisLeadTime.getFilteredDataSet(hmFilter);
            	
            	if(!dsMaxAnalysisLeadTime.getValue(0,"u_analysis_lead_time","").equals("")
            			&&!dsMaxAnalysisLeadTime.getValue(0,"u_inprogress_date","").equals("")){

            		Calendar cExpectedDueDate=dsMaxAnalysisLeadTime.getCalendar(0, "u_inprogress_date");
            		int iMaxAnalysisLeadTime = dsMaxAnalysisLeadTime.getInt(0, "u_analysis_lead_time", 0);
            		cExpectedDueDate.add(Calendar.DATE, iMaxAnalysisLeadTime );


            		PropertyList pl=new PropertyList();
            		pl.setProperty("sdcid","Request");
            		pl.setProperty("keyid1",sRequestTab[i]);
            		pl.setProperty("u_expectedduedate",m18n.format(cExpectedDueDate));
            		this.getActionProcessor().processAction("EditSDI","1",pl);

            	}
    			
            }
           
        }
        catch (SapphireException sapph_e){
            Logger.logError("UpdRequestDueDate",(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
        }catch (Exception e) {
            Logger.logError("UpdRequestDueDate",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
        }

        Logger.logInfo("UpdRequestDueDate","----------------- ACTION UpdRequestDueDate END ----------------");
    }


}


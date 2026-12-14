
package com.labvantage.pso.my_project.actions;


import com.labvantage.sapphire.modules.wap.calendar.CalendarFactory;
import com.labvantage.sapphire.modules.wap.calendar.CalendarItem;
import com.labvantage.sapphire.modules.wap.calendar.LVCalendar;
import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.M18NUtil;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

import java.time.Instant;
import java.util.*;

public class DueDate extends BaseAction {

    @Override
    public void processAction(PropertyList inputs) throws SapphireException {

        logger.info("Starting Java: Copydown RequestItem's SDIWorkItem priority to its Sample's SDIWorkItem priority");
        logger.info("Sample - " + inputs.getProperty("s_sample_s_sampleid"));
        logger.info("Request Item - " + inputs.getProperty("s_sample_requestitemid"));
        logger.info("Request Item Detail - " + inputs.getProperty("s_sample_requestitemdetailid"));
        logger.info("Test - " + inputs.getProperty("sdiworkitem_workitemid"));
        logger.info("Test Version - " + inputs.getProperty("sdiworkitem_workitemversionid"));
        logger.info("Test Instance - " + inputs.getProperty("sdiworkitem_workiteminstance"));

        // -----------------------------------------------------------
        // INPUT PARAMETERS
        // -----------------------------------------------------------
        String int_sampleIds = inputs.getProperty("s_sample_s_sampleid");
        String int_requestitemIds = inputs.getProperty("s_sample_requestitemid");
        String int_workitemid = inputs.getProperty("sdiworkitem_workitemid");
        String int_workitemversionid = inputs.getProperty("sdiworkitem_workitemversionid");
        String int_workiteminstance = inputs.getProperty("sdiworkitem_workiteminstance");

        QueryProcessor queryProcessor = this.getQueryProcessor();
        SafeSQL safeSQL = new SafeSQL();
        StringBuilder strSQL = new StringBuilder();

        // -----------------------------------------------------------
        // SQL QUERY
        // -----------------------------------------------------------
        strSQL.append("SELECT sw.keyid1 AS keyid1, sw.workitemid, sw.workitemversionid, ");
        strSQL.append("sw.workiteminstance, sw.workitemstatus, sw.u_priority AS request_priority, ");
        strSQL.append("sw.duedt, r.sitedepartmentid, r.accepteddt ");
        strSQL.append("FROM sdiworkitem sw ");
        strSQL.append("JOIN s_sample s ON sw.sdcid = 'Sample' AND sw.keyid1 = s.s_sampleid ");
        strSQL.append("JOIN s_requestitem ri ON ri.requestid = s.requestid ");
        strSQL.append("JOIN s_request r ON r.s_requestid = ri.requestid ");
        strSQL.append("AND ri.s_requestitemid = s.requestitemid ");
        strSQL.append("LEFT JOIN sdiworkitem rswi ON rswi.sdcid = 'LV_RequestItem' ");
        strSQL.append("AND rswi.keyid1 = ri.s_requestitemid ");
        strSQL.append("AND rswi.workitemid = sw.workitemid ");
        strSQL.append("AND rswi.workiteminstance = sw.workiteminstance ");
        strSQL.append("WHERE  ");
        strSQL.append("s.s_sampleid IN (").append(safeSQL.addIn(int_sampleIds, ";")).append(") ");
        strSQL.append("AND ri.s_requestitemid IN (").append(safeSQL.addIn(int_requestitemIds, ";")).append(") ");
        strSQL.append("AND sw.workitemid IN (").append(safeSQL.addIn(int_workitemid, ";")).append(") ");
        strSQL.append("AND sw.workitemversionid IN (").append(safeSQL.addIn(int_workitemversionid, ";")).append(") ");
        strSQL.append("AND sw.workiteminstance IN (").append(safeSQL.addIn(int_workiteminstance, ";")).append(") ");

        DataSet ds = queryProcessor.getPreparedSqlDataSet(strSQL.toString(), safeSQL.getValues());
        logger.info(ds.toString());
        safeSQL.reset();

        // -----------------------------------------------------------
        // GET CALENDAR ID FROM DEPARTMENT
        // -----------------------------------------------------------
        if (ds != null && ds.getRowCount() > 0) {

            StringBuilder sbCalendarID = new StringBuilder();
            sbCalendarID.append("SELECT calendarid FROM department WHERE departmentid ='");
            sbCalendarID.append(ds.getValue(0, "sitedepartmentid")).append("'");

            DataSet dsCalendarID = queryProcessor.getSqlDataSet(sbCalendarID.toString());
            logger.info("dsCalendarID --> \n" + dsCalendarID.toJSONString());

            String sCalendarID = dsCalendarID.getValue(0, "calendarid");
            logger.info("sCalendarID \n" + sCalendarID);


            List<DataSet> groupbyPriority = new ArrayList<>();
            groupbyPriority=ds.getGroupedDataSets("request_priority");

            String reqAccDate = ds.getValue(0,"accepteddt");
            M18NUtil mn = new M18NUtil(connectionInfo);
            Date acceptanceDate = mn.parseCalendar(reqAccDate, false).getTime();

            CalendarFactory factory = new CalendarFactory(connectionInfo.getConnectionId());
            LVCalendar calendar = factory.getCalendar(sCalendarID);
            String standardEndDate="";
            String rushEndDate="";
            for(DataSet eachPriorityDS : groupbyPriority){
                String priority=eachPriorityDS.getValue(0,"request_priority");


                if(priority.equalsIgnoreCase("Standard")){
                   String delayDays="10";

                    Calendar c1 = mn.parseCalendar(reqAccDate,false);
                    Logger.logDebug("***** CUST_INFO : c1 " + c1.getTime());

                    Calendar c2 = mn.parseCalendar(reqAccDate,false);
                    c2.add(Calendar.DAY_OF_MONTH, Integer.parseInt(delayDays));
                    Logger.logDebug("***** CUST_INFO : c2 " + c2.getTime());

                    List<CalendarItem> calendarItemsClean = new ArrayList<>();
                    try {
                        List<CalendarItem> calendarItems = new ArrayList<>(calendar.getCalendarItemsBetween(c1.toInstant(), c2.toInstant(), true));
                        logger.info("**** Cust Info : "+calendarItems.toString());

                        for (CalendarItem calendarItem : calendarItems) {
                            //if(calendarItem.getStartDate().compareTo(calendarItem.getEndDate()) == 0 && !timeIgnoringComparator(calendarItem.getStartDate(), c1.toInstant())){
                            if(calendarItem.getStartDate().toString().split("T")[0].equalsIgnoreCase(calendarItem.getEndDate().toString().split("T")[0]) && !timeIgnoringComparator(calendarItem.getStartDate(), c1.toInstant())){
                                calendarItemsClean.add(calendarItem);
                            }
                        }
                        Logger.logDebug("***** CUST_INFO : calendarItems " + calendarItems.size() + " calendarItemsClean " + calendarItemsClean.size());

                        Calendar cTemp = mn.parseCalendar(mn.format((Calendar) c2.clone(),false),false);
                        Logger.logInfo("***** Cust_Info :"+ cTemp.getTime());
                        while(calendarItemsClean.size()>0){

                            cTemp.add(Calendar.DAY_OF_MONTH, calendarItemsClean.size());
                            calendarItems.clear();
                            calendarItemsClean.clear();
                            Logger.logDebug("***** CUST_INFO : FROM " + c2.getTime() + " TO " + cTemp.getTime());
                            calendarItems.addAll(calendar.getCalendarItemsBetween(c2.toInstant(), cTemp.toInstant(), true));
                            for (CalendarItem calendarItem : calendarItems) {
                                if(calendarItem.getStartDate().toString().split("T")[0].equalsIgnoreCase(calendarItem.getEndDate().toString().split("T")[0]) && !timeIgnoringComparator(calendarItem.getStartDate(), c2.toInstant())){//mofified for defect 12559
                                    calendarItemsClean.add(calendarItem);
                                }
                            }
                            Logger.logDebug("***** CUST_INFO : calendarItems " + calendarItems.size() + " calendarItemsClean " + calendarItemsClean.size());

                            c2 = (Calendar) cTemp.clone();
                        }

                        standardEndDate = mn.format(cTemp,false);
                        Logger.logDebug("***** CUST_INFO : FINAL DATE Subtracted " + standardEndDate);


                    } catch (SapphireException e) {
                        this.logger.info("Failed to load Exclude Calendar Items for Calendar " + calendar.getId());
                    }


                }
                if(priority.equalsIgnoreCase("Rush")){
                    String delayDays="5";

                    Calendar c1 = mn.parseCalendar(reqAccDate,false);
                    Logger.logDebug("***** CUST_INFO : c1 " + c1.getTime());

                    Calendar c2 = mn.parseCalendar(reqAccDate,false);
                    c2.add(Calendar.DAY_OF_MONTH, Integer.parseInt(delayDays));
                    Logger.logDebug("***** CUST_INFO : c2 " + c2.getTime());

                    List<CalendarItem> calendarItemsClean = new ArrayList<>();
                    try {
                        List<CalendarItem> calendarItems = new ArrayList<>(calendar.getCalendarItemsBetween(c1.toInstant(), c2.toInstant(), true));
                        logger.info("**** Cust Info : "+calendarItems.toString());

                        for (CalendarItem calendarItem : calendarItems) {
                            //if(calendarItem.getStartDate().compareTo(calendarItem.getEndDate()) == 0 && !timeIgnoringComparator(calendarItem.getStartDate(), c1.toInstant())){
                            if(calendarItem.getStartDate().toString().split("T")[0].equalsIgnoreCase(calendarItem.getEndDate().toString().split("T")[0]) && !timeIgnoringComparator(calendarItem.getStartDate(), c1.toInstant())){
                                calendarItemsClean.add(calendarItem);
                            }
                        }
                        Logger.logDebug("***** CUST_INFO : calendarItems " + calendarItems.size() + " calendarItemsClean " + calendarItemsClean.size());

                        Calendar cTemp = mn.parseCalendar(mn.format((Calendar) c2.clone(),false),false);
                        Logger.logInfo("***** Cust_Info :"+ cTemp.getTime());
                        while(calendarItemsClean.size()>0){

                            cTemp.add(Calendar.DAY_OF_MONTH, calendarItemsClean.size());
                            calendarItems.clear();
                            calendarItemsClean.clear();
                            Logger.logDebug("***** CUST_INFO : FROM " + c2.getTime() + " TO " + cTemp.getTime());
                            calendarItems.addAll(calendar.getCalendarItemsBetween(c2.toInstant(), cTemp.toInstant(), true));
                            for (CalendarItem calendarItem : calendarItems) {
                                if(calendarItem.getStartDate().toString().split("T")[0].equalsIgnoreCase(calendarItem.getEndDate().toString().split("T")[0]) && !timeIgnoringComparator(calendarItem.getStartDate(), c2.toInstant())){//mofified for defect 12559
                                    calendarItemsClean.add(calendarItem);
                                }
                            }
                            Logger.logDebug("***** CUST_INFO : calendarItems " + calendarItems.size() + " calendarItemsClean " + calendarItemsClean.size());

                            c2 = (Calendar) cTemp.clone();
                        }

                       rushEndDate = mn.format(cTemp,false);
                        Logger.logDebug("***** CUST_INFO : FINAL DATE Subtracted " + rushEndDate);


                    } catch (SapphireException e) {
                        this.logger.info("Failed to load Exclude Calendar Items for Calendar " + calendar.getId());
                    }


                }




            }

            for(int i =0 ;i<ds.getRowCount();i++){
                if (ds.getValue(i,"request_priority").equalsIgnoreCase("Standard")) {
                    ds.setDate(i,"duedt",standardEndDate);

                }
                else if (ds.getValue(i,"request_priority").equalsIgnoreCase("Rush")) {
                    ds.setDate(i,"duedt",rushEndDate);

                }
                else{
                    continue;
                }

            }

            // -----------------------------------------------------------
            // UPDATE SDIWORKITEM
            // -----------------------------------------------------------
           // String dueDate = "2026-01-09 05:00:25.933";

            safeSQL.reset();
            logger.info("ds dataset rowcount: " + ds.getRowCount());

            HashMap<String, Object> hmRFWF = new HashMap<String, Object>();

            hmRFWF.put("sdcid", "Sample");
            hmRFWF.put("keyid1", ds.getColumnValues("keyid1", ";"));
            hmRFWF.put("workitemid", ds.getColumnValues("workitemid", ";"));
            hmRFWF.put("workiteminstance", ds.getColumnValues("workiteminstance", ";"));
            hmRFWF.put("u_priority", ds.getColumnValues("request_priority", ";"));
            hmRFWF.put("propsmatch", "Y");
            hmRFWF.put("duedt",ds.getColumnValues("duedt", ";") );

            try {
                this.getActionProcessor().processAction("EditSDIWorkItem", "1", hmRFWF);
            } catch (Exception ex) {
                logger.error("Error while updating SDIWorkItem", ex);
                throw new SapphireException("Failed to update SDIWorkItem", ex);
            }
        }
    }

    private boolean timeIgnoringComparator(Instant I1, Instant I2) {
        Logger.logDebug(getClass().getSimpleName(),"Method timeIgnoringComparator START");

        boolean bFlag = false;
        M18NUtil mn = new M18NUtil(connectionInfo);
        Date date = Date.from(I1);
        Calendar c1 = Calendar.getInstance();
        c1.setTime(date);
        Date date1 = Date.from(I2);
        Calendar c2 = Calendar.getInstance();
        c2.setTime(date1);

        Calendar cC1 = mn.parseCalendar(mn.format((Calendar) c1.clone(),false),false);
        Calendar cC2 = mn.parseCalendar(mn.format((Calendar) c2.clone(),false),false);
        Logger.logDebug("***** CUST_INFO before : cC1 " + cC1.getTime() + " cC2 " + cC2.getTime() + " bFlag " + bFlag);
        cC1.set(Calendar.HOUR_OF_DAY, 0);
        cC1.set(Calendar.MINUTE, 0);
        cC1.set(Calendar.SECOND, 0);
        cC1.set(Calendar.MILLISECOND, 0);
        cC2.set(Calendar.HOUR_OF_DAY, 0);
        cC2.set(Calendar.MINUTE, 0);
        cC2.set(Calendar.SECOND, 0);
        cC2.set(Calendar.MILLISECOND, 0);
        Logger.logDebug("***** CUST_INFO after : cC1 " + cC1.getTime() + " cC2 " + cC2.getTime() + " bFlag " + bFlag);
        if(cC1.compareTo(cC2) == 0){
            bFlag = true;
        }

        Logger.logDebug("***** CUST_INFO : c1 " + c1.getTime() + " c2 " + c2.getTime() + " bFlag " + bFlag);
        Logger.logDebug(getClass().getSimpleName(),"Method timeIgnoringComparator END");
        return bFlag;
    }
}

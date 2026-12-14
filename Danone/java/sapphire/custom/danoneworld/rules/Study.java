package sapphire.custom.danoneworld.rules;

import java.util.ArrayList;
import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

/*
 * Copyright (c) 2010 LabVantage. All rights reserved.
 * This software and documentation is the confidential and proprietary
 * information of LabVantage. ("Confidential Information").
 * You shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement you
 * entered into with LabVantage.
 * If you are not authorized by LabVantage to utilize this
 * software and/or documentation, you must immediately discontinue any
 * further use or viewing of this software and documentation.
 * Violaters will be prosecuted to the fullest extent of the law by
 * LabVantage.
 *
 * Developed by LabVantage.
 * 265 Davidson Avenue
 * Somerset, NJ 08873
 *
 * Description:     A notification is triggered when a modification is done in the Study maintenance page.Add this notification in PostSave
 *                  of the Study maintenance page opened with Edit button only, in order a notification is not sent for each elements
 *                  modified at Study level, but when the CSM user save a modification in this page.
 *                  Edit JS: Implemented previously in 'StudyEmailNotif' and then transferred and adjusted to SDCRule for BAMBOO-14.
 *
 * @author: JSchmidt
 * jschmidt:$
 * $Revison:$
 * 2021-06-22:$
 * :$
 * FRS: 17c
 *
 */

public class Study extends BaseSDCRules {



    @Override
    public boolean requiresBeforeEditImage() {
        return true;
    }


    public void postEdit( SDIData sdidata, PropertyList pl ) throws SapphireException {

        Logger.logInfo(this.getClass().getSimpleName(),"Methode postEdit on Study START...");
        DataSet dsPrimary = sdidata.getDataset("primary");
        if (dsPrimary.isValidColumn("u_studymanager")) {
            Logger.logInfo(this.getClass().getSimpleName(),"UTHRECH Study Added");
            collectUpdatedColumns(sdidata);
            studyEmailNotif(pl, sdidata);
        }
        Logger.logInfo(this.getClass().getSimpleName(),"Methode postEdit on Study END");

    }

    public void postAdd( SDIData sdidata, PropertyList pl ) throws SapphireException {

        Logger.logInfo(this.getClass().getSimpleName(),"RULES postAdd on Study START...");
        DataSet dsPrimary = sdidata.getDataset("primary");
        if (dsPrimary.isValidColumn("u_studymanager")) {
            Logger.logInfo(this.getClass().getSimpleName(),"UTHRECH Study Updated");
            collectUpdatedColumns(sdidata);
            studyEmailNotif( pl , sdidata );
        }


        Logger.logInfo(this.getClass().getSimpleName(),"RULES postAdd on Study END");
    }




    public void studyEmailNotif( PropertyList pl, SDIData sdidata) throws SapphireException{

        Logger.logInfo("**************Action StudyEmailNotif Start********************");
        /*Variable for the Current Study*/
        String sStudyid = pl.getProperty("keyid1");
        /*Variable for message error*/
        StringBuilder sbMsgError = new StringBuilder();
        /*variable to get the current user*/
        String sCurrentUser=connectionInfo.getSysuserId();
        Logger.logInfo("***********sCurrentUser:"+sCurrentUser);
        /*variable to get email From for action SendMail*/
        String sEmailFrom=getEmailForTheCurrentUser(sCurrentUser);
        Logger.logInfo("***********sEmailFrom:"+sEmailFrom);

        /*variable to get To for  action SendMail*/
        String sEmailTo=getEmailForTo(sStudyid);
        Logger.logInfo("***********sEmailTo:"+sEmailTo);

        if("".equals(sEmailFrom)){

            sbMsgError.append("<font color=\"red\"> <strong> Warning! Please, define your email in the system. </strong></font>");
            Logger.logInfo("********sbMsgError.toString():"+sbMsgError.toString());
            throw new SapphireException(getTranslationProcessor().translate(sbMsgError.toString()));

        }else if("".equals(sEmailTo)){

            sbMsgError.append("<font color=\"red\"> <strong> Warning! Please, define the email of the recipient for the current study. </strong></font>");
            Logger.logInfo("********sbMsgError.toString():"+sbMsgError.toString());
            throw new SapphireException(getTranslationProcessor().translate(sbMsgError.toString()));

        }else{

            String sCC=setEmailCC(sStudyid,"CALIEmail_U_LMC_KU","CALIEmail_SGP_LMC_KU");
            StringBuilder sSubject=setObject(sStudyid);
            StringBuilder sbMessage=setMessage(sStudyid,sCurrentUser, sdidata);

            Logger.logInfo("***********sCC:"+sCC);
            Logger.logInfo("***********sSubject:"+sSubject);
            Logger.logInfo("***********sbMessage:"+sbMessage);


            pl.setProperty("from", sEmailFrom);
            pl.setProperty("to", sEmailTo);
            pl.setProperty("cc",sCC);
            pl.setProperty("subject",sSubject.toString());
            pl.setProperty("message",sbMessage.toString());
            pl.setProperty("mailformat","html");
            getActionProcessor().processAction("SendMail", "1", pl);

            pl.put("msg","Operation Successful");


        }


        Logger.logInfo("**************Action StudyEmailNotif End********************");


    }

    /*Email of the user which triggers the notification Error message to display if empty email: Warning! Please, define your email in the system.*/
    public String getEmailForTheCurrentUser(String sCurrentUser){

        Logger.logInfo("**************Methode getEmailForTheCurrentUser Start********************");

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append("select email ");
        sbSQL.append("FROM sysuser ");
        sbSQL.append("WHERE sysuserid='");
        sbSQL.append(sCurrentUser);
        sbSQL.append("' ");

        Logger.logInfo("*********sbSQL", sbSQL);

        DataSet dsEmail = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

        Logger.logInfo("**************Methode getEmailForTheCurrentUser End********************");



        return dsEmail.getColumnValues("email", "");
    }

    /*Email defined in the organization of the study (u_email field created on BAMBOO system). If empty, email defined in the "u_email_notif_lmc" field in the study. Error message to display if empty email: Warning! Please, define the emailof the recipient for the current study.*/
    public String getEmailForTo(String sStudyid){

        Logger.logInfo("**************Methode getEmailForTo Start********************");


        String sEmailTo= getEmailFromOrganisation(sStudyid);

        Logger.logInfo("*********sEmailTo1:", sEmailTo);

        if("".equals(sEmailTo)){

            sEmailTo= getEmailNotifLMC(sStudyid);

        }

        Logger.logInfo("********sEmailTo2:",sEmailTo);


        Logger.logInfo("**************Methode getEmailForTo End********************");

        return sEmailTo;
    }

    /*LMC Utrecht KU email for Utrecht: Defined in BAMBOO variable named “CALIEmail_U_LMC_KU”
    LMC SGP KU email for Singapore: Defined in BAMBOO variable named “CALIEmail_SGP_LMC_KU”
    If the study's Organization equals to Utrecht-Singapore Department, send to these two variables.
     */
    public String setEmailCC(String sStudyid,String sCaliEmailU,String sCaliEmailSGP){

        Logger.logInfo("**************Methode setEmailCC Start********************");


        String sCC="";


        String sOrganisation=getOrganisationFromCurrentStudy(sStudyid);

        Logger.logInfo("***********sOrganisation:"+sOrganisation);

        boolean bOUS=sOrganisation.contains("S-NL6DAPH");



        if(bOUS==true){

            sCC=getEmailFromCaliEmailUSGP(sCaliEmailU, sCaliEmailSGP);

        }else if(bOUS==false){

            boolean bOU=sOrganisation.contains("S-NL6");

            if(bOU==true){

                sCC=getEmailFromCaliEmailU(sCaliEmailU);

            }else if(bOU==false){

                boolean bOS=sOrganisation.contains("S-DAPH");

                if(bOS==true){

                    sCC=getEmailFromCaliEmailSGP(sCaliEmailSGP);

                }else if(bOS==true){

                    sCC="";
                }

            }

        }

        Logger.logInfo("*************sCC:"+sCC);


        Logger.logInfo("**************Methode setEmailCC End********************");

        return sCC;

    }


    /*LMC Utrecht KU email for Utrecht: Defined in BAMBOO variable named “CALIEmail_U_LMC_KU” LMC SGP KU email for Singapore: Defined in BAMBOO variable named “CALIEmail_SGP_LMC_KU”If the study's Organization equals to Utrecht-Singapore Department, send to these two variables.*/
    public String getEmailFromCaliEmailUSGP(String sCaliEmailU,String sCaliEmailSGP){

        Logger.logInfo("**************Methode getEmailFromCaliEmailUSGP Start********************");

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append("select value  ");
        sbSQL.append("from u_variables where u_variablesid='");
        sbSQL.append(sCaliEmailU);
        sbSQL.append("' ");
        sbSQL.append("or u_variablesid='");
        sbSQL.append(sCaliEmailSGP);
        sbSQL.append("' ");

        Logger.logInfo("*********sbSQL", sbSQL);

        DataSet dsEmailVariableCaliEmail = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

        Logger.logInfo("**************Methode getEmailFromCaliEmailUSGP End********************");

        return dsEmailVariableCaliEmail.getColumnValues("value", ";");
    }


    /*LMC Utrecht KU email for Utrecht: Defined in BAMBOO variable named “CALIEmail_U_LMC_KU” LMC SGP KU email for Utrechet two variables.*/
    public String getEmailFromCaliEmailU(String sCaliEmailU){

        Logger.logInfo("**************Methode getEmailFromCaliEmailU Start********************");

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append("select value  ");
        sbSQL.append("from u_variables where u_variablesid='");
        sbSQL.append(sCaliEmailU);
        sbSQL.append("' ");

        Logger.logInfo("*********sbSQL", sbSQL);

        DataSet dsEmailVariableCaliEmailU = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

        Logger.logInfo("**************Methode getEmailFromCaliEmailU End********************");

        return dsEmailVariableCaliEmailU.getColumnValues("value", ";");
    }

    /*LMC Utrecht KU email for Sangapour: Defined in BAMBOO variable named “CALIEmail_SGP_LMC_KU” LMC SGP KU email for Sangapour two variables.*/
    public String getEmailFromCaliEmailSGP(String sCaliEmailSGP){

        Logger.logInfo("**************Methode getEmailFromCaliEmailSGP Start********************");

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append("select value  ");
        sbSQL.append("from u_variables where u_variablesid='");
        sbSQL.append(sCaliEmailSGP);
        sbSQL.append("' ");

        Logger.logInfo("*********sbSQL", sbSQL);

        DataSet dsEmailVariableCaliEmailSGP = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

        Logger.logInfo("**************Methode getEmailFromCaliEmailSGP End********************");

        return dsEmailVariableCaliEmailSGP.getColumnValues("value", ";");
    }

    /*If Study creation:CALI: Study (Study– Study Name)is created If Study modification:CALI: Study (Study – Study Name)has been modified*/
    public StringBuilder setObject(String sStudyid){

        Logger.logInfo("**************Methode setObject Start********************");

        StringBuilder sbObject = new StringBuilder();



        String sModTool=getModToolFromCurrentStudy(sStudyid);


        if("EditSDI".equals(sModTool)){

            sbObject.append("CALI: Study ");
            sbObject.append(sStudyid);
            sbObject.append(" has been modified");



        }else if("AddSDI".equals(sModTool)){

            sbObject.append("CALI: Study ");
            sbObject.append(sStudyid);
            sbObject.append(" is created");

        }


        Logger.logInfo("**************Methode setObject End********************");

        return sbObject;

    }
    /*Dear, Please be informed that the (Study – Study Name) Study has been created or modified by (Study - Modby field - User description) today. Best Regards,CALI Team.*/
    public StringBuilder setMessage( String sStudyid, String sCurrentUser, SDIData sdidata){

        StringBuilder sbMessage = new StringBuilder();

        String sModTool=getModToolFromCurrentStudy(sStudyid);

        String sSysUserDesc=getSysUserDescForStudyModified(sCurrentUser);
        String sTableEmail = collectUpdatedColumns(sdidata);
        if ("AddSDI".equals(sModTool)) {

            sbMessage.append("Dear,<br/>");
            sbMessage.append("Please be informed that the ").append(sStudyid).append(" Study has been created ");
            sbMessage.append("by ").append(sSysUserDesc).append(" today.<br/>");
            sbMessage.append("Best Regards,  <br/>");
            sbMessage.append("CALI Team.");


        }else if("EditSDI".equals(sModTool)){


            sbMessage.append("Dear,<br/>");
            sbMessage.append("Please be informed that the ").append(sStudyid).append(" Study has been modified ");
            sbMessage.append("by ").append(sSysUserDesc).append(" today.<br/>");
            sbMessage.append("<br/>");
            sbMessage.append(sTableEmail).append("<br/>");
            sbMessage.append("<br/>");
            sbMessage.append("Best Regards, <br/>");
            sbMessage.append("CALI Team.");

        }



        return sbMessage;
    }


    /*get Email defined in the organization of the study (u_email field created on BAMBOO system). */
    public String getEmailFromOrganisation(String sStudyid){

        Logger.logInfo("**************Methode getEmailFromOrganisation Start********************");

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append("select u_email  ");
        sbSQL.append("FROM department d,s_study s ");
        sbSQL.append("where s.securitydepartment=d.departmentid ");
        sbSQL.append("and s.s_studyid='");
        sbSQL.append(sStudyid);
        sbSQL.append("'");

        Logger.logInfo("*********sbSQL", sbSQL);

        DataSet dsEmailOrganisation = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

        Logger.logInfo("**************Methode getEmailFromOrganisation End********************");

        return dsEmailOrganisation.getColumnValues("u_email", "");
    }


    /*get u_email_notif_lmc from the current Study*/
    public String getEmailNotifLMC(String sStudyid){

        Logger.logInfo("**************Methode getEmailNotifLMC Start********************");

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append("select u_email_notif_lmc  ");
        sbSQL.append("FROM s_study ");
        sbSQL.append("where s_studyid='");
        sbSQL.append(sStudyid);
        sbSQL.append("'");

        Logger.logInfo("*********sbSQL", sbSQL);

        DataSet dsEmailNotifLMC = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

        Logger.logInfo("**************Methode getEmailNotifLMC End********************");

        return dsEmailNotifLMC.getColumnValues("u_email_notif_lmc", "");
    }

    /*get Organisation from current Study*/
    public String getOrganisationFromCurrentStudy(String sStudyid){

        Logger.logInfo("**************Methode getOrganisationFromCurrentStudy Start********************");

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append("select securitydepartment  ");
        sbSQL.append("FROM s_study ");
        sbSQL.append("where s_studyid='");
        sbSQL.append(sStudyid);
        sbSQL.append("'");

        Logger.logInfo("*********sbSQL", sbSQL);

        DataSet dsOrganisation = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

        Logger.logInfo("**************Methode getOrganisationFromCurrentStudy End********************");

        return dsOrganisation.getColumnValues("securitydepartment", "");

    }

    /*get modtool to define if an Add or an Edit*/
    public String getModToolFromCurrentStudy(String sStudyid){

        Logger.logInfo("**************Methode getModToolFromCurrentStudy Start********************");

        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append("select modtool  ");
        sbSQL.append("from s_study where s_studyid='");
        sbSQL.append(sStudyid);
        sbSQL.append("' ");

        Logger.logInfo("*********sbSQL", sbSQL);

        DataSet dsModTool = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());

        Logger.logInfo("**************Methode getModToolFromCurrentStudy End********************");

        return dsModTool.getColumnValues("modtool", "");
    }

    /*get User description for modfied Study*/
    public String getSysUserDescForStudyModified(String sCurrentUser){


        Logger.logInfo("**************Methode getSysUserDescForStudyModified Start********************");


        StringBuffer sbSQL = new StringBuffer();
        sbSQL.append("select sysuserdesc ");
        sbSQL.append("from sysuser ");
        sbSQL.append("where sysuserid='");
        sbSQL.append(sCurrentUser);
        sbSQL.append("' ");

        Logger.logInfo("*********sbSQL", sbSQL);

        DataSet dsModBySysUserDesc = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());


        String sSysUserDesc=dsModBySysUserDesc.getColumnValues("sysuserdesc", "");

        Logger.logInfo("******sSysUserDesc:"+sSysUserDesc);

        Logger.logInfo("**************Methode getSysUserDescForStudyModified End********************");
        return sSysUserDesc;


    }

    final void info(String msg){
        logger.info(new StringBuilder("******* CUST-INFO : ").append(msg).toString());
    }

    public String collectUpdatedColumns ( SDIData sdidata ) {

        Logger.logInfo("**************Methode collectUpdatedColumns Starts********************");

        DataSet dsPrimary = sdidata.getDataset("primary");
        String[] tableCols = dsPrimary.getColumns();

        //DataSet with values that have been changed on page
        DataSet dsChangedValues = new DataSet();

        //Table columns for HTML table in Email
        ArrayList<String> tableColumns = new ArrayList<String>();
        tableColumns.add("Column");
        tableColumns.add("New Value");

        //DataSet which collects updated columns
        dsChangedValues.addColumn(tableColumns.get(0), DataSet.STRING);
        dsChangedValues.addColumn(tableColumns.get(1), DataSet.STRING);

        //Columns which are ignored for the check which columns have been changed on page
        ArrayList<String> ignoredCols = new ArrayList<String>();
        ignoredCols.add("moddt");
        ignoredCols.add("tracelogid");
        ignoredCols.add("modtool");

        int rowCountNewDS = 0;
        if (dsPrimary.getRowCount() > 0) {
            dsPrimary.showData();
            for (int j = 0; j < dsPrimary.getColumnCount(); j++) {
                if (hasPrimaryValueChanged(dsPrimary, 0, tableCols[j]) && !ignoredCols.contains(tableCols[j])) {

                    //add new row
                    dsChangedValues.addRow(rowCountNewDS);

                    //fill in Column label
                    StringBuffer sbSQL = new StringBuffer("select ColumnLabel from SysColumn ");
                    sbSQL.append(" where tableid = 's_study' AND ColumnId = ? ");
                    DataSet dsColLabel = getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(), new Object[]{tableCols[j]});
                    dsChangedValues.setString(rowCountNewDS, tableColumns.get(0), dsColLabel.getValue(0, dsColLabel.getColumnId(0)));
                    dsColLabel.reset();

                    //fill in new value in DataSet
                    dsChangedValues.setString(rowCountNewDS, tableColumns.get(1), dsPrimary.getValue(0, tableCols[j]));
                    logger.info("Value changed: " + dsChangedValues.getValue(rowCountNewDS, tableColumns.get(0)) + ": " + dsChangedValues.getValue(rowCountNewDS, tableColumns.get(1)) + "");
                    rowCountNewDS++;
                }
            }
        }


        String tableEmail = createTable( dsChangedValues, tableColumns );
        Logger.logInfo("**************Methode collectUpdatedColumns Ends********************");
        return tableEmail;
    }

    private String createTable(DataSet dsChangedValues, ArrayList<String> tableColumns) {

        Logger.logInfo("**************Methode createTable Start********************");
        StringBuilder sbSamplelistinfo = new StringBuilder("<table style=\"width: 50%;border-collapse: collapse;\" border=\"1\">");
        sbSamplelistinfo.append( "<tr><td><b>" ).append(tableColumns.get(0)).append("<b></td>");
        sbSamplelistinfo.append( "<td><b>" ).append(tableColumns.get(1)).append("<b></td><tr>");

        for (int i = 0; i < dsChangedValues.size(); i++) {
            sbSamplelistinfo.append( "<tr>" );
            for (int j = 0; j < dsChangedValues.getColumnCount(); j++) {
                sbSamplelistinfo.append( "<td style=\"width: 25%;\">" ).append(dsChangedValues.getValue(i, dsChangedValues.getColumnId(j))).append("</td style=\"width: 25%;\">");
            }
            sbSamplelistinfo.append( "<tr>" );
        }
        sbSamplelistinfo.append( "<table>" );

        Logger.logInfo("Table: " +  sbSamplelistinfo.toString());
        Logger.logInfo("**************Methode createTable End********************");
        return sbSamplelistinfo.toString();
    }

}
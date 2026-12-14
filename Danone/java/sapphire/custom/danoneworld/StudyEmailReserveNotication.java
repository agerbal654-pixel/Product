package sapphire.custom.danoneworld;



        import sapphire.SapphireException;
        import sapphire.accessor.ActionProcessor;
        import sapphire.accessor.QueryProcessor;
        import sapphire.action.BaseAction;
        import sapphire.util.DataSet;
        import sapphire.util.Logger;
        import sapphire.xml.PropertyList;

/**
 *A notification is triggered when a modification is done in the Study maintenance page.Add this notification in PostSave of the Study maintenance page opened with Edit button only, in order a notification is not sent for each elements modified at Study level, but when the CSM user save a modification in this page.
 *Include more details in email notification to LMC, upon study creation/modification, such as "change of study status" or "Reservation has been made"
 * @author Souravd
 * @creation 2021/06/01
 * @page StudyUtrechtMaint
 * @FRS FRS 151120_FDS_DANONE_UTRECHT_V12.8
 *
 */


public class StudyEmailReserveNotication extends BaseAction {


    QueryProcessor qp = null;
    ActionProcessor ap = null;

    public void processAction(PropertyList pl) throws SapphireException {

        Logger.logInfo("**************Action StudyEmailNotif Start********************");
        /*Variable for the Current Study*/
        String sStudyid = pl.getProperty("sStudyid");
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
            Logger.logInfo("********sbMsgError.toString():"+ sbMsgError);
            pl.put("msg",sbMsgError.toString());

        }else if("".equals(sEmailTo)){

            sbMsgError.append("<font color=\"red\"> <strong> Warning! Please, define the email of the recipient for the current study. </strong></font>");
            Logger.logInfo("********sbMsgError.toString():"+ sbMsgError);
            pl.put("msg",sbMsgError.toString());

        }else{

            String sCC=setEmailCC(sStudyid,"CALIEmail_U_LMC_KU","CALIEmail_SGP_LMC_KU");
            StringBuilder sSubject=setObject(sStudyid);
            StringBuilder sbMessage=setMessage(sStudyid,sCurrentUser);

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

    /*LMC Utrecht KU email for Utrecht: Defined in BAMBOO variable named �CALIEmail_U_LMC_KU�
    LMC SGP KU email for Singapore: Defined in BAMBOO variable named �CALIEmail_SGP_LMC_KU�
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


    /*LMC Utrecht KU email for Utrecht: Defined in BAMBOO variable named �CALIEmail_U_LMC_KU� LMC SGP KU email for Singapore: Defined in BAMBOO variable named �CALIEmail_SGP_LMC_KU�If the study's Organization equals to Utrecht-Singapore Department, send to these two variables.*/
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


    /*LMC Utrecht KU email for Utrecht: Defined in BAMBOO variable named �CALIEmail_U_LMC_KU� LMC SGP KU email for Utrechet two variables.*/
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

    /*LMC Utrecht KU email for Sangapour: Defined in BAMBOO variable named �CALIEmail_SGP_LMC_KU� LMC SGP KU email for Sangapour two variables.*/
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

    /*If Study creation:CALI: Study (Study� Study Name)is created If Study modification:CALI: Study (Study � Study Name)has been modified*/
    public StringBuilder setObject(String sStudyid){

        Logger.logInfo("**************Methode setObject Start********************");

        StringBuilder sbObject = new StringBuilder();

            sbObject.append("CALI: Study ").append(sStudyid).append(" reservation");

        Logger.logInfo("**************Methode setObject End********************");

        return sbObject;

    }
    /*Dear, Please be informed that the (Study � Study Name) Study has been created or modified by (Study - Modby field - User description) today. Best Regards,CALI Team.*/
    public StringBuilder setMessage(String sStudyid,String sCurrentUser){

        StringBuilder sbMessage = new StringBuilder();


            sbMessage.append("Dear,<br/>");
            sbMessage.append("Please be informed that Reservation has been made for the ").append(sStudyid).append(" Study .<br/>");
            sbMessage.append("Best Regards,  <br/>");
            sbMessage.append("CALI Team.");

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




}

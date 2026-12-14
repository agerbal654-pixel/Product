package sapphire.custom.danoneworld.pallet;

//import java.util.ArrayList;
//import java.util.Arrays;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.custom.danoneworld.util.StringUtil;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class ChangeGRUDBatch extends BaseAction {

    private PropertyList pl;
    private QueryProcessor qp;
    private ActionProcessor ap;

    @Override
    public void processAction(PropertyList properties) throws SapphireException {
        info("Action ChangeGRUDBatch START");
        qp = getQueryProcessor();
        pl = properties;

        String batchid = pl.getProperty("keyid1", "");
        String grading = pl.getProperty("gradevalue", "");
        String reason = pl.getProperty("reasoncode", "");
        String usage = pl.getProperty("usagedecision", "");
        String remarks = pl.getProperty("remarks", "");
        String skipbatchtosapwithoutusgdec = pl.getProperty("skipbatchtosapwithoutusgdec", "N");
        StringBuilder sb = new StringBuilder();
        sb.append(" pl == ");
        sb.append(pl.toJSONString());
        lg(sb.toString());



        // PropertyList pl = new PropertyList();
        // pl.setProperty("sdcid", "Batch");
        // pl.setProperty("keyid1", batchid);



    /* By IA - 08/01/2016 */
        // Mandatory field check
        // Now we might get multi-lines for each Batch for the reftypes

        String CurrentUser = connectionInfo.getSysuserId();
        String SecDept = connectionInfo.getDefaultDepartment();

        lg(" CurrentUser == " + CurrentUser);
        lg(" SecDept == " + SecDept);


        String[] Batchids = batchid.split(";", -1);
        String[] Gradings = grading.split(";", -1);
        String[] Reasons = reason.split(";", -1);
        //Added by sudiptab on 07.09.2022
        String[] Usage = usage.split(";", -1);
        String[] Remarks = remarks.split(";", -1);

        for (int i = 0; i < Batchids.length; i++) {
            lg(" Batchids[i] == " + Batchids[i]);
            lg(" Reasons[i] == " + Reasons[i]);
            lg(" Gradings[i] == " + Gradings[i]);
            //Added by sudiptab on 07.09.2022
            lg(" Usage[i] == " + Usage[i]);
            lg(" Remarks[i] == " + Remarks[i]);

            StringBuilder sbSQL = new StringBuilder("");
            sbSQL.append("SELECT rwk.u_usagedecision_batch, ");
            sbSQL.append("  rwk.GRADINGMANDATORY, ");
            sbSQL.append("  rwk.REASONMANDATORY ");
            sbSQL.append("FROM U_Ssccgraderewk rwk, Departmentsysuser dsu, s_batch sb ");
            //sbSQL.append("INNER JOIN Departmentsysuser dsu ");
            //sbSQL.append("ON dsu.Departmentid = Rwk.Securitydepartment ");
            //sbSQL.append("INNER JOIN s_batch sb ");
            //sbSQL.append("ON Rwk.u_usagedecision_batch = '");
            //sbSQL.append(usage);
            //sbSQL.append("' ");
            sbSQL.append("WHERE dsu.Departmentid = Rwk.Securitydepartment and dsu.Sysuserid  = '");
            sbSQL.append(CurrentUser);
            sbSQL.append("' ");
            sbSQL.append("AND s_batchid = '");
            sbSQL.append(Batchids[i]);
            sbSQL.append("' ");
            sbSQL.append("and Rwk.u_usagedecision_batch ");
            if (usage.equals("")){
            	sbSQL.append("is null ");
            } else {
            	sbSQL.append("=").append("'").append(usage).append("' ");
            }
            lg(sbSQL.toString());
            //lg("TEST START");
            DataSet dsSQL = qp.getSqlDataSet(sbSQL.toString());
            //lg("TEST END");
            //lg(" dsSQL == ");
            dsSQL.showData();



            // is there at least a user dept where grading is not mandatory?

            HashMap<String, String> hmgrMandarory = new HashMap<String, String>();
            hmgrMandarory.put("gradingmandatory", "N");
            DataSet dsgrMan = dsSQL.getFilteredDataSet(hmgrMandarory);
            lg(" dsgrMan == ");
            dsgrMan.showData();

            if ((dsgrMan == null || dsgrMan.getRowCount() <= 0) && Gradings[i].isEmpty()) {
                lg(" grading is mandatory on all user depts and grading is empty!");
                sb = new StringBuilder();
                sb.append("Grading is required for status = ( ");
                sb.append(dsSQL.getValue(0, "u_usagedecision_batch"));
                sb.append(" ) on all departements to which the user = ( " + CurrentUser + " ) belongs to");
                throw new SapphireException(sb.toString());
            }
            // is there at least a user dept where reason is not mandatory?

            HashMap<String, String> hmreMandatory = new HashMap<String, String>();
            hmreMandatory.put("reasonmandatory", "N");
            DataSet dsreMan = dsSQL.getFilteredDataSet(hmreMandatory);
            lg(" dsreMan == ");
            dsreMan.showData();



            if ((dsreMan == null || dsreMan.getRowCount() <= 0) && Reasons[i].isEmpty()) {
                lg(" reason is mandatory on all user depts and reason is empty!");
                sb = new StringBuilder();
                sb.append(" Reason is required for status = ( ");
                sb.append(dsSQL.getValue(0, "u_usagedecision_batch"));
                sb.append(" ) on all departements to which the user = ( " + CurrentUser + " ) belongs to");
                throw new SapphireException(sb.toString());
            }

            PropertyList ple = new PropertyList();

            lg(" Batchids[i] == " + Batchids[i]);
            lg(" Reasons[i] == " + Reasons[i]);

            ple.setProperty("sdcid", "Batch");
            ple.setProperty("keyid1", Batchids[i]);



            if (grading.length() > 0)
                ple.setProperty("u_gradingid", Gradings[i]);

            if (reason.length() > 0)
                ple.setProperty("u_reasoncode", Reasons[i]);

            if (usage.length() > 0)
                //ple.setProperty("u_usagedecision_batch", usage);
                //Added by sudiptab on 07.09.2022
                ple.setProperty("u_usagedecision_batch", Usage[i]);

            if (remarks.length() > 0)
                //ple.setProperty("u_decisionremarks", remarks);
                //Added by sudiptab on 07.09.2022
                ple.setProperty("u_decisionremarks", Remarks[i]);

            if (skipbatchtosapwithoutusgdec.equals("Y"))
                ple.setProperty("skipbatchtosapwithoutusgdec", "Y");

            getActionProcessor().processAction("EditSDI", "1", ple);
            info("Action ChangeGRUDBatch END");



        }

    }

    protected void info(Object... o) {
        CustomLogUtil.info(this.getClass().getSimpleName(), o);
    }

    protected void debug(Object... o) {
        CustomLogUtil.debug(this.getClass().getSimpleName(), o);
    }

    protected String concat(Object... o) {
        return StringUtil.concat(o);
    }

    public void lg(String msg) {
        Logger.logInfo(" myChangeGRUDBatch.java ", msg);
    }
}

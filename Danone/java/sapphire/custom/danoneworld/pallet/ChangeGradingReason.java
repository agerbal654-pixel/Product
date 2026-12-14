package sapphire.custom.danoneworld.pallet;

import java.util.ArrayList;
import java.util.Arrays;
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

public class ChangeGradingReason extends BaseAction {

  private PropertyList pl;
  private QueryProcessor qp;
  private ActionProcessor ap;

  @Override
  public void processAction(PropertyList properties) throws SapphireException {
    info("Action ChangeGradingReason START");
    pl = properties;

    String palletid = pl.getProperty("keyid1", "");
    String grading = pl.getProperty("gradevalue", "");
    String reason = pl.getProperty("reasoncode", "");
    String remarks = pl.getProperty("decisionremarks", "");
    // String status = pl.getProperty("status", "");

    StringBuilder sb = new StringBuilder();
    sb.append(" pl == ");
    sb.append(pl.toJSONString());
    lg(sb.toString());



    // PropertyList pl = new PropertyList();
    // pl.setProperty("sdcid", "Pallet");
    // pl.setProperty("keyid1", palletid);


    isSameProduct(palletid);

    /* By IA - 08/01/2016 */
    // Mandatory field check
    // Now we might get multi-lines for each Pallet for the reftypes

    String CurrentUser = connectionInfo.getSysuserId();
    String SecDept = connectionInfo.getDefaultDepartment();

    lg(" CurrentUser == " + CurrentUser);
    lg(" SecDept == " + SecDept);


    String[] Palletids = palletid.split(";", -1);
    String[] Gradings = grading.split(";", -1);
    String[] Reasons = reason.split(";", -1);

    for (int i = 0; i < Palletids.length; i++) {

      lg(" Palletids[i] == " + Palletids[i]);
      lg(" Reasons[i] == " + Reasons[i]);
      lg(" Gradings[i] == " + Gradings[i]);


      // StringBuilder sbSQL = new StringBuilder("");
      // sbSQL.append("SELECT u_palletid, ");
      // sbSQL.append("  u_ssccgraderewk.usagedecision, ");
      // sbSQL.append("  u_ssccgraderewk.Securitydepartment, ");
      // sbSQL.append("  GRADINGMANDATORY , ");
      // sbSQL.append("  REASONMANDATORY ");
      // sbSQL.append("FROM u_ssccgraderewk ");
      // sbSQL.append("INNER JOIN u_pallet ");
      // sbSQL.append("ON u_pallet.status                       = U_Ssccgraderewk.Usagedecision ");
      // sbSQL.append("WHERE u_ssccgraderewk.Securitydepartment = '" + SecDept + "' ");
      // sbSQL.append("AND u_palletid                           = '" + Palletids[i] + "'");
      // DataSet dsIsMandatory = qp.getSqlDataSet(sbSQL.toString());
      // dsIsMandatory.showData();



      StringBuilder sbSQL = new StringBuilder("");
      sbSQL.append("SELECT Usagedecision, ");
      sbSQL.append("  GRADINGMANDATORY, ");
      sbSQL.append("  REASONMANDATORY ");
      sbSQL.append("FROM U_Ssccgraderewk rwk ");
      sbSQL.append("INNER JOIN Departmentsysuser dsu ");
      sbSQL.append("ON dsu.Departmentid = Rwk.Securitydepartment ");
      sbSQL.append("INNER JOIN u_pallet up ");
      sbSQL.append("ON Rwk.Usagedecision = up.status ");
      sbSQL.append("WHERE Dsu.Sysuserid  = '");
      sbSQL.append(CurrentUser);
      sbSQL.append("' ");
      sbSQL.append("AND u_palletid       = '");
      sbSQL.append(Palletids[i]);
      sbSQL.append("' ");
      DataSet dsSQL = qp.getSqlDataSet(sbSQL.toString());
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
        sb.append(dsSQL.getValue(0, "usagedecision"));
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
        sb.append(dsSQL.getValue(0, "usagedecision"));
        sb.append(" ) on all departements to which the user = ( " + CurrentUser + " ) belongs to");
        throw new SapphireException(sb.toString());
      }

      PropertyList ple = new PropertyList();

      lg(" Palletids[i] == " + Palletids[i]);
      lg(" Reasons[i] == " + Reasons[i]);

      ple.setProperty("sdcid", "Pallet");
      ple.setProperty("keyid1", Palletids[i]);



      if (grading.length() > 0)
        ple.setProperty("gradevalue", Gradings[i]);

      if (reason.length() > 0)
        ple.setProperty("reasoncode", Reasons[i]);

      if (remarks.length() > 0)
        ple.setProperty("decisionremarks", remarks);


      getActionProcessor().processAction("EditSDI", "1", ple);
      info("Action ChangeGradingReason END");



    }

    /**/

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

  protected void isSameProduct(String ArrayOfPallets) throws SapphireException {
    /* */

    Logger.logInfo("Same Product CHECK [ChangeGradingReason] START");
    qp = this.getQueryProcessor();
    ap = this.getActionProcessor();
    ArrayList<String> PalletIDs = new ArrayList<String>(Arrays.asList(ArrayOfPallets.split(";")));

    String productid = "";
    String productversionid = "";

    for (int i = 0; i < PalletIDs.size(); i++) {
      String S = PalletIDs.get(i);
      Logger.logInfo("log start  palletid now is == " + S);
      StringBuilder sqlDataset = new StringBuilder("");
      sqlDataset.append("select distinct u_palletid,s_batchid,s_productid " + "from u_pallet a "
          + "		  inner join s_batch  b on a.batchid = b.s_batchid " + "      inner join s_product c on b.productid = c.s_productid " + "       "
          + "where a.u_palletid = '" + S + "'");

      DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());

      sqlDataset1.showData();

      if (i == 0) {
        productid = sqlDataset1.getValue(0, "s_productid");
      } else if (!productid.equals(sqlDataset1.getValue(0, "s_productid"))) {

        Logger.logInfo(" productid [0] == " + productid);
        Logger.logInfo(" productid [" + i + "] == " + sqlDataset1.getValue(0, "s_productid"));
        throw new SapphireException("Selected pallets do not belong to the same material!");
      }

    }
    Logger.logInfo("Same Product CHECK [ChangeGradingReason] END ");
    /* */
  }

  public void lg(String msg) {
    Logger.logInfo(" myChangeGradingReason.java ", msg);
  }
}

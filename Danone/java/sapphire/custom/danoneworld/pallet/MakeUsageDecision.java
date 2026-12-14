package sapphire.custom.danoneworld.pallet;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;


import sapphire.SapphireException;

import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

public class MakeUsageDecision extends BaseAction {



  @Override
  public void processAction(PropertyList properties) throws SapphireException {
    Logger.logInfo(this.getClass().getSimpleName(),"Action MakeUsageDecision START...");


    String palletid = properties.getProperty("keyid1", "");
    String grading = properties.getProperty("gradevalue", "");
    String reason = properties.getProperty("reasoncode", "");
    String analyticalstatus = properties.getProperty("analyticalstatus", "");
    String status = properties.getProperty("status", "");
    String decisionremarks = properties.getProperty("decisionremarks");



    PropertyList pl = new PropertyList();
    pl.setProperty("sdcid", "Pallet");
    pl.setProperty("keyid1", palletid);
    pl.setProperty("analyticalstatus", analyticalstatus);
    pl.setProperty("status", status);
    pl.setProperty("usagedecisionby", connectionInfo.getSysuserId());
    pl.setProperty("usagedecisiondt", "N");
    pl.setProperty("reasoncode", reason);
    isSameProduct(pl.get("keyid1").toString());

    /* By IA - 08/01/2016 */
    // Mandatory field check
    // Now we might get multi-lines for each Pallet for the reftypes

    String CurrentUser = connectionInfo.getSysuserId();
    String SecDept = connectionInfo.getDefaultDepartment();

    Logger.logInfo(this.getClass().getSimpleName()," CurrentUser :" + CurrentUser);
    Logger.logInfo(this.getClass().getSimpleName()," SecDept :" + SecDept);


    String[] Palletids = palletid.split(";", -1);
    String[] Gradings = grading.split(";", -1);
    String[] Reasons = reason.split(";", -1);
    String[] Status = status.split(";", -1);
    String defaultGrading = "";

    if (Status.length < Palletids.length)
      throw new SapphireException("Status is required!");

    for (int i = 0; i < Palletids.length; i++) {

      Logger.logInfo(this.getClass().getSimpleName()," Palletids[i] == " + Palletids[i]);
      Logger.logInfo(this.getClass().getSimpleName()," Status[i] == " + Status[i]);
      Logger.logInfo(this.getClass().getSimpleName()," Reasons[i] == " + Reasons[i]);
      Logger.logInfo(this.getClass().getSimpleName()," Gradings[i] == " + Gradings[i]);
      if (Status[i].isEmpty())
        throw new SapphireException("Status is required!");

      String sCurrentGrading = Gradings[i];

      // a user belongs to many depts
      // only raise a flag when grading or reason is mandatory on all his dept
      SafeSQL safeSQL = new SafeSQL();
      StringBuilder sbSQL = new StringBuilder();
      sbSQL.append("SELECT dsu.sysuserid,   rwk.u_ssccgraderewkid ,rwk.USAGEDECISION,  rwk.SECURITYDEPARTMENT,  rwk.GRADINGMANDATORY, ");
      sbSQL.append("rwk.reasonmandatory,  rwk.autograding, rwk.defaultgrading ");
      sbSQL.append("FROM u_ssccgraderewk rwk ");
      sbSQL.append("INNER JOIN departmentsysuser dsu ");
      sbSQL.append("ON rwk.Securitydepartment = dsu.departmentid ");
      sbSQL.append("INNER JOIN u_pallet p ON p.u_palletid =").append(safeSQL.addVar(Palletids[i])).append(" AND p.securitydepartment =rwk.securitydepartment ");
      sbSQL.append("WHERE USAGEDECISION =").append(safeSQL.addVar(Status[i])).append(" ");
      sbSQL.append("AND dsu.sysuserid =").append(safeSQL.addVar(CurrentUser)).append(" ");
      sbSQL.append("ORDER BY GRADINGMANDATORY ASC, ");
      sbSQL.append("  REASONMANDATORY ASC");
      DataSet dsSQL = this.getQueryProcessor().getPreparedSqlDataSet(sbSQL.toString(),safeSQL.getValues());
      Logger.logDebug(this.getClass().getSimpleName(),"dsSQL :"+dsSQL.getRowCount());
      Logger.logDebug(this.getClass().getSimpleName(),dsSQL);

      if (dsSQL.getRowCount()== 0 && sCurrentGrading.equals("")){
        StringBuilder sbError = new StringBuilder();
        sbError.append(getTranslationProcessor().translate("No SSCC Grade Reason Rules found (Pallet : "));
        sbError.append(Palletids[i]);
        sbError.append(getTranslationProcessor().translate(" - Status :"));
        sbError.append(Status[i]);
        sbError.append(getTranslationProcessor().translate(" - User :") + CurrentUser + " ) with same Department");
        throw new SapphireException(sbError.toString());

      }
      else if (sCurrentGrading.equals("") && dsSQL.getRowCount()>1){
        StringBuilder sbError = new StringBuilder();
        sbError.append(getTranslationProcessor().translate("Multiple SSCC Grade Reason Rules found (Pallet : "));
        sbError.append(Palletids[i]);
        sbError.append(getTranslationProcessor().translate(" - Status : "));
        sbError.append(Status[i]);
        sbError.append(getTranslationProcessor().translate(" - User : ") + CurrentUser + " ) with same Department");
        throw new SapphireException(sbError.toString());
      }else if(sCurrentGrading.equals("")){
        String autoGrading = dsSQL.getValue(0,"autograding","N");
        String sGradingmandatory = dsSQL.getValue(0,"gradingmandatory", "N");
        String sDefaultGrading = dsSQL.getValue(0,"defaultgrading","");

        if (autoGrading.equals("N") && sGradingmandatory.equals("Y")){
          StringBuilder sb = new StringBuilder();
          sb.append("Grading is mandatory ( Pallet : ");
          sb.append(Palletids[i]);
          sb.append(getTranslationProcessor().translate(" - Status : ") + Status[i]);
          sb.append(getTranslationProcessor().translate(" - SSCC Grade Reason Rules : ") + dsSQL.getValue(0, "u_ssccgraderewkid"));
          sb.append(getTranslationProcessor().translate(" - User : ") + CurrentUser + " ) with same Department");
          throw new SapphireException(sb.toString());
        }else if(autoGrading.equals("N") && sGradingmandatory.equals("N")){
            defaultGrading = defaultGrading + ";" + sCurrentGrading;
        }else if (autoGrading.equals("Y") && sGradingmandatory.equals("Y") && sDefaultGrading.equals("")) {
          StringBuilder sb = new StringBuilder();
          sb.append("Auto grading mandatory but not default grading is setting ( Pallet : ");
          sb.append(Palletids[i]);
          sb.append(getTranslationProcessor().translate(" - Status : ") + Status[i]);
          sb.append(getTranslationProcessor().translate(" - SSCC Grade Reason Rules : ") + dsSQL.getValue(0, "u_ssccgraderewkid"));
          sb.append(getTranslationProcessor().translate(" - User : ") + CurrentUser + " ) with same Department");
          throw new SapphireException(sb.toString());
        }else {
          defaultGrading = defaultGrading + ";" + sDefaultGrading;
        }

      }else{
        defaultGrading = defaultGrading + ";" + sCurrentGrading;
      }

      // is there at least a user dept where reason is not mandatory?

      HashMap<String, String> hmreMandatory = new HashMap<>();
      hmreMandatory.put("reasonmandatory", "Y");
      DataSet dsreMan = dsSQL.getFilteredDataSet(hmreMandatory);
      Logger.logDebug(this.getClass().getSimpleName(),"dsreMan :"+dsreMan.getRowCount());
      Logger.logDebug(this.getClass().getSimpleName(),dsreMan);

      if ( dsreMan.getRowCount() == 1 && Reasons[i].isEmpty()) {
        Logger.logInfo(this.getClass().getSimpleName(),"reason is mandatory");
        StringBuilder sb = new StringBuilder();
        sb.append("Reason is required (Pallet : ");
        sb.append(Palletids[i]);
        sb.append(getTranslationProcessor().translate(" - Status : ") + Status[i]);
        sb.append(getTranslationProcessor().translate(" - SSCC Grade Reason Rules : ") + dsSQL.getValue(0, "u_ssccgraderewkid"));
        sb.append(getTranslationProcessor().translate(" - User : ") + CurrentUser + " ) with same Department");
        throw new SapphireException(sb.toString());
      }

      // not mandatory

    }

    Logger.logInfo(this.getClass().getSimpleName()," passed mandatory filters ");



    if (defaultGrading.length() > 0) {
      pl.setProperty("gradevalue", defaultGrading.substring(1));
    }

    pl.setProperty("analyticalstatus", "CL");
    pl.setProperty("decisionremarks", decisionremarks);

    getActionProcessor().processAction("EditSDI", "1", pl);

    Logger.logInfo(this.getClass().getSimpleName(),"Action MakeUsageDecision END");
  }





  protected void isSameProduct(String ArrayOfPallets) throws SapphireException {

    Logger.logInfo("Method isSameProduct START...");
    ArrayList<String> PalletIDs = new ArrayList<String>(Arrays.asList(ArrayOfPallets.split(";")));
    String productid = "";


    for (int i = 0; i < PalletIDs.size(); i++) {
      String S = PalletIDs.get(i);
      SafeSQL safeSQL = new SafeSQL();
      Logger.logInfo("log start  palletid now is == " + S);
      StringBuilder sqlDataset = new StringBuilder();
      sqlDataset.append("select distinct u_palletid,s_batchid,s_productid ");
      sqlDataset.append("from u_pallet a ");
      sqlDataset.append("inner join s_batch  b on a.batchid = b.s_batchid ");
      sqlDataset.append("inner join s_product c on b.productid = c.s_productid ");
      sqlDataset.append("where a.u_palletid = ").append(safeSQL.addVar(S)).append(" ");

      DataSet sqlDataset1 = this.getQueryProcessor().getPreparedSqlDataSet(sqlDataset.toString(),safeSQL.getValues());
      Logger.logDebug(this.getClass().getSimpleName(),"sqlDataset1 :"+sqlDataset1.getRowCount());
      Logger.logDebug(this.getClass().getSimpleName(),sqlDataset1);

      if (i == 0) {
        productid = sqlDataset1.getValue(0, "s_productid");
      } else if (!productid.equals(sqlDataset1.getValue(0, "s_productid"))) {

        Logger.logInfo(" productid [0] == " + productid);
        Logger.logInfo(" productid [" + i + "] == " + sqlDataset1.getValue(0, "s_productid"));
        throw new SapphireException("Selected pallets do not belong to the same material");
      }

    }
    Logger.logInfo("Method isSameProduct END ");
  }





}

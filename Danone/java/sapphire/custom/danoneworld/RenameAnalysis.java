package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class RenameAnalysis extends BaseAction {

  private QueryProcessor qp;
  private ActionProcessor ap;
  private PropertyList pl;



  public void processAction(PropertyList props) throws SapphireException {
    qp = this.getQueryProcessor();
    ap = this.getActionProcessor();

    Logger.logInfo("RenameMethodsAction START");
    // String paramlistid = props.getProperty("paramlistids", ";");
    // String methode = props.getProperty("oldmethodids", ";");
    // String sNewMethode = props.getProperty("newmethodids", ";");
    Logger.logInfo("Hello Task 1 == " + props.getProperty("paramlistids", ";"));
    Logger.logInfo("Hello Task 2 == " + props.getProperty("oldmethodids", ";"));
    Logger.logInfo("Hello Task 3 == " + props.getProperty("newmethodids", ";"));
    FixAnalysis(props);


    Logger.logInfo("RenameMethodsAction END");

  }

  private void FixAnalysis(PropertyList props) throws SapphireException {


    Logger.logInfo("FixAnalysis START");
    String paramlistid = props.getProperty("paramlistids", ";");
    String methode = props.getProperty("oldmethodids", ";");
    String sNewMethode = props.getProperty("newmethodids", ";");

    String[] ParamlistIDs = paramlistid.split(";");
    String[] VariantIDs = methode.split(";");
    String[] NewVariantIDs = sNewMethode.split(";");


    for (int j = 0; j < ParamlistIDs.length; j++) {

      String CurrentParamListID = ParamlistIDs[j];
      String CurrentVariantID = VariantIDs[j];
      String CurrentNewVariantID = NewVariantIDs[j];

      // first, get all versions ordered
      StringBuilder sqlDataset = new StringBuilder("");
      sqlDataset.append("select paramlist.* " + "from paramlist " + "where paramlistid = '"
          + CurrentParamListID + "' " + "and variantid = '" + CurrentVariantID + "' "
          + "order by paramlistversionid asc");
      DataSet dsAnalysis = qp.getSqlDataSet(sqlDataset.toString());
      dsAnalysis.showData();

      // for each old version of the same analysis
      // ordered asc
      // new version will take k+1
      for (int k = 0; k < dsAnalysis.getRowCount(); k++) {
        String CurrentVersionID = dsAnalysis.getValue(k, "paramlistversionid");
        String CurrentStatus = dsAnalysis.getValue(k, "versionstatus");
        String CurrentNewVersionID = (k + 1) + "";



        // debug
        Logger.logInfo("log CurrentParamListID == " + CurrentParamListID);
        Logger.logInfo("log CurrentVariantID == " + CurrentVariantID);
        Logger.logInfo("log CurrentNewVariantID == " + CurrentNewVariantID);
        Logger.logInfo("log CurrentVersionID == " + CurrentVersionID);
        Logger.logInfo("log CurrentNewVersionID == " + CurrentVersionID);



        // copy analysis
        pl = new PropertyList();
        pl.setProperty("sdcid", "ParamList");
        pl.setProperty("keyid1", CurrentParamListID);
        pl.setProperty("keyid2", CurrentNewVersionID); // to be seen otherwise set up new versioning
        pl.setProperty("keyid3", CurrentNewVariantID);
        pl.setProperty("templatekeyid1", CurrentParamListID);
        pl.setProperty("templatekeyid2", CurrentVersionID); // version de l'ancienne analyse
        pl.setProperty("templatekeyid3", CurrentVariantID);
        pl.setProperty("versionstatus", CurrentStatus);
        pl.setProperty("u_num_version", "1");
        pl.setProperty("propsmatch", "Y");
        pl.setProperty("copies", "1");
        ap.processAction("AddSDI", "1", pl);

        // Expire old analysis
        pl = new PropertyList();
        pl.setProperty("sdcid", "ParamList");
        pl.setProperty("keyid1", CurrentParamListID);
        pl.setProperty("keyid2", CurrentVersionID); // version de l'ancienne analyse
        pl.setProperty("keyid3", CurrentVariantID);
        pl.setProperty("versionstatus", "E");
        ap.processAction("SetSDIVersionStatus", "1", pl);

        // set approved labs
        StringBuilder applabs = new StringBuilder("");
        applabs.append("SELECT * " + "FROM u_analyticdept " + "WHERE u_sdcid = 'ParamList' "
            + "AND u_keyid1  = '" + CurrentParamListID + "' " + "AND u_keyid2  = '"
            + CurrentVersionID + "' " + "AND u_keyid3  = '" + CurrentVariantID + "' ");
        DataSet dsapplabs = qp.getSqlDataSet(applabs.toString());
        dsapplabs.showData();
        for (int l = 0; l < dsapplabs.getRowCount(); l++) {
          pl = new PropertyList();
          pl.setProperty("sdcid", "analyticdept");
          pl.setProperty("u_sdcid", "ParamList");
          pl.setProperty("departmentid", dsapplabs.getValue(l, "departmentid", ""));
          pl.setProperty("u_keyid1", CurrentParamListID);
          pl.setProperty("u_keyid2", CurrentNewVersionID);
          pl.setProperty("u_keyid3", CurrentNewVariantID);
          pl.setProperty("currency", dsapplabs.getValue(l, "currency", ""));
          pl.setProperty("price", dsapplabs.getValue(l, "price", ""));
          ap.processAction("AddSDI", "1", pl);

        }

        // set default labs
        StringBuilder deflabs = new StringBuilder("");
        deflabs.append("SELECT * " + "FROM u_cbudept " + "WHERE u_sdcid = 'ParamList' "
            + "AND u_keyid1  = '" + CurrentParamListID + "' " + "AND u_keyid2  = '"
            + CurrentVersionID + "' " + "AND u_keyid3  = '" + CurrentVariantID + "' ");
        DataSet dsdeflabs = qp.getSqlDataSet(deflabs.toString());
        dsdeflabs.showData();

        for (int l = 0; l < dsdeflabs.getRowCount(); l++) {
          pl = new PropertyList();

          pl.setProperty("sdcid", "CBUdept");
          pl.setProperty("u_sdcid", "ParamList");
          pl.setProperty("u_keyid1", CurrentParamListID);
          pl.setProperty("u_keyid2", CurrentNewVersionID);
          pl.setProperty("u_keyid3", CurrentNewVariantID);
          pl.setProperty("cbu", dsdeflabs.getValue(l, "cbu", ""));
          pl.setProperty("departmentid", dsdeflabs.getValue(l, "departmentid", ""));
          ap.processAction("AddSDI", "1", pl);

        }

        // set aliases
        StringBuilder aliases = new StringBuilder("");
        aliases.append("SELECT * " + "FROM sdialias " + "WHERE sdcid = 'ParamList' "
            + "AND keyid1  = '" + CurrentParamListID + "' " + "AND keyid2  = '" + CurrentVersionID
            + "' " + "AND keyid3  = '" + CurrentVariantID + "' ");
        DataSet dsaliases = qp.getSqlDataSet(aliases.toString());
        dsaliases.showData();

        for (int l = 0; l < dsaliases.getRowCount(); l++) {
          pl = new PropertyList();

          pl.setProperty("sdcid", "ParamList");
          pl.setProperty("aliasid", dsaliases.getValue(l, "aliasid"));
          pl.setProperty("aliastype", dsaliases.getValue(l, "aliastype"));
          pl.setProperty("keyid1", CurrentParamListID);
          pl.setProperty("keyid2", CurrentNewVersionID);
          pl.setProperty("keyid3", CurrentNewVariantID);
          ap.processAction("AddSDIAlias", "1", pl);
        }

        // get product families
        StringBuilder ProductFamily = new StringBuilder("");
        ProductFamily.append("SELECT *  " + "FROM U_Productfamily  " + "WHERE paramlistid      = '"
            + CurrentParamListID + "'  " + "AND paramlistversionid = '" + CurrentVersionID + "'  "
            + "AND variantid          = '" + CurrentVariantID + "' ");
        DataSet dsProductFamily = qp.getSqlDataSet(ProductFamily.toString());
        dsProductFamily.showData();
        for (int l = 0; l < dsProductFamily.getRowCount(); l++) {
          pl = new PropertyList();

          pl.setProperty("sdcid", "ProductFamily");
          pl.setProperty("paramlistid", CurrentParamListID);
          pl.setProperty("paramlistversionid", CurrentNewVersionID);
          pl.setProperty("variantid", CurrentNewVariantID);

          pl.setProperty("groupname", dsProductFamily.getValue(l, "groupname", ""));
          pl.setProperty("productfamilyid", dsProductFamily.getValue(l, "productfamilyid", ""));
          pl.setProperty("grouppos", dsProductFamily.getValue(l, "grouppos", ""));
          pl.setProperty("analysispos", dsProductFamily.getValue(l, "analysispos", ""));

          ap.processAction("AddSDI", "1", pl);
        }


        // fix workitemitems

        StringBuilder WorkItemItems = new StringBuilder("");
        WorkItemItems.append("SELECT * " + "FROM workitemitem " + "WHERE sdcid = 'ParamList' "
            + "AND keyid1  = '" + CurrentParamListID + "' " + "AND keyid2  = '" + CurrentVersionID
            + "' " + "AND keyid3  = '" + CurrentVariantID + "' ");

        DataSet dsWorkItemItems = qp.getSqlDataSet(WorkItemItems.toString());
        dsWorkItemItems.showData();
        for (int l = 0; l < dsWorkItemItems.getRowCount(); l++) {
          pl = new PropertyList();

          pl.setProperty("sdcid", "WorkItem");
          pl.setProperty("workitemid", dsWorkItemItems.getValue(l, "workitemid", ""));
          pl.setProperty("workitemversionid", dsWorkItemItems.getValue(l, "workitemversionid", ""));// Unique
          pl.setProperty("linkid", "WorkItemItems");
          pl.setProperty("workitemitemid", dsWorkItemItems.getValue(l, "workitemitemid", ""));// Multiple
          pl.setProperty("__keyid1", CurrentParamListID);
          pl.setProperty("__keyid2", CurrentNewVersionID);
          pl.setProperty("__keyid3", CurrentNewVariantID);
          ap.processAction("EditSDIDetail", "1", pl);

        }

        // fix SampleTemplates



        Logger.logInfo("FixSampleTemplateAnalysis START");
        StringBuilder SampleTemplates = new StringBuilder("");
        SampleTemplates.append(" SELECT sdidata.*     FROM s_sample "
            + "inner join sdidata on sdcid = 'Sample' and s_sampleid = keyid1 "
            + "WHERE templateflag = 'Y' " + "and PARAMLISTID = '" + CurrentParamListID + "' "
            + "and PARAMLISTVERSIONID = '" + CurrentVersionID + "' " + "and VARIANTID = '"
            + CurrentVariantID + "' ");

        DataSet dsSampleTemplates = qp.getSqlDataSet(SampleTemplates.toString());
        Logger.logInfo("log dsSampleTemplates == ");
        dsSampleTemplates.showData();

        String[] Cols = dsSampleTemplates.getColumns();
        Logger.logInfo("log All cols sample template == " + java.util.Arrays.toString(Cols));


        for (int l = 0; l < dsSampleTemplates.getRowCount(); l++) {
          pl = new PropertyList();
          for (int m = 0; m < Cols.length; m++) {

            Logger.logInfo("log col == " + Cols[m] + " val == "
                + dsSampleTemplates.getValue(l, Cols[m]));
            pl.setProperty(Cols[m], dsSampleTemplates.getValue(l, Cols[m]));

          }
          Logger.logInfo("log pl sample template for deletedataset == " + pl.toJSONString());
          pl.setProperty("propsmatch", "Y");
          ap.processAction("DeleteDataSet", "1", pl);
          pl.setProperty("variantid", CurrentNewVariantID);
          pl.setProperty("paramlistversionid", CurrentNewVersionID);
          Logger.logInfo("log pl sample template == " + pl.toJSONString());
          ap.processAction("AddDataSet", "1", pl);

        }


        // fix worklist
        Logger.logInfo("FixWorkList START");
        StringBuilder QCMethods = new StringBuilder("");
        QCMethods.append("SELECT S_QCMETHODID,  " + "  S_QCMETHODVERSIONID  " + "FROM s_qcmethod  "
            + "WHERE paramlistid      = '" + CurrentParamListID + "'  "
            + "AND paramlistversionid = '" + CurrentVersionID + "'  "
            + "AND variantid          = '" + CurrentVariantID + "'");

        DataSet dsQCMethods = qp.getSqlDataSet(QCMethods.toString());
        dsQCMethods.showData();



        Cols = dsQCMethods.getColumns();
        Logger.logInfo("log All cols == " + java.util.Arrays.toString(Cols));


        for (int l = 0; l < dsQCMethods.getRowCount(); l++) {
          pl = new PropertyList();
          // pl.setProperty("propsmatch", "Y");
          pl.setProperty("sdcid", "QCMethod");
          pl.setProperty("keyid1", dsQCMethods.getValue(l, "s_qcmethodid", ""));
          pl.setProperty("keyid2", dsQCMethods.getValue(l, "s_qcmethodversionid", ""));
          pl.setProperty("variantid", CurrentNewVariantID);
          pl.setProperty("paramlistversionid", CurrentNewVersionID);
          ap.processAction("EditSDI", "1", pl);

        }
        Logger.logInfo("FixWorkList END");

        // fix Control Plan


        Logger.logInfo("FixControlPlan START");
        Logger.logInfo("FixWorkList START");
        StringBuilder ControlPlan = new StringBuilder("");
        ControlPlan.append("select * from u_planitem " + "where paramlistid = '"
            + CurrentParamListID + "' " + "and variantid = '" + CurrentVariantID + "'");

        DataSet dsControlPlan = qp.getSqlDataSet(ControlPlan.toString());
        dsControlPlan.showData();



        for (int l = 0; l < dsControlPlan.getRowCount(); l++) {
          pl = new PropertyList();
          pl.setProperty("sdcid", "PlanItem");
          pl.setProperty("keyid1", dsControlPlan.getValue(l, "u_planitemid", ""));
          pl.setProperty("variantid", CurrentNewVariantID);
          // pl.setProperty("paramlistversionid", CurrentNewVersionID);
          ap.processAction("EditSDI", "1", pl);

        }
        Logger.logInfo("FixControlPlan END");



      }
    }
    Logger.logInfo("FixAnalysis END");
  }

  public void debug(String msg) {
    Logger.logInfo("[RenameMethodsAction]:    " + msg);
  }


}

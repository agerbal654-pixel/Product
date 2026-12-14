package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class RenameMethodsTask extends BaseAction {

  private QueryProcessor qp;
  private ActionProcessor ap;
  private PropertyList pl;


  private String paramlistid;
  private String methode;
  private String sNewMethode;
  private String[] ParamlistIDs;
  private String[] VariantIDs;
  private String[] NewVariantIDs;
  private String InParamListIDs;
  private String InVariantIDs;

  @Override
  public void processAction(PropertyList props) throws SapphireException {
    qp = this.getQueryProcessor();
    ap = this.getActionProcessor();

    Logger.logInfo("RenameMethodsTask START");

    FixAnalysis(props);
    FixSpecs(props);

    Logger.logInfo("RenameMethodsTask END");

  }

  /**
   * Increment Specs's version where old analysis are mentioned, Expire old ones.
   *
   * @param props
   * @throws SapphireException
   */
  private void FixSpecs(PropertyList props) throws SapphireException {
    //
    qp = this.getQueryProcessor();
    ap = this.getActionProcessor();

    Logger.logInfo("FixSpecs START");

    paramlistid = props.getProperty("paramlistids", ";");
    methode = props.getProperty("oldmethodids", ";");
    sNewMethode = props.getProperty("newmethodids", ";");

    ParamlistIDs = paramlistid.split(";");
    VariantIDs = methode.split(";");
    NewVariantIDs = sNewMethode.split(";");

    StringBuilder stringBuilder = new StringBuilder();
    stringBuilder.append("( '");
    stringBuilder.append(paramlistid.replaceAll(";", "','"));
    stringBuilder.append("' )");
    InParamListIDs = stringBuilder.toString();
    StringBuilder stringBuilder2 = new StringBuilder();
    stringBuilder2.append("( '");
    stringBuilder2.append(methode.replaceAll(";", "','"));
    stringBuilder2.append("' )");
    InVariantIDs = stringBuilder2.toString();


    StringBuilder stringBuilder3 = new StringBuilder();
    stringBuilder3.append("log InParamListIDs == ");
    stringBuilder3.append(InParamListIDs);
    Logger.logInfo(stringBuilder3.toString());
    StringBuilder stringBuilder4 = new StringBuilder();
    stringBuilder4.append("log InVariantIDs == ");
    stringBuilder4.append(InVariantIDs);
    Logger.logInfo(stringBuilder4.toString());



    // get specs to modify
    DataSet dsUniqueSpecs = getUniqueSpecs(InParamListIDs, InVariantIDs);
    /* Editing specs linked to old methods */
    if (dsUniqueSpecs.getRowCount() <= 0) {
      Logger.logInfo("No spec seems to be linked to the old analysis!!");
    }

    for (int i = 0; i < dsUniqueSpecs.getRowCount(); i++) {
      String SpecID = dsUniqueSpecs.getValue(i, "specid");
      String SpecVersionID = dsUniqueSpecs.getValue(i, "specversionid");

      // add new spec versions
      Logger.logInfo("FixSpecs START");
      pl = new PropertyList();
      pl.setProperty("sdcid", "SpecSDC");
      pl.setProperty("keyid1", SpecID);
      pl.setProperty("keyid2", SpecVersionID);
      ap.processAction("AddSDIVersion", "1", pl);
      Logger.logInfo("FixSpecs END");

      String NewVersion = pl.getProperty("newkeyid2");

      StringBuilder stringBuilder5 = new StringBuilder();
      stringBuilder5.append("log AddSDIVersion for [");
      stringBuilder5.append(SpecID);
      stringBuilder5.append(",");
      stringBuilder5.append(SpecVersionID);
      stringBuilder5.append("] gave == [");
      stringBuilder5.append(SpecID);
      stringBuilder5.append(",");
      stringBuilder5.append(NewVersion);
      stringBuilder5.append("] ");
      Logger.logInfo(stringBuilder5.toString());



      // delete old details & add new ones
      FixSpecsParamItems(SpecID, SpecVersionID, NewVersion);
      FixSpecsParamLimits(SpecID, SpecVersionID, NewVersion);


      FixSpecsParamlists(SpecID, SpecVersionID, NewVersion);
      FixSpecsTextSpecs(SpecID, SpecVersionID, NewVersion);
      /* once specs are up to date, go back to workitems, then fix status */
      FixSpecsWorkItems(SpecID, SpecVersionID, NewVersion);
      FixSpecsStatus(SpecID, SpecVersionID, NewVersion);



      // Sample Templates
      // fix affected specs
      FixSampleTemplatesSpecs(SpecID, SpecVersionID, NewVersion);
      FixWorkListSpecs(SpecID, SpecVersionID, NewVersion);
      FixWorkListEvalSpecs(SpecID, SpecVersionID, NewVersion);



    }


    Logger.logInfo("FixSpecs END");

  }

  /**
   * rename analysis(paramlistid,new version,new variant) related SDCs and their details if
   * necessary
   *
   * @param props
   * @throws SapphireException
   */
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
      sqlDataset.append("select paramlist.* ");
      sqlDataset.append("from paramlist ");
      sqlDataset.append("where paramlistid = '");
      sqlDataset.append(CurrentParamListID);
      sqlDataset.append("' ");
      sqlDataset.append("and variantid = '");
      sqlDataset.append(CurrentVariantID);
      sqlDataset.append("' ");
      sqlDataset.append("order by paramlistversionid asc");
      DataSet dsAnalysis = qp.getSqlDataSet(sqlDataset.toString());
      dsAnalysis.showData();

      // for each old version of the same analysis
      // ordered asc
      // new version will take k+1
      for (int k = 0; k < dsAnalysis.getRowCount(); k++) {
        String CurrentVersionID = dsAnalysis.getValue(k, "paramlistversionid");
        String CurrentStatus = dsAnalysis.getValue(k, "versionstatus");
        String CurrentNewVersionID = (k + 1) + "";



        StringBuilder stringBuilder3 = new StringBuilder();
        stringBuilder3.append("log CurrentParamListID == ");
        stringBuilder3.append(CurrentParamListID);
        // debug
        Logger.logInfo(stringBuilder3.toString());
        StringBuilder stringBuilder4 = new StringBuilder();
        stringBuilder4.append("log CurrentVariantID == ");
        stringBuilder4.append(CurrentVariantID);
        Logger.logInfo(stringBuilder4.toString());
        StringBuilder stringBuilder5 = new StringBuilder();
        stringBuilder5.append("log CurrentNewVariantID == ");
        stringBuilder5.append(CurrentNewVariantID);
        Logger.logInfo(stringBuilder5.toString());
        StringBuilder stringBuilder6 = new StringBuilder();
        stringBuilder6.append("log CurrentVersionID == ");
        stringBuilder6.append(CurrentVersionID);
        Logger.logInfo(stringBuilder6.toString());
        StringBuilder stringBuilder7 = new StringBuilder();
        stringBuilder7.append("log CurrentNewVersionID == ");
        stringBuilder7.append(CurrentNewVersionID);
        Logger.logInfo(stringBuilder7.toString());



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
        applabs.append("SELECT * ");
        applabs.append("FROM u_analyticdept ");
        applabs.append("WHERE u_sdcid = 'ParamList' ");
        applabs.append("AND u_keyid1  = '");
        applabs.append(CurrentParamListID);
        applabs.append("' ");
        applabs.append("AND u_keyid2  = '");
        applabs.append(CurrentVersionID);
        applabs.append("' ");
        applabs.append("AND u_keyid3  = '");
        applabs.append(CurrentVariantID);
        applabs.append("' ");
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
        deflabs.append("SELECT * ");
        deflabs.append("FROM u_cbudept ");
        deflabs.append("WHERE u_sdcid = 'ParamList' ");
        deflabs.append("AND u_keyid1  = '");
        deflabs.append(CurrentParamListID);
        deflabs.append("' ");
        deflabs.append("AND u_keyid2  = '");
        deflabs.append(CurrentVersionID);
        deflabs.append("' ");
        deflabs.append("AND u_keyid3  = '");
        deflabs.append(CurrentVariantID);
        deflabs.append("' ");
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
        aliases.append("SELECT * ");
        aliases.append("FROM sdialias ");
        aliases.append("WHERE sdcid = 'ParamList' ");
        aliases.append("AND keyid1  = '");
        aliases.append(CurrentParamListID);
        aliases.append("' ");
        aliases.append("AND keyid2  = '");
        aliases.append(CurrentVersionID);
        aliases.append("' ");
        aliases.append("AND keyid3  = '");
        aliases.append(CurrentVariantID);
        aliases.append("' ");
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
        ProductFamily.append("SELECT *  ");
        ProductFamily.append("FROM U_Productfamily  ");
        ProductFamily.append("WHERE paramlistid      = '");
        ProductFamily.append(CurrentParamListID);
        ProductFamily.append("'  ");
        ProductFamily.append("AND paramlistversionid = '");
        ProductFamily.append(CurrentVersionID);
        ProductFamily.append("'  ");
        ProductFamily.append("AND variantid          = '");
        ProductFamily.append(CurrentVariantID);
        ProductFamily.append("' ");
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
        WorkItemItems.append("SELECT * ");
        WorkItemItems.append("FROM workitemitem ");
        WorkItemItems.append("WHERE sdcid = 'ParamList' ");
        WorkItemItems.append("AND keyid1  = '");
        WorkItemItems.append(CurrentParamListID);
        WorkItemItems.append("' ");
        WorkItemItems.append("AND keyid2  = '");
        WorkItemItems.append(CurrentVersionID);
        WorkItemItems.append("' ");
        WorkItemItems.append("AND keyid3  = '");
        WorkItemItems.append(CurrentVariantID);
        WorkItemItems.append("' ");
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
        SampleTemplates.append(" SELECT sdidata.*     FROM s_sample ");
        SampleTemplates.append("inner join sdidata on sdcid = 'Sample' and s_sampleid = keyid1 ");
        SampleTemplates.append("WHERE templateflag = 'Y' ");
        SampleTemplates.append("and PARAMLISTID = '");
        SampleTemplates.append(CurrentParamListID);
        SampleTemplates.append("' ");
        SampleTemplates.append("and PARAMLISTVERSIONID = '");
        SampleTemplates.append(CurrentVersionID);
        SampleTemplates.append("' ");
        SampleTemplates.append("and VARIANTID = '");
        SampleTemplates.append(CurrentVariantID);
        SampleTemplates.append("' ");
        DataSet dsSampleTemplates = qp.getSqlDataSet(SampleTemplates.toString());
        Logger.logInfo("log dsSampleTemplates == ");
        dsSampleTemplates.showData();

        String[] Cols = dsSampleTemplates.getColumns();
        StringBuilder stringBuilder2 = new StringBuilder();
        stringBuilder2.append("log All cols sample template == ");
        stringBuilder2.append(java.util.Arrays.toString(Cols));
        Logger.logInfo(stringBuilder2.toString());


        for (int l = 0; l < dsSampleTemplates.getRowCount(); l++) {
          pl = new PropertyList();
          for (int m = 0; m < Cols.length; m++) {

            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("log col == ");
            stringBuilder.append(Cols[m]);
            stringBuilder.append(" val == ");
            stringBuilder.append(dsSampleTemplates.getValue(l, Cols[m]));
            Logger.logInfo(stringBuilder.toString());
            pl.setProperty(Cols[m], dsSampleTemplates.getValue(l, Cols[m]));

          }

          StringBuilder stringBuilder = new StringBuilder();
          stringBuilder.append("log pl sample template for deletedataset == ");
          stringBuilder.append(pl.toJSONString());
          Logger.logInfo(stringBuilder.toString());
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
        QCMethods.append("SELECT S_QCMETHODID,  ");
        QCMethods.append("  S_QCMETHODVERSIONID  ");
        QCMethods.append("FROM s_qcmethod  ");
        QCMethods.append("WHERE paramlistid      = '");
        QCMethods.append(CurrentParamListID);
        QCMethods.append("'  ");
        QCMethods.append("AND paramlistversionid = '");
        QCMethods.append(CurrentVersionID);
        QCMethods.append("'  ");
        QCMethods.append("AND variantid          = '");
        QCMethods.append(CurrentVariantID);
        QCMethods.append("'");
        DataSet dsQCMethods = qp.getSqlDataSet(QCMethods.toString());
        dsQCMethods.showData();



        Cols = dsQCMethods.getColumns();
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("log All cols == ");
        stringBuilder.append(java.util.Arrays.toString(Cols));
        Logger.logInfo(stringBuilder.toString());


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
        ControlPlan.append("select * from u_planitem ");
        ControlPlan.append("where paramlistid = '");
        ControlPlan.append(CurrentParamListID);
        ControlPlan.append("' ");
        ControlPlan.append("and variantid = '");
        ControlPlan.append(CurrentVariantID);
        ControlPlan.append("'");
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


  /**
   * Update Eval Specs for SdcID = 'QCMethodSampleType'
   *
   * @param specID
   * @param specVersionID
   * @param newVersion
   * @throws ActionException
   */
  private void FixWorkListEvalSpecs(String specID, String specVersionID, String newVersion)
      throws ActionException {

    StringBuilder sqlDataset = new StringBuilder("");
    sqlDataset.append("SELECT s_qcmethodsampletypeid,specid,specversionid ");
    sqlDataset.append("FROM s_qcmethodsampletype ");
    sqlDataset.append("WHERE Specid      = '");
    sqlDataset.append(specID);
    sqlDataset.append("' ");
    sqlDataset.append("AND Specversionid = '");
    sqlDataset.append(specVersionID);
    sqlDataset.append("' ");
    DataSet dsWLEvalSpecs = qp.getSqlDataSet(sqlDataset.toString());
    dsWLEvalSpecs.showData();


    for (int i = 0; i < dsWLEvalSpecs.getRowCount(); i++) {

      pl = new PropertyList();
      // pl.setProperty("propsmatch", "Y");
      pl.setProperty("sdcid", "QCMethodSampleType");
      pl.setProperty("keyid1", dsWLEvalSpecs.getValue(i, "s_qcmethodsampletypeid", ""));
      pl.setProperty("specversionid", newVersion);
      ap.processAction("EditSDI", "1", pl);

    }

  }

  /**
   * Update Specs for SdcID = 'QCMethod'
   *
   * @param specID
   * @param specVersionID
   * @param newVersion
   * @throws ActionException
   */
  private void FixWorkListSpecs(String specID, String specVersionID, String newVersion)
      throws ActionException {

    // DataSet dsWLSpecs = getAffectedWList(specID, specVersionID);

    StringBuilder sqlDataset = new StringBuilder("");
    sqlDataset.append(" SELECT s_qcmethodid, ");
    sqlDataset.append("  s_qcmethodversionid ");
    sqlDataset.append("FROM s_qcmethod ");
    sqlDataset.append("WHERE Specid      = '");
    sqlDataset.append(specID);
    sqlDataset.append("' ");
    sqlDataset.append("AND Specversionid = '");
    sqlDataset.append(specVersionID);
    sqlDataset.append("' ");
    DataSet dsWLSpecs = qp.getSqlDataSet(sqlDataset.toString());
    dsWLSpecs.showData();


    for (int i = 0; i < dsWLSpecs.getRowCount(); i++) {

      pl = new PropertyList();
      // pl.setProperty("propsmatch", "Y");
      pl.setProperty("sdcid", "QCMethod");
      pl.setProperty("keyid1", dsWLSpecs.getValue(i, "s_qcmethodid", ""));
      pl.setProperty("keyid2", dsWLSpecs.getValue(i, "s_qcmethodversionid", ""));
      pl.setProperty("specversionid", newVersion);
      ap.processAction("EditSDI", "1", pl);

    }


  }

  /**
   * Add/Remove SDISpecs for Sample Templates referencing old analysis
   *
   * @param specID
   * @param specVersionID
   * @param newVersion
   * @throws ActionException
   */
  private void FixSampleTemplatesSpecs(String specID, String specVersionID, String newVersion)
      throws ActionException {

    Logger.logInfo("getdsOldTemplateSpecs START");

    StringBuilder sqlDataset = new StringBuilder("");
    sqlDataset.append("SELECT sdispec.* ");
    sqlDataset.append("FROM s_sample ");
    sqlDataset.append("INNER JOIN  sdispec ");
    sqlDataset.append("ON  sdispec.sdcid            = 'Sample' ");
    sqlDataset.append("AND  sdispec.Keyid1          = S_Sample.S_Sampleid ");
    sqlDataset.append("WHERE s_sample.templateflag = 'Y' ");
    sqlDataset.append("and specid = '");
    sqlDataset.append(specID);
    sqlDataset.append("' ");
    sqlDataset.append("and specversionid = '");
    sqlDataset.append(specVersionID);
    sqlDataset.append("' ");
    sqlDataset.append("");
    DataSet dsOldTemplateSpecs = qp.getSqlDataSet(sqlDataset.toString());
    dsOldTemplateSpecs.showData();

    Logger.logInfo("getdsOldTemplateSpecs END");


    String[] Cols = dsOldTemplateSpecs.getColumns();
    for (int i = 0; i < dsOldTemplateSpecs.getRowCount(); i++) {
      pl = new PropertyList();
      for (int j = 0; j < Cols.length; j++) {

        if (!Cols[j].equals("new_name")) {
          StringBuilder stringBuilder = new StringBuilder();
          stringBuilder.append("log col == ");
          stringBuilder.append(Cols[j]);
          stringBuilder.append(" val == ");
          stringBuilder.append(dsOldTemplateSpecs.getValue(i, Cols[j]));
          Logger.logInfo(stringBuilder.toString());
          pl.setProperty(Cols[j], dsOldTemplateSpecs.getValue(i, Cols[j]));
        }

      }

      ap.processAction("RemoveSDISpec", "1", pl);
      pl.setProperty("specversionid", newVersion);
      ap.processAction("AddSDISpec", "1", pl);

    }


  }

  /**
   * Update Spec's version for WorkItem details in WorkItemItems
   *
   * @param specID
   * @param specVersionID
   * @param newVersion
   * @throws ActionException
   */
  private void FixSpecsWorkItems(String specID, String specVersionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixSpecsWorkItems START");
    StringBuilder sqlDataset = new StringBuilder("");
    sqlDataset.append("select workitemitem.* from workitemitem ");
    sqlDataset.append(" ");
    sqlDataset.append("where sdcid = 'SpecSDC' ");
    sqlDataset.append("and keyid1 = '");
    sqlDataset.append(specID);
    sqlDataset.append("' ");
    sqlDataset.append("and keyid2 = '");
    sqlDataset.append(specVersionID);
    sqlDataset.append("'  ");
    sqlDataset.append("");
    DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());
    sqlDataset1.showData();

    if (sqlDataset1.getRowCount() > 0) {
      pl = new PropertyList();

      pl.setProperty("sdcid", "WorkItem");
      pl.setProperty("workitemid", sqlDataset1.getColumnValues("workitemid", ";"));
      pl.setProperty("workitemversionid", sqlDataset1.getColumnValues("workitemversionid", ";"));
      pl.setProperty("linkid", "WorkItemItems");
      pl.setProperty("workitemitemid", sqlDataset1.getColumnValues("workitemitemid", ";"));
      pl.setProperty("propsmatch", "Y");
      pl.setProperty("__keyid2", newVersion);

      ap.processAction("EditSDIDetail", "1", pl);
    } else {
      Logger.logInfo("log start == there are no workitems with old specs");
    }

    Logger.logInfo("FixSpecsWorkItems END");

  }

  /**
   * Updating Required Analysis in Specs to the New Variant/Version
   *
   * @param specID
   * @param specversionID
   * @param newVersion
   * @throws ActionException
   */
  public void FixSpecsParamlists(String specID, String specversionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixSpecsParamlists START");
    /* specparamlist */
    for (int l = 0; l < ParamlistIDs.length; l++) {
      String CurrentParamListID = ParamlistIDs[l];
      String CurrentVariantID = VariantIDs[l];
      String CurrentNewVariantID = NewVariantIDs[l];

      StringBuilder sqlDataset = new StringBuilder("");
      sqlDataset.append("select NEW_PARAMS.rn,specparamlist.* from specparamlist  ");
      sqlDataset.append("inner join ( ");
      sqlDataset.append("select rownum as RN,paramlist.* from paramlist ");
      sqlDataset.append("where paramlistid = '");
      sqlDataset.append(CurrentParamListID);
      sqlDataset.append("' ");
      sqlDataset.append("AND variantid   = '");
      sqlDataset.append(CurrentVariantID);
      sqlDataset.append("' order by paramlistversionid ");
      sqlDataset.append(") NEW_PARAMS ");
      sqlDataset
          .append("on specparamlist.paramlistid = NEW_PARAMS.paramlistid and specparamlist.Paramlistversionid = NEW_PARAMS.Paramlistversionid and specparamlist.Variantid = NEW_PARAMS.variantid ");
      sqlDataset.append(" ");
      sqlDataset.append("WHERE NEW_PARAMS.paramlistid IN ");
      sqlDataset.append(InParamListIDs);
      sqlDataset.append(" ");
      sqlDataset.append("AND NEW_PARAMS.variantid IN ");
      sqlDataset.append(InVariantIDs);
      sqlDataset.append(" ");
      sqlDataset.append("AND NEW_PARAMS.paramlistid = '");
      sqlDataset.append(CurrentParamListID);
      sqlDataset.append("' ");
      sqlDataset.append("AND NEW_PARAMS.variantid   = '");
      sqlDataset.append(CurrentVariantID);
      sqlDataset.append("' ");
      sqlDataset.append("and Specversionid = '");
      sqlDataset.append(specversionID);
      sqlDataset.append("' ");
      sqlDataset.append("and Specid = '");
      sqlDataset.append(specID);
      sqlDataset.append("' ");
      sqlDataset.append("");
      DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());
      sqlDataset1.showData();
      // for each paramitem for the same spec, same paramlistid & same variant, multiple versions,
      // multiples paramitems
      for (int k = 0; k < sqlDataset1.getRowCount(); k++) {
        String CurrentVersionID = sqlDataset1.getValue(k, "paramlistversionid");
        String CurrentNewVersionID = sqlDataset1.getValue(k, "rn"); // new version

        String LinkedID = "Spec Paramlist";



        pl = new PropertyList();
        pl.setProperty("sdcid", "SpecSDC");
        pl.setProperty("linkid", LinkedID);

        pl.setProperty("keyid1", specID);
        pl.setProperty("keyid2", newVersion);

        pl.setProperty("specid", specID);
        pl.setProperty("specversionid", newVersion);
        pl.setProperty("variantid", CurrentVariantID);
        pl.setProperty("paramlistid", CurrentParamListID);
        pl.setProperty("paramlistversionid", CurrentVersionID);
        ap.processAction("DeleteSDIDetail", "1", pl);
        pl.setProperty("variantid", CurrentNewVariantID);
        pl.setProperty("paramlistversionid", CurrentNewVersionID);
        ap.processAction("AddSDIDetail", "1", pl);


      }

    }
    Logger.logInfo("FixSpecsParamlists END");

  }

  /**
   * Updating Spec Details with new Paramlists
   *
   * @param specID
   * @param specVersionID
   * @param newVersion
   * @throws ActionException
   */
  public void FixSpecsParamItems(String specID, String specVersionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixSpecsParamItems START");
    /* specparamitems */
    for (int l = 0; l < ParamlistIDs.length; l++) {
      String CurrentParamListID = ParamlistIDs[l];
      String CurrentVariantID = VariantIDs[l];
      String CurrentNewVariantID = NewVariantIDs[l];

      StringBuilder sqlDataset = new StringBuilder("");
      sqlDataset.append("SELECT NEW_PARAMS.RN,specparamitems.* ");
      sqlDataset.append("FROM specparamitems ");
      sqlDataset.append("inner join ( ");
      sqlDataset.append("select rownum as RN,paramlist.* from paramlist ");
      sqlDataset.append("where paramlistid = '");
      sqlDataset.append(CurrentParamListID);
      sqlDataset.append("' ");
      sqlDataset.append("AND variantid   = '");
      sqlDataset.append(CurrentVariantID);
      sqlDataset.append("' order by paramlistversionid asc");
      sqlDataset.append(") NEW_PARAMS ");
      sqlDataset
      .append("on specparamitems.paramlistid = NEW_PARAMS.paramlistid and Specparamitems.Paramlistversionid = NEW_PARAMS.Paramlistversionid and Specparamitems.Variantid = NEW_PARAMS.variantid ");
      sqlDataset.append(" ");
      sqlDataset.append("WHERE NEW_PARAMS.paramlistid IN ");
      sqlDataset.append(InParamListIDs);
      sqlDataset.append("  ");
      sqlDataset.append("AND NEW_PARAMS.variantid IN ");
      sqlDataset.append(InVariantIDs);
      sqlDataset.append(" ");
      sqlDataset.append("AND NEW_PARAMS.paramlistid = '");
      sqlDataset.append(CurrentParamListID);
      sqlDataset.append("' ");
      sqlDataset.append("AND NEW_PARAMS.variantid   = '");
      sqlDataset.append(CurrentVariantID);
      sqlDataset.append("' ");
      sqlDataset.append("and specparamitems.Specid = '");
      sqlDataset.append(specID);
      sqlDataset.append("' ");
      sqlDataset.append("and specparamitems.specversionid = '");
      sqlDataset.append(specVersionID);
      sqlDataset.append("' ");
      sqlDataset.append("ORDER BY NEW_PARAMS.paramlistversionid");
      DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());
      Logger.logInfo("log specparamitems == ");

      sqlDataset1.showData();
      // for each paramitem for the same spec, same paramlistid & same variant, multiple versions,
      // multiples paramitems
      for (int k = 0; k < sqlDataset1.getRowCount(); k++) {
        String CurrentVersionID = sqlDataset1.getValue(k, "paramlistversionid");
        String CurrentNewVersionID = sqlDataset1.getValue(k, "rn"); // new version

        String LinkedID = "Param Items";

        pl = new PropertyList();
        pl.setProperty("sdcid", "SpecSDC");
        pl.setProperty("linkid", LinkedID);
        pl.setProperty("keyid1", specID);
        pl.setProperty("keyid2", newVersion);

        pl.setProperty("specid", specID);
        pl.setProperty("specversionid", newVersion);
        pl.setProperty("variantid", CurrentVariantID);
        pl.setProperty("paramlistid", CurrentParamListID);
        pl.setProperty("paramlistversionid", CurrentVersionID);
        pl.setProperty("paramid", sqlDataset1.getValue(k, "paramid", ""));
        pl.setProperty("paramtype", sqlDataset1.getValue(k, "paramtype", ""));

        ap.processAction("DeleteSDIDetail", "1", pl);

        pl.setProperty("reportflag", sqlDataset1.getValue(k, "reportflag", ""));
        pl.setProperty("allowanyparamlistflag",
            sqlDataset1.getValue(k, "allowanyparamlistflag", ""));
        pl.setProperty("transformrule", sqlDataset1.getValue(k, "transformrule", ""));
        pl.setProperty("displayformat", sqlDataset1.getValue(k, "displayformat", ""));
        pl.setProperty("entryreftypeid", sqlDataset1.getValue(k, "entryreftypeid", ""));
        pl.setProperty("entrysdcid", sqlDataset1.getValue(k, "entrysdcid", ""));
        pl.setProperty("datatypes", sqlDataset1.getValue(k, "datatypes", ""));
        pl.setProperty("unitsid", sqlDataset1.getValue(k, "unitsid", ""));
        pl.setProperty("limittyperule", sqlDataset1.getValue(k, "limittyperule", ""));
        pl.setProperty("variantid", CurrentNewVariantID);
        pl.setProperty("paramlistversionid", CurrentNewVersionID);
        pl.setProperty("propsmatch", "Y");
        ap.processAction("AddSDIDetail", "1", pl);

      }
    }
    Logger.logInfo("FixSpecsParamItems END");

  }

  /**
   * Updating Spec Details with new Paramlists
   *
   * @param specID
   * @param specVersionID
   * @param newVersion
   * @throws ActionException
   */
  public void FixSpecsParamLimits(String specID, String specVersionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixSpecsParamLimits START");

    for (int l = 0; l < ParamlistIDs.length; l++) {
      String CurrentParamListID = ParamlistIDs[l];
      String CurrentVariantID = VariantIDs[l];
      String CurrentNewVariantID = NewVariantIDs[l];

      StringBuilder sqlDataset = new StringBuilder("");
      sqlDataset.append("SELECT NEW_PARAMS.RN,specparamlimits.* ");
      sqlDataset.append("FROM specparamlimits ");
      sqlDataset.append("inner join ( ");
      sqlDataset.append("select rownum as RN,paramlist.* from paramlist ");
      sqlDataset.append("where paramlistid = '");
      sqlDataset.append(CurrentParamListID);
      sqlDataset.append("' ");
      sqlDataset.append("AND variantid   = '");
      sqlDataset.append(CurrentVariantID);
      sqlDataset.append("' order by paramlistversionid asc");
      sqlDataset.append(") NEW_PARAMS ");
      sqlDataset
      .append("on specparamlimits.paramlistid = NEW_PARAMS.paramlistid and specparamlimits.Paramlistversionid = NEW_PARAMS.Paramlistversionid and specparamlimits.Variantid = NEW_PARAMS.variantid ");
      sqlDataset.append(" ");
      sqlDataset.append("WHERE NEW_PARAMS.paramlistid IN ");
      sqlDataset.append(InParamListIDs);
      sqlDataset.append("  ");
      sqlDataset.append("AND NEW_PARAMS.variantid IN ");
      sqlDataset.append(InVariantIDs);
      sqlDataset.append(" ");
      sqlDataset.append("AND NEW_PARAMS.paramlistid = '");
      sqlDataset.append(CurrentParamListID);
      sqlDataset.append("' ");
      sqlDataset.append("AND NEW_PARAMS.variantid   = '");
      sqlDataset.append(CurrentVariantID);
      sqlDataset.append("' ");
      sqlDataset.append("and specparamlimits.Specid = '");
      sqlDataset.append(specID);
      sqlDataset.append("' ");
      sqlDataset.append("and specparamlimits.specversionid = '");
      sqlDataset.append(specVersionID);
      sqlDataset.append("' ");
      sqlDataset.append("ORDER BY NEW_PARAMS.paramlistversionid");
      DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());
      sqlDataset1.showData();

      for (int k = 0; k < sqlDataset1.getRowCount(); k++) {
        String CurrentVersionID = sqlDataset1.getValue(k, "paramlistversionid");
        String CurrentNewVersionID = sqlDataset1.getValue(k, "rn"); // new version

        String LinkedID = "Param Limits";

        pl = new PropertyList();
        pl.setProperty("sdcid", "SpecSDC");
        pl.setProperty("linkid", LinkedID);
        pl.setProperty("keyid1", specID);
        pl.setProperty("keyid2", newVersion);

        pl.setProperty("specid", specID);
        pl.setProperty("specversionid", newVersion);
        pl.setProperty("variantid", CurrentVariantID);
        pl.setProperty("paramlistid", CurrentParamListID);
        pl.setProperty("paramlistversionid", CurrentVersionID);
        pl.setProperty("paramid", sqlDataset1.getValue(k, "paramid", ""));
        pl.setProperty("paramtype", sqlDataset1.getValue(k, "paramtype", ""));
        pl.setProperty("limittypesequence", sqlDataset1.getValue(k, "limittypesequence", ""));

        ap.processAction("DeleteSDIDetail", "1", pl);

        pl.setProperty("value1", sqlDataset1.getValue(k, "value1", ""));
        pl.setProperty("value2", sqlDataset1.getValue(k, "value2", ""));
        pl.setProperty("datatypes", sqlDataset1.getValue(k, "datatypes", ""));
        pl.setProperty("operator1", sqlDataset1.getValue(k, "operator1", ""));
        pl.setProperty("operator2", sqlDataset1.getValue(k, "operator2", ""));

        pl.setProperty("propsmatch", "Y");
        pl.setProperty("variantid", CurrentNewVariantID);
        pl.setProperty("paramlistversionid", CurrentNewVersionID);
        ap.processAction("AddSDIDetail", "1", pl);


      }
    }

    Logger.logInfo("FixSpecsParamLimits END");

  }

  /**
   * Updating SDC TextSpec with new Paramlists
   *
   * @param specID
   * @param specVersionID
   * @param newVersion
   * @throws ActionException
   */
  public void FixSpecsTextSpecs(String specID, String specVersionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixTextSpecs START");

    /* u_textspec */
    for (int l = 0; l < ParamlistIDs.length; l++) {
      String CurrentParamListID = ParamlistIDs[l];
      String CurrentVariantID = VariantIDs[l];
      String CurrentNewVariantID = NewVariantIDs[l];

      StringBuilder sqlDataset = new StringBuilder("");
      sqlDataset.append("select NEW_PARAMS.rn,u_textspec.* from u_textspec  ");
      sqlDataset.append("inner join ( ");
      sqlDataset.append("select rownum as RN,paramlist.* from paramlist ");
      sqlDataset.append("where paramlistid = '");
      sqlDataset.append(CurrentParamListID);
      sqlDataset.append("' ");
      sqlDataset.append("AND variantid   = '");
      sqlDataset.append(CurrentVariantID);
      sqlDataset.append("' order by paramlistversionid ");
      sqlDataset.append(") NEW_PARAMS ");
      sqlDataset
      .append("on u_textspec.paramlistid = NEW_PARAMS.paramlistid and u_textspec.Paramlistversionid = NEW_PARAMS.Paramlistversionid and u_textspec.Variantid = NEW_PARAMS.variantid ");
      sqlDataset.append(" ");
      sqlDataset.append("WHERE NEW_PARAMS.paramlistid IN ");
      sqlDataset.append(InParamListIDs);
      sqlDataset.append(" ");
      sqlDataset.append("AND NEW_PARAMS.variantid IN ");
      sqlDataset.append(InVariantIDs);
      sqlDataset.append(" ");
      sqlDataset.append("AND NEW_PARAMS.paramlistid = '");
      sqlDataset.append(CurrentParamListID);
      sqlDataset.append("' ");
      sqlDataset.append("AND NEW_PARAMS.variantid   = '");
      sqlDataset.append(CurrentVariantID);
      sqlDataset.append("' ");
      sqlDataset.append("and Specversionid = '");
      sqlDataset.append(specVersionID);
      sqlDataset.append("' ");
      sqlDataset.append("and Specid = '");
      sqlDataset.append(specID);
      sqlDataset.append("' ");
      sqlDataset.append("");
      DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());
      sqlDataset1.showData();


      for (int k = 0; k < sqlDataset1.getRowCount(); k++) {
        sqlDataset1.getValue(k, "paramlistversionid");
        String CurrentNewVersionID = sqlDataset1.getValue(k, "rn"); // new version



        pl = new PropertyList();
        pl.setProperty("sdcid", "TextSpec");


        pl.setProperty("specid", specID);
        pl.setProperty("specversionid", newVersion);
        pl.setProperty("keyid1", sqlDataset1.getValue(k, "u_textspecid", ""));
        ap.processAction("DeleteSDI", "1", pl);

        pl.setProperty("paramlistid", CurrentParamListID);
        pl.setProperty("paramlistversionid", CurrentNewVersionID);
        pl.setProperty("variantid", CurrentNewVariantID);
        pl.setProperty("paramid", sqlDataset1.getValue(k, "paramid", ""));
        pl.setProperty("paramtype", sqlDataset1.getValue(k, "paramtype", ""));
        pl.setProperty("textspecdesc", sqlDataset1.getValue(k, "textspecdesc", ""));
        ap.processAction("AddSDI", "1", pl);

      }

    }



    Logger.logInfo("FixTextSpecs END");

  }

  /**
   * Expiring old specs and activating new ones
   *
   * @param specID
   * @param specVersionID
   * @param newVersion
   * @throws ActionException
   */
  public void FixSpecsStatus(String specID, String specVersionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixSpecsStatus START");
    /* active status */

    pl = new PropertyList();
    pl.setProperty("sdcid", "SpecSDC");
    pl.setProperty("keyid1", specID);
    pl.setProperty("keyid2", specVersionID);
    pl.setProperty("versionstatus", "E");
    ap.processAction("EditSDI", "1", pl);

    pl = new PropertyList();
    pl.setProperty("sdcid", "SpecSDC");
    pl.setProperty("keyid1", specID);
    pl.setProperty("keyid2", newVersion);
    pl.setProperty("versionstatus", "A");
    ap.processAction("EditSDI", "1", pl);


    Logger.logInfo("FixSpecsStatus END");

  };

  private DataSet getUniqueSpecs(String inParamIDs, String InVarIDs) {

    Logger.logInfo("getUniqueSpecs START");

    StringBuilder sqlDataset = new StringBuilder("");
    sqlDataset.append("SELECT DISTINCT specid, ");
    sqlDataset.append("  specversionid, ");
    sqlDataset.append("  versionstatus ");
    sqlDataset.append("FROM ");
    sqlDataset.append("  ( SELECT DISTINCT spec.specid, ");
    sqlDataset.append("    spec.specversionid, ");
    sqlDataset.append("    spec.versionstatus, ");
    sqlDataset.append("    specparamlist.paramlistid, ");
    sqlDataset.append("    specparamlist.paramlistversionid, ");
    sqlDataset.append("    specparamlist.variantid ");
    sqlDataset.append("  FROM spec ");
    sqlDataset.append("  INNER JOIN specparamlist ");
    sqlDataset.append("  ON Specparamlist.Specid          = Spec.Specid ");
    sqlDataset.append("  AND Specparamlist.Specversionid  = Spec.Specversionid ");
    sqlDataset.append("  WHERE specparamlist.paramlistid IN ");
    sqlDataset.append(InParamListIDs);
    sqlDataset.append(" ");
    sqlDataset.append("  AND specparamlist.variantid     IN ");
    sqlDataset.append(InVariantIDs);
    sqlDataset.append(" ");
    sqlDataset.append("  AND spec.versionstatus           = 'A' ");
    sqlDataset.append("  UNION ");
    sqlDataset.append("  SELECT DISTINCT spec.specid, ");
    sqlDataset.append("    spec.specversionid, ");
    sqlDataset.append("    spec.versionstatus, ");
    sqlDataset.append("    specparamitems.paramlistid, ");
    sqlDataset.append("    specparamitems.paramlistversionid, ");
    sqlDataset.append("    specparamitems.variantid ");
    sqlDataset.append("  FROM spec ");
    sqlDataset.append("  INNER JOIN specparamitems ");
    sqlDataset.append("  ON specparamitems.Specid          = Spec.Specid ");
    sqlDataset.append("  AND specparamitems.Specversionid  = Spec.Specversionid ");
    sqlDataset.append("  WHERE specparamitems.paramlistid IN ");
    sqlDataset.append(InParamListIDs);
    sqlDataset.append(" ");
    sqlDataset.append("  AND specparamitems.variantid     IN ");
    sqlDataset.append(InVariantIDs);
    sqlDataset.append(" ");
    sqlDataset.append("  AND spec.versionstatus            = 'A' ");
    sqlDataset.append("  UNION ");
    sqlDataset.append("  SELECT DISTINCT spec.specid, ");
    sqlDataset.append("    spec.specversionid, ");
    sqlDataset.append("    spec.versionstatus, ");
    sqlDataset.append("    specparamlimits.paramlistid, ");
    sqlDataset.append("    specparamlimits.paramlistversionid, ");
    sqlDataset.append("    specparamlimits.variantid ");
    sqlDataset.append("  FROM spec ");
    sqlDataset.append("  INNER JOIN specparamlimits ");
    sqlDataset.append("  ON specparamlimits.Specid          = Spec.Specid ");
    sqlDataset.append("  AND specparamlimits.Specversionid  = Spec.Specversionid ");
    sqlDataset.append("  WHERE specparamlimits.paramlistid IN ");
    sqlDataset.append(InParamListIDs);
    sqlDataset.append(" ");
    sqlDataset.append("  AND specparamlimits.variantid     IN ");
    sqlDataset.append(InVariantIDs);
    sqlDataset.append(" ");
    sqlDataset.append("  AND spec.versionstatus             = 'A' ");
    sqlDataset.append("  UNION ");
    sqlDataset.append("  SELECT DISTINCT spec.specid, ");
    sqlDataset.append("    spec.specversionid, ");
    sqlDataset.append("    spec.versionstatus, ");
    sqlDataset.append("    u_textspec.paramlistid, ");
    sqlDataset.append("    u_textspec.paramlistversionid, ");
    sqlDataset.append("    u_textspec.variantid ");
    sqlDataset.append("  FROM spec ");
    sqlDataset.append("  INNER JOIN u_textspec ");
    sqlDataset.append("  ON u_textspec.Specid          = Spec.Specid ");
    sqlDataset.append("  AND u_textspec.Specversionid  = Spec.Specversionid ");
    sqlDataset.append("  WHERE u_textspec.paramlistid IN ");
    sqlDataset.append(InParamListIDs);
    sqlDataset.append(" ");
    sqlDataset.append("  AND u_textspec.variantid     IN ");
    sqlDataset.append(InVariantIDs);
    sqlDataset.append(" ");
    sqlDataset.append("  AND spec.versionstatus        = 'A' ");
    sqlDataset.append("  )");
    DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());
    sqlDataset1.showData();


    return sqlDataset1;


  }


}

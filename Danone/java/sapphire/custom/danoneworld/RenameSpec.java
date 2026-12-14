package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;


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

public class RenameSpec extends BaseAction {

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



  public void processAction(PropertyList props) throws SapphireException {
    qp = this.getQueryProcessor();
    ap = this.getActionProcessor();

    Logger.logInfo("RenameXSpec START");



    paramlistid = props.getProperty("paramlistids", ";");
    methode = props.getProperty("oldmethodids", ";");
    sNewMethode = props.getProperty("newmethodids", ";");

    ParamlistIDs = paramlistid.split(";");
    VariantIDs = methode.split(";");
    NewVariantIDs = sNewMethode.split(";");

    InParamListIDs = "( '" + paramlistid.replaceAll(";", "','") + "' )";
    InVariantIDs = "( '" + methode.replaceAll(";", "','") + "' )";


    Logger.logInfo("log InParamListIDs == " + InParamListIDs);
    Logger.logInfo("log InVariantIDs == " + InVariantIDs);


    // get specs to modify



    DataSet dsUniqueSpecs = getUniqueSpecs(InParamListIDs, InVariantIDs);
    /* Editing specs linked to old methods */
    if (dsUniqueSpecs.getRowCount() <= 0) {
      throw new SapphireException("No spec seems to be linked to the old analysis!!");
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

      Logger.logInfo("log AddSDIVersion for [" + SpecID + "," + SpecVersionID + "] gave == ["
          + SpecID + "," + NewVersion + "] ");



      // delete old details
      // add new details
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


    Logger.logInfo("RenameXSpec END");

  }

  private void FixWorkListEvalSpecs(String specID, String specVersionID, String newVersion)
      throws ActionException {
    // DONE Auto-generated method stub


    // DataSet dsWLEvalSpecs = getdsWLEvalSpecs(specID, specVersionID);

    StringBuilder sqlDataset = new StringBuilder("");
    sqlDataset.append("SELECT s_qcmethodsampletypeid,specid,specversionid "
        + "FROM s_qcmethodsampletype " + "WHERE Specid      = '" + specID + "' "
        + "AND Specversionid = '" + specVersionID + "' ");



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

  private void FixWorkListSpecs(String specID, String specVersionID, String newVersion)
      throws ActionException {

    // DataSet dsWLSpecs = getAffectedWList(specID, specVersionID);

    StringBuilder sqlDataset = new StringBuilder("");
    sqlDataset.append(" SELECT s_qcmethodid, " + "  s_qcmethodversionid " + "FROM s_qcmethod "
        + "WHERE Specid      = '" + specID + "' " + "AND Specversionid = '" + specVersionID + "' ");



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

  private void FixSampleTemplatesSpecs(String specID, String specVersionID, String newVersion)
      throws ActionException {

    // DataSet dsOldTemplateSpecs = getdsOldTemplateSpecs(specID, specVersionID);

    Logger.logInfo("getdsOldTemplateSpecs START");

    StringBuilder sqlDataset = new StringBuilder("");
    sqlDataset.append("SELECT sdispec.* " + "FROM s_sample " + "INNER JOIN  sdispec "
        + "ON  sdispec.sdcid            = 'Sample' "
        + "AND  sdispec.Keyid1          = S_Sample.S_Sampleid "
        + "WHERE s_sample.templateflag = 'Y' " + "and specid = '" + specID + "' "
        + "and specversionid = '" + specVersionID + "' " + "");

    DataSet dsOldTemplateSpecs = qp.getSqlDataSet(sqlDataset.toString());
    dsOldTemplateSpecs.showData();

    Logger.logInfo("getdsOldTemplateSpecs END");


    String[] Cols = dsOldTemplateSpecs.getColumns();
    for (int i = 0; i < dsOldTemplateSpecs.getRowCount(); i++) {
      pl = new PropertyList();
      for (int j = 0; j < Cols.length; j++) {

        if (!Cols[j].equals("new_name")) {
          Logger.logInfo("log col == " + Cols[j] + " val == "
              + dsOldTemplateSpecs.getValue(i, Cols[j]));
          pl.setProperty(Cols[j], dsOldTemplateSpecs.getValue(i, Cols[j]));
        }

      }

      ap.processAction("RemoveSDISpec", "1", pl);
      pl.setProperty("specversionid", newVersion);
      ap.processAction("AddSDISpec", "1", pl);

    }


  }

  private void FixSpecsWorkItems(String specID, String specVersionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixSpecsWorkItems START");
    StringBuilder sqlDataset = new StringBuilder("");
    sqlDataset.append("select workitemitem.* from workitemitem " + " " + "where sdcid = 'SpecSDC' "
        + "and keyid1 = '" + specID + "' " + "and keyid2 = '" + specVersionID + "'  " + "");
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

  public String FixSpecs(String specID, String specversionID) throws ActionException {
    Logger.logInfo("FixSpecs START");

    pl = new PropertyList();
    pl.setProperty("sdcid", "SpecSDC");
    pl.setProperty("keyid1", specID);
    pl.setProperty("keyid2", specversionID);
    ap.processAction("AddSDIVersion", "1", pl);


    Logger.logInfo("FixSpecs END");
    return pl.getProperty("newkeyid2");
  }

  public void FixSpecsParamlists(String specID, String specversionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixSpecsParamlists START");
    /* specparamlist */
    for (int l = 0; l < ParamlistIDs.length; l++) {
      String CurrentParamListID = ParamlistIDs[l];
      String CurrentVariantID = VariantIDs[l];
      String CurrentNewVariantID = NewVariantIDs[l];

      StringBuilder sqlDataset = new StringBuilder("");
      sqlDataset
          .append("select NEW_PARAMS.rn,specparamlist.* from specparamlist  " + "inner join ( "
              + "select rownum as RN,paramlist.* from paramlist " + "where paramlistid = '"
              + CurrentParamListID
              + "' "
              + "AND variantid   = '"
              + CurrentVariantID
              + "' order by paramlistversionid "
              + ") NEW_PARAMS "
              + "on specparamlist.paramlistid = NEW_PARAMS.paramlistid and specparamlist.Paramlistversionid = NEW_PARAMS.Paramlistversionid and specparamlist.Variantid = NEW_PARAMS.variantid "
              + " "
              + "WHERE NEW_PARAMS.paramlistid IN "
              + InParamListIDs
              + " "
              + "AND NEW_PARAMS.variantid IN "
              + InVariantIDs
              + " "
              + "AND NEW_PARAMS.paramlistid = '"
              + CurrentParamListID
              + "' "
              + "AND NEW_PARAMS.variantid   = '"
              + CurrentVariantID
              + "' "
              + "and Specversionid = '"
              + specversionID
              + "' "
              + "and Specid = '"
              + specID
              + "' "
              + "");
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

        // List<String> S = Collections.nCopies(sqlDataset1.getRowCount(), CurrentNewVariantID);
        // String[] array = S.toArray(new String[S.size()]);
        pl.setProperty("variantid", CurrentNewVariantID);
        // S = Collections.nCopies(sqlDataset1.getRowCount(), CurrentNewVersionID);
        // array = S.toArray(new String[S.size()]);
        pl.setProperty("paramlistversionid", CurrentNewVersionID);
        ap.processAction("AddSDIDetail", "1", pl);


      }

    }
    Logger.logInfo("FixSpecsParamlists END");

  }

  public void FixSpecsParamItems(String specID, String specVersionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixSpecsParamItems START");
    /* specparamitems */
    for (int l = 0; l < ParamlistIDs.length; l++) {
      String CurrentParamListID = ParamlistIDs[l];
      String CurrentVariantID = VariantIDs[l];
      String CurrentNewVariantID = NewVariantIDs[l];

      StringBuilder sqlDataset = new StringBuilder("");
      sqlDataset
          .append("SELECT NEW_PARAMS.RN,specparamitems.* " + "FROM specparamitems "
              + "inner join ( " + "select rownum as RN,paramlist.* from paramlist "
              + "where paramlistid = '"
              + CurrentParamListID
              + "' "
              + "AND variantid   = '"
              + CurrentVariantID
              + "' order by paramlistversionid asc"
              + ") NEW_PARAMS "
              + "on specparamitems.paramlistid = NEW_PARAMS.paramlistid and Specparamitems.Paramlistversionid = NEW_PARAMS.Paramlistversionid and Specparamitems.Variantid = NEW_PARAMS.variantid "
              + " "
              + "WHERE NEW_PARAMS.paramlistid IN "
              + InParamListIDs
              + "  "
              + "AND NEW_PARAMS.variantid IN "
              + InVariantIDs
              + " "
              + "AND NEW_PARAMS.paramlistid = '"
              + CurrentParamListID
              + "' "
              + "AND NEW_PARAMS.variantid   = '"
              + CurrentVariantID
              + "' "
              + "and specparamitems.Specid = '"
              + specID
              + "' "
              + "and specparamitems.specversionid = '"
              + specVersionID
              + "' "
              + "ORDER BY NEW_PARAMS.paramlistversionid");
      DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());
      Logger.logInfo("log specparamitems == ");
      sqlDataset1.showData();
      // for each paramitem for the same spec, same paramlistid & same variant, multiple versions,
      // multiples paramitems
      for (int k = 0; k < sqlDataset1.getRowCount(); k++) {
        String CurrentVersionID = sqlDataset1.getValue(k, "paramlistversionid");
        String CurrentNewVersionID = sqlDataset1.getValue(k, "rn"); // new version

        String LinkedID = "Param Items";
        // DataSet dsSpecs = getAffectedDetails("specparamitems", specID, specVersionID);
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
        // List<String> S = Collections.nCopies(sqlDataset1.getRowCount(), CurrentNewVariantID);
        // String[] array = S.toArray(new String[S.size()]);
        pl.setProperty("variantid", CurrentNewVariantID);
        // S = Collections.nCopies(sqlDataset1.getRowCount(), CurrentNewVersionID);
        // array = S.toArray(new String[S.size()]);
        pl.setProperty("paramlistversionid", CurrentNewVersionID);
        pl.setProperty("propsmatch", "Y");
        ap.processAction("AddSDIDetail", "1", pl);

      }
    }
    Logger.logInfo("FixSpecsParamItems END");

  }

  public void FixSpecsParamLimits(String specID, String specVersionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixSpecsParamLimits START");

    for (int l = 0; l < ParamlistIDs.length; l++) {
      String CurrentParamListID = ParamlistIDs[l];
      String CurrentVariantID = VariantIDs[l];
      String CurrentNewVariantID = NewVariantIDs[l];

      StringBuilder sqlDataset = new StringBuilder("");
      sqlDataset
          .append("SELECT NEW_PARAMS.RN,specparamlimits.* " + "FROM specparamlimits "
              + "inner join ( " + "select rownum as RN,paramlist.* from paramlist "
              + "where paramlistid = '"
              + CurrentParamListID
              + "' "
              + "AND variantid   = '"
              + CurrentVariantID
              + "' order by paramlistversionid asc"
              + ") NEW_PARAMS "
              + "on specparamlimits.paramlistid = NEW_PARAMS.paramlistid and specparamlimits.Paramlistversionid = NEW_PARAMS.Paramlistversionid and specparamlimits.Variantid = NEW_PARAMS.variantid "
              + " "
              + "WHERE NEW_PARAMS.paramlistid IN "
              + InParamListIDs
              + "  "
              + "AND NEW_PARAMS.variantid IN "
              + InVariantIDs
              + " "
              + "AND NEW_PARAMS.paramlistid = '"
              + CurrentParamListID
              + "' "
              + "AND NEW_PARAMS.variantid   = '"
              + CurrentVariantID
              + "' "
              + "and specparamlimits.Specid = '"
              + specID
              + "' "
              + "and specparamlimits.specversionid = '"
              + specVersionID
              + "' "
              + "ORDER BY NEW_PARAMS.paramlistversionid");
      DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());
      sqlDataset1.showData();
      // for each paramitem for the same spec, same paramlistid & same variant, multiple versions,
      // multiples paramitems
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
        // List<String> S = Collections.nCopies(sqlDataset1.getRowCount(), CurrentNewVariantID);
        // String[] array = S.toArray(new String[S.size()]);
        pl.setProperty("variantid", CurrentNewVariantID);
        // S = Collections.nCopies(sqlDataset1.getRowCount(), CurrentNewVersionID);
        // array = S.toArray(new String[S.size()]);
        pl.setProperty("paramlistversionid", CurrentNewVersionID);
        ap.processAction("AddSDIDetail", "1", pl);


      }
    }



    /* Param Limits */

    Logger.logInfo("FixSpecsParamLimits END");

  }

  public void FixSpecsTextSpecs(String specID, String specVersionID, String newVersion)
      throws ActionException {
    Logger.logInfo("FixTextSpecs START");

    /* u_textspec */
    for (int l = 0; l < ParamlistIDs.length; l++) {
      String CurrentParamListID = ParamlistIDs[l];
      String CurrentVariantID = VariantIDs[l];
      String CurrentNewVariantID = NewVariantIDs[l];

      StringBuilder sqlDataset = new StringBuilder("");
      sqlDataset
          .append("select NEW_PARAMS.rn,u_textspec.* from u_textspec  " + "inner join ( "
              + "select rownum as RN,paramlist.* from paramlist " + "where paramlistid = '"
              + CurrentParamListID
              + "' "
              + "AND variantid   = '"
              + CurrentVariantID
              + "' order by paramlistversionid "
              + ") NEW_PARAMS "
              + "on u_textspec.paramlistid = NEW_PARAMS.paramlistid and u_textspec.Paramlistversionid = NEW_PARAMS.Paramlistversionid and u_textspec.Variantid = NEW_PARAMS.variantid "
              + " "
              + "WHERE NEW_PARAMS.paramlistid IN "
              + InParamListIDs
              + " "
              + "AND NEW_PARAMS.variantid IN "
              + InVariantIDs
              + " "
              + "AND NEW_PARAMS.paramlistid = '"
              + CurrentParamListID
              + "' "
              + "AND NEW_PARAMS.variantid   = '"
              + CurrentVariantID
              + "' "
              + "and Specversionid = '"
              + specVersionID
              + "' "
              + "and Specid = '"
              + specID
              + "' "
              + "");
      DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());
      sqlDataset1.showData();
      // for each paramitem for the same spec, same paramlistid & same variant, multiple versions,
      // multiples paramitems
      for (int k = 0; k < sqlDataset1.getRowCount(); k++) {
        String CurrentVersionID = sqlDataset1.getValue(k, "paramlistversionid");
        String CurrentNewVersionID = sqlDataset1.getValue(k, "rn"); // new version



        pl = new PropertyList();
        pl.setProperty("sdcid", "TextSpec");


        pl.setProperty("specid", specID);
        pl.setProperty("specversionid", newVersion);
        pl.setProperty("keyid1", sqlDataset1.getValue(k, "u_textspecid", ""));
        ap.processAction("DeleteSDI", "1", pl);

        pl.setProperty("paramlistid", CurrentParamListID);
        pl.setProperty("paramlistversionid", CurrentVersionID);
        pl.setProperty("variantid", CurrentNewVariantID);
        pl.setProperty("paramid", sqlDataset1.getValue(k, "paramid", ""));
        pl.setProperty("paramtype", sqlDataset1.getValue(k, "paramtype", ""));
        pl.setProperty("textspecdesc", sqlDataset1.getValue(k, "textspecdesc", ""));
        ap.processAction("AddSDI", "1", pl);

      }

    }



    Logger.logInfo("FixTextSpecs END");

  }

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
    sqlDataset.append("SELECT DISTINCT specid, " + "  specversionid, " + "  versionstatus "
        + "FROM " + "  ( SELECT DISTINCT spec.specid, " + "    spec.specversionid, "
        + "    spec.versionstatus, " + "    specparamlist.paramlistid, "
        + "    specparamlist.paramlistversionid, " + "    specparamlist.variantid "
        + "  FROM spec " + "  INNER JOIN specparamlist "
        + "  ON Specparamlist.Specid          = Spec.Specid "
        + "  AND Specparamlist.Specversionid  = Spec.Specversionid "
        + "  WHERE specparamlist.paramlistid IN "
        + InParamListIDs
        + " "
        + "  AND specparamlist.variantid     IN "
        + InVariantIDs
        + " "
        + "  AND spec.versionstatus           = 'A' "
        + "  UNION "
        + "  SELECT DISTINCT spec.specid, "
        + "    spec.specversionid, "
        + "    spec.versionstatus, "
        + "    specparamitems.paramlistid, "
        + "    specparamitems.paramlistversionid, "
        + "    specparamitems.variantid "
        + "  FROM spec "
        + "  INNER JOIN specparamitems "
        + "  ON specparamitems.Specid          = Spec.Specid "
        + "  AND specparamitems.Specversionid  = Spec.Specversionid "
        + "  WHERE specparamitems.paramlistid IN "
        + InParamListIDs
        + " "
        + "  AND specparamitems.variantid     IN "
        + InVariantIDs
        + " "
        + "  AND spec.versionstatus            = 'A' "
        + "  UNION "
        + "  SELECT DISTINCT spec.specid, "
        + "    spec.specversionid, "
        + "    spec.versionstatus, "
        + "    specparamlimits.paramlistid, "
        + "    specparamlimits.paramlistversionid, "
        + "    specparamlimits.variantid "
        + "  FROM spec "
        + "  INNER JOIN specparamlimits "
        + "  ON specparamlimits.Specid          = Spec.Specid "
        + "  AND specparamlimits.Specversionid  = Spec.Specversionid "
        + "  WHERE specparamlimits.paramlistid IN "
        + InParamListIDs
        + " "
        + "  AND specparamlimits.variantid     IN "
        + InVariantIDs
        + " "
        + "  AND spec.versionstatus             = 'A' "
        + "  UNION "
        + "  SELECT DISTINCT spec.specid, "
        + "    spec.specversionid, "
        + "    spec.versionstatus, "
        + "    u_textspec.paramlistid, "
        + "    u_textspec.paramlistversionid, "
        + "    u_textspec.variantid "
        + "  FROM spec "
        + "  INNER JOIN u_textspec "
        + "  ON u_textspec.Specid          = Spec.Specid "
        + "  AND u_textspec.Specversionid  = Spec.Specversionid "
        + "  WHERE u_textspec.paramlistid IN "
        + InParamListIDs
        + " "
        + "  AND u_textspec.variantid     IN "
        + InVariantIDs
        + " "
        + "  AND spec.versionstatus        = 'A' " + "  )");

    DataSet sqlDataset1 = qp.getSqlDataSet(sqlDataset.toString());
    sqlDataset1.showData();

    /**/
    // DataSet dsAction = new DataSet();
    // if (sqlDataset1.getRowCount() > 0) {
    //
    // String skeyid1[] = StringUtil.split(sqlDataset1.getColumnValues("paramlistid", ";"), ";");
    // String skeyid2[] =
    // StringUtil.split(sqlDataset1.getColumnValues("paramlistversionid", ";"), ";");
    // String skeyid3[] = StringUtil.split(sqlDataset1.getColumnValues("variantid", ";"), ";");
    // HashMap<String, String> hmFilter = null;
    //
    //
    // for (int i = 0; i < skeyid1.length; i++) {
    // hmFilter = new HashMap<String, String>();
    // hmFilter.put("paramlistid", skeyid1[i]);
    // hmFilter.put("paramlistversionid", skeyid2[i]);
    // hmFilter.put("variantid", skeyid3[i]);
    // DataSet dsFilteredRow = sqlDataset1.getFilteredDataSet(hmFilter);
    // for (int j = 0; j < dsFilteredRow.getRowCount(); j++) {
    // dsAction.copyRow(dsFilteredRow, j, 1);
    // }
    // }
    // }
    // Logger.logInfo("log dsAction == ");
    // dsAction.showData();
    return sqlDataset1;


  }

  public void debug(String msg) {
    Logger.logInfo("[RenameMethodsAction]:    " + msg);
  }


  // public static String implode(String separator, String... data) {
  // StringBuilder sb = new StringBuilder();
  // for (int i = 0; i < data.length - 1; i++) {
  // // data.length - 1 => to not add separator at the end
  // if (!data[i].matches(" *")) {// empty string are ""; " "; "  "; and so on
  // sb.append(data[i]);
  // sb.append(separator);
  // }
  // }
  // sb.append(data[data.length - 1].trim());
  // Logger.logInfo("log implode == " + sb.toString());
  // return sb.toString();
  // }

}

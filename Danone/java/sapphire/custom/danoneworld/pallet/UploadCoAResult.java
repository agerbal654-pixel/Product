package sapphire.custom.danoneworld.pallet;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.apache.poi.hssf.usermodel.HSSFFormulaEvaluator;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellValue;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.custom.danoneworld.rules.Pallet;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

import com.labvantage.opal.util.OpalUtil;

public class UploadCoAResult extends CustomBaseAction {

  private final char COA_REF = 4;
  private final char LOT_NUMBER = 6;
  private final char SSCC = 7;
  private final char PRODUCTION_DATE = 8;
  private final char EXPIRY_DATE = 9;
  private final char PARAM_START = 10;

  private static final String SSCC_COLID = "ssccnumber";
  private static final String PRD_DATE_COLID = "productiondt";
  private static final String EXPIRY_DATE_COLID = "expirydt";
  private static final String COA_REF_COLID = "u_suppliercoanumber";

  private DataSet dsInputBatchInfo;
  private DataSet dsFileData;
  private String batchid;
  private DataSet dsBatchAnalysis;
  private DataSet dsPalletAnalysis;
  private DataSet dsResultToUpdate;
  private String sBatchCoARef;

  @Override
  public void processAction() throws SapphireException {
    info("Action UploadCoAResult START");

    try {

      // connectionInfo = new ConnectionInfo("rm", "dba");

      initData();

      for (int fileCurrentIndex = 0; fileCurrentIndex < dsFileData.getRowCount(); fileCurrentIndex++) {

        // STEP1
        checkSupplierLotNumber(fileCurrentIndex);

        // STEP2
        if (!isSSCCNumberEmpty(fileCurrentIndex)) {
          // STEP3
          int iDBDataRowIndex = rowIndexOfPalletWithSameSSCC(fileCurrentIndex);

          if (iDBDataRowIndex == -1)
            // STEP4
            createAPallet(fileCurrentIndex);

        }

      }

      // Once pallet are eventually created, proceed to the enterdataitem in batch

      initAnalysisDataSet();

      for (int fileCurrentIndex = 0; fileCurrentIndex < dsFileData.getRowCount(); fileCurrentIndex++) {

        // STEP2
        if (isSSCCNumberEmpty(fileCurrentIndex))
          // STEP6
          resultPerBatch(fileCurrentIndex);

        else
          // STEP5
          resultPerPallet(fileCurrentIndex);

      }

      processUpdate();


    } catch (IOException e) {
      throw new SapphireException(e);
    }

    info("Method processAction END");

  }

  private void processUpdate() throws ActionException {
    info("Method processUpdate START");

    if (dsResultToUpdate.getRowCount() > 0) {
      PropertyList pl = new PropertyList();
      pl.setProperty("sdcid", "Sample");

      for (int i = 0; i < dsResultToUpdate.getColumnCount(); i++) {
        String colId = dsResultToUpdate.getColumnId(i);
        pl.setProperty(colId, dsResultToUpdate.getColumnValues(colId, ";"));
      }

      getActionProcessor().processAction("EnterDataItem", "1", pl);

      // Release Data
      pl = new PropertyList();
      pl.setProperty("sdcid", "Sample");
      pl.setProperty("keyid1", dsResultToUpdate.getColumnValues("keyid1", ";"));
      pl.setProperty("paramlistid", dsResultToUpdate.getColumnValues("paramlistid", ";"));
      pl.setProperty("paramlistversionid", dsResultToUpdate.getColumnValues("paramlistversionid", ";"));
      pl.setProperty("variantid", dsResultToUpdate.getColumnValues("variantid", ";"));
      pl.setProperty("dataset", dsResultToUpdate.getColumnValues("dataset", ";"));
      pl.setProperty("paramid", dsResultToUpdate.getColumnValues("paramid", ";"));
      pl.setProperty("paramtype", dsResultToUpdate.getColumnValues("paramtype", ";"));
      pl.setProperty("replicateid", dsResultToUpdate.getColumnValues("replicateid", ";"));
      pl.setProperty("propsmatch", "Y");
      getActionProcessor().processAction("ReleaseDataItem", "1", pl);

      // Process UpdateDatasetStatus Action
      pl = new PropertyList();
      pl.setProperty("sdcid", "Sample");
      pl.setProperty("keyid1", OpalUtil.getUniqueValues(dsResultToUpdate.getColumnValues("keyid1", ";"), ";"));
      pl.setProperty("eventnotify", "Y");
      ap.processAction("UpdateDatasetStatus", "1", pl);

      // Process SyncSDIDataSetStatus Action
      pl = new PropertyList();
      pl.setProperty("sdcid", "Sample");
      pl.setProperty("keyid1", OpalUtil.getUniqueValues(dsResultToUpdate.getColumnValues("keyid1", ";"), ";"));
      ap.processAction("SyncSDIDataSetStatus", "1", pl);

      pl = new PropertyList();
      pl.setProperty("sdcid", "Batch");
      pl.setProperty("keyid1", batchid);
      pl.setProperty(COA_REF_COLID, sBatchCoARef);
      getActionProcessor().processAction("EditSDI", "1", pl);
    }

    info("Method processUpdate END");
  }



  private void initAnalysisDataSet() {
    info("Method initAnalysisDataSet START");

    dsBatchAnalysis =
        getQueryProcessor().getSqlDataSet(
            concat("select batchid, s_sampleid, paramlistid, paramlistversionid, variantid, dataset, paramid, paramtype, replicateid ",
                "from s_sample sa ", "join sdidataitem sdii on sdii.sdcid='Sample' and sdii.keyid1 = sa.s_sampleid ", "where sa.batchid = ('",
                batchid, "') order by batchid, s_sampleid "));


    dsPalletAnalysis =
        getQueryProcessor().getSqlDataSet(
            concat(
                "select pal.u_palletid, pal.ssccnumber, sa.s_sampleid, paramlistid, paramlistversionid, variantid, dataset, paramid, paramtype, replicateid ",
                "from u_pallet pal ", "join s_sample sa on sa.u_palletid = pal.u_palletid ",
                "join sdidataitem sdii on sdii.sdcid='Sample' and sdii.keyid1 = sa.s_sampleid ", "where pal.batchid = ('", batchid,
                "') order by pal.u_palletid, sa.s_sampleid "));

    info("Method initAnalysisDataSet END");
  }

  private void createAPallet(int i) throws ActionException {
    info("Method createAPallet START");

    String sCurrentSSCC = dsFileData.getValue(i, SSCC_COLID);

    PropertyList pl = new PropertyList();
    pl.setProperty("sdcid", "Pallet");
    pl.setProperty("palletdesc", concat("Auto(", sCurrentSSCC, ")"));
    pl.setProperty("batchid", batchid);
    pl.setProperty("analyticalstatus", Pallet.INITIAL);
    pl.setProperty(SSCC_COLID, sCurrentSSCC);
    pl.setProperty(PRD_DATE_COLID, dsFileData.getValue(i, PRD_DATE_COLID));
    pl.setProperty(EXPIRY_DATE_COLID, dsFileData.getValue(i, EXPIRY_DATE_COLID));
    pl.setProperty("securitydepartment", dsInputBatchInfo.getValue(0, "securitydepartment"));
    pl.setProperty("securityuser", dsInputBatchInfo.getValue(0, "securityuser"));
    getActionProcessor().processAction("AddSDI", "1", pl);

    // Modify dsInputBatchInfo to avoir another BD insert for the same sscc
    int lastRow = dsInputBatchInfo.addRow();
    String sNewKeyId1 = pl.getProperty("newkeyid1");
    dsInputBatchInfo.setString(lastRow, SSCC_COLID, sCurrentSSCC);
    dsInputBatchInfo.setString(lastRow, "u_palletid", sNewKeyId1);

    info("Method createAPallet END");
  }



  @SuppressWarnings("unchecked")
  private void resultPerPallet(int i) throws SapphireException {
    info("Method resultPerPallet START");


    HashMap<String, String> hmFilter = new HashMap<String, String>(2);
    ArrayList<Result> alResult = (ArrayList<Result>) dsFileData.getObject(i, "resultlist");
    String ssccNumber = dsFileData.getValue(i, SSCC_COLID);
    hmFilter.put(SSCC_COLID, ssccNumber);

    Logger.logInfo("DataSet dsPalletAnalysis");
    dsPalletAnalysis.showData();

    for (Result result : alResult) {

      hmFilter.put("paramid", result.paramid);

      DataSet dsPalletResultFilteredOnParamIdAndSSCC = dsPalletAnalysis.getFilteredDataSet(hmFilter);

      if (dsPalletResultFilteredOnParamIdAndSSCC.getRowCount() == 0) {
        throw new SapphireException(concat("No samples found for parameter ", result.paramid, " for the SSCC ", ssccNumber));
      } else if (dsPalletResultFilteredOnParamIdAndSSCC.getRowCount() > 1) {
        List<String> lSample = OpalUtil.getUniqueValueList(dsPalletResultFilteredOnParamIdAndSSCC.getColumnValues("s_sampleid", ";"), ";");
        if (lSample.size() > 1)
          throw new SapphireException(concat("More than 1 samples for parameter code ", result.paramid, " for the SSCC ", ssccNumber));
      } else {
        int lastRow = dsResultToUpdate.addRow();
        dsResultToUpdate.setString(lastRow, "keyid1", dsPalletResultFilteredOnParamIdAndSSCC.getValue(0, "s_sampleid"));
        dsResultToUpdate.setString(lastRow, "paramlistid", dsPalletResultFilteredOnParamIdAndSSCC.getValue(0, "paramlistid"));
        dsResultToUpdate.setString(lastRow, "paramlistversionid", dsPalletResultFilteredOnParamIdAndSSCC.getValue(0, "paramlistversionid"));
        dsResultToUpdate.setString(lastRow, "variantid", dsPalletResultFilteredOnParamIdAndSSCC.getValue(0, "variantid"));
        dsResultToUpdate.setString(lastRow, "dataset", dsPalletResultFilteredOnParamIdAndSSCC.getValue(0, "dataset"));
        dsResultToUpdate.setString(lastRow, "paramid", result.paramid);
        dsResultToUpdate.setString(lastRow, "paramtype", dsPalletResultFilteredOnParamIdAndSSCC.getValue(0, "paramtype"));
        dsResultToUpdate.setString(lastRow, "replicateid", dsPalletResultFilteredOnParamIdAndSSCC.getValue(0, "replicateid"));
        dsResultToUpdate.setString(lastRow, "enteredtext", result.getValue());
      }

    }


    info("Method resultPerPallet END");
  }



  @SuppressWarnings("unchecked")
  private void resultPerBatch(int i) throws SapphireException {

    info("Method resultPerBatch START");

    HashMap<String, String> hmFilter = new HashMap<String, String>(1);
    ArrayList<Result> alResult = (ArrayList<Result>) dsFileData.getObject(i, "resultlist");

    Logger.logInfo("DataSet dsBatchAnalysis");
    dsBatchAnalysis.showData();

    for (Result result : alResult) {

      hmFilter.put("paramid", result.paramid);

      DataSet dsBatchResultFilteredOnParamId = dsBatchAnalysis.getFilteredDataSet(hmFilter);

      if (dsBatchResultFilteredOnParamId.getRowCount() == 0) {
        throw new SapphireException(concat("No samples found for parameter ", result.paramid, " for the bacth."));
      } else if (dsBatchResultFilteredOnParamId.getRowCount() > 1) {
        throw new SapphireException(concat("More than 1 samples for parameter code ", result.paramid, " for the batch"));
      } else {
        int lastRow = dsResultToUpdate.addRow();
        dsResultToUpdate.setString(lastRow, "keyid1", dsBatchResultFilteredOnParamId.getValue(0, "s_sampleid"));
        dsResultToUpdate.setString(lastRow, "paramlistid", dsBatchResultFilteredOnParamId.getValue(0, "paramlistid"));
        dsResultToUpdate.setString(lastRow, "paramlistversionid", dsBatchResultFilteredOnParamId.getValue(0, "paramlistversionid"));
        dsResultToUpdate.setString(lastRow, "variantid", dsBatchResultFilteredOnParamId.getValue(0, "variantid"));
        dsResultToUpdate.setString(lastRow, "dataset", dsBatchResultFilteredOnParamId.getValue(0, "dataset"));
        dsResultToUpdate.setString(lastRow, "paramid", result.paramid);
        dsResultToUpdate.setString(lastRow, "paramtype", dsBatchResultFilteredOnParamId.getValue(0, "paramtype"));
        dsResultToUpdate.setString(lastRow, "replicateid", dsBatchResultFilteredOnParamId.getValue(0, "replicateid"));
        dsResultToUpdate.setString(lastRow, "enteredtext", result.getValue());

      }

    }

    info("Method resultPerBatch END");
  }



  private int rowIndexOfPalletWithSameSSCC(int i) {

    String sFileSSCCNumber = dsFileData.getValue(i, SSCC_COLID, "");
    int rowFound = dsInputBatchInfo.findRow(concat(SSCC_COLID, "=", sFileSSCCNumber));

    return rowFound;
  }



  private boolean isSSCCNumberEmpty(int i) {
    return dsFileData.getValue(i, SSCC_COLID, "").length() == 0;
  }



  private void initData() throws SapphireException, IOException {
    info("Method initData START");

    dsResultToUpdate = new DataSet(connectionInfo);
    batchid = props.getProperty("s_batchid");

    dsFileData = readFile();

    lg(" dsFileData ==" + dsFileData.toHTML());

    debug("File content : ");
    for (int i = 0; i < dsFileData.getRowCount(); i++) {
      debug("row ", i, " : ", dsFileData.get(i).toString());
    }

    dsInputBatchInfo =
        getQueryProcessor().getSqlDataSet(
            concat("select ba.s_batchid, ba.securityuser, ba.securitydepartment, ba.u_supplierlotnumber, pal.u_palletid, pal.ssccnumber ",
                "from s_batch ba left join u_pallet pal on pal.batchid = ba.s_batchid where ba.s_batchid = '", props.getProperty("s_batchid"), "' "));
    debug("Input batch information : ", dsInputBatchInfo);

    info("Method initData END");
  }



  private void checkSupplierLotNumber(int line) throws SapphireException {

    Logger.logInfo("UPLOADCOARESULT", "Method checkSupplierLotNumber Start...");

    String sDBSupplierLotNumber = dsInputBatchInfo.getValue(0, "u_supplierlotnumber", "");
    String sFileSupplierLotNumber = dsFileData.getValue(line, "u_supplierlotnumber", "");



    if (!sDBSupplierLotNumber.equals(sFileSupplierLotNumber))
      throw new SapphireException("Supplier lot number does not match");

  }

  private DataSet readFile() throws SapphireException, IOException {
    info("Method readFile START");
    FileInputStream f = null;

    DataSet dsData = new DataSet(connectionInfo);
    DataFormatter df = new DataFormatter();

    try {
      File fi = new File(props.getProperty("uploadedfiles"));
      f = new FileInputStream(fi);
      Workbook workbook = WorkbookFactory.create(f);

      Sheet sheet = workbook.getSheetAt(0);

      Row firstLine = sheet.getRow(0);

      int lastTitleColumn = firstLine.getLastCellNum();

      Iterator<Row> rowIterator = sheet.iterator();

      rowIterator.next();// skip header
      Row currentRow;

      int iLineNum = 1;

      while ((currentRow = sheet.getRow(iLineNum)) != null && currentRow.getCell(0) != null
          && currentRow.getCell(0).getCellType() != Cell.CELL_TYPE_BLANK) {

        Logger.logInfo("boucle");

        int iLastDSRow = dsData.addRow();



        /* By IA - 15/01/2016 - Mantis 0013846 */
        String supplierLotNumber = df.formatCellValue(currentRow.getCell(LOT_NUMBER));

        Cell cLotNumber = currentRow.getCell(LOT_NUMBER);

        switch (cLotNumber.getCellType()) {
          case Cell.CELL_TYPE_STRING:
            supplierLotNumber = cLotNumber.getStringCellValue();
            break;
          case Cell.CELL_TYPE_FORMULA:
            FormulaEvaluator fe = workbook.getCreationHelper().createFormulaEvaluator();
            CellValue cv = fe.evaluate(cLotNumber);
            if (cv.getStringValue() == null) {

              lg("cv.getNumberValue()" + cv.getNumberValue());
              // int ii = (int) cv.getNumberValue();
              // String s = Double.toString(cv.getNumberValue());
              // String s = String.valueOf(cv.getNumberValue());
              String s = fmt(cv.getNumberValue());
              supplierLotNumber = s;
            } else {
              supplierLotNumber = cv.getStringValue();
            }
            break;


        }

        lg(" supplierLotNumber == " + supplierLotNumber);
        /**/



        dsData.setString(iLastDSRow, "u_supplierlotnumber", supplierLotNumber);

        String ssccNumber = df.formatCellValue(currentRow.getCell(SSCC));
        dsData.setString(iLastDSRow, SSCC_COLID, ssccNumber);

        // Get Production Date
        Date productionDate = null;
        try {
          productionDate = currentRow.getCell(PRODUCTION_DATE).getDateCellValue();
        } catch (Exception e) {
          Logger.logInfo("Enable to get Production Date");
          Logger.logInfo(e.getMessage());
        }
        if (productionDate != null)
          dsData.setDate(iLastDSRow, PRD_DATE_COLID, productionDate.getTime());

        // Get Expiry Date
        Date expiryDate = null;
        try {
          expiryDate = currentRow.getCell(EXPIRY_DATE).getDateCellValue();
        } catch (Exception e) {
          Logger.logInfo("Enable to get Expiry Date");
          Logger.logInfo(e.getMessage());
        }
        if (expiryDate != null)
          dsData.setDate(iLastDSRow, EXPIRY_DATE_COLID, expiryDate.getTime());

        // Get COA Ref
        String sCoARef = getCellValueAsString(workbook, currentRow.getCell(COA_REF));
        if (sCoARef.length() > 0 && ssccNumber.length() == 0)
          sBatchCoARef = sCoARef;

        int columnIndex = PARAM_START;

        // Get Results

        ArrayList<Result> alParameters = new ArrayList<Result>();
        Cell currentCell;
        cellLoop: while ((currentCell = currentRow.getCell(columnIndex)) != null && columnIndex < lastTitleColumn) {

          if (currentCell == null || currentCell.getCellType() == Cell.CELL_TYPE_BLANK)
            break cellLoop;

          String cellValueFormatted;

          switch (currentCell.getCellType()) {

            case Cell.CELL_TYPE_STRING:
              cellValueFormatted = currentCell.getStringCellValue();
              StringResult rs = new StringResult();
              rs.setValue(cellValueFormatted);
              rs.paramid = firstLine.getCell(currentCell.getColumnIndex()).getStringCellValue();
              alParameters.add(rs);
              break;

            case Cell.CELL_TYPE_NUMERIC:
              BigDecimal bd = new BigDecimal(String.valueOf(currentCell.getNumericCellValue()));
              NumericResult nr = new NumericResult(connectionInfo);
              nr.setEnteredValue(bd);
              nr.paramid = firstLine.getCell(currentCell.getColumnIndex()).getStringCellValue();
              alParameters.add(nr);
              break;

            case Cell.CELL_TYPE_FORMULA:
              if (currentCell.getCachedFormulaResultType() == Cell.CELL_TYPE_STRING) {


                try {
                  cellValueFormatted = currentCell.getStringCellValue();
                  StringResult rsForumla = new StringResult();
                  rsForumla.setValue(cellValueFormatted);
                  rsForumla.paramid = firstLine.getCell(currentCell.getColumnIndex()).getStringCellValue();
                  alParameters.add(rsForumla);
                } catch (Exception e) {
                  Logger.logInfo("Enable to get Result");
                  Logger.logInfo(e.getMessage());
                }
              } else if (currentCell.getCachedFormulaResultType() == Cell.CELL_TYPE_NUMERIC) {

                try {
                  BigDecimal bdFormula = new BigDecimal(String.valueOf(currentCell.getNumericCellValue()));
                  NumericResult nrFormula = new NumericResult(connectionInfo);
                  nrFormula.setEnteredValue(bdFormula);
                  nrFormula.paramid = firstLine.getCell(currentCell.getColumnIndex()).getStringCellValue();
                  alParameters.add(nrFormula);
                } catch (Exception e) {
                  Logger.logInfo("Enable to get Result");
                  Logger.logInfo(e.getMessage());
                }
              }
              break;

          }

          columnIndex++;

        }

        dsData.setObject(iLastDSRow, "resultlist", alParameters);

        iLineNum++;

      }

    } catch (Exception e) {
      throw new SapphireException(e);
    } finally {
      if (f != null) {
        f.close();
      }
    }

    info("Method readFile END");
    return dsData;
  }

  private String getCellValueAsString(Workbook bk, Cell cell) throws SapphireException {

    Logger.logInfo("UPLOADCOARESULT", "Method getCellValueAsString Start...");
    lg(" cell.getCellType() == " + cell.getCellType());
    switch (cell.getCellType()) {
      case Cell.CELL_TYPE_BLANK:
        lg(" coa is blank ");
        return "";
      case Cell.CELL_TYPE_NUMERIC:
        lg(" coa is numeric ");
        DataFormatter objDefaultFormat = new DataFormatter();
        FormulaEvaluator objFormulaEvaluator = new HSSFFormulaEvaluator((HSSFWorkbook) cell.getRow().getSheet().getWorkbook());
        objFormulaEvaluator.evaluate(cell);
        String cellValueStr = objDefaultFormat.formatCellValue(cell, objFormulaEvaluator);
        return cellValueStr;
      case Cell.CELL_TYPE_STRING:
        lg(" coa is string ");
        return cell.getStringCellValue();
      case Cell.CELL_TYPE_FORMULA:

        // By IA - Not all formulas work with a getStringCellValue
        // Mantis 0015328
        lg(" coa is formula ");
        FormulaEvaluator fe = bk.getCreationHelper().createFormulaEvaluator();
        CellValue cv = fe.evaluate(cell);
        lg(" cv.getStringValue() == " + cv.getStringValue());
        lg(" cv.getNumberValue() == " + cv.getNumberValue());
        lg(" cv.getBooleanValue() == " + cv.getBooleanValue());


        String CoaR = "";
        if (cv.getStringValue() == null) {
          // int ii = (int) cv.getNumberValue();
          CoaR = fmt(cv.getNumberValue());

        } else {
          CoaR = cv.getStringValue();
        }
        lg("coa == " + CoaR);
        return CoaR;
      default:
        throw new SapphireException(concat("Unsupported column type for cell at row ", cell.getRowIndex(), " and column ", cell.getColumnIndex()));
    }
  }

  public void lg(String msg) {
    Logger.logInfo(" UploadCoAResult.java ", msg);
  }

  public static String fmt(double d) {
    if (d == (long) d)
      return String.format("%d", (long) d);
    else
      return String.format("%s", d);
  }

}

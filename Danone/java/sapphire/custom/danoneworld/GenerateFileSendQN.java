package sapphire.custom.danoneworld;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class GenerateFileSendQN extends BaseAction {
   PrintStream out;
   DataSet dsIncidentInfo;

   public void processAction(PropertyList props) throws SapphireException {
      try {
         Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN START -------------------");
         this.dsIncidentInfo = new DataSet();
         String sIncidentids = props.getProperty("keyid1", "");
         String sSendnewqn = props.getProperty("sendnewqn", "N");
         if (sIncidentids.equals("")) {
            throw new SapphireException("Input properties is empty.");
         } else {
            String sOutputFolder = this.getFolderOutput();
            this.getIncidentInfo(sIncidentids);
            String[] sIncidentIdsTab = StringUtil.split(sIncidentids, ";");

            for(int i = 0; i < sIncidentIdsTab.length; ++i) {
               String sCurrentIncidentid = sIncidentIdsTab[i];
               this.checkIncidentInfo(sCurrentIncidentid);
               this.createFilesByIncidentId(sCurrentIncidentid, sOutputFolder, sSendnewqn);
            }

            Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN END -------------------");
         }
      } catch (SapphireException var8) {
         Logger.logError("GenerateFileSendQN", "SapphireException - " + var8.getMessage());
         throw new SapphireException("SapphireException - " + var8.getMessage());
      } catch (Exception var9) {
         Logger.logError("GenerateFileSendQN", "Exception - " + var9.getMessage());
         throw new SapphireException("Exception - " + var9.getMessage());
      }
   }

   private String getFolderOutput() throws SapphireException {
      Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN method getFolderOutput START -------------------");
      StringBuffer sbSQL = new StringBuffer();
      sbSQL.append("SELECT value AS directoryid ");
      sbSQL.append("FROM u_variables ");
      sbSQL.append("WHERE u_variablesid = 'SAPInterfaceOut' ");
      DataSet dsDirectoryId = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
      if (dsDirectoryId.getRowCount() == 0) {
         Logger.logError("GenerateFileSendQN", "Variable SAPInterfaceOut not found!");
         throw new SapphireException("GenerateFileSendQN", "Variable SAPInterfaceOut not found!");
      } else {
         String sDirectory = dsDirectoryId.getString(0, "directoryid", "");
         File fDirectory = new File(sDirectory);
         if (!fDirectory.isDirectory()) {
            Logger.logError("GenerateFileSendQN", sDirectory + " is not a directory!");
            throw new SapphireException("GenerateFileSendQN", sDirectory + " is not a directory!");
         } else {
            Logger.logInfo("GenerateFileSendQN", "*****CUSTOM INFO sDirectory output = " + sDirectory);
            Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN method getFolderOutput START -------------------");
            return sDirectory;
         }
      }
   }

   private void getIncidentInfo(String sIncidentids) throws SapphireException {
      Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN method getIncidentInfo START -------------------");
      StringBuffer sbSQL = new StringBuffer("");
      sbSQL.append("SELECT incident.incidentid, incident.departmentid, incident.u_qnstatus , ");
      sbSQL.append("(select top 1 u_erpcode.U_ERPNUMBER from u_erpcode, s_product where u_erpcode.U_SDCID = 'Product' and s_product.S_PRODUCTID = u_erpcode.U_KEYID1 and s_batch.PRODUCTID = s_product.S_PRODUCTID and u_erpcode.U_STATUS = 'Active' and s_product.S_PRODUCTID = s_batch.productid  and u_erpcode.U_DEPARTMENTID = s_batch.securitydepartment) u_erp_code, ");
      sbSQL.append("s_batch.u_materialdoc, incident.u_defectpriority, incident.u_inoutspecification ,  ");
      sbSQL.append("incident.u_complaintquantity , incident.u_returnedquantity ,incident.u_incidentdescription , ");
      sbSQL.append("incident.explanation , u_defectcategoryincdt.u_defectcategory, u_defectcategoryincdt.u_defectsubcategory,  ");
      sbSQL.append("u_defectcategoryincdt.u_causetext, incident.u_extracostflag, incident.u_extracost, incident.createby, s_batch.u_supplierid ");
      sbSQL.append("FROM incident ");
      sbSQL.append("JOIN s_batch ON incident.u_linksdcid='Batch' AND s_batch.s_batchid=incident.u_linkkeyid1 ");
      sbSQL.append("LEFT JOIN u_defectcategoryincdt ON u_defectcategoryincdt.u_incidentid=incident.incidentid ");
      sbSQL.append("WHERE incident.incidentid IN ('").append(sIncidentids.replaceAll(";", "','")).append("') ");
      this.dsIncidentInfo = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
      Logger.logDebug("GenerateFileSendQN", "*****CUSTOM INFO dsIncidentInfo\n" + this.dsIncidentInfo);
      Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN method getIncidentInfo END -------------------");
   }

   private void checkIncidentInfo(String sIncidentid) throws SapphireException {
      Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN method checkIncidentInfo START -------------------");
      HashMap<String, String> hmFilter = new HashMap();
      hmFilter.put("incidentid", sIncidentid);
      DataSet dsOnIncidentInfo = this.dsIncidentInfo.getFilteredDataSet(hmFilter);
      ArrayList<String> alColumnMissing = new ArrayList();
      if (dsOnIncidentInfo.getValue(0, "u_materialdoc", "").length() == 0) {
         alColumnMissing.add("Material Doc");
      }

      if (dsOnIncidentInfo.getValue(0, "u_defectpriority", "").length() == 0) {
         alColumnMissing.add("Priority");
      }

      if (dsOnIncidentInfo.getValue(0, "u_inoutspecification", "").length() == 0) {
         alColumnMissing.add("In Out Specification");
      }

      if (dsOnIncidentInfo.getValue(0, "u_extracostflag", "").length() == 0) {
         alColumnMissing.add("Extra Cost Flag");
      }

      if (dsOnIncidentInfo.getValue(0, "u_extracostflag", "").equals("ZDT") && dsOnIncidentInfo.getValue(0, "u_extracost", "").length() == 0) {
         alColumnMissing.add("Extra Cost");
      }

      if (dsOnIncidentInfo.getValue(0, "u_complaintquantity", "").length() == 0) {
         alColumnMissing.add("Complaint Quantity");
      }

      if (dsOnIncidentInfo.getValue(0, "u_returnedquantity", "").length() == 0) {
         alColumnMissing.add("Returned Quantity");
      }

      boolean bAtleastOnDefectCategory = false;

      for(int j = 0; j < dsOnIncidentInfo.getRowCount(); ++j) {
         if (dsOnIncidentInfo.getValue(j, "u_defectcategory", "").length() != 0 && dsOnIncidentInfo.getValue(j, "u_defectsubcategory", "").length() != 0 && dsOnIncidentInfo.getValue(j, "u_causetext", "").length() != 0) {
            bAtleastOnDefectCategory = true;
            break;
         }
      }

      if (!bAtleastOnDefectCategory) {
         alColumnMissing.add("No complete line of the element Categoryon the incident (Defect Category, Defect Sub Category and Cause Text)");
      }

      if (alColumnMissing.size() <= 0) {
         Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN method checkIncidentInfo END -------------------");
      } else {
         StringBuffer sbMsgError = new StringBuffer();
         if (alColumnMissing.size() > 1) {
            sbMsgError.append("The following columns are missing to allow the sending of the QN : ");

            for(int i = 0; i < alColumnMissing.size(); ++i) {
               sbMsgError.append("<BR> - ").append((String)alColumnMissing.get(i));
            }
         } else {
            sbMsgError.append("The column \"").append((String)alColumnMissing.get(0)).append("\" is missing to allow the sending of the QN.");
         }

         throw new SapphireException(sbMsgError.toString());
      }
   }

   private void createFilesByIncidentId(String sIncidentid, String sOutputFolder, String sSendnewqn) throws SapphireException {
      Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN method createFilesByIncidentId START -------------------");
      String sPlantid = "";
      Date dt = new Date();
      SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss");
      HashMap<String, String> hmFilter = new HashMap();
      hmFilter.put("incidentid", sIncidentid);
      DataSet dsOnIncidentInfo = this.dsIncidentInfo.getFilteredDataSet(hmFilter);
      DataSet dsFileInfo = new DataSet();
      dsFileInfo.addColumn("SYSTEM", 0);
      dsFileInfo.addColumn("FLOW", 0);
      dsFileInfo.addColumn("PLANT", 0);
      dsFileInfo.addColumn("NOTIFICATIONTYPE", 0);
      dsFileInfo.addColumn("STATUS", 0);
      dsFileInfo.addColumn("MATERIAL", 0);
      dsFileInfo.addColumn("MATERIALDOC", 0);
      dsFileInfo.addColumn("PRIORITY", 0);
      dsFileInfo.addColumn("SPECCODE", 0);
      dsFileInfo.addColumn("COMPLAINTQTY", 0);
      dsFileInfo.addColumn("RETURNEDQTY", 0);
      dsFileInfo.addColumn("DESCRIPTION", 0);
      dsFileInfo.addColumn("EXPLANATION", 0);
      dsFileInfo.addColumn("DEFECTCAT", 0);
      dsFileInfo.addColumn("DEFECTSUBCAT", 0);
      dsFileInfo.addColumn("CAUSETEXT", 0);
      dsFileInfo.addColumn("EXTRACOSTFLAG", 0);
      dsFileInfo.addColumn("EXTRACOSTAMOUNT", 0);
      dsFileInfo.addColumn("ROLE", 0);
      dsFileInfo.addColumn("CREATEBY", 0);
      dsFileInfo.addColumn("PARTN_ROLE_SUPPLIER", 0);
      dsFileInfo.addColumn("GOODSSUPPLIER", 0);
      dsFileInfo.addColumn("LINE_INFO", 0);

      for(int j = 0; j < dsOnIncidentInfo.getRowCount(); ++j) {
         int iRow = dsFileInfo.addRow();
         dsFileInfo.setString(iRow, "SYSTEM", "SAP");
         dsFileInfo.setString(iRow, "FLOW", "INCIDENT");
         if (dsOnIncidentInfo.getValue(j, "departmentid", "").length() > 4) {
            sPlantid = dsOnIncidentInfo.getValue(j, "departmentid", "").substring(dsOnIncidentInfo.getValue(j, "departmentid", "").length() - 4, dsOnIncidentInfo.getValue(j, "departmentid", "").length());
         } else {
            sPlantid = dsOnIncidentInfo.getValue(j, "departmentid", "");
         }

         dsFileInfo.setString(iRow, "PLANT", sPlantid);
         dsFileInfo.setString(iRow, "NOTIFICATIONTYPE", "Z8");
         dsFileInfo.setString(iRow, "STATUS", dsOnIncidentInfo.getValue(j, "u_qnstatus", ""));
         dsFileInfo.setString(iRow, "MATERIAL", dsOnIncidentInfo.getValue(j, "u_erp_code", ""));
         dsFileInfo.setString(iRow, "MATERIALDOC", dsOnIncidentInfo.getValue(j, "u_materialdoc", ""));
         dsFileInfo.setString(iRow, "PRIORITY", dsOnIncidentInfo.getValue(j, "u_defectpriority", ""));
         dsFileInfo.setString(iRow, "SPECCODE", dsOnIncidentInfo.getValue(j, "u_inoutspecification", ""));
         dsFileInfo.setString(iRow, "COMPLAINTQTY", dsOnIncidentInfo.getValue(j, "u_complaintquantity", ""));
         dsFileInfo.setString(iRow, "RETURNEDQTY", dsOnIncidentInfo.getValue(j, "u_returnedquantity", ""));
         dsFileInfo.setString(iRow, "DESCRIPTION", dsOnIncidentInfo.getValue(j, "u_incidentdescription", ""));
         dsFileInfo.setString(iRow, "EXPLANATION", dsOnIncidentInfo.getValue(j, "explanation", ""));
         dsFileInfo.setString(iRow, "DEFECTCAT", dsOnIncidentInfo.getValue(j, "u_defectcategory", ""));
         dsFileInfo.setString(iRow, "DEFECTSUBCAT", dsOnIncidentInfo.getValue(j, "u_defectsubcategory", ""));
         dsFileInfo.setString(iRow, "CAUSETEXT", dsOnIncidentInfo.getValue(j, "u_causetext", ""));
         dsFileInfo.setString(iRow, "EXTRACOSTFLAG", dsOnIncidentInfo.getValue(j, "u_extracostflag", ""));
         dsFileInfo.setString(iRow, "EXTRACOSTAMOUNT", dsOnIncidentInfo.getValue(j, "u_extracost", ""));
         dsFileInfo.setString(iRow, "ROLE", "KU");
         dsFileInfo.setString(iRow, "CREATEBY", dsOnIncidentInfo.getValue(j, "createby", ""));
         dsFileInfo.setString(iRow, "PARTN_ROLE_SUPPLIER", "GS");
         dsFileInfo.setString(iRow, "GOODSSUPPLIER", dsOnIncidentInfo.getValue(j, "u_supplierid", ""));
         StringBuffer sLineInfo = new StringBuffer("");
         sLineInfo.append(dsFileInfo.getValue(iRow, "SYSTEM", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "FLOW", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "PLANT", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "NOTIFICATIONTYPE", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "STATUS", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "MATERIAL", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "MATERIALDOC", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "PRIORITY", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "SPECCODE", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "COMPLAINTQTY", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "RETURNEDQTY", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "DESCRIPTION", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "EXPLANATION", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "DEFECTCAT", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "DEFECTSUBCAT", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "CAUSETEXT", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "EXTRACOSTFLAG", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "EXTRACOSTAMOUNT", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "ROLE", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "CREATEBY", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "PARTN_ROLE_SUPPLIER", "")).append(";");
         sLineInfo.append(dsFileInfo.getValue(iRow, "GOODSSUPPLIER", ""));
         dsFileInfo.setString(iRow, "LINE_INFO", sLineInfo.toString());
      }

      Logger.logDebug("GenerateFileSendQN", "*****CUSTOM INFO dsFileInfo\n" + dsFileInfo);
      String sFileName = "";
      if (!sSendnewqn.equals("Y") && !dsOnIncidentInfo.getValue(0, "u_qnstatus", "").equals("10")) {
         sFileName = "BAMBOO_" + sIncidentid + "_UPDATE_" + sPlantid + "_SAP_QN_" + fmt.format(dt) + ".CSV";
      } else {
         sFileName = "BAMBOO_" + sIncidentid + "_CREATE_" + sPlantid + "_SAP_QN_" + fmt.format(dt) + ".CSV";
      }

      Logger.logDebug("GenerateFileSendQN", "*****CUSTOM INFO sFileName = " + sFileName);
      this.writeFile(sFileName, sOutputFolder, dsFileInfo);
      String sFileNameStatus = "BAMBOO_" + sIncidentid + "_STATUS_" + sPlantid + "_SAP_QN_" + fmt.format(dt) + ".CSV";
      Logger.logDebug("GenerateFileSendQN", "*****CUSTOM INFO sFileNameStatus = " + sFileNameStatus);
      this.writeFile(sFileNameStatus, sOutputFolder, dsFileInfo);
      Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN method createFilesByIncidentId END -------------------");
   }

   private void writeFile(String sFileName, String sOutputFolder, DataSet dsFileInfo) throws SapphireException {
      Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN method writeFile END -------------------");

      try {
         String sPathFileName = sOutputFolder + File.separator + sFileName;
         Logger.logDebug("GenerateFileSendQN", "*****CUSTOM INFO sPathFileName = " + sPathFileName);

         try {
            FileOutputStream fos = new FileOutputStream(sPathFileName);
            this.out = new PrintStream(fos);
            int j = 0;

            while(true) {
               if (j >= dsFileInfo.getRowCount()) {
                  this.out.close();
                  break;
               }

               this.out.println(dsFileInfo.getValue(j, "LINE_INFO", ""));
               ++j;
            }
         } catch (FileNotFoundException var12) {
            Logger.logError("Error during file creation : " + var12.getMessage());
            throw new SapphireException("Error during file creation : " + var12.getMessage());
         }
      } catch (SapphireException var13) {
         Logger.logError("SapphireException - " + var13.getMessage());
         throw new SapphireException("SapphireException - " + var13.getMessage());
      } catch (Exception var14) {
         Logger.logError("GenerateFileSendQN", "Exception - " + var14.getMessage());
         throw new SapphireException("Exception - " + var14.getMessage());
      } finally {
         if (this.out != null) {
            this.out.close();
         }

      }

      Logger.logInfo("GenerateFileSendQN", "-----------------GenerateFileSendQN method writeFile END -------------------");
   }
}

package sapphire.custom.danoneworld.pallet;


import java.io.File;
import java.io.FileOutputStream;

import java.io.PrintStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;


/**
 * Description : Interface From Bamboo to Gardian
 *
 * <p/>
 * Action based on the java class: ExportPalletGuardian
 * <p/>
 * Inputs:
 * 1. keyid1 - pallet Id selected
 * 2. variableid - variable id for outpu directory
 * 3. flow - Usage decision or CREATE_USED
 *
 *
 *
 * @author Frederic RABER 05/08/2015
 * @version
 */
public class ExportPalletGuardian extends BaseAction {

    private PrintStream psFile=null;
    private QueryProcessor query;


    public void processAction(PropertyList props) throws SapphireException{

        Logger.logInfo("ExportPalletGuardian","----------------- ACTION ExportPalletGuardian START ----------------");
        try{
            query = this.getQueryProcessor();

            String sSeparator=";";

//          Get Input Protperties
            String sPalletIds = props.getProperty("keyid1","");
            String sVariableid = props.getProperty("variableid","SSCCInterfaceOut");
            String sFlow = props.getProperty("flow","Usage decision");

            String sFilePath=getDirectory(sVariableid);

            StringBuffer sbSQL=new StringBuffer("SELECT u_pallet.u_palletid, u_pallet.ssccnumber, u_erpcode.u_erpnumber ,s_batch.securitydepartment, ")
            .append("u_pallet.status, u_pallet.reasoncode, u_pallet.gradevalue, u_pallet.decisionremarks, u_pallet.workcenter, u_pallet.bagnumber ")//, u_pallet.supplierpalletnumber ")
            .append("FROM u_pallet ")
            .append("JOIN s_batch ON u_pallet.batchid=s_batch.s_batchid ")
            .append("JOIN u_erpcode ON u_erpcode.u_sdcid='Product' and u_erpcode.u_keyid1=s_batch.productid AND u_erpcode.u_status='Active' and u_erpcode.u_departmentid=s_batch.securitydepartment ")
            .append("WHERE u_pallet.u_palletid in ('").append(sPalletIds.replaceAll(";","','")).append("') ")
            .append("order by  u_pallet.u_palletid ");
            DataSet dsAllPalletInfo=query.getSqlDataSet(sbSQL.toString());
            Logger.logInfo("ExportPalletGuardian","******CUSTOM INFO : dsAllPalletInfo");
            dsAllPalletInfo.showData();

            dsAllPalletInfo.addColumn("plantcode",DataSet.STRING);
            for(int i=0;i<dsAllPalletInfo.getRowCount();i++){
            	dsAllPalletInfo.setString(i,"plantcode",dsAllPalletInfo.getValue(i,"securitydepartment","").substring(dsAllPalletInfo.getValue(i,"securitydepartment","").lastIndexOf("-")+1,dsAllPalletInfo.getValue(i,"securitydepartment","").length()));
            }
            dsAllPalletInfo.sort("plantcode,u_palletid");
            ArrayList alPalletByPlantCode=dsAllPalletInfo.getGroupedDataSets("plantcode");
            for(int j=0;j<alPalletByPlantCode.size();j++){
            	DataSet dsPalletInfo=(DataSet) alPalletByPlantCode.get(j);

            	StringBuffer sbFileData=new StringBuffer();
                for(int i=0;i<dsPalletInfo.getRowCount();i++){
                	 sbFileData.append("BAMBOO").append(sSeparator)
                	 .append("@#FLOW#@").append(sSeparator)
                	 .append(dsPalletInfo.getValue(i,"ssccnumber","")).append(sSeparator)
                	 .append(dsPalletInfo.getValue(i,"u_erpnumber","")).append(sSeparator)
                	 .append(dsPalletInfo.getValue(i,"plantcode","")).append(sSeparator)
                	 .append(dsPalletInfo.getValue(i,"status","")).append(sSeparator)
                	 .append(dsPalletInfo.getValue(i,"reasoncode","")).append(sSeparator)
                	 .append(dsPalletInfo.getValue(i,"gradevalue","")).append(sSeparator)
                	 .append(dsPalletInfo.getValue(i,"decisionremarks","")).append(sSeparator)
                	 .append(dsPalletInfo.getValue(i,"bagnumber","")).append(sSeparator)
                	 .append(dsPalletInfo.getValue(i,"workcenter","")).append("\r\n");//.append(sSeparator);
                	 //.append(dsPalletInfo.getValue(i,"supplierpalletnumber","")).append(sSeparator);

                }

                if(sFlow.equals("Usage decision")){
                	String sFileData=sbFileData.toString().replaceAll("@#FLOW#@",sFlow);
                	Date dt = new Date();
                    SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss");
                    StringBuffer sbFileName=new StringBuffer("BAMBOO_STATUS_SSCC_").append(dsPalletInfo.getValue(0,"plantcode","")).append("_").append(fmt.format(dt)).append(".csv");
                    Logger.logInfo("ExportPalletGuardian",new StringBuffer("******CUSTOM INFO : sbFileName ").append(sbFileName).toString());
                    String sFilePathComplet = new StringBuffer(sFilePath.toString()).append(File.separator).append(sbFileName).toString();
                    psFile = new PrintStream(new FileOutputStream(sFilePathComplet));

                    psFile.print(sFileData);

                    psFile.close();
                }else{

                	String sFileDataUSED=sbFileData.toString().replaceAll("@#FLOW#@","Used");

                	Date dt = new Date();
                    SimpleDateFormat fmt = new SimpleDateFormat("yyyyMMddHHmmss");

                    StringBuffer sbFileName=new StringBuffer("BAMBOO_USED_SSCC_").append(dsPalletInfo.getValue(0,"plantcode","")).append("_").append(fmt.format(dt)).append(".csv");
                    Logger.logInfo("ExportPalletGuardian",new StringBuffer("******CUSTOM INFO : sbFileName ").append(sbFileName).toString());
                    String sFilePathComplet = new StringBuffer(sFilePath.toString()).append(File.separator).append(sbFileName).toString();
                    psFile = new PrintStream(new FileOutputStream(sFilePathComplet));

                    psFile.print(sFileDataUSED);

                    psFile.close();

                    String sFileDataCREATE=sbFileData.toString().replaceAll("@#FLOW#@","Create");
                    sbFileName=new StringBuffer("BAMBOO_CREATE_SSCC_").append(dsPalletInfo.getValue(0,"plantcode","")).append("_").append(fmt.format(dt)).append(".csv");
                    Logger.logInfo("ExportPalletGuardian",new StringBuffer("******CUSTOM INFO : sbFileName ").append(sbFileName).toString());
                    sFilePathComplet = new StringBuffer(sFilePath.toString()).append(File.separator).append(sbFileName).toString();
                    psFile = new PrintStream(new FileOutputStream(sFilePathComplet));

                    psFile.print(sFileDataCREATE);

                    psFile.close();

                }


            }




           Logger.logInfo("ExportPalletGuardian","----------------- ACTION ExportPalletGuardian END ----------------");

        }
        catch (java.io.FileNotFoundException fnfe){
            Logger.logError("ExportPalletGuardian","Export directory is not found.");
            throw new SapphireException("ExportPalletGuardian","Export directory is not found.");
        }catch (SapphireException sapph_e){
            Logger.logError("ExportPalletGuardian",sapph_e.getMessage());
            throw new SapphireException("ExportPalletGuardian",sapph_e.getMessage());
        }catch (Exception e) {
            Logger.logError("ExportPalletGuardian",e.getMessage());
            throw new SapphireException("ExportPalletGuardian",e.getMessage());
        }finally{
            if (psFile!=null){
                try{
                    psFile.close();
                }catch(Exception ioefinally){
                    Logger.logError("ExportPalletGuardian",(new StringBuilder("IOException - ").append(ioefinally.getMessage())).toString());
                    throw new SapphireException("ExportPalletGuardian",(new StringBuffer("IOException - ").append(ioefinally.getMessage())).toString());
                }
            }
        }

    }


    /**
     *	Méthode qui récupère le chemins pour le fichier à créer
     *
     */
    private String getDirectory(String sFileRef) throws SapphireException{
        Logger.logInfo("ExportPalletGuardian","----------------- ACTION ExportPalletGuardian method getDirectory START ----------------");

        String sFilePath="";
        StringBuffer sbSQL=new StringBuffer("SELECT value FROM u_variables ")
        .append("WHERE u_variablesid='").append(sFileRef).append("'");
        DataSet dsVarFile=query.getSqlDataSet(sbSQL.toString());
        Logger.logInfo("ExportPalletGuardian","******CUSTOM INFO : dsVarFile");
        dsVarFile.showData();

        if( dsVarFile.getRowCount() > 0 ){
            if(dsVarFile.getValue(0,"value","").equals("")){
                Logger.logError("ExportPalletGuardian",new StringBuffer("Variable \"").append(sFileRef).append("\" is empty.").toString());
                throw new SapphireException(new StringBuffer("Variable \"").append(sFileRef).append("\" is empty.").toString());
            }

            sFilePath = dsVarFile.getValue(0,"value","");

			File fDirectory = new File(sFilePath);
			if( !fDirectory.isDirectory() ){
				 Logger.logError("ExportPalletGuardian",new StringBuffer(sFilePath).append(" is not a directory!").toString());
				 throw new SapphireException("ExportPalletGuardian",new StringBuffer(sFilePath).append(" is not a directory!").toString());
        	}
        }
        else{
            Logger.logError("ExportPalletGuardian",(new StringBuffer("Variable \"").append(sFileRef).append("\" doesn't exist.")).toString());
            throw new SapphireException((new StringBuffer("Variable \"").append(sFileRef).append("\" doesn't exist.")).toString());

        }
        Logger.logInfo("ExportPalletGuardian","----------------- ACTION ExportPalletGuardian method getDirectory END ----------------");
        return sFilePath;
    }
}
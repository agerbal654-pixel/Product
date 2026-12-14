package sapphire.custom.danoneworld;

import java.io.File;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.channels.FileChannel;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;
import org.jdom.Document;
import org.jdom.Element;
import org.jdom.input.SAXBuilder;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class ImportRequestFile extends BaseAction{

	private ActionProcessor ap = null;
	private QueryProcessor qp = null;

	final int rowStartSampleId = 12;
	final short colStartSampleId = (short)7;
	final int rowStartAnalysis = 16;
	final short colAnalysisCode = (short)0;
	final short colVariant = (short)1;
	final short colParamlistVersionId = (short)2;
	final short colDataSet = (short)3;
	final short colParamId = (short)4;
	final short colParamType = (short)5;
	final short colReplicateId = (short)6;
	final short colStartResult = (short)7;
	private DecimalFormat df;

	public int processAction(String actionid, String actionversionid, HashMap properties){

		info("************ ACTION ImportRequestFile START **********************");

		df = new DecimalFormat("0000");
		try{
			//Open Connexion
			ap = getActionProcessor();
			qp = this.getQueryProcessor();

			String filepath = qp.getSqlDataSet("select value from u_variables where u_variablesid = 'ReceiveFromLab' ").getValue(0,"value","");
			if(filepath.equalsIgnoreCase("")){
				error("Filepath unobtainable.");
				return FAILURE;
			}
			File rep = new File(filepath);
			info("Path of the folder",filepath);

//			si le path designe un repertoire
			if(rep.exists()){
				File [] listFichier = rep.listFiles();
				info("number of files in the folder",new Integer(listFichier.length).toString());
				for(int i=0;i<listFichier.length;i++){

					File currentFile = listFichier[i];
					info(new StringBuilder("Importation du fichier numero ").append(i).append(" : ").append(String.valueOf(filepath)).append(currentFile.getName()).toString());
					if(currentFile.isDirectory()){
						info("Is a Folder ==> Continue");
						continue;
					}

					if(currentFile.getPath().endsWith(".xls")){
						getExcelDocument(currentFile.getPath());
						moveFile(new File(currentFile.getPath()));
					}
					else if(currentFile.getPath().endsWith(".xml")){
						getXMLDocument(currentFile.getPath());
						moveFile(new File(currentFile.getPath()));
					}
				}
			}
		}
		catch(Exception e){
			info(e.getMessage());
			e.printStackTrace();
			return FAILURE;
		}

		logger.info("---------- ACTION ImportRequestFile END ----------");

		return SUCCESS;
	}

	private int getExcelDocument(String filePath) {

		HSSFRow dataRowSample = null;
		HSSFCell dataCellSample = null;
		ActionBlock ab = new ActionBlock();

		HSSFSheet sheet = null;
		try {
			FileInputStream fis = new FileInputStream(filePath);
			POIFSFileSystem fs = new POIFSFileSystem(fis);
			HSSFWorkbook wb = new HSSFWorkbook(fs);
			sheet = wb.getSheetAt(0);
		}
		catch (Exception e) {
			error(new StringBuilder("Format of ").append(filePath).append(" is invalid.").toString());
			return FAILURE;
		}

		if(sheet==null){
			error("Excel sheet at position 0 can't be retrieved.");
			return FAILURE;
		}

		try {

			DataSet dsResultats = new DataSet();
			dsResultats.addColumn("sdcid",DataSet.STRING);
			dsResultats.addColumn("keyid1",DataSet.STRING);
			dsResultats.addColumn("paramlistid",DataSet.STRING);
			dsResultats.addColumn("paramlistversionid",DataSet.STRING);
			dsResultats.addColumn("variantid",DataSet.STRING);
			dsResultats.addColumn("dataset",DataSet.STRING);
			dsResultats.addColumn("paramid",DataSet.STRING);
			dsResultats.addColumn("paramtype",DataSet.STRING);
			dsResultats.addColumn("replicateid",DataSet.STRING);
			dsResultats.addColumn("enteredtext",DataSet.STRING);

			int nbrOfPrel = getNbrOfSampleIfFile(sheet);
			int i = rowStartAnalysis;
			int lastRowNum = sheet.getLastRowNum();
			info("Dernière ligne du fichier",lastRowNum);
			int nbr = 0;
			while (true) {
				info("Ligne en cours de traitement",i);

				if (i <= lastRowNum) {
					dataRowSample = sheet.getRow(i);
					if (dataRowSample != null) {
						dataCellSample = dataRowSample.getCell( (short) 0);
						if(dataCellSample==null){
							error(new StringBuilder("Cell 0 on row ").append(i+1).append(" doesn't have a value. Operation cancelled.").toString());
							break;
						}
					}
					else{
						error(new StringBuilder("Row ").append(i+1).append(" doesn't have a value. Operation cancelled.").toString());
						break;
					}
				}
				else {
					info("Break sur limite nb rows");
					break;
				}

				// get paramlistid
				String paramlistid = "";
				dataCellSample = dataRowSample.getCell(colAnalysisCode);
				paramlistid = getValue(dataCellSample);

				// get variantid
				String variantid = "";
				dataCellSample = dataRowSample.getCell(colVariant);
				variantid = getValue(dataCellSample);

				// get paramlistversionid
				String paramlistversionid = "";
				dataCellSample = dataRowSample.getCell(colParamlistVersionId);
				paramlistversionid = getValue(dataCellSample);

				// get dataset
				String dataset = "";
				dataCellSample = dataRowSample.getCell(colDataSet);
				dataset = getValue(dataCellSample);

				// get paramid
				String paramid = "";
				dataCellSample = dataRowSample.getCell(colParamId);
				paramid = getValue(dataCellSample);

				//get paramtype
				String paramtype = "";
				dataCellSample = dataRowSample.getCell(colParamType);
				paramtype = getValue(dataCellSample);

				//get replicateid
				String replicateid = "";
				dataCellSample = dataRowSample.getCell(colReplicateId);
				replicateid = getValue(dataCellSample);

				info(new StringBuilder("ROW number ").append(i).append(". Values = ").append(paramlistid).append(";").append(
						variantid).append(";").append(paramlistversionid).append(";").append(dataset).append(
								";").append(paramid).append(";").append(paramtype).append(";").append(replicateid).append(";").toString());

				HashMap<String, String> result = getExcelResult(i, nbrOfPrel, sheet);
				info("Retour methode getExcelResult()",result.toString());

				Set se = result.keySet();
				for(Iterator itKey = se.iterator();itKey.hasNext();){
					String sampleId = (String)itKey.next();

					dsResultats.addRow(nbr);
					dsResultats.setValue(nbr,"sdcid","Sample");
					dsResultats.setValue(nbr,"keyid1",sampleId);
					dsResultats.setValue(nbr,"paramlistid",paramlistid);
					dsResultats.setValue(nbr,"variantid",variantid);
					dsResultats.setValue(nbr,"paramlistversionid",paramlistversionid);
					dsResultats.setValue(nbr,"dataset",dataset);
					dsResultats.setValue(nbr,"paramid",paramid);
					dsResultats.setValue(nbr,"paramtype",paramtype);
					dsResultats.setValue(nbr,"replicateid",replicateid);
					dsResultats.setValue(nbr,"enteredtext",result.get(sampleId));
					nbr++;
				}
				i++;
			}

			try{
				System.out.println(new StringBuilder(dsResultats.getRowCount()).append(" résultats a mettre à jour").toString());
				HashMap<String,String> hm = new HashMap<String,String>();
				hm.put("sdcid","Sample");
				hm.put("keyid1",dsResultats.getColumnValues("keyid1",";"));
				hm.put("paramlistid",dsResultats.getColumnValues("paramlistid",";"));
				hm.put("paramlistversionid",dsResultats.getColumnValues("paramlistversionid",";"));
				hm.put("variantid",dsResultats.getColumnValues("variantid",";"));
				hm.put("dataset",dsResultats.getColumnValues("dataset",";"));
				hm.put("paramid",dsResultats.getColumnValues("paramid",";"));
				hm.put("paramtype",dsResultats.getColumnValues("paramtype",";"));
				hm.put("replicateid",dsResultats.getColumnValues("replicateid",";"));
				hm.put("enteredtext",dsResultats.getColumnValues("enteredtext",";"));

				info("HashMap final",hm.toString());
				ab.setAction("enterdataitem1","EnterDataItem","1");
				ab.setActionProperties("enterdataitem1",hm);
				ap.processActionBlock(ab);

				finalize(dsResultats);
			}
			catch(ActionException ae){
				error(ae.getMessage());
				ae.printStackTrace(System.out);
				//setError("EnterDataItem", TYPE_FAILURE, ae.getMessage());
				return FAILURE;
			}
		}
		catch (Exception e) {
			e.printStackTrace(System.out);
			info("Error occur",e.getMessage());
			//setError("errmsg", TYPE_FAILURE, "<p align=\"center\"><b>Unable to accept the workorder. Please contact your application administrator.</b></p>");
			return FAILURE;
		}
		return SUCCESS;
	}

	private int getXMLDocument(String fileName) {

		ActionBlock ab = new ActionBlock();

		try {
			logger.info("----- Fonction XmlFormat Debut ------");
			// Chargement du document
			Document document;
			SAXBuilder sxb = new SAXBuilder();
			File f = new File(fileName);
			document = sxb.build(f);

			logger.info("------ Debut du traitement du fichier ------");

			//Récupération de la racine
			Element root = document.getRootElement();

			DataSet dsResultats = new DataSet();
			dsResultats.addColumn("sdcid",DataSet.STRING);
			dsResultats.addColumn("keyid1",DataSet.STRING);
			dsResultats.addColumn("paramlistid",DataSet.STRING);
			dsResultats.addColumn("paramlistversionid",DataSet.STRING);
			dsResultats.addColumn("variantid",DataSet.STRING);
			dsResultats.addColumn("dataset",DataSet.STRING);
			dsResultats.addColumn("paramid",DataSet.STRING);
			dsResultats.addColumn("paramtype",DataSet.STRING);
			dsResultats.addColumn("replicateid",DataSet.STRING);
			dsResultats.addColumn("enteredtext",DataSet.STRING);

			//Parcours des échantillons
			StringBuilder sampleids = new StringBuilder("'");

			//On récupére la liste des échantillons
			List listSamples = root.getChildren("SAMPLE",root.getNamespace());

			Iterator sample_it = listSamples.iterator();
			int NbRS = 0;
			while( sample_it.hasNext() ) {

				Element sample = (Element) sample_it.next();

				Element sampleInfo = null;

				//Récupération des informations de l'échantillon
				sampleInfo = sample.getChild("SAMPLE_ID",root.getNamespace());
				String sampleid = sampleInfo.getText().trim();

				//liste des samples dans le XML
				sampleids.append(sampleid).append("','");

				//On récupére les analyses liées à l'échantillon
				List listResults = sample.getChildren("SAMPLE_RESULT",root.getNamespace());

				Iterator resultat_it = listResults.iterator();

				while( resultat_it.hasNext() ) {

					//Ajout d'une ligne correspondant au resultat
					Element result = (Element) resultat_it.next();
					Element resultInfo = null;

					//On insère un résultat provisoire
					dsResultats.addRow(NbRS);
					dsResultats.setValue(NbRS,"sdcid","Sample");
					info("SampleId",sampleid);

					dsResultats.setValue(NbRS,"keyid1",sampleid);

					resultInfo = result.getChild("ANALYSIS_CODE",root.getNamespace());
					dsResultats.setValue(NbRS,"paramlistid",resultInfo.getText().trim());

					resultInfo = result.getChild("ANALYSIS_VERSION",root.getNamespace());
					dsResultats.setValue(NbRS,"paramlistversionid",resultInfo.getText().trim());

					resultInfo = result.getChild("ANALYSIS_METHOD",root.getNamespace());
					dsResultats.setValue(NbRS,"variantid",resultInfo.getText().trim());

					resultInfo = result.getChild("ANALYSIS_INSTANCE",root.getNamespace());
					dsResultats.setValue(NbRS,"dataset",resultInfo.getText().trim());

					resultInfo = result.getChild("ANALYSIS_PARAMETER",root.getNamespace());
					dsResultats.setValue(NbRS,"paramid",resultInfo.getText().trim());

					resultInfo = result.getChild("ANALYSIS_REPLICATE",root.getNamespace());
					dsResultats.setValue(NbRS,"replicateid",resultInfo.getText().trim());

					resultInfo = result.getChild("ANALYSIS_PARAMTYPE",root.getNamespace());
					dsResultats.setValue(NbRS,"paramtype",resultInfo.getText().trim());

					resultInfo = result.getChild("ANALYSIS_RESULT",root.getNamespace());
					dsResultats.setValue(NbRS,"enteredtext",resultInfo.getText().trim());

					NbRS++;
				}
			}
			logger.info("----- DataSet des résultats trouvés dans le XML -----");
			dsResultats.showData();

			if ( dsResultats.getRowCount() == 0 ) {
				logger.info("CUSTOM_ERR : No Result found" );
				return SUCCESS;
			}

			//Mise à jour des versions et variantes dans le DataSet dsResultats

			info("DataXML : ");
			dsResultats.showData();

			logger.info("----- DataSet pour mise à jour des résultats -----");
			dsResultats.showData();

			// on créé les actions ssi il y a des resultats à inserer
			try{
				if (dsResultats.getRowCount() > 0) {
					HashMap<String,String> hm = new HashMap<String,String>();
					hm.put("sdcid","Sample");
					hm.put("keyid1",dsResultats.getColumnValues("keyid1",";"));
					hm.put("paramlistid",dsResultats.getColumnValues("paramlistid",";"));
					hm.put("paramlistversionid",dsResultats.getColumnValues("paramlistversionid",";"));
					hm.put("variantid",dsResultats.getColumnValues("variantid",";"));
					hm.put("dataset",dsResultats.getColumnValues("dataset",";"));
					hm.put("paramid",dsResultats.getColumnValues("paramid",";"));
					hm.put("paramtype",dsResultats.getColumnValues("paramtype",";"));
					hm.put("replicateid",dsResultats.getColumnValues("replicateid",";"));

					// update "enteredtext"
					hm.put("enteredtext",dsResultats.getColumnValues("enteredtext",";"));

					ab.setAction("enterdataitem2","EnterDataItem","1");
					ab.setActionProperties("enterdataitem2",hm);
					ap.processActionBlock(ab);

					finalize(dsResultats);
				}
			}
			catch(ActionException ae){
				error(ae.getMessage());
				ae.printStackTrace(System.out);
				setError("EnterDataItem", TYPE_FAILURE, ae.getMessage());
				return FAILURE;
			}
			return SUCCESS;
		}
		catch(Exception e) {
			e.printStackTrace(System.out);
			logger.error(e.getMessage());
			setError("Exception", TYPE_FAILURE, "<p align=\"center\"><b>Unable to accept the workorder. Please contact your application administrator.</b></p>");
			return FAILURE;
		}
	}

	@SuppressWarnings("unchecked")
	private void finalize(DataSet dsResultats) throws ActionException{

		//Works but doesn't release the entire dataset => futhermore, pb if a result is entered later.
		/*dsResultats.sort("keyid1 A, paramlistid A, paramlistversionid A, variantid A, dataset A");
		ArrayList alGroupedByAnalysisPK = dsResultats.getGroupedDataSets("keyid1,paramlistid,paramlistversionid,variantid,dataset");
		Iterator it = alGroupedByAnalysisPK.iterator();

		while(it.hasNext()){
			DataSet dsAnalysis = (DataSet)it.next();
			boolean ownANullResult = false;
			for(int i=0;i<dsAnalysis.getRowCount();i++){
				if(dsAnalysis.isNull(i, "enteredtext")){
					ownANullResult = true;
				}
			}
			if(ownANullResult==false){

				ActionBlock ab0 = new ActionBlock();
				String an0 = "ReleaseDataSet";
				ab0.setAction(an0,"ReleaseDataSet","1");
				ab0.setActionProperty(an0,"sdcid","Sample");
				ab0.setActionProperty(an0,"keyid1",dsAnalysis.getValue(0, "keyid1", ""));
				ab0.setActionProperty(an0,"paramlistid",dsAnalysis.getValue(0, "paramlistid",""));
				ab0.setActionProperty(an0,"paramlistversionid",dsAnalysis.getValue(0, "paramlistversionid",""));
				ab0.setActionProperty(an0,"variantid",dsAnalysis.getValue(0, "variantid",""));
				ab0.setActionProperty(an0,"dataset",dsAnalysis.getValue(0, "dataset",""));
				ap.processActionBlock(ab0);

			}
		}*/

		for(int i=0;i<dsResultats.getRowCount();i++){
			if(dsResultats.isNull(i, "enteredtext")){
				dsResultats.deleteRow(i);
			}
		}

		ActionBlock ab0 = new ActionBlock();
		String an0 = "ReleaseDataItem";
		ab0.setAction(an0,"ReleaseDataItem","1");
		ab0.setActionProperty(an0,"sdcid","Sample");
		ab0.setActionProperty(an0,"keyid1",dsResultats.getColumnValues("keyid1", ";"));
		ab0.setActionProperty(an0,"paramlistid",dsResultats.getColumnValues("paramlistid",";"));
		ab0.setActionProperty(an0,"paramlistversionid",dsResultats.getColumnValues("paramlistversionid",";"));
		ab0.setActionProperty(an0,"variantid",dsResultats.getColumnValues("variantid",";"));
		ab0.setActionProperty(an0,"dataset",dsResultats.getColumnValues("dataset",";"));
		ab0.setActionProperty(an0,"paramid",dsResultats.getColumnValues("paramid",";"));
		ab0.setActionProperty(an0,"paramtype",dsResultats.getColumnValues("paramtype",";"));
		ab0.setActionProperty(an0,"replicateid",dsResultats.getColumnValues("replicateid",";"));
		ap.processActionBlock(ab0);

		ActionBlock ab1 = new ActionBlock();
		String an1 = "UpdateDatasetStatus";
		ab1.setAction(an1,"UpdateDatasetStatus","1");
		ab1.setActionProperty(an1,"sdcid","Sample");
		ab1.setActionProperty(an1,"keyid1", dsResultats.getColumnValues("keyid1", ";"));
		ap.processActionBlock(ab1);

		ActionBlock ab2 = new ActionBlock();
		String an2 = "SyncSDIDataSetStatus";
		ab2.setAction(an2,"SyncSDIDataSetStatus","1");
		ab2.setActionProperty(an2,"sdcid","Sample");
		ab2.setActionProperty(an2,"keyid1", dsResultats.getColumnValues("keyid1", ";"));
		ap.processActionBlock(ab2);
	}

	private String getValue(HSSFCell dataCell){

		String ret = "";
		if(dataCell != null){
			if(dataCell.getCellType() == HSSFCell.CELL_TYPE_STRING){
				ret = dataCell.getStringCellValue();
			}
			else if (dataCell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
				ret = String.valueOf(dataCell.getNumericCellValue());
			}
		}
		/*try{
			Number d = df.parse(ret);
			ret = ""+d;
		}
		catch(ParseException pe){

		}*/
		return ret;
	}

	/**
	 * Get the results (if there is any) of all sample present in the given sheet, for the given analysis
	 * @author rmignot
	 *
	 * @param rowNumber the row to be analysed
	 * @param nbrOfSample the total number of sample present in the sheet
	 * @param sheet the sheet where results are present
	 * @return An HashMap with key = Id of Samples, value = analysis_result
	 */
	private HashMap<String, String> getExcelResult(int rowNumber, int nbrOfSample, HSSFSheet sheet){
		HashMap<String, String> hmResult = new HashMap<String, String>();

		HSSFRow dataRowSample = sheet.getRow(rowNumber);
		for(short i=0;i<nbrOfSample;i++){
			HSSFCell cellSample = dataRowSample.getCell((short)(i+colStartResult));
			String enteredText = "";
			if(cellSample.getCellType() == HSSFCell.CELL_TYPE_STRING){
				enteredText = cellSample.getStringCellValue();
			}
			else if (cellSample.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
				enteredText = String.valueOf(cellSample.getNumericCellValue());
			}
			if(!enteredText.equals("")){
				hmResult.put(sheet.getRow(rowStartSampleId).getCell((short)(i+colStartSampleId)).getStringCellValue(), enteredText);
			}
		}
		return hmResult;
	}

	private int getNbrOfSampleIfFile(HSSFSheet sheet){

		int nbrOfSample = 0;
		try{
			HSSFRow dataRowSample = sheet.getRow(rowStartSampleId);
			HSSFCell cellSample = dataRowSample.getCell((short)(colStartSampleId));
			while(cellSample!=null && !cellSample.getStringCellValue().equals("")){
				info("Sample detected",cellSample.getStringCellValue());
				nbrOfSample++;
				cellSample = dataRowSample.getCell((short)(colStartSampleId+nbrOfSample));
			}
		}
		catch(Exception e){
			error(e.getMessage());
		}
		info("Number of sample in the file",nbrOfSample);

		return nbrOfSample;
	}

	private void info(String message){
		logger.info(new StringBuilder("***** CUST_INFO : ").append(message).toString());
	}

	private void info(String title, String message){
		logger.info(new StringBuilder("***** CUST_INFO : ").append(title).append(" = ").append(message).toString());
	}

	private void info(String title, int message){
		logger.info(new StringBuilder("***** CUST_INFO : ").append(title).append(" = ").append(message).toString());
	}

	private void error(String message){
		logger.error(new StringBuilder("***** CUST_ERROR : ").append(message).toString());
	}

	//Move the file if correctly imported
	public int moveFile(File file){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HHmmss");
		String destPath = qp.getSqlDataSet("select value from u_variables where u_variablesid = 'ArchiveOfReceiveFile' ").getValue(0, "value", "");
		if(destPath.equals("")){
			error("Problem during recuperation of Archive Path");
			return FAILURE;
		}
		info("Destination Path",destPath);
		String fs = File.separator;
		String pathDestFile = new StringBuilder(destPath).append(fs).append(connectionInfo.getSysuserId()).append(sdf.format(new Date())).append("_").append(file.getName()).toString();
		String pathSourceFile = file.getPath();
		int stateCopy = copier(pathSourceFile,pathDestFile);
		if(stateCopy==SUCCESS){
			info("Copie du fichier correctement effectué vers",pathDestFile);
			return delete(pathSourceFile);
		}
		else return FAILURE;
	}


	/**
	 * @Description Copie le fichier source vers la destination indiquée (dossier d'archivage)
	 * @param sourceFileName
	 * @param destinationFileName
	 * @return SUCCESS or FAIULURE
	 */
	private int copier(String sourceFileName, String destinationFileName){

		FileChannel in = null; // canal d'entrée
		FileChannel out = null; // canal de sortie

		try {
			// Init
			in = new FileInputStream(sourceFileName).getChannel();
			out = new FileOutputStream(destinationFileName).getChannel();

			// Copie depuis le in vers le out
			in.transferTo(0, in.size(), out);
		}
		catch (Exception e) {
			e.printStackTrace(); // n'importe quelle exception
			error(new StringBuilder("Error ").append(e.getMessage()).toString());
			return FAILURE;
		}
		finally { // finalement on ferme
			if(in != null) {
				try {
					in.close();
				}
				catch (IOException e) {
					error(new StringBuilder("Error ").append(e.getMessage()).toString());
					return FAILURE;
				}
			}
			if(out != null) {
				try {
					out.close();
				}
				catch (IOException e) {
					error(new StringBuilder("Error ").append(e.getMessage()).toString());
					return FAILURE;
				}
			}
		}
		return SUCCESS;
	}

	/**
	 * @Description Efface le fichier source. (Après la copie)
	 * @param fileName
	 * @return
	 */
	private int delete(String fileName){
		File source = new File(fileName);
		int deleteOk = source.delete() == true ? SUCCESS : FAILURE;
		if(deleteOk==SUCCESS){
			info("Suppression du fichier original réussie.");
		}
		else{
			error("Echec lors de la suppression du fichier original.");
		}
		return deleteOk;
	}

}

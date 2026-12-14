package sapphire.custom.danoneworld;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.poifs.filesystem.POIFSFileSystem;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * Projet Danone SAB
 *
 * <B>Description:</B> To create request and associated samples in Bamboo from files xls
 *
 *
 * Page: RequestCreateList
 *
 * @author Marc COUTURE
 * <BR>SPLIMS LabVantage
 * @version ImportRequest.java
 * <BR> Creation: 05/30/2011
 */

public class ImportRequest extends BaseAction{
	private QueryProcessor qp = null;
	private ActionProcessor ap = null;
	private String filePath;
	private File file;
	private FileInputStream fis;

	//Inits information positions in the file
	final short rowRecipientSite = 4;
	final short colRequest = 1;
	final short rowRecipientCBU = 3;
	final short rowRecipientContact = 5;
	final short rowRequesterCBU = 6;
	final short rowRequesterSite = 7;
	final short rowRequesterContact = 8;
	final short rowBillingUser = 9;
	final short rowRequestDescription = 10;
	final short rowNotes = 11;
	final short rowRequesterDueDate = 12;
	final short rowRecipientDueDate = 13;
	final short rowCategory = 14;
	final short rowPriority = 15;
	final short rowCarrier = 16;
	final short rowNumberOfExpectedSamples = 17;
	final short rowStartSample = 20;
	final short colStartSample = 2;
	final short rowSamplePriority = 21;
	final short rowSampleRRF = 22;
	final short rowSampleQuantity = 23;
	final short rowSampleControlPoint = 24;
	final short rowSampleCollector = 25;
	final short rowSampleOriginType = 26;
	final short rowSampleOrigin = 27;
	final short rowSampleCollectionDt = 28;
	final short rowSamplingDate = 29;
	final short rowSamplingTime = 30;
	final short rowSamplingPackaging = 31;
	final short rowSamplingNotes = 32;
	final short rowProductCode = 33; //G-10930
	final short rowSampleProductInformation = 34;
	final short rowSampleBestBeforeDt = 35;
	final short rowSampleProductionDt = 36;
	final short rowSampleCountry = 37;
	final short rowSampleSizeUnits = 38;
	final short rowAnalysisGroup = 40;
	final short colStartAnalysisGroup = 0;
	final short colReplicate = 1;


	public void processAction(PropertyList properties) throws SapphireException{
		Logger.logInfo("-----------------START ACTION : ImportRequest-------------------");

		try{
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();

			filePath = properties.getProperty("uploadedfiles");

			file = new File(filePath);
			Logger.logInfo("Path of the folder : " + filePath);

			Logger.logInfo(new StringBuilder("Importation du fichier : ").append(String.valueOf(filePath)).toString());

			if(file.getPath().endsWith(".xls")){
				if(getExcelDocument(file.getPath()) == false){
					if(fis != null)
						fis.close();
				}
				deleteFile(file);
			}
			else{
				setError("Import Request",TYPE_FAILURE,"Wrong format file");
				deleteFile(file);
			}
		}
		catch (SapphireException sapph_e){
			if(fis != null){
				try {
					fis.close();
				} catch (IOException e) {
					e.printStackTrace();
				}
				deleteFile(file);
			}
            Logger.logError("ImportRequest",(new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("SapphireException - ").append(sapph_e.getMessage())).toString());
        }catch (Exception e) {
        	if(fis != null){
				try {
					fis.close();
				} catch (IOException e2) {
					e2.printStackTrace();
				}
				deleteFile(file);
			}
            Logger.logError("ImportRequest",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
            throw new SapphireException((new StringBuffer("Exception - ").append(e.getMessage())).toString());
        }
		Logger.logInfo("-----------------END ACTION : ImportRequest-------------------");
	}

	private boolean getExcelDocument(String filePath) throws Exception{
		HSSFRow dataRowRequest = null;
		HSSFCell dataCellRequest = null;
		HSSFSheet sheet = null;
		boolean result = false;

		//To open the file
		try {
			fis = new FileInputStream(filePath);
			POIFSFileSystem fs = new POIFSFileSystem(fis);
			HSSFWorkbook wb = new HSSFWorkbook(fs);
			sheet = wb.getSheetAt(0);

		}
		catch (Exception e) {
			Logger.logError(new StringBuilder("Format of ").append(filePath).append(" is invalid.").toString());
			return result;
		}

		if(sheet==null){
			Logger.logError("Excel sheet at position 0 can't be retrieved.");
			return result;
		}

		/*DataSet dsResultatRequest = new DataSet();
		dsResultatRequest.addColumn("u_recipient_site",DataSet.STRING);
		dsResultatRequest.addColumn("u_recipient_cbu",DataSet.STRING);
		dsResultatRequest.addColumn("u_recipient_contact",DataSet.STRING);
		dsResultatRequest.addColumn("u_requester_cbu",DataSet.STRING);
		dsResultatRequest.addColumn("u_requester_site",DataSet.STRING);
		dsResultatRequest.addColumn("u_requester_contact",DataSet.STRING);
		dsResultatRequest.addColumn("u_billing_user",DataSet.STRING);
		dsResultatRequest.addColumn("requestdesc",DataSet.STRING);
		dsResultatRequest.addColumn("notes",DataSet.STRING);
		dsResultatRequest.addColumn("duedt",DataSet.DATE);
		dsResultatRequest.addColumn("u_expectedduedate",DataSet.DATE);
		dsResultatRequest.addColumn("u_category",DataSet.STRING);
		dsResultatRequest.addColumn("priority",DataSet.STRING);
		dsResultatRequest.addColumn("u_carrier",DataSet.STRING);
		dsResultatRequest.addColumn("u_nb_expected_samples",DataSet.STRING);*/

		//DataSet which will contains all information about several samples from the file
		DataSet dsResultatSamples = new DataSet();
		dsResultatSamples.addColumn("sampledesc",DataSet.STRING);
		dsResultatSamples.addColumn("priority",DataSet.STRING);
		dsResultatSamples.addColumn("reviewrequiredflag",DataSet.STRING);
		dsResultatSamples.addColumn("u_samplequantity",DataSet.STRING);
		dsResultatSamples.addColumn("samplepointid",DataSet.STRING);
		dsResultatSamples.addColumn("u_samplecollecter",DataSet.STRING);
		dsResultatSamples.addColumn("u_source",DataSet.STRING);
		dsResultatSamples.addColumn("u_origine",DataSet.STRING);
		dsResultatSamples.addColumn("collectiondt",DataSet.STRING);
		dsResultatSamples.addColumn("u_sampling_dt",DataSet.STRING);
		dsResultatSamples.addColumn("u_samplingtime",DataSet.STRING);
		dsResultatSamples.addColumn("u_sampling_pack",DataSet.STRING);
		dsResultatSamples.addColumn("u_sampling_notes",DataSet.STRING);
		dsResultatSamples.addColumn("s_productid",DataSet.STRING);//G-10930
		dsResultatSamples.addColumn("u_product_info",DataSet.STRING);
		dsResultatSamples.addColumn("u_product_expireddt",DataSet.STRING);
		dsResultatSamples.addColumn("u_production_dt",DataSet.STRING);
		dsResultatSamples.addColumn("u_country",DataSet.STRING);
		dsResultatSamples.addColumn("u_size_units",DataSet.STRING);
		dsResultatSamples.addColumn("samplePosition",DataSet.NUMBER);

		//DataSet which will contains all information about several analysis group from the file
		DataSet dsWorkitem = new DataSet();
		dsWorkitem.addColumn("position",DataSet.STRING);
		dsWorkitem.addColumn("workitemid",DataSet.STRING);
		dsWorkitem.addColumn("replicate",DataSet.NUMBER);

		// START --- GET REQUEST INFO --- START
		String u_recipient_cbu = "";
		dataRowRequest = sheet.getRow(rowRecipientCBU);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_recipient_cbu = getValue(dataCellRequest);
		if(u_recipient_cbu.equals("")){
			setError("Import Request", TYPE_FAILURE, "The Recipient CBU field from the file must be filled out</br>" +
					"The data was not imported");
			return result;
		}
		DataSet dsRequest = qp.getSqlDataSet(new StringBuilder(
				"SELECT COUNT(*) as nb " +
				"FROM department " +
				"WHERE departmentid = '")
				.append(u_recipient_cbu)
				.append("'").toString());
		dsRequest.showData();
		if(dsRequest.getInt(0, "nb") == 0){
			setError("Import Request", TYPE_FAILURE, "The Recipient CBU field from the file doesn't correspond to an existing ID from the application</br>" +
					"The data was not imported");
			return result;
		}

		String u_recipient_site = "";
		dataRowRequest = sheet.getRow(rowRecipientSite);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_recipient_site = getValue(dataCellRequest);
		if(u_recipient_site.equals("")){
			setError("Import Request", TYPE_FAILURE, "The Recipient Site field from the file must be filled out</br>" +
					"The data was not imported");
			return result;
		}
		dsRequest = qp.getSqlDataSet(new StringBuilder(
				"SELECT COUNT(*) as nb " +
				"FROM department " +
				"WHERE departmentid = '")
				.append(u_recipient_site)
				.append("'").toString());
		dsRequest.showData();
		if(dsRequest.getInt(0, "nb") == 0){
			setError("Import Request", TYPE_FAILURE, "The Recipient Site field from the file doesn't correspond to an existing ID from the application</br>" +
					"The data was not imported");
			return result;
		}

		String u_recipient_contact = "";
		dataRowRequest = sheet.getRow(rowRecipientContact);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_recipient_contact = getValue(dataCellRequest);

		String u_requester_cbu = "";
		dataRowRequest = sheet.getRow(rowRequesterCBU);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_requester_cbu = getValue(dataCellRequest);
		if(u_requester_cbu.equals("")){
			setError("Import Request", TYPE_FAILURE, "The Requester CBU field from the file must be filled out</br>" +
					"The data was not imported");
			return result;
		}
		dsRequest = qp.getSqlDataSet(new StringBuilder(
				"SELECT COUNT(*) as nb " +
				"FROM department " +
				"WHERE departmentid = '")
				.append(u_requester_cbu)
				.append("'").toString());
		dsRequest.showData();
		if(dsRequest.getInt(0, "nb") == 0){
			setError("Import Request", TYPE_FAILURE, "The Requester CBU field from the file doesn't correspond to an existing ID from the application</br>" +
					"The data was not imported");
			return result;
		}

		String u_requester_site = "";
		dataRowRequest = sheet.getRow(rowRequesterSite);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_requester_site = getValue(dataCellRequest);
		if(u_requester_site.equals("")){
			setError("Import Request", TYPE_FAILURE, "The Requester Site field from the file must be filled out</br>" +
					"The data was not imported");
			return result;
		}
		dsRequest = qp.getSqlDataSet(new StringBuilder(
				"SELECT COUNT(*) as nb " +
				"FROM department " +
				"WHERE departmentid = '")
				.append(u_requester_site)
				.append("'").toString());
		dsRequest.showData();
		if(dsRequest.getInt(0, "nb") == 0){
			setError("Import Request", TYPE_FAILURE, "The Requester Site field from the file doesn't correspond to an existing ID from the application</br>" +
					"The data was not imported");
			return result;
		}

		String u_requester_contact = "";
		dataRowRequest = sheet.getRow(rowRequesterContact);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_requester_contact = getValue(dataCellRequest);
		if(u_requester_contact.equals("")){
			setError("Import Request", TYPE_FAILURE, "The Requester Contact field from the file must be filled out</br>" +
					"The data was not imported");
			return result;
		}
		dsRequest = qp.getSqlDataSet(new StringBuilder(
				"SELECT COUNT(*) as nb " +
				"FROM sysuser " +
				"WHERE sysuserid = '")
				.append(u_requester_contact)
				.append("'").toString());
		dsRequest.showData();
		if(dsRequest.getInt(0, "nb") == 0){
			setError("Import Request", TYPE_FAILURE, "The Requester Contact field from the file doesn't correspond to an existing ID from the application</br>" +
					"The data was not imported");
			return result;
		}

		String u_billing_user = "";
		dataRowRequest = sheet.getRow(rowBillingUser);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_billing_user = getValue(dataCellRequest);

		String requestdesc = "";
		dataRowRequest = sheet.getRow(rowRequestDescription);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		requestdesc = getValue(dataCellRequest);
		if(requestdesc.equals("")){
			setError("Import Request", TYPE_FAILURE, "The Request Description field from the file must be filled out</br>" +
					"The data was not imported");
			return result;
		}
		if(requestdesc.length() > 80){
			setError("Import Request", TYPE_FAILURE, "The Request Description field's lenght is more than 80 characters</br>" +
					"The data was not imported");
			return result;
		}

		String notes = "";
		dataRowRequest = sheet.getRow(rowNotes);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		notes = getValue(dataCellRequest);

		String duedt = "";
		dataRowRequest = sheet.getRow(rowRequesterDueDate);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		duedt = getValue(dataCellRequest);
		SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yy");
		Date d = new Date();
		if(!duedt.equals("")){
			try{
				d = sdf.parse(duedt );
				sdf.setLenient(false);
				String t = sdf.format(d);
				Logger.logInfo("duedt : " + t);
				if(t.compareTo(duedt) !=  0){
					setError("Import Request", TYPE_FAILURE,"The Requester Due Date field from the file doesn't correspond to this format MM/DD/YY</br>" +
					"The data was not imported");
					return result;
				}
				//duedt = sdf2.format(d);
				//Logger.logInfo("duedt2 = " + duedt);
				duedt = transformDate(d);

			}
			catch(Exception e){
				setError("Import Request", TYPE_FAILURE,"The Requester Due Date field from the file doesn't correspond to this format MM/DD/YY</br>" +
				"The data was not imported");
				return result;
			}
		}


		String u_expectedduedate = "";
		dataRowRequest = sheet.getRow(rowRecipientDueDate);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_expectedduedate = getValue(dataCellRequest);
		if(!u_expectedduedate.equals("")){
			try{
				d = sdf.parse(u_expectedduedate );
				sdf.setLenient(false);
				String t = sdf.format(d);
				if(t.compareTo(u_expectedduedate) !=  0){
					setError("Import Request", TYPE_FAILURE,"The Recipient Due Date field from the file doesn't correspond to this format MM/DD/YY</br>" +
					"The data was not imported");
					return result;
				}
				//u_expectedduedate = sdf2.format(d);
				u_expectedduedate = transformDate(d);
			}
			catch(Exception e){
				setError("Import Request", TYPE_FAILURE,"The Recipient Due Date field from the file doesn't correspond to this format MM/DD/YY</br>" +
				"The data was not imported");
				return result;
			}
		}

		String u_category = "";
		dataRowRequest = sheet.getRow(rowCategory);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_category = getValue(dataCellRequest);
		if(u_category.equals("")){
			setError("Import Request", TYPE_FAILURE, "The Category field from the file must be filled out</br>" +
					"The data was not imported");
			return result;
		}
		dsRequest = qp.getSqlDataSet(new StringBuilder(
				"SELECT COUNT(*) as nb " +
				"FROM refvalue " +
				"WHERE reftypeid = 'RequestCategory' " +
				"AND refvalueid = '")
				.append(u_category)
				.append("'").toString());
		dsRequest.showData();
		if(dsRequest.getInt(0, "nb") == 0){
			setError("Import Request", TYPE_FAILURE, "The Category field from the file doesn't correspond to an existing ID from the application</br>" +
					"The data was not imported");
			return result;
		}

		String priority = "";
		dataRowRequest = sheet.getRow(rowPriority);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		priority = getValue(dataCellRequest);
		if(priority.equals("")){
			setError("Import Request", TYPE_FAILURE, "The Priority field from the file must be filled out</br>" +
					"The data was not imported");
			return result;
		}
		dsRequest = qp.getSqlDataSet(new StringBuilder(
				"SELECT COUNT(*) as nb " +
				"FROM refvalue " +
				"WHERE reftypeid = 'Priority' " +
				"AND refdisplayvalue = '")
				.append(priority)
				.append("'").toString());
		dsRequest.showData();
		if(dsRequest.getInt(0, "nb") == 0){
			setError("Import Request", TYPE_FAILURE, "The Priority field from the file doesn't correspond to an existing ID from the application</br>" +
					"The data was not imported");
			return result;
		}

		String u_carrier = "";
		dataRowRequest = sheet.getRow(rowCarrier);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_carrier = getValue(dataCellRequest);

		String u_nb_expected_samples = "";
		dataRowRequest = sheet.getRow(rowNumberOfExpectedSamples);
		dataCellRequest = dataRowRequest.getCell(colRequest);
		u_nb_expected_samples = getValue(dataCellRequest);
		//END --- GET INFO REQUEST --- END

		int nbLines = 0;
		int nbSamples = 0;
		int nbLinesAnalysis = 0;
		//nbSamples = getNbrOfSampleIfFile(sheet); ADD24/06/2011
		short colSample = colStartSample;
		HashMap<Integer,String> hashMapSamplePosition = new HashMap<Integer,String>();
		boolean flagNbSample = false;

		//if(nbSamples != 0){
			//for(int i = colStartSample;i<(colStartSample + nbSamples);i++){
			do{
				//START --- GET INFO SAMPLE --- START
				for(int i = rowStartSample;i < rowSampleSizeUnits+1;i++){
					String testCell = "";
					dataRowRequest = sheet.getRow(i);
					dataCellRequest = dataRowRequest.getCell(colSample);
					testCell = getValue(dataCellRequest);
					if(!testCell.equals("")){
						break;
					}
					if(i==rowSampleSizeUnits && testCell.equals(""))
						flagNbSample = true;
				}

				if(!flagNbSample){
					String sampledesc = "";
					dataRowRequest = sheet.getRow(rowStartSample);
					dataCellRequest = dataRowRequest.getCell(colSample);
					sampledesc = getValue(dataCellRequest);
					if(sampledesc.equals("")){
						setError("Import Request", TYPE_FAILURE, new StringBuilder(
							"The Description field from the file must be filled out at line : ")
							.append(rowStartSample+1)
							.append(" and column : ")
							.append(colSample+1)
							.append("</br>The data was not imported").toString());
						return result;
					}
					if(sampledesc.length() > 80){
						setError("Import Request", TYPE_FAILURE, new StringBuilder(
							"The Description field's lenght is more than 80 characters at line : ")
							.append(rowStartSample+1)
							.append(" and column : ")
							.append(colSample+1)
							.append("</br>The data was not imported").toString());
						return result;
					}

					String samplePriority = "";
					dataRowRequest = sheet.getRow(rowSamplePriority);
					dataCellRequest = dataRowRequest.getCell(colSample);
					samplePriority = getValue(dataCellRequest);

					String reviewrequiredflag = "";
					dataRowRequest = sheet.getRow(rowSampleRRF);
					dataCellRequest = dataRowRequest.getCell(colSample);
					reviewrequiredflag = getValue(dataCellRequest);
					String flagRRF = "";
					if(!reviewrequiredflag.equals("") && !reviewrequiredflag.equalsIgnoreCase("N") && !reviewrequiredflag.equalsIgnoreCase("Y")){
						setError("Import Request", TYPE_FAILURE, new StringBuilder(
						"The Review Required Flag field at line : ")
						.append(rowStartSample+1)
						.append(" and column : ")
						.append(colSample+1)
						.append(" must be filled out with 'N' or 'Y'")
						.append("</br>The data was not imported").toString());
						return result;
					}
					if(reviewrequiredflag.equalsIgnoreCase("Y"))
						flagRRF = "Y";
					else
						flagRRF = "N";

					String u_samplequantity = "";
					dataRowRequest = sheet.getRow(rowSampleQuantity);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_samplequantity = getValue(dataCellRequest);

					String samplepointid = "";
					dataRowRequest = sheet.getRow(rowSampleControlPoint);
					dataCellRequest = dataRowRequest.getCell(colSample);
					samplepointid = getValue(dataCellRequest);
					dsRequest = qp.getSqlDataSet(new StringBuilder(
							"SELECT u_hydreflag " +
							"FROM department " +
							"WHERE departmentid = '")
							.append(u_requester_site)
							.append("'").toString());
					dsRequest.showData();
					//Check if the requester site is an Hydre site
					String checkHydre = dsRequest.getString(0, "u_hydreflag", "");
					if(checkHydre.equalsIgnoreCase("Y")){
						if(samplepointid.equals("")){
							setError("Import Request", TYPE_FAILURE, new StringBuilder(
								"The Control Point ID field from the file must be filled out at line : ")
								.append(rowSampleControlPoint+1)
								.append(" and column : ")
								.append(colSample+1)
								.append("</br>The data was not imported").toString());
							return result;
						}
						dsRequest = qp.getSqlDataSet(new StringBuilder(
							"SELECT count(*) as nb " +
							"FROM s_samplepoint " +
							"WHERE s_samplepointid = '")
							.append(samplepointid)
							.append("'").toString());
						dsRequest.showData();
						if(dsRequest.getInt(0, "nb") == 0){
							setError("Import Request", TYPE_FAILURE, new StringBuilder(
							"The Control Point ID field from the file at line : ")
							.append(rowSampleControlPoint+1)
							.append(" and column : ")
							.append(colSample+1)
							.append(" doesn't correspond to an existing ID from the application.")
							.append("</br>The data was not imported").toString());
							return result;
						}
					}

					String u_samplecollecter = "";
					dataRowRequest = sheet.getRow(rowSampleCollector);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_samplecollecter = getValue(dataCellRequest);

					String u_source = "";
					dataRowRequest = sheet.getRow(rowSampleOriginType);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_source = getValue(dataCellRequest);

					String u_origine = "";
					dataRowRequest = sheet.getRow(rowSampleOrigin);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_origine = getValue(dataCellRequest);

					String collectiondt = "";
					dataRowRequest = sheet.getRow(rowSampleCollectionDt);
					dataCellRequest = dataRowRequest.getCell(colSample);
					collectiondt = getValue(dataCellRequest);
					if(!collectiondt.equals("")){
						try{
							d = sdf.parse(collectiondt );
							sdf.setLenient(false);
							String t = sdf.format(d);
							if(t.compareTo(collectiondt) !=  0){
								setError("Import Request", TYPE_FAILURE, new StringBuilder(
								"The Collection Date field from the file doesn't correspond to this format MM/DD/YY at line : ")
								.append(rowSampleCollectionDt+1)
								.append(" and column : ")
								.append(colSample+1)
								.append("</br>The data was not imported").toString());
								return result;
							}
							//collectiondt = sdf2.format(d);
							collectiondt = transformDate(d);
						}
						catch(Exception e){
							setError("Import Request", TYPE_FAILURE, new StringBuilder(
							"The Collection Date field from the file doesn't correspond to this format MM/DD/YY at line : ")
							.append(rowSampleCollectionDt+1)
							.append(" and column : ")
							.append(colSample+1)
							.append("</br>The data was not imported").toString());
							return result;
						}
					}
					Logger.logInfo("-----------------ImportRequest: Sampling dt 0-------------------");
					String u_sampling_dt = "";
					dataRowRequest = sheet.getRow(rowSamplingDate);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_sampling_dt = getValue(dataCellRequest);
					if(u_sampling_dt.equals("")){
						setError("Import Request", TYPE_FAILURE, new StringBuilder(
							"The Sampling Date field from the file must be filled out at line : ")
							.append(rowSamplingDate+1)
							.append(" and column : ")
							.append(colSample+1)
							.append("</br>The data was not imported").toString());
						return result;
					}
					else{
						try{
							Logger.logInfo("-----------------ImportRequest: Sampling dt 1-------------------");
							d = sdf.parse(u_sampling_dt );
							Logger.logInfo("-----------------ImportRequest: Sampling dt 2-------------------");
							sdf.setLenient(false);
							Logger.logInfo("-----------------ImportRequest: Sampling dt 3-------------------");
							String t = sdf.format(d);
							Logger.logInfo("-----------------ImportRequest: Sampling dt 4-------------------");
							if(t.compareTo(u_sampling_dt) !=  0){
								setError("Import Request 1", TYPE_FAILURE, new StringBuilder(
								"The Sampling Date field from the file doesn't correspond to this format MM/DD/YY at line : ")
								.append(rowSamplingDate+1)
								.append(" and column : ")
								.append(colSample+1)
								.append("</br>The data was not imported").toString());
								return result;
							}
							Logger.logInfo("-----------------ImportRequest: Sampling dt 5-------------------");
							//u_sampling_dt = sdf2.format(d);
							u_sampling_dt = transformDate(d);
							Logger.logInfo("-----------------ImportRequest: Sampling dt 6-------------------");
						}
						catch(Exception e){
							setError("Import Request 2", TYPE_FAILURE, new StringBuilder(
							"The Sampling Date field from the file doesn't correspond to this format MM/DD/YY at line : ")
							.append(rowSamplingDate+1)
							.append(" and column : ")
							.append(colSample+1)
							.append("</br>The data was not imported").toString());
							return result;
						}
					}

					String u_samplingtime = "";
					dataRowRequest = sheet.getRow(rowSamplingTime);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_samplingtime = getValue(dataCellRequest);

					String u_sampling_pack = "";
					dataRowRequest = sheet.getRow(rowSamplingPackaging);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_sampling_pack = getValue(dataCellRequest);

					String u_sampling_notes = "";
					dataRowRequest = sheet.getRow(rowSamplingNotes);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_sampling_notes = getValue(dataCellRequest);

					//G-10930
					String productid = "";
					dataRowRequest = sheet.getRow(rowProductCode);
					dataCellRequest = dataRowRequest.getCell(colSample);
					productid = getValue(dataCellRequest);
					//////

					String u_product_info = "";
					dataRowRequest = sheet.getRow(rowSampleProductInformation);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_product_info = getValue(dataCellRequest);

					String u_product_expireddt = "";
					dataRowRequest = sheet.getRow(rowSampleBestBeforeDt);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_product_expireddt = getValue(dataCellRequest);
					if(!u_product_expireddt.equals("")){
						try{
							d = sdf.parse(u_product_expireddt );
							sdf.setLenient(false);
							String t = sdf.format(d);
							if(t.compareTo(u_product_expireddt) !=  0){
								setError("Import Request", TYPE_FAILURE, new StringBuilder(
								"The Best Before Date field from the file doesn't correspond to this format MM/DD/YY at line : ")
								.append(rowSampleBestBeforeDt+1)
								.append(" and column : ")
								.append(colSample+1)
								.append("</br>The data was not imported").toString());
								return result;
							}
							//u_product_expireddt = sdf2.format(d);
							u_product_expireddt = transformDate(d);
						}
						catch(Exception e){
							setError("Import Request", TYPE_FAILURE, new StringBuilder(
							"The Best Before Date field from the file doesn't correspond to this format MM/DD/YY at line : ")
							.append(rowSampleBestBeforeDt+1)
							.append(" and column : ")
							.append(colSample+1)
							.append("</br>The data was not imported").toString());
							return result;
						}
					}

					String u_production_dt = "";
					dataRowRequest = sheet.getRow(rowSampleProductionDt);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_production_dt = getValue(dataCellRequest);
					if(!u_production_dt.equals("")){
						try{
							d = sdf.parse(u_production_dt );
							sdf.setLenient(false);
							String t = sdf.format(d);
							if(t.compareTo(u_production_dt) !=  0){
								setError("Import Request", TYPE_FAILURE, new StringBuilder(
								"The Production Date field from the file doesn't correspond to this format MM/DD/YY at line : ")
								.append(rowSampleProductionDt+1)
								.append(" and column : ")
								.append(colSample+1)
								.append("</br>The data was not imported").toString());
								return result;
							}
							//u_production_dt = sdf2.format(d);
							u_production_dt = transformDate(d);
						}
						catch(Exception e){
							setError("Import Request", TYPE_FAILURE, new StringBuilder(
							"The Production Date field from the file doesn't correspond to this format MM/DD/YY at line : ")
							.append(rowSampleProductionDt+1)
							.append(" and column : ")
							.append(colSample+1)
							.append("</br>The data was not imported").toString());
							return result;
						}
					}

					String u_country = "";
					dataRowRequest = sheet.getRow(rowSampleCountry);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_country = getValue(dataCellRequest);

					String u_size_units = "";
					dataRowRequest = sheet.getRow(rowSampleSizeUnits);
					dataCellRequest = dataRowRequest.getCell(colSample);
					u_size_units = getValue(dataCellRequest);

					dsResultatSamples.addRow(nbLines);
					dsResultatSamples.setValue(nbLines, "sampledesc", sampledesc);
					dsResultatSamples.setValue(nbLines, "priority", samplePriority);
					dsResultatSamples.setValue(nbLines, "reviewrequiredflag", flagRRF);
					dsResultatSamples.setValue(nbLines, "u_samplequantity", u_samplequantity);
					dsResultatSamples.setValue(nbLines, "samplepointid", samplepointid);
					dsResultatSamples.setValue(nbLines, "u_samplecollecter", u_samplecollecter);
					dsResultatSamples.setValue(nbLines, "u_source", u_source);
					dsResultatSamples.setValue(nbLines, "u_origine", u_origine);
					dsResultatSamples.setValue(nbLines, "collectiondt", collectiondt);
					dsResultatSamples.setValue(nbLines, "u_sampling_dt", u_sampling_dt);
					dsResultatSamples.setValue(nbLines, "u_samplingtime", u_samplingtime);
					dsResultatSamples.setValue(nbLines, "u_sampling_pack", u_sampling_pack);
					dsResultatSamples.setValue(nbLines, "u_sampling_notes", u_sampling_notes);
					dsResultatSamples.setValue(nbLines, "s_productid", productid);//G-10930
					dsResultatSamples.setValue(nbLines, "u_product_info", u_product_info);
					dsResultatSamples.setValue(nbLines, "u_product_expireddt", u_product_expireddt);
					dsResultatSamples.setValue(nbLines, "u_production_dt", u_production_dt);
					dsResultatSamples.setValue(nbLines, "u_country", u_country);
					dsResultatSamples.setValue(nbLines, "u_size_units", u_size_units);
					dsResultatSamples.setNumber(nbLines, "samplePosition", colSample);
					nbLines++;
					colSample++;
					nbSamples++; // ADD24/06/2011
				}
				//END --- GET INFO SAMPLE -- END
			}while(flagNbSample == false);

			int lastRow = sheet.getLastRowNum();
			Logger.logInfo("lastrow = " + lastRow);
			int j = rowAnalysisGroup;
			String positionSamplesLinkedToAnalysis = "";
			//START --- GET INFO ANALYSIS GROUP -- START
			while(j <= lastRow){
				short colSample2 = colStartSample;
				positionSamplesLinkedToAnalysis = "";
				short flag = 0;

				Logger.logInfo("j = " + j);
				String workitemid = "";

				dataRowRequest = sheet.getRow(j);
				if (dataRowRequest != null) {
					dataCellRequest = dataRowRequest.getCell(colStartAnalysisGroup);
					if(dataCellRequest==null){
						break;
					}
				}
				else{
					break;
				}
				workitemid = getValue(dataCellRequest);
				Logger.logInfo("--------------------- workitemid = " + workitemid);
//				--------------------- Add Marc Couture 20/09/2011 ----------------//
				if(workitemid.equals(""))
					break;
				//--------------------- End Marc Couture 20/09/2011 ----------------//
				dsRequest = qp.getSqlDataSet(new StringBuilder(
						"SELECT COUNT(*) as nb " +
						"FROM workitem " +
						"WHERE workitemid = '")
						.append(workitemid)
						.append("'").toString());
				dsRequest.showData();
				if(dsRequest.getInt(0, "nb") == 0){
					setError("Import Request", TYPE_FAILURE, new StringBuilder("The Analysis Group ID field from the file doesn't correspond to an existing ID from the application at line ")
					.append(j+1).append("</br>The data was not imported").toString());
					return result;
				}

				String replicate = "";
				dataCellRequest = dataRowRequest.getCell(colReplicate);
				replicate = getValue(dataCellRequest);
				Logger.logInfo("--------------------- replicate = " + replicate);
				if(dataCellRequest.getCellType() != HSSFCell.CELL_TYPE_NUMERIC){
					setError("Import Request", TYPE_FAILURE, new StringBuilder("The Replicate field from the file must be a numeric at line ")
					.append(j+1).append("</br>The data was not imported").toString());
					return result;
				}

				for(int i = colStartSample;i<(colStartSample + nbSamples);i++){
					String check = "";
					dataCellRequest = dataRowRequest.getCell(colSample2);
					check = getValue(dataCellRequest);

					if(check.equalsIgnoreCase("X")){
						if(flag == 0){
							flag++;
							positionSamplesLinkedToAnalysis += colSample2;
						}
						else
							positionSamplesLinkedToAnalysis += ";" + colSample2;
					}

					colSample2++;
				}
				Logger.logInfo("positionSamplesLinkedToAnalysis = " + positionSamplesLinkedToAnalysis);
				Logger.logInfo("workitemid = " + workitemid);
				Logger.logInfo("replicate = " + replicate);
				if(!positionSamplesLinkedToAnalysis.equals("")){
					dsWorkitem.addRow(nbLinesAnalysis);
					dsWorkitem.setValue(nbLinesAnalysis,"position",positionSamplesLinkedToAnalysis);
					dsWorkitem.setValue(nbLinesAnalysis,"workitemid",workitemid);
					dsWorkitem.setNumber(nbLinesAnalysis,"replicate",replicate);
					nbLinesAnalysis++;
				}

				j++;
			}
			//END --- GET INFO ANALYSIS GROUP -- END
		//}

		Logger.logInfo("START CREATION REQUEST");
		//Creation request
		String ActionName="CreateRequest";
		ActionBlock ab=new ActionBlock();
		ab.setAction(ActionName,"AddSDI","1");
		ab.setActionProperty(ActionName,"sdcid","Request");
		ab.setActionProperty(ActionName,"overrideautokey","N");
		ab.setActionProperty(ActionName,"u_recipient_site",u_recipient_site);
		ab.setActionProperty(ActionName,"u_recipient_cbu",u_recipient_cbu);
		ab.setActionProperty(ActionName,"u_recipient_contact",u_recipient_contact);
		ab.setActionProperty(ActionName,"u_requester_cbu",u_requester_cbu);
		ab.setActionProperty(ActionName,"u_requester_site",u_requester_site);
		ab.setActionProperty(ActionName,"u_requester_contact",u_requester_contact);
		ab.setActionProperty(ActionName,"u_billing_user",u_billing_user);
		ab.setActionProperty(ActionName,"requestdesc",requestdesc);
		ab.setActionProperty(ActionName,"notes",notes);
		ab.setActionProperty(ActionName,"duedt",duedt);
		ab.setActionProperty(ActionName,"u_expectedduedate",u_expectedduedate);
		ab.setActionProperty(ActionName,"u_category",u_category);
		ab.setActionProperty(ActionName,"priority",priority);
		ab.setActionProperty(ActionName,"u_carrier",u_carrier);
		ab.setActionProperty(ActionName,"u_nb_expected_samples",u_nb_expected_samples);
		ab.setActionProperty(ActionName,"requeststatus","Confirmed");
		Logger.logInfo("-------------connectionInfo.getSysuserId() "+connectionInfo.getSysuserId());
		ab.setActionProperty(ActionName,"u_confirmed_by",connectionInfo.getSysuserId());
		ab.setActionProperty(ActionName,"u_confirmed_date","N");
		ab.setActionProperty(ActionName, "u_localtime", Utils.getLocalDate(connectionInfo) );
		ap.processActionBlock(ab);

		String newkeyid1 = ab.getActionProperty(ActionName, "newkeyid1");

		Logger.logInfo("nbLines = " + nbLines);

		for(int l=0;l<nbLines;l++){
			//Creation Samples
			Logger.logInfo("START CREATION SAMPLE");
			String ActionName1="CreateSample";
			ActionBlock ab1=new ActionBlock();
			ab1.setAction(ActionName1,"AddSDI","1");
			ab1.setActionProperty(ActionName1,"sdcid","Sample");
			ab1.setActionProperty(ActionName1,"overrideautokey","N");
			ab1.setActionProperty(ActionName1,"requestid",newkeyid1);
			ab1.setActionProperty(ActionName1,"sampledesc",dsResultatSamples.getValue(l, "sampledesc"));
			ab1.setActionProperty(ActionName1, "samplestatus", "Initial");
			ab1.setActionProperty(ActionName1,"priority",dsResultatSamples.getValue(l, "priority"));
			ab1.setActionProperty(ActionName1,"reviewrequiredflag",dsResultatSamples.getValue(l, "reviewrequiredflag"));
			ab1.setActionProperty(ActionName1,"u_samplequantity",dsResultatSamples.getValue(l, "u_samplequantity"));
			ab1.setActionProperty(ActionName1,"samplepointid",dsResultatSamples.getValue(l, "samplepointid"));
			ab1.setActionProperty(ActionName1,"u_samplecollecter",dsResultatSamples.getValue(l, "u_samplecollecter"));
			ab1.setActionProperty(ActionName1,"u_source",dsResultatSamples.getValue(l, "u_source"));
			ab1.setActionProperty(ActionName1,"u_origine",dsResultatSamples.getValue(l, "u_origine"));
			ab1.setActionProperty(ActionName1,"collectiondt",dsResultatSamples.getValue(l, "collectiondt"));
			ab1.setActionProperty(ActionName1,"u_sampling_dt", dsResultatSamples.getValue(l, "u_sampling_dt"));
			ab1.setActionProperty(ActionName1,"u_samplingtime",dsResultatSamples.getValue(l, "u_samplingtime"));
			ab1.setActionProperty(ActionName1,"u_sampling_pack",dsResultatSamples.getValue(l, "u_sampling_pack"));
			ab1.setActionProperty(ActionName1,"u_sampling_notes",dsResultatSamples.getValue(l, "u_sampling_notes"));
			ab1.setActionProperty(ActionName1,"productid",dsResultatSamples.getValue(l, "s_productid"));//G-10930
			ab1.setActionProperty(ActionName1,"u_product_info",dsResultatSamples.getValue(l, "u_product_info"));
			ab1.setActionProperty(ActionName1,"u_product_expireddt",dsResultatSamples.getValue(l, "u_product_expireddt"));
			ab1.setActionProperty(ActionName1,"u_production_dt",dsResultatSamples.getValue(l, "u_production_dt"));
			ab1.setActionProperty(ActionName1,"u_country",dsResultatSamples.getValue(l, "u_country"));
			ab1.setActionProperty(ActionName1,"u_size_units",dsResultatSamples.getValue(l, "u_size_units"));
			ap.processActionBlock(ab1);

			String newkeyid2 = ab1.getActionProperty(ActionName1, "newkeyid1");
			hashMapSamplePosition.put(dsResultatSamples.getInt(l, "samplePosition"), newkeyid2);
		}


		Logger.logInfo("START ANALYSIS GROUP LINKED TO SAMPLES");
		for(int i = 0;i<nbLinesAnalysis;i++){
			for(int k =0;k<dsWorkitem.getInt(i, "replicate");k++){
				//Linked analysis group to samples
				short flag = 0;
				String[] tab = dsWorkitem.getValue(i, "position").split(";");
				String samplesLinkedToAnalysis = "";
				for(int l =0;l<tab.length;l++){
					if(flag == 0){
						flag++;
						samplesLinkedToAnalysis += hashMapSamplePosition.get(Integer.parseInt(tab[l]));
					}
					else
						samplesLinkedToAnalysis += ";" + hashMapSamplePosition.get(Integer.parseInt(tab[l]));
				}

				Logger.logInfo("samplesLinkedToAnalysis = " + samplesLinkedToAnalysis);

				String ActionName3="LinkGroupAnalysis";
				ActionBlock ab2=new ActionBlock();
				ab2.setAction(ActionName3,"AddSDIWorkitem","1");
				ab2.setActionProperty(ActionName3,"sdcid","Sample");
				ab2.setActionProperty(ActionName3,"keyid1",samplesLinkedToAnalysis);
				ab2.setActionProperty(ActionName3,"workitemid",dsWorkitem.getValue(i, "workitemid"));
				ab2.setActionProperty(ActionName3,"workiteminstance",Integer.toString(k+1));
				ab2.setActionProperty(ActionName3,"applyworkitem","Y");
				ab2.setActionProperty(ActionName3,"propsmatch","Y");
				ap.processActionBlock(ab2);
			}
		}

		fis.close();
		result = true;
		return result;
	}

	private String getValue(HSSFCell dataCell){

		String ret = "";
		if(dataCell != null){
			if(dataCell.getCellType() == HSSFCell.CELL_TYPE_STRING){
				ret = dataCell.getRichStringCellValue().toString();
			}
			else if (dataCell.getCellType() == HSSFCell.CELL_TYPE_NUMERIC) {
				ret = String.valueOf(dataCell.getNumericCellValue());
			}
		}
		return ret;
	}

	private void deleteFile(File source){
		/*File source = new File(fileName);
		Logger.logInfo("Filename:" + fileName);*/
		int deleteOk = source.delete() == true ? SUCCESS : FAILURE;
		if(deleteOk==SUCCESS){
			Logger.logInfo("File deleted with success");
		}
		else{
			Logger.logError("Error file wasn't deleted");
		}
	}

	private String transformDate(Date d) throws Exception{

		Logger.logInfo("----------- TransformDate START -------------");

		Logger.logInfo("Date d = " + d);

		DataSet dsDate = new DataSet(connectionInfo);
		dsDate.addColumn("dt_to_update", DataSet.DATE);
		dsDate.addRow();

		dsDate.setDate(0, "dt_to_update", new Timestamp(d.getTime()) );

		Logger.logInfo("", "dsDate = " + dsDate.getValue(0, "dt_to_update"));
		Logger.logInfo("----------- TransformDate END -------------");
		return dsDate.getValue(0, "dt_to_update");

	}

}

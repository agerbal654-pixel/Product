package sapphire.custom.danoneworld;

import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.apache.poi.hssf.usermodel.HSSFCell;
import org.apache.poi.hssf.usermodel.HSSFCellStyle;
import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.hssf.util.HSSFColor;
import org.w3c.dom.CDATASection;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

public class CreateRequestFile extends BaseAction {

	private QueryProcessor qp;
	private ActionProcessor ap;
	private String laboratory, laboEmail;
	private String user, userEmail;

	public int processAction(String actionid, String actionversionid, HashMap properties){

		info("************ ACTION CreateRequestFile START **********************");

		try{
			//Open Connexion
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();
			laboratory="";
			laboEmail="";

			laboratory = (String) properties.get("laboratory")==null ? "" : (String) properties.get("laboratory");
			String sKeyid1 = (String) properties.get("keyid1")==null ? "" : (String) properties.get("keyid1");

			getLaboratoryData();

			user = connectionInfo.getSysuserId();
			userEmail = qp.getSqlDataSet(new StringBuilder("select email from sysuser where sysuserid='").append(user).append("' ").toString()).getValue(0, "email", "");
			if(userEmail.equals("")){
				String sError = new StringBuilder("User ").append(user).append(" doesn't have a valid Email adress.").toString();
				error(sError);
				setError(sError);
			}

			if( sKeyid1.equals("") ){
				error("keyid1 is not defined");
				throw new SapphireException("keyid1 is not defined !");
			}

			String[] alKeyid1 = sKeyid1.split(";");
			getLaboratoryData();

			for(int j=0; j<alKeyid1.length; j++){

				String sRequestId = alKeyid1[j];
				error(new StringBuilder("Generate File for request ").append(sRequestId).toString());

				DataSet dsRequest = getRequestInfo(sRequestId);
				DataSet dsSample = getSampleInfo(sRequestId);
				if(dsSample.getRowCount()==0){
					return FAILURE;
				}
				DataSet dsAnalysis = getAnalysis(dsSample);
				if(dsAnalysis.getRowCount()==0){
					return FAILURE;
				}

				String xlsFile = generateExcelFile(sRequestId, dsRequest, dsSample, dsAnalysis);
				String xmlFile = generateXMLFile(dsRequest, dsSample, dsAnalysis);

				sendFiles(xlsFile, xmlFile);

				//moveFile(xlsFile);
				//moveFile(xmlFile);
			}
		}
		catch(Exception e){
			error(new StringBuilder("Exception -> ").append(e.getMessage()).toString());
			return FAILURE;
		}

		info("************* ACTION CreateRequestFile END **********************");
		return SUCCESS;
	}

	private DataSet getRequestInfo(String sRequestId) throws Exception{

		info("Function getRequestInfo strat...");

		DataSet dsRequestInfo = qp.getSqlDataSet(
				new StringBuilder("SELECT s_requestid AS requestid, to_char(createdt,'YYYY-MM-DD') AS requestdt, duedt AS duedt, u_requester_contact AS requestercontact, ")
				.append("u_recipient_cbu AS recipientcbu, priority AS priority, requeststatus AS requeststatus ")
				.append("FROM s_request ")
				.append("WHERE s_requestid = '").append(sRequestId).append("' ").toString());
		info("dsRequestInfo");
		dsRequestInfo.showData();
		return dsRequestInfo;
	}

	private DataSet getSampleInfo(String sRequestId) throws SapphireException{

		info("Function getRequestInfo strat...");

		String externJoin = new StringBuilder("SELECT s.s_sampleid AS sampleid, p.s_productid AS productid, s.sampledesc AS sampledesc, p.productdesc AS productdesc  ")
		.append("FROM s_sample s left outer join s_product p on s.productid = p.s_productid, sdidata sdi ")
		.append("WHERE s.requestid = '").append(sRequestId).append("' ")
		.append("AND sdi.keyid1=s_sampleid ")
		.append("AND sdi.u_departmentid='").append(laboratory).append("' ")
		.append("order by sampleid asc ").toString();

		DataSet dsSampleInfo = qp.getSqlDataSet(externJoin);

		info("dsSampleInfo");
		dsSampleInfo.showData();
		if(dsSampleInfo.getRowCount()==0){
			setError("LINKED SAMPLES",TYPE_FAILURE, new StringBuilder("For selected external laboratory, no samples are linked with Request ").append(sRequestId).append(" or no analysis are linked with these samples.").toString());
			return dsSampleInfo;
		}
		else{
			return dsSampleInfo;
		}
	}

	private DataSet getAnalysis(DataSet dsSample) throws SapphireException{

		info("Function getAnalysis strat...");

		DataSet dsAnalysis = qp.getSqlDataSet(
				new StringBuilder("SELECT sdi.keyid1 AS sampleid, sdi.paramlistid AS paramlistid, sdi.variantid AS variantid, sdi.paramlistversionid AS paramlistversionid, sdi.dataset AS dataset, ")
				.append("sdi.paramid AS paramid, sdi.paramtype AS paramtype, sdi.replicateid AS replicateid ")
				.append("FROM sdidataitem sdi, sdidata sd ")
				.append("WHERE sdi.sdcid = 'Sample' ")
				.append("AND sdi.keyid1 IN ('").append(dsSample.getColumnValues("sampleid", "','")).append("') ")
				.append("AND sd.u_departmentid = '").append(laboratory).append("' ")
				.append("AND sd.keyid1 = sdi.keyid1 ")
				.append("AND sd.paramlistid = sdi.paramlistid ")
				.append("AND sd.variantid = sdi.variantid ")
				.append("AND sd.paramlistversionid = sdi.paramlistversionid ")
				.append("AND sd.dataset = sdi.dataset ").toString());

		info("dsAnalysis");
		dsAnalysis.sort("paramlistid A, variantid A, paramlistversionid A, dataset A, paramid A, paramtype A, replicateid A, sampleid A");
		dsAnalysis.showData();
		if(dsAnalysis.getRowCount()==0){
			setError("LINKED ANALYSIS",TYPE_FAILURE, new StringBuilder("No analysis are linked with Sample(s) ").append(dsSample.getColumnValues("sampleid", ";")).toString());
			return dsAnalysis;
		}
		else{
			return dsAnalysis;
		}
	}

	private void getLaboratoryData() throws SapphireException{

		info("Function getLaboratoryData strat...");

		DataSet dsLaboratory = qp.getSqlDataSet(
				new StringBuilder("SELECT departmentid, u_email ")
				.append("FROM department ")
				.append("WHERE departmentid = '").append(laboratory).append("' ").toString());
		info("dsLaboratory");
		dsLaboratory.showData();

		if(dsLaboratory.getRowCount()==0){
			setError("SEND_MAIL",TYPE_FAILURE, new StringBuilder("Data about laboratory ").append(laboratory).append(" can't be got.").toString());
		}

		laboEmail  = dsLaboratory.getValue(0,"u_email","");
		if(laboEmail.equals("")){
			setError("SEND_MAIL",TYPE_FAILURE, new StringBuilder("Laboratory ").append(laboratory).append(" doesn't have a valid email adress associated.").toString());
		}
	}

	private void sendFiles(String xlsFile, String xmlFile) throws ActionException{
		String ActionName = "SendEMail";
		ActionBlock ab0 = new ActionBlock();
		ab0.setAction(ActionName, "SendMail", "1");
		ab0.setActionProperty(ActionName, "address", laboEmail);
		ab0.setActionProperty(ActionName, "from", userEmail);
		ab0.setActionProperty(ActionName, "message", "");
		ab0.setActionProperty(ActionName, "subject", "Analysis requested.");
		ab0.setActionProperty(ActionName, "filename",  new StringBuilder(xlsFile).append(";").append(xmlFile).toString());
		ap.processActionBlock(ab0);
	}

	private String generateExcelFile(String sRequestId, DataSet dsRequest, DataSet dsSample, DataSet dsAnalysis) throws Exception{

		info("Function generateExcelFile strat...");

		FileOutputStream fosOut = null;
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HHmmss");
		String destPath = qp.getSqlDataSet("select value from u_variables where u_variablesid = 'ArchiveOfSentFiles' ").getValue(0, "value", "");
		String fs = File.separator;
		String sFileName = new StringBuilder(destPath).append(fs).append(connectionInfo.getSysuserId()).append(sdf.format(new Date())).append("_").append(dsRequest.getValue(0, "requestid", "")).append(".xls").toString();

		try{

			fosOut = new FileOutputStream(sFileName);

			HSSFWorkbook wbWorkBook = new HSSFWorkbook();
			HSSFSheet wsSheet = wbWorkBook.createSheet();

			//Create Cell Style
			HSSFFont fFont = wbWorkBook.createFont();
			fFont.setColor(HSSFFont.COLOR_NORMAL);
			fFont.setFontName("Arial");
			fFont.setFontHeightInPoints( (short) 10);
			fFont.setBoldweight(HSSFFont.BOLDWEIGHT_BOLD);

			HSSFCellStyle cellStyleHead = wbWorkBook.createCellStyle();
			cellStyleHead.setBorderBottom(HSSFCellStyle.BORDER_THIN);
			cellStyleHead.setBottomBorderColor(HSSFColor.BLACK.index);
			cellStyleHead.setBorderLeft(HSSFCellStyle.BORDER_THIN);
			cellStyleHead.setLeftBorderColor(HSSFColor.BLACK.index);
			cellStyleHead.setBorderRight(HSSFCellStyle.BORDER_THIN);
			cellStyleHead.setRightBorderColor(HSSFColor.BLACK.index);
			cellStyleHead.setBorderTop(HSSFCellStyle.BORDER_THIN);
			cellStyleHead.setTopBorderColor(HSSFColor.BLACK.index);
			cellStyleHead.setFont(fFont);

			//Create Request Info Part
			createRequestInfoPart(wsSheet, cellStyleHead, dsRequest);

			//Create Sample Info Part
			String [] sampleOrdered = createSampleInfoPart(wbWorkBook, wsSheet, fFont, cellStyleHead, dsSample);

			// Create Analysis Info Part
			createAnalysisInfoPart(wsSheet, cellStyleHead, dsAnalysis, sampleOrdered);

			wbWorkBook.write(fosOut);
		}
		catch(Exception e){
			error(e.getMessage());
			e.printStackTrace();
			throw new SapphireException(e.getMessage());
		}
		finally{
			if( fosOut != null){
				fosOut.close();
			}
		}
		return sFileName;
	}


	private void createRequestInfoPart(HSSFSheet wsSheet, HSSFCellStyle cellStyleHead, DataSet dsRequest) throws Exception{

		info("Function createRequestInfoPart start...");

		//Request Date
		HSSFRow row = wsSheet.createRow(0);
		HSSFCell cell = row.createCell( (short) 0);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("DANONE");

		//Request Date
		row = wsSheet.createRow(3);
		cell = row.createCell( (short) 0);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Date (yyyy-mm-dd)");
		cell = row.createCell( (short) 1);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue(dsRequest.getValue(0, "requestdt"));

		//Request Code
		row = wsSheet.createRow(4);
		cell = row.createCell( (short) 0);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Request Number");
		cell = row.createCell( (short) 1);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue(dsRequest.getValue(0, "requestid"));

		//Request Due Date
		row = wsSheet.createRow(5);
		cell = row.createCell( (short) 0);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Request Due Date");
		cell = row.createCell( (short) 1);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue(dsRequest.getValue(0, "duedt"));

		//Request Requester Contact
		row = wsSheet.createRow(6);
		cell = row.createCell( (short) 0);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Requestor");
		cell = row.createCell( (short) 1);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue(dsRequest.getValue(0, "requestercontact"));

		//Request Email
		row = wsSheet.createRow(7);
		cell = row.createCell( (short) 0);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Requestor Email");
		cell = row.createCell( (short) 1);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue(userEmail);

		//Request Recipient CBU
		row = wsSheet.createRow(8);
		cell = row.createCell( (short) 0);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("CBU");
		cell = row.createCell( (short) 1);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue(dsRequest.getValue(0, "recipientcbu"));

		//Request Priority
		row = wsSheet.createRow(9);
		cell = row.createCell( (short) 0);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Priority");
		cell = row.createCell( (short) 1);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue(dsRequest.getValue(0, "priority"));

		//Request Request Status
		row = wsSheet.createRow(10);
		cell = row.createCell( (short) 0);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Status");
		cell = row.createCell( (short) 1);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue(dsRequest.getValue(0, "requeststatus"));

	}

	private String [] createSampleInfoPart(HSSFWorkbook wbWorkBook, HSSFSheet wsSheet, HSSFFont fFont, HSSFCellStyle cellStyleHead, DataSet dsSample) throws Exception{

		info("Function createSampleInfoPart start...");

		//Info "X = Analysis need to done"
		HSSFRow row = wsSheet.createRow(10);
		HSSFCell cell = row.createCell( (short) 7);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("X = Analysis need to be done");

		//First Column Creation
		row = wsSheet.createRow(12);
		cell = row.createCell( (short) 6);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Sample code");
		row = wsSheet.createRow(13);
		cell = row.createCell( (short) 6);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Sample Desc.");
		row = wsSheet.createRow(14);
		cell = row.createCell( (short) 6);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Product Desc.");
		row = wsSheet.createRow(15);
		dsSample.sort("sampleid A");
		ArrayList alDataSetSample = dsSample.getGroupedDataSets("sampleid");
		String [] tabSample = new String [alDataSetSample.size()];
		Iterator it = alDataSetSample.iterator();

		int iColIndex = 7;
		fFont.setBoldweight(HSSFFont.BOLDWEIGHT_NORMAL);
		int indice = 0;

		while(it.hasNext()){

			DataSet dsSampleCol = (DataSet) it.next();
			tabSample[indice++] = dsSampleCol.getString(0, "sampleid", "");

			row = wsSheet.createRow(12);
			cell = row.createCell( (short) iColIndex);
			cell.setCellStyle(cellStyleHead);
			cell.setCellValue(dsSampleCol.getString(0, "sampleid", ""));
			row = wsSheet.createRow(13);
			cell = row.createCell( (short) iColIndex);
			cell.setCellStyle(cellStyleHead);
			cell.setCellValue(dsSampleCol.getString(0, "sampledesc", ""));
			row = wsSheet.createRow(14);
			cell = row.createCell( (short) iColIndex);
			cell.setCellStyle(cellStyleHead);
			cell.setCellValue(dsSampleCol.getString(0, "productddesc", ""));
			row = wsSheet.createRow(15);

			iColIndex++;
		}

		return tabSample;

	}

	private void createAnalysisInfoPart(HSSFSheet wsSheet, HSSFCellStyle cellStyleHead, DataSet dsAnalysis, String [] tabSample){

		info("Function createAnalysisInfoPart start...");

		//Analysis header
		HSSFRow row = wsSheet.createRow(15);
		HSSFCell cell = row.createCell( (short) 0);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Analysis code");
		cell = row.createCell( (short) 1);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Method");
		cell = row.createCell( (short) 2);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Version");
		cell = row.createCell( (short) 3);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Instance number");
		cell = row.createCell( (short) 4);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Parameter");
		cell = row.createCell( (short) 5);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Parameter Type");
		cell = row.createCell( (short) 6);
		cell.setCellStyle(cellStyleHead);
		cell.setCellValue("Replicate");

		//Analysis data
		ArrayList alDSAnalysis = dsAnalysis.getGroupedDataSets("paramlistid,paramlistversionid,variantid,dataset,paramid,paramtype,replicateid");

		DataSet newDataSet = new DataSet();
		newDataSet.addColumn("paramlistid",DataSet.STRING);
		newDataSet.addColumn("variantid",DataSet.STRING);
		newDataSet.addColumn("paramlistversionid",DataSet.STRING);
		newDataSet.addColumn("dataset",DataSet.STRING);
		newDataSet.addColumn("paramid",DataSet.STRING);
		newDataSet.addColumn("paramtype",DataSet.STRING);
		newDataSet.addColumn("replicateid",DataSet.STRING);

		for(int i=0;i<tabSample.length;i++){
			newDataSet.addColumn(tabSample[i], DataSet.STRING);
		}

		Iterator it = alDSAnalysis.iterator();

		int nb = 0;
		while(it.hasNext()){

			DataSet dsGroupedAnal = (DataSet)it.next();
			newDataSet.addRow();
			newDataSet.setString(nb, "paramlistid", dsGroupedAnal.getValue(0, "paramlistid"));
			newDataSet.setString(nb, "variantid", dsGroupedAnal.getValue(0, "variantid"));
			newDataSet.setString(nb, "paramlistversionid", dsGroupedAnal.getValue(0, "paramlistversionid"));
			newDataSet.setString(nb, "dataset", dsGroupedAnal.getValue(0, "dataset"));
			newDataSet.setString(nb, "paramid", dsGroupedAnal.getValue(0, "paramid"));
			newDataSet.setString(nb, "paramtype", dsGroupedAnal.getValue(0, "paramtype"));
			newDataSet.setString(nb, "replicateid", dsGroupedAnal.getValue(0, "replicateid"));

			for(int i=0;i<tabSample.length;i++){
				int ligne = dsGroupedAnal.findRow(new StringBuilder("sampleid=").append(tabSample[i]).toString());
				if(ligne!=-1){
					newDataSet.setString(nb, tabSample[i], "X");
				}
			}
			nb++;
		}
		for(int j=0;j<newDataSet.getRowCount();j++){
			writeLine(newDataSet, j, wsSheet, 16+j, cellStyleHead);
		}
	}

	private void writeLine(DataSet dsToWrite, int lineDataSet, HSSFSheet wsSheet, int lineWhereWrite, HSSFCellStyle cellStyleHead){
		HSSFRow row = wsSheet.createRow(lineWhereWrite);
		for(int i=0;i<dsToWrite.getColumnCount();i++){
			HSSFCell cell = row.createCell( (short) i);
			cell.setCellStyle(cellStyleHead);
			String columnId = dsToWrite.getColumnId(i);
			cell.setCellValue(dsToWrite.getValue(lineDataSet, columnId, ""));

		}
	}


	private String generateXMLFile(DataSet dsRequest, DataSet dsSample, DataSet dsAnalysis) throws Exception {

		logger.info("---------- Debut Fonction generateXMLFile ----------");

		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd_HHmmss");
		String destPath = qp.getSqlDataSet("select value from u_variables where u_variablesid = 'ArchiveOfSentFiles' ").getValue(0, "value", "");
		String fs = File.separator;
		String pathDestFile = new StringBuilder(destPath).append(fs).append(connectionInfo.getSysuserId()).append(sdf.format(new Date())).append("_").append(dsRequest.getValue(0, "requestid", "")).append(".xml").toString();

		try {
			CDATASection cdata;
			
			DocumentBuilder docBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
			Document document = docBuilder.newDocument();

			//Creation du noeud ORDER
			Element root = document.createElement("ORDER");
			root.setAttribute("xmlns:xsi","http://www.w3.org/2001/XMLSchema-instance");

			//Creation du noeud DATE
			Element result_date = document.createElement("DATE");
			cdata = document.createCDATASection(dsRequest.getValue(0, "requestdt", ""));
			result_date.appendChild(cdata);
			root.appendChild(result_date);

			//Creation du noeud REQUEST_NUMBER
			Element requestid = document.createElement("REQUEST_NUMBER");
			cdata = document.createCDATASection(dsRequest.getValue(0, "requestid", ""));
			requestid.appendChild(cdata);
			root.appendChild(requestid);

			//Creation du noeud DUE_DATE
			Element duedt = document.createElement("DUE_DATE");
			cdata = document.createCDATASection(dsRequest.getValue(0, "duedt", ""));
			duedt.appendChild(cdata);
			root.appendChild(duedt);

			//Creation du noeud REQUESTOR
			Element requestercontact = document.createElement("REQUESTOR");
			cdata = document.createCDATASection(user);
			requestercontact.appendChild(cdata);
			root.appendChild(requestercontact);

			//Creation du noeud REQUESTOR_EMAIL
			Element eUserEmail = document.createElement("REQUESTOR_EMAIL");
			cdata = document.createCDATASection(userEmail);
			eUserEmail.appendChild(cdata);
			root.appendChild(eUserEmail);

			//Creation du noeud CBU
			Element recipientcbu = document.createElement("CBU");
			cdata = document.createCDATASection(dsRequest.getValue(0, "recipientcbu", ""));
			recipientcbu.appendChild(cdata);
			root.appendChild(recipientcbu);

			//Creation du noeud PRIORITY
			Element priority = document.createElement("PRIORITY");
			cdata = document.createCDATASection(dsRequest.getValue(0, "priority", ""));
			priority.appendChild(cdata);
			root.appendChild(priority);

			//Creation du noeud STATUS
			Element requeststatus = document.createElement("STATUS");
			cdata = document.createCDATASection(dsRequest.getValue(0, "requeststatus", ""));
			requeststatus.appendChild(cdata);
			root.appendChild(requeststatus);

			dsAnalysis.sort("sampleid A");
			ArrayList alGroupedBySampleid = dsAnalysis.getGroupedDataSets("sampleid");

			for(Iterator it = alGroupedBySampleid.iterator();it.hasNext();){

				Element sample = document.createElement("SAMPLE");
				root.appendChild(sample);

				DataSet dsCurrentSample = (DataSet)it.next();

				//Creation du noeud SAMPLE_ID
				Element sampleid = document.createElement("SAMPLE_ID");
				cdata = document.createCDATASection(dsCurrentSample.getValue(0, "sampleid", ""));
				sampleid.appendChild(cdata);
				sample.appendChild(sampleid);

				//Creation du noeud SAMPLE_DESC
				Element sampledesc = document.createElement("SAMPLE_DESC");
				cdata = document.createCDATASection(dsCurrentSample.getValue(0, "sampledesc", ""));
				sampledesc.appendChild(cdata);
				sample.appendChild(sampledesc);

				//Creation du noeud PRODUCT_ID
				Element productid = document.createElement("PRODUCT_ID");
				cdata = document.createCDATASection(dsCurrentSample.getValue(0, "productid", ""));
				productid.appendChild(cdata);
				sample.appendChild(productid);

				//Creation du noeud PRODUCT_DESC
				Element productdesc = document.createElement("PRODUCT_DESC");
				cdata = document.createCDATASection(dsCurrentSample.getValue(0, "productdesc", ""));
				productdesc.appendChild(cdata);
				sample.appendChild(productdesc);

				for(int j = 0;j<dsCurrentSample.getRowCount();j++){

					//Creation du noeud SAMPLE_RESULT
					Element sampleresult = document.createElement("SAMPLE_RESULT");
					sample.appendChild(sampleresult);

					//Creation du noeud ANALYSIS_CODE
					Element paramlistid = document.createElement("ANALYSIS_CODE");
					cdata = document.createCDATASection(dsCurrentSample.getValue(j, "paramlistid", ""));
					paramlistid.appendChild(cdata);
					sampleresult.appendChild(paramlistid);

					//Creation du noeud ANALYSIS_VERSION
					Element paramlistversionid = document.createElement("ANALYSIS_VERSION");
					cdata = document.createCDATASection(dsCurrentSample.getValue(j, "paramlistversionid", ""));
					paramlistversionid.appendChild(cdata);
					sampleresult.appendChild(paramlistversionid);

					//Creation du noeud ANALYSIS_METHOD
					Element variantid = document.createElement("ANALYSIS_METHOD");
					cdata = document.createCDATASection(dsCurrentSample.getValue(j, "variantid", ""));
					variantid.appendChild(cdata);
					sampleresult.appendChild(variantid);

					//Creation du noeud ANALYSIS_INSTANCE
					Element dataset = document.createElement("ANALYSIS_INSTANCE");
					cdata = document.createCDATASection(dsCurrentSample.getValue(j, "dataset", ""));
					dataset.appendChild(cdata);
					sampleresult.appendChild(dataset);

					//Creation du noeud ANALYSIS_PARAMETER
					Element paramid = document.createElement("ANALYSIS_PARAMETER");
					cdata = document.createCDATASection(dsCurrentSample.getValue(j, "paramid", ""));
					paramid.appendChild(cdata);
					sampleresult.appendChild(paramid);

					//Creation du noeud ANALYSIS_PARAMTYPE
					Element paramtype = document.createElement("ANALYSIS_PARAMTYPE");
					cdata = document.createCDATASection(dsCurrentSample.getValue(j, "paramtype", ""));
					paramtype.appendChild(cdata);
					sampleresult.appendChild(paramtype);

					//Creation du noeud ANALYSIS_REPLICATE
					Element replicateid = document.createElement("ANALYSIS_REPLICATE");
					cdata = document.createCDATASection(dsCurrentSample.getValue(j, "replicateid", ""));
					replicateid.appendChild(cdata);
					sampleresult.appendChild(replicateid);

					//Creation du noeud ANALYSIS_RESULT
					Element analysisresult = document.createElement("ANALYSIS_RESULT");
					cdata = document.createCDATASection("");
					analysisresult.appendChild(cdata);
					sampleresult.appendChild(analysisresult);

				}

			}

//			Creation du fichier XML
			document.appendChild(root);
			
			FileOutputStream xml_out = new FileOutputStream(pathDestFile);
			
			TransformerFactory transformerFactory = TransformerFactory.newInstance();
			Transformer transformer = transformerFactory.newTransformer();
			DOMSource source = new DOMSource(document);
			StreamResult result = new StreamResult(xml_out);

			transformer.transform(source, result);

		}
		catch (Exception e) {
			logger.info(new StringBuilder("CUSTOM_ERR Create XML file : Error [").append(e.getMessage()).append("]").toString());
			e.printStackTrace();
			throw new Exception("Fail to retreive contextual informations. Please contact your application administrator.");
		}

		logger.info("---------- Fin Fonction generateXMLFile ----------");
		return pathDestFile;

	}

	private void info(String message){
		logger.info(new StringBuilder("***** CUST_INFO : ").append(message).toString());
	}

	private void error(String message){
		logger.error(new StringBuilder("***** CUST_INFO : ").append(message).toString());
	}

}

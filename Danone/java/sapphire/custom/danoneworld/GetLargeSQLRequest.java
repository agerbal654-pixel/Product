package sapphire.custom.danoneworld;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Set;

import com.labvantage.opal.util.OpalUtil;

import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.util.DataSet;
import sapphire.util.Logger;

public class GetLargeSQLRequest{

	private QueryProcessor qp;
	private String sSelectClause, sFromClause, sWhereClause;
	private HashMap<String, String> hmWhereMapping;
	private Logger logger;

	public GetLargeSQLRequest(QueryProcessor qp, Logger logger){
		this.qp = qp;
		this.logger = logger;
		hmWhereMapping = new HashMap<String, String>();
		sSelectClause = "";
		sFromClause = "";
		sWhereClause = "";
	}

	private GetLargeSQLRequest(){

	}


	/**
	 * Exemple with HashMap
	 * @param sListParamlistid
	 * @return - Resulting DataSet1
	 * @throws SapphireException
	 */
	private DataSet getResult(String sListParamlistid)throws SapphireException{

		String [] sTabSDIData = sListParamlistid.split("%3B");

		//Créer un nouveau DataSet
		DataSet dsAnalyseForRequest=new DataSet();
		dsAnalyseForRequest.addColumn("paramlistid",DataSet.STRING);
		dsAnalyseForRequest.addColumn("paramlistversionid",DataSet.STRING);
		dsAnalyseForRequest.addColumn("variantid",DataSet.STRING);


		//Initialise le DataSet
		for(int i=0;i<sTabSDIData.length;i++){
			String [] TabParamlistids = sTabSDIData[i].split(";");
			dsAnalyseForRequest.addRow();
			dsAnalyseForRequest.setString(i,"paramlistid",TabParamlistids[1]);
			dsAnalyseForRequest.setString(i,"paramlistversionid",TabParamlistids[2]);
			dsAnalyseForRequest.setString(i,"variantid",TabParamlistids[3]);
		}

		sSelectClause = "distinct qcmw.s_qcmethodid";
		sFromClause = "s_qcmethod_workitem qcmw, workitemitem wii";
		sWhereClause = "wii.sdcid = 'ParamList' AND qcmw.workitemid = wii.workitemid";

		hmWhereMapping = new HashMap<String, String>();
		hmWhereMapping.put("wii.keyid1", "paramlistid");//wii.keyid1 => bdd, paramlistid => variable d'entrée
		hmWhereMapping.put("wii.keyid2", "paramlistversionid");
		hmWhereMapping.put("wii.keyid3", "variantid");

		//Créer un nouvel DataSet
		return getDataSetQuery(dsAnalyseForRequest);

	}

	/**
	 * Get the final query result.
	 * @param dsAnalyseForRequest Information that must be including in the where clause. Column name must match with the second parameter of the variable <code>hmWhereMapping</code> <p>
     * Example:
     * <blockquote>
     * <table>
     * <th> paramlistid </th><th> paramlistversionid </th><th> variantid </th>
     * <tr align="center">
     * <td>Dissolution</td><td>1</td><td>Eau</td>
     * </tr>
     * <tr align="center">
     * <td>PH</td><td>3</td><td>Essai</td>
     * </tr>
     * </table>
     * </blockquote>
     * if <code>hmWhereMapping</code> is not specified, columns id are taken from the dataset columns header.
	 * @return A DataSet populated with all query result.
	 * @throws SapphireException if a parameter is missing (SELECT or FROM clause) or an error occured during sql statement execution.
	 */
	public DataSet executeQuery(DataSet dsAnalyseForRequest) throws SapphireException{
		info("Select clause : ");
		info(sSelectClause);
		info("From clause : ");
		info(sFromClause);
		info("Where clause : ");
		info(sWhereClause);
		info("Mapping columns (Optionnal): ");
		info(hmWhereMapping);
		info("DataSet with keys : ");
		info(dsAnalyseForRequest);
		if(OpalUtil.isSapphireNull(sSelectClause) || OpalUtil.isSapphireNull(sFromClause)){
			throw new SapphireException("Missing parameter for execute query.");
		}
		return getDataSetQuery(dsAnalyseForRequest);
	}


	//	Fonction pour récupérer les sdidata et sdidataitem
	private DataSet getDataSetQuery(DataSet dsParameter) throws SapphireException {

		//final int iMaxParameterInRequest=50;  // cacher par zliu, le 22/08/2011, point FR2138
		final int iMaxParameterInRequest=30;    // ajouter par zliu, le 22/08/2011, point FR2138
		DataSet dsReturn = new DataSet();
		DataSet dsReturnTmp = new DataSet();
		StringBuilder sbSQL = new StringBuilder("");
		StringBuilder sbSdidataInfo = new StringBuilder("");
		if(dsParameter.getRowCount()>0){
			// dsParameter.getRowCount() = 155
			int nbCombination = dsParameter.getRowCount();
			int tmp=dsParameter.getRowCount()/iMaxParameterInRequest;
			info("getDataSetQuery nbCombination = "+nbCombination+" and tmp = "+tmp );

			// ajouter les analyses de 1 a 150 : 1-->50 ; 51-->100; 101-->150
			for(int i=1;i<(tmp+1);i++){
				dsReturnTmp = new DataSet();
				int iUpperLoopBound = (i*iMaxParameterInRequest);
				int cmpt_start = iUpperLoopBound - iMaxParameterInRequest;
				sbSdidataInfo.delete(0,sbSdidataInfo.length());
				for(int j=cmpt_start;j<iUpperLoopBound;j++){
					if(j==cmpt_start){
						sbSdidataInfo.append("(");
					}

					sbSdidataInfo.append(getSDIDataInfo(dsParameter, j));

					if(j!= iUpperLoopBound-1){
						sbSdidataInfo.append(" OR ");
					}
					else{
						sbSdidataInfo.append(")");
					}
				}

				sbSQL = getSQL();

				sbSQL.append(sbSdidataInfo.toString());
				dsReturnTmp=qp.getSqlDataSet(sbSQL.toString());
				info("getDataSetQuery dsReturnTmp (loop) "+dsReturnTmp.getRowCount());
				dsReturnTmp.showData();
				for(int k=0;k<dsReturnTmp.getRowCount();k++){
					dsReturn.copyRow(dsReturnTmp,k,1);
				}
			}
			// ajouter les analyses de 151 a 155
			if(nbCombination>(tmp*iMaxParameterInRequest)){
				dsReturnTmp=new DataSet();
				int cmpt_start=tmp*iMaxParameterInRequest;
				sbSdidataInfo.delete(0,sbSdidataInfo.length());
				for(int j=cmpt_start;j<nbCombination;j++){
					if(j==cmpt_start){
						sbSdidataInfo.append("(");
					}

					sbSdidataInfo.append(getSDIDataInfo(dsParameter, j));

					if(j!=nbCombination-1){
						sbSdidataInfo.append(" OR ");
					}
					else{
						sbSdidataInfo.append(")");
					}
				}

				sbSQL = getSQL();
				sbSQL.append(sbSdidataInfo.toString());
				dsReturnTmp=qp.getSqlDataSet(sbSQL.toString());
				info("getDataSetQuery dsReturnTmp (last) "+dsReturnTmp.getRowCount());
				dsReturnTmp.showData();
				for(int k=0;k<dsReturnTmp.getRowCount();k++){
					dsReturn.copyRow(dsReturnTmp,k,1);
				}
			}

			info("Final DataSet :");
			dsReturn.showData();
		}
		logger.info("method getDataSetQuery END **********");
		return dsReturn;
	}

	private StringBuilder getSQL(){
		StringBuilder sbToReturn = new StringBuilder();

		sbToReturn.append(" SELECT ");
		sbToReturn.append(sSelectClause.toString());
		sbToReturn.append(" FROM ");
		sbToReturn.append(sFromClause.toString());
		sbToReturn.append(" WHERE ");
		if(sWhereClause.length()>0){
			if(sWhereClause.length()>0){
				sbToReturn.append(sWhereClause.toString());
				sbToReturn.append(" AND ");
			}
		}

		return sbToReturn;
	}

	private StringBuilder getSDIDataInfo(DataSet dsParameter, int rowNumber){
		StringBuilder sbToReturn = new StringBuilder();

		sbToReturn.append( "( ");
		if(hmWhereMapping.size()>0){
			Set keySet = hmWhereMapping.keySet();
			for (Iterator it = keySet.iterator(); it.hasNext();) {
				String key = (String)it.next();
				String value = (String)hmWhereMapping.get(key);

				sbToReturn.append(" ").append(key).append("='").append(dsParameter.getValue(rowNumber,value,"")).append("'");
				if(it.hasNext())sbToReturn.append(" AND ");

			}
		}
		else{
			for(int i=0 ; i<dsParameter.getColumnCount() ; i++){
				String sColumnId = dsParameter.getColumnId(i);
				sbToReturn.append(" ").append(sColumnId).append("='").append(dsParameter.getValue(rowNumber,sColumnId,"")).append("'");
				if(i+1<dsParameter.getColumnCount())sbToReturn.append(" AND ");
			}
		}
		sbToReturn.append(") ");

		return sbToReturn;
	}

	private void info(Object o) {
		if (o == null)logger.info("******** CUST_INFO : NULL OBJECT");
		else logger.info(new StringBuilder("******** CUST_INFO : ").append(o.toString()).toString());
	}


	/**
	 * Inititalize a 'global' FROM clause of the request
	 * @param fromClause String that represent the from clause (without 'FROM')
	 */
	public void setSFromClause(String fromClause) {
		sFromClause = fromClause;
	}

	/**
	 * Inititalize a 'global' SELECT clause of the request
	 * @param selectClause String that represent the select clause (without 'SELECT')
	 */
	public void setSSelectClause(String selectClause) {
		sSelectClause = selectClause;
	}

	/**
	 * Inititalize a 'global' WHERE clause of the request
	 * @param whereClause String that represent the where clause (without 'WHERE')
	 */
	public void setSWhereClause(String whereClause) {
		sWhereClause = whereClause;
	}

	/**
	 * Need to build the correspondance between columns specified in the where clause and it's parameters.
	 * @param hmWhereMapping HashMap of the where clause condition mapping.
	 * Example:
     * <blockquote>
     * hmWhereMapping.put("wii.keyid1", "paramlistid");<br />
     * wii.keyid1 => bdd<br />
     * paramlistid => corresponding column in the DataSet passed to the <code>executeQuery</code> method.
     * </blockquote>
	 */
	public void setHmWhereMapping(HashMap<String, String> hmWhereMapping) {
		this.hmWhereMapping = hmWhereMapping;
	}

	/**
	 *
	 * @param initialDS DataSet which must be filtered.
	 * @param sColumnList Semi-colon or comma delimited list of columnid for which the value will be unique.
	 * @return A DataSet containing all columns given in <code>sColumnList</code> filtered on unique entries for these columns.
	 */
	public static DataSet makeDSEntriesUnique(DataSet initialDS, String sColumnList){
		sColumnList = sColumnList.replaceAll(";", ",");
		String [] sTabColumnList = sColumnList.split(",");
		DataSet dsToReturn = new DataSet();
		for(int i=0 ; i<sTabColumnList.length ; i++){
			int iColType = initialDS.getColumnType(sTabColumnList[i]);
			dsToReturn.addColumn(sTabColumnList[i], iColType);
		}
		initialDS.sort(sColumnList);
		ArrayList alDS = initialDS.getGroupedDataSets(sColumnList);
		for (Iterator it = alDS.iterator(); it.hasNext();) {
			DataSet dsGrouped = (DataSet) it.next();
			int iNewRow = dsToReturn.addRow();
			for(int i=0 ; i<sTabColumnList.length ; i++){
				dsToReturn.setValue(iNewRow, sTabColumnList[i], dsGrouped.getValue(0, sTabColumnList[i]));
			}
		}
		return dsToReturn;
	}


	/**
	 *	Populate a data set by parsing a semi-colon delimited string.
	 * @param dsToBePopulated The DataSet which will be populated.
	 * @param sInput Semi-colon string delimited of values which will be assigned to each columns. If a value is present only one time, it's copied in all rows (so fill this value in last as the rows will already be created).
	 * @param sColumnName Comma or semi-colon delimited string of columnsid.
	 */
	public static void populateDataSet(DataSet dsToBePopulated, String sInput, String sColumnName){
		if(!dsToBePopulated.isValidColumn(sColumnName))dsToBePopulated.addColumn(sColumnName, DataSet.STRING);
		String [] tabS = sInput.split(";");
		if(dsToBePopulated.getRowCount()<tabS.length){
			for(int i=dsToBePopulated.getRowCount() ; i<tabS.length ; i++){
				dsToBePopulated.addRow();
			}
		}
		if(tabS.length==1)dsToBePopulated.setValue(-1, sColumnName, tabS[0]);
		else{
			for(int i=0 ; i<tabS.length ; i++){
				dsToBePopulated.setValue(i, sColumnName, tabS[i]);
			}
		}
	}



	/**
	 * Concat all colum values for a given row in a DataSet.
	 * @param dsInput Input Dataset
	 * @param iRowNumber int the row number to consider.
	 * @return String with all columns values saparated by semicolon.
	 */
	public static String getRowValues(DataSet dsInput, int iRowNumber){
		StringBuilder sb = new StringBuilder(100);
		for(int i=0 ; i<dsInput.getColumnCount() ; i++){
			if(i!=0)sb.append(";");
			sb.append(dsInput.getValue(iRowNumber, dsInput.getColumnId(i), "(null)"));
		}
		return sb.toString();
	}
}




















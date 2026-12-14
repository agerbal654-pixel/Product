package com.labvantage.pso.my_project.actions;

import com.labvantage.opal.util.OpalUtil;
import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
/*
 * Copyright (c) 2024 LabVantage.  All rights reserved.
 * This software and documentation is the confidential and proprietary
 * information of LabVantage. ("Confidential Information").
 * You shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement you
 * entered into with LabVantage.
 * If you are not authorized by LabVantage to utilize this
 * software and/or documentation, you must immediately discontinue any
 * further use or viewing of this software and documentation.
 * Violaters will be prosecuted to the fullest extent of the law by
 * LabVantage.
 *
 * Developed by LabVantage.
 * 265 Davidson Avenue
 * Somerset, NJ 08873
 *
 * $$Author:Satish Yadav $
 * $$Date: $
 * $$Id: $
 * $$Rev: $
 * $$URL: $
 */

public class GetSql extends BaseAction {

	QueryProcessor qp;

	/*Action which takes a SQL query an input and process it and store the result as output  */

	public void processAction(PropertyList properties) throws SapphireException {
		Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" START...");
		qp = this.getQueryProcessor();
		String sSQL = properties.getProperty("sqlquery","");// Storing the query to be processed

		if(OpalUtil.isSapphireNull(sSQL)){
			throw new SapphireException("A parameter is missing.");
		}

		Logger.logDebug("Sql query : ", sSQL);

		DataSet dsSqlResult = this.getQueryProcessor().getSqlDataSet(sSQL);
		Logger.logDebug("Sql result: ", dsSqlResult);
		Logger.logDebug("Sql nbrows: ", dsSqlResult.getRowCount());
		String sColumnId = "";
		String sColOutput = "";
		properties.setProperty("nbrows", String.valueOf(dsSqlResult.getRowCount()));
		for(int i=0 ; i<dsSqlResult.getColumnCount() ; i++){
			sColumnId = dsSqlResult.getColumnId(i);
			Logger.logDebug(new StringBuffer("sColumnId = ").append(sColumnId).toString());
			Logger.logDebug(new StringBuffer("getColumnValues = ").append(dsSqlResult.getColumnValues(sColumnId, ";")).toString());


			sColOutput = new StringBuffer("column").append(i+1).toString();
			properties.setProperty(sColOutput, dsSqlResult.getColumnValues(sColumnId, ";"));
			Logger.logDebug(new StringBuffer("props sColumnId = ").append(properties.get(sColumnId)).toString());
		}


		Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" END");
	}
}
/**
 * Copyright (c) 2006 SPLIMS LabVantage.  All rights reserved.
 * <p/>
 * This software and documentation is the confidential and proprietary
 * information of SPLIMS LabVantage. ("Confidential Information").
 * You shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement you
 * entered into with SPLIMS LabVantage.
 * <p/>
 * If you are not authorized by SPLIMS LabVantage to utilize this
 * software and/or documentation, you must immediately discontinue any
 * further use or viewing of this software and documentation.
 * Violaters will be prosecuted to the fullest extent of the law by
 * SPLIMS LabVantage.
 * <p/>
 * Developed by SPLIMS LabVantage.
 * 11, Jules Hardouin Mansart
 * 92600 ASNIERES SUR SEINE
 * <p/>
 **/

package sapphire.custom.danoneworld.convertunits;

import java.util.HashMap;

import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;

/**
 * <B>Description:</B> Classe ConvertUnits
 * @author Soares David
 * <BR>SPLIMS LabVantage
 * @version ConvertUnits.java
 * <BR> Creation: 2006/09/15
 * <BR> Modification: 2006/09/18 by David SOARES
 */

public class ConvertUnits extends BaseAction {

	private QueryProcessor query;

	static Node node;  //Utilisé pour les transformations d'unités

	/**
	 *@param arg0 Action Id (String)
	 *@param arg1 Action version (String)
	 *@param arg2 Propreties (HashMap)
	 *<br>&nbsp; fromunit (String) - unit from (String)
	 *<br>&nbsp; tounit(String) - unit to (String)
	 *<br>&nbsp; oldvalue (String) - value to convert (String)
	 *@return
	 *<BR>&nbsp; SUCCESS or FAILURE
	 *<BR>&nbsp; value (String) - Value after convertion
	 *<BR>&nbsp; errmsg (String) - Error message
	 */

	public int processAction(String arg0, String arg1, HashMap arg2) {

		// TODO Raccord de méthode auto-généré

		logger.info("---------- Action ConvertUnits Begin ----------");

		//OUVERTURE DES CONNEXIONS

		query = this.getQueryProcessor();

		//LECTURE DES VARIABLES D'ENTREE

		String fromUnit = (String)arg2.get("fromunit");
		String toUnit = (String)arg2.get("tounit");
		String oldValue = (String)arg2.get("oldvalue");

		if(fromUnit.equals(toUnit)){
			arg2.put("newvalue", oldValue);
			return SUCCESS;
		}

		String sql = new StringBuilder(" select expression from unitconversion ")
			.append(" where ( unitsid = '").append(fromUnit).append("' and tounits = '").append(toUnit).append("' )").toString();
		DataSet dsExpress = query.getSqlDataSet(sql);

		if ( dsExpress.getRowCount()== 0 ) {
			//Conversion rule doesn't exist
			setError("errmsg",new StringBuilder("No conversion rule from unit ").append(fromUnit).append(" to unit ").append(toUnit).toString());
			return FAILURE;
		}

		//Conversion rule exist
		String expression = dsExpress.getString(0,"expression","");
		expression = expression.replaceAll("this", oldValue).replaceAll("\\[", "").replaceAll("\\]", "").replaceAll(" ","").replaceAll(",",".");
		StringBuffer input = new StringBuffer(expression);
		StringBuffer output = new StringBuffer(255);
		node = Node.Construct_Tree(input,input.length(),0);
		node.Write_Tree(output);
		double newValue = node.Compute_Tree(3,4,0);
		arg2.put("newvalue",String.valueOf(newValue));

		logger.info("---------- Action ConvertUnits End ----------");

		return SUCCESS;

	}

}

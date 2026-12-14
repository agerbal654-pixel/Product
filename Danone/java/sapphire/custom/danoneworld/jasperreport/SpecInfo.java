package sapphire.custom.danoneworld.jasperreport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import sapphire.util.DataSet;
import sapphire.util.Logger;

public class SpecInfo {

	public static DataSet splitSpecValues(String sSpecValues){

		DataSet dsSpecValues = new DataSet();
		dsSpecValues.addColumn("limittypeid", DataSet.STRING);
		dsSpecValues.addColumn("operator1", DataSet.STRING);
		dsSpecValues.addColumn("value1", DataSet.STRING);
		dsSpecValues.addColumn("operator2", DataSet.STRING);
		dsSpecValues.addColumn("value2", DataSet.STRING);

		String[] alSpecValues = sSpecValues.split("\n");

		for(int i=0; i<alSpecValues.length; i++){

			String sBlocLimitType = alSpecValues[i];
			Pattern pPattern = Pattern.compile("(.*)(:)(.*)");
			Matcher mMatcher = pPattern.matcher(sBlocLimitType);

			if( !mMatcher.matches() )
				continue;

			String sLimitTypeId = mMatcher.group(1).trim();

			String sLimitTypeValues = mMatcher.group(3).trim();

			pPattern = Pattern.compile("(.*)(&;)(.*)");
			mMatcher = pPattern.matcher(sLimitTypeValues);

			if( mMatcher.matches() ){

				HashMap<String, String> hmSplitLimitTypeValues = splitLimitTypeValues(mMatcher.group(1).trim());
				String sOperator1 = (String) hmSplitLimitTypeValues.get("operator");
				String sValue1 = (String) hmSplitLimitTypeValues.get("value");
				hmSplitLimitTypeValues = splitLimitTypeValues(mMatcher.group(3).trim());
				String sOperator2 = (String) hmSplitLimitTypeValues.get("operator");
				String sValue2 = (String) hmSplitLimitTypeValues.get("value");

				HashMap<String, String> hmFilter = new HashMap<String, String>();
				hmFilter.put("operator1", sOperator1);
				hmFilter.put("value1", sValue1);
				hmFilter.put("operator2", sOperator2);
				hmFilter.put("value2", sValue2);

				if( dsSpecValues.findRow(hmFilter) == -1 ){
					int iNewRow = dsSpecValues.addRow();
					dsSpecValues.setString(iNewRow, "limittypeid", sLimitTypeId);
					dsSpecValues.setString(iNewRow, "operator1", sOperator1);
					dsSpecValues.setString(iNewRow, "value1", sValue1);
					dsSpecValues.setString(iNewRow, "operator2", sOperator2);
					dsSpecValues.setString(iNewRow, "value2", sValue2);
				}

			}

			else{

				HashMap<String, String> hmSplitLimitTypeValues = splitLimitTypeValues(mMatcher.group(1).trim());
				String sOperator1 = (String) hmSplitLimitTypeValues.get("operator");
				String sValue1 = (String) hmSplitLimitTypeValues.get("value");

				HashMap<String, String> hmFilter = new HashMap<String, String>();
				hmFilter.put("operator1", sOperator1);
				hmFilter.put("value1", sValue1);

				if( dsSpecValues.findRow(hmFilter) == -1 ){
					int iNewRow = dsSpecValues.addRow();
					dsSpecValues.setString(iNewRow, "limittypeid", sLimitTypeId);
					dsSpecValues.setString(iNewRow, "operator1", sOperator1);
					dsSpecValues.setString(iNewRow, "value1", sValue1);
				}

			}

		}

		if( Logger.isDebugEnabled() ){
			dsSpecValues.showData();
			Logger.logDebug("SpecInfo", "dsSpecValues:");
		}

		return dsSpecValues;

	}

	public static HashMap<String, String> splitLimitTypeValues(String sLimitTypeValues){

		HashMap<String, String> hmSplitLimitTypeValues = new HashMap<String, String>();

		Pattern pPattern = Pattern.compile("(>=)(.*)");
		Matcher mMatcher = pPattern.matcher(sLimitTypeValues);
		if( !mMatcher.matches() ){
			pPattern = Pattern.compile("(<=)(.*)");
			mMatcher = pPattern.matcher(sLimitTypeValues);
		}
		if( !mMatcher.matches() ){
			pPattern = Pattern.compile("(>)(.*)");
			mMatcher = pPattern.matcher(sLimitTypeValues);
		}
		if( !mMatcher.matches() ){
			pPattern = Pattern.compile("(<)(.*)");
			mMatcher = pPattern.matcher(sLimitTypeValues);
		}
		if( !mMatcher.matches() ){
			pPattern = Pattern.compile("(=)(.*)");
			mMatcher = pPattern.matcher(sLimitTypeValues);
		}
		if( !mMatcher.matches() ){
			pPattern = Pattern.compile("(In)(.*)");
			mMatcher = pPattern.matcher(sLimitTypeValues);
		}
		if( !mMatcher.matches() ){
			pPattern = Pattern.compile("(NotIn)(.*)");
			mMatcher = pPattern.matcher(sLimitTypeValues);
		}
		if( !mMatcher.matches() )
			return hmSplitLimitTypeValues;

		hmSplitLimitTypeValues.put("operator", mMatcher.group(1).trim());
		hmSplitLimitTypeValues.put("value", mMatcher.group(2).trim());

		return hmSplitLimitTypeValues;

	}

	@SuppressWarnings("unchecked")
	public static HashMap<String, String> getMinAndMax(ArrayList alStringValues){

		ArrayList<Double> alDoubleValue = new ArrayList<Double>();
		HashMap<String, String> hmMinAndMax = new HashMap<String, String>();
		hmMinAndMax.put("max", "");
		hmMinAndMax.put("min", "");

		try{
			for(int i=0; i<alStringValues.size(); i++)
				alDoubleValue.add( new Double( (String) alStringValues.get(i)) );
			int iMaxValue = alDoubleValue.indexOf( Collections.max(alDoubleValue) );
			int iMinValue = alDoubleValue.indexOf( Collections.min(alDoubleValue) );
			hmMinAndMax.put("max", (String) alStringValues.get(iMaxValue));
			hmMinAndMax.put("min", (String) alStringValues.get(iMinValue));
			return hmMinAndMax;
		}
		catch(Exception e){
			Collections.sort(alStringValues);
			hmMinAndMax.put("min", (String) alStringValues.get(0));
			Collections.sort(alStringValues, Collections.reverseOrder());
			hmMinAndMax.put("max", (String) alStringValues.get(0));
			return hmMinAndMax;
		}

	}

	public static String displayLocalFinishProduct(String sbSpecText){

		DataSet dsSpecValues = splitSpecValues(sbSpecText);

		HashMap<String, String> hmFilter = new HashMap<String, String>();
		hmFilter.put("limittypeid", "TM SPEC");
		DataSet dsOnlyTPSpec = dsSpecValues.getFilteredDataSet(hmFilter);

		StringBuffer sbTextSpec = new StringBuffer();

		if( dsOnlyTPSpec.getRowCount() == dsSpecValues.getRowCount() ){

			//ONLY Limit Type TM SPEC
			int iTMSpecLine = dsSpecValues.findRow("limittypeid=TM SPEC");
			sbTextSpec.append(dsSpecValues.getString(iTMSpecLine, "operator1", ""));
			sbTextSpec.append(dsSpecValues.getString(iTMSpecLine, "value1", ""));
			if( !dsSpecValues.getString(iTMSpecLine, "operator2", "").equals("") ){
				sbTextSpec.append("-");
				sbTextSpec.append(dsSpecValues.getString(iTMSpecLine, "operator2", ""));
				sbTextSpec.append(dsSpecValues.getString(iTMSpecLine, "value2", ""));
			}

		}

		else{

			//Other Limit Type than TM SPEC
			ArrayList<String> alStringValues = new ArrayList<String>();
			for(int i=0; i<dsSpecValues.getRowCount(); i++){
				String sLimitTypeId = dsSpecValues.getString(i, "limittypeid", "");
				if( sLimitTypeId.equalsIgnoreCase("TM SPEC") || sLimitTypeId.equalsIgnoreCase("TOLERANCE SPEC") ){
					String sValue1 = dsSpecValues.getString(i, "value1", "");
					String sValue2 = dsSpecValues.getString(i, "value2", "");
					if( !sValue1.equals("") )
						alStringValues.add(sValue1);
					if( !sValue2.equals("") )
						alStringValues.add(sValue2);
				}
			}

			if( alStringValues.size() != 0 ){
				HashMap<String, String> hmBornes = getMinAndMax(alStringValues);
				if( ! ( (String) hmBornes.get("min") ).equalsIgnoreCase( (String) hmBornes.get("max") ) ){
					sbTextSpec.append(hmBornes.get("min"));
					sbTextSpec.append("-");
					sbTextSpec.append(hmBornes.get("max"));
				}
				else{
					HashMap<String, String> hmFilter2 = new HashMap<String, String>();
					hmFilter2.put("limittypeid", "TOLERANCE SPEC");
					hmFilter2.put("value1", (String) hmBornes.get("min"));
					int iNoLine = dsSpecValues.findRow(hmFilter2);
					if( iNoLine != -1 )
						sbTextSpec.append(dsSpecValues.getString(iNoLine, "operator1", ""));
					hmFilter2.put("limittypeid", "TM SPEC");
					iNoLine = dsSpecValues.findRow(hmFilter2);
					if( iNoLine != -1 )
						sbTextSpec.append(dsSpecValues.getString(iNoLine, "operator1", ""));
					sbTextSpec.append(hmBornes.get("min"));
				}
			}

		}

		return sbTextSpec.toString();

	}

	public static String getMinLimitType(String sbSpecText, String sLimitTypeId){

		DataSet dsSpecValues = splitSpecValues(sbSpecText);

		HashMap<String, String> hmFilter = new HashMap<String, String>();
		hmFilter.put("limittypeid", sLimitTypeId);
		DataSet dsOnlyTMSpec = dsSpecValues.getFilteredDataSet(hmFilter);

		StringBuffer sbTextSpec = new StringBuffer();

		ArrayList<String> alStringValues = new ArrayList<String>();
		for(int i=0; i<dsOnlyTMSpec.getRowCount(); i++){
			String sValue1 = dsOnlyTMSpec.getString(i, "value1", "");
			String sValue2 = dsOnlyTMSpec.getString(i, "value2", "");
			if( !sValue1.equals("") )
				alStringValues.add(sValue1);
			if( !sValue2.equals("") )
				alStringValues.add(sValue2);
		}

		if( alStringValues.size() != 0 ){
			HashMap<String, String> hmBornes = getMinAndMax(alStringValues);
			sbTextSpec.append(hmBornes.get("min"));
		}

		return sbTextSpec.toString();

	}

	public static String getMaxLimitType(String sbSpecText, String sLimitTypeId){

		DataSet dsSpecValues = splitSpecValues(sbSpecText);

		HashMap<String, String> hmFilter = new HashMap<String, String>();
		hmFilter.put("limittypeid", sLimitTypeId);
		DataSet dsOnlyTMSpec = dsSpecValues.getFilteredDataSet(hmFilter);

		StringBuffer sbTextSpec = new StringBuffer();

		ArrayList<String> alStringValues = new ArrayList<String>();
		for(int i=0; i<dsOnlyTMSpec.getRowCount(); i++){
			String sValue1 = dsOnlyTMSpec.getString(i, "value1", "");
			String sValue2 = dsOnlyTMSpec.getString(i, "value2", "");
			if( !sValue1.equals("") )
				alStringValues.add(sValue1);
			if( !sValue2.equals("") )
				alStringValues.add(sValue2);
		}

		if( alStringValues.size() != 0 ){
			HashMap<String, String> hmBornes = getMinAndMax(alStringValues);
			sbTextSpec.append(hmBornes.get("max"));
		}

		return sbTextSpec.toString();

	}

	public static String getFirstLimitTypeOperator(String sbSpecText, String sLimitTypeId){

		DataSet dsSpecValues = splitSpecValues(sbSpecText);

		HashMap<String, String> hmFilter = new HashMap<String, String>();
		hmFilter.put("limittypeid", sLimitTypeId);
		DataSet dsOnlyTMSpec = dsSpecValues.getFilteredDataSet(hmFilter);

		StringBuffer sbTextSpec = new StringBuffer();
		if( dsOnlyTMSpec.getRowCount() > 0)
			sbTextSpec.append(dsOnlyTMSpec.getString(0, "operator1", ""));

		return sbTextSpec.toString();

	}

	public static String displayRawPackageMaterial(String sbSpecText){

		DataSet dsSpecValues = splitSpecValues(sbSpecText);
		StringBuffer sbTextSpec = new StringBuffer();

		HashMap<String, String> hmFilter = new HashMap<String, String>();
		hmFilter.put("limittypeid", "OUT OF SPEC");
		DataSet dsOUTOFSPEC = dsSpecValues.getFilteredDataSet(hmFilter);

		if( dsOUTOFSPEC.getRowCount() == 1 ){
			//1 Limittypes OUT OF SPEC
			int iTMSpecLine = dsSpecValues.findRow("limittypeid=TM SPEC");
			if( iTMSpecLine != -1 ){
				sbTextSpec.append(dsSpecValues.getString(iTMSpecLine, "operator1", ""));
				sbTextSpec.append(dsSpecValues.getString(iTMSpecLine, "value1", ""));
			}
		}

		else if( dsOUTOFSPEC.getRowCount() == 2 ){
			ArrayList<String> alStringValues = new ArrayList<String>();
			//2 Limit Types OUT OF SPEC
			for(int i=0; i<dsOUTOFSPEC.getRowCount(); i++){
				String sValue1 = dsOUTOFSPEC.getString(i, "value1", "");
				String sValue2 = dsOUTOFSPEC.getString(i, "value2", "");
				if( !sValue1.equals("") )
					alStringValues.add(sValue1);
				if( !sValue2.equals("") )
					alStringValues.add(sValue2);
			}
			if( alStringValues.size() != 0 ){
				HashMap<String, String> hmBornes = getMinAndMax(alStringValues);
				sbTextSpec.append(hmBornes.get("min"));
				sbTextSpec.append("-");
				sbTextSpec.append(hmBornes.get("max"));
			}
		}

		return sbTextSpec.toString();

	}

	public static String displayLimitType(String sbSpecText, String sLimitTypeId){

		StringBuffer sbTextSpec = new StringBuffer();

		String sMinTMSPEC = getMinLimitType(sbSpecText, sLimitTypeId);
		String sMaxTMSpec = getMaxLimitType(sbSpecText, sLimitTypeId);

		sbTextSpec.append(sMinTMSPEC);
		if( !sMaxTMSpec.equals("") && !sMaxTMSpec.equals(sMinTMSPEC)){
			sbTextSpec.append("-");
			sbTextSpec.append(sMaxTMSpec);
		}

		return sbTextSpec.toString();

	}

	public static String displayLimitType2(String sbSpecText, String sLimitTypeId){

		StringBuffer sbTextSpec = new StringBuffer();

		String sMinTMSPEC = getMinLimitType(sbSpecText, sLimitTypeId);
		String sMaxTMSpec = getMaxLimitType(sbSpecText, sLimitTypeId);
		String sOperator1 = getFirstLimitTypeOperator(sbSpecText, sLimitTypeId);

		System.out.println("sOperator1 = " +sOperator1);
		System.out.println("sMinTMSPEC = " +sMinTMSPEC);

		if( !sMaxTMSpec.equals("") && !sMaxTMSpec.equals(sMinTMSPEC)){
			sbTextSpec.append(sMinTMSPEC);
			sbTextSpec.append("-");
			sbTextSpec.append(sMaxTMSpec);
		}
		else{
			sbTextSpec.append(sOperator1);
			sbTextSpec.append(" ");
			sbTextSpec.append(sMinTMSPEC);
		}

		return sbTextSpec.toString();

	}

	public static String displayLegalLowerSpec(String sbSpecText){

		DataSet dsSpecValues = splitSpecValues(sbSpecText);

		StringBuffer sbTextSpec = new StringBuffer();

		ArrayList<String> alStringValues = new ArrayList<String>();
		for(int i=0; i<dsSpecValues.getRowCount(); i++){
			String sLimitTypeId = dsSpecValues.getString(i, "limittypeid", "");
			if( sLimitTypeId.equalsIgnoreCase("TM SPEC") || sLimitTypeId.equalsIgnoreCase("WARNING SPEC")
					|| sLimitTypeId.equalsIgnoreCase("TOLERANCE SPEC")){
				String sValue1 = dsSpecValues.getString(i, "value1", "");
				String sValue2 = dsSpecValues.getString(i, "value2", "");
				if( !sValue1.equals("") )
					alStringValues.add(sValue1);
				if( !sValue2.equals("") )
					alStringValues.add(sValue2);
			}
		}

		if( alStringValues.size() != 0 ){
			HashMap<String, String> hmBornes = getMinAndMax(alStringValues);
			sbTextSpec.append(hmBornes.get("min"));
		}

		return sbTextSpec.toString();

	}

	public static String displayLegalUpperSpec(String sbSpecText){

		DataSet dsSpecValues = splitSpecValues(sbSpecText);

		StringBuffer sbTextSpec = new StringBuffer();

		ArrayList<String> alStringValues = new ArrayList<String>();
		for(int i=0; i<dsSpecValues.getRowCount(); i++){
			String sLimitTypeId = dsSpecValues.getString(i, "limittypeid", "");
			if( sLimitTypeId.equalsIgnoreCase("TM SPEC") || sLimitTypeId.equalsIgnoreCase("WARNING SPEC")
					|| sLimitTypeId.equalsIgnoreCase("TOLERANCE SPEC")){
				String sValue1 = dsSpecValues.getString(i, "value1", "");
				String sValue2 = dsSpecValues.getString(i, "value2", "");
				if( !sValue1.equals("") )
					alStringValues.add(sValue1);
				if( !sValue2.equals("") )
					alStringValues.add(sValue2);
			}
		}

		if( alStringValues.size() != 0 ){
			HashMap<String, String> hmBornes = getMinAndMax(alStringValues);
			sbTextSpec.append(hmBornes.get("max"));
		}

		return sbTextSpec.toString();

	}

}

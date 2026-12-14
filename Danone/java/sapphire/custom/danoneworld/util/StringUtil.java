package sapphire.custom.danoneworld.util;

import sapphire.util.DataSet;

public class StringUtil extends sapphire.util.StringUtil{

	public static final String trimSemiColon(Object input){

		String inputToString  = "";

		if(input != null){

			inputToString = input.toString();

			if(inputToString.length()  == 0)
				inputToString = "";

			if(inputToString.endsWith(";")){
				inputToString = inputToString.substring(0, inputToString.length()-1);
			}
			if(inputToString.startsWith(";")){
				inputToString = inputToString.substring(1);
			}
		}
		else
			inputToString = "";

		return inputToString;
	}

	/**
	 * Concat String values by calling Object.toString()
	 * @param iLength Length of the initial StringBuilder to create
	 * @param objects to concat values from
	 */
	static public String concat(int iLength, Object ... objects){
		StringBuilder sb = new StringBuilder(iLength);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				sb.append("NULL");
			else if (objects[i] instanceof DataSet)
				if (((DataSet) objects[i]).getRowCount() == 0)
					sb.append("No row returned from the DataSet.");
				else
					sb.append('\n').append(objects[i].toString());
			else
				sb.append(objects[i].toString());
		}
		return sb.toString();
	}

	/**
	 * Concat String values by calling Object.toString()
	 * @param objects to concat values from
	 */
	static public String concat(Object... objects){
		int iSize = 0;
		for(Object o : objects){
			if(o != null)
				iSize += o.toString().length();
		}
		return concat(iSize, objects);
	}

}

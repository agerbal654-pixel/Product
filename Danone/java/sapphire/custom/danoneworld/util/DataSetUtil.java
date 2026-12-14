package sapphire.custom.danoneworld.util;

import java.util.HashMap;

import sapphire.util.DataSet;

public class DataSetUtil {
	public static int customFind(DataSet ds, HashMap<String, String> values){

		int row = -1;
		boolean allFound;
		for (int i = 0; i < ds.getRowCount(); i++){
			allFound = true;
			for (String key : values.keySet()){
				if(!values.get(key).equals(ds.getValue(i, key))){
					allFound = false;
					break;
				}
			}
			if(allFound){
				row = i;
				break;
			}
		}


		return row;
	}

}

package sapphire.custom.danoneworld.jasperreport;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;


public class ResultFormat {

	@SuppressWarnings("unchecked")
	public static String formatResultWithNoDuplicates(String result){

		List<String> arrayL = new ArrayList();

		if(result==null || "".equals(result)){
             return "";
        }

    	String s = "";
    	for (int i = 1; i < result.split("-").length; i++) {
			s = result.split("-")[i];
			arrayL.add(s);
		}

        Set<String> mySet = new HashSet<String>(arrayL);

        List<String> arrayL2 = new ArrayList<String>(mySet);
        Collections.sort(arrayL2);

        String resultToDisplay = result.split("-")[0]
                         + " (" + arrayL2.toString().replaceAll(",", " -")
                         	.replaceAll("\\[", "")
                         	.replaceAll("\\]", "")
                         + ")";
        return resultToDisplay;

	}

}

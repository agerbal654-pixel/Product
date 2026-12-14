package sapphire.custom.danoneworld;


/**
*
* <p>Title:Replace</p>
* <p>Description: Remplace une chaîne de caractères initial en une autre (par exemple : ; remplacé par ',')</p>
* <p>Copyright: Copyright (c) </p>
* <p>Company: Spectralims</p>
* @author David Gonçalves
* @version 1.0
*/

public class Replace extends sapphire.action.BaseAction {

	public int processAction(String actionid, String actionversionid,
			java.util.HashMap properties){

		int rc = SUCCESS;

		String str =(String)properties.get("str");

		String newstr =str.replaceAll((String)properties.get("target"),
				(String)properties.get("replace"));

		properties.put("newstr",newstr);

		return rc;
	}
}

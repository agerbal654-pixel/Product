// FrontEnd Plus GUI for JAD
// DeCompiled : SQLRequest.class

package sapphire.custom.danoneworld;

import java.util.HashMap;
import java.util.regex.*;
import sapphire.SapphireException;
import sapphire.action.BaseAction;

public class SQLRequest2 extends BaseAction
{
    public SQLRequest2()
    { }

    public int processAction(String actionid, String actionversionid, HashMap properties)
    {
        int rc = SUCCESS;
        try
        {
            String SQL = properties.get("sql").toString();
            String Def = properties.get("default").toString();
            for(int k = 1; properties.get("keyid".concat(String.valueOf(k))) != null; k++) {            	
            	String Param = "'"+(properties.get("keyid".concat(String.valueOf(k))).toString()).replaceAll(";", "','")+"'";
            	String ReplStr = SQLRequest2.quote("_P" + String.valueOf(k) + "_");
            	if (Pattern.matches(".*"+ReplStr+".*", (CharSequence)SQL))
            		this.logTrace("DBG> SQLRequest : Pattern \"_P1_\" found in ["+SQL+"]");  
            	else 
            		this.logTrace("DBG> SQLRequest : Pattern \"_P1_\" not found in "+SQL+"]"); 
            	SQL = SQL.replaceAll(ReplStr, Param);            	            
            }
            this.logTrace("INFO> SQLRequest : SQL = " + SQL);
            String Resultat = "";
            super.database.createResultSet(SQL);
            String ColonneName = super.database.getColumnName(1);
            int count = 0;
            do {
                if(!super.database.getNext())
                    break;
                if(super.database.getString(ColonneName) != null)
                    if(count == 0) {
                        Resultat = super.database.getString(ColonneName);
                        count++;
                    } else {
                        Resultat = Resultat + ";" + super.database.getString(ColonneName);
                        count++;
                    }
            } while(true);
            
            if (Def != null && Def.length() > 0 && count == 0)
            	properties.put("result", Def);
        	else
        		properties.put("result", Resultat);
            
            this.logTrace("INFO> SQLRequest : Result [" + Resultat + "] - Count [" + count + "]");
        }
        catch(SapphireException e)
        {
           setError("SQLRequest Action Exception in createResultSet: ".concat(String.valueOf(String.valueOf(e.getMessage()))));
           rc = FAILURE;
        }
        return rc;
    }
    public final static String quote(String s) {
        int slashEIndex = s.indexOf("\\E");
        if (slashEIndex == -1)
            return "\\Q" + s + "\\E";
        StringBuffer sb = new StringBuffer(s.length() * 2);
        sb.append("\\Q");
        slashEIndex = 0;
        int current = 0;
        while ((slashEIndex = s.indexOf("\\E", current)) != -1) {
            sb.append(s.substring(current, slashEIndex));
            current = slashEIndex + 2;
            sb.append("\\E\\\\E\\Q");
        }
        sb.append(s.substring(current, s.length()));
        sb.append("\\E");
        return sb.toString();
    }    
}

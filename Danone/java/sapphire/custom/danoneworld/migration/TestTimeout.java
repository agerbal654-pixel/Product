package sapphire.custom.danoneworld.migration;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class TestTimeout extends BaseAction {
	
    /**
     * @param actionProps
     * @throws SapphireException
     */
    
	public void processAction(PropertyList actionProps) throws SapphireException {
		
		Logger.logInfo("TestTimeout"," Action TestTimeout START... ");
		
		try {
			Thread.sleep(3900000);	//1 h et 5 mn
		}
		catch(InterruptedException ex) {
		    Thread.currentThread().interrupt();
		}
        catch (Exception e) {
        	Logger.logError("TestTimeout", e.toString());   
        	throw new SapphireException(e.toString());
        }
				
        Logger.logInfo("TestTimeout"," Action TestTimeout END.");
        
    }
	
}

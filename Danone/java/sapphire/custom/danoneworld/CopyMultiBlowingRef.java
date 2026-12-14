package sapphire.custom.danoneworld;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.xml.PropertyList;

public class CopyMultiBlowingRef extends BaseAction{

    QueryProcessor qp;
    ActionProcessor ap;

    public void processAction(PropertyList props) throws ActionException {

        qp = getQueryProcessor();
        ap = getActionProcessor();

        String sdcid = (String)props.get("sdcid");
        String templateid = (String)props.get("templateid");
        String [] listOfTemplates = templateid.split(";");

        ActionBlock ab = new ActionBlock();

		for (int i=0; i < listOfTemplates.length; i++){

			String ActionName = new StringBuilder("AddBlowingRef").append(i).toString();

            ab.setAction(ActionName, "AddSDI", "1");
            ab.setActionProperty(ActionName, "sdcid", sdcid);
            ab.setActionProperty(ActionName, "templateid", listOfTemplates[i]);

		}

		if (ab.getActionCount() >0) {
			try{
				ap.processActionBlock(ab);
			} catch (ActionException e) {
				setError("CopyMultiBlowingRef", "FAILURE", e.getMessage());
			}
		}

    }

}
package sapphire.custom.danoneworld;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;

public class CopyMultiInjectionRef extends BaseAction{

    QueryProcessor qp;
    ActionProcessor ap;

    public void processAction(PropertyList props) throws ActionException {

        qp = getQueryProcessor();
        ap = getActionProcessor();

        String sdcid = (String)props.get("sdcid");
        String templateid = (String)props.get("templateid");
        String [] listOfTemplates = templateid.split(";");

        info("templateid: " + templateid);

        ActionBlock ab2 = new ActionBlock();

        for (int i=0; i < listOfTemplates.length; i++){

        	ActionBlock ab1 = new ActionBlock();
			String actionName = new StringBuilder("AddInjectionRef").append(i).toString();

            ab1.setAction(actionName, "AddSDI", "1");
            ab1.setActionProperty(actionName, "sdcid", sdcid);
            ab1.setActionProperty(actionName, "templateid", listOfTemplates[i]);

            ap.processActionBlock(ab1);

            String newInjectionRef = ab1.getActionProperty(actionName, "newkeyid1");

            DataSet dsMaterial = qp.getSqlDataSet(
					            		new StringBuilder("SELECT irm.u_injrfmaterialid, irm.injectionrefid ")
							            		.append("FROM u_injrfmaterial irm ")
							            		.append("WHERE irm.injectionrefid = '")
							            		.append(listOfTemplates[i]).append("' ").toString());

            dsMaterial.showData();

            if(dsMaterial.getRowCount() != 0)
            {

                for(int j = 0; j < dsMaterial.getRowCount(); j++)
                {
                    String ActionName = new StringBuilder("AddMaterial").append(j).toString();
                    ab2.setAction(ActionName, "AddSDI", "1");
                    ab2.setActionProperty(ActionName, "sdcid", "InjRfMaterial");
                    ab2.setActionProperty(ActionName, "templateid", dsMaterial.getValue(j, "u_injrfmaterialid", ""));
                    ab2.setActionProperty(ActionName, "injectionrefid", newInjectionRef);
                }

            }

		}


        if (ab2.getActionCount() > 0) {
			try{
				ap.processActionBlock(ab2);
			} catch (ActionException e) {
				setError("CopyMultiInjectionRef", "FAILURE", e.getMessage());
			}
		}

    }

    final void info(String msg){
		logger.info(new StringBuilder("******* CUST-INFO : ").append(msg).toString());
	}

}
package sapphire.custom.danoneworld;

import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.xml.PropertyList;
import sapphire.SapphireException;
import sapphire.action.BaseAction;

public class TestIndirect extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		info("----------------- ACTION TestIndirect START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		String keyid1 = props.get("keyid1")==null?"":(String)props.get("keyid1");
		String specid = props.get("specid")==null?"":(String)props.get("specid");
		String specversion = props.get("specversionid")==null?"":(String)props.get("specversionid");


		try{
			String ActionName="test";
			ActionBlock ab=new ActionBlock();
			ab.setAction(ActionName, "AddSDI", "1");
			ab.setActionProperty(ActionName, "sdcid", "Sample");
			ab.setActionProperty(ActionName, "keyid1", keyid1);
			ap.processActionBlock(ab);

			String sNewKeyid1 = ab.getActionProperty("test", "newkeyid1");

			ActionName="test";
			ab=new ActionBlock();
			ab.setAction(ActionName, "AddSDISpec", "1");
			ab.setActionProperty(ActionName, "sdcid", "Sample");
			ab.setActionProperty(ActionName, "specid", specid);
			ab.setActionProperty(ActionName, "specversionid", specversion);
			ab.setActionProperty(ActionName, "keyid1", sNewKeyid1);
			ap.processActionBlock(ab);

		}
		catch(SapphireException e){
			exception(e);
		}

		info("----------------- ACTION TestIndirect END ----------------");
	}

	public void info(Object o){
		logger.info(new StringBuilder("******** CUST_INFO : ").append(o.toString()).toString());
	}

	public void exception(SapphireException e) throws SapphireException {
		info(e.getMessage());
		throw e;
	}

}

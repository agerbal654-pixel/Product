package sapphire.custom.danoneworld;


import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.xml.PropertyList;

public class ActiveSpecVersion extends BaseAction {

	QueryProcessor qp;
	ActionProcessor ap;

	public void processAction(PropertyList props) throws SapphireException{

		info("----------------- ACTION ActiveSpecVersion START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		String keyid1 = props.get("keyid1")==null?"":(String)props.get("keyid1");
		String keyid2 = props.get("keyid2")==null?"":(String)props.get("keyid2");

		if(keyid1.length()==0 || keyid2.length()==0){
			throw new SapphireException("Keyid(s) missing.");
		}

		if(keyid1.indexOf(';')>-1)keyid1 = keyid1.split(";")[0];

		try{
			String ActionName = "EditSpecStatus";
			ActionBlock ab=new ActionBlock();
			ab.setAction(ActionName, "SetSDIVersionStatus", "1");
			ab.setActionProperty(ActionName, "sdcid", "SpecSDC");
			ab.setActionProperty(ActionName, "keyid1", keyid1);
			ab.setActionProperty(ActionName, "keyid2", keyid2);
			ab.setActionProperty(ActionName, "versionstatus", "A");
			ab.setActionProperty(ActionName, "applylock", "Y");
			ap.processActionBlock(ab);
		}
		catch(Exception e){
			throw new SapphireException(e.getMessage());
		}

		info("----------------- ACTION ActiveSpecVersion END ----------------");
	}

	public void info(Object o){
		logger.info(new StringBuilder("******** CUST_INFO : ").append(o.toString()).toString());
	}

}

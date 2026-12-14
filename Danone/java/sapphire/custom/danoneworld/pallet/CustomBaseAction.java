package sapphire.custom.danoneworld.pallet;

import java.io.File;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.ConnectionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.custom.danoneworld.util.CustomLogUtil;
import sapphire.custom.danoneworld.util.StringUtil;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;


public abstract class CustomBaseAction extends BaseAction {

	protected ActionProcessor ap;
	protected QueryProcessor qp;
	protected PropertyList props;

	protected CustomBaseAction(ActionProcessor ap, QueryProcessor qp){

		if(ap != null) this.ap = ap;
		else this.ap = super.getActionProcessor();

		if(qp != null) this.qp = qp;
		else this.qp = super.getQueryProcessor();
	}

	@Override
	public void processAction(PropertyList properties) throws SapphireException {
		ap = super.getActionProcessor();
		qp = super.getQueryProcessor();
		this.props = properties;
		processAction();
	}

	public abstract void processAction() throws SapphireException;

	@SuppressWarnings("unused")
	public CustomBaseAction(){//Avoid creation of subclass with new
		super();
	}

	protected void info(Object... o) {
		CustomLogUtil.info(this.getClass().getSimpleName(), o);
	}

	protected void debug(Object... o) {
		CustomLogUtil.debug(this.getClass().getSimpleName(), o);
	}

	protected String concat(Object ... o){
		return StringUtil.concat(o);
	}

	protected ActionProcessor getActionProcessor(){
		return ap;
	}

	protected QueryProcessor getQueryProcessor(){
		return qp;
	}
	


}

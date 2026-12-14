package sapphire.custom.danoneworld.pallet;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class RemoveGradingValue extends BaseAction {

  private QueryProcessor qp;
  private ActionProcessor ap;
  PropertyList pl;

  @Override
  public void processAction(PropertyList props) throws SapphireException {
    qp = this.getQueryProcessor();
    ap = this.getActionProcessor();
    pl = props;

    lg(" RemoveGradingValue START ");
    lg(" pl == " + pl.toJSONString());


    PropertyList ple = new PropertyList();
    ple.setProperty("sdcid", "Pallet");
    ple.setProperty("keyid1", pl.getProperty("keyid1"));
    ple.setProperty("gradevalue", "");
    lg(" ple == " + ple.toJSONString());

    ap.processAction("EditSDI", "1", ple);



    lg(" RemoveGradingValue END ");
  }

  public void lg(String msg) {
    Logger.logInfo(" RemoveGradingValue.java ", msg);
  }
}

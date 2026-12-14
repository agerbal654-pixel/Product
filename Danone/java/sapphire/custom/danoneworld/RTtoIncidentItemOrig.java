package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class RTtoIncidentItemOrig extends BaseAction {

  private QueryProcessor qp;
  private ActionProcessor ap;
  PropertyList pl;

  @Override
  public void processAction(PropertyList props) throws SapphireException {
    qp = this.getQueryProcessor();
    ap = this.getActionProcessor();
    pl = props;

    lg(" RTtoIncidentItemOrigin.java START ");


    StringBuilder sbSQL = new StringBuilder("");
    sbSQL.append("SELECT rv.refvalueid as rid, ");
    sbSQL.append("  rv.refdisplayvalue as rdv ");
    sbSQL.append("FROM reftype rt ");
    sbSQL.append("INNER JOIN refvalue rv ");
    sbSQL.append("ON rt.reftypeid    = rv.reftypeid ");
    sbSQL.append("WHERE rt.reftypeid = 'IncidentItemOrigin'");
    DataSet dsSQL = qp.getSqlDataSet(sbSQL.toString());
    dsSQL.showData();


    for (int i = 0; i < dsSQL.getRowCount(); i++) {

      pl = new PropertyList();

      // remove special chars
      dsSQL.setString(i, "rid", dsSQL.getValue(i, "rid", "").replaceAll("[#&!\\?]", "_"));

      dsSQL.showData();

      pl.setProperty("sdcid", "IncItemOrigin");
      pl.setProperty("keyid1", dsSQL.getValue(i, "rid", ""));
      pl.setProperty("incitemorigindesc", dsSQL.getValue(i, "rdv", ""));
      ap.processAction("AddSDI", "1", pl);

    }

    lg(" RTtoIncidentItemOrigin.java END ");

  }

  public void lg(String msg) {
    Logger.logInfo(" RTtoIncidentItemOrigin.java ", msg);
  }
}

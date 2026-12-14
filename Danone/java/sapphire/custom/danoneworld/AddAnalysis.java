package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

import java.util.HashMap;

public class AddAnalysis extends BaseAction {

  private ActionProcessor ap;
  PropertyList pl;

  @Override
  public void processAction(PropertyList props) throws SapphireException {
    ap = this.getActionProcessor();
    pl = props;

    lg(" AddAnalysis.java START ");
    lg(" pl == " + pl.toJSONString());


    String[] Samples = pl.getProperty("keyid1").split(";", -1);
    String[] Labs = pl.getProperty("u_departmentid").split(";", -1);

    lg(" Labs.length == " + Labs.length);
    lg(" Samples.length == " + Samples.length);


    ActionBlock addDataSet = new ActionBlock();
    String actionName;
    for (int i = 0; i < Samples.length; i++) {
      String paramlistid="";
      String paramlistversionid="";
      String variantid="";
      String departmentid="";
      String relevant="";
      String relevant_conformity="";

      // multi lab = multi datasets
      String[] SampleLabs = Labs[i].split("<BR>");
      String[] paramlist = pl.getProperty("paramlistid").split(";");
      String[] plversion = pl.getProperty("paramlistversionid").split(";");
      String[] varient = pl.getProperty("variantid").split(";");
      for(int j=0;j<paramlist.length;j++) {
        for (String Lab : SampleLabs) {

          if (!paramlistid.isEmpty())
            paramlistid = paramlistid + ";";
          if (!paramlistversionid.isEmpty())
            paramlistversionid = paramlistversionid + ";";
          if (!variantid.isEmpty())
            variantid = variantid + ";";
          if (!departmentid.isEmpty())
            departmentid = departmentid + ";";
          if (!relevant.isEmpty())
            relevant = relevant + ";";
          if (!relevant_conformity.isEmpty())
            relevant_conformity = relevant_conformity + ";";

          paramlistid = paramlistid + paramlist[j];
          paramlistversionid = paramlistversionid + plversion[j];
          variantid = variantid + varient[j];
          departmentid = departmentid + Lab;
          relevant = relevant + "Y";
          relevant_conformity = relevant_conformity + "Y";

        }
      }
      actionName = "AddAnalyse"+i;
      HashMap<String, String> hmAddDataSet = new HashMap<String, String>();
      hmAddDataSet.put("sdcid","Sample");
      hmAddDataSet.put("keyid1",Samples[i]);
      hmAddDataSet.put("paramlistid",paramlistid);
      hmAddDataSet.put("paramlistversionid",paramlistversionid);
      hmAddDataSet.put("variantid",variantid);
      hmAddDataSet.put("propsmatch","N");
      hmAddDataSet.put("u_departmentid",departmentid);
      hmAddDataSet.put("u_relevant",relevant);
      hmAddDataSet.put("u_relevant_conformity",relevant_conformity);
      addDataSet.setAction(actionName,"AddDataSet","1",hmAddDataSet);
    }

    if(addDataSet.getActionCount()>0){
      Logger.logInfo("********CUSTOM INFO START process All AddDataSet ");
      ap.processActionBlock(addDataSet);
    }
    lg(" AddAnalysis.java END ");
  }

  public void lg(String msg) {
    Logger.logInfo(" AddAnalysis.java ", msg);
  }
}

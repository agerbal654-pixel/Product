package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class Instrument extends BaseSDCRules {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;

    public void postAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{

        info("----------------- RULES postAdd ON INSTRUMENT START ----------------");

        ap = this.getActionProcessor();
        qp = this.getQueryProcessor();

        //Get Primary info
        DataSet dsPrimary = sdidata.getDataset("primary");
        info("DataSet Primary : ");
        dsPrimary.showData();

        ActionBlock ab = new ActionBlock();
        for(int i=0;i<dsPrimary.getRowCount();i++){

            String sEquipmentId = dsPrimary.getValue(i, "instrumentid", "");
            String sStatus = dsPrimary.getValue(i, "u_status", "");
            //String sInitialDate = dsPrimary.getValue(i, "u_initialdate", "N");

            if(sStatus.length()!=0){
                String an = new StringBuilder("AddHV").append(i).toString();
                ab.setAction(an, "AddSDI", "1");
                ab.setActionProperty(an, "sdcid", "HistoricValue");
                ab.setActionProperty(an, "u_sdcid", "Instrument");
                ab.setActionProperty(an, "u_keyid1", sEquipmentId);
                ab.setActionProperty(an, "infocode", "Status");
                ab.setActionProperty(an, "value", sStatus);
                ab.setActionProperty(an, "begindate", "N");
            }
        }
        if( ab.getActionCount() > 0 )
        	ap.processActionBlock(ab);

        info("----------------- RULES postAdd ON INSTRUMENT END ----------------");

    }

    public void preEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{

        info("----------------- RULES preEdit ON INSTRUMENT START ----------------");


        ap = this.getActionProcessor();
        qp = this.getQueryProcessor();

        //Get Primary info
        DataSet dsPrimary = sdidata.getDataset("primary");
        info("DataSet Primary : ");
        dsPrimary.showData();


        try{
            ActionBlock ab = new ActionBlock();
            for(int i=0;i<dsPrimary.getRowCount();i++){

                String sEquipmentId = dsPrimary.getValue(i, "instrumentid", "");
                String sStatus = dsPrimary.getValue(i, "u_status", "");
                //String sInitialDate = dsPrimary.getValue(i, "u_initialdate", "N");

                if(hasPrimaryValueChanged(dsPrimary, i, "u_status")){

                    String sOldStatus = getOldPrimaryValue(dsPrimary, i, "u_status");

                    //Get information about previous historical value
                    DataSet dsRetrieved=qp.getSqlDataSet(
                            new StringBuilder("SELECT u_historicvalueid , value, enddate ")
                            .append("FROM u_historicvalue ")
                            .append("WHERE u_sdcid = 'Instrument' ")
                            .append("AND u_keyid1 = '").append(sEquipmentId).append("' ")
                            .append("AND infocode = 'Status' ")
                            .append("AND value='").append(sOldStatus).append("' ")
                            .append("AND sysenddate IS NULL ")
                            .append("ORDER BY createdt DESC").toString());
                    info("DataSet of Historical Values retrieved : ");
                    dsRetrieved.showData();

                    String Endate = dsRetrieved.getValue(0,"enddate");

                    if(dsRetrieved.getRowCount()>0){

                        String ActionName = new StringBuilder("EditHV").append(i).toString();
                        ab.setAction(ActionName, "EditSDI", "1");
                        ab.setActionProperty(ActionName, "sdcid", "HistoricValue");
                        ab.setActionProperty(ActionName, "keyid1", dsRetrieved.getValue(0, "u_historicvalueid", ""));
                        ab.setActionProperty(ActionName, "sysenddate", "N");
                        if (Endate.equals("")){ab.setActionProperty(ActionName, "enddate","N");}
                    }

                    String ActionName2 = new StringBuilder("AddHV").append(i).toString();
                    ab.setAction(ActionName2, "AddSDI", "1");
                    ab.setActionProperty(ActionName2, "sdcid", "HistoricValue");
                    ab.setActionProperty(ActionName2, "u_sdcid", "Instrument");
                    ab.setActionProperty(ActionName2, "u_keyid1", sEquipmentId);
                    ab.setActionProperty(ActionName2, "infocode", "Status");
                    ab.setActionProperty(ActionName2, "value", sStatus);
                    ab.setActionProperty(ActionName2, "begindate", "N");
                }
            }
            ap.processActionBlock(ab);
        }
        catch(ActionException ae){
            exception(ae);
        }


        info("----------------- RULES preEdit ON INSTRUMENT END ----------------");
    }

    final void error(String msg) throws SapphireException {
        info(msg);
        throw new SapphireException(msg);

    }

    final void exception(Exception e) throws SapphireException {
        info(e.getMessage());
        e.printStackTrace();
        throw new SapphireException(e.getMessage());
    }

    /**
     * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
     * @param String msg le message
     */
    final void info(String msg) {
        logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
    }

    public boolean requiresBeforeEditImage() {
        return true;
    }

}

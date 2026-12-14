package sapphire.custom.danoneworld;

import java.util.HashMap;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;

public class BatchFinalDecision extends BaseAction {

    QueryProcessor qp;
    ActionProcessor ap;

    @Override
    @SuppressWarnings("unchecked")
    public int processAction(String actionid, String actionversionid, HashMap properties) {

        message("----------------- ACTION BatchFinalDecision START ----------------");
        lg("pl == " + properties.toString());
        lg(" pl Keys == " + properties.keySet().toString());
        lg(" pl values == " + properties.values().toString());

        ap = this.getActionProcessor();
        qp = this.getQueryProcessor();
        String batchid = properties.get("keyid1") == null ? "" : (String) properties.get("keyid1");
        String status = properties.get("status") == null ? "" : (String) properties.get("status");
        String manual = properties.get("manual") == null ? "" : (String) properties.get("manual");
        String sAuditreason = properties.get("auditreason") == null ? "" : (String) properties.get("auditreason");
        Logger.logInfo("******** " + status + " ********");


        if (batchid.length() == 0) {
            error("Unable to get Batch Id.");
            return FAILURE;
        }

        /* By IA - 13/01/2016 */
        if (manual.equals("Y")) {

            lg("status ==" + status);

            String[] Status = status.split(";", -1);

            HashMap<String, String> hmAD = new HashMap<String, String>();

            for (int i = 0; i < Status.length; i++) {
                hmAD.put(Status[i], "0");
            }

            lg(" hmAD == " + hmAD.toString());


            lg(" Just Keys == " + hmAD.keySet().toString());
            lg(" Just values == " + hmAD.values().toString());
            if (hmAD.keySet().size() == 1 && hmAD.keySet().contains(Status[0]) && Status[0].equals("AD")) {
                // All Selected Batches are Awaiting Decision

                String[] Batches = batchid.split(";", -1);
                for (int i = 0; i < Batches.length; i++) {

                    try {
                        String ActionName = "EditBatchStatus";
                        ActionBlock ab = new ActionBlock();
                        ab.setAction(ActionName, "EditSDI", "1");
                        ab.setActionProperty(ActionName, "sdcid", "Batch");
                        ab.setActionProperty(ActionName, "keyid1", Batches[i]);
                        ab.setActionProperty(ActionName, "batchstatus", "A");
                        ab.setActionProperty(ActionName, "U_DECISION_BY", connectionInfo.getSysuserId());
                        ab.setActionProperty(ActionName, "U_DECISION_DATE", "N");
                        if (!sAuditreason.equals("")) {
                            ab.setActionProperty(ActionName, "auditreason", sAuditreason);
                        }
                        ap.processActionBlock(ab);

                    } catch (ActionException ae) {
                        exception(ae);
                        return FAILURE;
                    }

                }

            } else {
                error("You can't manually approve Batches with status other than 'Awaiting Decision' ");
                return FAILURE;
            }
            return SUCCESS;
        }
        /**/

    /*String sWhere = "";
    if (status.equals("AWD") || status.equals("R") || status.equals("AWC")) {
      sWhere = " ('AD', 'PA') ";
    } else if (status.equals("PA")) {
      sWhere = " ('IP','AD') ";
    }*/

        //Added by sudiptab on 07.09.2022
    /*String sWhere = "(";
    String[] Status = status.split(";", -1);
    for (int i = 0; i < Status.length; i++) {
      if (Status[i].equalsIgnoreCase("AWD") || status.equalsIgnoreCase("R") || status.equalsIgnoreCase("AWC")) {
        sWhere += "'AD','PA',";
      } else if (status.equalsIgnoreCase("PA")) {
        sWhere = "'IP','AD',";
      }
    }
    sWhere = sWhere.substring(0, sWhere.length()-1)+")";*/

        //Added by sudiptab on 13.10.2022
        String sWhere = "";
        String[] Status = status.split(";", -1);
        boolean bAWDRAWCFlag = false;
        boolean bPAFlag = false;
        for (int i = 0; i < Status.length; i++) {
            if (Status[i].equalsIgnoreCase("AWD") || Status[i].equalsIgnoreCase("R") || Status[i].equalsIgnoreCase("AWC")) {
                bAWDRAWCFlag = true;
            } else if (Status[i].equalsIgnoreCase("PA")) {
                bPAFlag = true;
            }

            if (bAWDRAWCFlag && !bPAFlag) {
                sWhere = "('AD','PA')";
            } else if (bPAFlag && !bAWDRAWCFlag) {
                sWhere = "('IP','AD')";
            } else if (bPAFlag && bAWDRAWCFlag) {
                error(new StringBuilder("You cant change the status of batch to Partial Approved if you change others batches to status Approved with Derogation or Rejected or Approved with Constraint").toString());
                return FAILURE;
            } else if (!bPAFlag && !bAWDRAWCFlag) {
                sWhere = "('AD')";
            }
        }
        if (sWhere.equals("")) {
            error(new StringBuilder("Can't verify the status of selected batch(s). Please contact Administrator.").toString());
            return FAILURE;
        }
        logger.debug("BatchFinalDecision (Acyion) sWhere = " + sWhere);
        DataSet dsBatchStatus =
                qp.getSqlDataSet(new StringBuilder("SELECT batchstatus ").append("FROM s_batch ").append("WHERE s_batchid IN ('").append(
                        batchid.replaceAll(";", "','")).append("') ").append("AND batchstatus NOT IN ").append(sWhere).toString());

        String fullTextStatus = "";
    /*if (sWhere.equals(" ('AD', 'PA') "))
      fullTextStatus = "Awaiting Decision, Partially Approved";
    else if (sWhere.equals(" ('IP','AD') "))
      fullTextStatus = "InProgress, Awaiting Decision";*/

        //Added by sudiptab on 07.09.2022
        if (sWhere.equals("('AD','PA')"))
            fullTextStatus = "Awaiting Decision, Partially Approved";
        else if (sWhere.equals("('IP','AD')"))
            fullTextStatus = "InProgress, Awaiting Decision";

        if (dsBatchStatus.getRowCount() > 0) {
            error(new StringBuilder("One or more batch don't have the required status <cite>").append(fullTextStatus).append("</cite>.").toString());
            return FAILURE;
        }

        String decision_by = "";
        String decision_date = "";
        for (int i = 0; i < Status.length; i++) {
            decision_by += ";" + connectionInfo.getSysuserId();
            decision_date += ";N";
        }
        decision_by = decision_by.substring(1);
        decision_date = decision_date.substring(1);

        try {
            String ActionName = "EditBatchStatus";
            ActionBlock ab = new ActionBlock();
            ab.setAction(ActionName, "EditSDI", "1");
            ab.setActionProperty(ActionName, "sdcid", "Batch");
            ab.setActionProperty(ActionName, "keyid1", batchid);
            ab.setActionProperty(ActionName, "batchstatus", status);
            ab.setActionProperty(ActionName, "U_DECISION_BY", decision_by);
            ab.setActionProperty(ActionName, "U_DECISION_DATE", decision_date);
            if (!sAuditreason.equals("")) {
                ab.setActionProperty(ActionName, "auditreason", sAuditreason);
            }
            ap.processActionBlock(ab);
        } catch (ActionException ae) {
            exception(ae);
            return FAILURE;
        }

        message("----------------- ACTION BatchFinalDecision END -----------------");
        properties.put("message", "");
        return SUCCESS;
    }

    private void error(String msg) {
        message(msg);
        setError(msg);
    }

    private void exception(Exception e) {
        message(e.getMessage());
        e.printStackTrace();
        setError(e.getMessage());
    }

    /**
     * @param msg le message
     * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log et
     * dans le journal si la cr�ation de celui-ci � �t� r�ussie.
     */
    private void message(String msg) {
        logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
    }

    public void lg(String msg) {
        Logger.logInfo(" BatchFinalDecision.java ", msg);
    }

}

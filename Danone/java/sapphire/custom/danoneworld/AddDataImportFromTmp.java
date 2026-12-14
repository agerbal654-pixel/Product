package sapphire.custom.danoneworld;

import java.io.File;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.ConnectionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class AddDataImportFromTmp extends BaseAction {

	ActionProcessor ap;
	QueryProcessor qp;

	public void processAction(PropertyList properties) throws SapphireException {
		info("Action AddDataImportFromTmp START");

		ap = getActionProcessor();
		qp = getQueryProcessor();

        String templateid = properties.getProperty("dataimporttemplateid");
        String copies = properties.getProperty("numcopies", "1");

        String sAN = "AddDataImport";
		ActionBlock ab = new ActionBlock();
		ab.setAction(sAN, "AddSDI", "1");
		ab.setActionProperty(sAN, "sdcid", "DataImport");
		ab.setActionProperty(sAN, "templateid", templateid);
		ab.setActionProperty(sAN, "copies", copies);
		ap.processActionBlock(ab);

		DataSet dsDataImportOption = qp.getSqlDataSet(
				new StringBuilder("SELECT u_dataimportoptid ")
						.append("FROM u_dataimportopt ")
						.append("WHERE dataimportid='").append(templateid).append("' ").toString());
		info("DataImport options id linked to ", templateid, " : ", dsDataImportOption);

		info("Liste elmts liés : ", ab.getActionProperty(sAN, "newkeyid1"));
		String [] sNewKeyId1 = ab.getActionProperty(sAN, "newkeyid1").split(";");

		ab = new ActionBlock();
		for (int i = 0; i < sNewKeyId1.length; i++) {

			for(int j=0 ; j < dsDataImportOption.getRowCount() ; j++){
				String sImportDataOptId = dsDataImportOption.getValue(j, "u_dataimportoptid");
				sAN = new StringBuilder("Add").append(sNewKeyId1[i]).append(sImportDataOptId).toString();

				ab.setAction(sAN, "AddSDI", "1");
				ab.setActionProperty(sAN, "sdcid", "DataImportOpt");
				ab.setActionProperty(sAN, "templateid", sImportDataOptId);
				ab.setActionProperty(sAN, "dataimportid", sNewKeyId1[i]);
			}

		}

		if(ab.getActionCount()>0)
			ap.processActionBlock(ab);



		info("Action AddDataImportFromTmp END");
	}

	/**
	 * Ecriture d'un message pour le debugage de l'action dans le fichier sapphire.log
	 * @param String Message à écrire
	 */
	private void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString()).toString();

		Logger.logInfo(msg);

	}

	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private void info(Object... objects) {
		StringBuilder sb = new StringBuilder(100);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				info(objects[i]);
			else if (objects[i] instanceof DataSet)
				if (((DataSet) objects[i]).getRowCount() == 0)
					sb.append("No row returned from the DataSet.");
				else
					sb.append('\n').append(objects[i].toString());
			else
				sb.append(objects[i].toString());
		}
		info(sb.toString());
	}



    /**
     *
     * Execute class on localhost.
     * @param args
     * @throws Exception
     */
    public static void main(String[] args) throws Exception{

        ConnectionProcessor cp = null;
        String connectionid = "";

        try{

            System.out.println("***** CUST_INFO : Action StandAlone Strat...");

            //CONNEXION PARAMETERS
            String sRakFileName = "\\\\sapphire5\\ini\\DANONE_DEV.rak";  //Fichier RAK de connexion
            String sUserId = "rm";  //Id Utilisateur de connexion
            String sUserPass = "dba";  //Password Utilisateur de connexion
            String sJavaAction = "sapphire.custom.danoneworld.AddDataImportFromTmp";  //Action Java à exécuter

            //INPUT PROPERTIES
            PropertyList props = new PropertyList();
            props.put("dataimporttemplateid", "RM3");
            props.put("numcopies", "2");

            //OPEN CONNEXION (No modification required)
            System.out.println("***** CUST_INFO : Open Connection...");

            File rakFile = new File(sRakFileName);
            cp = new ConnectionProcessor( rakFile );
            connectionid = cp.getConnectionid( rakFile, sUserId, sUserPass );

            if(connectionid == null || connectionid.length() == 0){
                System.out.println("***** CUST_INFO : Connection Error !!!");
                System.exit(1);
            }

            System.out.println("***** CUST_INFO : BaseAction Creation...");

            BaseAction action = (BaseAction) Class.forName(sJavaAction).newInstance() ;
            action.setConnectionId(connectionid);
            action.setRakFile(rakFile);

            System.out.println("***** CUST_INFO : Action StandAloneR5 Start...");

            action.processAction("StandAloneR5", "1", props);

            System.out.println("sortie de l'action : ");
            System.out.println(props.getProperty("output"));

            System.out.println("***** CUST_INFO : Action StandAloneR5 End.");

        }
        finally{
            cp.clearConnection(connectionid);
        }

    }
}


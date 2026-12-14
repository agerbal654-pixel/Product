package sapphire.custom.danoneworld.masterdata;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class UploadMD_Speclimittype extends BaseAction {

	boolean bTalendError = false;
	StringBuilder sbMsg = new StringBuilder();

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("UPLOADMD", "ACTION UploadMD_Speclimittype START...");

		//Classpath
		String sClasspath = "-cp classpath.jar";

		//Create folder contains talend java file
		String filetalend1 = (String) props.getProperty("filetalend") ;
		File filetalend = new File(filetalend1);
		//Create folder contains talend ficher context
		String sLocalcontext = (String) props.getProperty("localcontext");
		String sImportId = (String) props.getProperty("importid") ;
		String filename= (String) props.getProperty("filename") ;

		String sOSName = System.getProperty("os.name");
		Logger.logInfo("UPLOADMD", (new StringBuffer("OS : ")).append(sOSName).toString());

		StringBuilder sbCmd = new StringBuilder();
		sbCmd.append("java -Xms64M -Xmx256M ");
		if ( sOSName.startsWith("Windows") )
			sbCmd.append(sClasspath).append(";");
		else
			sbCmd.append(sClasspath).append(":");
		sbCmd.append(" danoneworld.import_speclimittype_0_1.Import_speclimittype")
		.append(" --context_param sUserId=").append("spl")
		.append(" --context_param BD=").append("lvso102")
		.append(" --context_param sUserPass=").append("lims")
		.append(" --context_param Utilisateur=").append("DanoneWorld")
		.append(" --context_param Port=").append("1521")
		.append(" --context_param Hote=").append("enceladevmr5")
		.append(" --context_param SchemaOracle=").append("DanoneWorld")
		.append(" --context_param Motdepasse=").append("dba")
		.append(" --context_param tablefileinput=").append(filename)
		.append(" --context_param tablefileinserted=").append(filename)
		.append(" --context_param sRakFileName=C:/TEMP/Danoneworld/MasterData/Talend/DANONEWORLD.RAK")
		.append(" --context_param Localcontext=").append(sLocalcontext)
		.append(" --context_param IMPORTID=").append(sImportId);

		Logger.logInfo("UPLOADMD", "Context : ");
		Logger.logInfo("UPLOADMD", sbCmd.toString());

		try {

			Logger.logDebug("UPLOADMD", "STEP 1");
			Runtime r = Runtime.getRuntime();

			Logger.logDebug("UPLOADMD", "STEP 2");
			//Process p = r.exec(cmd);
			final Process p = r.exec(sbCmd.toString(), null, filetalend);

			Logger.logInfo("UPLOADMD", "java version = " + System.getProperty("java.version"));

			Logger.logDebug("UPLOADMD", "STEP 3");
			//p.waitFor();//si l'application doit attendre a ce que ce process fini

			String line;
			//String line2;
			Logger.logDebug("UPLOADMD", "STEP 4");

			//Consommation de la sortie standard de l'application externe dans un Thread separe
			new Thread() {
				public void run() {
					try {
						BufferedReader reader = new BufferedReader(new InputStreamReader(p.getInputStream()));
						String line = "";
						try {
							while((line = reader.readLine()) != null) {
								// Traitement du flux de sortie de l'application si besoin est
								Logger.logInfo("UPLOADMD", (new StringBuilder("i: ").append(line)).toString());
							}
						} finally {
							reader.close();
						}
					} catch(IOException ioe) {
						ioe.printStackTrace();
					}
				}
			}.start();

			//Consommation de la sortie d'erreur de l'application externe dans un Thread separe
			new Thread() {
				public void run() {
					try {
						BufferedReader reader = new BufferedReader(new InputStreamReader(p.getErrorStream()));
						String line = "";
						try {
							while((line = reader.readLine()) != null) {
								// Traitement du flux d'erreur de l'application si besoin est
								Logger.logError("UPLOADMD", (new StringBuilder("e: ").append(line)).toString());
								bTalendError = true;
								sbMsg.append(line);
							}
						} finally {
							reader.close();
						}
					} catch(IOException ioe) {
						ioe.printStackTrace();
					}
				}
			}.start();

			int exitVal = p.waitFor();

			if( bTalendError ){
				Logger.logError("UPLOADMD", sbMsg.toString());
				throw new SapphireException(sbMsg.toString());
			}

			Logger.logInfo("UPLOADMD", "ACTION UploadMD_Speclimittype END");

		}

		catch(SapphireException e){
			Logger.logError("UPLOADMD", e.getMessage());
			throw new SapphireException(e.getMessage());
		}
		catch(Exception e){
			Logger.logError("UPLOADMD", e.getMessage());
			throw new SapphireException(e.getMessage());
		}

	}

}
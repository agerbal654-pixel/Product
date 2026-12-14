package sapphire.custom.danoneworld.util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import sapphire.util.DataSet;
import sapphire.util.Logger;

/**
 * <p>Title:  Classe Impression de logs </p>
 * <p>Description: Classe permettant de créer des fichiers de logs. Un archivage de fichier en OLD1, OLD2, OLD3, ... est géré.</p>
 * <p>Company: SPLIMS</p>
 *
 * @author Izem KACI
 * <BR>SPLIMS LabVantage
 * @version File : CustomLog.java
 * <BR>Date : 20/02/2011
 * <BR>Version : 1.0
 * 
 */

@SuppressWarnings("deprecation")
public class CustomLog {

	private static FileWriter wExportLog;
	public static String LogFilepath = "";
	public static String TagLog;
	public static boolean SeparateErrorFileLogFlag = false;
	public static int iMaxLengthFile = 3000000; // 3 Mo

	/**
	 * Description : Constructeur ImportLog
	 *
	 * @param LogFileAbsolutePath : Chemin d'accès du fichier de log
	 * @param Tag : Tag
	 */
	public CustomLog(String LogFileAbsolutePath,String Tag, boolean bSeparateErrorFileLogFlag) {

		try{
			TagLog = Tag;
			LogFilepath = LogFileAbsolutePath;
			SeparateErrorFileLogFlag = bSeparateErrorFileLogFlag;
			wExportLog = new FileWriter(LogFilepath,true);
		
		}catch(IOException e){
			String msg = (new StringBuilder("CustomLog.CustomLog constructor. IOException - ").append(e.getMessage())).toString();
			System.out.println(msg);
			Logger.logError(msg); 
		}
	}

	/**
	 * Description : Impression message d'information
	 *
	 * @param message : Message à imprimer
	 * @param Sapphirelog : imprimer aussi dans sapphire log (true ou false)
	 */
	static public void LogInfo(String message, boolean Sapphirelog){
		
		for(int i = 0 ; i < message.split("\n").length ; i++){

			String sOneMsg = message.split("\n")[i];


			print("INFO    : "+sOneMsg);

			if(Sapphirelog) 
				Logger.logInfo(sOneMsg);
		}
	}

	/**
	 * Description : Impression contenu d'un DataSet
	 * 
	 * @param DataSetDesc : Description du DataSet
	 * @param dataset : Le DataSet à imprimer
	 * @param Sapphirelog : imprimer aussi dans sapphire log (true ou false)
	 */
	static public void LogInfo(String DataSetDesc, DataSet dataset, boolean Sapphirelog){

		if(!DataSetDesc.equals(""))
			LogInfo(DataSetDesc+" : ", Sapphirelog);

		for(int i = 0 ; i < dataset.getRowCount() ; i++)
			LogInfo(dataset.get(i).toString(), Sapphirelog);
		
		if(Sapphirelog){
			Logger.logInfo("********CUSTOM INFO "+DataSetDesc+" : " +dataset.getRowCount());
			dataset.showData();
		}
	}

	/**
	 * Description : Impression message d'avertissement
	 *
	 * @param message : Message à imprimer
	 * @param Sapphirelog : imprimer aussi dans sapphire log (true ou false)
	 */
	static public void LogWarning(String message, boolean Sapphirelog){
		
		for(int i = 0 ; i < message.split("\n").length ; i++){

			String sOneMsg = message.split("\n")[i];

			print("WARNING : "+sOneMsg);

			if(Sapphirelog) 
				Logger.logWarn(sOneMsg);
			
			if(SeparateErrorFileLogFlag && !LogFilepath.equals("")){
				String tmppath = LogFilepath;
				LogFilepath = LogFilepath.substring(0, LogFilepath.length()-4)+"_error.log";
				print("WARNING : "+sOneMsg);
				LogFilepath = tmppath;
			}
		}
	}

	/**
	 * Description : Impression message d'erreur
	 *
	 * @param message : Message à imprimer
	 * @param Sapphirelog : imprimer aussi dans sapphire log (true ou false)
	 */
	static public void LogError(String message, boolean Sapphirelog){
		
		for(int i = 0 ; i < message.split("\n").length ; i++){

			String sOneMsg = message.split("\n")[i];

			print("ERROR   : "+sOneMsg);

			if(Sapphirelog) 
				Logger.logError(sOneMsg);

			if(SeparateErrorFileLogFlag && !LogFilepath.equals("")){
				String tmppath = LogFilepath;
				LogFilepath = LogFilepath.substring(0, LogFilepath.length()-4)+"_error.log";
				print("ERROR   : "+sOneMsg);
				LogFilepath = tmppath; 
			}
		}
	}

	/**
	 * Description : Impression message d'information
	 *
	 * @param message : Message à imprimer
	 */
	static private void print(String message){

		System.out.println("[CustomLog] - "+message);
		
		if(LogFilepath.equals(""))
			return;

		try{
			wExportLog = new FileWriter(LogFilepath,true);
			
			File LogFile = new File(LogFilepath);

			if(LogFile.length() > iMaxLengthFile){

				try {
					wExportLog.close();
				} catch (Exception e) {

					String msg = (new StringBuilder("CustomLog.print method. Exception on closing FileWriter - ").append(e.getMessage())).toString();
					System.out.println(msg);
					Logger.logError(msg); 
					write("ERROR   : "+msg);
				}

				int i = 0;

				while(new File(LogFilepath+"OLD"+(i+1)).exists()) i++;

				while( i != 0 ){

					new File(LogFilepath+"OLD"+i).renameTo(new File(LogFilepath+"OLD"+(i+1)));
					i--;

				}

				LogFile.renameTo(new File(LogFilepath+"OLD1"));

				try{
					wExportLog = new FileWriter(LogFilepath,true);
				}catch(Exception e){
					String msg = (new StringBuilder("CustomLog.print method. Exception on creating FileWriter - ").append(e.getMessage())).toString();
					System.out.println(msg);
					Logger.logError(msg);
				}

			}

			write(message);

		}catch(IOException e){
			String msg = (new StringBuilder("CustomLog.print method. IOException - ").append(e.getMessage())).toString();
			System.out.println(msg);
			Logger.logError(msg);
		}catch(Exception e){
			String msg = (new StringBuilder("CustomLog.print method. Exception - ").append(e.getMessage())).toString();
			System.out.println(msg);
			Logger.logError(msg);
		}
	}

	static private String getTimeForLogFile(){
		
		String Time="";
		SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd");
		Date dt = new Date();
		String Houre = dt.getHours() < 10 ? "0"+String.valueOf(dt.getHours()) : String.valueOf(dt.getHours());
		String Minute = dt.getMinutes() < 10 ? "0"+String.valueOf(dt.getMinutes()) : String.valueOf(dt.getMinutes());
		String Seconde = dt.getSeconds() < 10 ? "0"+String.valueOf(dt.getSeconds()) : String.valueOf(dt.getSeconds());
		Time = fmt.format(dt)+"  "+Houre+":"+Minute+":"+Seconde+"   "+TagLog+"   ";
		return Time;
		
	}
	static private void write(String message){

		try {

			if(message == null)
				message = "null";
			
			String sText = getTimeForLogFile()+message+"\r\n";

			wExportLog.write(sText,0,sText.length());

			wExportLog.close();
			
		}catch(IOException e){
			String msg = (new StringBuilder("CustomLog.write method. IOException - ").append(e.getMessage())).toString();
			System.out.println(msg);
			Logger.logError(msg);
		}catch(Exception e){
			String msg = (new StringBuilder("CustomLog.write method. Exception - ").append(e.getMessage())).toString();
			System.out.println(msg);
			Logger.logError(msg);
		}
	}
}

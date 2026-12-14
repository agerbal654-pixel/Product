package sapphire.custom.danoneworld;

import java.io.File;
import java.util.GregorianCalendar;
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;
import sapphire.util.DataSet;


/**
 *
 * @author: David SOARES
 * @creation: 2012/08/26
 * Use for Interface SAP to Bamboo for Products and interface SAP to Bamboo for Bacthes
 */

public class MoveFiles extends BaseAction{


	public void processAction(PropertyList properties) throws SapphireException{

		Logger.logInfo(this.getClass().getSimpleName(), "Action MoveFiles START...");


		try{

			//GET INPUT DIRECTORY
			String sSourceDir = properties.getProperty("source");
			String sDestDir = properties.getProperty("destination");
			String sTime = properties.getProperty("timeinsec");
			String sPattern = properties.getProperty("pattern");



			long lDelay = (new Double(sTime)).longValue();

			//Check Input properties

			if( sSourceDir.equals("") || sDestDir.equals("") ){
				Logger.logError(this.getClass().getSimpleName(), "source or destination input property is not defined!");
				throw new SapphireException("source or destination input property is not defined!");
			}

			File fSourceDir = new File(sSourceDir);
			File fDestDir = new File(sDestDir);

			if( !fSourceDir.isDirectory() || !fDestDir.isDirectory() ){
				Logger.logError(this.getClass().getSimpleName(), "source or destination input property is not a directory!");
				throw new SapphireException("source or destination input property is not a directory!");
			}

			//Moves files
			File[] alFilesToMove = fSourceDir.listFiles();

			long lCurrentDate = (new GregorianCalendar()).getTimeInMillis();

			for(int i=0; i<alFilesToMove.length; i++){


				if( alFilesToMove[i].isDirectory() )
					continue;
				String fileDept = new String(); //mantis 1606
				String sCurrentFileName = alFilesToMove[i].getName();
				/*start for mantis 16067*/
				int start=sCurrentFileName.lastIndexOf(sPattern)+1+sPattern.length() ;
				int end=sCurrentFileName.lastIndexOf(".");


				if(start != 0 && end != -1 && end > start) {
				     fileDept = sCurrentFileName.substring(start,end);

				}
				if(checkAutoMove(fileDept).equalsIgnoreCase("Y"))
				{
					/*end for mantis 16067*/
					long lCurrentFile = alFilesToMove[i].lastModified();
				if( lCurrentDate - lCurrentFile > lDelay*1000 ){
					sCurrentFileName=sCurrentFileName.replace("_ERROR", "");//Added By SM MANTIS 4475 26/09/12
					File fFileDest = new File(new StringBuffer(sDestDir).append(File.separator).append(sCurrentFileName).toString());
					if( fFileDest.exists() )
						Logger.logError(this.getClass().getSimpleName(), new StringBuffer("File ").append(alFilesToMove[i]).append(" already exists in destination folder!"));
					else
						alFilesToMove[i].renameTo(new File(new StringBuffer(sDestDir).append(File.separator).append(sCurrentFileName).toString()));
				}
				}//mantis 16067
				else
					Logger.logWarn(this.getClass().getSimpleName(), "Department from file doesn't have automove flag maintained or is set as N"); //test log

			}

		}
		catch(Exception e){
			Logger.logError(this.getClass().getSimpleName(), new StringBuffer("Exception! ").append(e.getMessage()));
			throw new SapphireException(new StringBuffer("Exception! ").append(e.getMessage()).toString());
		}

	}
	/*start mantis 16067*/
	private String checkAutoMove(String a) throws Exception {
		Logger.logInfo(this.getClass().getSimpleName(), "Method checkAutoMove START ...");

		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("SELECT ISNULL(department.u_automovefiles,'N') as u_automovefiles ");
		sbSQL.append("FROM department ");
		sbSQL.append("WHERE department.departmentid = '").append(a.toString()).append("'");
		DataSet deptInfo = getQueryProcessor().getSqlDataSet(sbSQL.toString());
		Logger.logDebug(this.getClass().getSimpleName(), "deptInfo :"+deptInfo.getRowCount());
		Logger.logDebug(this.getClass().getSimpleName(), deptInfo);
		Logger.logInfo(this.getClass().getSimpleName(), "Method checkAutoMove END");
		return deptInfo.getColumnValues("u_automovefiles", ";");

	}
	/*end mantis 16067*/

}

package sapphire.custom.danoneworld;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

/**
 * This action is used to launch the HYDREToDoList
 * @author dsoares
 * @version 2012/03/29
 */
public class RunHYDREToDoList extends BaseAction {

	private QueryProcessor qp = null;
	private ActionProcessor ap = null;

	public void processAction(PropertyList props) throws SapphireException{

		Logger.logInfo("RunHYDREToDoList", "**********Action RunHYDREToDoList Begin...");

		try{

			//Open Connections
			ap = this.getActionProcessor();
			qp = this.getQueryProcessor();

			//Get all HYDREToDoList tasks at Running or Waiting status
			StringBuffer sbSQL = new StringBuffer();
			sbSQL.append("SELECT u_hydretodolistid as u_hydretodolistid, hydretodoliststatus as hydretodoliststatus ");
			sbSQL.append("FROM u_hydretodolist ");
			sbSQL.append("WHERE hydretodoliststatus IN ('W', 'R') ");
			sbSQL.append("ORDER BY createdt ASC ");
			DataSet dsTasks = qp.getSqlDataSet(sbSQL.toString());
			Logger.logInfo("RunHYDREToDoList", "dsTasks:");
			dsTasks.showData();

			if( dsTasks.findRow("hydretodoliststatus=R") != -1 ){
				//A task is running
				Logger.logInfo("RunHYDREToDoList", "HYDREDoToList is already running!");
				props.setProperty("msg", "HYDREDoToList is already running!");
				return;
			}

			//Get the next task to run
			int iNextTask = dsTasks.findRow("hydretodoliststatus=W");

			if( iNextTask == -1 ){
				//No more task at Waiting status in the HYDREToDoList
				Logger.logInfo("RunHYDREToDoList", "No more task in HYDREDoToList do run!");
				props.setProperty("msg", "No more task in HYDREDoToList do run!");
				return;
			}

			String sNextTask = dsTasks.getString(0, "u_hydretodolistid", "");
			Logger.logInfo("RunHYDREToDoList", new StringBuffer().append("sNextTaskNo = ").append(sNextTask).toString());

			//Change Task status
			ActionBlock ab = new ActionBlock();
			ab.setAction("ChangeTaskStatus", "EditSDI", "1");
			ab.setActionProperty("ChangeTaskStatus", "sdcid", "HYDREToDoList");
			ab.setActionProperty("ChangeTaskStatus", "keyid1", sNextTask);
			ab.setActionProperty("ChangeTaskStatus", "hydretodoliststatus", "R");
			ap.processActionBlock(ab);

			//Get Task Properties
			sbSQL = new StringBuffer();
			sbSQL.append("SELECT taskpropid as taskpropid, taskpropvalue as taskpropvalue ");
			sbSQL.append("FROM u_hydretdlprop ");
			sbSQL.append("WHERE hydretodolistid = '").append(sNextTask).append("' ");
			DataSet dsTasksProps = qp.getSqlDataSet(sbSQL.toString(), true);
			Logger.logInfo("RunHYDREToDoList", "dsTasksProps:");
			dsTasksProps.showData();

			//Add Task into LabVantage ToDoList
			ab = new ActionBlock();
			ab.setAction("AddToDoList", "AddToDoListEntry", "1");
			ab.setActionProperty("AddToDoList", "delete", "Y");
			ab.setActionProperty("AddToDoList", "hydretodolistid", sNextTask);
			ab.setActionProperty("AddToDoList", "duedate", "N");
			for(int i=0; i<dsTasksProps.getRowCount(); i++)
				ab.setActionProperty("AddToDoList", dsTasksProps.getClob(i, "taskpropid", ""), dsTasksProps.getClob(i, "taskpropvalue", ""));

			ap.processActionBlock(ab);

		}
		catch (SapphireException e){
			Logger.logError(new StringBuffer("SapphireException - ").append(e.getMessage()).toString());
			setError(new StringBuffer("SapphireException - ").append(e.getMessage()).toString());
			throw new SapphireException(new StringBuffer("SapphireException - ").append(e.getMessage()).toString());
		}
		catch (Exception e){
			Logger.logError(new StringBuffer("Exception - ").append(e.getMessage()).toString());
			setError(new StringBuffer("Exception - ").append(e.getMessage()).toString());
			throw new SapphireException(new StringBuffer("Exception - ").append(e.getMessage()).toString());
		}

		Logger.logInfo("RunHYDREToDoList", "**********Action RunHYDREToDoList End...");
	}

}
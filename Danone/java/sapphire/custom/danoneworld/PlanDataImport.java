package sapphire.custom.danoneworld;

import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseScheduleTask;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;

import com.labvantage.sapphire.scheduler.ScheduleEvent;

public class PlanDataImport extends BaseScheduleTask{

	ActionProcessor ap;
	QueryProcessor qp;
	DataSet dsMP;
	String sRequestId;


	public void execute() {

		info("********** PlanDataImport V5 START ************");
		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();
		ap.setConnectionid(this.getConnectionid());

		long start = System.currentTimeMillis();
		int events = 1;

		try{
			if ( scheduleEvents != null ) {
				events = scheduleEvents.size();

				info(new StringBuilder("Event List:").append(scheduleEvents.toString()).toString());

				for(int h=0;h<events;h++){//event generated

					ScheduleEvent event = (ScheduleEvent)scheduleEvents.get(h);
					info(new StringBuilder("Event : ").append(event.toString()).toString());

					processExecution(event.getLinkKeyid1());

				}
			}
		}
		catch(Exception e){
			throw new java.lang.RuntimeException(e);
		}
		info(new StringBuilder("********** PlanDataImport END ************, TIME : ").append(( System.currentTimeMillis() - start )).append("ms").toString()) ;
	}

	final void processExecution(String sDataImportTemplateId) throws ActionException{

		info("DataImport Template Id = ", sDataImportTemplateId);

		ActionBlock ab = new ActionBlock();
		String sAN = "AddDataImport";
		ab.setAction(sAN, "AddDataImportFromTmp", "1");
		ab.setActionProperty(sAN, "dataimporttemplateid", sDataImportTemplateId);
		ap.processActionBlock(ab);

	}



	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private static void info(Object o) {

		String msg = "";
		if (o == null)
			msg = "CUST_SPLIMS: NULL OBJECT";
		else
			msg = new StringBuilder("CUST_SPLIMS: ").append(o.toString()).toString();

		Logger.logInfo(msg);
		System.out.println(msg);

	}



	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	private static void info(Object... objects) {
		info(concat(objects));
	}


	/**
	 * Concat String values by calling Object.toString()
	 * @param objects to concat values from
	 */
	private static String concat(Object... objects) {
		StringBuilder sb = new StringBuilder(100);
		for (int i = 0; i < objects.length; i++) {
			if (objects[i] == null)
				sb.append("NULL OBJECT");
			else if (objects[i] instanceof DataSet)
				if (((DataSet) objects[i]).getRowCount() == 0)
					sb.append("No row returned from the DataSet.");
				else
					sb.append('\n').append(objects[i].toString());
			else
				sb.append(objects[i].toString());
		}
		return sb.toString();
	}


}



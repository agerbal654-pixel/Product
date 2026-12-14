package sapphire.custom.danoneworld.jasperreport;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

import sapphire.util.DataSet;
import sapphire.util.Logger;

public class TransformDate {

	public static Timestamp transformDtHYDRE_B(Timestamp tsCollectionDt, TimeZone tzUserTimeZone){

		try{

			if( tzUserTimeZone == null || tzUserTimeZone.equals("") )
				return tsCollectionDt;
			
			Logger.logInfo("TransformDate", "Function transformDtHYDRE_B start...");
			Logger.logDebug("tzUserTimeZone", (new StringBuffer("tzUserTimeZone = ")).append(tzUserTimeZone).toString());
			Logger.logDebug("tsCollectionDt", (new StringBuffer("tsCollectionDt = ")).append(tsCollectionDt).toString());

			SimpleDateFormat sdf_withTZ = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			sdf_withTZ.setTimeZone( tzUserTimeZone );
			SimpleDateFormat sdf2_WithoutTZ = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

			DataSet dsDate = new DataSet();
	    	dsDate.addColumn("collectiondt", DataSet.DATE);
	    	dsDate.addRow();
	     	dsDate.setDate(0, "collectiondt", tsCollectionDt);
			dsDate.setDateDisplayFormat("collectiondt", sdf_withTZ);

			Date d = sdf2_WithoutTZ.parse(dsDate.getValue(0, "collectiondt"));
			Timestamp newTs = new Timestamp(d.getTime());
			Logger.logDebug("New Date", (new StringBuffer("new Date = ")).append(newTs).toString());

			return ( new Timestamp(d.getTime() ) );

		}
		catch(Exception e){
			Logger.logError("TransformDate", e.getMessage());
			return ( new Timestamp(0) );
		}

	}

	public static Timestamp transformDtHYDRE_B2(Date dDate, TimeZone tzUserTimeZone){

		try{

			Logger.logInfo("TransformDate", "Function transformDtHYDRE_B start...");
			Logger.logDebug("tzUserTimeZone", (new StringBuffer("tzUserTimeZone = ")).append(tzUserTimeZone).toString());
			Logger.logDebug("dDate", (new StringBuffer("dDate = ")).append(dDate.toString()));

			SimpleDateFormat sdf_withTZ = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
			sdf_withTZ.setTimeZone( tzUserTimeZone );
			SimpleDateFormat sdf2_WithoutTZ = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");

			DataSet dsDate = new DataSet();
	    	dsDate.addColumn("ddate", DataSet.DATE);
	    	dsDate.addRow();
	     	dsDate.setDate(0, "ddate", (new Timestamp(dDate.getTime())) );
			dsDate.setDateDisplayFormat("ddate", sdf_withTZ);

			Date d = sdf2_WithoutTZ.parse(dsDate.getValue(0, "ddate"));
			Timestamp newTs = new Timestamp(d.getTime());
			Logger.logDebug("New Date", (new StringBuffer("new Date = ")).append(newTs).toString());

			return ( new Timestamp(d.getTime() ) );

		}
		catch(Exception e){
			Logger.logError("TransformDate", e.getMessage());
			return ( new Timestamp(0) );
		}

	}

}
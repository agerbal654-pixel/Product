package sapphire.custom.danoneworld;

import java.util.GregorianCalendar;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class Utils {

	public static String getLocalDate(String sConnectionId){

		Logger.logInfo("UTILS", "Method getLocalDate Start...");

        DataSet dsToday = new DataSet(sConnectionId);

        dsToday.addColumn("today", DataSet.DATE);
        dsToday.addRow();
        dsToday.setDate(0, "today", new GregorianCalendar());

        Logger.logInfo("UTILS", new StringBuffer("Local Date = ").append(dsToday.getValue(0, "today")).toString());

        return dsToday.getValue(0, "today");

	}

	public static String getLocalDate(com.labvantage.sapphire.services.ConnectionInfo sConnectionInfo){

		Logger.logInfo("UTILS", "Method getLocalDate Start...");

        DataSet dsToday = new DataSet(sConnectionInfo);

        dsToday.addColumn("today", DataSet.DATE);
        dsToday.addRow();
        dsToday.setDate(0, "today", new GregorianCalendar());

        Logger.logInfo("UTILS", new StringBuffer("Local Date = ").append(dsToday.getValue(0, "today")).toString());

        return dsToday.getValue(0, "today");

	}

    /**
     * Convert PropertyList to a DataSet
     *
     * @param propertyList - xml properties
     * @return dataset
     */
    public static DataSet propertyListToDataSet( PropertyList propertyList ) {
        DataSet dataSet = new DataSet();
        for ( Object key : propertyList.keySet() ) {
            if ( !"applylock".equalsIgnoreCase( key.toString() ) ) {
                dataSet.addColumnValues( key.toString(), 0, propertyList.getProperty( key.toString() ), ";" );
            }
        }
        return dataSet;
    }

}
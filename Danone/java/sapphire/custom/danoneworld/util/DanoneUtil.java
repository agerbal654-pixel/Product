package sapphire.custom.danoneworld.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.LinkedHashSet;

import sapphire.util.StringUtil;

public class DanoneUtil {
	
	  /**
     * Method to create multiple In clause With Or For Where Clause
     * i.e. s_sampleid in ('1','2','3') or s_sampleid in ('4','5','6')
     *
     * @param columnid columnid which will be specified in the in clause.
     * @param colValue delimited list of values
     * @return size   number of items within the in clause
     */
    public static String formMultipleInWithOrForWhereClause( String columnid, String colValue, int size ) {
        String ret = "";
        String arrColValues[] = StringUtil.split( colValue, ";" );
        int colValuesSize = arrColValues.length;
        int colValuesSizeQ = colValuesSize / size;
        int colValuesSizeR = colValuesSize % size;
        if ( colValuesSizeR != 0 ) {
            colValuesSizeR = 1;
        }
        int totLoop = colValuesSizeQ + colValuesSizeR;
        for ( int idx = 0; idx < totLoop; idx++ ) {
            int startIndex = size * idx;
            int endIndex = ( size * idx ) + size;
            ret += columnid + " in (";
            for ( int i = startIndex; i < endIndex; i++ ) {
                if ( i < arrColValues.length ) {
                    ret += "'" + arrColValues[i];
                    if ( i != ( endIndex - 1 ) ) {
                        if ( ( i + 1 ) == arrColValues.length ) {
                            ret += "')";
                        }
                        else {
                            ret += "',";
                        }
                    }
                    else {
                        ret += "')";
                        if ( idx != ( totLoop - 1 ) ) {
                            ret += " or ";
                        }
                    }
                }
            }
        }
        return ret;
    }
    
    /**
     * This method searches the input string and removes values which occurs more than once.
     *
     * @param input:     String object containing the values
     * @param separator: String object specifying the separator which will be used to separate the values
     * @return String object containing the unique values, separated by the separator
     *         Usage:               input -> S001;S002;S001;S003    output -> S001;S002;S003
     */
    public static String getUniqueList( String input,
                                        String separator ) {
        return getUniqueList( input, separator, false );
    }
    
    /**
     * This overridden method searches the input string and removes values which occurs more than once, ignoring blank.
     *
     * @param input         : String object containing the values
     * @param separator:    String object specifying the separator which will be used to separate the values
     * @param ignoreBlanks: Y/N
     * @return String object containing the unique values, separated by the separator
     */
    public static String getUniqueList( String input,
                                        String separator,
                                        boolean ignoreBlanks ) {
        StringBuilder sbOutput = new StringBuilder( "" );
        LinkedHashSet lhsUniqueList = new LinkedHashSet();
        String sInputArray[] = input.split( separator, -1 );
        ArrayList alInput = new ArrayList<String>( Arrays.asList( sInputArray ) );
        lhsUniqueList.addAll( alInput );
        Iterator it = lhsUniqueList.iterator();
        while ( it.hasNext() ) {
            String tempVal = (String)it.next();
            if ( tempVal.contains( "'" ) ) {
                tempVal = StringUtil.replaceAll( tempVal, "'", "''" );
            }
            if ( !( ignoreBlanks && "".equals( tempVal ) ) ) { // skip blank values if ignore blank flag is true
                sbOutput.append( tempVal.trim() + separator );
            }
        }
        if ( sbOutput.length() > 0 ) {
            return sbOutput.toString().substring( 0, sbOutput.length() - separator.length() );
        }
        return sbOutput.toString();
    }

}

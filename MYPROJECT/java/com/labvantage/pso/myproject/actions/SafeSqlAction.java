//package com.labvantage.pso.myproject.actions;
//import sapphire.SapphireException;
//import sapphire.action.BaseAction;
//import sapphire.util.DataSet;
//import sapphire.util.Logger;
//import sapphire.util.SafeSQL;
//import sapphire.xml.PropertyList;
//
//public class SafeSqlAction extends BaseAction {
//    public void processAction(PropertyList properties) throws SapphireException {
//        Logger.logInfo("Beginning of Action Class");
//        String strUserType = "C";
//        SafeSQL sf = new SafeSQL();
//        String strSQL = "select * from sysuser where nameduserflag=" + sf.addVar(strUserType) + "";
//        DataSet dsSQL = getQueryProcessor().getPreparedSqlDataSet(strSQL, sf.getValues());
//        if (dsSQL != null || dsSQL.getRowCount() > 0) {
//            for (int i = 0; i < dsSQL.size(); i++) {
//                Logger.logInfo("User Id is :" + dsSQL.getValue(i, "sysuserid") + "  And The Type is  " + dsSQL.getValue(i, "nameduserflag"));
//            }
//        }
//        Logger.logInfo("End of Action Class");
//    }
//}

package com.labvantage.pso.myproject.actions;

import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;


public class SafeSqlAction extends BaseAction {

    public void processAction( PropertyList properties) throws SapphireException {
        Logger.logInfo( "Beginning of Action Class" );
        String strUserType = "C";
        String email = "B@B.com" ;
//String mylist = "C,t3@gmail.com";
        SafeSQL sf = new SafeSQL();
        String strSQL = "select * from sysuser where nameduserflag = (" + sf.addVar( strUserType) + ") and email= (" + sf.addVar( email ) + ") " ;
        DataSet dsSQL = getQueryProcessor().getPreparedSqlDataSet( strSQL, sf.getValues() );
        if ( dsSQL != null || dsSQL.getRowCount() > 0 ) {
            for(int i=0; i<dsSQL.size(); i++) {
                Logger.logInfo( "User Id is :" + dsSQL.getValue( i,"sysuserid" ) + " And The Type is " + dsSQL.getValue( i,"nameduserflag" ) );
                System.out.println("User Id is :" + dsSQL.getValue( i,"sysuserid" ) + " And The Type is " + dsSQL.getValue( i,"nameduserflag" ) );

            }
        }
        Logger.logInfo( "End of Action Class" );


    }

}
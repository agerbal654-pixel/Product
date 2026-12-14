package sapphire.custom.danoneworld;/*
 * Copyright (c) 2010 LabVantage.  All rights reserved.
 * This software and documentation is the confidential and proprietary
 * information of LabVantage. ("Confidential Information").
 * You shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement you
 * entered into with LabVantage.
 * If you are not authorized by LabVantage to utilize this
 * software and/or documentation, you must immediately discontinue any
 * further use or viewing of this software and documentation.
 * Violaters will be prosecuted to the fullest extent of the law by
 * LabVantage.
 *
 * Developed by LabVantage.
 * 265 Davidson Avenue
 * Somerset, NJ 08873
 *
 * $$Author: bhamidouche $ bhamidouche
 * $$Source: /extra/CVS/profserv/DanoneWorld/java/sapphire/custom/danoneworld/SendReportByMail.java,v $
 * $$Revision: 1.8 $
 * $$Date: 2023/12/22 15:05:10 $ 09-06-2023
 * $$State: Exp $
 * $$Id: SendReportByMail.java,v 1.8 2023/12/22 15:05:10 bhamidouche Exp $
 *
 */

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseAction;
import sapphire.action.GenerateReport;
import sapphire.action.SendMail;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;

public class SendReportByMail extends BaseAction {

    QueryProcessor qp;
    ActionProcessor ap;

    public void processAction( PropertyList properties ) throws SapphireException {
        Logger.logInfo( this.getClass().getSimpleName(), "Action " + this.getClass().getSimpleName() + " START..." );

        qp = this.getQueryProcessor();
        ap = this.getActionProcessor();

        String reportId = properties.getProperty( "reportid", "" );
        String reportDesc = properties.getProperty( "reportdesc", "" );
        String request = properties.getProperty( "request", "" );

        String from = getFromEmail();

        String to = properties.getProperty( "to", "" );
        String cc = properties.getProperty( "cc", "" );
        String address = properties.getProperty( "address", "" );
        String subject = properties.getProperty( "subject", "" );
        String message = properties.getProperty( "message", "" );

        // reportId destination
        String sDestination = getReportDestinationFolder();

        // Report file name: [reportId]_[currentuser]_[requestId]_[now].pdf/xlsx
//        StringBuilder sbFileName = new StringBuilder("");
//        sbFileName.append(reportId)
//                .append("_")
//                .append(this.connectionInfo.getSysuserId())
//                .append("_")
//                .append(request)
//                .append("_")
//                .append(new SimpleDateFormat( "MMM-dd-yyyy-hh-mm-ss" ).format( new Date() ) );

        String fileTye = "";
        String sFileName = "";

        if (reportDesc.contains("Excel")) {
            fileTye = "XLSX";
            sFileName = reportId + "_" + this.connectionInfo.getSysuserId() + "_"
                    + request + "_"
                    + new SimpleDateFormat( "MMM-dd-yyyy-hh-mm-ss" ).format( new Date() ) + ".xlsx";
        } else {
            fileTye = "PDF";
            sFileName = reportId + "_" + this.connectionInfo.getSysuserId() + "_"
                    + request + "_"
                    + new SimpleDateFormat( "MMM-dd-yyyy-hh-mm-ss" ).format( new Date() ) + ".pdf";
        }        

//        sbFileName.append(".").append(fileTye);

//        String sFileName = sbFileName.toSring();

        //GenerateReport
        PropertyList plGenerateAR = new PropertyList();
        plGenerateAR.setProperty( GenerateReport.PROPERTY_REPORTID, reportId );
        plGenerateAR.setProperty( GenerateReport.PROPERTY_REPORTVERSIONID, "1" );
        plGenerateAR.setProperty( GenerateReport.PROPERTY_DESTINATION, "file" );
        plGenerateAR.setProperty( GenerateReport.PROPERTY_FILETYPE, fileTye );
        plGenerateAR.setProperty( GenerateReport.PROPERTY_FILENAME, sDestination + File.separator + sFileName );
        plGenerateAR.setProperty( "param1", request );
        this.getActionProcessor().processAction( GenerateReport.ID, GenerateReport.VERSIONID, plGenerateAR );

        //SendMail
        PropertyList plSendMail = new PropertyList();
        plSendMail.setProperty( SendMail.PROPERTY_FROM, from );
        plSendMail.setProperty( SendMail.PROPERTY_TO, to );
        plSendMail.setProperty( SendMail.PROPERTY_BCC, cc );
        plSendMail.setProperty( SendMail.PROPERTY_ADDRESS, address );
        plSendMail.setProperty( SendMail.PROPERTY_SUBJECT, subject );
        plSendMail.setProperty( SendMail.PROPERTY_MESSAGE, message );
        plSendMail.setProperty( SendMail.PROPERTY_FILENAME, sDestination + File.separator + sFileName );
        plSendMail.setProperty( SendMail.PROPERTY_MAILFORMAT, "html" );
        plSendMail.setProperty( SendMail.PROPERTY_MESSAGEHEADER, message );

        this.getActionProcessor().processAction( SendMail.ID, SendMail.VERSIONID, plSendMail );

        Logger.logInfo( this.getClass().getSimpleName(), "Action " + this.getClass().getSimpleName() + " END" );

    }


    /**
     * Get the destination folder path defined by variable 'StockageRapport'
     *
     * @return destination folder
     * @throws SapphireException
     */
    private String getReportDestinationFolder() throws SapphireException {

        Logger.logInfo( this.getClass().getSimpleName(), "Looking for report destination folder in variable StockageRapport..." );

        String reportDestinationFolder = "";

        SafeSQL safeSQL = new SafeSQL();
        String sql = "SELECT value "
                + "FROM u_variables "
                + "WHERE u_variablesid = 'StockageRapport' ";

        DataSet dsVariable = qp.getPreparedSqlDataSet( sql, safeSQL.getValues() );

        Logger.logInfo( "dsVariable : " + dsVariable.getValue( 0, "value" ) );

        if ( dsVariable.getRowCount() > 0 && dsVariable.getValue( 0, "value" ) != null ) {
            reportDestinationFolder = dsVariable.getValue( 0, "value" );
            return reportDestinationFolder;
        } else {
            throw new SapphireException( "The StockageRapport variable is blank!" );
        }

    }

    /**
     * Get the email of the sender
     *
     * @return Email "from"
     * @throws SapphireException
     */
    private String getFromEmail() throws SapphireException {

        Logger.logInfo( this.getClass().getSimpleName(), "getFromEmail..." );

        SafeSQL safeSQL = new SafeSQL();
        String sql = "SELECT email "
                + "FROM sysuser "
                + "WHERE sysuserid = '" + this.connectionInfo.getSysuserId() + "' ";

        DataSet dsEmail = qp.getPreparedSqlDataSet( sql, safeSQL.getValues() );

        Logger.logInfo( "dsEmail : " + dsEmail.getValue( 0, "email" ) );

        if ( dsEmail.getRowCount() > 0 && dsEmail.getValue( 0, "email" ) != null ) {
            return dsEmail.getValue( 0, "email" );
        } else {
            throw new SapphireException( "The email of the sender is blank!" );
        }
    }
}

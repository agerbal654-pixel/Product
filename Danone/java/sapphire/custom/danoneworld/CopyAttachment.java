/**
 * Copyright (c) 2024 LabVantage.  All rights reserved.
 * <p>
 * <p/>
 * <p>
 * This software and documentation is the confidential and proprietary
 * <p>
 * information of LabVantage. ("Confidential Information").
 * <p>
 * You shall not disclose such Confidential Information and shall use
 * <p>
 * it only in accordance with the terms of the license agreement you
 * <p>
 * entered into with LabVantage.
 * <p>
 * <p/>
 * <p>
 * If you are not authorized by LabVantage to utilize this
 * <p>
 * software and/or documentation, you must immediately discontinue any
 * <p>
 * further use or viewing of this software and documentation.
 * <p>
 * Violaters will be prosecuted to the fullest extent of the law by
 * <p>
 * LabVantage.
 * <p>
 * <p/>
 * <p>
 * Developed by LabVantage Solutions, Inc.
 * <p>
 * 265 Davidson Avenue
 * <p>
 * Suite 220
 * <p>
 * Somerset, NJ 08873
 * <p>
 * <p>
 * <p>
 * Description:
 *
 * @author tathagatad
 * @version : tathagatad $
 * <p>
 * : 29-07-2024 $
 * <p>
 * : /extra/CVS/profserv/DanoneWorld/java/sapphire.custom.danoneworld/CopyAttachment $
 * <p>
 * : $
 * <p>
 * : CopyAttachment $
 */

package sapphire.custom.danoneworld;

import com.labvantage.sapphire.actions.sdi.EditSDIAttachment;
import sapphire.util.DataSet;
import sapphire.xml.PropertyList;
import com.labvantage.sapphire.actions.sdi.EditSDIDetail;
import sapphire.SapphireException;
import sapphire.action.AddSDIAttachment;
import sapphire.action.BaseAction;

import java.util.Arrays;

import static sapphire.custom.danoneworld.Utils.propertyListToDataSet;


public class CopyAttachment extends BaseAction {

    static final String LABVANTAGE_CVS_ID = "$$";
    public void processAction( PropertyList props ) throws SapphireException {

        logger.info( "Action CopyAttachment starts with props" + props.toString());
//        int totalAttachmentCount = Integer.parseInt( props.getProperty( "attachmentcount" ) );
//        String[] attachmentLinkIds = new String[totalAttachmentCount];

        PropertyList plAttachmentDetail = new PropertyList();
        plAttachmentDetail.setProperty( "attachmentdesc", props.getProperty( "attachmentdesc" ) );
        plAttachmentDetail.setProperty( "filename", props.getProperty( "filename" ) );
        plAttachmentDetail.setProperty( "attachmentnum", props.getProperty( "attachmentnum" ) );
        plAttachmentDetail.setProperty( "u_attachmentlinkid", props.getProperty( "u_attachmentlinkid" ) );

        DataSet dsAttachmentDetail = propertyListToDataSet(plAttachmentDetail);

        logger.info( "plAttachmentDetail :\n" + plAttachmentDetail.getProperty("u_attachmentlinkid"));
        logger.info( "dsAttachmentDetail :\n" + dsAttachmentDetail.toString());


        String mainBatch = props.getProperty( "batchid" );
        String[] selectedBatches = props.getProperty( "keyid1" ).split(";");


        PropertyList plEditAttachment = new PropertyList();
        plEditAttachment.setProperty( "sdcid", "Batch" );
        plEditAttachment.setProperty( "keyid1", mainBatch );

        for(int i = 0; i < dsAttachmentDetail.getRowCount(); i++){
            String u_attachmentlinkid = dsAttachmentDetail.getValue( i, "u_attachmentlinkid", "" );
            if(u_attachmentlinkid.isEmpty()) {
                int seq = this.getSequenceProcessor().getSequence("SDIAttachment", "A", 1, 1);
                String id = "A" + "-" + seq;

                plEditAttachment.setProperty("attachmentnum", dsAttachmentDetail.getValue(i, "attachmentnum"));
                plEditAttachment.setProperty("u_attachmentlinkid", id);

                this.getActionProcessor().processAction(EditSDIAttachment.ID, EditSDIAttachment.VERSION, plEditAttachment);
                dsAttachmentDetail.setValue(i, "u_attachmentlinkid", id);
            }
        }

//        int seq = this.getSequenceProcessor().getSequence( "SDIAttachment", "A", 1, 1 );
//        String id = "A"+"-"+seq;
//
//        plEditAttachment.setProperty("attachmentnum", dsAttachmentDetail.getValue( 0, "attachmentnum" ));
//        plEditAttachment.setProperty("u_attachmentlinkid", id);
//
//        getActionProcessor().processAction( EditSDIAttachment.ID, EditSDIAttachment.VERSION, plEditAttachment );



        logger.info( "dsAttachmentDetail after adding sequence:\n" + dsAttachmentDetail.toString());

        DataSet dsAttachmentDetailToAdd = new DataSet();

        dsAttachmentDetailToAdd.addColumn( "attachmentdesc", DataSet.STRING );
        dsAttachmentDetailToAdd.addColumn( "filename", DataSet.STRING );
        dsAttachmentDetailToAdd.addColumn( "attachmentnum", DataSet.STRING );
        dsAttachmentDetailToAdd.addColumn( "u_attachmentlinkid", DataSet.STRING );
        dsAttachmentDetailToAdd.addColumn( "batch", DataSet.STRING );
        dsAttachmentDetailToAdd.addColumn( "type", DataSet.STRING );

         for(int i = 0; i < dsAttachmentDetail.getRowCount(); i++){
             for(int j = 0; j < selectedBatches.length; j++){
                 int newRow = dsAttachmentDetailToAdd.addRow();
                 dsAttachmentDetailToAdd.setValue(newRow, "attachmentdesc", dsAttachmentDetail.getValue(i, "attachmentdesc"));
                 dsAttachmentDetailToAdd.setValue(newRow, "filename", dsAttachmentDetail.getValue(i, "filename"));
                 dsAttachmentDetailToAdd.setValue(newRow, "attachmentnum", dsAttachmentDetail.getValue(i, "attachmentnum"));
                 dsAttachmentDetailToAdd.setValue(newRow, "u_attachmentlinkid", dsAttachmentDetail.getValue(i, "u_attachmentlinkid"));
                 dsAttachmentDetailToAdd.setValue(newRow, "batch", selectedBatches[j]);
                 dsAttachmentDetailToAdd.setValue(newRow, "type", "R");
             }
         }

        logger.info( "dsAttachmentDetailToAdd :\n" + dsAttachmentDetailToAdd.toString());



        PropertyList plAddSDIAttachment = new PropertyList();

        plAddSDIAttachment.setProperty( "description", dsAttachmentDetailToAdd.getColumnValues( "attachmentdesc", ";" ) );
        plAddSDIAttachment.setProperty( "filename", dsAttachmentDetailToAdd.getColumnValues( "filename", ";" ) );
        plAddSDIAttachment.setProperty( "keyid1", dsAttachmentDetailToAdd.getColumnValues( "batch", ";" ) );
        plAddSDIAttachment.setProperty( "sdcid", "Batch" );
        plAddSDIAttachment.setProperty( "type",dsAttachmentDetailToAdd.getColumnValues( "type", ";" ) );
        plAddSDIAttachment.setProperty( "u_attachmentlinkid", dsAttachmentDetailToAdd.getColumnValues( "u_attachmentlinkid", ";" ) );

        this.getActionProcessor().processAction( AddSDIAttachment.ID, AddSDIAttachment.VERSIONID, plAddSDIAttachment );
    }

}
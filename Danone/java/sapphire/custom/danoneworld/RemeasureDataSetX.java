package sapphire.custom.danoneworld;/*
* Copyright (c) 2010 LabVantage. All rights reserved.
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
* Description:
*
* @author anmolks
* @version Author: anmolks $
Date: 01-11-2023 $
Source: /extra/CVS/profserv/DanoneWorld/java/sapphire.custom.danoneworld/RemeasureDataSetX $
Revision: $
Id: RemeasureDataSetX $
Action : RemeasureDataSetX allows to add multiple datasets instead of OOB RemeasureDataset action which adds only 1 datset.
*/

import java.util.ArrayList;
import com.labvantage.opal.util.OpalUtil;
import com.labvantage.sapphire.ajax.operations.ProcessAction;
import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.action.BaseAction;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class RemeasureDataSetX extends BaseAction {

    public void processAction( PropertyList props ) throws SapphireException {

        Logger.logInfo("RemeasureDataSetX","----------------- ACTION RemeasureDataSetX START ----------------");
        try {
            
            String sSDC = props.getProperty( "sdcid", "" );
            String sKeyid1 = props.getProperty( "keyid1", "" );
            String sKeyid2 = props.getProperty( "sKeyid2", "" );
            String sKeyid3 = props.getProperty( "keyid3", "" );
            String sParamlistid = props.getProperty( "paramlistid", "" );
            String sParamlistversionid = props.getProperty( "paramlistversionid", "" );
            String sVariantid = props.getProperty( "variantid", "" );
            String sDataset = props.getProperty( "dataset", "" );
            String sNewdsstatus = props.getProperty( "newdsstatus", "" );
            String sAuditreason = props.getProperty( "auditreason", "" );
            int sCopies = Integer.parseInt( props.getProperty( "copies", "" ) );

            for ( int i = 0; i < sCopies; i++ ) {

                this.getActionProcessor().processAction("RemeasureDataSetCust","1",props);

            }
        }
        catch ( Exception e) {
            Logger.logError("RemeasureDataSetX",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
            throw new SapphireException("RemeasureDataSetX",(new StringBuffer("Exception - ").append(e.getMessage())).toString());
        }
    }
}

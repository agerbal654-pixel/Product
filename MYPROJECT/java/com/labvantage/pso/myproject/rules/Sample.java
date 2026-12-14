package com.labvantage.pso.myproject.rules;
import com.aspose.imaging.internal.bouncycastle.jcajce.provider.symmetric.PBEPBKDF1;
import org.bouncycastle.jcajce.provider.symmetric.PBEPBKDF2;
import sapphire.accessor.ActionException;
import sapphire.SapphireException;
import sapphire.action.BaseSDCRules;
import sapphire.action.EditSDI;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.util.SafeSQL;
import sapphire.xml.PropertyList;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class Sample extends BaseSDCRules {
    public void postEdit(SDIData sdiData, PropertyList actionProps) throws SapphireException {
        String sampleIds[] = actionProps.getProperty("keyid1").split(";");
        SafeSQL sfSQL = new SafeSQL();

        String statusQuery = "SELECT s.samplestatus as sampleStatus, " +
                "u1.u_patientrequests3id as patientRequestId, s.moddt as modifyDate " +
                "from s_sample as s inner join u_patientrequest3_detail as u1 on s.s_sampleid = u1.collectedsample " +
                "inner join u_patientrequest3_detail as u2 on u1.u_patientrequests3id = u2.u_patientrequests3id" +
                " where u2.collectedsample ="+ sfSQL.addVar(sampleIds[0]) +"";

        DataSet sampleStatusDs = getQueryProcessor().getPreparedSqlDataSet(statusQuery, sfSQL.getValues());
        sfSQL.reset();

        if(sampleStatusDs!= null && sampleStatusDs.getRowCount()> 0){
            for(int index = 0;index<sampleStatusDs.getRowCount();index++) {
                String sStatus = sampleStatusDs.getValue(index, "sampleStatus");
                if (!sStatus.equalsIgnoreCase("Completed")) {
                    return;
                }
            }

            PropertyList patientRequestStatusPl = new PropertyList();
            patientRequestStatusPl.setProperty(EditSDI.PROPERTY_SDCID,"PatientRequests3");
            patientRequestStatusPl.setProperty(EditSDI.PROPERTY_KEYID1, sampleStatusDs.getValue(0,"patientRequestId"));
            patientRequestStatusPl.setProperty("status", "Completed");
            patientRequestStatusPl.setProperty("completeddate",sampleStatusDs.getValue(0,"modifyDate"));
            try {
                getActionProcessor().processAction(EditSDI.ID, EditSDI.VERSIONID, patientRequestStatusPl);
            }
            catch (ActionException ae){
                Logger.logInfo(ae.getMessage());
            }
        }
    }

    public void preAddDataSet(SDIData sdiData, PropertyList actionProps) throws SapphireException{
        logger.logInfo("TotalCost preadd");

        String sampleIds[] = actionProps.getProperty("keyid1").split(";");

        String paramlistid =actionProps.getProperty( "paramlistid" );
        String versionid = actionProps.getProperty("paramlistversionid");
        String variantid = actionProps.getProperty("variantid");

        logger.info( "Parmlist : "+paramlistid  + " version : "+ versionid + "variantid : "+ variantid );
        DataSet ds = sdiData.getDataset( SDIData.DATASET );
        /*
        SafeSQL safeSQL=new SafeSQL();
        StringBuilder sbAddressInfo = new StringBuilder();
        sbAddressInfo.append("select reporttoflag,reportbccflag,reportccflag,invoicetoflag,invoiceccflag,invoicebccflag,")
                .append("attentiontoflag,attentionbccflag,attentionccflag,acknowledgementtoflag,acknowledgementccflag,acknowledgementbccflag,childaddressid ")
                .append("from u_addressdetail where addressid in (select addressid from u_addressdetail where childaddressid in (")
                .append(safeSQL.addIn(contactid,";"))
                .append(") and childaddresstype='contact') and addresstype in ('Customer','Buyer') and childaddressid in (")
                .append(safeSQL.addIn(contactid,";"))
                .append(") and childaddresstype='contact'");
        DataSet dsAddressInfo= getQueryProcessor().getPreparedSqlDataSet(sbAddressInfo.toString(), safeSQL.getValues());
        */

//        String sqlParamlisttype = "select s_paramlisttype from paramlist where paramlistid in (?) and"+ " paramlistversionid in (?) and"+ " variantid in (?)";
//        DataSet dsParamlisttype = getQueryProcessor().getPreparedSqlDataSet(sqlParamlisttype, new String[]{paramlistid[i],versionid[i], variantid[i]});
        logger.info( "SDIDATA ->"+ this.getClass().getSimpleName(),ds.toString() );

        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sqlParamlisttype = new StringBuilder();
        sqlParamlisttype.append( "select s_paramlisttype from paramlist where paramlistid in (").append(safeSQL.addIn( paramlistid,";"  ))
                .append( ") and paramlistversionid in (" ).append( safeSQL.addIn( versionid,";" ) ).append( ") and variantid in (" ).append(safeSQL.addIn(variantid,";")).append(")");
        DataSet dsParamlisttype = getQueryProcessor().getPreparedSqlDataSet( sqlParamlisttype.toString(),safeSQL.getValues() ) ;

        logger.info( "satish--> : "+ dsParamlisttype.toString() );

        ArrayList<String> a = new ArrayList<>();
        a.add(paramlistid);
        a.add(versionid);
        a.add(variantid);
        HashMap<String, ArrayList<String>> mp=new HashMap<String, ArrayList<String>>();
        for(int i=0; i<sampleIds.length; i++){
            mp.put(sampleIds[i], a);
        }

        int i=0;
        Iterator<Map.Entry<String, ArrayList<String>>> iterator = mp.entrySet().iterator();
        while(iterator.hasNext()) {
            Map.Entry<String, ArrayList<String>> entry = iterator.next();

            for(String c: entry.getValue()){
                if ( ds.isValidColumn( "u_paramlistype" ) ) {
                    ds.setString( i, "u_paramlistype", dsParamlisttype.getValue(i, "s_paramlisttype" ) );
                }
                else {
                 ds.addColumn( "u_paramlistype", DataSet.STRING );
                 ds.setString( i, "u_paramlistype", dsParamlisttype.getValue( i, "s_paramlisttype" ) );
//             }
            }
            i++;
        }



//         for(int i = 0; i < dsParamlisttype.getRowCount(); i++)
//         for(int i = 0; i < ds.getRowCount(); i++) {
//
//             int j=0;
//             if ( ds.isValidColumn( "u_paramlistype" ) ) {
//                 ds.setString( i, "u_paramlistype", dsParamlisttype.getValue( i, "s_paramlisttype" ) );
//             }
//             else {
//                 ds.addColumn( "u_paramlistype", DataSet.STRING );
//                 ds.setString( i, "u_paramlistype", dsParamlisttype.getValue( i, "s_paramlisttype" ) );
//             }
//
//         }

    }
}

package com.labvantage.pso.my_project.attachmenthandler;

import sapphire.SapphireException;
import sapphire.report.BaseJavaReport;
import sapphire.util.ConnectionInfo;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.HashMap;

public class GenerateSDMSRunFile extends BaseJavaReport {
    private HashMap paramsMap1;

    @Override
    public void init(String reportid, String reportVersionId, HashMap hashMap, ConnectionInfo connectionInfo){
        paramsMap1 = hashMap;
    }

    @Override
    public String getLogicalFileName(String defaultFileName) {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());
        return defaultFileName.endsWith(".csv") ? defaultFileName : "Sequence-" + timestamp;
    }

    @Override
    public String[] getReportParameters(){
        return new String[]{"keyid1"};
    }

    @Override
    public void runReport(OutputStream outputStream) throws SapphireException {
        String sSampleId = (String) paramsMap1.get("keyid1");

        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sql = new StringBuilder();
        sql.append("select keyid1, paramid, displayvalue ")
                .append("from sdidataitem ")
                .append("where sdcid='Sample' ")
                .append("and keyid1 in (")
                .append(safeSQL.addVar(sSampleId))
                .append(") ")
                .append("and keyid2='(null)' ")
                .append("and keyid3='(null)'");

        DataSet ds = getQueryProcessor().getPreparedSqlDataSet(sql.toString(), safeSQL.getValues());

        try{
            StringBuilder data1 = new StringBuilder("Sample Id, Parameter, Display Value").append("\n");
            for(int i=0; i<ds.getRowCount(); i++){
                data1.append(ds.getValue(i, "keyid1")).append(ds.getValue(i, "paramid")).append("\n");
                data1.append(ds.getValue(i, "displayvalue")).append("\n");
            }
            outputStream.write(data1.toString().getBytes(StandardCharsets.UTF_8));
        }
        catch (IOException e){
            e.printStackTrace();
        }



    }
}

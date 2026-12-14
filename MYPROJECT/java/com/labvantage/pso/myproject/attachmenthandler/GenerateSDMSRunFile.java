package com.labvantage.pso.myproject.attachmenthandler;

//import com.opencsv.CSVWriter;
//import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import sapphire.SapphireException;
import sapphire.report.BaseJavaReport;
import sapphire.util.ConnectionInfo;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class GenerateSDMSRunFile extends BaseJavaReport {
    private HashMap paramsMap1;
    @Override
    public void init(String s, String s1, HashMap hashMap, ConnectionInfo connectionInfo) throws SapphireException {
        paramsMap1 = hashMap;
    }

    @Override
    public String getLogicalFileName(String defaultFileName) {
        Timestamp timestamp = new Timestamp(System.currentTimeMillis());

        return defaultFileName.endsWith(".csv") ? defaultFileName : "Sequence-" + timestamp.getTime() + ".csv";
    }

    @Override
    public String[] getReportParameters() {
        return new String[]{"keyid1"};
    }

    @Override
    public void runReport(OutputStream outputStream) throws SapphireException {
        String sSampleId = (String) paramsMap1.get("keyid1");
        SafeSQL safeSQL = new SafeSQL();
        StringBuffer sql = new StringBuffer();

        sql.append("select keyid1,paramid, displayvalue from sdidataitem where sdcid='Sample' and keyid1 in ( ").append(safeSQL.addIn(sSampleId, ";")).append(")");
        sql.append(" and keyid2='(null)' and keyid3='(null)'");

        DataSet ds = getQueryProcessor().getPreparedSqlDataSet(sql.toString(), safeSQL.getValues());
        try {
            StringBuffer data1 =  new StringBuffer("Sample Id, Parameter, Display Value").append("\n"); ;
            for(int i = 0;i<ds.getRowCount();i++){
                data1.append(ds.getValue(i,"keyid1")).append(",").append(ds.getValue(i,"paramid")).append(",");
                data1.append(ds.getValue(i,"displayvalue")).append("\n");
            }

            outputStream.write(data1.toString().getBytes(StandardCharsets.UTF_8));
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

}

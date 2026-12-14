package com.labvantage.pso.my_project.attachmenthandler;

import sapphire.SapphireException;
import sapphire.report.BaseJavaReport;
import sapphire.util.ConnectionInfo;
import sapphire.util.DataSet;
import sapphire.util.SafeSQL;

import java.util.ArrayList;
import java.util.List;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.HashMap;

public class DatasetRunFile extends BaseJavaReport{
    static final String LABVANTAGE_CVS_ID = ": 1.1 $";
    private HashMap paramsMap;

    @Override
    public void init(String reportid, String reportVersionid, HashMap hashMap, ConnectionInfo connectionInfo) throws SapphireException {
        this.paramsMap = paramsMap;
    }

    @Override
    public String getLogicalFileName(String defaultFileName) {
        return defaultFileName.endsWith(".txt") ? defaultFileName : "sequence123.txt";
    }

    public String[] getReportParameters() {
        return new String[]{"keyid1"};
    }

    @Override
    public void runReport(OutputStream outputStream) throws SapphireException {
        StringBuilder runfilecontent = new StringBuilder();
        runfilecontent.append("SDCID = ").append(this.paramsMap.get("sdcid")).append("\n");
        runfilecontent.append("KEYID1 = ").append(this.paramsMap.get("keyid1")).append("\n");
        runfilecontent.append("paramlistid = ").append(this.paramsMap.get("paramlistid")).append("\n");
        runfilecontent.append("paramlistversionid = ").append(this.paramsMap.get("paramlistversionid")).append("\n");
        runfilecontent.append("variantid = ").append(this.paramsMap.get("variantid")).append("\n");
        runfilecontent.append("dataset = ").append(this.paramsMap.get("dataset")).append("\n");

        try {
            outputStream.write(runfilecontent.toString().getBytes());
        }
        catch (IOException var4) {
            throw new SapphireException("Unable to stream the report back");
        }
    }

    protected StringBuffer getTextFromDataSet(DataSet ds, List<String> titles, List<String> columnIds) {
        StringBuffer sbOutputData = new StringBuffer();
        StringBuffer sbHeaderData = new StringBuffer();

        for(String title : titles) {
            sbHeaderData.append("\t").append(title);
        }

        sbOutputData.append(sbHeaderData.substring(1));
        sbOutputData.append("\r\n");
        List list = new ArrayList();

        for(int i = 0; i < ds.getRowCount(); ++i) {
            int col = 0;

            for(String columnId : columnIds) {
                String value = ds.getValue(i, columnId);
                if (col == 0) {
                    if (list.contains(value)) {
                        value = "\t";
                    }
                    else {
                        list.add(value);
                    }
                }

                sbOutputData.append(value).append("\t");
                ++col;
            }

            sbOutputData.append("\r\n");
        }

        return sbOutputData;
    }

}

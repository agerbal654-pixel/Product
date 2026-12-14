package com.labvantage.pso.my_project.attachmenthandler;

import sapphire.SapphireException;
import sapphire.report.BaseJavaReport;
import sapphire.util.*;

import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.*;

public class DatasetRunFile1 extends BaseJavaReport{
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
        String sPersonRequestId = (String) this.paramsMap.get("keyid1");

        StringBuilder runfilecontent = new StringBuilder();


//        runfilecontent.append("SDCID = ").append(this.paramsMap.get("sdcid")).append("\n");
//        runfilecontent.append("KEYID1 = ").append(this.paramsMap.get("keyid1")).append("\n");
//        runfilecontent.append("status = ").append(this.paramsMap.get("status")).append("\n");
//        runfilecontent.append("s_sampleid = ").append(this.paramsMap.get("s_sampleid")).append("\n");
//        runfilecontent.append("sampletypeid = ").append(this.paramsMap.get("sampletypeid")).append("\n");
//        runfilecontent.append("samplestatus = ").append(this.paramsMap.get("samplestatus")).append("\n");
//        runfilecontent.append("workitemid = ").append(this.paramsMap.get("workitemid")).append("\n");
//        runfilecontent.append("paramlistid = ").append(this.paramsMap.get("paramlistid")).append("\n");
//        runfilecontent.append("paramlistversionid = ").append(this.paramsMap.get("paramlistversionid")).append("\n");
//        runfilecontent.append("variantid = ").append(this.paramsMap.get("variantid")).append("\n");
//        runfilecontent.append("paramid = ").append(this.paramsMap.get("paramid")).append("\n");
//        runfilecontent.append("paramtype = ").append(this.paramsMap.get("paramtype")).append("\n");
//        runfilecontent.append("displayvalue = ").append(this.paramsMap.get("displayvalue")).append("\n");

        SafeSQL safeSQL = new SafeSQL();
        StringBuilder sql = new StringBuilder();
        sql.append("select ")
                .append("s.s_sampleid, ")
                .append("s.sampletypeid, ")
                .append("s.samplestatus, ")
                .append("sw.workitemid, ")
                .append("sd.paramlistid, ")
                .append("sd.paramlistversionid, ")
                .append("sd.variantid, ")
                .append("sd.paramid, ")
                .append("sd.paramtype ")
                .append("sd.displayvalue ")
                .append("from s_sample s ")
                .append("join sdiworkitem sw ")
                .append("on s.s_sampleid = sw.keyid1 ")
                .append("join sdidataitem sd ")
                .append("on sw.keyid1 = sd.keyid1 ")
                .append("join u_requesttest ur ")
                .append("on s.s_sampleid = ur.collectedsampleid ")
                .append("where ur.u_personrequestid = ")
                .append(safeSQL.addVar(sPersonRequestId));

        DataSet ds = getQueryProcessor().getPreparedSqlDataSet(sql.toString(), safeSQL.getValues());

        try {
            StringBuilder data1 = new StringBuilder(
                    "Sample Id, Sample Type, Sample Status, Work Item, " +
                            "Param List, Param List Version, Variant, Parameter, Param Type, Display Value").append("\n");

            for (int i = 0; i < ds.getRowCount(); i++) {
                data1.append(ds.getValue(i, "s_sampleid")).append(",")
                        .append(ds.getValue(i, "sampletypeid")).append(",")
                        .append(ds.getValue(i, "samplestatus")).append(",")
                        .append(ds.getValue(i, "workitemid")).append(",")
                        .append(ds.getValue(i, "paramlistid")).append(",")
                        .append(ds.getValue(i, "paramlistversionid")).append(",")
                        .append(ds.getValue(i, "variantid")).append(",")
                        .append(ds.getValue(i, "paramid")).append(",")
                        .append(ds.getValue(i, "paramtype")).append(",")
                        .append(ds.getValue(i, "displayvalue"))
                        .append("\n");
            }


//            outputStream.write(runfilecontent.toString().getBytes());
            outputStream.write(data1.toString().getBytes(StandardCharsets.UTF_8));

        } catch (IOException e) {
            throw new RuntimeException(e);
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

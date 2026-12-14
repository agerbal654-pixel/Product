// dataentrydetail('PersonRequestDataEntry','_parent','collectedsampleid', 'sample',
// 'LabPersonRequestMaint&returntolistpage=LabPersonRequestList&keyid1=' + document.getElementById('pr0_u_personrequestid').value )



function dataentrydetail(c, d, e, b, f) {

    console.log(c + " " + d + " " + e + " " + b + " " + f);
    var a = eval("document.sdiedit.__" + b + "_keycolid1.value"), g = getSelectedRowID(b), h = "";
    if (0 == g.length) return top.showMessage(top.selectAtleastOneItemMsg), !1;
    g = g.split(";");
    for (var k = 0; k < g.length; k++)
        h = "" == h ? "'" + getColumnValue(b, g[k], a) + "'" : h + (",'" + getColumnValue(b, g[k], a) + "'");

    a = document.getElementById("submitdetail");
    a.mode.value = "DataEntry"; "" == d && (d = "_blank");
    a.target = d;
    "undefined" == typeof a.queryid ? addField(a, "hidden", "queryid", e, "queryid") : a.queryid.value = e;
    d = h;

    b = eval("document.sdiedit.__" + b + "_sdcid.value");
    "undefined" == typeof a.returntolistpage ? addField(a, "hidden", "returntolistpage", "rc?command=page&page=" + f, "returntolistpage") : a.returntolistpage.value = "rc?command=page&page=" + f;
    "undefined" == typeof a.param1 ? addField(a, "hidden", "param1", b, "param1") : a.param1.value = b;
    "undefined" == typeof a.param2 ? addField(a, "hidden", "param2", d, "param2") : a.param2.value = d;
     a.action = "rc?command=page&page=" + c;
     a.keyid1.value = "";
     a.submit()
}
function openViewData(c, d) {
    var e = eval("document.sdiedit.__" + c + "_keycolid1.value"), b = getSelectedRowID(c), f = ""; if (0 == b.length) return top.showMessage(top.selectAtleastOneItemMsg), !1; b = b.split(";"); for (var a = 0; a < b.length; a++)f = "" == f ? getColumnValue(c, b[a], e) : f + (";" + getColumnValue(c, b[a], e)); if ("undefined" == typeof d || 0 == d.length) d = "PopupDataReview"; c = eval("document.sdiedit.__" + c + "_sdcid.value"); sapphire.lookup.util.openWindow("View", sapphire.PRODUCTNAME, "rc?command=page&page=" + d + "&sdcid=" + c + "&keyid1=" +
        f, 800, 600, !1, null, !1)
}
function viewRequestSampleSpec(c) {
    var d = eval("document.sdiedit.__" + c + "_keycolid1.value"), e = getSelectedRowID(c), b = ""; if (0 == e.length) return top.showMessage(top.selectAtleastOneItemMsg), !1; e = e.split(";"); for (var f = 0; f < e.length; f++)b = "" == b ? getColumnValue(c, e[f], d) : b + ("%3B" + getColumnValue(c, e[f], d)); c = []; c.push({ name: "sdcid", id: "sdcid", value: "Sample" }); c.push({ name: "keyid1", id: "keyid1", value: b }); b = sapphire.ajax.util.createForm("rc?command=page&page=LV_ViewSampleSpec", "POST", c, document.body); sapphire.ui.dialog.open("View Sample Specs",
        "rc?command=page&page=LV_ViewSampleSpec", !0, 850, 660, { Close: "this.frame.winclose();" }, b)
}
;

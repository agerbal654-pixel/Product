function PT_AddRequestMaint() {
    this.doLoad = function() {
        var rowCount = sapphire.page.maint.getRowCount();
        for (let i = 0; i < rowCount; i++) {
            var oFacility = document.getElementById("pr" + i + "_submitbydepartmentid");
            if (oFacility) {
                ptAddRequestMaint.setBillingCodeBasedOnFacility(oFacility, i);
            }
        }
    };
    this.setBillingCodeBasedOnFacility = function(obj, rowID) {
        var facility = obj.value;
        if (facility.length > 0) {
            var oBillingCode = document.getElementById("pr" + rowID + "_u_billingcode");
            if (oBillingCode) {
                sapphire.ajax.callClass("com.labvantage.pso.coorstek.ajax.PSOAjaxUtil", "ptAddRequestMaint.callback_BillingCodeBasedOnFacility", {
                    sqlcode: "10001",
                    departmentid: facility,
                    rowid: rowID,
                    billingcode: "u_billingcode",
                    facilitytype: "u_facilitytype"
                    paramCollection: "rowid;billingcode;facilitytype"
                }, true, true);
            }
            var oFullfillingLab = document.getElementById("pr" + rowID + "_sitedepartmentid");
            if(oFullfillingLab){
                sapphire.ajax.callClass("com.labvantage.pso.coorstek.ajax.PSOAjaxUtil", "ptAddRequestMaint.callback_SiteDepartmentBasedOnFacility", {
                     sqlcode: "10002",
                     departmentid: facility,
                     rowid: rowID,
                     columnid: "departmentid",
                     paramCollection: "rowid;columnid"
                     }, true, true);
            }
        }
    };
    this.callback_BillingCodeBasedOnFacility = function(status, message, output, rowID, billingCode, facilityType) {
        var oBillingCode = document.getElementById("pr" + rowID + "_" + billingCode);
        var oFacilityType = document.getElementById("pr" + rowID + "_" + facilityType);
        if (status == "Error") {
            if (oBillingCode) {
                oBillingCode.value = "";
                sapphire.events.fireEvent(oBillingCode, "change");
            }
             if (oFacilityType) {
                  oFacilityType.value = "";
                  sapphire.events.fireEvent(oFacilityType, "change");
             }
            sapphire.alert(message);
            return false;
        }
        if (oBillingCode) {
            oBillingCode.value = output[0].u_billingcode;
            sapphire.events.fireEvent(oBillingCode, "change");
        }
        if (oFacilityType) {
             oFacilityType.value = output[0].u_facilitytype;
             sapphire.events.fireEvent(oFacilityType, "change");
         }
    };

       this.callback_SiteDepartmentBasedOnFacility = function(status, message, output, rowID, columnID) {
            var oFullfillingLab = document.getElementById("pr" + rowID + "_site"+columnID);
            if (status == "Error") {
                if (oFullfillingLab) {
                    oFullfillingLab.value = "";
                    sapphire.events.fireEvent(oFullfillingLab, "change");
                }
                sapphire.alert(message);
                return false;
            }
            if (oFullfillingLab) {
                oFullfillingLab.value = output[0].departmentid;
                sapphire.events.fireEvent(oFullfillingLab, "change");
            }
        };

}
if (typeof(ptAddRequestMaint) == 'undefined') {
    var ptAddRequestMaint = new PT_AddRequestMaint();
}
sapphire.events.attachEvent(window, "load", ptAddRequestMaint.doLoad);
/**
 * Copyright (c) 2014 Software Point Oy. All rights reserved.
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to licence terms.
 */

/**
 * JavaScript file for SPC dashboards
 *
 * $Author: amaire $
 * $Revision: 1.1 $
 * $Date: 2022/03/02 07:27:38 $
 *
 * User: ltn
 * Date: 25.9.2017
 */

/*global $, sapphire, top, setKeyidValues, dynamicmaint, insertNewItem_linkedsdi, contextJS, paramitemJS, dashboard, openWindow */

//noinspection JSLint
/**
 * @namespace Holds all SPC functionality
 * @property {string} defaultErrorCallback - Default error callback function to use if none specified
 */
var SPC = SPC || {};

SPC.loader = [];
SPC.isNewDashBoard = false;

var ISDEBUGMODE = false;

SPC.setNewDashBoard = function() {
    SPC.isNewDashBoard = true;

    if (ISDEBUGMODE) {
        console.log('SPC - setnewDashboard');
    }

    /* START FIX LV 8.4 DASHBOARD IN A DIALOG */

    if ($("#request_SPC_ControlChartsByQuery").css("top") === "5px") {
        $("#request_SPC_ControlChartsByQuery").css("top", "40px")
    }

    /* END FIX LV8.4 DASHBOARD IN A DIALOG */
};

SPC.addDashBoardParameter = function(paramid, paramvalue) {

    var param;
    var paramitems;

    if (ISDEBUGMODE) {
        console.log('SPC - adddashboardparameter' + paramid + ": " + paramvalue);
    }


    if (SPC.isNewDashBoard) {
        groupGizmo.parameters.set($("[fieldlabel=pointsback]").parents('.dashboardparameters').attr("gridid"), paramid, paramvalue);
    } else {
        paramitems = dashboard.parameters.getCollection("paramitems");
        param = paramitems.find("paramid", paramid);
        if (param === null || param === undefined) {
            var parameter = sapphire.util.propertyList.create();
            parameter.set("paramid", paramid);
            parameter.set("value", paramvalue);
            paramitems.add(parameter);
        } else {
            dashboard.updateParameter(paramid, paramvalue);
        }

    }
};



SPC.addReloadQueue = function(gizmoid) {
    if (ISDEBUGMODE) {
        console.log('SPC - addReloadQueue gizmo: ' + gizmoid);
    }
    if (top.document.readyState === "complete" && !SPC.isNewDashBoard) {
        dashboard.refreshGizmo(dashboard.currentTab, gizmoId , false);
    }   else {

        SPC.loader.push(gizmoid);
    }

};

SPC.clearReloadQueue = function() {
    SPC.loader = [];
};

SPC.refresh = function() {
    if (ISDEBUGMODE) {
        console.log('SPC - refresh');
    }
    var i;
    for (i=0; i < SPC.loader.length; i = i + 1) {
        sapphire.page.getTop().dashboard.refreshGizmo(dashboard.currentTab, SPC.loader[i], false);
    }
};


SPC.refreshNewDashboard = function() {
    if (ISDEBUGMODE) {
        console.log('SPC - refreshNewDashboard');
    }
    var i;
    var selector = "";
    for (i=0; i < SPC.loader.length; i = i + 1) {
        if (i > 0) {
           selector = selector + ",";
        }
        selector = selector + "[gizmodefid=" + SPC.loader[i] + "]";
    }
    if (selector.length > 0) {
        groupGizmo.grid.refresh(undefined,$(selector)) ;
    }
};

SPC.refreshNewDashboardGizmo = function (gizmoid) {
    if (ISDEBUGMODE) {
        console.log('SPC - refreshNewDashboardGizmo: ' + gizmoid);
    }
    var selector = "[gizmodefid=" + gizmoid + "]";
    groupGizmo.grid.refresh(undefined, $(selector));

};

SPC.save = function (gizmoId, controlCardId, gizmoElementId) {

    if (controlCardId !== undefined && controlCardId.length > 0) {
        var className;
        className = 'com.softwarepoint.spc.ajax.GizmoManager';
        var callback;
        callback = 'SPC.gizmoManagerCallback';
        var callProperties;
        callProperties = {"gizmoid": gizmoId, "ccparamitem": controlCardId, "gizmoelementid": gizmoElementId, "mode":"save"};
        var post;
        post = true;
        var synchronous;
        synchronous = false;
        var errorCallback;
        errorCallback = "";
        sapphire.ajax.callClass(className, callback, callProperties, post, synchronous, errorCallback);
    } else {
        sapphire.alert("Please select Control Card ID");
    }

};

SPC.resetGizmo = function (gizmoId) {
    var className;
    className = 'com.softwarepoint.spc.ajax.GizmoManager';
    var callback;
    callback = 'SPC.gizmoManagerCallback';
    var callProperties;
    callProperties = {"mode": "reset", "gizmoid": gizmoId};
    var post;
    post = true;
    var synchronous;
    synchronous = false;
    var errorCallback;
    errorCallback = "";
    sapphire.ajax.callClass(className, callback, callProperties, post, synchronous, errorCallback);

};

SPC.gizmoManagerCallback= function(callProperties) {
    if (ISDEBUGMODE) {
        console.log('SPC - gizmoManagerCallback: ');
    }
    var gizmoElementId = callProperties.gizmoid;
    SPC.refreshGizmo(gizmoElementId);
};

SPC.refreshGizmo = function(gizmodefid) {
    groupGizmo.grid.refresh($("[fieldlabel=pointsback]").parents('.dashboardparameters').attr("gridid"),$("[gizmodefid=" + gizmodefid + "]")) ;
};


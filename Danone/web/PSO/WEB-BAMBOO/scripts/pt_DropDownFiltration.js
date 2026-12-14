/*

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

* @author tathagatad
* @version : tathagatad $
            : 23-06-2024 $
            : /extra/CVS/profserv/DanoneWorld/java//pt_DropDownFiltration $
            : $
            : pt_DropDownFiltration $
*/
var LABVANTAGE_CVS_ID = "$$";
var frame = top.maint_iframe;

function UsageDecisionNew() {
    this.dropDownFiltration = function () {
        var stPalletIds = frame.sapphire.page.maint.getFieldValue('u_palletid');

        var arrPalletIds = stPalletIds.split(';');

        for(var i = 0; i < arrPalletIds.length; i++ ){

            var elStatus = frame.document.getElementById('pr'+i+'_status');
            if(elStatus != null && elStatus.options.length > 0){
                for(var j=elStatus.options.length-1; j>=0;j-- ){
                    elStatus.options[j] = null;
                }
            }

            if( frame.document.getElementById('pr'+i+'_usageDecision').value === '' ){
                elStatus.options[0]=new Option(' ',' ');
                elStatus.options[1]=new Option('Approved', '0');
                elStatus.options[2]=new Option('Reworked', '1');
                elStatus.options[3]=new Option('Rejected', '2');
            }
            else{
                  elStatus.options[0]=new Option(' ',' ');
                  elStatus.options[1]=new Option('Rejected after Approved', '8');
                  elStatus.options[2]=new Option('Reworked after Approved', '9');
            }
        }
    }
    this.dropDownFiltration2 = function() {
        var stPalletIds = frame.sapphire.page.maint.getFieldValue('u_palletid');

        var arrPalletIds = stPalletIds.split(';');

        for (var i = 0; i < arrPalletIds.length; i++) {

            var elStatus = frame.document.getElementById('pr' + i + '_status');

            if (frame.document.getElementById('pr' + i + '_usageDecision').value === '') {
                var elStatus = frame.document.getElementById('pr' + i + '_status');
                if (elStatus != null && elStatus.options.length > 0) {
                    for (var j = elStatus.options.length - 1; j >= 1; j--) {
                        if ((elStatus.options[j].value != '0') &&
                            (elStatus.options[j].value != '1') &&
                            (elStatus.options[j].value != '2'))
                            elStatus.options[j] = null;
                    }
                }
            } else {
                var elStatus = frame.document.getElementById('pr' + i + '_status');
                if (elStatus != null && elStatus.options.length > 0) {
                    for (var j = elStatus.options.length - 1; j >= 1; j--) {
                        if ((elStatus.options[j].value != '8') &&
                            (elStatus.options[j].value != '9'))
                            elStatus.options[j] = null;
                    }
                }
            }
        }
    }
    }

var usageDecisionNew = new UsageDecisionNew();

frame.sapphire.events.attachEvent(window, 'onload', usageDecisionNew.dropDownFiltration2);
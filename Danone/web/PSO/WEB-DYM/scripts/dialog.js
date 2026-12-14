/*
 * Copyright (c) 2015 Software Point Oy.  All rights reserved.
 *
 * Project: DYNAMICMAINT
 *
 * This software is the proprietary information of Software Point Oy.
 * Use is subject to license terms.
 */

/**
 * @namespace Holds all DynamicMaintenance functionality
 */
var DYM = DYM || {};

DYM.Dialog = function () {
    "use strict";

    var self,
        dialog,
        dialogShadow,
        dialogHead;

    self = this;

    /**
     * Opens a dialog object.
     *
     * @param {object|undefined} parentObject - the parent object where the dialog is added. Default is document.body.
     * @param {number} width - dialog width
     * @param {number} height - dialog height
     * @param {string} title - title in the top of the dialog
     * @param {string} html - dialog content HTML
     * @param {object} buttons - button collection. Id is the button text and value is the function to be executed.
     * @returns {HTMLElement}
     */
    this.open = function (parentObject, width, height, title, html, buttons) {
        var bodyElem,
            modalCover,
            mainTable,
            top,
            left,
            tr1,
            tr,
            td,
            headerTable,
            input,
            contentTable,
            button,
            buttonConf,
            buttonFunc,
            moveObjects;

        if (parentObject == undefined) {
            parentObject = document.body;
        }

        if (width === undefined) {
            width = 300;
        }
        if (height === undefined) {
            height = 200;
        }

        top = ((window.innerHeight || document.body.clientHeight) - height) / 2;
        left = ((window.innerWidth || document.body.clientWidth) - width) / 2;

        bodyElem = document.getElementById("pagebody");
        if (!bodyElem) {
            bodyElem = document.getElementById("layoutbody");
        }
        modalCover = sapphire.ui.modalCover.create(DYM.Dialog.modalCoverId, bodyElem, 10);
        modalCover.style.zIndex = 50;
        sapphire.ui.modalCover.show(modalCover);


        dialog = document.createElement("div");
        dialog.id = "dym_dialog";
        parentObject.appendChild(dialog);
        dialog.className = "dialog_sapphire";
        dialog.style.height = height + "px";
        dialog.style.width = width + "px";
        dialog.style.top = top + "px";
        dialog.style.left = left + "px";
        dialog.style.zIndex = 51;

        moveObjects = [];
        if (!sapphire.browser.mobile) {
            dialogShadow = document.createElement("div");
            dialogShadow.id = "dym_dialog_shadow";
            parentObject.appendChild(dialogShadow);
            dialogShadow.className = "dialog_shadow";
            dialogShadow.style.height = height + "px";
            dialogShadow.style.width = width + "px";
            dialogShadow.style.top = (top + 2) + "px";
            dialogShadow.style.left = (left + 2) + "px";
            //dialogShadow.style.zIndex = 201;
            moveObjects = [dialogShadow];
        }

        mainTable = document.createElement("table");
        mainTable.id = "dlg_main0";
        mainTable.style.width = "100%";
        mainTable.style.height = "100%";
        mainTable.cellPadding = 0;
        mainTable.cellSpacing = 0;
        mainTable.style.border = 0;
        mainTable.style.tableLayout = "fixed";
        dialog.appendChild(mainTable);
        tr1 = mainTable.insertRow(-1);
        td = tr1.insertCell(-1);
        td.className = "dialog_contents_headl";

        headerTable = document.createElement("table");
        td.appendChild(headerTable);
        headerTable.style.width = "100%";
        headerTable.style.height = "100%";
        headerTable.cellPadding = 0;
        headerTable.cellSpacing = 0;
        headerTable.style.border = 0;

        tr = headerTable.insertRow(-1);
        tr.style.height = "5px";
        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "nw-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'nw');
        });
        td = tr.insertCell(-1);
        td.style.cursor = "n-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'n');
        });
        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "ne-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'ne');
        });


        tr = headerTable.insertRow(-1);
        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "w-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'w');
        });
        td = tr.insertCell(-1);

        td = tr1.insertCell(-1);
        td.className = "dialog_contents_head dialog_contents_title";
        headerTable = document.createElement("table");
        td.appendChild(headerTable);
        headerTable.style.width = "100%";
        headerTable.style.height = "100%";
        headerTable.cellPadding = 0;
        headerTable.cellSpacing = 0;
        headerTable.style.border = 0;
        tr = headerTable.insertRow(-1);
        tr.style.height = "5px";
        td = tr.insertCell(-1);
        td.style.cursor = "n-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'n');
        });
        tr = headerTable.insertRow(-1);
        tr.style.height = "5px";
        dialogHead = tr.insertCell(-1);
        dialogHead.id = "dlg_head0";
        dialogHead.className = "dialog_contents_title";
        dialogHead.innerHTML = title;

        td = tr1.insertCell(-1);
        td.className = "dialog_contents_headr";
        td.align = "right";
        headerTable = document.createElement("table");
        td.appendChild(headerTable);
        headerTable.style.width = "100%";
        headerTable.style.height = "100%";
        headerTable.cellPadding = 0;
        headerTable.cellSpacing = 0;
        headerTable.style.border = 0;
        tr = headerTable.insertRow(-1);
        tr.style.height = "5px";
        td = tr.insertCell(-1);
        td.colSpan = 2;
        td.style.cursor = "n-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'n');
        });
        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "ne-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'ne');
        });

        tr = headerTable.insertRow(-1);
        //note: max button omitted
        td = tr.insertCell(-1);
        td.style.verticalAlign = "top";
        td.style.textAlign = "right";
        input = document.createElement("input");
        input.type = "image";
        td.appendChild(input);
        input.style.width = "14px";
        input.id = "dlgClose0";
        input.className = "dialog_contents_headbtn";
        input.src = "WEB-CORE/images/dlgclose.jpg";
        sapphire.events.attachEvent(input, "onmousedown", function () {
            self.close();
        });
        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "e-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'e');
        });


        tr = mainTable.insertRow(-1);
        td = tr.insertCell(-1);
        td.colSpan = 3;
        td.id = "dlg_body0";
        td.className = "dialog_contents_body";

        headerTable = document.createElement("table");
        td.appendChild(headerTable);
        headerTable.style.width = "100%";
        headerTable.style.height = "100%";
        headerTable.cellPadding = 0;
        headerTable.cellSpacing = 0;
        headerTable.style.border = 0;
        tr = headerTable.insertRow(-1);
        tr.style.height = "5px";
        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "w-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'w');
        });
        td = tr.insertCell(-1);
        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "e-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'e');
        });
        tr = headerTable.insertRow(-1);
        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "w-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'w');
        });

        td = tr.insertCell(-1);
        contentTable = document.createElement("table");
        td.appendChild(contentTable);
        contentTable.cellPadding = 0;
        contentTable.cellSpacing = 5;
        contentTable.style.height = "100%";
        contentTable.style.width = "100%";
        contentTable.style.tableLayout = "fixed";
        contentTable.style.border = 0;
        tr1 = contentTable.insertRow(-1);
        td = tr1.insertCell(-1);
        td.id = "dlg_content0";
        td.className = "dialog_contents_body_msg";
        td.vAlign = "top";
        td.align = "left";
        td.style.padding = "0px";
        td.innerHTML = html;

        tr1 = contentTable.insertRow(-1);
        tr1.style.height = "25px";
        td = tr1.insertCell(-1);
        td.align = "right";
        td.id = "dlg_btns0";
        td.className = "dialog_contents_body_btn";
        for (buttonConf in buttons) {
            if (buttons.hasOwnProperty(buttonConf)) {
                button = document.createElement("button");
                td.appendChild(button);
                button.innerHTML = buttonConf;
                buttonFunc = buttons[buttonConf];
                attachButtonEvent(button, buttonFunc);
            }
        }


        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "e-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'e');
        });

        tr = headerTable.insertRow(-1);
        tr.style.height = "5px";
        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "sw-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'sw');
        });
        td = tr.insertCell(-1);
        td.style.cursor = "s-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 's');
        });
        td = tr.insertCell(-1);
        td.style.width = "5px";
        td.style.cursor = "se-resize";
        sapphire.events.attachEvent(td, "onmousedown", function () {
            sapphire.ui.resize.start(dialog, moveObjects, 'se');
        });

        sapphire.ui.dragdrop.registerDragObject(dialogHead, dialog, false);
        sapphire.ui.dragdrop.setFollowElements(dialogHead, moveObjects);
        sapphire.util.dom.setAttribute(dialog, "reset", false);

        return dialog;
    };

    function attachButtonEvent(button, buttonFunc) {
        if (typeof buttonFunc === "function") {
            sapphire.events.attachEvent(button, "click", buttonFunc);
        } else if (typeof buttonFunc === "string") {
            sapphire.events.attachEvent(button, "click", function () {
                eval(buttonFunc);
            });
        }
    }

    this.close = function () {
        sapphire.ui.modalCover.remove(DYM.Dialog.modalCoverId);
        sapphire.ui.dragdrop.unregisterDragObject(dialogHead);
        if (dialogShadow) {
            dialogShadow.parentNode.removeChild(dialogShadow);
        }
        if (dialog) {
            dialog.parentNode.removeChild(dialog);
        }
    };

    this.getDialog = function () {
        return dialog;
    }

};

DYM.Dialog.modalCoverId = "dymDialogModalCover";

/**
 * Closes the currently active dialog.
 */
DYM.Dialog.close = function () {
    var dialogShadow,
        dialog,
        dialogHead;

    sapphire.ui.modalCover.remove(DYM.Dialog.modalCoverId);
    dialogHead = document.getElementById("dlg_head0");
    if (dialogHead) {
        sapphire.ui.dragdrop.unregisterDragObject(dialogHead);
    }
    dialogShadow = document.getElementById("dym_dialog_shadow");
    if (dialogShadow) {
        dialogShadow.parentNode.removeChild(dialogShadow);
    }
    dialog = document.getElementById("dym_dialog");
    if (dialog) {
        dialog.parentNode.removeChild(dialog);
    }
};
/*global sapphire */
/*jslint vars:true*/

function GridHandler(idgrid, popupmenuname, elementid, totalrows, totalcols, menushadowname, menublocker, isDynamicDataentryIn) {
    "use strict";
    this.gridDocument = document;
    if ( typeof(oDoc) != 'undefined'){
        this.gridDocument = oDoc;
    }
    var __oBod = this.gridDocument.body;
    __oBod.onmouseup = bodyMouseUp;
    __oBod.onmousedown = bodyMouseDown;
    __oBod.onclick = hideContextMenu;
    __oBod = undefined;

    if ( !sapphire.browser.ie ){
        $(this.gridDocument.body ).bind('paste', {grid:this}, function(e){
            var grid = e.data.grid;
            var val = e.originalEvent.clipboardData.getData('text');
            if (grid.hasSelection() || val.indexOf( "\r\n" ) > -1) {
                grid.doPaste(val);
                sapphire.events.cancelEvent(e, true);
                sapphire.logger.debug( 'Paste completed.' );
            }
        } ). bind('cut', {grid:this}, function(e){
            var grid = e.data.grid;
            if (grid.hasSelection()) {
                e.originalEvent.clipboardData.setData('text/plain', grid.doCopy(true));
                sapphire.events.cancelEvent(e, true);
                sapphire.logger.debug( 'Cut completed.' );
            }
        } ).bind('copy', {grid:this}, function(e){
            var grid = e.data.grid;
            if (grid.hasSelection()) {
                e.originalEvent.clipboardData.setData('text/plain', grid.doCopy(false));
                sapphire.events.cancelEvent(e, true);
                sapphire.logger.debug( 'Copy completed.' );
            }
        });
    }

    var self = this;
    var iLength1, row, element, fAE;

    var starttime = new Date().getTime();
    this.menushadowname = (typeof(menushadowname)!='undefined'?menushadowname:(menushadowname = (popupmenuname+'shadow')));
    this.menublocker = (typeof(menublocker)!='undefined'?menublocker:(menublocker = (popupmenuname+'selectblocker')));
    this.popupmenuname = popupmenuname;
    this.cells = [];
    this.elementid = elementid;
    this.containingdiv = null;
    this.dontUseHiddenFields = false; // added feature so that tabs can be used
    this.allowCherryPicking = false; //dataentry grid feature
    this.currentSelectedRange = null;
    this.isDynamicDataentry = false;
    if (isDynamicDataentryIn === true) {
        this.isDynamicDataentry = true;
    }


    var start = new Date().valueOf();
    if ( idgrid != null && idgrid.length > 0 ) {
        this.totalrows = idgrid.length;
        this.totalcols = idgrid[0].length;
        var iLength1 = this.totalrows;
        for ( var row = 0; row < iLength1; row ++ ) {
            this.cells[row] = [];
            var iLength2 = this.totalcols;
            for (var col = 0; col < iLength2; col++) {
                if ( typeof(idgrid[row][col]) != 'undefined' && idgrid[row][col].length > 0 ) {
                    var fieldid = idgrid[row][col];

                    var element = this.gridDocument.getElementById( fieldid );
                    if ( element != null ) {
                        var fAE = function(sE, vF){
                            sapphire.events.attachEvent(element, sE, vF);
                        };
                        this.cells[row][col] = element;
                        element.handler = this;
                        fAE("onfocus", cellFocus);
                        fAE("onkeydown", cellKeyDown);
                        if (sapphire.browser.ie || sapphire.browser.webkit) {
                            fAE("onmousedown", cellMouseDown);
                            fAE("onmouseup", cellMouseUp);
                            fAE("onmouseover", cellMouseOver);
                            fAE( "onmouseout", cellMouseOut );
                        }
                        else {
                            fAE("onmousedown", cellAltMouseDown);
                        }
                        fAE("oncontextmenu", cellContextMenu);
                        element.indexrow = row;
                        element.indexcol = col;
                        element.originalBackgroundColor = element.style.backgroundColor;
                    }
                    else {
                        this.cells[row][col] = null;
                    }
                }
                else {
                    this.cells[row][col] = null;
                }
            }
        }
    }
    else if (totalrows > 0) {
        this.totalrows = totalrows;
        this.totalcols = totalcols;

        // Initialize rows
        var iLength1 = this.totalrows;
        for ( var row = 0; row < iLength1; row ++ ) {
            this.cells[row] = [];
        }

        // find all the input elements
		var allelements = this.gridDocument.forms["frmDataEntry"].elements;
        var total = allelements.length;


        // Run through each and initialize the element array
        for (var item = 0; item < total; item++) {
			var element = allelements[item];
            var fAE = function(sE, vF){
                sapphire.events.attachEvent(element, sE, vF);
            };
            var gridrow = sapphire.util.dom.getAttribute( element, 'gridrow' );
            var gridcol = sapphire.util.dom.getAttribute( element, 'gridcol' );
			if ( gridrow != null && gridrow.length > 0 && gridcol != null && gridcol.length > 0 ) {
                this.cells[gridrow.valueOf()][gridcol.valueOf()] = element;
                element.handler = this;
                fAE("onfocus", cellFocus);
                fAE("onkeydown", cellKeyDown);
                if (sapphire.browser.ie || sapphire.browser.webkit) {
                    fAE("onmousedown", cellMouseDown);
                    fAE("onmouseover", cellMouseOver);
                    fAE("onmouseup", cellMouseUp);
                }
                else {
                    fAE("onmousedown", cellAltMouseDown);
                }

                fAE("oncontextmenu", cellContextMenu);
                element.indexrow = gridrow.valueOf();
                element.indexcol = gridcol.valueOf();
                element.originalBackgroundColor = element.style.backgroundColor;
            }
        }
    }
    else {
        this.totalrows = idgrid.length;
        this.totalcols = 0;
    }


    this.selecting = false;
    this.hasselectedcells = false;
    this.selectstartrow = -1;
    this.selectstartcol = -1;
    this.selectendrow = -2;
    this.selectendcol = -2;
    this.lastselectendrow = -2;
    this.lastselectendcol = -2;
    this.currentrow = 0;
    this.currentcol = 0;


    this.destroy = function () {
        this.reset(); // remove events
        this.cells = [];
        this.totalrows = 0;
        this.totalcols = 0;
    };

    this.reset = function () {
        var iTotalRows = this.totalrows;
        var iTotalCols = this.totalcols;

        for (var row = 0; row < iTotalRows; row++) {
            for (var col = 0; col < iTotalCols; col++) {
				if ( this.cells[row][col] != null ) {
                    var element = this.cells[row][col];
                    var fDE = function (sE, vF) {
                        sapphire.events.detachEvent(element, sE, vF);
                    };

                    fDE("onfocus", cellFocus);
                    fDE("onkeydown", cellKeyDown);
                    if (sapphire.browser.ie || sapphire.browser.chrome) {
                        fDE("onmousedown", cellMouseDown);
                        fDE("onmouseover", cellMouseOver);
                        fDE("onmouseup", cellMouseUp);

                    }
                    else {
                        fDE("onmousedown", cellAltMouseDown);
                    }
                    fDE("oncontextmenu", cellContextMenu);
                    //need to reset bgcolor if has selected block
                }
            }
        }
    };

    this.getPopupMenu = function (oDoc) {
        if ( typeof(oDoc) == 'undefined' ){
            oDoc = this.gridDocument;
        }
        return oDoc.getElementById(this.popupmenuname);
    };

    this.getMenuShadow = function (oDoc) {
        if ( typeof(menushadowname) != 'undefined' ){
            if ( typeof(oDoc) == 'undefined' ){
                oDoc = this.gridDocument;
            }
            return oDoc.getElementById(this.menushadowname);
        }
        else {
            return null;
        }
    };

    this.getMenuSelectBlocker = function (oDoc) {
        if ( typeof(this) != 'undefined' ){
            if ( typeof(oDoc) == 'undefined' ){
                oDoc = this.gridDocument;
            }
            return oDoc.getElementById(this.menublocker);
        }
        else {
            return null;
        }
    };

    this.getFilldown = function (oDoc) {
        if ( typeof(oDoc) == 'undefined' ){
            oDoc = this.gridDocument;
        }
        return oDoc.getElementById(this.elementid + 'filldown');
    };

    this.getFillacross = function (oDoc) {
        if ( typeof(oDoc) == 'undefined' ){
            oDoc = this.gridDocument;
        }
        return oDoc.getElementById(this.elementid + 'fillacross');
    };

    this.getSep1 = function (oDoc) {
        if ( typeof(oDoc) == 'undefined' ){
            oDoc = this.gridDocument;
        }
        return oDoc.getElementById(this.elementid + 'sep1_1');
    };

    this.getSep2 = function (oDoc) {
        if ( typeof(oDoc) == 'undefined' ){
            oDoc = this.gridDocument;
        }
        return oDoc.getElementById(this.elementid + 'sep1_2');
    };

    this.getCurrentRow = function () {
        return this.currentrow;
    };

    /**
     * Appends the given array at the end of cells collection
     */
    this.appendRow = function( idarray ) {
        var elementarray = [];
        var iLength = idarray.length;
        for (var col = 0; col < iLength; col++) {
            var element = this.gridDocument.getElementById(idarray[col]);
            if ( element != null ) {
                elementarray.push(element);

                element.handler = this;
                var fAE = function(sE, vF){
                    sapphire.events.attachEvent(element, sE, vF);
                };
                fAE("onfocus", cellFocus);
                fAE("onkeydown", cellKeyDown);

                if (sapphire.browser.ie || sapphire.browser.webkit) {
                    fAE("onmousedown", cellMouseDown);
                    fAE("onmouseover", cellMouseOver);
                    fAE("onmouseup", cellMouseUp);
                    fAE( "onmouseout", cellMouseOut ); //DYM-ADDITION TO FIX SMR-2710
                }
                else {
                    fAE("onmousedown", cellAltMouseDown);
                }
                fAE("oncontextmenu", cellContextMenu);
                element.indexrow = this.cells.length;
                element.indexcol = col;
                element.originalBackgroundColor = element.style.backgroundColor;
            }
            else {
                elementarray.push(null);
            }
        }
        this.cells.push(elementarray);

        this.totalrows = this.cells.length;
        this.totalcols = idarray.length;
    };

    /**
     * Removes the given row from cells collection
     */
    this.removeRow = function (row) {
        if (row >= 0 && row < this.cells.length) {
            var iLength = this.totalrows - 1;
            for (var x = row; x < iLength; x++) {
                this.moveRowDown(x);
            }
            this.cells.pop();
            this.totalrows = this.cells.length;
        }
    };

    /**
     * Moves the given row up by one position in cells collection
     */
    this.moveRowUp = function (row) {
        if (row > 0 && row < this.cells.length) {
            this.swapRow(row, parseInt(row) - 1);
        }
    };

    /**
     * Moves the given row down by one position in cells collection
     */
    this.moveRowDown = function (row) {
        if (row >= 0 && row < this.cells.length - 1) {
            this.swapRow(row, parseInt(row) + 1);
        }
    };

    /**
     * Swaps the fromRow with toRow in cells collection
     */
    this.swapRow = function (fromRow, toRow) {
        var temp = this.cells[fromRow].slice(0);
        this.cells[fromRow] = this.cells[ toRow ].slice(0);
        this.cells[toRow] = temp;
        var iTotalCols = this.totalcols;
        for (var col = 0; col < iTotalCols; col++) {
            try {
                this.cells[fromRow][col].indexrow = parseInt(fromRow);
                this.cells[toRow][col].indexrow = parseInt(toRow);
            } catch (exception) {
            }
        }
    };

    this.setFocus = function (elementid) {
		var element = this.gridDocument.getElementById( elementid );
		if ( element != null ) {
            this.currentrow = element.indexrow;
            this.currentcol = element.indexcol;
            this.showCurrentFocus();
        }
    };


    var __tog = null;
    var __lastfocused = null;
    this.showCurrentFocus = function (force) {
        var cell = this.cells[this.currentrow][this.currentcol];
		if ( cell != null && ( cell.tagName != 'SELECT' || force ) ) {
            if (__tog != null){
                window.clearTimeout(_tog);
                __tog = null;
            }
            if ( __lastfocused != cell ) {
                __lastfocused = cell;
                if ( cell.tagName == 'SELECT' ) {
                    __tog = window.setTimeout( function () {
            try {
                            __tog = null;
                cell.focus();
            } catch (err) {
                        }

                    }, 50 );
                }
                else {
                    try {
                        cell.focus();
                    }
                    catch ( err ) {
                    }
                }
            }

        }
    };

    this.clearSelection = function () {
        if (this.hasselectedcells) {
            this.selecting = false;
            this.selectstartrow = -1;
            this.selectstartcol = -1;
            this.selectendrow = -2;
            this.selectendcol = -2;
            this.showSelection();
            this.hasselectedcells = false;
        }

        //need to clear cherry picked cells too
        var iTotalRows = this.totalrows;
        var iTotalCols = this.totalcols;
        for (var row = 0; row < iTotalRows; row++) {
            for (var col = 0; col < iTotalCols; col++) {
                var element = this.cells[row][col];
				if ( element != null ) {
                    element.style.backgroundColor = element.originalBackgroundColor;
                }
            }
        }
        hideContextMenu();
    };

    this.showSelection = function () {
        this.hasselectedcells = false;
        if (this.lastselectstartrow >= 0) {
            var fromrow = Math.min( this.lastselectstartrow, this.lastselectendrow );
            var torow = Math.max( this.lastselectstartrow, this.lastselectendrow );
            var fromcol = Math.min( this.lastselectstartcol, this.lastselectendcol );
            var tocol = Math.max( this.lastselectstartcol, this.lastselectendcol );
            for ( var row = fromrow; row <= torow; row ++ ) {
                for ( var col = fromcol; col <= tocol; col ++ ) {
                    var element = this.cells[row][col];
                    if ( element != null ) {
                        if ( element.type == 'checkbox' ) {
                            element.parentElement.style.backgroundColor = element.originalBackgroundColor;
                        }
                        else {
                            element.style.backgroundColor = element.originalBackgroundColor;
                        }
                    }
                }
            }
        }
        if (this.selectstartrow >= 0) {
            this.hasselectedcells = true;
			var fromrow = Math.min( this.selectstartrow, this.selectendrow );
			var torow = Math.max( this.selectstartrow, this.selectendrow );
			var fromcol = Math.min( this.selectstartcol, this.selectendcol );
			var tocol = Math.max( this.selectstartcol, this.selectendcol );
            var lastelement;
			for ( var row = fromrow; row <= torow; row ++ ) {
				for ( var col = fromcol; col <= tocol; col ++ ) {
					var element = this.cells[row][col];
					if ( element != null ) {
                        if ( element.type == 'checkbox' ) {
                            element.parentElement.style.backgroundColor = "lightsteelblue";
                        }
                        element.style.backgroundColor = "lightsteelblue";
                        this.hasselectedcells = true;
                        lastelement = element;
                    }
                }
            }
            if ( lastelement != null ) {
                this.showCurrentFocus( true );
            }
        }
        this.lastselectendrow = this.selectendrow;
        this.lastselectendcol = this.selectendcol;
        this.lastselectstartrow = this.selectstartrow;
        this.lastselectstartcol = this.selectstartcol;
    };

    this.getAllCells = function () {
        var allCells = [];
        var count = 0;
        var iTotalRows = this.totalrows;
        var iTotalCols = this.totalcols;
        for (var row = 0; row < iTotalRows; row++) {
            for (var col = 0; col < iTotalCols; col++) {
                allCells[count++] = this.cells[row][col];
            }
        }
        return allCells;
    };

    this.getSelected = function () {
        var selected = "";
        var iTotalRows = this.totalrows;
        var iTotalCols = this.totalcols;
        for (var row = 0; row < iTotalRows; row++) {
            for (var col = 0; col < iTotalCols; col++) {
                var element = this.cells[row][col];
                if (this.isSelected(element)) {
                    selected += ";" + element.id;
                }
            }
        }
		return selected.length == 0 ? this.cells[this.currentrow][this.currentcol].id : selected.substring( 1 );
    };

    this.getSelectedCells = function () {
        var selected = [];
        var count = 0;
        var iTotalRows = this.totalrows;
        var iTotalCols = this.totalcols;
        for (var row = 0; row < iTotalRows; row++) {
            for (var col = 0; col < iTotalCols; col++) {
                var cell = this.cells[row][col];
                if (this.isSelected(cell)) {
                    selected[count++] = cell;
                }
            }
        }
		if ( selected.length == 0 ) {
            selected[0] = this.cells[this.currentrow][this.currentcol];
        }
        return selected;
    };

    this.isSelected = function (element) {
        var sBG = (element != null ? element.style.backgroundColor:"").toLowerCase();
        return sBG == "lightsteelblue" || sBG == "rgb(176, 196, 222)" || sBG.toUpperCase() == "#b0c4de";
    };

    this.hasSelection = function () {
        return this.hasselectedcells;
    };

    this.getAvailCell = function (iStartCol, oCells, iColumns, lLeft) {
        var iCell = -1;
        for (var iIndex = iStartCol; lLeft ? iIndex > -1 : iIndex < iColumns; lLeft ? iIndex-- : iIndex++) {
            if (typeof(oCells[iIndex]) != 'undefined'){
                iCell = iIndex;
                break;
            }
        }
        return iCell;
    };

    this.move = function (deltarow, deltacol, select, wrap) {
        var row = this.currentrow;
        var col = this.currentcol;
        var loop = true;
        var iTotalRows = this.totalrows;
        var iTotalRowsMin1 = this.totalrows - 1;
        var iTotalCols = this.totalcols;
        var iTotalColsMin1 = this.totalcols - 1;

        if ( typeof(wrap) == 'undefined' ){
            wrap = false;
        }

        if (( this.currentrow + deltarow > -1 && this.currentrow + deltarow < this.cells.length )) {
            do {
                // skip hidden rows and columns
                row += deltarow;
                col += deltacol;
                var oRow = this.cells[row];
                if ( typeof( oRow ) == 'undefined' ){
                    if (wrap) this.wrapRow(deltarow);
                    break;
                }
                else {
                    col = this.getAvailCell(col, oRow, iTotalCols, deltacol < 0);
                    var oCell = oRow[col];
                    if ( typeof( oCell ) == 'undefined' || oCell == null ){
                        if (wrap) this.wrapCol(deltacol);
                        break;
                    }
                    else {
                        while ( oRow != null && oCell != null && !this.isElementDisplayed( oCell, true ) ){
                            row += deltarow;
                            col += deltacol;
                            oRow = this.cells[row];
                            if ( typeof( oRow ) == 'undefined' ){
                                oCell = undefined;
                                if (wrap) this.wrapRow(deltarow);
                                break;
                            }
                            else {
                                col = this.getAvailCell(col, oRow, iTotalCols, deltacol < 0);
                                oCell = oRow[col];
                            }
                        }
                        if ( typeof( oCell ) == 'undefined' ){
                            if (wrap) this.wrapCol(deltacol);
                            break;
                        }
                        else {
                            if (select) {
                                if (row <= 0 || col <= 0 || row >= iTotalRowsMin1 || col >= iTotalColsMin1) {
                                    loop = false;
                                }
                            }
                            else {
                                if (row < 0 && col > 0) {
                                    row += iTotalRows;
                                    if (col > 0) col -= 1;
                                }
                                if (row >= iTotalRows && col < iTotalColsMin1) {
                                    row -= iTotalRows;
                                    if (col < iTotalColsMin1) col += 1;
                                }

                                if (col < 0 && row > 0) {
                                    col += this.totalcols;
                                    if (row > 0) row -= 1;
                                }
                                else if (col >= iTotalCols && row < iTotalRowsMin1) {
                                    col -= iTotalCols;
                                    if (row < iTotalRowsMin1) row += 1;
                                }

                                if (( row <= 0 && col <= 0 ) || ( row >= iTotalRowsMin1 && col >= iTotalColsMin1 )) {
                                    loop = false;
                                }

                            }
                            if (row < 0) row = 0;
                            if (col < 0) col = 0;
                            if (row > iTotalRowsMin1) row = iTotalRowsMin1;
                            if (col > iTotalColsMin1) col = iTotalColsMin1;
                            // break out if reach end
                            if ( this.cells[row][col] != null ) {
                                this.currentrow = row;
                                this.currentcol = col;
                                loop = false;
                            }
                        }
                    }
                }
            }
            while (loop);
        }
        else {
            if (wrap) this.wrapRow(deltarow);
        }
        if (select) {
            this.selecting = true;
            this.selectendrow = this.currentrow;
            this.selectendcol = this.currentcol;
            this.showSelection();
        }
        else {
            this.clearSelection();
        }
    };

    this.wrapRow = function (deltarow) {
        if (deltarow < 0) {
            for ( var i = this.totalrows - 1; i > -1; i-- ){
                this.currentrow = i;
                var row = this.cells[i];
                if ( typeof( row ) != 'undefined' && this.isElementDisplayed( row[this.currentcol], true ) ){
                    break;
                }
            }
        }
        else {
            for ( var i = 0; i < this.totalrows; i++ ){
                this.currentrow = i;
                var row = this.cells[i];
                if ( typeof( row ) != 'undefined' && this.isElementDisplayed( row[this.currentcol], true ) ){
                    break;
                }
            }
        }
    };

    this.wrapCol = function (deltacol) {
        if (deltacol < 0) {
            for ( var i = this.totalcols - 1; i > -1; i-- ){
                this.currentcol = i;
                var row = this.cells[this.currentrow];
                if ( typeof(row) != 'undefined' ){
                    var cell = row[i];
                    if ( typeof( cell ) != 'undefined' && this.isElementDisplayed( cell, true ) ){
                        break;
                    }
                }
            }
        }
        else {
            for ( var i = 0; i < this.totalcols; i++ ){
                this.currentcol = i;
                var row = this.cells[this.currentrow];
                if ( typeof(row) != 'undefined' ){
                    var cell = row[i];
                    if ( typeof( cell ) != 'undefined' && this.isElementDisplayed( cell, true ) ){
                        break;
                    }
                }
            }
        }
    };

    this.moveRow = function (delta, select, wrap) {
        this.move(delta, 0, select, wrap);
    };

    this.moveCol = function (delta, select, wrap) {
        this.move(0, delta, select, wrap);
    };

    this.cut = function () {
        this.copy(true);
    };

    this.setValue = function (element, value) {
        if ( element.nodeName == "SELECT" ) {
            var originalvalue = element.value;
            element.value = value;
            if ( element.value != value ) {
                element.value = originalvalue;
            }
            else {
                sapphire.events.fireEvent(element, 'change');
            }
        }
        else {
            element.value = value;
            if ( element.nodeName == 'DIV' ) {
                sapphire.util.dom.setAttribute( element, "value", value );
                sapphire.events.fireEvent(element, 'blur');
            }
            else if (element.onchange) {
                var maxlength = sapphire.util.dom.getAttribute(element, 'maxLength');
                if ( maxlength != null && element.value.length > maxlength ) {
                    element.value = element.value.substring(0, maxlength);
                }
                sapphire.events.fireEvent(element, 'change');
            }
        }
    };

    this.del = function () {
        var fromrow = Math.min(this.selectstartrow, this.selectendrow);
        var torow = Math.max(this.selectstartrow, this.selectendrow);
        var fromcol = Math.min(this.selectstartcol, this.selectendcol);
        var tocol = Math.max(this.selectstartcol, this.selectendcol);
        for (var row = fromrow; row <= torow; row++) {
            for (var col = fromcol; col <= tocol; col++) {
                var element = this.cells[row][col];
                if ( this.isSelected(element) && element.edit != 'text' && !element.readOnly &&
                    this.isElementDisplayed(element, true, true)) { // addional check to see if element is visable
                    this.setValue(element, "");
                }
            }
        }
    };

    this.doCopy = function(cut){
        var value = '';
            var singlecell = false;
            if (this.selectendrow < 0) {
                this.selectstartrow = this.currentrow;
                this.selectendrow = this.currentrow;
                this.selectstartcol = this.currentcol;
                this.selectendcol = this.currentcol;
                singlecell = true;
            }
            var fromrow = Math.min(this.selectstartrow, this.selectendrow);
            var torow = Math.max(this.selectstartrow, this.selectendrow);
            var fromcol = Math.min(this.selectstartcol, this.selectendcol);
            var tocol = Math.max(this.selectstartcol, this.selectendcol);

            for (var row = fromrow; row <= torow; row++) {
                var rowvalue = "";
                for (var col = fromcol; col <= tocol; col++) {
                    rowvalue += "\t";
                    var element = this.cells[row][col];
                    if (( singlecell || this.isSelected(element) ) &&
                        this.isElementDisplayed(element, true, true)) { // addional check to see if element is visable
                        rowvalue += element.value;
                    if ( cut & ( element.readOnly == undefined || !element.readOnly ) ) this.setValue( element, "" );
                    }
                }
            if ( rowvalue.length > 0 ) value += (row > 0 ? "\r\n" : "") + ( this.isPassword( element ) ? " " : rowvalue.substring( 1 ) );
            }
        return value;

    }

	this.copy = function( cut ){
		if ( arguments == 0 ) cut = false;
        var oDoc = this.gridDocument;
        if ( this.hasSelection() ){
            var value = "";

            value = this.doCopy(cut);

            if (value.length > 0) {
                var gridclipboard = oDoc.getElementById("clipboard");
                gridclipboard.value = value.indexOf( "\n" ) == 0 ? value.substring( 1 ) : value;
                gridclipboard.style.display='block';
                gridclipboard.select();
                oDoc.execCommand( "copy" );
                gridclipboard.style.display='none';
            }
        }
        else if (!this.isPassword(this.cells[this.currentrow][this.currentcol])) {
            var range;
            var currcell = this.cells[this.currentrow][this.currentcol];
            var popup = this.getPopupMenu();
            if ( this.currentSelectedRange != null && popup.style.display != 'none' ) {
                range = this.currentSelectedRange;
                this.currentSelectedRange = null;
                if (cut && this.cutCheck(currcell, '')) {
                    range.execCommand("Cut");
                }
                else if (this.copyCheck(currcell, '')) {
                    range.execCommand("Copy");
                }
            }
            else {
                if (cut && this.cutCheck(currcell, '')) {
                    oDoc.execCommand("Cut");
                }
                else if (this.copyCheck(currcell, '')) {
                    oDoc.execCommand("Copy");
                }
            }
        }
        hideContextMenu();
    };

    this.isPassword = function (e) {
        if ( e != undefined && e.type != undefined && e.type == "password" ) {
            return true;
        }
        else {
            return false;
        }
    };

    this.pasteCheck = function (element, type) {
        if ( type == 'full' ){
            return ( !element.readOnly || element.edit == 'lookup' ) &&
                         element.released != 'Y' &&
                this.isElementDisplayed(element, true, true);
        }
        else {
            return !element.readOnly;
        }
    };

    this.cutCheck = function(element, type ){
        if ( element.readOnly == undefined || element.readOnly == null ) {
            return true;
        }
        return !element.readOnly;
    };

    this.copyCheck = function(element, type ){
        return true;
    };

    this.doPaste = function(value){
        var startrow = this.currentrow;
        var startcol = this.currentcol;
        if (this.hasselectedcells) {
            startrow = Math.min(this.selectstartrow, this.selectendrow);
            startcol = Math.min(this.selectstartcol, this.selectendcol);
        }

            var rowvalue = value.split("\r\n");//\r causes select pasting to blank value
            var iLength1 = rowvalue.length;
            for (var row = 0; row < iLength1; row++) {
                if (startrow + row < this.totalrows) {
                    var colvalue = rowvalue[row].split("\t");
                    var iLength2 = colvalue.length;
                    for (var col = 0; col < iLength2; col++) {
                        if (startcol + col < this.totalcols) {
                        var element = this.cells[startrow + row][startcol + col];
                        if ( element != null && this.pasteCheck(element,'full') ) {
                                this.setValue(element, colvalue[col]);
                            }
                        }
                    }
                }
            }
        }

    this.paste = function(pastedText) {
        var oDoc = this.gridDocument;
        var value = '';
        var gridclipboard = oDoc.getElementById( "clipboard" );
        gridclipboard.style.display = "block";
        gridclipboard.innerText = "";
        var temp = gridclipboard.createTextRange();
        temp.execCommand( "Paste" );
        gridclipboard.style.display = "none";
        value = gridclipboard.innerText;

        if ( value.indexOf( "\r\n" ) > -1 || this.hasSelection() ){ // only replace if multiline pasting
            this.doPaste(value);
        }
        else {
            var startrow = this.currentrow;
            var startcol = this.currentcol;
            if ( this.hasselectedcells ) {
                startrow = Math.min( this.selectstartrow, this.selectendrow );
                startcol = Math.min( this.selectstartcol, this.selectendcol );
            }
            var range;
			var element = this.cells[startrow][startcol];
            if ( element != null && this.pasteCheck(element,'simple') ){
                var popup = this.getPopupMenu();
                if ( this.currentSelectedRange != null && popup.style.display != 'none' ) {
                    range = this.currentSelectedRange;
                    this.currentSelectedRange = null;
                    element.focus();
                    range.execCommand("Paste");
                }
                else {
                    element.focus();
                    oDoc.execCommand("Paste");
                }
            }
        }
        hideContextMenu();
	};

    //NOTE: DYM specific code here, added "&& (sapphire.util.dom.getAttribute(element, "islocked") !== "Y") && (sapphire.util.dom.getAttribute(element, "released") !== "Y");"
    this.fillCheck = function (element, startelement, type) {
        if (type == 'down'){
            return ( !element.readOnly || sapphire.util.dom.getAttribute(element,'edit') == 'lookup' || ( sapphire.util.dom.getAttribute(element,'datatype') == 'D' && !element.readOnly ) ) &&
                 element.released != 'Y' &&
                this.isElementDisplayed(element, true, true) && (sapphire.util.dom.getAttribute(element, "islocked") !== "Y") && (sapphire.util.dom.getAttribute(element, "released") !== "Y");
        }
        else {
            return ( !element.readOnly || sapphire.util.dom.getAttribute(element,'edit') == 'lookup' || sapphire.util.dom.getAttribute(element,'datatype') == 'D' ) &&
                 element.released != 'Y' &&
                this.isElementDisplayed(element, true, true) && (sapphire.util.dom.getAttribute(element, "islocked") !== "Y") && (sapphire.util.dom.getAttribute(element, "released") !== "Y");
        }
    };

    this.fillDown = function () {
		start = Number( this.selectstartcol );
        var end = Number(this.selectendcol);
        if (this.selectstartcol > this.selectendcol) {
            start = this.selectendcol;
            end = this.selectstartcol;
        }
        for (var col = start; col >= 0 && col <= end; col++) {
            var startelement = this.cells[this.selectstartrow][col];
			if ( startelement != null ) {
                var value = startelement.value;
                if ( value == null ) {//radio
                    value = sapphire.util.dom.getAttribute( startelement,'value' );
                }

                // GS FK
                var fkkey = typeof(startelement.dataset.fkmaster) != 'undefined' && typeof(startelement.dataset.fkkey) != 'undefined' ? startelement.dataset.fkkey : '';
                var relvals = typeof(startelement.dataset.relcols) != 'undefined' && typeof(startelement.dataset.relvals) != 'undefined' ? startelement.dataset.relvals : '';
                for (var row = this.selectstartrow + 1; row <= this.selectendrow; row++) {
                    var element = this.cells[row][col];
					if ( element != null && this.fillCheck(element, startelement,'down') ) {
                        // GS FK
                        if (fkkey.length > 0){
                            element.dataset.fkkey = fkkey;
                        }
                        // GS Filldown
                        if (relvals.length > 0){
                            element.dataset.relvals = relvals;
                        }


                        // GS check related cols and filldown
                        if (typeof(element.id) !='undefined' && typeof(element.dataset.relcols) != 'undefined' && element.dataset.relcols.length > 0){
                            var relcols = element.dataset.relcols.split(';');
                            var relvalues = relvals.split(';');
                            var oi = typeof(startelement.dataset.fkmaster) != 'undefined' ? element.id.substr(0, element.id.indexOf(startelement.dataset.fkmaster) ) : (element.id.substr( 0, element.id.indexOf('_') ) + '_');

                            for ( var i = 0; i < relcols.length; i++ ){
                                var relcol = relcols[i];
                                if ( !element.id.endsWith('_' + relcol)){
                                    // ignore this el
                                    var sid = oi + relcol;
                                    var f2 = document.getElementById(sid);
                                    if (f2 !== null){
                                        this.setValue( f2, relvalues.length >= i ? relvalues[i] : '' );
                                    }
                                }
                            }
                        }
                        // --

                        this.setValue(element, value);


                        // GS FK check if primary fk then also set secondary
                        //if (typeof(element.id) !='undefined' && typeof(element.dataset.fkmaster) != 'undefined'){
                        //    if ( typeof(element.dataset.fkmaster2) != 'undefined' && element.dataset.fkmaster2.length > 0 && element.id.endsWith('_' + element.dataset.fkmaster)){
                        //        // is primary
                        //        var fksec = $('#' + element.id.replace('_' + element.dataset.fkmaster, '_' + element.dataset.fkmaster2));
                        //        if (fksec.length > 0){
                        //            var fkk = fkkey.split(';');
                        //            this.setValue( fksec[0], fkk.length > 1 ? fkk[1] : '' );
                        //        }
                        //    }
                        //}
                        // --

                        if ( element.type == 'checkbox' ) {
                            if ( element.checked != startelement.checked ) {
                            if ( !sapphire.browser.ie ) {
                                    element.checked = startelement.checked
                                    sapphire.events.fireEvent(element, 'change');
                            }
                                else {
                            sapphire.events.fireEvent(element, 'click');
                        }
                    }
                }
            }
        }
			}
		}
        hideContextMenu();
	};

    this.fillAcross = function () {
        var value = "";
        for (var row = this.selectstartrow; row >= 0 && row <= this.selectendrow; row++) {
            var startelement = this.cells[row][this.selectstartcol];
			if ( startelement != null && !this.isPassword( startelement ) ) {
                value = startelement.value;
				if ( value != null && value.length > 0 ) {
                    for (var col = this.selectstartcol + 1; col <= this.selectendcol; col++) {
                        var element = this.cells[row][col];
						if ( element != null && this.fillCheck(element, startelement,'across') ) {
                            this.setValue(element, value);
                            if ( element.type == 'checkbox' ) {
                                element.checked = startelement.checked;
                                //sapphire.events.fireEvent(element, 'change');
                                sapphire.events.fireEvent(element, 'click');
                            }

                        }
                    }
                }
            }
        }
        hideContextMenu();
	};

    // will check if an element is displayed. If checkDirectParents is true then it will also
    // look at the td and tr elements to see if they are visible.
    this.isElementDisplayed = function (element, checkDirectParents) {
        var out;
        var classArray;
        out = true;
        if ( element != null && this.dontUseHiddenFields == true ){
            if ( element.style.display.toLowerCase() == 'none' ){
                out = false;
            }
            else if ( sapphire.browser.ie && element.currentStyle.display.toLowerCase() == 'none' ){
                out = false;
            }  else if (!sapphire.browser.ie && window.getComputedStyle(element, null).display == 'none'  ) {
                out = false;
            }
            else {
                var oParent = element.parentElement;
                if ( checkDirectParents == true &&
                     oParent != null &&
                     oParent.tagName.toLowerCase() == 'td' ){
                    while ( oParent != null ){
                        element = oParent;
                        oParent = element.parentElement;
                        if ( element.tagName.toLowerCase() == 'table' ){
                            break; // only go up to table level
                        }
                        else if ( element.style.display.toLowerCase() == 'none' ){
                            out = false;
                            break;
                        }
                        else if (sapphire.browser.ie && element.currentStyle.display.toLowerCase() == 'none' ){
                            out = false;
                            break;
                        } else if (!sapphire.browser.ie && window.getComputedStyle(element, null).display == 'none' ){
                            out = false;
                            break;
                        }
                    }
                }
            }
        }
        return out;
    };

    this.selectColumn = function (col) {
        this.selectstartrow = 0;
        this.selectstartcol = col;
        this.selectendrow = this.totalrows - 1;
        this.selectendcol = col;
        __lastfocused = null;
        this.currentrow = 0;
        this.currentcol = col;
        this.showSelection();
    };

    this.selectRow = function (row) {
        this.selectstartrow = row;
        this.selectstartcol = 0;
        this.selectendrow = row;
        this.selectendcol = this.totalcols - 1;
        this.showSelection();
    };

    this.selectAll = function () {
        this.selectstartrow = 0;
        this.selectstartcol = 0;
        this.selectendrow = this.totalrows - 1;
        this.selectendcol = this.totalcols - 1;
        this.showSelection();
    };

    this.setContainingdiv = function( divid ) {
	    this.containingdiv = this.gridDocument.getElementById( divid );
    }
}

function cellFocus(e) {
	var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
	if ( element != null ) {
        handler = element.handler;
		if ( handler != null ) {
            handler.currentrow = eval(element.indexrow);
            handler.currentcol = eval(element.indexcol);
            handler.showCurrentFocus();

            if (!handler.hasSelection()) {
                handler.selectstartrow = eval(element.indexrow);
                handler.selectstartcol = eval(element.indexcol);
            }
        }
    }
}

var currX = 0;

function cellAltMouseDown(e) {
    var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
    handler = element.handler;
    if (e.ctrlKey && element.handler.allowCherryPicking) {
        if ( handler.currentrow != 0 || handler.currentcol != 0 || ( handler.selectstartrow != -1 && handler.selectstartcol != -1 ) ) {
            handler.cells[handler.currentrow][handler.currentcol].style.backgroundColor = "lightsteelblue";
        }
        //cherry pick selecting
        element.style.backgroundColor = "lightsteelblue";
        element.handler.hasselectedcells = true;
    }
    else if (e.shiftKey) {
        handler.selectendrow = eval(element.indexrow);
        handler.selectendcol = eval(element.indexcol);
        handler.showSelection();
        element.handler.hasselectedcells = true;
    }
    else {
        var but = sapphire.events.util.getButton(e);
        if ( but == 1 ) {
            handler.clearSelection();
        }
    }
}

function cellMouseDown(e) {
    var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
    if ( e.ctrlKey && element.handler.allowCherryPicking ) {
    handler = element.handler;
        if ( handler.currentrow != 0 || handler.currentcol != 0 || ( handler.selectstartrow != -1 && handler.selectstartcol != -1 ) ) {
            handler.cells[handler.currentrow][handler.currentcol].style.backgroundColor = "lightsteelblue";
        }
        //cherry pick selecting
        element.style.backgroundColor = "lightsteelblue";
        element.handler.hasselectedcells = true;
    }
    else if (e.shiftKey) {
        //extending selecting block;
        //select block to the cell of the event
        handler.selectendrow = eval(element.indexrow);
        handler.selectendcol = eval(element.indexcol);
        handler.showSelection();
        element.handler.hasselectedcells = true;
    }
    else {
        currX = element.ownerDocument.body.scrollLeft;
        if ( element != null ) {
            handler = element.handler;
            if ( handler != null ) {
                var but = sapphire.events.util.getButton(e);
                if ( but == 1 ) {
                    handler.clearSelection();
                    handler.selecting = true;
                    handler.selectstartrow = eval(element.indexrow);
                    handler.selectstartcol = eval(element.indexcol);
                    //NOTE: DYM-240 SMR-3663specific code here: enabled right button (2) for context menu when focusing on only one cell.
                } else if (but == 2
                    && (eval(element.indexrow) < handler.selectstartrow || eval(element.indexrow) > handler.selectendrow)
                    && (eval(element.indexcol) < handler.selectendrow || eval(element.indexcol) > handler.selectendcol)) {
                    handler.clearSelection();
                    handler.selecting = true;
                    handler.selectstartrow = eval(element.indexrow);
                    handler.selectstartcol = eval(element.indexcol);
                    element.style.backgroundColor = "lightsteelblue";
                    element.handler.hasselectedcells = true;
                    handler.selectendrow = eval(element.indexrow);
                    handler.selectendcol = eval(element.indexcol);
                    //NOTE: DYM-240 SMR-3663specific code ends
                }
                else {
                    if (!handler.isSelected(element)) {
                        handler.clearSelection();
                    }
                }
            }
        }
    }
}


function cellMouseUp(e) {
    currY = 0;
	var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
	if ( element != null ) {
        handler = element.handler;
		if ( handler != null ) {
            if ( element.nodeName == 'SELECT' && handler.selecting && handler.hasSelection() ) {
                handler.showCurrentFocus(true);
            }
            handler.selecting = false;
        }
    }
}

function cellMouseOut( e ) {
    if ( sapphire.browser.ie ) {
        var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
        var oBody = element.ownerDocument.body;
        if ( oBody.selecting && element != null ) {
            element.blur();
        }
    }
}

function cellMouseOver(e) {
    var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
    var oBody = element.ownerDocument.body;
    if (oBody.selecting && element != null ) {
        if ( sapphire.browser.ie ) {
            element.focus();
        }
        handler = element.handler;
        if (handler != null) {
            var iX = e.clientX;
            var iY = e.clientY;
            var canScroll = true;
            try{
                canScroll = (handler.elementid.length == 0 || typeof(dataView) == 'undefined' || !dataView.isDataView(handler.elementid));
            }
            catch(ex){
                //
            }
            if (element.indexrow != null && handler.selecting) {
                if ( canScroll ) {
                if (iY < 150) {
                        if ( handler.containingdiv != null ) divScroll( 'up', handler.containingdiv );
                        else {
                            window.scrollBy( 0, -20 );
                        }
                }
                else if (iY > oBody.clientHeight - 100) {
                        if ( handler.containingdiv != null ) divScroll( 'down', handler.containingdiv );
                        else {
                            window.scrollBy( 0, 20 );
                        }
                }
                if (iX > oBody.clientWidth - 100) {
                        if ( handler.containingdiv != null ) divScroll( 'right', handler.containingdiv );
                    else {
                            window.scrollBy( 20, 0 );
                    }
                }
                    else if ( ( iX < 200 ) || ( handler.containingdiv != null && ( iX - dd_getOffsetLeft( handler.containingdiv ) ) < 150 ) ) {
                        if ( handler.containingdiv != null ) {
                        divScroll('left', handler.containingdiv);
                    }
                    else {
                            window.scrollBy( -20, 0 );
                        }
                    }
                }
                handler.selectendrow = eval(element.indexrow);
                handler.selectendcol = eval(element.indexcol);
                handler.showSelection();
            }
        }
    }
}

function cellKeyDown(e) {
    var lForce = false;
    var lFocus = false;
    var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
	if ( element != null ) {
        handler = element.handler;
		if ( handler != null ) {
            var code = e.keyCode;
            var shift = e.shiftKey;
            var control = e.ctrlKey;

            switch (code) {
                case 37:	// Left arrow
                    if (shift && handler.hasSelection()) {
                        handler.moveCol(-1, true);
                        sapphire.ui.util.cancelEvent(e);
                        lFocus = true;
                    }
                    break;
                case 39:	// Right arrow
                    if (shift && handler.hasSelection()) {
                        handler.moveCol(1, true);
                        sapphire.ui.util.cancelEvent(e);
                        lFocus = true;
                    }
                    break;
                case 38:	// Up Arrow
                    if ( element.nodeName == 'SELECT' ){
                        if ( shift ) {
                            e.preventDefault();
                        }
                        if (handler.hasSelection() || shift) {
                            handler.moveRow(-1, shift, !shift);
                            sapphire.ui.util.cancelEvent(e);
                            lFocus = true;
                        }
                    }
                    else if ( 'Y' != sapphire.util.dom.getAttribute( element, 'insuggestmode' ) ) {
                        handler.moveRow(-1, shift, !shift);
                        lFocus = true;
                    }
                    break;
                case 40:	// DownArrow
                    if ( element.nodeName == 'SELECT' ){
                        if ( shift ) {
                            e.preventDefault();
                        }
                        if (handler.hasSelection() || shift) {
                            handler.moveRow(1, shift, !shift);
                            sapphire.ui.util.cancelEvent(e);
                            lFocus = true;
                        }
                    }
                    else if ( 'Y' != sapphire.util.dom.getAttribute( element, 'insuggestmode' ) ) {
                        handler.moveRow(1, shift, !shift);
                        lFocus = true;
                    }
                    break;
                case 13: 	// Return
				    if ( element.nodeName != 'TEXTAREA' && element.className.indexOf('htmleditor_container') == -1 ) {
                        handler.moveRow(shift ? -1 : 1, false, true);
                        sapphire.ui.util.cancelEvent(e);
                        lForce = true;
                        lFocus = true;
                    }
                    break;
                case 9: 	// tab
                    if ( element.nodeName != 'TEXTAREA' && element.className.indexOf('htmleditor_container') == -1 ) {
                        var cr = handler.currentrow;
                        var cc = handler.currentcol;
                        handler.moveCol(shift ? -1 : 1, false, true);
                        if (!shift && cc > handler.currentcol) { // has wrapped
                            handler.moveRow(1, false, true);
                            if (cr < handler.currentrow) { // has not wrapped
                                sapphire.ui.util.cancelEvent(e);
                                lFocus = true;
                            }
                            else {
                                lFocus = false;
                            }
                        }
                        else if (shift && cc < handler.currentcol) { // has wrapped
                            handler.moveRow(-1, false, true);
                            if (cr > handler.currentrow) { // has not wrapped
                                sapphire.ui.util.cancelEvent(e);
                                lFocus = true;
                            }
                            else {
                                lFocus = false;
                            }
                        }
                        else if ( cc == handler.currentcol && handler.totalrows > 1 ){ // only one column
                            if (!shift) {
                                handler.moveRow(1, false, true);
                                if (cr < handler.currentrow) { // has not wrapped
                                    sapphire.ui.util.cancelEvent(e);
                                    lFocus = true;
                                }
                                else {
                                    lFocus = false;
                                }
                            }
                            else {
                                handler.moveRow(-1, false, true);
                                if (cr > handler.currentrow) { // has not wrapped
                                    sapphire.ui.util.cancelEvent(e);
                                    lFocus = true;
                                }
                                else {
                                    lFocus = false;
                                }
                            }
                        }
                        else {
                            sapphire.ui.util.cancelEvent(e);
                            lFocus = true;
                        }
                        lForce = true;
                    }
                    if ( sapphire.browser.ie ) {
                        e.preventDefault();
                    }
                    break;
                case 46:	// del
                    if (handler.hasSelection()) {
                        handler.del();
                        sapphire.ui.util.cancelEvent(e);
                        lFocus = true;
                    }
                    break;
                case 68:	// D
                    if ( control ) {
                        if ( handler.hasSelection() ) {
                            handler.fillDown();
                        sapphire.ui.util.cancelEvent(e);
                            e.preventDefault();
                            lFocus = true;
                        }
                    }
                    break;
                case 67:	// C
                    if ( control && sapphire.browser.ie ) {
                        handler.copy();
                        sapphire.ui.util.cancelEvent(e);
                        lFocus = true;
                    }
                    break;
                case 86:	// V
					if ( control && sapphire.browser.ie) {
						handler.paste();
                        sapphire.ui.util.cancelEvent(e);
                        lFocus = true;
                    }
                    break;
                case 88:	// X
					if ( control && sapphire.browser.ie) {
						handler.cut();
                        sapphire.ui.util.cancelEvent(e);
                        lFocus = true;
                    }
                    break;
            }
            if (lFocus) {
                handler.showCurrentFocus(lForce);
            }
        }
    }
}

function cellContextMenu(e) {
    var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
    sapphire.logger.debug( 'cellContextMenu called on ' + element );
    var consumed = false;
    var showfilldown = false;
    if ( element != null ) {
        var handler = element.handler;
        if ( handler == null && element.parentElement != null ) {
            element = element.parentElement;
            handler = element.handler;
            if ( handler == null && element.parentElement != null ) {//radio
                element = element.parentElement;
                handler = element.handler;
            }
        }
		if ( handler != null ) {
            var lSel = handler.isSelected(element)
                && element.indexrow >= handler.selectstartrow
                && element.indexrow <= handler.selectendrow
                && element.indexcol >= handler.selectstartcol
                && element.indexcol <= handler.selectendcol;
            if ( lSel ){
                var oDoc = element.ownerDocument;
                handler.currentSelectedRange = (oDoc.selection) ? oDoc.selection.createRange() : oDoc.createRange();
                var sep1_1 = null;
                var filldown = null;
                var fillacross = null;
                var sep1_2 = null;
                var shadow = null;
                var ofd = oDoc.getElementById('filldown');
                if ( ofd == undefined || ofd == null ) {
                    filldown = handler.getFilldown(oDoc);
                    fillacross = handler.getFillacross(oDoc);
                    sep1_1 = handler.getSep1(oDoc);
                    sep1_2 = handler.getSep2(oDoc);
                    shadow = handler.getMenuShadow(oDoc);
                }
                if (lSel) {//limit to selected block
                    if ( filldown != null && fillacross != null && sep1_1 != null && sep1_2 != null  ){
                        filldown.style.display = "block";
                        fillacross.style.display = "block";
                        if (sapphire.browser.ie) {
                            sep1_1.style.display = "block";
                            sep1_2.style.display = "block";
                        }
                        else {
                            sep1_1.style.display = "none";
                            sep1_2.style.display = "none";
                        }
                        if ( shadow != null ){
                            shadow.style.height = sapphire.browser.ie ? "100px" : "30px";
                        }
                    }
                    showfilldown = true;
                    consumed = true;
                }
                else {
                    //if ( filldown != null && fillacross != null && sep1_1 != null && sep1_2 != null  ){
                    //    filldown.style.display = "none";
                    //    fillacross.style.display = "none";
                    //    sep1_1.style.display = "none";
                    //    sep1_2.style.display = "none";
                    //    if ( shadow != null ){
                    //        shadow.style.height = "58px";
                    //    }
                    //}
                }
                popupmenu = handler.getPopupMenu(oDoc);
                if ( popupmenu != null && consumed ) {
                    popupmenu.handler = handler;
                    var oBody = sapphire.browser.ie || sapphire.browser.chrome ? oDoc.documentElement : oDoc.body; //Edge
                    var iY = (e.clientY?e.clientY:e.y);//(e.y?e.y:e.clientY);
                    var iX = (e.clientX?e.clientX:e.x);//(e.x?e.x:e.clientX);
                    popupmenu.style.left = (oBody.scrollLeft + iX) + 'px';
                    if ( oBody.clientHeight - iY < 100 ) {
                        popupmenu.style.top = (oBody.scrollTop + iY - 90) + 'px';
                    }
                    else {
                        popupmenu.style.top = (oBody.scrollTop + iY) + 'px';
                    }
                    if ( popupmenu.parentNode.tagName != 'BODY' ) {
                        oDoc.body.appendChild( popupmenu );
                    }
                    popupmenu.style.display='block';
                    popupmenu.style.zIndex='9999';
                    //var selectblocker = oDoc.getElementById(sapphire.util.dom.getAttribute(popupmenu,'selectblockerid'));
                    //if (selectblocker != null ){
                    //    selectblocker.height = showfilldown ? '95' : '55';
                    //}
                    $('.menushadow', popupmenu ).height( $('.menuholder', popupmenu ).height());
                }
            }
        }
    }
    if ( consumed ) {
        sapphire.ui.util.cancelEvent(e);//e.preventDefault();
    }
}

function bodyMouseUp(e) {
    var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
    element.ownerDocument.body.selecting = false;
}

function bodyMouseDown(e) {
    var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
    element.ownerDocument.body.selecting = true;
}

function hideContextMenu() {
    if (popupmenu) popupmenu.style.display = 'none';
}

var currY = 0;
function autoScroll(range, step, e, oBody) {
    if ( typeof(e) == 'undefined' && sapphire.browser.ie ){
        e = event;
    }
    if ( typeof(oBody) == 'undefined' ){
        var element = (typeof(e.srcElement) != 'undefined') ? e.srcElement : e.target;
        oBody = element.ownerDocument.body;
    }
    var wh = oBody.clientHeight;
    var iY = (e.y ? e.y : e.clientY);
    if ( currY == 0 ) currY = iY;
    if (iY > wh - range && iY < wh + range) {
        currY += step;
    } else if (iY > -range && iY < range) {
        currY -= step;
    }
    window.scroll(currX, currY);
}

function divScroll(dir, div) {
    if ( div != null ) {
            if ( dir == 'up' ) {
            div.scrollTop -= 30;
            }
            else if ( dir == 'down' ) {
            div.scrollTop += 30;
            }
            else if ( dir == 'right' ) {
            div.scrollLeft += 50;
            }
        else if ( dir == 'left' ) {
            div.scrollLeft -= 50;
        }
    }
}

var popupmenu;

//scrollable grid stuff
var scrollgridspecmap = [];
var scrollgridusedom = false;
scrollgridspecmap['elements'] = '';
var __rscTimeout = null;
var windowWidth = 0;
var windowHeight = 0;
function initScrollGrid( oDoc ) {
    if ( typeof(oDoc) == 'undefined' || typeof( oDoc.getElementById ) == 'undefined' ){
        oDoc = document;
    }

    if ( windowWidth == window.innerWidth && windowHeight == window.innerHeight ) {//IE trigger false resize events
        return;
    }
    windowWidth = window.innerWidth;
    windowHeight = window.innerHeight;
    __rscTimeout = null;
    var start = new Date().getTime();
    var elements = scrollgridspecmap['elements'].split( '|' );
    //var debug = false;
    //var showtime = false;
    var iLength = elements.length;
    var oBod = oDoc.body;
    for ( var el = 1; el < iLength; el++ ) {
        //if ( debug ) alert( elements[el] );
        var prefix = elements[el];

        var scrolldiv = oDoc.getElementById(prefix +  'br_div');
        var toptable = oDoc.getElementById(prefix +  'top_t');
        var toplefttable = oDoc.getElementById(prefix +  'tl_t');
        var toprighttable = oDoc.getElementById(prefix +  'tr_t');
        var bottomlefttable = oDoc.getElementById(prefix +  'bl_t');
        var bottomrighttable = oDoc.getElementById(prefix +  'br_t');
        var bl_div = oDoc.getElementById(prefix +  'bl_div');
        var tr_div = oDoc.getElementById(prefix +  'tr_div');
        var fixcols = scrollgridspecmap[ prefix + 'fixcols' ];
        var fixcolArrayT;
        var fixcolArrayB;

        cols = scrollgridspecmap[ prefix + 'scrollcols' ];
        var colArrayT;
        var colArrayB;

        rows = scrollgridspecmap[ prefix + 'scrollrows' ];
        var rowArrayL;
        var rowArrayR;

        if ( scrollgridusedom ) {
            if ( fixcols > 0 ) {
                fixcolArrayT = toplefttable.rows[0].cells;
                fixcolArrayB = bottomlefttable.rows[0].cells;
            }

            if ( cols > 0 ) {
                colArrayT = toprighttable.rows[0].cells;
                colArrayB = bottomrighttable.rows[0].cells;
            }

            if ( rows > 0 ) {
                rowArrayL = bottomlefttable.rows;
                rowArrayR = bottomrighttable.rows;
            }
        }
        else {
            fixcolArrayT = new Array( fixcols );
            fixcolArrayB = new Array( fixcols );

            colArrayT = new Array( cols );
            colArrayB = new Array( cols );

            rowArrayL = new Array( rows );
            rowArrayR = new Array( rows );

            for ( var i = 0; i < fixcols; i++ ) {
                fixcolArrayT[i] = oDoc.getElementById( prefix +  'tl_td' + i );
                fixcolArrayB[i] = oDoc.getElementById( prefix +  'bl_td' + i );
            }
            for ( var i = 0; i < cols; i++ ) {
                colArrayT[i] = oDoc.getElementById( prefix +  'tr_td' + i );
                colArrayB[i] = oDoc.getElementById( prefix +  'br_td1_' + i );
            }
            for ( var i = 0; i < rows; i++ ) {
                rowArrayL[i] = oDoc.getElementById( prefix +  'bl_r' + i );
                rowArrayR[i] = oDoc.getElementById( prefix +  'br_r' + i );
            }
        }
        /*if ( showtime ) {
         alert( 'Done setup:' + ( new Date().getTime() - start ) + 'ms' );
         start = new Date().getTime();
         }*/
        _setUpDimensions(fixcols, scrolldiv, toplefttable, bottomlefttable, toprighttable, bottomrighttable, bl_div, tr_div, fixcolArrayT, fixcolArrayB, colArrayT, colArrayB, rowArrayL, rowArrayR, prefix, oBod);
    }
}

function resizeScrollGrid(){
    if (__rscTimeout != null){
        window.clearTimeout( __rscTimeout );
        __rscTimeout = null;
    }
    __rscTimeout = window.setTimeout( 'initScrollGrid()', 500 );
}

function _setUpDimensions(fixcols, scrolldiv, toplefttable, bottomlefttable, toprighttable, bottomrighttable, bl_div, tr_div, fixcolArrayT, fixcolArrayB, colArrayT, colArrayB, rowArrayL, rowArrayR, prefix, oBod) {
    //set fix col width first
    var iCorr = sapphire.browser.ie ? 2 : 1;
    var fixcolwidthArray = new Array(fixcols);
    var fixcoltableWidth = 0;
    for (var i = 0; i < fixcols; i++) {
        var tl_tdWidth = fixcolArrayT[i].clientWidth;
        var bl_tdWidth = fixcolArrayB[i].clientWidth;
        fixcolwidthArray[i] = tl_tdWidth > bl_tdWidth ? tl_tdWidth : bl_tdWidth;
        fixcoltableWidth += fixcolwidthArray[i];
    }
    for ( var i = 0; i < fixcols; i++) {
        if (fixcolArrayT[i].clientWidth != fixcolArrayB[i].clientWidth) {
            fixcolArrayT[i].style.width = (fixcolwidthArray[i]) + 'px';
            fixcolArrayB[i].style.width = (fixcolwidthArray[i]) + 'px';
        }
    }
    toplefttable.style.height = toprighttable.offsetHeight + 'px';
    toplefttable.style.width =  ( fixcoltableWidth ) + 'px';
    bottomlefttable.style.width = ( fixcoltableWidth ) + 'px';

    //now match each column width
    var widthArray = new Array(cols);
    var tableWidth = 0;
    for ( var i = 0; i < cols; i++ ) {
        var tWidth = colArrayT[i].clientWidth;
        var bWidth = colArrayB[i].clientWidth;
        widthArray[i] = ( tWidth > bWidth ? tWidth : bWidth );
        tableWidth += widthArray[i];
    }

    toprighttable.style.width = tableWidth + ( iCorr * cols ) + 'px';
    bottomrighttable.style.width = tableWidth + ( iCorr * cols ) + 'px';

    for ( var i = 0; i < cols; i++ ) {
        colArrayT[i].style.width = (widthArray[i]) + 'px';
        colArrayB[i].style.width = (widthArray[i]) + 'px';
    }

    //now match row height
    var tableHeight= 0;
    for ( var i = 0; i < rows; i++ ) {
        lHeight = rowArrayL[i].offsetHeight;
        rHeight = rowArrayR[i].offsetHeight;
        if ( rHeight != lHeight && rHeight > lHeight ) {
            rowArrayL[i].style.height = ( rHeight ) + 'px';
        }
        else if ( rHeight != lHeight ) {
            rowArrayR[i].style.height = lHeight + 'px';
        }
        tableHeight += rHeight > lHeight ? rHeight : lHeight;
        //if ( debug ) alert( 'leftheight:' + lHeight + '|' + 'rightheight:' + rHeight );
    }

    bottomlefttable.style.height = tableHeight + 'px';
    bottomrighttable.style.height = tableHeight + 'px';

    //now adjust scrollable div size if necessary if inside a tab need to minus some offsets
    rightmargin = scrollgridspecmap[ prefix + 'rightmargin' ];
    bottommargin = scrollgridspecmap[ prefix + 'bottommargin' ];
    if ( rightmargin == null ) rightmargin = 0;
    if ( bottommargin == null ) bottommargin = 0;
    var divheight = window.innerHeight - dd_getOffsetTop( scrolldiv ) - bottommargin;
    if ( divheight < 300 ) divheight = 300;
    var iBW = window.innerWidth;
    var divwidth = iBW - dd_getOffsetLeft( scrolldiv ) - rightmargin;

    var bl_divStyle = bl_div.style;
    var tr_divStyle = tr_div.style;

    if ( divheight > bottomrighttable.offsetHeight ) {
        divheight = bottomrighttable.offsetHeight + 20;
        bl_divStyle.height = divheight;
        scrolldiv.style.height = divheight;
        scrolldiv.style.overflowY = 'hidden';
        tr_div.style.overflowY = 'hidden'
    }
    else {
        bl_divStyle.height = divheight + 'px';
        scrolldiv.style.height = divheight + 'px';
        scrolldiv.style.overflowY = 'scroll';
        tr_div.style.overflowY = 'scroll'
    }
    var iBRTW = bottomrighttable.clientWidth;
    if ( divwidth > iBRTW ) {
        divwidth = iBRTW + 20;
        tr_divStyle.width = divwidth + 'px';
        scrolldiv.style.width = divwidth + 'px';
        scrolldiv.style.overflowX = 'hidden';
        bl_divStyle.overflowX = 'hidden';
    } else {
        tr_divStyle.width = divwidth + 'px';
        scrolldiv.style.width = divwidth + 'px';
        bl_divStyle.overflowX = 'scroll';
        scrolldiv.style.overflowX = 'scroll';
    }
    /*if ( showtime ) {
     alert( 'Done adjustdiv size:' + ( new Date().getTime() - start ) + 'ms' );
     start = new Date().getTime();
     }*/
    //place fixed scroll bars
    var hasXScrollbar = false;
    var hasYScrollbar = false;
    //if ( debug ) alert( scrolldiv.scrollWidth + ":" + scrolldiv.offsetWidth );
    //if ( debug ) alert( scrolldiv.scrollHeight + ":" + scrolldiv.offsetHeight );
    var iSDW = sapphire.browser.ie ? scrolldiv.offsetWidth : scrolldiv.clientWidth;
    if ( scrolldiv.scrollWidth > iSDW ) {
        bl_divStyle.overflowX = 'scroll';
        hasXScrollbar = true;
    }
    if ( scrolldiv.scrollHeight > scrolldiv.offsetHeight ) {
        tr_divStyle.overflowY = 'scroll';
        hasYScrollbar = true;
    }
    if ( !hasXScrollbar && !hasYScrollbar ) {
        bl_div.style.borderRightStyle = 'solid';
        bl_div.style.borderRightColor = 'transparent';
        tr_div.style.borderBottomStyle = 'solid';
        tr_div.style.borderBottomColor = 'transparent';
    }
}

function scrollHeader( bdiv, elementid, oDoc ) {
    if ( typeof(oDoc) == 'undefined'){
        oDoc = document;
    }
    var tr_div = oDoc.getElementById( elementid + 'tr_div' );
    var bl_div = oDoc.getElementById( elementid + 'bl_div' );
    if( tr_div.scrollLeft != bdiv.scrollLeft ) tr_div.scrollLeft = bdiv.scrollLeft;
    if( bl_div.scrollTop = bdiv.scrollTop ) bl_div.scrollTop = bdiv.scrollTop;
}

function NewScrollGrid( oDoc ){
    if ( typeof(oDoc) == 'undefined'){
        oDoc = document;
    }
    this.grids = [];
    this.fixedCol = (typeof(fixed) != 'undefined' ? fixed : 1);
    function setUpWrapper(elementid){
        var w = $('#' + elementid + '_wrapper' );
        var p = w.position();
        var par = w.parents('._body');
        if (par.length == 0 ){
            par = w.parents('.sdctemplatemaintfieldset');
        }
        var $t = ('.gridmaint_table', w);
        var width = 0;
        var $w = $(window);
        var ww = $w.width();
        var hh = $w.height();
        if (typeof(w[0]._right) == 'undefined') {
            w[0]._right = (ww - (w.offset().left + w.outerWidth()));
        }
        if (sapphire.connection.rtl) {
            width = (ww - (w[0]._right) - (par.length > 0 ? parseInt(par.css('padding-left')) : 0 ) - 10)
        }
        else{
            width = (ww - (p.left) - (par.length > 0 ? parseInt(par.css('padding-right')) : 0 ) - 10);
        }

        w.css('width', width + 'px' );

        w.css('max-height', (hh - $t.offset().top - 50) + 'px');
        //w.css('max-height', 300 + 'px');
    }
    this.setUp = function(elementid, fixedCol){
        if (typeof(this.grids[elementid]) == 'undefined') {

            oDoc.body.style.overflowX = 'hidden';
            elementid = (typeof(elementid) != 'undefined' ? elementid : 'maint');
            fixedCol = (typeof(fixedCol) != 'undefined' ? fixedCol : 1);
            setUpWrapper( elementid );
            var h = $( '.grid' + elementid + '_tablehead' );
            $( 'th', h ).height( h.height() );

            var grid = $( '#' + elementid + '_table' ).tableHeadFixer( {left: fixedCol, rtl:sapphire.connection.rtl} );
            this.grids[elementid] = grid;
            //var grid = $('#' + elementid + '_table').tableFreeze({cols: fixedCol});
            //this.grids[elementid] = grid;
            sapphire.events.registerResizeListener( function () {
                new newScrollGrid.resize( elementid );
            } );
        }
    };
    this.resize = function(elementid){
        setUpWrapper(elementid);
        //newScrollGrid.grids[elementid].resetScrollbars();
    }
}
if (typeof(newScrollGrid) == 'undefined'){
    var newScrollGrid = new NewScrollGrid();
}
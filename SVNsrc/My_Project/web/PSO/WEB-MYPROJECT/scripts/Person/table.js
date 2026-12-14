function personRequestTable() {
    this.doOnload = function () {
        if (this._bound) {
            return;
        }
        this._bound = true;

        if (!document.getElementById("person-request-table-style")) {
            var style = document.createElement("style");
            style.id = "person-request-table-style";
            style.textContent =
                "table.person-request-table{" +
                    "width:100%;" +
                    "border-collapse:separate;" +
                    "border-spacing:0;" +
                    "background:#fff;" +
                    "border:1px solid #d5e3f0;" +
                    "border-radius:8px;" +
                    "overflow:hidden;" +
                    "box-shadow:0 1px 3px rgba(13,71,161,0.08);" +
                "}" +
                "table.person-request-table tr.pr-head td{" +
                    "background:#0e639c !important;" +
                    "color:#fff !important;" +
                    "font-size:12px;" +
                    "font-weight:600;" +
                    "letter-spacing:0.03em;" +
                    "padding:9px 12px !important;" +
                    "border:none !important;" +
                    "white-space:nowrap;" +
                    "vertical-align:middle !important;" +
                "}" +
                "table.person-request-table tr.pr-head td a{" +
                    "color:#fff !important;" +
                    "text-decoration:none;" +
                "}" +
                "table.person-request-table tr.pr-row td{" +
                    "padding:8px 12px !important;" +
                    "font-size:13px;" +
                    "color:#263238;" +
                    "border:none !important;" +
                    "border-bottom:1px solid #e8eef4 !important;" +
                    "background:#fff !important;" +
                    "vertical-align:middle !important;" +
                "}" +
                "table.person-request-table tr.pr-row-alt td{" +
                    "background:#f7fbfe !important;" +
                "}" +
                "table.person-request-table tr.pr-row:hover td{" +
                    "background:#e8f3fb !important;" +
                "}" +
                "table.person-request-table tr.pr-row:last-child td{" +
                    "border-bottom:none !important;" +
                "}" +
                "table.person-request-table .pr-request-id{" +
                    "display:inline-block;" +
                    "background:#e3f2fd;" +
                    "color:#0d47a1;" +
                    "font-weight:700;" +
                    "border-radius:4px;" +
                    "padding:2px 8px;" +
                    "letter-spacing:0.03em;" +
                    "text-decoration:none;" +
                "}" +
                "table.person-request-table .pr-status-pill{" +
                    "display:inline-block;" +
                    "padding:2px 10px;" +
                    "border-radius:999px;" +
                    "font-size:12px;" +
                    "font-weight:600;" +
                    "line-height:18px;" +
                    "border:1px solid transparent;" +
                    "white-space:nowrap;" +
                "}" +
                "table.person-request-table .pr-status-initial{background:#e3f2fd;color:#0d47a1;border-color:#90caf9;}" +
                "table.person-request-table .pr-status-accepted{background:#e8f5e9;color:#1b5e20;border-color:#a5d6a7;}" +
                "table.person-request-table .pr-status-pending{background:#fff3e0;color:#e65100;border-color:#ffcc80;}" +
                "table.person-request-table .pr-status-progress{background:#e0f7fa;color:#006064;border-color:#80deea;}" +
                "table.person-request-table .pr-status-completed{background:#e8f5e9;color:#1b5e20;border-color:#81c784;}" +
                "table.person-request-table .pr-status-cancelled{background:#ffebee;color:#b71c1c;border-color:#ef9a9a;}" +
                "table.person-request-table .pr-status-rejected{background:#fce4ec;color:#880e4f;border-color:#f48fb1;}" +
                "table.person-request-table .pr-status-reviewed{background:#ede7f6;color:#4527a0;border-color:#b39ddb;}" +
                "table.person-request-table .pr-status-disposed{background:#eceff1;color:#37474f;border-color:#b0bec5;}" +
                "table.person-request-table .pr-status-default{background:#eceff1;color:#455a64;border-color:#cfd8dc;}" +
                "table.person-request-table td.pr-date{color:#455a64;white-space:nowrap;}" +
                "table.person-request-table td.pr-col-cost{text-align:right !important;}" +
                "table.person-request-table tr.pr-head td.pr-col-cost{text-align:right !important;}" +
                "table.person-request-table .pr-cost{font-weight:700;color:#1b5e20;font-variant-numeric:tabular-nums;}" +
                "table.person-request-table .pr-empty{color:#90a4ae;}";
            document.head.appendChild(style);
        }

        var statusColors = {
            "initial": "pr-status-initial",
            "accepted": "pr-status-accepted",
            "pendingapproval": "pr-status-pending",
            "inprogress": "pr-status-progress",
            "progress": "pr-status-progress",
            "completed": "pr-status-completed",
            "cancelled": "pr-status-cancelled",
            "canceled": "pr-status-cancelled",
            "rejected": "pr-status-rejected",
            "reviewed": "pr-status-reviewed",
            "disposed": "pr-status-disposed"
        };

        function norm(text) {
            return (text || "").replace(/\u00a0/g, " ").replace(/\s+/g, " ").trim().toLowerCase();
        }

        function cellText(cell) {
            return (cell.innerText || cell.textContent || "").replace(/\u00a0/g, " ").trim();
        }

        function isPlain(cell) {
            return cell.querySelector("a, input, select, textarea, img, button") === null;
        }

        function rowLabels(row) {
            var labels = [];
            for (var i = 0; i < row.cells.length; i++) {
                labels.push(norm(cellText(row.cells[i])));
            }
            return labels;
        }

        function findGrid() {
            var tables = document.querySelectorAll("table");
            for (var t = 0; t < tables.length; t++) {
                var table = tables[t];
                if (!table.rows || table.rows.length < 2) {
                    continue;
                }
                for (var r = 0; r < table.rows.length; r++) {
                    var labels = rowLabels(table.rows[r]);
                    if (labels.indexOf("request id") !== -1 &&
                        labels.indexOf("status") !== -1 &&
                        labels.indexOf("total cost") !== -1) {
                        return { table: table, headerIndex: r, labels: labels };
                    }
                }
            }
            return null;
        }

        function paintEmpty(cell) {
            if (cell.querySelector(".pr-empty") || !isPlain(cell)) {
                return;
            }
            var mark = document.createElement("span");
            mark.className = "pr-empty";
            mark.textContent = "—";
            cell.textContent = "";
            cell.appendChild(mark);
        }

        function paintRequest(cell) {
            var text = cellText(cell);
            if (!text) {
                return;
            }
            var link = cell.querySelector("a");
            if (link) {
                link.classList.add("pr-request-id");
                return;
            }
            if (cell.querySelector(".pr-request-id") || !isPlain(cell)) {
                return;
            }
            var badge = document.createElement("span");
            badge.className = "pr-request-id";
            badge.textContent = text;
            cell.textContent = "";
            cell.appendChild(badge);
        }

        function paintStatus(cell) {
            if (cell.querySelector(".pr-status-pill")) {
                return;
            }
            var text = cellText(cell);
            if (!text) {
                paintEmpty(cell);
                return;
            }
            if (!isPlain(cell)) {
                return;
            }
            var key = text.toLowerCase().replace(/[\s_-]/g, "");
            var pill = document.createElement("span");
            pill.className = "pr-status-pill " + (statusColors[key] || "pr-status-default");
            pill.textContent = text;
            cell.textContent = "";
            cell.appendChild(pill);
        }

        function paintCost(cell) {
            cell.classList.add("pr-col-cost");
            var text = cellText(cell);
            if (!text) {
                paintEmpty(cell);
                return;
            }
            if (cell.querySelector(".pr-cost") || !isPlain(cell)) {
                return;
            }
            var amount = document.createElement("span");
            amount.className = "pr-cost";
            amount.textContent = text;
            cell.textContent = "";
            cell.appendChild(amount);
        }

        function paintDate(cell) {
            cell.classList.add("pr-date");
            if (!cellText(cell)) {
                paintEmpty(cell);
            }
        }

        function rowIsBlank(row) {
            for (var i = 0; i < row.cells.length; i++) {
                if (cellText(row.cells[i]) !== "") {
                    return false;
                }
                if (row.cells[i].querySelector("input, select, textarea, a, img, button")) {
                    return false;
                }
            }
            return true;
        }

        function styleGrid(found) {
            var table = found.table;
            var rowKey = String(table.rows.length);
            if (table.getAttribute("data-pr-rows") === rowKey) {
                return;
            }

            var labels = found.labels;
            var requestIdx = labels.indexOf("request id");
            var statusIdx = labels.indexOf("status");
            var createIdx = labels.indexOf("create date");
            var completeIdx = labels.indexOf("complete date");
            var costIdx = labels.indexOf("total cost");

            table.classList.add("person-request-table");

            var header = table.rows[found.headerIndex];
            header.classList.add("pr-head");
            if (costIdx > -1 && header.cells[costIdx]) {
                header.cells[costIdx].classList.add("pr-col-cost");
            }

            var stripe = 0;
            for (var r = found.headerIndex + 1; r < table.rows.length; r++) {
                var row = table.rows[r];
                if (rowIsBlank(row)) {
                    continue;
                }
                row.classList.add("pr-row");
                row.classList.remove("pr-row-alt");
                stripe++;
                if (stripe % 2 === 0) {
                    row.classList.add("pr-row-alt");
                }
                if (requestIdx > -1 && row.cells[requestIdx]) {
                    paintRequest(row.cells[requestIdx]);
                }
                if (statusIdx > -1 && row.cells[statusIdx]) {
                    paintStatus(row.cells[statusIdx]);
                }
                if (createIdx > -1 && row.cells[createIdx]) {
                    paintDate(row.cells[createIdx]);
                }
                if (completeIdx > -1 && row.cells[completeIdx]) {
                    paintDate(row.cells[completeIdx]);
                }
                if (costIdx > -1 && row.cells[costIdx]) {
                    paintCost(row.cells[costIdx]);
                }
            }

            table.setAttribute("data-pr-rows", rowKey);
        }

        function apply() {
            var found = findGrid();
            if (found) {
                styleGrid(found);
            }
        }

        var tries = 0;
        var timer = setInterval(function () {
            tries++;
            apply();
            if (tries > 20) {
                clearInterval(timer);
            }
        }, 300);

        var root = document.getElementById("tab_detailmaint_body") || document.body;
        var pending = false;
        var observer = new MutationObserver(function () {
            if (pending) {
                return;
            }
            pending = true;
            setTimeout(function () {
                pending = false;
                apply();
            }, 150);
        });
        observer.observe(root, { childList: true, subtree: true });
    };
}

var personRequestTable = new personRequestTable();
if (document.readyState === "complete") {
    personRequestTable.doOnload();
} else {
    window.addEventListener("load", function () {
        personRequestTable.doOnload();
    });
}

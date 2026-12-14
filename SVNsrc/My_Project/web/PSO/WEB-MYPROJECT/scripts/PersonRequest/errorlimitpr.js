function errorlimit() {
    this.doOnload = function () {
        if (this._bound) {
            return;
        }
        this._bound = true;

        if (!document.getElementById("pr-errorlimit-style")) {
            var style = document.createElement("style");
            style.id = "pr-errorlimit-style";
            style.textContent =
                "td.maintform_field .custom-error-msg{" +
                    "color:#d32f2f;" +
                    "font-size:12px;" +
                    "line-height:1.3;" +
                    "margin-top:4px;" +
                    "white-space:normal;" +
                    "display:block;" +
                    "font-weight:normal;" +
                "}" +
                "td.maintform_field .pr-input-invalid{" +
                    "border:2px solid #d32f2f !important;" +
                "}" +
                "td.maintform_field .pr-input-valid{" +
                    "border:2px solid #2e7d32 !important;" +
                "}" +
                "#pr0_status.pr-status{" +
                    "font-weight:700 !important;" +
                    "text-align:center !important;" +
                    "border-radius:12px !important;" +
                    "border-width:1px !important;" +
                    "border-style:solid !important;" +
                    "box-shadow:inset 0 0 0 1px rgba(255,255,255,0.4);" +
                "}" +
                "#pr0_status.pr-status-initial{background:#e3f2fd !important;color:#0d47a1 !important;-webkit-text-fill-color:#0d47a1 !important;border-color:#64b5f6 !important;}" +
                "#pr0_status.pr-status-accepted{background:#e8f5e9 !important;color:#1b5e20 !important;-webkit-text-fill-color:#1b5e20 !important;border-color:#81c784 !important;}" +
                "#pr0_status.pr-status-pending{background:#fff3e0 !important;color:#e65100 !important;-webkit-text-fill-color:#e65100 !important;border-color:#ffb74d !important;}" +
                "#pr0_status.pr-status-progress{background:#e0f7fa !important;color:#006064 !important;-webkit-text-fill-color:#006064 !important;border-color:#4dd0e1 !important;}" +
                "#pr0_status.pr-status-completed{background:#c8e6c9 !important;color:#1b5e20 !important;-webkit-text-fill-color:#1b5e20 !important;border-color:#43a047 !important;}" +
                "#pr0_status.pr-status-cancelled{background:#ffebee !important;color:#b71c1c !important;-webkit-text-fill-color:#b71c1c !important;border-color:#e57373 !important;}" +
                "#pr0_status.pr-status-rejected{background:#fce4ec !important;color:#880e4f !important;-webkit-text-fill-color:#880e4f !important;border-color:#f06292 !important;}" +
                "#pr0_status.pr-status-reviewed{background:#ede7f6 !important;color:#4527a0 !important;-webkit-text-fill-color:#4527a0 !important;border-color:#b39ddb !important;}" +
                "#pr0_status.pr-status-disposed{background:#eceff1 !important;color:#37474f !important;-webkit-text-fill-color:#37474f !important;border-color:#b0bec5 !important;}" +
                "#pr0_status.pr-status-default{background:#f5f5f5 !important;color:#424242 !important;-webkit-text-fill-color:#424242 !important;border-color:#bdbdbd !important;}";
            document.head.appendChild(style);
        }

        var rules = {
            "Person ID": {
                required: true,
                message: "Select a person",
                test: function (v) { return v.length > 0; }
            },
            "Person First Name": {
                message: "Enter valid first name",
                test: function (v) { return /^[A-Za-z]+$/.test(v); }
            },
            "Person Last Name": {
                message: "Enter valid last name",
                test: function (v) { return /^[A-Za-z]+$/.test(v); }
            },
            "Person Email Id": {
                message: "Enter valid email",
                test: function (v) { return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v); }
            },
            "Person Mobile No": {
                message: "Enter valid 10-digit mobile",
                test: function (v) { return /^[0-9]{10}$/.test(v); }
            },
            "Referred By": {
                message: "Enter a valid name",
                test: function (v) { return /^[A-Za-z]+(?:[ '\-][A-Za-z]+)*$/.test(v); }
            },
            "Docter Name": {
                required: true,
                message: "Enter valid doctor name",
                test: function (v) { return /^[A-Za-z]+$/.test(v); }
            },
            "Payment Option": {
                required: true,
                message: "Select a payment option",
                test: function (v) { return v.length > 0; }
            },
            "Debit Card Details": {
                message: "Enter a valid card number",
                required: function () {
                    var pay = findByLabel("Payment Option");
                    return !pay || /card/i.test((pay.value || "").trim());
                },
                test: function (v) { return /^[0-9]{12,19}$/.test(v); }
            },
            "Total Cost": {
                message: "Enter a valid cost",
                test: function (v) { return /^\d+(\.\d{1,2})?$/.test(v); }
            },
            "City": {
                message: "Enter a valid city",
                test: function (v) { return /^[A-Za-z]+(?:[ '\-][A-Za-z]+)*$/.test(v); }
            },
            "Country": {
                message: "Select a country",
                test: function (v) { return v.length > 0; }
            },
            "State": {
                message: "Select a state",
                test: function (v) { return v.length > 0; }
            }
        };

        function normalize(text) {
            return (text || "").replace(/\*/g, "").replace(/\s+/g, " ").trim();
        }

        var idToLabel = {
            "pr0_personid": "Person ID",
            "pr0_personfirstname": "Person First Name",
            "pr0_firstname": "Person First Name",
            "pr0_personlastname": "Person Last Name",
            "pr0_lastname": "Person Last Name",
            "pr0_emailid": "Person Email Id",
            "pr0_personemailid": "Person Email Id",
            "pr0_personmobileno": "Person Mobile No",
            "pr0_mobileno": "Person Mobile No",
            "pr0_mobile": "Person Mobile No",
            "pr0_referredby": "Referred By",
            "pr0_doctername": "Docter Name",
            "pr0_doctorname": "Docter Name",
            "pr0_paymentoption": "Payment Option",
            "pr0_debitcarddetails": "Debit Card Details",
            "pr0_totalcost": "Total Cost",
            "pr0_city": "City",
            "pr0_country": "Country",
            "pr0_state": "State"
        };

        function getFieldLabel(el) {
            var cell = el.closest("td.maintform_field");
            if (!cell) {
                return idToLabel[el.id] || "";
            }
            var title = cell.previousElementSibling;
            if (!title) {
                return idToLabel[el.id] || "";
            }
            var label = normalize(title.innerText || title.textContent);
            if (rules[label]) {
                return label;
            }
            return idToLabel[el.id] || "";
        }

        function findByLabel(label) {
            var titles = document.querySelectorAll("td.maintform_fieldtitle");
            for (var i = 0; i < titles.length; i++) {
                if (normalize(titles[i].innerText || titles[i].textContent) !== label) {
                    continue;
                }
                var cell = titles[i].nextElementSibling;
                if (!cell) {
                    return null;
                }
                return cell.querySelector("input:not([type=hidden]), select, textarea");
            }
            for (var id in idToLabel) {
                if (idToLabel[id] === label) {
                    var byId = document.getElementById(id);
                    if (byId) {
                        return byId;
                    }
                }
            }
            return null;
        }

        function isRequired(rule) {
            if (typeof rule.required === "function") {
                return rule.required();
            }
            return !!rule.required;
        }

        function setMessage(el, text) {
            var cell = el.closest("td.maintform_field") || el.parentNode;
            var msg = cell.querySelector(".custom-error-msg");
            if (!text) {
                if (msg) {
                    msg.remove();
                }
                return;
            }
            if (!msg) {
                msg = document.createElement("div");
                msg.className = "custom-error-msg";
                cell.appendChild(msg);
            }
            msg.textContent = text;
            cell.style.whiteSpace = "normal";
            cell.style.verticalAlign = "top";
        }

        function validateElement(el) {
            if (!el || el.disabled || el.type === "hidden" || el.type === "button" || el.type === "checkbox") {
                return;
            }
            var rule = rules[getFieldLabel(el)];
            if (!rule) {
                return;
            }

            var value = (el.value || "").trim();
            el.classList.remove("pr-input-invalid", "pr-input-valid");

            if (value === "") {
                if (isRequired(rule)) {
                    el.classList.add("pr-input-invalid");
                    setMessage(el, rule.message);
                } else {
                    setMessage(el, "");
                }
                return;
            }

            if (rule.test(value)) {
                el.classList.add("pr-input-valid");
                setMessage(el, "");
            } else {
                el.classList.add("pr-input-invalid");
                setMessage(el, rule.message);
            }
        }

        var statusClasses = [
            "pr-status-initial",
            "pr-status-accepted",
            "pr-status-pending",
            "pr-status-progress",
            "pr-status-completed",
            "pr-status-cancelled",
            "pr-status-rejected",
            "pr-status-reviewed",
            "pr-status-disposed",
            "pr-status-default"
        ];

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

        function highlightStatus() {
            var el = document.getElementById("pr0_status") || findByLabel("Status");
            if (!el) {
                return;
            }
            var key = (el.value || "").trim().toLowerCase().replace(/[\s_-]/g, "");
            el.classList.remove("pr-input-invalid", "pr-input-valid");
            el.classList.add("pr-status");
            for (var i = 0; i < statusClasses.length; i++) {
                el.classList.remove(statusClasses[i]);
            }
            el.classList.add(statusColors[key] || "pr-status-default");
        }

        function handleEvent(e) {
            var el = e.target;
            if (!el || !el.closest) {
                return;
            }
            if (el.id === "pr0_status" || getFieldLabel(el) === "Status") {
                highlightStatus();
                return;
            }
            var label = getFieldLabel(el);
            if (!rules[label]) {
                return;
            }
            validateElement(el);
            if (label === "Payment Option") {
                var card = findByLabel("Debit Card Details");
                if (card) {
                    validateElement(card);
                }
            }
        }

        document.addEventListener("input", handleEvent, true);
        document.addEventListener("change", handleEvent, true);
        document.addEventListener("focusout", handleEvent, true);

        var tries = 0;
        var timer = setInterval(function () {
            tries++;
            var fields = document.querySelectorAll("td.maintform_field input, td.maintform_field select, td.maintform_field textarea");
            for (var i = 0; i < fields.length; i++) {
                var el = fields[i];
                if (el.type === "hidden" || el.type === "button") {
                    continue;
                }
                if (!rules[getFieldLabel(el)]) {
                    continue;
                }
                if ((el.value || "").trim() !== "") {
                    validateElement(el);
                }
            }
            highlightStatus();
            if (tries > 15) {
                clearInterval(timer);
            }
        }, 300);
    };
}

var errorlimit = new errorlimit();
if (document.readyState === "complete") {
    errorlimit.doOnload();
} else {
    window.addEventListener("load", function () {
        errorlimit.doOnload();
    });
}



function getStatus() {
    var country = document.getElementById("pr0_country").value;
    if (!country) {
        sapphire.ui.dialog.alert('Select country first to get its states.');
        return false;
    }
    sapphire.ajax.callClass("com.labvantage.pso.my_project.ajax.CountryStates", "callback_getStates", {
        country: country
    }, true, true);
}

function callback_getStates(response) {
    var states = response;
    console.log("States: ", states);
    if (!states) {
        sapphire.ui.dialog.alert(response);
        return;
    }

    var stateArr = states.split(";");
    var labels = document.querySelectorAll("td.maintform_fieldtitle");
    var stateCell = null;
    labels.forEach(function (td) {
        if (td.innerText.trim() == "State") {
            stateCell = td.nextElementSibling;
        }
    })

    if (!stateCell) {
        console.error("State cell not found");
        return;
    }

    stateCell.innerHTML = "";
    var select = document.createElement("select");
    select.id = "pr0_state";
    select.name = "pr0_state";
    select.className = "input_field";

    select.add(new Option("Select State", ""));
    stateArr.forEach(function (s) {
        select.add(new Option(s, s));
    })

    select.onchange = function () {
        var form = document.forms[0];
        var old = document.getElementsByName("action_state");
        if (old.length > 0) {
            old[0].remove();
        }

        addField(form, 'hidden', 'action_state', select.value, true);
    };

    stateCell.appendChild(select);
    setTimeout(function () {
        var saved = document.getElementsByName("action_state");
        if (saved.length > 0) {
            select.value = saved[0].value;
        }
    }, 200);
}

window.onload = function () {
    var country = document.getElementById("pr0_country")?.value;
    if (!country)
        return;
    getStatus();
};
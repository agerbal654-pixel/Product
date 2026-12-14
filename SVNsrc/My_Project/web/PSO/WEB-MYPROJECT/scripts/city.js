



function getCity() {
    var country = document.getElementById("pr0_country").value;
    var state = document.getElementById("pr0_state").value;
    if (!country || !state) {
        sapphire.ui.dialog.alert('Select state first!');
        return;
    }

    fetch("https://countriesnow.space/api/v0.1/countries/state/cities", {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify({
            country: country,
            state: state
        })
    })
    .then(response=>response.json())
    .then(data=>{
        console.log(data);
        if(!data.data || data.data.length == 0){
            sapphire.ui.dialog.alert("No cities found");
            return;
        }

        loadCityDropdown(data.data);

    })
    .catch(error => {
        console.error(error);
        sapphire.ui.dialog.alert("Error loading cities");
    });
}

function loadCityDropdown(cities){
    var cityInput = document.getElementById("pr0_city");
    if (!cityInput) {
        console.error("City field not found");
        return;
    }

    var parent = cityInput.parentNode;
    parent.innerHTML = "";
    var select = document.createElement("select");
    select.id = "pr0_city";
    select.name = "pr0_city";
    select.className = "input_field";

    select.add(new Option("Select City", ""));
    cities.forEach(function (city) {
        select.add(new Option(city, city));
    });

    select.onchange = function () {
        var form = document.forms[0];
        var old = document.getElementsByName("action_city");
        if (old.length > 0) {
            old[0].remove();
        }

        addField(form, 'hidden', 'action_city', select.value, true);
    };

    parent.appendChild(select);
}


window.onload = function () {
    var state = document.getElementById("pr0_state")?.value;
    if (!state)
        return;
    getCity();
};
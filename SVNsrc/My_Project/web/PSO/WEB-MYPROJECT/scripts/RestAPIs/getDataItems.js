function SampleDataAPI() {

    this.getDataItems = async function(sampleId) {
        const url = "https://lta0252in:8443/labvantage/rest/sdc/samples/" + sampleId + "/dataitems";
        try {
            const response = await fetch(url, {
                method: "GET",
                headers: {
                    "Authorization": "token LJJ9-[77E-[FTI-?ku]-UQXE-EUH7-7Q7T-EUQ7-HV",
                    "ConnectionId": "OOB_880_573|admin-3198035719929",
                    "Accept": "application/json"
                }
            });

            if(!response.ok){
                throw new Error(
                    "API failed: " + response.status
                );
            }

            const data = await response.json();

            console.log("Response:", data);

            return data;
        }
        catch (error) {
            console.error("API Error:", error);
        }
    };
}

var sampleDataAPI = new SampleDataAPI();
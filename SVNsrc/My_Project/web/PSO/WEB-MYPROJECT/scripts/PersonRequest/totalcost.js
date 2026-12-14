function addRequestItems(){
    this.totalcost = function(){
        var totalRowCount = sapphire.page.elements.sdcLinkMaint.getRowCount('tests');
        var keyid1 = document.getElementById('pr0_u_personrequestid').value;

        var total=0;
        for(var i=0; i<totalRowCount; i++){
            var cost = sapphire.page.getColumnValue('costoftest', 'tests', 'u_requesttest', i);
            console.log("Row " + i + " cost : " + cost);

            if(cost != null && cost != ""){
                total += Number(cost);
            }
        }

        console.log("Total Cost: " + total);
        document.getElementById('pr0_totalcost').value = String(total);

    }
}

var addRequestItems = new addRequestItems();


/*

Projet Danone Bamboo

@author Laurent TIPHINE - SPLims


{ Page : SPLogMaint
First part of the script :$Date: 2021/07/30 07:15:00 $
This script is on the page EquipmentList2 and pass the param1 of the url
to the different requests of the advancesearch }


*/



window.attachEvent("onload", onloadSPEquipList);


function onloadSPEquipList () {

var query = "AllSPEquipBystatus" ;

 var param1 = document.getElementById('param1').value;

 if (document.getElementById(query + "_arg1") && param1 != "") {

            document.getElementById(query + "_arg1").value = param1;

            document.getElementById(query + "_arg1").readOnly = true;

        }

var query = "AllPointsActiveEquip" ;

 var param1 = document.getElementById('param1').value;

 if (document.getElementById(query + "_arg1") && param1 != "") {

            document.getElementById(query + "_arg1").value = param1;

            document.getElementById(query + "_arg1").readOnly = true;

        }

var query = "AllPointsEquipment" ;

 var param1 = document.getElementById('param1').value;

 if (document.getElementById(query + "_arg1") && param1 != "") {

            document.getElementById(query + "_arg1").value = param1;

            document.getElementById(query + "_arg1").readOnly = true;

        }


}



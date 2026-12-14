

/*

Projet Danone Bamboo

@author Laurent TIPHINE - SPLims


{ Page : EquipmentMaint
OnloadEquipmentMaint() : $Date: 2021/07/30 07:15:00 $

}


*/


window.attachEvent("onload",OnloadEquipmentMaint);

function OnloadEquipmentMaint () {


var nbrows=document.getElementById('__pr_rows').value;


	var instrumentype ="";
    var Depth="";

    for (i=0; i<nbrows; i++) {

					instrumentype = document.getElementById('pr'+i+'_instrumenttype').value;
                    Depth = document.getElementById('pr'+i+'_u_depth');

                    if (instrumentype == 'Water level') {

                    validations['u_depth'] = 'Mandatory';
                    Depth.className = 'mandatoryfield';
                    }

                   }


}



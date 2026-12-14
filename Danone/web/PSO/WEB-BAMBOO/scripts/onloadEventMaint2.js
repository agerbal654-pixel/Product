/*
Projet Danone Bamboo
@author Laurent TIPHINE - SPLims
Page : EventMaint
OnloadEventMaint2() : $Date: 2021/07/30 07:15:00 $
*/

window.attachEvent("onload",OnloadEventMaint2);

function OnloadEventMaint2 () {

  var nbrows=document.getElementById('__pr_rows').value;
  var type ="";
  var network ="";

  for (i=0; i<nbrows; i++) {

    type = document.getElementById('pr'+i+'_type').value;
    network = document.getElementById('pr'+i+'_network_intervention');
    persons = document.getElementById('pr'+i+'_number_of_person');

	if ((type == 'DIS') || (type == 'INV') || (type == 'REH') || (type == 'MO')) {

      validations['network_intervention'] = 'Mandatory';
      network.className = 'mandatoryfield';

      validations['number_of_person'] = 'Mandatory;Number( to )';
      persons.className = 'mandatoryfield';

    }

  }

}
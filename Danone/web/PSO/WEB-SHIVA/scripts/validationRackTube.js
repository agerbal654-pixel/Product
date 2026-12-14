/*
Ce script oblige l'utilisateur � indiquer les coordonn�es du tube qu'il ajoute ou �dite d�s lors que le tube
est li� � un rack.
But: pour la coh�rence des donn�es, emp�cher qu'il y ait plus de tubes li�s � un rack que le nombre r��l de places sur le rack.
ce script associ� � une contrainte d'unicit� qui emp�che de d�clarer 2 tubes aux m�mes coordonn�es sur un m�me rack permet de
pr�server cette coh�rence.
Il emp�che �galement la modification du champ u_storageid quand rackid est renseign�: la valeur du lieu de stockage du tube est
obligatoirement  celle du rack.
Auteur: Aur�lien BARJOU pour Splims
*/
window.attachEvent('onload',validationRackTube);
function validationRackTube(){
	var rows= document.sdiedit.__pr_rows.value;
	if(document.sdiedit.pr0_rackid.value!=''){
		validations['colval']='Mandatory;Number(1 to )';
		validations['rowval']='Mandatory';
		for (var r=0;r<rows;r++)
		{

			eval('document.sdiedit.pr'+r+'_rowval.className="mandatoryfield"');
			eval('document.sdiedit.pr'+r+'_rowval.readOnly=false');
			eval('document.sdiedit.pr'+r+'_colval.className="mandatoryfield"');
			eval('document.sdiedit.pr'+r+'_colval.readOnly=false');
			eval("document.getElementById('pr"+r+"_u_storageid_img').style.display='none'");
		}
	}
	else{
		validations['rowval']='';
		validations['colval']='Number(1 to )';
		for (var r=0;r<rows;r++)
		{
			eval('document.sdiedit.pr'+r+'_rowval.className=""');
			eval('document.sdiedit.pr'+r+'_rowval.readOnly=true');
			eval('document.sdiedit.pr'+r+'_colval.className=""');
			eval('document.sdiedit.pr'+r+'_colval.readOnly=true');
			eval("document.getElementById('pr"+r+"_u_storageid_img').style.display=''");
		}
	}
}
/*
Page: MorphologyMaint. ce script affiche et masque ceratins champs selon la valeur du champ morphtype
Auteur: Aur�lien Barjou
*/
sapphire.events.attachEvent( window, 'onload',showFields2);
function showFields2(){

		var morphtype=document.getElementById('pr0_morphtype');

		if ( morphtype != undefined ) {
			morphtype=morphtype.value;
			if(morphtype=='Macroscopic'){
				document.sdiedit.pr0_taille.parentNode.parentNode.style.display='';
				document.sdiedit.pr0_opacity.parentNode.parentNode.style.display='';
				document.sdiedit.pr0_aspect.parentNode.parentNode.style.display='';
				document.sdiedit.pr0_contour.parentNode.parentNode.style.display='';
				document.sdiedit.pr0_color.parentNode.parentNode.style.display='';
				document.sdiedit.pr0_surface.parentNode.parentNode.style.display='';
				document.sdiedit.pr0_grouping.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_coloration.parentNode.parentNode.style.display='none';			
			}
			else if(morphtype=='Microscopic'){
				document.sdiedit.pr0_taille.parentNode.parentNode.style.display='none';
				//document.sdiedit.pr0_shape.parentNode.parentNode.style.display='';
				document.sdiedit.pr0_opacity.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_aspect.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_contour.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_color.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_surface.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_grouping.parentNode.parentNode.style.display='';
				document.sdiedit.pr0_coloration.parentNode.parentNode.style.display='';			
			}
			else if(morphtype==''){
				document.sdiedit.pr0_taille.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_opacity.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_aspect.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_contour.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_color.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_grouping.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_coloration.parentNode.parentNode.style.display='none';
				document.sdiedit.pr0_surface.parentNode.parentNode.style.display='none';
			}
		
		}//else the page is downloading, nothing to test
}
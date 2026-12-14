sapphire.events.attachEvent(window, "onload", initPrompt);

/*
@author Celia Boisson
@version 2017/06/17
@description Use to initialize the field sample
Web Page: DisplayTimePrompt
*/

function initPrompt() {
	 document.getElementById("prompt_arg3").parentNode.parentNode.style.display = 'none'; //keyid1
	 var sample = top.sapphire.page.list.getSelectedKeyId1().replace('%3B',';');
	 //alert(sample);
	 document.getElementById("prompt_arg3").value = sample;
	
}

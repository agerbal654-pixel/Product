sapphire.events.attachEvent(window, "onload", initPrompt);

/*
@author Celia Boisson
@version 2017/07/13
@description Use to initialize the field sample
Web Page: SampleTestPrompt
*/

function initPrompt() {
	 document.getElementById("prompt_arg2").parentNode.parentNode.style.display = 'none'; //keyid1
	 var sample = top.sapphire.page.list.getSelectedKeyId1().replaceAll('%3B',';');
	 //alert(sample);
	 document.getElementById("prompt_arg2").value = sample;
	
}

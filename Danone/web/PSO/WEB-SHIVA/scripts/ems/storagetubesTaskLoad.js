window.attachEvent('onload',loadLog);

function loadLog()
{

	var pEl=document.all('targetinfo').parentNode.parentNode.parentNode.parentNode.parentNode.parentNode;
	var pEln=pEl.childNodes[0].childNodes[0].childNodes[0];
	var pElnLog=document.all('platecount').childNodes[0].childNodes[0];
	pEln.nodeValue='Target Rack :';
	pElnLog.nodeValue='Target Rack Log:';
	
}
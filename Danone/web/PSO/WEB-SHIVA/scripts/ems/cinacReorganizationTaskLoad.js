window.attachEvent('onload',defaultValue);

function defaultValue()
{
	document.getElementById('holdertypeid').value='Fiole';
	var parentN=document.getElementById('holdertypeid').parentNode.parentNode;
	var aN=parentN.lastChild.childNodes[0]
	parentN.lastChild.removeChild(aN);
}
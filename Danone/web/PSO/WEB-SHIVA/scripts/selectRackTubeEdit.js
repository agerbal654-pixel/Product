/**
 * Copyright (c) 2006 SPLIMS LabVantage.  All rights reserved.
 * <p/>
 * This software and documentation is the confidential and proprietary
 * information of SPLIMS LabVantage. ("Confidential Information").
 * You shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement you
 * entered into with SPLIMS LabVantage.
 * <p/>
 * If you are not authorized by SPLIMS LabVantage to utilize this
 * software and/or documentation, you must immediately discontinue any
 * further use or viewing of this software and documentation.
 * Violaters will be prosecuted to the fullest extent of the law by
 * SPLIMS LabVantage.
 * <p/>
 * Developed by SPLIMS LabVantage.
 * 202 quai de clichy
 * 92210 CLICHY
 * <p/>
 **/

 /*
 	Check of racktube selection for edit button
 */

 /*

 */
 function checkRackTubeEdit()
 {
 var alertMsg='Only rack tube alone or only rack tube not alone';
 	if (checkAtleastOneSelected())
 	{
	 	var racklist=getSelectedColumnVal('rackid');
	 	var rackTab=racklist.split('%3B');
	 	var isalone;
	 	if (!isNaN(rackTab[0].charCodeAt(1)))
	 	{
	 		isalone=false;
	 	}
	 	else
	 	{
	 		isalone=true;
	 	}
	 	for (var r=1;r<rackTab.length;r++)
	 	{
		 	if (!isNaN(rackTab[r].charCodeAt(1))&& isalone)
		 	{
		 		alert(alertMsg);
		 		return false;
		 	}
		 	if (isNaN(rackTab[r].charCodeAt(1))&& !isalone)
		 	{
		 		alert(alertMsg);
		 		return false;
		 	}
	 	}
	 	return true;
	}
	else
	{
		return false;
	}
	return true;
 }

 function getNodeValue(node){
	if (node.childNodes.length==0){
		if (node.nodeName=='#text'){
	 			return node.nodeValue;
	 		}
	 	else
	 	{
	 	if (node.nodeName=='INPUT')
	 		{
	 			return node.value;
	 		}
	 		else return '';
	 		}
	 }
	else
		{
			return getNodeValue(node.childNodes[0]);
		}

}



function getSelectedColumnVal(columnid){
	var columnidlist= document.list_iframe.columnlistmap['list_columnidlist'];
	var columnidtab=columnidlist.split(';');
	var col=-1;
	var i=0;
	while (i<columnidtab.length && col==-1){
		if(columnidtab[i]==columnid){
				col=i+1;
		}
		i++;
	}
	var listselected=list_iframe.getSelected();
	var list=listselected.split("%3B");
	var valueSelected='';
	for (var j=0;j<list.length;j++){
		var obj = list_iframe.document.getElementById(list[j]);
		var row=obj.primaryrow;
		if (list_iframe.document.getElementById('pr'+row+'_'+columnid)==undefined)
		{
			var node =obj.parentNode.parentNode;
			if (columnidtab.length+1==node.childNodes.length)
			{
				valueSelected+='%3B'+ getNodeValue(node.childNodes[col]);
			}
			else
			{
				var l=0;
				var k=0;
				while (k <node.childNodes.length && l<=columnidtab.length && l<=col)
				{
					if (node.childNodes[k].nodeName=="TD")
					{
						if (l==col)
						{
							valueSelected+='%3B'+ getNodeValue(node.childNodes[k]);
						}
						l++;
						k++;
					}
					else
						{
							if (node.childNodes[k].nodeName=="")
							{
								var m=0
								while (m <node.childNodes[k].childNodes.length && l<col+1)
								{
									if (l==col)
									{
										valueSelected+='%3B'+ getNodeValue(node.childNodes[k].childNodes[m]);
									}
									l++;
									m++;
								}
								k++;
							}
					}
				}
			}
		}
		else
		{
			valueSelected+='%3B'+ list_iframe.document.getElementById('pr'+row+'_'+columnid).value;
		}
	}
	if (valueSelected!='')
		return valueSelected.substring(3,valueSelected.length);
	else
		return '';
}

function getColumnValue(listselected,columnid){
	var columnidlist= columnlistmap['list_columnidlist'];
	var columnidtab=columnidlist.split(';');
	var col=-1;
	var i=0;
	while (i<columnidtab.length && col==-1){
		if(columnidtab[i]==columnid){
				col=i+1;
		}
		i++;
	}
	//var listselected=getSelected();
	var list=listselected.split("%3B");
	var valueSelected='';

	for (var j=0;j<list.length;j++){
		var obj = document.getElementById(list[j]);
		var row=obj.primaryrow;
		if (document.getElementById('pr'+row+'_'+columnid)==undefined)
		{
			var node =obj.parentNode.parentNode;
			if (columnidtab.length+1==node.childNodes.length)
			{
				valueSelected+='%3B'+ getNodeValue(node.childNodes[col]);
			}
			else
			{
				var l=0;
				var k=0;
				while (k <node.childNodes.length && l<=columnidtab.length && l<=col)
				{
					if (node.childNodes[k].nodeName=="TD")
					{
						if (l==col)
						{
							valueSelected+='%3B'+ getNodeValue(node.childNodes[k]);
						}
						l++;
						k++;
					}
					else
						{
							if (node.childNodes[k].nodeName=="")
							{
								var m=0
								while (m <node.childNodes[k].childNodes.length && l<col+1)
								{
									if (l==col)
									{
										valueSelected+='%3B'+ getNodeValue(node.childNodes[k].childNodes[m]);
									}
									l++;
									m++;
								}
								k++;
							}
					}
				}
			}
		}
		else
		{
			valueSelected+='%3B'+ document.getElementById('pr'+row+'_'+columnid).value;
		}
	}
	if (valueSelected!='')
		return valueSelected.substring(3,valueSelected.length);
	else
		return '';
}

/**
 * This function adds a new method 'trim()' to the String prototype that
 * removes the leading and trailing spaces from a String Object.
 * This new method is valid in this context only.
 */
String.prototype.trim = function() {
    return this.replace(/^\s*/,"").replace(/\s*$/,"")
}

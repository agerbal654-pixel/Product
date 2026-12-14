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

function setNodeValue(node,value){
	if (node.childNodes.length==0){
		if (node.nodeName=='#text'){
	 			return node.nodeValue=value;
	 		}
	 	else
	 	{
	 	if (node.nodeName=='INPUT')
	 		{
	 			return node.value=value;;
	 		}
	 		else return '';
	 		}
	 }
	else
		{
			return setNodeValue(node.childNodes[0],value);
		}
	 			
}

function getSelectedColumnValue(columnid){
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
	var listselected=getSelected();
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



function setSelectedColumnValue(listselected, columnid,valuelist){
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
	var valeur=valuelist.split("%3B");
	//var valueSelected='';
	for (var j=0;j<list.length;j++){
		var obj = document.getElementById(list[j]);
		var row=obj.primaryrow;
		if (document.getElementById('pr'+row+'_'+columnid)==undefined)
		{
			var node =obj.parentNode.parentNode;
			if (columnidtab.length+1==node.childNodes.length)
			{
				//valueSelected+='%3B'+ getNodeValue(node.childNodes[col]);	
				setNodeValue(node.childNodes[col],valeur[j]);
			}
			else
			{
				var l=0;
				var k=0;
				while (k <=node.childNodes.length && l<=columnidtab.length && l<col+1)
				{			
					if (node.childNodes[k].nodeName=="TD")
					{
						if (l==col)
						{
							//valueSelected+='%3B'+ getNodeValue(node.childNodes[k]);
							setNodeValue(node.childNodes[k],valeur[j]);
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
										//valueSelected+='%3B'+ getNodeValue(node.childNodes[k].childNodes[m]);
										setNodeValue(node.childNodes[k].childNodes[m],valeur[j]);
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
			//valueSelected+='%3B'+ document.getElementById('pr'+row+'_'+columnid).value;	
			document.getElementById('pr'+row+'_'+columnid).value=valeur[j];
		}
	}
}

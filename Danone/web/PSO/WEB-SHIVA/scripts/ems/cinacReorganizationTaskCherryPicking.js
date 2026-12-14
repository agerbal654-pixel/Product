/*
 * Task: Cinac Reorganization
 * Page :etCinacReorganizat5
 * Tranfert vers une plaque ou un rack
 * Auteur: David Gonçalves
 * Société: SPLIMS
 * Fichier: cinacReorganizationTaskCherryPicking.js
 * crée le 8 octobre 2007
 */
 
 
 
var transferDest='';
var transferSource='';

function transferWells() {

 	transferDest='';
 	transferSource='';
		oObject = event.srcElement;
		var nb=parseInt(document.getElementById(oObject.id+'_l__nb').value);


				if (parent.sourceiframe.getSelected)
				{
					var itemsselected = parent.sourceiframe.getSelected();	
					if ( itemsselected == null || itemsselected.length == 0 ) {
				        top.showMessage(top.selectAtleastOneItemMsg);
				        return false;
				 	}
				 	var selectedIds=trim(parent.sourceiframe.getSelected()).split('%3B');
				 	//info saisie
					var volume=parseInt((parent.document.getElementById("volume").value).replace(/,/,'.'));
					if (isNaN(volume))
					{alert('Volume final is not Number');return;}
				 	var s_sampleid=parent.sourceiframe.getSelectedColumnValue('s_sampleid').split('%3B');
				 	var contsdcid=parent.sourceiframe.getSelectedColumnValue('u_holdersdc').split('%3B');
				 	var contkeyid1=parent.sourceiframe.getSelectedColumnValue('u_holderkeyid1').split('%3B');
				 	var entitysdc=parent.sourceiframe.getSelectedColumnValue('u_entitysdc').split('%3B');
				 	var entitykeyid1=parent.sourceiframe.getSelectedColumnValue('u_entitykeyid1').split('%3B');

						
						for (var t=0;t<selectedIds.length;t++)
						{
							setWell(oObject.id,selectedIds[t],'WEB-SHIVA/pagetypes/platetransfer/images/well28yellow.gif',contsdcid[t],contkeyid1[t],entitykeyid1[t],volume);
						
							transferSource+='|'+selectedIds[t];
							parent.sourceiframe.document.getElementById(selectedIds[t]).parentNode.parentNode.style.color="red";
							parent.sourceiframe.document.getElementById(selectedIds[t]).fireEvent('onclick');	
							parent.sourceiframe.document.getElementById(selectedIds[t]).checked=false;
							editSource(selectedIds[t],eval('document.targetform.'+oObject.id+'_s_racktubeid.value'),entitysdc[t],entitykeyid1[t]);
						}

				}
}



function updateSDI(wellID)
{
	if(eval('document.targetform.'+wellID+'__status.value==\'\''))
		{
			eval('document.targetform.'+wellID+'__status.value=\'E\'');
		}
	
}


var sourceList = new Array();

function editSource(sourceid,lockeyid1,entitysdc,entitykeyid1){
	if (document.targetform.edit_source_nb==undefined)
	{
			var edit_source_nb_i = document.createElement('INPUT');
			edit_source_nb_i.id = 'edit_source_nb';
			edit_source_nb_i.type = 'hidden';
			edit_source_nb_i.name = 'edit_source_nb';
			edit_source_nb_i.value = '1';
			document.targetform.appendChild(edit_source_nb_i);
			var sourceid_id = document.createElement('INPUT');
			sourceid_id.id = 'edit_source_0_id';
			sourceid_id.type = 'hidden';
			sourceid_id.name = 'edit_source_0_id';
			sourceid_id.value = sourceid;
			document.targetform.appendChild(sourceid_id);
			var sourceid_loc = document.createElement('INPUT');
			sourceid_loc.id = 'edit_source_0_loc';
			sourceid_loc.type = 'hidden';
			sourceid_loc.name = 'edit_source_0_loc';
			sourceid_loc.value = lockeyid1;
			document.targetform.appendChild(sourceid_loc);
			var sourceid_sdc = document.createElement('INPUT');
			sourceid_sdc.id = 'edit_source_0_sdc';
			sourceid_sdc.type = 'hidden';
			sourceid_sdc.name = 'edit_source_0_sdc';
			sourceid_sdc.value = entitysdc;
			document.targetform.appendChild(sourceid_sdc);
			var sourceid_keyid1 = document.createElement('INPUT');
			sourceid_keyid1.id = 'edit_source_0_keyid1';
			sourceid_keyid1.type = 'hidden';
			sourceid_keyid1.name = 'edit_source_0_keyid1';
			sourceid_keyid1.value = entitykeyid1;
			document.targetform.appendChild(sourceid_keyid1);
		}
	else
		{
					var nb_source=parseInt(document.targetform.edit_source_nb.value);
					document.targetform.edit_source_nb.value=nb_source+1;
					var sourceid_id = document.createElement('INPUT');
					sourceid_id.id = 'edit_source_'+nb_source+'_id';
					sourceid_id.type = 'hidden';
					sourceid_id.name = 'edit_source_'+nb_source+'_id';
					sourceid_id.value = sourceid;
					document.targetform.appendChild(sourceid_id);
					var sourceid_loc = document.createElement('INPUT');
					sourceid_loc.id = 'edit_source_'+nb_source+'_loc';
					sourceid_loc.type = 'hidden';
					sourceid_loc.name = 'edit_source_'+nb_source+'_loc';
					sourceid_loc.value = lockeyid1;
					document.targetform.appendChild(sourceid_loc);
					var sourceid_sdc = document.createElement('INPUT');
					sourceid_sdc.id = 'edit_source_'+nb_source+'_sdc';
					sourceid_sdc.type = 'hidden';
					sourceid_sdc.name = 'edit_source_'+nb_source+'_sdc';
					sourceid_sdc.value = entitysdc;
					document.targetform.appendChild(sourceid_sdc);
					var sourceid_keyid1 = document.createElement('INPUT');
					sourceid_keyid1.id = 'edit_source_'+nb_source+'_keyid1';
					sourceid_keyid1.type = 'hidden';
					sourceid_keyid1.name = 'edit_source_'+nb_source+'_keyid1';
					sourceid_keyid1.value = entitykeyid1;
					document.targetform.appendChild(sourceid_keyid1);
			
		}
			
	}

function setWell(wellID,keyid1,img,contsdcid,contkeyid1,entityid,volume)
{
	transferDest+='|'+wellID;
	lSaved=false;
	eval('document.targetform.'+wellID+'.src=\''+img+'\'');
	if(eval('document.targetform.'+wellID+'__status.value==\'\''))
	{
		eval('document.targetform.'+wellID+'__status.value=\'E\'');
		
		
	}

		addLocContent(wellID,'RackTube',eval('document.targetform.'+wellID+'_s_racktubeid.value'),contsdcid,contkeyid1,keyid1,entityid,volume);
		eval('document.targetform.'+wellID+'_u_status.value=\'Available\'');
}


function addLocContent(wellID,locsdcid,lockeyid1,contsdcid,contkeyid1,sampleid,entitykeyid1,volume)
{
	eval('var obj=document.targetform.'+wellID);
	var topNode=obj.parentNode;
	eval('var nb=parseInt(document.targetform.'+wellID+'_l__nb.value)');
	transferDest+=':'+nb;
	eval('document.targetform.'+wellID+'_l__nb.value=\''+(nb+1)+'\'');
	var input1 = document.createElement('INPUT');
	input1.id = wellID+'_l_'+nb+'_s_loccontentid';
	input1.type = 'hidden';
	input1.name = wellID+'_l_'+nb+'_s_loccontentid';
	input1.value = 'New_Loc';
	topNode.appendChild(input1);
	var input2 = document.createElement('INPUT');
	input2.id = wellID+'_l_'+nb+'_locsdcid';
	input2.type = 'hidden';
	input2.name = wellID+'_l_'+nb+'_locsdcid';
	input2.value = locsdcid;
	topNode.appendChild(input2);
	var input3 = document.createElement('INPUT');
	input3.id = wellID+'_l_'+nb+'_lockeyid1';
	input3.type = 'hidden';
	input3.name = wellID+'_l_'+nb+'_lockeyid1';
	input3.value = lockeyid1;
	topNode.appendChild(input3);
	var input4 = document.createElement('INPUT');
	input4.id = wellID+'_l_'+nb+'_contsdcid';
	input4.type = 'hidden';
	input4.name = wellID+'_l_'+nb+'_contsdcid';
	input4.value = contsdcid;
	topNode.appendChild(input4);
	var input5 = document.createElement('INPUT');
	input5.id = wellID+'_l_'+nb+'_contkeyid1';
	input5.type = 'hidden';
	input5.name = wellID+'_l_'+nb+'_contkeyid1';
	input5.value = contkeyid1;
	topNode.appendChild(input5);

	
	var input10 = document.createElement('INPUT');
	input10.id = wellID+'_l_'+nb+'__status';
	input10.type = 'hidden';
	input10.name = wellID+'_l_'+nb+'__status';
	input10.value = 'N';
	topNode.appendChild(input10);
	for(var c=0;c<locColumns.length;c++)
	{
			var inputx = document.createElement('INPUT');
			inputx.id = wellID+'_l_'+nb+'_'+locColumns[c][0];
			inputx.type = 'hidden';
			inputx.name = wellID+'_l_'+nb+'_'+locColumns[c][0];
			inputx.value = locColumns[c][1];
			topNode.appendChild(inputx);
	}
	//
	eval('document.targetform.'+wellID+'_l_'+nb+'_transferamount.value=\''+volume+'\'');
	eval('document.targetform.'+wellID+'_l_'+nb+'_u_sampleid.value=\''+sampleid+'\'');
	eval('document.targetform.'+wellID+'_l_'+nb+'_strainid.value=\''+entitykeyid1+'\'');
	
}


// Function to display of well info in div panel -- used by source and target plate frames
function showinfo(oDivObject, oElement) {
	var info='';
	if (parent.sAffectType=='Plate')
	{
		info=document.getElementById(oElement.id+'_s_platewellid').value ;
	}
	else
	{
		info=document.getElementById(oElement.id+'_s_racktubeid').value ;
	}
	var nb=parseInt(document.getElementById(oElement.id+'_l__nb').value);
	parent.document.all(oDivObject).innerHTML =info ;
	if (nb>0)
	{
		info='<table class="info" ><tr><td>Contenu :</td><td></td></tr>';
		for (var l=0;l<nb;l++)
		{
			info+='<tr><td></td><td>'; 
			info+=' '+ document.getElementById(oElement.id+'_l_'+l+'_transferamount').value +' '+document.getElementById(oElement.id+'_l_'+l+'_transferunits').value;
			info+=' Strain ID : '+document.getElementById(oElement.id+'_l_'+l+'_strainid').value;
			info+='  ('+document.getElementById(oElement.id+'_l_'+l+'_contsdcid').value+': ' +document.getElementById(oElement.id+'_l_'+l+'_contkeyid1').value+')';
			info+='</td></tr>';
		}
		if (document.getElementById('div_info')==null)
	 	{
		 	var div_parent=document.getElementById('oThePlate').childNodes[0].childNodes[0];
		 	var trinfoLoc = document.createElement('tr');
		 	var tdinfoLoc = document.createElement('td');
		 	trinfoLoc.appendChild(tdinfoLoc);
		 	var divinfoLoc = document.createElement('div');
		 	divinfoLoc.id='div_info';
		 	divinfoLoc.name='div_info';
		 	div_parent.appendChild(trinfoLoc);
		 	tdinfoLoc.appendChild(divinfoLoc);
	 	}
	 	info+='</table>';
	 	
	 	document.getElementById('div_info').innerHTML=info;
	}

}


function hideinfo(oDivObject) {
	parent.document.all(oDivObject).innerHTML = "&nbsp;";
	if (document.getElementById('div_info')!=null)
	 	{
	 	document.getElementById('div_info').innerHTML="&nbsp;";
	 	}
}


function doSavePlate(){
		showSaveProcessingDiv();
		doRackSave();
}

function setSample(newsampleid,oldsampleid)
{
	var sampleList=parent.parent.getTaskVariable('newsampleid');
	if (sampleList==undefined)
	{
		parent.parent.addTaskVariable('newsampleid',newsampleid);
	}else
	{
		parent.parent.setTaskVariable('newsampleid',sampleList+';'+newsampleid);
	}
	
	 sampleList=parent.parent.getTaskVariable('oldsampleid');
	if (sampleList==undefined)
	{
		parent.parent.addTaskVariable('oldsampleid',oldsampleid);
	}else
	{
		parent.parent.setTaskVariable('oldsampleid',sampleList+';'+oldsampleid);
	}
}


function addRack(rackid)
{
	var rackList=parent.parent.getTaskVariable('rackid');
	if (rackList==undefined)
	{
		parent.parent.addTaskVariable('rackid',rackid);
	}
	else
	{
		parent.parent.setTaskVariable('rackid',rackList+';'+rackid);
	}
}

function viewLog()
{
    var openform = document.getElementById('logformTS' );
    if ( openform == null )
    {
        // Create new form to submit report parameter (sdcid, keyid, etc)
        // to ReportManager page to then pass to BO
        openform = document.createElement( 'FORM' );
        document.appendChild( openform );
        openform.name = 'logformTS';
        openform.id = 'logformTS';
        openform.method = 'post';
        openform.action = '';
        addField( openform, 'hidden', 'plateid', '', 'plateid' );
        addField( openform, 'hidden', 'rackid', '', 'rackid' );
    }
    // Set form values - pass sdcid, keyids, and currentuser to report page
    openform.action = 'rc?command=page&page=HamiltonLog';
    var rackid=parent.parent.getTaskVariable('rackid');
		if (typeof(rackid) != 'undefined')
		{
			 openform.rackid.value=rackid;
    }
    openform.target = 'logiframe'; 
    openform.submit();
}



function doRackSave()
{
			var url = 'rc?command=file&file=WEB-SHIVA/pages/cinacReOrgRackSave.jsp';
			var http_request = false;
	    if (window.XMLHttpRequest) { // Mozilla, Safari,...
	        http_request = new XMLHttpRequest();
	        if (http_request.overrideMimeType) 
	        {
	            http_request.overrideMimeType('text/xml');
	            // Voir la note ci-dessous à propos de cette ligne
	        }
	    } else if (window.ActiveXObject) { // IE
	        try {
	            http_request = new ActiveXObject("Msxml2.XMLHTTP");
	        } catch (e) {
	            try {
	                http_request = new ActiveXObject("Microsoft.XMLHTTP");
	            } catch (e) {}
	        }
	    }
	
	    if (!http_request) {
	        alert('Abandon :( Impossible de créer une instance XMLHTTP');
	        return false;
	    }
	
	    http_request.onreadystatechange = function() { readResponseSaveRack(http_request); };
	    http_request.open('POST', url, true);
	    http_request.setRequestHeader('Content-Type','application/x-www-form-urlencoded');
	    var frm = document.getElementById('targetform');
	    var data = "";
			var elements = frm.elements;
			for(var i=0; i<elements.length; i++){
					data += "&"+elements[i].id + "=" + elements[i].value ;
			}
	    http_request.send(data.substring(1));

}

function readResponseSaveRack(http_request)
{
   if (http_request.readyState == 4) {
       if (http_request.status == 200) {
       	hideSaveProcessingDiv();
       	var xmlDoc=new ActiveXObject("Microsoft.XMLDOM");	
       	try {
				xmlDoc.async="false";
				xmlDoc.loadXML(http_request.responseText);
				var root_node = xmlDoc.getElementsByTagName('result').item(0);
				var result=root_node.firstChild.data;
				if (result=='OK'){
					var rack_node = xmlDoc.getElementsByTagName('rackid').item(0);
					if (rack_node.firstChild!=null)
					{
						var rackid=rack_node.firstChild.data;
						var sample_node = xmlDoc.getElementsByTagName('sampleid').item(0);
						if (sample_node.firstChild!=null)
						{
							var sampleid=sample_node.firstChild.data;
							var oldsample_node = xmlDoc.getElementsByTagName('oldsampleid').item(0);
							var oldsampleid=oldsample_node.firstChild.data;
							setSample(sampleid,oldsampleid);
						}
						lSaved = true;
						top.taskframe.targetiframe.viewTargetPlate(rackid);
						addRack(rackid);				
						viewLog();
						//top.taskframe.frmSourceTask.submit();
						}
	
					//self.close();
				}
			else
				{
					var message_node = xmlDoc.getElementsByTagName('message').item(0);
					var message=message_node.firstChild.data;
					alert('ERROR  Save Plate:' +message);
				}
			}
			catch (e)
			{
				alert(e.name+':'+e.message);
			}
       } else {
           alert('Un probleme est survenu avec la requête.');
       }
   }

}






// Function submits the platelist form (called from done button on parent frame):
function doDone(){
	if (targetiframe.checkIsSaved())
		{

			    parent.callNextPageLS(false);

  	}
  	return false;

}


function checkIsSaved()
{
   if (!lSaved)
   {
     alert('Please save all changes before continuing.'); 
   }
   return lSaved;
}

function checkAllTransfer()
{
	
	var keyidList=document.sourceiframe.pagingform.keyid1.value;
	var keyidTab= keyidList.split(';');
	var valueTab= sourceiframe.getColumnValue(keyidTab.join('%3B'),'u_status').split('%3B');
	for (var k=0;k<valueTab.length ;k++)
	{
		if (valueTab[k]!='Deleted')
		{
			alert('Please transfer all sample');
			return false;
		}
	}
	return true;
}


function transferHSequence(num)
{
	var wellEmpty=new Array();
	var wellI =num;
	var nb_well= parseInt(document.targetform.i_pw__rows.value);
	var end=false;
	while (!end)
	{
		var nb=parseInt(eval('document.targetform.i_pw_'+wellI+'_l__nb.value'));
		if (nb==0)
		{
			wellEmpty.push('i_pw_'+wellI);
		}
		wellI=(wellI+1)%nb_well;
		if (wellI==num)
		{
			end=true;
		}
	}
	return wellEmpty;
}


function transferVSequence(num)
{
	var wellEmpty=new Array();
	var wellI =num;
	var nb_well= parseInt(document.targetform.i_pw__rows.value);
	var end=false;
	while (!end)
	{
		var nb=parseInt(eval('document.targetform.i_pw_'+wellI+'_l__nb.value'));
		if (nb==0)
		{
			wellEmpty.push('i_pw_'+wellI);
		}
		if (wellI==nb_well-1)
			{
				wellI=0;
			}
		else
			{
				wellI=((wellI+iTotalCol)%(nb_well-1));
				if (wellI==0)
					{
						wellI=nb_well-1;
					}
			}
		if (wellI==num)
		{
			end=true;
		}
	}
	return wellEmpty;
}
/*
*       addField function is used to add input fields to a form.
*       @param  form                form name to which the field is to be added.
*       @param  fieldType           Field Type
*       @param  fieldName           Name of the field
*       @param  fieldValue          Value of the field.
*       @param  fieldId             Field Id
*		@param	addnew				= false		Sets the value to the field with the given id.
*												If the field is not present, then adds the field.
*									= true		Add the field with the id to the form.
*       @public function addField
*/
function addField (form, fieldType, fieldName, fieldValue, fieldId, addnew ) {
	/**Begin: Defaults begin here  **/
	if( typeof( addnew ) == 'undefined' ) {
		addnew = false;
	}
	if( typeof( fieldId ) == 'undefined' ) {
		fieldId = fieldName;
	}
	/**End: Defaults end here  **/
	if (document.getElementById) {
		// Browser is IE.
		var isFldInFrm = isInputFieldInForm( form, fieldName );
		if( !isFldInFrm ) {
			// Field doesn't exist. Then add the field.
			addnew = true;
		}
		if( addnew ) {
			var input = document.createElement('INPUT');
			input.type = fieldType;
			input.name = fieldName;
			input.value = fieldValue;
			input.id = fieldId;
			form.appendChild(input);
    	}
		else {
			eval( "form." + fieldName + ".value = '" + fieldValue + "'; ");
		}
	}
}


function isInputFieldInForm( form, fieldName ) {
	var retValue = false;
	if( typeof( form ) != 'undefined'
			&& typeof( fieldName ) != 'undefined'
			&& fieldName.trim() != '' ) {
		try {
			if( eval( 'form.' + fieldName ) )  {
				retValue = true;
			}
		} catch( err ) {
			retValue = false;
		}
	}
	return retValue;
}

/**
 * This function adds a new method 'trim()' to the String prototype that
 * removes the leading and trailing spaces from a String Object.
 * This new method is valid in this context only.
 */
String.prototype.trim = function() {
    return this.replace(/^\s*/,"").replace(/\s*$/,"")
}


function showSaveProcessingDiv(){
    _pageLoaded = false;
    document.getElementById("layoutbody").style.cursor="wait";
    
        document.getElementById("saveprocessingdiviframe").style.display = "block";
        document.getElementById("saveprocessingdiv").style.display = "block";
    
}

//hides the processing message
function hideSaveProcessingDiv(){
    _pageLoaded = true;
    document.getElementById("layoutbody").style.cursor="default";
    
        document.getElementById("saveprocessingdiviframe").style.display = "none";
        document.getElementById("saveprocessingdiv").style.display = "none";
    
}

function doUndo()
{
	if (transferDest.substring(0,1)=='|')
		transferDest=transferDest.substring(1);
	if (transferSource.substring(0,1)=='|')
		transferSource=transferSource.substring(1);	
	var dest=transferDest.split('|');
	for (var d=0;d<dest.length;d++)
	{
		if (dest[d].trim().length>0)
		{
		puitDest=dest[d].split(':');
		if (puitDest[1]==0)
		{
			eval('document.targetform.'+puitDest[0]+'.src=\'WEB-SPL/pagetypes/plate/images/well28empty.gif\'');
			eval('document.targetform.'+puitDest[0]+'__status.value=\'\'')
			eval('document.targetform.'+puitDest[0]+'_u_status.value=\'\'');
		}
		removeLocContent(puitDest[0],puitDest[1]);
		}
	}
	transferDest='';
	var source=transferSource.split('|');
	var nb_source=parseInt(document.targetform.edit_source_nb.value);
	for (var s=1;s<=source.length;s++)
	{
		eval('document.targetform.removeChild(document.targetform.edit_source_'+(nb_source-s)+'_id)');
		eval('document.targetform.removeChild(document.targetform.edit_source_'+(nb_source-s)+'_loc)');
		eval('document.targetform.removeChild(document.targetform.edit_source_'+(nb_source-s)+'_sdc)');
		eval('document.targetform.removeChild(document.targetform.edit_source_'+(nb_source-s)+'_keyid1)');
		parent.sourceiframe.document.getElementById(source[s-1]).parentNode.parentNode.style.color="black";
		parent.sourceiframe.document.getElementById(source[s-1]).disabled=false;
		parent.sourceiframe.document.getElementById(source[s-1]).fireEvent('onclick');	
		parent.sourceiframe.document.getElementById(source[s-1]).checked=false;
	}
	document.targetform.edit_source_nb.value=nb_source-source.length;
	transferSource='';
	
}
 
 
 function removeLocContent(wellID,locid)
{
	eval('var obj=document.targetform.'+wellID);
	var topNode=obj.parentNode;
	eval('var nb=document.targetform.'+wellID+'_l__nb.value');
	eval('document.targetform.'+wellID+'_l__nb.value=\''+(nb-1)+'\'');
	eval('topNode.removeChild(document.targetform.'+wellID+'_l_'+locid+'_s_loccontentid)');
	eval('topNode.removeChild(document.targetform.'+wellID+'_l_'+locid+'_locsdcid)');
	eval('topNode.removeChild(document.targetform.'+wellID+'_l_'+locid+'_lockeyid1)');
	eval('topNode.removeChild(document.targetform.'+wellID+'_l_'+locid+'_contsdcid)');
	eval('topNode.removeChild(document.targetform.'+wellID+'_l_'+locid+'_contkeyid1)');
	eval('topNode.removeChild(document.targetform.'+wellID+'_l_'+locid+'__status)');
	for(var c=0;c<locColumns.length;c++)
	{
		eval('topNode.removeChild(document.targetform.'+wellID+'_l_'+locid+'_'+locColumns[c][0]+')');
	}

}
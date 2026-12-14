var sTS_Horizontal = "horizontal";
var sTS_Vertical = "vertical";
var lSaved = true;


// Event called when mouse hovers over source plates wells - used by source plate only
function mouseEnterWell(oThis, oInfoDiv){
    //if (top.targetiframe != null){ // i.e. if in plate transfer mode
    if (parent.targetiframe != null){ // i.e. if in plate transfer mode
        showinfo( oInfoDiv, oThis );
    }
    event.srcElement.className = "overWell";
}

// Event called when mouse leaves source plates wells - used by source plate only
function mouseLeaveWell(oThis, oInfoDiv){
    //if (top.targetiframe != null){ // i.e. if in plate transfer mode
    if (parent.targetiframe != null){ // i.e. if in plate transfer mode
        hideinfo(oInfoDiv, oThis)
    }
    event.srcElement.className = "well";
}
// Function submits the platelist form (called from done button on parent frame):
function doDone(){
		navigate(sDoneURL);
}

// Function cancels the transfer (called from cancel button):
function doCancel(){
    navigate(sCancelURL);
}

// Function to display of well info in div panel -- used by source and target plate frames
function showinfo(oDivObject, oElement) {
	//top.document.all(oDivObject).innerHTML = oElement.alt;
	var info=document.getElementById(oElement.id+'_s_platewellid').value;
	var nb=parseInt(document.getElementById(oElement.id+'_l__nb').value);
	if (nb>0)
	{
		info+=':' +document.getElementById(oElement.id+'_l_0_contkeyid1').value;
	}
	parent.document.all(oDivObject).innerHTML =info ;
}

// Function to hide well info in div panel -- used by source and target plate frames
function hideinfo(oDivObject) {
	//top.document.all(oDivObject).innerHTML = "&nbsp;";
	parent.document.all(oDivObject).innerHTML = "&nbsp;";
}

// On key press event -- Used by adhoctransfer.jsp (parent frame) and source plate frame:
function doKeyPress(){
    iKey = window.event.keyCode;

    if (event.keyCode == 27){ // i.e. if escape key is hit
        //top.callDeSelect();
       // parent.callDeSelect();
    }
}


function transferWells() {
	if (parent.sourceiframe.getSelected)
	{
		var itemsselected = parent.sourceiframe.getSelected();
		if ( itemsselected == null || itemsselected.length == 0 ) {
	        //alert( 'Please select at least one item first.' );
	        top.showMessage(top.selectAtleastOneItemMsg);
	        return false;
	 	}
	  else
	  	{
			oObject = event.srcElement;
			//selection
			var selectedIds=trim(parent.sourceiframe.getSelected()).split('%3B');

			var wellEmpty;
			if (parent.sTransferStyle == sTS_Vertical){
				wellEmpty=transferVSequence(parseInt(oObject.num));
			}
			else if (parent.sTransferStyle == sTS_Horizontal){
				wellEmpty=transferHSequence(parseInt(oObject.num));
			}
			
			if (selectedIds.length<=wellEmpty.length)
			{
				for (var t=0;t<selectedIds.length;t++)
				{
					setPlateWell(wellEmpty[t],selectedIds[t],'WEB-PMS/pagetypes/platetransfer/images/well28green.gif');
				}
			}
			else
			{
					alert('Number of PlateWell is inadequate');
			}
	  }
	}
}

function trim(string) 
{ 
return string.replace(/(^\s*)|(\s*$)/g,''); 
} 

function transferVSequence(num)
{
	var wellEmpty=new Array();
	var wellI =num;
	var nb_well= parseInt(document.targetform.i_pw__rows.value);
	var end=false;
	while (!end)
	{
		if (eval('document.targetform.i_pw_'+wellI+'_u_status.value==\'Empty\'')||eval('document.targetform.i_pw_'+wellI+'_u_status.value==\'H2O\''))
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

function transferHSequence(num)
{
	var wellEmpty=new Array();
	var wellI =num;
	var nb_well= parseInt(document.targetform.i_pw__rows.value);
	var end=false;
	while (!end)
	{
		if (eval('document.targetform.i_pw_'+wellI+'_u_status.value==\'Empty\'')||eval('document.targetform.i_pw_'+wellI+'_u_status.value==\'H2O\''))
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

// Function below is called when the view plate button is clicked  - this is called from the target frame when you are
// chosing a plate type to view or selecting an existing plate.
function viewPlate(lExisting, sExistingPlate){
    if (lExisting){ // if selecting an existing plate
        if (sExistingPlate.length > 0){
            viewTargetPlate(sExistingPlate);
        }
        else{
            alert("Please select an existing plate.");
        }
    }
    else{ // else if viewing a holdertype-new plate
        if (targetform.holdertypeid.value != ""){
            //top.viewTargetPlate("");
            viewTargetPlate("");
            
        }
        else{
            alert("Please select a holder type."); // MG
        }
    }
}

// frame and target frame and operated in target frame from parent frame !!
function viewTargetPlate(sKey){
	if (!lSaved){
	    if (confirm("The unsaved transfer(s) you have made to the plate will be lost. Do you wish to continue?\n\n" +
	    "(OK - Continue and lose unsaved transfer, Cancel - Return to the unsaved target plate)")){
            // If key is empty then a new plate will be created
            document.targetform.keyid1.value = sKey;
            document.targetform.action='rc?command='+command+'&'+command+'='+page;
            document.targetform.target='_self';
            document.targetform.submit();
            
            //top.btnStatus("itemform", "btUndo", true); // disable the undo button
            //parent.btnStatus("itemform", "btUndo", true); // disable the undo button
            //top.sourceiframe.partialRefresh();
            sourceiframe.partialRefresh();
        }
        else{
            document.cancelPlate();
        }
    }
    else{
        // If key is empty then a new plate will be created
        document.targetform.keyid1.value = sKey;
        document.targetform.action='rc?command='+command+'&'+command+'='+page;
         document.targetform.target='_self';
        document.targetform.submit();
        //top.btnStatus("itemform", "btUndo", true); // disable the undo button
        //parent.btnStatus("itemform", "btUndo", true); // disable the undo button
    }
}

// Simply refreshes the page and show the existing plate selection form: -- target frame
function existingPlate(){
    document.all("oExistingPlate").style.display = "block";
    document.all("oNewPlate").style.display      = "none";
    document.all("oThePlate").style.display      = "none";
	document.getElementById("oCancel2").innerHTML= "<input type=\"button\" name=\"btCancelPlate2\" value=\"Cancel\"" +
                                                 "onClick=\"cancelPlate();\">"
}

// Simply refreshes the page and show the existing plate selection form: -- target frame
function newPlate(){
    document.all("oExistingPlate").style.display = "none";
    document.all("oNewPlate").style.display      = "block";
    document.all("oThePlate").style.display      = "none";
	document.getElementById("oCancel1").innerHTML= "<input type=\"button\" name=\"btCancelPlate1\" value=\"Cancel\"" +
                                                 "onClick=\"cancelPlate();\">"
}

// Simply reshows the plate if available -- target frame
function cancelPlate(){
    document.all("oExistingPlate").style.display = "none";
    document.all("oNewPlate").style.display      = "none";
    document.all("oThePlate").style.display      = "block";
}

function doSavePlate(){
	document.targetform.action='rc?command=file&file=WEB-PMS/pages/saveqcpr.jsp';
	document.targetform.target='logiframe';
	lSaved = true;
	document.targetform.submit();
}


function setPlateWell(wellID,keyid1,img)
{
	lSaved=false;
	eval('document.targetform.'+wellID+'_u_status.value=\'Active\'');
	eval('document.targetform.'+wellID+'.src=\''+img+'\'');
	if(eval('document.targetform.'+wellID+'__status.value==\'\''))
	{
		eval('document.targetform.'+wellID+'__status.value=\'E\'');
	}
	addLocContent(wellID,'PlateWell',eval('document.targetform.'+wellID+'_s_platewellid.value'),parent.sourceiframe.sSrcSDCID,keyid1)
}

function addLocContent(wellID,locsdcid,lockeyid1,contsdcid,contkeyid1)
{
	eval('var obj=document.targetform.'+wellID);
	var topNode=obj.parentNode;
	eval('document.targetform.'+wellID+'_l__nb.value=\'1\'');
	var input1 = document.createElement('INPUT');
	input1.id = wellID+'_l_0_s_loccontentid';
	input1.type = 'hidden';
	input1.name = wellID+'_l_0_s_loccontentid';
	input1.value = 'New_Loc';
	topNode.appendChild(input1);
	var input2 = document.createElement('INPUT');
	input2.id = wellID+'_l_0_locsdcid';
	input2.type = 'hidden';
	input2.name = wellID+'_l_0_locsdcid';
	input2.value = locsdcid;
	topNode.appendChild(input2);
	var input3 = document.createElement('INPUT');
	input3.id = wellID+'_l_0_lockeyid1';
	input3.type = 'hidden';
	input3.name = wellID+'_l_0_lockeyid1';
	input3.value = lockeyid1;
	topNode.appendChild(input3);
	var input4 = document.createElement('INPUT');
	input4.id = wellID+'_l_0_contsdcid';
	input4.type = 'hidden';
	input4.name = wellID+'_l_0_contsdcid';
	input4.value = contsdcid;
	topNode.appendChild(input4);
	var input5 = document.createElement('INPUT');
	input5.id = wellID+'_l_0_contkeyid1';
	input5.type = 'hidden';
	input5.name = wellID+'_l_0_contkeyid1';
	input5.value = contkeyid1;
	topNode.appendChild(input5);
	var input10 = document.createElement('INPUT');
	input10.id = wellID+'_l_0__status';
	input10.type = 'hidden';
	input10.name = wellID+'_l_0__status';
	input10.value = 'N';
	topNode.appendChild(input10);
	for(var c=0;c<locColumns.length;c++)
	{
			var inputx = document.createElement('INPUT');
			inputx.id = wellID+'_l_0_'+locColumns[c][0];
			inputx.type = 'hidden';
			inputx.name = wellID+'_l_0_'+locColumns[c][0];
			inputx.value = locColumns[c][1];
			topNode.appendChild(inputx);
	}
	
}
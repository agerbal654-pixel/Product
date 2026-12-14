/*
 * Task: Hamilton Reorganization
 * Page :etHamiltonReorg6
 * Charge de la page
 * Auteur: David Gonçalves
 * Société: SPLIMS
 * Fichier: hamiltonReOrgTaskLoad.js
 * crée le 10 septembre 2007
 */

window.attachEvent('onload',addOption);

var sAffectType="Plate";

function addOption()
{
	 var trEl= document.getElementsByName('transferstyle')[0].parentNode.parentNode;
	 var trElTD2= document.getElementsByName('transferstyle')[0].parentNode;
	 var trElTD1 = document.createElement('td');
	 trEl.insertBefore(trElTD1,trElTD2);
	 	var b1 = document.createElement('b');
	 	trElTD1.appendChild(b1);
	 	var label0 = document.createTextNode('  ');
		b1.appendChild(label0);
	 	var label = document.createTextNode('Container Type :');
		b1.appendChild(label);
		trElTD1.appendChild(b1);
		var input1 = document.createElement('<input type=radio name=affectType value=\'Plate\' checked  onclick="clickAffectType()">');
		trElTD1.appendChild(input1);
		var label1 = document.createTextNode('Plate');
		trElTD1.appendChild(label1);
		var input2 = document.createElement('<input type=radio name=affectType value=\'Rack\' onclick="clickAffectType()">');
		trElTD1.appendChild(input2);
		var label2 = document.createTextNode('Rack');
		trElTD1.appendChild(label2);
		var pElnLog=document.all('platecount').parentNode.parentNode;
		pElnLog.style.display = "none";
	
}

function clickAffectType(){
		if (targetiframe.checkIsSaved())
		{
	    if (event.srcElement.checked){
	        sAffectType = event.srcElement.value;
	    openform = document.getElementById('openpage' );
	    	if ( openform == null )
	    {
	        // Create new form to submit report parameter (sdcid, keyid, etc)
	        // to ReportManager page to then pass to BO
	        targetform = document.createElement( 'FORM' );
	        document.appendChild( targetform );
	        targetform.name = 'targetform';
	        targetform.id = 'targetform';
	        targetform.method = 'post';
	        targetform.action = '';
	        addField( targetform, 'hidden', 'holdertypeid', '', 'holdertypeid' );
	        addField( targetform, 'hidden', 'keyid1', '', 'keyid1' );
	        addField( targetform, 'hidden', 'defaultdialog', '', 'defaultdialog' );
	        addField( targetform, 'hidden', 'disabled', '', 'disabled' );
	    	}
				var pEl=document.all('targetinfo').parentNode.parentNode.parentNode.parentNode.parentNode.parentNode;
				var pEln=pEl.childNodes[0].childNodes[0].childNodes[0];
				var pElnLog=document.all('platecount').childNodes[0].childNodes[0];
		    if (sAffectType=='Plate')
		    {
		    	targetform.action = 'rc?command=page&page=tEtHamiltonReorg6P';
		    	targetform.holdertypeid.value='96W deepwell';
		    	pEln.nodeValue='Target Plate :';
		    	pElnLog.nodeValue='Target Plate Log:';
		    	
		    }
		    else
		    {
		    	targetform.action = 'rc?command=page&page=tEtHamiltonReorg6';
		    	targetform.holdertypeid.value='24P Hamilton Rack';
		    	pEln.nodeValue='Target Rack :';
		    	pElnLog.nodeValue='Target Rack Log:';
		    }
				targetform.defaultdialog.value='Open';
				targetform.disabled.value='';
		    targetform.target = 'targetiframe'; 
		    targetform.submit();
	    }
	   }
	   return false;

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






	/*
*       addField function is used to add input fields to a form.
*       @param  form                form name to which the field is to be added.
*       @param  fieldType           Field Type
*       @param  fieldName           Name of the field
*       @param  fieldValue          Value of the field.
*       @param  fieldId             Field Id
*       @public function addField
*/
function addField (form, fieldType, fieldName, fieldValue, fieldId) {
if (document.getElementById) {   	
var input = document.createElement('INPUT');
	input.type = fieldType;
	input.name = fieldName;
	input.value = fieldValue;
	input.id = fieldId;
	form.appendChild(input);
 }
}


/**
*       dumpValues function iterated through all the input fields in the form
*       and displays them.
*       @param  form              form object
*       @public function dumpValuesByForm
*/
function dumpValuesByForm(form) {
	if(form == undefined || form == null ) {
  //alert("Form is null. Cannot display values");
 		top.showMessage(top.allInputsNotSuppliedMsg);
        return;
    }
    	allinputs = form.elements;
    	var str='';
    	for ( i = 0; i < allinputs.length; i++ ) {
        if ( allinputs[i].nodeName == 'INPUT' ){
            str = str + allinputs[i].name + '=' + allinputs[i].value + '\n';
        }
    	}
    //alert(str);
    top.showMessage(str);
}

       

	  //debug function. shows all form values
function dumpValues(formname, source) {
	allinputs = document.getElementById( formname ).elements;
	var str='';
	str += "Dumping out form: " + formname + " from: " + source;
	str += "\nACTION = " + document.getElementById( formname ).action ;
	str += "\nTARGET = " + document.getElementById( formname ).target ;
	str += "\n\nID/NAME = VALUE\n\n";
		for ( i = 0; i < allinputs.length; i++ ) {
			str = str + allinputs[i].id + '/' + allinputs[i].name + ' = ' + allinputs[i].value + '\n';
 		}
		alert(str);
	}
	
	
	function setTitle( title ) {
		document.getElementById( "pagetitle" ).innerHTML = title;
	}
	 
	 function getActionButtonIframe() {
	 	return "maint_iframe";	
		}
		
		
				/*
*       cancelAndReturnToList function is called when Returntolist standard button is clicked from the web page.
*   This function accepts the nextPage parameter which indicates the page to go. If the nextPage parameter is
*   not specified, it looks for returnToListPage variable.  In Maintenance Form page type, it is defined as the
*   list page from which the form was opened. So, if this button is used from Maintenance Form page type, it
*   will take to the list page from which the Maintenace Form was opened.
*
*   Inputs:
*       nextPage            Page to go.
*/
function cancelAndReturnToList(nextPage){
    if (!_pageLoaded) return false;
        if (nextPage != undefined && nextPage != "" ){
            location.href = nextPage;
        } else if( returnToListPage != undefined && returnToListPage != "" ) {
            location.href = returnToListPage;
        } else {
            //alert("Page not specified: cannot return to list page");
            top.showMessage(top.allInputsNotSuppliedMsg);
        }
    
}
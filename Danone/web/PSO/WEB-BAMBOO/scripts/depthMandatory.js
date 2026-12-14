



/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{
depthMandatory() : $Date: 2021/07/30 07:15:00 $
This script make the field "Depth" Mandatory when the value of the field "Type of instrument" is Water level}

{depthMandatory2() : &Date: 15/03/2010 $
This script is used in the case Onchange }

*/


/*window.attachEvent("onload", depthMandatory2);

function depthMandatory2 () {

	var nbrows=document.getElementById('__pr_rows').value;

	var instrumentype ="";
    var Depth="";



	for (i=0; i<nbrows; i++) {

					instrumentype = document.getElementById('pr'+i+'_instrumenttype').value;
                    Depth = document.getElementById('pr'+i+'_u_depth');

                    if (instrumentype == 'Water level') {

                    Depth.readOnly = false;
                    Depth.className = 'mandatoryfield';
                    }

                    else {

                    Depth.readOnly = true;
                    Depth.className = '';
                    document.getElementById('pr'+i+'_u_depth').value="";
                    document.getElementById('pr'+i+'_u_depth').fireEvent('onchange');}

		}


}*/



function depthMandatory() {

var url = top.document.location.href;


var mode="";

var tabURL = url.split("?");

var tabParametres = tabURL[1].split("&");

for(var k = 0; k < tabParametres.length; k++){

                  var tabParamValue = tabParametres[k].split("=");

                       if(tabParamValue[0] == 'mode'){

                        mode = tabParamValue[1];
                        }

            }

if (mode == "Edit") {


			 var nbrows = document.maint_iframe.sdiedit.__pr_rows.value;

				var instrumentid ="";
    		    var Depth="";
    		    var Type="";
    		    var boolean = "";

            for (i=0; i<nbrows; i++) {

            Depth2 = eval("document.maint_iframe.sdiedit.pr"+ i+ "_instrumenttype").value;

            if (Depth2 == "Water level"){


                Depth = eval("document.maint_iframe.sdiedit.pr"+ i+ "_u_depth").value;

                instrumentid =eval("document.maint_iframe.sdiedit.pr"+ i+ "_instrumentid").value;

                if (Depth == "") {

                		top.showMessage('The mandatory field \"Depth\" is not filled for the instrument ' + instrumentid);
                		return false;
                		break;

                		}

               if(window.getChangesMade()){
 		       var msg="Modification have been done.\nPlease \"Save\"" ;
    	       top.showMessage(msg);
    	       return false;}}

    }

    }
        return true;


 }


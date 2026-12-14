/*

{
SamplePointAddSpecification :$Date: 2021/07/30 07:15:00 $
This script is on the page elements Reference Elevation and Point Marks
This script checks if all the elements are closed before adding a new one}


{ SamplePointAddSpecification2() : $Date: 2021/07/30 07:15:00 $
This script is on the SpecSDCLookup2 and transmits to the Java action the samplepointid,
the specid and the specversionid }

*/


function SamplePointAddSpecification (){


//Getting the primary key of the selected SamplePoints


var indicekeyid1 = getColIndex('s_samplepointid');

var samplepoints=getSelectedIds().split('%3B');

var samplepoints2="";

var keyids1 = "";


for (i=0; i<samplepoints.length; i++) {

	samplepoints2= samplepoints[i].split('|');


    keyids1 += ";" + samplepoints2[indicekeyid1];
	}


keyids1 = keyids1.substring(1);

//Opening Specification Lookup

window.open('rc?command=page&page=SpecSDCLookup2&samplepointid='+ keyids1);

}





function SamplePointAddSpecification2 () {

//Getting the paramater "samplepointid" in the url of the page

var samplepointid="";

var url = top.document.location.href;

var tabURL = url.split("?");

var tabParametres = tabURL[1].split("&");


       for(var k = 0; k < tabParametres.length; k++){

   				var tabParamValue = tabParametres[k].split("=");

   				if(tabParamValue[0] == 'samplepointid'){

    			samplepointid = tabParamValue[1];

                  }
       }


//Getting the selected parameters "specid" and "specversionid"


var indicespec = getColIndex('specid');

var indicespecversion = getColIndex('specversionid');


var specifications=getSelectedIds().split('%3B');

var specifications2="";
var spec = "";
var version = "";


for (i=0; i<specifications.length; i++) {

	specifications2 = specifications[i].split('|');

	spec += ";" + specifications2[indicespec];

    version += ";" + specifications2[indicespecversion];
	}

spec = spec.substring(1);
version = version.substring(1);

// making the action fields


addField (document.getElementById('submitdata'), 'hidden', 'action_keyid1', samplepointid, 'action_keyid1');

addField (document.getElementById('submitdata'), 'hidden', 'action_spec', spec, 'action_spec');

addField (document.getElementById('submitdata'), 'hidden', 'action_version', version, 'action_version');


return true;
}






function getColIndex(columnid) {
    if (columnid.length > 0) {
        var columnlist = list_iframe.columnlistmap['list_returncolidlist'].split(';');
        for (i = 0; i < columnlist.length; i++) {
            if (columnlist[i] == columnid) {
                return i;
            }
        }
        return false;
    }
    else {
        return false;
    }
}




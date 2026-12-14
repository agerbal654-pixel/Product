/*
* Present on : SpecSDCMaint, SpecSDCLookupAdd
*
*
*/

function initKeysSetSDIVersionStatus(){


    if (!_pageLoaded) return false;

    if ( typeof(sapphire) != "undefined" && typeof(sapphire.page.maint) != "undefined" ){

        var sSel = sapphire.page.maint.getSelectedColumnValue( "keyid1;keyid2;keyid3;versionstatus" );
        if ( sSel != null && sSel.length > 0 && sSel.indexOf( "%3B" ) == -1 ){
            var submitdata = document.getElementById( "submitdata" );
            var saSel = sSel.split( ";" );

                if ( saSel[3].toLowerCase() != 'e' && saSel[3].toLowerCase() != 'expired' ){
                    submitdata.action_keyid2.value = saSel[1];
                    submitdata.action_keyid1.value = saSel[0];
                }
                else{
                    top.showMessage( "You cannot change the version status of an Expired SDI." );
                }
        }
        else{
            top.showMessage(top.selectOnlyOneItemMsg );
        }
    }
    else{
        top.showMessage( top.noJSAPIFound );
    }

	return true;

}
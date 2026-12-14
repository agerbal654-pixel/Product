function EditSDIAddress(){

	selectedkeys = getSelectedDetailKey('address');
    var selectedKeysArr = getPrimaryKeyArray(selectedkeys,';');
    if(selectedKeysArr.length == 0 || selectedkeys == "") {
        top.showMessage(top.selectAtleastOneItemMsg);
        return;
    }
    var keyid1list="";
    var keyid2list="";
    var keyid3list="";
    var addressidlist="";
    var addresstypelist="";
    var contactfunctionlist="";
    var count = 0;
    var keysArr;
    for(count = 0; count<selectedKeysArr.length; count++ ){
        keysArr =  selectedKeysArr[count];
        if(keysArr.length != 6) {
            top.showMessage(top.malformedAddrsIdMsg);
            return;
        }
        keyid1list = keyid1list == "" ? keyid1list = keysArr[0] : keyid1list += ";"+keysArr[0];
        keyid2list = keyid2list == "" ? keyid2list = keysArr[1] : keyid2list += ";"+keysArr[1];
        keyid3list = keyid3list == "" ? keyid3list = keysArr[2] : keyid3list += ";"+keysArr[2];
        addressidlist = addressidlist == "" ? addressidlist = keysArr[3]
                                                    : addressidlist += ";"+keysArr[3];
        addresstypelist = addresstypelist == "" ? addresstypelist = keysArr[4]
                                                    : addresstypelist += ";"+keysArr[4];
        contactfunctionlist = contactfunctionlist == "" ? contactfunctionlist = keysArr[5]
                                                    : contactfunctionlist += ";"+keysArr[5];
    }
	window.open('rc?command=page&page=LV_AddrInternalMaint&keyid1='+addressidlist+'&keyid2='+addresstypelist);
}
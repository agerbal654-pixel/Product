
function requestconfirm(){
    if (!_pageLoaded) return false;
    document.frames['maint_iframe'].setFieldValue('sdiedit', 'requeststatus', 'Confirmed', '', false,true );
    document.frames['maint_iframe'].setFieldValue('sdiedit', 'u_confirmed_date', 'N', '', false, true);
    document.frames['maint_iframe'].setFieldValue('sdiedit', 'u_confirmed_by', getCurrentUser(), '', false, true);
    document.frames['maint_iframe'].save();

    return true;
}
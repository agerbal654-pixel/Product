/**
* Description: Setting values on Request Id and Request description, when the prompt is onload.
*
* @author artidk
* @version  $ Author: $
            $ Date: 7/17/2024 $
            $ Source: /extra/CVS/profserv/DanoneWorld/web/.../onLoadSendMailPrompt $
            $ Revision: $
            $ Id: onLoadSendMailPrompt $
*/
sapphire.events.attachEvent(this,'onload',getRequestInfo);
function getRequestInfo(){
    var requestId = top.sapphire.page.request.getParameter('reportitemkeyid1');
    var requestDesc = top.sapphire.page.request.getParameter('requestdesc');

    $('#s_requestid').val(requestId);

    $('#requestdescprompt').val(requestDesc);
}



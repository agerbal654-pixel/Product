/**
 *	Projet Bamboo
 *
 *	Description : Script to open the TeleSurveillance page
 * 	@author Fred RABER
 *	@date: 17/03/2010
 *
 */

 function telesurveillance(uploadfile,keyid1,target){

 	var submitdata = document.getElementById("submitdata");
 	if(target==''){
 		submitdata.target = '_parent';
 	}else{
 		submitdata.target=target;
 	}
 	if( typeof(submitdata.uploadfile) == 'undefined'){
            addField (submitdata, "hidden", "uploadfile", uploadfile ,"uploadfile");
    }else{
            submitdata.uploadfile.value =  uploadfile;
    }
    if( typeof(submitdata.keyid1) == 'undefined'){
            addField (submitdata, "hidden", "keyid1", keyid1 ,"keyid1");
    }
    else{
            submitdata.keyid1.value =  keyid1;
    }
    submitdata.action = 'rc?command=page&page=TeleSurveillance';
 	submitdata.submit();
 }


  function dataintegration(uploadfile,keyid1,target){

 	var submitdata = document.getElementById("submitdata");
 	if(target==''){
 		submitdata.target = '_parent';
 	}else{
 		submitdata.target=target;
 	}
 	if( typeof(submitdata.uploadfile) == 'undefined'){
            addField (submitdata, "hidden", "uploadfile", uploadfile ,"uploadfile");
    }else{
            submitdata.uploadfile.value =  uploadfile;
    }
    if( typeof(submitdata.keyid1) == 'undefined'){
            addField (submitdata, "hidden", "keyid1", keyid1 ,"keyid1");
    }
    else{
            submitdata.keyid1.value =  keyid1;
    }
    submitdata.action = 'rc?command=page&page=DataIntegration';
 	submitdata.submit();
 }
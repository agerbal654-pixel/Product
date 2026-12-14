/**
 *	Projet SHIVA R6
 *
 *	Description : Script to have liste of cncm link to a strain (on StrainEdit and StrainView)
 *
 * 	@author Frederic RABER - SPLims
 *	@version
 * 		$Author: dsoares $
 * 		$Revision: 1.1.1.1 $
 * 		$Date: 2021/07/30 07:15:03 $
 *
 */
sapphire.events.attachEvent( window, 'onload', onloadCNCM) ;

function onloadCNCM(){


    var sSQL='select u_cncmid from u_cncm where strainid = \''+sapphire.page.maint.getKeyId1()+'\' order by u_cncmid';
	sapphire.ajax.callClass('sapphire.custom.danoneworld.ajax.GetDatasetBySql', 'executeSelectCallback', {'sql': sSQL}, true, false, 'executeSelectError');

}


function executeSelectCallback(dataset, errmsg){


  if( errmsg.length == 0 ){

   	var tmp='';
  
    for(var i=0; i<dataset.length; i++){
    	if(i>0) tmp=tmp+',';
        tmp=tmp+dataset[i].u_cncmid;
    }
    top.sapphire.page.maint.setFieldValue('sdiedit', 'ref_cncm', tmp, '', false , true );
   
  }
}

function executeSelectError(){
	sapphire.alert('error');
}


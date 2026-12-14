/**
 *	Projet Bamboo
 *
 *	Description : Script de la page AllPointsList
 * 				  regarde les différents types de points et ouvre les pages de modifications concernés.
 *
 * 	@author Jérémy Laudrin - SPLims
 *
 * 		$Version: 1.0 $
 * 		$Date: 2021/07/30 07:15:01 $
 *
 */


function EditorViewPage(mode){

		if (mode != 'View' && mode != 'Edit'){
		top.showMessage('Mode error.');
		return false;
		}

		var urlcommun='';
		var urlGW='';
		var urlSU='';
		var urlNE='';
		var urlMS='';

		if (mode == 'Edit'){

		urlcommun='rc?command=page&page=AllPointMaint';
		urlGW='rc?command=page&page=GroundWaterPointMain';
		urlSU='rc?command=page&page=SurfacePointMaint';
		urlNE='rc?command=page&page=NetworkPointMaint';
		urlMS='rc?command=page&page=MeteoPointMaint';

		}

		if (mode == 'View'){
		urlcommun='rc?command=page&page=AllPointView';
		urlGW='rc?command=page&page=GroundWaterPointView';
		urlSU='rc?command=page&page=SurfacePointView';
		urlNE='rc?command=page&page=NetworkPointView';
		urlMS='rc?command=page&page=MeteoPointView';
		}


		var reg=new RegExp("%3B", "g");
		var selectedIDS=getSelectedIds().replace(reg,';').split(';');
		var nb_rows=selectedIDS.length;

		//Select one point.
		if (nb_rows == 1){

			var variable=selectedIDS[0].split('|');

			var keyid1=variable[0];
			var type=variable[1];

		var urltoopen='';

		if (type =='GW') urltoopen=urlGW;
		if (type =='SU') urltoopen=urlSU;
		if (type =='NE') urltoopen=urlNE;
		if (type =='MS') urltoopen=urlMS;

		urltoopen+='&keyid1='+keyid1;

		if(mode == 'View') fnOpenWindow(urltoopen, '_blank', '800', '600', '', true);
		if(mode == 'Edit') fnOpenWindow(urltoopen, '_self', '800', '600', '', true);

		}else{
		// Select multiple point.

			var variable = selectedIDS[0].split('|');
			var keyids1 = variable[0];
			var types = variable[1];
			var nb_diff = 0;

			for (var i=1 ; i<nb_rows ; i++){

			variable=selectedIDS[i].split('|');
			keyids1 = keyids1 + ';' + variable[0];
			if (types != variable[1]) nb_diff++;
			}
		if(nb_diff == 0){
		//Open specific page
		var urltoopen='';

		if (types =='GW') urltoopen=urlGW;
		if (types =='SU') urltoopen=urlSU;
		if (types =='NE') urltoopen=urlNE;
		if (types =='MS') urltoopen=urlMS;

		urltoopen+='&keyid1='+keyids1;

		if(mode == 'View') fnOpenWindow(urltoopen, '_blank', '800', '600', '', true);
		if(mode == 'Edit') fnOpenWindow(urltoopen, '_self', '800', '600', '', true);

		}
		else{
		//Open generic page
		var urltoopen=urlcommun+'&keyid1='+keyids1;
		if(mode == 'View') fnOpenWindow(urltoopen, '_blank', '800', '600', '', true);
		if(mode == 'Edit') fnOpenWindow(urltoopen, '_self', '800', '600', '', true);
		}
	}
}

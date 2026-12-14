
/*

Projet Danone Hydre

@author Laurent TIPHINE - SPLims


{ OnclickDocumentMaint() : $Date: 2021/07/30 07:15:00 $

This scripts opens a different Lookup for the field Parent Entity ID depending on the Parent Entity Type.


*/




function OnclickDocumentMaint(rowid) {


       //var rows=document.getElementById('__pr_rows').value;

       //for (var i=0; i<rows ; i++) {

       var entitytype = eval("document.sdiedit.pr"+rowid+"_u_sdcid.value");

               if (entitytype == "Group of points") {

               lookupfield( 'pr'+[rowid]+'_u_keyid1', '','','','','','','', 'pr', 'rowid', 'u_keyid1', 'rc?command=page&page=GroupLookupSingle')}


               if (entitytype == "Equipment") {

               lookupfield( 'pr'+[rowid]+'_u_keyid1', '','','','','','','', 'pr', 'rowid', 'u_keyid1', 'rc?command=page&page=EquipmentLookup')}


               if (entitytype == "Event") {

               lookupfield( 'pr'+[rowid]+'_u_keyid1', '','','','','','','', 'pr', 'rowid', 'u_keyid1', 'rc?command=page&page=EventLookup')}


               if (entitytype == "Point") {

               lookupfield('pr'+[rowid]+'_u_keyid1', '','','','','','','', 'pr', 'rowid', 'u_keyid1', 'rc?command=page&page=ControlPointsLookup')}


               if (entitytype == "Log") {

               lookupfield('pr'+[rowid]+'_u_keyid1', '','','','','','','', 'pr', 'rowid', 'u_keyid1', 'rc?command=page&page=SPLogLookup')}


       }




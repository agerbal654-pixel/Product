/**
 *	Projet SPLIMS
 *
 *	Description : Script to open the data entry page Print Intermediate CoA
 *

 * 	@author Laurent TIPHINE
 *
 *
 */


 function openPrintIntermediateCoA (page){


 var cle="";

 var tab="";

 var keyids =getSelectedIds();

 tab = keyids.split("|");

 cle=tab[0];









 if (page == 'premiere') {

 navigate('rc?command=page&page=DataEntrySampleView2&queryid=AnalysisCompleted&param1='+cle);}

if (page == 'seconde') {navigate('rc?command=page&page=DataEntrySampleView3&queryid=AnalysisCompleted&param1='+cle);}

if (page== 'troisieme') {navigate('rc?command=page&page=DataEntrySampleView4&queryid=Sampleworkorder&param1='+cle);}

if (page== 'quatrieme') {navigate('rc?command=page&page=ManagePrintCoA&queryid=Datasetscompleted&param1=' +cle);}

if (page== 'cinquieme') {navigate('rc?command=page&page=SampleSearchPrintCOA&queryid=Datasetscompleted&param1=' +cle);}



}
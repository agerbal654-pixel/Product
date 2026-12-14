/*
@author jdelage
@version 2020/04/17
@description: to open lookup QCBatchItemLookup with a restrictivewhere 
based on function add(elementid) implemented on JSP com.labvantage.opal.elements.qcbatchitemmaint.QCBatchItem
WebPage : all element of qcbatchitemmaint
*/


function addcustom() {
var sel = getSelectedRowID( 'qcbatchitemmaint' );
if ( sel.length > 0 ) { 
    var selected = sel.split( ';' );
    if ( selected.length > 1 ) {
        sapphire.alert('Select only one row to add sample.'); 
        return; 
    } 
} 
	var sForm = sapphire.page.request.data.page;
	
	var sQCMethod = "";
	if( sForm != 'wzQCBatchCreateDtail'){
		//other pages
		sQCMethod = sapphire.page.maint.getAllColumnValues("qcmethodid");
	}else {
		//wizard
		
		sQCMethod = sapphire.page.request.data.__qcmethodid;
	}
	
	var sRestrictiveWhere = 's_sampleid in (';
	sRestrictiveWhere += 'select distinct s_sampleid from (SELECT * FROM S_SAMPLE where S_SAMPLE.disposalstatus IS NULL ';
	sRestrictiveWhere += 'AND (S_SAMPLE.requestid IS NULL OR (S_SAMPLE.requestid in ( SELECT req.s_requestid FROM s_request req WHERE req.requeststatus NOT IN (\'Initial\',\'Planned\')))))s_sample, ';
	sRestrictiveWhere += '(SELECT * FROM S_QCMETHOD_WORKITEM where S_QCMETHOD_WORKITEM.s_qcmethodid = \''+sQCMethod+'\')a, workitemitem, ';
	sRestrictiveWhere += '(SELECT * FROM SDIDATA WHERE SDIDATA.sdcid=\'Sample\' AND SDIDATA.s_datasetstatus=\'Initial\' AND (SDIDATA.s_qcbatchitemid IS NULL OR SDIDATA.s_qcbatchitemid = \'\' ))sdidata, ';
	sRestrictiveWhere += 'paramlist, ( SELECT * FROM s_qcmethod WHERE s_qcmethod.s_qcmethodid = \''+sQCMethod+'\') b ';
	sRestrictiveWhere += 'where b.s_qcmethodid=a.s_qcmethodid AND a.workitemid=WORKITEMITEM.workitemid ';
	sRestrictiveWhere += 'AND WORKITEMITEM.keyid1=SDIDATA.paramlistid AND (WORKITEMITEM.keyid2=SDIDATA.paramlistversionid OR WORKITEMITEM.keyid2=\'C\') AND WORKITEMITEM.keyid3=SDIDATA.variantid AND WORKITEMITEM.SDCID=\'ParamList\' ';
	sRestrictiveWhere += 'AND SDIDATA.paramlistid=PARAMLIST.paramlistid AND SDIDATA.paramlistversionid=PARAMLIST.paramlistversionid AND SDIDATA.variantid = PARAMLIST.variantid ';
	sRestrictiveWhere += 'AND SDIDATA.sdcid=\'Sample\' AND SDIDATA.keyid1=S_SAMPLE.s_sampleid AND SDIDATA.s_datasetstatus=\'Initial\' ';
	sRestrictiveWhere += 'AND (SDIDATA.s_qcbatchitemid IS NULL OR SDIDATA.s_qcbatchitemid = \'\' ) AND ((b.u_behaviour=\'And\' AND (SELECT COUNT(DISTINCT swi.workitemid) ';
	sRestrictiveWhere += 'FROM SDIWORKITEM swi JOIN S_QCMETHOD_WORKITEM sqc ON swi.workitemid=sqc.workitemid AND sqc.s_qcmethodid=\''+sQCMethod+'\' WHERE swi.keyid1=S_SAMPLE.s_sampleid)= ';
	sRestrictiveWhere += '(SELECT COUNT(sqc1.workitemid) FROM S_QCMETHOD_WORKITEM sqc1 WHERE sqc1.s_qcmethodid=\''+sQCMethod+'\')) OR (b.u_behaviour=\'Or\')) ';
	sRestrictiveWhere += 'AND ((S_SAMPLE.samplestatus=\'Received\' AND (S_SAMPLE.u_prep_required_flag=\'N\' OR S_SAMPLE.u_prep_required_flag IS NULL)) ';
	sRestrictiveWhere += 'OR (S_SAMPLE.samplestatus=\'Received\' AND S_SAMPLE.u_prep_required_flag=\'Y\' AND S_SAMPLE.u_preparation_status=\'Ready for lab\') ';
    sRestrictiveWhere += 'OR (S_SAMPLE.samplestatus=\'InProgress\')) AND s_sample.qcsampletype = \'Unknown\' AND((select count(*) from u_s_qcmethod_laboratory s where s.s_qcmethodid = b.s_qcmethodid and s.s_qcmethodversionid = b.s_qcmethodversionid) = 0 ';
    sRestrictiveWhere += 'OR EXISTS(SELECT 1 FROM sdidata sd WHERE sd.u_departmentid in(select s.departmentid from u_s_qcmethod_laboratory s where s.s_qcmethodid = b.s_qcmethodid and s.s_qcmethodversionid = b.s_qcmethodversionid) and sd.keyid1 = s_sample.s_sampleid and sd.sdcid = \'Sample\' ))) ';

	elementid = 'qcbatchitemmaint';    
	var oPL = sapphire.util.propertyList.create();
	var pageid = 'QCBatchItemLookup';
    oPL.set('restrictivewhere',sRestrictiveWhere);
    oPL.set('lookupcallback','qcbatchitemmaint.addNewItem_sdiitem');
	
    sapphire.page.navigate('rc?command=page&page='+pageid,'N','_new',sapphire.util.propertyList.toForm(oPL)); 
}

function openlookup() {

var sel = getSelectedRowID( 'qcbatchitemmaint' );

	if ( sel.length == 0 ) 
	{
		sapphire.alert('Select At Least one row.'); 
        return; 
	 
	}
	var sQcbatchid = getSelectedColumnValue('qcbatchitemmaint','s_qcbatchid');
	var sSample = getSelectedColumnValue('qcbatchitemmaint','keyid1');
	var sQcbatchitem = getSelectedColumnValue('qcbatchitemmaint','qcbatchitem');
	
	
	var sRestrictiveWhere = 'SDIDATA.S_QCBATCHID in (\''+sQcbatchid.replace(/;/g,"','")+'\') and SDIDATA.sdcid = \'Sample\' and sdidata.keyid1 in (\''+sSample.replace(/;/g,"','")+'\') and sdidata.s_qcbatchitemid in (\''+sQcbatchitem.replace(/;/g,"','")+'\') ';
	var sUrl = 'rc?command=page&page=DataSetLookup';
	var oPropertyList = sapphire.util.propertyList.create();
    oPropertyList.set( 'queryid', 'AllDatasets' );
	oPropertyList.set( 'restrictivewhere', sRestrictiveWhere );
	oPropertyList.set('sdcid','DataSet');
	sapphire.lookup.util.openWindow( 'TestWindow', 'Test', sUrl, 800, 600, false, sapphire.util.propertyList.toForm(oPropertyList), false );
								
}

package sapphire.custom.danoneworld;

import com.labvantage.sapphire.actions.storage.AddTrackItem;
import com.labvantage.sapphire.actions.storage.EditTrackItem;

import sapphire.SapphireException;
import sapphire.accessor.ActionException;
import sapphire.action.BaseAction;
import sapphire.action.SendMail;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;


/**
 *Add created TrackItem in selected boxes 
 * 
 * @author maennami
 * @creation 2017/07/10
 * @version 2018/03/13
 * @page StudyUtrechtMaint
 * @FRS FRS_16 Danone Utrecht
 *
 */
public class AddReserveLocationTI extends BaseAction{
	
	
	public void processAction(PropertyList props) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(),"Action AddReserveLocationTI START");
		
		 /*Variable for message error*/
		 StringBuilder sbMsgError = new StringBuilder();
		 /*Current Study*/
		 String sStudyId 	    = props.getProperty("sStudyId", "");
		 Logger.logInfo("**********sStudyId:"+sStudyId);
		/*Number of trackItem to created*/
		 String sCopies 	    = props.getProperty("copies", "");
		 Logger.logInfo("**********sCopies:"+sCopies);
		 /*Selected Boxes in prompt*/
		 String sStoredBoxe 	= props.getProperty("storedboxes", "");
		 Logger.logInfo("**********sStoredBoxe:"+sStoredBoxe);

		String sTrackItem = "";
		DataSet dsStorageUnit = getStorageUnitFromSelectedBox(sStoredBoxe);
		Logger.logDebug( this.getClass().getSimpleName(), "dsStorageUnit :"+dsStorageUnit.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsStorageUnit );
		boolean bE=isCheckIfBoxHaveASpaceAvailable(Integer.parseInt(sCopies),dsStorageUnit);
		Logger.logInfo("**********bE:"+bE);
		
		if(bE==false){
			
			sbMsgError.append("Error:  you have not enough available positions in the selected boxes for ");
			sbMsgError.append(sCopies);
			sbMsgError.append(" reservation locations. Please, select additional boxes.");
			throw new SapphireException(sbMsgError.toString());
			
		}else if(bE==true){
			
			sTrackItem=doCreateTrackItem(sStudyId,sCopies,dsStorageUnit.getColumnValues( "storageunitid", ";" ));
			//doStorageTrackItemInBoxes(sTrackItem, dsStorageUnit.getColumnValues( "storageunitid", ";" ),sStudyId);
			acceptReservation(sStudyId, sTrackItem);
		
		   }

	   	
    	
		Logger.logInfo(this.getClass().getSimpleName(),"Action AddReserveLocationTI END");
	}
	
	/**
	 * Check storage unit is empty also check position of selected boxes is enough for store trackitem
	 * @param iCopie : Number of Copies
	 * @param dsStorageUnit :  DataSet of StorageUnit with Id and flag spaceavailable
	 * @return true if you have enough space
	 */
	public boolean isCheckIfBoxHaveASpaceAvailable(int iCopie, DataSet dsStorageUnit){
		
		Logger.logInfo(this.getClass().getSimpleName(),"Method isCheckIfBoxHaveASpaceAvailable START");
		boolean bE2=true;
		int iNbreOfSpaceAvailble=0;
		
		boolean bE1=dsStorageUnit.getColumnValues( "spaceavailflag", ";" ).contains("N");
		
		Logger.logInfo("**************bE1:"+bE1);
		
		if(bE1==false){
			for (int i = 0; i < dsStorageUnit.getRowCount(); i++) {
				iNbreOfSpaceAvailble+=getNumberOfStorageUnitForSpaceAvailFlagIsY(dsStorageUnit.getValue( i, "storageunitid"));
			}
			
			if(iNbreOfSpaceAvailble<iCopie){
				bE2=false;
			}
			
			Logger.logInfo("**************iNbreOfSpaceAvailble:"+iNbreOfSpaceAvailble);
			
			Logger.logInfo("**************bE2:"+bE2);
			
		}else if(bE1==true){
			
			bE2=false;
		}
		
		Logger.logInfo(this.getClass().getSimpleName(),"Method isCheckIfBoxHaveASpaceAvailable END");
		
		
		return bE2;
	}
	
	
	
	/**
	 * Get Storage Unit and space available related with selected Box
	 * @param sBoxId : Box Id speareted by ;
	 * @return Storage Unit Id separeted by ;
	 */
	public DataSet getStorageUnitFromSelectedBox(String sBoxId){
		Logger.logInfo(this.getClass().getSimpleName(),"Method getStorageUnitFromSelectedBox START");
		
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("select storageunitid , spaceavailflag ");
		sbSQL.append("FROM storageunit ");
		sbSQL.append("where linksdcid='LV_Box' and linkkeyid1 in ('");
		sbSQL.append(sBoxId.replaceAll( ";", "','" ));
		sbSQL.append("')");
		sbSQL.append("ORDER BY CHARINDEX('");
		sbSQL.append(sBoxId);  
		sbSQL.append("',storageunit.linkkeyid1)");
		DataSet dsStorageUnitId = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		Logger.logDebug( this.getClass().getSimpleName(), "dsStorageUnitId : "+dsStorageUnitId.getRowCount());
		Logger.logDebug( this.getClass().getSimpleName(), dsStorageUnitId );

		Logger.logInfo(this.getClass().getSimpleName(),"Method getStorageUnitFromSelectedBox END");
		
		return dsStorageUnitId;
		
	}
	
	/**
	 * Get number if space avialable in selected storage unit
	 * @param StorageUnitId : StorageUnit Id
	 * @return number of space available
	 */
	public int getNumberOfStorageUnitForSpaceAvailFlagIsY(String StorageUnitId){
		Logger.logInfo(this.getClass().getSimpleName(),"Method getNumberOfStorageUnitForSpaceAvailFlagIsY START");
		
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("select count(*) as nbre ");
		sbSQL.append("FROM storageunit ");
		sbSQL.append("where spaceavailflag='Y' and parentid ='");
		sbSQL.append(StorageUnitId);
		sbSQL.append("'");
		sbSQL.append( "AND storageunit.storageunitid not in (");
		sbSQL.append( "select distinct su.storageunitid " );
		sbSQL.append( "FROM storageunit su inner join reservestorageunit res on su.storageunitid=res.storageunitid " );
		sbSQL.append( "WHERE su.spaceavailflag='Y' and su.parentid ='").append( StorageUnitId).append("' ) ");
		
		DataSet dsNbre = this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		
		int iNbre=Integer.parseInt(dsNbre.getColumnValues("nbre", ""));
		
		Logger.logInfo("********iNbre:"+iNbre);

		Logger.logInfo(this.getClass().getSimpleName(),"Method getNumberOfStorageUnitForSpaceAvailFlagIsY END");		
		
		return iNbre;
		
	}
	
	
	
	/**
	 * Edit TrackItem to Link with the study
	 * @param sTrackItem : TrackItem Id separated by ;
	 * @param sStorageUnitId : Storage Unit Id separated by ;
	 * @param sStudyId : Study Id separated ;
	 * @throws ActionException
	 */
	public void doStorageTrackItemInBoxes(String sTrackItem, String sStorageUnitId,String sStudyId) throws ActionException{
		Logger.logInfo(this.getClass().getSimpleName(),"Method doStorageTrackItemInBoxes START");
		
		String[] sTrackItems=sTrackItem.split(";");
		DataSet dsSUParent=getStorageUnitIdFromParentStoageUnitID(sStorageUnitId,sTrackItems.length);
		
		String sNewStorageUnitId=dsSUParent.getColumnValues( "storageunitid", ";" );
		
		Logger.logInfo("**************sNewStorageUnitId:"+sNewStorageUnitId);
		
		PropertyList pl = new PropertyList();
		pl.setProperty( EditTrackItem.PROPERTY_TRACKITEMID, sTrackItem);
		pl.setProperty( EditTrackItem.PROPERTY_SDCID ,"Study");
		pl.setProperty( EditTrackItem.PROPERTY_KEYID1,sStudyId);
		pl.setProperty( "currentstorageunitid",sNewStorageUnitId);
		this.getActionProcessor().processAction( EditTrackItem.ID, EditTrackItem.VERSIONID, pl );
		
		Logger.logInfo(this.getClass().getSimpleName(),"Method doStorageTrackItemInBoxes END");
	}
	
	
	/**
	 * Get Storage Unit id parent from Storage unit id where spaceavailflag='Y'
	 * @param sStorageUnitid : StorageUnit Id
	 * @return : Storage Unit Id separated by ;
	 */
	public DataSet getStorageUnitIdFromParentStoageUnitID(String sStorageUnitid , int iNumTrackItem){
		Logger.logInfo(this.getClass().getSimpleName(),"Method getStorageUnitIdFromParentStoageUnitID START");
		
		StringBuffer sbSQL = new StringBuffer();
		sbSQL.append("select storageunitid ,storageunitlabel");
		sbSQL.append(" FROM storageunit ");
		sbSQL.append(" where spaceavailflag='Y' and parentid in ('");
		sbSQL.append(sStorageUnitid.replaceAll( ";", "','")).append("') ");
		sbSQL.append( "AND storageunit.storageunitid not in (");
		sbSQL.append( "select distinct su.storageunitid " );
		sbSQL.append( "FROM storageunit su inner join reservestorageunit res on su.storageunitid=res.storageunitid " );
		sbSQL.append( "WHERE su.spaceavailflag='Y' and su.parentid in ('").append( sStorageUnitid.replaceAll( ";", "','")).append("') ) ");
		sbSQL.append( "ORDER BY CHARINDEX('");
		sbSQL.append(sStorageUnitid);  
		sbSQL.append("',storageunit.parentid),labelpath ");
		sbSQL.append( "OFFSET 0 ROWS FETCH NEXT " ).append( iNumTrackItem ).append( " ROWS ONLY" ); // To limit row dataset equal trackitem
		DataSet dsSUParent= this.getQueryProcessor().getSqlDataSet(sbSQL.toString());
		Logger.logDebug( this.getClass().getSimpleName(), "dsStorageUnitId: "+dsSUParent.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsSUParent );

		Logger.logInfo(this.getClass().getSimpleName(),"Method getStorageUnitIdFromParentStoageUnitID END");
		
		
		return dsSUParent;
		
	}
	
	
	/**
	 * Create TrackItem
	 * @param sStudyId : Study Id separeted by ;
	 * @param sCopies : # Copy
	 * @return : TrackItem Id separeted by ;
	 * @throws ActionException
	 */
	public String doCreateTrackItem(String sStudyId,String sCopies, String sStorageUnitId) throws ActionException{
		Logger.logInfo( this.getClass().getSimpleName(), "Method  doCreateTrackItem START" );
		
		DataSet dsSUParent = getStorageUnitIdFromParentStoageUnitID(sStorageUnitId, Integer.parseInt(sCopies));
		Logger.logDebug( this.getClass().getSimpleName(), dsSUParent.getRowCount() );
		Logger.logDebug( this.getClass().getSimpleName(), dsSUParent );
		PropertyList pl=new PropertyList();
		pl.setProperty(AddTrackItem.PROPERTY_SDCID,"Study");
		pl.setProperty(AddTrackItem.PROPERTY_KEYID1,sStudyId);
		pl.setProperty(AddTrackItem.PROPERTY_NUMOFTRACKITEMS,sCopies);
		pl.setProperty(AddTrackItem.PROPERTY_LOCATION, dsSUParent.getColumnValues( "storageunitid", ";" ));
		pl.setProperty( "currentstorageunitid", dsSUParent.getColumnValues( "storageunitid", ";" ));
		this.getActionProcessor().processAction(AddTrackItem.ID, AddTrackItem.VERSIONID, pl, true);
		
		Logger.logInfo("********newkeyid1:"+pl.getProperty(AddTrackItem.RETURN_NEWKEYID1));
		
		Logger.logInfo( this.getClass().getSimpleName(), "Method  doCreateTrackItem END" );
		return pl.getProperty(AddTrackItem.RETURN_NEWKEYID1);
	}
	
	
	/**
	 * Unstore the trackitems 
	 * Mark the location as reserved
	 * Mantis  22555
	 * @param sStudyId : Study Id separated 
	 * @throws SapphireException
	 */
	public void acceptReservation(String sStudyId, String sTrackItem) throws SapphireException {
		Logger.logInfo( this.getClass().getSimpleName(), "Method  acceptReservation START" );
		PropertyList pl;
		if(!sTrackItem.equals("")){
			
			int blockEdit = 1000;
			int max_i=0;
			String [] tabTrackitemid = sTrackItem.split(";");
			StringBuffer sbCurrentTIs;
			
			for (int line=0; line< tabTrackitemid.length; line+=blockEdit){
				
				max_i = line+blockEdit;
				if ( (line+blockEdit) >tabTrackitemid.length ){
					max_i =tabTrackitemid.length;
				}
				
				sbCurrentTIs = new StringBuffer();
				for(int i=line; i<max_i; i++){
					sbCurrentTIs.append(tabTrackitemid[i]);
					sbCurrentTIs.append(";");
				}
				String sCurrentTIs = sbCurrentTIs.substring(0, (sbCurrentTIs.lastIndexOf(";")));
				
				StringBuffer sbTrackItemToEdit = new StringBuffer();
				sbTrackItemToEdit.append(" select trackitem.trackitemid ");
				sbTrackItemToEdit.append(" from trackitem ");
				sbTrackItemToEdit.append(" where trackitem.linksdcid = 'Study' ");
				sbTrackItemToEdit.append(" and trackitem.linkkeyid1 = '").append(sStudyId).append("'");
				sbTrackItemToEdit.append(" and trackitem.trackitemid IN ('").append(sCurrentTIs.replaceAll(";", "','")).append("')");
				sbTrackItemToEdit.append(" and currentstorageunitid is not null");
				DataSet dsTrackItemToEdit = this.getQueryProcessor().getSqlDataSet(sbTrackItemToEdit.toString());
				
				pl = new PropertyList();
				pl.setProperty(EditTrackItem.PROPERTY_TRACKITEMID,dsTrackItemToEdit.getColumnValues("trackitemid", ";"));
				pl.setProperty("reservelocation","Y");
				pl.setProperty("currentstorageunitid",BaseAction.NULL);
				this.getActionProcessor().processAction(EditTrackItem.ID, EditTrackItem.VERSION, pl);

				//logic for email notification Mantis 0029029 || FRS 151120_FDS_DANONE_UTRECHT_V12.8 updated

				String success=pl.getProperty("(return)","");

				if(!success.isEmpty() && success.equalsIgnoreCase("1")){
					pl.clear();
					pl.setProperty("sStudyid", sStudyId);
					try {
						Logger.logInfo("***** Start ActionProcessor *****");
						Logger.logInfo("***** Action PropertyList : "+pl.toJSONString());
						this.getActionProcessor().processAction("StudyEmailReserveNotication", "1", pl);
					} catch ( ActionException e) {
						Logger.logInfo("Error to execute Action..............Message : "+e.getLocalizedMessage()+"<<<<>>>>  Cause : "+e.getCause());
						throw new SapphireException("Failed to execute Action");
					}
				}


			}
			
		}
		
		Logger.logInfo( this.getClass().getSimpleName(), "Method  acceptReservation END" );
	}
	
}
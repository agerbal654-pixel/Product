package sapphire.custom.danoneworld.util;

//Imports
import sapphire.SapphireException;
import sapphire.action.BaseAction;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.xml.PropertyList;

public class CreateDeleteTI extends BaseAction{

	public void processAction(PropertyList props) throws SapphireException{
		Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" START...");
		// Variables
		String sStudyID = (String) props.getProperty("studyid", "");

		    

		StringBuilder sbQuery = new StringBuilder();
		sbQuery.append("SELECT at1.trackitemid, at1.trackitemdesc, at1.trackitemstatus, at1.parentid, at1.linksdcid, at1.linkkeyid1, at1.linkkeyid2, at1.linkkeyid3, at1.containertypeid, at1.qtycurrent, at1.qtyunits, at1.currentstorageunitid, at1.reservestorageunitid, at1.orientation, ");
		sbQuery.append("at1.cocrequiredflag, at1.controlsubstanceflag, at1.usersequence, at1.notes, at1.auditdeferflag, at1.templateflag, at1.qtycurrenttype, at1.custodialdepartmentid, at1.custodialuserid, at1.custodytakendt, ");
		sbQuery.append("at1.ownerdepartmentid, at1.firstusedt, at1.expirydt, at1.usecount, at1.freezethawflag, at1.freezethawcount, at1.freezethawcountmax, at1.freezethawcountwarn, at1.trackitemlabel, at1.activeflag ");
		sbQuery.append("FROM a_trackitem at1 ");
			sbQuery.append("join (select at2.trackitemid, max (at2.auditsequence) as sequenceaudit ");
			sbQuery.append("from a_trackitem at2 ");
			sbQuery.append("where at2.linkkeyid1 in (select s_sampleid from s_sample where sstudyid='").append(sStudyID).append("') ");
			sbQuery.append("group by at2.trackitemid) track on track.trackitemid=at1.trackitemid and track.sequenceaudit=at1.auditsequence ");
		sbQuery.append("WHERE at1.AUDITOPFLAG ='D' ");

		DataSet dsTI = this.getQueryProcessor().getSqlDataSet(sbQuery.toString());
		Logger.logInfo(this.getClass().getSimpleName(), "dsTI.showData() : "+dsTI.getRowCount());
		dsTI.showData();

		if(dsTI.getRowCount() > 0){
			processActionLoop("AddSDI", "TrackItemSDC", dsTI);
		}

		Logger.logInfo(this.getClass().getSimpleName(), "Action "+this.getClass().getSimpleName()+" END...");
	}

	public void processActionLoop(String sActionId, String sSDCId, DataSet ds) throws SapphireException{

		Logger.logInfo(this.getClass().getSimpleName(),"method processActionLoop starts...");
		int MaxParameterInAction=200;
		int tmp=ds.getRowCount()/MaxParameterInAction;
		int start=0;
		int end=MaxParameterInAction;
		ActionBlock ab = new ActionBlock();

		for(int i=0;i<tmp;i++){
			Logger.logInfo(this.getClass().getSimpleName(),"Start ActionBlock  , start row="+start+" and end row="+end);

			String sActionName = sActionId+"-"+i;
			ab.setAction(sActionName, sActionId, "1");
			ab.setActionProperty(sActionName, "sdcid", sSDCId);
			ab.setActionProperty(sActionName, "auditactivity", "Restore SDI");
			ab.setActionProperty(sActionName, "auditreason", "Restore the TI deleted by user error");
			ab.setActionProperty(sActionName, "overrideautokey", "Y");

			for(int j = 0; j < ds.getColumnCount(); j++)
				ab.setActionProperty(sActionName, ds.getColumnId(j), ds.getColumnValues(ds.getColumnId(j), start,end,";") );
			start=start+MaxParameterInAction;
			end=end+MaxParameterInAction;
		}
		
		if(MaxParameterInAction*tmp<ds.getRowCount()){
			start=MaxParameterInAction*tmp;
			end=ds.getRowCount();

			Logger.logInfo(this.getClass().getSimpleName(),"Start ActionBlock  , start row="+start+" and end row="+end);
			String sActionName = sActionId;
			ab.setAction(sActionName, sActionId, "1");
			ab.setActionProperty(sActionName, "sdcid", sSDCId);
			ab.setActionProperty(sActionName, "auditactivity", "Restore SDI");
			ab.setActionProperty(sActionName, "auditreason", "Restore the TI deleted by user error");
			ab.setActionProperty(sActionName, "overrideautokey", "Y");

			for(int j = 0; j < ds.getColumnCount(); j++)
				ab.setActionProperty(sActionName, ds.getColumnId(j), ds.getColumnValues(ds.getColumnId(j), start,end,";") );
		}
		if(ab.getActionCount() > 0){
			this.getActionProcessor().processActionBlock(ab);
		}
	}
}

package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.DataSet;
import sapphire.util.Logger;
import sapphire.util.SDIData;
import sapphire.util.SafeSQL;
import sapphire.util.StringUtil;
import sapphire.xml.PropertyList;

public class LV_IncdtFind extends BaseSDCRules
{
	public QueryProcessor qp = null;
	public ActionProcessor ap = null;
	DataSet dsPrimary = null ;



	@Override
	public void postAdd( SDIData sdiData, PropertyList actionProps ) throws SapphireException {
		logger.info("Business rule LV_IncdtFind postAdd START");

		//When a new Incident Find is added -> callNotification API
		DataSet dsPrimary = sdiData.getDataset(SDIData.PRIMARY);
		String incidentId = dsPrimary.getColumnValues( "incidentid",";" );
		logger.info( "incidentId=" + incidentId );

		PropertyList input = new PropertyList();
		input.setProperty(  "incidentId",incidentId);

		getActionProcessor().processAction( "CallNotification","1",input );

	}

	@Override
	public void postEdit( SDIData sdiData, PropertyList actionProps ) throws SapphireException{
		logger.info("Business rule LV_IncdtFind postEdit START");

		//When an Incident Find is updated -> callNotification API
		DataSet dsPrimary = sdiData.getDataset(SDIData.PRIMARY);
		String incidentId = dsPrimary.getColumnValues( "incidentid",";" );
		logger.info( "incidentId=" + incidentId );

		PropertyList input = new PropertyList();
		input.setProperty(  "incidentId",incidentId);

		getActionProcessor().processAction( "CallNotification","1",input );
	}



	@Override
	public void preDelete(String rsetid, PropertyList actionProps) throws SapphireException {
		logger.info("Business rule LV_IncdtFind preDelete START");

		String incidentfindid[] = StringUtil.split(actionProps.getProperty("keyid1"), ";");
		logger.info( "incidentfindid=" + incidentfindid );

		SafeSQL safeSQL= new SafeSQL();
		StringBuilder sqlIncident = new StringBuilder();
		sqlIncident.append( "SELECT incidentid FROM incidentfind ");
		sqlIncident.append("WHERE incidentfindid='" +incidentfindid[0] + "';" );
		DataSet dsIncidentId =getQueryProcessor().getPreparedSqlDataSet(sqlIncident.toString(), safeSQL.getValues());

		//When a new Incident Find is deleted -> callNotification API
		if(dsIncidentId.getRowCount()>0)
		{
			logger.info("incidentid=" + dsIncidentId.getColumnValues( "incidentid", ";"));

			PropertyList input = new PropertyList();
			input.setProperty(  "incidentId",dsIncidentId.getColumnValues( "incidentid", ";"));

			getActionProcessor().processAction( "CallNotification","1",input );
		}

	}




//	@Override
//	public void postEdit( SDIData sdiData, PropertyList actionProps ) throws SapphireException{
//
//		DataSet dsPrimary = sdiData.getDataset( SDIData.PRIMARY );
//		String incidentFindDesc = dsPrimary.getColumnValues( "incidentfinddesc" ,";") ;
//		String priority = dsPrimary.getColumnValues( "priority" ,";") ;
//		String rootCause = dsPrimary.getColumnValues( "u_rootcause" ,";") ;
//		String investigationLog = dsPrimary.getColumnValues( "investigationlog" ,";") ;
//		String investigator = dsPrimary.getColumnValues( "investigationby" ,";") ;
//
//		String incidentId = dsPrimary.getColumnValues( "incidentid",";" );
//
//		for(int i=0;i<dsPrimary.getRowCount();i++)
//		{
//			if(hasPrimaryValueChanged( dsPrimary,i,incidentFindDesc ) || hasPrimaryValueChanged( dsPrimary,i,priority ) || hasPrimaryValueChanged( dsPrimary,i,rootCause ) || hasPrimaryValueChanged( dsPrimary,i,investigationLog ) || hasPrimaryValueChanged( dsPrimary,i,investigator ) )
//			{
//				//na piasw ta data policy
//				//kalesw api
//			}
//		}
//
//	}
//
//	@Override
//	public void postDelete(String rsetid, PropertyList actionProps) throws SapphireException {
//		//mipws en i predelte edw?
//		//incident id
//		//na piasw ta data policy
//		//kalesw api
//
//		String incidentId = dsPrimary.getColumnValues( "incidentid",";" );
//
//	}
}
package sapphire.custom.danoneworld.rules;

import sapphire.SapphireException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.action.BaseSDCRules;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;
import sapphire.util.SDIData;
import sapphire.xml.PropertyList;

public class Department extends BaseSDCRules {

	QueryProcessor qp;
	ActionProcessor ap;
	
	public boolean requiresBeforeEditImage() {
		return true;
	}

	public void preEdit(SDIData sdidata, PropertyList propertylist)throws SapphireException{

		info("----------------- Business rule preAdd on Department START ----------------");

		ap = this.getActionProcessor();
		qp = this.getQueryProcessor();

		DataSet dsPrimary = sdidata.getDataset("primary");
		for(int i=0;i<dsPrimary.getRowCount();i++){
			String departmentId = dsPrimary.getValue(i, "departmentid", "");
			String parentDepartmentId = dsPrimary.getValue(i, "u_parent_department", "");
			if(departmentId.equals(parentDepartmentId)){
				throwError("Department_preEdit",TYPE_VALIDATION,"Department id and parent department can't be equal.");
			}
		}

		info("----------------- Business rule preAdd on Department END ----------------");
	}
	
	public void postAdd(SDIData sdidata, PropertyList propertylist) throws SapphireException{

        info("----------------- RULES postAdd ON User START ----------------");

        ap = this.getActionProcessor();
        qp = this.getQueryProcessor();

        //Get Primary info
        DataSet dsPrimary = sdidata.getDataset("primary");
        info("DataSet Primary : ");
        dsPrimary.showData();

        ActionBlock ab = new ActionBlock();
        String ActionName = "EditSDI";

		ab.setAction(ActionName, "EditSDI", "1");
        for(int i=0;i<dsPrimary.getRowCount();i++){

        	String sDepartmentid = dsPrimary.getValue(i, "departmentid", "");
            String sSecuritydepartment = dsPrimary.getValue(i, "securitydepartment", "");
            String sSysuserid = connectionInfo.getSysuserId() ;
            
            info("----------------- RULES postAdd ON User START ----------------"+sDepartmentid);
            info("----------------- RULES postAdd ON User START ----------------"+sSecuritydepartment);
            info("----------------- RULES postAdd ON User START ----------------"+sSysuserid);

                ab.setActionProperty(ActionName, "sdcid", "Department");
                ab.setActionProperty(ActionName,"keyid1", sDepartmentid);
                ab.setActionProperty(ActionName, "securitydepartment", sDepartmentid);
                ab.setActionProperty(ActionName, "securityuser", sSysuserid);
                ap.processActionBlock(ab);
            
           
        }

	        info("----------------- RULES postAdd ON User END ----------------");
            
         
    }

	/**
	 * @Description Ecriture d'un message pour le debugage de l'action dans le fichier jaguar.log
	 * @param String msg le message
	 */
	private void info(String msg) {
		logger.info(new StringBuilder("***** CUST_INFO : ").append(msg).toString());
	}

}

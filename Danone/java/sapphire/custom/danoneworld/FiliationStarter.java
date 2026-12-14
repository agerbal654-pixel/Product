package sapphire.custom.danoneworld;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;

import sapphire.action.BaseAction;
import sapphire.accessor.ActionException;
import sapphire.accessor.ActionProcessor;
import sapphire.accessor.QueryProcessor;
import sapphire.util.ActionBlock;
import sapphire.util.DataSet;

/**
 * 
 * @author Aurélien Barjou
 * Cette classe est lancée en post-save après la sauvegarde d'un starter. Pour chaque starter 
 * ajouté comme backup (enregistrement dans la table filiation) pour le starter principal,
 * elle cherche tous ses éléments fils (backups) et les enregistrent comme backups du starter
 * principal. elle met également à jour les parents du starter.
 */
public class FiliationStarter extends BaseAction {
	HashSet allBackups=new HashSet();
	public int processAction(String actionid, String actionversionid, HashMap properties) {
		QueryProcessor qp=getQueryProcessor();
		ActionProcessor ap=getActionProcessor();
		String starterid=(String)properties.get("starterid");
		
		DataSet backups=qp.getSqlDataSet(
				"select childstarterid " + 
				"from u_filiation " + 
				"where filiationtype='Starter' " +
				"and parentstarterid='"+starterid+"'");
		
		DataSet parents=qp.getSqlDataSet(
				"select parentstarterid " +
				"from u_filiation " +
				"where childstarterid='"+starterid+"'");
		
		//pour chaque backup du starter, on cherche tous ses backups.
		for(int i=0; i<backups.getRowCount();i++){
			String backup = backups.getString(i,"childstarterid");
			getAllBackups(backup);
		}
		
		//on enregistre tous les liens entre le starter et les backups.
		Iterator iterator=allBackups.iterator();
		while(iterator.hasNext()){
			String backup=(String) iterator.next();
			try{
				ActionBlock ab=new ActionBlock();
				ab.setAction("ajoutBackup","AddSDI","1");
				ab.setActionProperty("ajoutBackup","sdcid","Filiation");
				ab.setActionProperty("ajoutBackup","filiationtype","Starter");
				ab.setActionProperty("ajoutBackup","parentstarterid",starterid);
				ab.setActionProperty("ajoutBackup","childstarterid",backup);
				ap.processActionBlock(ab);
			}
			catch(ActionException e){
				properties.put("message","Erreur pendant l'ajout des backups");
				return FAILURE;
			}
		}
		
		//on met à jour tous les parents du starter qui héritent également des nouveaux backups
		
		for(int i=0; i<parents.getRowCount();i++){
			String parent = parents.getString(i,"parentstarterid");
			for(int j=0; j<backups.getRowCount();j++){
				String backup = backups.getString(i,"childstarterid");
				try{
					ActionBlock ab=new ActionBlock();
					ab.setAction("ajoutBackup"+i,"AddSDI","1");
					ab.setActionProperty("ajoutBackup"+i,"sdcid","Filiation");
					ab.setActionProperty("ajoutBackup"+i,"filiationtype","Starter");
					ab.setActionProperty("ajoutBackup"+i,"parentstarterid",parent);
					ab.setActionProperty("ajoutBackup"+i,"childstarterid",backup);
					ap.processActionBlock(ab);
				}
				catch(ActionException e){
					properties.put("message","Erreur pendant l'ajout des backups");
					return FAILURE;
				}
			}
			Iterator iterator2=allBackups.iterator();
			while(iterator2.hasNext()){
				String backup=(String) iterator2.next();
				try{
					ActionBlock ab=new ActionBlock();
					ab.setAction("ajoutBackup"+i,"AddSDI","1");
					ab.setActionProperty("ajoutBackup"+i,"sdcid","Filiation");
					ab.setActionProperty("ajoutBackup"+i,"filiationtype","Starter");
					ab.setActionProperty("ajoutBackup"+i,"parentstarterid",parent);
					ab.setActionProperty("ajoutBackup"+i,"childstarterid",backup);
					ap.processActionBlock(ab);
				}
				catch(ActionException e){
					properties.put("message","Erreur pendant l'ajout des backups");
					return FAILURE;
				}
			}
			
		}
		
		return SUCCESS;
	}
	
	/**
	 * méthode récursive pour récupérer tous les backups de backups
	 * @param starterid le starter dont on veut récupérer les backups.
	 */
	private void getAllBackups(String starterid) {
		QueryProcessor qp=getQueryProcessor();
		DataSet backups=qp.getSqlDataSet(
				"select childstarterid " + 
				"from u_filiation " + 
				"where filiationtype='Starter' " +
				"and parentstarterid='"+starterid+"'");
		
		for(int i=0; i<backups.getRowCount();i++){
			String backup = backups.getString(i,"childstarterid");
			//si on n'évite pas les retours, le programme risque d'être infini.
			if(allBackups.contains(backup)){
				break;
			}
			allBackups.add(backup);
			logTrace("ajout de "+backup+" allBackups contient "+allBackups.toString());
			getAllBackups(backup);
		}
	}
}
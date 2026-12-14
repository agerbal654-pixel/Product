package sapphire.custom.danoneworld;



/**
 *
 * <p>Title:SQL</p>
 * <p>Description: Execution d'une requète</p>
 * <p>Copyright: Copyright (c) 2004</p>
 * <p>Company: Spectralims</p>
 * @author David Gonçalves
 * @version 1.0
 */

public class SQLRequest extends sapphire.action.BaseAction {

  boolean debug = true;

  public SQLRequest() {
  }
  /**
   * fonction qui est executé par sapphire
   * @param actionid Nom de l'action (dans sapphire)
   * @param actionversionid Version de l'action (dans sapphire)
   * @param properties table de hachage où sont stockés les paramètres d'entrée et les paramètres de sortie
   * @return renvoie SUCCESS (succès) ou FAILURE (une erreur s'est produit)
   */
  public int processAction( String actionid, String actionversionid, java.util.HashMap properties ) {

    int rc = SUCCESS;
    try {
      //org.omg.CORBA.StringHolder rsetidholder = new org.omg.CORBA.StringHolder();
      StringBuffer SQL= new StringBuffer((String)properties.get("sql"));
      debug = properties.get("debug") == null ? false : ((String)properties.get( "debug")).equalsIgnoreCase( "Y");
      int isql=1;
      // assemble tous les  morceaux de la requête
      while (properties.get(new StringBuilder("sql").append(isql).toString()) != null){
        SQL.append(" ").append((String)properties.get(new StringBuilder("sql").append(isql).toString())).append("\n");
        isql++;
      }
      printDebugMessage(new StringBuilder("SQL = ").append(SQL.toString()).toString());
      StringBuilder Resultat = new StringBuilder();
      // execution  de la requête
      database.createResultSet(SQL.toString());
      // recherche le nom de la première colonne
      String ColonneName = database.getColumnName(1);
      printDebugMessage(new StringBuilder("ColonneName = ").append(ColonneName).toString());
      int count=0;
      // lecture du resultat de la requête
      while (database.getNext()){
        if (database.getString(ColonneName)!=null){
          if (count == 0) {
            Resultat.append(database.getString(ColonneName));
            count++;
          } else {
            Resultat.append(";").append(database.getString(ColonneName));
            count++;
          }
        }
      }
      // les paramètres de sortie
      //result contient le resultat
      properties.put("result", Resultat.toString());
      printDebugMessage(new StringBuilder("Result = ").append(Resultat.toString()).toString());
      // count :le nombre de resultat obtenu
      properties.put("count",Integer.toString(count));
      printDebugMessage(new StringBuilder("Count = ").append(count).toString());
    }
    catch ( sapphire.SapphireException e ) {
      rc = setError( new StringBuilder("SQLRequest Action Exception in createResultSet: ").append(e.getMessage()).toString());

    }
    return rc ;
  }


  public void printDebugMessage(String thisMessage) {
	  logger.info(new StringBuilder(": SQLRequest Action Debug: ").append(thisMessage).toString());
  }
}
/**
 * @description : Action to TODO
 * 
 * @author jdelage
 * @creation
 * @version
 */
package sapphire.custom.danoneworld.util;

import com.labvantage.sapphire.util.UnitsUtil;
import sapphire.SapphireException;
import sapphire.accessor.QueryProcessor;

/**
 * @author jdelage
 * based on script LV OOB com.labvantage.sapphire.util.UnitsUtil
 */
public class UnitUtil {
	
	 /**
	 * @param qp : QueryProcessort
	 * @param containerSize : Container Size
	 * @param containerUnits : Container Unit
	 * @param quantity : Quantity used
	 * @param quantityUnits : Unit used
	 * @return How many container need (without rounding)
	 * @throws SapphireException
	 */
	public static double covertToContainersFromUnitsWithoutRound(QueryProcessor qp,String containerSize, String containerUnits, String quantity, String quantityUnits)
		        throws SapphireException
		    {
		        if(!quantityUnits.equalsIgnoreCase(containerUnits))
		        {
		            quantity = UnitsUtil.getConvertedValue(qp, quantityUnits, containerUnits, quantity);
		            if(quantity == null)
		            {
		                throw new SapphireException((new StringBuilder()).append("No unit conversion found between ").append(quantityUnits).append(" and ").append(containerUnits).toString());
		            }
		        }
		        double updateQty = Double.parseDouble(quantity);
		        double containerCapacity = Double.parseDouble(containerSize);
		        double ret = updateQty / containerCapacity;
		        if(ret < 0.0D)
		        { 
		            return -ret;
		        } else
		        {
		            return ret;
		        }
		    }

}

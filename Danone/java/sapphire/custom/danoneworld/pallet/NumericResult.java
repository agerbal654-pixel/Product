package sapphire.custom.danoneworld.pallet;

import java.math.BigDecimal;

import com.labvantage.sapphire.services.ConnectionInfo;

import sapphire.util.M18NUtil;

public class NumericResult extends Result {
	
	private ConnectionInfo conn;
	private String enteredValue;
	
	public NumericResult(ConnectionInfo conn){
		this.conn = conn;
	}

	@Override
	public String getValue() {
		return enteredValue;
	}

	public void setEnteredValue(BigDecimal bg) {
		enteredValue = new M18NUtil(this.conn).format(bg);
	}

	@Override
	public String toString() {
		
		return new StringBuilder(200).append("paramid= ").append(this.paramid).append("\tvalue= ").append(enteredValue).toString();
	}
}

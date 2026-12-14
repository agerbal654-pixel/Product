package sapphire.custom.danoneworld.pallet;


public class StringResult extends Result {

	private String enteredValue;
	
	public void setValue(String str) {
		this.enteredValue = str;
	}

	@Override
	public String getValue() {
		return this.enteredValue;
	}

}

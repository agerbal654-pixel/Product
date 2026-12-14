package sapphire.custom.danoneworld.util;

import sapphire.util.Logger;

public class CustomLogUtil {

	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	static public void info(String className, Object o) {

		String msg = "";
		if (o == null)
			msg = "NULL OBJECT";
		else
			msg = new StringBuilder(o.toString()).toString();

		Logger.logInfo(className, msg);
	}

	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	static public void debug(String sClassName, Object ... objects) {

		String msg = "";
		if (objects == null)
			msg = "NULL OBJECT";
		else
			msg = StringUtil.concat(objects);

		Logger.logDebug(sClassName, msg);
	}

	/**
	 * Write messages into sapphire.log
	 * @param Message to write
	 */
	static public void info(String className, Object ... objects) {
		info(className, StringUtil.concat(objects));
	}

}



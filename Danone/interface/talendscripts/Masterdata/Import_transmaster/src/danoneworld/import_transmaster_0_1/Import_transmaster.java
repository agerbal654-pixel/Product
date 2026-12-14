// ============================================================================
//
// Copyright (c) 2005-2009, Talend Inc.
//
// Ce code source a été généré automatiquement par Talend Open Studio
// / JobDesigner (CodeGenerator version 3.1.3.r26090).
// Vous pouvez trouver plus d'information sur les produits Talend sur www.talend.com.
// Vous pouvez distribuer ce code sous les termes de la licence GNU LGPL
// (http://www.gnu.org/licenses/lgpl.html).
//
// ============================================================================ 
package danoneworld.import_transmaster_0_1;

import routines.Danoneworld;
import routines.sapphireApi;
import routines.DataOperation;
import routines.Mathematical;
import routines.Numeric;
import routines.Relational;
import routines.StringHandling;
import routines.TalendDataGenerator;
import routines.TalendDate;
import routines.TalendString;
import routines.system.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.math.BigDecimal;
import java.io.ByteArrayOutputStream;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.util.Comparator;

/**
 * Job: Import_transmaster Purpose: <br>
 * Description: <br>
 * 
 * @author qzhou@splims.com
 * @version 3.1.3.r26090
 * @status
 */
public class Import_transmaster {

	public final Object obj = new Object();
	// create and load default properties
	private java.util.Properties defaultProps = new java.util.Properties();

	// create application properties with default
	private class ContextProperties extends java.util.Properties {

		public ContextProperties(java.util.Properties properties) {
			super(properties);
		}

		public ContextProperties() {
			super();
		}

		public void synchronizeContext() {

			if (BD != null) {

				this.setProperty("BD", BD.toString());

			}

			if (Hote != null) {

				this.setProperty("Hote", Hote.toString());

			}

			if (Motdepasse != null) {

				this.setProperty("Motdepasse", Motdepasse.toString());

			}

			if (Port != null) {

				this.setProperty("Port", Port.toString());

			}

			if (SchemaOracle != null) {

				this.setProperty("SchemaOracle", SchemaOracle.toString());

			}

			if (Utilisateur != null) {

				this.setProperty("Utilisateur", Utilisateur.toString());

			}

			if (IMPORTID != null) {

				this.setProperty("IMPORTID", IMPORTID.toString());

			}

			if (Localcontext != null) {

				this.setProperty("Localcontext", Localcontext.toString());

			}

			if (tablefileinput != null) {

				this.setProperty("tablefileinput", tablefileinput.toString());

			}

			if (tablefileinserted != null) {

				this.setProperty("tablefileinserted", tablefileinserted
						.toString());

			}

		}

		public String BD;
		public String Hote;
		public String Motdepasse;
		public String Port;
		public String SchemaOracle;
		public String Utilisateur;
		public String IMPORTID;
		public String Localcontext;
		public String tablefileinput;
		public String tablefileinserted;
	}

	private ContextProperties context = new ContextProperties();
	private final String jobName = "Import_transmaster";
	private final String projectName = "DANONEWORLD";
	public Integer errorCode = null;
	private String currentComponent = "";
	private final java.util.Map<String, Long> start_Hash = new java.util.HashMap<String, Long>();
	private final java.util.Map<String, Long> end_Hash = new java.util.HashMap<String, Long>();
	private final java.util.Map<String, Boolean> ok_Hash = new java.util.HashMap<String, Boolean>();
	private final java.util.Map<String, Object> globalMap = new java.util.HashMap<String, Object>();
	public final java.util.List<String[]> globalBuffer = new java.util.ArrayList<String[]>();

	private final java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
	private final java.io.PrintStream errorMessagePS = new java.io.PrintStream(
			new java.io.BufferedOutputStream(baos));

	public String getExceptionStackTrace() {
		errorMessagePS.flush();
		return baos.toString();
	}

	private class TalendException extends Exception {
		private java.util.Map<String, Object> globalMap = null;
		private Exception e = null;
		private String currentComponent = null;

		private TalendException(Exception e, String errorComponent,
				final java.util.Map<String, Object> globalMap) {
			this.currentComponent = errorComponent;
			this.globalMap = globalMap;
			this.e = e;
		}

		@Override
		public void printStackTrace() {
			if (!(e instanceof TalendException || e instanceof TDieException)) {
				globalMap.put(currentComponent + "_ERROR_MESSAGE", e
						.getMessage());
				System.err
						.println("Exception in component " + currentComponent);
			}
			if (!(e instanceof TDieException)) {
				if (e instanceof TalendException) {
					e.printStackTrace();
				} else {
					e.printStackTrace();
					e.printStackTrace(errorMessagePS);
				}
			}
			if (!(e instanceof TalendException)) {
				try {
					for (java.lang.reflect.Method m : this.getClass()
							.getEnclosingClass().getMethods()) {
						if (m.getName().compareTo(currentComponent + "_error") == 0) {
							m.invoke(Import_transmaster.this, new Object[] { e,
									globalMap });
							break;
						}
					}

					if (!(e instanceof TDieException)) {
					}
				} catch (java.lang.SecurityException e) {
					this.e.printStackTrace();
				} catch (java.lang.IllegalArgumentException e) {
					this.e.printStackTrace();
				} catch (java.lang.IllegalAccessException e) {
					this.e.printStackTrace();
				} catch (java.lang.reflect.InvocationTargetException e) {
					this.e.printStackTrace();
				}
			}
		}
	}

	public void tFileInputDelimited_1_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tFileInputDelimited_1", System.currentTimeMillis());
		tFileInputDelimited_1_onSubJobError(exception, globalMap);
	}

	public void tLogRow_1_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tLogRow_1", System.currentTimeMillis());
		tFileInputDelimited_1_onSubJobError(exception, globalMap);
	}

	public void tContextLoad_1_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tContextLoad_1", System.currentTimeMillis());
		tFileInputDelimited_1_onSubJobError(exception, globalMap);
	}

	public void tFileInputDelimited_4_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tFileInputDelimited_4", System.currentTimeMillis());
		tFileInputDelimited_4_onSubJobError(exception, globalMap);
	}

	public void tMap_1_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tMap_1", System.currentTimeMillis());
		tFileInputDelimited_4_onSubJobError(exception, globalMap);
	}

	public void tLogRow_2_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tLogRow_2", System.currentTimeMillis());
		tFileInputDelimited_4_onSubJobError(exception, globalMap);
	}

	public void tOracleOutput_1_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tOracleOutput_1", System.currentTimeMillis());
		tFileInputDelimited_4_onSubJobError(exception, globalMap);
	}

	public void tLogRow_3_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tLogRow_3", System.currentTimeMillis());
		tFileInputDelimited_4_onSubJobError(exception, globalMap);
	}

	public void tOracleInput_4_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tOracleInput_4", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tMap_2_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tMap_2", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tOracleOutput_2_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tOracleOutput_2", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tFileInputDelimited_3_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tFileInputDelimited_3", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tAdvancedHash_row5_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tAdvancedHash_row5", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tFileInputDelimited_1_onSubJobError(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
	}

	public void tFileInputDelimited_4_onSubJobError(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
	}

	public void tOracleInput_4_onSubJobError(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
	}

	static class row15Struct implements
			routines.system.IPersistableRow<row15Struct> {
		final static byte[] commonByteArrayLock = new byte[0];
		static byte[] commonByteArray = new byte[0];

		String key;
		String value;

		public void readData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

					length = dis.readInt();
					if (length == -1) {
						this.key = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.key = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.value = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.value = new String(commonByteArray, 0, length);
					}

				} catch (IOException e) {
					throw new RuntimeException(e);

				}

			}

		}

		public void writeData(ObjectOutputStream dos) {
			try {

				// String

				if (this.key == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.key.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.value == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.value.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		public String toString() {

			StringBuilder sb = new StringBuilder();
			sb.append(super.toString());
			sb.append("[");

			sb.append("key");
			sb.append("=");
			sb.append(String.valueOf(this.key));

			sb.append(", ");

			sb.append("value");
			sb.append("=");
			sb.append(String.valueOf(this.value));

			sb.append("]");

			return sb.toString();
		}

		/**
		 * Compare keys
		 */
		public int compareTo(row15Struct other) {

			int returnValue = -1;

			return returnValue;
		}

		private int checkNullsAndCompare(Object object1, Object object2) {
			int returnValue = 0;
			if (object1 instanceof Comparable && object2 instanceof Comparable) {
				returnValue = ((Comparable) object1).compareTo(object2);
			} else if (object1 != null && object2 != null) {
				returnValue = compareStrings(object1.toString(), object2
						.toString());
			} else if (object1 == null && object2 != null) {
				returnValue = 1;
			} else if (object1 != null && object2 == null) {
				returnValue = -1;
			} else {
				returnValue = 0;
			}

			return returnValue;
		}

		private int compareStrings(String string1, String string2) {
			return string1.compareTo(string2);
		}

	}

	static class row11Struct implements
			routines.system.IPersistableRow<row11Struct> {
		final static byte[] commonByteArrayLock = new byte[0];
		static byte[] commonByteArray = new byte[0];

		String key;
		String value;

		public void readData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

					length = dis.readInt();
					if (length == -1) {
						this.key = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.key = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.value = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.value = new String(commonByteArray, 0, length);
					}

				} catch (IOException e) {
					throw new RuntimeException(e);

				}

			}

		}

		public void writeData(ObjectOutputStream dos) {
			try {

				// String

				if (this.key == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.key.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.value == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.value.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		public String toString() {

			StringBuilder sb = new StringBuilder();
			sb.append(super.toString());
			sb.append("[");

			sb.append("key");
			sb.append("=");
			sb.append(String.valueOf(this.key));

			sb.append(", ");

			sb.append("value");
			sb.append("=");
			sb.append(String.valueOf(this.value));

			sb.append("]");

			return sb.toString();
		}

		/**
		 * Compare keys
		 */
		public int compareTo(row11Struct other) {

			int returnValue = -1;

			return returnValue;
		}

		private int checkNullsAndCompare(Object object1, Object object2) {
			int returnValue = 0;
			if (object1 instanceof Comparable && object2 instanceof Comparable) {
				returnValue = ((Comparable) object1).compareTo(object2);
			} else if (object1 != null && object2 != null) {
				returnValue = compareStrings(object1.toString(), object2
						.toString());
			} else if (object1 == null && object2 != null) {
				returnValue = 1;
			} else if (object1 != null && object2 == null) {
				returnValue = -1;
			} else {
				returnValue = 0;
			}

			return returnValue;
		}

		private int compareStrings(String string1, String string2) {
			return string1.compareTo(string2);
		}

	}

	public void tFileInputDelimited_1Process(
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		globalMap.put("tFileInputDelimited_1_SUBPROCESS_STATE", 0);

		String currentComponent = "";

		try {

			row11Struct row11 = new row11Struct();
			row11Struct row15 = row11;

			/**
			 * [tContextLoad_1 begin ] start
			 */

			ok_Hash.put("tContextLoad_1", false);
			start_Hash.put("tContextLoad_1", System.currentTimeMillis());
			currentComponent = "tContextLoad_1";

			int tos_count_tContextLoad_1 = 0;
			java.util.List<String> assignList_tContextLoad_1 = new java.util.ArrayList<String>();
			java.util.List<String> newPropertyList_tContextLoad_1 = new java.util.ArrayList<String>();
			java.util.List<String> noAssignList_tContextLoad_1 = new java.util.ArrayList<String>();
			int nb_line_tContextLoad_1 = 0;
			int nb_line_context_tContextLoad_1 = 0;

			/**
			 * [tContextLoad_1 begin ] stop
			 */

			/**
			 * [tLogRow_1 begin ] start
			 */

			ok_Hash.put("tLogRow_1", false);
			start_Hash.put("tLogRow_1", System.currentTimeMillis());
			currentComponent = "tLogRow_1";

			int tos_count_tLogRow_1 = 0;

			/**
			 * [tLogRow_1 begin ] stop
			 */

			/**
			 * [tFileInputDelimited_1 begin ] start
			 */

			ok_Hash.put("tFileInputDelimited_1", false);
			start_Hash.put("tFileInputDelimited_1", System.currentTimeMillis());
			currentComponent = "tFileInputDelimited_1";

			int tos_count_tFileInputDelimited_1 = 0;

			org.talend.fileprocess.FileInputDelimited fid_tFileInputDelimited_1 = new org.talend.fileprocess.FileInputDelimited(
					context.Localcontext, "ISO-8859-15", ";", "\n", false, 1,
					0, -1, -1, false);
			while (fid_tFileInputDelimited_1.nextRecord()) {
				row11 = null;
				boolean whetherReject_tFileInputDelimited_1 = false;
				row11 = new row11Struct();
				try {

					row11.key = fid_tFileInputDelimited_1.get(0);
					row11.value = fid_tFileInputDelimited_1.get(1);

				} catch (Exception e) {
					whetherReject_tFileInputDelimited_1 = true;
					System.err.println(e.getMessage());
					row11 = null;
				}

				/**
				 * [tFileInputDelimited_1 begin ] stop
				 */
				/**
				 * [tFileInputDelimited_1 main ] start
				 */

				currentComponent = "tFileInputDelimited_1";

				tos_count_tFileInputDelimited_1++;

				/**
				 * [tFileInputDelimited_1 main ] stop
				 */
				// Start of branch "row11"
				if (row11 != null) {

					/**
					 * [tLogRow_1 main ] start
					 */

					currentComponent = "tLogRow_1";

					row15.key = row11.key;
					row15.value = row11.value;

					tos_count_tLogRow_1++;

					/**
					 * [tLogRow_1 main ] stop
					 */

					/**
					 * [tContextLoad_1 main ] start
					 */

					currentComponent = "tContextLoad_1";

					// ////////////////////////
					String key_tContextLoad_1 = null;
					if (row15.key != null) {
						key_tContextLoad_1 = row15.key;
					}
					String value_tContextLoad_1 = null;
					if (row15.value != null) {
						value_tContextLoad_1 = row15.value;
					}

					if (context.getProperty(key_tContextLoad_1) != null) {
						context.setProperty(key_tContextLoad_1,
								value_tContextLoad_1);
						if (key_tContextLoad_1 != null
								&& "BD".equals(key_tContextLoad_1)) {
							context.BD = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "Hote".equals(key_tContextLoad_1)) {
							context.Hote = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "Motdepasse".equals(key_tContextLoad_1)) {
							context.Motdepasse = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "Port".equals(key_tContextLoad_1)) {
							context.Port = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "SchemaOracle".equals(key_tContextLoad_1)) {
							context.SchemaOracle = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "Utilisateur".equals(key_tContextLoad_1)) {
							context.Utilisateur = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "IMPORTID".equals(key_tContextLoad_1)) {
							context.IMPORTID = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "Localcontext".equals(key_tContextLoad_1)) {
							context.Localcontext = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "tablefileinput".equals(key_tContextLoad_1)) {
							context.tablefileinput = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "tablefileinserted"
										.equals(key_tContextLoad_1)) {
							context.tablefileinserted = value_tContextLoad_1;
						}
						assignList_tContextLoad_1.add(key_tContextLoad_1);
					} else {
						context.setProperty(key_tContextLoad_1,
								value_tContextLoad_1);
						if (key_tContextLoad_1 != null
								&& "BD".equals(key_tContextLoad_1)) {
							context.BD = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "Hote".equals(key_tContextLoad_1)) {
							context.Hote = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "Motdepasse".equals(key_tContextLoad_1)) {
							context.Motdepasse = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "Port".equals(key_tContextLoad_1)) {
							context.Port = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "SchemaOracle".equals(key_tContextLoad_1)) {
							context.SchemaOracle = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "Utilisateur".equals(key_tContextLoad_1)) {
							context.Utilisateur = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "IMPORTID".equals(key_tContextLoad_1)) {
							context.IMPORTID = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "Localcontext".equals(key_tContextLoad_1)) {
							context.Localcontext = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "tablefileinput".equals(key_tContextLoad_1)) {
							context.tablefileinput = value_tContextLoad_1;
						}
						if (key_tContextLoad_1 != null
								&& "tablefileinserted"
										.equals(key_tContextLoad_1)) {
							context.tablefileinserted = value_tContextLoad_1;
						}
						newPropertyList_tContextLoad_1.add(key_tContextLoad_1);
					}
					nb_line_tContextLoad_1++;

					tos_count_tContextLoad_1++;

					/**
					 * [tContextLoad_1 main ] stop
					 */

				} // End of branch "row11"

				/**
				 * [tFileInputDelimited_1 end ] start
				 */

				currentComponent = "tFileInputDelimited_1";

			}
			fid_tFileInputDelimited_1.close();
			globalMap.put("tFileInputDelimited_1_NB_LINE",
					fid_tFileInputDelimited_1.getRowNumber());

			ok_Hash.put("tFileInputDelimited_1", true);
			end_Hash.put("tFileInputDelimited_1", System.currentTimeMillis());

			/**
			 * [tFileInputDelimited_1 end ] stop
			 */

			/**
			 * [tLogRow_1 end ] start
			 */

			currentComponent = "tLogRow_1";

			ok_Hash.put("tLogRow_1", true);
			end_Hash.put("tLogRow_1", System.currentTimeMillis());

			/**
			 * [tLogRow_1 end ] stop
			 */

			/**
			 * [tContextLoad_1 end ] start
			 */

			currentComponent = "tContextLoad_1";

			java.util.Enumeration<?> enu_tContextLoad_1 = context
					.propertyNames();
			while (enu_tContextLoad_1.hasMoreElements()) {
				String key_tContextLoad_1 = (String) enu_tContextLoad_1
						.nextElement();
				if (!assignList_tContextLoad_1.contains(key_tContextLoad_1)
						&& !newPropertyList_tContextLoad_1
								.contains(key_tContextLoad_1)) {
					noAssignList_tContextLoad_1.add(key_tContextLoad_1);
				}
			}
			globalMap.put("tContextLoad_1_NB_LINE", nb_line_tContextLoad_1);

			ok_Hash.put("tContextLoad_1", true);
			end_Hash.put("tContextLoad_1", System.currentTimeMillis());

			tFileInputDelimited_4Process(globalMap);

			/**
			 * [tContextLoad_1 end ] stop
			 */

		} catch (Exception e) {

			throw new TalendException(e, currentComponent, globalMap);

		}

		globalMap.put("tFileInputDelimited_1_SUBPROCESS_STATE", 1);
	}

	static class row3Struct implements
			routines.system.IPersistableRow<row3Struct> {
		final static byte[] commonByteArrayLock = new byte[0];
		static byte[] commonByteArray = new byte[0];

		String TEXTID;
		String TEXTTYPE;
		String SYSTEMFLAG;
		String LOADPRIORITY;
		String CREATEBY;
		String CREATETOOL;
		String MODBY;
		String MODTOOL;

		public void readData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

					length = dis.readInt();
					if (length == -1) {
						this.TEXTID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTID = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.TEXTTYPE = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTTYPE = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.SYSTEMFLAG = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.SYSTEMFLAG = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.LOADPRIORITY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.LOADPRIORITY = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATEBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATEBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATETOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATETOOL = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODTOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODTOOL = new String(commonByteArray, 0, length);
					}

				} catch (IOException e) {
					throw new RuntimeException(e);

				}

			}

		}

		public void writeData(ObjectOutputStream dos) {
			try {

				// String

				if (this.TEXTID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.TEXTTYPE == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTTYPE.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.SYSTEMFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SYSTEMFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.LOADPRIORITY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.LOADPRIORITY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATEBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATEBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATETOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATETOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODTOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODTOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		public String toString() {

			StringBuilder sb = new StringBuilder();
			sb.append(super.toString());
			sb.append("[");

			sb.append("TEXTID");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTID));

			sb.append(", ");

			sb.append("TEXTTYPE");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTTYPE));

			sb.append(", ");

			sb.append("SYSTEMFLAG");
			sb.append("=");
			sb.append(String.valueOf(this.SYSTEMFLAG));

			sb.append(", ");

			sb.append("LOADPRIORITY");
			sb.append("=");
			sb.append(String.valueOf(this.LOADPRIORITY));

			sb.append(", ");

			sb.append("CREATEBY");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEBY));

			sb.append(", ");

			sb.append("CREATETOOL");
			sb.append("=");
			sb.append(String.valueOf(this.CREATETOOL));

			sb.append(", ");

			sb.append("MODBY");
			sb.append("=");
			sb.append(String.valueOf(this.MODBY));

			sb.append(", ");

			sb.append("MODTOOL");
			sb.append("=");
			sb.append(String.valueOf(this.MODTOOL));

			sb.append("]");

			return sb.toString();
		}

		/**
		 * Compare keys
		 */
		public int compareTo(row3Struct other) {

			int returnValue = -1;

			return returnValue;
		}

		private int checkNullsAndCompare(Object object1, Object object2) {
			int returnValue = 0;
			if (object1 instanceof Comparable && object2 instanceof Comparable) {
				returnValue = ((Comparable) object1).compareTo(object2);
			} else if (object1 != null && object2 != null) {
				returnValue = compareStrings(object1.toString(), object2
						.toString());
			} else if (object1 == null && object2 != null) {
				returnValue = 1;
			} else if (object1 != null && object2 == null) {
				returnValue = -1;
			} else {
				returnValue = 0;
			}

			return returnValue;
		}

		private int compareStrings(String string1, String string2) {
			return string1.compareTo(string2);
		}

	}

	static class row6Struct implements
			routines.system.IPersistableRow<row6Struct> {
		final static byte[] commonByteArrayLock = new byte[0];
		static byte[] commonByteArray = new byte[0];

		String TEXTID;
		String TEXTTYPE;
		String SYSTEMFLAG;
		String LOADPRIORITY;
		String CREATEBY;
		String CREATETOOL;
		String MODBY;
		String MODTOOL;

		public void readData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

					length = dis.readInt();
					if (length == -1) {
						this.TEXTID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTID = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.TEXTTYPE = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTTYPE = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.SYSTEMFLAG = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.SYSTEMFLAG = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.LOADPRIORITY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.LOADPRIORITY = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATEBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATEBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATETOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATETOOL = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODTOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODTOOL = new String(commonByteArray, 0, length);
					}

				} catch (IOException e) {
					throw new RuntimeException(e);

				}

			}

		}

		public void writeData(ObjectOutputStream dos) {
			try {

				// String

				if (this.TEXTID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.TEXTTYPE == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTTYPE.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.SYSTEMFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SYSTEMFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.LOADPRIORITY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.LOADPRIORITY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATEBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATEBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATETOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATETOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODTOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODTOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		public String toString() {

			StringBuilder sb = new StringBuilder();
			sb.append(super.toString());
			sb.append("[");

			sb.append("TEXTID");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTID));

			sb.append(", ");

			sb.append("TEXTTYPE");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTTYPE));

			sb.append(", ");

			sb.append("SYSTEMFLAG");
			sb.append("=");
			sb.append(String.valueOf(this.SYSTEMFLAG));

			sb.append(", ");

			sb.append("LOADPRIORITY");
			sb.append("=");
			sb.append(String.valueOf(this.LOADPRIORITY));

			sb.append(", ");

			sb.append("CREATEBY");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEBY));

			sb.append(", ");

			sb.append("CREATETOOL");
			sb.append("=");
			sb.append(String.valueOf(this.CREATETOOL));

			sb.append(", ");

			sb.append("MODBY");
			sb.append("=");
			sb.append(String.valueOf(this.MODBY));

			sb.append(", ");

			sb.append("MODTOOL");
			sb.append("=");
			sb.append(String.valueOf(this.MODTOOL));

			sb.append("]");

			return sb.toString();
		}

		/**
		 * Compare keys
		 */
		public int compareTo(row6Struct other) {

			int returnValue = -1;

			return returnValue;
		}

		private int checkNullsAndCompare(Object object1, Object object2) {
			int returnValue = 0;
			if (object1 instanceof Comparable && object2 instanceof Comparable) {
				returnValue = ((Comparable) object1).compareTo(object2);
			} else if (object1 != null && object2 != null) {
				returnValue = compareStrings(object1.toString(), object2
						.toString());
			} else if (object1 == null && object2 != null) {
				returnValue = 1;
			} else if (object1 != null && object2 == null) {
				returnValue = -1;
			} else {
				returnValue = 0;
			}

			return returnValue;
		}

		private int compareStrings(String string1, String string2) {
			return string1.compareTo(string2);
		}

	}

	static class out1Struct implements
			routines.system.IPersistableRow<out1Struct> {
		final static byte[] commonByteArrayLock = new byte[0];
		static byte[] commonByteArray = new byte[0];

		String TEXTID;
		String TEXTTYPE;
		String SYSTEMFLAG;
		String LOADPRIORITY;
		String CREATEBY;
		String CREATETOOL;
		String MODBY;
		String MODTOOL;

		public void readData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

					length = dis.readInt();
					if (length == -1) {
						this.TEXTID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTID = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.TEXTTYPE = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTTYPE = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.SYSTEMFLAG = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.SYSTEMFLAG = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.LOADPRIORITY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.LOADPRIORITY = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATEBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATEBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATETOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATETOOL = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODTOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODTOOL = new String(commonByteArray, 0, length);
					}

				} catch (IOException e) {
					throw new RuntimeException(e);

				}

			}

		}

		public void writeData(ObjectOutputStream dos) {
			try {

				// String

				if (this.TEXTID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.TEXTTYPE == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTTYPE.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.SYSTEMFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SYSTEMFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.LOADPRIORITY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.LOADPRIORITY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATEBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATEBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATETOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATETOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODTOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODTOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		public String toString() {

			StringBuilder sb = new StringBuilder();
			sb.append(super.toString());
			sb.append("[");

			sb.append("TEXTID");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTID));

			sb.append(", ");

			sb.append("TEXTTYPE");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTTYPE));

			sb.append(", ");

			sb.append("SYSTEMFLAG");
			sb.append("=");
			sb.append(String.valueOf(this.SYSTEMFLAG));

			sb.append(", ");

			sb.append("LOADPRIORITY");
			sb.append("=");
			sb.append(String.valueOf(this.LOADPRIORITY));

			sb.append(", ");

			sb.append("CREATEBY");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEBY));

			sb.append(", ");

			sb.append("CREATETOOL");
			sb.append("=");
			sb.append(String.valueOf(this.CREATETOOL));

			sb.append(", ");

			sb.append("MODBY");
			sb.append("=");
			sb.append(String.valueOf(this.MODBY));

			sb.append(", ");

			sb.append("MODTOOL");
			sb.append("=");
			sb.append(String.valueOf(this.MODTOOL));

			sb.append("]");

			return sb.toString();
		}

		/**
		 * Compare keys
		 */
		public int compareTo(out1Struct other) {

			int returnValue = -1;

			return returnValue;
		}

		private int checkNullsAndCompare(Object object1, Object object2) {
			int returnValue = 0;
			if (object1 instanceof Comparable && object2 instanceof Comparable) {
				returnValue = ((Comparable) object1).compareTo(object2);
			} else if (object1 != null && object2 != null) {
				returnValue = compareStrings(object1.toString(), object2
						.toString());
			} else if (object1 == null && object2 != null) {
				returnValue = 1;
			} else if (object1 != null && object2 == null) {
				returnValue = -1;
			} else {
				returnValue = 0;
			}

			return returnValue;
		}

		private int compareStrings(String string1, String string2) {
			return string1.compareTo(string2);
		}

	}

	static class row2Struct implements
			routines.system.IPersistableRow<row2Struct> {
		final static byte[] commonByteArrayLock = new byte[0];
		static byte[] commonByteArray = new byte[0];

		String TEXTID;
		String TEXTTYPE;
		String SYSTEMFLAG;
		String LOADPRIORITY;
		String CREATEDT;
		String CREATEBY;
		String CREATETOOL;
		String MODDT;
		String MODBY;
		String MODTOOL;

		public void readData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

					length = dis.readInt();
					if (length == -1) {
						this.TEXTID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTID = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.TEXTTYPE = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTTYPE = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.SYSTEMFLAG = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.SYSTEMFLAG = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.LOADPRIORITY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.LOADPRIORITY = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATEDT = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATEDT = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATEBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATEBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATETOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATETOOL = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODDT = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODDT = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODTOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODTOOL = new String(commonByteArray, 0, length);
					}

				} catch (IOException e) {
					throw new RuntimeException(e);

				}

			}

		}

		public void writeData(ObjectOutputStream dos) {
			try {

				// String

				if (this.TEXTID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.TEXTTYPE == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTTYPE.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.SYSTEMFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SYSTEMFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.LOADPRIORITY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.LOADPRIORITY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATEDT == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATEDT.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATEBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATEBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATETOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATETOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODDT == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODDT.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODTOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODTOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		public String toString() {

			StringBuilder sb = new StringBuilder();
			sb.append(super.toString());
			sb.append("[");

			sb.append("TEXTID");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTID));

			sb.append(", ");

			sb.append("TEXTTYPE");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTTYPE));

			sb.append(", ");

			sb.append("SYSTEMFLAG");
			sb.append("=");
			sb.append(String.valueOf(this.SYSTEMFLAG));

			sb.append(", ");

			sb.append("LOADPRIORITY");
			sb.append("=");
			sb.append(String.valueOf(this.LOADPRIORITY));

			sb.append(", ");

			sb.append("CREATEDT");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEDT));

			sb.append(", ");

			sb.append("CREATEBY");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEBY));

			sb.append(", ");

			sb.append("CREATETOOL");
			sb.append("=");
			sb.append(String.valueOf(this.CREATETOOL));

			sb.append(", ");

			sb.append("MODDT");
			sb.append("=");
			sb.append(String.valueOf(this.MODDT));

			sb.append(", ");

			sb.append("MODBY");
			sb.append("=");
			sb.append(String.valueOf(this.MODBY));

			sb.append(", ");

			sb.append("MODTOOL");
			sb.append("=");
			sb.append(String.valueOf(this.MODTOOL));

			sb.append("]");

			return sb.toString();
		}

		/**
		 * Compare keys
		 */
		public int compareTo(row2Struct other) {

			int returnValue = -1;

			return returnValue;
		}

		private int checkNullsAndCompare(Object object1, Object object2) {
			int returnValue = 0;
			if (object1 instanceof Comparable && object2 instanceof Comparable) {
				returnValue = ((Comparable) object1).compareTo(object2);
			} else if (object1 != null && object2 != null) {
				returnValue = compareStrings(object1.toString(), object2
						.toString());
			} else if (object1 == null && object2 != null) {
				returnValue = 1;
			} else if (object1 != null && object2 == null) {
				returnValue = -1;
			} else {
				returnValue = 0;
			}

			return returnValue;
		}

		private int compareStrings(String string1, String string2) {
			return string1.compareTo(string2);
		}

	}

	public void tFileInputDelimited_4Process(
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		globalMap.put("tFileInputDelimited_4_SUBPROCESS_STATE", 0);

		String currentComponent = "";

		try {

			row2Struct row2 = new row2Struct();
			out1Struct out1 = new out1Struct();
			out1Struct row6 = out1;
			row3Struct row3 = new row3Struct();

			/**
			 * [tLogRow_3 begin ] start
			 */

			ok_Hash.put("tLogRow_3", false);
			start_Hash.put("tLogRow_3", System.currentTimeMillis());
			currentComponent = "tLogRow_3";

			int tos_count_tLogRow_3 = 0;

			// /////////////////////

			final String OUTPUT_FIELD_SEPARATOR_tLogRow_3 = "|";
			java.io.PrintStream consoleOut_tLogRow_3 = null;

			int nb_line_tLogRow_3 = 0;

			// /////////////////////

			/**
			 * [tLogRow_3 begin ] stop
			 */

			/**
			 * [tOracleOutput_1 begin ] start
			 */

			ok_Hash.put("tOracleOutput_1", false);
			start_Hash.put("tOracleOutput_1", System.currentTimeMillis());
			currentComponent = "tOracleOutput_1";

			int tos_count_tOracleOutput_1 = 0;

			int nb_line_tOracleOutput_1 = 0;
			int nb_line_update_tOracleOutput_1 = 0;
			int nb_line_inserted_tOracleOutput_1 = 0;
			int nb_line_deleted_tOracleOutput_1 = 0;

			int deletedCount_tOracleOutput_1 = 0;
			int updatedCount_tOracleOutput_1 = 0;
			int insertedCount_tOracleOutput_1 = 0;

			boolean whetherReject_tOracleOutput_1 = false;

			java.sql.Connection conn_tOracleOutput_1 = null;

			// optional schema.table
			String dbschema_tOracleOutput_1 = null;
			String tableName_tOracleOutput_1 = null;
			java.lang.Class.forName("oracle.jdbc.driver.OracleDriver");

			String url_tOracleOutput_1 = null;

			url_tOracleOutput_1 = "jdbc:oracle:thin:@" + context.Hote + ":"
					+ context.Port + ":" + context.BD;

			String dbUser_tOracleOutput_1 = context.Utilisateur;
			String dbPwd_tOracleOutput_1 = context.Motdepasse;
			dbschema_tOracleOutput_1 = context.SchemaOracle;
			conn_tOracleOutput_1 = java.sql.DriverManager.getConnection(
					url_tOracleOutput_1, dbUser_tOracleOutput_1,
					dbPwd_tOracleOutput_1);

			conn_tOracleOutput_1.setAutoCommit(false);
			int commitEvery_tOracleOutput_1 = 10000;
			int commitCounter_tOracleOutput_1 = 0;
			int batchSize_tOracleOutput_1 = 10000;
			int batchSizeCounter_tOracleOutput_1 = 0;

			if (dbschema_tOracleOutput_1 == null
					|| dbschema_tOracleOutput_1.trim().length() == 0) {
				tableName_tOracleOutput_1 = "TRANSMASTER";
			} else {
				tableName_tOracleOutput_1 = dbschema_tOracleOutput_1 + "."
						+ "TRANSMASTER";
			}
			String insert_tOracleOutput_1 = "INSERT INTO "
					+ tableName_tOracleOutput_1
					+ " (TEXTID,TEXTTYPE,SYSTEMFLAG,LOADPRIORITY,CREATEBY,CREATETOOL,MODBY,MODTOOL) VALUES (?,?,?,?,?,?,?,?)";

			java.sql.PreparedStatement pstmt_tOracleOutput_1 = conn_tOracleOutput_1
					.prepareStatement(insert_tOracleOutput_1);

			/**
			 * [tOracleOutput_1 begin ] stop
			 */

			/**
			 * [tLogRow_2 begin ] start
			 */

			ok_Hash.put("tLogRow_2", false);
			start_Hash.put("tLogRow_2", System.currentTimeMillis());
			currentComponent = "tLogRow_2";

			int tos_count_tLogRow_2 = 0;

			/**
			 * [tLogRow_2 begin ] stop
			 */

			/**
			 * [tMap_1 begin ] start
			 */

			ok_Hash.put("tMap_1", false);
			start_Hash.put("tMap_1", System.currentTimeMillis());
			currentComponent = "tMap_1";

			int tos_count_tMap_1 = 0;

			// ###############################
			// # Lookup's keys initialization
			// ###############################

			// ###############################
			// # Vars initialization
			// ###############################

			// ###############################
			// # Outputs initialization
			out1Struct out1_tmp = new out1Struct();
			// ###############################

			/**
			 * [tMap_1 begin ] stop
			 */

			/**
			 * [tFileInputDelimited_4 begin ] start
			 */

			ok_Hash.put("tFileInputDelimited_4", false);
			start_Hash.put("tFileInputDelimited_4", System.currentTimeMillis());
			currentComponent = "tFileInputDelimited_4";

			int tos_count_tFileInputDelimited_4 = 0;

			int nb_line_tFileInputDelimited_4 = 0;
			int footer_tFileInputDelimited_4 = 0;
			int totalLinetFileInputDelimited_4 = 0;
			int limittFileInputDelimited_4 = -1;
			int lastLinetFileInputDelimited_4 = -1;

			char fieldSeparator_tFileInputDelimited_4[] = null;

			// support passing value (property: Field Separator) by 'context.fs'
			// or 'globalMap.get("fs")'.
			if (((String) ";").length() > 0) {
				fieldSeparator_tFileInputDelimited_4 = ((String) ";")
						.toCharArray();
			} else {
				throw new IllegalArgumentException(
						"Field Separator must be assigned a char.");
			}

			char rowSeparator_tFileInputDelimited_4[] = null;

			// support passing value (property: Row Separator) by 'context.rs'
			// or 'globalMap.get("rs")'.
			if (((String) "\n").length() > 0) {
				rowSeparator_tFileInputDelimited_4 = ((String) "\n")
						.toCharArray();
			} else {
				throw new IllegalArgumentException(
						"Row Separator must be assigned a char.");
			}

			com.csvreader.CsvReader csvReadertFileInputDelimited_4 = new com.csvreader.CsvReader(
					new java.io.BufferedReader(new java.io.InputStreamReader(
							new java.io.FileInputStream(/**
							 * Start field
							 * tFileInputDelimited_4:FILENAME
							 */
							context.tablefileinput + "/transmaster.csv"/**
							 * End
							 * field tFileInputDelimited_4:FILENAME
							 */
							), "UTF-16")),
					fieldSeparator_tFileInputDelimited_4[0]);

			if ((rowSeparator_tFileInputDelimited_4[0] != '\n')
					&& (rowSeparator_tFileInputDelimited_4[0] != '\r'))
				csvReadertFileInputDelimited_4
						.setRecordDelimiter(rowSeparator_tFileInputDelimited_4[0]);

			csvReadertFileInputDelimited_4.setSkipEmptyRecords(false);
			csvReadertFileInputDelimited_4.setTextQualifier('"');

			csvReadertFileInputDelimited_4
					.setEscapeMode(com.csvreader.CsvReader.ESCAPE_MODE_DOUBLED);

			String[] rowtFileInputDelimited_4 = null;

			if (footer_tFileInputDelimited_4 > 0) {

				while (csvReadertFileInputDelimited_4.readRecord()) {

					totalLinetFileInputDelimited_4++;

				}
				int lastLineTemptFileInputDelimited_4 = totalLinetFileInputDelimited_4
						- footer_tFileInputDelimited_4 < 0 ? 0
						: totalLinetFileInputDelimited_4
								- footer_tFileInputDelimited_4;
				if (lastLinetFileInputDelimited_4 > 0) {
					lastLinetFileInputDelimited_4 = lastLinetFileInputDelimited_4 < lastLineTemptFileInputDelimited_4 ? lastLinetFileInputDelimited_4
							: lastLineTemptFileInputDelimited_4;
				} else {
					lastLinetFileInputDelimited_4 = lastLineTemptFileInputDelimited_4;
				}

				csvReadertFileInputDelimited_4.close();

				csvReadertFileInputDelimited_4 = new com.csvreader.CsvReader(
						new java.io.BufferedReader(
								new java.io.InputStreamReader(
										new java.io.FileInputStream(/**
										 * Start
										 * field tFileInputDelimited_4:FILENAME
										 */
										context.tablefileinput
												+ "/transmaster.csv"/**
										 * End field
										 * tFileInputDelimited_4:FILENAME
										 */
										), "UTF-16")),
						fieldSeparator_tFileInputDelimited_4[0]);

				if ((rowSeparator_tFileInputDelimited_4[0] != '\n')
						&& (rowSeparator_tFileInputDelimited_4[0] != '\r'))
					csvReadertFileInputDelimited_4
							.setRecordDelimiter(rowSeparator_tFileInputDelimited_4[0]);
				csvReadertFileInputDelimited_4.setSkipEmptyRecords(false);
				csvReadertFileInputDelimited_4.setTextQualifier('"');
				csvReadertFileInputDelimited_4
						.setEscapeMode(com.csvreader.CsvReader.ESCAPE_MODE_DOUBLED);

			}

			int currentLinetFileInputDelimited_4 = 0;
			int outputLinetFileInputDelimited_4 = 0;

			while (limittFileInputDelimited_4 != 0
					&& csvReadertFileInputDelimited_4.readRecord()) {

				rowtFileInputDelimited_4 = csvReadertFileInputDelimited_4
						.getValues();

				currentLinetFileInputDelimited_4++;
				if (currentLinetFileInputDelimited_4 < 1 + 1) {
					continue;
				}

				if (lastLinetFileInputDelimited_4 > -1
						&& currentLinetFileInputDelimited_4 > lastLinetFileInputDelimited_4) {
					break;
				}
				outputLinetFileInputDelimited_4++;
				if (limittFileInputDelimited_4 > 0
						&& outputLinetFileInputDelimited_4 > limittFileInputDelimited_4) {
					break;
				}

				row2 = null;
				boolean whetherReject_tFileInputDelimited_4 = false;
				row2 = new row2Struct();
				try {

					if (rowtFileInputDelimited_4.length == 1
							&& rowtFileInputDelimited_4[0].equals("\015")) {// empty
																			// line
																			// when
																			// row
																			// separator
																			// is
																			// '\n'

						row2.TEXTID = null;

						row2.TEXTTYPE = null;

						row2.SYSTEMFLAG = null;

						row2.LOADPRIORITY = null;

						row2.CREATEDT = null;

						row2.CREATEBY = null;

						row2.CREATETOOL = null;

						row2.MODDT = null;

						row2.MODBY = null;

						row2.MODTOOL = null;

					} else {

						if (0 < rowtFileInputDelimited_4.length) {
							row2.TEXTID = rowtFileInputDelimited_4[0];

						} else {

							row2.TEXTID = null;

						}

						if (1 < rowtFileInputDelimited_4.length) {
							row2.TEXTTYPE = rowtFileInputDelimited_4[1];

						} else {

							row2.TEXTTYPE = null;

						}

						if (2 < rowtFileInputDelimited_4.length) {
							row2.SYSTEMFLAG = rowtFileInputDelimited_4[2];

						} else {

							row2.SYSTEMFLAG = null;

						}

						if (3 < rowtFileInputDelimited_4.length) {
							row2.LOADPRIORITY = rowtFileInputDelimited_4[3];

						} else {

							row2.LOADPRIORITY = null;

						}

						if (4 < rowtFileInputDelimited_4.length) {
							row2.CREATEDT = rowtFileInputDelimited_4[4];

						} else {

							row2.CREATEDT = null;

						}

						if (5 < rowtFileInputDelimited_4.length) {
							row2.CREATEBY = rowtFileInputDelimited_4[5];

						} else {

							row2.CREATEBY = null;

						}

						if (6 < rowtFileInputDelimited_4.length) {
							row2.CREATETOOL = rowtFileInputDelimited_4[6];

						} else {

							row2.CREATETOOL = null;

						}

						if (7 < rowtFileInputDelimited_4.length) {
							row2.MODDT = rowtFileInputDelimited_4[7];

						} else {

							row2.MODDT = null;

						}

						if (8 < rowtFileInputDelimited_4.length) {
							row2.MODBY = rowtFileInputDelimited_4[8];

						} else {

							row2.MODBY = null;

						}

						if (9 < rowtFileInputDelimited_4.length) {
							row2.MODTOOL = rowtFileInputDelimited_4[9];

						} else {

							row2.MODTOOL = null;

						}

					}

				} catch (Exception e) {
					whetherReject_tFileInputDelimited_4 = true;
					System.err.println(e.getMessage());
					row2 = null;
				}

				/**
				 * [tFileInputDelimited_4 begin ] stop
				 */
				/**
				 * [tFileInputDelimited_4 main ] start
				 */

				currentComponent = "tFileInputDelimited_4";

				tos_count_tFileInputDelimited_4++;

				/**
				 * [tFileInputDelimited_4 main ] stop
				 */
				// Start of branch "row2"
				if (row2 != null) {

					/**
					 * [tMap_1 main ] start
					 */

					currentComponent = "tMap_1";

					boolean hasCasePrimitiveKeyWithNull_tMap_1 = false;

					// ###############################
					// # Input tables (lookups)
					boolean rejectedInnerJoin_tMap_1 = false;
					boolean mainRowRejected_tMap_1 = false;

					// ###############################
					{ // start of Var scope

						// ###############################
						// # Vars tables
						// ###############################
						// ###############################
						// # Output tables

						out1 = null;

						// # Output table : 'out1'
						out1_tmp.TEXTID = row2.TEXTID;
						out1_tmp.TEXTTYPE = "W";
						out1_tmp.SYSTEMFLAG = row2.SYSTEMFLAG;
						out1_tmp.LOADPRIORITY = row2.LOADPRIORITY;
						out1_tmp.CREATEBY = row2.CREATEBY;
						out1_tmp.CREATETOOL = row2.CREATETOOL;
						out1_tmp.MODBY = row2.MODBY;
						out1_tmp.MODTOOL = row2.MODTOOL;
						out1 = out1_tmp;
						// ###############################

					} // end of Var scope

					rejectedInnerJoin_tMap_1 = false;

					tos_count_tMap_1++;

					/**
					 * [tMap_1 main ] stop
					 */
					// Start of branch "out1"
					if (out1 != null) {

						/**
						 * [tLogRow_2 main ] start
						 */

						currentComponent = "tLogRow_2";

						row6.TEXTID = out1.TEXTID;
						row6.TEXTTYPE = out1.TEXTTYPE;
						row6.SYSTEMFLAG = out1.SYSTEMFLAG;
						row6.LOADPRIORITY = out1.LOADPRIORITY;
						row6.CREATEBY = out1.CREATEBY;
						row6.CREATETOOL = out1.CREATETOOL;
						row6.MODBY = out1.MODBY;
						row6.MODTOOL = out1.MODTOOL;

						tos_count_tLogRow_2++;

						/**
						 * [tLogRow_2 main ] stop
						 */

						/**
						 * [tOracleOutput_1 main ] start
						 */

						currentComponent = "tOracleOutput_1";

						row3 = null;
						whetherReject_tOracleOutput_1 = false;
						if (row6.TEXTID == null) {
							pstmt_tOracleOutput_1.setNull(1,
									java.sql.Types.VARCHAR);
						} else {
							pstmt_tOracleOutput_1.setString(1, row6.TEXTID);
						}

						if (row6.TEXTTYPE == null) {
							pstmt_tOracleOutput_1.setNull(2,
									java.sql.Types.VARCHAR);
						} else {
							pstmt_tOracleOutput_1.setString(2, row6.TEXTTYPE);
						}

						if (row6.SYSTEMFLAG == null) {
							pstmt_tOracleOutput_1.setNull(3,
									java.sql.Types.VARCHAR);
						} else {
							pstmt_tOracleOutput_1.setString(3, row6.SYSTEMFLAG);
						}

						if (row6.LOADPRIORITY == null) {
							pstmt_tOracleOutput_1.setNull(4,
									java.sql.Types.VARCHAR);
						} else {
							pstmt_tOracleOutput_1.setString(4,
									row6.LOADPRIORITY);
						}

						if (row6.CREATEBY == null) {
							pstmt_tOracleOutput_1.setNull(5,
									java.sql.Types.VARCHAR);
						} else {
							pstmt_tOracleOutput_1.setString(5, row6.CREATEBY);
						}

						if (row6.CREATETOOL == null) {
							pstmt_tOracleOutput_1.setNull(6,
									java.sql.Types.VARCHAR);
						} else {
							pstmt_tOracleOutput_1.setString(6, row6.CREATETOOL);
						}

						if (row6.MODBY == null) {
							pstmt_tOracleOutput_1.setNull(7,
									java.sql.Types.VARCHAR);
						} else {
							pstmt_tOracleOutput_1.setString(7, row6.MODBY);
						}

						if (row6.MODTOOL == null) {
							pstmt_tOracleOutput_1.setNull(8,
									java.sql.Types.VARCHAR);
						} else {
							pstmt_tOracleOutput_1.setString(8, row6.MODTOOL);
						}

						pstmt_tOracleOutput_1.addBatch();
						nb_line_tOracleOutput_1++;

						batchSizeCounter_tOracleOutput_1++;

						if (!whetherReject_tOracleOutput_1) {
							row3 = new row3Struct();
							row3.TEXTID = row6.TEXTID;
							row3.TEXTTYPE = row6.TEXTTYPE;
							row3.SYSTEMFLAG = row6.SYSTEMFLAG;
							row3.LOADPRIORITY = row6.LOADPRIORITY;
							row3.CREATEBY = row6.CREATEBY;
							row3.CREATETOOL = row6.CREATETOOL;
							row3.MODBY = row6.MODBY;
							row3.MODTOOL = row6.MODTOOL;
						}
						if (batchSize_tOracleOutput_1 <= batchSizeCounter_tOracleOutput_1) {
							try {
								pstmt_tOracleOutput_1.executeBatch();

								insertedCount_tOracleOutput_1 += pstmt_tOracleOutput_1
										.getUpdateCount();

								batchSizeCounter_tOracleOutput_1 = 0;
							} catch (java.sql.BatchUpdateException e) {

								throw (e);

							}

						}

						commitCounter_tOracleOutput_1++;
						if (commitEvery_tOracleOutput_1 <= commitCounter_tOracleOutput_1) {

							try {
								pstmt_tOracleOutput_1.executeBatch();

								insertedCount_tOracleOutput_1 += pstmt_tOracleOutput_1
										.getUpdateCount();

							} catch (java.sql.BatchUpdateException e) {

								throw (e);

							}
							conn_tOracleOutput_1.commit();
							commitCounter_tOracleOutput_1 = 0;
						}

						tos_count_tOracleOutput_1++;

						/**
						 * [tOracleOutput_1 main ] stop
						 */
						// Start of branch "row3"
						if (row3 != null) {

							/**
							 * [tLogRow_3 main ] start
							 */

							currentComponent = "tLogRow_3";

							// /////////////////////

							StringBuilder strBuffer_tLogRow_3 = new StringBuilder();

							if (row3.TEXTID != null) { //              

								strBuffer_tLogRow_3.append(String
										.valueOf(row3.TEXTID));

							} //  			

							strBuffer_tLogRow_3.append("|");

							if (row3.TEXTTYPE != null) { //              

								strBuffer_tLogRow_3.append(String
										.valueOf(row3.TEXTTYPE));

							} //  			

							strBuffer_tLogRow_3.append("|");

							if (row3.SYSTEMFLAG != null) { //              

								strBuffer_tLogRow_3.append(String
										.valueOf(row3.SYSTEMFLAG));

							} //  			

							strBuffer_tLogRow_3.append("|");

							if (row3.LOADPRIORITY != null) { //              

								strBuffer_tLogRow_3.append(String
										.valueOf(row3.LOADPRIORITY));

							} //  			

							strBuffer_tLogRow_3.append("|");

							if (row3.CREATEBY != null) { //              

								strBuffer_tLogRow_3.append(String
										.valueOf(row3.CREATEBY));

							} //  			

							strBuffer_tLogRow_3.append("|");

							if (row3.CREATETOOL != null) { //              

								strBuffer_tLogRow_3.append(String
										.valueOf(row3.CREATETOOL));

							} //  			

							strBuffer_tLogRow_3.append("|");

							if (row3.MODBY != null) { //              

								strBuffer_tLogRow_3.append(String
										.valueOf(row3.MODBY));

							} //  			

							strBuffer_tLogRow_3.append("|");

							if (row3.MODTOOL != null) { //              

								strBuffer_tLogRow_3.append(String
										.valueOf(row3.MODTOOL));

							} //  			

							if (globalMap.get("tLogRow_CONSOLE") != null) {
								consoleOut_tLogRow_3 = (java.io.PrintStream) globalMap
										.get("tLogRow_CONSOLE");
							} else {
								consoleOut_tLogRow_3 = new java.io.PrintStream(
										new java.io.BufferedOutputStream(
												System.out));
								globalMap.put("tLogRow_CONSOLE",
										consoleOut_tLogRow_3);
							}

							consoleOut_tLogRow_3.println(strBuffer_tLogRow_3
									.toString());
							consoleOut_tLogRow_3.flush();
							nb_line_tLogRow_3++;
							// ////

							// ////

							// /////////////////////

							tos_count_tLogRow_3++;

							/**
							 * [tLogRow_3 main ] stop
							 */

						} // End of branch "row3"

					} // End of branch "out1"

				} // End of branch "row2"

				/**
				 * [tFileInputDelimited_4 end ] start
				 */

				currentComponent = "tFileInputDelimited_4";

				nb_line_tFileInputDelimited_4++;
			}
			csvReadertFileInputDelimited_4.close();
			globalMap.put("tFileInputDelimited_4_NB_LINE",
					nb_line_tFileInputDelimited_4);

			ok_Hash.put("tFileInputDelimited_4", true);
			end_Hash.put("tFileInputDelimited_4", System.currentTimeMillis());

			/**
			 * [tFileInputDelimited_4 end ] stop
			 */

			/**
			 * [tMap_1 end ] start
			 */

			currentComponent = "tMap_1";

			// ###############################
			// # Lookup hashes releasing
			// ###############################

			ok_Hash.put("tMap_1", true);
			end_Hash.put("tMap_1", System.currentTimeMillis());

			/**
			 * [tMap_1 end ] stop
			 */

			/**
			 * [tLogRow_2 end ] start
			 */

			currentComponent = "tLogRow_2";

			ok_Hash.put("tLogRow_2", true);
			end_Hash.put("tLogRow_2", System.currentTimeMillis());

			/**
			 * [tLogRow_2 end ] stop
			 */

			/**
			 * [tOracleOutput_1 end ] start
			 */

			currentComponent = "tOracleOutput_1";

			try {
				pstmt_tOracleOutput_1.executeBatch();

				insertedCount_tOracleOutput_1 += pstmt_tOracleOutput_1
						.getUpdateCount();

			} catch (java.sql.BatchUpdateException e) {

				throw (e);

			}
			if (pstmt_tOracleOutput_1 != null) {
				pstmt_tOracleOutput_1.close();
			}

			conn_tOracleOutput_1.commit();

			conn_tOracleOutput_1.close();

			nb_line_deleted_tOracleOutput_1 = nb_line_deleted_tOracleOutput_1
					+ deletedCount_tOracleOutput_1;
			nb_line_update_tOracleOutput_1 = nb_line_update_tOracleOutput_1
					+ updatedCount_tOracleOutput_1;
			nb_line_inserted_tOracleOutput_1 = nb_line_inserted_tOracleOutput_1
					+ insertedCount_tOracleOutput_1;

			globalMap.put("tOracleOutput_1_NB_LINE", nb_line_tOracleOutput_1);
			globalMap.put("tOracleOutput_1_NB_LINE_UPDATED",
					nb_line_update_tOracleOutput_1);
			globalMap.put("tOracleOutput_1_NB_LINE_INSERTED",
					nb_line_inserted_tOracleOutput_1);
			globalMap.put("tOracleOutput_1_NB_LINE_DELETED",
					nb_line_deleted_tOracleOutput_1);

			ok_Hash.put("tOracleOutput_1", true);
			end_Hash.put("tOracleOutput_1", System.currentTimeMillis());

			/**
			 * [tOracleOutput_1 end ] stop
			 */

			/**
			 * [tLogRow_3 end ] start
			 */

			currentComponent = "tLogRow_3";

			// ////
			// ////
			globalMap.put("tLogRow_3_NB_LINE", nb_line_tLogRow_3);

			// /////////////////////

			ok_Hash.put("tLogRow_3", true);
			end_Hash.put("tLogRow_3", System.currentTimeMillis());

			if (((Integer) globalMap.get("tLogRow_3_NB_LINE")) > 0) {
				tOracleInput_4Process(globalMap);
			}

			/**
			 * [tLogRow_3 end ] stop
			 */

		} catch (Exception e) {

			throw new TalendException(e, currentComponent, globalMap);

		}

		globalMap.put("tFileInputDelimited_4_SUBPROCESS_STATE", 1);
	}

	static class out2Struct implements
			routines.system.IPersistableRow<out2Struct> {
		final static byte[] commonByteArrayLock = new byte[0];
		static byte[] commonByteArray = new byte[0];
		private static final int DEFAULT_HASHCODE = 1;
		private static final int PRIME = 31;
		private int hashCode = DEFAULT_HASHCODE;
		public boolean hashCodeDirty = true;

		String U_UPLOADMDID;
		String UPLOADMDDESC;
		BigDecimal USERSEQUENCE;
		BigDecimal AUDITSEQUENCE;
		String AUDITDEFERFLAG;
		String TRACELOGID;
		String TEMPLATEFLAG;
		String NOTES;
		java.util.Date CREATEDT;
		String CREATEBY;
		String CREATETOOL;
		java.util.Date MODDT;
		String MODBY;
		String MODTOOL;
		String IMPORTID;
		String TABLEID;
		String SAPPHIREKEYID1;
		String SAPPHIREKEYID2;
		String SAPPHIREKEYID3;
		String EXCELKEYID1;
		String EXCELKEYID2;
		String EXCELKEYID3;

		@Override
		public int hashCode() {
			if (this.hashCodeDirty) {
				final int prime = PRIME;
				int result = DEFAULT_HASHCODE;

				result = prime
						* result
						+ ((this.U_UPLOADMDID == null) ? 0 : this.U_UPLOADMDID
								.hashCode());

				this.hashCode = result;
				this.hashCodeDirty = false;
			}
			return this.hashCode;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			final out2Struct other = (out2Struct) obj;

			if (this.U_UPLOADMDID == null) {
				if (other.U_UPLOADMDID != null)
					return false;
			} else if (!this.U_UPLOADMDID.equals(other.U_UPLOADMDID))
				return false;

			return true;
		}

		public void copyDataTo(out2Struct other) {

			other.U_UPLOADMDID = this.U_UPLOADMDID;
			other.UPLOADMDDESC = this.UPLOADMDDESC;
			other.USERSEQUENCE = this.USERSEQUENCE;
			other.AUDITSEQUENCE = this.AUDITSEQUENCE;
			other.AUDITDEFERFLAG = this.AUDITDEFERFLAG;
			other.TRACELOGID = this.TRACELOGID;
			other.TEMPLATEFLAG = this.TEMPLATEFLAG;
			other.NOTES = this.NOTES;
			other.CREATEDT = this.CREATEDT;
			other.CREATEBY = this.CREATEBY;
			other.CREATETOOL = this.CREATETOOL;
			other.MODDT = this.MODDT;
			other.MODBY = this.MODBY;
			other.MODTOOL = this.MODTOOL;
			other.IMPORTID = this.IMPORTID;
			other.TABLEID = this.TABLEID;
			other.SAPPHIREKEYID1 = this.SAPPHIREKEYID1;
			other.SAPPHIREKEYID2 = this.SAPPHIREKEYID2;
			other.SAPPHIREKEYID3 = this.SAPPHIREKEYID3;
			other.EXCELKEYID1 = this.EXCELKEYID1;
			other.EXCELKEYID2 = this.EXCELKEYID2;
			other.EXCELKEYID3 = this.EXCELKEYID3;

		}

		public void copyKeysDataTo(out2Struct other) {

			other.U_UPLOADMDID = this.U_UPLOADMDID;

		}

		public void readData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

					length = dis.readInt();
					if (length == -1) {
						this.U_UPLOADMDID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.U_UPLOADMDID = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.UPLOADMDDESC = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.UPLOADMDDESC = new String(commonByteArray, 0,
								length);
					}

					this.USERSEQUENCE = (BigDecimal) dis.readObject();

					this.AUDITSEQUENCE = (BigDecimal) dis.readObject();

					length = dis.readInt();
					if (length == -1) {
						this.AUDITDEFERFLAG = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.AUDITDEFERFLAG = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.TRACELOGID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TRACELOGID = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.TEMPLATEFLAG = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEMPLATEFLAG = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.NOTES = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.NOTES = new String(commonByteArray, 0, length);
					}

					length = dis.readByte();
					if (length == -1) {
						this.CREATEDT = null;
					} else {
						this.CREATEDT = new Date(dis.readLong());
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATEBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATEBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATETOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATETOOL = new String(commonByteArray, 0, length);
					}

					length = dis.readByte();
					if (length == -1) {
						this.MODDT = null;
					} else {
						this.MODDT = new Date(dis.readLong());
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODTOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODTOOL = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.IMPORTID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.IMPORTID = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.TABLEID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TABLEID = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.SAPPHIREKEYID1 = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.SAPPHIREKEYID1 = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.SAPPHIREKEYID2 = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.SAPPHIREKEYID2 = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.SAPPHIREKEYID3 = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.SAPPHIREKEYID3 = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.EXCELKEYID1 = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.EXCELKEYID1 = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.EXCELKEYID2 = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.EXCELKEYID2 = new String(commonByteArray, 0,
								length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.EXCELKEYID3 = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.EXCELKEYID3 = new String(commonByteArray, 0,
								length);
					}

				} catch (IOException e) {
					throw new RuntimeException(e);

				} catch (ClassNotFoundException eCNFE) {
					throw new RuntimeException(eCNFE);

				}

			}

		}

		public void writeData(ObjectOutputStream dos) {
			try {

				// String

				if (this.U_UPLOADMDID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.U_UPLOADMDID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.UPLOADMDDESC == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.UPLOADMDDESC.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// BigDecimal

				dos.writeObject(this.USERSEQUENCE);

				// BigDecimal

				dos.writeObject(this.AUDITSEQUENCE);

				// String

				if (this.AUDITDEFERFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.AUDITDEFERFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.TRACELOGID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TRACELOGID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.TEMPLATEFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEMPLATEFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.NOTES == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.NOTES.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// java.util.Date

				if (this.CREATEDT == null) {
					dos.writeByte(-1);
				} else {
					dos.writeByte(0);
					dos.writeLong(this.CREATEDT.getTime());
				}

				// String

				if (this.CREATEBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATEBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATETOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATETOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// java.util.Date

				if (this.MODDT == null) {
					dos.writeByte(-1);
				} else {
					dos.writeByte(0);
					dos.writeLong(this.MODDT.getTime());
				}

				// String

				if (this.MODBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODTOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODTOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.IMPORTID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.IMPORTID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.TABLEID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TABLEID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.SAPPHIREKEYID1 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SAPPHIREKEYID1.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.SAPPHIREKEYID2 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SAPPHIREKEYID2.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.SAPPHIREKEYID3 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SAPPHIREKEYID3.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.EXCELKEYID1 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.EXCELKEYID1.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.EXCELKEYID2 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.EXCELKEYID2.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.EXCELKEYID3 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.EXCELKEYID3.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		public String toString() {

			StringBuilder sb = new StringBuilder();
			sb.append(super.toString());
			sb.append("[");

			sb.append("U_UPLOADMDID");
			sb.append("=");
			sb.append(String.valueOf(this.U_UPLOADMDID));

			sb.append(", ");

			sb.append("UPLOADMDDESC");
			sb.append("=");
			sb.append(String.valueOf(this.UPLOADMDDESC));

			sb.append(", ");

			sb.append("USERSEQUENCE");
			sb.append("=");
			sb.append(String.valueOf(this.USERSEQUENCE));

			sb.append(", ");

			sb.append("AUDITSEQUENCE");
			sb.append("=");
			sb.append(String.valueOf(this.AUDITSEQUENCE));

			sb.append(", ");

			sb.append("AUDITDEFERFLAG");
			sb.append("=");
			sb.append(String.valueOf(this.AUDITDEFERFLAG));

			sb.append(", ");

			sb.append("TRACELOGID");
			sb.append("=");
			sb.append(String.valueOf(this.TRACELOGID));

			sb.append(", ");

			sb.append("TEMPLATEFLAG");
			sb.append("=");
			sb.append(String.valueOf(this.TEMPLATEFLAG));

			sb.append(", ");

			sb.append("NOTES");
			sb.append("=");
			sb.append(String.valueOf(this.NOTES));

			sb.append(", ");

			sb.append("CREATEDT");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEDT));

			sb.append(", ");

			sb.append("CREATEBY");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEBY));

			sb.append(", ");

			sb.append("CREATETOOL");
			sb.append("=");
			sb.append(String.valueOf(this.CREATETOOL));

			sb.append(", ");

			sb.append("MODDT");
			sb.append("=");
			sb.append(String.valueOf(this.MODDT));

			sb.append(", ");

			sb.append("MODBY");
			sb.append("=");
			sb.append(String.valueOf(this.MODBY));

			sb.append(", ");

			sb.append("MODTOOL");
			sb.append("=");
			sb.append(String.valueOf(this.MODTOOL));

			sb.append(", ");

			sb.append("IMPORTID");
			sb.append("=");
			sb.append(String.valueOf(this.IMPORTID));

			sb.append(", ");

			sb.append("TABLEID");
			sb.append("=");
			sb.append(String.valueOf(this.TABLEID));

			sb.append(", ");

			sb.append("SAPPHIREKEYID1");
			sb.append("=");
			sb.append(String.valueOf(this.SAPPHIREKEYID1));

			sb.append(", ");

			sb.append("SAPPHIREKEYID2");
			sb.append("=");
			sb.append(String.valueOf(this.SAPPHIREKEYID2));

			sb.append(", ");

			sb.append("SAPPHIREKEYID3");
			sb.append("=");
			sb.append(String.valueOf(this.SAPPHIREKEYID3));

			sb.append(", ");

			sb.append("EXCELKEYID1");
			sb.append("=");
			sb.append(String.valueOf(this.EXCELKEYID1));

			sb.append(", ");

			sb.append("EXCELKEYID2");
			sb.append("=");
			sb.append(String.valueOf(this.EXCELKEYID2));

			sb.append(", ");

			sb.append("EXCELKEYID3");
			sb.append("=");
			sb.append(String.valueOf(this.EXCELKEYID3));

			sb.append("]");

			return sb.toString();
		}

		/**
		 * Compare keys
		 */
		public int compareTo(out2Struct other) {

			int returnValue = -1;

			returnValue = checkNullsAndCompare(this.U_UPLOADMDID,
					other.U_UPLOADMDID);
			if (returnValue != 0) {
				return returnValue;
			}

			return returnValue;
		}

		private int checkNullsAndCompare(Object object1, Object object2) {
			int returnValue = 0;
			if (object1 instanceof Comparable && object2 instanceof Comparable) {
				returnValue = ((Comparable) object1).compareTo(object2);
			} else if (object1 != null && object2 != null) {
				returnValue = compareStrings(object1.toString(), object2
						.toString());
			} else if (object1 == null && object2 != null) {
				returnValue = 1;
			} else if (object1 != null && object2 == null) {
				returnValue = -1;
			} else {
				returnValue = 0;
			}

			return returnValue;
		}

		private int compareStrings(String string1, String string2) {
			return string1.compareTo(string2);
		}

	}

	static class row4Struct implements
			routines.system.IPersistableRow<row4Struct> {
		final static byte[] commonByteArrayLock = new byte[0];
		static byte[] commonByteArray = new byte[0];

		String TEXTID;
		String TEXTTYPE;
		String SYSTEMFLAG;
		String LOADPRIORITY;
		java.util.Date CREATEDT;
		String CREATEBY;
		String CREATETOOL;
		java.util.Date MODDT;
		String MODBY;
		String MODTOOL;

		public void readData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

					length = dis.readInt();
					if (length == -1) {
						this.TEXTID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTID = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.TEXTTYPE = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTTYPE = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.SYSTEMFLAG = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.SYSTEMFLAG = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.LOADPRIORITY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.LOADPRIORITY = new String(commonByteArray, 0,
								length);
					}

					length = dis.readByte();
					if (length == -1) {
						this.CREATEDT = null;
					} else {
						this.CREATEDT = new Date(dis.readLong());
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATEBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATEBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATETOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATETOOL = new String(commonByteArray, 0, length);
					}

					length = dis.readByte();
					if (length == -1) {
						this.MODDT = null;
					} else {
						this.MODDT = new Date(dis.readLong());
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODTOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODTOOL = new String(commonByteArray, 0, length);
					}

				} catch (IOException e) {
					throw new RuntimeException(e);

				}

			}

		}

		public void writeData(ObjectOutputStream dos) {
			try {

				// String

				if (this.TEXTID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.TEXTTYPE == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTTYPE.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.SYSTEMFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SYSTEMFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.LOADPRIORITY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.LOADPRIORITY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// java.util.Date

				if (this.CREATEDT == null) {
					dos.writeByte(-1);
				} else {
					dos.writeByte(0);
					dos.writeLong(this.CREATEDT.getTime());
				}

				// String

				if (this.CREATEBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATEBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATETOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATETOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// java.util.Date

				if (this.MODDT == null) {
					dos.writeByte(-1);
				} else {
					dos.writeByte(0);
					dos.writeLong(this.MODDT.getTime());
				}

				// String

				if (this.MODBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODTOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODTOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		public String toString() {

			StringBuilder sb = new StringBuilder();
			sb.append(super.toString());
			sb.append("[");

			sb.append("TEXTID");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTID));

			sb.append(", ");

			sb.append("TEXTTYPE");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTTYPE));

			sb.append(", ");

			sb.append("SYSTEMFLAG");
			sb.append("=");
			sb.append(String.valueOf(this.SYSTEMFLAG));

			sb.append(", ");

			sb.append("LOADPRIORITY");
			sb.append("=");
			sb.append(String.valueOf(this.LOADPRIORITY));

			sb.append(", ");

			sb.append("CREATEDT");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEDT));

			sb.append(", ");

			sb.append("CREATEBY");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEBY));

			sb.append(", ");

			sb.append("CREATETOOL");
			sb.append("=");
			sb.append(String.valueOf(this.CREATETOOL));

			sb.append(", ");

			sb.append("MODDT");
			sb.append("=");
			sb.append(String.valueOf(this.MODDT));

			sb.append(", ");

			sb.append("MODBY");
			sb.append("=");
			sb.append(String.valueOf(this.MODBY));

			sb.append(", ");

			sb.append("MODTOOL");
			sb.append("=");
			sb.append(String.valueOf(this.MODTOOL));

			sb.append("]");

			return sb.toString();
		}

		/**
		 * Compare keys
		 */
		public int compareTo(row4Struct other) {

			int returnValue = -1;

			return returnValue;
		}

		private int checkNullsAndCompare(Object object1, Object object2) {
			int returnValue = 0;
			if (object1 instanceof Comparable && object2 instanceof Comparable) {
				returnValue = ((Comparable) object1).compareTo(object2);
			} else if (object1 != null && object2 != null) {
				returnValue = compareStrings(object1.toString(), object2
						.toString());
			} else if (object1 == null && object2 != null) {
				returnValue = 1;
			} else if (object1 != null && object2 == null) {
				returnValue = -1;
			} else {
				returnValue = 0;
			}

			return returnValue;
		}

		private int compareStrings(String string1, String string2) {
			return string1.compareTo(string2);
		}

	}

	static class after_tOracleInput_4Struct implements
			routines.system.IPersistableRow<after_tOracleInput_4Struct> {
		final static byte[] commonByteArrayLock = new byte[0];
		static byte[] commonByteArray = new byte[0];
		private static final int DEFAULT_HASHCODE = 1;
		private static final int PRIME = 31;
		private int hashCode = DEFAULT_HASHCODE;
		public boolean hashCodeDirty = true;

		String TEXTID;
		String TEXTTYPE;
		String SYSTEMFLAG;
		String LOADPRIORITY;
		java.util.Date CREATEDT;
		String CREATEBY;
		String CREATETOOL;
		java.util.Date MODDT;
		String MODBY;
		String MODTOOL;

		@Override
		public int hashCode() {
			if (this.hashCodeDirty) {
				final int prime = PRIME;
				int result = DEFAULT_HASHCODE;

				result = prime * result
						+ ((this.TEXTID == null) ? 0 : this.TEXTID.hashCode());

				result = prime
						* result
						+ ((this.TEXTTYPE == null) ? 0 : this.TEXTTYPE
								.hashCode());

				this.hashCode = result;
				this.hashCodeDirty = false;
			}
			return this.hashCode;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			final after_tOracleInput_4Struct other = (after_tOracleInput_4Struct) obj;

			if (this.TEXTID == null) {
				if (other.TEXTID != null)
					return false;
			} else if (!this.TEXTID.equals(other.TEXTID))
				return false;

			if (this.TEXTTYPE == null) {
				if (other.TEXTTYPE != null)
					return false;
			} else if (!this.TEXTTYPE.equals(other.TEXTTYPE))
				return false;

			return true;
		}

		public void copyDataTo(after_tOracleInput_4Struct other) {

			other.TEXTID = this.TEXTID;
			other.TEXTTYPE = this.TEXTTYPE;
			other.SYSTEMFLAG = this.SYSTEMFLAG;
			other.LOADPRIORITY = this.LOADPRIORITY;
			other.CREATEDT = this.CREATEDT;
			other.CREATEBY = this.CREATEBY;
			other.CREATETOOL = this.CREATETOOL;
			other.MODDT = this.MODDT;
			other.MODBY = this.MODBY;
			other.MODTOOL = this.MODTOOL;

		}

		public void copyKeysDataTo(after_tOracleInput_4Struct other) {

			other.TEXTID = this.TEXTID;
			other.TEXTTYPE = this.TEXTTYPE;

		}

		public void readData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

					length = dis.readInt();
					if (length == -1) {
						this.TEXTID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTID = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.TEXTTYPE = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTTYPE = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.SYSTEMFLAG = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.SYSTEMFLAG = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.LOADPRIORITY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.LOADPRIORITY = new String(commonByteArray, 0,
								length);
					}

					length = dis.readByte();
					if (length == -1) {
						this.CREATEDT = null;
					} else {
						this.CREATEDT = new Date(dis.readLong());
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATEBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATEBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.CREATETOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.CREATETOOL = new String(commonByteArray, 0, length);
					}

					length = dis.readByte();
					if (length == -1) {
						this.MODDT = null;
					} else {
						this.MODDT = new Date(dis.readLong());
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODBY = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODBY = new String(commonByteArray, 0, length);
					}

					length = dis.readInt();
					if (length == -1) {
						this.MODTOOL = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.MODTOOL = new String(commonByteArray, 0, length);
					}

				} catch (IOException e) {
					throw new RuntimeException(e);

				}

			}

		}

		public void writeData(ObjectOutputStream dos) {
			try {

				// String

				if (this.TEXTID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.TEXTTYPE == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTTYPE.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.SYSTEMFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SYSTEMFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.LOADPRIORITY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.LOADPRIORITY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// java.util.Date

				if (this.CREATEDT == null) {
					dos.writeByte(-1);
				} else {
					dos.writeByte(0);
					dos.writeLong(this.CREATEDT.getTime());
				}

				// String

				if (this.CREATEBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATEBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.CREATETOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATETOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// java.util.Date

				if (this.MODDT == null) {
					dos.writeByte(-1);
				} else {
					dos.writeByte(0);
					dos.writeLong(this.MODDT.getTime());
				}

				// String

				if (this.MODBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				// String

				if (this.MODTOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODTOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		public String toString() {

			StringBuilder sb = new StringBuilder();
			sb.append(super.toString());
			sb.append("[");

			sb.append("TEXTID");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTID));

			sb.append(", ");

			sb.append("TEXTTYPE");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTTYPE));

			sb.append(", ");

			sb.append("SYSTEMFLAG");
			sb.append("=");
			sb.append(String.valueOf(this.SYSTEMFLAG));

			sb.append(", ");

			sb.append("LOADPRIORITY");
			sb.append("=");
			sb.append(String.valueOf(this.LOADPRIORITY));

			sb.append(", ");

			sb.append("CREATEDT");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEDT));

			sb.append(", ");

			sb.append("CREATEBY");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEBY));

			sb.append(", ");

			sb.append("CREATETOOL");
			sb.append("=");
			sb.append(String.valueOf(this.CREATETOOL));

			sb.append(", ");

			sb.append("MODDT");
			sb.append("=");
			sb.append(String.valueOf(this.MODDT));

			sb.append(", ");

			sb.append("MODBY");
			sb.append("=");
			sb.append(String.valueOf(this.MODBY));

			sb.append(", ");

			sb.append("MODTOOL");
			sb.append("=");
			sb.append(String.valueOf(this.MODTOOL));

			sb.append("]");

			return sb.toString();
		}

		/**
		 * Compare keys
		 */
		public int compareTo(after_tOracleInput_4Struct other) {

			int returnValue = -1;

			returnValue = checkNullsAndCompare(this.TEXTID, other.TEXTID);
			if (returnValue != 0) {
				return returnValue;
			}

			returnValue = checkNullsAndCompare(this.TEXTTYPE, other.TEXTTYPE);
			if (returnValue != 0) {
				return returnValue;
			}

			return returnValue;
		}

		private int checkNullsAndCompare(Object object1, Object object2) {
			int returnValue = 0;
			if (object1 instanceof Comparable && object2 instanceof Comparable) {
				returnValue = ((Comparable) object1).compareTo(object2);
			} else if (object1 != null && object2 != null) {
				returnValue = compareStrings(object1.toString(), object2
						.toString());
			} else if (object1 == null && object2 != null) {
				returnValue = 1;
			} else if (object1 != null && object2 == null) {
				returnValue = -1;
			} else {
				returnValue = 0;
			}

			return returnValue;
		}

		private int compareStrings(String string1, String string2) {
			return string1.compareTo(string2);
		}

	}

	public void tOracleInput_4Process(
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		globalMap.put("tOracleInput_4_SUBPROCESS_STATE", 0);

		String currentComponent = "";

		try {
			tFileInputDelimited_3Process(globalMap);

			row4Struct row4 = new row4Struct();
			out2Struct out2 = new out2Struct();

			/**
			 * [tOracleOutput_2 begin ] start
			 */

			ok_Hash.put("tOracleOutput_2", false);
			start_Hash.put("tOracleOutput_2", System.currentTimeMillis());
			currentComponent = "tOracleOutput_2";

			int tos_count_tOracleOutput_2 = 0;

			int nb_line_tOracleOutput_2 = 0;
			int nb_line_update_tOracleOutput_2 = 0;
			int nb_line_inserted_tOracleOutput_2 = 0;
			int nb_line_deleted_tOracleOutput_2 = 0;

			int deletedCount_tOracleOutput_2 = 0;
			int updatedCount_tOracleOutput_2 = 0;
			int insertedCount_tOracleOutput_2 = 0;

			boolean whetherReject_tOracleOutput_2 = false;

			java.sql.Connection conn_tOracleOutput_2 = null;

			// optional schema.table
			String dbschema_tOracleOutput_2 = null;
			String tableName_tOracleOutput_2 = null;
			java.lang.Class.forName("oracle.jdbc.driver.OracleDriver");

			String url_tOracleOutput_2 = null;

			url_tOracleOutput_2 = "jdbc:oracle:thin:@" + context.Hote + ":"
					+ context.Port + ":" + context.BD;

			String dbUser_tOracleOutput_2 = context.Utilisateur;
			String dbPwd_tOracleOutput_2 = context.Motdepasse;
			dbschema_tOracleOutput_2 = context.SchemaOracle;
			conn_tOracleOutput_2 = java.sql.DriverManager.getConnection(
					url_tOracleOutput_2, dbUser_tOracleOutput_2,
					dbPwd_tOracleOutput_2);

			conn_tOracleOutput_2.setAutoCommit(false);
			int commitEvery_tOracleOutput_2 = 10000;
			int commitCounter_tOracleOutput_2 = 0;
			int batchSize_tOracleOutput_2 = 10000;
			int batchSizeCounter_tOracleOutput_2 = 0;

			if (dbschema_tOracleOutput_2 == null
					|| dbschema_tOracleOutput_2.trim().length() == 0) {
				tableName_tOracleOutput_2 = "U_UPLOADMD";
			} else {
				tableName_tOracleOutput_2 = dbschema_tOracleOutput_2 + "."
						+ "U_UPLOADMD";
			}
			String insert_tOracleOutput_2 = "INSERT INTO "
					+ tableName_tOracleOutput_2
					+ " (U_UPLOADMDID,UPLOADMDDESC,USERSEQUENCE,AUDITSEQUENCE,AUDITDEFERFLAG,TRACELOGID,TEMPLATEFLAG,NOTES,CREATEDT,CREATEBY,CREATETOOL,MODDT,MODBY,MODTOOL,IMPORTID,TABLEID,SAPPHIREKEYID1,SAPPHIREKEYID2,SAPPHIREKEYID3,EXCELKEYID1,EXCELKEYID2,EXCELKEYID3) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

			java.sql.PreparedStatement pstmt_tOracleOutput_2 = conn_tOracleOutput_2
					.prepareStatement(insert_tOracleOutput_2);

			/**
			 * [tOracleOutput_2 begin ] stop
			 */

			/**
			 * [tMap_2 begin ] start
			 */

			ok_Hash.put("tMap_2", false);
			start_Hash.put("tMap_2", System.currentTimeMillis());
			currentComponent = "tMap_2";

			int tos_count_tMap_2 = 0;

			// ###############################
			// # Lookup's keys initialization

			org.talend.designer.components.lookup.memory.AdvancedMemoryLookup<row5Struct> tHash_Lookup_row5 = (org.talend.designer.components.lookup.memory.AdvancedMemoryLookup<row5Struct>) ((org.talend.designer.components.lookup.memory.AdvancedMemoryLookup<row5Struct>) globalMap
					.get("tHash_Lookup_row5"));

			row5Struct row5HashKey = new row5Struct();
			row5Struct row5Default = new row5Struct();
			// ###############################

			// ###############################
			// # Vars initialization
			// ###############################

			// ###############################
			// # Outputs initialization
			out2Struct out2_tmp = new out2Struct();
			// ###############################

			/**
			 * [tMap_2 begin ] stop
			 */

			/**
			 * [tOracleInput_4 begin ] start
			 */

			ok_Hash.put("tOracleInput_4", false);
			start_Hash.put("tOracleInput_4", System.currentTimeMillis());
			currentComponent = "tOracleInput_4";

			int tos_count_tOracleInput_4 = 0;

			int nb_line_tOracleInput_4 = 0;
			java.sql.Connection conn_tOracleInput_4 = null;

			java.lang.Class.forName("oracle.jdbc.driver.OracleDriver");

			String url_tOracleInput_4 = null;

			url_tOracleInput_4 = "jdbc:oracle:thin:@" + context.Hote + ":"
					+ context.Port + ":" + context.BD;

			String dbUser_tOracleInput_4 = context.Utilisateur;
			String dbPwd_tOracleInput_4 = context.Motdepasse;
			conn_tOracleInput_4 = java.sql.DriverManager.getConnection(
					url_tOracleInput_4, dbUser_tOracleInput_4,
					dbPwd_tOracleInput_4);

			java.sql.Statement stmt_tOracleInput_4 = conn_tOracleInput_4
					.createStatement();
			java.sql.ResultSet rs_tOracleInput_4 = stmt_tOracleInput_4
					.executeQuery("SELECT DANONE_DEV.TRANSMASTER.TEXTID, 		DANONE_DEV.TRANSMASTER.TEXTTYPE, 		DANONE_DEV.TRANSMASTER.SYSTEMFLAG, 		DANONE_DEV.TRANSMASTER.LOADPRIORITY, 		DANONE_DEV.TRANSMASTER.CREATEDT, 		DANONE_DEV.TRANSMASTER.CREATEBY, 		DANONE_DEV.TRANSMASTER.CREATETOOL, 		DANONE_DEV.TRANSMASTER.MODDT, 		DANONE_DEV.TRANSMASTER.MODBY, 		DANONE_DEV.TRANSMASTER.MODTOOL FROM	DANONE_DEV.TRANSMASTER");
			java.sql.ResultSetMetaData rsmd_tOracleInput_4 = rs_tOracleInput_4
					.getMetaData();
			int colQtyInRs_tOracleInput_4 = rsmd_tOracleInput_4
					.getColumnCount();
			globalMap
					.put(
							"tOracleInput_4_QUERY",
							"SELECT DANONE_DEV.TRANSMASTER.TEXTID, 		DANONE_DEV.TRANSMASTER.TEXTTYPE, 		DANONE_DEV.TRANSMASTER.SYSTEMFLAG, 		DANONE_DEV.TRANSMASTER.LOADPRIORITY, 		DANONE_DEV.TRANSMASTER.CREATEDT, 		DANONE_DEV.TRANSMASTER.CREATEBY, 		DANONE_DEV.TRANSMASTER.CREATETOOL, 		DANONE_DEV.TRANSMASTER.MODDT, 		DANONE_DEV.TRANSMASTER.MODBY, 		DANONE_DEV.TRANSMASTER.MODTOOL FROM	DANONE_DEV.TRANSMASTER");
			String tmpContent_tOracleInput_4 = null;
			byte[] tmpBytes_tOracleInput_4 = null;
			while (rs_tOracleInput_4.next()) {
				nb_line_tOracleInput_4++;
				if (colQtyInRs_tOracleInput_4 < 1) {
					row4.TEXTID = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(1);
					if (tmpContent_tOracleInput_4 != null) {
						row4.TEXTID = tmpContent_tOracleInput_4;
					} else {
						row4.TEXTID = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 2) {
					row4.TEXTTYPE = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(2);
					if (tmpContent_tOracleInput_4 != null) {
						row4.TEXTTYPE = tmpContent_tOracleInput_4;
					} else {
						row4.TEXTTYPE = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 3) {
					row4.SYSTEMFLAG = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(3);
					if (tmpContent_tOracleInput_4 != null) {
						row4.SYSTEMFLAG = tmpContent_tOracleInput_4;
					} else {
						row4.SYSTEMFLAG = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 4) {
					row4.LOADPRIORITY = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(4);
					if (tmpContent_tOracleInput_4 != null) {
						row4.LOADPRIORITY = tmpContent_tOracleInput_4;
					} else {
						row4.LOADPRIORITY = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 5) {
					row4.CREATEDT = null;
				} else {

					if (rs_tOracleInput_4.getTimestamp(5) != null) {
						row4.CREATEDT = new java.util.Date(rs_tOracleInput_4
								.getTimestamp(5).getTime());
					} else {
						row4.CREATEDT = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 6) {
					row4.CREATEBY = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(6);
					if (tmpContent_tOracleInput_4 != null) {
						row4.CREATEBY = tmpContent_tOracleInput_4;
					} else {
						row4.CREATEBY = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 7) {
					row4.CREATETOOL = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(7);
					if (tmpContent_tOracleInput_4 != null) {
						row4.CREATETOOL = tmpContent_tOracleInput_4;
					} else {
						row4.CREATETOOL = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 8) {
					row4.MODDT = null;
				} else {

					if (rs_tOracleInput_4.getTimestamp(8) != null) {
						row4.MODDT = new java.util.Date(rs_tOracleInput_4
								.getTimestamp(8).getTime());
					} else {
						row4.MODDT = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 9) {
					row4.MODBY = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(9);
					if (tmpContent_tOracleInput_4 != null) {
						row4.MODBY = tmpContent_tOracleInput_4;
					} else {
						row4.MODBY = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 10) {
					row4.MODTOOL = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(10);
					if (tmpContent_tOracleInput_4 != null) {
						row4.MODTOOL = tmpContent_tOracleInput_4;
					} else {
						row4.MODTOOL = null;
					}

				}

				/**
				 * [tOracleInput_4 begin ] stop
				 */
				/**
				 * [tOracleInput_4 main ] start
				 */

				currentComponent = "tOracleInput_4";

				tos_count_tOracleInput_4++;

				/**
				 * [tOracleInput_4 main ] stop
				 */

				/**
				 * [tMap_2 main ] start
				 */

				currentComponent = "tMap_2";

				boolean hasCasePrimitiveKeyWithNull_tMap_2 = false;

				// ###############################
				// # Input tables (lookups)
				boolean rejectedInnerJoin_tMap_2 = false;
				boolean mainRowRejected_tMap_2 = false;

				// /////////////////////////////////////////////
				// Starting Lookup Table "row5"
				// /////////////////////////////////////////////

				boolean forceLooprow5 = false;

				row5Struct row5ObjectFromLookup = null;

				if (!rejectedInnerJoin_tMap_2) { // G_TM_M_020

					hasCasePrimitiveKeyWithNull_tMap_2 = false;

					row5HashKey.TEXTID = row4.TEXTID;

					row5HashKey.hashCodeDirty = true;

					tHash_Lookup_row5.lookup(row5HashKey);

					if (!tHash_Lookup_row5.hasNext()) { // G_TM_M_090

						rejectedInnerJoin_tMap_2 = true;

					} // G_TM_M_090

				} // G_TM_M_020

				if (tHash_Lookup_row5.getCount(row5HashKey) > 1) { // G 071

					// System.out.println(
					// "WARNING: UNIQUE MATCH is configured for the lookup 'row5' and it contains more one result from keys :  row5.TEXTID = '"
					// + row5HashKey.TEXTID + "'");
				} // G 071

				row5Struct row5 = null;

				row5Struct fromLookup_row5 = null;
				row5 = row5Default;

				if (tHash_Lookup_row5.hasNext()) { // G 099

					fromLookup_row5 = tHash_Lookup_row5.next();

				} // G 099

				if (fromLookup_row5 != null) {
					row5 = fromLookup_row5;
				}

				// ###############################
				{ // start of Var scope

					// ###############################
					// # Vars tables
					// ###############################
					// ###############################
					// # Output tables

					out2 = null;

					if (!rejectedInnerJoin_tMap_2) {

						// # Output table : 'out2'
						out2_tmp.U_UPLOADMDID = TalendDate.getDate(
								"YYYYMMDDhhmmss").toString()
								+ Numeric.sequence("tt", 1, 1).toString();
						out2_tmp.UPLOADMDDESC = null;
						out2_tmp.USERSEQUENCE = null;
						out2_tmp.AUDITSEQUENCE = null;
						out2_tmp.AUDITDEFERFLAG = null;
						out2_tmp.TRACELOGID = null;
						out2_tmp.TEMPLATEFLAG = null;
						out2_tmp.NOTES = null;
						out2_tmp.CREATEDT = null;
						out2_tmp.CREATEBY = null;
						out2_tmp.CREATETOOL = null;
						out2_tmp.MODDT = null;
						out2_tmp.MODBY = null;
						out2_tmp.MODTOOL = null;
						out2_tmp.IMPORTID = context.IMPORTID;
						out2_tmp.TABLEID = "transmaster";
						out2_tmp.SAPPHIREKEYID1 = row4.TEXTID;
						out2_tmp.SAPPHIREKEYID2 = null;
						out2_tmp.SAPPHIREKEYID3 = null;
						out2_tmp.EXCELKEYID1 = row4.TEXTID;
						out2_tmp.EXCELKEYID2 = null;
						out2_tmp.EXCELKEYID3 = null;
						out2 = out2_tmp;
					} // closing inner join bracket (2)
					// ###############################

				} // end of Var scope

				rejectedInnerJoin_tMap_2 = false;

				tos_count_tMap_2++;

				/**
				 * [tMap_2 main ] stop
				 */
				// Start of branch "out2"
				if (out2 != null) {

					/**
					 * [tOracleOutput_2 main ] start
					 */

					currentComponent = "tOracleOutput_2";

					whetherReject_tOracleOutput_2 = false;
					if (out2.U_UPLOADMDID == null) {
						pstmt_tOracleOutput_2
								.setNull(1, java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(1, out2.U_UPLOADMDID);
					}

					if (out2.UPLOADMDDESC == null) {
						pstmt_tOracleOutput_2
								.setNull(2, java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(2, out2.UPLOADMDDESC);
					}

					pstmt_tOracleOutput_2.setBigDecimal(3, out2.USERSEQUENCE);

					pstmt_tOracleOutput_2.setBigDecimal(4, out2.AUDITSEQUENCE);

					if (out2.AUDITDEFERFLAG == null) {
						pstmt_tOracleOutput_2
								.setNull(5, java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(5, out2.AUDITDEFERFLAG);
					}

					if (out2.TRACELOGID == null) {
						pstmt_tOracleOutput_2
								.setNull(6, java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(6, out2.TRACELOGID);
					}

					if (out2.TEMPLATEFLAG == null) {
						pstmt_tOracleOutput_2
								.setNull(7, java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(7, out2.TEMPLATEFLAG);
					}

					if (out2.NOTES == null) {
						pstmt_tOracleOutput_2
								.setNull(8, java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(8, out2.NOTES);
					}

					if (out2.CREATEDT != null) {
						pstmt_tOracleOutput_2
								.setTimestamp(9, new java.sql.Timestamp(
										out2.CREATEDT.getTime()));
					} else {
						pstmt_tOracleOutput_2.setNull(9, java.sql.Types.DATE);
					}

					if (out2.CREATEBY == null) {
						pstmt_tOracleOutput_2.setNull(10,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(10, out2.CREATEBY);
					}

					if (out2.CREATETOOL == null) {
						pstmt_tOracleOutput_2.setNull(11,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(11, out2.CREATETOOL);
					}

					if (out2.MODDT != null) {
						pstmt_tOracleOutput_2.setTimestamp(12,
								new java.sql.Timestamp(out2.MODDT.getTime()));
					} else {
						pstmt_tOracleOutput_2.setNull(12, java.sql.Types.DATE);
					}

					if (out2.MODBY == null) {
						pstmt_tOracleOutput_2.setNull(13,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(13, out2.MODBY);
					}

					if (out2.MODTOOL == null) {
						pstmt_tOracleOutput_2.setNull(14,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(14, out2.MODTOOL);
					}

					if (out2.IMPORTID == null) {
						pstmt_tOracleOutput_2.setNull(15,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(15, out2.IMPORTID);
					}

					if (out2.TABLEID == null) {
						pstmt_tOracleOutput_2.setNull(16,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(16, out2.TABLEID);
					}

					if (out2.SAPPHIREKEYID1 == null) {
						pstmt_tOracleOutput_2.setNull(17,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2
								.setString(17, out2.SAPPHIREKEYID1);
					}

					if (out2.SAPPHIREKEYID2 == null) {
						pstmt_tOracleOutput_2.setNull(18,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2
								.setString(18, out2.SAPPHIREKEYID2);
					}

					if (out2.SAPPHIREKEYID3 == null) {
						pstmt_tOracleOutput_2.setNull(19,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2
								.setString(19, out2.SAPPHIREKEYID3);
					}

					if (out2.EXCELKEYID1 == null) {
						pstmt_tOracleOutput_2.setNull(20,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(20, out2.EXCELKEYID1);
					}

					if (out2.EXCELKEYID2 == null) {
						pstmt_tOracleOutput_2.setNull(21,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(21, out2.EXCELKEYID2);
					}

					if (out2.EXCELKEYID3 == null) {
						pstmt_tOracleOutput_2.setNull(22,
								java.sql.Types.VARCHAR);
					} else {
						pstmt_tOracleOutput_2.setString(22, out2.EXCELKEYID3);
					}

					pstmt_tOracleOutput_2.addBatch();
					nb_line_tOracleOutput_2++;

					batchSizeCounter_tOracleOutput_2++;

					if (batchSize_tOracleOutput_2 <= batchSizeCounter_tOracleOutput_2) {
						try {
							pstmt_tOracleOutput_2.executeBatch();

							insertedCount_tOracleOutput_2 += pstmt_tOracleOutput_2
									.getUpdateCount();

							batchSizeCounter_tOracleOutput_2 = 0;
						} catch (java.sql.BatchUpdateException e) {

							throw (e);

						}

					}

					commitCounter_tOracleOutput_2++;
					if (commitEvery_tOracleOutput_2 <= commitCounter_tOracleOutput_2) {

						try {
							pstmt_tOracleOutput_2.executeBatch();

							insertedCount_tOracleOutput_2 += pstmt_tOracleOutput_2
									.getUpdateCount();

						} catch (java.sql.BatchUpdateException e) {

							throw (e);

						}
						conn_tOracleOutput_2.commit();
						commitCounter_tOracleOutput_2 = 0;
					}

					tos_count_tOracleOutput_2++;

					/**
					 * [tOracleOutput_2 main ] stop
					 */

				} // End of branch "out2"

				/**
				 * [tOracleInput_4 end ] start
				 */

				currentComponent = "tOracleInput_4";

			}
			stmt_tOracleInput_4.close();

			conn_tOracleInput_4.close();

			globalMap.put("tOracleInput_4_NB_LINE", nb_line_tOracleInput_4);

			ok_Hash.put("tOracleInput_4", true);
			end_Hash.put("tOracleInput_4", System.currentTimeMillis());

			/**
			 * [tOracleInput_4 end ] stop
			 */

			/**
			 * [tMap_2 end ] start
			 */

			currentComponent = "tMap_2";

			// ###############################
			// # Lookup hashes releasing
			if (tHash_Lookup_row5 != null) {
				tHash_Lookup_row5.endGet();
			}
			globalMap.remove("tHash_Lookup_row5");

			// ###############################

			ok_Hash.put("tMap_2", true);
			end_Hash.put("tMap_2", System.currentTimeMillis());

			/**
			 * [tMap_2 end ] stop
			 */

			/**
			 * [tOracleOutput_2 end ] start
			 */

			currentComponent = "tOracleOutput_2";

			try {
				pstmt_tOracleOutput_2.executeBatch();

				insertedCount_tOracleOutput_2 += pstmt_tOracleOutput_2
						.getUpdateCount();

			} catch (java.sql.BatchUpdateException e) {

				throw (e);

			}
			if (pstmt_tOracleOutput_2 != null) {
				pstmt_tOracleOutput_2.close();
			}

			conn_tOracleOutput_2.commit();

			conn_tOracleOutput_2.close();

			nb_line_deleted_tOracleOutput_2 = nb_line_deleted_tOracleOutput_2
					+ deletedCount_tOracleOutput_2;
			nb_line_update_tOracleOutput_2 = nb_line_update_tOracleOutput_2
					+ updatedCount_tOracleOutput_2;
			nb_line_inserted_tOracleOutput_2 = nb_line_inserted_tOracleOutput_2
					+ insertedCount_tOracleOutput_2;

			globalMap.put("tOracleOutput_2_NB_LINE", nb_line_tOracleOutput_2);
			globalMap.put("tOracleOutput_2_NB_LINE_UPDATED",
					nb_line_update_tOracleOutput_2);
			globalMap.put("tOracleOutput_2_NB_LINE_INSERTED",
					nb_line_inserted_tOracleOutput_2);
			globalMap.put("tOracleOutput_2_NB_LINE_DELETED",
					nb_line_deleted_tOracleOutput_2);

			ok_Hash.put("tOracleOutput_2", true);
			end_Hash.put("tOracleOutput_2", System.currentTimeMillis());

			/**
			 * [tOracleOutput_2 end ] stop
			 */

		} catch (Exception e) {

			throw new TalendException(e, currentComponent, globalMap);

		}

		finally {
			// free memory for "tMap_2"
			globalMap.put("tHash_Lookup_row5", null);

		}

		globalMap.put("tOracleInput_4_SUBPROCESS_STATE", 1);
	}

	static class row5Struct implements
			routines.system.IPersistableComparableLookupRow<row5Struct> {
		final static byte[] commonByteArrayLock = new byte[0];
		static byte[] commonByteArray = new byte[0];
		private static final int DEFAULT_HASHCODE = 1;
		private static final int PRIME = 31;
		private int hashCode = DEFAULT_HASHCODE;
		public boolean hashCodeDirty = true;

		String TEXTID;
		String TEXTTYPE;
		String SYSTEMFLAG;
		String LOADPRIORITY;
		String CREATEDT;
		String CREATEBY;
		String CREATETOOL;
		String MODDT;
		String MODBY;
		String MODTOOL;

		@Override
		public int hashCode() {
			if (this.hashCodeDirty) {
				final int prime = PRIME;
				int result = DEFAULT_HASHCODE;

				result = prime * result
						+ ((this.TEXTID == null) ? 0 : this.TEXTID.hashCode());

				this.hashCode = result;
				this.hashCodeDirty = false;
			}
			return this.hashCode;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			final row5Struct other = (row5Struct) obj;

			if (this.TEXTID == null) {
				if (other.TEXTID != null)
					return false;
			} else if (!this.TEXTID.equals(other.TEXTID))
				return false;

			return true;
		}

		public void copyDataTo(row5Struct other) {

			other.TEXTID = this.TEXTID;
			other.TEXTTYPE = this.TEXTTYPE;
			other.SYSTEMFLAG = this.SYSTEMFLAG;
			other.LOADPRIORITY = this.LOADPRIORITY;
			other.CREATEDT = this.CREATEDT;
			other.CREATEBY = this.CREATEBY;
			other.CREATETOOL = this.CREATETOOL;
			other.MODDT = this.MODDT;
			other.MODBY = this.MODBY;
			other.MODTOOL = this.MODTOOL;

		}

		public void copyKeysDataTo(row5Struct other) {

			other.TEXTID = this.TEXTID;

		}

		public void readKeysData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

					length = dis.readInt();
					if (length == -1) {
						this.TEXTID = null;
					} else {
						if (length > commonByteArray.length) {
							if (length < 1024 && commonByteArray.length == 0) {
								commonByteArray = new byte[1024];
							} else {
								commonByteArray = new byte[2 * length];
							}
						}
						dis.readFully(commonByteArray, 0, length);
						this.TEXTID = new String(commonByteArray, 0, length);
					}

				} catch (IOException e) {
					throw new RuntimeException(e);

				}

			}

		}

		public void writeKeysData(ObjectOutputStream dos) {
			try {

				// String

				if (this.TEXTID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		/**
		 * Fill Values data by reading ObjectInputStream.
		 */
		public void readValuesData(DataInputStream dis, ObjectInputStream ois) {
			try {

				int length = 0;

				length = dis.readInt();
				if (length == -1) {
					this.TEXTTYPE = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.TEXTTYPE = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.SYSTEMFLAG = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.SYSTEMFLAG = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.LOADPRIORITY = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.LOADPRIORITY = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.CREATEDT = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.CREATEDT = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.CREATEBY = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.CREATEBY = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.CREATETOOL = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.CREATETOOL = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.MODDT = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.MODDT = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.MODBY = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.MODBY = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.MODTOOL = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.MODTOOL = new String(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);

			}

		}

		/**
		 * Return a byte array which represents Values data.
		 */
		public void writeValuesData(DataOutputStream dos, ObjectOutputStream oos) {
			try {

				if (this.TEXTTYPE == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEXTTYPE.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.SYSTEMFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SYSTEMFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.LOADPRIORITY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.LOADPRIORITY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.CREATEDT == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATEDT.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.CREATEBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATEBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.CREATETOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.CREATETOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.MODDT == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODDT.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.MODBY == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODBY.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.MODTOOL == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.MODTOOL.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);
			}

		}

		public String toString() {

			StringBuilder sb = new StringBuilder();
			sb.append(super.toString());
			sb.append("[");

			sb.append("TEXTID");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTID));

			sb.append(", ");

			sb.append("TEXTTYPE");
			sb.append("=");
			sb.append(String.valueOf(this.TEXTTYPE));

			sb.append(", ");

			sb.append("SYSTEMFLAG");
			sb.append("=");
			sb.append(String.valueOf(this.SYSTEMFLAG));

			sb.append(", ");

			sb.append("LOADPRIORITY");
			sb.append("=");
			sb.append(String.valueOf(this.LOADPRIORITY));

			sb.append(", ");

			sb.append("CREATEDT");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEDT));

			sb.append(", ");

			sb.append("CREATEBY");
			sb.append("=");
			sb.append(String.valueOf(this.CREATEBY));

			sb.append(", ");

			sb.append("CREATETOOL");
			sb.append("=");
			sb.append(String.valueOf(this.CREATETOOL));

			sb.append(", ");

			sb.append("MODDT");
			sb.append("=");
			sb.append(String.valueOf(this.MODDT));

			sb.append(", ");

			sb.append("MODBY");
			sb.append("=");
			sb.append(String.valueOf(this.MODBY));

			sb.append(", ");

			sb.append("MODTOOL");
			sb.append("=");
			sb.append(String.valueOf(this.MODTOOL));

			sb.append("]");

			return sb.toString();
		}

		/**
		 * Compare keys
		 */
		public int compareTo(row5Struct other) {

			int returnValue = -1;

			returnValue = checkNullsAndCompare(this.TEXTID, other.TEXTID);
			if (returnValue != 0) {
				return returnValue;
			}

			return returnValue;
		}

		private int checkNullsAndCompare(Object object1, Object object2) {
			int returnValue = 0;
			if (object1 instanceof Comparable && object2 instanceof Comparable) {
				returnValue = ((Comparable) object1).compareTo(object2);
			} else if (object1 != null && object2 != null) {
				returnValue = compareStrings(object1.toString(), object2
						.toString());
			} else if (object1 == null && object2 != null) {
				returnValue = 1;
			} else if (object1 != null && object2 == null) {
				returnValue = -1;
			} else {
				returnValue = 0;
			}

			return returnValue;
		}

		private int compareStrings(String string1, String string2) {
			return string1.compareTo(string2);
		}

	}

	public void tFileInputDelimited_3Process(
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		globalMap.put("tFileInputDelimited_3_SUBPROCESS_STATE", 0);

		String currentComponent = "";

		try {

			row5Struct row5 = new row5Struct();

			/**
			 * [tAdvancedHash_row5 begin ] start
			 */

			ok_Hash.put("tAdvancedHash_row5", false);
			start_Hash.put("tAdvancedHash_row5", System.currentTimeMillis());
			currentComponent = "tAdvancedHash_row5";

			int tos_count_tAdvancedHash_row5 = 0;

			org.talend.designer.components.lookup.common.ICommonLookup.MATCHING_MODE matchingModeEnum_row5 = org.talend.designer.components.lookup.common.ICommonLookup.MATCHING_MODE.UNIQUE_MATCH;

			org.talend.designer.components.lookup.memory.AdvancedMemoryLookup<row5Struct> tHash_Lookup_row5 = org.talend.designer.components.lookup.memory.AdvancedMemoryLookup
					.<row5Struct> getLookup(matchingModeEnum_row5);

			globalMap.put("tHash_Lookup_row5", tHash_Lookup_row5);

			/**
			 * [tAdvancedHash_row5 begin ] stop
			 */

			/**
			 * [tFileInputDelimited_3 begin ] start
			 */

			ok_Hash.put("tFileInputDelimited_3", false);
			start_Hash.put("tFileInputDelimited_3", System.currentTimeMillis());
			currentComponent = "tFileInputDelimited_3";

			int tos_count_tFileInputDelimited_3 = 0;

			int nb_line_tFileInputDelimited_3 = 0;
			int footer_tFileInputDelimited_3 = 0;
			int totalLinetFileInputDelimited_3 = 0;
			int limittFileInputDelimited_3 = -1;
			int lastLinetFileInputDelimited_3 = -1;

			char fieldSeparator_tFileInputDelimited_3[] = null;

			// support passing value (property: Field Separator) by 'context.fs'
			// or 'globalMap.get("fs")'.
			if (((String) ";").length() > 0) {
				fieldSeparator_tFileInputDelimited_3 = ((String) ";")
						.toCharArray();
			} else {
				throw new IllegalArgumentException(
						"Field Separator must be assigned a char.");
			}

			char rowSeparator_tFileInputDelimited_3[] = null;

			// support passing value (property: Row Separator) by 'context.rs'
			// or 'globalMap.get("rs")'.
			if (((String) "\n").length() > 0) {
				rowSeparator_tFileInputDelimited_3 = ((String) "\n")
						.toCharArray();
			} else {
				throw new IllegalArgumentException(
						"Row Separator must be assigned a char.");
			}

			com.csvreader.CsvReader csvReadertFileInputDelimited_3 = new com.csvreader.CsvReader(
					new java.io.BufferedReader(new java.io.InputStreamReader(
							new java.io.FileInputStream(/**
							 * Start field
							 * tFileInputDelimited_3:FILENAME
							 */
							context.tablefileinput + "/transmaster.csv"/**
							 * End
							 * field tFileInputDelimited_3:FILENAME
							 */
							), "US-ASCII")),
					fieldSeparator_tFileInputDelimited_3[0]);

			if ((rowSeparator_tFileInputDelimited_3[0] != '\n')
					&& (rowSeparator_tFileInputDelimited_3[0] != '\r'))
				csvReadertFileInputDelimited_3
						.setRecordDelimiter(rowSeparator_tFileInputDelimited_3[0]);

			csvReadertFileInputDelimited_3.setSkipEmptyRecords(false);
			csvReadertFileInputDelimited_3.setTextQualifier('"');

			csvReadertFileInputDelimited_3
					.setEscapeMode(com.csvreader.CsvReader.ESCAPE_MODE_DOUBLED);

			String[] rowtFileInputDelimited_3 = null;

			if (footer_tFileInputDelimited_3 > 0) {

				while (csvReadertFileInputDelimited_3.readRecord()) {

					totalLinetFileInputDelimited_3++;

				}
				int lastLineTemptFileInputDelimited_3 = totalLinetFileInputDelimited_3
						- footer_tFileInputDelimited_3 < 0 ? 0
						: totalLinetFileInputDelimited_3
								- footer_tFileInputDelimited_3;
				if (lastLinetFileInputDelimited_3 > 0) {
					lastLinetFileInputDelimited_3 = lastLinetFileInputDelimited_3 < lastLineTemptFileInputDelimited_3 ? lastLinetFileInputDelimited_3
							: lastLineTemptFileInputDelimited_3;
				} else {
					lastLinetFileInputDelimited_3 = lastLineTemptFileInputDelimited_3;
				}

				csvReadertFileInputDelimited_3.close();

				csvReadertFileInputDelimited_3 = new com.csvreader.CsvReader(
						new java.io.BufferedReader(
								new java.io.InputStreamReader(
										new java.io.FileInputStream(/**
										 * Start
										 * field tFileInputDelimited_3:FILENAME
										 */
										context.tablefileinput
												+ "/transmaster.csv"/**
										 * End field
										 * tFileInputDelimited_3:FILENAME
										 */
										), "US-ASCII")),
						fieldSeparator_tFileInputDelimited_3[0]);

				if ((rowSeparator_tFileInputDelimited_3[0] != '\n')
						&& (rowSeparator_tFileInputDelimited_3[0] != '\r'))
					csvReadertFileInputDelimited_3
							.setRecordDelimiter(rowSeparator_tFileInputDelimited_3[0]);
				csvReadertFileInputDelimited_3.setSkipEmptyRecords(false);
				csvReadertFileInputDelimited_3.setTextQualifier('"');
				csvReadertFileInputDelimited_3
						.setEscapeMode(com.csvreader.CsvReader.ESCAPE_MODE_DOUBLED);

			}

			int currentLinetFileInputDelimited_3 = 0;
			int outputLinetFileInputDelimited_3 = 0;

			while (limittFileInputDelimited_3 != 0
					&& csvReadertFileInputDelimited_3.readRecord()) {

				rowtFileInputDelimited_3 = csvReadertFileInputDelimited_3
						.getValues();

				currentLinetFileInputDelimited_3++;
				if (currentLinetFileInputDelimited_3 < 1 + 1) {
					continue;
				}

				if (lastLinetFileInputDelimited_3 > -1
						&& currentLinetFileInputDelimited_3 > lastLinetFileInputDelimited_3) {
					break;
				}
				outputLinetFileInputDelimited_3++;
				if (limittFileInputDelimited_3 > 0
						&& outputLinetFileInputDelimited_3 > limittFileInputDelimited_3) {
					break;
				}

				row5 = null;
				row5 = null;
				boolean whetherReject_tFileInputDelimited_3 = false;
				row5 = new row5Struct();
				try {

					if (rowtFileInputDelimited_3.length == 1
							&& rowtFileInputDelimited_3[0].equals("\015")) {// empty
																			// line
																			// when
																			// row
																			// separator
																			// is
																			// '\n'

						row5.TEXTID = null;

						row5.TEXTTYPE = null;

						row5.SYSTEMFLAG = null;

						row5.LOADPRIORITY = null;

						row5.CREATEDT = null;

						row5.CREATEBY = null;

						row5.CREATETOOL = null;

						row5.MODDT = null;

						row5.MODBY = null;

						row5.MODTOOL = null;

					} else {

						if (0 < rowtFileInputDelimited_3.length) {
							row5.TEXTID = rowtFileInputDelimited_3[0];

						} else {

							row5.TEXTID = null;

						}

						if (1 < rowtFileInputDelimited_3.length) {
							row5.TEXTTYPE = rowtFileInputDelimited_3[1];

						} else {

							row5.TEXTTYPE = null;

						}

						if (2 < rowtFileInputDelimited_3.length) {
							row5.SYSTEMFLAG = rowtFileInputDelimited_3[2];

						} else {

							row5.SYSTEMFLAG = null;

						}

						if (3 < rowtFileInputDelimited_3.length) {
							row5.LOADPRIORITY = rowtFileInputDelimited_3[3];

						} else {

							row5.LOADPRIORITY = null;

						}

						if (4 < rowtFileInputDelimited_3.length) {
							row5.CREATEDT = rowtFileInputDelimited_3[4];

						} else {

							row5.CREATEDT = null;

						}

						if (5 < rowtFileInputDelimited_3.length) {
							row5.CREATEBY = rowtFileInputDelimited_3[5];

						} else {

							row5.CREATEBY = null;

						}

						if (6 < rowtFileInputDelimited_3.length) {
							row5.CREATETOOL = rowtFileInputDelimited_3[6];

						} else {

							row5.CREATETOOL = null;

						}

						if (7 < rowtFileInputDelimited_3.length) {
							row5.MODDT = rowtFileInputDelimited_3[7];

						} else {

							row5.MODDT = null;

						}

						if (8 < rowtFileInputDelimited_3.length) {
							row5.MODBY = rowtFileInputDelimited_3[8];

						} else {

							row5.MODBY = null;

						}

						if (9 < rowtFileInputDelimited_3.length) {
							row5.MODTOOL = rowtFileInputDelimited_3[9];

						} else {

							row5.MODTOOL = null;

						}

					}

				} catch (Exception e) {
					whetherReject_tFileInputDelimited_3 = true;
					System.err.println(e.getMessage());
					row5 = null;
				}

				/**
				 * [tFileInputDelimited_3 begin ] stop
				 */
				/**
				 * [tFileInputDelimited_3 main ] start
				 */

				currentComponent = "tFileInputDelimited_3";

				tos_count_tFileInputDelimited_3++;

				/**
				 * [tFileInputDelimited_3 main ] stop
				 */
				// Start of branch "row5"
				if (row5 != null) {

					/**
					 * [tAdvancedHash_row5 main ] start
					 */

					currentComponent = "tAdvancedHash_row5";

					row5Struct row5_HashRow = new row5Struct();

					row5_HashRow.TEXTID = row5.TEXTID;

					row5_HashRow.TEXTTYPE = row5.TEXTTYPE;

					row5_HashRow.SYSTEMFLAG = row5.SYSTEMFLAG;

					row5_HashRow.LOADPRIORITY = row5.LOADPRIORITY;

					row5_HashRow.CREATEDT = row5.CREATEDT;

					row5_HashRow.CREATEBY = row5.CREATEBY;

					row5_HashRow.CREATETOOL = row5.CREATETOOL;

					row5_HashRow.MODDT = row5.MODDT;

					row5_HashRow.MODBY = row5.MODBY;

					row5_HashRow.MODTOOL = row5.MODTOOL;

					tHash_Lookup_row5.put(row5_HashRow);

					tos_count_tAdvancedHash_row5++;

					/**
					 * [tAdvancedHash_row5 main ] stop
					 */

				} // End of branch "row5"

				/**
				 * [tFileInputDelimited_3 end ] start
				 */

				currentComponent = "tFileInputDelimited_3";

				nb_line_tFileInputDelimited_3++;
			}
			csvReadertFileInputDelimited_3.close();
			globalMap.put("tFileInputDelimited_3_NB_LINE",
					nb_line_tFileInputDelimited_3);

			ok_Hash.put("tFileInputDelimited_3", true);
			end_Hash.put("tFileInputDelimited_3", System.currentTimeMillis());

			/**
			 * [tFileInputDelimited_3 end ] stop
			 */

			/**
			 * [tAdvancedHash_row5 end ] start
			 */

			currentComponent = "tAdvancedHash_row5";

			tHash_Lookup_row5.endPut();

			ok_Hash.put("tAdvancedHash_row5", true);
			end_Hash.put("tAdvancedHash_row5", System.currentTimeMillis());

			/**
			 * [tAdvancedHash_row5 end ] stop
			 */

		} catch (Exception e) {

			throw new TalendException(e, currentComponent, globalMap);

		}

		globalMap.put("tFileInputDelimited_3_SUBPROCESS_STATE", 1);
	}

	public boolean watch = false;
	public int portStats = 3334;
	public int portTraces = 4334;
	public String clientHost;
	public String defaultClientHost = "localhost";
	public String contextStr = "Default";
	public String pid = "0";
	public String rootPid = null;
	public String fatherPid = null;
	public long startTime = 0;
	public boolean isChildJob = false;

	private ThreadLocal threadLocal = new ThreadLocal();
	{
		java.util.Map threadRunResultMap = new java.util.HashMap();
		threadRunResultMap.put("errorCode", null);
		threadRunResultMap.put("status", "");
		threadLocal.set(threadRunResultMap);
	}

	private java.util.Properties context_param = new java.util.Properties();

	public String status = "";

	public static void main(String[] args) {
		final Import_transmaster Import_transmasterClass = new Import_transmaster();

		int exitCode = Import_transmasterClass.runJobInTOS(args);

		System.exit(exitCode);
	}

	public String[][] runJob(String[] args) {

		int exitCode = runJobInTOS(args);
		String[][] bufferValue = new String[][] { { Integer.toString(exitCode) } };

		return bufferValue;
	}

	private int runJobInTOS(String[] args) {

		String lastStr = "";
		for (String arg : args) {
			if (arg.equalsIgnoreCase("--context_param")) {
				lastStr = arg;
			} else if (lastStr.equals("")) {
				evalParam(arg);
			} else {
				evalParam(lastStr + " " + arg);
				lastStr = "";
			}
		}

		if (clientHost == null) {
			clientHost = defaultClientHost;
		}

		if (pid == null || "0".equals(pid)) {
			pid = TalendString.getAsciiRandomString(6);
		}

		if (rootPid == null) {
			rootPid = pid;
		}
		if (fatherPid == null) {
			fatherPid = pid;
		} else {
			isChildJob = true;
		}

		try {
			java.io.InputStream inContext = Import_transmaster.class
					.getClassLoader()
					.getResourceAsStream(
							"danoneworld/import_transmaster_0_1/contexts/Default.properties");
			if (inContext != null) {
				defaultProps.load(inContext);
				inContext.close();
				context = new ContextProperties(defaultProps);
			}

			if (contextStr.compareTo("Default") != 0) {
				inContext = Import_transmaster.class.getClassLoader()
						.getResourceAsStream(
								"danoneworld/import_transmaster_0_1/contexts/"
										+ contextStr + ".properties");
				if (inContext != null) {
					context.load(inContext);
					inContext.close();
				}
			}

			if (!context_param.isEmpty()) {
				context.putAll(context_param);
			}

			context.BD = (String) context.getProperty("BD");

			context.Hote = (String) context.getProperty("Hote");

			context.Motdepasse = (String) context.getProperty("Motdepasse");

			context.Port = (String) context.getProperty("Port");

			context.SchemaOracle = (String) context.getProperty("SchemaOracle");

			context.Utilisateur = (String) context.getProperty("Utilisateur");

			context.IMPORTID = (String) context.getProperty("IMPORTID");

			context.Localcontext = (String) context.getProperty("Localcontext");

			context.tablefileinput = (String) context
					.getProperty("tablefileinput");

			context.tablefileinserted = (String) context
					.getProperty("tablefileinserted");

		} catch (java.io.IOException ie) {
			System.err.println("Could not load context " + contextStr);
			ie.printStackTrace();
		}

		long startUsedMemory = Runtime.getRuntime().totalMemory()
				- Runtime.getRuntime().freeMemory();
		long endUsedMemory = 0;
		long end = 0;

		startTime = System.currentTimeMillis();

		try {
			errorCode = null;
			tFileInputDelimited_1Process(globalMap);
			status = "end";
		} catch (TalendException e_tFileInputDelimited_1) {
			status = "failure";
			e_tFileInputDelimited_1.printStackTrace();
			globalMap.put("tFileInputDelimited_1_SUBPROCESS_STATE", -1);

		} finally {
		}

		end = System.currentTimeMillis();

		if (watch) {
			System.out.println((end - startTime) + " milliseconds");
		}

		endUsedMemory = Runtime.getRuntime().totalMemory()
				- Runtime.getRuntime().freeMemory();
		if (false) {
			System.out
					.println((endUsedMemory - startUsedMemory)
							+ " bytes memory increase when running : Import_transmaster");
		}

		if (errorCode == null) {
			return status != null && status.equals("failure") ? 1 : 0;
		} else {
			return errorCode.intValue();
		}
	}

	private void evalParam(String arg) {
		if (arg.startsWith("--watch")) {
			watch = true;
		} else if (arg.startsWith("--stat_port=")) {
			portStats = Integer.parseInt(arg.substring(12));
		} else if (arg.startsWith("--trace_port=")) {
			portTraces = Integer.parseInt(arg.substring(13));
		} else if (arg.startsWith("--client_host=")) {
			clientHost = arg.substring(14);
		} else if (arg.startsWith("--context=")) {
			contextStr = arg.substring(10);
		} else if (arg.startsWith("--father_pid=")) {
			fatherPid = arg.substring(13);
		} else if (arg.startsWith("--root_pid=")) {
			rootPid = arg.substring(11);
		} else if (arg.startsWith("--pid=")) {
			pid = arg.substring(6);
		} else if (arg.startsWith("--context_param")) {
			String keyValue = arg.substring(16);
			int index = -1;
			if (keyValue != null && (index = keyValue.indexOf('=')) > -1) {
				context_param.put(keyValue.substring(0, index), keyValue
						.substring(index + 1));
			}
		}

	}

	public Integer getErrorCode() {
		return errorCode;
	}

	public String getStatus() {
		return status;
	}
}
/************************************************************************************************
 * 201487 characters generated by Talend Open Studio on the 22 octobre 2010
 * 16:20:22 CEST
 ************************************************************************************************/

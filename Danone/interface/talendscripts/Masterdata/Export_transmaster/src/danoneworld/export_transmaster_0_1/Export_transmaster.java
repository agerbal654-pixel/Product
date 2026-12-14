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
package danoneworld.export_transmaster_0_1;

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
 * Job: Export_transmaster Purpose: <br>
 * Description: <br>
 * 
 * @author qzhou@splims.com
 * @version 3.1.3.r26090
 * @status
 */
public class Export_transmaster {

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
	private final String jobName = "Export_transmaster";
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
							m.invoke(Export_transmaster.this, new Object[] { e,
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

	public void tOracleInput_4_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tOracleInput_4", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tMap_1_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tMap_1", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tLogRow_2_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tLogRow_2", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tFileOutputDelimited_1_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tFileOutputDelimited_1", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tOracleInput_2_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tOracleInput_2", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tAdvancedHash_row1_error(Exception exception,
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		end_Hash.put("tAdvancedHash_row1", System.currentTimeMillis());
		tOracleInput_4_onSubJobError(exception, globalMap);
	}

	public void tFileInputDelimited_1_onSubJobError(Exception exception,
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

			tOracleInput_4Process(globalMap);

			/**
			 * [tContextLoad_1 end ] stop
			 */

		} catch (Exception e) {

			throw new TalendException(e, currentComponent, globalMap);

		}

		globalMap.put("tFileInputDelimited_1_SUBPROCESS_STATE", 1);
	}

	static class row2Struct implements
			routines.system.IPersistableRow<row2Struct> {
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
			final row2Struct other = (row2Struct) obj;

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

		public void copyDataTo(row2Struct other) {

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

		public void copyKeysDataTo(row2Struct other) {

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
		public int compareTo(row2Struct other) {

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

	static class out1Struct implements
			routines.system.IPersistableRow<out1Struct> {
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
			final out1Struct other = (out1Struct) obj;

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

		public void copyDataTo(out1Struct other) {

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

		public void copyKeysDataTo(out1Struct other) {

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
		public int compareTo(out1Struct other) {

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

	static class row3Struct implements
			routines.system.IPersistableRow<row3Struct> {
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
			tOracleInput_2Process(globalMap);

			row3Struct row3 = new row3Struct();
			out1Struct out1 = new out1Struct();
			out1Struct row2 = out1;

			/**
			 * [tFileOutputDelimited_1 begin ] start
			 */

			ok_Hash.put("tFileOutputDelimited_1", false);
			start_Hash
					.put("tFileOutputDelimited_1", System.currentTimeMillis());
			currentComponent = "tFileOutputDelimited_1";

			int tos_count_tFileOutputDelimited_1 = 0;

			String fileName_tFileOutputDelimited_1 = (new java.io.File(
					context.tablefileinserted + "/transmaster.csv"))
					.getAbsolutePath().replace("\\", "/");
			String fullName_tFileOutputDelimited_1 = null;
			String extension_tFileOutputDelimited_1 = null;
			String directory_tFileOutputDelimited_1 = null;
			if ((fileName_tFileOutputDelimited_1.indexOf("/") != -1)) {
				if (fileName_tFileOutputDelimited_1.lastIndexOf(".") < fileName_tFileOutputDelimited_1
						.lastIndexOf("/")) {
					fullName_tFileOutputDelimited_1 = fileName_tFileOutputDelimited_1;
					extension_tFileOutputDelimited_1 = "";
				} else {
					fullName_tFileOutputDelimited_1 = fileName_tFileOutputDelimited_1
							.substring(0, fileName_tFileOutputDelimited_1
									.lastIndexOf("."));
					extension_tFileOutputDelimited_1 = fileName_tFileOutputDelimited_1
							.substring(fileName_tFileOutputDelimited_1
									.lastIndexOf("."));
				}
				directory_tFileOutputDelimited_1 = fileName_tFileOutputDelimited_1
						.substring(0, fileName_tFileOutputDelimited_1
								.lastIndexOf("/"));
			} else {
				if (fileName_tFileOutputDelimited_1.lastIndexOf(".") != -1) {
					fullName_tFileOutputDelimited_1 = fileName_tFileOutputDelimited_1
							.substring(0, fileName_tFileOutputDelimited_1
									.lastIndexOf("."));
					extension_tFileOutputDelimited_1 = fileName_tFileOutputDelimited_1
							.substring(fileName_tFileOutputDelimited_1
									.lastIndexOf("."));
				} else {
					fullName_tFileOutputDelimited_1 = fileName_tFileOutputDelimited_1;
					extension_tFileOutputDelimited_1 = "";
				}
				directory_tFileOutputDelimited_1 = "";
			}

			int nb_line_tFileOutputDelimited_1 = 0;
			int splitEvery_tFileOutputDelimited_1 = 1000;
			int splitedFileNo_tFileOutputDelimited_1 = 0;
			int currentRow_tFileOutputDelimited_1 = 0;

			final String OUT_DELIM_tFileOutputDelimited_1 = /**
			 * Start field
			 * tFileOutputDelimited_1:FIELDSEPARATOR
			 */
			";"/** End field tFileOutputDelimited_1:FIELDSEPARATOR */
			;

			final String OUT_DELIM_ROWSEP_tFileOutputDelimited_1 = /**
			 * Start field
			 * tFileOutputDelimited_1:ROWSEPARATOR
			 */
			"\n"/** End field tFileOutputDelimited_1:ROWSEPARATOR */
			;

			// create directory only if not exists
			if (directory_tFileOutputDelimited_1 != null
					&& directory_tFileOutputDelimited_1.trim().length() != 0) {
				java.io.File dir_tFileOutputDelimited_1 = new java.io.File(
						directory_tFileOutputDelimited_1);
				if (!dir_tFileOutputDelimited_1.exists()) {
					dir_tFileOutputDelimited_1.mkdirs();
				}
			}

			// routines.system.Row
			java.io.Writer outtFileOutputDelimited_1 = new java.io.BufferedWriter(
					new java.io.OutputStreamWriter(
							new java.io.FileOutputStream(
									fileName_tFileOutputDelimited_1, false),
							"UTF-8"));
			java.io.File filetFileOutputDelimited_1 = new java.io.File(
					fileName_tFileOutputDelimited_1);

			if (filetFileOutputDelimited_1.length() == 0) {

				outtFileOutputDelimited_1.write("TEXTID");

				outtFileOutputDelimited_1
						.write(OUT_DELIM_tFileOutputDelimited_1);

				outtFileOutputDelimited_1.write("TEXTTYPE");

				outtFileOutputDelimited_1
						.write(OUT_DELIM_tFileOutputDelimited_1);

				outtFileOutputDelimited_1.write("SYSTEMFLAG");

				outtFileOutputDelimited_1
						.write(OUT_DELIM_tFileOutputDelimited_1);

				outtFileOutputDelimited_1.write("LOADPRIORITY");

				outtFileOutputDelimited_1
						.write(OUT_DELIM_tFileOutputDelimited_1);

				outtFileOutputDelimited_1.write("CREATEDT");

				outtFileOutputDelimited_1
						.write(OUT_DELIM_tFileOutputDelimited_1);

				outtFileOutputDelimited_1.write("CREATEBY");

				outtFileOutputDelimited_1
						.write(OUT_DELIM_tFileOutputDelimited_1);

				outtFileOutputDelimited_1.write("CREATETOOL");

				outtFileOutputDelimited_1
						.write(OUT_DELIM_tFileOutputDelimited_1);

				outtFileOutputDelimited_1.write("MODDT");

				outtFileOutputDelimited_1
						.write(OUT_DELIM_tFileOutputDelimited_1);

				outtFileOutputDelimited_1.write("MODBY");

				outtFileOutputDelimited_1
						.write(OUT_DELIM_tFileOutputDelimited_1);

				outtFileOutputDelimited_1.write("MODTOOL");

				outtFileOutputDelimited_1
						.write(OUT_DELIM_ROWSEP_tFileOutputDelimited_1);
			}

			/**
			 * [tFileOutputDelimited_1 begin ] stop
			 */

			/**
			 * [tLogRow_2 begin ] start
			 */

			ok_Hash.put("tLogRow_2", false);
			start_Hash.put("tLogRow_2", System.currentTimeMillis());
			currentComponent = "tLogRow_2";

			int tos_count_tLogRow_2 = 0;

			// /////////////////////

			final String OUTPUT_FIELD_SEPARATOR_tLogRow_2 = "|";
			java.io.PrintStream consoleOut_tLogRow_2 = null;

			StringBuilder sbHeader_tLogRow_2 = new StringBuilder();

			sbHeader_tLogRow_2.append("TEXTID");

			sbHeader_tLogRow_2.append("\t");

			sbHeader_tLogRow_2.append("TEXTTYPE");

			sbHeader_tLogRow_2.append("\t");

			sbHeader_tLogRow_2.append("SYSTEMFLAG");

			sbHeader_tLogRow_2.append("\t");

			sbHeader_tLogRow_2.append("LOADPRIORITY");

			sbHeader_tLogRow_2.append("\t");

			sbHeader_tLogRow_2.append("CREATEDT");

			sbHeader_tLogRow_2.append("\t");

			sbHeader_tLogRow_2.append("CREATEBY");

			sbHeader_tLogRow_2.append("\t");

			sbHeader_tLogRow_2.append("CREATETOOL");

			sbHeader_tLogRow_2.append("\t");

			sbHeader_tLogRow_2.append("MODDT");

			sbHeader_tLogRow_2.append("\t");

			sbHeader_tLogRow_2.append("MODBY");

			sbHeader_tLogRow_2.append("\t");

			sbHeader_tLogRow_2.append("MODTOOL");

			if (globalMap.get("tLogRow_CONSOLE") != null) {
				consoleOut_tLogRow_2 = (java.io.PrintStream) globalMap
						.get("tLogRow_CONSOLE");
			} else {
				consoleOut_tLogRow_2 = new java.io.PrintStream(
						new java.io.BufferedOutputStream(System.out));
				globalMap.put("tLogRow_CONSOLE", consoleOut_tLogRow_2);
			}

			consoleOut_tLogRow_2.println(sbHeader_tLogRow_2.toString());
			consoleOut_tLogRow_2.flush();

			int nb_line_tLogRow_2 = 0;

			// /////////////////////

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

			org.talend.designer.components.lookup.memory.AdvancedMemoryLookup<row1Struct> tHash_Lookup_row1 = (org.talend.designer.components.lookup.memory.AdvancedMemoryLookup<row1Struct>) ((org.talend.designer.components.lookup.memory.AdvancedMemoryLookup<row1Struct>) globalMap
					.get("tHash_Lookup_row1"));

			row1Struct row1HashKey = new row1Struct();
			row1Struct row1Default = new row1Struct();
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
					row3.TEXTID = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(1);
					if (tmpContent_tOracleInput_4 != null) {
						row3.TEXTID = tmpContent_tOracleInput_4;
					} else {
						row3.TEXTID = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 2) {
					row3.TEXTTYPE = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(2);
					if (tmpContent_tOracleInput_4 != null) {
						row3.TEXTTYPE = tmpContent_tOracleInput_4;
					} else {
						row3.TEXTTYPE = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 3) {
					row3.SYSTEMFLAG = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(3);
					if (tmpContent_tOracleInput_4 != null) {
						row3.SYSTEMFLAG = tmpContent_tOracleInput_4;
					} else {
						row3.SYSTEMFLAG = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 4) {
					row3.LOADPRIORITY = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(4);
					if (tmpContent_tOracleInput_4 != null) {
						row3.LOADPRIORITY = tmpContent_tOracleInput_4;
					} else {
						row3.LOADPRIORITY = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 5) {
					row3.CREATEDT = null;
				} else {

					if (rs_tOracleInput_4.getTimestamp(5) != null) {
						row3.CREATEDT = new java.util.Date(rs_tOracleInput_4
								.getTimestamp(5).getTime());
					} else {
						row3.CREATEDT = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 6) {
					row3.CREATEBY = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(6);
					if (tmpContent_tOracleInput_4 != null) {
						row3.CREATEBY = tmpContent_tOracleInput_4;
					} else {
						row3.CREATEBY = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 7) {
					row3.CREATETOOL = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(7);
					if (tmpContent_tOracleInput_4 != null) {
						row3.CREATETOOL = tmpContent_tOracleInput_4;
					} else {
						row3.CREATETOOL = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 8) {
					row3.MODDT = null;
				} else {

					if (rs_tOracleInput_4.getTimestamp(8) != null) {
						row3.MODDT = new java.util.Date(rs_tOracleInput_4
								.getTimestamp(8).getTime());
					} else {
						row3.MODDT = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 9) {
					row3.MODBY = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(9);
					if (tmpContent_tOracleInput_4 != null) {
						row3.MODBY = tmpContent_tOracleInput_4;
					} else {
						row3.MODBY = null;
					}

				}

				if (colQtyInRs_tOracleInput_4 < 10) {
					row3.MODTOOL = null;
				} else {

					tmpContent_tOracleInput_4 = rs_tOracleInput_4.getString(10);
					if (tmpContent_tOracleInput_4 != null) {
						row3.MODTOOL = tmpContent_tOracleInput_4;
					} else {
						row3.MODTOOL = null;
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
				 * [tMap_1 main ] start
				 */

				currentComponent = "tMap_1";

				boolean hasCasePrimitiveKeyWithNull_tMap_1 = false;

				// ###############################
				// # Input tables (lookups)
				boolean rejectedInnerJoin_tMap_1 = false;
				boolean mainRowRejected_tMap_1 = false;

				// /////////////////////////////////////////////
				// Starting Lookup Table "row1"
				// /////////////////////////////////////////////

				boolean forceLooprow1 = false;

				row1Struct row1ObjectFromLookup = null;

				if (!rejectedInnerJoin_tMap_1) { // G_TM_M_020

					hasCasePrimitiveKeyWithNull_tMap_1 = false;

					row1HashKey.SAPPHIREKEYID1 = row3.TEXTID;

					row1HashKey.hashCodeDirty = true;

					tHash_Lookup_row1.lookup(row1HashKey);

					if (!tHash_Lookup_row1.hasNext()) { // G_TM_M_090

						rejectedInnerJoin_tMap_1 = true;

					} // G_TM_M_090

				} // G_TM_M_020

				if (tHash_Lookup_row1.getCount(row1HashKey) > 1) { // G 071

					// System.out.println(
					// "WARNING: UNIQUE MATCH is configured for the lookup 'row1' and it contains more one result from keys :  row1.SAPPHIREKEYID1 = '"
					// + row1HashKey.SAPPHIREKEYID1 + "'");
				} // G 071

				row1Struct row1 = null;

				row1Struct fromLookup_row1 = null;
				row1 = row1Default;

				if (tHash_Lookup_row1.hasNext()) { // G 099

					fromLookup_row1 = tHash_Lookup_row1.next();

				} // G 099

				if (fromLookup_row1 != null) {
					row1 = fromLookup_row1;
				}

				// ###############################
				{ // start of Var scope

					// ###############################
					// # Vars tables
					// ###############################
					// ###############################
					// # Output tables

					out1 = null;

					if (!rejectedInnerJoin_tMap_1) {

						// # Output table : 'out1'
						// # Filter conditions
						if (

						row1.IMPORTID.equals(context.IMPORTID)

						) {
							out1_tmp.TEXTID = row3.TEXTID;
							out1_tmp.TEXTTYPE = row3.TEXTTYPE;
							out1_tmp.SYSTEMFLAG = row3.SYSTEMFLAG;
							out1_tmp.LOADPRIORITY = row3.LOADPRIORITY;
							out1_tmp.CREATEDT = row3.CREATEDT;
							out1_tmp.CREATEBY = row3.CREATEBY;
							out1_tmp.CREATETOOL = row3.CREATETOOL;
							out1_tmp.MODDT = row3.MODDT;
							out1_tmp.MODBY = row3.MODBY;
							out1_tmp.MODTOOL = row3.MODTOOL;
							out1 = out1_tmp;
						} // closing filter/reject
					} // closing inner join bracket (2)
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

					// /////////////////////

					StringBuilder strBuffer_tLogRow_2 = new StringBuilder();

					if (out1.TEXTID != null) { //              

						strBuffer_tLogRow_2.append(String.valueOf(out1.TEXTID));

					} //  			

					strBuffer_tLogRow_2.append("|");

					if (out1.TEXTTYPE != null) { //              

						strBuffer_tLogRow_2.append(String
								.valueOf(out1.TEXTTYPE));

					} //  			

					strBuffer_tLogRow_2.append("|");

					if (out1.SYSTEMFLAG != null) { //              

						strBuffer_tLogRow_2.append(String
								.valueOf(out1.SYSTEMFLAG));

					} //  			

					strBuffer_tLogRow_2.append("|");

					if (out1.LOADPRIORITY != null) { //              

						strBuffer_tLogRow_2.append(String
								.valueOf(out1.LOADPRIORITY));

					} //  			

					strBuffer_tLogRow_2.append("|");

					if (out1.CREATEDT != null) { //              

						strBuffer_tLogRow_2.append(String
								.valueOf(out1.CREATEDT));

					} //  			

					strBuffer_tLogRow_2.append("|");

					if (out1.CREATEBY != null) { //              

						strBuffer_tLogRow_2.append(String
								.valueOf(out1.CREATEBY));

					} //  			

					strBuffer_tLogRow_2.append("|");

					if (out1.CREATETOOL != null) { //              

						strBuffer_tLogRow_2.append(String
								.valueOf(out1.CREATETOOL));

					} //  			

					strBuffer_tLogRow_2.append("|");

					if (out1.MODDT != null) { //              

						strBuffer_tLogRow_2.append(String.valueOf(out1.MODDT));

					} //  			

					strBuffer_tLogRow_2.append("|");

					if (out1.MODBY != null) { //              

						strBuffer_tLogRow_2.append(String.valueOf(out1.MODBY));

					} //  			

					strBuffer_tLogRow_2.append("|");

					if (out1.MODTOOL != null) { //              

						strBuffer_tLogRow_2
								.append(String.valueOf(out1.MODTOOL));

					} //  			

					if (globalMap.get("tLogRow_CONSOLE") != null) {
						consoleOut_tLogRow_2 = (java.io.PrintStream) globalMap
								.get("tLogRow_CONSOLE");
					} else {
						consoleOut_tLogRow_2 = new java.io.PrintStream(
								new java.io.BufferedOutputStream(System.out));
						globalMap.put("tLogRow_CONSOLE", consoleOut_tLogRow_2);
					}

					consoleOut_tLogRow_2
							.println(strBuffer_tLogRow_2.toString());
					consoleOut_tLogRow_2.flush();
					nb_line_tLogRow_2++;
					// ////

					// ////

					// /////////////////////
					row2.TEXTID = out1.TEXTID;
					row2.TEXTTYPE = out1.TEXTTYPE;
					row2.SYSTEMFLAG = out1.SYSTEMFLAG;
					row2.LOADPRIORITY = out1.LOADPRIORITY;
					row2.CREATEDT = out1.CREATEDT;
					row2.CREATEBY = out1.CREATEBY;
					row2.CREATETOOL = out1.CREATETOOL;
					row2.MODDT = out1.MODDT;
					row2.MODBY = out1.MODBY;
					row2.MODTOOL = out1.MODTOOL;

					tos_count_tLogRow_2++;

					/**
					 * [tLogRow_2 main ] stop
					 */

					/**
					 * [tFileOutputDelimited_1 main ] start
					 */

					currentComponent = "tFileOutputDelimited_1";

					StringBuilder sb_tFileOutputDelimited_1 = new StringBuilder();

					if (row2.TEXTID != null) {

						sb_tFileOutputDelimited_1.append(

						row2.TEXTID

						);

					}

					sb_tFileOutputDelimited_1
							.append(OUT_DELIM_tFileOutputDelimited_1);

					if (row2.TEXTTYPE != null) {

						sb_tFileOutputDelimited_1.append(

						row2.TEXTTYPE

						);

					}

					sb_tFileOutputDelimited_1
							.append(OUT_DELIM_tFileOutputDelimited_1);

					if (row2.SYSTEMFLAG != null) {

						sb_tFileOutputDelimited_1.append(

						row2.SYSTEMFLAG

						);

					}

					sb_tFileOutputDelimited_1
							.append(OUT_DELIM_tFileOutputDelimited_1);

					if (row2.LOADPRIORITY != null) {

						sb_tFileOutputDelimited_1.append(

						row2.LOADPRIORITY

						);

					}

					sb_tFileOutputDelimited_1
							.append(OUT_DELIM_tFileOutputDelimited_1);

					if (row2.CREATEDT != null) {

						sb_tFileOutputDelimited_1.append(

						row2.CREATEDT

						);

					}

					sb_tFileOutputDelimited_1
							.append(OUT_DELIM_tFileOutputDelimited_1);

					if (row2.CREATEBY != null) {

						sb_tFileOutputDelimited_1.append(

						row2.CREATEBY

						);

					}

					sb_tFileOutputDelimited_1
							.append(OUT_DELIM_tFileOutputDelimited_1);

					if (row2.CREATETOOL != null) {

						sb_tFileOutputDelimited_1.append(

						row2.CREATETOOL

						);

					}

					sb_tFileOutputDelimited_1
							.append(OUT_DELIM_tFileOutputDelimited_1);

					if (row2.MODDT != null) {

						sb_tFileOutputDelimited_1.append(

						row2.MODDT

						);

					}

					sb_tFileOutputDelimited_1
							.append(OUT_DELIM_tFileOutputDelimited_1);

					if (row2.MODBY != null) {

						sb_tFileOutputDelimited_1.append(

						row2.MODBY

						);

					}

					sb_tFileOutputDelimited_1
							.append(OUT_DELIM_tFileOutputDelimited_1);

					if (row2.MODTOOL != null) {

						sb_tFileOutputDelimited_1.append(

						row2.MODTOOL

						);

					}

					sb_tFileOutputDelimited_1
							.append(OUT_DELIM_ROWSEP_tFileOutputDelimited_1);

					outtFileOutputDelimited_1.write(sb_tFileOutputDelimited_1
							.toString());

					nb_line_tFileOutputDelimited_1++;

					tos_count_tFileOutputDelimited_1++;

					/**
					 * [tFileOutputDelimited_1 main ] stop
					 */

				} // End of branch "out1"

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
			 * [tMap_1 end ] start
			 */

			currentComponent = "tMap_1";

			// ###############################
			// # Lookup hashes releasing
			if (tHash_Lookup_row1 != null) {
				tHash_Lookup_row1.endGet();
			}
			globalMap.remove("tHash_Lookup_row1");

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

			// ////
			// ////
			globalMap.put("tLogRow_2_NB_LINE", nb_line_tLogRow_2);

			// /////////////////////

			ok_Hash.put("tLogRow_2", true);
			end_Hash.put("tLogRow_2", System.currentTimeMillis());

			/**
			 * [tLogRow_2 end ] stop
			 */

			/**
			 * [tFileOutputDelimited_1 end ] start
			 */

			currentComponent = "tFileOutputDelimited_1";

			outtFileOutputDelimited_1.close();
			globalMap.put("tFileOutputDelimited_1_NB_LINE",
					nb_line_tFileOutputDelimited_1);

			ok_Hash.put("tFileOutputDelimited_1", true);
			end_Hash.put("tFileOutputDelimited_1", System.currentTimeMillis());

			/**
			 * [tFileOutputDelimited_1 end ] stop
			 */

		} catch (Exception e) {

			throw new TalendException(e, currentComponent, globalMap);

		}

		finally {
			// free memory for "tMap_1"
			globalMap.put("tHash_Lookup_row1", null);

		}

		globalMap.put("tOracleInput_4_SUBPROCESS_STATE", 1);
	}

	static class row1Struct implements
			routines.system.IPersistableComparableLookupRow<row1Struct> {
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
						+ ((this.SAPPHIREKEYID1 == null) ? 0
								: this.SAPPHIREKEYID1.hashCode());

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
			final row1Struct other = (row1Struct) obj;

			if (this.SAPPHIREKEYID1 == null) {
				if (other.SAPPHIREKEYID1 != null)
					return false;
			} else if (!this.SAPPHIREKEYID1.equals(other.SAPPHIREKEYID1))
				return false;

			return true;
		}

		public void copyDataTo(row1Struct other) {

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

		public void copyKeysDataTo(row1Struct other) {

			other.SAPPHIREKEYID1 = this.SAPPHIREKEYID1;

		}

		public void readKeysData(ObjectInputStream dis) {

			synchronized (commonByteArrayLock) {

				try {

					int length = 0;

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

				} catch (IOException e) {
					throw new RuntimeException(e);

				}

			}

		}

		public void writeKeysData(ObjectOutputStream dos) {
			try {

				// String

				if (this.SAPPHIREKEYID1 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SAPPHIREKEYID1.getBytes();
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
					this.U_UPLOADMDID = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.U_UPLOADMDID = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.UPLOADMDDESC = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.UPLOADMDDESC = new String(byteArray);
				}

				this.USERSEQUENCE = (BigDecimal) ois.readObject();

				this.AUDITSEQUENCE = (BigDecimal) ois.readObject();

				length = dis.readInt();
				if (length == -1) {
					this.AUDITDEFERFLAG = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.AUDITDEFERFLAG = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.TRACELOGID = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.TRACELOGID = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.TEMPLATEFLAG = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.TEMPLATEFLAG = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.NOTES = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.NOTES = new String(byteArray);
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

				length = dis.readInt();
				if (length == -1) {
					this.IMPORTID = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.IMPORTID = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.TABLEID = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.TABLEID = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.SAPPHIREKEYID2 = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.SAPPHIREKEYID2 = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.SAPPHIREKEYID3 = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.SAPPHIREKEYID3 = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.EXCELKEYID1 = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.EXCELKEYID1 = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.EXCELKEYID2 = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.EXCELKEYID2 = new String(byteArray);
				}

				length = dis.readInt();
				if (length == -1) {
					this.EXCELKEYID3 = null;
				} else {
					byte[] byteArray = new byte[length];
					dis.read(byteArray);
					this.EXCELKEYID3 = new String(byteArray);
				}

			} catch (IOException e) {
				throw new RuntimeException(e);

			} catch (ClassNotFoundException eCNFE) {
				throw new RuntimeException(eCNFE);

			}

		}

		/**
		 * Return a byte array which represents Values data.
		 */
		public void writeValuesData(DataOutputStream dos, ObjectOutputStream oos) {
			try {

				if (this.U_UPLOADMDID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.U_UPLOADMDID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.UPLOADMDDESC == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.UPLOADMDDESC.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				oos.writeObject(this.USERSEQUENCE);

				oos.writeObject(this.AUDITSEQUENCE);

				if (this.AUDITDEFERFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.AUDITDEFERFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.TRACELOGID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TRACELOGID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.TEMPLATEFLAG == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TEMPLATEFLAG.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.NOTES == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.NOTES.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.CREATEDT == null) {
					dos.writeByte(-1);
				} else {
					dos.writeByte(0);
					dos.writeLong(this.CREATEDT.getTime());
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
					dos.writeByte(-1);
				} else {
					dos.writeByte(0);
					dos.writeLong(this.MODDT.getTime());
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

				if (this.IMPORTID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.IMPORTID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.TABLEID == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.TABLEID.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.SAPPHIREKEYID2 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SAPPHIREKEYID2.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.SAPPHIREKEYID3 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.SAPPHIREKEYID3.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.EXCELKEYID1 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.EXCELKEYID1.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

				if (this.EXCELKEYID2 == null) {
					dos.writeInt(-1);
				} else {
					byte[] byteArray = this.EXCELKEYID2.getBytes();
					dos.writeInt(byteArray.length);
					dos.write(byteArray);
				}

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
		public int compareTo(row1Struct other) {

			int returnValue = -1;

			returnValue = checkNullsAndCompare(this.SAPPHIREKEYID1,
					other.SAPPHIREKEYID1);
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

	public void tOracleInput_2Process(
			final java.util.Map<String, Object> globalMap)
			throws TalendException {
		globalMap.put("tOracleInput_2_SUBPROCESS_STATE", 0);

		String currentComponent = "";

		try {

			row1Struct row1 = new row1Struct();

			/**
			 * [tAdvancedHash_row1 begin ] start
			 */

			ok_Hash.put("tAdvancedHash_row1", false);
			start_Hash.put("tAdvancedHash_row1", System.currentTimeMillis());
			currentComponent = "tAdvancedHash_row1";

			int tos_count_tAdvancedHash_row1 = 0;

			org.talend.designer.components.lookup.common.ICommonLookup.MATCHING_MODE matchingModeEnum_row1 = org.talend.designer.components.lookup.common.ICommonLookup.MATCHING_MODE.UNIQUE_MATCH;

			org.talend.designer.components.lookup.memory.AdvancedMemoryLookup<row1Struct> tHash_Lookup_row1 = org.talend.designer.components.lookup.memory.AdvancedMemoryLookup
					.<row1Struct> getLookup(matchingModeEnum_row1);

			globalMap.put("tHash_Lookup_row1", tHash_Lookup_row1);

			/**
			 * [tAdvancedHash_row1 begin ] stop
			 */

			/**
			 * [tOracleInput_2 begin ] start
			 */

			ok_Hash.put("tOracleInput_2", false);
			start_Hash.put("tOracleInput_2", System.currentTimeMillis());
			currentComponent = "tOracleInput_2";

			int tos_count_tOracleInput_2 = 0;

			int nb_line_tOracleInput_2 = 0;
			java.sql.Connection conn_tOracleInput_2 = null;

			java.lang.Class.forName("oracle.jdbc.driver.OracleDriver");

			String url_tOracleInput_2 = null;

			url_tOracleInput_2 = "jdbc:oracle:thin:@" + context.Hote + ":"
					+ context.Port + ":" + context.BD;

			String dbUser_tOracleInput_2 = context.Utilisateur;
			String dbPwd_tOracleInput_2 = context.Motdepasse;
			conn_tOracleInput_2 = java.sql.DriverManager.getConnection(
					url_tOracleInput_2, dbUser_tOracleInput_2,
					dbPwd_tOracleInput_2);

			java.sql.Statement stmt_tOracleInput_2 = conn_tOracleInput_2
					.createStatement();
			java.sql.ResultSet rs_tOracleInput_2 = stmt_tOracleInput_2
					.executeQuery("SELECT DANONE_DEV.U_UPLOADMD.U_UPLOADMDID, 		DANONE_DEV.U_UPLOADMD.UPLOADMDDESC, 		DANONE_DEV.U_UPLOADMD.USERSEQUENCE, 		DANONE_DEV.U_UPLOADMD.AUDITSEQUENCE, 		DANONE_DEV.U_UPLOADMD.AUDITDEFERFLAG, 		DANONE_DEV.U_UPLOADMD.TRACELOGID, 		DANONE_DEV.U_UPLOADMD.TEMPLATEFLAG, 		DANONE_DEV.U_UPLOADMD.NOTES, 		DANONE_DEV.U_UPLOADMD.CREATEDT, 		DANONE_DEV.U_UPLOADMD.CREATEBY, 		DANONE_DEV.U_UPLOADMD.CREATETOOL, 		DANONE_DEV.U_UPLOADMD.MODDT, 		DANONE_DEV.U_UPLOADMD.MODBY, 		DANONE_DEV.U_UPLOADMD.MODTOOL, 		DANONE_DEV.U_UPLOADMD.IMPORTID, 		DANONE_DEV.U_UPLOADMD.TABLEID, 		DANONE_DEV.U_UPLOADMD.SAPPHIREKEYID1, 		DANONE_DEV.U_UPLOADMD.SAPPHIREKEYID2, 		DANONE_DEV.U_UPLOADMD.SAPPHIREKEYID3, 		DANONE_DEV.U_UPLOADMD.EXCELKEYID1, 		DANONE_DEV.U_UPLOADMD.EXCELKEYID2, 		DANONE_DEV.U_UPLOADMD.EXCELKEYID3 FROM	DANONE_DEV.U_UPLOADMD");
			java.sql.ResultSetMetaData rsmd_tOracleInput_2 = rs_tOracleInput_2
					.getMetaData();
			int colQtyInRs_tOracleInput_2 = rsmd_tOracleInput_2
					.getColumnCount();
			globalMap
					.put(
							"tOracleInput_2_QUERY",
							"SELECT DANONE_DEV.U_UPLOADMD.U_UPLOADMDID, 		DANONE_DEV.U_UPLOADMD.UPLOADMDDESC, 		DANONE_DEV.U_UPLOADMD.USERSEQUENCE, 		DANONE_DEV.U_UPLOADMD.AUDITSEQUENCE, 		DANONE_DEV.U_UPLOADMD.AUDITDEFERFLAG, 		DANONE_DEV.U_UPLOADMD.TRACELOGID, 		DANONE_DEV.U_UPLOADMD.TEMPLATEFLAG, 		DANONE_DEV.U_UPLOADMD.NOTES, 		DANONE_DEV.U_UPLOADMD.CREATEDT, 		DANONE_DEV.U_UPLOADMD.CREATEBY, 		DANONE_DEV.U_UPLOADMD.CREATETOOL, 		DANONE_DEV.U_UPLOADMD.MODDT, 		DANONE_DEV.U_UPLOADMD.MODBY, 		DANONE_DEV.U_UPLOADMD.MODTOOL, 		DANONE_DEV.U_UPLOADMD.IMPORTID, 		DANONE_DEV.U_UPLOADMD.TABLEID, 		DANONE_DEV.U_UPLOADMD.SAPPHIREKEYID1, 		DANONE_DEV.U_UPLOADMD.SAPPHIREKEYID2, 		DANONE_DEV.U_UPLOADMD.SAPPHIREKEYID3, 		DANONE_DEV.U_UPLOADMD.EXCELKEYID1, 		DANONE_DEV.U_UPLOADMD.EXCELKEYID2, 		DANONE_DEV.U_UPLOADMD.EXCELKEYID3 FROM	DANONE_DEV.U_UPLOADMD");
			String tmpContent_tOracleInput_2 = null;
			byte[] tmpBytes_tOracleInput_2 = null;
			while (rs_tOracleInput_2.next()) {
				nb_line_tOracleInput_2++;
				if (colQtyInRs_tOracleInput_2 < 1) {
					row1.U_UPLOADMDID = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(1);
					if (tmpContent_tOracleInput_2 != null) {
						row1.U_UPLOADMDID = tmpContent_tOracleInput_2;
					} else {
						row1.U_UPLOADMDID = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 2) {
					row1.UPLOADMDDESC = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(2);
					if (tmpContent_tOracleInput_2 != null) {
						row1.UPLOADMDDESC = tmpContent_tOracleInput_2;
					} else {
						row1.UPLOADMDDESC = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 3) {
					row1.USERSEQUENCE = null;
				} else {

					if (rs_tOracleInput_2.getObject(3) != null) {
						row1.USERSEQUENCE = rs_tOracleInput_2.getBigDecimal(3);
					} else {

						row1.USERSEQUENCE = null;

					}

				}

				if (colQtyInRs_tOracleInput_2 < 4) {
					row1.AUDITSEQUENCE = null;
				} else {

					if (rs_tOracleInput_2.getObject(4) != null) {
						row1.AUDITSEQUENCE = rs_tOracleInput_2.getBigDecimal(4);
					} else {

						row1.AUDITSEQUENCE = null;

					}

				}

				if (colQtyInRs_tOracleInput_2 < 5) {
					row1.AUDITDEFERFLAG = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(5);
					if (tmpContent_tOracleInput_2 != null) {
						row1.AUDITDEFERFLAG = tmpContent_tOracleInput_2;
					} else {
						row1.AUDITDEFERFLAG = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 6) {
					row1.TRACELOGID = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(6);
					if (tmpContent_tOracleInput_2 != null) {
						row1.TRACELOGID = tmpContent_tOracleInput_2;
					} else {
						row1.TRACELOGID = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 7) {
					row1.TEMPLATEFLAG = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(7);
					if (tmpContent_tOracleInput_2 != null) {
						row1.TEMPLATEFLAG = tmpContent_tOracleInput_2;
					} else {
						row1.TEMPLATEFLAG = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 8) {
					row1.NOTES = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(8);
					if (tmpContent_tOracleInput_2 != null) {
						row1.NOTES = tmpContent_tOracleInput_2;
					} else {
						row1.NOTES = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 9) {
					row1.CREATEDT = null;
				} else {

					if (rs_tOracleInput_2.getTimestamp(9) != null) {
						row1.CREATEDT = new java.util.Date(rs_tOracleInput_2
								.getTimestamp(9).getTime());
					} else {
						row1.CREATEDT = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 10) {
					row1.CREATEBY = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(10);
					if (tmpContent_tOracleInput_2 != null) {
						row1.CREATEBY = tmpContent_tOracleInput_2;
					} else {
						row1.CREATEBY = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 11) {
					row1.CREATETOOL = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(11);
					if (tmpContent_tOracleInput_2 != null) {
						row1.CREATETOOL = tmpContent_tOracleInput_2;
					} else {
						row1.CREATETOOL = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 12) {
					row1.MODDT = null;
				} else {

					if (rs_tOracleInput_2.getTimestamp(12) != null) {
						row1.MODDT = new java.util.Date(rs_tOracleInput_2
								.getTimestamp(12).getTime());
					} else {
						row1.MODDT = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 13) {
					row1.MODBY = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(13);
					if (tmpContent_tOracleInput_2 != null) {
						row1.MODBY = tmpContent_tOracleInput_2;
					} else {
						row1.MODBY = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 14) {
					row1.MODTOOL = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(14);
					if (tmpContent_tOracleInput_2 != null) {
						row1.MODTOOL = tmpContent_tOracleInput_2;
					} else {
						row1.MODTOOL = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 15) {
					row1.IMPORTID = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(15);
					if (tmpContent_tOracleInput_2 != null) {
						row1.IMPORTID = tmpContent_tOracleInput_2;
					} else {
						row1.IMPORTID = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 16) {
					row1.TABLEID = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(16);
					if (tmpContent_tOracleInput_2 != null) {
						row1.TABLEID = tmpContent_tOracleInput_2;
					} else {
						row1.TABLEID = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 17) {
					row1.SAPPHIREKEYID1 = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(17);
					if (tmpContent_tOracleInput_2 != null) {
						row1.SAPPHIREKEYID1 = tmpContent_tOracleInput_2;
					} else {
						row1.SAPPHIREKEYID1 = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 18) {
					row1.SAPPHIREKEYID2 = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(18);
					if (tmpContent_tOracleInput_2 != null) {
						row1.SAPPHIREKEYID2 = tmpContent_tOracleInput_2;
					} else {
						row1.SAPPHIREKEYID2 = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 19) {
					row1.SAPPHIREKEYID3 = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(19);
					if (tmpContent_tOracleInput_2 != null) {
						row1.SAPPHIREKEYID3 = tmpContent_tOracleInput_2;
					} else {
						row1.SAPPHIREKEYID3 = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 20) {
					row1.EXCELKEYID1 = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(20);
					if (tmpContent_tOracleInput_2 != null) {
						row1.EXCELKEYID1 = tmpContent_tOracleInput_2;
					} else {
						row1.EXCELKEYID1 = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 21) {
					row1.EXCELKEYID2 = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(21);
					if (tmpContent_tOracleInput_2 != null) {
						row1.EXCELKEYID2 = tmpContent_tOracleInput_2;
					} else {
						row1.EXCELKEYID2 = null;
					}

				}

				if (colQtyInRs_tOracleInput_2 < 22) {
					row1.EXCELKEYID3 = null;
				} else {

					tmpContent_tOracleInput_2 = rs_tOracleInput_2.getString(22);
					if (tmpContent_tOracleInput_2 != null) {
						row1.EXCELKEYID3 = tmpContent_tOracleInput_2;
					} else {
						row1.EXCELKEYID3 = null;
					}

				}

				/**
				 * [tOracleInput_2 begin ] stop
				 */
				/**
				 * [tOracleInput_2 main ] start
				 */

				currentComponent = "tOracleInput_2";

				tos_count_tOracleInput_2++;

				/**
				 * [tOracleInput_2 main ] stop
				 */

				/**
				 * [tAdvancedHash_row1 main ] start
				 */

				currentComponent = "tAdvancedHash_row1";

				row1Struct row1_HashRow = new row1Struct();

				row1_HashRow.U_UPLOADMDID = row1.U_UPLOADMDID;

				row1_HashRow.UPLOADMDDESC = row1.UPLOADMDDESC;

				row1_HashRow.USERSEQUENCE = row1.USERSEQUENCE;

				row1_HashRow.AUDITSEQUENCE = row1.AUDITSEQUENCE;

				row1_HashRow.AUDITDEFERFLAG = row1.AUDITDEFERFLAG;

				row1_HashRow.TRACELOGID = row1.TRACELOGID;

				row1_HashRow.TEMPLATEFLAG = row1.TEMPLATEFLAG;

				row1_HashRow.NOTES = row1.NOTES;

				row1_HashRow.CREATEDT = row1.CREATEDT;

				row1_HashRow.CREATEBY = row1.CREATEBY;

				row1_HashRow.CREATETOOL = row1.CREATETOOL;

				row1_HashRow.MODDT = row1.MODDT;

				row1_HashRow.MODBY = row1.MODBY;

				row1_HashRow.MODTOOL = row1.MODTOOL;

				row1_HashRow.IMPORTID = row1.IMPORTID;

				row1_HashRow.TABLEID = row1.TABLEID;

				row1_HashRow.SAPPHIREKEYID1 = row1.SAPPHIREKEYID1;

				row1_HashRow.SAPPHIREKEYID2 = row1.SAPPHIREKEYID2;

				row1_HashRow.SAPPHIREKEYID3 = row1.SAPPHIREKEYID3;

				row1_HashRow.EXCELKEYID1 = row1.EXCELKEYID1;

				row1_HashRow.EXCELKEYID2 = row1.EXCELKEYID2;

				row1_HashRow.EXCELKEYID3 = row1.EXCELKEYID3;

				tHash_Lookup_row1.put(row1_HashRow);

				tos_count_tAdvancedHash_row1++;

				/**
				 * [tAdvancedHash_row1 main ] stop
				 */

				/**
				 * [tOracleInput_2 end ] start
				 */

				currentComponent = "tOracleInput_2";

			}
			stmt_tOracleInput_2.close();

			conn_tOracleInput_2.close();

			globalMap.put("tOracleInput_2_NB_LINE", nb_line_tOracleInput_2);

			ok_Hash.put("tOracleInput_2", true);
			end_Hash.put("tOracleInput_2", System.currentTimeMillis());

			/**
			 * [tOracleInput_2 end ] stop
			 */

			/**
			 * [tAdvancedHash_row1 end ] start
			 */

			currentComponent = "tAdvancedHash_row1";

			tHash_Lookup_row1.endPut();

			ok_Hash.put("tAdvancedHash_row1", true);
			end_Hash.put("tAdvancedHash_row1", System.currentTimeMillis());

			/**
			 * [tAdvancedHash_row1 end ] stop
			 */

		} catch (Exception e) {

			throw new TalendException(e, currentComponent, globalMap);

		}

		globalMap.put("tOracleInput_2_SUBPROCESS_STATE", 1);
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
		final Export_transmaster Export_transmasterClass = new Export_transmaster();

		int exitCode = Export_transmasterClass.runJobInTOS(args);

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
			java.io.InputStream inContext = Export_transmaster.class
					.getClassLoader()
					.getResourceAsStream(
							"danoneworld/export_transmaster_0_1/contexts/Default.properties");
			if (inContext != null) {
				defaultProps.load(inContext);
				inContext.close();
				context = new ContextProperties(defaultProps);
			}

			if (contextStr.compareTo("Default") != 0) {
				inContext = Export_transmaster.class.getClassLoader()
						.getResourceAsStream(
								"danoneworld/export_transmaster_0_1/contexts/"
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
							+ " bytes memory increase when running : Export_transmaster");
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
 * 162657 characters generated by Talend Open Studio on the 22 octobre 2010
 * 16:20:19 CEST
 ************************************************************************************************/

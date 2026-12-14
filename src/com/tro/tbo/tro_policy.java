package com.tro.tbo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.documentum.fc.client.DfDocument;
import com.documentum.fc.client.DfQuery;
import com.documentum.fc.client.IDfCollection;
import com.documentum.fc.client.IDfQuery;
import com.documentum.fc.client.IDfSession;
import com.documentum.fc.common.DfException;
import com.documentum.fc.common.DfLogger;
import com.documentum.fc.common.IDfValue;

public class tro_policy extends DfDocument implements Itro_policy {

	private static final String REGISTER_TABLE = "dm_dbo.tro_policy_register";

	/** Attributes that are audited. Remove entries to track fewer. */
	private static final String[] TRACKED_ATTRS = { "first_name", "last_name", "address_line", "coverage", "end_date" };

	private static final int MAX_LEN = 255;

	@Override
	protected void doSave(boolean keepLock, String versionLabel, Object[] extendedArgs) throws DfException {

		// 1. Work out what changed BEFORE the save (after save, old values are gone)
		List<String[]> changes = new ArrayList<String[]>(); // {attr, old, new}

		if (isNew()) {
			for (String attr : TRACKED_ATTRS) {
				String nv = currentValue(attr);
				if (nv != null) {
					changes.add(new String[] { attr, null, nv });
				}
			}
		} else if (isDirty()) {
			Map<String, String> stored = loadStoredValues();
			for (String attr : TRACKED_ATTRS) {
				String ov = stored.get(attr);
				String nv = currentValue(attr);
				if (!safeEquals(ov, nv)) {
					changes.add(new String[] { attr, ov, nv });
				}
			}
		}

		// 2. Nothing to audit -> normal save
		if (changes.isEmpty()) {
			super.doSave(keepLock, versionLabel, extendedArgs);
			return;
		}

		// 3. Save + audit in one transaction
		IDfSession session = getSession();
		boolean ownTx = false;
		try {
			if (!session.isTransactionActive()) {
				session.beginTrans();
				ownTx = true;
			}

			super.doSave(keepLock, versionLabel, extendedArgs);

			String objId = getObjectId().getId(); // valid now, even for new objects
			String user = session.getLoginUserName();

			for (String[] c : changes) {
				insertRegisterRow(session, objId, c[0], c[1], c[2], user);
			}

			if (ownTx) {
				session.commitTrans();
			}
		} catch (DfException e) {
			abortQuietly(session, ownTx);
			DfLogger.error(this, "tro_policy audit failed, save rolled back", null, e);
			throw e;
		} catch (RuntimeException e) {
			abortQuietly(session, ownTx);
			throw e;
		}
	}

	// ---------------------------------------------------------------- helpers

	/** Current in-memory value of an attribute as string, null if empty. */
	public String currentValue(String attr) throws DfException {
		if (!hasAttr(attr)) {
			return null;
		}
		String v = getValue(attr).asString();
		return normalize(v);
	}

	/** Values currently committed in the repository for this object. */
	public Map<String, String> loadStoredValues() throws DfException {
		Map<String, String> map = new HashMap<String, String>();
		StringBuilder cols = new StringBuilder();
		for (int i = 0; i < TRACKED_ATTRS.length; i++) {
			if (i > 0)
				cols.append(", ");
			cols.append(TRACKED_ATTRS[i]);
		}
		String dql = "SELECT " + cols + " FROM tro_policy (ALL) WHERE r_object_id = '" + getObjectId().getId() + "'";

		IDfQuery q = new DfQuery();
		q.setDQL(dql);
		IDfCollection col = null;
		try {
			col = q.execute(getSession(), IDfQuery.DF_READ_QUERY);
			if (col.next()) {
				for (String attr : TRACKED_ATTRS) {
					IDfValue v = col.getValue(attr);
					map.put(attr, normalize(v == null ? null : v.asString()));
				}
			}
		} finally {
			if (col != null)
				col.close();
		}
		return map;
	}

	public void insertRegisterRow(IDfSession session, String objId, String attr, String oldVal, String newVal,
			String user) throws DfException {
		String dql = "INSERT INTO " + REGISTER_TABLE
				+ " (r_object_id_ref, attribute_name, old_value, new_value, changed_by, change_date)" + " VALUES ("
				+ lit(objId) + ", " + lit(attr) + ", " + lit(oldVal) + ", " + lit(newVal) + ", " + lit(user)
				+ ", DATE(NOW))";

		IDfQuery q = new DfQuery();
		q.setDQL(dql);
		IDfCollection col = null;
		try {
			col = q.execute(session, IDfQuery.DF_QUERY);
		} finally {
			if (col != null)
				col.close();
		}
	}

	/** DQL string literal or NULL. */
	private String lit(String s) {
		if (s == null)
			return "NULL";
		if (s.length() > MAX_LEN)
			s = s.substring(0, MAX_LEN);
		return "'" + s.replace("'", "''") + "'";
	}

	private String normalize(String s) {
		if (s == null)
			return null;
		s = s.trim();
		if (s.length() == 0 || "nulldate".equalsIgnoreCase(s))
			return null;
		return s;
	}

	private boolean safeEquals(String a, String b) {
		return (a == null) ? (b == null) : a.equals(b);
	}

	private void abortQuietly(IDfSession s, boolean ownTx) {
		try {
			if (ownTx && s.isTransactionActive())
				s.abortTrans();
		} catch (DfException ignore) {
		}
	}

	@Override
	public String getVendorString() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getVersion() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean isCompatible(String arg0) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean supportsFeature(String arg0) {
		// TODO Auto-generated method stub
		return false;
	}

}

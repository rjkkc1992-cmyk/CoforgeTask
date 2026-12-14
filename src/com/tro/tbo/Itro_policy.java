package com.tro.tbo;

import java.util.Map;

import com.documentum.fc.client.IDfBusinessObject;
import com.documentum.fc.client.IDfDocument;
import com.documentum.fc.client.IDfSession;
import com.documentum.fc.common.DfException;
import com.documentum.fc.common.IDfDynamicInheritance;

public interface Itro_policy extends IDfBusinessObject, IDfDocument, IDfDynamicInheritance {
	public String currentValue(String attr) throws DfException;

	public Map<String, String> loadStoredValues() throws DfException;

	public void insertRegisterRow(IDfSession session, String objId, String attr, String oldVal, String newVal,
			String user) throws DfException;

	public String getVendorString();

	public String getVersion();
}
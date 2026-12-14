package com.java.dev;


import com.documentum.com.DfClientX;
import com.documentum.com.IDfClientX;
import com.documentum.fc.client.*;
import com.documentum.fc.common.*;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;


import java.io.FileOutputStream;
import java.util.*;

public class TrainingDocumentExcelGenerator2 {

    public static void main(String[] args) throws DfException {
        String folderPath = args[0]; // Input folder path
        System.out.println("folder path is :"+folderPath);
        
        String excelFilePath = "TrainingDocuments1.xlsx";

        IDfSession session = null;
        try {
            session = connectToDocumentum();
            List<Map<String, String>> documents = fetchTrainingDocuments(session, folderPath);
            generateExcel(documents, excelFilePath);
        } catch (DfException e) {
            e.printStackTrace();
        } finally {
            if (session != null) {
                session.disconnect();
            }
        }
    }

    private static IDfSession connectToDocumentum() throws DfException {
    	IDfClientX cx = new DfClientX();
        IDfClient client = cx.getLocalClient();
        System.out.println(DfClient.getDFCVersion());
        IDfLoginInfo login = cx.getLoginInfo();
        login.setUser("dmadmin");
        login.setPassword("Ecmdctmcoe@July2024");

        IDfSessionManager sm = client.newSessionManager();
        sm.setIdentity("ecmdev_db", login);
        IDfSession session = sm.getSession("ecmdev_db");
        return session;
       
      
    }
    	private static IDfCollection executeQuery(String querystring, IDfSession idfSession) throws DfException {
    	IDfQuery query = new DfQuery(querystring) ;
    	IDfCollection collection = query. execute(idfSession,IDfQuery. DF_EXEC_QUERY) ;
    	return collection;
    	}
    	
    private  static List<Map<String, String>> fetchTrainingDocuments(IDfSession session, String folderPath) throws DfException {
        List<Map<String, String>> documents = new ArrayList<>();
        String query = "SELECT distinct object_name, r_creation_date, td_source, td_status, td_authors, td_authoring_date FROM training_document WHERE folder('/" + folderPath + "')";
        IDfCollection collection = executeQuery(query, session);
        System.out.println(query);
        
        try {
            while (collection.next()) {
                Map<String, String> document = new HashMap<>();
				
                //IDfSysObject sysobject = (IDfSysObject)session. getObject(new DfId(collection.getString("r_object_id")));
                System.out.println(collection.getString("object_name"));

                
                
                document.put("FileName", collection.getString("object_name"));
				document.put("CreationDate", collection.getString("r_creation_date"));
				document.put("Source", collection.getString("td_source"));
				document.put("Status", collection.getString("td_status"));
				document.put("Authors1", collection.getString("td_authors"));
				 // logic for multiple authors into a single comma-separated string
				StringBuilder authors = new StringBuilder();
//
				int count = collection.getValueCount("td_authors");
				System.out.println("count is"+count);
				for (int i = 0; i < count; i++) {
				    if (i > 0) {
				        authors.append(",");
				    }
				    authors.append(collection.getRepeatingString("td_authors", i));
				}

				String authorsStr = authors.toString();
				System.out.println("author string:"+authorsStr);
                
				document.put("Authors1", authorsStr);
//			
				document.put("AuthoringDate", collection.getString("td_authoring_date"));
				System.out.println(document);
				documents.add(document);
				
				
            }
        } finally {
            collection.close();
        }
        return documents;
    }

   

	@SuppressWarnings("resource")
	private static void generateExcel(List<Map<String, String>> documents, String excelFilePath) {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Training Documents");
        //System.out.println(documents);
        Row headerRow = sheet.createRow(0);
        String[] headers = {"File Name", "Creation Date", "Source", "Status", "Authors", "Authoring Date"};
        for (int i = 0; i < headers.length; i++) {
            headerRow.createCell(i).setCellValue(headers[i]);
        }

        int rowNum = 1;
        
        for (Map<String, String> document : documents) {
            Row row = sheet.createRow(rowNum++);
            System.out.println(document.get("FileName"));
            row.createCell(0).setCellValue(document.get("FileName"));
            row.createCell(1).setCellValue(document.get("CreationDate"));
            row.createCell(2).setCellValue(document.get("Source"));
            row.createCell(3).setCellValue(document.get("Status"));
            row.createCell(4).setCellValue(document.get("Authors1"));
            row.createCell(5).setCellValue(document.get("AuthoringDate"));
        }
      

        try (FileOutputStream fileOut = new FileOutputStream(excelFilePath)) {
            workbook.write(fileOut);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
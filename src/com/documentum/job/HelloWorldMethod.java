package com.documentum.job;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.util.Map;
//import com.documentum.mthdservlet.IDmMethod;

public class HelloWorldMethod {
	public void execute(@SuppressWarnings("rawtypes") Map parameters, OutputStream output) throws Exception {
        PrintWriter out = new PrintWriter(output, true);
        out.println("Hello World from Documentum");
        System.out.println("Hello World from Documentum");   // goes to the method server log
        out.flush();
    }
}

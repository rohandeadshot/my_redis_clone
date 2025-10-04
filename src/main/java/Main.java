import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import com.mrds.web.WebConnection;

public class Main {
	public static void main(String[] args) {
		// You can use print statements as follows for debugging, they'll be visible
		// when running tests.
//		System.out.println(Util.parseRESP("*1\r\n$4\r\nPING\r\n"));
		System.out.println("Logs from your program will appear here!");

		// Uncomment this block to pass the first stage
		ServerSocket serverSocket = null;
		Socket clientSocket = null;
		int port = 6379;
		try {
			serverSocket = new ServerSocket(port);
			// Since the tester restarts your program quite often, setting SO_REUSEADDR
			// ensures that we don't run into 'Address already in use' errors
			serverSocket.setReuseAddress(true);
			// Wait for connection from client.
//			clientSocket = serverSocket.accept();
//			String line; 
//			BufferedReader reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
//			while((line = reader.readLine()) != null) {
//				if(line.equalsIgnoreCase("ping")) {
//					OutputStream outStream = clientSocket.getOutputStream();
//		            outStream.write("+PONG\r\n".getBytes());
//				}
//			}
			
			new WebConnection().createConnection(serverSocket);
		} catch (IOException e) {
			System.out.println("IOException: " + e.getMessage());
		} finally {
			try {
				if (clientSocket != null) {
					clientSocket.close();
				}
			} catch (IOException e) {
				System.out.println("IOException: " + e.getMessage());
			}
		}
	}
}

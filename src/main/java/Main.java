import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.mrds.web.WebConnection;

public class Main {
	public static void main(String[] args) {
		// You can use print statements as follows for debugging, they'll be visible
		// when running tests.
		System.out.println("Logs from your program will appear here!");

		// Uncomment this block to pass the first stage
		ServerSocket serverSocket = null;
		int port = 6379;
		try {
			serverSocket = new ServerSocket(port);
			// Since the tester restarts your program quite often, setting SO_REUSEADDR
			// ensures that we don't run into 'Address already in use' errors
			serverSocket.setReuseAddress(true);
			// Wait for connection from client.
			new WebConnection().createConnection(serverSocket);
		} catch (IOException e) {
			System.out.println("IOException: " + e.getMessage());
		}
	}
}

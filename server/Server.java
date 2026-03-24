import java.net.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.io.*;
import java.util.concurrent.*;

public class Server {
    public static final int MAX_USERS = 30;
    public static final int PORT = 7777;
	public static final Path LOG_PATH = Paths.get("log.txt");

    public static void main(String[] args) throws IOException {

        // Create candidate pool from cmd
        String[] candidates = parseArgs(args);
        BallotBox ballotBox = new BallotBox(candidates);

        // Init socket and executor service
        ServerSocket serverSocket = bootServiceOnPort(PORT);
        ExecutorService fixedPool = Executors.newFixedThreadPool(MAX_USERS);

        // Run the Server continuously
        while (true) {
            try {
                // Accept attempted client connection
                Socket clientSocket = clientListener(serverSocket);

				// When client detected, submit it's request to executor
				fixedPool.submit(() -> {
					try {
						serveClient(clientSocket, ballotBox);
					} catch (IOException ioe) {
						ioe.printStackTrace();
					} finally {
					// Close once client request has been executed
						try {
							clientSocket.close();
						} catch (IOException ioe) {
							ioe.printStackTrace();
						}
					}
				});
            } catch (IOException ioe) {
                ioe.printStackTrace();
                break;
            }
        }
        // Attempt to gracefully shutdown after fail
        serverSocket.close();
        fixedPool.shutdown();
    }

    // Server Start Up Functions (ln17 - 23) ===================================

    public static String[] parseArgs(String[] args) {
    // Load args as voting options, if two or more are given

        if (args.length < 2) {
            System.err.println("Server.java: Requires 2 or more options");
            System.exit(1);
        }

        return args;
    }

    public static ServerSocket bootServiceOnPort(int port) throws IOException {
	// Creates a server socket on provided port

        try {
            ServerSocket serverSocket = new ServerSocket(port);
            // System.out.println("Server.java: listening on port " + port);
            return serverSocket;
        } catch (IOException ioe) {
            throw new IOException("Server.java: Service failed to boot");
        }
    }

	// Server Client Handling (ln28 - 50) =====================================

    public static Socket clientListener(ServerSocket serverSocket)
		throws IOException {
		// Listens for client connection, and returns valid client socket
		
        try {
            Socket detectedClient = serverSocket.accept();
            // System.out.println("Server.java: Client connected - " 
        	//  + detectedClient.getInetAddress().getHostAddress());
            return detectedClient;
        } catch (IOException ioe) {
            throw new IOException(
				"Server.java: client listener threw IOException"
			);
        }
    }

	public static void serveClient(Socket clientSocket, BallotBox ballotBox)
		throws IOException {
		// Serves client vote | list requests - logging successful ones

		// Get client in/out streams
		BufferedReader req = getClientOutputStream(clientSocket);
		PrintWriter ret = getClientInputStream(clientSocket);

		// Wait for client request
		String candidate = req.readLine();

		// Logs requests that will be successful
		if (ballotBox.isCandidate(candidate) || candidate.isEmpty()) {
			String clientIP = getClientIP(clientSocket);
			logRequest(clientIP, candidate);
		}

		String response = "";

		// Complete action and return response (i.e. success/fail/list)
		if (candidate.isEmpty()) {
		// If list command
			response = ballotBox.showPoll();
			ret.println(response);
		} else {
		// Otherwise vote
			response = ballotBox.castBallotFor(candidate);
			ret.println(response);
		}
	}

    public static PrintWriter getClientInputStream(Socket clientSocket)
		throws IOException {
		// PrintWriter getter for client input

        try {
            return new PrintWriter(clientSocket.getOutputStream(), true);
        } catch (IOException ioe) {
            throw new IOException("Server.java: input threw IOException");
        }
    }

    public static BufferedReader getClientOutputStream(Socket clientSocket)
		throws IOException {
		// BufferedReader getter for client output

        try {
            return new BufferedReader(
				new InputStreamReader(clientSocket.getInputStream())
			);
        } catch (IOException ioe) {
            throw new IOException("Server.java: output threw IOException");
        }
    }

	public static String getClientIP(Socket clientSocket) {
	// Client IP getter

		return clientSocket.getInetAddress().getHostAddress();
	}

	public static void logRequest(String clientIP, String candidate) {
	// Logs successful client requests to LOG_PATH file

		// Get and format date time
		LocalDateTime now = LocalDateTime.now();
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd|HH:mm:ss");

		String logEntry = now.format(formatter) 
			+ "|" + clientIP + "|" + (candidate.isEmpty() ? "list" : "vote");
		// Creates the log itself

		try { // to write log to file
			Files.write(LOG_PATH, (logEntry + System.lineSeparator()).getBytes(), 
				StandardOpenOption.CREATE, StandardOpenOption.APPEND);
		} catch (IOException e) {
			System.err.println("Failed to log request: " + e.getMessage());
		}
	}
}


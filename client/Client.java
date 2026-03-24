import java.io.*;
import java.net.*;

public class Client {
	public static final int PORT = 7777;
	public static final String VOTE_REQ = "vote";
	public static final String LIST_REQ = "list";
	public static final String LIST_RET = "\r";

	public static void main( String[] args ) throws IOException {

		// Validate user input from cmd
		String input = getValidRequest(args);

		// Send list | vote request if valid input
		// Note: vote <option> doesn't have to be valid
		if (input.equals(LIST_RET)) { list(); } 
		else                   { vote(input); }

		System.exit(0);
	}

	// Input validation (ln13) ================================================

	public static String getValidRequest(String[] args) {
    // Simplified and validated user input from the cmd

        if (args.length == 1 && args[0].equals(LIST_REQ)) {
		// List request

            return LIST_RET;

        } else if (args.length == 2 && args[0].equals(VOTE_REQ)) {
		// Vote request, return <option>

            return args[1];

        } else {
		// Invalid input, exit the program

            usageExit();
        }

        return "";
    }

	private static void usageExit() {
	// Exit, outputting correct usage

		System.err.println(
			"Client.java: Needs arguments - vote <option> | list"
		);
		System.exit(1);
	}

	// Valid commands (ln17 & 18) =============================================

	public static void vote(String candidate)
		throws UnknownHostException, IOException {
		// Sends a vote request to the server

		String serverOutput = sendToLocalhost(candidate);
		System.out.print(serverOutput);
		return;
	}

	public static void list()
		throws UnknownHostException,IOException {
		// Sends a list request to the server

		String serverOutput = sendToLocalhost(LIST_RET);
		System.out.print(serverOutput);
		return;
	}

	// Server Connection Handling (ln57 & 66) =================================

	private static String sendToLocalhost(String msg) throws IOException {
	// Sends String to localhost
	
		// Connect to server, creating request and return streams
		Socket server = connectToLocalhost(PORT);
		PrintWriter req = getServerInputStream(server);
		BufferedReader res = getServerOutputStream(server);

		// Send message and listen for response
		req.println(msg);
		StringBuilder returned = new StringBuilder();
		String line = "";
		while ((line = res.readLine()) != null) {
			returned.append(line).append("\n");
		}

		String response = returned.toString();

		// Close connection, return server response
		close(server, req, res);
		return response;
	}

	public static Socket connectToLocalhost(int port)
		throws UnknownHostException, IOException {
	    // Connects Client to local Server, using given port

		try { // to connect a socket to localhost @ port
			Socket socket = new Socket("localhost", port);
			return socket; // Return on successful connection
		} catch (UnknownHostException unkownHost) {
			throw new UnknownHostException(
				"Client.java: Unkown host at port - " + port
			);
		} catch (IOException ioe) {
			throw new IOException("Client.java: IO Exception");
		}
	}

	public static PrintWriter getServerInputStream(Socket socket)
		throws IOException {
		// Gets the output stream from local host (using sockets)

		try {
			return new PrintWriter(socket.getOutputStream(), true);
		} catch (IOException ioe) {
			throw new IOException("Client.java: PrintWriter threw IOException");
		}
	}

	public static BufferedReader getServerOutputStream(Socket socket)
		throws IOException {
		// Gets the input stream from local host (using sockets)

		try {
			return new BufferedReader(
				new InputStreamReader(socket.getInputStream())
			);
		} catch (IOException ioe) {
			throw new IOException("Client.java: BufferedReader threw IOException");
		}
	}

	public static void close(
		Socket socket, PrintWriter printWriter, BufferedReader bufferedReader
	) throws IOException {
	// Closes the standard set of connections client makes

		try {
		// Closing all conenctions in one go
			socket.close(); printWriter.close(); bufferedReader.close(); 
			return;
		} catch (IOException ioe) {
			throw new IOException("Client.java: Issue closing connections");
		}
	}
}
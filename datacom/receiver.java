import java.io.*;
import java.net.*;

public class receiver{
    public static void main(String[] args) {
        try {

            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Server is connected at port no: " + serverSocket.getLocalPort());
            System.out.println("Server is connecting...");
            System.out.println("waiting for the client");

            Socket clientSocket = serverSocket.accept();
            System.out.println("Client request is accepted at port no: " + clientSocket.getPort());

            System.out.println("Server's Communication Port: " + serverSocket.getLocalPort());
            DataInputStream in = new DataInputStream(clientSocket.getInputStream());

            String receivedData = in.readUTF();
            String generator = in.readUTF();
            System.out.println("Received Codeword: " + receivedData);

            String calculatedCRC = calculateCRC(receivedData.substring(
                    0, receivedData.length() - (generator.length() - 1)), generator);

            String receivedCRC = receivedData.substring(receivedData.length() - (generator.length() - 1));
            System.out.println("Calculated Remainder: " + calculatedCRC);

            if (calculatedCRC.equals(receivedCRC)) {
                System.out.println("No error detected in transmission.");
            } else {
                int possibleFixes = 0;
                String corrected = null;

                for (int i = 0; i < receivedData.length(); i++) {
                    StringBuilder flipped = new StringBuilder(receivedData);
                    char flippedBit = receivedData.charAt(i) == '0' ? '1' : '0';
                    flipped.setCharAt(i, flippedBit);

                    String newRemainder = calculateCRC(flipped.toString(), generator);
                    if (newRemainder.equals("0".repeat(generator.length() - 1))) {
                        corrected = flipped.toString();
                        possibleFixes++;
                    }
            }
	   if (possibleFixes == 1) {
                    System.out.println("Single-bit error corrected!");
                    System.out.println("Corrected Codeword: " + corrected);
                } else if (possibleFixes > 1) {
                    System.out.println("Multiple corrections possible — error is ambiguous.");
                } else {
                    System.out.println("No valid single-bit correction found. Error uncorrectable.");
                }
	}

            in.close();
            clientSocket.close();
            serverSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String calculateCRC(String data, String generator) {
        int k = generator.length();
        String appendedData = data + "0".repeat(k - 1);

        char[] dividend = appendedData.toCharArray();
        char[] divisor = generator.toCharArray();

        for (int i = 0; i <= dividend.length - divisor.length; i++) {
            if (dividend[i] == '1') {
                for (int j = 0; j < divisor.length; j++) {
                    dividend[i + j] = (dividend[i + j] == divisor[j]) ? '0' : '1';
                }
            }
        }

        return new String(dividend).substring(dividend.length - (k - 1));
    }
}
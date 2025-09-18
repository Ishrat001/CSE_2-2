import java.io.*;
import java.net.*;
import java.util.Random;
import java.util.Scanner;
import java.util.HashSet;


public class sender{
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localHost", 5000);
            System.out.println("Connected to the server Handshaking port 5000");
            System.out.println("Client's Communication Port: " + socket.getLocalPort());
            System.out.println("Client is Connected");

            DataOutputStream out = new DataOutputStream(socket.getOutputStream());
            Scanner scanner = new Scanner(System.in);

            System.out.print("Enter message: ");
            String message = scanner.nextLine();

            System.out.print("Enter generator polynomial: ");
            String generator = scanner.nextLine();
            scanner.close();

            String binaryData = stringToBinary(message);
            System.out.println("Converted binary Data: " + binaryData);
            
            String appendedData = appendZero(binaryData, generator);
            System.out.println("After appending zeros: " + appendedData);

            String crc = calculateCRC(appendedData, generator);
            System.out.println("CRC Remainder: " + crc);
            
            String codeword = binaryData + crc;
            System.out.println("crc added codeword: " + codeword);

            String corruptedCodeword = maybeFlipBit(codeword, 2);
            System.out.println("Transmitted codeword after possible bit flip: " + corruptedCodeword);

            out.writeUTF(corruptedCodeword);
            out.writeUTF(generator);

            out.close();
            socket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String stringToBinary(String input) {
        StringBuilder binary = new StringBuilder();
        for (char c : input.toCharArray()) {
            String binaryChar = String.format("%8s", Integer.toBinaryString(c)).replace(' ', '0');
            binary.append(binaryChar);
        }
        return binary.toString();
    }
 
    private static String appendZero(String data, String generator) {
        int k = generator.length();
        return data + "0".repeat(k - 1);
    }

    private static String calculateCRC(String data, String generator) {
        int k = generator.length();
        char[] dividend = data.toCharArray();
        char[] divisor = generator.toCharArray();

        for (int i = 0; i <= dividend.length - divisor.length; i++) {
            if (dividend[i] == '1') {
                for (int j = 0; j < divisor.length; j++) {
                    dividend[i + j] = (dividend[i + j] == divisor[j]) ? '0' : '1';
                }
            }
        }

        String remainder = new String(dividend).substring(dividend.length - (k - 1));
        return remainder;
    }

     private static String maybeFlipBit(String codeword, double threshold) {
        Random rand = new Random();
        double randomValue = rand.nextDouble() * 3; 
 
	StringBuilder sb = new StringBuilder(codeword);

        if (randomValue > threshold) {
            System.out.println("Random value " + randomValue + " > threshold " + threshold + ". Flipping a bit");

            int bitIndex = rand.nextInt(codeword.length());

            char bitToFlip = codeword.charAt(bitIndex);
            char flippedBit = (bitToFlip == '0') ? '1' : '0';
          
            sb.setCharAt(bitIndex, flippedBit);

            return sb.toString();
	}else if (randomValue > 1 && randomValue <= threshold) {
        System.out.println("Random value " + randomValue + ">1 and  <= threshold " + threshold + ". Flipping multiple bit");
        int numberOfBitsToFlip = 2 + rand.nextInt(Math.max(1, codeword.length() / 2));  
        HashSet<Integer> flippedIndices = new HashSet<>();

        while (flippedIndices.size() < numberOfBitsToFlip) {
            int index = rand.nextInt(codeword.length());
            if (!flippedIndices.contains(index)) {
                char bit = sb.charAt(index);
                sb.setCharAt(index, bit == '0' ? '1' : '0');
                flippedIndices.add(index);
            }
        }
	return sb.toString();

        } else {
            System.out.println("Random value " + randomValue + " <= 1 " + " No bit flip.");
            return codeword;
        }
    }
}
import java.io.*;
import java.net.*;

public class Client {
    public static void main(String[] args) throws IOException {
        Socket socket = new Socket("localhost", 5000);
        System.out.println("Connected to server");
        DataOutputStream out = new DataOutputStream(socket.getOutputStream());
        
        
        InputStream in1 = new FileInputStream("input1.txt");
        InputStream in2 = new FileInputStream("input2.txt");
        InputStream in3 = new FileInputStream("input3.txt");
        
        int frameNumber = 0;
        boolean moreData = true;
        
        while (moreData) {
            moreData = false;
            ByteArrayOutputStream frame = new ByteArrayOutputStream();
            
            
            if (in1.available() > 0) {
                frame.write(1); 
                frame.write(in1.read());
                moreData = true;
            }
            
            if (in2.available() > 0) {
                frame.write(2); 
                frame.write(in2.read());
                moreData = true;
            }
            
            if (in3.available() > 0) {
                frame.write(3); 
                frame.write(in3.read());
                moreData = true;
            }
            
            if (moreData) {
frameNumber++;
                System.out.println("Frame " + frameNumber);                out.write(frame.toByteArray());
            }
        }
        
        
        out.writeByte(0);
        
        
        socket.close();
        in1.close();
        in2.close();
        in3.close();
    }
}
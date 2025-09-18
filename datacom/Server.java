import java.io.*;
import java.net.*;

public class Server {
    public static void main(String[] args) throws IOException {
        ServerSocket ss = new ServerSocket(5000);
        System.out.println("Waiting for client...");
        Socket s = ss.accept();
        System.out.println("Client connected");
        
        
        BufferedInputStream in = new BufferedInputStream(s.getInputStream());
        
        
        FileOutputStream out1 = new FileOutputStream("output1.txt");
        FileOutputStream out2 = new FileOutputStream("output2.txt");
        FileOutputStream out3 = new FileOutputStream("output3.txt");
        
        System.out.println("Frame #\tStream ID\tData");
        System.out.println("--------------------------");
        
        int frameNumber = 1; // Start with frame 1
        boolean firstInFrame = true;
        
        while (true) {
            in.mark(2); // Mark before reading ID
            
            int id = in.read();
            if (id == -1 || id == 0) break; // End marker or EOF
            
            int data = in.read();
            if (data == -1) break;
            
            if (firstInFrame) {
                System.out.print(frameNumber + "\t" + id + "\t\t" + (char)data + "\n");
                firstInFrame = false;
            } else {
                System.out.print("\t" + id + "\t\t" + (char)data + "\n");
            }
            
            
            switch (id) {
                case 1: out1.write(data); break;
                case 2: out2.write(data); break;
                case 3: out3.write(data); break;
            }
            
           
            in.mark(2);
            int nextId = in.read();
            in.reset();
            
            
            if (nextId == 0 || nextId < id) {
                frameNumber++;
                firstInFrame = true;
            }
        }
        
        
        out1.close();
        out2.close();
        out3.close();
        s.close();
        ss.close();
    }
}
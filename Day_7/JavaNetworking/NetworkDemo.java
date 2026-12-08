import java.net.*;

public class NetworkDemo {
    public static void main(String[] args) {
        try {
            InetAddress local = InetAddress.getLocalHost();
            System.out.println("Java Networking Package");
            System.out.println("Local Host Name: " + local.getHostName());
            System.out.println("Local IP Address: " + local.getHostAddress());
        } catch (UnknownHostException e) {
            System.out.println(e);
        }
    }
}
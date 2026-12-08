import java.net.*;
import java.util.Date;

public class URLConnectionDemo {
    public static void main(String[] args) {
        try {
            URL url = new URL("https://www.example.com");
            URLConnection urlCon = url.openConnection();
            System.out.println("Content Type: " + urlCon.getContentType());
            System.out.println("Content Length: " + urlCon.getContentLength());
            System.out.println("Date: " + new Date(urlCon.getDate()));
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
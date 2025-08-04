package utilities;

import io.github.cdimascio.dotenv.Dotenv;
import jakarta.mail.*;
import jakarta.mail.search.SearchTerm;
import jakarta.mail.search.SubjectTerm;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class HandleGmailI {

    // CONFIGURATION
    Dotenv dotenv = Dotenv.load();
    final String host = "imap.gmail.com";
    final String username = dotenv.get("GMAIL_USERNAME");
    final String appPassword = dotenv.get("GMAIL_APP_PASSWORD");



    public Document getLatestEmailDocFromInbox(String subject) throws MessagingException, IOException {
        // Set Server Properties ---
        Properties props = new Properties();
        props.put("mail.store.protocol", "imaps");
        props.put("mail.imaps.host", host);
        props.put("mail.imaps.port", "993");
        props.put("mail.imaps.ssl.enable", "true");

        // Connect to the Gmail Store
        Session session = Session.getDefaultInstance(props);
        Store store = session.getStore("imaps");
        store.connect(host, username, appPassword);

        // Open the Inbox and Search
        Folder inbox = store.getFolder("INBOX");
        inbox.open(Folder.READ_ONLY);

        SearchTerm searchTerm = new SubjectTerm(subject);
        Message[] messages = inbox.search(searchTerm);

        if (messages.length == 0) {
            System.out.println("No emails found with subject: " + subject);
            return null;
        }

        // Get the Latest Email
        Message latestMessage = messages[messages.length - 1];
        System.out.println("Validating email with subject: " + latestMessage.getSubject());
        System.out.println("Email Received on: " + latestMessage.getSentDate() + "\n");

        String htmlContent = getHtmlContent(latestMessage);

        if (htmlContent == null) {
            System.out.println("Could not extract HTML content from the email.");
            return null;
        }

        Document doc = Jsoup.parse(htmlContent);
        inbox.close(false);
        store.close();

        return doc;
    }



    public String getBodyText(Document doc) throws MessagingException, IOException {

        // Collect All Text from the Body
        String bodyText = doc.text();
        System.out.println("==================== Actual EMAIL TEXT ====================");
        System.out.println(bodyText);
        System.out.println("==========================================================\n");
        return  bodyText;
    }

    public List<String> getUrls(Document doc) throws MessagingException, IOException {

        Elements links = doc.select("a[href]");
        List<String> urls = new ArrayList<String>();
        for (Element link : links) {
            urls.add(link.absUrl("href"));
        }
        return urls;
    }


    private static String getHtmlContent(Part p) throws MessagingException, IOException {
        if (p.isMimeType("text/html")) {
            return (String) p.getContent();
        }

        if (p.isMimeType("multipart/*")) {
            Multipart mp = (Multipart) p.getContent();
            for (int i = 0; i < mp.getCount(); i++) {
                String html = getHtmlContent(mp.getBodyPart(i));
                if (html != null) {
                    return html;
                }
            }
        }
        return null;
    }

    public static boolean checkUrlStatus(String urlString) {
        if (urlString == null || !urlString.startsWith("http")) {
            System.out.println("⚪ SKIPPED (non-HTTP URL): " + urlString);
            return false;
        }

        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(new URI(urlString))
                    .method("HEAD", HttpRequest.BodyPublishers.noBody())
                    .timeout(Duration.ofSeconds(10))
                    .build();

            HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());
            int statusCode = response.statusCode();

            if (statusCode >= 200 && statusCode < 400) {
                System.out.println("✅ OK (" + statusCode + "): " + urlString);
                return true;
            } else {
                System.out.println("❌ BROKEN (" + statusCode + "): " + urlString);
                return false;
            }
        } catch (Exception e) {
            System.err.println("❌ ERROR checking URL " + urlString + ": " + e.getClass().getSimpleName());
            return false;
        }
    }

}

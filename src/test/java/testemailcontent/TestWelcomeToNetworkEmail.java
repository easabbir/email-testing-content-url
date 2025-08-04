package testemailcontent;


import email.WelcomeToNetwork;
import jakarta.mail.MessagingException;
import org.jsoup.nodes.Document;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import utilities.HandleGmailI;

import java.io.IOException;
import java.util.List;

import static utilities.HandleGmailI.checkUrlStatus;

public class TestWelcomeToNetworkEmail {
    HandleGmailI gmail = new HandleGmailI();
    WelcomeToNetwork welcomeToNetwork = new WelcomeToNetwork();
    Document doc;
    Document doc2;

    @BeforeClass
    public void setup() throws MessagingException, IOException {
       // doc = gmail.getLatestEmailDocFromInbox(welcomeToNetwork.emailSubject);
        doc2 = gmail.getLatestEmailDocFromInbox(welcomeToNetwork.EmailSubjectText);
    }


    @Test(enabled = false)
    public void testEmailBodyText() throws MessagingException, IOException {
        String bodyText = gmail.getBodyText(doc);
        Assert.assertTrue(bodyText.contains(welcomeToNetwork.emailText));
    }

    @Test(enabled = false)
    public void testEmailBodyUrls() throws MessagingException, IOException {
        List<String> urls = gmail.getUrls(doc);
        urls.removeIf(s -> s.startsWith("mailto:"));
        SoftAssert softAssert = new SoftAssert();
        if (urls.isEmpty()) {
            System.out.println("No URLs found in the email body.");
        } else {
            for (String url: urls){
                softAssert.assertTrue(checkUrlStatus(url), "The broken url is [" + url +"]");
            }
        }
        softAssert.assertAll();
    }

    @Test
    public void  testEmailBodyText2() throws MessagingException, IOException {
        String bodyText = gmail.getBodyText(doc2);
        Assert.assertTrue(bodyText.contains(welcomeToNetwork.EmailBodyText));
    }

    @Test
    public void testEmailBodyUrls2() throws MessagingException, IOException {
        List<String> urls = gmail.getUrls(doc2);
        urls.removeIf(s -> s.startsWith("mailto:"));
        SoftAssert softAssert = new SoftAssert();
        if (urls.isEmpty()) {
            System.out.println("No URLs found in the email body.");
        } else {
            for (String url: urls){
                softAssert.assertTrue(checkUrlStatus(url), "The broken url is [" + url +"]");
            }
        }
        softAssert.assertAll();
    }

}

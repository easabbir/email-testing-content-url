# Gmail Inbox Automation Test

This Java application automates reading your Gmail inbox. It connects to your account, finds the latest email with a specific subject, extracts all text and URLs from its body, and checks if the URLs are broken.

It uses the JavaMail API and requires a secure App Password for authentication.

***

## Prerequisites

* **Java Development Kit (JDK):** Version 11 or newer.
* **Maven:** To manage project dependencies.
* **A Google Account:** With 2-Step Verification enabled.

***

## Setup Instructions

Follow these two steps to configure the application.

### Step 1: Get a Google App Password

To connect securely, you need to generate a special password for this application.

1.  Go to your **[Google Account](https://myaccount.google.com/)**.
2.  Navigate to the **Security** tab on the left.
3.  Under "How you sign in to Google," click on **2-Step Verification**. You must enable it if you haven't already.
4.  Once enabled, go to the **[App Passwords](https://myaccount.google.com/apppasswords)** page. You may need to sign in again.
5.  Under "Select app," choose **Other (Custom name)**.
6.  Give it an App name like `My Java Mail App` and click **Generate**.
7.  Google will provide a **16-digit password**. Copy this password immediately. You will use it in the `.env` file in the next step.

> **Note:** Treat this password like your regular password. Do not share it or commit it to version control.

### Step 2: Create the `.env` Configuration File

This file stores your credentials securely outside of the source code.

1.  In the root directory of your project (the same level as your `pom.xml`), create a new file named exactly `.env`.
2.  Add your configuration details to it like this, pasting the App Password you just generated:

```env
# Gmail Configuration
GMAIL_USERNAME="your-email@gmail.com"
GMAIL_APP_PASSWORD="xxxx-xxxx-xxxx-xxxx"
```
## Running the Application
Once the setup is complete, you can run the test method in the TestWelcomeToNetworkEmail.java file. 
The application will use the credentials from your .env file to connect to your inbox and begin processing.
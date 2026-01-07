import smtplib
from email.mime.text import MIMEText
from email.mime.multipart import MIMEMultipart
import os
import logging

# Configure Logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# CONFIGURATION
# This Python implementation replaces the PHPMailer library.
# It uses the standard 'smtplib' library which is built into Python.

# HOST: Configurable with fallback to Gmail
SMTP_SERVER = os.getenv("SMTP_SERVER", "smtp.gmail.com")
# PORT: Configurable with fallback to Gmail default (587)
SMTP_PORT = int(os.getenv("SMTP_PORT", 587))

# CREDENTIALS
# Priority: Environment Variables -> Hardcoded (Fallback)
SENDER_EMAIL = os.getenv("SMTP_EMAIL", "gousebasha199189@gmail.com")
SENDER_PASSWORD = os.getenv("SMTP_PASSWORD", "xfsf onxg lnoi nwyl")

def send_otp_email(to_email: str, otp: str):
    """
    Sends an OTP email to the specified recipient using Gmail SMTP.
    """
    try:
        subject = "Your Password Reset OTP"
        body = f"""
        <html>
            <body>
                <h2>Password Reset Request</h2>
                <p>Your One-Time Password (OTP) to reset your password is:</p>
                <h1 style="color: #4CAF50;">{otp}</h1>
                <p>This OTP is valid for 10 minutes (or until used).</p>
                <p>If you did not request this, please ignore this email.</p>
            </body>
        </html>
        """

        msg = MIMEMultipart()
        from email.utils import formataddr
        msg['From'] = formataddr(("GCode Support", SENDER_EMAIL))
        msg['To'] = to_email
        msg['Subject'] = subject
        msg.attach(MIMEText(body, 'html'))

        # Connect to server
        logger.info(f"Connecting to SMTP server {SMTP_SERVER}:{SMTP_PORT}...")
        server = smtplib.SMTP(SMTP_SERVER, SMTP_PORT)
        server.starttls()
        
        try:
            logger.info(f"Attempting to login as {SENDER_EMAIL}...")
            server.login(SENDER_EMAIL, SENDER_PASSWORD.replace(" ", ""))
        except smtplib.SMTPAuthenticationError as e:
            logger.error(f"SMTP Authentication Error: {e}")
            logger.error("POSSIBLE CAUSE: You are using a regular password but 2FA is enabled, or 'Less Secure Apps' is disabled.")
            logger.error("SOLUTION: Use an App Password. Go to Google Account > Security > 2-Step Verification > App Passwords.")
            return False

        # Send email
        text = msg.as_string()
        server.sendmail(SENDER_EMAIL, to_email, text)
        server.quit()
        
        logger.info(f"OTP sent successfully to {to_email}")
        return True

    except Exception as e:
        logger.exception(f"Failed to send email: {e}")
        return False

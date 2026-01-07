
import sys
import os

# Add the parent directory to sys.path so we can import app
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from app.core.email_utils import send_otp_email

# Use the sender email as the recipient for testing
recipient = "muzzushaik1619@gmail.com" 
# Or if you want to hardcode another one for testing:
# recipient = "your_actual_email@gmail.com" 

print(f"Attempting to send test email to {recipient}...")
success = send_otp_email(recipient, "1234")

if success:
    print("Email sent successfully!")
else:
    print("Email sending failed.")

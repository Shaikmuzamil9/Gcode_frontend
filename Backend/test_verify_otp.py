
import requests
import json
import sys

# URL of the verify-otp endpoint
URL = "http://localhost:5000/api/auth/verify-otp"

def test_verify():
    # Test Data - assuming this pair fails based on user report
    # We use a likely email and a dummy or previously seen OTP
    data = {
        "email": "muzzushaik1619@gmail.com", 
        "otp": "5729" 
    }
    
    # NOTE: The user's new email is "muzzushaik1619@gmail.com" from the screenshot?
    # Wait, the screenshot showed "gousebasha199189@gmail.com" as SENDER.
    # The RECIPIENT (User) is "muzzushaik1619@gmail.com".
    # So we should test verification for "muzzushaik1619@gmail.com".
    
    try:
        print(f"Sending request to {URL} with data: {data}")
        response = requests.post(URL, json=data)
        
        print(f"Status Code: {response.status_code}")
        print(f"Response Body: {response.text}")
        
    except Exception as e:
        print(f"Request failed: {e}")

if __name__ == "__main__":
    test_verify()

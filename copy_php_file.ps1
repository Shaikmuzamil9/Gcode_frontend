# Script to copy updated PHP file to backend
Copy-Item "c:\Users\akshi\AndroidStudioProjects\Gcode\upload_image_updated.php" "c:\xampp\htdocs\gcode_api\images\upload_image.php" -Force
Write-Host "✓ Updated upload_image.php successfully!" -ForegroundColor Green
Write-Host ""
Write-Host "Backend file has been updated with logging." -ForegroundColor Cyan
Write-Host "Debug logs will be written to: c:\xampp\htdocs\gcode_api\debug_upload_log.txt" -ForegroundColor Cyan

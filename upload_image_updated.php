<?php
require "../config/config.php";
require "../config/headers.php";

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    send_error("Invalid request method", 405);
    exit;
}

// Read JSON body
$raw_input = file_get_contents("php://input");

// Log raw input for debugging
file_put_contents("../debug_upload_log.txt", date("Y-m-d H:i:s") . " - Raw input:\n" . $raw_input . "\n\n", FILE_APPEND);

$input = json_decode($raw_input, true);
$user_id = $input['user_id'] ?? null;
$image_base64 = $input['image_base64'] ?? null;
$feed_rate = $input['feed_rate'] ?? '1000';
$spindle_speed = $input['spindle_speed'] ?? '12000';
$cut_depth = $input['cut_depth'] ?? '2.5';
$threshold = $input['threshold'] ?? '32';
$path_type = $input['path_type'] ?? 'Outline';

// Log parsed values
file_put_contents("../debug_upload_log.txt", date("Y-m-d H:i:s") . " - Parsed user_id: " . var_export($user_id, true) . "\n", FILE_APPEND);
file_put_contents("../debug_upload_log.txt", date("Y-m-d H:i:s") . " - Image base64 length: " . (isset($image_base64) ? strlen($image_base64) : 'null') . "\n", FILE_APPEND);
file_put_contents("../debug_upload_log.txt", date("Y-m-d H:i:s") . " - Parameters: feed_rate=$feed_rate, spindle_speed=$spindle_speed, cut_depth=$cut_depth, threshold=$threshold, path_type=$path_type\n\n", FILE_APPEND);

// Validate required params
require_params([
    ["name" => "user_id", "value" => $user_id],
    ["name" => "image_base64", "value" => $image_base64]
]);

// Decode base64 image
$decoded = base64_decode(preg_replace('#^data:image/\w+;base64,#i', '', $image_base64));
if ($decoded === false) {
    send_error("Invalid base64 image", 400);
    exit;
}

// Ensure uploads folder exists
$upload_dir = "../uploads/";
if (!is_dir($upload_dir)) {
    mkdir($upload_dir, 0777, true);
}

// Ensure gcode folder exists
$gcode_dir = "../gcode/generated/";
if (!is_dir($gcode_dir)) {
    mkdir($gcode_dir, 0777, true);
}

// Save image file
$filename = time() . "_upload.png";
$target_path = $upload_dir . $filename;

if (!file_put_contents($target_path, $decoded)) {
    send_error("Failed to save image", 500);
    exit;
}

// Insert image into DB
$image_data = [
    "user_id"   => $user_id,
    "file_name" => $filename,
    "file_path" => "uploads/" . $filename,
    "source"    => "app"
];

if (!db_insert("images", $image_data, $conn)) {
    send_error("Database insert failed", 500);
    exit;
}

// Generate G-code using Python script
$python = "python"; // or use full path: "C:\\Program Files\\Python311\\python.exe"
$script = __DIR__ . "/../python/image_to_gcode.py";
$gcode_filename = pathinfo($filename, PATHINFO_FILENAME) . ".gcode";
$gcode_path = $gcode_dir . $gcode_filename;

// Build command with parameters
$cmd = "\"$python\" \"$script\" -i \"$target_path\" -o \"$gcode_path\" 2>&1";

// Log the command
file_put_contents("../debug_upload_log.txt", date("Y-m-d H:i:s") . " - Executing: $cmd\n", FILE_APPEND);

// Execute Python script
exec($cmd, $output, $status);

// Log Python output
file_put_contents("../debug_upload_log.txt", date("Y-m-d H:i:s") . " - Python output:\n" . implode("\n", $output) . "\n", FILE_APPEND);
file_put_contents("../debug_upload_log.txt", date("Y-m-d H:i:s") . " - Exit status: $status\n\n", FILE_APPEND);

if ($status !== 0) {
    send_error("G-code generation failed. Check debug log.", 500);
    exit;
}

// Return success with G-code path
send_success("G-code generated successfully", [
    "gcode_path" => "gcode/generated/" . $gcode_filename,
    "image_path" => "uploads/" . $filename,
    "user_id" => $user_id
], 201);
?>

import os

root_dir = "c:/Users/akshi/AndroidStudioProjects/Gcode/app/src/main/java"
target_import = "import com.simats.gcode.auth.User;"
target_class = "User"
current_package_prefix = "package "

# Files to skip intentionally if any (none for now)
skip_files = []

for root, dirs, files in os.walk(root_dir):
    for name in files:
        if name.endswith(".java") and name not in skip_files:
            file_path = os.path.join(root, name)
            
            with open(file_path, 'r', encoding='utf-8') as f:
                lines = f.readlines()
            
            content = "".join(lines)
            
            # Check if file uses User class
            # Simple heuristic: "User " or "User." or "<User>" or "(User) "
            # To avoid matching "UserActivity" when looking for "User", we check boundaries slightly better
            # But simple string check is usually enough if we verify it's not part of another word
            # Actually, "User" is quite distinct.
            
            if "User" in content and "com.simats.gcode.auth.User" not in content and target_import.strip() not in content:
                # Identify if we need to add the import
                # We need to check if the file is ALREADY in com.simats.gcode.auth package
                
                is_in_auth_pkg = False
                for line in lines:
                    if line.strip().startswith("package com.simats.gcode.auth;"):
                        is_in_auth_pkg = True
                        break
                
                if is_in_auth_pkg:
                    continue # No need to import if in same package
                
                # We need to add import
                # Find where to add
                last_import_idx = -1
                package_line_idx = -1
                
                for i, line in enumerate(lines):
                    if line.strip().startswith("package "):
                        package_line_idx = i
                    if line.strip().startswith("import "):
                        last_import_idx = i
                
                insert_pos = -1
                if last_import_idx != -1:
                    insert_pos = last_import_idx + 1
                elif package_line_idx != -1:
                    insert_pos = package_line_idx + 1
                else:
                    insert_pos = 0 # fall back
                    
                lines.insert(insert_pos, f"{target_import}\n")
                
                with open(file_path, 'w', encoding='utf-8') as f:
                    f.writelines(lines)
                print(f"Added import to {name}")


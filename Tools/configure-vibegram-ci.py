"""Prepare the manual VibeGram CI build without committing credentials."""
import json
import os
import re
from pathlib import Path

PACKAGE = "com.vibegram.messenger"
api_id = os.environ.get("API_ID", "")
api_hash = os.environ.get("API_HASH", "")
if not re.fullmatch(r"[1-9][0-9]{0,9}", api_id) or int(api_id) > 2147483647:
    raise SystemExit("Invalid TELEGRAM_API_ID")
if not re.fullmatch(r"[a-fA-F0-9]{32}", api_hash):
    raise SystemExit("Invalid TELEGRAM_API_HASH")

try:
    config = json.loads(os.environ.get("FIREBASE_CONFIG", ""))
    clients = config["client"]
    matches = [c for c in clients if c["client_info"]["android_client_info"]["package_name"] == PACKAGE]
    if len(matches) != 1 or not matches[0]["client_info"].get("mobilesdk_app_id") or not matches[0]["api_key"][0].get("current_key"):
        raise ValueError()
    if not config["project_info"]["project_id"] or not config["project_info"]["project_number"]:
        raise ValueError()
except (ValueError, KeyError, TypeError, IndexError):
    raise SystemExit("FIREBASE_GOOGLE_SERVICES_JSON must contain the VibeGram Android client") from None

def replace_once(text, pattern, replacement, name):
    text, count = re.subn(pattern, lambda _: replacement, text)
    if count != 1:
        raise SystemExit("Unexpected upstream declaration: " + name)
    return text

path = Path("TMessagesProj/src/main/java/org/telegram/messenger/BuildVars.java")
source = path.read_text(encoding="utf-8")
source = replace_once(source, r"public static int APP_ID = \d+;", "public static int APP_ID = " + api_id + ";", "APP_ID")
source = replace_once(source, r'public static String APP_HASH = "[^"]*";', 'public static String APP_HASH = "' + api_hash + '";', "APP_HASH")
for flag in ("SUPPORTS_PASSKEYS", "SUPPORTS_FPNV", "CHECK_UPDATES"):
    source = replace_once(source, r"public static boolean " + flag + r" = (?:true|false);", "public static boolean " + flag + " = false;", flag)
source = replace_once(source, r"public static boolean IS_BILLING_UNAVAILABLE = (?:true|false);", "public static boolean IS_BILLING_UNAVAILABLE = true;", "IS_BILLING_UNAVAILABLE")
path.write_text(source, encoding="utf-8")
Path("TMessagesProj_App/google-services.json").write_text(json.dumps(config, indent=2) + "\n", encoding="utf-8")
print("VibeGram CI configuration validated.")

import os
import json
import urllib.request
import urllib.error

TOKEN = "TOKEN_PLACEHOLDER"
REPO = "d0x-dev/Edge"

def get_or_create_release():
    url = f"https://api.github.com/repos/{REPO}/releases/tags/v1.0.0"
    headers = {
        "Authorization": f"token {TOKEN}",
        "Accept": "application/vnd.github.v3+json"
    }
    req = urllib.request.Request(url, headers=headers)
    try:
        with urllib.request.urlopen(req) as response:
            res = json.loads(response.read().decode("utf-8"))
            return res["upload_url"].split("{")[0]
    except urllib.error.HTTPError as e:
        if e.code == 404:
            # Create it
            url = f"https://api.github.com/repos/{REPO}/releases"
            data = {
                "tag_name": "v1.0.0",
                "name": "Initial Release v1.0.0",
                "body": "First open source release of Edge Downloader.",
                "draft": False,
                "prerelease": False
            }
            req = urllib.request.Request(url, headers=headers, data=json.dumps(data).encode("utf-8"), method="POST")
            try:
                with urllib.request.urlopen(req) as response:
                    res = json.loads(response.read().decode("utf-8"))
                    return res["upload_url"].split("{")[0]
            except Exception as ex:
                print("Error creating release:", ex)
                return None
        else:
            print("Error getting release:", e)
            return None

def upload_asset(upload_url, filepath):
    filename = os.path.basename(filepath)
    url = f"{upload_url}?name={filename}"
    headers = {
        "Authorization": f"token {TOKEN}",
        "Content-Type": "application/vnd.android.package-archive"
    }
    with open(filepath, "rb") as f:
        data = f.read()
    
    req = urllib.request.Request(url, headers=headers, data=data, method="POST")
    try:
        with urllib.request.urlopen(req) as response:
            res = json.loads(response.read().decode("utf-8"))
            print(f"Uploaded {filename}: {res['browser_download_url']}")
    except Exception as e:
        if hasattr(e, 'read'):
            print(f"Error uploading {filename}:", e, e.read().decode("utf-8"))
        else:
            print(f"Error uploading {filename}:", e)

upload_url = get_or_create_release()
if upload_url:
    files = [
        "app/build/outputs/apk/arm64/release/app-arm64-release.apk",
        "app/build/outputs/apk/universal/release/app-universal-release.apk"
    ]
    for file in files:
        if os.path.exists(file):
            upload_asset(upload_url, file)
        else:
            print(f"File not found: {file}")

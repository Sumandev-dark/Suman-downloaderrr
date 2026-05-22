import json
import os
import time

from yt_dlp import YoutubeDL


def extract_info(url):
    options = {
        "quiet": True,
        "no_warnings": True,
        "skip_download": True,
        "noplaylist": True,
    }
    with YoutubeDL(options) as ydl:
        info = ydl.extract_info(url, download=False)
    
    formats = info.get("formats") or []
    stream_url = info.get("url")
    if not stream_url and formats:
        valid_formats = [f for f in formats if f.get("url")]
        if valid_formats:
            stream_url = valid_formats[-1].get("url")

    return json.dumps(
        {
            "title": info.get("title") or "Video",
            "webpage_url": info.get("webpage_url") or url,
            "thumbnail": info.get("thumbnail") or "",
            "uploader": info.get("uploader") or info.get("channel") or "",
            "duration": info.get("duration") or 0,
            "view_count": info.get("view_count") or 0,
            "description": info.get("description") or "",
            "extractor": info.get("extractor_key") or info.get("extractor") or "",
            "formats": _formats(info),
            "stream_url": stream_url or "",
        }
    )


def download(url, output_dir, media_type="video", quality="best", format_id="", progress_file=""):
    os.makedirs(output_dir, exist_ok=True)

    options = {
        "outtmpl": os.path.join(output_dir, "%(title).180B [%(id)s].%(ext)s"),
        "quiet": True,
        "no_warnings": False,
        "noplaylist": True,
        "restrictfilenames": True,
        "windowsfilenames": True,
        "cachedir": os.path.join(output_dir, ".cache"),
    }
    if progress_file:
        options["progress_hooks"] = [_progress_hook(progress_file)]

    if format_id:
        options["format"] = format_id
    elif media_type == "audio":
        # Keep the original audio container because Android builds usually
        # don't include ffmpeg unless we bundle one separately.
        options["format"] = "bestaudio/best"
    else:
        options["format"] = _video_format(quality)

    with YoutubeDL(options) as ydl:
        info = ydl.extract_info(url, download=True)
        filepath = ydl.prepare_filename(info)

    if not os.path.exists(filepath):
        requested = info.get("requested_downloads") or []
        for item in requested:
            candidate = item.get("filepath")
            if candidate and os.path.exists(candidate):
                filepath = candidate
                break

    return json.dumps(
        {
            "title": info.get("title") or "Video",
            "filepath": filepath,
            "ext": info.get("ext") or "",
            "thumbnail": info.get("thumbnail") or "",
            "webpage_url": info.get("webpage_url") or url,
            "duration": info.get("duration") or 0,
        }
    )


def _video_format(quality):
    if quality == "high":
        return "best[height<=1080]/best"
    if quality == "medium":
        return "best[height<=720]/best"
    if quality == "low":
        return "best[height<=360]/best"
    return "best"


def _formats(info):
    result = []
    seen = set()
    for item in info.get("formats") or []:
        format_id = item.get("format_id")
        if not format_id or format_id in seen:
            continue
        seen.add(format_id)
        vcodec = item.get("vcodec") or "none"
        acodec = item.get("acodec") or "none"
        height = item.get("height") or 0
        abr = item.get("abr") or item.get("asr") or 0
        ext = item.get("ext") or ""
        filesize = item.get("filesize") or item.get("filesize_approx") or 0
        is_video = vcodec != "none"
        is_audio = acodec != "none" and vcodec == "none"
        if not is_video and not is_audio:
            continue
        if is_video:
            label = f"{height}p {ext}".strip() if height else item.get("format") or format_id
            kind = "video"
        else:
            label = f"{int(abr)} kbps {ext}".strip() if abr else item.get("format") or format_id
            kind = "audio"
        result.append(
            {
                "id": format_id,
                "label": label,
                "type": kind,
                "ext": ext,
                "height": height,
                "abr": abr,
                "filesize": filesize,
                "url": item.get("url") or "",
            }
        )
    return result


def _progress_hook(progress_file):
    last_write = {"time": 0.0}

    def hook(status):
        now = time.time()
        if status.get("status") == "downloading" and now - last_write["time"] < 0.4:
            return
        last_write["time"] = now
        total = status.get("total_bytes") or status.get("total_bytes_estimate") or 0
        downloaded = status.get("downloaded_bytes") or 0
        percent = (downloaded / total * 100.0) if total else 0.0
        payload = {
            "status": status.get("status") or "",
            "percent": percent,
            "downloaded": downloaded,
            "total": total,
            "speed": status.get("speed") or 0,
            "eta": status.get("eta") or 0,
        }
        with open(progress_file, "w", encoding="utf-8") as handle:
            json.dump(payload, handle)

    return hook

# Direct Download Engine — Stage 2

## Current implementation slice

The first direct-download implementation is split between a domain contract, an Android networking repository, and the approved Compose screens:

- `DownloadRequest` validates the configured size and retry limits.
- `DownloadRepository` and its callback contract keep the domain independent of Android networking.
- `DirectHttpDownloadRepository` transfers HTTPS response bytes directly from the source to temporary app-private storage on the device.
- After a transfer completes, `MediaStorePublisher` copies the completed file into Android shared storage on a background executor. Videos are published under `Movies/InstDown`, images under `Pictures/InstDown`, audio under `Music/InstDown`, and other file types under `Download/InstDown`.
- Android MediaStore is used on Android 10 (API 29) and newer, without broad storage permissions. On Android 8/9 (API 26–28), publishing to shared storage is not yet supported and the completed file remains in app-private storage.
- The Downloads screen reports whether publishing succeeded and offers an Open file action using a temporary read grant to a compatible app.
- Progress callbacks are delivered on the Android main thread.
- A returned handle supports cancellation; partial files are removed.
- The repository follows HTTP redirects, applies connection/read timeouts, limits file size, sanitizes file names, avoids overwriting existing files, and retries transient connection/server failures up to the requested attempt count.
- Downloads are first staged under the app-private `files/downloads` directory, then published to the appropriate shared MediaStore collection. No broad storage permission is required on Android 10+.

## Permitted test media

Use the Blender Foundation's openly downloadable **Big Buck Bunny** sample media for manual end-to-end verification. Download it from the [official project download page](https://peach.blender.org/download/) and review the [project's license and attribution details](https://peach.blender.org/about/) before use. The film is distributed under CC BY 3.0; retain the required credit and license link. Do not use private Instagram media or content protected by access controls as test input.

## Not complete yet

- The direct HTTPS repository is connected to the Home link field and Downloads screen. The Home action starts a direct-file transfer; the Downloads screen shows progress, supports cancellation, offers retry after a failed transfer, and opens successfully published media. If publishing fails, the completed file is retained in app-private storage.
- Pause/resume, persistent queue state, notifications, and downloads that survive process death are not implemented.
- The current screen exposes one active/recent transfer only; a durable download queue and persistent history are future work.
- Automated repository tests and device acceptance tests are still required.
- A persistent media library/history and system share action are not implemented yet. On Android 10+, completed files left in the app-private downloads folder by an earlier app version are automatically migrated to shared storage on app launch. The current Downloads screen still represents only the latest transfer during the current app session.

## Manual acceptance checklist

1. Paste a permitted direct HTTPS media-file URL into Home and start the download. (An Instagram post/share URL is not a direct file URL and is not supported by this slice.)
2. Confirm bytes are downloaded locally and progress is displayed.
3. On Android 10 or newer, confirm a video appears in `Movies/InstDown` in the file manager/gallery and can be opened from the Downloads screen. Confirm images/audio use their corresponding public media folders.
4. Confirm a completed download is removed from temporary app-private storage only after MediaStore publishing succeeds; if publishing fails, the private copy is retained and the UI reports that fallback.
5. Cancel a larger transfer and confirm the partial file is removed.
6. Repeat a filename and confirm the existing private file is not overwritten.
7. Test an invalid URL, HTTP error, oversized response, and a temporarily unavailable connection.
8. Confirm no request is routed through an InstDown-operated server.

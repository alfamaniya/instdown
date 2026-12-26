# Direct Download Engine — Stage 2

## Current implementation slice

The first direct-download implementation is split between a domain contract, an Android networking repository, and the approved Compose screens:

- `DownloadRequest` validates the configured size and retry limits.
- `DownloadRepository` and its callback contract keep the domain independent of Android networking.
- `DirectHttpDownloadRepository` transfers HTTPS response bytes directly from the source to temporary app-private storage on the device.
- After a transfer completes, `MediaStorePublisher` copies supported media into Android shared storage on a background executor. By default, videos go to `Movies/InstDown`, images to `Pictures/InstDown`, and audio to `Music/InstDown`. The user can choose a custom folder with Android's Storage Access Framework; the folder grant is persisted across app restarts.
- Android MediaStore is used on Android 10 (API 29) and newer, without broad storage permissions. On Android 8/9 (API 26–28), publishing to shared storage is not yet supported and the completed file remains in app-private storage.
- The Downloads screen stores a persistent history of successfully published media, shows a thumbnail (or media-type icon when a thumbnail is unavailable), and offers an Open file action using a temporary read grant to a compatible app.
- Progress callbacks are delivered on the Android main thread.
- A returned handle supports cancellation; partial files are removed.
- The repository follows HTTP redirects, applies connection/read timeouts, limits file size, sanitizes file names, avoids overwriting existing files, and retries transient connection/server failures up to the requested attempt count.
- Downloads are first staged under the app-private `files/downloads` directory, then published to the appropriate shared MediaStore collection. No broad storage permission is required on Android 10+.

## Permitted test media

Use the Blender Foundation's openly downloadable **Big Buck Bunny** sample media for manual end-to-end verification. Download it from the [official project download page](https://peach.blender.org/download/) and review the [project's license and attribution details](https://peach.blender.org/about/) before use. The film is distributed under CC BY 3.0; retain the required credit and license link. Do not use private Instagram media or content protected by access controls as test input.

## Not complete yet

- The direct HTTPS repository is connected to the Home link field and Downloads screen. The Home action starts a direct-file transfer; the Downloads screen shows progress, supports cancellation, offers retry after a failed transfer, and opens successfully published media. If publishing fails, the completed file is retained in app-private storage.
- Pause/resume, persistent queue state, notifications, and downloads that survive process death are not implemented.
- Only one transfer can be active at a time. The list of successfully published completed files persists across app restarts; a multi-download queue remains future work.
- Automated repository tests and device acceptance tests are still required.
- A full media library with delete/share/filter actions is not implemented yet. On Android 10+, completed files left in the app-private downloads folder by an earlier app version are automatically migrated to the default shared media folders on app launch.

## Manual acceptance checklist

1. Paste a permitted direct HTTPS media-file URL into Home and start the download. (An Instagram post/share URL is not a direct file URL and is not supported by this slice; it must fail with an explanatory message rather than be saved as HTML.)
2. Confirm bytes are downloaded locally and progress is displayed.
3. On Android 10 or newer, confirm a video appears in the default `Movies/InstDown` folder or the user-selected folder and can be opened from the Downloads screen. Confirm images/audio use the selected folder or their corresponding default public media folders.
4. Confirm the Downloads history and thumbnails remain visible after restarting the app.
5. Confirm a completed download is removed from temporary app-private storage only after publishing succeeds; if publishing fails, the private copy is retained.
6. Cancel a larger transfer and confirm the partial file is removed.
7. Test an invalid URL, HTTP error, HTML response, oversized response, and a temporarily unavailable connection.
8. Confirm no request is routed through an InstDown-operated server.

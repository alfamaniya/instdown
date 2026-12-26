# Direct Download Engine — Stage 2

## Current implementation slice

The first engine foundation is deliberately independent of the approved Compose screens:

- `DownloadRequest` validates the configured size and retry limits.
- `DownloadRepository` and its callback contract keep the domain independent of Android networking.
- `DirectHttpDownloadRepository` transfers HTTPS response bytes directly from the source to app-private storage on the device.
- Progress callbacks are delivered on the Android main thread.
- A returned handle supports cancellation; partial files are removed.
- The repository follows HTTP redirects, applies connection/read timeouts, limits file size, sanitizes file names, avoids overwriting existing files, and retries transient connection/server failures up to the requested attempt count.
- Files are saved under the app-private `files/downloads` directory. No broad storage permission is required for this first implementation.

## Permitted test media

Use the Blender Foundation's openly downloadable **Big Buck Bunny** sample media for manual end-to-end verification. Download it from the [official project download page](https://peach.blender.org/download/) and review the [project's license and attribution details](https://peach.blender.org/about/) before use. The film is distributed under CC BY 3.0; retain the required credit and license link. Do not use private Instagram media or content protected by access controls as test input.

## Not complete yet

- The current repository API is not yet connected to the Home or Downloads UI.
- Pause/resume, persistent queue state, notifications, and downloads that survive process death are not implemented.
- A user-facing retry action and persisted history belong to the next integration slice.
- Automated repository tests and device acceptance tests are still required.
- The app-private destination is intentionally not yet exposed through MediaStore or the system share sheet.

## Manual acceptance checklist

1. Start with a permitted HTTPS test file and confirm bytes are saved locally.
2. Confirm progress increases and reaches completion.
3. Cancel a larger transfer and confirm the partial file is removed.
4. Repeat a filename and confirm the existing file is not overwritten.
5. Test an invalid URL, HTTP error, oversized response, and a temporarily unavailable connection.
6. Confirm no request is routed through an InstDown-operated server.

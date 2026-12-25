package me.weishu.kernelsu.ui.util

import android.net.Uri
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import me.weishu.kernelsu.ksuApp
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.ui.util.module.LatestVersionInfo
import okhttp3.Request

/**
 * @author weishu
 * @date 2023/6/22.
 */
fun download(
    url: String,
    fileName: String,
    onDownloaded: (Uri) -> Unit = {},
    onDownloading: () -> Unit = {},
    onProgress: (Int) -> Unit = {}
) {
    onDownloading()

    val downloadId = DownloadManager.enqueue(
        context = ksuApp,
        url = url,
        fileName = fileName,
        onCompleted = onDownloaded,
    )

    CoroutineScope(Dispatchers.Main).launch {
        DownloadManager.downloads.collect { map ->
            val state = map[downloadId] ?: return@collect
            onProgress(state.progress)
            if (state.status == DownloadManager.Status.COMPLETED ||
                state.status == DownloadManager.Status.FAILED
            ) {
                cancel()
            }
        }
    }
}

/**
 * Looks for a newer version of this app.
 *
 * The address comes from the build ([BuildConfig.UPDATE_URL]). The one of the
 * original project is not used: that project is gone, and whoever takes its
 * name could offer any file here.
 *
 * @return the newest version, or an empty [LatestVersionInfo] if there is none,
 * without network, or if the build has no address
 */
fun checkNewVersion(): LatestVersionInfo {
    val url = BuildConfig.UPDATE_URL
    if (url.isEmpty() || !isNetworkAvailable(ksuApp)) return LatestVersionInfo()
    // default null value if failed
    val defaultValue = LatestVersionInfo()
    runCatching {
        ksuApp.okhttpClient.newCall(Request.Builder().url(url).build()).execute()
            .use { response ->
                if (!response.isSuccessful) {
                    return defaultValue
                }
                val body = response.body.string()
                val json = org.json.JSONObject(body)
                val changelog = json.optString("body")

                val assets = json.getJSONArray("assets")
                for (i in 0 until assets.length()) {
                    val asset = assets.getJSONObject(i)
                    val name = asset.getString("name")
                    if (!name.endsWith(".apk")) {
                        continue
                    }

                    val regex = Regex("v(.+?)_(\\d+)-")
                    val matchResult = regex.find(name) ?: continue
                    matchResult.groupValues[1]
                    val versionCode = matchResult.groupValues[2].toInt()
                    val downloadUrl = asset.getString("browser_download_url")

                    return LatestVersionInfo(
                        versionCode,
                        downloadUrl,
                        changelog
                    )
                }

            }
    }
    return defaultValue
}

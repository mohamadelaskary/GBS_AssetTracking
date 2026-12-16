package net.gbs.gbsassettracking.data.remote

import android.content.Context
import android.os.Handler
import android.os.Looper
import dagger.hilt.android.qualifiers.ApplicationContext
import net.gbs.gbsassettracking.MainActivity
import net.gbs.gbsassettracking.data.local.BaseUrlManager
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.HttpUrl.Companion.toHttpUrl
import javax.inject.Inject

class BaseUrlInterceptor @Inject constructor(
    @ApplicationContext private val context: Context
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        // 1. تجميع الـ URL من الـ Manager
        val protocol = BaseUrlManager.getProtocol(context) ?: "http"
        val ip = BaseUrlManager.getIp(context) ?: ""
        val port = BaseUrlManager.getPort(context) ?: ""

        // 2. بناء الـ String الكامل
        val newBaseUrlString = "$protocol://$ip:$port/api/Mobile/"

        // 3. التحويل لـ HttpUrl
        val newHttpUrl = try {
            newBaseUrlString.toHttpUrl()
        } catch (e: Exception) {
            null
        } ?: return chain.proceed(request) // لو الـ IP غلط كمل بالـ Request الأصلي

        val path = request.url.encodedPath
        val newEncodedPath = if (path.contains("ApprovalWorkflow", ignoreCase = true)) {
            val cleanPath = path.removePrefix("/ApprovalWorkflow/").removePrefix("ApprovalWorkflow/")
            "/api/ApprovalWorkflow/$cleanPath"
        } else {
            "/api/Mobile" + path
        }

        val newUrl = request.url.newBuilder()
            .scheme(newHttpUrl.scheme)
            .host(newHttpUrl.host)
            .port(newHttpUrl.port)
            .encodedPath(newEncodedPath)
            .build()

        val urlString = newUrl.toString()
        val isLoginOrTest = urlString.contains("Login", ignoreCase = true) ||
                urlString.contains("TestConnection", ignoreCase = true)

        val requestBuilder = request.newBuilder().url(newUrl)

        if (!isLoginOrTest) {
            val token = BaseUrlManager.getAccessToken(context)
            if (!token.isNullOrEmpty()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
        }

        val newRequest = requestBuilder.build()
        val response = chain.proceed(newRequest)

        if (response.code == 401) {
            Handler(Looper.getMainLooper()).post {
                MainActivity.onSessionExpired?.invoke()
            }
        } else if (response.code == 403) {
            Handler(Looper.getMainLooper()).post {
                MainActivity.onAccessRemoved?.invoke()
            }
        }

        return response
    }
}

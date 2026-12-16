package net.gbs.gbsassettracking.data.local

import android.content.Context
import net.gbs.gbsassettracking.tools.Tools

object BaseUrlManager {

    private const val IP_KEY = "ip_key"
    private const val PORT_KEY = "port_key"

    private const val PROTOCOL_KEY = "protocol_key"
    private const val ACCESS_TOKEN_KEY = "access_token_key"
    const val HTTP = "http"
    const val HTTPS = "https"


    fun saveProtocol(context: Context, protocol: String) {
        Tools.save(context, protocol, PROTOCOL_KEY)
    }
    fun getProtocol(context: Context): String {
        return Tools.get(context, PROTOCOL_KEY,HTTP)
    }
    fun saveIp(context: Context, ip: String) {
        Tools.save(context, ip, IP_KEY)
    }
    fun getIp(context: Context): String {
        return Tools.get(context, IP_KEY,"192.168.137.1")
    }
    fun savePort(context: Context, port: String) {
        Tools.save(context, port, PORT_KEY)
    }
    fun getPort(context: Context): String {
        return Tools.get(context, PORT_KEY,"4556")
    }
    fun saveAccessToken(context: Context, token: String) {
        Tools.save(context, token, ACCESS_TOKEN_KEY)
    }
    fun getAccessToken(context: Context): String {
        return Tools.get(context, ACCESS_TOKEN_KEY, "")
    }
    fun clearAccessToken(context: Context) {
        Tools.save(context, "", ACCESS_TOKEN_KEY)
    }
}
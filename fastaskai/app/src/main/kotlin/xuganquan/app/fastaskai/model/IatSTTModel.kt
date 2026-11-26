package xuganquan.app.fastaskai.model


import android.annotation.SuppressLint
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.json.JSONObject
import xuganquan.app.fastaskai.MyConfig
import xuganquan.app.fastaskai.MyCustomAnnotation
import xuganquan.app.fastaskai.helps.CryptHelper
import java.io.FileInputStream
import java.lang.StringBuilder
import java.net.URL
import java.nio.charset.Charset
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.collections.copyOf
import kotlin.text.replace
import kotlin.text.toByteArray
import kotlin.text.trimIndent


object iatModelWebSocket: WebSocketListener() {

    const val Status_FirstFrame: Int = 0
    const val Status_ContinueFrame: Int = 1
    const val Status_LastFrame: Int = 2

    var authUrl:String=""
    var authUrlNew:String=""

    private var soundFile:String="soundfile"

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    @SuppressLint("SimpleDateFormat")
    private val sdf: SimpleDateFormat = SimpleDateFormat("yyy-MM-dd HH:mm:ss.SSS")

    fun start(soundfile: String){
        soundFile=soundfile
        getAuthUrl()
        authUrlNew=authUrl.replace("http://", "ws://").replace("https://", "wss://")
        val request = Request.Builder()
            .url(authUrlNew)   //url
            .build()
        client.newWebSocket(request,iatModelWebSocket)
    }

    private fun getAuthUrl() {
        val theurl = URL(MyConfig.theData.ai_stt.aihost)
        val dayformat= SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US)
        dayformat.setTimeZone(TimeZone.getTimeZone("GMT"))
        val date: String =dayformat.format(Date())//"Thu, 22 Aug 2024 05:45:00 GMT"//

        val builder= StringBuilder("host: ").append(theurl.host).append("\n")
            .append("date: ").append(date).append("\n")
            .append("GET ").append(theurl.path).append(" HTTP/1.1")


        val charset = Charset.forName("UTF-8")
        val mac = Mac.getInstance("hmacsha256")
        val real_apisecret= CryptHelper.decrypt(MyConfig.theData.ai_stt.apisecret)
        val spec = SecretKeySpec(real_apisecret.toByteArray(charset), "hmacsha256")
        mac.init(spec)
        val hexDigits = mac.doFinal(builder.toString().toByteArray(charset))
        val sha: String = Base64.getEncoder().encodeToString(hexDigits)

        val real_apikey= CryptHelper.decrypt(MyConfig.theData.ai_stt.apikey)
        val authorization = """api_key="${real_apikey}",algorithm="hmac-sha256",headers="host date request-line",signature="$sha""""

        val httpUrl: HttpUrl = ("https://" + theurl.host + theurl.path).toHttpUrl().newBuilder()
            .addQueryParameter("authorization",Base64.getEncoder().encodeToString(authorization.toByteArray(charset)))
            .addQueryParameter("date", date)
            .addQueryParameter("host", theurl.host)//url.getHost()"iat.xf-yun.com"
            .build()

        authUrl= httpUrl.toString()
    }


    @MyCustomAnnotation("specialstr")
    override fun onOpen(webSocket: WebSocket, response: Response) {
        super.onOpen(webSocket, response)
        Thread {
            //连接成功，开始发送数据
            val frameSize = 1280 //每一帧音频的大小,建议每 40ms 发送
            val intervel = 40L
            var status = Status_FirstFrame // 音频的状态
            var seq = 0 //数据序号
            val buffer = ByteArray(frameSize)
            val fs = FileInputStream(soundFile)
            var sliceSoundStr = ""
            try {
                // 发送音频
                while (true) {
                    seq++ // 每次循环更新下seq
                    val len = fs.read(buffer, 0, frameSize)
                    if (len == -1) {
                        //if(seq!=2){  //防止不发送中间
                        status = Status_LastFrame //文件读完，改变status 为 2
                        //}
                    } else {
                        sliceSoundStr = Base64.getEncoder().encodeToString(buffer.copyOf(len))
                    }

                    when (status) {
                        Status_FirstFrame -> {
                            val jsonStr = """
                               {
                                  "header": {"app_id": "${MyConfig.theData.ai_stt.appid}","status": $Status_FirstFrame},
                                  "parameter": {
                                        "iat": {
                                              "domain": "${MyConfig.theData.ai_stt.aimodel}",
                                              "language": "mul_cn",
                                              "accent": "mandarin",
                                              "ln":"none",
                                              "vinfo": 1,
                                              "result": {
                                                    "encoding": "utf8",                             
                                                    "format": "json"
                                              }
                                        }
                                  },
                                   "payload": {
                                        "audio": {
                                              "seq": $seq,
                                              "status": $Status_FirstFrame,
                                              "audio": "$sliceSoundStr"                      
                                         }
                                   }
                               }""".trimIndent()

                            webSocket.send(jsonStr)
                            status = Status_ContinueFrame // 发送完第一帧改变status 为 1
                        }

                        Status_ContinueFrame -> {
                            val jsonStr = """
                                {
                                    "header": {"app_id": "${MyConfig.theData.ai_stt.appid}","status": $Status_ContinueFrame},
                                    "payload": {
                                        "audio": {
                                            "seq": $seq,
                                            "status": $Status_ContinueFrame,
                                            "audio": "$sliceSoundStr" 
                                        }
                                    }
                                }""".trimIndent()
                            webSocket.send(jsonStr)
                        }

                        Status_LastFrame -> {
                            val jsonStr = """
                                {
                                    "header": {"app_id": "${MyConfig.theData.ai_stt.appid}","status": $Status_LastFrame},
                                    "payload": {
                                        "audio": {
                                            "seq": $seq,
                                            "status": $Status_LastFrame,
                                            "audio":""
                                        }
                                    }
                                }""".trimIndent()
                            webSocket.send(jsonStr)
                            break
                        }

                        else -> {
                            break
                        }
                    }
                    Thread.sleep(intervel) //模拟音频采样延时
                }
                ////println("所有音频发送完毕...")
            } catch (_: Exception) {
                AIchat.retInt=0
            }
        }.start()
    }

    @MyCustomAnnotation("specialstr")
    override fun onMessage(webSocket: WebSocket, text: String) {
        super.onMessage(webSocket, text)
        // System.out.println(text);
        try {
            val json1 = JSONObject(text)
            if (!json1.isNull("header")) {
                val json2 = json1.getJSONObject("header")
                if (!json2.isNull("code")) {
                    val code = json2.getInt("code")
                    if (code != 0) {
                        AIchat.retInt = 0
                        return
                    }
                } else {
                    AIchat.retInt = 0
                    return
                }

                if (!json1.isNull("payload")) {
                    var status = 0

                    val json3 = json1.getJSONObject("payload")
                    if (!json3.isNull("result")){
                        val json4=json3.getJSONObject("result")

                        if (!json4.isNull("status")) {
                            status = json4.getInt("status")
                        } else {
                            AIchat.retInt = 0
                            return
                        }
                        if (!json4.isNull("text")) {
                            val text = json4.getString("text")
                            val decodedBytes: ByteArray = Base64.getDecoder().decode(text)
                            val decodeRes = String(decodedBytes, Charsets.UTF_8)
                            val json5 = JSONObject(decodeRes)
                            if (!json5.isNull("ws")) {
                                val wsList = json5.getJSONArray("ws")
                                for (i in 0 until wsList.length()) {
                                    val json6=JSONObject(wsList[i].toString())
                                    val json7list=json6.getJSONArray("cw")
                                    val json8=JSONObject(json7list[0].toString())
                                    AIchat.result_stt +=json8.getString("w")
                                }
                            } else {
                                AIchat.retInt = 0
                                return
                            }
                        }else {
                            AIchat.retInt = 0
                            return
                        }
                        ////////////////////////////last
                        if (status == 2) {
                            AIchat.retInt = 1
                            return
                        }
                    } else {
                        AIchat.retInt = 0
                        return
                    }
                }
            }
        }catch (_: Exception){}
    }

    override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
        super.onFailure(webSocket, t, response)
        /*
        try {
            if (null != response) {
                val code = response.code
                //println("onFailure code:$code")
                //println("onFailure body:" + response.body.string())
                if (101 != code) {
                    //println("connection failed")
                    //System.exit(0)
                    AIchat.retInt=0
                }
            }
        } catch (_:Exception) {}

         */
        AIchat.retInt=0
    }

}
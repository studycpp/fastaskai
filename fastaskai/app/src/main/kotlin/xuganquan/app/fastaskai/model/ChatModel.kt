package xuganquan.app.fastaskai.model

import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import xuganquan.app.fastaskai.MyConfig
import xuganquan.app.fastaskai.helps.CryptHelper
import java.util.concurrent.TimeUnit
import kotlin.text.trimIndent
import kotlin.toString


object ChatModel {

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    fun start(){
        val jsonStr="""
            {  
                "model": "${MyConfig.theData.ai_chat.aimodel}",
                "messages": [
                    {
                      "role": "user",
                      "content": "${AIchat.result_stt}"
                    }
                  ],
                "stream":false                 
            }""".trimIndent()

        //val mediaType="application/json".toMediaTypeOrNull()
        val body = jsonStr.toRequestBody()
        val real_apikey= CryptHelper.decrypt(MyConfig.theData.ai_chat.apikey)
        val request = Request.Builder()
            .url(MyConfig.theData.ai_chat.aihost)
            .addHeader("Authorization","Bearer ${real_apikey}")
            .addHeader("Accept","application/json")
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()
        var answerStr="null"
        try {
            val response=client.newCall(request).execute()
            if(response.isSuccessful){
                answerStr= response.body.string()
                val obj= JSONObject(answerStr).getJSONArray("choices").getJSONObject(0).getJSONObject("message")
                AIchat.result_chat=obj.getString("content")
                AIchat.retInt=1
            }else{
                AIchat.result_chat="response failed,code:${response.code}"
                AIchat.retInt=0
            }
        }catch (e: Exception){
            AIchat.result_chat=e.message.toString()
            AIchat.retInt=0
        }
    }
}
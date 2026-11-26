package xuganquan.app.fastaskai


import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import androidx.annotation.Keep


object MyConfig{
    const val C_language="language"
    const val C_run_version="run_version"
    const val C_update_auto_enable="update_auto_enable"
    const val C_update_auto_last_time="update_auto_last_time"

    const val C_ai_auto_update_enable="ai_auto_update_enable"

    const val C_ai_host_stt="ai_host_stt"
    const val C_ai_model_stt="ai_model_stt"
    const val C_ai_appid_stt="ai_appid_stt"
    const val C_ai_apikey_stt="ai_apikey_stt"
    const val C_ai_apisecret_stt="ai_apisecret_stt"
    const val C_ai_name_stt="ai_name_stt"

    const val C_ai_host_chat="ai_host_chat"
    const val C_ai_model_chat="ai_model_chat"
    const val C_ai_appid_chat="ai_appid_chat"
    const val C_ai_apikey_chat="ai_apikey_chat"
    const val C_ai_apisecret_chat="ai_apisecret_chat"
    const val C_ai_name_chat="ai_name_chat"


    val theData=OptionData()

    val sttAIList: MutableList<AIParam> = ArrayList()
    val chatAIList: MutableList<AIParam> = ArrayList()

    private lateinit var mysp:SharedPreferences


    fun initialContext(context: Context){
        mysp=context.getSharedPreferences(MyConst.C_preference_name,
            MODE_PRIVATE)
    }

    fun saveAllConfig() {
        with(mysp.edit()){
            putString(C_language, theData.language)
            putLong(C_run_version, theData.run_version)
            putBoolean(C_update_auto_enable, theData.update_auto_enable)
            putLong(C_update_auto_last_time, theData.update_auto_last_time)

            putBoolean(C_ai_auto_update_enable, theData.ai_auto_update_enable)

            putString(C_ai_host_stt, theData.ai_stt.aihost)
            putString(C_ai_model_stt, theData.ai_stt.aimodel)
            putString(C_ai_appid_stt, theData.ai_stt.appid)
            putString(C_ai_apikey_stt, theData.ai_stt.apikey)
            putString(C_ai_apisecret_stt, theData.ai_stt.apisecret)
            putString(C_ai_name_stt, theData.ai_stt.ainame)


            putString(C_ai_host_chat, theData.ai_chat.aihost)
            putString(C_ai_model_chat, theData.ai_chat.aimodel)
            putString(C_ai_appid_chat, theData.ai_chat.appid)
            putString(C_ai_apikey_chat, theData.ai_chat.apikey)
            putString(C_ai_apisecret_chat, theData.ai_chat.apisecret)
            putString(C_ai_name_chat, theData.ai_chat.ainame)


            commit()
        }
    }

    @MyCustomAnnotation("SpecialStr")
    @Keep
    fun loadAllConfig() {
        //加载配置
        theData.language = mysp.getString(C_language, "sys").toString()
        theData.run_version = mysp.getLong(C_run_version, 0)
        theData.update_auto_enable=mysp.getBoolean(C_update_auto_enable,false)
        theData.update_auto_last_time=mysp.getLong(C_update_auto_last_time,0L)

        theData.ai_auto_update_enable=mysp.getBoolean(C_ai_auto_update_enable,true)

        theData.ai_stt.aihost = mysp.getString(C_ai_host_stt, "https://iat.cn-huabei-1.xf-yun.com/v1").toString()
        theData.ai_stt.aimodel = mysp.getString(C_ai_model_stt, "slm").toString()
        theData.ai_stt.appid = mysp.getString(C_ai_appid_stt, "767c2829").toString()
        theData.ai_stt.apikey = mysp.getString(C_ai_apikey_stt, "tVe78NSEZ5PNI8bMMDE1awxsqvFDZaAcq7ceVuM1xCTFwkF7JDconaZswMdpoi0X").toString()
        theData.ai_stt.apisecret = mysp.getString(C_ai_apisecret_stt, "RHKVckRVMfKQ1SpDivS3189qjT3oX4GmbEAzY+Uho47frog4iH6LYk5TOOc05qE6").toString()
        theData.ai_stt.ainame = mysp.getString(C_ai_name_stt, "iat_slm").toString()


        sttAIList.clear()
        sttAIList.add(theData.ai_stt)

        theData.ai_chat.aihost = mysp.getString(C_ai_host_chat, "https://spark-api-open.xf-yun.com/v1/chat/completions").toString()
        theData.ai_chat.aimodel= mysp.getString(C_ai_model_chat, "general").toString()
        theData.ai_chat.appid = mysp.getString(C_ai_appid_chat, "null").toString()
        theData.ai_chat.apikey = mysp.getString(C_ai_apikey_chat, "cyL2tAydM3gL7ApYwpAEY6m2uF6FJrKjcRvivVizHFLiScaDDK1MRHTNjB0kAHe9").toString()
        theData.ai_chat.apisecret = mysp.getString(C_ai_apisecret_chat, "null").toString()
        theData.ai_chat.ainame = mysp.getString(C_ai_name_chat, "sparklite").toString()

        chatAIList.clear()
        chatAIList.add(theData.ai_chat)

    }

    operator fun <T: Comparable<T>> set(str: String, value: T )=with(mysp.edit()){
        //利用with函数定义临时的命名空间
        when (value) {
            is Int -> putInt(str, value)
            is String-> putString(str, value)
            is Long-> putLong(str, value)
            is Boolean -> putBoolean(str, value)
            else-> putString(str, value.toString())
        }.commit()

    }

    fun checkAndJustConfig(){
        with(theData){
            //theData.language
            if(run_version<100) {
                run_version = 100
                MyConfig[C_run_version]=run_version
            }

            //theData.update_auto_enable
            val now= System.currentTimeMillis()
            if(update_auto_last_time>now){
                update_auto_last_time=now
                MyConfig[C_update_auto_last_time]=update_auto_last_time
            }

        }

    }

}
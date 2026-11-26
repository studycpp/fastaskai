package xuganquan.app.fastaskai.dialog
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import xuganquan.app.fastaskai.AIParam
import xuganquan.app.fastaskai.MyConfig
import xuganquan.app.fastaskai.MyConst
import xuganquan.app.fastaskai.MyUpdater
import xuganquan.app.fastaskai.R
import xuganquan.app.fastaskai.fragment.OptionUpdateViewModel
import java.util.concurrent.TimeUnit


data class UpdateInfo(
    var check_result:Int,
    var version_code:Long,
    var version_filename:String,
    var version_info:String,
    var download_url:String
)

class UpdateDialog():MyAlertDialog() {
    companion object{
        const val update_file_url="""https://gitee.com/studycpp/fastaskai/raw/master/fastaskai_update.json"""
        const val update_file_url2="""https://raw.githubusercontent.com/studycpp/fastaskai/main/fastaskai_update.json"""
        //const val update_file_test_url="""https://gitee.com/studycpp/fastaskai/raw/master/fastaskai_update_test.json"""

        var showing=false
        var manualShow=true
        val update_info= UpdateInfo(-1,0,"","","")
    }




    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isCancelable=false


        binding.idMyalertTitle.text=getString(R.string.option_update_check)
        binding.idMyalertProgressbar.visibility= View.VISIBLE

        if (manualShow)
            view.visibility= View.VISIBLE
        else
            view.visibility= View.GONE

    }


    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onStart() {
        super.onStart()

        val viewParam=binding.idMyalertInnerScrollview.layoutParams
        viewParam.height=(resources.displayMetrics.heightPixels*0.5).toInt()
        binding.idMyalertInnerScrollview.layoutParams=viewParam

        Thread{
            checkUpdate()
        }.start()

    }

    override fun onDestroyView() {
        showing=false
        manualShow=true

        super.onDestroyView()
    }

    suspend fun downloadFile(url:String): String{
        var ret:String="null"
        try {
            val client=OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()

            val request= Request.Builder()
                .url(url)
                .build()

            val response=client.newCall(request).execute()
            if(response.isSuccessful){
                ret=response.body.string()
            }
        }catch (_: Exception){}
        return  ret

    }

    suspend fun perpareFormJson(content:String){
        try {
            val json = JSONObject(content)
            update_info.version_code = json.getLong("version_code")
            update_info.version_filename = json.getString("version_filename")
            update_info.version_info = json.getString("version_info")
            update_info.download_url = json.getString("download_url")

            update_info.check_result = 1

            val aiJsons_stt=json.getJSONObject("ai_engine2").getJSONArray("ai_stt")
            val length_stt=aiJsons_stt.length()
            if(length_stt<1) return
            MyConfig.sttAIList.clear()
            for (ii in 0 until length_stt){
                val itemObject= aiJsons_stt.getJSONObject(ii)
                val aiparam= AIParam()
                aiparam.aihost=itemObject.getString("aihost")
                aiparam.aimodel=itemObject.getString("aimodel")
                aiparam.appid= itemObject.getString("appid")
                aiparam.apikey= itemObject.getString("apikey")
                aiparam.apisecret= itemObject.getString("apisecret")
                aiparam.ainame= itemObject.getString("ainame")
                MyConfig.sttAIList.add(aiparam)
            }

            val aiJsons_chat=json.getJSONObject("ai_engine2").getJSONArray("ai_chat")
            val length_chat=aiJsons_chat.length()
            if(length_chat<1) return
            MyConfig.chatAIList.clear()
            for (ii in 0 until length_chat){
                val itemObject = aiJsons_chat.getJSONObject(ii)
                val aiparam= AIParam()
                aiparam.aihost= itemObject.getString("aihost")
                aiparam.aimodel=itemObject.getString("aimodel")
                aiparam.appid= itemObject.getString("appid")
                aiparam.apikey= itemObject.getString("apikey")
                aiparam.apisecret= itemObject.getString("apisecret")
                aiparam.ainame= itemObject.getString("ainame")
                MyConfig.chatAIList.add(aiparam)
            }

            if(MyConfig.theData.ai_auto_update_enable){
                val length_stt=MyConfig.sttAIList.size
                if(length_stt==1){
                    MyConfig.theData.ai_stt=MyConfig.sttAIList[0]
                }else{
                    var found=false
                    for (i in 0 until MyConfig.sttAIList.size){
                        if(MyConfig.theData.ai_stt.ainame==MyConfig.sttAIList[i].ainame){
                            MyConfig.theData.ai_stt=MyConfig.sttAIList[i]
                            found=true
                            break
                        }
                    }
                    if (!found){
                        MyConfig.theData.ai_stt=MyConfig.sttAIList[0]
                    }
                }

                val length_chat=MyConfig.chatAIList.size
                if(length_chat==1){
                    MyConfig.theData.ai_chat=MyConfig.chatAIList[0]
                }else{
                    var found=false
                    for (i in 0 until MyConfig.chatAIList.size){
                        if(MyConfig.theData.ai_chat.ainame==MyConfig.chatAIList[i].ainame){
                            MyConfig.theData.ai_chat=MyConfig.chatAIList[i]
                            found=true
                            break
                        }
                    }
                    if (!found){
                        MyConfig.theData.ai_chat=MyConfig.chatAIList[0]
                    }
                }
            }

            val mModel=ViewModelProvider(requireActivity()).get(OptionUpdateViewModel::class.java)
            mModel.update_count.postValue(1)

        } catch (_: Exception) {}
    }


    @OptIn(DelicateCoroutinesApi::class)
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun checkUpdate(){
        var retStr: String="null"
        update_info.check_result=-1

        val retChannel:MutableList<String> = mutableListOf()
        val superScope=CoroutineScope(SupervisorJob()+ Dispatchers.IO+ CoroutineExceptionHandler { _, _ -> })

        val job1=superScope.launch{
            val ret=downloadFile(update_file_url)//update_file_test_url
            retChannel.add(ret)
        }
        val job2=superScope.launch{
            val ret=downloadFile(update_file_url2)
            retChannel.add(ret)
        }

        val job3=superScope.launch( Dispatchers.Default){
            var waitCount=0
            while(waitCount<2){
                delay(50L)
                waitCount=retChannel.size
                for (i in 0 until waitCount){
                    if (retChannel[i]!="null"){
                        retStr=retChannel[i]
                        break
                    }
                }
                if(retStr!="null"){
                    perpareFormJson(retStr)
                    break
                }
            }
        }

        val job4=superScope.launch{
            job3.join()
            activity?.runOnUiThread{
                processResultUI()
            }
        }

    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    fun processResultUI(){
        //activity?.runOnUiThread
        binding.idMyalertProgressbar.visibility= View.GONE
        if(update_info.check_result==-1){
            if (manualShow) {
                binding.idMyalertMessage.text = getString(R.string.option_update_info_check_error)
                binding.idMyalertMessage.visibility= View.VISIBLE
            }else {
                Toast.makeText(activity,getString(R.string.option_update_info_check_error),Toast.LENGTH_SHORT).show()
                dialog?.dismiss()
            }
        }else{
            val packageinfo =context?.packageManager?.getPackageInfo(MyConst.C_app_name, 0)
            if (update_info.version_code > packageinfo!!.getLongVersionCode()){

                view?.visibility= View.VISIBLE

                binding.idMyalertTitle.text=getString(R.string.option_update_info_find_new)
                binding.idMyalertMessage.visibility= View.VISIBLE
                binding.idMyalertMessage.text=update_info.version_info

                binding.idMyalertConfirm.visibility= View.VISIBLE
                binding.idMyalertConfirm.text=getString(R.string.option_update_ok)
                binding.idMyalertConfirm.setOnClickListener{
                    MyUpdater.goUpdate(context,update_info)
                    dialog?.dismiss()
                }
            }else{
                if (manualShow) {
                    binding.idMyalertTitle.text=getString(R.string.option_update_info_last_version)
                    binding.idMyalertMessage.visibility= View.VISIBLE
                    binding.idMyalertMessage.text = update_info.version_info
                }else {
                    Toast.makeText(activity,getString(R.string.option_update_info_last_version),Toast.LENGTH_SHORT).show()
                    dialog?.dismiss()
                }
            }
        }
    }

}
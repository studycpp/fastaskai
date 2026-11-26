package xuganquan.app.fastaskai


annotation class MyCustomAnnotation(val value: String)

data class AIParam(
    var aihost:String="",
    var aimodel:String="",
    var appid:String="",
    var apikey:String="",
    var apisecret:String="",
    var ainame:String=""
)

data class OptionData(
    var language:String="sys",
    var run_version:Long=0,
    var update_auto_enable:Boolean=true,
    var update_auto_last_time:Long=0L,

    var ai_auto_update_enable:Boolean=true,

    var ai_stt:AIParam=AIParam(),
    var ai_chat:AIParam=AIParam(),

)

data class QAData(
    var question_file:String="",
    var question_text:String="",
    var answer_file:String="",
    var answer_text:String=""
)

object Mydata{
    val qalist: MutableList<QAData> = ArrayList<QAData>()

}

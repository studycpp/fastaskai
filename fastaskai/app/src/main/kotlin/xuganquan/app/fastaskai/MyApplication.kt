package xuganquan.app.fastaskai
import android.app.Application
import android.content.Context


class MyApplication: Application() {
    companion object{
        lateinit var appContext:Context
        lateinit var appCachePath:String
    }
    override fun onCreate() {
        super.onCreate()
        appContext=applicationContext
        appCachePath=applicationContext.cacheDir.toString()
    }

}
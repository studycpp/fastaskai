package xuganquan.app.fastaskai

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.media.RingtoneManager
import android.net.Uri
import android.os.PowerManager
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.io.OutputStream
import java.util.Locale

object MyUtil{

    fun deleteFile(strFile: String){
        try {
            val f = File(strFile)
            if (f.exists()) {
                f.delete()
            }
        } catch (_: Exception) {}
    }


    fun fileIsExists(strFile: String): Int {
        try {
            val f = File(strFile)
            return if (!f.exists()) {
                -1
            }else{
                f.length().toInt()
            }

        } catch (_: Exception) {
            return -1
        }
    }

    fun saveStreamToFile(srcStream: InputStream, destStr: String) {
        var fos: FileOutputStream?=null
        try {
            fos=FileOutputStream(destStr)
            val buffer = ByteArray(1024)
            var length: Int
            while (srcStream.read(buffer).also { length = it } !=-1) {
                fos.write(buffer, 0, length)
            }

        } finally {
            fos?.close()
        }
    }



}

object LocalHelper{
    fun setLocal(context: Context,language: String): Context{
        val locate=Locale(language)
        Locale.setDefault(locate)

        val config= Configuration()
        config.setLocale(locate)
        context.createConfigurationContext(config)
        return context
    }

}



object MyFileUtil {

    fun fileIsExists(strFile: String): Long {
        return try {
            val f = File(strFile)
            if (!f.exists()) {
                -1L
            }else{
                f.length()
            }

        } catch (_: Exception) {
            -1L
        }
    }

    fun saveStreamToFile(srcStream: InputStream, destStr: String) {
        var fos: OutputStream?=null
        try {
            fos=FileOutputStream(destStr)
            val buffer = ByteArray(1024)
            var length: Int
            while (srcStream.read(buffer).also { length = it } !=-1) {
                fos.write(buffer, 0, length)
            }

        } finally {
            fos?.close()
        }
    }


}


/*
object VibrateUtils {

    //震动milliseconds毫秒
    fun vibrate(context: Context, milliseconds: Long) {
         if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
             val vib =vibratorManager.defaultVibrator
             val effect=VibrationEffect.createOneShot(milliseconds,VibrationEffect.DEFAULT_AMPLITUDE)
              vib.vibrate(effect)
        } else {
            val vib=context.getSystemService(VIBRATOR_SERVICE) as Vibrator
             vib.vibrate(milliseconds)
        }

    }


    /**
     * 以pattern[]方式震动
     * @param repeat -1 不重复  0一直震动
     */
    fun vibrate(context: Context, pattern: LongArray, repeat: Int) {

        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            context.getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
        vib.vibrate(pattern, repeat)
    }

//取消震动

    //取消震动
    fun virateCancle(context: Context) {
        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager =
                context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vibratorManager.defaultVibrator
        } else {
            context.getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
        try {
            vib.cancel()
        } catch (e: Exception) {
            //e.printStackTrace()
        }
    }
}
*/

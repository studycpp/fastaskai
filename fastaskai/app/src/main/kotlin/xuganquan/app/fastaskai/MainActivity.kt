package xuganquan.app.fastaskai

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.navigation.findNavController
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import xuganquan.app.fastaskai.databinding.ActivityMainBinding
import xuganquan.app.fastaskai.model.AIchat

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)



        ///////////////////////////////////////////////////////////////////////////////
        MyConfig.initialContext(this)
        MyConfig.loadAllConfig()
        MyConfig.checkAndJustConfig()
        LocaleHelper.updateLanguage(this,MyConfig.theData.language)

        ////基本数据
        val packageInfo=packageManager.getPackageInfo(MyConst.C_app_name,0)
        if (MyConfig.theData.run_version!=packageInfo.longVersionCode) {
            if(MyConfig.theData.run_version<108){
                MyConfig.theData.ai_stt.apikey="tVe78NSEZ5PNI8bMMDE1awxsqvFDZaAcq7ceVuM1xCTFwkF7JDconaZswMdpoi0X"
                MyConfig[MyConfig.C_ai_apikey_stt]=MyConfig.theData.ai_stt.apikey

                MyConfig.theData.ai_stt.apisecret="RHKVckRVMfKQ1SpDivS3189qjT3oX4GmbEAzY+Uho47frog4iH6LYk5TOOc05qE6"
                MyConfig[MyConfig.C_ai_apisecret_stt]=MyConfig.theData.ai_stt.apisecret

                MyConfig.theData.ai_chat.apikey="cyL2tAydM3gL7ApYwpAEY6m2uF6FJrKjcRvivVizHFLiScaDDK1MRHTNjB0kAHe9"
                MyConfig[MyConfig.C_ai_apikey_chat]=MyConfig.theData.ai_chat.apikey

            }

            MyConfig.theData.run_version=packageInfo.longVersionCode
            MyConfig[MyConfig.C_run_version]=MyConfig.theData.run_version
        }

        getSupportActionBar()?.hide()

        val navView: BottomNavigationView = binding.navView

        val navController = findNavController(R.id.nav_host_client)
        /*
        // Passing each menu ID as a set of Ids because each
        // menu should be considered as top level destinations.

        val appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.navigation_home, R.id.navigation_option, R.id.navigation_about
            )
        )
        setupActionBarWithNavController(navController, appBarConfiguration)
        */
        navView.setupWithNavController(navController)
        ////////for language/////////////////////////////////////////////////////////////////
        val theMenu=navView.getMenu()
        theMenu.getItem(0).title=getString(R.string.title_home)
        theMenu.getItem(1).title=getString(R.string.title_option)
        theMenu.getItem(2).title=getString(R.string.title_about)
        /////////////////////////////////////////////////////////////////////////
        if(!checkPermissionsRecordAudio()){
            getPermissionsRecordAudio()
        }

        AIchat.run()
    }

    private fun checkPermissionsRecordAudio(): Boolean{
        return ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)== PackageManager.PERMISSION_GRANTED
    }

    private fun getPermissionsRecordAudio() {
        ActivityCompat.requestPermissions(this,arrayOf(Manifest.permission.RECORD_AUDIO),1234567890)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            1234567890-> {
                val granted = grantResults.isNotEmpty() && grantResults.all { it == PackageManager.PERMISSION_GRANTED }
                if (granted) {
                } else {
                    Toast.makeText(this,getString(R.string.str_without_record_permission), Toast.LENGTH_LONG).show()
                }
                return
            }
        }
    }


    override fun onResume() {
        super.onResume()

    }

    override fun onDestroy() {
        for(item in Mydata.qalist){
            MyUtil.deleteFile(item.question_file)
            MyUtil.deleteFile(item.answer_file)
        }
        super.onDestroy()
    }
}




package xuganquan.app.fastaskai.fragment


import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.AssetFileDescriptor
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import xuganquan.app.fastaskai.MyApplication
import xuganquan.app.fastaskai.Mydata
import xuganquan.app.fastaskai.QAData
import xuganquan.app.fastaskai.R
import xuganquan.app.fastaskai.databinding.FragmentHomeBinding
import xuganquan.app.fastaskai.dialog.MsgItemAdapter
import xuganquan.app.fastaskai.model.AIchat
import java.io.FileOutputStream
import java.lang.Thread.sleep
import kotlin.math.abs


class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!
    private var now_record_index=0

    private var isRecording:Boolean=false

    @RequiresApi(Build.VERSION_CODES.S)
    private var myRecorder: AudioRecord?=null
    private lateinit var  mViewModel: HomeUpdateViewModel

    private var click_down_time=0L
    private var click_up_time=0L

    private var mediaPlayer:MediaPlayer?=null
    private lateinit var mediafd:AssetFileDescriptor

    private var tts: TextToSpeech?=null

    private lateinit var theAdapter:MsgItemAdapter

    @RequiresApi(Build.VERSION_CODES.S)
    inner class recordThreadClass(): Thread() {
        override fun run() {
            if(now_record_index<0 ){
                return
            }
            val buffer =ByteArray(4096)
            val fileOutputStream=FileOutputStream(Mydata.qalist[now_record_index].question_file)
            try {
                while(isRecording){
                    val readNumber=myRecorder?.read(buffer, 0, 4096)
                    readNumber?.let {
                        if (it>0) {
                                fileOutputStream.write(buffer,0,readNumber)
                        }
                    }
                }
            } catch (_: Exception) {
                Log.e("asd","fileOutputStream")
            }
            finally {
                fileOutputStream.close()
            }
        }

    }



    @RequiresApi(Build.VERSION_CODES.S)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mViewModel=ViewModelProvider(requireActivity()).get(HomeUpdateViewModel::class.java)
        _binding = FragmentHomeBinding.inflate(inflater, container, false)

        val root: View = binding.root

        theAdapter= MsgItemAdapter()
        Thread{
            try {
                val myIntent = Intent(TextToSpeech.Engine.INTENT_ACTION_TTS_SERVICE)
                myIntent.setAction(TextToSpeech.Engine.ACTION_CHECK_TTS_DATA)
                requireActivity().startActivity(myIntent)
                sleep(1000L)
                tts= TextToSpeech(MyApplication.appContext, TextToSpeech.OnInitListener{
                        status->
                    if(status!= TextToSpeech.SUCCESS){
                        theAdapter.tts=null
                    }else{
                        theAdapter.tts=tts
                    }
                })
            }catch (_: Exception){}
        }.start()


        mViewModel.update_count.observe(viewLifecycleOwner) {
            updateUI()
        }

        return root
    }

    @RequiresApi(Build.VERSION_CODES.S)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        with(binding.idMsgView) {
            layoutManager =  LinearLayoutManager(context)
            adapter= theAdapter
        }

        mViewModel.startChatViewModel()
        mediafd=resources.assets.openFd("recordtip.mp3")

        mediaPlayer= MediaPlayer()
        mediaPlayer?.apply{
            reset()
            setDataSource(mediafd)
            prepare()
        }


        setEvent()

    }


    @RequiresApi(Build.VERSION_CODES.S)
    override fun onDestroyView() {
        mViewModel.stopChatViewModel()

        mediaPlayer?.apply {
            stop()
        }
        mediafd.close()

        myRecorder?.apply {
            stop()
        }
        tts?.apply {
            stop()
            shutdown()
        }
        _binding = null
        super.onDestroyView()
    }



    @SuppressLint("NotifyDataSetChanged")
    @RequiresApi(Build.VERSION_CODES.S)
    private fun updateUI() {

        val waitStrList=arrayOf(".","..","...","....",".....")
        var tempstr=waitStrList[0]
        when(AIchat.progressAsk) {
            0->{
                binding.idStartButton.text = getString(R.string.str_start)
                binding.idProgressbar.visibility= View.INVISIBLE
                if (ActivityCompat.checkSelfPermission(requireContext(),Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED){
                    binding.idStartButton.isEnabled = true
                }else{
                    binding.idStartButton.isEnabled=false
                }
            }
            10->{
                binding.idStartButton.text = getString(R.string.str_stop)
                binding.idProgressbar.visibility= View.VISIBLE

                Mydata.qalist[now_record_index].question_text = "......"
                Mydata.qalist[now_record_index].answer_text= "......"

                binding.idMsgView.adapter?.notifyItemChanged(now_record_index)/////now_record_index)
            }
            11->{
                //binding.idProgressbar.visibility= View.VISIBLE

                Mydata.qalist[now_record_index].question_text = "......"
                Mydata.qalist[now_record_index].answer_text= "......"

                binding.idMsgView.adapter?.notifyItemChanged(now_record_index)/////now_record_index)
            }
            21->{
                Mydata.qalist[now_record_index].question_text = AIchat.result_stt
                Mydata.qalist[now_record_index].answer_text = "......"
                if(AIchat.retInt==-1) {
                    //binding.idStartButton.isEnabled = false
                    binding.idMsgView.adapter?.notifyItemChanged(now_record_index)
                }else {
                    if(AIchat.result_stt!=""){
                        AIchat.progressAsk = 30
                        binding.idMsgView.adapter?.notifyItemChanged(now_record_index)
                        binding.idMsgView.scrollToPosition(now_record_index)
                    }else{
                        AIchat.progressAsk=0
                    }
                }

            }
            31->{
                Mydata.qalist[now_record_index].question_text=AIchat.result_stt
                if(AIchat.retInt==-1) {
                    //binding.idStartButton.isEnabled = false
                }else {
                    AIchat.progressAsk=0
                    Mydata.qalist[now_record_index].answer_text = AIchat.result_chat
                    binding.idMsgView.adapter?.notifyItemChanged(now_record_index)
                    binding.idMsgView.scrollToPosition(now_record_index)
                }

            }
            else->{}
        }

    }


    @SuppressLint("ClickableViewAccessibility","MissingPermission")
    @RequiresApi(Build.VERSION_CODES.S)
    private fun setEvent() {
        binding.idStartButton.setOnTouchListener{
            _,event->
            var ret=true
            when(event.action and MotionEvent.ACTION_MASK){
                MotionEvent.ACTION_DOWN->{
                    if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO)!= PackageManager.PERMISSION_GRANTED){
                        ActivityCompat.requestPermissions(requireActivity(),arrayOf(Manifest.permission.RECORD_AUDIO),1234567890)
                    }
                    if(myRecorder==null){
                        val bufferSize =AudioRecord.getMinBufferSize(16_000, AudioFormat.CHANNEL_IN_MONO,AudioFormat.ENCODING_PCM_16BIT)
                        myRecorder = AudioRecord(
                            MediaRecorder.AudioSource.DEFAULT,
                            16_000,
                            AudioFormat.CHANNEL_IN_MONO,
                            AudioFormat.ENCODING_PCM_16BIT,
                            bufferSize
                        )
                    }
                    if(!isRecording) {
                        if (tts?.isSpeaking==true){ tts?.stop()}
                        val now_file_base_name = String.format("%s/sound_%d",MyApplication.appCachePath,System.currentTimeMillis())
                        val item = QAData(now_file_base_name + "_question","......",now_file_base_name + "_answer","......")
                        Mydata.qalist.add(item)
                        now_record_index = Mydata.qalist.size - 1
                        binding.idMsgView.adapter?.notifyItemInserted(now_record_index)
                        AIchat.progressAsk=10
                        click_down_time= System.currentTimeMillis()
                        try {
                            mediaPlayer?.start()
                            myRecorder?.startRecording()
                            isRecording=true
                            recordThreadClass().start()

                        }catch (_: Exception){
                            isRecording=false
                            myRecorder?.stop()
                            AIchat.progressAsk=0
                        }

                    }
                }
                MotionEvent.ACTION_UP->{
                    binding.idStartButton.isEnabled=false
                    AIchat.progressAsk=11
                    click_up_time= System.currentTimeMillis()
                    var timeElapse=abs(click_up_time-click_down_time)
                    if(timeElapse>2000){
                        timeElapse=1L
                    }else{
                        timeElapse=2000L-timeElapse
                    }
                    /*
                    val scope= CoroutineScope(Dispatchers.Main)
                    scope.launch{}
                     */
                    Handler(Looper.getMainLooper()).postDelayed(
                        {
                            isRecording=false
                            myRecorder?.stop()
                            mediaPlayer?.start()
                            AIchat.inputFile = Mydata.qalist[now_record_index].question_file
                            AIchat.progressAsk = 20
                        },timeElapse
                    )
                }

                else -> {ret=false}
            }
            ret
        }
    }

}
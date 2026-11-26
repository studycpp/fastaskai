package xuganquan.app.fastaskai.fragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.RadioButton
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import xuganquan.app.fastaskai.MyConfig
import xuganquan.app.fastaskai.MyConst
import xuganquan.app.fastaskai.databinding.FragmentOptionBinding
import xuganquan.app.fastaskai.dialog.LanguageDialog
import xuganquan.app.fastaskai.dialog.UpdateDialog
import kotlin.math.abs

class OptionFragment : Fragment() {

    private var _binding: FragmentOptionBinding? = null
    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    private var optionChanged: Boolean = false

    private lateinit var  mModel: OptionUpdateViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mModel=ViewModelProvider(requireActivity()).get(OptionUpdateViewModel::class.java)
        _binding = FragmentOptionBinding.inflate(inflater, container, false)

        mModel.update_count.observe(viewLifecycleOwner) {
            updateUI()
        }

        return binding.root
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        updateUI()
        setUIEvent()

        if (MyConfig.theData.update_auto_enable) {
            val nowTime = System.currentTimeMillis()
            if (abs(nowTime-MyConfig.theData.update_auto_last_time) > MyConst.C_update_check_interval) {
                UpdateDialog.manualShow=false
                binding.idOptionUpdateButton.performClick()
            }
        }



    }
    fun updateUI() {
        binding.idOptionAiAutoUpdateCheckbox.isChecked=MyConfig.theData.ai_auto_update_enable

        binding.idOptionAiSttListRg.removeAllViews()
        for (i in 0 until MyConfig.sttAIList.size){
            val rb: RadioButton=RadioButton(requireContext())
            rb.id=i
            rb.text=MyConfig.sttAIList[i].ainame
            if(MyConfig.sttAIList[i].ainame==MyConfig.theData.ai_stt.ainame){
                rb.isChecked=true
            }
            binding.idOptionAiSttListRg.addView(rb)
        }

        binding.idOptionAiChatListRg.removeAllViews()
        for (i in 0 until MyConfig.chatAIList.size){
            val rb: RadioButton=RadioButton(requireContext())
            rb.id=i
            rb.text=MyConfig.chatAIList[i].ainame
            if(MyConfig.chatAIList[i].ainame==MyConfig.theData.ai_chat.ainame){
                rb.isChecked=true
            }
            binding.idOptionAiChatListRg.addView(rb)
        }


        binding.idOptionUpdateCheckbox.setOnCheckedChangeListener(null)
        binding.idOptionUpdateCheckbox.isChecked = MyConfig.theData.update_auto_enable


        val packageInfo= context?.packageManager?.getPackageInfo(MyConst.C_app_name,0)
        binding.idVersionText.text= String.format("fastaskai_v%s",packageInfo?.versionName)


    }

    @SuppressLint("NotifyDataSetChanged")
    fun setUIEvent(){
        binding.idOptionLanguage.setOnClickListener{
            activity?.apply {
                LanguageDialog().show(supportFragmentManager,null)
            }

        }


        binding.idOptionAiAutoUpdateCheckbox.setOnCheckedChangeListener { _, isChecked ->
            MyConfig.theData.ai_auto_update_enable = isChecked
            optionChanged=true
        }

        binding.idOptionAiSttListRg.setOnCheckedChangeListener{
                group,id->
            MyConfig.theData.ai_stt=MyConfig.sttAIList[id]
            optionChanged=true
        }

        binding.idOptionAiChatListRg.setOnCheckedChangeListener{
            group,id->
            MyConfig.theData.ai_chat=MyConfig.chatAIList[id]
            optionChanged=true
        }

        binding.idOptionUpdateCheckbox.setOnCheckedChangeListener { _, isChecked ->
            MyConfig.theData.update_auto_enable = isChecked
            optionChanged=true
        }

        ////////////////////////////////////////
        binding.idOptionUpdateButton.setOnClickListener {
            if (UpdateDialog.showing) return@setOnClickListener
            UpdateDialog.showing=true
            MyConfig.theData.update_auto_last_time = System.currentTimeMillis()
            optionChanged=true
            activity?.let { UpdateDialog().show(it.supportFragmentManager,null) }
        }

    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onResume() {
        super.onResume()
    }

    override fun onPause() {
        if(optionChanged){
            MyConfig.saveAllConfig()
            optionChanged=false
        }
        super.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
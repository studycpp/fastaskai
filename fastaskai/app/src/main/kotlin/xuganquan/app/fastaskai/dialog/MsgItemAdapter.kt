package xuganquan.app.fastaskai.dialog

import android.speech.tts.TextToSpeech
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import xuganquan.app.fastaskai.Mydata
import xuganquan.app.fastaskai.R

class MsgItemAdapter():RecyclerView.Adapter<MsgItemAdapter.ViewHolder>(){
    private lateinit var binding: View

    var tts: TextToSpeech?=null


    inner class ViewHolder(view: View):RecyclerView.ViewHolder(view){
        val question_tv:TextView = view.findViewById(R.id.id_msg_right_text)
        val answer_tv:TextView = view.findViewById(R.id.id_msg_left_text)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        binding = LayoutInflater.from(parent.context).inflate(R.layout.chat_item, parent, false)
        val viewHolder = ViewHolder(binding)
        return viewHolder

    }


    override fun onBindViewHolder(holder:ViewHolder, position: Int) {
        val msg=Mydata.qalist[position]
        holder.question_tv.text = msg.question_text
        holder.question_tv.setOnClickListener{
            Thread {
                try {
                   tts?.let {
                       if (it.isSpeaking==true){
                           it.stop()
                       }else{
                           it.speak(holder.question_tv.text, TextToSpeech.QUEUE_FLUSH,null,null)
                       }

                   }
                } catch (_: Exception) {
                }
            }.start()
        }
        holder.answer_tv.text = msg.answer_text
        holder.answer_tv.setOnClickListener{
            Thread {
                try {
                    tts?.let {
                        if (it.isSpeaking==true){
                            it.stop()
                        }else{
                            it.speak(holder.answer_tv.text, TextToSpeech.QUEUE_FLUSH,null,null)
                        }
                    }
                } catch (_: Exception) {
                }
            }.start()
        }
    }


    override fun getItemCount(): Int = Mydata.qalist.size
}
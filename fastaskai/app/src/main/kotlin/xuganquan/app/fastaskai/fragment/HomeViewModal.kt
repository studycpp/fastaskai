package xuganquan.app.fastaskai.fragment

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import java.lang.Thread.sleep

class HomeUpdateViewModel : ViewModel() {
    val update_count= MutableLiveData<Int>(0)
    private var thread_sign=false
    fun startChatViewModel(){
        thread_sign=true
        Thread{
            while(thread_sign){
                update_count.postValue (1)
                sleep(500)
            }
        }.start()
    }

    fun stopChatViewModel(){
        thread_sign=false
    }

}

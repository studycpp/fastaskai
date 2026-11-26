package xuganquan.app.fastaskai.model

import java.lang.Thread.sleep


object  AIchat{
    var progressAsk=0
    var inputFile=""
    var result_stt=""
    var result_chat=""
    var retInt=-1


    fun run(){
        Thread {
            while (true) {
                when (progressAsk) {
                    20 -> {
                        progressAsk=21
                        retInt=-1
                        result_stt=""
                        result_chat=""
                        //////////////////////////////////////////////////////////
                        iatModelWebSocket.start(inputFile)
                        var waitTime=20_00
                        while(retInt==-1 && waitTime>0){
                            sleep(10L)
                            waitTime--
                        }
                        retInt=0
                    //////////////////////////////////////////////////////////
                    }

                    30 -> {
                        progressAsk=31
                        retInt=-1
                        result_chat=""
                        ChatModel.start()
                        var waitTime=20_00
                        while(retInt==-1 && waitTime>0){
                            sleep(10L)
                            waitTime--
                        }
                        retInt=0
                    }

                    else -> sleep(10L)
                }
            }

        }.start()
    }

}
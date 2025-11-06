package ao.co.isptec.aplm.callrecorder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.TelephonyManager
import android.util.Log

class CallReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val state = intent.getStringExtra(TelephonyManager.EXTRA_STATE)
        val number = intent.getStringExtra(Intent.EXTRA_PHONE_NUMBER)
            ?: intent.getStringExtra(TelephonyManager.EXTRA_INCOMING_NUMBER)

        when (state) {
            TelephonyManager.EXTRA_STATE_RINGING -> {
                Log.d("CALL_RECEIVER", "Chamada recebida de: $number")
            }
            TelephonyManager.EXTRA_STATE_OFFHOOK -> {
                Log.d("CALL_RECEIVER", "Chamada ativa com: $number")
                val serviceIntent = Intent(context, CallRecordService::class.java)
                serviceIntent.putExtra("number", number)
                context.startService(serviceIntent)
            }
            TelephonyManager.EXTRA_STATE_IDLE -> {
                Log.d("CALL_RECEIVER", "Chamada terminada.")
                val serviceIntent = Intent(context, CallRecordService::class.java)
                context.stopService(serviceIntent)
            }
        }
    }
}

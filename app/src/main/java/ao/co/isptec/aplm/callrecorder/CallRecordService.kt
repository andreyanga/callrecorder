package ao.co.isptec.aplm.callrecorder

import android.app.Service
import android.content.Intent
import android.media.MediaRecorder
import android.os.Environment
import android.os.IBinder
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class CallRecordService : Service() {

    private var recorder: MediaRecorder? = null
    private var outputFile: String? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val number = intent?.getStringExtra("number") ?: "unknown"
        startRecording(number)
        return START_STICKY
    }

    private fun startRecording(number: String) {
        try {
            val dir = File(getExternalFilesDir(Environment.DIRECTORY_MUSIC), "CallRecords")
            if (!dir.exists()) dir.mkdirs()

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            outputFile = "${dir.absolutePath}/Call_${number}_$timestamp.mp3"

            recorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setOutputFile(outputFile)
                prepare()
                start()
            }

            Log.d("CALL_RECORDER", "Gravação iniciada: $outputFile")
        } catch (e: Exception) {
            Log.e("CALL_RECORDER", "Erro ao iniciar gravação: ${e.message}")
        }
    }

    private fun stopRecording() {
        try {
            recorder?.apply {
                stop()
                release()
            }
            recorder = null
            Log.d("CALL_RECORDER", "Gravação finalizada: $outputFile")
        } catch (e: Exception) {
            Log.e("CALL_RECORDER", "Erro ao finalizar gravação: ${e.message}")
        }
    }

    override fun onDestroy() {
        stopRecording()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

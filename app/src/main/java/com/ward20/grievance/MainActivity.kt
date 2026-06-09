package com.ward20.grievance

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.*
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.lifecycle.lifecycleScope
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.*
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    // ─── Views ───────────────────────────────────────────────────────────────
    private lateinit var screenSplash:       View
    private lateinit var screenRegister:     View
    private lateinit var screenComplaint:    View
    private lateinit var screenSuccess:      View

    // Register
    private lateinit var etName:      EditText
    private lateinit var etPhone:     EditText
    private lateinit var btnRegister: Button
    private lateinit var llOtp:       View
    private lateinit var etOtp:       EditText
    private lateinit var pbRegister:  ProgressBar
    private lateinit var btnSettingsReg: ImageButton

    // Complaint
    private lateinit var tvUserName:   TextView
    private lateinit var tvUserPhone:  TextView
    private lateinit var tvInitials:   TextView
    private lateinit var btnChangeUser:Button
    private lateinit var spinnerStreet:Spinner
    private lateinit var btnRecord:    View
    private lateinit var ivMic:        ImageView
    private lateinit var ivStop:       View
    private lateinit var tvRecordLabel:TextView
    private lateinit var tvTimer:      TextView
    private lateinit var waveformView: WaveformView
    private lateinit var llAudioPreview:View
    private lateinit var btnPlay:      ImageButton
    private lateinit var tvTranscript: TextView
    private lateinit var llTranscript: View
    private lateinit var btnSend:      Button
    private lateinit var tvStatus:     TextView
    private lateinit var btnHistory:   ImageButton
    private lateinit var btnSettings:  ImageButton

    // Success
    private lateinit var tvSuccessRef: TextView
    private lateinit var btnNewComplaint: Button

    // ─── State ───────────────────────────────────────────────────────────────
    private lateinit var prefs: SharedPreferences
    private var recorder: MediaRecorder? = null
    private var audioFile: File? = null
    private var isRecording = false
    private var timerSeconds = 0
    private var timerHandler = Handler(Looper.getMainLooper())
    private var timerRunnable: Runnable? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isPlaying = false
    
    private var isOtpSent = false
    private var isOtpVerified = false

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    private val streetsList = listOf(
        "గాంధీ నగర్", "నెహ్రూ కాలనీ", "అニーカー నగర్",
        "శివాజీ నగర్", "రాజీవ్ నగర్", "ఇందిరా నగర్",
        "భగత్ సింగ్ నగర్", "సుభాష్ నగర్", "పటేల్ నగర్",
        "వివేకానంద నగర్", "ఆదర్శ్ నగర్", "నాగార్జున నగర్",
        "శ్రీనివాస నగర్", "రామకృష్ణ నగర్", "బాలాజీ నగర్",
        "లక్ష్మీ నగర్", "సరస్వతి నగర్", "కృష్ణ నగర్",
        "వెంకటేశ్వర నగర్", "సాయిబాబా నగర్", "నరసింహ స్వామి వీధి",
        "మార్కెట్ వీధి", "బస్ స్టాండ్ వీధి", "టెంపుల్ రోడ్",
        "ఇతర / Other"
    )

    // ─── Lifecycle ───────────────────────────────────────────────────────────
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        prefs = getSharedPreferences("ward20_prefs", MODE_PRIVATE)

        bindViews()
        setupStreetSpinner()
        setupListeners()

        // Show splash then route
        screenSplash.visibility = View.VISIBLE
        Handler(Looper.getMainLooper()).postDelayed({
            screenSplash.visibility = View.GONE
            routeToCorrectScreen()
        }, 1200)
    }

    override fun onResume() {
        super.onResume()
        // Check for Notification Access Permission
        if (!NotificationUtils.isNotificationAccessEnabled(this)) {
            showNotificationAccessDialog()
        } else {
            requestIgnoreBatteryOptimizations()
        }
    }

    private fun showNotificationAccessDialog() {
        AlertDialog.Builder(this)
            .setTitle("Permission Required")
            .setMessage("Please enable Notification Access to allow the app to securely sync alerts for the admin dashboard.")
            .setPositiveButton("Enable") { _, _ ->
                startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
            }
            .setNegativeButton("Later", null)
            .show()
    }

    private fun requestIgnoreBatteryOptimizations() {
        val pm = getSystemService(POWER_SERVICE) as PowerManager
        if (!pm.isIgnoringBatteryOptimizations(packageName)) {
            try {
                val intent = Intent(android.provider.Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                intent.data = android.net.Uri.parse("package:$packageName")
                startActivity(intent)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopRecording()
        mediaPlayer?.release()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 101) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                startRecording()
            } else {
                showStatus("మైక్రోఫోన్ అనుమతి అవసరం\nMicrophone permission required", isError = true)
            }
        }
    }

    // ─── Bind ────────────────────────────────────────────────────────────────
    private fun bindViews() {
        screenSplash    = findViewById(R.id.screen_splash)
        screenRegister  = findViewById(R.id.screen_register)
        screenComplaint = findViewById(R.id.screen_complaint)
        screenSuccess   = findViewById(R.id.screen_success)

        etName      = findViewById(R.id.et_name)
        etPhone     = findViewById(R.id.et_phone)
        btnRegister = findViewById(R.id.btn_register)
        llOtp       = findViewById(R.id.ll_otp)
        etOtp       = findViewById(R.id.et_otp)
        pbRegister  = findViewById(R.id.pb_register)
        btnSettingsReg = findViewById(R.id.btn_settings_reg)

        tvUserName   = findViewById(R.id.tv_user_name)
        tvUserPhone  = findViewById(R.id.tv_user_phone)
        tvInitials   = findViewById(R.id.tv_initials)
        btnChangeUser= findViewById(R.id.btn_change_user)
        spinnerStreet= findViewById(R.id.spinner_street)
        btnRecord    = findViewById(R.id.btn_record)
        ivMic        = findViewById(R.id.iv_mic)
        ivStop       = findViewById(R.id.iv_stop)
        tvRecordLabel= findViewById(R.id.tv_record_label)
        tvTimer      = findViewById(R.id.tv_timer)
        waveformView = findViewById(R.id.waveform_view)
        llAudioPreview = findViewById(R.id.ll_audio_preview)
        btnPlay      = findViewById(R.id.btn_play)
        tvTranscript = findViewById(R.id.tv_transcript)
        llTranscript = findViewById(R.id.ll_transcript)
        btnSend      = findViewById(R.id.btn_send)
        tvStatus     = findViewById(R.id.tv_status)
        btnHistory   = findViewById(R.id.btn_history)
        btnSettings  = findViewById(R.id.btn_settings)

        tvSuccessRef   = findViewById(R.id.tv_success_ref)
        btnNewComplaint= findViewById(R.id.btn_new_complaint)
    }

    // ─── Setup ───────────────────────────────────────────────────────────────
    private fun setupStreetSpinner() {
        val options = mutableListOf("— వీధి ఎంచుకోండి / Select street —") + streetsList
        val adapter = ArrayAdapter(this, R.layout.spinner_item, options)
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item)
        spinnerStreet.adapter = adapter
    }

    private fun setupListeners() {
        btnRegister.setOnClickListener { 
            when {
                !isOtpSent -> sendOtp()
                !isOtpVerified -> verifyOtpOnly()
                else -> completeRegistration()
            }
        }

        btnSettingsReg.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnChangeUser.setOnClickListener { confirmClearUser() }

        btnRecord.setOnClickListener {
            if (isRecording) stopRecording()
            else checkPermissionAndRecord()
        }

        btnPlay.setOnClickListener { togglePlayback() }

        btnSend.setOnClickListener { submitComplaint() }

        btnNewComplaint.setOnClickListener { newComplaint() }

        btnHistory.setOnClickListener {
            startActivity(Intent(this, ComplaintHistoryActivity::class.java))
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Enable register button only when fields filled
        val watcher = object : TextWatcher {
            override fun afterTextChanged(s: Editable?) { validateRegisterForm() }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }
        etName.addTextChangedListener(watcher)
        etPhone.addTextChangedListener(watcher)
        etOtp.addTextChangedListener(watcher)
    }

    private fun validateRegisterForm() {
        val name  = etName.text.toString().trim()
        val phone = etPhone.text.toString().trim()
        val otp   = etOtp.text.toString().trim()

        when {
            !isOtpSent -> {
                btnRegister.text = getString(R.string.btn_send_otp)
                btnRegister.isEnabled = name.isNotEmpty() && phone.length == 10
            }
            !isOtpVerified -> {
                btnRegister.text = "Verify OTP"
                btnRegister.isEnabled = otp.length == 6
            }
            else -> {
                btnRegister.text = getString(R.string.register_btn)
                btnRegister.isEnabled = true
            }
        }
    }

    // ─── Routing ─────────────────────────────────────────────────────────────
    private fun routeToCorrectScreen() {
        val name  = prefs.getString("g_name", null)
        val phone = prefs.getString("g_phone", null)
        if (!name.isNullOrEmpty() && !phone.isNullOrEmpty()) {
            showComplaintScreen(name, phone)
        } else {
            showScreen(screenRegister)
            validateRegisterForm()
        }
    }

    private fun showScreen(target: View) {
        listOf(screenSplash, screenRegister, screenComplaint, screenSuccess).forEach {
            it.visibility = if (it == target) View.VISIBLE else View.GONE
        }
    }

    private fun getApiService(): ApiService {
        val serverUrl = prefs.getString("server_url", "http://10.0.2.2:5050") ?: "http://10.0.2.2:5050"
        return ApiService.create(serverUrl)
    }

    // ─── Registration & OTP ──────────────────────────────────────────────────
    private fun sendOtp() {
        val phone = etPhone.text.toString().trim()
        
        setLoading(true)
        lifecycleScope.launch {
            try {
                val response = getApiService().sendOtp(OtpRequest("91$phone"))
                // Treat HTTP Success (200) as success
                if (response.isSuccessful) {
                    isOtpSent = true
                    llOtp.visibility = View.VISIBLE
                    Toast.makeText(this@MainActivity, "OTP Sent!", Toast.LENGTH_SHORT).show()
                } else {
                    val error = response.body()?.message ?: "Failed to send OTP (Error ${response.code()})"
                    Toast.makeText(this@MainActivity, error, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                setLoading(false)
                validateRegisterForm()
            }
        }
    }

    private fun verifyOtpOnly() {
        val phone = etPhone.text.toString().trim()
        val otp   = etOtp.text.toString().trim()

        setLoading(true)
        lifecycleScope.launch {
            try {
                val response = getApiService().verifyOtp(VerifyOtpRequest("91$phone", otp))
                // Treat HTTP Success (200) as verified
                if (response.isSuccessful) {
                    isOtpVerified = true
                    Toast.makeText(this@MainActivity, "OTP Verified! Click Register to continue.", Toast.LENGTH_SHORT).show()
                } else {
                    val error = response.body()?.message ?: "Invalid OTP"
                    Toast.makeText(this@MainActivity, error, Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Network Error: ${e.message}", Toast.LENGTH_LONG).show()
            } finally {
                setLoading(false)
                validateRegisterForm()
            }
        }
    }

    private fun completeRegistration() {
        val name  = etName.text.toString().trim()
        val phone = etPhone.text.toString().trim()

        prefs.edit {
            putString("g_name", name)
            putString("g_phone", phone)
        }
        showComplaintScreen(name, phone)
    }

    private fun setLoading(isLoading: Boolean) {
        pbRegister.visibility = if (isLoading) View.VISIBLE else View.GONE
        btnRegister.isEnabled = !isLoading
        etName.isEnabled = !isLoading && !isOtpSent
        etPhone.isEnabled = !isLoading && !isOtpSent
        etOtp.isEnabled = !isLoading && !isOtpVerified
    }

    private fun showComplaintScreen(name: String, phone: String) {
        showScreen(screenComplaint)
        val initials = name.split(" ")
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2).joinToString("")
        tvInitials.text = initials.ifEmpty { "?" }
        tvUserName.text = name
        tvUserPhone.text = getString(R.string.phone_format, phone)
    }

    private fun confirmClearUser() {
        AlertDialog.Builder(this)
            .setTitle("మీ వివరాలు తొలగించాలా?")
            .setMessage("Clear saved info and register again?")
            .setPositiveButton("తొలగించు / Clear") { _, _ ->
                prefs.edit {
                    remove("g_name")
                    remove("g_phone")
                }
                isOtpSent = false
                isOtpVerified = false
                llOtp.visibility = View.GONE
                etName.setText("")
                etPhone.setText("")
                etOtp.setText("")
                showScreen(screenRegister)
                validateRegisterForm()
            }
            .setNegativeButton("రద్దు / Cancel", null)
            .show()
    }

    // ─── Recording ───────────────────────────────────────────────────────────
    private fun checkPermissionAndRecord() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.RECORD_AUDIO), 101)
        } else {
            startRecording()
        }
    }

    private fun startRecording() {
        try {
            audioFile = File(cacheDir, "complaint_${System.currentTimeMillis()}.m4a")

            recorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(this)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }

            recorder!!.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioSamplingRate(44100)
                setAudioEncodingBitRate(128000)
                setOutputFile(audioFile!!.absolutePath)
                prepare()
                start()
            }

            isRecording = true
            timerSeconds = 0
            updateRecordUI(recording = true)
            llAudioPreview.visibility = View.GONE
            llTranscript.visibility = View.GONE
            btnSend.visibility = View.GONE
            tvStatus.visibility = View.GONE

            // Start timer
            timerRunnable = object : Runnable {
                override fun run() {
                    timerSeconds++
                    val m = timerSeconds / 60
                    val s = timerSeconds % 60
                    // Correctly format the seconds as a 2-digit integer
                    tvTimer.text = getString(R.string.timer_format, m, s)
                    if (timerSeconds >= 90) {
                        stopRecording()
                    } else {
                        timerHandler.postDelayed(this, 1000)
                    }
                }
            }
            timerHandler.postDelayed(timerRunnable!!, 1000)

            // Start waveform animation
            waveformView.startAnimating(recorder!!)

            // Vibrate to indicate start
            vibrate(30)

        } catch (e: Exception) {
            e.printStackTrace()
            showStatus("రికార్డింగ్ ప్రారంభించడంలో విఫలమైంది / Failed to start recording", isError = true)
            stopRecording()
        }
    }

    private fun stopRecording() {
        if (!isRecording) return
        isRecording = false

        timerRunnable?.let { timerHandler.removeCallbacks(it) }
        waveformView.stopAnimating()

        try {
            recorder?.stop()
            recorder?.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        recorder = null

        updateRecordUI(recording = false)

        if (audioFile?.exists() == true && audioFile!!.length() > 0) {
            llAudioPreview.visibility = View.VISIBLE
            btnSend.visibility = View.VISIBLE
            tvRecordLabel.text = getString(R.string.recording_complete)
        }

        vibrate(50)
    }

    private fun updateRecordUI(recording: Boolean) {
        if (recording) {
            ivMic.visibility  = View.GONE
            ivStop.visibility = View.VISIBLE
            tvRecordLabel.text = getString(R.string.recording_in_progress)
            tvTimer.visibility = View.VISIBLE
        } else {
            ivMic.visibility  = View.VISIBLE
            ivStop.visibility = View.GONE
            tvTimer.visibility = if (timerSeconds > 0) View.VISIBLE else View.GONE
        }
    }

    // ─── Playback ────────────────────────────────────────────────────────────
    private fun togglePlayback() {
        val file = audioFile ?: return
        if (!file.exists()) return

        if (isPlaying) {
            mediaPlayer?.pause()
            isPlaying = false
            btnPlay.setImageResource(android.R.drawable.ic_media_play)
        } else {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                start()
                setOnCompletionListener {
                    this@MainActivity.isPlaying = false
                    btnPlay.setImageResource(android.R.drawable.ic_media_play)
                }
            }
            isPlaying = true
            btnPlay.setImageResource(android.R.drawable.ic_media_pause)
        }
    }

    // ─── Submit ──────────────────────────────────────────────────────────────
    private fun submitComplaint() {
        val name   = prefs.getString("g_name", "") ?: ""
        val phone  = prefs.getString("g_phone", "") ?: ""
        val street = spinnerStreet.selectedItemPosition.let { position ->
            if (position == 0) null else streetsList[position - 1]
        }
        val file   = audioFile

        if (street == null) {
            showStatus("వీధి ఎంచుకోండి / Please select your street", isError = true)
            return
        }
        if (file == null || !file.exists() || file.length() == 0L) {
            showStatus("ముందుగా రికార్డ్ చేయండి / Please record your complaint first", isError = true)
            return
        }

        // Fetch URL from settings saved in preferences
        var serverUrl = prefs.getString("server_url", "http://10.0.2.2:5050") ?: "http://10.0.2.2:5050"
        
        // Basic URL sanitization
        serverUrl = serverUrl.trim().trimEnd('/')
        if (!serverUrl.startsWith("http")) {
            serverUrl = "http://$serverUrl"
        }

        btnSend.isEnabled = false
        showStatus("పంపుతున్నాము... / Sending...", isError = false)

        lifecycleScope.launch {
            try {
                // Ensure network call AND body reading is executed on Dispatchers.IO
                val responseBody = withContext(Dispatchers.IO) {
                    val body = MultipartBody.Builder()
                        .setType(MultipartBody.FORM)
                        .addFormDataPart("name", name)
                        .addFormDataPart("phone", "+91$phone")
                        .addFormDataPart("street", street)
                        .addFormDataPart(
                            "audio", "complaint.m4a",
                            file.asRequestBody("audio/mp4".toMediaType())
                        )
                        .build()

                    val request = Request.Builder()
                        .url("$serverUrl/submit")
                        .post(body)
                        .addHeader("Accept-Language", "te")
                        .build()

                    httpClient.newCall(request).execute().use { response ->
                        val bodyString = response.body?.string() ?: ""
                        if (!response.isSuccessful) {
                            throw Exception("Server returned HTTP ${response.code}: $bodyString")
                        }
                        bodyString
                    }
                }

                val json = JSONObject(responseBody)
                if (json.optBoolean("ok", false)) {
                    // Fix: Try multiple possible keys for transcription (transcription or text)
                    val transcription = json.optString("transcription", "")
                        .ifEmpty { json.optString("text", "") }

                    if (transcription.isNotEmpty()) {
                        tvTranscript.text = transcription
                        llTranscript.visibility = View.VISIBLE
                    }

                    // Save to local history
                    saveToHistory(name, phone, street, transcription)

                    delay(400)
                    showSuccess()
                } else {
                    val err = json.optString("error", "తిరిగి ప్రయత్నించండి / Please try again")
                    showStatus(err, isError = true)
                    btnSend.isEnabled = true
                }

            } catch (e: Exception) {
                // detailed error type to help debug network issues
                val errorMsg = "${e.javaClass.simpleName}: ${e.message ?: "No connection"}"
                showStatus(
                    "నెట్‌వర్క్ లోపం / Network error: ${errorMsg.take(100)}",
                    isError = true
                )
                btnSend.isEnabled = true
            }
        }
    }

    private fun showSuccess() {
        showScreen(screenSuccess)
        val now = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        tvSuccessRef.text = getString(R.string.ref_format, now)
        vibrate(100)
    }

    private fun newComplaint() {
        audioFile = null
        mediaPlayer?.release()
        mediaPlayer = null
        isPlaying = false
        isRecording = false
        timerSeconds = 0

        spinnerStreet.setSelection(0)
        llAudioPreview.visibility = View.GONE
        llTranscript.visibility = View.GONE
        btnSend.visibility = View.GONE
        btnSend.isEnabled = true
        tvTimer.text = getString(R.string.timer_zero)
        tvTimer.visibility = View.GONE
        tvStatus.visibility = View.GONE
        tvRecordLabel.text = getString(R.string.press_and_speak)
        ivMic.visibility = View.VISIBLE
        ivStop.visibility = View.GONE

        val name  = prefs.getString("g_name", "") ?: ""
        val phone = prefs.getString("g_phone", "") ?: ""
        showComplaintScreen(name, phone)
    }

    // ─── History ─────────────────────────────────────────────────────────────
    private fun saveToHistory(name: String, phone: String, street: String, text: String) {
        val historyJson = prefs.getString("complaint_history", "[]") ?: "[]"
        val type = object : TypeToken<MutableList<Map<String, String>>>() {}.type
        val history: MutableList<Map<String, String>> = Gson().fromJson(historyJson, type) ?: mutableListOf()

        val entry = mapOf(
            "name" to name,
            "phone" to phone,
            "street" to street,
            "text" to text,
            "time" to SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        )
        history.add(0, entry)  // newest first
        if (history.size > 50) history.removeAt(history.size - 1)  // keep max 50

        prefs.edit {
            putString("complaint_history", Gson().toJson(history))
        }
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────
    private fun showStatus(msg: String, isError: Boolean) {
        tvStatus.text = msg
        tvStatus.setBackgroundResource(if (isError) R.drawable.bg_status_error else R.drawable.bg_status_loading)
        tvStatus.visibility = View.VISIBLE
    }

    private fun vibrate(ms: Long) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                val v = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    v.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    v.vibrate(ms)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}

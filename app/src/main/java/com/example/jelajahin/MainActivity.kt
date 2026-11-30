package com.example.jelajahin

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private enum class AppScreen {
        SPLASH, AUTH, MAIN_TABS, DESTINATION_DETAIL, BOOKING_WIZARD
    }

    private lateinit var rootContainer: FrameLayout
    private var currentScreen: AppScreen = AppScreen.SPLASH
    private var activeTabIndex: Int = 0
    private var bookingStep: Int = 1

    // State Booking Wizard
    private var selectedDate: String = "Sabtu, 25 Mei 2026"
    private var selectedSession: String = "10:00 - 18:00 WIB"
    private var visitorCount: Int = 2
    private var formName: String = "Nanai"
    private var formEmail: String = "nanai@gmail.com"
    private var formPhone: String = "+62 812-3456-7890"
    private var formNotes: String = ""

    // State Filter Wahana
    private var rideSearchQuery: String = ""
    private var rideCategoryFilter: String = "Semua"

    private val handler = Handler(Looper.getMainLooper())
    private var splashProgress = 0
    private var splashDone = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        rootContainer = FrameLayout(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(JelajahinPalette.BG_PAGE)
        }
        setContentView(rootContainer)

        setupBackHandler()
        renderCurrentScreen()
    }

    private fun setupBackHandler() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                when (currentScreen) {
                    AppScreen.BOOKING_WIZARD -> {
                        if (bookingStep > 1) {
                            bookingStep--
                            renderCurrentScreen()
                        } else {
                            currentScreen = AppScreen.MAIN_TABS
                            renderCurrentScreen()
                        }
                    }
                    AppScreen.DESTINATION_DETAIL -> {
                        currentScreen = AppScreen.MAIN_TABS
                        renderCurrentScreen()
                    }
                    AppScreen.MAIN_TABS -> {
                        if (activeTabIndex != 0) {
                            activeTabIndex = 0
                            renderCurrentScreen()
                        } else {
                            finish()
                        }
                    }
                    else -> finish()
                }
            }
        })
    }

    private fun renderCurrentScreen() {
        rootContainer.removeAllViews()
        when (currentScreen) {
            AppScreen.SPLASH -> buildSplashScreen()
            AppScreen.AUTH -> buildAuthScreen()
            AppScreen.MAIN_TABS -> buildMainTabsScreen()
            AppScreen.DESTINATION_DETAIL -> buildDestinationDetailScreen()
            AppScreen.BOOKING_WIZARD -> buildBookingWizardScreen()
        }
    }

    // =========================================================================
    // 1. SPLASH SCREEN DUFAN (LOGO + LOADING 0-100% + MULAI PETUALANGAN)
    // =========================================================================
    private fun buildSplashScreen() {
        window.statusBarColor = JelajahinPalette.BLUE_DARK

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            background = JelajahinUiKit.gradientBox(
                JelajahinPalette.BLUE_DARK,
                JelajahinPalette.BLUE_PRIMARY,
                0f
            )
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(36), dp(24), dp(28))
        }

        // Lingkaran Logo
        val logoCircle = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(96), dp(96))
            background = JelajahinUiKit.roundedBox(JelajahinPalette.WHITE, dp(48).toFloat())
            elevation = dp(6).toFloat()
        }
        val ivLogo = ImageView(this).apply {
            layoutParams = FrameLayout.LayoutParams(dp(64), dp(64), Gravity.CENTER)
            val customLogoId = resources.getIdentifier("logo_jelajahin", "drawable", packageName)
            setImageResource(if (customLogoId != 0) customLogoId else R.drawable.ic_logo_jelajahin)
        }
        logoCircle.addView(ivLogo)
        container.addView(logoCircle)
        container.addView(JelajahinUiKit.verticalSpace(this, 14))

        // Badge Ancol
        container.addView(
            JelajahinUiKit.createBadge(
                this,
                "★  TAMAN IMPIAN JAYA ANCOL",
                Color.parseColor("#2468BD"),
                JelajahinPalette.WHITE
            )
        )
        container.addView(JelajahinUiKit.verticalSpace(this, 10))

        // Judul Besar JELAJAHIN
        val tvTitle = TextView(this).apply {
            text = "JELAJAHIN"
            textSize = 32f
            letterSpacing = 0.06f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.WHITE)
            gravity = Gravity.CENTER
        }
        val tvSub = TextView(this).apply {
            text = "Jelajahi Keseruan, Kelola Kunjunganmu\nSistem Reservasi Wisata & Hospitality Cerdas Dufan"
            textSize = 13f
            setTextColor(Color.parseColor("#DBEAFE"))
            gravity = Gravity.CENTER
            setLineSpacing(dp(3).toFloat(), 1f)
        }
        container.addView(tvTitle)
        container.addView(JelajahinUiKit.verticalSpace(this, 6))
        container.addView(tvSub)
        container.addView(JelajahinUiKit.verticalSpace(this, 20))

        // Kartu Showcase Destinasi Dufan
        val showcaseCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            background = JelajahinUiKit.gradientBox(
                Color.parseColor("#0D3B7A"),
                Color.parseColor("#1E40AF"),
                dp(18).toFloat()
            )
            setPadding(dp(16), dp(16), dp(16), dp(16))
        }

        val topPillRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        topPillRow.addView(
            JelajahinUiKit.createBadge(this, "● 30 Wahana Buka", JelajahinPalette.WHITE, JelajahinPalette.TEXT_DARK)
        )
        topPillRow.addView(View(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(8), 1)
        })
        topPillRow.addView(
            JelajahinUiKit.createBadge(this, "⚡ Fast Track Aktif", JelajahinPalette.AMBER_SOLID, JelajahinPalette.TEXT_DARK)
        )
        showcaseCard.addView(topPillRow)
        showcaseCard.addView(JelajahinUiKit.verticalSpace(this, 14))

        val tvShowcaseTitle = TextView(this).apply {
            text = "Dunia Fantasi (Dufan)"
            textSize = 18f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.WHITE)
        }
        val tvShowcaseInfo = TextView(this).apply {
            text = "📍 Ancol, Jakarta Utara  •  ⏱ Rata-rata Antrean 15 Mnt"
            textSize = 12f
            setTextColor(Color.parseColor("#BFDBFE"))
        }
        showcaseCard.addView(tvShowcaseTitle)
        showcaseCard.addView(JelajahinUiKit.verticalSpace(this, 4))
        showcaseCard.addView(tvShowcaseInfo)
        container.addView(showcaseCard)
        container.addView(JelajahinUiKit.verticalSpace(this, 14))

        // 3 Mini Feature Cards (E-Tiket Instan, Live Antrean, Navigasi Interaktif)
        val featureRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        val features = listOf("🎫\nE-Tiket\nInstan", "⏱\nLive\nAntrean", "🧭\nNavigasi\nInteraktif")
        features.forEachIndexed { idx, item ->
            val box = TextView(this).apply {
                text = item
                textSize = 11f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.WHITE)
                gravity = Gravity.CENTER
                background = JelajahinUiKit.roundedBox(
                    Color.parseColor("#2163B5"),
                    dp(14).toFloat(),
                    Color.parseColor("#4B89D6"),
                    dp(1)
                )
                setPadding(dp(8), dp(12), dp(8), dp(12))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx < 2) rightMargin = dp(8)
                }
            }
            featureRow.addView(box)
        }
        container.addView(featureRow)
        container.addView(JelajahinUiKit.verticalSpace(this, 22))

        // Area Loading 0-100%
        val loadingBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            background = JelajahinUiKit.roundedBox(Color.parseColor("#0F3D7A"), dp(14).toFloat())
            setPadding(dp(16), dp(12), dp(16), dp(14))
        }

        val statusHeader = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val tvLoadingLabel = TextView(this).apply {
            text = "Memuat Sistem Reservasi..."
            textSize = 12f
            setTextColor(Color.parseColor("#DBEAFE"))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val tvPercent = TextView(this).apply {
            text = "$splashProgress%"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.AMBER_SOLID)
        }
        statusHeader.addView(tvLoadingLabel)
        statusHeader.addView(tvPercent)

        val progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            progress = splashProgress
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(8)
            ).apply { topMargin = dp(8) }
        }
        loadingBox.addView(statusHeader)
        loadingBox.addView(progressBar)
        container.addView(loadingBox)
        container.addView(JelajahinUiKit.verticalSpace(this, 16))

        // Tombol Oranye CTA: Mulai Petualangan ->
        val btnStart = JelajahinUiKit.createButton(
            this,
            label = if (splashDone) "Mulai Petualangan  →" else "Menyiapkan Aplikasi...",
            bgColor = if (splashDone) JelajahinPalette.ORANGE_CTA else Color.parseColor("#64748B"),
            textColor = JelajahinPalette.WHITE
        ) {
            if (splashDone) {
                currentScreen = AppScreen.AUTH
                renderCurrentScreen()
            }
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        container.addView(btnStart)

        scroll.addView(container)
        rootContainer.addView(scroll)

        // Animasi 0% -> 100%
        if (!splashDone) {
            val animRunnable = object : Runnable {
                override fun run() {
                    if (currentScreen != AppScreen.SPLASH) return
                    splashProgress += 4
                    if (splashProgress >= 100) {
                        splashProgress = 100
                        splashDone = true
                        progressBar.progress = 100
                        tvPercent.text = "100%"
                        tvLoadingLabel.text = "Sistem Reservasi Siap!"
                        btnStart.text = "Mulai Petualangan  →"
                        btnStart.background = JelajahinUiKit.roundedBox(
                            JelajahinPalette.ORANGE_CTA,
                            dp(12).toFloat()
                        )
                    } else {
                        progressBar.progress = splashProgress
                        tvPercent.text = "$splashProgress%"
                        handler.postDelayed(this, 45)
                    }
                }
            }
            handler.postDelayed(animRunnable, 80)
        }
    }

    // =========================================================================
    // 2. SCREEN LOGIN, REGISTER & LANJUTKAN SEBAGAI TAMU
    // =========================================================================
    private var isRegisterTab = false

    private fun buildAuthScreen() {
        window.statusBarColor = JelajahinPalette.BG_PAGE

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            setBackgroundColor(JelajahinPalette.BG_PAGE)
        }

        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(28), dp(22), dp(28))
        }

        // Ikon Aplikasi
        val iconBox = FrameLayout(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(64), dp(64))
            background = JelajahinUiKit.roundedBox(JelajahinPalette.BLUE_PRIMARY, dp(18).toFloat())
        }
        val ivIcon = ImageView(this).apply {
            layoutParams = FrameLayout.LayoutParams(dp(40), dp(40), Gravity.CENTER)
            val customLogoId = resources.getIdentifier("logo_jelajahin", "drawable", packageName)
            setImageResource(if (customLogoId != 0) customLogoId else R.drawable.ic_logo_jelajahin)
        }
        iconBox.addView(ivIcon)
        container.addView(iconBox)
        container.addView(JelajahinUiKit.verticalSpace(this, 12))

        container.addView(
            JelajahinUiKit.createBadge(this, "DUNIA FANTASI ANCOL")
        )
        container.addView(JelajahinUiKit.verticalSpace(this, 10))

        val tvTitle = TextView(this).apply {
            text = "Selamat Datang di Jelajahin"
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
            gravity = Gravity.CENTER
        }
        val tvDesc = TextView(this).apply {
            text = "Masuk untuk mengakses reservasi tiket & antrean wahana kamu"
            textSize = 13f
            setTextColor(JelajahinPalette.TEXT_BODY)
            gravity = Gravity.CENTER
        }
        container.addView(tvTitle)
        container.addView(JelajahinUiKit.verticalSpace(this, 4))
        container.addView(tvDesc)
        container.addView(JelajahinUiKit.verticalSpace(this, 18))

        // Segmented Switch: Masuk | Daftar Akun
        val tabSwitch = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            background = JelajahinUiKit.roundedBox(
                JelajahinPalette.WHITE,
                dp(14).toFloat(),
                JelajahinPalette.BORDER,
                dp(1)
            )
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }

        val btnTabLogin = TextView(this).apply {
            text = "→ Masuk"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(if (!isRegisterTab) JelajahinPalette.WHITE else JelajahinPalette.TEXT_BODY)
            background = if (!isRegisterTab) {
                JelajahinUiKit.roundedBox(JelajahinPalette.BLUE_PRIMARY, dp(10).toFloat())
            } else null
            setPadding(0, dp(10), 0, dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                isRegisterTab = false
                renderCurrentScreen()
            }
        }

        val btnTabRegister = TextView(this).apply {
            text = "Daftar Akun"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setTextColor(if (isRegisterTab) JelajahinPalette.WHITE else JelajahinPalette.TEXT_BODY)
            background = if (isRegisterTab) {
                JelajahinUiKit.roundedBox(JelajahinPalette.BLUE_PRIMARY, dp(10).toFloat())
            } else null
            setPadding(0, dp(10), 0, dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                isRegisterTab = true
                renderCurrentScreen()
            }
        }
        tabSwitch.addView(btnTabLogin)
        tabSwitch.addView(btnTabRegister)
        container.addView(tabSwitch)
        container.addView(JelajahinUiKit.verticalSpace(this, 16))

        // Form Card
        val formCard = JelajahinUiKit.createCard(this, paddingDp = 18)
        var etFullName: EditText? = null
        if (isRegisterTab) {
            val (nameLayout, nameInput) = JelajahinUiKit.createInputField(
                this, "Nama Lengkap", "Masukkan nama lengkap kamu", "Nanai"
            )
            etFullName = nameInput
            formCard.addView(nameLayout)
        }

        val (emailLayout, etEmail) = JelajahinUiKit.createInputField(
            this,
            "Username atau Email",
            "nama@email.com",
            "nanai@gmail.com",
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        )
        val (passLayout, etPass) = JelajahinUiKit.createInputField(
            this,
            "Kata Sandi",
            "••••••••",
            "12345678",
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        )
        formCard.addView(emailLayout)
        formCard.addView(passLayout)

        val cbRemember = CheckBox(this).apply {
            text = "Ingat saya di perangkat ini"
            isChecked = true
            textSize = 12f
            setTextColor(JelajahinPalette.TEXT_BODY)
        }
        formCard.addView(cbRemember)
        formCard.addView(JelajahinUiKit.verticalSpace(this, 12))

        // Tombol Masuk ke Sistem
        val btnSubmit = JelajahinUiKit.createButton(
            this,
            label = if (isRegisterTab) "Daftar & Masuk ke Sistem  →" else "Masuk ke Sistem  →",
            bgColor = JelajahinPalette.BLUE_PRIMARY
        ) {
            val emailVal = etEmail.text.toString().trim()
            if (emailVal.isEmpty() || etPass.text.toString().isEmpty()) {
                Toast.makeText(this, "Email dan kata sandi wajib diisi!", Toast.LENGTH_SHORT).show()
                return@createButton
            }
            val parsedName = if (isRegisterTab && !etFullName?.text.isNullOrBlank()) {
                etFullName?.text.toString().trim()
            } else {
                emailVal.substringBefore("@").replaceFirstChar { it.uppercase() }
            }
            JelajahinRepository.currentUserName = parsedName
            JelajahinRepository.currentUserEmail = emailVal
            JelajahinRepository.isGuestMode = false
            formName = parsedName
            formEmail = emailVal
            currentScreen = AppScreen.MAIN_TABS
            activeTabIndex = 0
            renderCurrentScreen()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        formCard.addView(btnSubmit)
        formCard.addView(JelajahinUiKit.verticalSpace(this, 10))

        // Tombol Lanjutkan sebagai Tamu
        val btnGuest = JelajahinUiKit.createButton(
            this,
            label = "Lanjutkan sebagai Tamu  →",
            bgColor = JelajahinPalette.BLUE_SOFT,
            textColor = JelajahinPalette.BLUE_PRIMARY,
            strokeColor = JelajahinPalette.BLUE_PRIMARY
        ) {
            JelajahinRepository.currentUserName = "Tamu Jelajahin"
            JelajahinRepository.currentUserEmail = "tamu@jelajahin.id"
            JelajahinRepository.isGuestMode = true
            currentScreen = AppScreen.MAIN_TABS
            activeTabIndex = 0
            renderCurrentScreen()
        }.apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        formCard.addView(btnGuest)

        container.addView(formCard)
        container.addView(JelajahinUiKit.verticalSpace(this, 14))

        // Kartu Peran Wisatawan (sesuai Figma)
        val roleCard = JelajahinUiKit.createCard(this, paddingDp = 14)
        val roleHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val tvRoleTitle = TextView(this).apply {
            text = "PERAN WISATAWAN"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        roleHeader.addView(tvRoleTitle)
        roleHeader.addView(
            JelajahinUiKit.createBadge(this, "TOURIST ROLE", JelajahinPalette.GREEN_SOFT, JelajahinPalette.GREEN_TEXT)
        )
        val tvRoleDesc = TextView(this).apply {
            text = "Akses kartu tiket, reservasi wahana, pengaturan jadwal kunjungan, cek status validasi digital, dan log catatan kunjungan wisata."
            textSize = 11f
            setTextColor(JelajahinPalette.TEXT_BODY)
            setPadding(0, dp(6), 0, 0)
        }
        roleCard.addView(roleHeader)
        roleCard.addView(tvRoleDesc)
        container.addView(roleCard)

        scroll.addView(container)
        rootContainer.addView(scroll)
    }

    // =========================================================================
    // 3. SHELL UTAMA DENGAN 5 BOTTOM NAVIGATION TABS
    // =========================================================================
    private fun buildMainTabsScreen() {
        window.statusBarColor = JelajahinPalette.WHITE

        val mainLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        // Top App Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(JelajahinPalette.WHITE)
            setPadding(dp(18), dp(12), dp(18), dp(12))
            elevation = dp(3).toFloat()
        }

        val miniLogo = ImageView(this).apply {
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32))
            val customLogoId = resources.getIdentifier("logo_jelajahin", "drawable", packageName)
            setImageResource(if (customLogoId != 0) customLogoId else R.drawable.ic_logo_jelajahin)
        }
        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleCol.addView(TextView(this).apply {
            text = "JELAJAHIN"
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.BLUE_PRIMARY)
        })
        titleCol.addView(TextView(this).apply {
            text = "DESTINASI RESORT & THEME PARK"
            textSize = 9f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_MUTED)
        })

        val modeBadge = JelajahinUiKit.createBadge(
            this,
            text = if (JelajahinRepository.isGuestMode) "Mode Tamu • Masuk" else "● Wisatawan",
            bgColor = if (JelajahinRepository.isGuestMode) JelajahinPalette.AMBER_SOFT else JelajahinPalette.GREEN_SOFT,
            textColor = if (JelajahinRepository.isGuestMode) JelajahinPalette.AMBER_TEXT else JelajahinPalette.GREEN_TEXT
        ).apply {
            setOnClickListener {
                if (JelajahinRepository.isGuestMode) {
                    currentScreen = AppScreen.AUTH
                    renderCurrentScreen()
                }
            }
        }

        topBar.addView(miniLogo)
        topBar.addView(titleCol)
        topBar.addView(modeBadge)
        mainLayout.addView(topBar)

        // Area Konten Tab (ScrollView)
        val contentScroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            setBackgroundColor(JelajahinPalette.BG_PAGE)
        }
        val contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(24))
        }

        when (activeTabIndex) {
            0 -> populateHomeTab(contentContainer)
            1 -> populateRidesTab(contentContainer)
            2 -> populateReservationsTab(contentContainer)
            3 -> populateActivityTab(contentContainer)
            4 -> populateProfileTab(contentContainer)
        }

        contentScroll.addView(contentContainer)
        mainLayout.addView(contentScroll)

        // Bottom Navigation Bar (5 Tab sesuai Figma)
        val bottomNav = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(JelajahinPalette.WHITE)
            setPadding(dp(6), dp(8), dp(6), dp(10))
            elevation = dp(8).toFloat()
        }

        val tabs = listOf(
            Pair("🏠", "Beranda"),
            Pair("🎢", "Wahana"),
            Pair("🎫", "Reservasi"),
            Pair("📋", "Aktivitas"),
            Pair("👤", "Profil")
        )

        tabs.forEachIndexed { index, (icon, label) ->
            val isActive = activeTabIndex == index
            val tabItem = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                background = if (isActive) {
                    JelajahinUiKit.roundedBox(JelajahinPalette.BLUE_SOFT, dp(12).toFloat())
                } else null
                setPadding(0, dp(6), 0, dp(6))
                setOnClickListener {
                    activeTabIndex = index
                    renderCurrentScreen()
                }
            }
            tabItem.addView(TextView(this).apply {
                text = icon
                textSize = 16f
                gravity = Gravity.CENTER
            })
            tabItem.addView(TextView(this).apply {
                text = label
                textSize = 10f
                setTypeface(null, if (isActive) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(if (isActive) JelajahinPalette.BLUE_PRIMARY else JelajahinPalette.TEXT_BODY)
                gravity = Gravity.CENTER
            })
            bottomNav.addView(tabItem)
        }

        mainLayout.addView(bottomNav)
        rootContainer.addView(mainLayout)
    }

    // --- TAB 1: BERANDA WISATAWAN ---
    private fun populateHomeTab(container: LinearLayout) {
        // Sapaan
        container.addView(TextView(this).apply {
            text = "Halo, ${JelajahinRepository.currentUserName}!"
            textSize = 21f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        container.addView(TextView(this).apply {
            text = "Siap untuk petualangan seru di Dufan hari ini?"
            textSize = 13f
            setTextColor(JelajahinPalette.TEXT_BODY)
        })
        container.addView(JelajahinUiKit.verticalSpace(this, 14))

        // Search Shortcut Bar
        val searchBox = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = JelajahinUiKit.roundedBox(
                JelajahinPalette.WHITE,
                dp(12).toFloat(),
                JelajahinPalette.BORDER,
                dp(1)
            )
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setOnClickListener {
                activeTabIndex = 1
                renderCurrentScreen()
            }
        }
        searchBox.addView(TextView(this).apply {
            text = "🔍  Cari tiket atau wahana favoritmu..."
            textSize = 13f
            setTextColor(JelajahinPalette.TEXT_MUTED)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        searchBox.addView(JelajahinUiKit.createBadge(this, "Filter"))
        container.addView(searchBox)
        container.addView(JelajahinUiKit.verticalSpace(this, 12))

        // Info Jam Operasional & Kuota
        val infoRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val cardHours = JelajahinUiKit.createCard(this, paddingDp = 12, radiusDp = 12).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                rightMargin = dp(8)
            }
        }
        cardHours.addView(TextView(this).apply {
            text = "JAM OPERASIONAL HARI INI"
            textSize = 9f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_MUTED)
        })
        cardHours.addView(TextView(this).apply {
            text = "10:00 - 18:00 WIB"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })

        val cardQuota = JelajahinUiKit.createCard(this, paddingDp = 12, radiusDp = 12).apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        cardQuota.addView(TextView(this).apply {
            text = "SISA KUOTA HARIAN"
            textSize = 9f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_MUTED)
        })
        cardQuota.addView(TextView(this).apply {
            text = "3.420 Kuota"
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.BLUE_PRIMARY)
        })
        infoRow.addView(cardHours)
        infoRow.addView(cardQuota)
        container.addView(infoRow)
        container.addView(JelajahinUiKit.verticalSpace(this, 14))

        // Promo Banner Card: Satu Tempat, Banyak Keseruan!
        val promoCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = JelajahinUiKit.gradientBox(
                JelajahinPalette.BLUE_PRIMARY,
                JelajahinPalette.BLUE_BRIGHT,
                dp(18).toFloat()
            )
            setPadding(dp(18), dp(18), dp(18), dp(18))
            elevation = dp(4).toFloat()
        }
        promoCard.addView(
            JelajahinUiKit.createBadge(this, "⚡ PROMO SPESIAL LIBURAN", Color.parseColor("#3B82F6"), JelajahinPalette.WHITE)
        )
        promoCard.addView(JelajahinUiKit.verticalSpace(this, 10))
        promoCard.addView(TextView(this).apply {
            text = "Satu Tempat, Banyak Keseruan!"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.WHITE)
        })
        promoCard.addView(JelajahinUiKit.verticalSpace(this, 4))
        promoCard.addView(TextView(this).apply {
            text = "Bundling tiket masuk + wahana favorit tanpa antre panjang di Dunia Fantasi Ancol."
            textSize = 12f
            setTextColor(Color.parseColor("#DBEAFE"))
        })
        promoCard.addView(JelajahinUiKit.verticalSpace(this, 14))
        promoCard.addView(
            JelajahinUiKit.createButton(
                this,
                label = "Jelajahi Paket  →",
                bgColor = JelajahinPalette.WHITE,
                textColor = JelajahinPalette.BLUE_PRIMARY
            ) {
                currentScreen = AppScreen.DESTINATION_DETAIL
                renderCurrentScreen()
            }
        )
        container.addView(promoCard)
        container.addView(JelajahinUiKit.verticalSpace(this, 16))

        // Kartu Status Reservasi Mendatang
        val latestRes = JelajahinRepository.reservations.firstOrNull()
        if (latestRes != null) {
            val statusCard = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = JelajahinUiKit.roundedBox(
                    JelajahinPalette.AMBER_SOFT,
                    dp(14).toFloat(),
                    JelajahinPalette.AMBER_SOLID,
                    dp(1)
                )
                setPadding(dp(14), dp(14), dp(14), dp(14))
                setOnClickListener {
                    activeTabIndex = 2
                    renderCurrentScreen()
                }
            }
            statusCard.addView(TextView(this).apply {
                text = "STATUS RESERVASI MENDATANG"
                textSize = 10f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.AMBER_TEXT)
            })
            statusCard.addView(TextView(this).apply {
                text = "${latestRes.code} • ${latestRes.visitDate}"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.TEXT_DARK)
            })
            statusCard.addView(TextView(this).apply {
                text = "● ${latestRes.status} (${latestRes.ticketSummary})"
                textSize = 12f
                setTextColor(JelajahinPalette.TEXT_BODY)
            })
            container.addView(statusCard)
            container.addView(JelajahinUiKit.verticalSpace(this, 16))
        }

        // Section Wahana Populer
        val secHeader = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        secHeader.addView(TextView(this).apply {
            text = "Wahana Populer"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        secHeader.addView(TextView(this).apply {
            text = "Eksplor Semua →"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.BLUE_PRIMARY)
            setOnClickListener {
                activeTabIndex = 1
                renderCurrentScreen()
            }
        })
        container.addView(secHeader)
        container.addView(JelajahinUiKit.verticalSpace(this, 10))

        // 2x2 Grid Wahana Populer
        val popularRides = JelajahinRepository.rides.take(4)
        for (i in popularRides.indices step 2) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(10) }
            }
            for (j in 0..1) {
                if (i + j < popularRides.size) {
                    val ride = popularRides[i + j]
                    val card = JelajahinUiKit.createCard(this, paddingDp = 12, radiusDp = 14).apply {
                        layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                            if (j == 0) rightMargin = dp(8)
                        }
                        setOnClickListener { showRideDetailDialog(ride) }
                    }
                    card.addView(
                        JelajahinUiKit.createBadge(
                            this,
                            ride.category,
                            Color.parseColor(ride.accentHex),
                            JelajahinPalette.WHITE
                        )
                    )
                    card.addView(JelajahinUiKit.verticalSpace(this, 8))
                    card.addView(TextView(this).apply {
                        text = ride.name
                        textSize = 15f
                        setTypeface(null, Typeface.BOLD)
                        setTextColor(JelajahinPalette.TEXT_DARK)
                    })
                    card.addView(TextView(this).apply {
                        text = "★ ${ride.rating} • Antrean ${ride.waitMinutes} mnt"
                        textSize = 11f
                        setTextColor(JelajahinPalette.TEXT_BODY)
                    })
                    row.addView(card)
                }
            }
            container.addView(row)
        }

        container.addView(JelajahinUiKit.verticalSpace(this, 6))
        container.addView(
            JelajahinUiKit.createButton(
                this,
                label = "Mulai Reservasi Tiket Dufan  →",
                bgColor = JelajahinPalette.BLUE_PRIMARY
            ) {
                bookingStep = 1
                currentScreen = AppScreen.BOOKING_WIZARD
                renderCurrentScreen()
            }
        )
    }

    // --- TAB 2: KATALOG WAHANA & LIVE ANTREAN ---
    private fun populateRidesTab(container: LinearLayout) {
        container.addView(TextView(this).apply {
            text = "Katalog Wahana Dufan"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        container.addView(TextView(this).apply {
            text = "Pantau estimasi antrean & pilih wahana prioritas kunjunganmu"
            textSize = 12f
            setTextColor(JelajahinPalette.TEXT_BODY)
        })
        container.addView(JelajahinUiKit.verticalSpace(this, 12))

        // Search Input
        val etSearch = EditText(this).apply {
            hint = "Cari wahana (misal: Halilintar, Tornado)..."
            setText(rideSearchQuery)
            textSize = 13f
            setTextColor(JelajahinPalette.TEXT_DARK)
            setHintTextColor(JelajahinPalette.TEXT_MUTED)
            background = JelajahinUiKit.roundedBox(
                JelajahinPalette.WHITE,
                dp(12).toFloat(),
                JelajahinPalette.BORDER,
                dp(1)
            )
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        container.addView(etSearch)
        container.addView(JelajahinUiKit.verticalSpace(this, 10))

        // Filter Chips
        val chipScroll = HorizontalScrollView(this).apply { isHorizontalScrollBarEnabled = false }
        val chipRow = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val categories = listOf("Semua", "Ekstrem", "Keluarga", "Air", "Indoor")
        categories.forEach { cat ->
            val selected = rideCategoryFilter == cat
            val chip = TextView(this).apply {
                text = cat
                textSize = 12f
                setTypeface(null, Typeface.BOLD)
                setTextColor(if (selected) JelajahinPalette.WHITE else JelajahinPalette.TEXT_BODY)
                background = JelajahinUiKit.roundedBox(
                    if (selected) JelajahinPalette.BLUE_PRIMARY else JelajahinPalette.WHITE,
                    dp(50).toFloat(),
                    JelajahinPalette.BORDER,
                    dp(1)
                )
                setPadding(dp(14), dp(8), dp(14), dp(8))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = dp(8) }
                setOnClickListener {
                    rideCategoryFilter = cat
                    renderCurrentScreen()
                }
            }
            chipRow.addView(chip)
        }
        chipScroll.addView(chipRow)
        container.addView(chipScroll)
        container.addView(JelajahinUiKit.verticalSpace(this, 12))

        val listWrapper = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        container.addView(listWrapper)

        fun renderFilteredRides() {
            listWrapper.removeAllViews()
            val filtered = JelajahinRepository.rides.filter { ride ->
                val matchCat = rideCategoryFilter == "Semua" || ride.category.equals(rideCategoryFilter, true)
                val matchQuery = rideSearchQuery.isBlank() ||
                        ride.name.contains(rideSearchQuery, true) ||
                        ride.tagline.contains(rideSearchQuery, true)
                matchCat && matchQuery
            }

            if (filtered.isEmpty()) {
                listWrapper.addView(TextView(this).apply {
                    text = "Wahana tidak ditemukan."
                    textSize = 13f
                    setTextColor(JelajahinPalette.TEXT_MUTED)
                    gravity = Gravity.CENTER
                    setPadding(0, dp(24), 0, dp(24))
                })
                return
            }

            filtered.forEach { ride ->
                val card = JelajahinUiKit.createCard(this, paddingDp = 14, radiusDp = 14).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { bottomMargin = dp(10) }
                    setOnClickListener { showRideDetailDialog(ride) }
                }

                val topRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                }
                topRow.addView(
                    JelajahinUiKit.createBadge(this, ride.category, Color.parseColor(ride.accentHex), JelajahinPalette.WHITE)
                )
                topRow.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(dp(6), 1) })
                if (ride.fastTrackAvailable) {
                    topRow.addView(
                        JelajahinUiKit.createBadge(this, "⚡ Fast Track", JelajahinPalette.GREEN_SOFT, JelajahinPalette.GREEN_TEXT)
                    )
                }
                topRow.addView(View(this).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f) })
                topRow.addView(TextView(this).apply {
                    text = "⏱ ${ride.waitMinutes} mnt"
                    textSize = 12f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(JelajahinPalette.BLUE_PRIMARY)
                })

                card.addView(topRow)
                card.addView(JelajahinUiKit.verticalSpace(this, 8))
                card.addView(TextView(this).apply {
                    text = ride.name
                    textSize = 16f
                    setTypeface(null, Typeface.BOLD)
                    setTextColor(JelajahinPalette.TEXT_DARK)
                })
                card.addView(TextView(this).apply {
                    text = ride.tagline
                    textSize = 12f
                    setTextColor(JelajahinPalette.TEXT_BODY)
                })
                card.addView(JelajahinUiKit.verticalSpace(this, 6))
                val minHeightText = if (ride.minHeightCm > 0) "Tinggi min. ${ride.minHeightCm} cm" else "Semua Umur"
                card.addView(TextView(this).apply {
                    text = "★ ${ride.rating}  •  $minHeightText  •  Beroperasi Normal"
                    textSize = 11f
                    setTextColor(JelajahinPalette.TEXT_MUTED)
                })

                listWrapper.addView(card)
            }
        }

        renderFilteredRides()

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                rideSearchQuery = s?.toString() ?: ""
                renderFilteredRides()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun showRideDetailDialog(ride: RideItem) {
        val minHeightText = if (ride.minHeightCm > 0) "${ride.minHeightCm} cm" else "Semua Umur"
        AlertDialog.Builder(this)
            .setTitle("${ride.name} (${ride.category})")
            .setMessage(
                "${ride.tagline}\n\n" +
                        "• Rating Pengunjung: ★ ${ride.rating}\n" +
                        "• Estimasi Antrean: ${ride.waitMinutes} menit\n" +
                        "• Syarat Tinggi Badan: $minHeightText\n" +
                        "• Dukungan Fast Track: ${if (ride.fastTrackAvailable) "Tersedia" else "Reguler"}"
            )
            .setPositiveButton("Pesan Tiket Sekarang") { _, _ ->
                ride.isSelectedForTrip = true
                bookingStep = 1
                currentScreen = AppScreen.BOOKING_WIZARD
                renderCurrentScreen()
            }
            .setNegativeButton("Tutup", null)
            .show()
    }

    // --- TAB 3: DAFTAR RESERVASI & E-TIKET ---
    private fun populateReservationsTab(container: LinearLayout) {
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        headerRow.addView(TextView(this).apply {
            text = "Reservasi & E-Tiket"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        headerRow.addView(
            JelajahinUiKit.createButton(this, "+ Pesan Baru", JelajahinPalette.BLUE_PRIMARY) {
                bookingStep = 1
                currentScreen = AppScreen.BOOKING_WIZARD
                renderCurrentScreen()
            }
        )
        container.addView(headerRow)
        container.addView(JelajahinUiKit.verticalSpace(this, 14))

        JelajahinRepository.reservations.forEach { res ->
            val card = JelajahinUiKit.createCard(this, paddingDp = 16, radiusDp = 16).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(12) }
            }

            val top = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            top.addView(TextView(this).apply {
                text = res.code
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.BLUE_PRIMARY)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            val isVerified = res.status.contains("Diterima", true)
            top.addView(
                JelajahinUiKit.createBadge(
                    this,
                    res.status,
                    if (isVerified) JelajahinPalette.GREEN_SOFT else JelajahinPalette.AMBER_SOFT,
                    if (isVerified) JelajahinPalette.GREEN_TEXT else JelajahinPalette.AMBER_TEXT
                )
            )
            card.addView(top)
            card.addView(JelajahinUiKit.verticalSpace(this, 8))

            card.addView(TextView(this).apply {
                text = "Dunia Fantasi (Dufan), Ancol Jakarta"
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.TEXT_DARK)
            })
            card.addView(TextView(this).apply {
                text = "📅 ${res.visitDate}  •  ⏰ ${res.sessionTime}"
                textSize = 12f
                setTextColor(JelajahinPalette.TEXT_BODY)
            })
            card.addView(TextView(this).apply {
                text = "👤 Pemesan: ${res.customerName} (${res.visitorCount} Orang)"
                textSize = 12f
                setTextColor(JelajahinPalette.TEXT_BODY)
            })
            card.addView(JelajahinUiKit.verticalSpace(this, 8))

            card.addView(TextView(this).apply {
                text = "Paket: ${res.ticketSummary}\nWahana Prioritas: ${res.selectedRides.joinToString(", ")}"
                textSize = 12f
                setTextColor(JelajahinPalette.TEXT_DARK)
                background = JelajahinUiKit.roundedBox(JelajahinPalette.BG_PAGE, dp(10).toFloat())
                setPadding(dp(12), dp(10), dp(12), dp(10))
            })
            card.addView(JelajahinUiKit.verticalSpace(this, 10))

            val footer = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            footer.addView(TextView(this).apply {
                text = "Total: ${JelajahinRepository.formatRupiah(res.totalAmount)}"
                textSize = 14f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.TEXT_DARK)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            footer.addView(
                JelajahinUiKit.createBadge(this, "🎫 E-Tiket Digital", JelajahinPalette.BLUE_SOFT, JelajahinPalette.BLUE_PRIMARY)
            )
            card.addView(footer)

            container.addView(card)
        }
    }

    // --- TAB 4: AKTIVITAS KUNJUNGAN & PRESENSI DIGITAL ---
    private fun populateActivityTab(container: LinearLayout) {
        container.addView(TextView(this).apply {
            text = "Aktivitas Kunjungan"
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        container.addView(TextView(this).apply {
            text = "Presensi digital gerbang & catatan log wahana harian"
            textSize = 12f
            setTextColor(JelajahinPalette.TEXT_BODY)
        })
        container.addView(JelajahinUiKit.verticalSpace(this, 14))

        // Kartu Presensi Digital
        val presenceCard = JelajahinUiKit.createCard(this, paddingDp = 16, radiusDp = 16)
        presenceCard.addView(TextView(this).apply {
            text = "PRESENSI DIGITAL GERBANG DUFAN"
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.BLUE_PRIMARY)
        })
        presenceCard.addView(JelajahinUiKit.verticalSpace(this, 6))
        presenceCard.addView(TextView(this).apply {
            text = if (JelajahinRepository.isCheckedIn) {
                "● Status: Sedang Berkunjung (Check-In pukul ${JelajahinRepository.checkInTime})"
            } else {
                "○ Status: Belum Melakukan Check-In di Gerbang"
            }
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        presenceCard.addView(JelajahinUiKit.verticalSpace(this, 12))
        presenceCard.addView(
            JelajahinUiKit.createButton(
                this,
                label = if (JelajahinRepository.isCheckedIn) "Check-Out Kunjungan Sekarang" else "Check-In Masuk Gerbang Sekarang",
                bgColor = if (JelajahinRepository.isCheckedIn) JelajahinPalette.ORANGE_CTA else JelajahinPalette.GREEN_SOLID
            ) {
                val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) + " WIB"
                JelajahinRepository.isCheckedIn = !JelajahinRepository.isCheckedIn
                if (JelajahinRepository.isCheckedIn) {
                    JelajahinRepository.checkInTime = now
                    Toast.makeText(this, "Berhasil Check-In pukul $now!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Berhasil Check-Out pukul $now!", Toast.LENGTH_SHORT).show()
                }
                renderCurrentScreen()
            }
        )
        container.addView(presenceCard)
        container.addView(JelajahinUiKit.verticalSpace(this, 14))

        // Formulir Log Aktivitas Harian
        val formCard = JelajahinUiKit.createCard(this, paddingDp = 16, radiusDp = 16)
        formCard.addView(TextView(this).apply {
            text = "Formulir Log Aktivitas Harian"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        formCard.addView(JelajahinUiKit.verticalSpace(this, 10))

        val (rideWrapper, etRide) = JelajahinUiKit.createInputField(
            this, "Wahana / Aktivitas yang Dikunjungi", "Contoh: Tornado Dufan", "Tornado"
        )
        val (noteWrapper, etNote) = JelajahinUiKit.createInputField(
            this, "Deskripsi Aktivitas & Pengalaman", "Tulis kesan kunjunganmu hari ini...", "", minLines = 2
        )
        formCard.addView(rideWrapper)
        formCard.addView(noteWrapper)

        formCard.addView(
            JelajahinUiKit.createButton(this, "Simpan Log Aktivitas", JelajahinPalette.BLUE_PRIMARY) {
                val rName = etRide.text.toString().trim()
                val nText = etNote.text.toString().trim()
                if (rName.isEmpty() || nText.isEmpty()) {
                    Toast.makeText(this, "Isi nama wahana dan deskripsi dulu!", Toast.LENGTH_SHORT).show()
                    return@createButton
                }
                val now = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date()) + " WIB"
                JelajahinRepository.activityLogs.add(0, ActivityLogItem(now, rName, nText))
                Toast.makeText(this, "Log aktivitas tersimpan!", Toast.LENGTH_SHORT).show()
                renderCurrentScreen()
            }
        )
        container.addView(formCard)
        container.addView(JelajahinUiKit.verticalSpace(this, 14))

        // Riwayat Log
        container.addView(TextView(this).apply {
            text = "Riwayat Catatan Kunjungan"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        container.addView(JelajahinUiKit.verticalSpace(this, 8))

        JelajahinRepository.activityLogs.forEach { log ->
            val itemCard = JelajahinUiKit.createCard(this, paddingDp = 14, radiusDp = 12).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
            }
            itemCard.addView(TextView(this).apply {
                text = "🕒 ${log.time}  •  ${log.rideName}"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.BLUE_PRIMARY)
            })
            itemCard.addView(TextView(this).apply {
                text = log.note
                textSize = 12f
                setTextColor(JelajahinPalette.TEXT_BODY)
            })
            container.addView(itemCard)
        }
    }

    // --- TAB 5: PROFIL & PANEL SIMULASI ADMIN ---
    private fun populateProfileTab(container: LinearLayout) {
        val profileCard = JelajahinUiKit.createCard(this, paddingDp = 18, radiusDp = 16)
        profileCard.addView(
            JelajahinUiKit.createBadge(
                this,
                if (JelajahinRepository.isGuestMode) "AKUN TAMU (GUEST)" else "WISATAWAN TERDAFTAR"
            )
        )
        profileCard.addView(JelajahinUiKit.verticalSpace(this, 10))
        profileCard.addView(TextView(this).apply {
            text = JelajahinRepository.currentUserName
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        profileCard.addView(TextView(this).apply {
            text = JelajahinRepository.currentUserEmail
            textSize = 13f
            setTextColor(JelajahinPalette.TEXT_BODY)
        })
        profileCard.addView(JelajahinUiKit.verticalSpace(this, 14))

        if (JelajahinRepository.isGuestMode) {
            profileCard.addView(
                JelajahinUiKit.createButton(this, "Masuk / Daftar Akun Penuh", JelajahinPalette.BLUE_PRIMARY) {
                    currentScreen = AppScreen.AUTH
                    renderCurrentScreen()
                }
            )
        } else {
            profileCard.addView(
                JelajahinUiKit.createButton(
                    this,
                    "Keluar dari Akun",
                    JelajahinPalette.WHITE,
                    Color.parseColor("#DC2626"),
                    Color.parseColor("#FECACA")
                ) {
                    currentScreen = AppScreen.AUTH
                    renderCurrentScreen()
                }
            )
        }
        container.addView(profileCard)
        container.addView(JelajahinUiKit.verticalSpace(this, 16))

        // Panel Simulasi Admin Operasional (Screen 11 Figma)
        val adminCard = JelajahinUiKit.createCard(this, paddingDp = 16, radiusDp = 16)
        adminCard.addView(TextView(this).apply {
            text = "Panel Simulasi Admin Operasional"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        adminCard.addView(TextView(this).apply {
            text = "Verifikasi antrean reservasi wisatawan secara langsung:"
            textSize = 12f
            setTextColor(JelajahinPalette.TEXT_BODY)
        })
        adminCard.addView(JelajahinUiKit.verticalSpace(this, 10))

        JelajahinRepository.reservations.forEach { res ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                background = JelajahinUiKit.roundedBox(JelajahinPalette.BG_PAGE, dp(10).toFloat())
                setPadding(dp(12), dp(10), dp(12), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
            }
            val infoCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            infoCol.addView(TextView(this).apply {
                text = "${res.code} • ${res.customerName}"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.TEXT_DARK)
            })
            infoCol.addView(TextView(this).apply {
                text = res.status
                textSize = 11f
                setTextColor(JelajahinPalette.TEXT_BODY)
            })
            row.addView(infoCol)

            if (!res.status.contains("Diterima")) {
                row.addView(
                    JelajahinUiKit.createButton(this, "✓ Setujui", JelajahinPalette.BLUE_PRIMARY) {
                        res.status = "Diterima & E-Tiket Aktif"
                        Toast.makeText(this, "Reservasi ${res.code} diverifikasi!", Toast.LENGTH_SHORT).show()
                        renderCurrentScreen()
                    }
                )
            } else {
                row.addView(
                    JelajahinUiKit.createBadge(this, "Terverifikasi", JelajahinPalette.GREEN_SOFT, JelajahinPalette.GREEN_TEXT)
                )
            }
            adminCard.addView(row)
        }
        container.addView(adminCard)
    }

    // =========================================================================
    // 4. SCREEN DETAIL DESTINASI DUFAN (SCREEN 03 FIGMA)
    // =========================================================================
    private fun buildDestinationDetailScreen() {
        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(JelajahinPalette.BG_PAGE)
        }

        // Top Bar
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(JelajahinPalette.WHITE)
            setPadding(dp(16), dp(12), dp(16), dp(12))
            elevation = dp(3).toFloat()
        }
        topBar.addView(TextView(this).apply {
            text = "←  Detail Destinasi"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
            setOnClickListener {
                currentScreen = AppScreen.MAIN_TABS
                renderCurrentScreen()
            }
        })
        main.addView(topBar)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(24))
        }

        // Hero Card
        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = JelajahinUiKit.gradientBox(
                JelajahinPalette.BLUE_DARK,
                JelajahinPalette.BLUE_BRIGHT,
                dp(18).toFloat()
            )
            setPadding(dp(18), dp(18), dp(18), dp(18))
        }
        hero.addView(
            JelajahinUiKit.createBadge(this, "● Buka Hari Ini • Taman Hiburan Tematik", JelajahinPalette.WHITE, JelajahinPalette.TEXT_DARK)
        )
        hero.addView(JelajahinUiKit.verticalSpace(this, 12))
        hero.addView(TextView(this).apply {
            text = "Dunia Fantasi (Dufan)"
            textSize = 23f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.WHITE)
        })
        hero.addView(TextView(this).apply {
            text = "📍 Ancol Taman Impian, Jakarta Utara, DKI Jakarta"
            textSize = 12f
            setTextColor(Color.parseColor("#DBEAFE"))
        })
        hero.addView(JelajahinUiKit.verticalSpace(this, 12))
        hero.addView(TextView(this).apply {
            text = "★ 4.9 (14.2k Ulasan)   •   🎢 30+ Wahana   •   📐 21 Hektar"
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.WHITE)
        })
        body.addView(hero)
        body.addView(JelajahinUiKit.verticalSpace(this, 14))

        // Tentang Destinasi
        val aboutCard = JelajahinUiKit.createCard(this)
        aboutCard.addView(TextView(this).apply {
            text = "Tentang Destinasi"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        aboutCard.addView(JelajahinUiKit.verticalSpace(this, 6))
        aboutCard.addView(TextView(this).apply {
            text = "Dunia Fantasi (Dufan) adalah theme park pertama dan terbesar di Indonesia yang memadukan fantasi, teknologi, dan edukasi dengan 9 kawasan tematik seru mulai dari petualangan ekstrem hingga rekreasi keluarga."
            textSize = 13f
            setTextColor(JelajahinPalette.TEXT_BODY)
        })
        body.addView(aboutCard)
        body.addView(JelajahinUiKit.verticalSpace(this, 12))

        // Fasilitas Destinasi
        val facilityCard = JelajahinUiKit.createCard(this)
        facilityCard.addView(TextView(this).apply {
            text = "Fasilitas Destinasi"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        facilityCard.addView(JelajahinUiKit.verticalSpace(this, 8))
        facilityCard.addView(TextView(this).apply {
            text = "🕌 Masjid Al-Firdaus      🍼 Nursery Room\n🏥 Medical Center P3K     🔐 Loker Penitipan\n♿ Stroller & Kursi Roda   🍽 Restoran Halal"
            textSize = 12f
            setLineSpacing(dp(4).toFloat(), 1f)
            setTextColor(JelajahinPalette.TEXT_BODY)
        })
        body.addView(facilityCard)

        scroll.addView(body)
        main.addView(scroll)

        // Sticky Bottom Bar
        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(JelajahinPalette.WHITE)
            setPadding(dp(18), dp(12), dp(18), dp(14))
            elevation = dp(8).toFloat()
        }
        val priceCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        priceCol.addView(TextView(this).apply {
            text = "Harga Mulai Dari"
            textSize = 11f
            setTextColor(JelajahinPalette.TEXT_MUTED)
        })
        priceCol.addView(TextView(this).apply {
            text = "Rp 210.000 / orang"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.BLUE_PRIMARY)
        })
        bottomBar.addView(priceCol)
        bottomBar.addView(
            JelajahinUiKit.createButton(this, "Mulai Reservasi  →", JelajahinPalette.BLUE_PRIMARY) {
                bookingStep = 1
                currentScreen = AppScreen.BOOKING_WIZARD
                renderCurrentScreen()
            }
        )
        main.addView(bottomBar)
        rootContainer.addView(main)
    }

    // =========================================================================
    // 5. ALUR RESERVASI 4 LANGKAH (TIKET -> WAHANA -> JADWAL & FORM -> KONFIRMASI)
    // =========================================================================
    private fun buildBookingWizardScreen() {
        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(JelajahinPalette.BG_PAGE)
        }

        val stepTitles = listOf(
            "Pilih Tiket Dufan",
            "Pilih Wahana Dufan",
            "Jadwal & Data Pemesan",
            "Keranjang & Konfirmasi"
        )

        // Header Step
        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(JelajahinPalette.WHITE)
            setPadding(dp(18), dp(12), dp(18), dp(12))
            elevation = dp(3).toFloat()
        }
        val navRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        navRow.addView(TextView(this).apply {
            text = "←  ${stepTitles[bookingStep - 1]}"
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                if (bookingStep > 1) {
                    bookingStep--
                } else {
                    currentScreen = AppScreen.MAIN_TABS
                }
                renderCurrentScreen()
            }
        })
        navRow.addView(
            JelajahinUiKit.createBadge(this, "Langkah $bookingStep dari 4")
        )
        topBar.addView(navRow)
        main.addView(topBar)

        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        }
        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(24))
        }

        when (bookingStep) {
            1 -> renderStep1Tickets(body)
            2 -> renderStep2Rides(body)
            3 -> renderStep3ScheduleForm(body)
            4 -> renderStep4CartSummary(body)
        }

        scroll.addView(body)
        main.addView(scroll)

        // Sticky Bottom Bar dengan Total Harga Real-Time
        val totalTicketPrice = JelajahinRepository.ticketPackages.sumOf { it.price * it.quantity }
        val totalTicketCount = JelajahinRepository.ticketPackages.sumOf { it.quantity }

        val bottomBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(JelajahinPalette.WHITE)
            setPadding(dp(18), dp(12), dp(18), dp(14))
            elevation = dp(8).toFloat()
        }
        val summaryCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        summaryCol.addView(TextView(this).apply {
            text = "$totalTicketCount Tiket Terpilih"
            textSize = 11f
            setTextColor(JelajahinPalette.TEXT_BODY)
        })
        summaryCol.addView(TextView(this).apply {
            text = JelajahinRepository.formatRupiah(totalTicketPrice)
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.BLUE_PRIMARY)
        })
        bottomBar.addView(summaryCol)

        val nextLabel = when (bookingStep) {
            1 -> "Lanjut Pilih Wahana  →"
            2 -> "Lanjutkan ke Jadwal  →"
            3 -> "Lanjut ke Keranjang  →"
            else -> "Kirim Reservasi Sekarang  →"
        }

        bottomBar.addView(
            JelajahinUiKit.createButton(
                this,
                label = nextLabel,
                bgColor = if (bookingStep == 4) JelajahinPalette.ORANGE_CTA else JelajahinPalette.BLUE_PRIMARY
            ) {
                if (totalTicketCount == 0) {
                    Toast.makeText(this, "Pilih minimal 1 tiket dulu ya!", Toast.LENGTH_SHORT).show()
                    return@createButton
                }
                if (bookingStep < 4) {
                    bookingStep++
                    renderCurrentScreen()
                } else {
                    submitFinalReservation(totalTicketPrice)
                }
            }
        )
        main.addView(bottomBar)
        rootContainer.addView(main)
    }

    private fun renderStep1Tickets(body: LinearLayout) {
        JelajahinRepository.ticketPackages.forEach { pkg ->
            val card = JelajahinUiKit.createCard(this, paddingDp = 16, radiusDp = 16).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(12) }
            }
            card.addView(JelajahinUiKit.createBadge(this, pkg.badge))
            card.addView(JelajahinUiKit.verticalSpace(this, 8))
            card.addView(TextView(this).apply {
                text = pkg.title
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.TEXT_DARK)
            })
            card.addView(TextView(this).apply {
                text = pkg.subtitle
                textSize = 12f
                setTextColor(JelajahinPalette.TEXT_BODY)
            })
            card.addView(JelajahinUiKit.verticalSpace(this, 8))

            pkg.benefits.forEach { benefit ->
                card.addView(TextView(this).apply {
                    text = "✓  $benefit"
                    textSize = 12f
                    setTextColor(JelajahinPalette.TEXT_DARK)
                })
            }
            card.addView(JelajahinUiKit.verticalSpace(this, 12))

            // Baris Harga + Stepper - / +
            val actionRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val priceCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            priceCol.addView(TextView(this).apply {
                text = "HARGA PER ORANG"
                textSize = 9f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.TEXT_MUTED)
            })
            priceCol.addView(TextView(this).apply {
                text = JelajahinRepository.formatRupiah(pkg.price)
                textSize = 16f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.BLUE_PRIMARY)
            })
            actionRow.addView(priceCol)

            // Tombol Kurang (-)
            val btnMinus = TextView(this).apply {
                text = "−"
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setTextColor(JelajahinPalette.TEXT_DARK)
                background = JelajahinUiKit.roundedBox(JelajahinPalette.BG_PAGE, dp(8).toFloat(), JelajahinPalette.BORDER, dp(1))
                layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
                setOnClickListener {
                    if (pkg.quantity > 0) {
                        pkg.quantity--
                        renderCurrentScreen()
                    }
                }
            }
            val tvQty = TextView(this).apply {
                text = "${pkg.quantity}"
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setTextColor(JelajahinPalette.TEXT_DARK)
                layoutParams = LinearLayout.LayoutParams(dp(38), dp(36))
            }
            // Tombol Tambah (+)
            val btnPlus = TextView(this).apply {
                text = "+"
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
                gravity = Gravity.CENTER
                setTextColor(JelajahinPalette.WHITE)
                background = JelajahinUiKit.roundedBox(JelajahinPalette.BLUE_PRIMARY, dp(8).toFloat())
                layoutParams = LinearLayout.LayoutParams(dp(36), dp(36))
                setOnClickListener {
                    pkg.quantity++
                    renderCurrentScreen()
                }
            }

            actionRow.addView(btnMinus)
            actionRow.addView(tvQty)
            actionRow.addView(btnPlus)
            card.addView(actionRow)
            body.addView(card)
        }
    }

    private fun renderStep2Rides(body: LinearLayout) {
        body.addView(TextView(this).apply {
            text = "Pilih wahana prioritas untuk jadwal kunjunganmu (Fast Track):"
            textSize = 13f
            setTextColor(JelajahinPalette.TEXT_BODY)
        })
        body.addView(JelajahinUiKit.verticalSpace(this, 10))

        JelajahinRepository.rides.forEach { ride ->
            val card = JelajahinUiKit.createCard(this, paddingDp = 14, radiusDp = 14).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(10) }
            }
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }
            val infoCol = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    rightMargin = dp(10)
                }
            }
            infoCol.addView(TextView(this).apply {
                text = "${ride.name} • ${ride.category}"
                textSize = 15f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.TEXT_DARK)
            })
            infoCol.addView(TextView(this).apply {
                text = ride.tagline
                textSize = 12f
                setTextColor(JelajahinPalette.TEXT_BODY)
            })
            row.addView(infoCol)

            row.addView(
                JelajahinUiKit.createButton(
                    this,
                    label = if (ride.isSelectedForTrip) "✓ Terpilih" else "+ Tambah",
                    bgColor = if (ride.isSelectedForTrip) JelajahinPalette.BLUE_PRIMARY else JelajahinPalette.BLUE_SOFT,
                    textColor = if (ride.isSelectedForTrip) JelajahinPalette.WHITE else JelajahinPalette.BLUE_PRIMARY
                ) {
                    ride.isSelectedForTrip = !ride.isSelectedForTrip
                    renderCurrentScreen()
                }
            )
            card.addView(row)
            body.addView(card)
        }
    }

    private fun renderStep3ScheduleForm(body: LinearLayout) {
        // Pilih Tanggal Kunjungan
        val dateCard = JelajahinUiKit.createCard(this, paddingDp = 16, radiusDp = 16)
        dateCard.addView(TextView(this).apply {
            text = "Tanggal & Sesi Kunjungan"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        dateCard.addView(JelajahinUiKit.verticalSpace(this, 10))

        val dates = listOf("Sabtu, 25 Mei 2026", "Minggu, 26 Mei 2026", "Senin, 27 Mei 2026")
        dates.forEach { d ->
            val isSel = selectedDate == d
            val opt = TextView(this).apply {
                text = if (isSel) "●  $d" else "○  $d"
                textSize = 13f
                setTypeface(null, if (isSel) Typeface.BOLD else Typeface.NORMAL)
                setTextColor(if (isSel) JelajahinPalette.WHITE else JelajahinPalette.TEXT_DARK)
                background = JelajahinUiKit.roundedBox(
                    if (isSel) JelajahinPalette.BLUE_PRIMARY else JelajahinPalette.BG_PAGE,
                    dp(10).toFloat()
                )
                setPadding(dp(14), dp(10), dp(14), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(6) }
                setOnClickListener {
                    selectedDate = d
                    renderCurrentScreen()
                }
            }
            dateCard.addView(opt)
        }
        body.addView(dateCard)
        body.addView(JelajahinUiKit.verticalSpace(this, 12))

        // Formulir Data Pemesan
        val formCard = JelajahinUiKit.createCard(this, paddingDp = 16, radiusDp = 16)
        formCard.addView(TextView(this).apply {
            text = "Formulir Data Pemesan"
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        formCard.addView(JelajahinUiKit.verticalSpace(this, 10))

        val (nameBox, etName) = JelajahinUiKit.createInputField(
            this, "Nama Lengkap (Sesuai KTP/Paspor)", "Nama pemesan", formName
        )
        val (emailBox, etEmail) = JelajahinUiKit.createInputField(
            this, "Alamat Email (E-Tiket dikirim ke sini)", "email@domain.com", formEmail,
            InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        )
        val (phoneBox, etPhone) = JelajahinUiKit.createInputField(
            this, "Nomor WhatsApp / HP", "+62 812-xxxx-xxxx", formPhone,
            InputType.TYPE_CLASS_PHONE
        )
        val (notesBox, etNotes) = JelajahinUiKit.createInputField(
            this, "Catatan Tambahan (Opsional)", "Contoh: Bantuan akses kursi roda...", formNotes,
            minLines = 2
        )

        etName.addTextChangedListener(simpleWatcher { formName = it })
        etEmail.addTextChangedListener(simpleWatcher { formEmail = it })
        etPhone.addTextChangedListener(simpleWatcher { formPhone = it })
        etNotes.addTextChangedListener(simpleWatcher { formNotes = it })

        formCard.addView(nameBox)
        formCard.addView(emailBox)
        formCard.addView(phoneBox)
        formCard.addView(notesBox)
        body.addView(formCard)
    }

    private fun renderStep4CartSummary(body: LinearLayout) {
        val selectedPackages = JelajahinRepository.ticketPackages.filter { it.quantity > 0 }
        val selectedRides = JelajahinRepository.rides.filter { it.isSelectedForTrip }.map { it.name }
        val totalAmount = selectedPackages.sumOf { it.price * it.quantity }

        val card = JelajahinUiKit.createCard(this, paddingDp = 18, radiusDp = 16)
        card.addView(JelajahinUiKit.createBadge(this, "RINGKASAN KERANJANG RESERVASI"))
        card.addView(JelajahinUiKit.verticalSpace(this, 10))

        card.addView(TextView(this).apply {
            text = "Dunia Fantasi (Dufan), Ancol Jakarta"
            textSize = 17f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
        })
        card.addView(TextView(this).apply {
            text = "📅 $selectedDate  •  ⏰ $selectedSession\n👤 Pemesan: $formName ($formPhone)"
            textSize = 12f
            setTextColor(JelajahinPalette.TEXT_BODY)
        })
        card.addView(JelajahinUiKit.verticalSpace(this, 12))

        selectedPackages.forEach { pkg ->
            card.addView(TextView(this).apply {
                text = "• ${pkg.quantity}x ${pkg.title} — ${JelajahinRepository.formatRupiah(pkg.price * pkg.quantity)}"
                textSize = 13f
                setTypeface(null, Typeface.BOLD)
                setTextColor(JelajahinPalette.TEXT_DARK)
            })
        }

        card.addView(JelajahinUiKit.verticalSpace(this, 8))
        card.addView(TextView(this).apply {
            text = "Wahana Prioritas: ${if (selectedRides.isEmpty()) "-" else selectedRides.joinToString(", ")}"
            textSize = 12f
            setTextColor(JelajahinPalette.BLUE_PRIMARY)
        })
        card.addView(JelajahinUiKit.verticalSpace(this, 14))

        card.addView(TextView(this).apply {
            text = "Biaya Administrasi & Layanan: Rp 0 (Gratis)\nTotal Pembayaran: ${JelajahinRepository.formatRupiah(totalAmount)}"
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            setTextColor(JelajahinPalette.TEXT_DARK)
            background = JelajahinUiKit.roundedBox(JelajahinPalette.BLUE_SOFT, dp(12).toFloat())
            setPadding(dp(14), dp(12), dp(14), dp(12))
        })

        body.addView(card)
    }

    private fun submitFinalReservation(totalAmount: Int) {
        val selectedPackages = JelajahinRepository.ticketPackages.filter { it.quantity > 0 }
        val summaryText = selectedPackages.joinToString(", ") { "${it.quantity}x ${it.title}" }
        val selectedRides = JelajahinRepository.rides.filter { it.isSelectedForTrip }.map { it.name }
        val totalQty = selectedPackages.sumOf { it.quantity }
        val newCode = "#DFN-2026-0${81 + JelajahinRepository.reservations.size}"

        JelajahinRepository.reservations.add(
            0,
            ReservationRecord(
                code = newCode,
                visitDate = selectedDate,
                sessionTime = selectedSession,
                visitorCount = totalQty,
                customerName = formName.ifBlank { "Wisatawan Dufan" },
                customerEmail = formEmail,
                customerPhone = formPhone,
                notes = formNotes,
                ticketSummary = summaryText,
                selectedRides = selectedRides,
                totalAmount = totalAmount,
                status = "Menunggu Verifikasi Admin"
            )
        )

        Toast.makeText(this, "Reservasi $newCode berhasil dikirim!", Toast.LENGTH_LONG).show()
        currentScreen = AppScreen.MAIN_TABS
        activeTabIndex = 2
        renderCurrentScreen()
    }

    private fun simpleWatcher(onChanged: (String) -> Unit): TextWatcher {
        return object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                onChanged(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) {}
        }
    }
}
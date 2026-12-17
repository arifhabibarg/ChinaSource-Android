package bd.chinasource.app

import android.annotation.SuppressLint
import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.DashPathEffect
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.view.WindowManager
import android.animation.ValueAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import android.webkit.CookieManager
import android.webkit.DownloadListener
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import android.widget.TextView
import kotlin.math.sin

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var message: TextView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        val root = FrameLayout(this)
        webView = WebView(this)
        message = TextView(this).apply {
            text = "ইন্টারনেট সংযোগ পরীক্ষা করে আবার চেষ্টা করুন।"
            textSize = 16f
            visibility = View.GONE
            setPadding(32, 32, 32, 32)
            setOnClickListener { webView.reload(); visibility = View.GONE }
        }
        root.addView(webView, FrameLayout.LayoutParams(-1, -1))
        root.addView(message, FrameLayout.LayoutParams(-1, -2))
        setContentView(root)

        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.settings.databaseEnabled = true
        webView.settings.loadsImagesAutomatically = true
        webView.settings.javaScriptCanOpenWindowsAutomatically = true
        webView.settings.setSupportMultipleWindows(false)
        webView.settings.allowFileAccess = false
        webView.settings.allowContentAccess = true

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                val uri = request.url
                val scheme = uri.scheme ?: return true
                if (scheme == "http" || scheme == "https") {
                    val host = uri.host.orEmpty().lowercase()
                    if (host == "chinasource.bd" || host.endsWith(".chinasource.bd")) return false
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri)); true
                    } catch (_: Exception) { true }
                }
                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, uri)); true
                } catch (_: Exception) { true }
            }

            override fun onReceivedError(view: WebView, request: WebResourceRequest, error: android.webkit.WebResourceError) {
                if (request.isForMainFrame) message.visibility = View.VISIBLE
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                message.visibility = View.GONE
            }
        }
        webView.setDownloadListener(DownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
            try {
                val request = DownloadManager.Request(Uri.parse(url))
                    .addRequestHeader("User-Agent", userAgent)
                    .addRequestHeader("Cookie", CookieManager.getInstance().getCookie(url) ?: "")
                    .setMimeType(mimeType)
                    .setTitle("ChinaSource download")
                    .setDescription("Downloading file")
                    .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "ChinaSource-download")
                (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
            } catch (_: Exception) { }
        })

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            val splash = ShippingSplashView(this)
            root.addView(splash, FrameLayout.LayoutParams(-1, -1))
            val animator = ValueAnimator.ofFloat(0f, 1f).apply {
                duration = 3000L
                interpolator = AccelerateDecelerateInterpolator()
                addUpdateListener {
                    splash.progress = it.animatedValue as Float
                }
                addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        root.removeView(splash)
                        webView.loadUrl("https://chinasource.bd/")
                    }
                })
            }
            animator.start()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        if (::webView.isInitialized && webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        if (::webView.isInitialized) { webView.stopLoading(); webView.destroy() }
        super.onDestroy()
    }
}

private class ShippingSplashView(context: Context) : View(context) {
    var progress: Float = 0f
        set(value) { field = value; invalidate() }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val route = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val sx = width / 400f
        val sy = height / 800f
        canvas.save()
        canvas.scale(sx, sy)

        paint.shader = LinearGradient(0f, 0f, 400f, 800f,
            Color.rgb(8, 24, 48), Color.rgb(15, 55, 76), Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, 400f, 800f, paint)
        paint.shader = null

        // Soft atmospheric lights
        paint.color = Color.argb(28, 35, 190, 190)
        canvas.drawCircle(65f, 330f, 125f, paint)
        paint.color = Color.argb(24, 255, 185, 65)
        canvas.drawCircle(340f, 470f, 110f, paint)

        // Brand
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        paint.textSize = 34f
        canvas.drawText("ChinaSource", 200f, 205f, paint)
        paint.color = Color.rgb(190, 218, 226)
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        paint.textSize = 13f
        canvas.drawText("YOUR BRIDGE TO GLOBAL SOURCING", 200f, 235f, paint)

        // Stylized sea and curved China-to-Bangladesh shipping route
        paint.color = Color.argb(65, 68, 160, 177)
        canvas.drawOval(18f, 330f, 382f, 610f, paint)
        route.reset()
        route.moveTo(65f, 485f)
        route.cubicTo(135f, 345f, 250f, 345f, 335f, 485f)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 3f
        paint.color = Color.rgb(255, 197, 92)
        paint.pathEffect = DashPathEffect(floatArrayOf(9f, 9f), 0f)
        canvas.drawPath(route, paint)
        paint.pathEffect = null
        paint.style = Paint.Style.FILL

        // Origin and destination markers
        paint.color = Color.rgb(255, 197, 92)
        canvas.drawCircle(65f, 485f, 8f, paint)
        paint.color = Color.rgb(82, 220, 170)
        canvas.drawCircle(335f, 485f, 8f, paint)

        paint.textSize = 12f
        paint.typeface = Typeface.create("sans-serif-bold", Typeface.BOLD)
        paint.color = Color.WHITE
        canvas.drawText("CHINA", 65f, 525f, paint)
        canvas.drawText("BANGLADESH", 335f, 525f, paint)

        // Cargo ship moves along the route
        val p = progress.coerceIn(0f, 1f)
        val shipX = 75f + 250f * p
        val shipY = 440f - 78f * sin(Math.PI * p).toFloat()
        canvas.save()
        canvas.translate(shipX, shipY)

        // Wake
        paint.color = Color.argb(130, 180, 230, 238)
        paint.strokeWidth = 2f
        paint.style = Paint.Style.STROKE
        canvas.drawLine(-42f, 24f, -66f, 24f, paint)
        canvas.drawLine(-32f, 31f, -55f, 31f, paint)
        paint.style = Paint.Style.FILL

        // Hull
        val hull = Path().apply {
            moveTo(-42f, 7f); lineTo(43f, 7f); lineTo(29f, 27f); lineTo(-29f, 27f); close()
        }
        paint.color = Color.rgb(232, 85, 67)
        canvas.drawPath(hull, paint)
        // Cargo containers
        val containerColors = intArrayOf(Color.rgb(255, 190, 72), Color.rgb(235, 235, 225), Color.rgb(58, 178, 165))
        for (i in 0..2) {
            paint.color = containerColors[i]
            canvas.drawRoundRect(-29f + i * 20f, -12f, -11f + i * 20f, 7f, 2f, 2f, paint)
            paint.color = Color.argb(75, 30, 50, 65)
            paint.strokeWidth = 1f
            canvas.drawLine(-25f + i * 20f, -9f, -25f + i * 20f, 4f, paint)
        }
        // Bridge
        paint.color = Color.WHITE
        canvas.drawRect(25f, -5f, 36f, 7f, paint)
        paint.color = Color.rgb(120, 205, 220)
        canvas.drawRect(28f, -2f, 33f, 2f, paint)
        canvas.restore()

        // Footer line and three-second progress indicator
        paint.color = Color.argb(80, 255, 255, 255)
        canvas.drawRoundRect(65f, 650f, 335f, 654f, 2f, 2f, paint)
        paint.color = Color.rgb(255, 197, 92)
        canvas.drawRoundRect(65f, 650f, 65f + 270f * p, 654f, 2f, 2f, paint)
        paint.color = Color.rgb(210, 226, 232)
        paint.textSize = 12f
        paint.typeface = Typeface.create("sans-serif", Typeface.NORMAL)
        canvas.drawText("Connecting China to Bangladesh", 200f, 685f, paint)

        canvas.restore()
    }
}

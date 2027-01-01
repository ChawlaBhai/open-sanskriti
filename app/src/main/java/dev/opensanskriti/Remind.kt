package dev.opensanskriti

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import dev.opensanskriti.data.Library
import dev.opensanskriti.widget.Widgets
import java.time.*

/** Morning and evening reminders, and a fresh set of widgets after midnight. */
object Remind {
    private fun pi(c: Context, what: String, code: Int) = PendingIntent.getBroadcast(c, code, Intent(c, RemindReceiver::class.java).setAction("dev.opensanskriti.$what"), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun nextAt(min: Int): Long { val z = ZoneId.systemDefault(); val now = ZonedDateTime.now(z); var t = now.toLocalDate().atTime(min / 60, min % 60).atZone(z); if (!t.isAfter(now)) t = now.toLocalDate().plusDays(1).atTime(min / 60, min % 60).atZone(z); return t.toInstant().toEpochMilli() }
    fun schedule(c: Context) {
        Store.init(c); val am = c.getSystemService(AlarmManager::class.java)
        for ((i, x) in listOf("MORNING" to Store.morning, "EVENING" to Store.evening).withIndex()) { val p = pi(c, x.first, i); if (x.second < 0) am.cancel(p) else am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextAt(x.second), p) }
        am.setWindow(AlarmManager.RTC, nextAt(1), 10 * 60_000L, pi(c, "NEWDAY", 2))
    }
    fun notify(c: Context, evening: Boolean) {
        if (Build.VERSION.SDK_INT >= 33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        Library.load(c); val d = Today(now()); val nm = c.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel("path", t("पाठ की याद", "Prayer reminders"), NotificationManager.IMPORTANCE_DEFAULT))
        val x = if (evening) d.aarti ?: d.chalisa else Store.path.firstNotNullOfOrNull { Library.get(it) } ?: d.chalisa ?: d.aarti
        val open = PendingIntent.getActivity(c, if (evening) 11 else 10, MainActivity.link(c, if (x != null) "text/${x.id}" else "home"), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        nm.notify(if (evening) 2 else 1, Notification.Builder(c, "path").setSmallIcon(R.drawable.ic_diya).setColor(d.look.color).setContentTitle(if (evening) t("संध्या आरती का समय", "Time for evening aarti") else t("सुप्रभात, पाठ का समय", "Good morning, time for your path")).setContentText(x?.name ?: d.greeting).setContentIntent(open).setAutoCancel(true).build())
    }
}
class RemindReceiver : BroadcastReceiver() {
    /** the phone restarted, the app was updated, or the clock changed: the alarms have to be set again */
    private val again = setOf(Intent.ACTION_BOOT_COMPLETED, Intent.ACTION_MY_PACKAGE_REPLACED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED)
    override fun onReceive(c: Context, i: Intent) {
        val what = i.action ?: return; val ours = what in listOf("MORNING", "EVENING", "NEWDAY").map { "dev.opensanskriti.$it" }
        if (!ours && what !in again) return
        Store.init(c); val pending = goAsync()
        Thread { try { when (what) { "dev.opensanskriti.MORNING" -> Remind.notify(c, false); "dev.opensanskriti.EVENING" -> Remind.notify(c, true) }; Remind.schedule(c); Widgets.refreshNow(c) } finally { pending.finish() } }.start()
    }
}

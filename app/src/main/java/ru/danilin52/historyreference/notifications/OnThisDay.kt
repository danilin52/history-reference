package ru.danilin52.historyreference.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import ru.danilin52.historyreference.HistoryApp
import ru.danilin52.historyreference.MainActivity
import ru.danilin52.historyreference.R
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

private const val CHANNEL_ID = "on_this_day"
private const val WORK_NAME = "on_this_day_work"
private const val TEST_WORK_NAME = "on_this_day_test_work"
private const val KEY_TEST_NOTIFICATION = "test_notification"
private const val NOTIFICATION_ID = 1

class OnThisDayWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? HistoryApp ?: return Result.success()
        OnThisDayScheduler.ensureChannel(applicationContext)

        val isTestNotification = inputData.getBoolean(KEY_TEST_NOTIFICATION, false)
        val event = if (isTestNotification) {
            app.repository.randomEvent()
        } else {
            val today = LocalDate.now()
            val dayMonth = "%02d-%02d".format(today.monthValue, today.dayOfMonth)
            app.repository.eventsOnDate(dayMonth).randomOrNull()
        }

        if (event == null) {
            if (isTestNotification) {
                showNotification(
                    context = applicationContext,
                    title = applicationContext.getString(R.string.notification_test_title),
                    text = applicationContext.getString(R.string.notification_test_text)
                )
            }
            return Result.success()
        }

        showNotification(
            context = applicationContext,
            title = if (isTestNotification) {
                applicationContext.getString(R.string.notification_test_title)
            } else {
                applicationContext.getString(
                    R.string.notification_on_this_day_title,
                    event.title
                )
            },
            text = if (isTestNotification) {
                applicationContext.getString(
                    R.string.notification_test_event_text,
                    event.title,
                    event.description
                )
            } else {
                event.description
            }
        )
        return Result.success()
    }
}

object OnThisDayScheduler {

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.on_this_day_channel),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = context.getString(R.string.on_this_day_channel_description)
        }
        manager.createNotificationChannel(channel)
    }

    fun schedule(context: Context) {
        ensureChannel(context)

        val request = PeriodicWorkRequestBuilder<OnThisDayWorker>(1, TimeUnit.DAYS)
            .setInitialDelay(delayUntilNextRunMillis(), TimeUnit.MILLISECONDS)
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun showNow(context: Context) {
        ensureChannel(context)

        val request = OneTimeWorkRequestBuilder<OnThisDayWorker>()
            .setInputData(workDataOf(KEY_TEST_NOTIFICATION to true))
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            TEST_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        WorkManager.getInstance(context).cancelUniqueWork(TEST_WORK_NAME)
    }

    private fun delayUntilNextRunMillis(): Long {
        val now = LocalDateTime.now()
        var nextRun = now.toLocalDate().atTime(10, 0)
        if (!nextRun.isAfter(now)) {
            nextRun = nextRun.plusDays(1)
        }
        return Duration.between(now, nextRun).toMillis().coerceAtLeast(0L)
    }
}

private fun showNotification(context: Context, title: String, text: String) {
    if (
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }

    val contentIntent = PendingIntent.getActivity(
        context,
        NOTIFICATION_ID,
        Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        },
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(title)
        .setContentText(text)
        .setStyle(NotificationCompat.BigTextStyle().bigText(text))
        .setContentIntent(contentIntent)
        .setAutoCancel(true)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .build()

    runCatching {
        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}

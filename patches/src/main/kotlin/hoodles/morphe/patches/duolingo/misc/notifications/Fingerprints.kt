package hoodles.morphe.patches.duolingo.misc.notifications

import app.morphe.patcher.Fingerprint
import hoodles.morphe.util.stringsContaining

internal object RegistrationFailureFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = stringsContaining("Device Registration failed", "successful"),
)

internal object HomeRegistrationFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Ljava/lang/Object;"),
    strings = stringsContaining("Failed to check FCM availability"),
)

internal object LocalReminderManagerFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    strings = stringsContaining(
        "practice_notification_language_time_map",
        "local_notifications_enabled",
        "local_notifications_trumps_ab_bucket",
    ),
)

internal object ReminderSettingsFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    strings = stringsContaining("PracticeReminderSettings(timeInMinutes=", ", pushEnabled="),
)

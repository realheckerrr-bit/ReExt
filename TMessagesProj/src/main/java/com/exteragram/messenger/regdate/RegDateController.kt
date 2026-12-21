package com.exteragram.messenger.regdate

import android.content.Context
import com.exteragram.messenger.backup.InvisibleEncryptor
import com.google.gson.Gson
import com.google.gson.JsonObject
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.ApplicationLoader
import org.telegram.messenger.ContactsController
import org.telegram.messenger.FileLog
import org.telegram.messenger.LocaleController
import org.telegram.messenger.MessagesController
import org.telegram.messenger.UserConfig
import org.telegram.messenger.Utilities
import java.nio.charset.StandardCharsets
import java.util.function.Consumer

enum class RegDateFlag {
    EXACT,
    LT,
    ET,
    INTERPOLATED
}

data class RegDateDTO(
    val timestamp: Long,
    val flag: RegDateFlag
)

class RegDateController(val currentAccount: Int) {

    fun fetchRegistrationDate(userId: Long, callback: Consumer<RegDateDTO?>) {
        Utilities.globalQueue.postRunnable {
            val dto = LocalRegDates.estimate(userId)
            AndroidUtilities.runOnUIThread {
                callback.accept(dto?.let { limitByProfilePhotos(userId, it) })
            }
        }
    }

    fun formatRegistrationDate(userId: Long, dto: RegDateDTO): String {
        val date = LocaleController.formatYearMont(dto.timestamp, true)
        return if (userId == UserConfig.getInstance(currentAccount).clientUserId) {
            when (dto.flag) {
                RegDateFlag.LT -> "Account created earlier than $date"
                RegDateFlag.ET -> "Account created later than $date"
                else -> "Account created around $date"
            }
        } else {
            val name = ContactsController.formatName(MessagesController.getInstance(currentAccount).getUser(userId))
            when (dto.flag) {
                RegDateFlag.LT -> "$name's account created earlier than $date"
                RegDateFlag.ET -> "$name's account created later than $date"
                else -> "$name's account created around $date"
            }
        }
    }

    private fun limitByProfilePhotos(userId: Long, dto: RegDateDTO): RegDateDTO {
        if (dto.flag == RegDateFlag.EXACT) {
            return dto
        }
        val messagesController = MessagesController.getInstance(currentAccount)
        var photoDate = messagesController.getUserFull(userId)?.profile_photo?.date?.takeIf { it > 0 }?.toLong() ?: Long.MAX_VALUE
        messagesController.getDialogPhotos(userId)?.photos?.forEach { photo ->
            if (photo != null && photo.date > 0) {
                photoDate = minOf(photoDate, photo.date.toLong())
            }
        }
        return if (photoDate < dto.timestamp) RegDateDTO(photoDate, RegDateFlag.LT) else dto
    }

    private object LocalRegDates {
        private var ids: LongArray? = null
        private var dates: LongArray? = null

        fun estimate(userId: Long): RegDateDTO? {
            load()
            val ids = ids!!
            val dates = dates!!
            if (ids.isEmpty()) {
                return null
            }
            val index = ids.binarySearch(userId)
            return when {
                index >= 0 -> RegDateDTO(dates[index], RegDateFlag.EXACT)
                userId < ids.first() -> RegDateDTO(dates.first(), RegDateFlag.LT)
                userId > ids.last() -> RegDateDTO(dates.last(), RegDateFlag.ET)
                else -> {
                    val to = -index - 1
                    val from = to - 1
                    val ratio = (userId - ids[from]) / (ids[to] - ids[from]).toDouble()
                    RegDateDTO((dates[from] + (dates[to] - dates[from]) * ratio).toLong(), RegDateFlag.INTERPOLATED)
                }
            }
        }

        private fun load() {
            if (ids != null) {
                return
            }
            val points = try {
                val bytes = ApplicationLoader.applicationContext.assets.open("extera/registration_dates.bin").use { it.readBytes() }
                val json = Gson().fromJson(InvisibleEncryptor.decode(String(bytes, StandardCharsets.UTF_8)), JsonObject::class.java)
                json.entrySet().map { it.key.toLong() to it.value.asLong }.sortedBy { it.first }
            } catch (e: Exception) {
                FileLog.e(e)
                emptyList()
            }
            dates = LongArray(points.size) { points[it].second }
            ids = LongArray(points.size) { points[it].first }
        }
    }

    companion object {
        private val Instance = arrayOfNulls<RegDateController>(UserConfig.MAX_ACCOUNT_COUNT)
        private val lockObjects = Array(UserConfig.MAX_ACCOUNT_COUNT) { Any() }

        @JvmStatic
        fun getInstance(num: Int): RegDateController {
            var localInstance = Instance[num]
            if (localInstance == null) {
                synchronized(lockObjects[num]) {
                    localInstance = Instance[num]
                    if (localInstance == null) {
                        localInstance = RegDateController(num)
                        Instance[num] = localInstance
                    }
                }
            }
            return localInstance!!
        }
    }
}

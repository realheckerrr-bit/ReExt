package com.exteragram.messenger.badges

import com.exteragram.messenger.utils.network.RemoteUtils
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.R
import org.telegram.ui.ActionBar.BaseFragment
import org.telegram.ui.ActionBar.Theme
import org.telegram.ui.Components.BulletinFactory

object BadgesController {

    /**
     * Add your Telegram user ID(s) here to display the "Developer of ReExt9" badge.
     */
    private val REEXT_DEV_IDS = mutableSetOf<Long>(6835761412L)

    @JvmStatic
    fun addReExtDeveloper(userId: Long) {
        REEXT_DEV_IDS.add(userId)
    }

    @JvmStatic
    fun isReExtDeveloper(userId: Long): Boolean {
        return REEXT_DEV_IDS.contains(userId)
    }

    @JvmStatic
    fun isExteraDeveloper(userId: Long): Boolean {
        return isReExtDeveloper(userId) || RemoteUtils.getStringSetConfigValue("devs", emptySet()).contains(userId.toString())
    }

    @JvmStatic
    fun isExteraSupporter(userId: Long): Boolean {
        return RemoteUtils.getStringSetConfigValue("donates", emptySet()).contains(userId.toString())
    }

    @JvmStatic
    fun hasBadge(userId: Long): Boolean {
        return isExteraDeveloper(userId) || isExteraSupporter(userId)
    }

    @JvmStatic
    fun getBadgeMessage(userId: Long): String? {
        if (isReExtDeveloper(userId)) {
            return "Developer of ReExt9"
        }
        return null
    }

    /**
     * Appends a small themed check mark to a user/chat name when the peer has a ReExt badge.
     * Returns the original text untouched when there is no badge.
     */
    @JvmStatic
    fun appendBadge(text: CharSequence?, userId: Long): CharSequence {
        if (text == null) {
            return ""
        }
        if (!hasBadge(userId)) {
            return text
        }
        val builder = SpannableStringBuilder(text)
        val start = builder.length
        builder.append("\u00A0\u2714\uFE0E")
        try {
            builder.setSpan(
                ForegroundColorSpan(Theme.getColor(Theme.key_featuredStickers_addButton)),
                start, builder.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            builder.setSpan(
                StyleSpan(Typeface.BOLD),
                start, builder.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        } catch (ignore: Throwable) {
            return text
        }
        return builder
    }

    @JvmStatic
    fun onBadgeClicked(fragment: BaseFragment?, userId: Long) {
        val message = getBadgeMessage(userId) ?: return
        if (fragment != null) {
            BulletinFactory.of(fragment).createSimpleBulletin(R.raw.contact_check, message).show()
        } else {
            AndroidUtilities.runOnUIThread {
                // Fallback if no fragment is attached
            }
        }
    }
}

/*

 This is the source code of exteraGram for Android.

 We do not and cannot prevent the use of our code,
 but be respectful and credit the original author.

 Copyright @exteraGram, 2022-2026

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.exteragram.messenger.preferences

import android.content.Context
import android.view.HapticFeedbackConstants
import android.view.View
import com.exteragram.messenger.config.ReExtRemoteConfig
import com.exteragram.messenger.plugins.PluginsController
import com.exteragram.messenger.plugins.ui.PluginsActivity
import com.exteragram.messenger.preferences.appearance.AppearancePreferencesActivity
import com.exteragram.messenger.preferences.chats.ChatsPreferencesActivity
import com.exteragram.messenger.preferences.components.HeaderSettingsCell
import com.exteragram.messenger.unstableUpdates
import com.exteragram.messenger.updateScheduleTimestamp
import com.exteragram.messenger.updater.GithubUpdater
import com.exteragram.messenger.useSystemIconShape
import com.exteragram.messenger.utils.addIf
import com.exteragram.messenger.utils.system.VibratorUtils
import org.telegram.messenger.AndroidUtilities
import org.telegram.messenger.BuildVars
import org.telegram.messenger.LocaleController.getString
import org.telegram.messenger.NotificationCenter
import org.telegram.messenger.R
import org.telegram.messenger.SharedConfig
import org.telegram.messenger.browser.Browser
import org.telegram.ui.ActionBar.ActionBar
import org.telegram.ui.ActionBar.AlertDialog
import org.telegram.ui.Components.BulletinFactory
import org.telegram.ui.Components.UItem
import org.telegram.ui.Components.UniversalAdapter
import org.telegram.ui.LaunchActivity
import java.util.ArrayList

class MainPreferencesActivity : BasePreferencesActivity() {

    enum class PreferenceItem {
        HEADER_CELL,
        GENERAL_CATEGORY,
        APPEARANCE_CATEGORY,
        CHATS_CATEGORY,
        PLUGINS_CATEGORY,
        OTHER_CATEGORY,
        CROWDIN,
        SOURCE_CODE,
        DEVELOPER,
        UPDATE_CHANNEL,
        CHECK_UPDATES,
        REFRESH_REMOTE_CONFIG,
        CREDITS;

        val id: Int = ordinal + 1
    }

    private lateinit var headerSettingsCell: HeaderSettingsCell

    override fun getTitle(): String = getString(R.string.Preferences)
    override fun needHideTitle(): Boolean = true

    override fun createView(context: Context): View {
        headerSettingsCell = HeaderSettingsCell(context)
        fragmentView = super.createView(context)
        if (parentLayout?.isRightLayout == true) actionBar.setBackButtonImage(R.drawable.ic_ab_close)
        return fragmentView
    }

    override fun fillItems(items: ArrayList<UItem>, adapter: UniversalAdapter) {
        items.add(UItem.asCustomShadow(headerSettingsCell, 198).setId(PreferenceItem.HEADER_CELL.id))

        items.add(UItem.asHeader(getString(R.string.Categories)))
        items.add(uButton(PreferenceItem.GENERAL_CATEGORY, getString(R.string.General), R.drawable.msg_media, linkAlias = "general"))
        items.add(uButton(PreferenceItem.APPEARANCE_CATEGORY, getString(R.string.Appearance), R.drawable.msg_theme, linkAlias = "appearance"))
        items.add(uButton(PreferenceItem.CHATS_CATEGORY, getString(R.string.SearchAllChatsShort), R.drawable.msg_discussion, linkAlias = "chats"))
        items.addIf(PluginsController.isPluginEngineSupported(), uButton(PreferenceItem.PLUGINS_CATEGORY, getString(R.string.Plugins), R.drawable.msg_plugins, linkAlias = "plugins"))
        items.add(uButton(PreferenceItem.OTHER_CATEGORY, getString(R.string.LocalOther), R.drawable.msg_fave, linkAlias = "other"))
        items.add(UItem.asShadow())

        items.add(UItem.asHeader(getString(R.string.Links)))
        items.add(uButton(PreferenceItem.CROWDIN, getString(R.string.Crowdin), R.drawable.msg_translate, "Crowdin", linkAlias = "crowdin"))
        items.add(uButton(PreferenceItem.SOURCE_CODE, getString(R.string.SourceCode), R.drawable.msg_delete, "GitHub", linkAlias = "sourceCode"))
        items.add(uButton(PreferenceItem.DEVELOPER, getString(R.string.DeveloperTitle), R.drawable.msg_mention, "@$DEVELOPER_USERNAME", linkAlias = "developer"))
        items.add(uCheck(PreferenceItem.UPDATE_CHANNEL, getString(R.string.ReExtUnstableUpdates), unstableUpdates, getString(R.string.ReExtUnstableUpdatesInfo), linkAlias = "unstableUpdates"))
        items.add(uButton(PreferenceItem.CHECK_UPDATES, getString(R.string.DebugMenuCheckAppUpdate), R.drawable.msg_info, "GitHub", linkAlias = "updates"))
        items.add(uButton(PreferenceItem.REFRESH_REMOTE_CONFIG, getString(R.string.ReExtRemoteConfigRefresh), R.drawable.msg_retry, "reext-config", linkAlias = "remoteConfig"))
        items.add(uButton(PreferenceItem.CREDITS, getString(R.string.ReExtCredits), R.drawable.msg_info, "exteraGram \u00b7 forkgram", showDivider = false, linkAlias = "credits"))
        items.add(UItem.asShadow())
    }

    override fun onClick(item: UItem, view: View, position: Int, x: Float, y: Float) {
        if (item.id <= 0 || item.id > PreferenceItem.entries.size) return
        val clickedItem = PreferenceItem.entries[item.id - 1]
        when (clickedItem) {
            PreferenceItem.HEADER_CELL -> if (!BuildVars.PM_BUILD) (parentActivity as? LaunchActivity)?.checkAppUpdate(true)
            PreferenceItem.GENERAL_CATEGORY -> presentFragment(GeneralPreferencesActivity())
            PreferenceItem.APPEARANCE_CATEGORY -> presentFragment(AppearancePreferencesActivity())
            PreferenceItem.CHATS_CATEGORY -> presentFragment(ChatsPreferencesActivity())
            PreferenceItem.PLUGINS_CATEGORY -> presentFragment(PluginsActivity())
            PreferenceItem.OTHER_CATEGORY -> presentFragment(OtherPreferencesActivity())
            PreferenceItem.CROWDIN -> Browser.openUrl(parentActivity, "https://crowdin.com/project/exteralocales")
            PreferenceItem.SOURCE_CODE -> Browser.openUrl(parentActivity, SOURCE_CODE_URL)
            PreferenceItem.DEVELOPER -> Browser.openUrl(parentActivity, DEVELOPER_URL)
            PreferenceItem.UPDATE_CHANNEL -> {
                toggleBooleanSettingAndRefresh(item) { unstableUpdates = it }
                SharedConfig.lastUpdateCheckTime = 0L
                updateScheduleTimestamp = 0L
                GithubUpdater.clearPendingRelease(view.context)
                NotificationCenter.getGlobalInstance().postNotificationName(NotificationCenter.appUpdateAvailable)
            }
            PreferenceItem.CHECK_UPDATES -> (parentActivity as? LaunchActivity)?.checkAppUpdate(true)
            PreferenceItem.REFRESH_REMOTE_CONFIG -> refreshRemoteConfig()
            PreferenceItem.CREDITS -> showCredits()
        }
    }

    override fun onLongClick(item: UItem, view: View, position: Int, x: Float, y: Float): Boolean {
        if (item.id <= 0 || item.id > PreferenceItem.entries.size) return false
        val clickedItem = PreferenceItem.entries[item.id - 1]
        if (clickedItem == PreferenceItem.HEADER_CELL) {
            useSystemIconShape = !useSystemIconShape
            view.performHapticFeedback(VibratorUtils.getType(HapticFeedbackConstants.KEYBOARD_TAP), HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING)
            view.invalidate()
            return true
        }
        return super.onLongClick(item, view, position, x, y)
    }

    private var remoteConfigRefreshing = false

    private fun refreshRemoteConfig() {
        if (remoteConfigRefreshing) return
        remoteConfigRefreshing = true
        ReExtRemoteConfig.forceRefresh { success, updated ->
            remoteConfigRefreshing = false
            val activity = parentActivity
            if (activity == null || activity.isFinishing) return@forceRefresh
            val textRes = when {
                !success -> R.string.ReExtRemoteConfigFailed
                updated -> R.string.ReExtRemoteConfigUpdated
                else -> R.string.ReExtRemoteConfigUpToDate
            }
            BulletinFactory.of(this).createSimpleBulletin(R.raw.info, getString(textRes)).show()
        }
    }

    private fun showCredits() {
        AlertDialog.Builder(parentActivity).apply {
            setTitle(getString(R.string.ReExtCredits))
            setMessage(getString(R.string.ReExtCreditsInfo))
            setPositiveButton("exteraGram") { _, _ -> Browser.openUrl(parentActivity, EXTERAGRAM_URL) }
            setNeutralButton("forkgram") { _, _ -> Browser.openUrl(parentActivity, FORKGRAM_URL) }
            setNegativeButton(getString(R.string.Close), null)
            show()
        }
    }

    override fun getListTopPadding(topInset: Int): Int =
        topInset + ActionBar.getCurrentActionBarHeight() - AndroidUtilities.dp(20f)

    private companion object {
        const val DEVELOPER_USERNAME = "h3cknn"
        const val DEVELOPER_URL = "https://github.com/realheckerrr-bit"
        const val SOURCE_CODE_URL = "https://github.com/realheckerrr-bit/ReExt"
        const val EXTERAGRAM_URL = "https://github.com/exteraSquad/exteraGram"
        const val FORKGRAM_URL = "https://github.com/forkgram/forkgram-classic"
    }
}

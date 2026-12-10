package org.fossify.messages.activities

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.Settings
import android.text.TextUtils
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.updateLayoutParams
import org.fossify.commons.dialogs.ConfirmationDialog
import org.fossify.commons.extensions.addBlockedNumber
import org.fossify.commons.extensions.copyToClipboard
import org.fossify.commons.extensions.applyColorFilter
import org.fossify.commons.extensions.beGone
import org.fossify.commons.extensions.beVisible
import org.fossify.commons.extensions.beVisibleIf
import org.fossify.commons.extensions.getProperPrimaryColor
import org.fossify.commons.extensions.getProperTextColor
import org.fossify.commons.extensions.notificationManager
import org.fossify.commons.extensions.updateTextColors
import org.fossify.commons.extensions.viewBinding
import org.fossify.commons.helpers.NavigationIcon
import org.fossify.commons.helpers.SimpleContactsHelper
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.models.SimpleContact
import org.fossify.messages.adapters.ContactsAdapter
import org.fossify.messages.databinding.ActivityConversationDetailsBinding
import org.fossify.messages.dialogs.RenameConversationDialog
import org.fossify.messages.extensions.config
import org.fossify.messages.extensions.conversationsDB
import org.fossify.messages.extensions.dialNumber
import org.fossify.messages.extensions.getAddresses
import org.fossify.messages.extensions.getThreadTitle
import org.fossify.messages.extensions.getContactFromAddress
import org.fossify.messages.extensions.getThreadParticipants
import org.fossify.messages.extensions.messagesDB
import org.fossify.messages.extensions.renameConversation
import org.fossify.messages.extensions.startContactDetailsIntent
import org.fossify.messages.helpers.THREAD_ID
import org.fossify.messages.helpers.chatPalette
import org.fossify.messages.helpers.refreshConversations
import org.fossify.messages.models.Conversation

class ConversationDetailsActivity : SimpleActivity() {

    private var threadId: Long = 0L
    private var conversation: Conversation? = null
    private lateinit var participants: ArrayList<SimpleContact>

    private val binding by viewBinding(ActivityConversationDetailsBinding::inflate)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(binding.root)

        setupEdgeToEdge(padBottomSystem = listOf(binding.conversationDetailsNestedScrollview))
        setupMaterialScrollListener(
            scrollingView = binding.conversationDetailsNestedScrollview,
            topAppBar = binding.conversationDetailsAppbar,
        )

        threadId = intent.getLongExtra(THREAD_ID, 0L)
        ensureBackgroundThread {
            conversation = conversationsDB.getConversationWithThreadId(threadId)
            participants = if (conversation != null && conversation!!.isScheduled) {
                val message = messagesDB.getThreadMessages(conversation!!.threadId).firstOrNull()
                message?.participants ?: arrayListOf()
            } else {
                getThreadParticipants(threadId, null)
            }
            runOnUiThread {
                setupHero()
                setupTextViews()
                setupParticipants()
                setupCustomNotifications()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        setupTopAppBar(binding.conversationDetailsAppbar, NavigationIcon.Arrow)
        updateTextColors(binding.conversationDetailsHolder)

        applyArcColors()
    }

    private fun primaryNumber(): String? =
        participants.singleOrNull()?.phoneNumbers?.firstOrNull()?.let { it.value.ifEmpty { it.normalizedNumber } }

    /** Big avatar, name and quick actions (call · contact · copy), plus the phone card and block. */
    private fun setupHero() = binding.apply {
        val title = conversation?.title?.takeIf { it.isNotEmpty() } ?: participants.getThreadTitle()
        detailsName.text = title
        val photoUri = participants.singleOrNull()?.photoUri.orEmpty()
        SimpleContactsHelper(this@ConversationDetailsActivity).loadContactImage(photoUri, detailsAvatar, title)

        val number = primaryNumber()
        val isSingle = number != null
        detailsPhoneCard.beVisibleIf(isSingle)
        detailsCall.beVisibleIf(isSingle)
        detailsContact.beVisibleIf(isSingle)
        detailsCopy.beVisibleIf(isSingle)
        detailsPhoneNumber.text = number.orEmpty()

        detailsCall.setOnClickListener { number?.let { dialNumber(it) } }
        detailsPhoneCard.setOnClickListener { number?.let { dialNumber(it) } }
        detailsCopy.setOnClickListener { number?.let { copyToClipboard(it) } }
        detailsContact.setOnClickListener {
            val address = number ?: return@setOnClickListener
            getContactFromAddress(address) { contact ->
                if (contact != null) {
                    startContactDetailsIntent(contact)
                } else {
                    Intent(Intent.ACTION_INSERT_OR_EDIT).apply {
                        type = ContactsContract.Contacts.CONTENT_ITEM_TYPE
                        putExtra(ContactsContract.Intents.Insert.PHONE, address)
                        try {
                            startActivity(this)
                        } catch (_: Exception) {
                        }
                    }
                }
            }
        }

        detailsBlock.beVisibleIf(participants.isNotEmpty())
        detailsBlock.setOnClickListener {
            val numbers = participants.getAddresses()
            val question = String.format(
                getString(org.fossify.commons.R.string.block_confirmation),
                TextUtils.join(", ", numbers)
            )
            ConfirmationDialog(this@ConversationDetailsActivity, question) {
                ensureBackgroundThread {
                    numbers.forEach { addBlockedNumber(it) }
                    refreshConversations()
                    runOnUiThread {
                        Intent(this@ConversationDetailsActivity, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                            startActivity(this)
                        }
                        finish()
                    }
                }
            }
        }
        applyArcColors()
    }

    private fun applyArcColors() = binding.apply {
        val p = chatPalette()
        val dp = resources.displayMetrics.density
        fun card() = GradientDrawable().apply {
            cornerRadius = 18 * dp
            setColor(p.received)
        }
        window.decorView.setBackgroundColor(p.background)
        conversationDetailsCoordinator.setBackgroundColor(p.background)
        conversationDetailsHolder.setBackgroundColor(p.background)
        updateTopBarColors(conversationDetailsAppbar, p.background)
        conversationDetailsToolbar.navigationIcon?.applyColorFilter(p.accent)
        conversationDetailsToolbar.title = null

        detailsName.setTextColor(p.composerText)
        listOf(detailsCallIcon, detailsContactIcon, detailsCopyIcon).forEach {
            it.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(p.received)
            }
            it.applyColorFilter(p.accent)
        }
        listOf(detailsCallLabel, detailsContactLabel, detailsCopyLabel).forEach { it.setTextColor(p.accent) }

        detailsPhoneCard.background = card()
        detailsPhoneLabel.setTextColor(p.meta)
        detailsPhoneNumber.setTextColor(p.receivedText)
        detailsBlock.background = card()
        detailsNotEncrypted.setTextColor(p.meta)

        listOf(notificationsHeading, conversationNameHeading, membersHeading).forEach {
            it.setTextColor(p.meta)
        }
        listOf(customNotificationsHolder, conversationName, participantsRecyclerview).forEach {
            it.background = card()
            it.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                marginStart = (16 * dp).toInt()
                marginEnd = (16 * dp).toInt()
            }
        }
        customNotifications.setTextColor(p.receivedText)
        customNotificationsButton.setTextColor(p.accent)
        conversationName.setTextColor(p.receivedText)
        conversationName.compoundDrawables.forEach { it?.applyColorFilter(p.meta) }
    }

    private fun setupCustomNotifications() {
        binding.apply {
            notificationsHeading.beVisible()
            customNotificationsHolder.beVisible()
            customNotifications.isChecked = config.customNotifications.contains(threadId.toString())
            customNotificationsButton.beVisibleIf(customNotifications.isChecked)

            customNotificationsHolder.setOnClickListener {
                customNotifications.toggle()
                if (customNotifications.isChecked) {
                    customNotificationsButton.beVisible()
                    config.addCustomNotificationsByThreadId(threadId)
                    createNotificationChannel()
                } else {
                    customNotificationsButton.beGone()
                    config.removeCustomNotificationsByThreadId(threadId)
                    removeNotificationChannel()
                }
            }

            customNotificationsButton.setOnClickListener {
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
                    putExtra(Settings.EXTRA_CHANNEL_ID, threadId.toString())
                    startActivity(this)
                }
            }
        }
    }

    private fun createNotificationChannel() {
        val name = conversation?.title
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setLegacyStreamType(AudioManager.STREAM_NOTIFICATION)
            .build()

        NotificationChannel(threadId.toString(), name, NotificationManager.IMPORTANCE_HIGH).apply {
            setBypassDnd(false)
            enableLights(true)
            setSound(
                RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION),
                audioAttributes
            )
            enableVibration(true)
            notificationManager.createNotificationChannel(this)
        }
    }

    private fun removeNotificationChannel() {
        notificationManager.deleteNotificationChannel(threadId.toString())
    }

    private fun setupTextViews() {
        binding.conversationName.apply {
            ResourcesCompat.getDrawable(
                resources,
                org.fossify.commons.R.drawable.ic_edit_vector,
                theme
            )?.apply {
                applyColorFilter(chatPalette().meta)
                setCompoundDrawablesWithIntrinsicBounds(null, null, this, null)
            }

            text = conversation?.title
            setOnClickListener {
                RenameConversationDialog(
                    this@ConversationDetailsActivity,
                    conversation!!
                ) { title ->
                    text = title
                    ensureBackgroundThread {
                        conversation = renameConversation(conversation!!, newTitle = title)
                    }
                }
            }
        }
    }

    private fun setupParticipants() {
        val adapter = ContactsAdapter(this, participants, binding.participantsRecyclerview) {
            val contact = it as SimpleContact
            val address = contact.phoneNumbers.first().normalizedNumber
            getContactFromAddress(address) { simpleContact ->
                if (simpleContact != null) {
                    startContactDetailsIntent(simpleContact)
                }
            }
        }
        binding.participantsRecyclerview.adapter = adapter
    }
}

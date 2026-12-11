package org.telegram.ui.ActionBar;

import android.util.SparseIntArray;

/** Shared VibeGram colors for built-in themes; semantic warnings, badges and custom themes stay native. */
final class VibeGramPalette {
    private static final SparseIntArray DARK = new SparseIntArray(173);
    private static final SparseIntArray LIGHT = new SparseIntArray(173);

    static {
        add(0xFF1D2831, 0xFFFFFFFF,
                Theme.key_windowBackgroundWhite,
                Theme.key_actionBarDefault,
                Theme.key_actionBarDefaultArchived,
                Theme.key_actionBarActionModeDefault,
                Theme.key_dialogBackground,
                Theme.key_actionBarDefaultSubmenuBackground,
                Theme.key_chat_messagePanelBackground,
                Theme.key_profile_actionBackground,
                Theme.key_chat_inBubble,
                Theme.key_chats_menuBackground,
                Theme.key_inappPlayerBackground);
        add(0xFF141D25, 0xFFF0F5F5,
                Theme.key_windowBackgroundGray,
                Theme.key_dialogBackgroundGray,
                Theme.key_dialogSearchBackground,
                Theme.key_chat_emojiPanelBackground,
                Theme.key_actionBarDefaultSubmenuSeparator,
                Theme.key_dialogGiftsBackground);
        add(0xFFF1F6F7, 0xFF17282D,
                Theme.key_windowBackgroundWhiteBlackText,
                Theme.key_actionBarDefaultTitle,
                Theme.key_actionBarDefaultArchivedTitle,
                Theme.key_actionBarDefaultSearch,
                Theme.key_actionBarDefaultArchivedSearch,
                Theme.key_actionBarDefaultSubmenuItem,
                Theme.key_dialogTextBlack,
                Theme.key_dialogSearchText,
                Theme.key_chat_messagePanelText,
                Theme.key_chat_messageTextIn,
                Theme.key_chat_messageTextOut,
                Theme.key_profile_title,
                Theme.key_chats_name,
                Theme.key_chats_nameArchived,
                Theme.key_chats_menuItemText);
        add(0xFFA2B5BE, 0xFF586B71,
                Theme.key_windowBackgroundWhiteGrayText,
                Theme.key_windowBackgroundWhiteGrayText2,
                Theme.key_windowBackgroundWhiteGrayText3,
                Theme.key_windowBackgroundWhiteGrayText4,
                Theme.key_windowBackgroundWhiteGrayText5,
                Theme.key_windowBackgroundWhiteGrayText6,
                Theme.key_windowBackgroundWhiteGrayText7,
                Theme.key_windowBackgroundWhiteGrayText8,
                Theme.key_windowBackgroundWhiteHintText,
                Theme.key_actionBarDefaultSubtitle,
                Theme.key_actionBarDefaultSearchPlaceholder,
                Theme.key_actionBarDefaultArchivedSearchPlaceholder,
                Theme.key_dialogSearchHint,
                Theme.key_dialogTextHint,
                Theme.key_dialogTextGray2,
                Theme.key_dialogTextGray3,
                Theme.key_dialogTextGray4,
                Theme.key_chat_messagePanelHint,
                Theme.key_chats_message,
                Theme.key_chats_messageArchived,
                Theme.key_chats_message_threeLines,
                Theme.key_chats_date,
                Theme.key_profile_tabText,
                Theme.key_profile_status);
        add(0xFF63D6CC, 0xFF087F79,
                Theme.key_windowBackgroundWhiteGrayIcon,
                Theme.key_windowBackgroundWhiteBlueIcon,
                Theme.key_windowBackgroundWhiteBlueText,
                Theme.key_windowBackgroundWhiteBlueText2,
                Theme.key_windowBackgroundWhiteBlueText3,
                Theme.key_windowBackgroundWhiteBlueText4,
                Theme.key_windowBackgroundWhiteBlueText5,
                Theme.key_windowBackgroundWhiteBlueText6,
                Theme.key_windowBackgroundWhiteBlueText7,
                Theme.key_windowBackgroundWhiteValueText,
                Theme.key_windowBackgroundWhiteLinkText,
                Theme.key_windowBackgroundWhiteBlueHeader,
                Theme.key_dialogTextLink,
                Theme.key_dialogTextBlue,
                Theme.key_dialogTextBlue2,
                Theme.key_dialogTextBlue4,
                Theme.key_dialogButton,
                Theme.key_dialogIcon,
                Theme.key_dialogSearchIcon,
                Theme.key_actionBarDefaultIcon,
                Theme.key_actionBarDefaultArchivedIcon,
                Theme.key_actionBarActionModeDefaultIcon,
                Theme.key_actionBarDefaultSubmenuItemIcon,
                Theme.key_actionBarTabActiveText,
                Theme.key_actionBarTabLine,
                Theme.key_chat_messagePanelIcons,
                Theme.key_chat_messagePanelCursor,
                Theme.key_chat_messageLinkIn,
                Theme.key_chat_messageLinkOut,
                Theme.key_chat_emojiPanelIconSelected,
                Theme.key_profile_actionIcon,
                Theme.key_profile_tabSelectedText,
                Theme.key_profile_tabSelectedLine,
                Theme.key_chats_menuItemIcon,
                Theme.key_chats_menuItemCheck,
                Theme.key_chats_nameMessage,
                Theme.key_chats_attachMessage,
                Theme.key_chats_actionMessage,
                Theme.key_chat_outSentCheck,
                Theme.key_chat_outSentCheckRead,
                Theme.key_chat_outSentCheckSelected,
                Theme.key_chat_outSentCheckReadSelected,
                Theme.key_chat_inReplyLine,
                Theme.key_chat_outReplyLine,
                Theme.key_chat_inReplyNameText,
                Theme.key_chat_outReplyNameText,
                Theme.key_progressCircle,
                Theme.key_fastScrollActive,
                Theme.key_glass_tabSelected,
                Theme.key_glass_tabSelectedText);
        add(0xFF087F79, 0xFF087F79,
                Theme.key_windowBackgroundWhiteBlueButton,
                Theme.key_windowBackgroundChecked,
                Theme.key_dialogFloatingButton,
                Theme.key_dialogCheckboxSquareBackground,
                Theme.key_dialogRoundCheckBox,
                Theme.key_dialogRadioBackgroundChecked,
                Theme.key_dialogInputFieldActivated,
                Theme.key_windowBackgroundWhiteInputFieldActivated,
                Theme.key_checkboxSquareBackground,
                Theme.key_radioBackgroundChecked,
                Theme.key_checkbox,
                Theme.key_chats_actionBackground,
                Theme.key_chats_unreadCounter,
                Theme.key_chats_tabUnreadActiveBackground,
                Theme.key_chat_messagePanelSend,
                Theme.key_chat_messagePanelVoiceBackground,
                Theme.key_featuredStickers_addButton,
                Theme.key_contacts_inviteBackground,
                Theme.key_switchTrackChecked,
                Theme.key_switchTrackBlueChecked);
        add(0xFF06665F, 0xFF06665F,
                Theme.key_chats_actionPressedBackground,
                Theme.key_featuredStickers_addButtonPressed);
        add(0xFF12A49A, 0xFF0A8E85,
                Theme.key_featuredStickers_addButton2);
        add(0xFF30414B, 0xFFDCE7E7,
                Theme.key_divider,
                Theme.key_dialogGrayLine,
                Theme.key_dialogInputField,
                Theme.key_windowBackgroundWhiteInputField);
        add(0xFF536970, 0xFF93A6A8,
                Theme.key_switchTrack,
                Theme.key_switchTrackBlue,
                Theme.key_windowBackgroundUnchecked);
        add(0xFF254D4F, 0xFFD7F0EB,
                Theme.key_chat_outBubble);
        add(0xFF315D60, 0xFFC5E6DF,
                Theme.key_chat_outBubbleSelected);
        add(0xFF2D414A, 0xFFE3EEEF,
                Theme.key_chat_inBubbleSelected);
        add(0x1C63D6CC, 0x16087F79,
                Theme.key_listSelector,
                Theme.key_actionBarDefaultSelector,
                Theme.key_actionBarDefaultArchivedSelector,
                Theme.key_actionBarTabSelector,
                Theme.key_profile_actionPressedBackground,
                Theme.key_profile_tabSelector);
        add(0x4463D6CC, 0x33087F79,
                Theme.key_windowBackgroundWhiteLinkSelection,
                Theme.key_dialogLinkSelection);
        add(0xFFFFFFFF, 0xFFFFFFFF,
                Theme.key_windowBackgroundCheckText,
                Theme.key_dialogFloatingIcon,
                Theme.key_dialogCheckboxSquareCheck,
                Theme.key_dialogRoundCheckBoxCheck,
                Theme.key_checkboxCheck,
                Theme.key_checkboxSquareCheck,
                Theme.key_chats_actionIcon,
                Theme.key_chats_unreadCounterText,
                Theme.key_featuredStickers_buttonText,
                Theme.key_contacts_inviteText,
                Theme.key_switchTrackBlueThumb,
                Theme.key_switchTrackBlueThumbChecked);
        add(0xFFB3D3D0, 0xFF456C69,
                Theme.key_chat_outTimeText,
                Theme.key_chat_outViews,
                Theme.key_chat_outViewsSelected,
                Theme.key_chat_outMenu,
                Theme.key_chat_outMenuSelected,
                Theme.key_chat_outReplyMediaMessageText,
                Theme.key_chat_outReplyMediaMessageSelectedText);
        add(0xFFB2C4CC, 0xFF61767D,
                Theme.key_chat_inTimeText,
                Theme.key_chat_inViews,
                Theme.key_chat_inViewsSelected,
                Theme.key_chat_inMenu,
                Theme.key_chat_inMenuSelected,
                Theme.key_chat_inReplyMediaMessageText,
                Theme.key_chat_inReplyMediaMessageSelectedText);
    }

    private static void add(int dark, int light, int... keys) {
        for (int key : keys) {
            DARK.put(key, dark);
            LIGHT.put(key, light);
        }
    }

    static int get(int key, boolean dark) {
        return (dark ? DARK : LIGHT).get(key, 0);
    }

    private VibeGramPalette() {}
}

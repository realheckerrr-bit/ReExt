package com.exteragram.messenger.boost.encryption;

import org.telegram.messenger.MessageObject;
import org.telegram.messenger.Utilities;

/**
 * Minimal stub for EncryptionHelper (absent from v9.6.6 OSS tag).
 */
public class EncryptionHelper {
    public static final CharSequence[] names = new CharSequence[0];

    public static BaseEncryptor getEncryptorBy(long dialogId) {
        return new BaseEncryptor();
    }

    public static int getEncryptorTypeFor(long dialogId) {
        return 0;
    }

    public static void setEncryptorTypeFor(long dialogId, int type) {
    }

    public static void encryptMessage(String text, long dialogId, int type, Utilities.Callback<String> callback) {
        if (callback != null) {
            callback.run(text);
        }
    }

    public static CharSequence encryptMessage(String text, long dialogId, BaseEncryptor encryptor) {
        return text;
    }

    public static boolean isEncrypted(String message) {
        return false;
    }

    public static boolean isEncrypted(MessageObject messageObject, Object group) {
        return false;
    }

    public static MessageObject decryptMessage(MessageObject messageObject) {
        return messageObject;
    }

    public static MessageObject decryptMessage(MessageObject messageObject, MessageObject.GroupedMessages group) {
        return messageObject;
    }
}

package org.telegram.tgnet;

/** Official MTProto auth.importBotAuthorization. A bot token is never a user-account token. */
public final class VibeGramBotAuthorization extends TLObject {
    private final String botToken;
    public VibeGramBotAuthorization(String token) { this.botToken = token; }
    @Override public TLObject deserializeResponse(InputSerializedData stream, int constructor, boolean exception) {
        return TLRPC.auth_Authorization.TLdeserialize(stream, constructor, exception);
    }
    @Override public void serializeToStream(OutputSerializedData stream) {
        stream.writeInt32(0x67a3ff2c);
        stream.writeInt32(0);
        stream.writeInt32(org.telegram.messenger.BuildVars.APP_ID);
        stream.writeString(org.telegram.messenger.BuildVars.APP_HASH);
        stream.writeString(botToken);
    }
    @Override public String toString() { return "auth.importBotAuthorization [redacted]"; }
}

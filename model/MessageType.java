package model;

public enum MessageType {
    TEXT(1),
    IMAGE(2);

    public final int code;

    MessageType(int code) {
        this.code = code;
    }

    public static MessageType fromCode(int code) {
        for (MessageType t : values()) {
            if (t.code == code) return t;
        }
        throw new IllegalArgumentException("Unknown message type code: " + code);
    }
}

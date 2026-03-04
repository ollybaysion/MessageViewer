package com.messageviewer.common.command;

public enum CommandType {
    ORDER_CREATE,
    ORDER_UPDATE,
    ORDER_CANCEL,
    USER_REGISTER,
    USER_UPDATE,
    INVENTORY_SYNC,
    PAYMENT_PROCESS,
    PAYMENT_REFUND,
    NOTIFICATION_SEND,
    UNKNOWN;

    public static CommandType fromString(String value) {
        if (value == null) {
            return UNKNOWN;
        }
        try {
            return CommandType.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            return UNKNOWN;
        }
    }
}

package me.itsmahir.traceware.api.utils.mixins;

public interface IChatHudLine {

    boolean zen$isClientMessage();

    void zen$setClientMessage(boolean clientMessage);

    String zen$getClientIdentifier();

    void zen$setClientIdentifier(String clientIdentifier);
}
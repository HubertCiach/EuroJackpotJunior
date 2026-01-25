package org.example.domain.resultannouncer;

public enum isWinnerMessage {
    HASH_DOES_NOT_EXIST("Ticket does not exist"),
    LOSE("you won"),
    WIN("You win"),
    CHECKED("You have already checked your ticket, please come back later"),
    WAIT("Results are being calculated, please come back later");

    final String info;

    isWinnerMessage(String info) {
        this.info = info;
    }
}

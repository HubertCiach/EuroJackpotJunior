package org.example.domain.resultannouncer;

public enum isWinnerMessage {
    HASH_DOES_NOT_EXIST("Ticket does not exist"),
    LOSE("you won"),
    WIN("You win");

    final String info;


    isWinnerMessage(String info) {
        this.info = info;
    }
}

package org.example.domain.numberreceiver;

enum ValidationResult {
    NOT_FIVE_NUMBERS_GIVEN("YOU SHOULD GIVE FIVE NUMBERS"),
    NOT_IN_RANGE("YOU SHOULD GIVE NUMBERS FROM 1 TO 50"),
    INPUT_SUCCESS("SUCCESS");

    final String info;

    ValidationResult(String info) {
        this.info = info;
    }
}

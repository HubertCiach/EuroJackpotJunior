package org.example.domain.numberreceiver;

public class HashGeneratorTestImpl implements HashGenerable{

    private final String hash;

    public HashGeneratorTestImpl(String hash) {
        this.hash = hash;
    }

    public HashGeneratorTestImpl() {
        hash = "12345";
    }

    @Override
    public String getHash() {
        return hash;
    }
}

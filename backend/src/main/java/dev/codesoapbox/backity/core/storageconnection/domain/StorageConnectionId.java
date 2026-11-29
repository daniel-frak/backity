package dev.codesoapbox.backity.core.storageconnection.domain;

public record StorageConnectionId(
        String value
) implements Comparable<StorageConnectionId> {

    @Override
    public String toString() {
        return value;
    }

    @Override
    public int compareTo(StorageConnectionId other) {
        return value.compareTo(other.value);
    }
}

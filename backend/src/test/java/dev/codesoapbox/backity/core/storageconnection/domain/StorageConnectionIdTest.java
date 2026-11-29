package dev.codesoapbox.backity.core.storageconnection.domain;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class StorageConnectionIdTest {

    @Nested
    class Constructor {

        @Test
        void shouldCreateFromString() {
            String expectedValue = "storageConnection1";
            var result = new StorageConnectionId(expectedValue);

            assertThat(result.value()).isEqualTo(expectedValue);
        }
    }

    @Nested
    class ToString {

        @Test
        void shouldReturnValue() {
            String idString = "storageConnection1";
            var id = new StorageConnectionId(idString);

            String result = id.toString();

            assertThat(result)
                    .isEqualTo(idString);
        }
    }

    @Nested
    class Comparable {

        @Test
        void shouldReturnZeroGivenComparingSameInstance() {
            var id1 = new StorageConnectionId("S3");

            assertThat(id1).isEqualByComparingTo(id1);
        }

        @Test
        void shouldMaintainComparableAsymmetry() {
            var id1 = new StorageConnectionId("S3");
            var id2 = new StorageConnectionId("LOCAL_FILE_SYSTEM");

            assertThat(id1.compareTo(id2)).isNotEqualTo(id2.compareTo(id1));
        }
    }
}

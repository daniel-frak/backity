package dev.codesoapbox.backity.core.storageconnection.domain;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static java.util.Collections.emptyList;
import static java.util.Collections.emptySet;
import static org.assertj.core.api.Assertions.assertThat;

class StringSanitizerTest {

    @Nested
    class Creation {

        @Nested
        class Constructor {

            @Test
            void shouldDefensivelyCopyCharactersToRemove() {
                Set<Character> charactersToRemove = new HashSet<>();

                var sanitizer = new StringSanitizer(charactersToRemove, emptyList());

                charactersToRemove.add('$');
                String result = sanitizer.sanitize("$");
                assertThat(result).isEqualTo("$");
            }

            @Test
            void shouldDefensivelyCopyCharactersToReplace() {
                List<StringSanitizer.StringReplacement> charactersToReplace = new ArrayList<>();

                var sanitizer = new StringSanitizer(emptySet(), charactersToReplace);

                charactersToReplace.add(new StringSanitizer.StringReplacement("-", "_"));
                String result = sanitizer.sanitize("-");
                assertThat(result).isEqualTo("-");
            }
        }

        @Nested
        class WithAdditionalCharactersToRemove {

            @Test
            void shouldConstructWithAdditionalCharactersToRemove() {
                Set<Character> charactersToRemove = Set.of('$');
                List<StringSanitizer.StringReplacement> charactersToReplace =
                        List.of(new StringSanitizer.StringReplacement("-", "_"));
                var originalSanitizer = new StringSanitizer(charactersToRemove, charactersToReplace);
                Set<Character> additionalCharactersToRemove = Set.of('!');

                StringSanitizer newSanitizer =
                        originalSanitizer.withAdditionalCharactersToRemove(additionalCharactersToRemove);

                String sanitized = newSanitizer.sanitize("$!$!");
                assertThat(sanitized).isEmpty();
            }
        }
    }

    @Nested
    class Sanitize {

        @Test
        void shouldRemoveCharacters() {
            Set<Character> charactersToRemove = Set.of('$');
            var sanitizer = new StringSanitizer(charactersToRemove, emptyList());

            String result = sanitizer.sanitize("Te$t$");

            assertThat(result).isEqualTo("Tet");
        }

        @Test
        void shouldReplaceStrings() {
            List<StringSanitizer.StringReplacement> charactersToReplace =
                    List.of(new StringSanitizer.StringReplacement("-", "_"));
            var sanitizer = new StringSanitizer(emptySet(), charactersToReplace);

            String result = sanitizer.sanitize("Test-1");

            assertThat(result).isEqualTo("Test_1");
        }
    }
}

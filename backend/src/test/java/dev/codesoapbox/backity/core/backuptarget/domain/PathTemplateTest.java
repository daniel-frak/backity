package dev.codesoapbox.backity.core.backuptarget.domain;

import dev.codesoapbox.backity.core.backup.domain.GameProviderId;
import dev.codesoapbox.backity.core.backuptarget.domain.exceptions.InvalidPathTemplatePlaceholdersException;
import dev.codesoapbox.backity.core.game.domain.GameTitle;
import dev.codesoapbox.backity.core.sourcefile.domain.FileName;
import dev.codesoapbox.backity.core.sourcefile.domain.SourceFile;
import dev.codesoapbox.backity.core.sourcefile.domain.TestSourceFile;
import dev.codesoapbox.backity.core.storageconnection.domain.FilePath;
import dev.codesoapbox.backity.shared.domain.exceptions.DomainValueIsEmptyException;
import org.assertj.core.api.InstanceOfAssertFactories;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PathTemplateTest {

    private static final String CHARACTERS_TO_REMOVE = "<>\"|?\n`';!@#$%^*[]~";
    private static final PathTemplate PATH_TEMPLATE_WITH_ALL_PLACEHOLDERS =
            new PathTemplate("/test/{GAME_PROVIDER_ID}/{GAME_TITLE}/{FILENAME}");

    @Nested
    class Constructor {

        @SuppressWarnings("DataFlowIssue")
        @Test
        void shouldThrowGivenNullValue() {
            assertThatThrownBy(() -> new PathTemplate(null))
                    .isInstanceOf(NullPointerException.class)
                    .hasMessageContaining("value");
        }

        @Test
        void shouldThrowGivenBlankValue() {
            String blankValue = " ";

            assertThatThrownBy(() -> new PathTemplate(blankValue))
                    .isInstanceOf(DomainValueIsEmptyException.class)
                    .hasMessageContaining("Path template");
        }

        @Test
        void shouldReturnPathTemplateGivenValidValue() {
            var value = PATH_TEMPLATE_WITH_ALL_PLACEHOLDERS.value();

            var result = new PathTemplate(value);

            assertThat(result.value()).isEqualTo(value);
        }

        /*
         * We want to keep the unsanitized value so that we don't lose it in case of sanitization bugs.
         */
        @Test
        void shouldNotSanitizeValueInConstructor() {
            var unsanitizedValue = PATH_TEMPLATE_WITH_ALL_PLACEHOLDERS.value() + CHARACTERS_TO_REMOVE;

            var result = new PathTemplate(unsanitizedValue);

            assertThat(result.value()).isEqualTo(unsanitizedValue);
        }

        @Test
        void shouldThrowGivenInvalidPlaceholdersInValue() {
            String valueWithInvalidPlaceholderSanitized = "/test/{INVALID_PLACEHOLDER}/{FILENAME}";
            var valueWithInvalidPlaceholder = valueWithInvalidPlaceholderSanitized + CHARACTERS_TO_REMOVE;

            assertThatThrownBy(() -> new PathTemplate(valueWithInvalidPlaceholder))
                    .asInstanceOf(InstanceOfAssertFactories.type(InvalidPathTemplatePlaceholdersException.class))
                    .satisfies(e -> {
                        assertThat(e.getInvalidPlaceholders()).containsOnly("INVALID_PLACEHOLDER");
                        assertThat(e.getPathTemplate()).isEqualTo(valueWithInvalidPlaceholderSanitized);
                    });
        }

        /*
         * We want to make sure we validate the actual value that will be used when constructing the file path,
         * not the initial one, in case the sanitization meaningfully changes it.
         */
        @Test
        void shouldValidateSanitizedValue() {
            String valueWithInvalidPlaceholderSanitized = "/test/{INVALID_PLACEHOLDER}/{FILENAME}";
            var valueWithInvalidPlaceholder = valueWithInvalidPlaceholderSanitized + CHARACTERS_TO_REMOVE;

            assertThatThrownBy(() -> new PathTemplate(valueWithInvalidPlaceholder))
                    .asInstanceOf(InstanceOfAssertFactories.type(InvalidPathTemplatePlaceholdersException.class))
                    .satisfies(e ->
                            assertThat(e.getPathTemplate()).isEqualTo(valueWithInvalidPlaceholderSanitized));
        }
    }

    @Nested
    class ConstructFilePath {

        @Nested
        class BasicFilePathConstruction {

            @Test
            void shouldResolveAllPlaceholders() {
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .gameProviderId(new GameProviderId("someGameProviderId"))
                        .originalGameTitle(new GameTitle("someGameTitle"))
                        .originalFileName(new FileName("someFileName"))
                        .build();

                FilePath result =
                        PATH_TEMPLATE_WITH_ALL_PLACEHOLDERS.constructPath(sourceFile, "/", 0);

                var expectedPath = new FilePath("/test/someGameProviderId/someGameTitle/someFileName");

                assertThat(result).isEqualTo(expectedPath);
            }

            @Test
            void shouldAlwaysAddFileExtensionAtTheEndOfThePath() {
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .originalFileName(new FileName("someFileName.txt"))
                        .build();
                var pathTemplate = new PathTemplate("{FILENAME}_suffix");

                FilePath result = pathTemplate.constructPath(sourceFile, "/", 0);

                var expectedPath = new FilePath("someFileName_suffix.txt");

                assertThat(result).isEqualTo(expectedPath);
            }

            @Test
            void shouldNotThrowGivenNoFileExtensionInFileName() {
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .originalFileName(new FileName("someFileName"))
                        .build();
                var pathTemplate = new PathTemplate("/test/{FILENAME}");

                FilePath result = pathTemplate.constructPath(sourceFile, "/", 0);

                var expectedPath = new FilePath("/test/someFileName");

                assertThat(result).isEqualTo(expectedPath);
            }

            @ParameterizedTest
            @CsvSource({
                    "/test/",
                    "/test"
            })
            void shouldAddFileNameAtEndGivenFileNamePlaceholderIsMissing(String pathTemplateValue) {
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .originalFileName(new FileName("someFileName"))
                        .build();
                var pathTemplate = new PathTemplate(pathTemplateValue);

                FilePath result = pathTemplate.constructPath(sourceFile, "/", 0);

                var expectedPath = new FilePath("/test/someFileName");

                assertThat(result).isEqualTo(expectedPath);
            }

            @Test
            void shouldResolveFilePathGivenNoSeparatorInPathTemplate() {
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .gameProviderId(new GameProviderId("someGameProviderId"))
                        .originalGameTitle(new GameTitle("someGameTitle"))
                        .originalFileName(new FileName("someFileName"))
                        .build();
                var pathTemplate = new PathTemplate("{FILENAME}");

                FilePath result = pathTemplate.constructPath(sourceFile, "/", 0);

                var expectedPath = new FilePath("someFileName");
                assertThat(result).isEqualTo(expectedPath);
            }

            @Test
            void shouldResolveValidFilePathGivenWrongSeparatorInPathTemplate() {
                var wrongPathTemplate = new PathTemplate("{GAME_TITLE}\\{FILENAME}");
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .originalGameTitle(new GameTitle("someGameTitle"))
                        .originalFileName(new FileName("someFileName"))
                        .build();

                FilePath result = wrongPathTemplate.constructPath(sourceFile, "/", 0);

                var expectedPath = new FilePath("someGameTitle/someFileName");
                assertThat(result).isEqualTo(expectedPath);
            }

            @Test
            void shouldAddSuffixGivenSuffixIndexGreaterThanZero() {
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .gameProviderId(new GameProviderId("someGameProviderId"))
                        .originalGameTitle(new GameTitle("someGameTitle"))
                        .originalFileName(new FileName("someFileName.exe"))
                        .build();
                var pathTemplate = new PathTemplate("{FILENAME}");

                FilePath result = pathTemplate.constructPath(sourceFile, "/", 1);

                var expectedPath = new FilePath("someFileName_1.exe");
                assertThat(result).isEqualTo(expectedPath);
            }
        }

        @Nested
        class FilePathSanitization {

            @Test
            void shouldRemoveIllegalCharactersFromPathTemplate() {
                var pathTemplate = new PathTemplate(
                        "/test" + CHARACTERS_TO_REMOVE + "/{FILENAME}" + CHARACTERS_TO_REMOVE);
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .originalFileName(new FileName("someFileName"))
                        .build();

                FilePath result = pathTemplate.constructPath(sourceFile, "/", 0);

                var expectedPath = new FilePath("/test/someFileName");
                assertThat(result).isEqualTo(expectedPath);
            }

            @Test
            void shouldReplaceIllegalCharactersFromPathTemplate() {
                var pathTemplate = new PathTemplate("/some:test\tfolder 1 & 2/{FILENAME}");
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .originalFileName(new FileName("someFileName"))
                        .build();

                FilePath result = pathTemplate.constructPath(sourceFile, "/", 0);

                var expectedPath = new FilePath("/some -test folder 1 and 2/someFileName");
                assertThat(result).isEqualTo(expectedPath);
            }

            @Test
            void shouldRemoveIllegalCharactersFromEachPlaceholderValue() {
                String charactersToRemove = CHARACTERS_TO_REMOVE + "{}\\/";
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .gameProviderId(new GameProviderId("someGameProviderId" + charactersToRemove))
                        .originalGameTitle(new GameTitle("someGameTitle" + charactersToRemove))
                        .originalFileName(new FileName("someFileName" + charactersToRemove))
                        .build();

                FilePath result =
                        PATH_TEMPLATE_WITH_ALL_PLACEHOLDERS.constructPath(sourceFile, "/", 0);

                var expectedPath = new FilePath("/test/someGameProviderId/someGameTitle/someFileName");

                assertThat(result).isEqualTo(expectedPath);
            }

            @Test
            void shouldReplaceIllegalCharactersFromEachPlaceholderValue() {
                SourceFile sourceFile = TestSourceFile.gogBuilder()
                        .gameProviderId(new GameProviderId("some:Game\tProviderId 1"))
                        .originalGameTitle(new GameTitle("some:Game\tTitle 1"))
                        .originalFileName(new FileName("some:File\tName 1"))
                        .build();

                FilePath result =
                        PATH_TEMPLATE_WITH_ALL_PLACEHOLDERS.constructPath(sourceFile, "/", 0);

                var expectedPath =
                        new FilePath("/test/some -Game ProviderId 1/some -Game Title 1/some -File Name 1");

                assertThat(result).isEqualTo(expectedPath);
            }
        }
    }
}

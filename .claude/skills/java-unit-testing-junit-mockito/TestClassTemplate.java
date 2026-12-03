// Template. Replace the Foo* and Item names with the class under test and its types, and this line with the package.

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FooServiceTest {

    @Mock
    private FooRepository fooRepository;

    private FooService fooService;

    @BeforeEach
    void setUp() {
        fooService = new FooService(fooRepository);
    }

    @Test
    void findItem_returnsItem_whenRepositoryHasIt() throws IOException {
        Item item = item(1);
        when(fooRepository.findById(1)).thenReturn(Optional.of(item));

        Optional<Item> result = fooService.findItem(1);

        assertThat(result).containsSame(item);
    }

    @Test
    void findItem_throwsFooExceptionWithCause_whenRepositoryThrows() throws IOException {
        IOException exception = new IOException("disk error");
        when(fooRepository.findById(1)).thenThrow(exception);

        assertThatThrownBy(() -> fooService.findItem(1))
                .isInstanceOf(FooException.class)
                .cause()
                .isSameAs(exception);
    }

    @Test
    void rename_savesItemWithNewTitle_whenTitleIsValid() throws IOException {
        when(fooRepository.findById(1)).thenReturn(Optional.of(item(1, "old title")));

        fooService.rename(1, "new title");

        verify(fooRepository).save(item(1, "new title"));
    }

    @Test
    void rename_throwsFooExceptionWithCause_whenSaveThrows() throws IOException {
        IOException exception = new IOException("disk full");
        when(fooRepository.findById(1)).thenReturn(Optional.of(item(1)));
        doThrow(exception).when(fooRepository).save(any());

        assertThatThrownBy(() -> fooService.rename(1, "new title"))
                .isInstanceOf(FooException.class)
                .cause()
                .isSameAs(exception);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void rename_throwsAndSavesNothing_whenTitleIsBlank(String title) throws IOException {
        assertThatThrownBy(() -> fooService.rename(1, title))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Title must not be blank");

        verify(fooRepository, never()).save(any());
    }

    private static Item item(long id) {
        return item(id, "title " + id);
    }

    private static Item item(long id, String title) {
        return new Item(id, title, "description " + id);
    }
}

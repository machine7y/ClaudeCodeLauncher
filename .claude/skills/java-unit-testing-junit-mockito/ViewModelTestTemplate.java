// Template for a class whose constructor loads data and that exposes its state as an RxJava stream. Replace the Foo*
// and Item names with the class under test and its types, and this line with the package.

import static org.mockito.Mockito.when;

import io.reactivex.rxjava3.observers.TestObserver;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.io.IOException;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FooViewModelTest {

    @Mock
    private FooRepository fooRepository;

    @Test
    void init_showsItems_whenRepositoryReturnsItems() throws IOException {
        List<Item> itemList = List.of(item(1), item(2));
        when(fooRepository.findAll()).thenReturn(itemList);
        FooViewModel viewModel = createFooViewModel();

        TestObserver<FooState> stateObserver = viewModel.state().test();

        stateObserver.assertValue(new FooState(itemList, null));
    }

    @Test
    void onRefreshClicked_keepsItemsAndShowsError_whenRepositoryThrows() throws IOException {
        List<Item> itemList = List.of(item(1));
        when(fooRepository.findAll()).thenReturn(itemList).thenThrow(new IOException("disk error"));
        FooViewModel viewModel = createFooViewModel();
        TestObserver<FooState> stateObserver = viewModel.state().test();

        viewModel.onRefreshClicked();

        stateObserver.assertValues(new FooState(itemList, null), new FooState(itemList, "disk error"));
    }

    private FooViewModel createFooViewModel() {
        return new FooViewModel(fooRepository, Schedulers.trampoline());
    }

    private static Item item(long id) {
        return new Item(id, "title " + id, "description " + id);
    }
}

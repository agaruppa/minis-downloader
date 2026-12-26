package com.tachibana.downloader.ui.browser.bookmarks;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;
import com.tachibana.downloader.core.storage.BrowserRepository;
import io.reactivex.Completable;
import io.reactivex.Single;
import io.reactivex.SingleSource;
import io.reactivex.functions.Function;
import java.util.Collections;

/* loaded from: classes3.dex */
public class EditBookmarkViewModel extends AndroidViewModel {
    BrowserRepository repo;

    public EditBookmarkViewModel(Application application) {
        super(application);
        this.repo = RepositoryHelper.getBrowserRepository(application);
    }

    Completable applyChanges(BrowserBookmark oldBookmark, final BrowserBookmark newBookmark) {
        if (!oldBookmark.url.equals(newBookmark.url)) {
            return this.repo.deleteBookmarks(Collections.singletonList(oldBookmark)).flatMap(new Function() { // from class: com.tachibana.downloader.ui.browser.bookmarks.EditBookmarkViewModel$$ExternalSyntheticLambda0
                @Override // io.reactivex.functions.Function
                public final Object apply(Object obj) throws Exception {
                    SingleSource lambda$applyChanges$0;
                    lambda$applyChanges$0 = EditBookmarkViewModel.this.lambda$applyChanges$0(newBookmark, (Integer) obj);
                    return lambda$applyChanges$0;
                }
            }).ignoreElement();
        }
        return this.repo.updateBookmark(newBookmark).ignoreElement();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public /* synthetic */ SingleSource lambda$applyChanges$0(BrowserBookmark browserBookmark, Integer num) throws Exception {
        return this.repo.addBookmark(browserBookmark);
    }

    Single<Integer> deleteBookmark(BrowserBookmark bookmark) {
        return this.repo.deleteBookmarks(Collections.singletonList(bookmark));
    }
}

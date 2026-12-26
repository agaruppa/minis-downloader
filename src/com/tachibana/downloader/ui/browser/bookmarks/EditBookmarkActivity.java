package com.tachibana.downloader.ui.browser.bookmarks;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentManager;
import com.tachibana.downloader.core.model.data.entity.BrowserBookmark;
import com.tachibana.downloader.core.utils.Utils;
import com.tachibana.downloader.ui.FragmentCallback;

/* loaded from: classes3.dex */
public class EditBookmarkActivity extends AppCompatActivity implements FragmentCallback {
    public static final String TAG_BOOKMARK = "bookmark";
    private static final String TAG_EDIT_BOOKMARK_DIALOG = "edit_bookmark_dialog";
    public static final String TAG_RESULT_ACTION_APPLY_CHANGES = "result_action_apply_changes";
    public static final String TAG_RESULT_ACTION_APPLY_CHANGES_FAILED = "result_action_apply_changes_failed";
    public static final String TAG_RESULT_ACTION_DELETE_BOOKMARK = "result_action_delete_bookmark";
    public static final String TAG_RESULT_ACTION_DELETE_BOOKMARK_FAILED = "result_action_delete_bookmark_failed";
    private EditBookmarkDialog editBookmarkDialog;

    @Override // androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onCreate(Bundle savedInstanceState) {
        setTheme(Utils.getTranslucentAppTheme(getApplicationContext()));
        super.onCreate(savedInstanceState);
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        EditBookmarkDialog editBookmarkDialog = (EditBookmarkDialog) supportFragmentManager.findFragmentByTag(TAG_EDIT_BOOKMARK_DIALOG);
        this.editBookmarkDialog = editBookmarkDialog;
        if (editBookmarkDialog == null) {
            Intent intent = getIntent();
            if (intent == null) {
                throw new NullPointerException("intent is null");
            }
            BrowserBookmark browserBookmark = (BrowserBookmark) intent.getParcelableExtra("bookmark");
            if (browserBookmark == null) {
                throw new NullPointerException("bookmark is null");
            }
            EditBookmarkDialog newInstance = EditBookmarkDialog.newInstance(browserBookmark);
            this.editBookmarkDialog = newInstance;
            newInstance.show(supportFragmentManager, TAG_EDIT_BOOKMARK_DIALOG);
        }
    }

    @Override // com.tachibana.downloader.ui.FragmentCallback
    public void fragmentFinished(Intent intent, FragmentCallback.ResultCode code) {
        setResult((intent.getAction() == null || code != FragmentCallback.ResultCode.OK) ? 0 : -1, intent);
        finish();
    }

    @Override // androidx.activity.ComponentActivity, android.app.Activity
    public void onBackPressed() {
        this.editBookmarkDialog.onBackPressed();
    }
}

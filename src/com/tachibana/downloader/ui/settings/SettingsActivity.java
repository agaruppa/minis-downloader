package com.tachibana.downloader.ui.settings;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.tachibana.downloader.R;
import com.tachibana.downloader.control.ControlPrefs;
import com.tachibana.downloader.core.RepositoryHelper;
import com.tachibana.downloader.core.settings.SettingsRepository;
import com.tachibana.downloader.service.ControlService;

/**
 * Единый 2-уровневый хаб настроек Minis Downloader (DM) в фирменном стиле Minis App Suite.
 * Сохраняет все константы и совместимость с PreferenceActivity и внешними Intent-ами.
 */
public class SettingsActivity extends AppCompatActivity {
    public static final String AppearanceSettings = "AppearanceSettingsFragment";
    public static final String BehaviorSettings = "BehaviorSettingsFragment";
    public static final String BrowserSettings = "BrowserSettingsFragment";
    public static final String ControlSettings = "ControlSettingsFragment";
    public static final String LimitationsSettings = "LimitationsSettingsFragment";
    public static final String StorageSettings = "StorageSettingsFragment";
    public static final String AboutSection = "AboutSection";
    public static final String TAG_OPEN_PREFERENCE = "open_preference";

    private static final int SEC_HUB = 0;
    private static final int SEC_MCP = 1;
    private static final int SEC_ABOUT = 2;

    private MinisDmTheme theme;
    private ControlPrefs controlPrefs;
    private SettingsRepository settingsRepo;
    private int currentSection = SEC_HUB;
    private LinearLayout header;
    private LinearLayout body;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        controlPrefs = new ControlPrefs(getApplicationContext());
        settingsRepo = RepositoryHelper.getSettingsRepository(getApplicationContext());

        if (savedInstanceState != null) {
            currentSection = savedInstanceState.getInt("sec", SEC_HUB);
        } else {
            String openPref = getIntent() != null ? getIntent().getStringExtra(TAG_OPEN_PREFERENCE) : null;
            if (AboutSection.equals(openPref)) {
                currentSection = SEC_ABOUT;
            } else if (ControlSettings.equals(openPref)) {
                currentSection = SEC_MCP;
            } else if (!TextUtils.isEmpty(openPref)) {
                openSubPreference(openPref, titleForSection(openPref));
                finish();
                return;
            }
        }
        rebuildScreen();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("sec", currentSection);
    }

    @Override
    protected void onResume() {
        super.onResume();
        rebuildScreen();
    }

    @Override
    public void onBackPressed() {
        if (currentSection != SEC_HUB) {
            String openPref = getIntent() != null ? getIntent().getStringExtra(TAG_OPEN_PREFERENCE) : null;
            if (AboutSection.equals(openPref) || ControlSettings.equals(openPref)) {
                super.onBackPressed();
            } else {
                currentSection = SEC_HUB;
                rebuildScreen();
            }
        } else {
            super.onBackPressed();
        }
    }

    private void rebuildScreen() {
        theme = MinisDmTheme.resolve(this);
        theme.applyWindow(this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(theme.bg);

        // Top Bar
        header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(14), dp(16), dp(10));

        TextView back = makePill("←", theme.pill, theme.textPrimary, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onBackPressed();
            }
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.rightMargin = dp(12);
        header.addView(back, blp);

        if (currentSection == SEC_HUB) {
            ImageView icon = new ImageView(this);
            icon.setImageResource(R.mipmap.ic_launcher);
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(dp(30), dp(30));
            ilp.rightMargin = dp(10);
            header.addView(icon, ilp);
        }

        TextView title = new TextView(this);
        title.setText(headerTitle());
        title.setTextSize(20f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextColor(theme.textPrimary);
        header.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16), dp(4), dp(16), dp(24));
        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        if (currentSection == SEC_MCP) {
            buildMcpSection();
        } else if (currentSection == SEC_ABOUT) {
            buildAboutSection();
        } else {
            buildHub();
        }

        setContentView(root);
        MinisDmTheme.applyEdgePadding(header, 14, 10, true, false);
        MinisDmTheme.applyEdgePadding(body, 4, 24, false, true);
    }

    private boolean isRu() {
        String lang = java.util.Locale.getDefault().getLanguage();
        return "ru".equalsIgnoreCase(lang) || "be".equalsIgnoreCase(lang) || "uk".equalsIgnoreCase(lang);
    }

    private String tr(String ru, String en) {
        return isRu() ? ru : en;
    }

    private String headerTitle() {
        if (currentSection == SEC_MCP) return getString(R.string.pref_header_remote_control);
        if (currentSection == SEC_ABOUT) return getString(R.string.about_title);
        return getString(R.string.settings);
    }

    // ------------------------------------------------------------------ HUB

    private void buildHub() {
        // Featured MCP / Remote Control Hero Card
        boolean enabled = controlPrefs.isEnabled();
        boolean live = ControlService.isServerRunning();
        int port = controlPrefs.getPort();
        String badge = live ? ("● 127.0.0.1:" + port)
                : (enabled ? ("127.0.0.1:" + port) : tr("Выключен", "Off"));
        int badgeCol = live ? theme.ok : (enabled ? theme.accent : theme.textSecondary);

        LinearLayout mcpCard = addCard(tr("MCP и управление агентами", "MCP & Agent API"), badge, badgeCol);
        addHubRow(mcpCard, getString(R.string.pref_header_remote_control),
                tr("Удалённое управление ИИ-агентами через MCP и локальный HTTP JSON API", "Remote control by AI agents via MCP / local HTTP JSON API"), true, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        currentSection = SEC_MCP;
                        rebuildScreen();
                    }
                });

        // Main Categories Card
        LinearLayout mainCard = addCard(getString(R.string.settings), null, 0);
        addHubRow(mainCard, getString(R.string.pref_header_appearance), themeSummary(), false, new View.OnClickListener() {
            @Override public void onClick(View v) { openSubPreference(AppearanceSettings, getString(R.string.pref_header_appearance)); }
        });
        addDivider(mainCard);
        addHubRow(mainCard, getString(R.string.pref_header_behavior), tr("Автозапуск, только Wi-Fi, контроль батареи, повторы", "Autostart, Wi-Fi only, battery control, retries"), false, new View.OnClickListener() {
            @Override public void onClick(View v) { openSubPreference(BehaviorSettings, getString(R.string.pref_header_behavior)); }
        });
        addDivider(mainCard);
        addHubRow(mainCard, getString(R.string.pref_header_limitations), limitsSummary(), false, new View.OnClickListener() {
            @Override public void onClick(View v) { openSubPreference(LimitationsSettings, getString(R.string.pref_header_limitations)); }
        });
        addDivider(mainCard);
        addHubRow(mainCard, getString(R.string.pref_header_storage), tr("Папка загрузок (SAF), замена файлов, автоочистка", "Download folder (SAF), replace files, auto-cleanup"), false, new View.OnClickListener() {
            @Override public void onClick(View v) { openSubPreference(StorageSettings, getString(R.string.pref_header_storage)); }
        });
        addDivider(mainCard);
        addHubRow(mainCard, getString(R.string.pref_header_browser), tr("Домашняя страница, поиск, блокировка рекламы, JS", "Home page, search engine, ad blocker, JavaScript"), false, new View.OnClickListener() {
            @Override public void onClick(View v) { openSubPreference(BrowserSettings, getString(R.string.pref_header_browser)); }
        });

        // About & License Card
        LinearLayout aboutCard = addCard(null, null, 0);
        addHubRow(aboutCard, getString(R.string.about_title),
                getString(R.string.app_name) + " · v" + appVersionName() + " · GPL-3.0 · MCP", false, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        currentSection = SEC_ABOUT;
                        rebuildScreen();
                    }
                });
    }

    // -------------------------------------------------------------- MCP SECTION

    private void buildMcpSection() {
        boolean enabled = controlPrefs.isEnabled();
        boolean live = ControlService.isServerRunning();
        final int port = controlPrefs.getPort();
        String badge = live ? tr("Активен", "Active")
                : (enabled ? tr("Включён", "Enabled") : tr("Выключен", "Off"));
        int badgeCol = live ? theme.ok : (enabled ? theme.accent : theme.textSecondary);

        LinearLayout srvCard = addCard(tr("MCP и управление агентами", "MCP & Agent API"), badge, badgeCol);

        // Toggle row
        LinearLayout swRow = new LinearLayout(this);
        swRow.setOrientation(LinearLayout.HORIZONTAL);
        swRow.setGravity(Gravity.CENTER_VERTICAL);
        swRow.setPadding(dp(4), dp(8), dp(4), dp(8));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView t = new TextView(this);
        t.setText(R.string.pref_control_enabled_title);
        t.setTextSize(15.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(theme.textPrimary);
        col.addView(t);

        TextView s = new TextView(this);
        s.setText(R.string.pref_control_enabled_summary);
        s.setTextSize(12.5f);
        s.setTextColor(theme.textSecondary);
        s.setPadding(0, dp(2), 0, 0);
        col.addView(s);
        swRow.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final Switch sw = new Switch(this);
        sw.setChecked(enabled);
        sw.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean next = sw.isChecked();
                controlPrefs.setEnabled(next);
                if (next) ControlService.start(getApplicationContext());
                else ControlService.stop(getApplicationContext());
                body.postDelayed(new Runnable() {
                    @Override public void run() { rebuildScreen(); }
                }, 220);
            }
        });
        swRow.addView(sw);
        srvCard.addView(swRow);

        addDivider(srvCard);

        // Port row
        addHubRow(srvCard, getString(R.string.pref_control_port_title), "127.0.0.1:" + port, false, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showPortSheet(port);
            }
        });

        // Token & Auth Card
        LinearLayout tokCard = addCard(getString(R.string.pref_control_token_title), null, 0);
        final String token = controlPrefs.getToken();
        String masked = token.length() > 10 ? (token.substring(0, 6) + "••••••••" + token.substring(token.length() - 4)) : "••••••••";

        addHubRow(tokCard, getString(R.string.pref_control_copy_token), masked, true, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyText(ControlPrefs.KEY_TOKEN, token, R.string.pref_control_token_copied);
            }
        });
        addDivider(tokCard);
        addHubRow(tokCard, getString(R.string.pref_control_regenerate_token_title),
                getString(R.string.pref_control_regenerate_token_summary), false, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showRegenerateSheet();
                    }
                });

        // MCP Agent Documentation Card
        LinearLayout docCard = addCard(tr("Управление ИИ-агентами через MCP", "AI agent control via MCP"), "HTTP JSON / MCP", theme.accent);
        TextView doc = new TextView(this);
        doc.setText(tr("Подключайте ИИ-агентов и MCP-мосты к http://127.0.0.1:" + port + " с заголовком «Authorization: Bearer <token>». Сервер работает в фоне без открытия интерфейса.\n\nДоступные эндпоинты:\n• GET /status — состояние и счётчики\n• GET /list — список загрузок\n• POST /add — добавить URL ({\"url\":\"...\"})\n• POST /pause · /resume · /remove\n• POST /limit — лимит скорости\n• POST /open_ui — открыть приложение", "Connect AI agents or MCP bridges to http://127.0.0.1:" + port + " with header \"Authorization: Bearer <token>\". Runs in the background without opening the UI.\n\nEndpoints:\n• GET /status — engine status & counts\n• GET /list — active, queued & finished downloads\n• POST /add — queue URL ({\"url\":\"...\"})\n• POST /pause · /resume · /remove\n• POST /limit — set speed limit\n• POST /open_ui — bring app to foreground"));
        doc.setTextSize(13f);
        doc.setLineSpacing(dp(3), 1f);
        doc.setTextColor(theme.textSecondary);
        doc.setPadding(dp(4), dp(4), dp(4), dp(10));
        docCard.addView(doc);

        TextView copyEndpoint = makePill(tr("Скопировать адрес API", "Copy API URL"), theme.accentSoft, theme.accent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyTextStr("dm_endpoint", "http://127.0.0.1:" + port, tr("Адрес API скопирован", "API URL copied"));
            }
        });
        docCard.addView(copyEndpoint, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void showPortSheet(int currentPort) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        TextView msg = new TextView(this);
        msg.setText(R.string.pref_control_port_dialog_msg);
        msg.setTextSize(13f);
        msg.setTextColor(theme.textSecondary);
        msg.setPadding(dp(4), 0, dp(4), dp(10));
        box.addView(msg);

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(currentPort));
        input.setTextColor(theme.textPrimary);
        input.setBackground(theme.rounded(this, theme.cardAlt, 14));
        input.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ilp.bottomMargin = dp(14);
        box.addView(input, ilp);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setGravity(Gravity.END);

        final Dialog[] holder = new Dialog[1];
        TextView cancel = makePill(getString(android.R.string.cancel), theme.pill, theme.textPrimary, new View.OnClickListener() {
            @Override public void onClick(View v) { if (holder[0] != null) holder[0].dismiss(); }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.rightMargin = dp(10);
        btns.addView(cancel, clp);

        TextView save = makePill(getString(R.string.ok), theme.accent, theme.onAccent, new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    int p = Integer.parseInt(input.getText().toString().trim());
                    if (p < ControlPrefs.MIN_PORT || p > ControlPrefs.MAX_PORT) {
                        Toast.makeText(SettingsActivity.this, R.string.pref_control_port_dialog_msg, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    controlPrefs.setPort(p);
                    if (controlPrefs.isEnabled()) ControlService.reload(getApplicationContext());
                    if (holder[0] != null) holder[0].dismiss();
                    body.postDelayed(new Runnable() {
                        @Override public void run() { rebuildScreen(); }
                    }, 220);
                } catch (Throwable ignored) {
                    Toast.makeText(SettingsActivity.this, R.string.pref_control_port_dialog_msg, Toast.LENGTH_SHORT).show();
                }
            }
        });
        btns.addView(save);
        box.addView(btns);

        holder[0] = MinisDmSheet.create(this, theme, getString(R.string.pref_control_port_title), box);
        holder[0].show();
    }

    private void showRegenerateSheet() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);

        TextView msg = new TextView(this);
        msg.setText(R.string.pref_control_regenerate_token_confirm);
        msg.setTextSize(14f);
        msg.setTextColor(theme.textSecondary);
        msg.setPadding(dp(4), 0, dp(4), dp(16));
        box.addView(msg);

        LinearLayout btns = new LinearLayout(this);
        btns.setOrientation(LinearLayout.HORIZONTAL);
        btns.setGravity(Gravity.END);

        final Dialog[] holder = new Dialog[1];
        TextView cancel = makePill(getString(android.R.string.cancel), theme.pill, theme.textPrimary, new View.OnClickListener() {
            @Override public void onClick(View v) { if (holder[0] != null) holder[0].dismiss(); }
        });
        LinearLayout.LayoutParams clp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.rightMargin = dp(10);
        btns.addView(cancel, clp);

        TextView ok = makePill(getString(R.string.ok),
                MinisDmTheme.withAlpha(theme.danger, theme.dark ? 55 : 35), theme.danger, new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        controlPrefs.regenerateToken();
                        if (controlPrefs.isEnabled()) ControlService.reload(getApplicationContext());
                        Toast.makeText(getApplicationContext(), R.string.pref_control_regenerate_token_done, Toast.LENGTH_SHORT).show();
                        if (holder[0] != null) holder[0].dismiss();
                        rebuildScreen();
                    }
                });
        btns.addView(ok);
        box.addView(btns);

        holder[0] = MinisDmSheet.create(this, theme, getString(R.string.pref_control_regenerate_token_title), box);
        holder[0].show();
    }

    // -------------------------------------------------------------- ABOUT

    private void buildAboutSection() {
        LinearLayout hero = addCard(null, null, 0);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        hero.setPadding(dp(18), dp(20), dp(18), dp(18));

        ImageView icon = new ImageView(this);
        icon.setImageResource(R.mipmap.ic_launcher);
        hero.addView(icon, new LinearLayout.LayoutParams(dp(72), dp(72)));

        TextView name = new TextView(this);
        name.setText(R.string.app_name);
        name.setTextSize(20f);
        name.setTypeface(Typeface.DEFAULT_BOLD);
        name.setTextColor(theme.textPrimary);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, dp(10), 0, dp(2));
        hero.addView(name);

        TextView ver = new TextView(this);
        ver.setText("v" + appVersionName() + " (" + appVersionCode() + ") · Minis App Suite");
        ver.setTextSize(13f);
        ver.setTextColor(theme.accent);
        ver.setGravity(Gravity.CENTER);
        hero.addView(ver);

        TextView desc = new TextView(this);
        desc.setText(tr("Свободный менеджер загрузок в едином стиле Minis App Suite: многопоточная загрузка, SAF-хранилище и фоновое удалённое управление ИИ-агентами через MCP и локальный HTTP JSON API.", "Open-source download manager in unified Minis App Suite design with multi-threaded downloads, SAF storage, and background remote control by AI agents via MCP / local HTTP JSON API."));
        desc.setTextSize(13.5f);
        desc.setLineSpacing(dp(3), 1f);
        desc.setTextColor(theme.textSecondary);
        desc.setGravity(Gravity.CENTER);
        desc.setPadding(dp(4), dp(12), dp(4), dp(4));
        hero.addView(desc);

        LinearLayout info = addCard(getString(R.string.about_title), "GPL-3.0", theme.accent);
        addInfoRow(info, tr("Разработчик", "Developer"), "agaruppa · Minis App Suite", null);
        addDivider(info);
        addInfoRow(info, tr("MCP и управление агентами", "MCP & Agent API"), tr("Локальный HTTP JSON API на 127.0.0.1 с Bearer-авторизацией для ИИ-агентов и MCP", "Local HTTP JSON API on 127.0.0.1 with Bearer auth for AI agents & MCP servers"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                currentSection = SEC_MCP;
                rebuildScreen();
            }
        });
        addDivider(info);
        addInfoRow(info, "GitHub", "github.com/agaruppa/minis-downloader", new View.OnClickListener() {
            @Override public void onClick(View v) { openUrl("https://github.com/agaruppa/minis-downloader"); }
        });
        addDivider(info);
        addInfoRow(info, "F-Droid", "agaruppa.github.io/fdroid", new View.OnClickListener() {
            @Override public void onClick(View v) { openUrl("https://agaruppa.github.io/fdroid/"); }
        });
        addDivider(info);
        addInfoRow(info, tr("Лицензия и происхождение", "License & attribution"), tr("GNU General Public License v3.0 (GPL-3.0-only). Основано на открытом исходном коде Download Navi (GPL-3.0, оригинал © Yaroslav Pronin), переработано и развивается agaruppa в составе Minis App Suite.", "GNU General Public License v3.0 (GPL-3.0-only). Based on the open-source Download Navi codebase (GPL-3.0, original © Yaroslav Pronin), reworked and maintained by agaruppa as part of Minis App Suite."), new View.OnClickListener() {
            @Override public void onClick(View v) { openUrl("https://www.gnu.org/licenses/gpl-3.0.html"); }
        });
    }

    // -------------------------------------------------------------- HELPERS

    private void openSubPreference(String fragmentSimpleName, String title) {
        Intent intent = new Intent(this, PreferenceActivity.class);
        intent.putExtra(PreferenceActivity.TAG_CONFIG, new PreferenceActivityConfig(fragmentSimpleName, title));
        startActivity(intent);
    }

    private String titleForSection(String key) {
        if (AppearanceSettings.equals(key)) return getString(R.string.pref_header_appearance);
        if (BehaviorSettings.equals(key)) return getString(R.string.pref_header_behavior);
        if (LimitationsSettings.equals(key)) return getString(R.string.pref_header_limitations);
        if (StorageSettings.equals(key)) return getString(R.string.pref_header_storage);
        if (BrowserSettings.equals(key)) return getString(R.string.pref_header_browser);
        if (ControlSettings.equals(key)) return getString(R.string.pref_header_remote_control);
        return getString(R.string.settings);
    }

    private String themeSummary() {
        try {
            int th = settingsRepo.theme();
            int thDark = Integer.parseInt(getString(R.string.pref_theme_dark_value));
            int thBlack = Integer.parseInt(getString(R.string.pref_theme_black_value));
            int thLight = Integer.parseInt(getString(R.string.pref_theme_light_value));
            if (th == thBlack) return tr("Чёрная (AMOLED)", "Black (AMOLED)");
            if (th == thDark) return tr("Тёмная", "Dark");
            if (th == thLight) return tr("Светлая", "Light");
            return tr("Системная", "System");
        } catch (Throwable ignored) {
            return "";
        }
    }

    private String limitsSummary() {
        try {
            int max = settingsRepo.maxActiveDownloads();
            return getString(R.string.pref_max_active_downloads_title) + ": " + max;
        } catch (Throwable ignored) {
            return "";
        }
    }

    private LinearLayout addCard(String title, String badgeText, int badgeColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(theme.rounded(this, theme.card, 20));
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        body.addView(card, lp);

        if ((title != null && title.length() > 0) || (badgeText != null && badgeText.length() > 0)) {
            LinearLayout hdr = new LinearLayout(this);
            hdr.setOrientation(LinearLayout.HORIZONTAL);
            hdr.setGravity(Gravity.CENTER_VERTICAL);
            hdr.setPadding(dp(4), 0, dp(4), dp(6));

            TextView tv = new TextView(this);
            tv.setText(title == null ? "" : title);
            tv.setTextSize(13f);
            tv.setTypeface(Typeface.DEFAULT_BOLD);
            tv.setTextColor(theme.accent);
            hdr.addView(tv, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            if (badgeText != null && badgeText.length() > 0) {
                TextView b = new TextView(this);
                b.setText(badgeText);
                b.setTextSize(11.5f);
                b.setTypeface(Typeface.DEFAULT_BOLD);
                b.setTextColor(badgeColor);
                b.setBackground(theme.rounded(this, MinisDmTheme.withAlpha(badgeColor, theme.dark ? 45 : 28), 11));
                b.setPadding(dp(9), dp(3), dp(9), dp(3));
                hdr.addView(b);
            }
            card.addView(hdr);
        }
        return card;
    }

    private void addHubRow(LinearLayout card, String title, String subtitle, boolean highlight, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(10), dp(4), dp(10));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(15.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(theme.textPrimary);
        col.addView(t);

        if (subtitle != null && subtitle.length() > 0) {
            TextView s = new TextView(this);
            s.setText(subtitle);
            s.setTextSize(12.5f);
            s.setTextColor(highlight ? theme.accent : theme.textSecondary);
            s.setPadding(0, dp(2), 0, 0);
            col.addView(s);
        }
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView chev = new TextView(this);
        chev.setText("›");
        chev.setTextSize(22f);
        chev.setTextColor(theme.textSecondary);
        chev.setPadding(dp(8), 0, dp(2), 0);
        row.addView(chev);

        row.setOnClickListener(click);
        card.addView(row);
    }

    private void addInfoRow(LinearLayout card, String title, String value, View.OnClickListener click) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(4), dp(10), dp(4), dp(10));

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        TextView t = new TextView(this);
        t.setText(title);
        t.setTextSize(14.5f);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        t.setTextColor(theme.textPrimary);
        col.addView(t);

        if (value != null && value.length() > 0) {
            TextView s = new TextView(this);
            s.setText(value);
            s.setTextSize(12.5f);
            s.setLineSpacing(dp(2), 1f);
            s.setTextColor(click != null ? theme.accent : theme.textSecondary);
            s.setPadding(0, dp(2), 0, 0);
            col.addView(s);
        }
        row.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        if (click != null) {
            TextView chev = new TextView(this);
            chev.setText("↗");
            chev.setTextSize(16f);
            chev.setTextColor(theme.accent);
            row.addView(chev);
            row.setOnClickListener(click);
        }
        card.addView(row);
    }

    private void addDivider(LinearLayout parent) {
        View d = new View(this);
        d.setBackgroundColor(theme.divider);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = dp(4);
        lp.rightMargin = dp(4);
        parent.addView(d, lp);
    }

    private TextView makePill(String text, int bg, int fg, View.OnClickListener click) {
        TextView btn = new TextView(this);
        btn.setText(text);
        btn.setTextSize(14f);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(fg);
        btn.setGravity(Gravity.CENTER);
        btn.setMinHeight(dp(38));
        btn.setPadding(dp(14), dp(7), dp(14), dp(7));
        btn.setBackground(theme.rounded(this, bg, 19));
        btn.setOnClickListener(click);
        return btn;
    }

    private void copyTextStr(String label, String text, String toastMsg) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, text));
            Toast.makeText(getApplicationContext(), toastMsg, Toast.LENGTH_SHORT).show();
        }
    }

    private void copyText(String label, String text, int toastRes) {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText(label, text));
            Toast.makeText(getApplicationContext(), toastRes, Toast.LENGTH_SHORT).show();
        }
    }

    private void openUrl(String url) {
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(i);
        } catch (Throwable ignored) {
        }
    }

    private String appVersionName() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Throwable t) {
            return "2.2";
        }
    }

    private int appVersionCode() {
        try {
            return getPackageManager().getPackageInfo(getPackageName(), 0).versionCode;
        } catch (Throwable t) {
            return 19;
        }
    }

    private int dp(int v) {
        return MinisDmTheme.dp(this, v);
    }
}

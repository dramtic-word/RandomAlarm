package com.dsh.randomalarm;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Pair;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** 选择一个可启动的应用，返回包名与显示名。 */
public class AppPickerActivity extends Activity {
    public static final String EXTRA_PACKAGE = "package";
    public static final String EXTRA_NAME = "name";

    private final List<Pair<String, String>> all = new ArrayList<>();
    private final List<Pair<String, String>> shown = new ArrayList<>();
    private final List<String> labels = new ArrayList<>();
    private ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Prefs.applyOrientation(this);
        PackageManager pm = getPackageManager();
        Intent main = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> ris;
        try {
            ris = pm.queryIntentActivities(main, 0);
        } catch (Exception e) {
            ris = new ArrayList<>();
        }
        Set<String> seen = new HashSet<>();
        for (ResolveInfo ri : ris) {
            if (ri.activityInfo == null) continue;
            String pkg = ri.activityInfo.packageName;
            if (pkg == null || pkg.equals(getPackageName())) continue;
            if (!seen.add(pkg)) continue;
            all.add(new Pair<>(pkg, ri.loadLabel(pm).toString()));
        }
        all.sort((a, b) -> a.second.compareToIgnoreCase(b.second));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(0, 8, 0, 0);
        EditText search = new EditText(this);
        search.setHint("搜索应用");
        root.addView(search);
        ListView list = new ListView(this);
        root.addView(list, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));
        setContentView(root);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, labels);
        list.setAdapter(adapter);
        list.setOnItemClickListener((parent, view, position, id) -> {
            if (position < 0 || position >= shown.size()) return;
            Pair<String, String> sel = shown.get(position);
            Intent out = new Intent();
            out.putExtra(EXTRA_PACKAGE, sel.first);
            out.putExtra(EXTRA_NAME, sel.second);
            setResult(RESULT_OK, out);
            finish();
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                filter(s == null ? "" : s.toString());
            }
        });
        filter("");
    }

    private void filter(String q) {
        String query = q.trim().toLowerCase();
        shown.clear();
        labels.clear();
        for (Pair<String, String> p : all) {
            if (query.isEmpty() || p.second.toLowerCase().contains(query)) {
                shown.add(p);
                labels.add(p.second);
            }
        }
        adapter.notifyDataSetChanged();
    }
}

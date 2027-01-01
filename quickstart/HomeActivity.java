package com.example.quickstart;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.drawerlayout.widget.DrawerLayout;
import java.util.ArrayList;
import java.util.List;

public class HomeActivity extends Activity {
    private DrawerLayout drawerLayout;
    private ListView dataList, drawerList;
    private ItemAdapter adapter;
    private final List<AppItem> allItems = new ArrayList<>();
    private final List<AppItem> visibleItems = new ArrayList<>();
    private int selectedPosition = -1;
    private String currentTab = "All";
    private static final String[] DRAWER_ITEMS = {"Dashboard", "Learning", "Calendar", "Tasks", "Progress", "Messages", "Profile", "Log out"};

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);
        drawerLayout = findViewById(R.id.drawerLayout);
        dataList = findViewById(R.id.dataList);
        drawerList = findViewById(R.id.drawerList);
        String name = getSharedPreferences("account", MODE_PRIVATE).getString("name", "there");
        ((TextView)findViewById(R.id.welcomeText)).setText("Hello, " + name + " 👋");

        loadData();
        adapter = new ItemAdapter();
        dataList.setAdapter(adapter);
        registerForContextMenu(dataList);
        dataList.setOnItemClickListener((parent, view, position, id) -> {
            selectedPosition = position;
            showPopup(view, position);
        });
        setupTabs();
        setupDrawer();
        findViewById(R.id.menuButton).setOnClickListener(v -> drawerLayout.openDrawer(findViewById(R.id.drawerPanel)));
        findViewById(R.id.optionsButton).setOnClickListener(v -> openOptionsMenu());
    }

    // Internal data source: an in-memory ArrayList initialized with application learning items.
    private void loadData() {
        allItems.clear();
        allItems.add(new AppItem("📚", "My Learning", "Browse lessons and learning resources", "Learning"));
        allItems.add(new AppItem("📅", "Calendar", "Plan and review your schedule", "Planning"));
        allItems.add(new AppItem("✅", "Tasks", "Keep track of your daily tasks", "Planning"));
        allItems.add(new AppItem("📊", "Progress", "Review your learning progress", "Learning"));
        allItems.add(new AppItem("💬", "Messages", "Stay connected with your team", "Communication"));
        allItems.add(new AppItem("⚙️", "Settings", "Manage application preferences", "Other"));
        filterItems("All");
    }

    private void filterItems(String tab) {
        currentTab = tab;
        visibleItems.clear();
        for (AppItem item : allItems) if (tab.equals("All") || item.category.equals(tab)) visibleItems.add(item);
        if (adapter != null) adapter.notifyDataSetChanged();
        TextView label = findViewById(R.id.sectionTitle);
        if (label != null) label.setText(tab.equals("All") ? "Your modules" : tab + " modules");
    }

    private void setupTabs() {
        int[] ids = {R.id.tabAll, R.id.tabLearning, R.id.tabPlanning, R.id.tabCommunication};
        String[] tabs = {"All", "Learning", "Planning", "Communication"};
        for (int i = 0; i < ids.length; i++) {
            final String tab = tabs[i];
            findViewById(ids[i]).setOnClickListener(v -> filterItems(tab));
        }
    }

    private void setupDrawer() {
        drawerList.setAdapter(new android.widget.ArrayAdapter<>(this, android.R.layout.simple_list_item_1, DRAWER_ITEMS));
        drawerList.setOnItemClickListener((parent, view, position, id) -> {
            drawerLayout.closeDrawer(findViewById(R.id.drawerPanel));
            String choice = DRAWER_ITEMS[position];
            if (choice.equals("Profile")) startActivity(new Intent(this, ProfileActivity.class));
            else if (choice.equals("Log out")) logout();
            else if (choice.equals("Dashboard")) filterItems("All");
            else if (choice.equals("Learning") || choice.equals("Calendar") || choice.equals("Tasks") || choice.equals("Progress") || choice.equals("Messages")) {
                if (choice.equals("Calendar") || choice.equals("Tasks")) filterItems("Planning");
                else if (choice.equals("Messages")) filterItems("Communication");
                else filterItems("Learning");
            }
        });
    }

    @Override public boolean onCreateOptionsMenu(Menu menu) {
        menu.add(0, 1, 0, "Add item").setShowAsAction(MenuItem.SHOW_AS_ACTION_NEVER);
        menu.add(0, 2, 1, "Profile");
        menu.add(0, 3, 2, "Log out");
        return true;
    }

    @Override public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) { showAddDialog(); return true; }
        if (item.getItemId() == 2) { startActivity(new Intent(this, ProfileActivity.class)); return true; }
        if (item.getItemId() == 3) { logout(); return true; }
        return super.onOptionsItemSelected(item);
    }

    @Override public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        android.widget.AdapterView.AdapterContextMenuInfo info = (android.widget.AdapterView.AdapterContextMenuInfo) menuInfo;
        selectedPosition = info.position;
        menu.setHeaderTitle(visibleItems.get(selectedPosition).title);
        menu.add(0, 10, 0, "Edit item");
        menu.add(0, 11, 1, "Delete item");
    }

    @Override public boolean onContextItemSelected(MenuItem item) {
        if (selectedPosition < 0 || selectedPosition >= visibleItems.size()) return super.onContextItemSelected(item);
        AppItem selected = visibleItems.get(selectedPosition);
        if (item.getItemId() == 10) { showEditDialog(selected); return true; }
        if (item.getItemId() == 11) {
            new AlertDialog.Builder(this).setTitle("Delete item").setMessage("Delete " + selected.title + "?")
                .setNegativeButton("Cancel", null).setPositiveButton("Delete", (d, w) -> { allItems.remove(selected); filterItems(currentTab); Toast.makeText(this, "Item deleted", Toast.LENGTH_SHORT).show(); }).show();
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showPopup(View anchor, int position) {
        selectedPosition = position;
        AppItem selected = visibleItems.get(position);
        PopupMenu popup = new PopupMenu(this, anchor);
        popup.getMenu().add("View details"); popup.getMenu().add("Edit"); popup.getMenu().add("Share");
        popup.setOnMenuItemClickListener(menuItem -> {
            String action = menuItem.getTitle().toString();
            if (action.equals("Edit")) showEditDialog(selected);
            else if (action.equals("Share")) {
                Intent send = new Intent(Intent.ACTION_SEND); send.setType("text/plain"); send.putExtra(Intent.EXTRA_TEXT, selected.title + " - " + selected.description);
                startActivity(Intent.createChooser(send, "Share item"));
            } else new AlertDialog.Builder(this).setTitle(selected.title).setMessage(selected.description).setPositiveButton("OK", null).show();
            return true;
        });
        popup.show();
    }

    private void showAddDialog() {
        EditText input = new EditText(this); input.setHint("New item title");
        new AlertDialog.Builder(this).setTitle("Add module").setView(input).setNegativeButton("Cancel", null)
            .setPositiveButton("Add", (d, w) -> { String title = input.getText().toString().trim(); if (!title.isEmpty()) { allItems.add(new AppItem("⭐", title, "Custom item added by the user", "Other")); filterItems(currentTab); } }).show();
    }
    private void showEditDialog(AppItem item) {
        EditText input = new EditText(this); input.setText(item.title);
        new AlertDialog.Builder(this).setTitle("Edit item").setView(input).setNegativeButton("Cancel", null)
            .setPositiveButton("Save", (d, w) -> { String value = input.getText().toString().trim(); if (!value.isEmpty()) { item.title = value; adapter.notifyDataSetChanged(); } }).show();
    }
    private void logout() {
        Intent i = new Intent(this, LoginActivity.class); i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(i); finish();
    }

    private class ItemAdapter extends BaseAdapter {
        @Override public int getCount() { return visibleItems.size(); }
        @Override public Object getItem(int position) { return visibleItems.get(position); }
        @Override public long getItemId(int position) { return position; }
        @Override public View getView(int position, View convertView, android.view.ViewGroup parent) {
            LinearLayout row = convertView instanceof LinearLayout ? (LinearLayout) convertView : new LinearLayout(HomeActivity.this);
            row.setOrientation(LinearLayout.HORIZONTAL); row.setPadding(Ui.dp(HomeActivity.this, 14), Ui.dp(HomeActivity.this, 12), Ui.dp(HomeActivity.this, 10), Ui.dp(HomeActivity.this, 12));
            row.setGravity(android.view.Gravity.CENTER_VERTICAL); row.setBackground(Ui.round(android.graphics.Color.WHITE, Ui.dp(HomeActivity.this, 12), android.graphics.Color.rgb(232,231,242)));
            row.removeAllViews(); AppItem item = visibleItems.get(position);
            TextView icon = Ui.text(HomeActivity.this, item.icon, 27, false, Ui.DARK); row.addView(icon, new LinearLayout.LayoutParams(Ui.dp(HomeActivity.this, 48), -2));
            LinearLayout info = new LinearLayout(HomeActivity.this); info.setOrientation(LinearLayout.VERTICAL);
            TextView title = Ui.text(HomeActivity.this, item.title, 16, true, Ui.DARK);
            TextView desc = Ui.text(HomeActivity.this, item.description, 12, false, Ui.GREY);
            info.addView(title); info.addView(desc); row.addView(info, new LinearLayout.LayoutParams(0, -2, 1));
            TextView more = Ui.text(HomeActivity.this, "⋮", 24, true, Ui.PURPLE); more.setGravity(android.view.Gravity.CENTER); row.addView(more, new LinearLayout.LayoutParams(Ui.dp(HomeActivity.this, 34), Ui.dp(HomeActivity.this, 42)));
            more.setOnClickListener(v -> showPopup(more, position));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, Ui.dp(HomeActivity.this, 76)); params.bottomMargin = Ui.dp(HomeActivity.this, 9); row.setLayoutParams(params);
            return row;
        }
    }
    private static class AppItem {
        String icon, title, description, category;
        AppItem(String i, String t, String d, String c) { icon=i; title=t; description=d; category=c; }
    }
}

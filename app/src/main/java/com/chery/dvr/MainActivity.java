package com.chery.dvr;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.content.Intent;
import android.provider.Settings;
import android.os.Build;
import android.content.Context;
import android.net.*;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    int bg = Color.rgb(12, 18, 29);
    int card = Color.rgb(25, 35, 50);
    int blue = Color.rgb(0, 180, 255);
    int white = Color.WHITE;
    int gray = 0xFF91A4BB;

    LinearLayout pageRoot;
    TextView connectionStatus;
    TextView networkInfoView;

    String currentPage = "首页";
    String connectionText = "尚未连接设备";
    private final ExecutorService io =
        Executors.newSingleThreadExecutor();
    TextView recordingsView;

    int dp(float value) {
        return (int)(value * getResources().getDisplayMetrics().density + 0.5f);
    }

    TextView makeText(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER_VERTICAL);
        return t;
    }

    GradientDrawable rounded(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(14));
        return d;
    }

    void addText(String value, int size, int color, int top) {
        TextView t = makeText(value, size, color);
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(top);
        pageRoot.addView(t, p);
    }

    void addButton(String name, Runnable action) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextColor(white);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(card)
        );

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(54));
        p.setMargins(0, dp(7), 0, dp(7));
        pageRoot.addView(b, p);

        b.setOnClickListener(v -> action.run());
    }

    void addCard(String title, String detail) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(15), dp(16), dp(15));
        box.setBackground(rounded(card));

        TextView t = makeText(title, 17, white);
        t.setTypeface(null, Typeface.BOLD);
        box.addView(t);

        TextView d = makeText(detail, 13, gray);
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(8);
        box.addView(d, p);

        LinearLayout.LayoutParams bp =
            new LinearLayout.LayoutParams(-1, -2);
        bp.setMargins(0, dp(7), 0, dp(7));
        pageRoot.addView(box, bp);
    }

    void showPage(String page) {
        currentPage = page;
        pageRoot.removeAllViews();

        TextView title = makeText(page, 25, white);
        title.setTypeface(null, Typeface.BOLD);
        pageRoot.addView(title);

        switch (page) {
            case "首页":
                showHome();
                break;
            case "实时画面":
                showLive();
                break;
            case "历史录像":
                showRecordings();
                break;
            case "下载管理":
                showDownloads();
                break;
            case "软件设置":
                showSettings();
                break;
        }
    }

    void showHome() {
        addText("CHERY 行车记录仪 PRO", 17, blue, 8);
        addText("智能行车记录 · 视频管理", 14, gray, 5);

        addText("设备连接", 19, white, 28);

        LinearLayout statusBox = new LinearLayout(this);
        statusBox.setPadding(dp(14), dp(14), dp(14), dp(14));
        statusBox.setBackground(rounded(card));

        connectionStatus = makeText(connectionText, 15, 0xFFFFC857);
        statusBox.addView(connectionStatus);

        LinearLayout.LayoutParams sp =
            new LinearLayout.LayoutParams(-1, dp(52));
        sp.topMargin = dp(8);
        pageRoot.addView(statusBox, sp);

        addButton("连接行车记录仪", () -> openWifiSettings());
        addButton("检测记录仪通信", () -> connectDashcam());

        addNetworkPanel();
        addButton("检测当前 Wi-Fi 网络", () -> detectWifiNetwork());

        addButton("断开设备连接", () -> {
            connectionText = "应用连接已断开";
            connectionStatus.setText(connectionText);
            connectionStatus.setTextColor(gray);
            Toast.makeText(this,
                "已断开应用连接，手机 Wi-Fi 不会关闭",
                Toast.LENGTH_SHORT).show();
        });

        addText("功能中心", 19, white, 24);

        addCard("实时画面", "查看行车记录仪实时视频");
        addButton("进入实时画面", () -> showPage("实时画面"));

        addCard("历史录像", "浏览、播放和管理记录仪录像");
        addButton("进入历史录像", () -> showPage("历史录像"));

        addCard("下载管理", "查看录像下载任务");
        addButton("进入下载管理", () -> showPage("下载管理"));

        addCard("软件设置", "设备信息和软件设置");
        addButton("进入软件设置", () -> showPage("软件设置"));

        addText("提示：请先连接车机 Wi-Fi：Cloud_E68EE7",
            13, gray, 20);
    }


    void addNetworkPanel() {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(14), dp(14), dp(14), dp(14));
        box.setBackground(rounded(card));

        TextView heading = makeText("当前网络信息", 16, white);
        heading.setTypeface(null, Typeface.BOLD);
        box.addView(heading);

        networkInfoView = makeText(
            "点击下方按钮检测 Wi-Fi 连接状态",
            13, gray
        );
        networkInfoView.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = dp(8);
        box.addView(networkInfoView, p);

        LinearLayout.LayoutParams bp =
            new LinearLayout.LayoutParams(-1, -2);
        bp.setMargins(0, dp(10), 0, dp(8));
        pageRoot.addView(box, bp);
    }

    void detectWifiNetwork() {
        try {
            ConnectivityManager cm =
                (ConnectivityManager) getSystemService(
                    Context.CONNECTIVITY_SERVICE
                );

            Network[] networks = cm.getAllNetworks();

            for (Network network : networks) {
                NetworkCapabilities caps =
                    cm.getNetworkCapabilities(network);

                if (caps == null ||
                    !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                    continue;
                }

                LinkProperties lp = cm.getLinkProperties(network);
                if (lp == null) continue;

                String gateway = "未获取到网关";
                for (RouteInfo route : lp.getRoutes()) {
                    if (route.getDestination() != null &&
                        route.getDestination().getPrefixLength() == 0 &&
                        route.getGateway() != null) {
                        gateway = route.getGateway().getHostAddress();
                        break;
                    }
                }

                StringBuilder info = new StringBuilder();
                info.append("Wi-Fi：已连接\n");
                info.append("网关地址：").append(gateway).append("\n");
                info.append("本机地址：\n");

                for (LinkAddress address : lp.getLinkAddresses()) {
                    info.append(address.getAddress().getHostAddress())
                        .append("\n");
                }

                info.append("\n提示：网关地址只是网络入口，");
                info.append("不一定就是记录仪的视频服务器。");

                networkInfoView.setText(info.toString());
                networkInfoView.setTextColor(white);

                Toast.makeText(this, "Wi-Fi 网络检测完成",
                    Toast.LENGTH_SHORT).show();
                return;
            }

            networkInfoView.setText("当前没有检测到已连接的 Wi-Fi 网络。");
            Toast.makeText(this, "请先连接 Cloud_E68EE7",
                Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            networkInfoView.setText("检测失败：" + e.getMessage());
        }
    }

    void openWifiSettings() {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                startActivity(
                    new Intent(Settings.Panel.ACTION_WIFI)
                );
            } else {
                startActivity(
                    new Intent(Settings.ACTION_WIFI_SETTINGS)
                );
            }

            Toast.makeText(this,
                "请连接车机 Wi-Fi：Cloud_E68EE7",
                Toast.LENGTH_LONG).show();

        } catch (Exception e) {
            startActivity(
                new Intent(Settings.ACTION_WIFI_SETTINGS)
            );
        }
    }

    void showLive() {
        addText("行车记录仪实时视频", 14, gray, 10);

        TextView preview = makeText(
            "实时画面\n\n等待记录仪连接",
            19, white
        );
        preview.setGravity(Gravity.CENTER);
        preview.setBackground(rounded(Color.rgb(3, 8, 15)));

        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, dp(230));
        p.topMargin = dp(18);
        pageRoot.addView(preview, p);

        addButton("刷新实时画面", () -> {
            Toast.makeText(this,
                "等待接入记录仪视频协议",
                Toast.LENGTH_SHORT).show();
        });

        addButton("全屏播放", () -> {
            Toast.makeText(this,
                "视频接入后开放全屏播放",
                Toast.LENGTH_SHORT).show();
        });
    }

    void showRecordings() {
        addText("记录仪存储录像", 14, gray, 10);

        addCard("录像列表",
            "分别读取设备内的普通录像和事件录像");

        recordingsView = makeText(
            "尚未读取录像。请先连接 Cloud_E68EE7，再刷新列表。",
            13, gray
        );
        recordingsView.setGravity(Gravity.TOP);
        recordingsView.setPadding(
            dp(14), dp(14), dp(14), dp(14)
        );
        recordingsView.setBackground(rounded(card));

        LinearLayout.LayoutParams rp =
            new LinearLayout.LayoutParams(-1, -2);
        rp.setMargins(0, dp(8), 0, dp(8));
        pageRoot.addView(recordingsView, rp);

        addButton("刷新录像列表", () -> loadRecordings());

        addButton("播放选中录像", () -> {
            Toast.makeText(this,
                "播放功能将在确认视频读取方式后接入",
                Toast.LENGTH_SHORT).show();
        });

        addButton("删除记录仪录像", () -> {
            new AlertDialog.Builder(this)
                .setTitle("删除记录仪录像")
                .setMessage(
                    "目前尚未接入删除协议，暂不能执行删除。"
                )
                .setNegativeButton("取消", null)
                .setPositiveButton("知道了", null)
                .show();
        });

        addText("注意：当前版本只读取录像列表，不会删除设备文件。",
            13, gray, 15);
    }

    void connectDashcam() {
        connectionText = "正在请求记录仪...";
        if (connectionStatus != null) {
            connectionStatus.setText(connectionText);
            connectionStatus.setTextColor(blue);
        }

        io.execute(() -> {
            try {
                JSONObject response = DashcamApi.connect(this);
                int status = response.optInt("_httpStatus", -1);
                String message =
                    "已收到设备 JSON 响应（HTTP " + status + "）";

                runOnUiThread(() -> {
                    connectionText = message;
                    if (connectionStatus != null) {
                        connectionStatus.setText(message);
                        connectionStatus.setTextColor(0xFF55D68B);
                    }
                    Toast.makeText(this, message,
                        Toast.LENGTH_LONG).show();
                });

            } catch (Exception e) {
                String error = e.getMessage();
                if (error == null) error = e.toString();
                final String message =
                    result + "\n读取失败：" + error;

                runOnUiThread(() -> {
                    connectionText = message;
                    if (connectionStatus != null) {
                        connectionStatus.setText(message);
                        connectionStatus.setTextColor(0xFFFF7777);
                    }
                    Toast.makeText(this, message,
                        Toast.LENGTH_LONG).show();
                });
            }
        });
    }

    void loadRecordings() {
        if (recordingsView == null) return;

        TextView target = recordingsView;
        target.setText("正在读取普通录像和事件录像，请稍候...");
        target.setTextColor(blue);

        io.execute(() -> {
            StringBuilder result = new StringBuilder();

            try {
                JSONObject normal =
                    DashcamApi.getRecordings(this, "0");
                appendFileList(result, normal, "普通录像");

                JSONObject events =
                    DashcamApi.getRecordings(this, "1");
                appendFileList(result, events, "事件录像");

                String output = result.toString();

                runOnUiThread(() -> {
                    target.setText(output);
                    target.setTextColor(0xFFFFFFFF);
                });

            } catch (Exception e) {
                String error = e.getMessage();
                if (error == null) error = e.toString();
                final String message =
                    result + "\n读取失败：" + error;

                runOnUiThread(() -> {
                    target.setText(message);
                    target.setTextColor(0xFFFF7777);
                });
            }
        });
    }

    void appendFileList(
            StringBuilder output,
            JSONObject response,
            String title) {

        output.append("\n【").append(title).append("】\n");
        output.append("HTTP：")
            .append(response.optInt("_httpStatus", -1))
            .append("\n");

        JSONObject data = response.optJSONObject("data");
        JSONArray files = data == null
            ? null : data.optJSONArray("filelist");

        if (files == null) {
            output.append("未找到 filelist，设备响应：")
                .append(response.toString())
                .append("\n");
            return;
        }

        output.append("文件数量：")
            .append(files.length()).append("\n");

        for (int i = 0; i < files.length(); i++) {
            JSONObject file = files.optJSONObject(i);
            if (file == null) continue;

            output.append(i + 1).append(". ")
                .append(file.optString("filename", "未知文件"))
                .append("\n时间：")
                .append(file.optString("createTime", "未知"))
                .append("\n大小：")
                .append(file.optString("filesize", "未知"))
                .append(" 字节\n\n");
        }
    }

    void showDownloads() {
        addText("录像下载任务", 14, gray, 10);

        addCard("下载列表",
            "下载中的录像和已完成的任务将在这里显示");

        addButton("刷新下载任务", () -> {
            Toast.makeText(this,
                "下载管理页面已刷新",
                Toast.LENGTH_SHORT).show();
        });

        addText("支持规划：单个下载、批量下载、进度显示、暂停和继续。",
            13, gray, 15);

        addText("本页面不会提供删除手机文件的功能。",
            13, gray, 10);
    }

    void showSettings() {
        addText("软件与设备设置", 14, gray, 10);

        addCard("设备名称", "奇瑞行车记录仪");
        addCard("Wi-Fi 名称", "Cloud_E68EE7");
        addCard("通信状态", "尚未建立记录仪通信");
        addCard("软件版本", "CheryDVR PRO 1.0");

        addButton("打开手机 Wi-Fi 设置",
            () -> openWifiSettings());

        addButton("关于软件", () -> {
            new AlertDialog.Builder(this)
                .setTitle("奇瑞行车记录仪 PRO")
                .setMessage(
                    "版本：1.0\n\n" +
                    "独立行车记录仪管理应用。\n" +
                    "真实设备功能正在开发中。"
                )
                .setPositiveButton("确定", null)
                .show();
        });
    }

    void addNavigation(LinearLayout parent) {
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.rgb(18, 27, 41));

        String[] names = {
            "首页", "实时画面", "历史录像",
            "下载管理", "软件设置"
        };

        for (String name : names) {
            TextView item = makeText(name, 11,
                name.equals(currentPage) ? blue : gray);
            item.setGravity(Gravity.CENTER);
            item.setPadding(dp(2), dp(12), dp(2), dp(12));

            nav.addView(item,
                new LinearLayout.LayoutParams(0, dp(58), 1));

            item.setOnClickListener(v -> showPage(name));
        }

        parent.addView(nav);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(bg);
        getWindow().setNavigationBarColor(
            Color.rgb(18, 27, 41)
        );

        LinearLayout shell = new LinearLayout(this);
        shell.setOrientation(LinearLayout.VERTICAL);
        shell.setBackgroundColor(bg);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        pageRoot = new LinearLayout(this);
        pageRoot.setOrientation(LinearLayout.VERTICAL);
        pageRoot.setPadding(dp(22), dp(16), dp(22), dp(24));
        pageRoot.setBackgroundColor(bg);

        scroll.addView(pageRoot);

        shell.addView(scroll,
            new LinearLayout.LayoutParams(
                -1, 0, 1
            )
        );

        addNavigation(shell);
        setContentView(shell);

        shell.setOnApplyWindowInsetsListener((view, insets) -> {
            int top = 0;
            int bottom = 0;

            if (Build.VERSION.SDK_INT >= 30) {
                top = insets.getInsets(
                    WindowInsets.Type.statusBars()
                ).top;
                bottom = insets.getInsets(
                    WindowInsets.Type.navigationBars()
                ).bottom;
            } else {
                top = insets.getSystemWindowInsetTop();
                bottom = insets.getSystemWindowInsetBottom();
            }

            pageRoot.setPadding(
                dp(22), top + dp(16),
                dp(22), dp(24)
            );

            return insets;
        });

        shell.requestApplyInsets();
        showPage("首页");
    }
}

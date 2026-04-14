package com.u3coding.shaver.service;

import android.content.Context;

import com.u3coding.shaver.command.AutoLightCommand;
import com.u3coding.shaver.command.BlueTeethCommand;
import com.u3coding.shaver.command.LightLevelCommand;
import com.u3coding.shaver.command.ShakeCommand;
import com.u3coding.shaver.command.SoundCommand;
import com.u3coding.shaver.command.SoundLevelCommand;
import com.u3coding.shaver.db.command.CommandRepository;
import com.u3coding.shaver.db.command.PointCommand;
import com.u3coding.shaver.db.wifi.WifiRepository;
import com.u3coding.shaver.R;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class ConfigChangeRunner {
    public static final int CONNECT = 0;
    public static final int DISCONNECT = 1;

    public static class ApplyResult {
        public final int status;
        public final String wifiAlias;
        public final String wifiName;
        public final boolean applied;
        public final String changeSummary;

        public ApplyResult(int status, String wifiAlias, String wifiName, boolean applied, String changeSummary) {
            this.status = status;
            this.wifiAlias = wifiAlias == null ? "" : wifiAlias;
            this.wifiName = wifiName == null ? "" : wifiName;
            this.applied = applied;
            this.changeSummary = changeSummary == null ? "" : changeSummary;
        }
    }

    private ConfigChangeRunner() {
    }

    public static ApplyResult apply(Context context, int status, String wifiName) {
        Context appContext = context.getApplicationContext();
        String rawWifiName = getWifiName(appContext, status, wifiName);
        WifiRepository wifiRepository = WifiRepository.getInstance((android.app.Application) appContext);
        CommandRepository commandRepository = CommandRepository.getInstance((android.app.Application) appContext);

        String matchedWifiName = rawWifiName;
        String wifiAlias = "";
        PointCommand command = null;
        for (String candidate : buildWifiCandidates(rawWifiName)) {
            String candidateAlias = safe(wifiRepository.findname(candidate));
            if (candidateAlias.isEmpty()) {
                continue;
            }
            PointCommand found = commandRepository.find(candidate, status, candidateAlias);
            if (found != null) {
                matchedWifiName = candidate;
                wifiAlias = candidateAlias;
                command = found;
                break;
            }
        }

        if (command == null) {
            return new ApplyResult(status, wifiAlias, cleanupWifiName(rawWifiName), false, "");
        }
        applyCommandSet(command, appContext);
        appContext.getSharedPreferences("wifi", 0)
                .edit()
                .putString("RECENT_WIFI", matchedWifiName)
                .apply();
        return new ApplyResult(
                status,
                wifiAlias,
                cleanupWifiName(matchedWifiName),
                true,
                buildChangeSummary(appContext, command)
        );
    }

    private static String getWifiName(Context context, int status, String wifiName) {
        if (status == CONNECT) {
            return safe(wifiName);
        }
        return safe(context.getSharedPreferences("wifi", 0).getString("RECENT_WIFI", ""));
    }

    private static Set<String> buildWifiCandidates(String rawWifiName) {
        LinkedHashSet<String> candidates = new LinkedHashSet<>();
        String raw = safe(rawWifiName);
        String clean = cleanupWifiName(raw);
        if (!raw.isEmpty()) {
            candidates.add(raw);
        }
        if (!clean.isEmpty()) {
            candidates.add(clean);
            candidates.add("\"" + clean + "\"");
        }
        return candidates;
    }

    private static String cleanupWifiName(String wifiName) {
        return safe(wifiName).replace("\"", "").trim();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    private static void applyCommandSet(PointCommand command, Context context) {
        new AutoLightCommand(command, context).handle();
        new ShakeCommand(command, context).handle();
        new SoundCommand(command, context).handle();
        new BlueTeethCommand(command, context).handle();
        new SoundLevelCommand(command, context).handle();
        new LightLevelCommand(command, context).handle();
    }

    private static String buildChangeSummary(Context context, PointCommand command) {
        List<String> items = new ArrayList<>();
        if (command.getAutolight() != 0) {
            items.add(context.getString(R.string.change_item_auto_brightness));
        }
        if (command.getLightlevelsp() == 1) {
            items.add(context.getString(R.string.change_item_brightness));
        }
        if (command.getSound() != 0) {
            items.add(context.getString(R.string.change_item_sound_mode));
        }
        if (command.getSoundlevelsp() == 1) {
            items.add(context.getString(R.string.change_item_volume));
        }
        if (command.getBt() != 0) {
            items.add(context.getString(R.string.change_item_bluetooth));
        }
        if (command.getShake() != 0) {
            items.add(context.getString(R.string.change_item_vibration));
        }
        if (items.isEmpty()) {
            return context.getString(R.string.change_item_none);
        }
        int limit = 3;
        List<String> visible = items.size() > limit ? items.subList(0, limit) : items;
        String text = joinWithSlash(visible);
        if (items.size() > limit) {
            text = text + context.getString(R.string.change_item_more, items.size() - limit);
        }
        return text;
    }

    private static String joinWithSlash(List<String> values) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                builder.append("/");
            }
            builder.append(values.get(i));
        }
        return builder.toString();
    }
}

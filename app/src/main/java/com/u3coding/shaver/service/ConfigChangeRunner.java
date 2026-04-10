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

import java.util.LinkedHashSet;
import java.util.Set;

public final class ConfigChangeRunner {
    public static final int CONNECT = 0;
    public static final int DISCONNECT = 1;

    public static class ApplyResult {
        public final int status;
        public final String wifiAlias;
        public final String wifiName;
        public final boolean applied;

        public ApplyResult(int status, String wifiAlias, String wifiName, boolean applied) {
            this.status = status;
            this.wifiAlias = wifiAlias == null ? "" : wifiAlias;
            this.wifiName = wifiName == null ? "" : wifiName;
            this.applied = applied;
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
            return new ApplyResult(status, wifiAlias, cleanupWifiName(rawWifiName), false);
        }
        applyCommandSet(command, appContext);
        appContext.getSharedPreferences("wifi", 0)
                .edit()
                .putString("RECENT_WIFI", matchedWifiName)
                .apply();
        return new ApplyResult(status, wifiAlias, cleanupWifiName(matchedWifiName), true);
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
}

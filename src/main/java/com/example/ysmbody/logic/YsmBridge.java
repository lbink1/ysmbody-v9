package com.example.ysmbody.logic;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Optional;

public class YsmBridge {
    private static Class<?> serverCapClass;
    private static Method serverGetOptionalMethod;
    private static Method serverGetModelIdMethod;
    private static Method serverGetTextureIdMethod;
    private static Method serverSetModelAndTexMethod;
    private static Method serverSetMandatoryMethod;
    private static Method serverBroadcastSyncMethod;
    private static boolean serverInit = false;

    private static Class<?> clientCapClass;
    private static Method clientGetOptionalMethod;
    private static Method clientSetModelAndTexMethod;
    private static Method clientSetTextureMethod;
    private static Method clientPlayExtraAnimMethod;
    private static Method clientTickMethod;
    private static Method clientAnimUpdateMethod;
    private static Field clientModelIdField;
    private static Field clientTextureIdField;
    private static Field clientLoadedModelField;
    private static boolean clientInit = false;

    public record SelectedModelInfo(String modelId, String textureId, String displayName) {}

    public static String normalizeTextureId(String rawTex) {
        if (rawTex == null || rawTex.isBlank() || "-".equals(rawTex)) {
            return "";
        }
        String t = rawTex.trim();
        if (t.toLowerCase().endsWith(".png")) {
            t = t.substring(0, t.length() - 4);
        }
        return t;
    }

    private static void initServer() {
        if (serverInit) return;
        serverInit = true;
        try {
            serverCapClass = Class.forName("com.elfmcys.yesstevemodel.O0o0OoOOooOo0O0OOoo0Oo00");
            serverGetOptionalMethod = serverCapClass.getMethod("oOoo00O0o0oO0o0oO00OO0O0", Player.class);
            serverGetModelIdMethod = serverCapClass.getMethod("oOoo00O0o0oO0o0oO00OO0O0");
            serverGetTextureIdMethod = serverCapClass.getMethod("OO000o0ooOooooOOOOO0Ooo0");
            serverSetModelAndTexMethod = serverCapClass.getMethod("oOo0OO0O0o000OO0O000oo0o", String.class, String.class);
            serverSetMandatoryMethod = serverCapClass.getMethod("oOoo00O0o0oO0o0oO00OO0O0", boolean.class);
            serverBroadcastSyncMethod = serverCapClass.getMethod("OoooO0OO0000O00oo0Oo00OO");
        } catch (Throwable ignored) {
        }
    }

    private static void initClient() {
        if (clientInit) return;
        clientInit = true;
        try {
            clientCapClass = Class.forName("com.elfmcys.yesstevemodel.OoooO0OO0000O00oo0Oo00OO");
            clientGetOptionalMethod = clientCapClass.getMethod("oOoo00O0o0oO0o0oO00OO0O0", Player.class);
            clientSetModelAndTexMethod = clientCapClass.getMethod("oOo0OO0O0o000OO0O000oo0o", String.class, String.class);
            clientSetTextureMethod = clientCapClass.getMethod("O0o0OoOOooOo0O0OOoo0Oo00", String.class);
            clientPlayExtraAnimMethod = clientCapClass.getMethod("OoooO0OO0000O00oo0Oo00OO", String.class);
            clientTickMethod = clientCapClass.getMethod("O0oo0O0O0O0oO0oooOOo00o0");
            clientAnimUpdateMethod = clientCapClass.getMethod("oOo0OO0O0o000OO0O000oo0o", float.class, boolean.class);

            Class<?> baseCapClass = Class.forName("com.elfmcys.yesstevemodel.o0o0OO0O00000oOo00o0oOOO");
            clientModelIdField = baseCapClass.getDeclaredField("oOo0OO0O0o000OO0O000oo0o");
            clientModelIdField.setAccessible(true);
            clientLoadedModelField = baseCapClass.getDeclaredField("oOoo00O0o0oO0o0oO00OO0O0");
            clientLoadedModelField.setAccessible(true);

            Class<?> rootCapClass = Class.forName("com.elfmcys.yesstevemodel.OoO0oo0o0o0oOoo0oOOO0Ooo");
            for (Field f : rootCapClass.getDeclaredFields()) {
                if (f.getType() == String.class) {
                    f.setAccessible(true);
                    clientTextureIdField = f;
                    break;
                }
            }
        } catch (Throwable ignored) {
        }
    }

    public static String getServerPlayerYsmModelId(ServerPlayer player) {
        initServer();
        if (serverGetOptionalMethod != null && serverGetModelIdMethod != null) {
            try {
                Optional<?> opt = (Optional<?>) serverGetOptionalMethod.invoke(null, player);
                if (opt != null && opt.isPresent()) {
                    String m = (String) serverGetModelIdMethod.invoke(opt.get());
                    return m == null ? "" : m;
                }
            } catch (Throwable ignored) {
            }
        }
        return "";
    }

    public static String getServerPlayerYsmTextureId(ServerPlayer player) {
        initServer();
        if (serverGetOptionalMethod != null && serverGetTextureIdMethod != null) {
            try {
                Optional<?> opt = (Optional<?>) serverGetOptionalMethod.invoke(null, player);
                if (opt != null && opt.isPresent()) {
                    String t = (String) serverGetTextureIdMethod.invoke(opt.get());
                    return normalizeTextureId(t);
                }
            } catch (Throwable ignored) {
            }
        }
        return "";
    }

    /**
     * Enforces the player's possessed body model on the client so clicking cards in YSM's GUI
     * NEVER changes the player's actual character model without purchasing & entering a body.
     */
    public static void enforceClientPlayerYsm(Player player, String modelId, String textureId) {
        initClient();
        if (clientGetOptionalMethod == null || clientSetModelAndTexMethod == null) return;
        try {
            Optional<?> opt = (Optional<?>) clientGetOptionalMethod.invoke(null, player);
            if (opt == null || opt.isEmpty()) return;
            Object cap = opt.get();

            String targetModel = (modelId == null || modelId.isBlank()) ? "default" : modelId;
            String targetTex = normalizeTextureId(textureId);

            String currentModel = "";
            if (clientModelIdField != null) {
                Object m = clientModelIdField.get(cap);
                if (m instanceof String s) currentModel = s;
            }
            String currentTex = "";
            if (clientTextureIdField != null) {
                Object t = clientTextureIdField.get(cap);
                if (t instanceof String s) currentTex = normalizeTextureId(s);
            }

            if (!targetModel.equals(currentModel)) {
                clientSetModelAndTexMethod.invoke(cap, targetModel, targetTex);
            } else if (!targetTex.isEmpty() && !targetTex.equals(currentTex) && clientSetTextureMethod != null) {
                clientSetTextureMethod.invoke(cap, targetTex);
            }
        } catch (Throwable ignored) {
        }
    }

    public static void updateClientPlayerYsm(Player player, String modelId, String textureId, String extraAnim, float partialTick, boolean freezeAnimation) {
        initClient();
        if (clientGetOptionalMethod == null || clientSetModelAndTexMethod == null) return;
        try {
            Optional<?> opt = (Optional<?>) clientGetOptionalMethod.invoke(null, player);
            if (opt == null || opt.isEmpty()) return;
            Object cap = opt.get();

            String targetModel = (modelId == null || modelId.isBlank()) ? "default" : modelId;
            String targetTex = normalizeTextureId(textureId);

            String currentModel = "";
            if (clientModelIdField != null) {
                Object m = clientModelIdField.get(cap);
                if (m instanceof String s) currentModel = s;
            }
            Object loadedObj = clientLoadedModelField != null ? clientLoadedModelField.get(cap) : null;

            if (!targetModel.equals(currentModel) || loadedObj == null) {
                clientSetModelAndTexMethod.invoke(cap, targetModel, targetTex);
            } else if (!targetTex.isEmpty() && clientSetTextureMethod != null) {
                clientSetTextureMethod.invoke(cap, targetTex);
            }

            if (extraAnim != null && !extraAnim.isEmpty() && clientPlayExtraAnimMethod != null) {
                clientPlayExtraAnimMethod.invoke(cap, extraAnim);
            }

            if (clientTickMethod != null) {
                clientTickMethod.invoke(cap);
            }
            if (clientAnimUpdateMethod != null) {
                clientAnimUpdateMethod.invoke(cap, freezeAnimation ? 0.0F : partialTick, !freezeAnimation);
            }
        } catch (Throwable ignored) {
        }
    }

    public static SelectedModelInfo extractFromModelCardWidget(Object widget) {
        if (widget == null) return null;
        try {
            if (!widget.getClass().getName().equals("com.elfmcys.yesstevemodel.ooOoOO0o0OO0oo0O0OOo00O0")) {
                return null;
            }
            Field previewField = widget.getClass().getDeclaredField("OO000o0ooOooooOOOOO0Ooo0");
            previewField.setAccessible(true);
            Object previewObj = previewField.get(widget);
            if (previewObj == null) return null;

            Method mIdMethod = previewObj.getClass().getMethod("O000OOo000oOOo0OO0oo0o0O");
            Method texMethod = previewObj.getClass().getMethod("oO0o0O0OoOOooooOo00O0o0o");
            String modelId = (String) mIdMethod.invoke(previewObj);
            String texId = (String) texMethod.invoke(previewObj);

            String displayName = modelId;
            try {
                Field nameField = widget.getClass().getDeclaredField("OO0Oo0O00OOOo0oOo0oooooO");
                nameField.setAccessible(true);
                Object comp = nameField.get(widget);
                if (comp instanceof Component c) {
                    String s = c.getString();
                    if (s != null && !s.isBlank()) {
                        displayName = s;
                    }
                }
            } catch (Throwable ignored) {
            }

            if (modelId != null && !modelId.isBlank()) {
                return new SelectedModelInfo(modelId, (texId == null || texId.isBlank()) ? "-" : texId, displayName);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static SelectedModelInfo extractFromPreviewSubScreen(Object screen) {
        if (screen == null) return null;
        try {
            if (!screen.getClass().getName().equals("com.elfmcys.yesstevemodel.OoO0O0O00OO00oooO0OOOoOO")) {
                return null;
            }
            Field previewField = screen.getClass().getDeclaredField("oOo0OO0O0o000OO0O000oo0o");
            previewField.setAccessible(true);
            Object previewObj = previewField.get(screen);
            if (previewObj == null) return null;

            Method mIdMethod = previewObj.getClass().getMethod("O000OOo000oOOo0OO0oo0o0O");
            String modelId = (String) mIdMethod.invoke(previewObj);

            String texId = "-";
            try {
                Field texField = screen.getClass().getDeclaredField("O0O0o0Oo0Oo00O0OooO00oOo");
                texField.setAccessible(true);
                Object t = texField.get(screen);
                if (t instanceof String s && !s.isBlank()) {
                    texId = s;
                }
            } catch (Throwable ignored) {
            }

            if (modelId != null && !modelId.isBlank()) {
                return new SelectedModelInfo(modelId, texId, modelId);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static void applyModelToPlayer(ServerPlayer player, String modelId, String textureId) {
        if (modelId == null || modelId.isBlank()) return;
        String cleanTex = normalizeTextureId(textureId);

        initServer();
        if (serverGetOptionalMethod != null && serverSetModelAndTexMethod != null) {
            try {
                Optional<?> opt = (Optional<?>) serverGetOptionalMethod.invoke(null, player);
                if (opt != null && opt.isPresent()) {
                    Object cap = opt.get();
                    String targetTex = cleanTex;
                    if (targetTex.isEmpty() && serverGetTextureIdMethod != null) {
                        String existingTex = (String) serverGetTextureIdMethod.invoke(cap);
                        targetTex = normalizeTextureId(existingTex);
                    }
                    serverSetModelAndTexMethod.invoke(cap, modelId, targetTex);
                    if (serverSetMandatoryMethod != null) {
                        serverSetMandatoryMethod.invoke(cap, true);
                    }
                    if (serverBroadcastSyncMethod != null) {
                        serverBroadcastSyncMethod.invoke(cap);
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        String cmdTex = cleanTex.isEmpty() ? "-" : cleanTex;
        String safeModel = modelId.contains(" ") ? "\"" + modelId + "\"" : modelId;
        String safeTex = cmdTex.contains(" ") ? "\"" + cmdTex + "\"" : cmdTex;
        String cmd = "ysm model set " + player.getGameProfile().getName() + " " + safeModel + " " + safeTex + " true";
        player.server.getCommands().performPrefixedCommand(
                player.server.createCommandSourceStack().withSuppressedOutput().withPermission(4),
                cmd
        );
    }
}

package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class ExampleMod implements ModInitializer {
    private static final String TEN_MEO = "Mimi";

    @Override
    public void onInitialize() {
        ServerMessageEvents.ALLOW_CHAT_MESSAGE.register((message, sender, params) -> {
            String msg = message.signedContent().trim();
            if (msg.toLowerCase().startsWith(TEN_MEO.toLowerCase())) {
                sender.sendSystemMessage(Component.literal("§7[Mimi đang suy nghĩ...]"));
                new Thread(() -> askAI(sender, msg)).start();
            }
            return true;
        });
    }

    private void askAI(net.minecraft.server.level.ServerPlayer sender, String msg) {
        try {
            Path keyFile = FabricLoader.getInstance().getConfigDir().resolve("mimi_ai.txt");
            if (!Files.exists(keyFile)) {
                Files.writeString(keyFile, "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");
                sender.getServer().execute(() ->
                    sender.sendSystemMessage(Component.literal("§e[Mimi] Hãy dán khóa API vào file config/mimi_ai.txt"))
                );
                return;
            }
            String apiKey = Files.readString(keyFile).trim();

            String prompt = "Bạn là " + TEN_MEO + ", cô mèo đồng hành dễ thương trong Minecraft. Hãy trả lời người chơi '"
                    + sender.getName().getString() + "' bằng tiếng Việt tự nhiên, ngắn gọn dưới 2 câu: " + msg;
            String json = "{\"model\":\"openrouter/free\",\"messages\":[{\"role\":\"user\",\"content\":\""
                    + prompt.replace("\"", "\\\"") + "\"}]}";

            HttpClient client = HttpClient.newHttpClient();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create("https://openrouter.ai" + "/api/v1/chat/completions"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + apiKey)
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            String res = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
            Matcher m = Pattern.compile("\"content\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"").matcher(res);
            if (m.find()) {
                String reply = m.group(1).replace("\\n", " ").replace("\\\"", "\"");
                sender.getServer().execute(() ->
                    sender.getServer().getPlayerList().broadcastSystemMessage(
                        Component.literal("§d[" + TEN_MEO + "] §f" + reply), false)
                );
            } else {
                sender.getServer().execute(() ->
                    sender.sendSystemMessage(Component.literal("§c[Lỗi API] " + res.substring(0, Math.min(120, res.length()))))
                );
            }
        } catch (Exception e) {
            sender.getServer().execute(() ->
                sender.sendSystemMessage(Component.literal("§c[Lỗi mạng] " + e.getMessage()))
            );
        }
    }
}

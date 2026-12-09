package com.example;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.minecraft.network.chat.Component;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class ExampleMod implements ModInitializer {
    private static final String API_KEY = "AQ.Ab8RN6LzPWddJtP7BLAwANGGEI5NpcPshjWPW5BEALFQvVhjSA";
    private static final String TEN_MEO = "Mimi"; // Đổi đúng tên bé mèo trong map của bạn

	
    @Override
    public void onInitialize() {
        ServerMessageEvents.CHAT_MESSAGE.register((message, sender, params) -> {
            String msg = message.signedContent().trim();
            if (!msg.toLowerCase().startsWith(TEN_MEO.toLowerCase())) return;

            new Thread(() -> {
                try {
                    String prompt = "Bạn là " + TEN_MEO + ", cô mèo đồng hành dễ thương, lém lỉnh trong Minecraft. Hãy trả lời người chơi '"
                            + sender.getName().getString() + "' bằng tiếng Việt tự nhiên, ngắn gọn dưới 2 câu: " + msg;
                    String json = "{\"contents\":[{\"parts\":[{\"text\":\"" + prompt.replace("\"", "\\\"") + "\"}]}]}";

                    HttpClient client = HttpClient.newHttpClient();
                    HttpRequest request = HttpRequest.newBuilder()
                            .uri(URI.create("https:/generativelanguage.googleapis.com" + "/v1beta/models/gemini-2.5-flash" + ":generateContent?key=" + API_KEY))
						
                            .header("Content-Type", "application/json")
                            .POST(HttpRequest.BodyPublishers.ofString(json))
                            .build();

                    String res = client.send(request, HttpResponse.BodyHandlers.ofString()).body();
                    int idx = res.indexOf("\"text\": \"");
                    if (idx != -1) {
                        int end = res.indexOf("\"", idx + 9);
                        String reply = res.substring(idx + 9, end).replace("\\n", " ");
                        sender.getServer().execute(() ->
                            sender.getServer().getPlayerManager().broadcastSystemMessage(
                                Component.literal("§d[" + TEN_MEO + "] §f" + reply), false)
                        );
                    }
                } catch (Exception ignored) {}
            }).start();
        });
    }
}

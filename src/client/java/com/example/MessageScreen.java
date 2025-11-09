package com.example;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MessageScreen extends Screen {
    private EditBox textField;
    private Button sendButton;
    private Button exitButton;

    private String statusMessage = "";
    private int statusTicks = 0;

    public MessageScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        System.out.println("[TEST-MOD] init() called for MessageScreen");

        int centerX = this.width / 2;
        int centerY = this.height / 2;

        textField = new EditBox(this.font, centerX - 100, centerY - 40, 200, 20,
                Component.literal("Enter message"));
        textField.setMaxLength(256);
        addRenderableWidget(textField);

        int buttonWidth = 90;
        int buttonHeight = 20;
        int spacing = 10;
        int totalWidth = buttonWidth * 2 + spacing;
        int startX = centerX - totalWidth / 2;
        int y = centerY;

        sendButton = Button.builder(Component.literal("Send"), (btn) -> {
            String text = textField.getValue().trim();
            if (!text.isEmpty()) {
                TestModClient.sendMessageToServer(text);
                this.statusMessage = "Message was sent!";
                this.statusTicks = 40;
                textField.setValue("");
            } else {
                this.statusMessage = "Message is empty!";
                this.statusTicks = 40;
            }
        }).bounds(startX, y, buttonWidth, buttonHeight).build();
        addRenderableWidget(sendButton);

        exitButton = Button.builder(Component.literal("Exit"), (btn) -> {
            this.onClose();
        }).bounds(startX + buttonWidth + spacing, y, buttonWidth, buttonHeight).build();
        addRenderableWidget(exitButton);

        System.out.println("[TEST-MOD] init() finished");
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        graphics.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
        super.render(graphics, mouseX, mouseY, delta);

        graphics.drawCenteredString(this.font, this.title, this.width / 2, 40, 0xFFFFFF);

        textField.render(graphics, mouseX, mouseY, delta);
        sendButton.render(graphics, mouseX, mouseY, delta);
        exitButton.render(graphics, mouseX, mouseY, delta);

        if (statusTicks > 0 && !statusMessage.isEmpty()) {
            int alpha = (int) (255 * (statusTicks / 40.0));
            int color = (statusMessage.contains("empty") ? 0xFF5555 : 0x55FF55) | (alpha << 24);
            graphics.drawCenteredString(this.font, Component.literal(statusMessage),
                    this.width / 2, this.height / 2 + 40, color);
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (statusTicks > 0) {
            statusTicks--;
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void onClose() {
        assert this.minecraft != null;
        this.minecraft.setScreen(null);
        System.out.println("[TEST-MOD] Screen closed");
    }
}
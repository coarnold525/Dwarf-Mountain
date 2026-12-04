package UI;

import Main.GamePanel;
import entity.Player;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/** Owns the rendering and input state for Balin's shop screen. */
public class BalinStoreUI {
    private final GamePanel gp;
    private final List<ShopItem> items = new ArrayList<>();
    private BufferedImage background;
    private BufferedImage itemCard;
    private BufferedImage selectionLeft;
    private BufferedImage selectionRight;
    private Rectangle leftArrow;
    private Rectangle rightArrow;
    private int page;
    private int itemCount;
    private int selectedItem = -1;
    private Rectangle buyButton;
    private Boolean currentSide;
    private String purchaseMessage = "";

    private static class ShopItem {
        final String name;
        final int quantity;
        final int price;
        final BufferedImage icon;
        final String description;

        ShopItem(String name, int quantity, int price, BufferedImage icon, String description) {
            this.name = name;
            this.quantity = quantity;
            this.price = price;
            this.icon = icon;
            this.description = description;
        }
    }

    public BalinStoreUI(GamePanel gp) {
        this.gp = gp;
        loadImages();
        loadItems();
    }

    private void loadImages() {
        background = loadImage("/res/UI/Balin_Store.png");
        selectionLeft = loadImage("/res/UI/Balin_Store_SelectionL.png");
        selectionRight = loadImage("/res/UI/Balin_Store_SelectionR.png");
        itemCard = loadImage("/res/UI/balinStoreCards.png");
    }

    private BufferedImage loadImage(String path) {
        try (InputStream stream = getClass().getResourceAsStream(path)) {
            return stream == null ? null : ImageIO.read(stream);
        } catch (Exception e) {
            return null;
        }
    }

    private void loadItems() {
        try (InputStream stream = getClass().getResourceAsStream("/res/Shop_Inventories/Balin_Shop.json")) {
            if (stream == null) return;
            String json = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
            Pattern pattern = Pattern.compile("\\\"([^\\\"]+)\\\"\\s*:\\s*\\{\\s*\\\"quantity\\\"\\s*:\\s*(\\d+)\\s*,\\s*\\\"price\\\"\\s*:\\s*(\\d+)\\s*\\}");
            Matcher matcher = pattern.matcher(json);
            while (matcher.find()) {
                String name = matcher.group(1);
                BufferedImage icon = loadImage("/res/objects/" + name + ".png");
                items.add(new ShopItem(name, Integer.parseInt(matcher.group(2)),
                    Integer.parseInt(matcher.group(3)), icon, describeItem(name)));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void draw(Graphics2D g2) {
        updateArrowHitboxes();
        int mouseX = gp.mouseScreenX;
        int mouseY = gp.mouseScreenY;
        BufferedImage currentBackground = background;
        if (leftArrow.contains(mouseX, mouseY) && selectionLeft != null) {
            currentBackground = selectionLeft;
            currentSide = true;
        } else if (rightArrow.contains(mouseX, mouseY) && selectionRight != null) {
            currentBackground = selectionRight;
            currentSide = false;
        } else {
            currentSide = null;
        }

        if (currentBackground != null) {
            g2.drawImage(currentBackground, 25, 25, gp.screenWidth - 50, gp.screenHeight - 50, null);
        }
        drawItemCards(g2);
        drawSelectedItem(g2);
        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 40f));
        g2.drawString(String.valueOf(itemCount), gp.screenWidth - 165, 380);
        drawPurchaseControls(g2);
    }

    private void drawItemCards(Graphics2D g2) {
        int cardWidth = Math.min(280, gp.screenWidth - 250);
        int cardHeight = 100;
        int gap = 16;
        int x = 195;
        int startY = 60;
        for (int i = 0; i < items.size(); i++) {
            ShopItem item = items.get(i);
            int y = startY + i * (cardHeight + gap);
            if (itemCard != null) {
                g2.drawImage(itemCard, x, y, cardWidth, cardHeight, null);
            } else {
                g2.setColor(new Color(45, 35, 25, 220));
                g2.fillRoundRect(x, y, cardWidth, cardHeight, 16, 16);
                g2.setColor(new Color(220, 190, 130));
                g2.drawRoundRect(x, y, cardWidth, cardHeight, 16, 16);
            }
            g2.setColor(Color.WHITE);
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 18f));
            g2.drawString(item.name, x + 90, y + 30);
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14f));
            g2.drawString("In stock: " + item.quantity, x + 90, y + 56);
            g2.drawString("Price: " + item.price, x + 90, y + 80);

            if (item.icon != null) g2.drawImage(item.icon, x + 10, y + 12, 64, 64, null);
        }
    }

    private void drawSelectedItem(Graphics2D g2) {
        if (selectedItem < 0 || selectedItem >= items.size()) return;

        ShopItem item = items.get(selectedItem);
        int panelX = 510;
        int panelY = 70;
        int panelWidth = Math.max(150, gp.screenWidth - panelX - 55);

        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 22f));
        g2.drawString(item.name, panelX + 16, panelY + 32);
        if (item.icon != null) {
            int imageSize = Math.min(112, panelWidth - 32);
            g2.drawImage(item.icon, panelX + (panelWidth - imageSize) / 2,
                panelY + 45, imageSize, imageSize, null);
        }

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 15f));
        FontMetrics metrics = g2.getFontMetrics();
        int textX = panelX + 16;
        int textY = panelY + 170;
        for (String line : wrapText(item.description, metrics, panelWidth - 32)) {
            if (textY > panelY + 245) break;
            g2.drawString(line, textX, textY);
            textY += metrics.getHeight();
        }
    }

    private void drawPurchaseControls(Graphics2D g2) {
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14f));
        g2.setColor(Color.WHITE);
        if (selectedItem >= 0 && selectedItem < items.size()) {
            ShopItem item = items.get(selectedItem);
            g2.drawString("Total: " + (item.price * itemCount) + " coins", gp.screenWidth - 250, 425);
        }
        buyButton = new Rectangle(gp.screenWidth - 220, 445, 150, 42);
        g2.setColor(selectedItem >= 0 ? new Color(70, 125, 55) : new Color(80, 80, 80));
        g2.fillRoundRect(buyButton.x, buyButton.y, buyButton.width, buyButton.height, 10, 10);
        g2.setColor(Color.WHITE);
        g2.drawRoundRect(buyButton.x, buyButton.y, buyButton.width, buyButton.height, 10, 10);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 17f));
        FontMetrics metrics = g2.getFontMetrics();
        String label = "Buy";
        g2.drawString(label, buyButton.x + (buyButton.width - metrics.stringWidth(label)) / 2,
            buyButton.y + 27);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 13f));
        g2.drawString("Coins: " + gp.player.coins, gp.screenWidth - 250, 510);
        if (!purchaseMessage.isEmpty()) {
            g2.drawString(purchaseMessage, gp.screenWidth - 250, 530);
        }
    }

    private List<String> wrapText(String text, FontMetrics metrics, int maxWidth) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split("\\s+")) {
            String candidate = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && metrics.stringWidth(candidate) > maxWidth) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        if (line.length() > 0) lines.add(line.toString());
        return lines;
    }

    private String describeItem(String name) {
        switch (name.toLowerCase()) {
            case "bread": return "A fresh loaf to keep you fed on the trail.";
            case "coal": return "Fuel for furnaces and other crafting needs.";
            default: return "Available from Balin's store.";
        }
    }

    public void handleClick(int mouseX, int mouseY) {
        updateArrowHitboxes();
        int cardWidth = Math.min(280, gp.screenWidth - 250);
        int cardHeight = 100;
        int gap = 16;
        int x = 195;
        int startY = 60;
        for (int i = 0; i < items.size(); i++) {
            Rectangle cardBounds = new Rectangle(x, startY + i * (cardHeight + gap), cardWidth, cardHeight);
            if (cardBounds.contains(mouseX, mouseY)) {
                selectedItem = i;
                itemCount = 0;
                purchaseMessage = "";
                return;
            }
        }

        if (leftArrow.contains(mouseX, mouseY)) {
            if (itemCount > 0) itemCount--;
            purchaseMessage = "";
        } else if (rightArrow.contains(mouseX, mouseY)) {
            if (selectedItem >= 0 && itemCount < items.get(selectedItem).quantity) itemCount++;
            purchaseMessage = "";
        } else if (buyButton != null && buyButton.contains(mouseX, mouseY)) {
            buySelectedItem();
        }
    }

    private void buySelectedItem() {
        if (selectedItem < 0 || selectedItem >= items.size() || itemCount <= 0) {
            purchaseMessage = "Choose an item and quantity.";
            return;
        }

        ShopItem item = items.get(selectedItem);
        int totalCost = item.price * itemCount;
        if (itemCount > item.quantity) {
            purchaseMessage = "Not enough in stock.";
        } else if (gp.player.coins < totalCost) {
            purchaseMessage = "Not enough coins.";
        } else {
            gp.player.coins -= totalCost;
            if ("bread".equalsIgnoreCase(item.name)) Player.bread += itemCount;
            else if ("coal".equalsIgnoreCase(item.name)) Player.coal += itemCount;
            items.set(selectedItem, new ShopItem(item.name, item.quantity - itemCount,
                item.price, item.icon, item.description));
            itemCount = 0;
            purchaseMessage = "Purchase complete!";
        }
    }

    private void updateArrowHitboxes() {
        leftArrow = new Rectangle(gp.screenWidth - 270, 330, 50, 80);
        rightArrow = new Rectangle(gp.screenWidth - 100, 330, 50, 80);
    }

    public void updateCount() {
        // Count changes are handled by clicks on the store arrows.
    }
}

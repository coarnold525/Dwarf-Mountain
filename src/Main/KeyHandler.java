package Main;

import UI.GameState;
import UI.SaveScreen;
import entity.Player;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseWheelListener;

public class KeyHandler implements KeyListener, MouseListener, MouseMotionListener, MouseWheelListener {

    public boolean attackPressed = false;
    public int attackCooldown = 0;
    public boolean upPressed, downPressed, leftPressed, rightPressed, invPressed, craftPressed;
    // reference to the game panel so we can toggle the central gamePaused flag
    GamePanel gp;

    public boolean interactPressed;


    public KeyHandler(GamePanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyTyped(KeyEvent e) {}

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        char keyChar = e.getKeyChar();

        // Route all keys to save screen if it's open
        if (gp.showSaveScreen) {
            gp.saveScreen.handleKey(code, keyChar);
            return;
        }

        if (code == KeyEvent.VK_W) upPressed = true;
        if (code == KeyEvent.VK_S) downPressed = true;
        if (code == KeyEvent.VK_A) leftPressed = true;
        if (code == KeyEvent.VK_D) rightPressed = true;
        if (code == KeyEvent.VK_E){
            if(gp.currentTab == ActiveTab.CLOSED){
                gp.currentTab = ActiveTab.INVENTORY;
            }else if(gp.currentTab == ActiveTab.BALIN_INTERACTION){
                Player.hasTalkedToBalin = true;
                gp.currentTab = ActiveTab.CLOSED;
            }
            else{
                gp.currentTab = ActiveTab.CLOSED;
            }
        }
        if (code == KeyEvent.VK_F){
            craftPressed = true;
        }

        // F5 = save screen, F9 = load screen
        if (code == KeyEvent.VK_F5 && gp.gameState == GameState.PLAYING) {
            gp.saveScreen.open(SaveScreen.Mode.SAVE);
            gp.showSaveScreen = true;
            return;
        }
        if (code == KeyEvent.VK_F9) {
            gp.saveScreen.open(SaveScreen.Mode.LOAD);
            gp.showSaveScreen = true;
            return;
        }

        // ESC closes save screen if open, cancels placement mode, or toggles pause
        if (code == KeyEvent.VK_ESCAPE && gp != null) {
            if (gp.placementMode) {
                gp.cancelPlacement();
                return;
            }
            else if(gp.currentTab == ActiveTab.PASSOUT){
                return;
            }
            
            else if (gp.currentTab == ActiveTab.FURNACE) { //check if inside furnace ui, if true returns to gameplay tab (0)
                gp.currentTab = ActiveTab.CLOSED;
            }
            else if(gp.currentTab == ActiveTab.BALIN_INTERACTION){//check if inside balin ui, if yes set hasTalkedToBalin to true
                Player.hasTalkedToBalin = true;
                gp.currentTab = ActiveTab.CLOSED;
            }
            else if (gp.currentTab == ActiveTab.CLOSED) {
                gp.currentTab = ActiveTab.PAUSE;
            } else {
                gp.currentTab = ActiveTab.CLOSED;
            }
            gp.repaint();
        }

        //hotbar switching with number keys 1-9 or mousewheel
        if (code >= KeyEvent.VK_1 && code <= KeyEvent.VK_9) {
            gp.player.currentHotbarSlot = code - KeyEvent.VK_1; // 0-8
        }
        //mousewheel switching
        if (code == KeyEvent.VK_PAGE_UP) {
            gp.player.currentHotbarSlot = (gp.player.currentHotbarSlot + 8) % 9; // wrap around
        }
        if (code == KeyEvent.VK_PAGE_DOWN) {
            gp.player.currentHotbarSlot = (gp.player.currentHotbarSlot + 1) % 9; // wrap around
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();

        if (code == KeyEvent.VK_W) upPressed = false;
        if (code == KeyEvent.VK_S) downPressed = false;
        if (code == KeyEvent.VK_A) leftPressed = false;
        if (code == KeyEvent.VK_D) rightPressed = false;
        if (code == KeyEvent.VK_E) invPressed = false;
        if (code == KeyEvent.VK_F) craftPressed = false;
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (gp.showSaveScreen) {
            gp.saveScreen.handleClick(e.getX(), e.getY()); // route instead of block
            return;
        }
        if (gp.gameState == GameState.MAIN_MENU) {
            gp.mainMenu.handleClick(e.getX(), e.getY());
            return;
        }
        if (gp.placementMode && e.getButton() == MouseEvent.BUTTON1) {
            gp.handlePlacementClick(e.getX(), e.getY());
            return;
        }
        // The selected hotbar slot controls the placement preview. Only consume
        // the click when it actually places an item; other clicks keep their
        // normal gameplay behavior.
        if (e.getButton() == MouseEvent.BUTTON1 && gp.currentTab == ActiveTab.CLOSED) {
            String selectedPlaceable = gp.getSelectedHotbarPlaceableItem();
            if (selectedPlaceable != null) {
                if (e.getY() >= 500 && e.getY() < 560 && e.getX() >= 150 && e.getX() < 600) {
                    return;
                }
                if (gp.tryPlaceSelectedHotbarItem(e.getX(), e.getY())) return;
            }
        }

        // Handle placement mode clicks
        if (gp.currentTab == ActiveTab.INVENTORY) {
            gp.ui.handleClick(e.getX(), e.getY());       // Check if a tab was clicked
            if (gp.currentTab == ActiveTab.INVENTORY) {                    // Only handle inventory if we didn't switch tabs
                gp.ui.handleInventoryPress(e.getX(), e.getY());
            }
            return;
        }

        if (gp.currentTab == ActiveTab.INVENTORY) {
            gp.ui.handleInventoryPress(e.getX(), e.getY());
            return;
        }
        if (gp.currentTab == ActiveTab.BALINS_SHOP) {
            if (e.getButton() == MouseEvent.BUTTON1) {
                gp.ui.handleClick(e.getX(), e.getY());
                gp.ui.updateCount();
            }
            return;
        }
        if (gp.currentTab != ActiveTab.CLOSED) {
            gp.ui.handleClick(e.getX(), e.getY());
            return;
        }

        if (e.getButton() == MouseEvent.BUTTON1) {
            attackPressed = true;
        }
        if(e.getButton() == MouseEvent.BUTTON3){
            interactPressed = true;
        }
    }



    @Override
    public void mouseMoved(MouseEvent e) {
        gp.updateMousePosition(e.getX(), e.getY());
    }

    @Override
    public void mouseReleased(MouseEvent e) {

        if (gp.currentTab == ActiveTab.INVENTORY) {
            gp.ui.handleInventoryRelease(e.getX(), e.getY());
            return;
        }

        if (e.getButton() == MouseEvent.BUTTON1) {
            attackPressed = false;
        }

        if (e.getButton() == MouseEvent.BUTTON3) {
            interactPressed = false;
        }
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}

    @Override
    public void mouseDragged(MouseEvent e) {
        gp.updateMousePosition(e.getX(), e.getY());

        if (gp.currentTab == ActiveTab.INVENTORY) {
            gp.ui.handleInventoryDrag(e.getX(), e.getY());
        }
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        if (e.getWheelRotation() < 0) {
            // Mouse wheel moved up
            gp.player.currentHotbarSlot = (gp.player.currentHotbarSlot + 1) % 9; 
        } else {
            // Mouse wheel moved down
            gp.player.currentHotbarSlot = (gp.player.currentHotbarSlot + 8) % 9; 
        }
    }
}

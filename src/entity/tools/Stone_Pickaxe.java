package entity.tools;

import javax.imageio.ImageIO;
import java.awt.Rectangle;
import entity.Item;

public class Stone_Pickaxe extends Item{
    public Stone_Pickaxe(){
        try {
            image = ImageIO.read(getClass().getResourceAsStream("/res/tools/stone_pickaxe.png"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

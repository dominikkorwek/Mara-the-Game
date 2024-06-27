package StatusEffect;

import CoordinateToDraw.Entities.Moving.Monsters.Monster;
import enums.Resolutions;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class HealthBar extends DefaultEffect{
    private final int maxHealth;
    private int health;

    public HealthBar(Monster entity) {
        super(entity,10);
        maxHealth = entity.getMaxHealth();
        health = entity.getHealth();
        
    }
    @Override
    public boolean update(){
        health = ((Monster) possesingBy).getHealth();

        return false;
    }

    @Override
    public void draw(GraphicsContext g, int ScreenX, int ScreenY) {
        ScreenY -= Resolutions.TileSize.getValue()/3;
        int width = Resolutions.TileSize.getValue();
        int height = Resolutions.TileSize.getValue()/4;

        g.setFill(Color.BLACK);
        g.fillRect(ScreenX,ScreenY,width, height);

        width = Resolutions.TileSize.getValue() * health/maxHealth;

        g.setFill(Color.RED);
        g.fillRect(ScreenX,ScreenY,width, height);
    }
}

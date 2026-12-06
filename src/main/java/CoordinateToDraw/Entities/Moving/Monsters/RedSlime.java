package CoordinateToDraw.Entities.Moving.Monsters;

import CoordinateToDraw.Entities.Projectives.FireBall;
import CoordinateToDraw.Objects.assets.Pickable.CoinObject;
import CoordinateToDraw.Objects.assets.Pickable.HeartObject;
import enums.DirectionEnum;
import org.example.gra.GameScene;

public class RedSlime extends Slime {
    private static final int SPEED = 4;
    private static final int MAX_HP = 6;

    public RedSlime(GameScene scene, int TileX, int TileY) {
        super(scene, TileX, TileY, SPEED, MAX_HP);
        chaseRange = 7;
        giveUpRange = 11;
    }

    @Override
    public void getImages() {
        up = setupGIF("Monsters/RedSlime");
        down = setupGIF("Monsters/RedSlime");
        left = setupGIF("Monsters/RedSlime");
        right = setupGIF("Monsters/RedSlime");
        stay_down = setupPNG("Monsters/RedSlime_down");
        stay_up = setupPNG("Monsters/RedSlime_down");
        stay_left = setupPNG("Monsters/RedSlime_down");
        stay_right = setupPNG("Monsters/RedSlime_down");
        dyingImage1 = setupPNG("Monsters/RedSlime_down");
        dyingImage2 = setupPNG("Monsters/RedSlime_dying1");
        dyingImage3 = setupPNG("Monsters/RedSlime_dying2");
    }

    @Override
    protected void setDrop() {
        if (random.nextInt(100) < 60)
            dropItems.add(new CoinObject((double) worldX / res + 0.3, (double) worldY / res + 0.3, scene));
        if (random.nextInt(100) < 35)
            dropItems.add(new HeartObject((double) worldX / res + 0.4, (double) worldY / res + 0.2, scene));
    }

    @Override
    protected void onDeath() {
        for (DirectionEnum dir : DirectionEnum.values())
            scene.getCoordinates().add(new FireBall(this, scene, dir));
    }
}

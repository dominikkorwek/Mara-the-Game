package StatusEffect;

import CoordinateToDraw.Entities.Moving.Monsters.Player;

public class Invincible extends DefaultEffect{

    public Invincible(Player entity) {
        super(entity,60);
        imageStatus = setupGIF("Invincibe");
        entity.invincible = true;
    }

    @Override
    public boolean update() {
        boolean end = super.update();
        if (end)
            ((Player) possesingBy).invincible = false;
        return end;
    }
}

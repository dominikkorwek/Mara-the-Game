package CoordinateToDraw.Entities;

import CoordinateToDraw.Objects.assets.Pickable.PickableObject;

import java.util.ArrayList;

public interface InventoryHandling {
    ArrayList<? extends PickableObject> getInventory();
}

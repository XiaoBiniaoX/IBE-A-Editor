package com.github.franckyi.ibeeditor.compat.forge;

import com.github.franckyi.ibeeditor.compat.CuriosCompat;
import net.minecraftforge.fml.ModList;

import java.util.List;

public final class CuriosCompatImpl {
    private static final String CURIOS_MOD_ID = "curios";

    private CuriosCompatImpl() {
    }

    public static boolean isLoaded() {
        return ModList.get() != null && ModList.get().isLoaded(CURIOS_MOD_ID);
    }

    public static List<CuriosCompat.Slot> getPlayerSlots() {
        return isLoaded() ? CuriosApiBridge.getPlayerSlots() : List.of();
    }
}

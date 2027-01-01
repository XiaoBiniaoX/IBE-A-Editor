package com.github.franckyi.ibeeditor.compat.forge;

import com.github.franckyi.ibeeditor.compat.CuriosCompat;
import net.minecraft.network.chat.Component;
import top.theillusivec4.curios.api.CuriosSlotTypes;
import top.theillusivec4.curios.api.type.ISlotType;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

final class CuriosApiBridge {
    private static final List<String> FALLBACK_SLOT_IDS = List.of(
            "curio", "necklace", "ring", "head", "back", "belt", "body", "charm", "hands", "bracelet"
    );

    private CuriosApiBridge() {
    }

    static List<CuriosCompat.Slot> getPlayerSlots() {
        try {
            Map<String, ISlotType> slots = CuriosSlotTypes.getDefaultPlayerSlotTypes(true);
            if (slots == null || slots.isEmpty()) {
                slots = CuriosSlotTypes.getSlotTypes(true);
            }
            if (slots != null && !slots.isEmpty()) {
                List<CuriosCompat.Slot> resolved = slots.values().stream()
                        .sorted(Comparator.comparingInt(ISlotType::getOrder).thenComparing(ISlotType::getIdentifier))
                        .map(CuriosApiBridge::toSlot)
                        .toList();
                if (!resolved.isEmpty()) {
                    return resolved;
                }
            }
        } catch (RuntimeException ignored) {
        }
        return FALLBACK_SLOT_IDS.stream()
                .map(id -> new CuriosCompat.Slot(id, slotName(id), 0))
                .toList();
    }

    private static CuriosCompat.Slot toSlot(ISlotType type) {
        return new CuriosCompat.Slot(type.getIdentifier(), slotName(type.getIdentifier()), type.getOrder());
    }

    private static Component slotName(String id) {
        return CuriosCompat.slotName(id);
    }
}

package com.github.franckyi.ibeeditor.common.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public final class ModifierEditor {
    private final List<ModifierSnapshot> snapshots;
    private final Map<Integer, ModifierSnapshot> snapshotById;

    private ModifierEditor(List<ModifierSnapshot> snapshots) {
        this.snapshots = snapshots;
        this.snapshotById = new HashMap<>();
        for (ModifierSnapshot snapshot : snapshots) {
            snapshotById.put(snapshot.getId(), snapshot);
        }
    }

    public static ModifierEditor from(CompoundTag itemData) {
        return new ModifierEditor(ModifierAdapter.read(itemData));
    }

    public static ModifierEditor from(ItemStack itemStack, CompoundTag itemData) {
        return new ModifierEditor(ModifierAdapter.read(itemData, itemStack));
    }

    public List<ModifierSnapshot> getSnapshots() {
        return snapshots;
    }

    public Set<UUID> getUsedUuids() {
        Set<UUID> used = new HashSet<>();
        for (ModifierSnapshot snapshot : snapshots) {
            if (snapshot.getUuid() != null) {
                used.add(snapshot.getUuid());
            }
        }
        return used;
    }

    public UUID createUniqueUuid(Collection<UUID> additionalUsed) {
        Set<UUID> used = getUsedUuids();
        used.addAll(additionalUsed);
        return ModifierValidator.generateUniqueUuid(used);
    }

    public ApplyResult apply(CompoundTag itemData, List<ModifierDraft> drafts) {
        List<String> errors = new ArrayList<>();
        Map<Integer, ModifierDraft> draftBySnapshot = new HashMap<>();
        for (ModifierDraft draft : drafts) {
            if (draft.isNew()) {
                continue;
            }
            ModifierSnapshot snapshot = snapshotById.get(draft.snapshotId());
            if (snapshot == null) {
                errors.add(Component.translatable("ibeeditor.message.modifier.unknown_reference", draft.snapshotId()).getString());
                continue;
            }
            if (snapshot.getSource() != draft.source()) {
                errors.add(Component.translatable("ibeeditor.message.modifier.list_changed",
                        snapshot.getSource().getTagKey(), snapshot.getSourceIndex()).getString());
            }
            if (draftBySnapshot.put(draft.snapshotId(), draft) != null) {
                errors.add(Component.translatable("ibeeditor.message.modifier.duplicate_reference", draft.snapshotId()).getString());
            }
        }
        for (ModifierSnapshot snapshot : snapshots) {
            if (!snapshot.isEditable() && !draftBySnapshot.containsKey(snapshot.getId())) {
                errors.add(Component.translatable("ibeeditor.message.modifier.cannot_remove",
                        snapshot.getSource().getTagKey(), snapshot.getSourceIndex()).getString());
            }
        }
        if (!errors.isEmpty()) {
            return ApplyResult.failure(errors);
        }

        Map<UUID, Integer> originalUuidCounts = countUuids(snapshots);
        Map<UUID, Integer> finalUuidCounts = new HashMap<>();
        Set<UUID> reservedUuids = getUsedUuids();
        Map<ModifierSource, ListTag> changedLists = new EnumMap<>(ModifierSource.class);
        boolean anyChanged = false;

        for (ModifierSource source : ModifierSource.values()) {
            List<ModifierSnapshot> sourceSnapshots = snapshots.stream()
                    .filter(snapshot -> snapshot.getSource() == source)
                    .toList();
            List<ModifierDraft> sourceDrafts = drafts.stream()
                    .filter(draft -> draft.source() == source)
                    .toList();
            List<Integer> originalIds = sourceSnapshots.stream().map(ModifierSnapshot::getId).toList();
            List<Integer> currentIds = sourceDrafts.stream()
                    .filter(draft -> !draft.isNew())
                    .map(ModifierDraft::snapshotId)
                    .toList();
            boolean sourceChanged = !originalIds.equals(currentIds)
                    || sourceDrafts.stream().anyMatch(ModifierDraft::isNew);
            for (ModifierDraft draft : sourceDrafts) {
                if (!draft.isNew()) {
                    ModifierSnapshot snapshot = snapshotById.get(draft.snapshotId());
                    if (snapshot.isEditable() && !sameEditableFields(snapshot, draft)) {
                        sourceChanged = true;
                    }
                }
            }
            if (sourceChanged && !ModifierAdapter.isSupportedList(itemData, source)) {
                errors.add(Component.translatable("ibeeditor.message.modifier.unsupported_data", source.getTagKey()).getString());
                continue;
            }
            if (!sourceChanged) {
                for (ModifierSnapshot snapshot : sourceSnapshots) {
                    if (snapshot.getUuid() != null) {
                        finalUuidCounts.merge(snapshot.getUuid(), 1, Integer::sum);
                    }
                }
                continue;
            }

            anyChanged = true;
            ListTag rebuilt = new ListTag();
            for (ModifierDraft draft : sourceDrafts) {
                if (draft.isNew()) {
                    UUID uuid = resolveUuid(draft.uuid(), reservedUuids);
                    reservedUuids.add(uuid);
                    ModifierDraft resolved = draft.withUuid(uuid);
                    errors.addAll(ModifierValidator.validateDraft(resolved, uuid, true));
                    rebuilt.add(ModifierAdapter.createTag(resolved, uuid));
                    finalUuidCounts.merge(uuid, 1, Integer::sum);
                    continue;
                }
                ModifierSnapshot snapshot = snapshotById.get(draft.snapshotId());
                if (!snapshot.isEditable()) {
                    rebuilt.add(snapshot.copyRawTag());
                    if (snapshot.getUuid() != null) {
                        finalUuidCounts.merge(snapshot.getUuid(), 1, Integer::sum);
                    }
                    continue;
                }
                boolean fieldsChanged = !sameEditableFields(snapshot, draft);
                if (!fieldsChanged) {
                    rebuilt.add(snapshot.copyRawTag());
                    if (snapshot.getUuid() != null) {
                        finalUuidCounts.merge(snapshot.getUuid(), 1, Integer::sum);
                    }
                    continue;
                }
                UUID uuid = snapshot.getUuid();
                ModifierDraft resolved = draft.withUuid(uuid);
                errors.addAll(ModifierValidator.validateDraft(resolved, uuid, false));
                rebuilt.add(ModifierAdapter.updateTag(snapshot, resolved, uuid));
                if (uuid != null) {
                    finalUuidCounts.merge(uuid, 1, Integer::sum);
                }
            }
            changedLists.put(source, rebuilt);
        }

        for (Map.Entry<UUID, Integer> entry : finalUuidCounts.entrySet()) {
            if (entry.getValue() > 1
                    && entry.getValue() > originalUuidCounts.getOrDefault(entry.getKey(), 0)) {
                errors.add(Component.translatable("ibeeditor.message.modifier.uuid_conflict", entry.getKey().toString()).getString());
            }
        }
        if (!errors.isEmpty()) {
            return ApplyResult.failure(errors);
        }
        if (anyChanged) {
            ModifierAdapter.commit(itemData, changedLists);
        }
        return ApplyResult.ok();
    }

    private static boolean sameEditableFields(ModifierSnapshot snapshot, ModifierDraft draft) {
        return ModifierValidator.normalizeAttributeName(snapshot.getAttributeName())
                .equals(ModifierValidator.normalizeAttributeName(draft.attributeName()))
                && snapshot.getResolvedSlot().equals(draft.slot())
                && snapshot.getOperation() == draft.operation()
                && Double.compare(snapshot.getAmount(), draft.amount()) == 0;
    }

    private static UUID resolveUuid(UUID candidate, Set<UUID> reservedUuids) {
        if (ModifierValidator.isValidUuid(candidate) && !reservedUuids.contains(candidate)) {
            return candidate;
        }
        return ModifierValidator.generateUniqueUuid(reservedUuids);
    }

    private static Map<UUID, Integer> countUuids(List<ModifierSnapshot> snapshots) {
        Map<UUID, Integer> counts = new HashMap<>();
        for (ModifierSnapshot snapshot : snapshots) {
            if (snapshot.getUuid() != null) {
                counts.merge(snapshot.getUuid(), 1, Integer::sum);
            }
        }
        return counts;
    }

    public record ApplyResult(boolean succeeded, List<String> errors) {
        public ApplyResult {
            errors = List.copyOf(errors);
        }

        public static ApplyResult ok() {
            return new ApplyResult(true, List.of());
        }

        public static ApplyResult failure(List<String> errors) {
            return new ApplyResult(false, errors);
        }
    }
}

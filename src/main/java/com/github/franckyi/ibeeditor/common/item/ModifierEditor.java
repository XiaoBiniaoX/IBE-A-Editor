package com.github.franckyi.ibeeditor.common.item;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.item.ItemStack;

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

    public static ModifierEditor from(NBTTagCompound itemData) {
        return new ModifierEditor(ModifierAdapter.read(itemData));
    }

    public static ModifierEditor from(ItemStack itemStack, NBTTagCompound itemData) {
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

    public ApplyResult apply(NBTTagCompound itemData, List<ModifierDraft> drafts) {
        List<String> errors = new ArrayList<>();
        Map<Integer, ModifierDraft> draftBySnapshot = new HashMap<>();
        for (ModifierDraft draft : drafts) {
            if (draft.isNew()) {
                continue;
            }
            ModifierSnapshot snapshot = snapshotById.get(draft.snapshotId());
            if (snapshot == null) {
                errors.add(new TextComponentTranslation("ibeeditor.message.modifier.unknown_reference", draft.snapshotId()).getUnformattedText());
                continue;
            }
            if (snapshot.getSource() != draft.source()) {
                errors.add(new TextComponentTranslation("ibeeditor.message.modifier.list_changed",
                        snapshot.getSource().getTagKey(), snapshot.getSourceIndex()).getUnformattedText());
            }
            if (draftBySnapshot.put(draft.snapshotId(), draft) != null) {
                errors.add(new TextComponentTranslation("ibeeditor.message.modifier.duplicate_reference", draft.snapshotId()).getUnformattedText());
            }
        }
        for (ModifierSnapshot snapshot : snapshots) {
            if (!snapshot.isEditable() && !draftBySnapshot.containsKey(snapshot.getId())) {
                errors.add(new TextComponentTranslation("ibeeditor.message.modifier.cannot_remove",
                        snapshot.getSource().getTagKey(), snapshot.getSourceIndex()).getUnformattedText());
            }
        }
        if (!errors.isEmpty()) {
            return ApplyResult.failure(errors);
        }

        Map<UUID, Integer> originalUuidCounts = countUuids(snapshots);
        Map<UUID, Integer> finalUuidCounts = new HashMap<>();
        Set<UUID> reservedUuids = getUsedUuids();
        Map<ModifierSource, NBTTagList> changedLists = new EnumMap<>(ModifierSource.class);
        boolean anyChanged = false;

        for (ModifierSource source : ModifierSource.values()) {
            List<ModifierSnapshot> sourceSnapshots = snapshots.stream()
                    .filter(snapshot -> snapshot.getSource() == source)
                    .collect(java.util.stream.Collectors.toList());
            List<ModifierDraft> sourceDrafts = drafts.stream()
                    .filter(draft -> draft.source() == source)
                    .collect(java.util.stream.Collectors.toList());
            List<Integer> originalIds = sourceSnapshots.stream().map(ModifierSnapshot::getId).collect(java.util.stream.Collectors.toList());
            List<Integer> currentIds = sourceDrafts.stream()
                    .filter(draft -> !draft.isNew())
                    .map(ModifierDraft::snapshotId)
                    .collect(java.util.stream.Collectors.toList());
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
                errors.add(new TextComponentTranslation("ibeeditor.message.modifier.unsupported_data", source.getTagKey()).getUnformattedText());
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
            NBTTagList rebuilt = new NBTTagList();
            for (ModifierDraft draft : sourceDrafts) {
                if (draft.isNew()) {
                    UUID uuid = resolveUuid(draft.uuid(), reservedUuids);
                    reservedUuids.add(uuid);
                    ModifierDraft resolved = draft.withUuid(uuid);
                    errors.addAll(ModifierValidator.validateDraft(resolved, uuid, true));
                    rebuilt.appendTag(ModifierAdapter.createTag(resolved, uuid));
                    finalUuidCounts.merge(uuid, 1, Integer::sum);
                    continue;
                }
                ModifierSnapshot snapshot = snapshotById.get(draft.snapshotId());
                if (!snapshot.isEditable()) {
                    rebuilt.appendTag(snapshot.copyRawTag());
                    if (snapshot.getUuid() != null) {
                        finalUuidCounts.merge(snapshot.getUuid(), 1, Integer::sum);
                    }
                    continue;
                }
                boolean fieldsChanged = !sameEditableFields(snapshot, draft);
                if (!fieldsChanged) {
                    rebuilt.appendTag(snapshot.copyRawTag());
                    if (snapshot.getUuid() != null) {
                        finalUuidCounts.merge(snapshot.getUuid(), 1, Integer::sum);
                    }
                    continue;
                }
                UUID uuid = snapshot.getUuid();
                ModifierDraft resolved = draft.withUuid(uuid);
                errors.addAll(ModifierValidator.validateDraft(resolved, uuid, false));
                rebuilt.appendTag(ModifierAdapter.updateTag(snapshot, resolved, uuid));
                if (uuid != null) {
                    finalUuidCounts.merge(uuid, 1, Integer::sum);
                }
            }
            changedLists.put(source, rebuilt);
        }

        for (Map.Entry<UUID, Integer> entry : finalUuidCounts.entrySet()) {
            if (entry.getValue() > 1
                    && entry.getValue() > originalUuidCounts.getOrDefault(entry.getKey(), 0)) {
                errors.add(new TextComponentTranslation("ibeeditor.message.modifier.uuid_conflict", entry.getKey().toString()).getUnformattedText());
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

    public static final class ApplyResult {
        private final boolean succeeded;
        private final List<String> errors;

        public ApplyResult(boolean succeeded, List<String> errors) {
            errors = java.util.Collections.unmodifiableList(errors);
            this.succeeded = succeeded;
            this.errors = errors;
        }

        public boolean succeeded() { return succeeded; }
        public List<String> errors() { return errors; }

        public static ApplyResult ok() {
            return new ApplyResult(true, java.util.Collections.emptyList());
        }

        public static ApplyResult failure(List<String> errors) {
            return new ApplyResult(false, errors);
        }
    }
}

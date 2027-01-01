package com.github.franckyi.ibeeditor.common;

import net.minecraft.util.text.TextFormatting;
import com.github.franckyi.guapi.api.Component;

import static com.github.franckyi.guapi.api.GuapiHelper.text;
import static com.github.franckyi.guapi.api.GuapiHelper.translated;

public final class ModTexts {
    public static final Component ADD = translated("ibeeditor.gui.add_nbt_tag").withStyle(TextFormatting.GREEN);
    public static final Component AMBIENT = translated("ibeeditor.gui.ambient");
    public static final Component AMOUNT = translated("ibeeditor.gui.amount");
    public static final Component AMPLIFIER = translated("ibeeditor.gui.amplifier");
    public static final Component AQUA = translated("ibeeditor.gui.aqua").withStyle(TextFormatting.AQUA);
    public static final Component ARMOR_COLOR = translated("ibeeditor.gui.armor_color");
    public static final Component ATTRIBUTE = translated("ibeeditor.gui.attribute");
    public static final Component ATTRIBUTE_MODIFIERS = translated("ibeeditor.gui.attribute_modifiers");
    public static final Component ATTRIBUTE_NAME = translated("ibeeditor.gui.attribute_name");
    public static final Component BLACK = translated("ibeeditor.gui.black").withStyle(TextFormatting.AQUA);
    public static final Component BLOCK = translated("ibeeditor.text.block");
    public static final Component BLUE = translated("ibeeditor.gui.blue").withStyle(TextFormatting.BLUE);
    public static final Component BLUE_COLOR = translated("ibeeditor.gui.blue");
    public static final Component BOLD = translated("ibeeditor.gui.bold");
    public static final Component CANCEL = translated("gui.cancel").withStyle(TextFormatting.RED);
    public static final Component CAN_DESTROY = translated("ibeeditor.gui.can_destroy");
    public static final Component CAN_PLACE_ON = translated("ibeeditor.gui.can_place_on");
    public static final Component CLIENT = translated("ibeeditor.gui.client");
    public static final Component CLOSE = translated("ibeeditor.gui.close_without_saving").withStyle(TextFormatting.RED);
    public static final Component COLLAPSE = translated("ibeeditor.gui.collapse");
    public static final Component COPY = translated("ibeeditor.gui.copy");
    public static final Component COUNT = translated("ibeeditor.gui.count");
    public static final Component CUSTOM_COLOR = translated("ibeeditor.gui.custom_color");
    public static final Component CUSTOM_NAME = translated("ibeeditor.gui.custom_name");
    public static final Component CUT = translated("ibeeditor.gui.cut");
    public static final Component DAMAGE = translated("ibeeditor.gui.damage");
    public static final Component DARK_AQUA = translated("ibeeditor.gui.dark_aqua").withStyle(TextFormatting.AQUA);
    public static final Component DARK_BLUE = translated("ibeeditor.gui.dark_blue").withStyle(TextFormatting.BLUE);
    public static final Component DARK_GRAY = translated("ibeeditor.gui.dark_gray").withStyle(TextFormatting.GRAY);
    public static final Component DARK_GREEN = translated("ibeeditor.gui.dark_green").withStyle(TextFormatting.GREEN);
    public static final Component DARK_PURPLE = translated("ibeeditor.gui.dark_purple").withStyle(TextFormatting.LIGHT_PURPLE);
    public static final Component DARK_RED = translated("ibeeditor.gui.dark_red").withStyle(TextFormatting.RED);
    public static final Component DEBUG_MODE = translated("ibeeditor.gui.debug_mode");
    public static final Component DEFAULT_POTION = translated("ibeeditor.gui.default_potion");
    public static final Component DISPLAY = translated("ibeeditor.gui.display");
    public static final Component DONE = translated("gui.done").withStyle(TextFormatting.GREEN);
    public static final Component DURATION = translated("ibeeditor.gui.duration");
    public static final Component EFFECT = translated("ibeeditor.gui.effect");
    public static final Component EFFECTS = translated("ibeeditor.gui.effect");
    public static final Component ENCHANTMENT = translated("ibeeditor.gui.enchantment");
    public static final Component ENCHANTMENTS = translated("ibeeditor.gui.enchantments");
    public static final Component ENTITY = translated("ibeeditor.text.entity");
    public static final Component EXPAND = translated("ibeeditor.gui.expand");
    public static final Component FIX_ERRORS = translated("ibeeditor.gui.fix_errors").withStyle(TextFormatting.RED);
    public static final Component FOOD = translated("ibeeditor.gui.food");
    public static final Component GENERAL = translated("ibeeditor.gui.general");
    public static final Component GOLD = translated("ibeeditor.gui.gold").withStyle(TextFormatting.YELLOW);
    public static final Component GRAY = translated("ibeeditor.gui.gray").withStyle(TextFormatting.GRAY);
    public static final Component GREEN = translated("ibeeditor.gui.green").withStyle(TextFormatting.GREEN);
    public static final Component GREEN_COLOR = translated("ibeeditor.gui.green");
    public static final Component HIDE_FLAGS = translated("ibeeditor.gui.hide_flags");
    public static final Component[] HIDE_OTHER_TOOLTIP = arrayText("ibeeditor.gui.hide_other_tooltip", 8);
    public static final Component ITALIC = translated("ibeeditor.gui.italic");
    public static final Component ITEM = translated("ibeeditor.text.item");
    public static final Component ITEM_ID = translated("ibeeditor.gui.item_id");
    public static final Component LEVEL_ADD = translated("ibeeditor.gui.level_add", text("+1")).withStyle(TextFormatting.GREEN);
    public static final Component LEVEL_REMOVE = translated("ibeeditor.gui.level_add", text("-1")).withStyle(TextFormatting.GREEN);
    public static final Component LIGHT_PURPLE = translated("ibeeditor.gui.light_purple").withStyle(TextFormatting.LIGHT_PURPLE);
    public static final Component LORE_ADD = translated("ibeeditor.gui.lore_add");
    public static final Component MODIFIER = translated("ibeeditor.gui.modifier");
    public static final Component MOVE_DOWN = translated("ibeeditor.gui.move_down");
    public static final Component MOVE_UP = translated("ibeeditor.gui.move_up");
    public static final Component NUTRITION = translated("ibeeditor.gui.nutrition");
    public static final Component OBFUSCATED = translated("ibeeditor.gui.obfuscated");
    public static final Component PASTE = translated("ibeeditor.gui.paste");
    public static final Component POTION = translated("ibeeditor.gui.potion");
    public static final Component POTION_COLOR = translated("ibeeditor.gui.potion_color");
    public static final Component POTION_EFFECTS = translated("ibeeditor.gui.potion_effects");
    public static final Component PROBABILITY = translated("ibeeditor.gui.probability");
    public static final Component RED = translated("ibeeditor.gui.red").withStyle(TextFormatting.RED);
    public static final Component RED_COLOR = translated("ibeeditor.gui.red");
    public static final Component RELOAD_CONFIG = translated("ibeeditor.gui.reload_config").withStyle(TextFormatting.YELLOW);
    public static final Component REMOVE = translated("ibeeditor.gui.remove").withStyle(TextFormatting.RED);
    public static final Component REMOVE_CUSTOM_COLOR = translated("ibeeditor.gui.remove_custom_color").withStyle(TextFormatting.RED);
    public static final Component RESET = translated("ibeeditor.gui.reset").withStyle(TextFormatting.YELLOW);
    public static final Component RESET_COLOR = translated("ibeeditor.gui.reset_color");
    public static final Component SAVE = translated("ibeeditor.gui.save").withStyle(TextFormatting.GREEN);
    public static final Component SATURATION = translated("ibeeditor.gui.saturation");
    public static final Component SCROLL_FOCUSED = translated("ibeeditor.gui.scroll_focused");
    public static final Component SEARCH = translated("ibeeditor.gui.search");
    public static final Component SETTINGS = translated("ibeeditor.gui.settings");
    public static final Component SHOW_ICON = translated("ibeeditor.gui.show_icon");
    public static final Component SHOW_PARTICLES = translated("ibeeditor.gui.show_particles");
    public static final Component SLOT = translated("ibeeditor.gui.slot");
    public static final Component STRIKETHROUGH = translated("ibeeditor.gui.strikethough");
    public static final Component SUSPICIOUS_STEW_EFFECTS = translated("ibeeditor.gui.suspicious_stew_effects");
    public static final Component THEME = translated("ibeeditor.gui.theme");
    public static final Component TOOLTIPS = translated("ibeeditor.gui.tooltips");
    public static final Component TOOLTIP_EDITOR = translated("ibeeditor.gui.tooltip_editor");
    public static final Component TOOLTIP_ENTER_HINT = translated("ibeeditor.gui.tooltip_enter_hint");
    public static final Component TOOLTIP_LORE_PLACEHOLDER = translated("ibeeditor.gui.tooltip_lore_placeholder");
    public static final Component TOOLTIP_PREVIEW = translated("ibeeditor.gui.tooltip_preview");
    public static final Component UNBREAKABLE = translated("ibeeditor.gui.unbreakable");
    public static final Component UNDERLINED = translated("ibeeditor.gui.underline");
    public static final Component WHITE = translated("ibeeditor.gui.white").withStyle(TextFormatting.WHITE);
    public static final Component YELLOW = translated("ibeeditor.gui.yellow").withStyle(TextFormatting.YELLOW);
    public static final Component ZOOM_IN = translated("ibeeditor.gui.zoom_in");
    public static final Component ZOOM_OUT = translated("ibeeditor.gui.zoom_out");
    public static final Component ZOOM_RESET = translated("ibeeditor.gui.zoom_reset");
    public static final Component SELECTION_SCREEN_MAX_ITEMS = translated("ibeeditor.gui.selection_screen_max_items");
    public static final Component KEY_WHITELIST = translated("ibeeditor.gui.key_whitelist");
    public static final Component LEVEL = translated("ibeeditor.gui.level");
    public static final Component COMMON = translated("ibeeditor.gui.common");
    public static final Component PERMISSION_LEVEL = translated("ibeeditor.gui.permission_level");
    public static final Component CREATIVE_ONLY = translated("ibeeditor.gui.creative_only");
    public static final Component BLOCK_STATE = translated("ibeeditor.gui.block_state");
    public static final Component SPAWN_EGG = translated("ibeeditor.gui.spawn_egg");
    public static final Component CONTAINER = translated("ibeeditor.gui.container");
    public static final Component LOCK_CODE = translated("ibeeditor.gui.lock_code");
    public static final Component VAULT = translated("ibeeditor.text.vault");
    public static final Component HEALTH = translated("ibeeditor.gui.health");
    public static final Component ALWAYS_SHOW_NAME = translated("ibeeditor.gui.always_show_name");
    public static final Component INVULNERABLE = translated("ibeeditor.gui.invulnerable");
    public static final Component SILENT = translated("ibeeditor.gui.silent");
    public static final Component NO_GRAVITY = translated("ibeeditor.gui.no_gravity");
    public static final Component GLOWING = translated("ibeeditor.gui.glowing");
    public static final Component FIRE = translated("ibeeditor.gui.fire");
    public static final Component SAVE_VAULT = translated("ibeeditor.gui.save_vault");
    public static final Component SAVE_VAULT_GREEN = translated("ibeeditor.gui.save_vault").withStyle(TextFormatting.GREEN);
    public static final Component OPEN_EDITOR = translated("ibeeditor.key.editor");
    public static final Component OPEN_NBT_EDITOR = translated("ibeeditor.key.nbt_editor");
    public static final Component OPEN_SNBT_EDITOR = translated("ibeeditor.key.snbt_editor");
    public static final Component COPY_COMMAND_GREEN = translated("ibeeditor.gui.copy_command_alt").withStyle(TextFormatting.GREEN);
    public static final Component FORMAT = translated("ibeeditor.gui.format");

    public static Component errorServerModRequired(Component with) {
        return translated("ibeeditor.message.error_server_mod", with).withStyle(TextFormatting.RED);
    }

    public static Component errorPermissionDenied(Component with) {
        return translated("ibeeditor.message.error_permission_denied", with).withStyle(TextFormatting.RED);
    }

    public static Component choose(Component with) {
        return translated("ibeeditor.gui.choose", with);
    }

    public static Component editorTitle(Component type) {
        return title(translated("ibeeditor.gui.editor_title", type));
    }

    public static Component editorTitle(String type) {
        return editorTitle(text(type));
    }

    public static Component title(Component text) {
        return text.withStyle(TextFormatting.AQUA, TextFormatting.BOLD);
    }

    public static Component addListEntry(Component with) {
        return translated("ibeeditor.gui.add", with);
    }

    public static Component lore(int i) {
        return translated("ibeeditor.gui.lore", text(Integer.toString(i)));
    }

    public static Component maxLevel(int level) {
        return translated("ibeeditor.gui.max_level", text(Integer.toString(level)));
    }

    public static Component gui(String s) {
        return translated("ibeeditor.gui." + s);
    }

    public static Component attributeModifierOperationText(int value) {
        return translated("ibeeditor.gui.operation_short", value);
    }

    public static Component attributeModifierOperationTooltip(int value) {
        return translated("ibeeditor.gui.operation", translated("ibeeditor.gui.operation." + value));
    }

    public static Component hide(Component with) {
        return translated("ibeeditor.gui.hide", with);
    }

    public static Component[] savedVault(Component arg) {
        return arrayTextWithArg("ibeeditor.gui.saved_vault", 4, arg);
    }

    public static Component copyCommand(String command) {
        return translated("ibeeditor.gui.copy_command", command);
    }

    public static Component[] commandCopied(String arg) {
        return arrayTextWithArg("ibeeditor.gui.command_copied", 4, arg);
    }

    public static Component give(Component with) {
        return translated("ibeeditor.gui.give", with);
    }

    private static Component[] arrayText(String key, int size) {
        Component[] array = new Component[size];
        for (int i = 0; i < size; i++) {
            array[i] = translated(key + "." + i);
        }
        return array;
    }

    public static Component[] arrayTextWithArg(String key, int size, Object arg) {
        Component[] array = new Component[size];
        for (int i = 0; i < size; i++) {
            array[i] = i == 0 ? translated(key + "." + i, arg) : translated(key + "." + i);
        }
        return array;
    }

    public static class Messages {
        public static final Component ERROR_GENERIC = prefixed(translated("ibeeditor.message.error_generic")).withStyle(TextFormatting.RED);
        public static final Component NO_PERMISSION = prefixed(translated("ibeeditor.message.no_permission")).withStyle(TextFormatting.RED);
        public static final Component NO_BLOCK_DATA = prefixed(translated("ibeeditor.message.no_block_data")).withStyle(TextFormatting.RED);
        public static final Component VAULT_ITEM_GIVE_SUCCESS = prefixed(translated("ibeeditor.message.vault_item_give_success")).withStyle(TextFormatting.GREEN);

        public static Component successUpdate(Component arg) {
            return prefixed(translated("ibeeditor.message.success_update", arg)).withStyle(TextFormatting.GREEN);
        }

        public static Component errorServerModRequired(Component arg) {
            return prefixed(ModTexts.errorServerModRequired(arg)).withStyle(TextFormatting.RED);
        }

        public static Component errorPermissionDenied(Component arg) {
            return prefixed(ModTexts.errorPermissionDenied(arg)).withStyle(TextFormatting.RED);
        }

        public static Component errorNoTargetFound(Component arg) {
            return prefixed(translated("ibeeditor.message.no_target_found", arg)).withStyle(TextFormatting.RED);
        }

        public static Component warnNotImplemented(Component arg) {
            return prefixed(translated("ibeeditor.message.not_implemented", arg)).withStyle(TextFormatting.YELLOW);
        }

        public static Component successSavedVault(Component arg) {
            return prefixed(translated("ibeeditor.message.saved_vault", arg)).withStyle(TextFormatting.GREEN);
        }

        public static Component warnNotSavedVault(Component arg) {
            return prefixed(translated("ibeeditor.message.not_saved_vault", arg)).withStyle(TextFormatting.YELLOW);
        }

        public static Component modifierValidationFailed(String reason) {
            return prefixed(translated("ibeeditor.message.modifier_validation_failed", reason)).withStyle(TextFormatting.RED);
        }

        public static Component successCopyClipboard(String arg) {
            return prefixed(translated("ibeeditor.message.copied_clipboard", arg)).withStyle(TextFormatting.GREEN);
        }

        private static Component prefixed(Component arg) {
            return translated("chat.type.announcement", translated("ibeeditor.message.prefix"), arg);
        }
    }

    public static class Nbt {
        public static final Component BYTE = translated("ibeeditor.gui.nbt.byte").withStyle(TextFormatting.BLUE);
        public static final Component BYTE_ARRAY = translated("ibeeditor.gui.nbt.byte_array").withStyle(TextFormatting.BLUE);
        public static final Component COMPOUND = translated("ibeeditor.gui.nbt.compound").withStyle(TextFormatting.LIGHT_PURPLE);
        public static final Component DOUBLE = translated("ibeeditor.gui.nbt.double").withStyle(TextFormatting.YELLOW);
        public static final Component FLOAT = translated("ibeeditor.gui.nbt.float").withStyle(TextFormatting.LIGHT_PURPLE);
        public static final Component LIST = translated("ibeeditor.gui.nbt.list").withStyle(TextFormatting.GREEN);
        public static final Component INT = translated("ibeeditor.gui.nbt.int").withStyle(TextFormatting.AQUA);
        public static final Component INT_ARRAY = translated("ibeeditor.gui.nbt.int_array").withStyle(TextFormatting.AQUA);
        public static final Component LONG = translated("ibeeditor.gui.nbt.long").withStyle(TextFormatting.RED);
        public static final Component LONG_ARRAY = translated("ibeeditor.gui.nbt.long_array").withStyle(TextFormatting.RED);
        public static final Component SHORT = translated("ibeeditor.gui.nbt.short").withStyle(TextFormatting.GREEN);
        public static final Component STRING = translated("ibeeditor.gui.nbt.string").withStyle(TextFormatting.GRAY);
    }
}

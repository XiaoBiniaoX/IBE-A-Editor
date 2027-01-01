package com.github.franckyi.ibeeditor.client.screen.mvc;

import com.github.franckyi.guapi.api.mvc.MVC;
import com.github.franckyi.ibeeditor.client.screen.controller.entry.*;
import com.github.franckyi.ibeeditor.client.screen.controller.entry.item.*;
import com.github.franckyi.ibeeditor.client.screen.controller.entry.vault.VaultEntityEntryController;
import com.github.franckyi.ibeeditor.client.screen.controller.entry.vault.VaultItemEntryController;
import com.github.franckyi.ibeeditor.client.screen.model.entry.*;
import com.github.franckyi.ibeeditor.client.screen.model.entry.item.*;
import com.github.franckyi.ibeeditor.client.screen.model.entry.vault.VaultEntityEntryModel;
import com.github.franckyi.ibeeditor.client.screen.model.entry.vault.VaultItemEntryModel;
import com.github.franckyi.ibeeditor.client.screen.view.entry.*;
import com.github.franckyi.ibeeditor.client.screen.view.entry.item.*;
import com.github.franckyi.ibeeditor.client.screen.view.entry.vault.VaultEntityEntryView;
import com.github.franckyi.ibeeditor.client.screen.view.entry.vault.VaultItemEntryView;

import java.util.function.Supplier;

public final class EntryMVC implements MVC<EntryModel, EntryView, EntryController<EntryModel, EntryView>> {
    public static final EntryMVC INSTANCE = new EntryMVC();

    @Override
    public EntryView setup(EntryModel model) {
        switch (model.getType()) {
            case STRING: return
                    MVC.createViewAndBind((StringEntryModel) model, StringEntryView::new, StringEntryController::new);
            case NUMBER: return
                    MVC.createViewAndBind((NumberEntryModel<?>) model, NumberEntryView::new, NumberEntryController::new);
            case TEXT: return MVC.createViewAndBind((TextEntryModel) model, TextEntryView::new, TextEntryController::new);
            case ENUM: return createEnumViewAndBind((EnumEntryModel<?>) model);
            case ACTION: return
                    MVC.createViewAndBind((ActionEntryModel) model, ActionEntryView::new, ActionEntryController::new);
            case ADD_LIST_ENTRY: return
                    MVC.createViewAndBind((AddListEntryEntryModel) model, AddListEntryEntryView::new, AddListEntryEntryController::new);
            case BOOLEAN: return
                    MVC.createViewAndBind((BooleanEntryModel) model, BooleanEntryView::new, BooleanEntryController::new);
            case ITEM: case ENTITY: throw new AssertionError("Not implemented");
            case ENCHANTMENT: return
                    MVC.createViewAndBind((EnchantmentEntryModel) model, EnchantmentEntryView::new, EnchantmentEntryController::new);
            case HIDE_FLAG: return
                    MVC.createViewAndBind((HideFlagEntryModel) model, HideFlagEntryView::new, HideFlagEntryController::new);
            case ATTRIBUTE_MODIFIER: return
                    MVC.createViewAndBind((AttributeModifierEntryModel) model, AttributeModifierEntryView::new, AttributeModifierEntryController::new);
            case SELECTION: return
                    MVC.createViewAndBind((SelectionEntryModel) model, SelectionEntryView::new, SelectionEntryController::new);
            case SELECTION_POTION: return
                    MVC.createViewAndBind(((PotionSelectionEntryModel) model), PotionSelectionEntryView::new, PotionSelectionEntryController::new);
            case POTION_EFFECT: return
                    MVC.createViewAndBind(((PotionEffectEntryModel) model), PotionEffectEntryView::new, PotionEffectEntryController::new);
            case SUSPICIOUS_STEW_EFFECT: return
                    MVC.createViewAndBind((SuspiciousStewEffectEntryModel) model, SuspiciousStewEffectEntryView::new, SuspiciousStewEffectEntryController::new);
            case FOOD_EFFECT: return
                    MVC.createViewAndBind((FoodEffectEntryModel) model, FoodEffectEntryView::new, FoodEffectEntryController::new);
            case ARMOR_COLOR: return
                    MVC.createViewAndBind((ArmorColorEntryModel) model, ArmorColorEntryView::new, ArmorColorEntryController::new);
            case VAULT_ITEM: return
                    MVC.createViewAndBind((VaultItemEntryModel) model, VaultItemEntryView::new, VaultItemEntryController::new);
            case VAULT_ENTITY: return
                    MVC.createViewAndBind((VaultEntityEntryModel) model, VaultEntityEntryView::new, VaultEntityEntryController::new);
            default: throw new IllegalArgumentException();
        }
    }

    private <E> EntryView createEnumViewAndBind(EnumEntryModel<E> model) {
        return MVC.createViewAndBind(model, (Supplier<EnumEntryView<E>>) EnumEntryView::new, EnumEntryController::new);
    }
}

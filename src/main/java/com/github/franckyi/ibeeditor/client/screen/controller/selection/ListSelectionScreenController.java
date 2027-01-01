package com.github.franckyi.ibeeditor.client.screen.controller.selection;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.ibeeditor.ClientPlatformUtil;
import com.github.franckyi.ibeeditor.ClientPlatformUtil.ModInfo;
import com.github.franckyi.ibeeditor.client.ClientConfiguration;
import com.github.franckyi.ibeeditor.client.screen.model.selection.ListSelectionScreenModel;
import com.github.franckyi.ibeeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.franckyi.ibeeditor.client.screen.view.selection.ListSelectionScreenView;
import com.github.franckyi.ibeeditor.common.ModTexts;

import java.util.ArrayList;
import java.util.Comparator;

public class ListSelectionScreenController extends AbstractController<ListSelectionScreenModel, ListSelectionScreenView> {
    private static final ModInfo ALL_MODS = new ModInfo("", ModTexts.gui("all_mods"), null);
    private ListSelectionElementModel selectedElement;
    private ListView<ListSelectionElementModel> selectedList;
    private boolean syncingFocus;

    public ListSelectionScreenController(ListSelectionScreenModel model, ListSelectionScreenView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        view.getHeaderLabel().setLabel(ModTexts.title(ModTexts.choose(model.getTitle())));
        view.getSearchField().textProperty().addListener(this::filter);
        ListView<ListSelectionElementModel> left = view.getListView();
        left.focusedElementProperty().addListener(item -> onFocusChanged(left, item));
        ListView<ListSelectionElementModel> right = view.getSecondListView();
        if (right != null) {
            right.focusedElementProperty().addListener(item -> onFocusChanged(right, item));
        }
        ListView<ModInfo> mods = view.getModListView();
        if (mods != null) {
            mods.getItems().add(ALL_MODS);
            mods.getItems().addAll(model.getElements().stream()
                    .map(item -> item.getId().getNamespace())
                    .filter(namespace -> !"minecraft".equals(namespace))
                    .distinct().map(ClientPlatformUtil::getModInfo)
                    .sorted(Comparator.comparing(mod -> mod.name().getString(), String.CASE_INSENSITIVE_ORDER))
                    .collect(java.util.stream.Collectors.toList()));
            mods.setFocusedElement(ALL_MODS);
            mods.focusedElementProperty().addListener((previous, current) -> {
                if (current == null) {
                    mods.setFocusedElement(previous);
                } else if (previous != null) {
                    filter(view.getSearchField().getText());
                }
            });
        }
        String initialValue = model.getInitialValue();
        if (initialValue != null) {
            model.getElements().stream()
                    .filter(item -> item.getId().toString().equals(initialValue))
                    .findFirst()
                    .ifPresent(item -> selectedElement = item);
        }
        view.getCancelButton().onAction(Guapi.getScreenHandler()::hideScene);
        view.getDoneButton().onAction(() -> {
            if (selectedElement != null) {
                model.getAction().accept(selectedElement.getId().toString());
                Guapi.getScreenHandler().hideScene();
            }
        });
        filter("");
    }

    private void filter(String filter) {
        ListView<ListSelectionElementModel> left = view.getListView();
        ListView<ListSelectionElementModel> right = view.getSecondListView();
        if (model.groupByNamespace()) {
            ModInfo mod = view.getModListView().getFocusedElement();
            java.util.List<ListSelectionElementModel> vanilla = new ArrayList<ListSelectionElementModel>();
            java.util.List<ListSelectionElementModel> modded = new ArrayList<ListSelectionElementModel>();
            for (ListSelectionElementModel item : model.getElements()) {
                String namespace = item.getId().getNamespace();
                boolean isVanilla = "minecraft".equals(namespace);
                if (!isVanilla && mod != ALL_MODS && !namespace.equals(mod.namespace())) continue;
                if (item.matches(filter)) (isVanilla ? vanilla : modded).add(item);
            }
            if (!left.getItems().equals(vanilla)) left.getItems().setAll(vanilla);
            right.getItems().setAll(modded);
            right.setScrollTo(modded.isEmpty() ? null : modded.get(0));
        } else {
            java.util.List<? extends ListSelectionElementModel> filtered = model.getElements().stream().filter(item -> item.matches(filter))
                    .limit(ClientConfiguration.INSTANCE.getSelectionScreenMaxItems()).collect(java.util.stream.Collectors.toList());
            int split = right == null ? filtered.size() : (filtered.size() + 1) / 2;
            left.getItems().setAll(filtered.subList(0, split));
            if (right != null) right.getItems().setAll(filtered.subList(split, filtered.size()));
        }
        syncSelection();
        refreshButton();
    }

    private void syncSelection() {
        syncingFocus = true;
        try {
            ListView<ListSelectionElementModel> left = view.getListView();
            ListView<ListSelectionElementModel> right = view.getSecondListView();
            boolean inRight = right != null && right.getItems().contains(selectedElement);
            if (!inRight && !left.getItems().contains(selectedElement)) {
                selectedElement = null;
                selectedList = null;
                left.setFocusedElement(null);
                if (right != null) {
                    right.setFocusedElement(null);
                }
                return;
            }
            ListView<ListSelectionElementModel> target = inRight ? right : left;
            selectedList = target;
            target.setFocusedElement(selectedElement);
            target.setScrollTo(selectedElement);
            if (target != left) {
                left.setFocusedElement(null);
            }
            if (right != null && target != right) {
                right.setFocusedElement(null);
            }
        } finally {
            syncingFocus = false;
        }
    }

    private void onFocusChanged(ListView<ListSelectionElementModel> list, ListSelectionElementModel item) {
        if (syncingFocus) {
            return;
        }
        if (item == null) {
            if (selectedList == list) {
                selectedElement = null;
                selectedList = null;
            }
        } else {
            selectedElement = item;
            selectedList = list;
            syncingFocus = true;
            try {
                ListView<ListSelectionElementModel> left = view.getListView();
                ListView<ListSelectionElementModel> right = view.getSecondListView();
                if (left != list) {
                    left.setFocusedElement(null);
                }
                if (right != null && right != list) {
                    right.setFocusedElement(null);
                }
            } finally {
                syncingFocus = false;
            }
        }
        refreshButton();
    }

    private void refreshButton() {
        view.getDoneButton().setDisable(selectedElement == null);
    }
}

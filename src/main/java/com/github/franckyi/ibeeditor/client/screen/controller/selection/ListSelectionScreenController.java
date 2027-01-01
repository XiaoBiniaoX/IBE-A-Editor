package com.github.franckyi.ibeeditor.client.screen.controller.selection;

import com.github.franckyi.guapi.api.Guapi;
import com.github.franckyi.guapi.api.mvc.AbstractController;
import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.ibeeditor.client.ClientConfiguration;
import com.github.franckyi.ibeeditor.client.screen.model.selection.ListSelectionScreenModel;
import com.github.franckyi.ibeeditor.client.screen.model.selection.element.ListSelectionElementModel;
import com.github.franckyi.ibeeditor.client.screen.view.selection.ListSelectionScreenView;
import com.github.franckyi.ibeeditor.client.screen.view.selection.ListSelectionScreenView.ModOption;
import com.github.franckyi.ibeeditor.common.ModTexts;

import java.util.Comparator;

import static com.github.franckyi.ibeeditor.client.screen.view.selection.ListSelectionScreenView.ALL_MODS;

public class ListSelectionScreenController extends AbstractController<ListSelectionScreenModel, ListSelectionScreenView> {
    public ListSelectionScreenController(ListSelectionScreenModel model, ListSelectionScreenView view) {
        super(model, view);
    }

    @Override
    public void bind() {
        view.getHeaderLabel().setLabel(ModTexts.title(ModTexts.choose(model.getTitle())));
        view.getSearchField().textProperty().addListener(this::filter);
        ListView<ListSelectionElementModel> left = view.getListView();
        ListView<ListSelectionElementModel> right = view.getSecondListView();
        left.focusedElementProperty().addListener(item -> onFocusChanged(right, item));
        right.focusedElementProperty().addListener(item -> onFocusChanged(left, item));
        var mods = view.getModListView();
        if (mods != null) {
            mods.getItems().add(ALL_MODS);
            mods.getItems().addAll(model.getElements().stream()
                    .map(item -> item.getId().getNamespace())
                    .filter(namespace -> !namespace.equals("minecraft"))
                    .distinct().map(ModOption::fromNamespace)
                    .sorted(Comparator.comparing(option -> option.name().getString(), String.CASE_INSENSITIVE_ORDER))
                    .toList());
            mods.setFocusedElement(ALL_MODS);
            mods.focusedElementProperty().addListener((previous, option) -> {
                if (option == null) mods.setFocusedElement(previous);
                else if (previous != null) filterMods(view.getSearchField().getText(), option);
            });
        }
        filter("");
        model.getElements().stream().filter(item -> item.getId().toString().equals(model.getInitialValue()))
                .findFirst().ifPresent(this::restoreSelection);
        view.getDoneButton().setDisable(selected() == null);
        view.getCancelButton().onAction(Guapi.getScreenHandler()::hideScene);
        view.getDoneButton().onAction(() -> {
            var item = selected();
            if (item != null) {
                model.getAction().accept(item.getId().toString());
                Guapi.getScreenHandler().hideScene();
            }
        });
    }

    private void filter(String filter) {
        var left = view.getListView();
        if (model.separateByNamespace()) {
            left.getItems().setAll(model.getElements().stream()
                    .filter(item -> item.getId().getNamespace().equals("minecraft"))
                    .filter(item -> item.matches(filter)).toList());
            filterMods(filter, view.getModListView().getFocusedElement());
        } else {
            var limited = model.getElements().stream().filter(item -> item.matches(filter))
                    .limit(ClientConfiguration.INSTANCE.getSelectionScreenMaxItems()).toList();
            int split = (limited.size() + 1) / 2;
            left.getItems().setAll(limited.subList(0, split));
            view.getSecondListView().getItems().setAll(limited.subList(split, limited.size()));
            restoreSelection(selected());
        }
    }

    private void filterMods(String filter, ModOption option) {
        view.getSecondListView().getItems().setAll(model.getElements().stream()
                .filter(item -> option == ALL_MODS ? !item.getId().getNamespace().equals("minecraft")
                        : item.getId().getNamespace().equals(option.namespace()))
                .filter(item -> item.matches(filter)).toList());
        restoreSelection(selected());
    }

    private ListSelectionElementModel selected() {
        var left = view.getListView().getFocusedElement();
        return left != null ? left : view.getSecondListView().getFocusedElement();
    }

    private void restoreSelection(ListSelectionElementModel item) {
        if (item == null) return;
        var left = view.getListView();
        var right = view.getSecondListView();
        var target = left.getItems().contains(item) ? left : right.getItems().contains(item) ? right : null;
        if (target != null) {
            target.setFocusedElement(item);
            target.setScrollTo(item);
        } else {
            left.setFocusedElement(null);
            right.setFocusedElement(null);
        }
    }

    private void onFocusChanged(ListView<ListSelectionElementModel> other, ListSelectionElementModel item) {
        if (item != null) other.setFocusedElement(null);
        view.getDoneButton().setDisable(selected() == null);
    }
}

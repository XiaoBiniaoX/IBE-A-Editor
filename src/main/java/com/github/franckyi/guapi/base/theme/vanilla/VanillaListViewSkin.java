package com.github.franckyi.guapi.base.theme.vanilla;

import com.github.franckyi.guapi.api.node.ListView;
import com.github.franckyi.guapi.base.theme.vanilla.delegate.VanillaListViewSkinDelegate;

import java.util.function.ToIntFunction;

public class VanillaListViewSkin extends AbstractVanillaListNodeSkin<ListView<?>, VanillaListViewSkinDelegate<?>> {
    public VanillaListViewSkin(ListView<?> node) {
        super(node, new VanillaListViewSkinDelegate<>(node));
    }

    @Override
    public int computeWidth(ListView<?> node) {
        return 100;
    }

    @Override
    public int computeHeight(ListView<?> node) {
        return computeTotalHeight(node);
    }

    private static <E> int computeTotalHeight(ListView<E> node) {
        ToIntFunction<E> provider = node.getItemHeightProvider();
        if (provider == null) {
            return node.getItemHeight() * node.getItems().size();
        }
        int total = 0;
        for (E item : node.getItems()) {
            total += Math.max(1, provider.applyAsInt(item));
        }
        return total;
    }

}

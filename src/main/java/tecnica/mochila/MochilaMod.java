package tecnica.mochila;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemContainerContents;

public class MochilaMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
                Identifier.fromNamespaceAndPath("mochila", "mochila"));
        Registry.register(BuiltInRegistries.ITEM, key, new MochilaItem(new Item.Properties()
                .setId(key)
                .stacksTo(1)
                .component(DataComponents.CONTAINER, ItemContainerContents.EMPTY)));
    }
}

package tecnica.mochila;

import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;

/** Filas 1 a 3: mochila. Fila 4: marcador rojo, 7 huecos de basura y mesa de crafteo. */
public class MochilaMenu extends ChestMenu {
    private static final int GUARDADO = 27;
    private static final int MARCADOR = 27;
    private static final int MESA = 35;

    private final ItemStack mochila;
    private final InteractionHand mano;

    public MochilaMenu(int id, Inventory inventory, ItemStack mochila, InteractionHand mano) {
        super(MenuType.GENERIC_9x4, id, inventory, new SimpleContainer(36), 4);
        this.mochila = mochila;
        this.mano = mano;

        NonNullList<ItemStack> items = NonNullList.withSize(GUARDADO, ItemStack.EMPTY);
        mochila.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(items);
        for (int i = 0; i < GUARDADO; i++) {
            getContainer().setItem(i, items.get(i));
        }
        getContainer().setItem(MARCADOR, boton(new ItemStack(Items.RED_STAINED_GLASS_PANE),
                "Basurero: se borra al cerrar"));
        getContainer().setItem(MESA, boton(new ItemStack(Items.CRAFTING_TABLE), "Mesa de crafteo"));
    }

    private static ItemStack boton(ItemStack stack, String nombre) {
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(nombre));
        return stack;
    }

    private void guardar() {
        NonNullList<ItemStack> items = NonNullList.withSize(GUARDADO, ItemStack.EMPTY);
        for (int i = 0; i < GUARDADO; i++) {
            items.set(i, getContainer().getItem(i).copy());
        }
        mochila.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(items));
    }

    @Override
    public void clicked(int slot, int button, ContainerInput input, Player player) {
        boolean esMochila = slot >= 0 && slot < slots.size()
                && slots.get(slot).getItem().getItem() instanceof MochilaItem;
        boolean cambiaMochila = input == ContainerInput.SWAP
                && player.getInventory().getItem(button).getItem() instanceof MochilaItem;

        if (esMochila || cambiaMochila || slot == MARCADOR) {
            sendAllDataToRemote();
            return;
        }
        if (slot == MESA) {
            guardar();
            player.openMenu(new SimpleMenuProvider(
                    (id, inventory, p) -> new CraftingMenu(id, inventory,
                            ContainerLevelAccess.create(p.level(), p.blockPosition())) {
                        @Override
                        public boolean stillValid(Player who) {
                            return true;
                        }
                    },
                    Component.literal("Mesa de crafteo")));
            return;
        }
        super.clicked(slot, button, input, player);
        guardar();
    }

    // Shift + clic nunca manda cosas al basurero: solo se tiran a mano.
    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem() || index == MARCADOR || index == MESA) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean movido = index < 36
                ? moveItemStackTo(stack, 36, slots.size(), true)
                : moveItemStackTo(stack, 0, GUARDADO, false);
        if (!movido) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean canTakeItemForPickAll(ItemStack carried, Slot slot) {
        return slot.index != MARCADOR && slot.index != MESA;
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getItemInHand(mano) == mochila;
    }

    @Override
    public void removed(Player player) {
        if (!player.level().isClientSide()) {
            guardar();
            for (int i = MARCADOR; i <= MESA; i++) {
                getContainer().setItem(i, ItemStack.EMPTY);
            }
        }
        super.removed(player);
    }
}

package com.blazelow.dawnoftimeextras.mixin;

import com.blazelow.dawnoftimeextras.DawnOfTimeExtras;
import com.blazelow.dawnoftimeextras.ExtraAdditionsCategory;
import com.blazelow.dawnoftimeextras.creative.CreativeGrouping;
import com.blazelow.dawnoftimeextras.creative.ExtraAdditionsCategoryButton;
import com.blazelow.dawnoftimeextras.creative.ExtraAdditionsGroupButton;
import com.blazelow.dawnoftimeextras.creative.ExtraAdditionsSubTab;
import com.blazelow.dawnoftimeextras.creative.ExtraAdditionsSubTabButton;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class ExtraAdditionsCreativeMixin
        extends AbstractContainerScreen<CreativeModeInventoryScreen.ItemPickerMenu> {

    @Shadow
    private float scrollOffs;
    @Unique
    private List<CreativeGrouping.Header> dawnoftimeextras$headers = new ArrayList<>();
    @Unique
    private List<ExtraAdditionsCategoryButton> dawnoftimeextras$buttons;
    @Unique
    private List<ExtraAdditionsSubTabButton> dawnoftimeextras$subTabButtons;
    @Unique
    private static int dawnoftimeextras$selectedSubTab = -1;
    @Unique
    private Button dawnoftimeextras$btnScrollUp;
    @Unique
    private Button dawnoftimeextras$btnScrollDown;
    @Unique
    private boolean dawnoftimeextras$tabSelected;
    @Unique
    private static int dawnoftimeextras$selectedCategoryID = 0;
    @Unique
    private static int dawnoftimeextras$page = 0;
    @Unique
    private static boolean dawnoftimeextras$hasSetItemsYet = false;
    @Unique
    private final int dawnoftimeextras$maxPage = (int) Math.floor((ExtraAdditionsCategory.values().length - 1) / 4.0);

    protected ExtraAdditionsCreativeMixin(CreativeModeInventoryScreen.ItemPickerMenu menu,
                                           Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void dawnoftimeextras$init(CallbackInfo ci) {
        this.dawnoftimeextras$buttons = new ArrayList<>();
        this.addRenderableWidget(this.dawnoftimeextras$btnScrollUp = new ExtraAdditionsGroupButton(
                this.leftPos - 22, this.topPos - 22, Component.empty(), button -> this.dawnoftimeextras$scrollUp(),
                ExtraAdditionsCategoryButton.CREATIVE_ICONS, 0, 56));
        this.addRenderableWidget(this.dawnoftimeextras$btnScrollDown = new ExtraAdditionsGroupButton(
                this.leftPos - 22, this.topPos + 120, Component.empty(), button -> this.dawnoftimeextras$scrollDown(),
                ExtraAdditionsCategoryButton.CREATIVE_ICONS, 16, 56));

        for (int i = 0; i < 4; i++) {
            this.dawnoftimeextras$buttons.add(new ExtraAdditionsCategoryButton(
                    this.leftPos - 27, this.topPos + 30 * i, i, categoryButton -> {
                if (!categoryButton.isSelected()) {
                    this.dawnoftimeextras$buttons.get(dawnoftimeextras$selectedCategoryID % 4).setSelected(false);
                    categoryButton.setSelected(true);
                    dawnoftimeextras$selectedCategoryID = categoryButton.getCategoryID();
                    dawnoftimeextras$selectedSubTab = -1;
                    this.dawnoftimeextras$updateSubTabs();
                    this.dawnoftimeextras$updateItems();
                }
            }, () -> dawnoftimeextras$page));
        }
        for (ExtraAdditionsCategoryButton button : this.dawnoftimeextras$buttons) {
            this.addRenderableWidget(button);
        }

        this.dawnoftimeextras$subTabButtons = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            final int subTabIndex = i;
            ExtraAdditionsSubTabButton subTabButton = new ExtraAdditionsSubTabButton(
                    this.leftPos + 156, this.topPos + 4, ExtraAdditionsSubTab.BUILDING, button -> {
                dawnoftimeextras$selectedSubTab = dawnoftimeextras$selectedSubTab == subTabIndex ? -1 : subTabIndex;
                this.dawnoftimeextras$updateSubTabs();
                this.dawnoftimeextras$updateItems();
            });
            this.dawnoftimeextras$subTabButtons.add(subTabButton);
            this.addRenderableWidget(subTabButton);
        }
        this.dawnoftimeextras$updateSubTabs();

        this.dawnoftimeextras$updateCategoryButtons();
        if (this.dawnoftimeextras$tabSelected) {
            this.dawnoftimeextras$updateItems();
            this.dawnoftimeextras$toggleButtons(true);
            this.dawnoftimeextras$buttons.get(dawnoftimeextras$selectedCategoryID % 4).setSelected(true);
        } else {
            this.dawnoftimeextras$toggleButtons(false);
        }
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void dawnoftimeextras$render(GuiGraphics graphics, int mouseX, int mouseY,
                                          float partialTick, CallbackInfo ci) {
        if (!dawnoftimeextras$hasSetItemsYet && this.dawnoftimeextras$tabSelected) {
            this.dawnoftimeextras$updateItems();
            dawnoftimeextras$hasSetItemsYet = true;
        } else if (!this.dawnoftimeextras$tabSelected) {
            dawnoftimeextras$hasSetItemsYet = false;
        }
        this.dawnoftimeextras$toggleButtons(this.dawnoftimeextras$tabSelected);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void dawnoftimeextras$renderHeaders(GuiGraphics graphics, int mouseX, int mouseY,
                                                float partialTick, CallbackInfo ci) {
        if (!this.dawnoftimeextras$tabSelected || this.dawnoftimeextras$headers.isEmpty()) {
            return;
        }
        int extraRows = (this.menu.items.size() + CreativeGrouping.COLUMNS - 1) / CreativeGrouping.COLUMNS - 5;
        int firstRow = Math.max(0, (int) (this.scrollOffs * extraRows + 0.5D));
        for (CreativeGrouping.Header header : this.dawnoftimeextras$headers) {
            int visible = header.row() - firstRow;
            if (visible < 0 || visible >= 5) {
                continue;
            }
            int x = this.leftPos + 9;
            int y = this.topPos + 18 + visible * 18;
            int width = CreativeGrouping.COLUMNS * 18;
            graphics.fill(x - 1, y, x + width + 1, y + 17, 0xFFC6C6C6);
            float available = width - 6.0F;
            float scale = 0.8F;
            String title = header.title();
            int textWidth = this.font.width(title);
            if (textWidth * scale > available) {
                scale = Math.max(0.55F, available / textWidth);
            }
            if (this.font.width(title) * scale > available) {
                title = this.font.plainSubstrByWidth(title, (int) (available / scale));
            }
            graphics.pose().pushPose();
            graphics.pose().translate(x + 2, y + 4, 0.0F);
            graphics.pose().scale(scale, scale, 1.0F);
            graphics.drawString(this.font, title, 0, 0, 0x404040, false);
            graphics.pose().popPose();
            graphics.fill(x + 1, y + 12, x + width - 1, y + 13, 0xFF8B8B8B);
            graphics.fill(x + 1, y + 13, x + width - 1, y + 14, 0xFFFFFFFF);
        }
    }

    @Inject(method = "selectTab", at = @At("HEAD"))
    private void dawnoftimeextras$selectTab(CreativeModeTab tab, CallbackInfo ci) {
        this.dawnoftimeextras$tabSelected = tab == DawnOfTimeExtras.EXTRA_ADDITIONS_TAB;
    }

    @Inject(method = "mouseScrolled", at = @At("HEAD"), cancellable = true)
    private void dawnoftimeextras$mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY,
                                                 CallbackInfoReturnable<Boolean> cir) {
        if (!this.dawnoftimeextras$tabSelected) {
            return;
        }
        int startX = this.leftPos - 32;
        int startY = this.topPos + 10;
        int endY = startY + 112 + 3;
        if (mouseX >= startX && mouseX < this.leftPos && mouseY >= startY && mouseY < endY) {
            if (scrollY > 0.0) {
                this.dawnoftimeextras$scrollUp();
            } else {
                this.dawnoftimeextras$scrollDown();
            }
            cir.setReturnValue(true);
        }
    }

    @Unique
    private void dawnoftimeextras$toggleButtons(boolean val) {
        if (this.dawnoftimeextras$buttons == null) {
            return;
        }
        this.dawnoftimeextras$btnScrollUp.visible = val;
        this.dawnoftimeextras$btnScrollDown.visible = val;
        this.dawnoftimeextras$buttons.forEach(button -> button.visible = val);
        int slots = ExtraAdditionsSubTab.forCategory(
                ExtraAdditionsCategory.values()[dawnoftimeextras$selectedCategoryID]).size();
        for (int i = 0; i < this.dawnoftimeextras$subTabButtons.size(); i++) {
            this.dawnoftimeextras$subTabButtons.get(i).visible = val && i < slots;
        }
    }

    @Unique
    private void dawnoftimeextras$updateCategoryButtons() {
        this.dawnoftimeextras$btnScrollUp.active = dawnoftimeextras$page > 0;
        this.dawnoftimeextras$btnScrollDown.active = dawnoftimeextras$page < this.dawnoftimeextras$maxPage;
        this.dawnoftimeextras$buttons.forEach(button ->
                button.active = button.getCategoryID() < ExtraAdditionsCategory.values().length);
        this.dawnoftimeextras$buttons.get(dawnoftimeextras$selectedCategoryID % 4).setSelected(
                dawnoftimeextras$selectedCategoryID - dawnoftimeextras$page * 4 >= 0
                        && dawnoftimeextras$selectedCategoryID - dawnoftimeextras$page * 4 < 4);
    }

    @Unique
    private void dawnoftimeextras$scrollUp() {
        if (dawnoftimeextras$page > 0) {
            dawnoftimeextras$page--;
            this.dawnoftimeextras$updateCategoryButtons();
        }
    }

    @Unique
    private void dawnoftimeextras$scrollDown() {
        if (dawnoftimeextras$page < this.dawnoftimeextras$maxPage) {
            dawnoftimeextras$page++;
            this.dawnoftimeextras$updateCategoryButtons();
        }
    }

    @Unique
    private void dawnoftimeextras$updateSubTabs() {
        if (this.dawnoftimeextras$subTabButtons == null) {
            return;
        }
        List<ExtraAdditionsSubTab> sets = ExtraAdditionsSubTab.forCategory(
                ExtraAdditionsCategory.values()[dawnoftimeextras$selectedCategoryID]);
        for (int i = 0; i < this.dawnoftimeextras$subTabButtons.size() && i < sets.size(); i++) {
            ExtraAdditionsSubTabButton button = this.dawnoftimeextras$subTabButtons.get(i);
            button.setSubTab(sets.get(i));
            button.setX(this.leftPos + 156 - (sets.size() - 1 - i) * 14);
            button.setSelected(i == dawnoftimeextras$selectedSubTab);
        }
    }

    @Unique
    private void dawnoftimeextras$updateItems() {
        ExtraAdditionsCategory category = ExtraAdditionsCategory.values()[dawnoftimeextras$selectedCategoryID];
        this.menu.items.clear();
        List<ItemStack> collected = new ArrayList<>();
        List<ExtraAdditionsSubTab> sets = ExtraAdditionsSubTab.forCategory(category);
        ExtraAdditionsSubTab subTab = dawnoftimeextras$selectedSubTab >= 0 && dawnoftimeextras$selectedSubTab < sets.size()
                ? sets.get(dawnoftimeextras$selectedSubTab) : null;
        for (Block block : DawnOfTimeExtras.CATEGORY_BLOCKS.get(category)) {
            if (subTab == null || subTab.contains(block)) {
                collected.add(new ItemStack(block));
            }
        }
        if (subTab == null || (category == ExtraAdditionsCategory.PRE_COLOMBIAN && subTab == ExtraAdditionsSubTab.TEMPLATES)) {
            for (Item item : DawnOfTimeExtras.CATEGORY_ITEMS.get(category)) {
                if (DawnOfTimeExtras.DYEABLE_TEMPLATE_ITEMS.contains(item)) {
                    for (net.minecraft.world.item.DyeColor colour : net.minecraft.world.item.DyeColor.values()) {
                        ItemStack stack = new ItemStack(item);
                        stack.set(net.minecraft.core.component.DataComponents.DYED_COLOR,
                                new net.minecraft.world.item.component.DyedItemColor(
                                        colour.getTextureDiffuseColor() & 0xFFFFFF, false));
                        collected.add(stack);
                    }
                } else {
                    collected.add(new ItemStack(item));
                }
            }
        }
        List<CreativeGrouping.Header> headers = new ArrayList<>();
        if (category == ExtraAdditionsCategory.PRE_COLOMBIAN && subTab == ExtraAdditionsSubTab.TEMPLATES) {
            List<ItemStack> grouped = new ArrayList<>();
            String lastKey = null;
            List<String> order = List.of("wave", "round", "spiral", "double_ring", "small_frieze_red", "small_frieze_green", "lattice", "other");
            List<ItemStack> sorted = new ArrayList<>(collected);
            sorted.sort(java.util.Comparator.comparingInt(stack -> {
                String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
                return order.indexOf(path.contains("meander_small_frieze") ? "small_frieze_red"
                        : path.contains("square_wave_small_frieze") ? "small_frieze_green"
                        : path.endsWith("_wave_template") ? "wave"
                        : path.endsWith("_round_template") ? "round"
                        : path.endsWith("_spiral_template") ? "spiral"
                        : path.endsWith("_double_ring_template") ? "double_ring"
                        : path.endsWith("_painted_lattice") ? "lattice" : "other");
            }));
            for (ItemStack stack : sorted) {
                String path = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
                String key = path.contains("meander_small_frieze") ? "small_frieze_red"
                        : path.contains("square_wave_small_frieze") ? "small_frieze_green"
                        : path.endsWith("_wave_template") ? "wave"
                        : path.endsWith("_round_template") ? "round"
                        : path.endsWith("_spiral_template") ? "spiral"
                        : path.endsWith("_double_ring_template") ? "double_ring"
                        : path.endsWith("_painted_lattice") ? "lattice" : "other";
                if (!key.equals(lastKey)) {
                    while (grouped.size() % CreativeGrouping.COLUMNS != 0) {
                        grouped.add(ItemStack.EMPTY);
                    }
                    headers.add(new CreativeGrouping.Header(grouped.size() / CreativeGrouping.COLUMNS,
                            Component.translatable("creative.dotea.group." + key).getString()));
                    for (int i = 0; i < CreativeGrouping.COLUMNS; i++) {
                        grouped.add(ItemStack.EMPTY);
                    }
                    lastKey = key;
                }
                grouped.add(stack);
            }
            collected = grouped;
        }
        this.menu.items.addAll(collected);
        this.dawnoftimeextras$headers = headers;
        this.scrollOffs = 0.0F;
        this.menu.scrollTo(0.0F);
    }
}

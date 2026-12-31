package com.zou.altbingo.bingo;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;


public final class BingoCard {
    private static final String TAG_TYPE = "type";
    private static final String TAG_TARGET = "target";
    private static final String TAG_COMPLETED = "completed";
    private static final String TAG_AUTO = "auto";

    private final BingoCardType type;
    private final ResourceLocation target;
    private boolean completed;
    private final boolean autoCompleted;

    public BingoCard(BingoCardType type, ResourceLocation target, boolean completed, boolean autoCompleted) {
        this.type = type;
        this.target = target;
        this.completed = completed;
        this.autoCompleted = autoCompleted;
    }

    public BingoCardType type() {
        return this.type;
    }

    public ResourceLocation target() {
        return this.target;
    }

    public boolean isCompleted() {
        return this.completed;
    }

    public boolean isAutoCompleted() {
        return this.autoCompleted;
    }

    public boolean complete() {
        if (this.completed) {
            return false;
        }
        this.completed = true;
        return true;
    }

    public Component displayName() {
        return switch (this.type) {
            case ITEM -> BuiltInRegistries.ITEM.get(this.target).getDescription();
            case MOB_KILL -> Component.translatable(
                    "entity." + this.target.getNamespace() + "." + this.target.getPath());
            case ADVANCEMENT -> Component.translatable(this.target.getNamespace().equals("minecraft")
                    ? "advancements." + this.target.getPath().replace('/', '.') + ".title"
                    : "advancement." + this.target.getNamespace() + "." + this.target.getPath());
        };
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString(TAG_TYPE, this.type.getSerializedName());
        tag.putString(TAG_TARGET, this.target.toString());
        tag.putBoolean(TAG_COMPLETED, this.completed);
        tag.putBoolean(TAG_AUTO, this.autoCompleted);
        return tag;
    }

    public static BingoCard fromTag(CompoundTag tag) {
        BingoCardType type = BingoCardType.byName(tag.getString(TAG_TYPE));
        ResourceLocation target = ResourceLocation.tryParse(tag.getString(TAG_TARGET));
        if (target == null) {
            target = ResourceLocation.fromNamespaceAndPath("minecraft", "air");
        }
        return new BingoCard(type, target, tag.getBoolean(TAG_COMPLETED), tag.getBoolean(TAG_AUTO));
    }
}

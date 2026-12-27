package com.zou.altbingo.bingo;

import net.minecraft.util.StringRepresentable;

public enum BingoCardType implements StringRepresentable {
    MOB_KILL("mob_kill", "bingo.subtitle.mob"),
    ITEM("item", "bingo.subtitle.item"),
    ADVANCEMENT("advancement", "bingo.subtitle.advancement");

    private final String name;
    private final String langKey;

    BingoCardType(String name, String langKey) {
        this.name = name;
        this.langKey = langKey;
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }

    public String langKey() {
        return this.langKey;
    }

    public static BingoCardType byName(String name) {
        for (BingoCardType type : values()) {
            if (type.name.equals(name)) {
                return type;
            }
        }
        return ITEM;
    }
}

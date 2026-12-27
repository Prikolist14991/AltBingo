package com.zou.altbingo.network;

import com.zou.altbingo.AltBingo;
import com.zou.altbingo.worldgen.BingoWorldConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

public final class BingoPayloads {
    private static final String PROTOCOL = "1";
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            ResourceLocation.fromNamespaceAndPath(AltBingo.MODID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );
    private static boolean registered;

    private BingoPayloads() {
    }

    public static synchronized void register() {
        if (registered) {
            return;
        }
        CHANNEL.registerMessage(0, ClientHello.class, BingoPayloads::encodeHello, BingoPayloads::decodeHello,
                BingoPayloads::handleHello, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(1, ChooseTheme.class, BingoPayloads::encodeTheme, BingoPayloads::decodeTheme,
                BingoPayloads::handleChooseTheme, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(2, RequestState.class, (message, buffer) -> { }, buffer -> new RequestState(),
                BingoPayloads::handleRequestState, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(3, StateSync.class, BingoPayloads::encodeState, BingoPayloads::decodeState,
                BingoPayloads::handleStateSync, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        registered = true;
    }

    public static void sendHello(BingoWorldConfig config) {
        CHANNEL.sendToServer(new ClientHello(config.boardSize(), config.bingoCount(), config.rewardFile()));
    }

    public static void chooseTheme(String themeId) {
        CHANNEL.sendToServer(new ChooseTheme(themeId));
    }

    public static void requestState() {
        CHANNEL.sendToServer(new RequestState());
    }

    public static void sendState(ServerPlayer player, CompoundTag state) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new StateSync(state.copy()));
    }

    private static void encodeHello(ClientHello message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.boardSize());
        buffer.writeVarInt(message.bingoCount());
        buffer.writeUtf(message.rewardFile(), 64);
    }

    private static ClientHello decodeHello(FriendlyByteBuf buffer) {
        return new ClientHello(buffer.readVarInt(), buffer.readVarInt(), buffer.readUtf(64));
    }

    private static void encodeTheme(ChooseTheme message, FriendlyByteBuf buffer) {
        buffer.writeUtf(message.themeId(), 64);
    }

    private static ChooseTheme decodeTheme(FriendlyByteBuf buffer) {
        return new ChooseTheme(buffer.readUtf(64));
    }

    private static void encodeState(StateSync message, FriendlyByteBuf buffer) {
        buffer.writeNbt(message.state());
    }

    private static StateSync decodeState(FriendlyByteBuf buffer) {
        CompoundTag tag = buffer.readNbt();
        return new StateSync(tag == null ? new CompoundTag() : tag);
    }

    private static void handleHello(ClientHello message, Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
        var context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                BingoGameService.onClientHello(player,
                        new BingoWorldConfig(message.boardSize(), message.bingoCount(), message.rewardFile()));
            }
        });
        context.setPacketHandled(true);
    }

    private static void handleChooseTheme(ChooseTheme message,
                                          Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
        var context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                BingoGameService.chooseTheme(player, message.themeId());
            }
        });
        context.setPacketHandled(true);
    }

    private static void handleRequestState(RequestState message,
                                           Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
        var context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                BingoGameService.sync(player);
            }
        });
        context.setPacketHandled(true);
    }

    private static void handleStateSync(StateSync message,
                                        Supplier<net.minecraftforge.network.NetworkEvent.Context> contextSupplier) {
        var context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> com.zou.altbingo.client.BingoClientEvents.receiveState(message.state())));
        context.setPacketHandled(true);
    }

    private record ClientHello(int boardSize, int bingoCount, String rewardFile) {
    }

    private record ChooseTheme(String themeId) {
    }

    private record RequestState() {
    }

    private record StateSync(CompoundTag state) {
    }
}

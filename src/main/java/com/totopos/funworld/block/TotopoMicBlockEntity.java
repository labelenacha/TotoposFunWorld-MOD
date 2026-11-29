package com.totopos.funworld.block;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;

import javax.annotation.Nullable;

import com.totopos.funworld.Config;
import com.totopos.funworld.entity.Totopo;
import com.totopos.funworld.registry.ModBlocks;
import com.totopos.funworld.song.CoverVuelvo;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * El estado del totopo mic.
 * <ul>
 *   <li>Servidor: qué totopo lo ocupa (o va hacia él: {@link #reserve}), si suena la canción, quién baila y
 *       en qué hueco del corro, y la felicidad que reparte (+1 cada {@code mic.happinessIntervalTicks} al que
 *       canta y a los que ya bailan). La canción se acaba cuando todos ellos tienen la felicidad al máximo;
 *       si termina antes, vuelve a empezar.</li>
 *   <li>Cliente: solo sabe si suena y el número de canción ({@code songId}, sube con cada (re)inicio). Al ver
 *       una canción nueva arranca el sonido ({@link #songStartedHook}) y cuenta sus propios ticks desde ese
 *       momento: con ese reloj los que bailan pisan al ritmo del bombo que está oyendo ese jugador.</li>
 * </ul>
 * El estado de la canción no se guarda: al recargar el mundo el micrófono queda libre y el totopo vuelve a él.
 */
public class TotopoMicBlockEntity extends BlockEntity {
    /** Distancia (bloques) del centro del micrófono al centro del totopo que canta: así el pico queda en el micrófono. */
    public static final double SINGER_DISTANCE = 1.85;
    /** Separación (bloques) entre totopos del corro, y entre un anillo del corro y el siguiente. */
    public static final double DANCE_SPACING = 1.7;
    /** Hueco del corro delante del que canta (hacia el micrófono): ±60° sin bailarines. */
    private static final double DANCE_GAP = Math.toRadians(60.0);
    /** Ticks que un totopo puede tener reservado el micrófono sin llegar a cantar. */
    private static final int RESERVE_TIMEOUT = 1200;

    /** Servidor: micrófonos cargados en cada mundo, para buscarlos sin recorrer bloques. */
    private static final Map<Level, Set<BlockPos>> LOADED = new WeakHashMap<>();
    /** Cliente: lo llama el cliente al empezar una canción (arranca el sonido). Lo pone TotoposClient. */
    public static Consumer<TotopoMicBlockEntity> songStartedHook = mic -> {};

    @Nullable
    private UUID singer;
    private int reservedTicks;
    private boolean playing;
    private int songId;
    /** Servidor: ticks desde que empezó la canción. Cliente: ticks desde que este cliente la empezó a oír. */
    private int songTicks;
    private int happinessTimer;
    /** Bailarines por hueco del corro (null = hueco libre). */
    private final List<UUID> dancers = new ArrayList<>();
    /** Cliente: canción que está sonando en este cliente (-1 = ninguna). */
    private int clientSongId = -1;

    public TotopoMicBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.TOTOPO_MIC_ENTITY.get(), pos, state);
    }

    // ---------------------------------------------------------------- búsqueda

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level != null && !this.level.isClientSide) {
            LOADED.computeIfAbsent(this.level, l -> new HashSet<>()).add(this.worldPosition.immutable());
        }
    }

    @Override
    public void setRemoved() {
        if (this.level != null && !this.level.isClientSide) {
            Set<BlockPos> loaded = LOADED.get(this.level);
            if (loaded != null) {
                loaded.remove(this.worldPosition);
            }
            this.playing = false;
            this.singer = null;
            this.dancers.clear();
        }
        super.setRemoved();
    }

    /** Servidor: micrófonos cargados a {@code radius} bloques o menos de {@code from}, del más cercano al más lejano. */
    public static List<TotopoMicBlockEntity> findNear(Level level, Vec3 from, double radius) {
        List<TotopoMicBlockEntity> found = new ArrayList<>();
        Set<BlockPos> loaded = LOADED.get(level);
        if (loaded == null) {
            return found;
        }
        for (BlockPos pos : loaded) {
            if (Vec3.atBottomCenterOf(pos).distanceToSqr(from) <= radius * radius
                    && level.isLoaded(pos) && level.getBlockEntity(pos) instanceof TotopoMicBlockEntity mic && !mic.isRemoved()) {
                found.add(mic);
            }
        }
        found.sort((a, b) -> Double.compare(a.center().distanceToSqr(from), b.center().distanceToSqr(from)));
        return found;
    }

    // ---------------------------------------------------------------- geometría

    public Direction facing() {
        return this.getBlockState().getValue(TotopoMicBlock.FACING);
    }

    /** Centro de la base del micrófono. */
    public Vec3 center() {
        return Vec3.atBottomCenterOf(this.worldPosition);
    }

    /** Altura de la cabeza del micrófono (para que el que canta la mire). */
    public Vec3 head() {
        return this.center().add(0.0, 1.05, 0.0);
    }

    /** Donde se pone el que canta: delante del micrófono, hacia donde se inclina. */
    public Vec3 singerSpot() {
        Direction f = this.facing();
        return this.center().add(f.getStepX() * SINGER_DISTANCE, 0.0, f.getStepZ() * SINGER_DISTANCE);
    }

    /**
     * Hueco {@code slot} del corro alrededor del que canta: anillos a {@code mic.danceRadius}, +1,7, +3,4...
     * bloques, con los totopos a 1,7 bloques entre sí y sin nadie entre el que canta y el micrófono. El hueco
     * 0 queda detrás del que canta y los siguientes se reparten a un lado y a otro.
     */
    public Vec3 danceSpot(int slot) {
        return danceSpot(this.singerSpot(), this.center(), slot, Config.MIC_DANCE_RADIUS.get());
    }

    public static Vec3 danceSpot(Vec3 singer, Vec3 mic, int slot, double radius) {
        double towardMic = Math.atan2(mic.z - singer.z, mic.x - singer.x);
        double halfArc = Math.PI - DANCE_GAP;
        int s = slot;
        for (int ring = 0; ; ring++) {
            double r = radius + ring * DANCE_SPACING;
            double step = DANCE_SPACING / r;
            int perSide = (int) Math.floor(halfArc / step);
            int count = 1 + 2 * perSide;
            if (s < count) {
                int k = (s + 1) / 2;
                double offset = (s % 2 == 1 ? 1 : -1) * k * step;
                double angle = towardMic + Math.PI + offset;
                return singer.add(Math.cos(angle) * r, 0.0, Math.sin(angle) * r);
            }
            s -= count;
        }
    }

    // ---------------------------------------------------------------- quién canta

    public boolean isPlaying() {
        return this.playing;
    }

    public boolean isSinger(Totopo totopo) {
        return totopo.getUUID().equals(this.singer);
    }

    /** Nadie lo ocupa (o ya lo tiene reservado este totopo) y no suena nada. */
    public boolean isFreeFor(Totopo totopo) {
        return !this.playing && (this.singer == null || this.isSinger(totopo));
    }

    /** El totopo va hacia el micrófono: nadie más lo puede ocupar mientras tanto. */
    public boolean reserve(Totopo totopo) {
        if (!this.isFreeFor(totopo)) {
            return false;
        }
        this.singer = totopo.getUUID();
        this.reservedTicks = 0;
        return true;
    }

    /** El totopo deja el micrófono (si cantaba, la canción se para). */
    public void release(Totopo totopo) {
        if (this.isSinger(totopo)) {
            this.singer = null;
            if (this.playing) {
                this.stopSong();
            }
        }
    }

    /** El totopo que lo tenía reservado llegó: empieza la canción. */
    public void startSong(Totopo totopo) {
        if (!this.isSinger(totopo) || this.playing) {
            return;
        }
        this.playing = true;
        this.songId++;
        this.songTicks = 0;
        this.happinessTimer = 0;
        this.dancers.clear();
        this.sync();
    }

    public void stopSong() {
        this.playing = false;
        this.dancers.clear();
        this.sync();
    }

    // ---------------------------------------------------------------- corro

    /** Un totopo se une al baile: devuelve su hueco del corro (el primero libre). */
    public int joinDance(Totopo totopo) {
        int existing = this.dancers.indexOf(totopo.getUUID());
        if (existing >= 0) {
            return existing;
        }
        int free = this.dancers.indexOf(null);
        if (free >= 0) {
            this.dancers.set(free, totopo.getUUID());
            return free;
        }
        this.dancers.add(totopo.getUUID());
        return this.dancers.size() - 1;
    }

    public void leaveDance(Totopo totopo) {
        int i = this.dancers.indexOf(totopo.getUUID());
        if (i >= 0) {
            this.dancers.set(i, null);
        }
    }

    /** Los que ya están bailando en su hueco (no los que todavía van de camino). */
    public List<Totopo> activeDancers() {
        List<Totopo> list = new ArrayList<>();
        for (UUID id : this.dancers) {
            if (id != null && this.entity(id) instanceof Totopo t && t.isAlive()
                    && t.getMicRole() == Totopo.MicRole.DANCING && this.worldPosition.equals(t.getMicPos())) {
                list.add(t);
            }
        }
        return list;
    }

    @Nullable
    private Entity entity(UUID id) {
        return this.level instanceof ServerLevel server ? server.getEntity(id) : null;
    }

    @Nullable
    public Totopo singerEntity() {
        return this.singer != null && this.entity(this.singer) instanceof Totopo t ? t : null;
    }

    // ---------------------------------------------------------------- tick

    public static void serverTick(Level level, BlockPos pos, BlockState state, TotopoMicBlockEntity mic) {
        if (mic.singer == null) {
            return;
        }
        Totopo singer = mic.singerEntity();
        if (singer == null || !singer.isAlive() || !pos.equals(singer.getMicPos())) {
            // Se fue, murió o dejó de ir hacia aquí.
            mic.singer = null;
            if (mic.playing) {
                mic.stopSong();
            }
            return;
        }
        if (!mic.playing) {
            if (++mic.reservedTicks > RESERVE_TIMEOUT) {
                mic.singer = null;
            }
            return;
        }
        if (++mic.songTicks >= CoverVuelvo.LENGTH_TICKS) {
            // Acabó la canción sin que todos estén felices: otra vez desde el principio.
            mic.songId++;
            mic.songTicks = 0;
            mic.sync();
        }
        if (++mic.happinessTimer >= Config.MIC_HAPPINESS_INTERVAL.get()) {
            mic.happinessTimer = 0;
            mic.giveHappiness();
        }
        if (mic.everyoneIsHappy()) {
            mic.stopSong();
        }
    }

    /** +1 de felicidad al que canta y a todos los que ya bailan. */
    public void giveHappiness() {
        Totopo singer = this.singerEntity();
        if (singer != null) {
            singer.addHappiness(1);
        }
        for (Totopo dancer : this.activeDancers()) {
            dancer.addHappiness(1);
        }
    }

    /** El que canta y los que bailan tienen la felicidad al máximo. */
    private boolean everyoneIsHappy() {
        Totopo singer = this.singerEntity();
        if (singer == null || singer.getHappiness() < Totopo.MAX_HAPPINESS) {
            return false;
        }
        for (Totopo dancer : this.activeDancers()) {
            if (dancer.getHappiness() < Totopo.MAX_HAPPINESS) {
                return false;
            }
        }
        return true;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TotopoMicBlockEntity mic) {
        if (mic.playing) {
            if (mic.clientSongId != mic.songId) {
                mic.clientSongId = mic.songId;
                mic.songTicks = 0;
                songStartedHook.accept(mic);
            } else {
                mic.songTicks++;
            }
        } else {
            mic.clientSongId = -1;
        }
    }

    // ---------------------------------------------------------------- cliente

    /** Cliente: número de la canción que suena en este cliente (-1 = ninguna). */
    public int getClientSongId() {
        return this.clientSongId;
    }

    /** Cliente: segundos de canción que lleva oídos este cliente (negativo si no suena nada). */
    public float getClientSongSeconds(float partialTick) {
        return this.clientSongId < 0 ? -1.0F : (this.songTicks + partialTick) / 20.0F;
    }

    // ---------------------------------------------------------------- sincronización

    private void sync() {
        this.setChanged();
        if (this.level != null && !this.level.isClientSide) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Playing", this.playing);
        tag.putInt("SongId", this.songId);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** Solo llega al cliente, con {@link #getUpdateTag} (el estado de la canción no se guarda en disco). */
    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("SongId")) {
            this.playing = tag.getBoolean("Playing");
            this.songId = tag.getInt("SongId");
        }
    }
}

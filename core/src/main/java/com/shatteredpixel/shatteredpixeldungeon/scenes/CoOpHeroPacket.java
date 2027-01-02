package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.NetPacket;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Comrade;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.watabou.utils.Bundle;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

/** Carries a full hero snapshot or an updated backpack over the co-op stream. */
public final class CoOpHeroPacket implements NetPacket {

    public static final byte HERO_SNAPSHOT = 1;
    public static final byte BACKPACK_UPDATE = 2;

    private static final int MAX_PAYLOAD_BYTES = 16 * 1024 * 1024;

    private final byte mode;
    private final byte[] payload;

    private CoOpHeroPacket(byte mode, byte[] payload) {
        this.mode = mode;
        this.payload = payload;
    }

    public static CoOpHeroPacket heroSnapshot(Hero hero) {
        if (hero == null) {
            throw new IllegalArgumentException("Cannot sync a null hero.");
        }
        Bundle bundle = new Bundle();
        hero.storeInBundle(bundle);
        return new CoOpHeroPacket(HERO_SNAPSHOT, serialize(bundle));
    }

    public static CoOpHeroPacket backpackUpdate(Hero hero) {
        if (hero == null || hero.belongings == null
                || hero.belongings.backpack == null) {
            throw new IllegalArgumentException("Cannot sync an empty backpack.");
        }
        Bundle bundle = new Bundle();
        hero.belongings.backpack.storeInBundle(bundle);
        return new CoOpHeroPacket(BACKPACK_UPDATE, serialize(bundle));
    }

    private static byte[] serialize(Bundle bundle) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        if (!Bundle.write(bundle, output, false)) {
            throw new IllegalStateException("Could not serialize co-op hero data.");
        }
        byte[] bytes = output.toByteArray();
        if (bytes.length == 0 || bytes.length > MAX_PAYLOAD_BYTES) {
            throw new IllegalStateException("Co-op hero data exceeds the packet size limit.");
        }
        return bytes;
    }

    @Override
    public byte getType() {
        return TYPE_COOP_HERO_SYNC;
    }

    @Override
    public void writeTo(DataOutputStream out) throws IOException {
        out.writeByte(mode);
        out.writeInt(payload.length);
        out.write(payload);
    }

    public static CoOpHeroPacket readFrom(DataInputStream in) throws IOException {
        byte mode = in.readByte();
        if (mode != HERO_SNAPSHOT && mode != BACKPACK_UPDATE) {
            throw new IOException("Unknown co-op hero packet mode: " + mode);
        }

        int length = in.readInt();
        if (length < 1 || length > MAX_PAYLOAD_BYTES) {
            throw new IOException("Invalid co-op hero packet size: " + length);
        }

        byte[] payload = new byte[length];
        in.readFully(payload);
        return new CoOpHeroPacket(mode, payload);
    }

    public byte mode() {
        return mode;
    }

    static String fingerprint(Item item) {
        Bundle bundle = new Bundle();
        item.storeInBundle(bundle);
        return bundle.toString();
    }

    public void restoreHero(Comrade comrade) throws IOException {
        if (mode != HERO_SNAPSHOT) {
            throw new IllegalStateException("Packet does not contain a hero snapshot.");
        }
        comrade.restoreFromBundle(readBundle());
    }

    public void restoreBackpack(Hero hero) throws IOException {
        if (mode != BACKPACK_UPDATE) {
            throw new IllegalStateException("Packet does not contain a backpack update.");
        }
        hero.belongings.backpack.clear();
        hero.belongings.backpack.restoreFromBundle(readBundle());
    }

    private Bundle readBundle() throws IOException {
        return Bundle.read(new ByteArrayInputStream(payload));
    }
}

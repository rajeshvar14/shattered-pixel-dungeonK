package com.shatteredpixel.shatteredpixeldungeon;
import java.io.DataOutputStream;
import java.io.IOException;

public interface NetPacket {
    byte TYPE_HERO_SYNC = 1;
    byte TYPE_MOB_SYNC       = 2;
    byte TYPE_LEVEL_SYNC =3;
    byte TYPE_COOP_HERO_SYNC = 4;
    // Easy to expand later:
    // byte TYPE_HERO_MOVE   = 3;

    byte getType();
    void writeTo(DataOutputStream out) throws IOException;
}

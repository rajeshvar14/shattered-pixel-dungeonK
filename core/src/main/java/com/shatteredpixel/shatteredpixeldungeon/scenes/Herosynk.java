package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.NetPacket;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class Herosynk implements NetPacket
  {
    
    //byte[] k1;
    int pos;
    int hp;
    boolean[] fow= new boolean [Dungeon.level.heroFOV.length];
    public Herosynk(int kpos, int khp , boolean[] fov)
    {
      this.pos=kpos;
      this.hp=khp;
      this.fow = fov.clone();
     // out.writeByte(FRAME_STATE);
      // out.writeInt(payload.length);
      //if(payload!=null)
      
      //  k1=payload;
      
        //  out.flush();
    }
    @Override
    public byte getType(){
        return TYPE_HERO_SYNC;
    }
    @Override
    public void writeTo(DataOutputStream out) throws IOException
    {
    //  out.writeInt(pos);
        out.writeInt(pos);
        out.writeInt(hp);
      out.writeInt(fow.length);
      for(boolean value : fow){
      out.writeBoolean(value);
      }
      out.flush();
  //    out.write(k1);
    }
    public static Herosynk readFrom(DataInputStream in) throws IOException
    {
      int pos = in.readInt();
      int hp = in.readInt();
      
int length = in.readInt();               // 1. Read the length first
boolean[] receivedfov = new boolean[length];

for (int i = 0; i < length; i++) {
    receivedfov[i] = in.readBoolean();  // 2. Read each boolean
}
      
      
      return new Herosynk(pos,hp,receivedfov);
    }
  }

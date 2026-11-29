package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.NetPacket;


import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class Herosynk implements NetPacket
  {
    
    //byte[] k1;
    int pos;
    int hp;
    public herodata(int kpos, int khp)
    {
      this.pos=kpos;
      this.hp=khp;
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
  //    out.write(k1);
    }
    public static Herosynk readfrom(DataInputStream in)
    {
      int pos = in.readInt();
      int hp = in.readInt();
      return new Herosynk(pos,hp);
    }
  }

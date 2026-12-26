package com.shatteredpixel.shatteredpixeldungeon.scenes;
import com.shatteredpixel.shatteredpixeldungeon.NetPacket;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;

public class levelsynk implements NetPacket
  {
    int klen= 0;
    byte[] k1;
    public levelsynk(byte[] ktemp)
    {
      klen = ktemp.length;
      k1 = new byte [klen];
      k1=ktemp.clone();
     // out.writeByte(FRAME_STATE);
      // out.writeInt(payload.length);
      //if(payload!=null)
      
      //  k1=payload;
      
        //  out.flush();
    }
    @Override
    public byte getType(){
        return TYPE_LEVEL_SYNC;
    }
    @Override
    public void writeTo(DataOutputStream out) throws IOException
    {
    //  out.writeInt(pos);
        out.writeInt(klen);
        out.write(k1);
      out.flush();
  //    out.write(k1);
    }
    public static levelsynk readFrom(DataInputStream in) throws IOException
    {
      int rlen = in.readInt();
      byte[] k4= new byte[rlen];
      in.readFully(k4);

      
      
      return new levelsynk(k4);
    }
      }

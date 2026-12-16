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
    public levelsynk(byte[] k2)
    {
      klen = k2.length;
      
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
        out.write(k2);
  //    out.write(k1);
    }
    public static levelsynk readFrom(DataInputStream in) throws IOException
    {
      int rlen = in.readInt();
      byte[] k3= new byte[rlen];
      in.readfully(k3);

      
      
      return new levelsynk(pos,hp,receivedfov);
    }
      }

/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;
import com.shatteredpixel.shatteredpixeldungeon.NetworkManager;
import com.shatteredpixel.shatteredpixeldungeon.LanStreamDispatcher;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.abilities.Ratmogrify;
import com.shatteredpixel.shatteredpixeldungeon.sprites.RatSprite;
import com.watabou.utils.Bundle;
import com.watabou.utils.Random;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
public class Rat extends Mob {

	{
		spriteClass = RatSprite.class;
		
		HP = HT = 8;
		defenseSkill = 2;

		maxLvl = 5;
	}
 public int synkid=-1;
	@Override
	protected boolean act() {
		boolean k2 = true;
		int kid = this.synkid;
	//	String state;
		
		if (alignment != Alignment.ALLY
				&& Dungeon.level.heroFOV[pos]
				&& Dungeon.hero.armorAbility instanceof Ratmogrify){
			alignment = Alignment.NEUTRAL;
			if (enemy == Dungeon.hero) enemy = null;
	//		if (state == SLEEPING) state = WANDERING;
		}
		k2 = super.act();
/*
if (state == SLEEPING) {
			//bundle.put( STATE, Sleeping.TAG );
	state="sleeping";
		} else if (state == WANDERING) {
	state="wandering";
			//bundle.put( STATE, Wandering.TAG );
		} else if (state == INVESTIGATING) {
	state="investigating";
			//bundle.put( STATE, Investigating.TAG );
		} else if (state == HUNTING) {
	state="hunting";
		//	bundle.put( STATE, Hunting.TAG );
		} else if (state == FLEEING) {
	state="fleeing";
			//bundle.put( STATE, Fleeing.TAG );
		} else if (state == PASSIVE) {
	state="passive";
		//	bundle.put( STATE, Passive.TAG );
}*/
		
		MobSyncPacket k3 = new MobSyncPacket (kid, this.pos,this.HP);
		if (kid>0 && NetworkManager.isConnected()) {
    NetworkManager.getDispatcher().send(k3);
			GLog.h("rat id%d" ,kid);
		}
		
		return k2;
	}

	@Override
	public int damageRoll() {
		return Random.NormalIntRange( 1, 4 );
	}
	
	@Override
	public int attackSkill( Char target ) {
		return 8;
	}
	
	@Override
	public int drRoll() {
		return super.drRoll() + Random.NormalIntRange(0, 1);
	}

	private static final String RAT_ALLY = "rat_ally";

	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		if (alignment == Alignment.ALLY) bundle.put(RAT_ALLY, true);
	}

	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		if (bundle.contains(RAT_ALLY)) alignment = Alignment.ALLY;
	}
}

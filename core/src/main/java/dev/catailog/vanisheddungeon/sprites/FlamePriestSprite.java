/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2026 Evan Debenham
 *
 * Vanished Dungeon
 * Copyright (C) 2026 Catailog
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

package dev.catailog.vanisheddungeon.sprites;

import dev.catailog.vanisheddungeon.Assets;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.actors.Char;
import dev.catailog.vanisheddungeon.actors.mobs.FlamePriest;
import dev.catailog.vanisheddungeon.effects.CellEmitter;
import dev.catailog.vanisheddungeon.effects.particles.FlameParticle;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;

public class FlamePriestSprite extends MobSprite {

	private Animation charging;
	private Emitter summoningFlames;

	public FlamePriestSprite(){
		this( Assets.Sprites.FLAME_PRIEST );
	}

	protected FlamePriestSprite( String asset ){
		super();

		texture( asset );
		TextureFilm film = new TextureFilm( texture, 16, 16 );

		idle = new Animation( 1, true );
		idle.frames( film, 0 );

		run = new Animation( 6, true );
		run.frames( film, 1, 2, 3, 4 );

		zap = new Animation( 10, false );
		zap.frames( film, 5, 6, 7, 8 );

		charging = new Animation( 5, true );
		charging.frames( film, 7, 8 );

		die = new Animation( 10, false );
		die.frames( film, 9, 10, 11, 12 );

		attack = zap.clone();

		idle();
	}

	@Override
	public void link(Char ch) {
		super.link(ch);
		if (ch instanceof FlamePriest && ((FlamePriest) ch).summoning){
			zap(((FlamePriest) ch).summoningPos);
		}
	}

	@Override
	public void update() {
		super.update();
		if (summoningFlames != null && ((FlamePriest) ch).summoningPos != -1){
			summoningFlames.visible = Dungeon.level.heroFOV[((FlamePriest) ch).summoningPos];
		}
	}

	@Override
	public void die() {
		super.die();
		cancelSummoning();
	}

	@Override
	public void kill() {
		super.kill();
		cancelSummoning();
	}

	public void cancelSummoning(){
		if (summoningFlames != null){
			summoningFlames.on = false;
			summoningFlames = null;
		}
	}

	public void finishSummoning(){
		if (summoningFlames != null) {
			if (summoningFlames.visible) {
				Sample.INSTANCE.play(Assets.Sounds.BURNING);
				summoningFlames.burst(FlameParticle.FACTORY, 6);
			} else {
				summoningFlames.on = false;
			}
			summoningFlames = null;
		}
		idle();
	}

	public void charge(){
		play(charging);
	}

	@Override
	public void zap(int cell) {
		super.zap(cell);
		if (ch instanceof FlamePriest && ((FlamePriest) ch).summoning){
			if (summoningFlames != null){
				summoningFlames.on = false;
			}
			summoningFlames = CellEmitter.get(((FlamePriest) ch).summoningPos);
			summoningFlames.pour(FlameParticle.FACTORY, 0.2f);
			summoningFlames.visible = Dungeon.level.heroFOV[((FlamePriest) ch).summoningPos];
			if (visible || summoningFlames.visible ) Sample.INSTANCE.play( Assets.Sounds.CHARGEUP, 1f, 0.8f );
		}
	}

	@Override
	public void onComplete(Animation anim) {
		super.onComplete(anim);
		if (anim == zap){
			if (ch instanceof FlamePriest){
				if (((FlamePriest) ch).summoning){
					charge();
				} else {
					((FlamePriest)ch).onZapComplete();
					idle();
				}
			} else {
				idle();
			}
		}
	}
}

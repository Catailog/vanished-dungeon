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

package dev.catailog.vanisheddungeon.levels;

import dev.catailog.vanisheddungeon.Challenges;
import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.TestMode;
import dev.catailog.vanisheddungeon.actors.hero.Hero;
import dev.catailog.vanisheddungeon.items.Item;
import dev.catailog.vanisheddungeon.utils.DungeonSeed;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.utils.BufferUtils;
import com.watabou.noosa.Game;
import com.watabou.utils.DeviceCompat;

import java.nio.IntBuffer;
import java.util.Locale;

public final class LevelGenReport {

	private LevelGenReport(){}

	public static final String SUBJECT_TAG = "[VD][Bug]";

	private static final int STACK_LINES = 12;

	public static String subject(){
		return SUBJECT_TAG + " LevelGen aborted";
	}

	public static String full(LevelGenAbortedException e, boolean includeDevice){
		StringBuilder b = new StringBuilder();
		b.append("== Vanished Dungeon level generation failure ==\n\n");

		b.append("version: ").append(Game.version).append(" (").append(Game.versionCode).append(")\n");
		b.append("platform: ").append(platform()).append('\n');
		if (TestMode.ENABLED) b.append("test mode: ENABLED\n");
		if (includeDevice){
			b.append('\n').append("-- device details (opt-in) --\n").append(deviceDetails());
		}
		b.append('\n');

		b.append("seed code: ").append(DungeonSeed.convertToCode(e.seed)).append('\n');
		b.append("seed raw: ").append(e.seed).append('\n');
		b.append("depth: ").append(e.depth).append("   branch: ").append(e.branch).append('\n');
		b.append("level class: ").append(e.levelClass).append('\n');
		b.append("feeling: ").append(e.feeling).append('\n');
		b.append("challenges: ").append(challenges()).append('\n');
		b.append("active levelgen mods: (none)\n");
		b.append('\n');

		Hero h = Dungeon.hero;
		if (h != null){
			b.append("hero: ").append(h.heroClass.name())
					.append("  lvl ").append(h.lvl)
					.append("  HP ").append(h.HP).append('/').append(h.HT).append('\n');
			b.append("inventory:\n");
			for (Item i : h.belongings){
				b.append("  - ").append(itemLine(i)).append('\n');
			}
			b.append('\n');
		}

		b.append("stack (top ").append(STACK_LINES).append("):\n");
		StackTraceElement[] st = e.getStackTrace();
		for (int i = 0; i < Math.min(STACK_LINES, st.length); i++){
			b.append("  ").append(st[i]).append('\n');
		}

		return b.toString();
	}

	public static String platform(){
		if (DeviceCompat.isAndroid()) return "Android";
		if (DeviceCompat.isiOS())     return "iOS";
		if (DeviceCompat.isDesktop()) return "Desktop";
		return "unknown";
	}

	public static String deviceDetails(){
		StringBuilder b = new StringBuilder();
		b.append("os: ").append(System.getProperty("os.name"))
				.append(' ').append(System.getProperty("os.version"))
				.append(" (").append(System.getProperty("os.arch")).append(")\n");
		b.append("platform version: ").append(DeviceCompat.getPlatformVersion()).append('\n');
		b.append("model: ").append(Game.platform.deviceModel()).append('\n');
		b.append("cpus: ").append(Runtime.getRuntime().availableProcessors()).append('\n');
		b.append("max memory: ").append(Runtime.getRuntime().maxMemory() / (1024 * 1024)).append(" MB\n");
		b.append("display: ").append(Gdx.graphics.getBackBufferWidth())
				.append('x').append(Gdx.graphics.getBackBufferHeight()).append('\n');
		b.append("graphics: ").append(Gdx.gl.glGetString(GL20.GL_RENDERER))
				.append(", ").append(Gdx.gl.glGetString(GL20.GL_VERSION)).append('\n');
		IntBuffer maxTexture = BufferUtils.newIntBuffer(16);
		Gdx.gl.glGetIntegerv(GL20.GL_MAX_TEXTURE_SIZE, maxTexture);
		b.append("max texture size: ").append(maxTexture.get(0)).append('\n');
		b.append("locale: ").append(Locale.getDefault()).append('\n');
		return b.toString();
	}

	public static String challenges(){
		int mask = Dungeon.challenges;
		if (mask == 0) return "none";
		StringBuilder b = new StringBuilder();
		for (int i = 0; i < Challenges.MASKS.length; i++){
			if ((mask & Challenges.MASKS[i]) != 0){
				if (b.length() > 0) b.append(", ");
				b.append(Challenges.NAME_IDS[i]);
			}
		}
		return b.toString();
	}

	private static String itemLine(Item i){
		String s = i.getClass().getSimpleName();
		if (i.quantity() > 1) s += " x" + i.quantity();
		if (i.level() != 0)   s += (i.level() > 0 ? " +" : " ") + i.level();
		return s;
	}
}

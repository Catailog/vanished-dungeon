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

package dev.catailog.vanisheddungeon.journal;

import dev.catailog.vanisheddungeon.Dungeon;
import dev.catailog.vanisheddungeon.VanishedDungeon;
import dev.catailog.vanisheddungeon.extras.Extras;
import com.watabou.utils.Bundle;
import com.watabou.utils.FileUtils;

import java.io.IOException;
import java.util.EnumMap;
import java.util.LinkedHashMap;

public class Journal {
	
	public static final String JOURNAL_FILE = "journal.dat";
	
	private static boolean loaded = false;
	
	public static void loadGlobal(){
		if (loaded){
			return;
		}
		
		Bundle bundle;
		try {
			bundle = FileUtils.recordsFromFile( JOURNAL_FILE );
			
		} catch (IOException e){
			bundle = new Bundle();
		}
		
		Catalog.restore( bundle );
		Bestiary.restore( bundle );
		Document.restore( bundle );
		Extras.restoreGlobal( bundle );
		
		loaded = true;
	}
	
	//package-private
	static volatile boolean saveNeeded = false;

	static final ThreadLocal<EnumMap<Document, LinkedHashMap<String, Integer>>> rehearsal = new ThreadLocal<>();

	//이 스레드가 층을 미리 지어 보는 동안 만난 것은 플레이어의 일지에 남기지 않는다
	public static void rehearse() {
		rehearsal.set( Document.copy() );
	}

	public static void endRehearsal() {
		rehearsal.remove();
	}

	public static boolean rehearsing() {
		return rehearsal.get() != null;
	}

	//Catalog와 Bestiary에 새 기록을 남길 수 없는 때
	static boolean frozen() {
		return Dungeon.spectating() || rehearsing();
	}

	static void changed() {
		if (!rehearsing()) saveNeeded = true;
	}

	public static void saveGlobal(){
		saveGlobal(false);
	}

	public static synchronized void saveGlobal(boolean force){
		if (!force && !saveNeeded){
			return;
		}
		//쓰는 동안 턴 스레드에서 찾은 것이 다시 올릴 수 있게 먼저 내린다
		saveNeeded = false;
		
		Bundle bundle = new Bundle();
		
		Catalog.store(bundle);
		Bestiary.store(bundle);
		Document.store(bundle);
		Extras.storeGlobal( bundle );
		
		try {
			FileUtils.bundleToFile( JOURNAL_FILE, bundle );
		} catch (IOException e) {
			saveNeeded = true;
			VanishedDungeon.reportException(e);
		}
		
	}

}

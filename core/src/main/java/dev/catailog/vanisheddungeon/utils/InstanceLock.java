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

package dev.catailog.vanisheddungeon.utils;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.channels.OverlappingFileLockException;

//파일이 있는지가 아니라 운영체제의 파일 잠금으로 본다. 게임이 튕겨 죽어도 잠금은 저절로 풀린다
public final class InstanceLock {

	private InstanceLock(){}

	private static final String FILE = "running.lock";

	//놓치면 가비지 컬렉션이 파일을 닫아 잠금이 풀린다
	private static RandomAccessFile held;

	public static synchronized boolean acquire( File directory ){
		RandomAccessFile file = null;
		try {
			directory.mkdirs();
			file = new RandomAccessFile( new File( directory, FILE ), "rw" );
			if (file.getChannel().tryLock() != null) {
				held = file;
				return true;
			}
		} catch (OverlappingFileLockException ignored){
		} catch (IOException e){
			//잠글 수 없는 폴더라고 게임을 막지는 않는다
			close( file );
			return true;
		}
		close( file );
		return false;
	}

	private static void close( RandomAccessFile file ){
		if (file == null) return;
		try {
			file.close();
		} catch (IOException ignored){
		}
	}
}

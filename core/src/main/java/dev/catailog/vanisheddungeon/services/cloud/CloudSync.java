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

package dev.catailog.vanisheddungeon.services.cloud;

import java.io.IOException;

//기록 문서를 내려받고 올린다. 내려받은 것을 합쳐 기기에 넣는 일은 화면 스레드에서 해야 하므로 여기서 하지 않는다
final class CloudSync {

	private static final String DOCUMENT = "profile";

	private final CloudService service;

	CloudSync( CloudService service ) {
		this.service = service;
	}

	//아직 올린 적이 없거나 문서가 깨졌으면 빈 기록. 더 새로운 버전이 쓴 문서면 IOException이라 덮어쓰지 않는다
	Profile download() throws IOException {
		byte[] data = service.read( DOCUMENT, CloudSync::merge );
		if (data == null) return new Profile();
		try {
			return Profile.from( CloudBlob.unpack( data ) );
		} catch (CloudBlob.NewerFormatException e) {
			throw e;
		} catch (IOException e) {
			return new Profile();
		}
	}

	//문서 하나의 한도를 넘으면 올리지 않고 false
	boolean upload( Profile profile ) throws IOException {
		requireOnline();
		byte[] data = CloudBlob.pack( profile.toBundle() );
		if (data.length > service.maxBytes()) return false;
		service.write( DOCUMENT, data, CloudSync::merge );
		return true;
	}

	//인터넷이 없을 때 맡긴 문서는 다시 이어진 뒤에도 올라가지 않고, 그 뒤에 맡긴 것까지 모두 막힌다(Google Play 게임)
	private void requireOnline() throws IOException {
		if (!service.online()) throw new IOException( "offline" );
	}

	boolean online() {
		return service.online();
	}

	//막힌 문서는 지우고 새로 써야 올라간다
	boolean rewrite( Profile profile ) throws IOException {
		requireOnline();
		byte[] data = CloudBlob.pack( Profile.merge( download(), profile ).toBundle() );
		if (data.length > service.maxBytes()) return false;
		service.delete( DOCUMENT );
		service.write( DOCUMENT, data, CloudSync::merge );
		return true;
	}

	//올리기를 맡긴 것 가운데 아직 서버에 올라가지 않은 것이 있는지
	boolean pending() throws IOException {
		return service.pending( DOCUMENT );
	}

	static byte[] merge( byte[] cloud, byte[] local ) {
		Profile a, b;
		try {
			a = Profile.from( CloudBlob.unpack( cloud ) );
		} catch (CloudBlob.NewerFormatException e) {
			return cloud;
		} catch (IOException e) {
			return local;
		}
		try {
			b = Profile.from( CloudBlob.unpack( local ) );
		} catch (CloudBlob.NewerFormatException e) {
			return local;
		} catch (IOException e) {
			return cloud;
		}
		Profile merged = Profile.merge( a, b );
		//더할 것이 없으면 받은 것을 그대로 돌려주어 다시 올리지 않게 한다
		return merged.sameAs( a ) ? cloud : CloudBlob.pack( merged.toBundle() );
	}
}

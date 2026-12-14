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

import com.watabou.utils.Bundle;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

//계정에 올리는 문서의 겉모양. 맨 끝의 SHA-256이 앞의 모든 바이트를 지키고, 형식이 바뀌어도 앞 8바이트와 이 자리는 그대로여야 한다
final class CloudBlob {

	private CloudBlob() {}

	private static final int MAGIC  = 0x56444353;
	static final int FORMAT         = 1;
	private static final int DIGEST = 32;

	//더 새로운 버전이 쓴 문서라 속을 읽을 수 없다. 덮어써도 안 된다
	static class NewerFormatException extends IOException {
		NewerFormatException( int format ) {
			super( "format " + format );
		}
	}

	static byte[] pack( Bundle content ) {
		try {
			ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			DataOutputStream out = new DataOutputStream( bytes );
			out.writeInt( MAGIC );
			out.writeInt( FORMAT );
			Bundle.write( content, out, true );
			bytes.write( sha256( bytes.toByteArray(), bytes.size() ) );
			return bytes.toByteArray();
		} catch (IOException e) {
			throw new IllegalStateException( e );
		}
	}

	//깨진 문서면 IOException
	static Bundle unpack( byte[] data ) throws IOException {
		int body = data.length - DIGEST;
		if (body < 8) throw new IOException( "too short" );

		DataInputStream in = new DataInputStream( new ByteArrayInputStream( data, 0, body ) );
		if (in.readInt() != MAGIC) throw new IOException( "not a cloud document" );
		int format = in.readInt();
		if (!Arrays.equals( sha256( data, body ), Arrays.copyOfRange( data, body, data.length ) )) {
			throw new IOException( "damaged" );
		}
		if (format > FORMAT) throw new NewerFormatException( format );
		return Bundle.read( in );
	}

	static byte[] sha256( byte[] data ) {
		return sha256( data, data.length );
	}

	private static byte[] sha256( byte[] data, int length ) {
		try {
			MessageDigest digest = MessageDigest.getInstance( "SHA-256" );
			digest.update( data, 0, length );
			return digest.digest();
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException( e );
		}
	}
}

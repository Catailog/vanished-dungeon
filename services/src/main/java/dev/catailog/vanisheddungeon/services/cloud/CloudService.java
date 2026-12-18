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

//플레이어 계정에 이름 붙은 문서를 두는 저장소. IOException을 던지는 호출은 끝날 때까지 기다리므로 화면 스레드에서 부르지 않는다
public abstract class CloudService {

	public interface Merger {
		//같은 문서의 두 판 가운데 남길 내용. cloud는 계정에 있던 것, local은 이 기기가 올리려던 것
		byte[] merge( byte[] cloud, byte[] local );
	}

	//이 빌드와 기기에서 쓸 수 있는지
	public abstract boolean supported();

	public abstract boolean online();

	//플레이어가 연결을 끊지 않았는지. 처음에는 끊지 않은 것이고, 끊은 것은 게임을 다시 켜도 남는다
	public abstract boolean connected();

	public abstract void connected( boolean value );

	//로그인 화면을 띄울 수 있다. 플레이어가 그만두면 false
	public abstract boolean signIn() throws IOException;

	public abstract boolean signedIn() throws IOException;

	public abstract String playerId() throws IOException;

	//문서 하나에 담을 수 있는 크기
	public abstract int maxBytes() throws IOException;

	//없는 문서면 null
	public abstract byte[] read( String name, Merger merger ) throws IOException;

	//읽은 뒤에 다른 기기가 올린 것이 있으면 merger로 합쳐 올린다.
	//연결이 없으면 쌓아 두었다가 나중에 올릴 수 있으므로, 끝났다고 계정에 올라간 것은 아니다
	public abstract void write( String name, byte[] data, Merger merger ) throws IOException;

	//write로 맡긴 것이 아직 서버에 올라가지 않았는지
	public abstract boolean pending( String name ) throws IOException;

	//없는 문서면 아무것도 하지 않는다
	public abstract void delete( String name ) throws IOException;

	//플레이어가 화면에서 읽어 알려 줄 수 있는 짧은 실패 까닭. 모르는 오류면 null
	public String errorCode( Exception e ) {
		return null;
	}

}
